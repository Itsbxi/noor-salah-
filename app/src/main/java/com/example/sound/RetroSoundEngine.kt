package com.example.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.abs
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
 * Low-latency cute retro game sound engine backed by Android SoundPool + generated WAV files
 * using USAGE_MEDIA so sounds play reliably even when system "Touch Sounds" are disabled.
 * Falls back cleanly to streaming AudioTrack (USAGE_MEDIA) if a sound is not yet loaded.
 */
class RetroSoundEngine(private val context: Context? = null) {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val soundPool: SoundPool? = context?.let {
        SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .build()
    }

    private val soundIds = ConcurrentHashMap<String, Int>()
    private val loadedIds = ConcurrentHashMap.newKeySet<Int>()

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var volume: Float = 0.85f

    @Volatile
    var pack: SoundPack = SoundPack.CHIPTUNE
        set(value) {
            if (field != value) {
                field = value
                preloadPackAsync(value)
            }
        }

    init {
        soundPool?.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) loadedIds.add(sampleId)
        }
        preloadPackAsync(pack)
    }

    private fun key(p: SoundPack, sfx: RetroSfx) = "${p.id}_${sfx.name.lowercase()}"

    private fun preloadPackAsync(targetPack: SoundPack) {
        val ctx = context ?: return
        val pool = soundPool ?: return
        scope.launch {
            runCatching {
                val dir = File(ctx.cacheDir, "retro_sfx_v2")
                if (!dir.exists()) dir.mkdirs()
                for (sfx in RetroSfx.entries) {
                    val k = key(targetPack, sfx)
                    if (soundIds.containsKey(k)) continue
                    val wavFile = File(dir, "$k.wav")
                    if (!wavFile.exists() || wavFile.length() < 64L) {
                        val pcm = synthesize(sfx, targetPack, masterVol = 0.92f)
                        writeWavFile(wavFile, pcm, sampleRate)
                    }
                    val id = pool.load(wavFile.absolutePath, 1)
                    if (id != 0) soundIds[k] = id
                }
            }.onFailure { err ->
                Log.w("RetroSoundEngine", "Preload failed: ${err.message}")
            }
        }
    }

    fun play(sfx: RetroSfx, force: Boolean = false) {
        if (!force && (!enabled || volume <= 0.01f)) return
        val activePack = pack
        val vol = volume.coerceIn(0.08f, 1f)
        val pool = soundPool
        val sid = soundIds[key(activePack, sfx)]

        if (pool != null && sid != null && loadedIds.contains(sid)) {
            val streamId = pool.play(sid, vol, vol, 1, 0, 1.0f)
            if (streamId != 0) return
        }

        // Immediate fallback (and triggers SoundPool caching for future taps)
        preloadPackAsync(activePack)
        scope.launch {
            runCatching {
                val pcm = synthesize(sfx, activePack, vol)
                playPcmStream(pcm)
            }.onFailure { err ->
                Log.w("RetroSoundEngine", "AudioTrack playback failed: ${err.message}")
            }
        }
    }

    /**
     * Plays a warm, serene Maqam-inspired harmonic chime for Azan notifications and previews.
     */
    fun playAzanChime(style: String, vol: Float = 0.85f) {
        scope.launch {
            runCatching {
                val notes = when (style) {
                    "takbir" -> listOf(
                        Note(293.66, 0.30, 0.65),
                        Note(349.23, 0.34, 0.72),
                        Note(440.00, 0.60, 0.78),
                    )
                    "bell" -> listOf(
                        Note(523.25, 0.38, 0.68),
                        Note(659.25, 0.50, 0.62),
                    )
                    else -> listOf(
                        Note(293.66, 0.34, 0.62),
                        Note(311.13, 0.30, 0.60),
                        Note(369.99, 0.38, 0.68),
                        Note(392.00, 0.34, 0.68),
                        Note(440.00, 0.78, 0.76),
                    )
                }
                val pcm = renderNotes(notes, Waveform.BELL, vol.coerceIn(0.15f, 1f))
                playPcmStream(pcm)
            }.onFailure { err ->
                Log.w("RetroSoundEngine", "Azan chime failed: ${err.message}")
            }
        }
    }

    private data class Note(
        val startFreq: Double,
        val durationSec: Double,
        val gain: Double = 0.75,
        val endFreq: Double = startFreq,
        val gapSec: Double = 0.015,
    )

    private enum class Waveform { TRIANGLE, SOFT_SQUARE, SINE_BUBBLE, BELL }

    private fun synthesize(sfx: RetroSfx, pack: SoundPack, masterVol: Float): ShortArray {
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
                listOf(Note(380.0, 0.075, 0.85, endFreq = 820.0))
            } else {
                listOf(Note(540.0 * pitchScale, 0.070, 0.80, endFreq = 860.0 * pitchScale))
            }

            RetroSfx.TAB -> listOf(
                Note(460.0 * pitchScale, 0.055, 0.70, endFreq = 540.0 * pitchScale, gapSec = 0.020),
                Note(680.0 * pitchScale, 0.072, 0.76, endFreq = 760.0 * pitchScale),
            )

            RetroSfx.TOGGLE_ON -> listOf(
                Note(523.25 * pitchScale, 0.068, 0.74, gapSec = 0.014),
                Note(783.99 * pitchScale, 0.110, 0.84, endFreq = 840.0 * pitchScale),
            )

            RetroSfx.TOGGLE_OFF -> listOf(
                Note(659.25 * pitchScale, 0.068, 0.72, gapSec = 0.014),
                Note(440.00 * pitchScale, 0.105, 0.70, endFreq = 370.0 * pitchScale),
            )

            RetroSfx.PRAYER_CHECK -> listOf(
                Note(523.25 * pitchScale, 0.078, 0.78, gapSec = 0.010),
                Note(659.25 * pitchScale, 0.078, 0.80, gapSec = 0.010),
                Note(783.99 * pitchScale, 0.078, 0.82, gapSec = 0.010),
                Note(1046.50 * pitchScale, 0.220, 0.88),
            )

            RetroSfx.ALL_COMPLETE -> listOf(
                Note(523.25 * pitchScale, 0.090, 0.78, gapSec = 0.014),
                Note(659.25 * pitchScale, 0.090, 0.80, gapSec = 0.014),
                Note(783.99 * pitchScale, 0.090, 0.82, gapSec = 0.014),
                Note(987.77 * pitchScale, 0.100, 0.85, gapSec = 0.016),
                Note(1046.50 * pitchScale, 0.360, 0.90),
            )

            RetroSfx.PLAY_PAUSE -> listOf(
                Note(587.33 * pitchScale, 0.064, 0.78, endFreq = 780.0 * pitchScale),
            )

            RetroSfx.QIBLA_LOCK -> listOf(
                Note(783.99 * pitchScale, 0.100, 0.76, gapSec = 0.018),
                Note(1046.50 * pitchScale, 0.120, 0.82, gapSec = 0.018),
                Note(1318.51 * pitchScale, 0.280, 0.86),
            )

            RetroSfx.THEME_CHANGE -> listOf(
                Note(523.25 * pitchScale, 0.055, 0.65, gapSec = 0.008),
                Note(659.25 * pitchScale, 0.055, 0.68, gapSec = 0.008),
                Note(783.99 * pitchScale, 0.055, 0.72, gapSec = 0.008),
                Note(987.77 * pitchScale, 0.055, 0.75, gapSec = 0.008),
                Note(1174.66 * pitchScale, 0.180, 0.80),
            )

            RetroSfx.DOWNLOAD_DONE -> listOf(
                Note(587.33 * pitchScale, 0.075, 0.78, gapSec = 0.012),
                Note(880.00 * pitchScale, 0.075, 0.82, gapSec = 0.012),
                Note(1174.66 * pitchScale, 0.220, 0.88),
            )
        }

        val effectiveWave = if (sfx == RetroSfx.THEME_CHANGE || sfx == RetroSfx.QIBLA_LOCK) {
            if (pack == SoundPack.CHIPTUNE) Waveform.SOFT_SQUARE else wave
        } else {
            wave
        }
        return renderNotes(notes, effectiveWave, masterVol)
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
                        val tri = 4.0 * abs(norm - 0.5) - 1.0
                        tri * 0.65 + sin(phase) * 0.35
                    }
                    Waveform.SOFT_SQUARE -> {
                        sin(phase) * 0.72 + sin(phase * 3.0) * 0.18 + sin(phase * 2.0) * 0.10
                    }
                    Waveform.SINE_BUBBLE -> {
                        sin(phase) * 0.90 + sin(phase * 2.0) * 0.10
                    }
                    Waveform.BELL -> {
                        sin(phase) * 0.68 + sin(phase * 2.0) * 0.22 + sin(phase * 3.0) * 0.10
                    }
                }

                val attackSamples = (sampleRate * 0.004).toInt().coerceAtLeast(1)
                val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val decayRate = if (waveform == Waveform.BELL) 3.4 else 3.8
                val envelope = attack * exp(-decayRate * t) * (1.0 - t * 0.12)

                val value = (rawSample * envelope * note.gain * masterVol * 29000.0)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                buffer[cursor++] = value.toShort()
            }
            cursor += (note.gapSec * sampleRate).toInt()
        }
        return buffer
    }

    private fun playPcmStream(pcm: ShortArray) {
        val dataBytes = pcm.size * 2
        if (dataBytes <= 0) return
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minBuf * 2, dataBytes))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        try {
            track.setVolume(1.0f)
            track.play()
            track.write(pcm, 0, pcm.size)
            val durationMs = ((pcm.size.toDouble() / sampleRate) * 1000.0).toLong() + 120L
            Thread.sleep(durationMs)
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    private fun writeWavFile(file: File, pcm: ShortArray, sampleRate: Int) {
        val dataSize = pcm.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1) // PCM
            putShort(1) // Mono
            putInt(sampleRate)
            putInt(sampleRate * 2)
            putShort(2)
            putShort(16)
            put("data".toByteArray())
            putInt(dataSize)
        }.array()

        val pcmBytes = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN).apply {
            for (s in pcm) putShort(s)
        }.array()

        FileOutputStream(file).use { out ->
            out.write(header)
            out.write(pcmBytes)
        }
    }
}
