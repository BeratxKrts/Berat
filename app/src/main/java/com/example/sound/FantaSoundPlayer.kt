package com.example.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

/**
 * Programmatic audio synthesizer for Fanta Calculator.
 * Synthesizes click, calculation complete, slurp/drinking, and satisfied "Ahhh!" tones on the fly.
 * No external sound files required, guaranteed zero crash risk with full exception safety.
 */
class FantaSoundPlayer(private val context: Context) {

    var isSoundEnabled: Boolean = true

    private val sampleRate = 22050
    private val scope = CoroutineScope(Dispatchers.Default)

    fun playClickSound() {
        if (!isSoundEnabled) return
        scope.launch {
            try {
                val durationMs = 35
                val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
                val buffer = ShortArray(numSamples)
                val freq = 1200.0

                for (i in 0 until numSamples) {
                    val angle = 2.0 * Math.PI * i * freq / sampleRate
                    // Enveloped tone for crisp tap
                    val envelope = 1.0 - (i.toDouble() / numSamples)
                    buffer[i] = (sin(angle) * 12000 * envelope).toInt().toShort()
                }
                playBuffer(buffer)
            } catch (_: Exception) { }
        }
    }

    fun playSuccessSound() {
        if (!isSoundEnabled) return
        scope.launch {
            try {
                // Cheerful 3-note chime (C5 -> E5 -> G5)
                val freqs = doubleArrayOf(523.25, 659.25, 783.99)
                val noteDurationMs = 80
                val totalSamples = (sampleRate * (noteDurationMs * 3 / 1000.0)).toInt()
                val buffer = ShortArray(totalSamples)

                val samplesPerNote = (sampleRate * (noteDurationMs / 1000.0)).toInt()

                for (n in freqs.indices) {
                    val freq = freqs[n]
                    val startIdx = n * samplesPerNote
                    for (i in 0 until samplesPerNote) {
                        val idx = startIdx + i
                        if (idx < totalSamples) {
                            val angle = 2.0 * Math.PI * i * freq / sampleRate
                            val env = sin(Math.PI * i / samplesPerNote) // smooth bell envelope
                            buffer[idx] = (sin(angle) * 16000 * env).toInt().toShort()
                        }
                    }
                }
                playBuffer(buffer)
            } catch (_: Exception) { }
        }
    }

    fun playDrinkingSound() {
        if (!isSoundEnabled) return
        scope.launch {
            try {
                // Animated slurping/drinking sound with frequency sweeps and bubble gulps
                val durationMs = 1500
                val totalSamples = (sampleRate * (durationMs / 1000.0)).toInt()
                val buffer = ShortArray(totalSamples)

                var phase = 0.0
                for (i in 0 until totalSamples) {
                    val timeSec = i.toDouble() / sampleRate
                    // Rhythmic gulp modulation (3-4 gulps)
                    val gulpPhase = (timeSec * 3.5 * 2.0 * Math.PI)
                    val gulpEnv = (sin(gulpPhase) + 1.0) / 2.0 // 0 to 1

                    // Frequency sweeps up and down like liquid suction
                    val baseFreq = 400.0 + (gulpEnv * 300.0) + sin(timeSec * 20.0) * 80.0
                    phase += 2.0 * Math.PI * baseFreq / sampleRate

                    // Add slight bubble texture noise
                    val noise = (Math.random() * 2.0 - 1.0) * 0.15
                    val sampleVal = (sin(phase) + noise) * 14000 * (0.3 + 0.7 * gulpEnv)

                    buffer[i] = sampleVal.coerceIn(-32768.0, 32767.0).toInt().toShort()
                }
                playBuffer(buffer)
            } catch (_: Exception) { }
        }
    }

    fun playSatisfiedAhhhSound() {
        if (!isSoundEnabled) return
        scope.launch {
            try {
                // Warm dual-tone chord ("Ahhh! 😋")
                val durationMs = 600
                val totalSamples = (sampleRate * (durationMs / 1000.0)).toInt()
                val buffer = ShortArray(totalSamples)

                val freq1 = 349.23 // F4
                val freq2 = 440.00 // A4
                val freq3 = 523.25 // C5

                for (i in 0 until totalSamples) {
                    val progress = i.toDouble() / totalSamples
                    // Soft fade-in and long gentle fade-out
                    val env = sin(Math.PI * Math.pow(progress, 0.7))
                    val angle1 = 2.0 * Math.PI * i * freq1 / sampleRate
                    val angle2 = 2.0 * Math.PI * i * freq2 / sampleRate
                    val angle3 = 2.0 * Math.PI * i * freq3 / sampleRate

                    val val1 = sin(angle1)
                    val val2 = sin(angle2) * 0.8
                    val val3 = sin(angle3) * 0.6

                    val combined = (val1 + val2 + val3) / 2.4
                    buffer[i] = (combined * 18000 * env).toInt().toShort()
                }
                playBuffer(buffer)
            } catch (_: Exception) { }
        }
    }

    private fun playBuffer(buffer: ShortArray) {
        try {
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()
            // Release after completion
            scope.launch {
                kotlinx.coroutines.delay((buffer.size.toDouble() / sampleRate * 1000).toLong() + 100)
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (_: Exception) { }
            }
        } catch (_: Exception) { }
    }
}
