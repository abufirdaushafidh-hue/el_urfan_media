package com.example.data.local

import com.example.data.model.DailyNote
import com.example.data.model.HadithBookmark
import com.example.data.model.NoteCategory
import com.example.data.model.NoteMood
import com.example.data.model.PrayerLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class LocalJournalRepository(private val dao: ElUrfanDao) {

    fun observeDailyNotes(): Flow<List<DailyNote>> =
        dao.observeDailyNotes().map { list ->
            list.map { entity ->
                DailyNote(
                    id = entity.id,
                    title = entity.title,
                    content = entity.content,
                    dateKey = entity.dateKey,
                    hijriDateLabel = entity.hijriDateLabel,
                    category = entity.category,
                    mood = entity.mood,
                    pinned = entity.pinned,
                    createdAtMillis = entity.createdAtMillis,
                    updatedAtMillis = entity.updatedAtMillis
                )
            }
        }

    fun observePrayerLog(dateKey: String): Flow<PrayerLog?> =
        dao.observePrayerLog(dateKey).map { entity ->
            entity?.let {
                PrayerLog(
                    dateKey = it.dateKey,
                    subuhDone = it.subuhDone,
                    dzuhurDone = it.dzuhurDone,
                    asharDone = it.asharDone,
                    maghribDone = it.maghribDone,
                    isyaDone = it.isyaDone,
                    dzikirPagiDone = it.dzikirPagiDone,
                    dzikirSoreDone = it.dzikirSoreDone,
                    updatedAtMillis = it.updatedAtMillis
                )
            }
        }

    fun observeHadithBookmarks(): Flow<List<HadithBookmark>> =
        dao.observeHadithBookmarks().map { list ->
            list.map { entity ->
                HadithBookmark(
                    hadithId = entity.hadithId,
                    title = entity.title,
                    narrator = entity.narrator,
                    createdAtMillis = entity.createdAtMillis
                )
            }
        }

    suspend fun saveDailyNote(
        noteId: String?,
        title: String,
        content: String,
        dateKey: String,
        hijriDateLabel: String,
        category: NoteCategory,
        mood: NoteMood,
        pinned: Boolean
    ): Result<Unit> {
        return try {
            val cleanTitle = title.trim()
            val cleanContent = content.trim()
            require(cleanTitle.isNotEmpty() && cleanTitle.length <= 120) {
                "Judul catatan harus 1 sampai 120 karakter."
            }
            require(cleanContent.isNotEmpty() && cleanContent.length <= 5000) {
                "Isi catatan harus 1 sampai 5000 karakter."
            }

            val now = System.currentTimeMillis()
            val existing = noteId?.takeIf { it.isNotBlank() }?.let { dao.getDailyNoteById(it) }
            val entity = DailyNoteEntity(
                id = existing?.id ?: UUID.randomUUID().toString(),
                title = cleanTitle,
                content = cleanContent,
                dateKey = dateKey,
                hijriDateLabel = hijriDateLabel.trim().take(60),
                category = category.name,
                mood = mood.name,
                pinned = pinned,
                createdAtMillis = existing?.createdAtMillis ?: now,
                updatedAtMillis = now
            )
            dao.upsertDailyNote(entity)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleNotePin(noteId: String, currentPinned: Boolean): Result<Unit> {
        return try {
            dao.updateNotePin(noteId, !currentPinned, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteDailyNote(noteId: String): Result<Unit> {
        return try {
            dao.deleteDailyNoteById(noteId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun togglePrayerLogField(
        dateKey: String,
        currentLog: PrayerLog?,
        fieldKey: String
    ): Result<Unit> {
        return try {
            val base = currentLog ?: PrayerLog(dateKey = dateKey)
            val updated = when (fieldKey) {
                "subuhDone" -> base.copy(subuhDone = !base.subuhDone)
                "dzuhurDone" -> base.copy(dzuhurDone = !base.dzuhurDone)
                "asharDone" -> base.copy(asharDone = !base.asharDone)
                "maghribDone" -> base.copy(maghribDone = !base.maghribDone)
                "isyaDone" -> base.copy(isyaDone = !base.isyaDone)
                "dzikirPagiDone" -> base.copy(dzikirPagiDone = !base.dzikirPagiDone)
                "dzikirSoreDone" -> base.copy(dzikirSoreDone = !base.dzikirSoreDone)
                else -> base
            }
            dao.upsertPrayerLog(
                PrayerLogEntity(
                    dateKey = dateKey,
                    subuhDone = updated.subuhDone,
                    dzuhurDone = updated.dzuhurDone,
                    asharDone = updated.asharDone,
                    maghribDone = updated.maghribDone,
                    isyaDone = updated.isyaDone,
                    dzikirPagiDone = updated.dzikirPagiDone,
                    dzikirSoreDone = updated.dzikirSoreDone,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleHadithBookmark(
        hadithId: String,
        title: String,
        narrator: String,
        currentlyBookmarked: Boolean
    ): Result<Unit> {
        return try {
            if (currentlyBookmarked) {
                dao.deleteHadithBookmarkById(hadithId)
            } else {
                dao.insertHadithBookmark(
                    HadithBookmarkEntity(
                        hadithId = hadithId,
                        title = title.trim().take(120),
                        narrator = narrator.trim().take(100),
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
