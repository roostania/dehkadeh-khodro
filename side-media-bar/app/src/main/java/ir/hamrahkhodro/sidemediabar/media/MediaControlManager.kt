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
import android.os.SystemClock
import android.view.KeyEvent
import ir.hamrahkhodro.sidemediabar.model.DockPreferences
import ir.hamrahkhodro.sidemediabar.service.MediaListenerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Snapshot of current media playback and audio stream state shown by the side dock.
 */
data class DockControlState(
    val currentVolume: Int = 0,
    val maxVolume: Int = 15,
    val isMuted: Boolean = false,
    val isPlaying: Boolean = false,
    val hasActiveSessionSync: Boolean = false
) {
    val volumeFraction: Float
        get() = VolumeCalculator.computeVolumeFraction(currentVolume, maxVolume, isMuted)
}

/**
 * Coordinates system audio volume/mute control and universal media transport actions
 * using active [MediaController] sessions when authorized, with [KeyEvent] fallback.
 */
class MediaControlManager(
    private val context: Context,
    private val preferences: DockPreferences
) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val sessionManager =
        context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager

    private val _state = MutableStateFlow(readInitialState())
    val state: StateFlow<DockControlState> = _state.asStateFlow()

    private var trackedController: MediaController? = null
    private var isStarted = false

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

        syncMediaSessionListener()
        refreshVolumeState()
    }

    fun stop() {
        if (!isStarted) return
        isStarted = false
        runCatching { context.unregisterReceiver(volumeReceiver) }
        runCatching { sessionManager.removeOnActiveSessionsChangedListener(sessionsChangedListener) }
        detachController()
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
        val flags = volumeFlags(showSystemUi)
        if (isCurrentlyMuted()) {
            unmuteInternal(flags)
        }
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, flags)
        refreshVolumeState()
    }

    fun volumeDown(showSystemUi: Boolean) {
        val flags = volumeFlags(showSystemUi)
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, flags)
        refreshVolumeState()
    }

    fun toggleMute(showSystemUi: Boolean) {
        val flags = volumeFlags(showSystemUi)
        if (isCurrentlyMuted()) {
            unmuteInternal(flags)
        } else {
            val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            if (current > 0) {
                preferences.saveLastNonZeroVolume(current)
            }
            audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, flags)
        }
        refreshVolumeState()
    }

    fun skipPrevious() {
        val controller = resolveActiveController()
        if (controller != null) {
            controller.transportControls.skipToPrevious()
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
    }

    fun playPause() {
        val controller = resolveActiveController()
        if (controller != null) {
            val isPlaying = isPlayingState(controller.playbackState)
            if (isPlaying) {
                controller.transportControls.pause()
            } else {
                controller.transportControls.play()
            }
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            // Optimistically toggle icon when live session sync permission is not granted
            _state.value = _state.value.copy(isPlaying = !_state.value.isPlaying)
        }
    }

    fun skipNext() {
        val controller = resolveActiveController()
        if (controller != null) {
            controller.transportControls.skipToNext()
        } else {
            dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        }
    }

    fun refreshVolumeState() {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, max)
        val muted = isCurrentlyMuted(current)
        if (!muted && current > 0) {
            preferences.saveLastNonZeroVolume(current)
        }
        _state.value = _state.value.copy(
            currentVolume = current,
            maxVolume = max,
            isMuted = muted
        )
    }

    private fun unmuteInternal(flags: Int) {
        audioManager.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, flags)
        val after = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        if (after == 0) {
            val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val restore = VolumeCalculator.computeFallbackRestoreVolume(
                preferences.readSettings().lastNonZeroVolume,
                max
            )
            if (restore > 0) {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, restore, flags)
            }
        }
    }

    private fun isCurrentlyMuted(
        currentVolume: Int = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
    ): Boolean = audioManager.isStreamMute(AudioManager.STREAM_MUSIC) || currentVolume == 0

    private fun volumeFlags(showSystemUi: Boolean): Int =
        if (showSystemUi) AudioManager.FLAG_SHOW_UI else 0

    private fun resolveActiveController(): MediaController? {
        if (!MediaListenerService.isEnabled(context)) return null
        val active = runCatching {
            sessionManager.getActiveSessions(MediaListenerService.componentName(context))
        }.getOrNull().orEmpty()
        attachPrimaryController(active)
        return trackedController
    }

    private fun attachPrimaryController(controllers: List<MediaController>) {
        val primary = controllers.firstOrNull { isPlayingState(it.playbackState) }
            ?: controllers.firstOrNull()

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
            isMuted = isCurrentlyMuted(current)
        )
    }

    companion object {
        private const val ACTION_VOLUME_CHANGED = "android.media.VOLUME_CHANGED_ACTION"
        private const val ACTION_STREAM_MUTE_CHANGED = "android.media.STREAM_MUTE_CHANGED_ACTION"
    }
}
