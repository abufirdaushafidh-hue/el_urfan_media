package com.example.data.model

enum class NoteCategory(val label: String) {
    IBADAH("Ibadah"),
    REFLEKSI("Refleksi"),
    DOA("Doa"),
    SYUKUR("Syukur"),
    TARGET("Target");

    companion object {
        fun fromRaw(raw: String): NoteCategory =
            entries.firstOrNull { it.name == raw } ?: REFLEKSI
    }
}

enum class NoteMood(val label: String) {
    TENANG("Tenang"),
    BERSYUKUR("Bersyukur"),
    SEMANGAT("Semangat"),
    MUHASABAH("Muhasabah"),
    HARAP("Penuh Harap");

    companion object {
        fun fromRaw(raw: String): NoteMood =
            entries.firstOrNull { it.name == raw } ?: TENANG
    }
}

data class DailyNote(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val dateKey: String = "",
    val hijriDateLabel: String = "",
    val category: String = NoteCategory.REFLEKSI.name,
    val mood: String = NoteMood.TENANG.name,
    val pinned: Boolean = false,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

data class PrayerLog(
    val dateKey: String = "",
    val subuhDone: Boolean = false,
    val dzuhurDone: Boolean = false,
    val asharDone: Boolean = false,
    val maghribDone: Boolean = false,
    val isyaDone: Boolean = false,
    val dzikirPagiDone: Boolean = false,
    val dzikirSoreDone: Boolean = false,
    val updatedAtMillis: Long = 0L
) {
    val completedPrayerCount: Int
        get() = listOf(subuhDone, dzuhurDone, asharDone, maghribDone, isyaDone).count { it }
}

data class HadithBookmark(
    val hadithId: String = "",
    val title: String = "",
    val narrator: String = "",
    val createdAtMillis: Long = 0L
)
