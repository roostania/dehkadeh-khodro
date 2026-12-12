package ir.hamrahkhodro.carservice.ui.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.media.ToneGenerator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val LocalBeep = staticCompositionLocalOf<() -> Unit> { {} }

@Composable
fun rememberBeepAction(action: () -> Unit): () -> Unit {
    val beep = LocalBeep.current
    return {
        beep()
        action()
    }
}

class SoundFeedbackManager(context: Context) {

    private val appContext = context.applicationContext
    private var soundPool: SoundPool? = null
    private var beepSoundId: Int = 0
    private var isLoaded: Boolean = false

    @Volatile
    private var lastBeepTimeMs: Long = 0L

    init {
        initSoundPool()
    }

    private fun initSoundPool() {
        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val pool = SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attrs)
                .build()

            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0 && sampleId == beepSoundId) {
                    isLoaded = true
                }
            }

            val wavFile = File(appContext.cacheDir, "cockpit_beep.wav")
            if (!wavFile.exists() || wavFile.length() < 100L) {
                FileOutputStream(wavFile).use { out ->
                    out.write(generateSoftBeepWav(frequencyHz = 1320.0, durationMs = 36))
                }
            }

            beepSoundId = pool.load(wavFile.absolutePath, 1)
            soundPool = pool
        } catch (_: Exception) {
            soundPool = null
        }
    }

    fun playBeep() {
        val now = System.currentTimeMillis()
        // Prevent duplicate double-beep if a nested clickable triggers in the same ~30ms frame
        if (now - lastBeepTimeMs < 30L) return
        lastBeepTimeMs = now

        val pool = soundPool
        if (pool != null && isLoaded && beepSoundId != 0) {
            try {
                pool.play(beepSoundId, 0.5f, 0.5f, 1, 0, 1.0f)
                return
            } catch (_: Exception) {
            }
        }

        // Safe fallback if SoundPool isn't ready yet
        try {
            val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 45)
            tg.startTone(ToneGenerator.TONE_PROP_ACK, 35)
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            soundPool?.release()
        } catch (_: Exception) {
        }
        soundPool = null
    }

    private fun generateSoftBeepWav(frequencyHz: Double, durationMs: Int): ByteArray {
        val sampleRate = 44100
        val numSamples = (sampleRate * durationMs) / 1000
        val pcmDataSize = numSamples * 2
        val byteStream = ByteArrayOutputStream(44 + pcmDataSize)

        // WAV Header (44 bytes)
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + pcmDataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM subchunk size
            putShort(1) // AudioFormat = PCM
            putShort(1) // Channels = Mono
            putInt(sampleRate)
            putInt(sampleRate * 2) // ByteRate
            putShort(2) // BlockAlign
            putShort(16) // BitsPerSample
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(pcmDataSize)
        }
        byteStream.write(header.array())

        // PCM 16-bit samples with smooth Hann window to avoid speaker click/pop
        val sampleBuf = ByteBuffer.allocate(pcmDataSize).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate.toDouble()
            val hannWindow = 0.5 * (1.0 - cos(2.0 * PI * i / (numSamples - 1)))
            val sampleVal = sin(2.0 * PI * frequencyHz * t) * hannWindow
            val pcm = (sampleVal * Short.MAX_VALUE * 0.72).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            sampleBuf.putShort(pcm.toShort())
        }
        byteStream.write(sampleBuf.array())
        return byteStream.toByteArray()
    }
}
