package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alarm.AdhanNotificationHelper
import com.example.alarm.AdhanScheduler
import com.example.data.model.AdhanReminderMode
import com.example.data.model.AsrJuristicMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.CalendarDayCell
import com.example.data.model.CityLocation
import com.example.data.model.DailyPrayerSchedule
import com.example.data.model.HijriDate
import com.example.data.model.PrayerPreferences
import com.example.data.model.PrayerTimeItem
import com.example.data.model.PrayerType
import com.example.data.preferences.SettingsDataStore
import com.example.domain.HijriCalendarHelper
import com.example.domain.PrayerCalculator
import com.example.widget.PrayerWidgetProvider
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

data class PrayerHomeUiState(
    val preferences: PrayerPreferences = PrayerPreferences(),
    val todaySchedule: DailyPrayerSchedule? = null,
    val nextPrayer: PrayerTimeItem? = null,
    val countdownText: String = "00:00:00",
    val hijriToday: HijriDate = HijriDate(1, 1, 1448, "Muharram"),
    val gregorianLabel: String = "",
    val todayDateKey: String = ""
)

data class CalendarUiState(
    val displayedYear: Int = 2026,
    val displayedMonth: Int = 12,
    val cells: List<CalendarDayCell> = emptyList(),
    val selectedCell: CalendarDayCell? = null,
    val selectedSchedule: DailyPrayerSchedule? = null,
    val hijriMonthHeader: String = ""
)

