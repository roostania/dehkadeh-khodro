package ir.hamrahkhodro.sidemediabar.media

import kotlin.math.log10
import kotlin.math.roundToInt

/**
 * Pure helper calculations for volume indicator scaling, mute restoration, software gain,
 * and preference bounds.
 */
object VolumeCalculator {

    const val MIN_BAR_WIDTH_DP = 44
    const val MAX_BAR_WIDTH_DP = 80
    const val MIN_ALPHA_PERCENT = 55
    const val MAX_ALPHA_PERCENT = 100
    const val MIN_AUTO_HIDE_DELAY_SEC = 2
    const val MAX_AUTO_HIDE_DELAY_SEC = 20
    const val SOFTWARE_MAX_STEPS = 15

    /**
     * Computes a safe non-zero restore volume when unmuting if the stream ended up at 0.
     */
    fun computeFallbackRestoreVolume(lastKnownVolume: Int, maxVolume: Int): Int {
        if (maxVolume <= 0) return 0
        if (lastKnownVolume in 1..maxVolume) return lastKnownVolume
        return (maxVolume * 0.30f).roundToInt().coerceIn(1, maxVolume)
    }

    /**
     * Returns normalized [0f..1f] volume level for the minimal dock indicator strip.
     */
    fun computeVolumeFraction(currentVolume: Int, maxVolume: Int, isMuted: Boolean): Float {
        if (isMuted || maxVolume <= 0 || currentVolume <= 0) return 0f
        return (currentVolume.toFloat() / maxVolume.toFloat()).coerceIn(0f, 1f)
    }

    /**
     * Computes perceptual dB attenuation for [android.media.audiofx.DynamicsProcessing].
     * Returns 0f at max step (bypass), -96f when muted/zero, and -42f..0f in between.
     */
    fun computeSoftwareGainDb(step: Int, maxSteps: Int, isMuted: Boolean): Float {
        if (isMuted || maxSteps <= 0 || step <= 0) return -96f
        if (step >= maxSteps) return 0f
        val ratio = step.toFloat() / maxSteps.toFloat()
        return (32f * log10(ratio)).coerceIn(-42f, 0f)
    }

    fun clampBarWidthDp(widthDp: Int): Int = widthDp.coerceIn(MIN_BAR_WIDTH_DP, MAX_BAR_WIDTH_DP)

    fun clampAlphaPercent(alphaPercent: Int): Int =
        alphaPercent.coerceIn(MIN_ALPHA_PERCENT, MAX_ALPHA_PERCENT)

    fun clampAutoHideDelaySeconds(seconds: Int): Int =
        seconds.coerceIn(MIN_AUTO_HIDE_DELAY_SEC, MAX_AUTO_HIDE_DELAY_SEC)
}
