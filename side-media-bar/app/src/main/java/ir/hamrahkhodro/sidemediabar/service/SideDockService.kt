package ir.hamrahkhodro.sidemediabar.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import ir.hamrahkhodro.sidemediabar.R
import ir.hamrahkhodro.sidemediabar.media.DockControlState
import ir.hamrahkhodro.sidemediabar.media.MediaControlManager
import ir.hamrahkhodro.sidemediabar.model.DockPosition
import ir.hamrahkhodro.sidemediabar.model.DockPreferences
import ir.hamrahkhodro.sidemediabar.model.DockSettings
import ir.hamrahkhodro.sidemediabar.model.VolumeControlMode
import ir.hamrahkhodro.sidemediabar.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Foreground service hosting the persistent [OverlayDockView] via [WindowManager].
 */
class SideDockService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var preferences: DockPreferences
    private lateinit var mediaControlManager: MediaControlManager

    private var dockView: OverlayDockView? = null
    private var isCollapsed = false
    private var lastVolumeMode: VolumeControlMode? = null
    private var lastLayoutKey: LayoutKey? = null

    private data class LayoutKey(
        val position: DockPosition,
        val barWidthDp: Int,
        val backgroundAlphaPercent: Int,
        val fullHeight: Boolean,
        val autoHideEnabled: Boolean,
        val autoHideDelaySeconds: Int
    ) {
        constructor(s: DockSettings) : this(
            s.position,
            s.barWidthDp,
            s.backgroundAlphaPercent,
            s.fullHeight,
            s.autoHideEnabled,
            s.autoHideDelaySeconds
        )
    }

    private val autoHideHandler = Handler(Looper.getMainLooper())
    private val autoHideRunnable = Runnable {
        val current = preferences.readSettings()
        if (current.autoHideEnabled && !isCollapsed) {
            isCollapsed = true
            updateOverlayLayout(current)
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        preferences = DockPreferences(this)
        mediaControlManager = MediaControlManager(this, preferences)

        createNotificationChannel()
        startForegroundCompat()

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        val initialSettings = preferences.readSettings()
        lastVolumeMode = initialSettings.volumeControlMode
        lastLayoutKey = LayoutKey(initialSettings)
        mediaControlManager.start()
        attachOverlay(initialSettings)
        scheduleAutoHideIfNeeded(initialSettings)
        observeState()
        _isRunning.value = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                preferences.setEnabled(false)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_SYNC_SESSION -> {
                if (::mediaControlManager.isInitialized) {
                    mediaControlManager.syncMediaSessionListener()
                }
            }
            ACTION_EXPAND -> {
                if (isCollapsed) {
                    isCollapsed = false
                    val current = preferences.readSettings()
                    updateOverlayLayout(current)
                    scheduleAutoHideIfNeeded(current)
                }
            }
        }
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updateOverlayLayout(preferences.readSettings())
    }

    override fun onDestroy() {
        _isRunning.value = false
        autoHideHandler.removeCallbacks(autoHideRunnable)
        serviceScope.cancel()
        if (::mediaControlManager.isInitialized) {
            mediaControlManager.stop()
        }
        dockView?.let { view ->
            view.cleanup()
            runCatching { windowManager.removeViewImmediate(view) }
        }
        dockView = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun observeState() {
        serviceScope.launch {
            preferences.settings.collect { settings ->
                if (!settings.enabled) {
                    stopSelf()
                    return@collect
                }
                if (lastVolumeMode != settings.volumeControlMode) {
                    lastVolumeMode = settings.volumeControlMode
                    mediaControlManager.onVolumeModeChanged(settings.volumeControlMode)
                }
                val newLayoutKey = LayoutKey(settings)
                if (lastLayoutKey != newLayoutKey) {
                    lastLayoutKey = newLayoutKey
                    if (!settings.autoHideEnabled) {
                        isCollapsed = false
                        autoHideHandler.removeCallbacks(autoHideRunnable)
                    } else {
                        scheduleAutoHideIfNeeded(settings)
                    }
                    updateOverlayLayout(settings)
                }
            }
        }
        serviceScope.launch {
            mediaControlManager.state.collect { controlState ->
                _liveControlState.value = controlState
                dockView?.applyControlState(controlState)
            }
        }
    }

    private fun attachOverlay(settings: DockSettings) {
        val params = buildLayoutParams(settings, collapsed = false)
        val view = OverlayDockView(
            context = this,
            onVolumeUp = {
                mediaControlManager.volumeUp(preferences.readSettings().showSystemVolumeUi)
            },
            onVolumeDown = {
                mediaControlManager.volumeDown(preferences.readSettings().showSystemVolumeUi)
            },
            onMuteToggle = {
                mediaControlManager.toggleMute(preferences.readSettings().showSystemVolumeUi)
            },
            onPrevious = { mediaControlManager.skipPrevious() },
            onPlayPause = { mediaControlManager.playPause() },
            onNext = { mediaControlManager.skipNext() },
            onExpandFromHandle = {
                isCollapsed = false
                val current = preferences.readSettings()
                updateOverlayLayout(current)
                scheduleAutoHideIfNeeded(current)
            },
            onInteraction = {
                scheduleAutoHideIfNeeded(preferences.readSettings())
            }
        ).apply {
            applyState(settings, collapsed = false)
            applyControlState(mediaControlManager.state.value)
        }

        dockView = view
        windowManager.addView(view, params)
    }

    private fun scheduleAutoHideIfNeeded(settings: DockSettings) {
        autoHideHandler.removeCallbacks(autoHideRunnable)
        if (settings.autoHideEnabled && !isCollapsed) {
            autoHideHandler.postDelayed(
                autoHideRunnable,
                settings.autoHideDelaySeconds * 1000L
            )
        }
    }

    private fun updateOverlayLayout(settings: DockSettings) {
        val view = dockView ?: return
        val params = buildLayoutParams(settings, collapsed = isCollapsed)
        view.applyState(settings, collapsed = isCollapsed)
        view.applyControlState(mediaControlManager.state.value)
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    @SuppressLint("RtlHardcoded")
    private fun buildLayoutParams(
        settings: DockSettings,
        collapsed: Boolean
    ): WindowManager.LayoutParams {
        val widthPx: Int
        val heightPx: Int

        if (collapsed) {
            if (settings.position.isHorizontal) {
                widthPx = dp(116)
                heightPx = dp(26)
            } else {
                widthPx = dp(26)
                heightPx = dp(116)
            }
        } else if (settings.position.isHorizontal) {
            widthPx = if (settings.fullHeight) {
                WindowManager.LayoutParams.MATCH_PARENT
            } else {
                WindowManager.LayoutParams.WRAP_CONTENT
            }
            heightPx = dp(settings.barWidthDp)
        } else {
            widthPx = dp(settings.barWidthDp)
            heightPx = if (settings.fullHeight) {
                WindowManager.LayoutParams.MATCH_PARENT
            } else {
                WindowManager.LayoutParams.WRAP_CONTENT
            }
        }

        val gravity = when (settings.position) {
            DockPosition.LEFT -> Gravity.LEFT or Gravity.CENTER_VERTICAL
            DockPosition.RIGHT -> Gravity.RIGHT or Gravity.CENTER_VERTICAL
            DockPosition.TOP -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
            DockPosition.BOTTOM -> Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        }

        val flags = if (!collapsed && settings.fullHeight && !settings.position.isHorizontal) {
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        } else {
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
        }

        return WindowManager.LayoutParams(
            widthPx,
            heightPx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            flags,
            PixelFormat.TRANSLUCENT
        ).apply {
            this.gravity = gravity
            x = 0
            y = 0
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).roundToInt()

    private fun createNotificationChannel() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notif_channel_name),
            NotificationManager.IMPORTANCE_MIN
        ).apply {
            setShowBadge(false)
            enableLights(false)
            enableVibration(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun startForegroundCompat() {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, SideDockService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_dock_notification)
            .setContentTitle(getString(R.string.notif_title))
            .setContentText(getString(R.string.notif_text))
            .setContentIntent(openIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .addAction(0, getString(R.string.notif_action_stop), stopIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    companion object {
        private const val CHANNEL_ID = "side_dock_channel"
        private const val NOTIFICATION_ID = 1001

        const val ACTION_STOP = "ir.hamrahkhodro.sidemediabar.STOP"
        const val ACTION_SYNC_SESSION = "ir.hamrahkhodro.sidemediabar.SYNC_SESSION"
        const val ACTION_EXPAND = "ir.hamrahkhodro.sidemediabar.EXPAND"

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        private val _liveControlState = MutableStateFlow(DockControlState())
        val liveControlState: StateFlow<DockControlState> = _liveControlState.asStateFlow()

        fun start(context: Context): Boolean {
            if (!Settings.canDrawOverlays(context)) return false
            val intent = Intent(context, SideDockService::class.java).apply {
                if (_isRunning.value) action = ACTION_EXPAND
            }
            return runCatching {
                context.startForegroundService(intent)
                true
            }.getOrDefault(false)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, SideDockService::class.java))
        }

        fun notifySessionPermissionUpdated(context: Context) {
            if (!_isRunning.value) return
            val intent = Intent(context, SideDockService::class.java).apply {
                action = ACTION_SYNC_SESSION
            }
            runCatching { context.startService(intent) }
        }
    }
}
