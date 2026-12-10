package com.example.alarm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.AdhanReminderMode

object AdhanNotificationHelper {

    const val CHANNEL_ADHAN = "el_urfan_adhan_channel"
    const val CHANNEL_REMINDER = "el_urfan_reminder_channel"
    const val ACTION_STOP_ADHAN = "com.example.action.STOP_ADHAN"

    @Volatile
    private var activePlayer: MediaPlayer? = null

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val adhanChannel = NotificationChannel(
            CHANNEL_ADHAN,
            "Pengingat Adzan Otomatis",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifikasi dan suara panggilan waktu sholat"
            enableVibration(true)
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
        }

        val reminderChannel = NotificationChannel(
            CHANNEL_REMINDER,
            "Pengingat Menjelang Sholat",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Pengingat beberapa menit sebelum waktu sholat tiba"
            enableVibration(true)
        }

        manager.createNotificationChannel(adhanChannel)
        manager.createNotificationChannel(reminderChannel)
    }

    fun showPrayerNotification(
        context: Context,
        notificationId: Int,
        prayerName: String,
        prayerTime: String,
        cityName: String,
        mode: AdhanReminderMode,
        isPreReminder: Boolean
    ) {
        if (mode == AdhanReminderMode.SILENT) return
        ensureChannels(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(context, AdhanAlarmReceiver::class.java).apply {
            action = ACTION_STOP_ADHAN
            putExtra(AdhanAlarmReceiver.EXTRA_NOTIFICATION_ID, notificationId)
        }
        val stopPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + 5000,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isPreReminder) {
            "Menjelang Waktu $prayerName ($prayerTime)"
        } else {
            "Waktu Sholat $prayerName Telah Tiba"
        }
        val body = if (isPreReminder) {
            "Bersiap menunaikan sholat $prayerName untuk wilayah $cityName."
        } else {
            "Pukul $prayerTime untuk wilayah $cityName. Mari tunaikan sholat tepat waktu."
        }

        val channelId = if (!isPreReminder && mode == AdhanReminderMode.ADHAN_ALARM) {
            CHANNEL_ADHAN
        } else {
            CHANNEL_REMINDER
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (channelId == CHANNEL_ADHAN) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)

        if (!isPreReminder && mode == AdhanReminderMode.ADHAN_ALARM) {
            builder.addAction(0, "Hentikan Suara", stopPendingIntent)
            playAdhanChime(context)
        }

        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    }

    fun playAdhanChime(context: Context) {
        stopAdhanChime()
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                ?: return
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(context.applicationContext, uri)
                isLooping = false
                setOnCompletionListener { mp ->
                    mp.release()
                    if (activePlayer === mp) activePlayer = null
                }
                setOnPreparedListener { mp -> mp.start() }
                prepareAsync()
            }
            activePlayer = player
        } catch (_: Exception) {
            // Gracefully ignore if device audio stream is unavailable
        }
    }

    fun stopAdhanChime() {
        try {
            activePlayer?.let { player ->
                if (player.isPlaying) player.stop()
                player.release()
            }
        } catch (_: Exception) {
        } finally {
            activePlayer = null
        }
    }
}
