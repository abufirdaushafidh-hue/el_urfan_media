package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.preferences.SettingsDataStore
import com.example.widget.PrayerWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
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
    }
}
