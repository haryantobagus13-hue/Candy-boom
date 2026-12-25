package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

/**
 * Pure Kotlin PCM audio synthesizer for Candy Boom.
 * Produces cheerful marimba background music and punchy match-3 SFX with zero external audio files.
 */
class CandySoundEngine {

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var bgmJob: Job? = null

    @Volatile var musicEnabled: Boolean = true
    @Volatile var sfxEnabled: Boolean = true
    @Volatile private var isAppResumed: Boolean = true

    // Cheerful C-major pentatonic candy melody (frequency in Hz, duration in ms)
    private val bgmMelody: List<Pair<Double, Int>> = listOf(
        523.25 to 170, 659.25 to 170, 783.99 to 170, 1046.50 to 260,
        880.00 to 170, 783.99 to 170, 659.25 to 260, 0.0 to 110,
        587.33 to 170, 739.99 to 170, 880.00 to 170, 987.77 to 260,
        783.99 to 170, 659.25 to 170, 523.25 to 300, 0.0 to 140,
        659.25 to 160, 783.99 to 160, 880.00 to 160, 1046.50 to 250,
        1174.66 to 170, 1046.50 to 170, 880.00 to 250, 783.99 to 170,
        698.46 to 170, 659.25 to 170, 587.33 to 170, 659.25 to 170,
        523.25 to 360, 0.0 to 220,
    )

    private val bgmBass: List<Double> = listOf(
        130.81, 164.81, 196.00, 164.81,
        146.83, 196.00, 130.81, 196.00,
    )

    fun startMusicIfAllowed() {
        isAppResumed = true
        if (!musicEnabled) {
            stopMusicLoop()
            return
        }
        if (bgmJob?.isActive == true) return
        bgmJob = scope.launch {
            var noteIndex = 0
            while (isActive && musicEnabled && isAppResumed) {
                val (freq, durMs) = bgmMelody[noteIndex % bgmMelody.size]
                val bassFreq = bgmBass[(noteIndex / 4) % bgmBass.size]
                if (freq > 0.0) {
                    playDualTone(
                        freq1 = freq,
                        amp1 = 0.085,
                        freq2 = bassFreq,
                        amp2 = 0.045,
                        durationMs = durMs + 60,
                        softMarimba = true,
                    )
                }
                noteIndex++
                delay(durMs.toLong())
            }
        }
    }

    fun onPause() {
        isAppResumed = false
        stopMusicLoop()
    }

    fun onResume() {
        isAppResumed = true
        if (musicEnabled) startMusicIfAllowed()
    }

    fun updateMusicEnabled(enabled: Boolean) {
        musicEnabled = enabled
        if (enabled && isAppResumed) startMusicIfAllowed() else stopMusicLoop()
    }

    private fun stopMusicLoop() {
        bgmJob?.cancel()
        bgmJob = null
    }

    fun playButtonPop() {
        if (!sfxEnabled) return
        scope.launch { playSweep(520.0, 880.0, 85, 0.16) }
    }

    fun playSwap() {
        if (!sfxEnabled) return
        scope.launch { playSweep(380.0, 620.0, 90, 0.14) }
    }

    fun playInvalidSwap() {
        if (!sfxEnabled) return
        scope.launch {
            playSweep(280.0, 190.0, 120, 0.18)
            delay(90)
            playSweep(230.0, 160.0, 130, 0.16)
        }
    }

    fun playMatchPop(combo: Int) {
        if (!sfxEnabled) return
        val semitones = ((combo - 1).coerceIn(0, 10)) * 1.5
        val baseFreq = 523.25 * 2.0.pow(semitones / 12.0)
        scope.launch {
            playTone(baseFreq, 130, 0.22, harmonic = true)
            delay(45)
            playTone(baseFreq * 1.25, 160, 0.20, harmonic = true)
        }
    }

    fun playSpecialBlast() {
        if (!sfxEnabled) return
        scope.launch {
            playSweep(980.0, 180.0, 260, 0.26)
            playTone(1318.5, 190, 0.16, harmonic = true)
        }
    }

