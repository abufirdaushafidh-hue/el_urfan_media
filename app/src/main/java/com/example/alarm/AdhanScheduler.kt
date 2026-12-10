package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.model.AdhanReminderMode
import com.example.data.model.PrayerPreferences
import com.example.data.model.PrayerTimeItem
import com.example.data.model.PrayerType
import com.example.domain.PrayerCalculator
import java.util.Calendar
import java.util.TimeZone

object AdhanScheduler {

    private val schedulableTypes = listOf(
        PrayerType.IMSAK,
        PrayerType.SUBUH,
        PrayerType.DZUHUR,
        PrayerType.ASHAR,
        PrayerType.MAGHRIB,
        PrayerType.ISYA
    )

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }

    fun scheduleUpcomingPrayers(context: Context, prefs: PrayerPreferences) {
        AdhanNotificationHelper.ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val tz = TimeZone.getTimeZone(prefs.timeZoneId)
        val now = Calendar.getInstance(tz)
        val nowMillis = now.timeInMillis

        val todaySchedule = PrayerCalculator.calculateSchedule(
            year = now.get(Calendar.YEAR),
            month1to12 = now.get(Calendar.MONTH) + 1,
            day = now.get(Calendar.DAY_OF_MONTH),
            preferences = prefs
        )

        val tomorrowCal = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val tomorrowSchedule = PrayerCalculator.calculateSchedule(
            year = tomorrowCal.get(Calendar.YEAR),
            month1to12 = tomorrowCal.get(Calendar.MONTH) + 1,
            day = tomorrowCal.get(Calendar.DAY_OF_MONTH),
            preferences = prefs
        )

        schedulableTypes.forEachIndexed { index, prayerType ->
            val mode = prefs.modeFor(prayerType)
            val mainRequestCode = 2000 + index
            val preRequestCode = 3000 + index

            val todayItem = todaySchedule.getTime(prayerType)
            val tomorrowItem = tomorrowSchedule.getTime(prayerType)
            val nextItem = when {
                todayItem != null && todayItem.epochMillis > nowMillis + 2_000L -> todayItem
                else -> tomorrowItem
            }

            if (mode == AdhanReminderMode.SILENT || nextItem == null) {
                cancelAlarm(context, alarmManager, mainRequestCode)
                cancelAlarm(context, alarmManager, preRequestCode)
            } else {
                scheduleSingleAlarm(
                    context = context,
                    alarmManager = alarmManager,
                    requestCode = mainRequestCode,
                    triggerAtMillis = nextItem.epochMillis,
                    item = nextItem,
                    cityName = prefs.cityName,
                    mode = mode,
                    isPreReminder = false
                )

                if (prefs.preAdhanMinutes > 0 && prayerType.isObligatory) {
                    val preTrigger = nextItem.epochMillis - prefs.preAdhanMinutes * 60_000L
                    if (preTrigger > nowMillis + 2_000L) {
                        scheduleSingleAlarm(
                            context = context,
                            alarmManager = alarmManager,
                            requestCode = preRequestCode,
                            triggerAtMillis = preTrigger,
                            item = nextItem,
                            cityName = prefs.cityName,
                            mode = AdhanReminderMode.NOTIFICATION_ONLY,
                            isPreReminder = true
                        )
                    } else {
                        cancelAlarm(context, alarmManager, preRequestCode)
                    }
                } else {
                    cancelAlarm(context, alarmManager, preRequestCode)
                }
            }
        }
    }

    private fun scheduleSingleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        triggerAtMillis: Long,
        item: PrayerTimeItem,
        cityName: String,
        mode: AdhanReminderMode,
        isPreReminder: Boolean
    ) {
        val intent = Intent(context, AdhanAlarmReceiver::class.java).apply {
            putExtra(AdhanAlarmReceiver.EXTRA_PRAYER_NAME, item.type.displayName)
            putExtra(AdhanAlarmReceiver.EXTRA_PRAYER_TIME, item.formattedTime)
            putExtra(AdhanAlarmReceiver.EXTRA_CITY_NAME, cityName)
            putExtra(AdhanAlarmReceiver.EXTRA_MODE, mode.name)
            putExtra(AdhanAlarmReceiver.EXTRA_IS_PRE_REMINDER, isPreReminder)
            putExtra(AdhanAlarmReceiver.EXTRA_NOTIFICATION_ID, requestCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun cancelAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int
    ) {
        val intent = Intent(context, AdhanAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
