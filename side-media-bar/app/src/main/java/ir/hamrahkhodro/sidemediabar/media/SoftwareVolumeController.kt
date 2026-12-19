package ir.hamrahkhodro.sidemediabar.media

import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.os.Build
import kotlin.math.roundToInt

/**
 * Reports which software audio attenuation backend is active on the current device.
 */
enum class SoftwareAudioBackend {
    IDLE,
    DYNAMICS_PROCESSING,
    EQUALIZER_FALLBACK,
    UNSUPPORTED
}

/**
 * Software audio attenuation fallback for Android car head units whose MCU locks or
 * reverts system [android.media.AudioManager] volume adjustments.
 *
 * Attempts [DynamicsProcessing] on global mix session 0 first (API 28+), and falls back to
 * [Equalizer] on session 0 if the vendor AudioFlinger rejects [DynamicsProcessing].
 */
class SoftwareVolumeController {

    private var dynamicsProcessor: DynamicsProcessing? = null
    private var equalizerFallback: Equalizer? = null
    private var dpFailed = false
    private var eqFailed = false

    var activeBackend: SoftwareAudioBackend = SoftwareAudioBackend.IDLE
        private set

    fun isSupported(): Boolean {
        val canDp = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && !dpFailed
        val canEq = !eqFailed
        return canDp || canEq
    }

    fun applyLevel(step: Int, maxSteps: Int, isMuted: Boolean): Boolean {
        val shouldEnable = isMuted || step < maxSteps
        if (!shouldEnable && dynamicsProcessor == null && equalizerFallback == null) {
            activeBackend = SoftwareAudioBackend.IDLE
            return true
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && !dpFailed) {
            val dpResult = applyViaDynamicsProcessing(step, maxSteps, isMuted, shouldEnable)
            if (dpResult) {
                activeBackend = if (shouldEnable) {
                    SoftwareAudioBackend.DYNAMICS_PROCESSING
                } else {
                    SoftwareAudioBackend.IDLE
                }
                return true
            }
        }

        if (!eqFailed) {
            val eqResult = applyViaEqualizer(step, maxSteps, isMuted, shouldEnable)
            if (eqResult) {
                activeBackend = if (shouldEnable) {
                    SoftwareAudioBackend.EQUALIZER_FALLBACK
                } else {
                    SoftwareAudioBackend.IDLE
                }
                return true
            }
        }

        activeBackend = SoftwareAudioBackend.UNSUPPORTED
        return false
    }

    fun release() {
        dynamicsProcessor?.let { dp ->
            dynamicsProcessor = null
            runCatching {
                dp.enabled = false
                dp.release()
            }
        }
        equalizerFallback?.let { eq ->
            equalizerFallback = null
            runCatching {
                eq.enabled = false
                eq.release()
            }
        }
        if (activeBackend != SoftwareAudioBackend.UNSUPPORTED) {
            activeBackend = SoftwareAudioBackend.IDLE
        }
    }

    private fun applyViaDynamicsProcessing(
        step: Int,
        maxSteps: Int,
        isMuted: Boolean,
        shouldEnable: Boolean
    ): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return false
        val gainDb = VolumeCalculator.computeSoftwareGainDb(step, maxSteps, isMuted)
        return runCatching {
            val dp = dynamicsProcessor ?: DynamicsProcessing(0).also { dynamicsProcessor = it }
            if (shouldEnable) {
                dp.setInputGainAllChannelsTo(gainDb)
                dp.enabled = true
            } else {
                dp.setInputGainAllChannelsTo(0f)
                dp.enabled = false
            }
            true
        }.getOrElse {
            dpFailed = true
            dynamicsProcessor?.let { dp -> runCatching { dp.release() } }
            dynamicsProcessor = null
            false
        }
    }

    private fun applyViaEqualizer(
        step: Int,
        maxSteps: Int,
        isMuted: Boolean,
        shouldEnable: Boolean
    ): Boolean {
        return runCatching {
            val eq = equalizerFallback ?: Equalizer(0, 0).also { equalizerFallback = it }
            if (!shouldEnable) {
                val bandCount = eq.numberOfBands.toInt()
                for (band in 0 until bandCount) {
                    eq.setBandLevel(band.toShort(), 0.toShort())
                }
                eq.enabled = false
                return@runCatching true
            }

            val range = eq.bandLevelRange
            val minLevel = range[0].toInt()
            val maxLevel = range[1].toInt().coerceAtMost(0)
            val fraction = VolumeCalculator.computeVolumeFraction(step, maxSteps, isMuted)
            val targetMb = (minLevel + (maxLevel - minLevel) * fraction)
                .roundToInt()
                .coerceIn(minLevel, maxLevel)
                .toShort()

            val bandCount = eq.numberOfBands.toInt()
            for (band in 0 until bandCount) {
                eq.setBandLevel(band.toShort(), targetMb)
            }
            eq.enabled = true
            true
        }.getOrElse {
            eqFailed = true
            equalizerFallback?.let { eq -> runCatching { eq.release() } }
            equalizerFallback = null
            false
        }
    }
}
