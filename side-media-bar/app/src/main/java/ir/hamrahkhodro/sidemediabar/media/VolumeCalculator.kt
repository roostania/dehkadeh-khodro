package ir.hamrahkhodro.sidemediabar.media

import kotlin.math.roundToInt

/**
 * Pure helper calculations for volume indicator scaling, mute restoration, and layout bounds.
 */
object VolumeCalculator {

    const val MIN_BAR_WIDTH_DP = 44
    const val MAX_BAR_WIDTH_DP = 80
    const val MIN_ALPHA_PERCENT = 55
    const val MAX_ALPHA_PERCENT = 100

    /**
     * Computes a safe non-zero restore volume when unmuting if the stream ended up at 0.
     */
    fun computeFallbackRestoreVolume(lastKnownVolume: Int, maxVolume: Int): Int {
        if (maxVolume <= 0) return 0
        if (lastKnownVolume in 1..maxVolume) return lastKnownVolume
        return (maxVolume * 0.30f).roundToInt().coerceIn(1, maxVolume)
    }

    /**
     * Returns normalized [0f..1f] volume level for the minimal vertical indicator strip.
     */
    fun computeVolumeFraction(currentVolume: Int, maxVolume: Int, isMuted: Boolean): Float {
        if (isMuted || maxVolume <= 0 || currentVolume <= 0) return 0f
        return (currentVolume.toFloat() / maxVolume.toFloat()).coerceIn(0f, 1f)
    }

    fun clampBarWidthDp(widthDp: Int): Int = widthDp.coerceIn(MIN_BAR_WIDTH_DP, MAX_BAR_WIDTH_DP)

    fun clampAlphaPercent(alphaPercent: Int): Int =
        alphaPercent.coerceIn(MIN_ALPHA_PERCENT, MAX_ALPHA_PERCENT)
}
