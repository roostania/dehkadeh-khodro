package ir.hamrahkhodro.sidemediabar.media

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VolumeCalculatorTest {

    @Test
    fun computeFallbackRestoreVolume_usesLastKnownWhenValid() {
        assertEquals(9, VolumeCalculator.computeFallbackRestoreVolume(lastKnownVolume = 9, maxVolume = 15))
        assertEquals(15, VolumeCalculator.computeFallbackRestoreVolume(lastKnownVolume = 15, maxVolume = 15))
    }

    @Test
    fun computeFallbackRestoreVolume_fallsBackTo30PercentWhenMissingOrOutOfRange() {
        assertEquals(5, VolumeCalculator.computeFallbackRestoreVolume(lastKnownVolume = -1, maxVolume = 15))
        assertEquals(5, VolumeCalculator.computeFallbackRestoreVolume(lastKnownVolume = 0, maxVolume = 15))
        assertEquals(5, VolumeCalculator.computeFallbackRestoreVolume(lastKnownVolume = 20, maxVolume = 15))
        assertEquals(0, VolumeCalculator.computeFallbackRestoreVolume(lastKnownVolume = 4, maxVolume = 0))
    }

    @Test
    fun computeVolumeFraction_handlesMutedZeroAndNormalRanges() {
        assertEquals(0f, VolumeCalculator.computeVolumeFraction(currentVolume = 10, maxVolume = 15, isMuted = true), 0.0001f)
        assertEquals(0f, VolumeCalculator.computeVolumeFraction(currentVolume = 0, maxVolume = 15, isMuted = false), 0.0001f)
        assertEquals(0.5f, VolumeCalculator.computeVolumeFraction(currentVolume = 8, maxVolume = 16, isMuted = false), 0.0001f)
        assertEquals(1f, VolumeCalculator.computeVolumeFraction(currentVolume = 20, maxVolume = 16, isMuted = false), 0.0001f)
    }

    @Test
    fun computeSoftwareGainDb_scalesSmoothlyAndMutesToMinus96() {
        assertEquals(0f, VolumeCalculator.computeSoftwareGainDb(step = 15, maxSteps = 15, isMuted = false), 0.0001f)
        assertEquals(-96f, VolumeCalculator.computeSoftwareGainDb(step = 10, maxSteps = 15, isMuted = true), 0.0001f)
        assertEquals(-96f, VolumeCalculator.computeSoftwareGainDb(step = 0, maxSteps = 15, isMuted = false), 0.0001f)

        val midGain = VolumeCalculator.computeSoftwareGainDb(step = 7, maxSteps = 15, isMuted = false)
        assertTrue(midGain < -5f && midGain > -20f)
    }

    @Test
    fun clampPreferences_enforcesValidBounds() {
        assertEquals(VolumeCalculator.MIN_BAR_WIDTH_DP, VolumeCalculator.clampBarWidthDp(20))
        assertEquals(VolumeCalculator.MAX_BAR_WIDTH_DP, VolumeCalculator.clampBarWidthDp(120))
        assertEquals(56, VolumeCalculator.clampBarWidthDp(56))

        assertEquals(VolumeCalculator.MIN_ALPHA_PERCENT, VolumeCalculator.clampAlphaPercent(10))
        assertEquals(VolumeCalculator.MAX_ALPHA_PERCENT, VolumeCalculator.clampAlphaPercent(150))
        assertEquals(92, VolumeCalculator.clampAlphaPercent(92))

        assertEquals(VolumeCalculator.MIN_AUTO_HIDE_DELAY_SEC, VolumeCalculator.clampAutoHideDelaySeconds(0))
        assertEquals(VolumeCalculator.MAX_AUTO_HIDE_DELAY_SEC, VolumeCalculator.clampAutoHideDelaySeconds(60))
        assertEquals(5, VolumeCalculator.clampAutoHideDelaySeconds(5))
    }
}