class PrayerViewModel(
    private val settingsStore: SettingsDataStore,
    private val appContext: Context
) : ViewModel() {

    private val tickerMillis = MutableStateFlow(System.currentTimeMillis())

    private val calendarYearMonth = MutableStateFlow(currentYearMonth())
    private val selectedDateKey = MutableStateFlow<String?>(null)

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isDetectingLocation = MutableStateFlow(false)
    val isDetectingLocation: StateFlow<Boolean> = _isDetectingLocation.asStateFlow()

    val homeUiState: StateFlow<PrayerHomeUiState> = combine(
        settingsStore.preferencesFlow,
        tickerMillis
    ) { prefs, nowMillis ->
        val tz = TimeZone.getTimeZone(prefs.timeZoneId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)

        val todaySchedule = PrayerCalculator.calculateSchedule(year, month, day, prefs)
        val tomorrowCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val tomorrowSchedule = PrayerCalculator.calculateSchedule(
            tomorrowCal.get(Calendar.YEAR),
            tomorrowCal.get(Calendar.MONTH) + 1,
            tomorrowCal.get(Calendar.DAY_OF_MONTH),
            prefs
        )
        val nextPrayer = PrayerCalculator.findNextPrayer(todaySchedule, tomorrowSchedule, nowMillis, onlyObligatory = true)
        val countdown = PrayerCalculator.formatCountdown(nextPrayer.epochMillis, nowMillis)
        val hijri = HijriCalendarHelper.toHijriDate(year, month, day, prefs.hijriOffsetDays, prefs.timeZoneId)

        val dayName = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "Ahad"
            Calendar.MONDAY -> "Senin"
            Calendar.TUESDAY -> "Selasa"
            Calendar.WEDNESDAY -> "Rabu"
            Calendar.THURSDAY -> "Kamis"
            Calendar.FRIDAY -> "Jum'at"
            Calendar.SATURDAY -> "Sabtu"
            else -> ""
        }
        val monthName = HijriCalendarHelper.gregorianMonths.getOrElse(month - 1) { "" }

        PrayerHomeUiState(
            preferences = prefs,
            todaySchedule = todaySchedule,
            nextPrayer = nextPrayer,
            countdownText = countdown,
            hijriToday = hijri,
            gregorianLabel = "$dayName, $day $monthName $year",
            todayDateKey = todaySchedule.dateKey
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = PrayerHomeUiState()
    )

    val calendarUiState: StateFlow<CalendarUiState> = combine(
        settingsStore.preferencesFlow,
        calendarYearMonth,
        selectedDateKey
    ) { prefs, (year, month), chosenKey ->
        val cells = HijriCalendarHelper.buildMonthGrid(
            year = year,
            month1to12 = month,
            offsetDays = prefs.hijriOffsetDays,
            timeZoneId = prefs.timeZoneId
        )
        val currentMonthCells = cells.filter { it.isCurrentMonth }
        val firstHijri = currentMonthCells.firstOrNull()?.hijriDate
        val lastHijri = currentMonthCells.lastOrNull()?.hijriDate
        val hijriHeader = when {
            firstHijri == null || lastHijri == null -> ""
            firstHijri.month == lastHijri.month -> "${firstHijri.monthName} ${firstHijri.year} H"
            firstHijri.year == lastHijri.year -> "${firstHijri.monthName} – ${lastHijri.monthName} ${firstHijri.year} H"
            else -> "${firstHijri.monthName} ${firstHijri.year} – ${lastHijri.monthName} ${lastHijri.year} H"
        }

        val selected = cells.firstOrNull { it.dateKey == chosenKey }
            ?: cells.firstOrNull { it.isToday }
            ?: currentMonthCells.firstOrNull()
        val selectedSchedule = selected?.let {
            PrayerCalculator.calculateSchedule(it.year, it.month, it.day, prefs)
        }

        CalendarUiState(
            displayedYear = year,
            displayedMonth = month,
            cells = cells,
            selectedCell = selected,
            selectedSchedule = selectedSchedule,
            hijriMonthHeader = hijriHeader
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = CalendarUiState()
    )

    init {
        viewModelScope.launch {
            while (true) {
                tickerMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
        viewModelScope.launch {
            val snapshot = settingsStore.getSnapshot()
            AdhanScheduler.scheduleUpcomingPrayers(appContext, snapshot)
            PrayerWidgetProvider.refreshAllWidgets(appContext)
        }
    }

    fun selectCity(city: CityLocation) {
        viewModelScope.launch {
            settingsStore.updateCity(city)
            syncAlarmsAndWidget()
            _statusBanner.value = "Lokasi diperbarui ke ${city.name}"
        }
    }

    fun updateCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch {
            settingsStore.updateCalculationMethod(method)
            syncAlarmsAndWidget()
        }
    }

    fun updateAsrMethod(method: AsrJuristicMethod) {
        viewModelScope.launch {
            settingsStore.updateAsrMethod(method)
            syncAlarmsAndWidget()
        }
    }

    fun updateHijriOffset(offset: Int) {
        viewModelScope.launch {
            settingsStore.updateHijriOffset(offset)
            syncAlarmsAndWidget()
        }
    }

    fun updatePreAdhanMinutes(minutes: Int) {
        viewModelScope.launch {
            settingsStore.updatePreAdhanMinutes(minutes)
            syncAlarmsAndWidget()
        }
    }

    fun updatePrayerMode(type: PrayerType, mode: AdhanReminderMode) {
        viewModelScope.launch {
            settingsStore.updatePrayerMode(type, mode)
            syncAlarmsAndWidget()
        }
    }

    fun updateImsakReminder(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.updateImsakReminder(enabled)
            syncAlarmsAndWidget()
        }
    }

    fun updateDarkTheme(darkTheme: Boolean?) {
        viewModelScope.launch {
            settingsStore.updateDarkTheme(darkTheme)
        }
    }

    fun testAdhanReminder() {
        val state = homeUiState.value
        val prayer = state.nextPrayer
        AdhanNotificationHelper.showPrayerNotification(
            context = appContext,
            notificationId = 9991,
            prayerName = prayer?.type?.displayName ?: "Dzuhur",
            prayerTime = prayer?.formattedTime ?: "12:00",
            cityName = state.preferences.cityName,
            mode = AdhanReminderMode.ADHAN_ALARM,
            isPreReminder = false
        )
        _statusBanner.value = "Uji pengingat adzan dikirim ke notifikasi"
    }

    @SuppressLint("MissingPermission")
    fun detectGpsCity() {
        viewModelScope.launch {
            _isDetectingLocation.value = true
            try {
                val client = LocationServices.getFusedLocationProviderClient(appContext)
                val location = suspendCancellableCoroutine { cont ->
                    client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                        .addOnSuccessListener { loc -> cont.resume(loc) }
                        .addOnFailureListener { cont.resume(null) }
                }
                if (location != null) {
                    val resolvedName = withContext(Dispatchers.IO) {
                        resolveCityName(location.latitude, location.longitude)
                    }
                    val tzId = TimeZone.getDefault().id
                    val detected = CityLocation(
                        name = resolvedName.first,
                        region = resolvedName.second,
                        latitude = location.latitude,
                        longitude = location.longitude,
                        timeZoneId = tzId
                    )
                    settingsStore.updateCity(detected)
                    syncAlarmsAndWidget()
                    _statusBanner.value = "Lokasi GPS terdeteksi: ${detected.name}"
                } else {
                    _statusBanner.value = "Lokasi GPS belum tersedia. Pilih kota secara manual."
                }
            } catch (_: SecurityException) {
                _statusBanner.value = "Izin lokasi diperlukan untuk deteksi GPS otomatis."
            } finally {
                _isDetectingLocation.value = false
            }
        }
    }

    fun previousMonth() {
        val (y, m) = calendarYearMonth.value
        calendarYearMonth.value = if (m == 1) (y - 1) to 12 else y to (m - 1)
    }

    fun nextMonth() {
        val (y, m) = calendarYearMonth.value
        calendarYearMonth.value = if (m == 12) (y + 1) to 1 else y to (m + 1)
    }

    fun goToToday() {
        calendarYearMonth.value = currentYearMonth()
        selectedDateKey.value = homeUiState.value.todayDateKey
    }

    fun selectCalendarDay(cell: CalendarDayCell) {
        selectedDateKey.value = cell.dateKey
        if (!cell.isCurrentMonth) {
            calendarYearMonth.value = cell.year to cell.month
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    private suspend fun syncAlarmsAndWidget() {
        val prefs = settingsStore.getSnapshot()
        AdhanScheduler.scheduleUpcomingPrayers(appContext, prefs)
        PrayerWidgetProvider.refreshAllWidgets(appContext)
    }

    @Suppress("DEPRECATION")
    private fun resolveCityName(lat: Double, lon: Double): Pair<String, String> {
        return try {
            val geocoder = Geocoder(appContext, Locale("id", "ID"))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val list = geocoder.getFromLocation(lat, lon, 1)
                val addr = list?.firstOrNull()
                val city = addr?.locality ?: addr?.subAdminArea ?: "Lokasi Saat Ini"
                val region = listOfNotNull(addr?.adminArea, addr?.countryName).joinToString(", ")
                    .ifBlank { "%.2f, %.2f".format(lat, lon) }
                city to region
            } else {
                val list = geocoder.getFromLocation(lat, lon, 1)
                val addr = list?.firstOrNull()
                val city = addr?.locality ?: addr?.subAdminArea ?: "Lokasi Saat Ini"
                val region = listOfNotNull(addr?.adminArea, addr?.countryName).joinToString(", ")
                    .ifBlank { "%.2f, %.2f".format(lat, lon) }
                city to region
            }
        } catch (_: Exception) {
            "Lokasi GPS" to "%.3f, %.3f".format(lat, lon)
        }
    }

    private fun currentYearMonth(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1)
    }
}
