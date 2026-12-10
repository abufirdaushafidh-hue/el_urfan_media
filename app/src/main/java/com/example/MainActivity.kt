package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.ElUrfanDatabase
import com.example.data.local.LocalJournalRepository
import com.example.data.preferences.SettingsDataStore
import com.example.domain.IslamicContentData
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DhikrHadithScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.PrayerHomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.NurWaktuTheme
import com.example.ui.viewmodel.JournalViewModel
import com.example.ui.viewmodel.PrayerViewModel
import com.example.ui.viewmodel.UiState
import kotlinx.coroutines.launch
import java.util.Calendar

private enum class AppTab(
    val titleRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    PRAYER(R.string.nav_prayer, Icons.Rounded.Mosque, Icons.Outlined.Mosque, "nav_prayer"),
    CALENDAR(R.string.nav_calendar, Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
    DHIKR(R.string.nav_dhikr, Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "nav_dhikr"),
    NOTES(R.string.nav_notes, Icons.Rounded.EditNote, Icons.Outlined.EditNote, "nav_notes"),
    SETTINGS(R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ElUrfanApp()
        }
    }
}

@Composable
fun ElUrfanApp() {
    val prayerViewModel: PrayerViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                PrayerViewModel(
                    settingsStore = SettingsDataStore(app),
                    appContext = app
                )
            }
        }
    )

    val homeState by prayerViewModel.homeUiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = homeState.preferences.darkThemeEnabled ?: systemDark

    NurWaktuTheme(darkTheme = useDarkTheme) {
        MainAppShell(prayerViewModel = prayerViewModel)
    }
}

@Composable
private fun MainAppShell(
    prayerViewModel: PrayerViewModel
) {
    val scope = rememberCoroutineScope()
    val homeState by prayerViewModel.homeUiState.collectAsStateWithLifecycle()
    val calendarState by prayerViewModel.calendarUiState.collectAsStateWithLifecycle()
    val isDetectingGps by prayerViewModel.isDetectingLocation.collectAsStateWithLifecycle()
    val statusBanner by prayerViewModel.statusBanner.collectAsStateWithLifecycle()

    val todayKey = homeState.todayDateKey.ifBlank {
        val cal = Calendar.getInstance()
        "%04d-%02d-%02d".format(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    val journalViewModel: JournalViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dao = ElUrfanDatabase.getInstance(app).elUrfanDao()
                JournalViewModel(
                    repository = LocalJournalRepository(dao),
                    todayDateKey = todayKey
                )
            }
        }
    )

    val notesState by journalViewModel.notesState.collectAsStateWithLifecycle()
    val prayerLogState by journalViewModel.todayPrayerLog.collectAsStateWithLifecycle()
    val bookmarkedIds by journalViewModel.hadithBookmarks.collectAsStateWithLifecycle()
    val dhikrCounts by journalViewModel.dhikrCounts.collectAsStateWithLifecycle()
    val selectedDhikrPeriod by journalViewModel.selectedDhikrPeriod.collectAsStateWithLifecycle()
    val selectedHadithIndex by journalViewModel.selectedHadithIndex.collectAsStateWithLifecycle()
    val isSavingNote by journalViewModel.isSavingNote.collectAsStateWithLifecycle()
    val journalFeedback by journalViewModel.feedbackMessage.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.PRAYER) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            prayerViewModel.clearStatusBanner()
        }
    }

    LaunchedEffect(journalFeedback) {
        journalFeedback?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            journalViewModel.clearFeedback()
        }
    }

    val currentPrayerLog = (prayerLogState as? UiState.Success)?.data
    val dailyHadith = remember {
        IslamicContentData.hadithForDayOfYear(Calendar.getInstance().get(Calendar.DAY_OF_YEAR))
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(id = tab.titleRes)
                                    )
                                },
                                label = { Text(stringResource(id = tab.titleRes)) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.statusBarsPadding()
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(id = tab.titleRes)
                                    )
                                },
                                label = { Text(stringResource(id = tab.titleRes)) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                val screenModifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .statusBarsPadding()

                when (currentTab) {
                    AppTab.PRAYER -> PrayerHomeScreen(
                        homeState = homeState,
                        prayerLog = currentPrayerLog,
                        dailyHadith = dailyHadith,
                        isDetectingGps = isDetectingGps,
                        onDetectGps = prayerViewModel::detectGpsCity,
                        onSelectCity = prayerViewModel::selectCity,
                        onTogglePrayerMode = prayerViewModel::updatePrayerMode,
                        onTogglePrayerLog = { field ->
                            journalViewModel.togglePrayerLogField(todayKey, currentPrayerLog, field)
                        },
                        onNavigateToDhikr = { currentTab = AppTab.DHIKR },
                        onNavigateToCalendar = { currentTab = AppTab.CALENDAR },
                        modifier = screenModifier
                    )

                    AppTab.CALENDAR -> CalendarScreen(
                        state = calendarState,
                        hijriOffsetDays = homeState.preferences.hijriOffsetDays,
                        onPreviousMonth = prayerViewModel::previousMonth,
                        onNextMonth = prayerViewModel::nextMonth,
                        onGoToday = prayerViewModel::goToToday,
                        onSelectDay = prayerViewModel::selectCalendarDay,
                        onChangeHijriOffset = prayerViewModel::updateHijriOffset,
                        modifier = screenModifier
                    )

                    AppTab.DHIKR -> DhikrHadithScreen(
                        selectedPeriod = selectedDhikrPeriod,
                        dhikrCounts = dhikrCounts,
                        selectedHadithIndex = selectedHadithIndex,
                        bookmarkedIds = bookmarkedIds,
                        onSelectPeriod = journalViewModel::selectDhikrPeriod,
                        onIncrementDhikr = journalViewModel::incrementDhikr,
                        onResetDhikr = journalViewModel::resetDhikr,
                        onResetAllDhikr = journalViewModel::resetAllDhikr,
                        onPrevHadith = journalViewModel::previousHadith,
                        onNextHadith = journalViewModel::nextHadith,
                        onSelectHadithIndex = journalViewModel::selectHadithIndex,
                        onToggleBookmark = journalViewModel::toggleHadithBookmark,
                        modifier = screenModifier
                    )

                    AppTab.NOTES -> JournalScreen(
                        notesState = notesState,
                        prayerLog = currentPrayerLog,
                        todayDateKey = todayKey,
                        todayHijriLabel = homeState.hijriToday.formattedFull,
                        isSavingNote = isSavingNote,
                        onSaveNote = journalViewModel::saveNote,
                        onTogglePin = journalViewModel::toggleNotePin,
                        onDeleteNote = journalViewModel::deleteNote,
                        modifier = screenModifier
                    )

                    AppTab.SETTINGS -> SettingsScreen(
                        homeState = homeState,
                        onUpdateCalculationMethod = prayerViewModel::updateCalculationMethod,
                        onUpdateAsrMethod = prayerViewModel::updateAsrMethod,
                        onUpdatePrayerMode = prayerViewModel::updatePrayerMode,
                        onUpdateImsakReminder = prayerViewModel::updateImsakReminder,
                        onUpdatePreAdhanMinutes = prayerViewModel::updatePreAdhanMinutes,
                        onUpdateDarkTheme = prayerViewModel::updateDarkTheme,
                        onTestAdhan = prayerViewModel::testAdhanReminder,
                        onShowMessage = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        },
                        modifier = screenModifier
                    )
                }
            }
        }
    }
}