    fun playRainbowBoom() {
        if (!sfxEnabled) return
        scope.launch {
            val chord = listOf(523.25, 659.25, 783.99, 1046.50, 1318.51, 1567.98)
            chord.forEach { f ->
                playTone(f, 140, 0.15, harmonic = true)
                delay(42)
            }
        }
    }

    fun playVictory() {
        if (!sfxEnabled) return
        scope.launch {
            val fanfare = listOf(523.25 to 120, 659.25 to 120, 783.99 to 120, 1046.50 to 360)
            for ((f, d) in fanfare) {
                playTone(f, d, 0.24, harmonic = true)
                delay((d * 0.85).toLong())
            }
        }
    }

    fun playDefeat() {
        if (!sfxEnabled) return
        scope.launch {
            val notes = listOf(392.0 to 160, 349.23 to 160, 311.13 to 240)
            for ((f, d) in notes) {
                playTone(f, d, 0.18, harmonic = false)
                delay((d * 0.9).toLong())
            }
        }
    }

    fun playCoinChime() {
        if (!sfxEnabled) return
        scope.launch {
            playTone(987.77, 90, 0.20, harmonic = true)
            delay(55)
            playTone(1318.51, 190, 0.22, harmonic = true)
        }
    }

    fun playIceCrack() {
        if (!sfxEnabled) return
        scope.launch {
            playSweep(1850.0, 620.0, 95, 0.19)
            delay(30)
            playTone(2150.0, 65, 0.14, harmonic = true)
        }
    }

    fun playTick() {
        if (!sfxEnabled) return
        scope.launch {
            playTone(920.0, 45, 0.14, harmonic = false)
        }
    }

    private fun playTone(freq: Double, durationMs: Int, amplitude: Double, harmonic: Boolean) {
        val samples = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
        val buffer = ShortArray(samples)
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 9.0) * (i.toDouble() / (sampleRate * 0.008)).coerceAtMost(1.0)
            var s = sin(2.0 * PI * freq * t)
            if (harmonic) {
                s = 0.72 * s + 0.28 * sin(2.0 * PI * freq * 2.0 * t)
            }
            buffer[i] = (s * env * amplitude * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writePcm(buffer)
    }

    private fun playDualTone(
        freq1: Double,
        amp1: Double,
        freq2: Double,
        amp2: Double,
        durationMs: Int,
        softMarimba: Boolean,
    ) {
        val samples = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
        val buffer = ShortArray(samples)
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val attack = (i.toDouble() / (sampleRate * 0.012)).coerceAtMost(1.0)
            val env1 = exp(-t * if (softMarimba) 8.5 else 6.0) * attack
            val env2 = exp(-t * 4.5) * attack
            val lead = 0.8 * sin(2.0 * PI * freq1 * t) + 0.2 * sin(2.0 * PI * freq1 * 2.0 * t)
            val bass = sin(2.0 * PI * freq2 * t)
            val mixed = lead * env1 * amp1 + bass * env2 * amp2
            buffer[i] = (mixed * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writePcm(buffer)
    }

    private fun playSweep(startFreq: Double, endFreq: Double, durationMs: Int, amplitude: Double) {
        val samples = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
        val buffer = ShortArray(samples)
        var phase = 0.0
        for (i in 0 until samples) {
            val progress = i.toDouble() / samples
            val freq = startFreq + (endFreq - startFreq) * progress
            phase += 2.0 * PI * freq / sampleRate
            val env = (1.0 - progress) * (i.toDouble() / (sampleRate * 0.006)).coerceAtMost(1.0)
            buffer[i] = (sin(phase) * env * amplitude * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writePcm(buffer)
    }

    private fun writePcm(buffer: ShortArray) {
        var track: AudioTrack? = null
        try {
            track = AudioTrack.Builder()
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
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep((buffer.size * 1000L / sampleRate) + 25L)
        } catch (_: Exception) {
            // Silently ignore if audio device unavailable (e.g., headless preview)
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        stopMusicLoop()
        scope.cancel()
    }
}
