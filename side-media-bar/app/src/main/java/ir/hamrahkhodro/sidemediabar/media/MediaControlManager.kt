package ir.hamrahkhodro.sidemediabar.media

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import ir.hamrahkhodro.sidemediabar.model.DockPreferences
import ir.hamrahkhodro.sidemediabar.model.VolumeControlMode
import ir.hamrahkhodro.sidemediabar.service.MediaListenerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Snapshot of current media playback, audio stream, and diagnostic backend state.
 */
data class DockControlState(
    val currentVolume: Int = 0,
    val maxVolume: Int = VolumeCalculator.SOFTWARE_MAX_STEPS,
    val streamCurrentVolume: Int = 0,
    val streamMaxVolume: Int = 15,
    val isMuted: Boolean = false,
    val isPlaying: Boolean = false,
    val hasActiveSessionSync: Boolean = false,
    val usingSoftwareGain: Boolean = false,
    val mcuSnapbackDetected: Boolean = false,
    val softwareBackend: SoftwareAudioBackend = SoftwareAudioBackend.IDLE
) {
    val volumeFraction: Float
        get() = VolumeCalculator.computeVolumeFraction(currentVolume, maxVolume, isMuted)
}

/**
 * Coordinates system audio volume/mute control and universal media transport actions.
 *
 * Supports car head units whose MCU locks Android's [AudioManager] stream volume via automatic
 * snap-back detection and [SoftwareVolumeController] fallback.
 */
