package ir.hamrahkhodro.sidemediabar.service

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.annotation.DrawableRes
import ir.hamrahkhodro.sidemediabar.R
import ir.hamrahkhodro.sidemediabar.media.DockControlState
import ir.hamrahkhodro.sidemediabar.model.DockSettings
import kotlin.math.roundToInt

/**
 * Minimal, lightweight View-based left-edge dock rendered inside [android.view.WindowManager].
 *
 * Uses standard Android Views rather than Compose inside the background service to keep memory
 * overhead minimal and boot startup instantaneous on car head units.
 */
@SuppressLint("ViewConstructor")
class OverlayDockView(
    context: Context,
    private val onVolumeUp: () -> Unit,
    private val onVolumeDown: () -> Unit,
    private val onMuteToggle: () -> Unit,
    private val onPrevious: () -> Unit,
    private val onPlayPause: () -> Unit,
    private val onNext: () -> Unit
) : FrameLayout(context) {

    private val dockContainer: LinearLayout
    private val volumeLevelTrack: FrameLayout
    private val volumeLevelFill: View

    private val btnVolumeUp: ImageButton
    private val btnMute: ImageButton
    private val btnVolumeDown: ImageButton
    private val btnPrevious: ImageButton
    private val btnPlayPause: ImageButton
    private val btnNext: ImageButton

    private val repeatHandler = Handler(Looper.getMainLooper())
    private var currentSettings = DockSettings()
    private var currentControlState = DockControlState()

    init {
        // Always stay physically anchored left-to-right regardless of system RTL locale
        layoutDirection = LAYOUT_DIRECTION_LTR
        clipChildren = false
        clipToPadding = false

        dockContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutDirection = LAYOUT_DIRECTION_LTR
        }

        btnVolumeUp = createDockButton(R.drawable.ic_volume_up, "افزایش صدا")
        btnMute = createDockButton(R.drawable.ic_volume_on, "سکوت")
        btnVolumeDown = createDockButton(R.drawable.ic_volume_down, "کاهش صدا")
        btnPrevious = createDockButton(R.drawable.ic_skip_previous, "آهنگ قبلی")
        btnPlayPause = createDockButton(R.drawable.ic_play, "پخش یا توقف", emphasized = true)
        btnNext = createDockButton(R.drawable.ic_skip_next, "آهنگ بعدی")

        attachRepeatableTouch(btnVolumeUp, onVolumeUp)
        attachRepeatableTouch(btnVolumeDown, onVolumeDown)
        attachSimpleTap(btnMute, onMuteToggle)
        attachSimpleTap(btnPrevious, onPrevious)
        attachSimpleTap(btnPlayPause, onPlayPause)
        attachSimpleTap(btnNext, onNext)

        val divider = View(context).apply {
            setBackgroundColor(COLOR_DIVIDER)
            layoutParams = LinearLayout.LayoutParams(dp(20), dp(1)).apply {
                topMargin = dp(6)
                bottomMargin = dp(6)
                gravity = Gravity.CENTER_HORIZONTAL
            }
        }

        dockContainer.addView(btnVolumeUp)
        dockContainer.addView(btnMute)
        dockContainer.addView(btnVolumeDown)
        dockContainer.addView(divider)
        dockContainer.addView(btnPrevious)
        dockContainer.addView(btnPlayPause)
        dockContainer.addView(btnNext)

        // Slim hairline vertical volume indicator along the right edge of the dock
        volumeLevelTrack = FrameLayout(context).apply {
            setBackgroundColor(Color.TRANSPARENT)
        }
        volumeLevelFill = View(context).apply {
            setBackgroundColor(COLOR_ACCENT_CYAN)
        }
        volumeLevelTrack.addView(
            volumeLevelFill,
            LayoutParams(dp(2), 0, Gravity.BOTTOM or Gravity.END)
        )

        addView(
            dockContainer,
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER)
        )
        addView(
            volumeLevelTrack,
            LayoutParams(dp(2), LayoutParams.MATCH_PARENT, Gravity.END)
        )

        applySettings(currentSettings)
        applyControlState(currentControlState)
    }

    fun applySettings(settings: DockSettings) {
        currentSettings = settings
        val alphaInt = ((settings.backgroundAlphaPercent / 100f) * 255f).roundToInt().coerceIn(0, 255)
        val bgColor = Color.argb(alphaInt, 12, 16, 24)
        val borderColor = Color.argb(46, 255, 255, 255)

        val cornerRadius = if (settings.fullHeight) 0f else dpF(18)
        background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(bgColor)
            setStroke(dp(1), borderColor)
            cornerRadii = floatArrayOf(
                0f, 0f,
                cornerRadius, cornerRadius,
                cornerRadius, cornerRadius,
                0f, 0f
            )
        }

        val verticalPadding = if (settings.fullHeight) dp(10) else dp(12)
        dockContainer.setPadding(dp(2), verticalPadding, dp(3), verticalPadding)

        // Size buttons cleanly to fit compact car head unit screens as well as tall phones
        val screenHeightPx = resources.displayMetrics.heightPixels
        val availableButtonHeight = ((screenHeightPx - dp(48)) / 7f).roundToInt().coerceIn(dp(36), dp(52))
        val buttonWidth = LayoutParams.MATCH_PARENT

        listOf(btnVolumeUp, btnMute, btnVolumeDown, btnPrevious, btnPlayPause, btnNext).forEach { btn ->
            btn.layoutParams = LinearLayout.LayoutParams(buttonWidth, availableButtonHeight).apply {
                topMargin = dp(2)
                bottomMargin = dp(2)
            }
        }
    }

    fun applyControlState(state: DockControlState) {
        currentControlState = state

        // Play / Pause icon
        btnPlayPause.setImageResource(
            if (state.isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        )

        // Mute icon & subtle tint
        if (state.isMuted) {
            btnMute.setImageResource(R.drawable.ic_volume_off)
            btnMute.imageTintList = ColorStateList.valueOf(COLOR_MUTED_RED)
            btnMute.background = createButtonBackground(
                highlightColor = COLOR_MUTED_BG,
                cornerRadius = dpF(12)
            )
        } else {
            btnMute.setImageResource(R.drawable.ic_volume_on)
            btnMute.imageTintList = ColorStateList.valueOf(COLOR_ICON_DEFAULT)
            btnMute.background = createButtonBackground(
                highlightColor = Color.TRANSPARENT,
                cornerRadius = dpF(12)
            )
        }

        // Update ultra-minimal 2dp edge volume level strip
        volumeLevelTrack.post {
            val trackHeight = volumeLevelTrack.height
            if (trackHeight > 0) {
                val targetHeight = if (state.isMuted) {
                    dp(10)
                } else {
                    (trackHeight * state.volumeFraction).roundToInt().coerceAtLeast(
                        if (state.currentVolume > 0) dp(4) else 0
                    )
                }
                val lp = volumeLevelFill.layoutParams as LayoutParams
                if (lp.height != targetHeight) {
                    lp.height = targetHeight
                    volumeLevelFill.layoutParams = lp
                }
                volumeLevelFill.setBackgroundColor(
                    if (state.isMuted) COLOR_MUTED_RED else COLOR_ACCENT_CYAN
                )
            }
        }
    }

    fun cleanup() {
        repeatHandler.removeCallbacksAndMessages(null)
    }

    private fun createDockButton(
        @DrawableRes iconRes: Int,
        description: String,
        emphasized: Boolean = false
    ): ImageButton {
        return ImageButton(context).apply {
            setImageResource(iconRes)
            contentDescription = description
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            val pad = dp(10)
            setPadding(pad, pad, pad, pad)
            imageTintList = ColorStateList.valueOf(
                if (emphasized) Color.WHITE else COLOR_ICON_DEFAULT
            )
            background = createButtonBackground(
                highlightColor = if (emphasized) COLOR_PLAY_PILL_BG else Color.TRANSPARENT,
                cornerRadius = dpF(14)
            )
            isFocusable = false
            isFocusableInTouchMode = false
        }
    }

    private fun createButtonBackground(highlightColor: Int, cornerRadius: Float): RippleDrawable {
        val content = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(highlightColor)
            this.cornerRadius = cornerRadius
        }
        val mask = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(Color.WHITE)
            this.cornerRadius = cornerRadius
        }
        return RippleDrawable(ColorStateList.valueOf(COLOR_RIPPLE), content, mask)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachSimpleTap(button: ImageButton, action: () -> Unit) {
        button.setOnClickListener { view ->
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            action()
        }
        button.setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> animatePress(view, pressed = true)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> animatePress(view, pressed = false)
            }
            false
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun attachRepeatableTouch(button: ImageButton, action: () -> Unit) {
        var repeatRunnable: Runnable? = null

        button.setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    view.isPressed = true
                    animatePress(view, pressed = true)
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    action()
                    val runnable = object : Runnable {
                        override fun run() {
                            action()
                            repeatHandler.postDelayed(this, REPEAT_INTERVAL_MS)
                        }
                    }
                    repeatRunnable = runnable
                    repeatHandler.postDelayed(runnable, INITIAL_REPEAT_DELAY_MS)
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    view.isPressed = false
                    animatePress(view, pressed = false)
                    repeatRunnable?.let { repeatHandler.removeCallbacks(it) }
                    repeatRunnable = null
                    true
                }
                else -> false
            }
        }
    }

    private fun animatePress(view: View, pressed: Boolean) {
        val scale = if (pressed) 0.88f else 1.0f
        view.animate()
            .scaleX(scale)
            .scaleY(scale)
            .setDuration(80L)
            .start()
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).roundToInt()

    private fun dpF(value: Int): Float =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        )

    companion object {
        private const val INITIAL_REPEAT_DELAY_MS = 350L
        private const val REPEAT_INTERVAL_MS = 120L

        private val COLOR_ICON_DEFAULT = Color.argb(235, 241, 245, 249)
        private val COLOR_DIVIDER = Color.argb(38, 255, 255, 255)
        private val COLOR_PLAY_PILL_BG = Color.argb(28, 255, 255, 255)
        private val COLOR_MUTED_RED = Color.rgb(248, 113, 113)
        private val COLOR_MUTED_BG = Color.argb(46, 239, 68, 68)
        private val COLOR_ACCENT_CYAN = Color.argb(190, 56, 189, 248)
        private val COLOR_RIPPLE = Color.argb(72, 255, 255, 255)
    }
}
