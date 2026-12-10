package com.example.data.model

enum class PrayerType(
    val displayName: String,
    val isObligatory: Boolean,
    val arabicName: String
) {
    IMSAK("Imsak", false, "الإمساك"),
    SUBUH("Subuh", true, "الفجر"),
    SYURUQ("Syuruq", false, "الشروق"),
    DHUHA("Dhuha", false, "الضحى"),
    DZUHUR("Dzuhur", true, "الظهر"),
    ASHAR("Ashar", true, "العصر"),
    MAGHRIB("Maghrib", true, "المغرب"),
    ISYA("Isya", true, "العشاء")
}

enum class CalculationMethod(
    val displayName: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMinutes: Int? = null,
    val ihtiyatMinutes: Int = 2
) {
    KEMENAG("Kemenag RI / MABIMS", 20.0, 18.0, null, 2),
    MWL("Muslim World League", 18.0, 17.0, null, 0),
    UMM_AL_QURA("Umm al-Qura (Makkah)", 18.5, 0.0, 90, 0),
    EGYPT("Egyptian General Authority", 19.5, 17.5, null, 0),
    ISNA("ISNA (Amerika Utara)", 15.0, 15.0, null, 0),
    KARACHI("Univ. Islamic Sciences Karachi", 18.0, 18.0, null, 0)
}

enum class AsrJuristicMethod(val displayName: String, val shadowFactor: Int) {
    SHAFI("Syafi'i / Jumhur (Standar)", 1),
    HANAFI("Hanafi", 2)
}

enum class AdhanReminderMode(val label: String) {
    ADHAN_ALARM("Adzan & Notifikasi"),
    NOTIFICATION_ONLY("Notifikasi Lembut"),
    SILENT("Nonaktif")
}

data class CityLocation(
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

data class PrayerTimeItem(
    val type: PrayerType,
    val hour: Int,
    val minute: Int,
    val epochMillis: Long
) {
    val formattedTime: String
        get() = "%02d:%02d".format(hour, minute)
}

data class DailyPrayerSchedule(
    val cityName: String,
    val dateKey: String,
    val items: List<PrayerTimeItem>,
    val qiblaBearingDegrees: Double
) {
    fun getTime(type: PrayerType): PrayerTimeItem? = items.firstOrNull { it.type == type }
}

data class HijriDate(
    val day: Int,
    val month: Int, // 1..12
    val year: Int,
    val monthName: String,
    val eventTitle: String? = null,
    val isAyyamulBidh: Boolean = false,
    val isSunnahFastDay: Boolean = false
) {
    val formattedFull: String
        get() = "$day $monthName $year H"
}

data class CalendarDayCell(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val hijriDate: HijriDate,
    val dateKey: String
)

data class PrayerPreferences(
    val cityName: String = "Jakarta",
    val regionName: String = "DKI Jakarta, Indonesia",
    val latitude: Double = -6.2088,
    val longitude: Double = 106.8456,
    val timeZoneId: String = "Asia/Jakarta",
    val calculationMethod: CalculationMethod = CalculationMethod.KEMENAG,
    val asrMethod: AsrJuristicMethod = AsrJuristicMethod.SHAFI,
    val hijriOffsetDays: Int = 0,
    val preAdhanMinutes: Int = 10,
    val subuhMode: AdhanReminderMode = AdhanReminderMode.ADHAN_ALARM,
    val dzuhurMode: AdhanReminderMode = AdhanReminderMode.ADHAN_ALARM,
    val asharMode: AdhanReminderMode = AdhanReminderMode.ADHAN_ALARM,
    val maghribMode: AdhanReminderMode = AdhanReminderMode.ADHAN_ALARM,
    val isyaMode: AdhanReminderMode = AdhanReminderMode.ADHAN_ALARM,
    val imsakReminderEnabled: Boolean = false,
    val darkThemeEnabled: Boolean? = null
) {
    fun modeFor(type: PrayerType): AdhanReminderMode = when (type) {
        PrayerType.SUBUH -> subuhMode
        PrayerType.DZUHUR -> dzuhurMode
        PrayerType.ASHAR -> asharMode
        PrayerType.MAGHRIB -> maghribMode
        PrayerType.ISYA -> isyaMode
        PrayerType.IMSAK -> if (imsakReminderEnabled) AdhanReminderMode.NOTIFICATION_ONLY else AdhanReminderMode.SILENT
        else -> AdhanReminderMode.SILENT
    }
}
