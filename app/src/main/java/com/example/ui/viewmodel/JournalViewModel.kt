package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocalJournalRepository
import com.example.data.model.DailyNote
import com.example.data.model.DhikrPeriod
import com.example.data.model.HadithBookmark
import com.example.data.model.HadithItem
import com.example.data.model.NoteCategory
import com.example.data.model.NoteMood
import com.example.data.model.PrayerLog
import com.example.domain.IslamicContentData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class JournalViewModel(
    private val repository: LocalJournalRepository,
    todayDateKey: String
) : ViewModel() {

    val notesState: StateFlow<UiState<List<DailyNote>>> = repository.observeDailyNotes()
        .map<List<DailyNote>, UiState<List<DailyNote>>> { list ->
            UiState.Success(list)
        }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(UiState.Error(error.message ?: "Gagal memuat catatan harian."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val todayPrayerLog: StateFlow<UiState<PrayerLog?>> = repository.observePrayerLog(todayDateKey)
        .map<PrayerLog?, UiState<PrayerLog?>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(UiState.Error(error.message ?: "Gagal memuat log ibadah."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val hadithBookmarks: StateFlow<Set<String>> = repository.observeHadithBookmarks()
        .map { list -> list.map(HadithBookmark::hadithId).toSet() }
        .catch { error ->
            if (error is CancellationException) throw error
            emit(emptySet())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptySet()
        )

    private val _dhikrCounts = MutableStateFlow<Map<String, Int>>(emptyMap())
    val dhikrCounts: StateFlow<Map<String, Int>> = _dhikrCounts.asStateFlow()

    private val _selectedDhikrPeriod = MutableStateFlow(defaultDhikrPeriod())
    val selectedDhikrPeriod: StateFlow<DhikrPeriod> = _selectedDhikrPeriod.asStateFlow()

    private val _selectedHadithIndex = MutableStateFlow(defaultHadithIndex())
    val selectedHadithIndex: StateFlow<Int> = _selectedHadithIndex.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isSavingNote = MutableStateFlow(false)
    val isSavingNote: StateFlow<Boolean> = _isSavingNote.asStateFlow()

    fun selectDhikrPeriod(period: DhikrPeriod) {
        _selectedDhikrPeriod.value = period
    }

    fun incrementDhikr(id: String, targetCount: Int) {
        _dhikrCounts.update { current ->
            val next = ((current[id] ?: 0) + 1).coerceAtMost(targetCount)
            current + (id to next)
        }
    }

    fun resetDhikr(id: String) {
        _dhikrCounts.update { it - id }
    }

    fun resetAllDhikr(period: DhikrPeriod) {
        val ids = when (period) {
            DhikrPeriod.PAGI -> IslamicContentData.morningDhikr.map { it.id }.toSet()
            DhikrPeriod.SORE -> IslamicContentData.eveningDhikr.map { it.id }.toSet()
        }
        _dhikrCounts.update { current -> current.filterKeys { it !in ids } }
    }

    fun nextHadith() {
        val size = IslamicContentData.dailyHadiths.size
        _selectedHadithIndex.value = (_selectedHadithIndex.value + 1) % size
    }

    fun previousHadith() {
        val size = IslamicContentData.dailyHadiths.size
        _selectedHadithIndex.value = (_selectedHadithIndex.value - 1 + size) % size
    }

    fun selectHadithIndex(index: Int) {
        _selectedHadithIndex.value = index.coerceIn(0, IslamicContentData.dailyHadiths.lastIndex)
    }

    fun toggleHadithBookmark(hadith: HadithItem, currentlyBookmarked: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleHadithBookmark(
                hadithId = hadith.id,
                title = hadith.title,
                narrator = hadith.narrator,
                currentlyBookmarked = currentlyBookmarked
            )
            result.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Gagal memperbarui penanda hadits."
            }
        }
    }

    fun togglePrayerLogField(dateKey: String, currentLog: PrayerLog?, fieldKey: String) {
        viewModelScope.launch {
            val result = repository.togglePrayerLogField(dateKey, currentLog, fieldKey)
            result.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Gagal memperbarui checklist ibadah."
            }
        }
    }

    fun saveNote(
        noteId: String?,
        title: String,
        content: String,
        dateKey: String,
        hijriDateLabel: String,
        category: NoteCategory,
        mood: NoteMood,
        pinned: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSavingNote.value = true
            val result = repository.saveDailyNote(
                noteId = noteId,
                title = title,
                content = content,
                dateKey = dateKey,
                hijriDateLabel = hijriDateLabel,
                category = category,
                mood = mood,
                pinned = pinned
            )
            _isSavingNote.value = false
            result.onSuccess {
                _feedbackMessage.value = if (noteId == null) "Catatan harian tersimpan" else "Catatan diperbarui"
                onSuccess()
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal menyimpan catatan."
            }
        }
    }

    fun toggleNotePin(note: DailyNote) {
        viewModelScope.launch {
            val result = repository.toggleNotePin(note.id, note.pinned)
            result.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Gagal menyematkan catatan."
            }
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            val result = repository.deleteDailyNote(noteId)
            result.onSuccess {
                _feedbackMessage.value = "Catatan dihapus"
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Gagal menghapus catatan."
            }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    private fun defaultDhikrPeriod(): DhikrPeriod {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (hour in 3..13) DhikrPeriod.PAGI else DhikrPeriod.SORE
    }

    private fun defaultHadithIndex(): Int {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return ((dayOfYear - 1).coerceAtLeast(0)) % IslamicContentData.dailyHadiths.size
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
