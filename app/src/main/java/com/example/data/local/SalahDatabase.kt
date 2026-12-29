package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PrayerLogEntity::class,
        DailyNoteEntity::class,
        BookmarkEntity::class,
        OfflineAudioEntity::class,
        CachedSurahEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class SalahDatabase : RoomDatabase() {
    abstract fun prayerLogDao(): PrayerLogDao
    abstract fun quranDao(): QuranDao

    companion object {
        @Volatile
        private var instance: SalahDatabase? = null

        fun getInstance(context: Context): SalahDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SalahDatabase::class.java,
                    "noor_salah.db",
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { instance = it }
            }
    }
}
