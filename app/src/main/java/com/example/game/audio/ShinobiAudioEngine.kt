package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.game.model.AudioSettings
import kotlinx.coroutines.*
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class SfxType {
    MENU_CLICK,
    JUMP,
    DASH,
    ATTACK_SWING,
    HIT_LIGHT,
    HIT_HEAVY,
    GUARD_BLOCK,
    CHAKRA_PULSE,
    JUTSU_CAST,
    ULTIMATE_BOOM,
    AWAKENING_ROAR,
    SUBSTITUTION_POOF,
    PROP_SHATTER,
    VICTORY_FANFARE,
    DEFEAT_TONE
}

enum class BgmMode {
    NONE,
    MENU,
    KONOHA,
    BATTLE,
    CINEMATIC
}

class ShinobiAudioEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile private var settings = AudioSettings()
    @Volatile private var currentBgm = BgmMode.NONE
    private var bgmJob: Job? = null

    fun updateSettings(newSettings: AudioSettings) {
        val prevMode = currentBgm
        settings = newSettings
        if (newSettings.muted || newSettings.masterVolume <= 0.01f || newSettings.musicVolume <= 0.01f) {
            stopBgmInternal()
        } else if (prevMode != BgmMode.NONE && bgmJob == null) {
            setBgmMode(prevMode)
        }
    }

    fun setBgmMode(mode: BgmMode) {
        if (currentBgm == mode && bgmJob?.isActive == true) return
        currentBgm = mode
        stopBgmInternal()
        if (mode == BgmMode.NONE) return
        if (settings.muted || settings.masterVolume <= 0.01f || settings.musicVolume <= 0.01f) return

        bgmJob = scope.launch {
            runBgmLoop(mode)
        }
    }

    private fun stopBgmInternal() {
        bgmJob?.cancel()
        bgmJob = null
    }

    fun playSfx(type: SfxType, voicePitchHz: Float = 200f) {
        val s = settings
        if (s.muted || s.masterVolume <= 0.01f || s.sfxVolume <= 0.01f) return
        val gain = (s.masterVolume * s.sfxVolume).coerceIn(0f, 1f)
        val voiceGain = (s.masterVolume * s.voiceVolume).coerceIn(0f, 1f)

        scope.launch {
            when (type) {
                SfxType.MENU_CLICK -> playTone(680f, 920f, 0.06f, gain * 0.35f, wave = 0)
                SfxType.JUMP -> playTone(220f, 480f, 0.14f, gain * 0.45f, wave = 0)
                SfxType.DASH -> playNoiseSweep(0.14f, gain * 0.42f, pitch = 380f)
                SfxType.ATTACK_SWING -> playNoiseSweep(0.10f, gain * 0.40f, pitch = 520f)
                SfxType.HIT_LIGHT -> playImpact(160f, 0.11f, gain * 0.65f)
                SfxType.HIT_HEAVY -> playImpact(95f, 0.22f, gain * 0.85f)
                SfxType.GUARD_BLOCK -> playTone(980f, 420f, 0.13f, gain * 0.55f, wave = 1)
                SfxType.CHAKRA_PULSE -> playTone(240f, 440f, 0.20f, gain * 0.35f, wave = 0)
                SfxType.JUTSU_CAST -> {
                    playTone(voicePitchHz, voicePitchHz * 1.28f, 0.18f, voiceGain * 0.48f, wave = 1)
                    playNoiseSweep(0.28f, gain * 0.55f, pitch = 620f)
                }
                SfxType.ULTIMATE_BOOM -> {
                    playTone(voicePitchHz * 0.95f, voicePitchHz * 1.55f, 0.35f, voiceGain * 0.55f, wave = 1)
                    playImpact(68f, 0.55f, gain * 0.9f)
                }
                SfxType.AWAKENING_ROAR -> {
                    playTone(voicePitchHz * 0.85f, voicePitchHz * 1.8f, 0.42f, voiceGain * 0.55f, wave = 2)
                }
                SfxType.SUBSTITUTION_POOF -> playNoiseSweep(0.16f, gain * 0.5f, pitch = 290f)
                SfxType.PROP_SHATTER -> playImpact(115f, 0.25f, gain * 0.65f)
                SfxType.VICTORY_FANFARE -> {
                    playTone(523.25f, 523.25f, 0.14f, gain * 0.5f, wave = 1)
                    delay(120)
                    playTone(659.25f, 659.25f, 0.14f, gain * 0.5f, wave = 1)
                    delay(120)
                    playTone(783.99f, 1046.5f, 0.32f, gain * 0.55f, wave = 1)
                }
                SfxType.DEFEAT_TONE -> {
                    playTone(392f, 330f, 0.22f, gain * 0.45f, wave = 0)
                    delay(180)
                    playTone(293f, 220f, 0.36f, gain * 0.45f, wave = 0)
                }
            }
        }
    }

    private suspend fun runBgmLoop(mode: BgmMode) {
        val sampleRate = 22050
        val stepSamples = (sampleRate * 0.24f).toInt()
        val buf = ShortArray(stepSamples)
        val track = createTrack(sampleRate, stepSamples * 2) ?: return
        try {
            track.play()
            var step = 0
            // Original pentatonic / anime shinobi modal patterns
            val notes = when (mode) {
                BgmMode.BATTLE -> floatArrayOf(146.83f, 174.61f, 196.00f, 220.00f, 261.63f, 220.00f, 196.00f, 174.61f)
                BgmMode.CINEMATIC -> floatArrayOf(196.00f, 220.00f, 261.63f, 293.66f, 329.63f, 293.66f, 261.63f, 220.00f)
                BgmMode.KONOHA -> floatArrayOf(261.63f, 293.66f, 329.63f, 392.00f, 440.00f, 392.00f, 329.63f, 293.66f)
                else -> floatArrayOf(220.00f, 261.63f, 293.66f, 329.63f, 392.00f, 329.63f, 293.66f, 261.63f)
            }
            var phase = 0.0
            while (currentCoroutineContext().isActive) {
                val s = settings
                if (s.muted || s.masterVolume <= 0.01f || s.musicVolume <= 0.01f) {
                    delay(120)
                    continue
                }
                val vol = (s.masterVolume * s.musicVolume * 0.18f).coerceIn(0f, 0.35f)
                val freq = notes[step % notes.size]
                val isDrumBeat = (mode == BgmMode.BATTLE) && (step % 2 == 0)
                for (i in 0 until stepSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * if (mode == BgmMode.BATTLE) 5.5 else 3.2)
                    phase += 2.0 * PI * freq / sampleRate
                    var sample = sin(phase) * 0.65 + sin(phase * 2.0) * 0.25
                    if (isDrumBeat && t < 0.09) {
                        val drumEnv = exp(-t * 32.0)
                        sample += sin(2.0 * PI * (95.0 - t * 400.0) * t) * drumEnv * 0.9
                    }
                    buf[i] = ((sample * env * vol) * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                track.write(buf, 0, buf.size)
                step++
            }
        } catch (_: Throwable) {
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    private fun playTone(fStart: Float, fEnd: Float, durationSec: Float, gain: Float, wave: Int) {
        val sampleRate = 22050
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(256)
        val buf = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val u = i.toFloat() / count
            val f = fStart + (fEnd - fStart) * u
            phase += 2.0 * PI * f / sampleRate
            val env = (1f - u)
            val raw = when (wave) {
                1 -> if (sin(phase) >= 0) 0.5 else -0.5 // crisp synth square-lite
                2 -> ((phase / PI) % 2.0 - 1.0) * 0.65  // sawtooth roar
                else -> sin(phase)
            }
            buf[i] = ((raw * env * gain * 0.45f) * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeOneShot(sampleRate, buf)
    }

    private fun playImpact(baseFreq: Float, durationSec: Float, gain: Float) {
        val sampleRate = 22050
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(256)
        val buf = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val u = i.toFloat() / count
            val f = baseFreq * (1f - u * 0.65f)
            phase += 2.0 * PI * f / sampleRate
            val env = exp((-u * 6.0f).toDouble())
            val noise = (Random.nextFloat() * 2f - 1f) * 0.45f * (1f - u)
            val valf = (sin(phase) * 0.8 + noise) * env * gain * 0.65
            buf[i] = (valf * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeOneShot(sampleRate, buf)
    }

    private fun playNoiseSweep(durationSec: Float, gain: Float, pitch: Float) {
        val sampleRate = 22050
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(256)
        val buf = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val u = i.toFloat() / count
            phase += 2.0 * PI * (pitch * (1f - u * 0.4f)) / sampleRate
            val env = sin(u * PI)
            val n = (Random.nextFloat() * 2f - 1f) * 0.55 + sin(phase) * 0.35
            buf[i] = ((n * env * gain * 0.5) * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        writeOneShot(sampleRate, buf)
    }

    private fun writeOneShot(sampleRate: Int, buf: ShortArray) {
        val track = createTrack(sampleRate, buf.size * 2) ?: return
        try {
            track.play()
            track.write(buf, 0, buf.size)
            Thread.sleep(((buf.size * 1000L) / sampleRate) + 30L)
        } catch (_: Throwable) {
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    private fun createTrack(sampleRate: Int, bufferBytes: Int): AudioTrack? {
        val minBytes = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBytes <= 0) return null
        return runCatching {
            AudioTrack.Builder()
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
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(maxOf(minBytes, bufferBytes))
                .build()
        }.getOrNull()
    }

    fun release() {
        stopBgmInternal()
        scope.cancel()
    }
}
