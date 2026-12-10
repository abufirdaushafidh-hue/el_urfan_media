package com.example.ui.screens

import android.Manifest
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.alarm.AdhanScheduler
import com.example.data.model.AdhanReminderMode
import com.example.data.model.AsrJuristicMethod
import com.example.data.model.CalculationMethod
import com.example.data.model.PrayerPreferences
import com.example.data.model.PrayerType
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.PrayerHomeUiState
import com.example.widget.PrayerWidgetProvider

@Composable
fun SettingsScreen(
    homeState: PrayerHomeUiState,
    onUpdateCalculationMethod: (CalculationMethod) -> Unit,
    onUpdateAsrMethod: (AsrJuristicMethod) -> Unit,
    onUpdatePrayerMode: (PrayerType, AdhanReminderMode) -> Unit,
    onUpdateImsakReminder: (Boolean) -> Unit,
    onUpdatePreAdhanMinutes: (Int) -> Unit,
    onUpdateDarkTheme: (Boolean?) -> Unit,
    onTestAdhan: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs: PrayerPreferences = homeState.preferences

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    val canExactAlarm = remember(homeState) { AdhanScheduler.canScheduleExactAlarms(context) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Local Private Mode Card (No Login Required)
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "el_urfan • Mode Pribadi Offline",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(id = R.string.local_privacy_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                // Practical Homescreen Widget Preview & Pin Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Widgets,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Widget Homescreen el_urfan",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Pantau waktu sholat berikutnya dan tanggal Hijriyah langsung dari layar utama ponsel Anda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF0D4F3C), Color(0xFF072B20))
                                    )
                                )
                                .padding(14.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = prefs.cityName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(0xFFD9B25F)
                                        )
                                        Text(
                                            text = homeState.hijriToday.formattedFull,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFC4DDD4)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Berikutnya • ${homeState.nextPrayer?.type?.displayName ?: "Dzuhur"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFC4DDD4)
                                        )
                                        Text(
                                            text = homeState.nextPrayer?.formattedTime ?: "--:--",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    val schedule = homeState.todaySchedule
                                    listOf(
                                        PrayerType.SUBUH,
                                        PrayerType.DZUHUR,
                                        PrayerType.ASHAR,
                                        PrayerType.MAGHRIB,
                                        PrayerType.ISYA
                                    ).forEach { p ->
                                        val isActive = homeState.nextPrayer?.type == p
                                        Surface(
                                            color = if (isActive) Color(0x33D9B25F) else Color.Transparent,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = p.displayName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isActive) Color(0xFFD9B25F) else Color(0xFFC4DDD4)
                                                )
                                                Text(
                                                    text = schedule?.getTime(p)?.formattedTime ?: "--:--",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    val manager = context.getSystemService(AppWidgetManager::class.java)
                                    val provider = ComponentName(context, PrayerWidgetProvider::class.java)
                                    if (manager != null && manager.isRequestPinAppWidgetSupported) {
                                        manager.requestPinAppWidget(provider, null, null)
                                    } else {
                                        onShowMessage("Tekan lama layar utama ponsel > Widget > pilih el_urfan.")
                                    }
                                } else {
                                    onShowMessage("Tekan lama layar utama ponsel > Widget > pilih el_urfan.")
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("pin_widget_button")
                        ) {
                            Text("Pasang Widget ke Homescreen")
                        }
                    }
                }
            }

            item {
                // Automatic Adhan Reminders Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Pengingat Adzan Otomatis",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            OutlinedButton(
                                onClick = {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Izinkan Notifikasi Adzan")
                            }
                        }

                        if (!canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Alarm, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Aktifkan Alarm Akurat (Exact Alarm)")
                            }
                        }

                        listOf(
                            PrayerType.SUBUH,
                            PrayerType.DZUHUR,
                            PrayerType.ASHAR,
                            PrayerType.MAGHRIB,
                            PrayerType.ISYA
                        ).forEach { prayer ->
                            val mode = prefs.modeFor(prayer)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        val nextMode = when (mode) {
                                            AdhanReminderMode.ADHAN_ALARM -> AdhanReminderMode.NOTIFICATION_ONLY
                                            AdhanReminderMode.NOTIFICATION_ONLY -> AdhanReminderMode.SILENT
                                            AdhanReminderMode.SILENT -> AdhanReminderMode.ADHAN_ALARM
                                        }
                                        onUpdatePrayerMode(prayer, nextMode)
                                    }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = prayer.displayName,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Surface(
                                    color = if (mode == AdhanReminderMode.SILENT) {
                                        MaterialTheme.colorScheme.surfaceContainer
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    },
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (mode == AdhanReminderMode.SILENT) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Pengingat Waktu Imsak",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Switch(
                                checked = prefs.imsakReminderEnabled,
                                onCheckedChange = onUpdateImsakReminder
                            )
                        }

                        Text(
                            text = "Pengingat Sebelum Adzan",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            listOf(0, 5, 10, 15).forEach { mins ->
                                FilterChip(
                                    selected = prefs.preAdhanMinutes == mins,
                                    onClick = { onUpdatePreAdhanMinutes(mins) },
                                    label = { Text(if (mins == 0) "Mati" else "$mins menit") }
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onTestAdhan()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("test_adhan_button")
                        ) {
                            Text("Uji Notifikasi Pengingat Adzan")
                        }
                    }
                }
            }

            item {
                // Calculation & Theme Preferences Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Metode Hisab & Tampilan",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Metode Perhitungan Waktu Sholat",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CalculationMethod.entries.forEach { method ->
                                FilterChip(
                                    selected = prefs.calculationMethod == method,
                                    onClick = { onUpdateCalculationMethod(method) },
                                    label = { Text(method.displayName) }
                                )
                            }
                        }

                        Text(
                            text = "Mazhab Waktu Ashar",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AsrJuristicMethod.entries.forEach { asr ->
                                FilterChip(
                                    selected = prefs.asrMethod == asr,
                                    onClick = { onUpdateAsrMethod(asr) },
                                    label = { Text(asr.displayName) }
                                )
                            }
                        }

                        Text(
                            text = "Tema Tampilan",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = prefs.darkThemeEnabled == null,
                                onClick = { onUpdateDarkTheme(null) },
                                label = { Text("Sistem") }
                            )
                            FilterChip(
                                selected = prefs.darkThemeEnabled == false,
                                onClick = { onUpdateDarkTheme(false) },
                                label = { Text("Terang") }
                            )
                            FilterChip(
                                selected = prefs.darkThemeEnabled == true,
                                onClick = { onUpdateDarkTheme(true) },
                                label = { Text("Gelap") }
                            )
                        }
                    }
                }
            }
        }
    }
}
