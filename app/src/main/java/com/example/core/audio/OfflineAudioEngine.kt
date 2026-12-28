package com.example.core.audio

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
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * 100% offline synthesized audio & haptics engine.
 * Generates clean harmonic sine chimes for clicks, answers, achievements,
 * musical tones (for Audio Memory / Listen & Tap / Visual Audio Match),
 * and an optional subtle ambient harmonic pad. Zero external audio files needed.
 */
class OfflineAudioEngine(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile var soundEnabled: Boolean = true
    @Volatile var hapticsEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = false

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(VibratorManager::class.java)
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    fun playTap() {
        if (soundEnabled) playTone(520.0, 45, 0.14)
        if (hapticsEnabled) vibrate(12)
    }

    fun playCorrect() {
        if (soundEnabled) {
            scope.launch {
                playToneBlocking(523.25, 75, 0.20)
                playToneBlocking(659.25, 110, 0.22)
            }
        }
        if (hapticsEnabled) vibrate(22)
    }

    fun playIncorrect() {
        if (soundEnabled) {
            scope.launch {
                playToneBlocking(240.0, 95, 0.22)
                playToneBlocking(190.0, 130, 0.20)
            }
        }
        if (hapticsEnabled) vibrate(45)
    }

    fun playAchievement() {
        if (soundEnabled) {
            scope.launch {
                playToneBlocking(523.25, 90, 0.22)
                playToneBlocking(659.25, 90, 0.22)
                playToneBlocking(783.99, 110, 0.22)
                playToneBlocking(1046.50, 210, 0.25)
            }
        }
        if (hapticsEnabled) vibrate(60)
    }

    fun playGameOver() {
        if (soundEnabled) {
            scope.launch {
                playToneBlocking(392.0, 110, 0.20)
                playToneBlocking(329.63, 120, 0.20)
                playToneBlocking(261.63, 200, 0.18)
            }
        }
    }

    /** Plays a musical note frequency for audio-memory & pitch-matching games. */
    fun playNote(freqHz: Double, durationMs: Int = 260) {
        // Always play note for audio games if sound is enabled
        if (soundEnabled) {
            playTone(freqHz, durationMs, 0.28)
        }
    }

    fun updateMusic(enabled: Boolean) {
        musicEnabled = enabled
        if (enabled && musicJob?.isActive != true) {
            musicJob = scope.launch {
                val chordNotes = listOf(
                    listOf(220.0, 261.63, 329.63),
                    listOf(196.0, 246.94, 293.66),
                    listOf(174.61, 220.0, 261.63),
                    listOf(196.0, 246.94, 329.63),
                )
                var idx = 0
                while (isActive && musicEnabled) {
                    val chord = chordNotes[idx % chordNotes.size]
                    playChordBlocking(chord, 2200, 0.035)
                    idx++
                    delay(120)
                }
            }
        } else if (!enabled) {
            musicJob?.cancel()
            musicJob = null
        }
    }

    private fun vibrate(ms: Long) {
        try {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(ms)
            }
        } catch (_: Throwable) {
            // Safe no-op on devices without vibrator
        }
    }

    private fun playTone(freqHz: Double, durationMs: Int, volume: Double) {
        scope.launch { playToneBlocking(freqHz, durationMs, volume) }
    }

    private fun playToneBlocking(freqHz: Double, durationMs: Int, volume: Double) {
        try {
            val sampleRate = 22050
            val numSamples = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
            val samples = ShortArray(numSamples)
            val fadeSamples = (numSamples * 0.12).toInt().coerceAtLeast(1)
            for (i in 0 until numSamples) {
                val env = when {
                    i < fadeSamples -> i.toDouble() / fadeSamples
                    i > numSamples - fadeSamples -> (numSamples - i).toDouble() / fadeSamples
                    else -> 1.0
                }
                val s = sin(2.0 * PI * i * freqHz / sampleRate) * volume * env
                samples[i] = (s * Short.MAX_VALUE).toInt().coerceIn(-32768, 32767).toShort()
            }
            writeAudioSamples(sampleRate, samples)
        } catch (_: Throwable) {
            // Safe fallback if audio device unavailable (e.g., JVM test)
        }
    }

    private fun playChordBlocking(freqs: List<Double>, durationMs: Int, volume: Double) {
        try {
            val sampleRate = 16000
            val numSamples = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
            val samples = ShortArray(numSamples)
            val fadeSamples = (numSamples * 0.25).toInt().coerceAtLeast(1)
            for (i in 0 until numSamples) {
                val env = when {
                    i < fadeSamples -> i.toDouble() / fadeSamples
                    i > numSamples - fadeSamples -> (numSamples - i).toDouble() / fadeSamples
                    else -> 1.0
                }
                var sum = 0.0
                for (f in freqs) {
                    sum += sin(2.0 * PI * i * f / sampleRate)
                }
                val s = (sum / freqs.size) * volume * env
                samples[i] = (s * Short.MAX_VALUE).toInt().coerceIn(-32768, 32767).toShort()
            }
            writeAudioSamples(sampleRate, samples)
        } catch (_: Throwable) {
        }
    }

    private fun writeAudioSamples(sampleRate: Int, samples: ShortArray) {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(samples.size * 2)
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(samples, 0, samples.size)
        track.play()
        val waitMs = (samples.size * 1000L / sampleRate) + 30L
        Thread.sleep(waitMs)
        track.stop()
        track.release()
    }
}
