package com.example.data.model

enum class DhikrPeriod(val title: String, val subtitle: String) {
    PAGI("Dzikir Pagi", "Dibaca setelah Subuh hingga terbit matahari"),
    SORE("Dzikir Sore", "Dibaca setelah Ashar hingga menjelang malam")
}

data class DhikrItem(
    val id: String,
    val period: DhikrPeriod,
    val title: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val benefit: String,
    val targetCount: Int
)

data class HadithItem(
    val id: String,
    val topic: String,
    val title: String,
    val arabic: String,
    val translation: String,
    val narrator: String,
    val reflection: String
)
