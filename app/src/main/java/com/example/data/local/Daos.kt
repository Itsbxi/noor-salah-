package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerLogDao {
    @Query("SELECT * FROM prayer_logs WHERE dateKey = :dateKey")
    fun observeDay(dateKey: String): Flow<List<PrayerLogEntity>>

    @Query("SELECT * FROM prayer_logs WHERE dateKey LIKE :monthPrefix || '%' ORDER BY dateKey ASC")
    fun observeMonth(monthPrefix: String): Flow<List<PrayerLogEntity>>

    @Query("SELECT * FROM prayer_logs ORDER BY dateKey DESC")
    fun observeAll(): Flow<List<PrayerLogEntity>>

    @Query("SELECT * FROM prayer_logs WHERE dateKey = :dateKey")
    suspend fun getDayOnce(dateKey: String): List<PrayerLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: PrayerLogEntity)

    @Query("DELETE FROM prayer_logs WHERE dateKey = :dateKey AND prayerName = :prayerName")
    suspend fun delete(dateKey: String, prayerName: String)

    @Query("SELECT * FROM daily_notes WHERE dateKey = :dateKey")
    fun observeNote(dateKey: String): Flow<DailyNoteEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: DailyNoteEntity)
}

@Dao
interface QuranDao {
    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAtMillis DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM quran_bookmarks WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber")
    suspend fun removeBookmark(surahNumber: Int, ayahNumber: Int)

    @Query("SELECT * FROM offline_audio ORDER BY surahNumber ASC")
    fun observeOfflineAudio(): Flow<List<OfflineAudioEntity>>

    @Query("SELECT * FROM offline_audio WHERE surahNumber = :surahNumber AND reciterId = :reciterId")
    suspend fun getOfflineAudio(surahNumber: Int, reciterId: String): OfflineAudioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOfflineAudio(entry: OfflineAudioEntity)

    @Query("DELETE FROM offline_audio WHERE surahNumber = :surahNumber AND reciterId = :reciterId")
    suspend fun deleteOfflineAudio(surahNumber: Int, reciterId: String)

    @Query("SELECT * FROM cached_surahs WHERE surahNumber = :surahNumber AND translationCode = :translationCode")
    suspend fun getCachedSurah(surahNumber: Int, translationCode: String): CachedSurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedSurah(entity: CachedSurahEntity)
}