class MediaControlManager(
    private val context: Context,
    private val preferences: DockPreferences
) {
    private enum class VolumeAction { UP, DOWN, MUTE_TOGGLE }

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val sessionManager =
        context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
    private val softwareVolumeController = SoftwareVolumeController()
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _state = MutableStateFlow(readInitialState())
    val state: StateFlow<DockControlState> = _state.asStateFlow()

    private var trackedController: MediaController? = null
    private var isStarted = false
    private var autoSoftwareFallback = false
    private var mcuSnapbackDetected = false
    private var pendingCheckRunnable: Runnable? = null

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            updatePlayingState(state)
        }
    }

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            attachPrimaryController(controllers.orEmpty())
        }

    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            refreshVolumeState()
        }
    }

    fun start() {
        if (isStarted) return
        isStarted = true

        val filter = IntentFilter().apply {
            addAction(ACTION_VOLUME_CHANGED)
            addAction(ACTION_STREAM_MUTE_CHANGED)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(volumeReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            context.registerReceiver(volumeReceiver, filter)
        }

        if (preferences.readSettings().volumeControlMode == VolumeControlMode.SOFTWARE_GAIN) {
            applyCurrentSoftwareSettings()
        }

        syncMediaSessionListener()
        refreshVolumeState()
    }

    fun stop() {
        if (!isStarted) return
        isStarted = false
        cancelPendingSnapbackCheck()
        runCatching { context.unregisterReceiver(volumeReceiver) }
        runCatching { sessionManager.removeOnActiveSessionsChangedListener(sessionsChangedListener) }
        detachController()
        softwareVolumeController.release()
    }

    fun onVolumeModeChanged(mode: VolumeControlMode) {
        cancelPendingSnapbackCheck()
        when (mode) {
            VolumeControlMode.SOFTWARE_GAIN -> {
                autoSoftwareFallback = false
                applyCurrentSoftwareSettings()
            }
            VolumeControlMode.SYSTEM_SUGGESTED, VolumeControlMode.SYSTEM_DIRECT -> {
                autoSoftwareFallback = false
                softwareVolumeController.release()
            }
            VolumeControlMode.AUTO -> {
                if (!autoSoftwareFallback) {
                    softwareVolumeController.release()
                }
            }
        }
        refreshVolumeState()
    }

    /**
     * Re-evaluates notification listener permission and refreshes active media controller binding.
     */
    fun syncMediaSessionListener() {
        if (!MediaListenerService.isEnabled(context)) {
            detachController()
            _state.value = _state.value.copy(hasActiveSessionSync = false)
            return
        }

        val component = MediaListenerService.componentName(context)
        runCatching {
            sessionManager.removeOnActiveSessionsChangedListener(sessionsChangedListener)
            sessionManager.addOnActiveSessionsChangedListener(sessionsChangedListener, component)
            val controllers = sessionManager.getActiveSessions(component)
            attachPrimaryController(controllers)
        }.onFailure {
            _state.value = _state.value.copy(hasActiveSessionSync = false)
        }
    }

    fun volumeUp(showSystemUi: Boolean) {
        handleVolumeAction(VolumeAction.UP, showSystemUi)
    }

    fun volumeDown(showSystemUi: Boolean) {
        handleVolumeAction(VolumeAction.DOWN, showSystemUi)
    }

    fun toggleMute(showSystemUi: Boolean) {
        handleVolumeAction(VolumeAction.MUTE_TOGGLE, showSystemUi)
    }

    fun skipPrevious() {
        val controller = resolveTransportController(PlaybackState.ACTION_SKIP_TO_PREVIOUS)
        if (controller != null) {
            controller.transportControls.skipToPrevious()
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
    }

    fun playPause() {
        val controller = resolveTransportController(
            PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE
        )
        if (controller != null) {
            val isPlaying = isPlayingState(controller.playbackState)
            if (isPlaying) {
                controller.transportControls.pause()
            } else {
                controller.transportControls.play()
            }
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            _state.value = _state.value.copy(isPlaying = !_state.value.isPlaying)
        }
    }

    fun skipNext() {
        val controller = resolveTransportController(PlaybackState.ACTION_SKIP_TO_NEXT)
        if (controller != null) {
            controller.transportControls.skipToNext()
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        }
    }

    fun refreshVolumeState() {
        val streamMax = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val streamCurrent = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, streamMax)
        val streamMuted = isStreamCurrentlyMuted(streamCurrent)

        if (isSoftwareGainActive()) {
            val settings = preferences.readSettings()
            _state.value = _state.value.copy(
                currentVolume = settings.softwareVolumeStep,
                maxVolume = VolumeCalculator.SOFTWARE_MAX_STEPS,
                streamCurrentVolume = streamCurrent,
                streamMaxVolume = streamMax,
                isMuted = settings.softwareMuted || settings.softwareVolumeStep == 0,
                usingSoftwareGain = true,
                mcuSnapbackDetected = mcuSnapbackDetected,
                softwareBackend = softwareVolumeController.activeBackend
            )
            return
        }

        if (!streamMuted && streamCurrent > 0) {
            preferences.saveLastNonZeroVolume(streamCurrent)
        }
        _state.value = _state.value.copy(
            currentVolume = streamCurrent,
            maxVolume = streamMax,
            streamCurrentVolume = streamCurrent,
            streamMaxVolume = streamMax,
            isMuted = streamMuted,
            usingSoftwareGain = false,
            mcuSnapbackDetected = mcuSnapbackDetected,
            softwareBackend = softwareVolumeController.activeBackend
        )
    }

    private fun handleVolumeAction(action: VolumeAction, showSystemUi: Boolean) {
        val settings = preferences.readSettings()
        if (settings.volumeControlMode == VolumeControlMode.SOFTWARE_GAIN ||
            (settings.volumeControlMode == VolumeControlMode.AUTO && autoSoftwareFallback)
        ) {
            performSoftwareVolumeAction(action)
            refreshVolumeState()
            return
        }

        val flags = volumeFlags(showSystemUi)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val beforeVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, max)
        val beforeMuted = isStreamCurrentlyMuted(beforeVolume)

        when (settings.volumeControlMode) {
            VolumeControlMode.SYSTEM_DIRECT ->
                performDirectStreamAction(action, beforeVolume, beforeMuted, max, flags)
            VolumeControlMode.SYSTEM_SUGGESTED ->
                performSuggestedStreamAction(action, beforeVolume, beforeMuted, max, flags)
            VolumeControlMode.AUTO -> {
                performSuggestedStreamAction(action, beforeVolume, beforeMuted, max, flags)
                if (actionHasRoomToChange(action, beforeVolume, beforeMuted, max)) {
                    scheduleSnapbackCheck(
                        action = action,
                        beforeVolume = beforeVolume,
                        beforeMuted = beforeMuted,
                        max = max,
                        flags = flags,
                        alreadyTriedDirect = false
                    )
                }
            }
            VolumeControlMode.SOFTWARE_GAIN -> Unit
        }
        refreshVolumeState()
    }

    private fun scheduleSnapbackCheck(
        action: VolumeAction,
        beforeVolume: Int,
        beforeMuted: Boolean,
        max: Int,
        flags: Int,
        alreadyTriedDirect: Boolean
    ) {
        cancelPendingSnapbackCheck()
        val runnable = Runnable {
            pendingCheckRunnable = null
            if (!isStarted) return@Runnable
            if (preferences.readSettings().volumeControlMode != VolumeControlMode.AUTO) return@Runnable

            val currentAfter = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, max)
            val mutedAfter = isStreamCurrentlyMuted(currentAfter)
            val snappedBack = currentAfter == beforeVolume && mutedAfter == beforeMuted

            if (!snappedBack) {
                mcuSnapbackDetected = false
                refreshVolumeState()
                return@Runnable
            }

            if (!alreadyTriedDirect) {
                performDirectStreamAction(
                    action = action,
                    beforeVolume = beforeVolume,
                    beforeMuted = beforeMuted,
                    max = max,
                    flags = flags or AudioManager.FLAG_SHOW_UI
                )
                scheduleSnapbackCheck(
                    action = action,
                    beforeVolume = beforeVolume,
                    beforeMuted = beforeMuted,
                    max = max,
                    flags = flags,
                    alreadyTriedDirect = true
                )
            } else {
                mcuSnapbackDetected = true
                if (softwareVolumeController.isSupported()) {
                    autoSoftwareFallback = true
                    performSoftwareVolumeAction(action)
                }
                refreshVolumeState()
            }
        }
        pendingCheckRunnable = runnable
        mainHandler.postDelayed(runnable, SNAPBACK_CHECK_DELAY_MS)
    }

    private fun cancelPendingSnapbackCheck() {
        pendingCheckRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingCheckRunnable = null
    }

    private fun actionHasRoomToChange(
        action: VolumeAction,
        beforeVolume: Int,
        beforeMuted: Boolean,
        max: Int
    ): Boolean = when (action) {
        VolumeAction.UP -> beforeMuted || beforeVolume < max
        VolumeAction.DOWN -> !beforeMuted && beforeVolume > 0
        VolumeAction.MUTE_TOGGLE -> true
    }

    private fun performSuggestedStreamAction(
        action: VolumeAction,
        beforeVolume: Int,
        beforeMuted: Boolean,
        max: Int,
        flags: Int
    ) {
        when (action) {
            VolumeAction.UP -> {
                if (beforeMuted) {
                    unmuteStream(flags, max)
                }
                audioManager.adjustSuggestedStreamVolume(
                    AudioManager.ADJUST_RAISE,
                    AudioManager.STREAM_MUSIC,
                    flags
                )
            }
            VolumeAction.DOWN -> {
                audioManager.adjustSuggestedStreamVolume(
                    AudioManager.ADJUST_LOWER,
                    AudioManager.STREAM_MUSIC,
                    flags
                )
            }
            VolumeAction.MUTE_TOGGLE -> {
                if (beforeMuted) {
                    unmuteStream(flags, max)
                } else {
                    if (beforeVolume > 0) preferences.saveLastNonZeroVolume(beforeVolume)
                    audioManager.adjustSuggestedStreamVolume(
                        AudioManager.ADJUST_MUTE,
                        AudioManager.STREAM_MUSIC,
                        flags
                    )
                    if (!isStreamCurrentlyMuted()) {
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, flags)
                    }
                }
            }
        }
    }

    private fun performDirectStreamAction(
        action: VolumeAction,
        beforeVolume: Int,
        beforeMuted: Boolean,
        max: Int,
        flags: Int
    ) {
        when (action) {
            VolumeAction.UP -> {
                if (beforeMuted) {
                    unmuteStream(flags, max)
                }
                val base = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, max)
                val target = (base + 1).coerceAtMost(max)
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, flags)
            }
            VolumeAction.DOWN -> {
                val target = (beforeVolume - 1).coerceAtLeast(0)
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, flags)
            }
            VolumeAction.MUTE_TOGGLE -> {
                if (beforeMuted) {
                    unmuteStream(flags, max)
                } else {
                    if (beforeVolume > 0) preferences.saveLastNonZeroVolume(beforeVolume)
                    audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, flags)
                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, flags)
                }
            }
        }
    }

    private fun performSoftwareVolumeAction(action: VolumeAction) {
        val settings = preferences.readSettings()
        val max = VolumeCalculator.SOFTWARE_MAX_STEPS
        var step = settings.softwareVolumeStep.coerceIn(0, max)
        var muted = settings.softwareMuted

        when (action) {
            VolumeAction.UP -> {
                if (muted) {
                    muted = false
                    if (step == 0) step = VolumeCalculator.computeFallbackRestoreVolume(-1, max)
                } else {
                    step = (step + 1).coerceAtMost(max)
                }
            }
            VolumeAction.DOWN -> {
                muted = false
                step = (step - 1).coerceAtLeast(0)
                if (step == 0) muted = true
            }
            VolumeAction.MUTE_TOGGLE -> {
                if (muted || step == 0) {
                    muted = false
                    if (step == 0) step = VolumeCalculator.computeFallbackRestoreVolume(-1, max)
                } else {
                    muted = true
                }
            }
        }

        preferences.saveSoftwareVolumeState(step, muted)
        softwareVolumeController.applyLevel(step, max, muted)
    }

    private fun applyCurrentSoftwareSettings() {
        val settings = preferences.readSettings()
        softwareVolumeController.applyLevel(
            settings.softwareVolumeStep,
            VolumeCalculator.SOFTWARE_MAX_STEPS,
            settings.softwareMuted
        )
    }

    private fun unmuteStream(flags: Int, max: Int) {
        audioManager.adjustSuggestedStreamVolume(
            AudioManager.ADJUST_UNMUTE,
            AudioManager.STREAM_MUSIC,
            flags
        )
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, flags)
        val after = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        if (after == 0) {
            val restore = VolumeCalculator.computeFallbackRestoreVolume(
                preferences.readSettings().lastNonZeroVolume,
                max
            )
            if (restore > 0) {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, restore, flags)
            }
        }
    }

    private fun isSoftwareGainActive(): Boolean {
        val mode = preferences.readSettings().volumeControlMode
        return mode == VolumeControlMode.SOFTWARE_GAIN ||
            (mode == VolumeControlMode.AUTO && autoSoftwareFallback)
    }

    private fun isStreamCurrentlyMuted(
        currentVolume: Int = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
    ): Boolean = audioManager.isStreamMute(AudioManager.STREAM_MUSIC) || currentVolume == 0

    private fun volumeFlags(showSystemUi: Boolean): Int =
        if (showSystemUi) AudioManager.FLAG_SHOW_UI else 0

    private fun resolveTransportController(requiredActionMask: Long): MediaController? {
        if (preferences.readSettings().preferStandardMediaKeys) return null
        if (!MediaListenerService.isEnabled(context)) return null

        val active = runCatching {
            sessionManager.getActiveSessions(MediaListenerService.componentName(context))
        }.getOrNull().orEmpty()
        attachPrimaryController(active)

        val candidate = trackedController ?: return null
        val playbackState = candidate.playbackState ?: return null
        val stateCode = playbackState.state
        val isActive = stateCode == PlaybackState.STATE_PLAYING ||
            stateCode == PlaybackState.STATE_BUFFERING ||
            stateCode == PlaybackState.STATE_PAUSED
        if (!isActive) return null

        val supportedActions = playbackState.actions
        if (supportedActions != 0L && (supportedActions and requiredActionMask) == 0L) {
            return null
        }
        return candidate
    }

    private fun attachPrimaryController(controllers: List<MediaController>) {
        val primary = controllers.firstOrNull { isPlayingState(it.playbackState) }
            ?: controllers.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PAUSED }

        if (trackedController?.sessionToken != primary?.sessionToken) {
            detachController()
            trackedController = primary
            primary?.registerCallback(controllerCallback)
        }

        updatePlayingState(primary?.playbackState)
        _state.value = _state.value.copy(hasActiveSessionSync = true)
    }

    private fun detachController() {
        trackedController?.let { controller ->
            runCatching { controller.unregisterCallback(controllerCallback) }
        }
        trackedController = null
    }

    private fun updatePlayingState(playbackState: PlaybackState?) {
        _state.value = _state.value.copy(isPlaying = isPlayingState(playbackState))
    }

    private fun isPlayingState(playbackState: PlaybackState?): Boolean {
        val state = playbackState?.state ?: return false
        return state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING
    }

    private fun dispatchMediaKey(keyCode: Int) {
        val eventTime = SystemClock.uptimeMillis()
        val downEvent = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0)
        val upEvent = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0)
        audioManager.dispatchMediaKeyEvent(downEvent)
        audioManager.dispatchMediaKeyEvent(upEvent)
    }

    private fun readInitialState(): DockControlState {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, max)
        return DockControlState(
            currentVolume = current,
            maxVolume = max,
            streamCurrentVolume = current,
            streamMaxVolume = max,
            isMuted = isStreamCurrentlyMuted(current)
        )
    }

    companion object {
        private const val ACTION_VOLUME_CHANGED = "android.media.VOLUME_CHANGED_ACTION"
        private const val ACTION_STREAM_MUTE_CHANGED = "android.media.STREAM_MUTE_CHANGED_ACTION"
        private const val SNAPBACK_CHECK_DELAY_MS = 320L
    }
}
