package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import com.example.data.local.OfflineAudioEntity
import com.example.data.local.QuranDao
import com.example.data.model.QuranReciter
import com.example.data.quran.ALL_SURAHS
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

data class AudioPlayerState(
    val activeSurahNumber: Int? = null,
    val activeSurahName: String = "",
    val activeReciter: QuranReciter = QuranReciter.ALAFASY,
    val isPlaying: Boolean = false,
    val isPreparing: Boolean = false,
    val isOfflineSource: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val repeatEnabled: Boolean = false,
    val errorMessage: String? = null,
    val downloadingProgress: Map<String, Float> = emptyMap(), // key = "reciterId:surahNumber"
)

/**
 * Real MediaPlayer + OkHttp offline downloader for authentic Quran Surah MP3 recitation.
 * Plays local downloaded MP3s seamlessly offline whenever available.
 */
class QuranAudioPlayer(
    private val context: Context,
    private val quranDao: QuranDao,
    private val okHttp: OkHttpClient,
    private val onDownloadFinished: () -> Unit,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var tickerJob: Job? = null

    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    fun audioUrl(reciter: QuranReciter, surahNumber: Int): String =
        "https://cdn.islamic.network/quran/audio-surah/128/${reciter.id}/$surahNumber.mp3"

    private fun downloadKey(reciter: QuranReciter, surahNumber: Int): String =
        "${reciter.id}:$surahNumber"

    private fun localFileFor(reciter: QuranReciter, surahNumber: Int): File {
        val dir = File(context.filesDir, "quran_audio/${reciter.id}")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "$surahNumber.mp3")
    }

    fun playOrToggle(surahNumber: Int, reciter: QuranReciter) {
        val current = _state.value
        if (current.activeSurahNumber == surahNumber &&
            current.activeReciter == reciter &&
            mediaPlayer != null
        ) {
            togglePlayPause()
            return
        }
        startPlayback(surahNumber, reciter)
    }

    private fun startPlayback(surahNumber: Int, reciter: QuranReciter) {
        releasePlayer()
        val summary = ALL_SURAHS.firstOrNull { it.number == surahNumber }
        _state.update {
            it.copy(
                activeSurahNumber = surahNumber,
                activeSurahName = summary?.nameEnglish ?: "Surah $surahNumber",
                activeReciter = reciter,
                isPreparing = true,
                isPlaying = false,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null,
            )
        }

        scope.launch {
            val localFile = withContext(Dispatchers.IO) {
                val entry = quranDao.getOfflineAudio(surahNumber, reciter.id)
                entry?.let { File(it.localPath) }?.takeIf { it.exists() && it.length() > 1024L }
            }
            val dataSource = localFile?.absolutePath ?: audioUrl(reciter, surahNumber)
            val isOffline = localFile != null

            val player = MediaPlayer()
            mediaPlayer = player
            try {
                player.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                player.setDataSource(dataSource)
                player.isLooping = _state.value.repeatEnabled
                player.setOnPreparedListener { mp ->
                    runCatching {
                        mp.playbackParams = PlaybackParams().setSpeed(_state.value.playbackSpeed)
                    }
                    mp.start()
                    _state.update {
                        it.copy(
                            isPreparing = false,
                            isPlaying = true,
                            isOfflineSource = isOffline,
                            durationMs = mp.duration.coerceAtLeast(0),
                            errorMessage = null,
                        )
                    }
                    startTicker()
                }
                player.setOnCompletionListener {
                    if (!_state.value.repeatEnabled) {
                        val nextSurah = (surahNumber % 114) + 1
                        startPlayback(nextSurah, reciter)
                    }
                }
                player.setOnErrorListener { _, _, _ ->
                    _state.update {
                        it.copy(
                            isPreparing = false,
                            isPlaying = false,
                            errorMessage = if (isOffline) {
                                "Offline file could not be played."
                            } else {
                                "Unable to stream recitation. Check connection or download for offline play."
                            },
                        )
                    }
                    true
                }
                player.prepareAsync()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isPreparing = false,
                        isPlaying = false,
                        errorMessage = "Audio unavailable right now.",
                    )
                }
            }
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: return
        runCatching {
            if (player.isPlaying) {
                player.pause()
                _state.update { it.copy(isPlaying = false) }
            } else {
                player.start()
                _state.update { it.copy(isPlaying = true) }
                startTicker()
            }
        }
    }

    fun seekTo(positionMs: Int) {
        val player = mediaPlayer ?: return
        runCatching {
            player.seekTo(positionMs.coerceIn(0, player.duration.coerceAtLeast(0)))
            _state.update { it.copy(positionMs = positionMs) }
        }
    }

    fun skipNext() {
        val current = _state.value.activeSurahNumber ?: return
        startPlayback((current % 114) + 1, _state.value.activeReciter)
    }

    fun skipPrevious() {
        val current = _state.value.activeSurahNumber ?: return
        val prev = if (current <= 1) 114 else current - 1
        startPlayback(prev, _state.value.activeReciter)
    }

    fun cycleSpeed() {
        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)
        val next = speeds[(speeds.indexOf(_state.value.playbackSpeed) + 1) % speeds.size]
        _state.update { it.copy(playbackSpeed = next) }
        runCatching {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    mp.playbackParams = PlaybackParams().setSpeed(next)
                }
            }
        }
    }

    fun toggleRepeat() {
        val next = !_state.value.repeatEnabled
        _state.update { it.copy(repeatEnabled = next) }
        mediaPlayer?.isLooping = next
    }

    fun stopAndDismiss() {
        releasePlayer()
        _state.update {
            it.copy(
                activeSurahNumber = null,
                isPlaying = false,
                isPreparing = false,
                positionMs = 0,
                durationMs = 0,
                errorMessage = null,
            )
        }
    }

    fun downloadSurah(surahNumber: Int, reciter: QuranReciter) {
        val key = downloadKey(reciter, surahNumber)
        if (_state.value.downloadingProgress.containsKey(key)) return

        scope.launch(Dispatchers.IO) {
            _state.update {
                it.copy(downloadingProgress = it.downloadingProgress + (key to 0.02f), errorMessage = null)
            }
            val destFile = localFileFor(reciter, surahNumber)
            val tempFile = File(destFile.parentFile, "$surahNumber.mp3.part")
            val success = runCatching {
                val req = Request.Builder().url(audioUrl(reciter, surahNumber)).build()
                okHttp.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    val body = resp.body ?: error("Empty audio body")
                    val total = body.contentLength()
                    body.byteStream().use { input ->
                        FileOutputStream(tempFile).use { output ->
                            val buffer = ByteArray(16 * 1024)
                            var copied = 0L
                            var lastUpdate = 0L
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                copied += read
                                val now = System.currentTimeMillis()
                                if (total > 0 && now - lastUpdate > 150L) {
                                    lastUpdate = now
                                    val frac = (copied.toFloat() / total.toFloat()).coerceIn(0.05f, 0.99f)
                                    _state.update {
                                        it.copy(downloadingProgress = it.downloadingProgress + (key to frac))
                                    }
                                }
                            }
                        }
                    }
                }
                if (tempFile.exists() && tempFile.length() > 1024L) {
                    if (destFile.exists()) destFile.delete()
                    tempFile.renameTo(destFile)
                    quranDao.upsertOfflineAudio(
                        OfflineAudioEntity(
                            surahNumber = surahNumber,
                            reciterId = reciter.id,
                            localPath = destFile.absolutePath,
                            sizeBytes = destFile.length(),
                        )
                    )
                    true
                } else {
                    tempFile.delete()
                    false
                }
            }.getOrElse {
                tempFile.delete()
                false
            }

            _state.update {
                it.copy(
                    downloadingProgress = it.downloadingProgress - key,
                    errorMessage = if (success) null else "Offline download failed. Check network connection.",
                )
            }
            if (success) {
                withContext(Dispatchers.Main) { onDownloadFinished() }
            }
        }
    }

    fun deleteOfflineSurah(surahNumber: Int, reciterId: String) {
        scope.launch(Dispatchers.IO) {
            val entry = quranDao.getOfflineAudio(surahNumber, reciterId)
            entry?.localPath?.let { File(it).delete() }
            quranDao.deleteOfflineAudio(surahNumber, reciterId)
        }
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPlaying) {
                    runCatching {
                        _state.update {
                            it.copy(
                                positionMs = mp.currentPosition.coerceAtLeast(0),
                                durationMs = mp.duration.coerceAtLeast(0),
                            )
                        }
                    }
                }
                delay(400L)
            }
        }
    }

    private fun releasePlayer() {
        tickerJob?.cancel()
        tickerJob = null
        mediaPlayer?.let {
            runCatching { it.stop() }
            runCatching { it.release() }
        }
        mediaPlayer = null
    }
}
