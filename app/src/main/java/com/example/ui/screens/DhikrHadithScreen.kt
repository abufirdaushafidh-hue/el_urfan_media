package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DhikrItem
import com.example.data.model.DhikrPeriod
import com.example.data.model.HadithItem
import com.example.domain.IslamicContentData
import com.example.ui.theme.AmiriArabicFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun DhikrHadithScreen(
    selectedPeriod: DhikrPeriod,
    dhikrCounts: Map<String, Int>,
    selectedHadithIndex: Int,
    bookmarkedIds: Set<String>,
    onSelectPeriod: (DhikrPeriod) -> Unit,
    onIncrementDhikr: (String, Int) -> Unit,
    onResetDhikr: (String) -> Unit,
    onResetAllDhikr: (DhikrPeriod) -> Unit,
    onPrevHadith: () -> Unit,
    onNextHadith: () -> Unit,
    onSelectHadithIndex: (Int) -> Unit,
    onToggleBookmark: (HadithItem, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Dzikir, 1 = Hadits

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter)
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                SegmentedButton(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("tab_dhikr")
                ) {
                    Text("Dzikir Pagi & Sore")
                }
                SegmentedButton(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("tab_hadith")
                ) {
                    Text("Hadits Harian")
                }
            }

            if (activeTab == 0) {
                DhikrTabContent(
                    selectedPeriod = selectedPeriod,
                    dhikrCounts = dhikrCounts,
                    onSelectPeriod = onSelectPeriod,
                    onIncrementDhikr = onIncrementDhikr,
                    onResetDhikr = onResetDhikr,
                    onResetAllDhikr = onResetAllDhikr
                )
            } else {
                HadithTabContent(
                    selectedHadithIndex = selectedHadithIndex,
                    bookmarkedIds = bookmarkedIds,
                    onPrevHadith = onPrevHadith,
                    onNextHadith = onNextHadith,
                    onSelectHadithIndex = onSelectHadithIndex,
                    onToggleBookmark = onToggleBookmark
                )
            }
        }
    }
}

