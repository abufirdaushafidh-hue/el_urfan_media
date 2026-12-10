package com.example.domain

import com.example.data.model.AsrJuristicMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.CityLocation
import com.example.data.model.DailyPrayerSchedule
import com.example.data.model.PrayerPreferences
import com.example.data.model.PrayerTimeItem
import com.example.data.model.PrayerType
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

object PrayerCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    val presetCities: List<CityLocation> = listOf(
        CityLocation("Jakarta", "DKI Jakarta, Indonesia", -6.2088, 106.8456, "Asia/Jakarta"),
        CityLocation("Bandung", "Jawa Barat, Indonesia", -6.9175, 107.6191, "Asia/Jakarta"),
        CityLocation("Surabaya", "Jawa Timur, Indonesia", -7.2575, 112.7521, "Asia/Jakarta"),
        CityLocation("Yogyakarta", "DI Yogyakarta, Indonesia", -7.7956, 110.3695, "Asia/Jakarta"),
        CityLocation("Semarang", "Jawa Tengah, Indonesia", -6.9667, 110.4167, "Asia/Jakarta"),
        CityLocation("Medan", "Sumatera Utara, Indonesia", 3.5952, 98.6722, "Asia/Jakarta"),
        CityLocation("Makassar", "Sulawesi Selatan, Indonesia", -5.1477, 119.4327, "Asia/Makassar"),
        CityLocation("Palembang", "Sumatera Selatan, Indonesia", -2.9761, 104.7754, "Asia/Jakarta"),
        CityLocation("Malang", "Jawa Timur, Indonesia", -7.9666, 112.6326, "Asia/Jakarta"),
        CityLocation("Denpasar", "Bali, Indonesia", -8.6705, 115.2126, "Asia/Makassar"),
        CityLocation("Banda Aceh", "Aceh, Indonesia", 5.5483, 95.3238, "Asia/Jakarta"),
        CityLocation("Padang", "Sumatera Barat, Indonesia", -0.9471, 100.4172, "Asia/Jakarta"),
        CityLocation("Pekanbaru", "Riau, Indonesia", 0.5071, 101.4478, "Asia/Jakarta"),
        CityLocation("Pontianak", "Kalimantan Barat, Indonesia", -0.0263, 109.3425, "Asia/Jakarta"),
        CityLocation("Balikpapan", "Kalimantan Timur, Indonesia", -1.2379, 116.8529, "Asia/Makassar"),
        CityLocation("Banjarmasin", "Kalimantan Selatan, Indonesia", -3.3186, 114.5944, "Asia/Makassar"),
        CityLocation("Manado", "Sulawesi Utara, Indonesia", 1.4748, 124.8421, "Asia/Makassar"),
        CityLocation("Jayapura", "Papua, Indonesia", -2.5916, 140.6690, "Asia/Jayapura"),
        CityLocation("Kuala Lumpur", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        CityLocation("Singapura", "Singapura", 1.3521, 103.8198, "Asia/Singapore"),
        CityLocation("Makkah", "Arab Saudi", 21.3891, 39.8579, "Asia/Riyadh"),
        CityLocation("Madinah", "Arab Saudi", 24.5247, 39.5692, "Asia/Riyadh"),
        CityLocation("Tokyo", "Jepang", 35.6762, 139.6503, "Asia/Tokyo"),
        CityLocation("London", "Inggris", 51.5074, -0.1278, "Europe/London")
    )

    fun calculateSchedule(
        year: Int,
        month1to12: Int,
        day: Int,
        preferences: PrayerPreferences
    ): DailyPrayerSchedule {
        val tz = TimeZone.getTimeZone(preferences.timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1to12 - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzOffsetHours = tz.getOffset(cal.timeInMillis) / 3_600_000.0
        val jd = julianDate(year, month1to12, day) - preferences.longitude / (15.0 * 24.0)

        val (decl, eqT) = sunPosition(jd + 0.5)
        val noonHours = fixHour(12.0 + tzOffsetHours - preferences.longitude / 15.0 - eqT)

        val method = preferences.calculationMethod
        val ihtiyatHours = method.ihtiyatMinutes / 60.0

        val sunriseAngle = 0.833
        val sunsetAngle = 0.833

        val fajrRaw = noonHours - sunAngleTime(method.fajrAngle, preferences.latitude, decl)
        val sunriseRaw = noonHours - sunAngleTime(sunriseAngle, preferences.latitude, decl)
        val dhuhrRaw = noonHours
        val asrRaw = noonHours + asrTime(preferences.asrMethod.shadowFactor, preferences.latitude, decl)
        val sunsetRaw = noonHours + sunAngleTime(sunsetAngle, preferences.latitude, decl)
        val maghribRaw = sunsetRaw
        val ishaRaw = if (method.ishaIntervalMinutes != null) {
            maghribRaw + method.ishaIntervalMinutes / 60.0
        } else {
            noonHours + sunAngleTime(method.ishaAngle, preferences.latitude, decl)
        }

        val subuhHours = fixHour(fajrRaw + ihtiyatHours)
        val imsakHours = fixHour(subuhHours - 10.0 / 60.0)
        val syuruqHours = fixHour(sunriseRaw)
        val dhuhaHours = fixHour(sunriseRaw + 15.0 / 60.0)
        val dzuhurHours = fixHour(dhuhrRaw + ihtiyatHours)
        val asharHours = fixHour(asrRaw + ihtiyatHours)
        val maghribHours = fixHour(maghribRaw + ihtiyatHours)
        val isyaHours = fixHour(ishaRaw + ihtiyatHours)

        val dateKey = "%04d-%02d-%02d".format(year, month1to12, day)

        val items = listOf(
            toItem(PrayerType.IMSAK, imsakHours, year, month1to12, day, tz),
            toItem(PrayerType.SUBUH, subuhHours, year, month1to12, day, tz),
            toItem(PrayerType.SYURUQ, syuruqHours, year, month1to12, day, tz),
            toItem(PrayerType.DHUHA, dhuhaHours, year, month1to12, day, tz),
            toItem(PrayerType.DZUHUR, dzuhurHours, year, month1to12, day, tz),
            toItem(PrayerType.ASHAR, asharHours, year, month1to12, day, tz),
            toItem(PrayerType.MAGHRIB, maghribHours, year, month1to12, day, tz),
            toItem(PrayerType.ISYA, isyaHours, year, month1to12, day, tz)
        )

        return DailyPrayerSchedule(
            cityName = preferences.cityName,
            dateKey = dateKey,
            items = items,
            qiblaBearingDegrees = calculateQiblaBearing(preferences.latitude, preferences.longitude)
        )
    }

    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val phiK = Math.toRadians(KAABA_LAT)
        val lambdaK = Math.toRadians(KAABA_LON)
        val phi = Math.toRadians(latitude)
        val lambda = Math.toRadians(longitude)
        val deltaLambda = lambdaK - lambda
        val y = sin(deltaLambda) * cos(phiK)
        val x = cos(phi) * sin(phiK) - sin(phi) * cos(phiK) * cos(deltaLambda)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    fun findNextPrayer(
        schedule: DailyPrayerSchedule,
        tomorrowSchedule: DailyPrayerSchedule,
        nowMillis: Long,
        onlyObligatory: Boolean = true
    ): PrayerTimeItem {
        val candidates = schedule.items.filter { !onlyObligatory || it.type.isObligatory }
        val todayNext = candidates.firstOrNull { it.epochMillis > nowMillis }
        if (todayNext != null) return todayNext
        val tomorrowCandidates = tomorrowSchedule.items.filter { !onlyObligatory || it.type.isObligatory }
        return tomorrowCandidates.first()
    }

    fun formatCountdown(targetMillis: Long, nowMillis: Long): String {
        val diffSeconds = ((targetMillis - nowMillis) / 1000L).coerceAtLeast(0L)
        val hours = diffSeconds / 3600L
        val minutes = (diffSeconds % 3600L) / 60L
        val seconds = diffSeconds % 60L
        return "%02d:%02d:%02d".format(hours, minutes, seconds)
    }

    fun formatShortCountdown(targetMillis: Long, nowMillis: Long): String {
        val diffMinutes = ((targetMillis - nowMillis) / 60_000L).coerceAtLeast(0L)
        val hours = diffMinutes / 60L
        val minutes = diffMinutes % 60L
        return if (hours > 0) "${hours}j ${minutes}m" else "${minutes}m"
    }

    private fun toItem(
        type: PrayerType,
        decimalHours: Double,
        year: Int,
        month1to12: Int,
        day: Int,
        tz: TimeZone
    ): PrayerTimeItem {
        val totalMinutes = (decimalHours * 60.0).roundToInt().let { ((it % 1440) + 1440) % 1440 }
        val hour = totalMinutes / 60
        val minute = totalMinutes % 60
        val cal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1to12 - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return PrayerTimeItem(
            type = type,
            hour = hour,
            minute = minute,
            epochMillis = cal.timeInMillis
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cosDeg(e) * sinDeg(l), cosDeg(l))) / 15.0
        val decl = Math.toDegrees(asin(sinDeg(e) * sinDeg(l)))
        val eqT = q / 15.0 - fixHour(ra)
        return decl to eqT
    }

    private fun sunAngleTime(angle: Double, latitude: Double, decl: Double): Double {
        val numerator = -sinDeg(angle) - sinDeg(latitude) * sinDeg(decl)
        val denominator = cosDeg(latitude) * cosDeg(decl)
        val cosVal = (numerator / denominator).coerceIn(-0.9999, 0.9999)
        return Math.toDegrees(acos(cosVal)) / 15.0
    }

    private fun asrTime(shadowFactor: Int, latitude: Double, decl: Double): Double {
        val angle = Math.toDegrees(atan(1.0 / (shadowFactor + tan(Math.toRadians(abs(latitude - decl))))))
        val numerator = sinDeg(angle) - sinDeg(latitude) * sinDeg(decl)
        val denominator = cosDeg(latitude) * cosDeg(decl)
        val cosVal = (numerator / denominator).coerceIn(-0.9999, 0.9999)
        return Math.toDegrees(acos(cosVal)) / 15.0
    }

    private fun sinDeg(deg: Double) = sin(deg * PI / 180.0)
    private fun cosDeg(deg: Double) = cos(deg * PI / 180.0)
    private fun fixAngle(a: Double): Double {
        val res = a % 360.0
        return if (res < 0) res + 360.0 else res
    }
    private fun fixHour(h: Double): Double {
        val res = h % 24.0
        return if (res < 0) res + 24.0 else res
    }
}
