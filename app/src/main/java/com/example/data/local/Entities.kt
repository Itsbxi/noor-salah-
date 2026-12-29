package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prayer_logs", primaryKeys = ["dateKey", "prayerName"])
data class PrayerLogEntity(
    val dateKey: String,        // yyyy-MM-dd
    val prayerName: String,     // FAJR, DHUHR, ASR, MAGHRIB, ISHA
    val statusCode: Int,        // 0=unlogged, 1=on_time, 2=late, 3=missed
    val loggedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "daily_notes")
data class DailyNoteEntity(
    @PrimaryKey val dateKey: String,
    val note: String,
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "quran_bookmarks", primaryKeys = ["surahNumber", "ayahNumber"])
data class BookmarkEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahName: String,
    val arabicSnippet: String,
    val translationSnippet: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "offline_audio", primaryKeys = ["surahNumber", "reciterId"])
data class OfflineAudioEntity(
    val surahNumber: Int,
    val reciterId: String,
    val localPath: String,
    val sizeBytes: Long,
    val downloadedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cached_surahs", primaryKeys = ["surahNumber", "translationCode"])
data class CachedSurahEntity(
    val surahNumber: Int,
    val translationCode: String,
    val ayahsJson: String,
    val cachedAtMillis: Long = System.currentTimeMillis(),
)
