package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_notes")
data class DailyNoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val dateKey: String,
    val hijriDateLabel: String,
    val category: String,
    val mood: String,
    val pinned: Boolean,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "prayer_logs")
data class PrayerLogEntity(
    @PrimaryKey val dateKey: String,
    val subuhDone: Boolean,
    val dzuhurDone: Boolean,
    val asharDone: Boolean,
    val maghribDone: Boolean,
    val isyaDone: Boolean,
    val dzikirPagiDone: Boolean,
    val dzikirSoreDone: Boolean,
    val updatedAtMillis: Long
)

@Entity(tableName = "hadith_bookmarks")
data class HadithBookmarkEntity(
    @PrimaryKey val hadithId: String,
    val title: String,
    val narrator: String,
    val createdAtMillis: Long
)
