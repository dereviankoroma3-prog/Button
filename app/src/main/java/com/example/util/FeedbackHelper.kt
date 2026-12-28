package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class FeedbackHelper(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun playClickFeedback(clickCount: Int, soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (hapticsEnabled) {
            vibrateForClick(clickCount)
        }
        if (soundEnabled) {
            scope.launch {
                when (clickCount) {
                    100 -> playChord(doubleArrayOf(523.25, 659.25, 783.99, 1046.50), 110)
                    101 -> playChord(doubleArrayOf(587.33, 739.99, 880.0, 1174.66, 1479.98), 120)
                    else -> {
                        val baseFreq = 260.0 + (clickCount.coerceAtMost(100) * 3.8)
                        playPopTone(baseFreq, durationMs = 58)
                    }
                }
            }
        }
    }

    private fun vibrateForClick(clickCount: Int) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                when (clickCount) {
                    100, 101 -> {
                        val timings = longArrayOf(0, 55, 45, 75, 45, 110)
                        val amps = intArrayOf(0, 180, 0, 220, 0, 255)
                        vib.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
                    }
                    else -> {
                        val duration = when {
                            clickCount >= 80 -> 38L
                            clickCount >= 50 -> 30L
                            else -> 22L
                        }
                        val amplitude = (90 + clickCount.coerceAtMost(100) * 1.4f).toInt().coerceIn(70, 235)
                        vib.vibrate(VibrationEffect.createOneShot(duration, amplitude))
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(if (clickCount >= 100) 140L else 28L)
            }
        } catch (_: Throwable) {
            // Silently ignore devices that block vibration
        }
    }

    private fun playPopTone(freqHz: Double, durationMs: Int) {
        try {
            val sampleRate = 22050
            val numSamples = (sampleRate * durationMs) / 1000
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 48.0)
                val sweepFreq = freqHz * (1.0 + 0.45 * exp(-t * 60.0))
                val sample = sin(2.0 * PI * sweepFreq * t) * env * 0.35
                buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            writeAudio(buffer, sampleRate)
        } catch (_: Throwable) {
            // Ignore audio playback errors on headless environments
        }
    }

    private fun playChord(notesHz: DoubleArray, stepMs: Int) {
        try {
            val sampleRate = 22050
            val stepSamples = (sampleRate * stepMs) / 1000
            val tailSamples = (sampleRate * 260) / 1000
            val totalSamples = stepSamples * notesHz.size + tailSamples
            val buffer = ShortArray(totalSamples)

            notesHz.forEachIndexed { idx, freq ->
                val start = idx * stepSamples
                val noteLen = totalSamples - start
                for (i in 0 until noteLen) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * 5.2)
                    val value = sin(2.0 * PI * freq * t) * env * 0.22
                    val mixed = buffer[start + i] + (value * Short.MAX_VALUE).toInt()
                    buffer[start + i] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            writeAudio(buffer, sampleRate)
        } catch (_: Throwable) {
            // Ignore audio playback errors
        }
    }

    private fun writeAudio(samples: ShortArray, sampleRate: Int) {
        val byteBufferSize = samples.size * 2
        val track = AudioTrack.Builder()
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
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(byteBufferSize)
            .build()

        track.write(samples, 0, samples.size)
        track.play()
        val sleepMs = ((samples.size.toLong() * 1000L) / sampleRate) + 40L
        Thread.sleep(sleepMs)
        track.stop()
        track.release()
    }

    fun release() {
        scope.cancel()
    }
}
