package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.example.data.model.AdhanReminderMode
import com.example.data.preferences.SettingsDataStore
import com.example.widget.PrayerWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AdhanAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == AdhanNotificationHelper.ACTION_STOP_ADHAN) {
            AdhanNotificationHelper.stopAdhanChime()
            val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
            if (notifId != -1) {
                NotificationManagerCompat.from(context).cancel(notifId)
            }
            return
        }

        val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: return
        val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME) ?: "--:--"
        val cityName = intent.getStringExtra(EXTRA_CITY_NAME) ?: "Jakarta"
        val modeName = intent.getStringExtra(EXTRA_MODE) ?: AdhanReminderMode.ADHAN_ALARM.name
        val isPreReminder = intent.getBooleanExtra(EXTRA_IS_PRE_REMINDER, false)
        val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, 1001)

        val mode = AdhanReminderMode.entries.firstOrNull { it.name == modeName }
            ?: AdhanReminderMode.ADHAN_ALARM

        AdhanNotificationHelper.showPrayerNotification(
            context = context,
            notificationId = notifId,
            prayerName = prayerName,
            prayerTime = prayerTime,
            cityName = cityName,
            mode = mode,
            isPreReminder = isPreReminder
        )

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = SettingsDataStore(context.applicationContext).getSnapshot()
                AdhanScheduler.scheduleUpcomingPrayers(context.applicationContext, prefs)
                PrayerWidgetProvider.refreshAllWidgets(context.applicationContext)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"
        const val EXTRA_CITY_NAME = "extra_city_name"
        const val EXTRA_MODE = "extra_mode"
        const val EXTRA_IS_PRE_REMINDER = "extra_is_pre_reminder"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    }
}