@Composable
private fun DhikrTabContent(
    selectedPeriod: DhikrPeriod,
    dhikrCounts: Map<String, Int>,
    onSelectPeriod: (DhikrPeriod) -> Unit,
    onIncrementDhikr: (String, Int) -> Unit,
    onResetDhikr: (String) -> Unit,
    onResetAllDhikr: (DhikrPeriod) -> Unit
) {
    val list = remember(selectedPeriod) {
        when (selectedPeriod) {
            DhikrPeriod.PAGI -> IslamicContentData.morningDhikr
            DhikrPeriod.SORE -> IslamicContentData.eveningDhikr
        }
    }
    val completedCount = list.count { (dhikrCounts[it.id] ?: 0) >= it.targetCount }
    val progress = if (list.isNotEmpty()) completedCount.toFloat() / list.size else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DhikrPeriodChip(
                    period = DhikrPeriod.PAGI,
                    selected = selectedPeriod == DhikrPeriod.PAGI,
                    onClick = { onSelectPeriod(DhikrPeriod.PAGI) },
                    modifier = Modifier.weight(1f)
                )
                DhikrPeriodChip(
                    period = DhikrPeriod.SORE,
                    selected = selectedPeriod == DhikrPeriod.SORE,
                    onClick = { onSelectPeriod(DhikrPeriod.SORE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedPeriod.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = selectedPeriod.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        TextButton(onClick = { onResetAllDhikr(selectedPeriod) }) {
                            Text("Ulang Semua")
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$completedCount dari ${list.size} bacaan selesai",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        items(list, key = { it.id }) { item ->
            val currentCount = dhikrCounts[item.id] ?: 0
            DhikrCard(
                item = item,
                currentCount = currentCount,
                onTapCount = { onIncrementDhikr(item.id, item.targetCount) },
                onReset = { onResetDhikr(item.id) }
            )
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun DhikrPeriodChip(
    period: DhikrPeriod,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Icon(
                imageVector = if (period == DhikrPeriod.PAGI) Icons.Rounded.WbTwilight else Icons.Rounded.NightsStay,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = period.title,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun DhikrCard(
    item: DhikrItem,
    currentCount: Int,
    onTapCount: () -> Unit,
    onReset: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val isDone = currentCount >= item.targetCount
    var expandedTranslation by remember { mutableStateOf(true) }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isDone) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (isDone) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Selesai",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${item.targetCount}x",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = item.arabic,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AmiriArabicFontFamily,
                    fontSize = 24.sp,
                    lineHeight = 42.sp
                ),
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.transliteration,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )

            AnimatedVisibility(visible = expandedTranslation) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = item.translation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Fadhilah: ${item.benefit}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { expandedTranslation = !expandedTranslation }) {
                    Text(if (expandedTranslation) "Sembunyikan Arti" else "Lihat Arti & Dalil")
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (currentCount > 0) {
                        IconButton(
                            onClick = onReset,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reset hitungan ${item.title}"
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (!isDone) {
                                val next = currentCount + 1
                                haptics.performHapticFeedback(
                                    if (next >= item.targetCount) HapticFeedbackType.LongPress
                                    else HapticFeedbackType.TextHandleMove
                                )
                                onTapCount()
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("tasbih_button_${item.id}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(22.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = { currentCount.toFloat() / item.targetCount.coerceAtLeast(1) },
                                color = MaterialTheme.colorScheme.onPrimary,
                                trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f),
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$currentCount / ${item.targetCount}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HadithTabContent(
    selectedHadithIndex: Int,
    bookmarkedIds: Set<String>,
    onPrevHadith: () -> Unit,
    onNextHadith: () -> Unit,
    onSelectHadithIndex: (Int) -> Unit,
    onToggleBookmark: (HadithItem, Boolean) -> Unit
) {
    var onlyBookmarked by remember { mutableStateOf(false) }
    val allHadiths = IslamicContentData.dailyHadiths
    val currentHadith = allHadiths.getOrElse(selectedHadithIndex) { allHadiths.first() }
    val isCurrentBookmarked = currentHadith.id in bookmarkedIds

    val listToDisplay = remember(onlyBookmarked, bookmarkedIds) {
        if (onlyBookmarked) allHadiths.filter { it.id in bookmarkedIds } else allHadiths
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "HADITS PILIHAN • ${currentHadith.topic.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        IconButton(
                            onClick = { onToggleBookmark(currentHadith, isCurrentBookmarked) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("bookmark_hadith_button")
                        ) {
                            Icon(
                                imageVector = if (isCurrentBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (isCurrentBookmarked) "Hapus penanda hadits" else "Simpan hadits",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = currentHadith.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = currentHadith.arabic,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = AmiriArabicFontFamily,
                            fontSize = 23.sp,
                            lineHeight = 40.sp
                        ),
                        textAlign = TextAlign.End,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "\"${currentHadith.translation}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.94f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = currentHadith.narrator,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Hikmah: ${currentHadith.reflection}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onPrevHadith,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Hadits sebelumnya",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Text(
                            text = "${selectedHadithIndex + 1} / ${allHadiths.size}",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        IconButton(
                            onClick = onNextHadith,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Hadits berikutnya",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !onlyBookmarked,
                    onClick = { onlyBookmarked = false },
                    label = { Text("Semua Hadits (${allHadiths.size})") }
                )
                FilterChip(
                    selected = onlyBookmarked,
                    onClick = { onlyBookmarked = true },
                    label = { Text("Tersimpan (${bookmarkedIds.size})") }
                )
            }
        }

        if (listToDisplay.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Belum ada hadits yang disimpan. Tekan ikon penanda di atas untuk menyimpan hadits favorit Anda.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            itemsIndexed(listToDisplay, key = { _, h -> h.id }) { _, hadith ->
                val actualIndex = allHadiths.indexOfFirst { it.id == hadith.id }.coerceAtLeast(0)
                val isSelected = actualIndex == selectedHadithIndex
                val isSaved = hadith.id in bookmarkedIds

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        }
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectHadithIndex(actualIndex) }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${hadith.topic} • ${hadith.narrator}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = hadith.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(
                            onClick = { onToggleBookmark(hadith, isSaved) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Simpan hadits ${hadith.title}",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
