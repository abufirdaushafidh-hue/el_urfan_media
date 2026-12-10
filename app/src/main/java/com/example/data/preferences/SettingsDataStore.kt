package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AdhanReminderMode
import com.example.data.model.AsrJuristicMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.CityLocation
import com.example.data.model.PrayerPreferences
import com.example.data.model.PrayerType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.prayerDataStore by preferencesDataStore(name = "el_urfan_preferences")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val CITY_NAME = stringPreferencesKey("city_name")
        val REGION_NAME = stringPreferencesKey("region_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_METHOD = stringPreferencesKey("asr_method")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val PRE_ADHAN_MINUTES = intPreferencesKey("pre_adhan_minutes")
        val SUBUH_MODE = stringPreferencesKey("subuh_mode")
        val DZUHUR_MODE = stringPreferencesKey("dzuhur_mode")
        val ASHAR_MODE = stringPreferencesKey("ashar_mode")
        val MAGHRIB_MODE = stringPreferencesKey("maghrib_mode")
        val ISYA_MODE = stringPreferencesKey("isya_mode")
        val IMSAK_REMINDER = booleanPreferencesKey("imsak_reminder")
        val DARK_THEME_MODE = stringPreferencesKey("dark_theme_mode") // "SYSTEM", "DARK", "LIGHT"
    }

    val preferencesFlow: Flow<PrayerPreferences> = context.prayerDataStore.data.map { prefs ->
        PrayerPreferences(
            cityName = prefs[Keys.CITY_NAME] ?: "Jakarta",
            regionName = prefs[Keys.REGION_NAME] ?: "DKI Jakarta, Indonesia",
            latitude = prefs[Keys.LATITUDE] ?: -6.2088,
            longitude = prefs[Keys.LONGITUDE] ?: 106.8456,
            timeZoneId = prefs[Keys.TIMEZONE_ID] ?: "Asia/Jakarta",
            calculationMethod = prefs[Keys.CALC_METHOD]?.let { raw ->
                CalculationMethod.entries.firstOrNull { it.name == raw }
            } ?: CalculationMethod.KEMENAG,
            asrMethod = prefs[Keys.ASR_METHOD]?.let { raw ->
                AsrJuristicMethod.entries.firstOrNull { it.name == raw }
            } ?: AsrJuristicMethod.SHAFI,
            hijriOffsetDays = (prefs[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-2, 2),
            preAdhanMinutes = (prefs[Keys.PRE_ADHAN_MINUTES] ?: 10).coerceIn(0, 30),
            subuhMode = parseMode(prefs[Keys.SUBUH_MODE]),
            dzuhurMode = parseMode(prefs[Keys.DZUHUR_MODE]),
            asharMode = parseMode(prefs[Keys.ASHAR_MODE]),
            maghribMode = parseMode(prefs[Keys.MAGHRIB_MODE]),
            isyaMode = parseMode(prefs[Keys.ISYA_MODE]),
            imsakReminderEnabled = prefs[Keys.IMSAK_REMINDER] ?: false,
            darkThemeEnabled = when (prefs[Keys.DARK_THEME_MODE]) {
                "DARK" -> true
                "LIGHT" -> false
                else -> null
            }
        )
    }

    suspend fun getSnapshot(): PrayerPreferences = preferencesFlow.first()

    suspend fun updateCity(city: CityLocation) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.CITY_NAME] = city.name
            prefs[Keys.REGION_NAME] = city.region
            prefs[Keys.LATITUDE] = city.latitude
            prefs[Keys.LONGITUDE] = city.longitude
            prefs[Keys.TIMEZONE_ID] = city.timeZoneId
        }
    }

    suspend fun updateCalculationMethod(method: CalculationMethod) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.CALC_METHOD] = method.name
        }
    }

    suspend fun updateAsrMethod(method: AsrJuristicMethod) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.ASR_METHOD] = method.name
        }
    }

    suspend fun updateHijriOffset(offsetDays: Int) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.HIJRI_OFFSET] = offsetDays.coerceIn(-2, 2)
        }
    }

    suspend fun updatePreAdhanMinutes(minutes: Int) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.PRE_ADHAN_MINUTES] = minutes.coerceIn(0, 30)
        }
    }

    suspend fun updatePrayerMode(type: PrayerType, mode: AdhanReminderMode) {
        context.prayerDataStore.edit { prefs ->
            when (type) {
                PrayerType.SUBUH -> prefs[Keys.SUBUH_MODE] = mode.name
                PrayerType.DZUHUR -> prefs[Keys.DZUHUR_MODE] = mode.name
                PrayerType.ASHAR -> prefs[Keys.ASHAR_MODE] = mode.name
                PrayerType.MAGHRIB -> prefs[Keys.MAGHRIB_MODE] = mode.name
                PrayerType.ISYA -> prefs[Keys.ISYA_MODE] = mode.name
                PrayerType.IMSAK -> prefs[Keys.IMSAK_REMINDER] = (mode != AdhanReminderMode.SILENT)
                else -> Unit
            }
        }
    }

    suspend fun updateImsakReminder(enabled: Boolean) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.IMSAK_REMINDER] = enabled
        }
    }

    suspend fun updateDarkTheme(darkTheme: Boolean?) {
        context.prayerDataStore.edit { prefs ->
            prefs[Keys.DARK_THEME_MODE] = when (darkTheme) {
                true -> "DARK"
                false -> "LIGHT"
                null -> "SYSTEM"
            }
        }
    }

    private fun parseMode(raw: String?): AdhanReminderMode =
        AdhanReminderMode.entries.firstOrNull { it.name == raw } ?: AdhanReminderMode.ADHAN_ALARM
}
