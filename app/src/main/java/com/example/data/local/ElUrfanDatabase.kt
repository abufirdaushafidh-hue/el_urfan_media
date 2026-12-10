package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DailyNoteEntity::class,
        PrayerLogEntity::class,
        HadithBookmarkEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ElUrfanDatabase : RoomDatabase() {
    abstract fun elUrfanDao(): ElUrfanDao

    companion object {
        @Volatile
        private var INSTANCE: ElUrfanDatabase? = null

        fun getInstance(context: Context): ElUrfanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ElUrfanDatabase::class.java,
                    "el_urfan_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
