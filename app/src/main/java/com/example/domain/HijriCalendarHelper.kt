package com.example.domain

import android.icu.util.IslamicCalendar
import android.icu.util.ULocale
import com.example.data.model.CalendarDayCell
import com.example.data.model.HijriDate
import java.util.Calendar
import java.util.TimeZone

object HijriCalendarHelper {

    val hijriMonths = listOf(
        "Muharram",
        "Safar",
        "Rabiul Awal",
        "Rabiul Akhir",
        "Jumadil Awal",
        "Jumadil Akhir",
        "Rajab",
        "Sya'ban",
        "Ramadhan",
        "Syawal",
        "Dzulqa'dah",
        "Dzulhijjah"
    )

    val gregorianMonths = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    fun toHijriDate(
        year: Int,
        month1to12: Int,
        day: Int,
        offsetDays: Int = 0,
        timeZoneId: String = "Asia/Jakarta"
    ): HijriDate {
        val gregCal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1to12 - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (offsetDays != 0) {
                add(Calendar.DAY_OF_MONTH, offsetDays)
            }
        }

        val islamic = IslamicCalendar(ULocale("@calendar=islamic-umalqura")).apply {
            calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
            timeInMillis = gregCal.timeInMillis
        }

        val hDay = islamic.get(android.icu.util.Calendar.DAY_OF_MONTH)
        val hMonth = islamic.get(android.icu.util.Calendar.MONTH) + 1
        val hYear = islamic.get(android.icu.util.Calendar.YEAR)
        val monthName = hijriMonths.getOrElse(hMonth - 1) { "Muharram" }

        // Check original weekday (before offset) for Monday/Thursday sunnah fasting
        val originalCal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1to12 - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
        val dayOfWeek = originalCal.get(Calendar.DAY_OF_WEEK)
        val isMonThu = dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY
        val isAyyamulBidh = hDay in 13..15 && !(hMonth == 12 && hDay == 13)

        val eventTitle = getIslamicEvent(hMonth, hDay)

        return HijriDate(
            day = hDay,
            month = hMonth,
            year = hYear,
            monthName = monthName,
            eventTitle = eventTitle,
            isAyyamulBidh = isAyyamulBidh,
            isSunnahFastDay = isMonThu
        )
    }

    fun buildMonthGrid(
        year: Int,
        month1to12: Int,
        offsetDays: Int = 0,
        timeZoneId: String = "Asia/Jakarta"
    ): List<CalendarDayCell> {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val todayCal = Calendar.getInstance(tz)
        val todayY = todayCal.get(Calendar.YEAR)
        val todayM = todayCal.get(Calendar.MONTH) + 1
        val todayD = todayCal.get(Calendar.DAY_OF_MONTH)

        val firstDayCal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1to12 - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 12)
        }
        // Week starts on Sunday (1) -> leading empty cells = dayOfWeek - 1
        val leadingDays = firstDayCal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
        val startCal = (firstDayCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_MONTH, -leadingDays)
        }

        val cells = mutableListOf<CalendarDayCell>()
        for (i in 0 until 42) {
            val cY = startCal.get(Calendar.YEAR)
            val cM = startCal.get(Calendar.MONTH) + 1
            val cD = startCal.get(Calendar.DAY_OF_MONTH)
            val isCurrentMonth = cY == year && cM == month1to12
            val isToday = cY == todayY && cM == todayM && cD == todayD
            val hijri = toHijriDate(cY, cM, cD, offsetDays, timeZoneId)
            val dateKey = "%04d-%02d-%02d".format(cY, cM, cD)
            cells.add(
                CalendarDayCell(
                    year = cY,
                    month = cM,
                    day = cD,
                    isCurrentMonth = isCurrentMonth,
                    isToday = isToday,
                    hijriDate = hijri,
                    dateKey = dateKey
                )
            )
            startCal.add(Calendar.DAY_OF_MONTH, 1)
        }
        return cells
    }

    private fun getIslamicEvent(month: Int, day: Int): String? = when {
        month == 1 && day == 1 -> "Tahun Baru Hijriyah"
        month == 1 && day == 9 -> "Puasa Tasu'a"
        month == 1 && day == 10 -> "Hari Asyura (Puasa Sunnah)"
        month == 3 && day == 12 -> "Maulid Nabi Muhammad SAW"
        month == 7 && day == 27 -> "Isra Mi'raj Nabi SAW"
        month == 8 && day == 15 -> "Nisfu Sya'ban"
        month == 9 && day == 1 -> "Awal Ramadhan"
        month == 9 && day == 17 -> "Nuzulul Qur'an"
        month == 9 && day in 21..29 && day % 2 == 1 -> "Lailatul Qadar (Malam Ganjil)"
        month == 10 && day == 1 -> "Hari Raya Idul Fitri"
        month == 12 && day in 1..8 -> "10 Hari Awal Dzulhijjah"
        month == 12 && day == 9 -> "Hari Arafah (Puasa Sunnah)"
        month == 12 && day == 10 -> "Hari Raya Idul Adha"
        month == 12 && day in 11..13 -> "Hari Tasyrik"
        else -> null
    }
}
