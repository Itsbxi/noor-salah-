package com.example.sound

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundPack(val id: String, val displayName: String, val subtitle: String) {
    CHIPTUNE("chiptune", "Cozy Chiptune", "Warm 8-bit game bloops & sparkles"),
    MUSIC_BOX("music_box", "Pastel Music Box", "Soft crystalline tinkles & bells"),
    BUBBLE("bubble", "Bubble Pop", "Cute bouncy water-drop plinks");

    companion object {
        fun fromId(id: String): SoundPack = entries.firstOrNull { it.id == id } ?: CHIPTUNE
    }
}

enum class RetroSfx(val label: String) {
    TAP("Pop Tap"),
    TAB("Tab Chirp"),
    TOGGLE_ON("Sparkle On"),
    TOGGLE_OFF("Boop Off"),
    PRAYER_CHECK("Prayer Coin"),
    ALL_COMPLETE("5/5 Fanfare"),
    PLAY_PAUSE("Click"),
    QIBLA_LOCK("Qibla Chime"),
    THEME_CHANGE("Harp Swish"),
    DOWNLOAD_DONE("Item Got"),
}

/**
 * Pure Kotlin synthesizer for cute, cozy retro game sound effects.
 * Plays crisp low-latency PCM buffers via AudioTrack with zero external audio files.
 */
class RetroSoundEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var volume: Float = 0.65f

    @Volatile
    var pack: SoundPack = SoundPack.CHIPTUNE

    fun play(sfx: RetroSfx, force: Boolean = false) {
        if (!force && (!enabled || volume <= 0.01f)) return
        val activePack = pack
        val vol = volume.coerceIn(0.05f, 1f)
        scope.launch {
            runCatching {
                val pcm = synthesize(sfx, activePack, vol)
                playPcm(pcm)
            }
        }
    }

    /**
     * Plays a gentle, serene Maqam-inspired harmonic chime for Azan notification preview.
     */
    fun playAzanChime(style: String, vol: Float = 0.75f) {
        scope.launch {
            runCatching {
                val notes = when (style) {
                    "takbir" -> listOf(
                        Note(293.66, 0.28, 0.35), // D4
                        Note(349.23, 0.30, 0.40), // F4
                        Note(440.00, 0.55, 0.45), // A4
                    )
                    "bell" -> listOf(
                        Note(523.25, 0.35, 0.35),
                        Note(659.25, 0.45, 0.32),
                    )
                    else -> listOf(
                        // Serene Hijaz-inspired phrase: D4 - Eb4 - F#4 - G4 - A4
                        Note(293.66, 0.32, 0.34),
                        Note(311.13, 0.28, 0.32),
                        Note(369.99, 0.36, 0.36),
                        Note(392.00, 0.32, 0.36),
                        Note(440.00, 0.70, 0.40),
                    )
                }
                val pcm = renderNotes(notes, Waveform.BELL, vol.coerceIn(0.1f, 1f))
                playPcm(pcm)
            }
        }
    }

    private data class Note(
        val startFreq: Double,
        val durationSec: Double,
        val gain: Double = 0.45,
        val endFreq: Double = startFreq,
        val gapSec: Double = 0.015,
    )

    private enum class Waveform { TRIANGLE, SOFT_SQUARE, SINE_BUBBLE, BELL }

    private fun synthesize(sfx: RetroSfx, pack: SoundPack, vol: Float): ShortArray {
        val wave = when (pack) {
            SoundPack.CHIPTUNE -> Waveform.TRIANGLE
            SoundPack.MUSIC_BOX -> Waveform.BELL
            SoundPack.BUBBLE -> Waveform.SINE_BUBBLE
        }
        val pitchScale = when (pack) {
            SoundPack.CHIPTUNE -> 1.0
            SoundPack.MUSIC_BOX -> 1.32
            SoundPack.BUBBLE -> 0.92
        }

        val notes = when (sfx) {
            RetroSfx.TAP -> if (pack == SoundPack.BUBBLE) {
                listOf(Note(380.0, 0.058, 0.48, endFreq = 760.0))
            } else {
                listOf(Note(520.0 * pitchScale, 0.052, 0.38, endFreq = 780.0 * pitchScale))
            }

            RetroSfx.TAB -> listOf(
                Note(440.0 * pitchScale, 0.042, 0.30, endFreq = 520.0 * pitchScale, gapSec = 0.018),
                Note(660.0 * pitchScale, 0.055, 0.32, endFreq = 720.0 * pitchScale),
            )

            RetroSfx.TOGGLE_ON -> listOf(
                Note(523.25 * pitchScale, 0.055, 0.34, gapSec = 0.012),
                Note(783.99 * pitchScale, 0.088, 0.38, endFreq = 830.0 * pitchScale),
            )

            RetroSfx.TOGGLE_OFF -> listOf(
                Note(659.25 * pitchScale, 0.055, 0.32, gapSec = 0.012),
                Note(440.00 * pitchScale, 0.085, 0.30, endFreq = 390.0 * pitchScale),
            )

            RetroSfx.PRAYER_CHECK -> listOf(
                // Classic cute retro coin / sparkle arpeggio
                Note(523.25 * pitchScale, 0.068, 0.36, gapSec = 0.008),
                Note(659.25 * pitchScale, 0.068, 0.38, gapSec = 0.008),
                Note(783.99 * pitchScale, 0.068, 0.38, gapSec = 0.008),
                Note(1046.50 * pitchScale, 0.19, 0.42),
            )

            RetroSfx.ALL_COMPLETE -> listOf(
                // Joyful 5/5 daily level-up fanfare
                Note(523.25 * pitchScale, 0.08, 0.36, gapSec = 0.012),
                Note(659.25 * pitchScale, 0.08, 0.36, gapSec = 0.012),
                Note(783.99 * pitchScale, 0.08, 0.38, gapSec = 0.012),
                Note(987.77 * pitchScale, 0.09, 0.40, gapSec = 0.015),
                Note(1046.50 * pitchScale, 0.32, 0.45),
            )

            RetroSfx.PLAY_PAUSE -> listOf(
                Note(587.33 * pitchScale, 0.048, 0.36, endFreq = 740.0 * pitchScale),
            )

            RetroSfx.QIBLA_LOCK -> listOf(
                Note(783.99 * pitchScale, 0.09, 0.34, gapSec = 0.015),
                Note(1046.50 * pitchScale, 0.11, 0.38, gapSec = 0.015),
                Note(1318.51 * pitchScale, 0.24, 0.40),
            )

            RetroSfx.THEME_CHANGE -> listOf(
                Note(523.25 * pitchScale, 0.045, 0.26, gapSec = 0.006),
                Note(659.25 * pitchScale, 0.045, 0.28, gapSec = 0.006),
                Note(783.99 * pitchScale, 0.045, 0.30, gapSec = 0.006),
                Note(987.77 * pitchScale, 0.045, 0.32, gapSec = 0.006),
                Note(1174.66 * pitchScale, 0.14, 0.34),
            )

            RetroSfx.DOWNLOAD_DONE -> listOf(
                Note(587.33 * pitchScale, 0.065, 0.35, gapSec = 0.01),
                Note(880.00 * pitchScale, 0.065, 0.38, gapSec = 0.01),
                Note(1174.66 * pitchScale, 0.18, 0.42),
            )
        }

        val effectiveWave = if (sfx == RetroSfx.THEME_CHANGE || sfx == RetroSfx.QIBLA_LOCK) {
            if (pack == SoundPack.CHIPTUNE) Waveform.SOFT_SQUARE else wave
        } else {
            wave
        }
        return renderNotes(notes, effectiveWave, vol)
    }

    private fun renderNotes(notes: List<Note>, waveform: Waveform, masterVol: Float): ShortArray {
        val totalSamples = notes.sumOf { ((it.durationSec + it.gapSec) * sampleRate).toInt() }
        val buffer = ShortArray(totalSamples.coerceAtLeast(1))
        var cursor = 0

        for (note in notes) {
            val count = (note.durationSec * sampleRate).toInt()
            var phase = 0.0
            for (i in 0 until count) {
                if (cursor >= buffer.size) break
                val t = i.toDouble() / count.coerceAtLeast(1)
                val freq = note.startFreq + (note.endFreq - note.startFreq) * t
                phase += (2.0 * PI * freq) / sampleRate

                val rawSample = when (waveform) {
                    Waveform.TRIANGLE -> {
                        val norm = (phase / (2.0 * PI)) % 1.0
                        val tri = 4.0 * kotlin.math.abs(norm - 0.5) - 1.0
                        // Mix a hint of sine for warmth
                        tri * 0.65 + sin(phase) * 0.35
                    }
                    Waveform.SOFT_SQUARE -> {
                        // Rounded cozy 8-bit square using 1st + 3rd harmonic
                        sin(phase) * 0.72 + sin(phase * 3.0) * 0.18 + sin(phase * 2.0) * 0.10
                    }
                    Waveform.SINE_BUBBLE -> {
                        sin(phase) * 0.90 + sin(phase * 2.0) * 0.10
                    }
                    Waveform.BELL -> {
                        sin(phase) * 0.68 + sin(phase * 2.0) * 0.22 + sin(phase * 3.0) * 0.10
                    }
                }

                // Soft attack (4ms) + natural cute exponential decay
                val attackSamples = (sampleRate * 0.004).toInt().coerceAtLeast(1)
                val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val decayRate = if (waveform == Waveform.BELL) 4.2 else 5.0
                val envelope = attack * exp(-decayRate * t) * (1.0 - t * 0.15)

                val value = (rawSample * envelope * note.gain * masterVol * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                buffer[cursor++] = value.toShort()
            }
            cursor += (note.gapSec * sampleRate).toInt()
        }
        return buffer
    }

    private fun playPcm(pcm: ShortArray) {
        val byteSize = pcm.size * 2
        if (byteSize <= 0) return
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
            .setBufferSizeInBytes(byteSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = ((pcm.size.toDouble() / sampleRate) * 1000.0).toLong() + 35L
            Thread.sleep(sleepMs)
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }
}
