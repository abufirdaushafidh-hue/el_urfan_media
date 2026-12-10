package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ElUrfanDao {

    @Query("SELECT * FROM daily_notes ORDER BY pinned DESC, updatedAtMillis DESC")
    fun observeDailyNotes(): Flow<List<DailyNoteEntity>>

    @Query("SELECT * FROM daily_notes WHERE id = :noteId LIMIT 1")
    suspend fun getDailyNoteById(noteId: String): DailyNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyNote(entity: DailyNoteEntity)

    @Query("UPDATE daily_notes SET pinned = :pinned, updatedAtMillis = :updatedAtMillis WHERE id = :noteId")
    suspend fun updateNotePin(noteId: String, pinned: Boolean, updatedAtMillis: Long)

    @Query("DELETE FROM daily_notes WHERE id = :noteId")
    suspend fun deleteDailyNoteById(noteId: String)

    @Query("SELECT * FROM prayer_logs WHERE dateKey = :dateKey LIMIT 1")
    fun observePrayerLog(dateKey: String): Flow<PrayerLogEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrayerLog(entity: PrayerLogEntity)

    @Query("SELECT * FROM hadith_bookmarks ORDER BY createdAtMillis DESC")
    fun observeHadithBookmarks(): Flow<List<HadithBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHadithBookmark(entity: HadithBookmarkEntity)

    @Query("DELETE FROM hadith_bookmarks WHERE hadithId = :hadithId")
    suspend fun deleteHadithBookmarkById(hadithId: String)
}
