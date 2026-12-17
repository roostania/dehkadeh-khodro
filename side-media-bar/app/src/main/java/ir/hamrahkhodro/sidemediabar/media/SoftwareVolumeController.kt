package ir.hamrahkhodro.sidemediabar.media

import android.media.audiofx.DynamicsProcessing
import android.os.Build

/**
 * Software audio attenuation fallback for Android 9+ car head units whose MCU locks or
 * reverts system [android.media.AudioManager] volume adjustments.
 */
class SoftwareVolumeController {

    private var processor: DynamicsProcessing? = null
    private var initFailed = false

    fun isSupported(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && !initFailed

    fun applyLevel(step: Int, maxSteps: Int, isMuted: Boolean): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P || initFailed) return false

        val gainDb = VolumeCalculator.computeSoftwareGainDb(step, maxSteps, isMuted)
        val shouldEnable = isMuted || step < maxSteps

        if (!shouldEnable && processor == null) {
            return true
        }

        return runCatching {
            val dp = ensureProcessor() ?: return false
            if (shouldEnable) {
                dp.setInputGainAllChannelsTo(gainDb)
                dp.enabled = true
            } else {
                dp.setInputGainAllChannelsTo(0f)
                dp.enabled = false
            }
            true
        }.getOrElse {
            initFailed = true
            release()
            false
        }
    }

    fun release() {
        val current = processor ?: return
        processor = null
        runCatching {
            current.enabled = false
            current.release()
        }
    }

    private fun ensureProcessor(): DynamicsProcessing? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return null
        processor?.let { return it }

        val created = DynamicsProcessing(0)
        processor = created
        return created
    }
}
