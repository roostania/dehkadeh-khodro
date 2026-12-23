package ir.hamrahkhodro.sidemediabar.service

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Build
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
import ir.hamrahkhodro.sidemediabar.model.DockPosition
import ir.hamrahkhodro.sidemediabar.model.DockSettings
import kotlin.math.roundToInt

/**
 * Minimal, lightweight View-based dock rendered inside [android.view.WindowManager].
 *
 * Supports all 4 screen edges (Left/Right vertical, Top/Bottom horizontal) and an optional
 * auto-hide collapsed handle state that keeps the rest of the display completely unobstructed.
 */
@SuppressLint("ViewConstructor")
class OverlayDockView(
    context: Context,
    private val onVolumeUp: () -> Unit,
    private val onVolumeDown: () -> Unit,
    private val onMuteToggle: () -> Unit,
    private val onPrevious: () -> Unit,
    private val onPlayPause: () -> Unit,
    private val onNext: () -> Unit,
    private val onExpandFromHandle: () -> Unit,
    private val onInteraction: () -> Unit
) : FrameLayout(context) {

    private val dockContainer: LinearLayout
    private val dividerView: View
    private val volumeLevelTrack: FrameLayout
    private val volumeLevelFill: View
    private val handleView: FrameLayout
    private val handleGrip: View

    private val btnVolumeUp: ImageButton
    private val btnMute: ImageButton
    private val btnVolumeDown: ImageButton
    private val btnPrevious: ImageButton
    private val btnPlayPause: ImageButton
    private val btnNext: ImageButton

    private val repeatHandler = Handler(Looper.getMainLooper())
    private var currentSettings = DockSettings()
    private var currentControlState = DockControlState()
    private var isCollapsed = false

    init {
        // Keep physical left/right layout coordinates predictable regardless of RTL locale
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

        dividerView = View(context).apply {
            setBackgroundColor(COLOR_DIVIDER)
        }

        dockContainer.addView(btnVolumeUp)
        dockContainer.addView(btnMute)
        dockContainer.addView(btnVolumeDown)
        dockContainer.addView(dividerView)
        dockContainer.addView(btnPrevious)
        dockContainer.addView(btnPlayPause)
        dockContainer.addView(btnNext)

        volumeLevelTrack = FrameLayout(context).apply {
            setBackgroundColor(Color.TRANSPARENT)
        }
        volumeLevelFill = View(context).apply {
            setBackgroundColor(COLOR_ACCENT_CYAN)
        }
        volumeLevelTrack.addView(volumeLevelFill, LayoutParams(dp(2), 0))

        // Slim collapsed edge handle shown when auto-hide collapses the dock
        handleView = FrameLayout(context).apply {
            visibility = View.GONE
            isClickable = true
            isFocusable = false
            setOnTouchListener { view, event ->
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    onExpandFromHandle()
                    true
                } else {
                    false
                }
            }
        }
        handleGrip = View(context)
        handleView.addView(handleGrip, LayoutParams(dp(4), dp(48), Gravity.CENTER))

        addView(
            dockContainer,
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER)
        )
        addView(volumeLevelTrack, LayoutParams(dp(2), LayoutParams.MATCH_PARENT))
        addView(handleView, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))

        applyState(currentSettings, collapsed = false)
        applyControlState(currentControlState)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val w = right - left
            val h = bottom - top
            if (w > 0 && h > 0) {
                systemGestureExclusionRects = listOf(Rect(0, 0, w, h))
            }
        }
    }

    fun applyState(settings: DockSettings, collapsed: Boolean) {
        currentSettings = settings
        isCollapsed = collapsed

        if (collapsed) {
            dockContainer.visibility = View.GONE
            volumeLevelTrack.visibility = View.GONE
            handleView.visibility = View.VISIBLE
            applyCollapsedHandleStyle(settings)
            return
        }

        handleView.visibility = View.GONE
        dockContainer.visibility = View.VISIBLE
        volumeLevelTrack.visibility = View.VISIBLE

        applyExpandedBackground(settings)
        applyExpandedLayout(settings)
        applyControlState(currentControlState)
    }

    private fun applyCollapsedHandleStyle(settings: DockSettings) {
        val alphaInt = ((settings.backgroundAlphaPercent / 100f) * 235f).roundToInt().coerceIn(140, 240)
        val bgColor = Color.argb(alphaInt, 12, 16, 24)
        val borderColor = Color.argb(110, 255, 255, 255)
        val radius = dpF(14)

        background = buildDirectionalBackground(
            position = settings.position,
            bgColor = bgColor,
            borderColor = borderColor,
            cornerRadius = radius
        )

        val gripLp = if (settings.position.isHorizontal) {
            LayoutParams(dp(48), dp(4), Gravity.CENTER)
        } else {
            LayoutParams(dp(4), dp(48), Gravity.CENTER)
        }
        handleGrip.layoutParams = gripLp
        handleGrip.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(COLOR_ACCENT_CYAN)
            cornerRadius = dpF(2)
        }
    }

    private fun applyExpandedBackground(settings: DockSettings) {
        val alphaInt = ((settings.backgroundAlphaPercent / 100f) * 255f).roundToInt().coerceIn(0, 255)
        val bgColor = Color.argb(alphaInt, 12, 16, 24)
        val borderColor = Color.argb(46, 255, 255, 255)
        val cornerRadius = if (settings.fullHeight) 0f else dpF(18)

        background = buildDirectionalBackground(
            position = settings.position,
            bgColor = bgColor,
            borderColor = borderColor,
            cornerRadius = cornerRadius
        )
    }

    private fun buildDirectionalBackground(
        position: DockPosition,
        bgColor: Int,
        borderColor: Int,
        cornerRadius: Float
    ): GradientDrawable {
        val radii = when (position) {
            DockPosition.LEFT -> floatArrayOf(
                0f, 0f,
                cornerRadius, cornerRadius,
                cornerRadius, cornerRadius,
                0f, 0f
            )
            DockPosition.RIGHT -> floatArrayOf(
                cornerRadius, cornerRadius,
                0f, 0f,
                0f, 0f,
                cornerRadius, cornerRadius
            )
            DockPosition.TOP -> floatArrayOf(
                0f, 0f,
                0f, 0f,
                cornerRadius, cornerRadius,
                cornerRadius, cornerRadius
            )
            DockPosition.BOTTOM -> floatArrayOf(
                cornerRadius, cornerRadius,
                cornerRadius, cornerRadius,
                0f, 0f,
                0f, 0f
            )
        }
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(bgColor)
            setStroke(dp(1), borderColor)
            cornerRadii = radii
        }
    }

    private fun applyExpandedLayout(settings: DockSettings) {
        val isHorizontal = settings.position.isHorizontal
        dockContainer.orientation = if (isHorizontal) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL

        dockContainer.layoutParams = if (isHorizontal) {
            LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT, Gravity.CENTER)
        } else {
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER)
        }

        val edgePad = if (settings.fullHeight) dp(10) else dp(12)
        if (isHorizontal) {
            dockContainer.setPadding(edgePad, dp(2), edgePad, dp(2))
            dividerView.layoutParams = LinearLayout.LayoutParams(dp(1), dp(20)).apply {
                leftMargin = dp(6)
                rightMargin = dp(6)
                gravity = Gravity.CENTER_VERTICAL
            }
        } else {
            dockContainer.setPadding(dp(2), edgePad, dp(2), edgePad)
            dividerView.layoutParams = LinearLayout.LayoutParams(dp(20), dp(1)).apply {
                topMargin = dp(6)
                bottomMargin = dp(6)
                gravity = Gravity.CENTER_HORIZONTAL
            }
        }

        val metrics = resources.displayMetrics
        val buttons = listOf(btnVolumeUp, btnMute, btnVolumeDown, btnPrevious, btnPlayPause, btnNext)
        if (isHorizontal) {
            val buttonWidth = ((metrics.widthPixels - dp(48)) / 7f).roundToInt().coerceIn(dp(40), dp(58))
            buttons.forEach { btn ->
                btn.layoutParams = LinearLayout.LayoutParams(buttonWidth, LayoutParams.MATCH_PARENT).apply {
                    leftMargin = dp(2)
                    rightMargin = dp(2)
                }
            }
        } else {
            val buttonHeight = ((metrics.heightPixels - dp(48)) / 7f).roundToInt().coerceIn(dp(36), dp(52))
            buttons.forEach { btn ->
                btn.layoutParams = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, buttonHeight).apply {
                    topMargin = dp(2)
                    bottomMargin = dp(2)
                }
            }
        }

        volumeLevelTrack.layoutParams = when (settings.position) {
            DockPosition.LEFT -> LayoutParams(dp(2), LayoutParams.MATCH_PARENT, Gravity.RIGHT)
            DockPosition.RIGHT -> LayoutParams(dp(2), LayoutParams.MATCH_PARENT, Gravity.LEFT)
            DockPosition.TOP -> LayoutParams(LayoutParams.MATCH_PARENT, dp(2), Gravity.BOTTOM)
            DockPosition.BOTTOM -> LayoutParams(LayoutParams.MATCH_PARENT, dp(2), Gravity.TOP)
        }
    }

    fun applyControlState(state: DockControlState) {
        currentControlState = state
        if (isCollapsed) return

        btnPlayPause.setImageResource(
            if (state.isPlaying) R.drawable.ic_pause else R.drawable.ic_play
        )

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

        volumeLevelTrack.post {
            val isHorizontal = currentSettings.position.isHorizontal
            val trackSpan = if (isHorizontal) volumeLevelTrack.width else volumeLevelTrack.height
            if (trackSpan <= 0) return@post

            val targetSpan = if (state.isMuted) {
                dp(10)
            } else {
                (trackSpan * state.volumeFraction).roundToInt().coerceAtLeast(
                    if (state.currentVolume > 0) dp(4) else 0
                )
            }

            val fillLp = if (isHorizontal) {
                LayoutParams(targetSpan, dp(2), Gravity.LEFT)
            } else {
                LayoutParams(dp(2), targetSpan, Gravity.BOTTOM)
            }
            volumeLevelFill.layoutParams = fillLp
            volumeLevelFill.setBackgroundColor(
                if (state.isMuted) COLOR_MUTED_RED else COLOR_ACCENT_CYAN
            )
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
        var isTouchInside = false
        button.setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    isTouchInside = true
                    view.isPressed = true
                    animatePress(view, pressed = true)
                    onInteraction()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val inside = event.x >= -dp(8) && event.x <= view.width + dp(8) &&
                        event.y >= -dp(8) && event.y <= view.height + dp(8)
                    if (inside != isTouchInside) {
                        isTouchInside = inside
                        view.isPressed = inside
                        animatePress(view, pressed = inside)
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    view.isPressed = false
                    animatePress(view, pressed = false)
                    if (isTouchInside) {
                        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        onInteraction()
                        action()
                    }
                    isTouchInside = false
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    isTouchInside = false
                    view.isPressed = false
                    animatePress(view, pressed = false)
                    true
                }
                else -> false
            }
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
                    onInteraction()
                    action()
                    val runnable = object : Runnable {
                        override fun run() {
                            onInteraction()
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
