package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.model.PrayerPreferences
import com.example.data.model.PrayerType
import com.example.data.preferences.SettingsDataStore
import com.example.domain.HijriCalendarHelper
import com.example.domain.PrayerCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

class PrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = SettingsDataStore(appContext).getSnapshot()
                appWidgetIds.forEach { widgetId ->
                    updateWidget(appContext, appWidgetManager, widgetId, prefs)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        fun refreshAllWidgets(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val componentName = ComponentName(appContext, PrayerWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(componentName)
            if (ids.isEmpty()) return

            CoroutineScope(Dispatchers.IO).launch {
                val prefs = SettingsDataStore(appContext).getSnapshot()
                ids.forEach { widgetId ->
                    updateWidget(appContext, manager, widgetId, prefs)
                }
            }
        }

        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            prefs: PrayerPreferences
        ) {
            val tz = TimeZone.getTimeZone(prefs.timeZoneId)
            val now = Calendar.getInstance(tz)
            val year = now.get(Calendar.YEAR)
            val month = now.get(Calendar.MONTH) + 1
            val day = now.get(Calendar.DAY_OF_MONTH)

            val todaySchedule = PrayerCalculator.calculateSchedule(year, month, day, prefs)
            val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
            val tomorrowSchedule = PrayerCalculator.calculateSchedule(
                tomorrow.get(Calendar.YEAR),
                tomorrow.get(Calendar.MONTH) + 1,
                tomorrow.get(Calendar.DAY_OF_MONTH),
                prefs
            )

            val hijri = HijriCalendarHelper.toHijriDate(
                year = year,
                month1to12 = month,
                day = day,
                offsetDays = prefs.hijriOffsetDays,
                timeZoneId = prefs.timeZoneId
            )

            val nextPrayer = PrayerCalculator.findNextPrayer(
                schedule = todaySchedule,
                tomorrowSchedule = tomorrowSchedule,
                nowMillis = now.timeInMillis,
                onlyObligatory = true
            )
            val remaining = PrayerCalculator.formatShortCountdown(nextPrayer.epochMillis, now.timeInMillis)

            val views = RemoteViews(context.packageName, R.layout.widget_prayer_times)
            views.setTextViewText(R.id.widget_city, prefs.cityName)
            views.setTextViewText(R.id.widget_hijri_date, hijri.formattedFull)
            views.setTextViewText(R.id.widget_next_label, "Berikutnya • ${nextPrayer.type.displayName}")
            views.setTextViewText(R.id.widget_next_time, "${nextPrayer.formattedTime} (-$remaining)")

            views.setTextViewText(R.id.time_subuh, todaySchedule.getTime(PrayerType.SUBUH)?.formattedTime ?: "--:--")
            views.setTextViewText(R.id.time_dzuhur, todaySchedule.getTime(PrayerType.DZUHUR)?.formattedTime ?: "--:--")
            views.setTextViewText(R.id.time_ashar, todaySchedule.getTime(PrayerType.ASHAR)?.formattedTime ?: "--:--")
            views.setTextViewText(R.id.time_maghrib, todaySchedule.getTime(PrayerType.MAGHRIB)?.formattedTime ?: "--:--")
            views.setTextViewText(R.id.time_isya, todaySchedule.getTime(PrayerType.ISYA)?.formattedTime ?: "--:--")

            val slotPairs = listOf(
                Triple(PrayerType.SUBUH, R.id.slot_subuh, R.id.label_subuh),
                Triple(PrayerType.DZUHUR, R.id.slot_dzuhur, R.id.label_dzuhur),
                Triple(PrayerType.ASHAR, R.id.slot_ashar, R.id.label_ashar),
                Triple(PrayerType.MAGHRIB, R.id.slot_maghrib, R.id.label_maghrib),
                Triple(PrayerType.ISYA, R.id.slot_isya, R.id.label_isya)
            )
            slotPairs.forEach { (type, slotId, labelId) ->
                val isHighlighted = type == nextPrayer.type
                views.setInt(
                    slotId,
                    "setBackgroundResource",
                    if (isHighlighted) R.drawable.widget_highlight_pill else 0
                )
                views.setTextColor(
                    labelId,
                    if (isHighlighted) 0xFFD9B25F.toInt() else 0xFFC4DDD4.toInt()
                )
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
