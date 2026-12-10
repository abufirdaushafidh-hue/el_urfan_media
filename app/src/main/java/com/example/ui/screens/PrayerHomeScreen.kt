package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AdhanReminderMode
import com.example.data.model.CityLocation
import com.example.data.model.HadithItem
import com.example.data.model.PrayerLog
import com.example.data.model.PrayerType
import com.example.ui.components.CityPickerSheet
import com.example.ui.components.QiblaCompassSheet
import com.example.ui.theme.AmiriArabicFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.PrayerHomeUiState
import kotlin.math.roundToInt

@Composable
fun PrayerHomeScreen(
    homeState: PrayerHomeUiState,
    prayerLog: PrayerLog?,
    dailyHadith: HadithItem,
    isDetectingGps: Boolean,
    onDetectGps: () -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onTogglePrayerMode: (PrayerType, AdhanReminderMode) -> Unit,
    onTogglePrayerLog: (String) -> Unit,
    onNavigateToDhikr: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCityPicker by remember { mutableStateOf(false) }
    var showQiblaSheet by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onDetectGps()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val schedule = homeState.todaySchedule
    val nextPrayer = homeState.nextPrayer
    val prefs = homeState.preferences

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
                // Hero Next Prayer Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_mosque_dawn),
                        contentDescription = "Latar masjid el_urfan",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF072B20).copy(alpha = 0.72f),
                                        Color(0xFF062018).copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showCityPicker = true }
                                    .testTag("city_picker_chip")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = "Lokasi sholat",
                                        tint = Color(0xFFFFD885),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = prefs.cityName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Surface(
                                color = Color(0xFFD9B25F).copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showQiblaSheet = true }
                                    .testTag("qibla_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Explore,
                                        contentDescription = "Kompas Kiblat",
                                        tint = Color(0xFFFFE5B5),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Kiblat ${schedule?.qiblaBearingDegrees?.roundToInt() ?: 295}°",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFFFE5B5)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = homeState.hijriToday.formattedFull,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFFD885),
                            modifier = Modifier.clickable { onNavigateToCalendar() }
                        )
                        Text(
                            text = homeState.gregorianLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.80f)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "SHOLAT BERIKUTNYA",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFC4DDD4)
                                )
                                Text(
                                    text = nextPrayer?.type?.displayName ?: "Dzuhur",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Pukul ${nextPrayer?.formattedTime ?: "--:--"} • ${prefs.calculationMethod.displayName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }

                            Surface(
                                color = Color.Black.copy(alpha = 0.34f),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = "Menuju adzan",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFFD885)
                                    )
                                    Text(
                                        text = "-${homeState.countdownText}",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                // Daily Worship Checklist Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Mutaba'ah Ibadah Hari Ini",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                val doneCount = prayerLog?.completedPrayerCount ?: 0
                                Text(
                                    text = "$doneCount/5 Sholat",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WorshipTogglePill("Subuh", prayerLog?.subuhDone == true) {
                                onTogglePrayerLog("subuhDone")
                            }
                            WorshipTogglePill("Dzuhur", prayerLog?.dzuhurDone == true) {
                                onTogglePrayerLog("dzuhurDone")
                            }
                            WorshipTogglePill("Ashar", prayerLog?.asharDone == true) {
                                onTogglePrayerLog("asharDone")
                            }
                            WorshipTogglePill("Maghrib", prayerLog?.maghribDone == true) {
                                onTogglePrayerLog("maghribDone")
                            }
                            WorshipTogglePill("Isya", prayerLog?.isyaDone == true) {
                                onTogglePrayerLog("isyaDone")
                            }
                            WorshipTogglePill("Dzikir Pagi", prayerLog?.dzikirPagiDone == true) {
                                onTogglePrayerLog("dzikirPagiDone")
                            }
                            WorshipTogglePill("Dzikir Sore", prayerLog?.dzikirSoreDone == true) {
                                onTogglePrayerLog("dzikirSoreDone")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Jadwal Sholat Hari Ini",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            val itemsList = schedule?.items.orEmpty()
            items(itemsList, key = { it.type.name }) { item ->
                val isNext = nextPrayer?.type == item.type
                val mode = prefs.modeFor(item.type)
                val supportsReminder = item.type.isObligatory || item.type == PrayerType.IMSAK

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isNext) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        }
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = item.type.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isNext) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.type.arabicName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = AmiriArabicFontFamily,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                if (isNext) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = "Berikutnya",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            if (supportsReminder) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = item.formattedTime,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (isNext) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )

                        if (supportsReminder) {
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    val nextMode = when (mode) {
                                        AdhanReminderMode.ADHAN_ALARM -> AdhanReminderMode.NOTIFICATION_ONLY
                                        AdhanReminderMode.NOTIFICATION_ONLY -> AdhanReminderMode.SILENT
                                        AdhanReminderMode.SILENT -> AdhanReminderMode.ADHAN_ALARM
                                    }
                                    onTogglePrayerMode(item.type, nextMode)
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("toggle_adhan_${item.type.name.lowercase()}")
                            ) {
                                Icon(
                                    imageVector = when (mode) {
                                        AdhanReminderMode.ADHAN_ALARM -> Icons.Rounded.NotificationsActive
                                        AdhanReminderMode.NOTIFICATION_ONLY -> Icons.Rounded.NotificationsNone
                                        AdhanReminderMode.SILENT -> Icons.Rounded.NotificationsOff
                                    },
                                    contentDescription = "Ubah pengingat ${item.type.displayName}",
                                    tint = if (mode == AdhanReminderMode.SILENT) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(12.dp))
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            item {
                // Daily Hadith Spotlight Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    ),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Hadits Hari Ini • ${dailyHadith.topic}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            TextButton(onClick = onNavigateToDhikr) {
                                Text("Dzikir & Hadits")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "\"${dailyHadith.translation}\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = dailyHadith.narrator,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        FilledTonalButton(
                            onClick = onNavigateToDhikr,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Baca Dzikir Pagi & Sore")
                        }
                    }
                }
            }
        }
    }

    if (showCityPicker) {
        CityPickerSheet(
            currentCityName = prefs.cityName,
            isDetectingGps = isDetectingGps,
            onDetectGpsClick = {
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            },
            onCitySelected = onSelectCity,
            onDismiss = { showCityPicker = false }
        )
    }

    if (showQiblaSheet) {
        QiblaCompassSheet(
            cityName = prefs.cityName,
            qiblaBearingDegrees = schedule?.qiblaBearingDegrees ?: 295.0,
            onDismiss = { showQiblaSheet = false }
        )
    }
}

@Composable
private fun WorshipTogglePill(
    label: String,
    checked: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (checked) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            if (checked) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (checked) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}
