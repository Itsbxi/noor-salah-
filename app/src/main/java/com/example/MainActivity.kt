package com.example

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sound.RetroSfx
import com.example.ui.SalahViewModel
import com.example.ui.components.AudioMiniPlayerBar
import com.example.ui.components.LocationPickerDialog
import com.example.ui.screens.PrayerHomeScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TrackerScreen
import com.example.ui.theme.NoorSalahTheme

private enum class AppDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    PRAYER("prayer", R.string.nav_prayer, Icons.Rounded.AccessTimeFilled, Icons.Outlined.AccessTime),
    QIBLA("qibla", R.string.nav_qibla, Icons.Rounded.Explore, Icons.Outlined.Explore),
    QURAN("quran", R.string.nav_quran, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    TRACKER("tracker", R.string.nav_tracker, Icons.Rounded.AutoGraph, Icons.Outlined.AutoGraph),
    SETTINGS("settings", R.string.nav_settings, Icons.Rounded.Tune, Icons.Outlined.Tune),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoorSalahRoot()
        }
    }
}

@Composable
private fun NoorSalahRoot(viewModel: SalahViewModel = viewModel()) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val dashboard by viewModel.dashboard.collectAsStateWithLifecycle()
    val todayLogs by viewModel.todayLogs.collectAsStateWithLifecycle()
    val selectedDateKey by viewModel.selectedTrackerDateKey.collectAsStateWithLifecycle()
    val selectedDayLogs by viewModel.selectedDayLogs.collectAsStateWithLifecycle()
    val selectedDayNote by viewModel.selectedDayNote.collectAsStateWithLifecycle()
    val monthlyStats by viewModel.monthlyStats.collectAsStateWithLifecycle()
    val readerState by viewModel.readerState.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val offlineAudio by viewModel.offlineAudio.collectAsStateWithLifecycle()
    val isFetchingLocation by viewModel.isFetchingLocation.collectAsStateWithLifecycle()
    val locationFeedback by viewModel.locationFeedback.collectAsStateWithLifecycle()

    var currentDest by remember { mutableStateOf(AppDestination.PRAYER) }
    var showLocationDialog by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.fetchGpsLocation()
        }
    }

    val requestGps: () -> Unit = {
        viewModel.playSfx(RetroSfx.TAP)
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION,
            ),
        )
    }

    if (currentDest != AppDestination.PRAYER && readerState.surahNumber == null) {
        BackHandler {
            viewModel.playSfx(RetroSfx.TAB)
            currentDest = AppDestination.PRAYER
        }
    }

    NoorSalahTheme(palette = prefs.palette, themeMode = prefs.themeMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail) {
                        Column(modifier = Modifier.navigationBarsPadding()) {
                            AudioMiniPlayerBar(
                                state = audioState,
                                onPlayPause = viewModel::toggleAudioPlayPause,
                                onPrev = viewModel::skipPrevSurah,
                                onNext = viewModel::skipNextSurah,
                                onSeek = viewModel::seekAudio,
                                onCycleSpeed = viewModel::cycleAudioSpeed,
                                onToggleRepeat = viewModel::toggleAudioRepeat,
                                onDismiss = viewModel::dismissAudioPlayer,
                            )
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                tonalElevation = 4.dp,
                            ) {
                                AppDestination.entries.forEach { dest ->
                                    val selected = currentDest == dest
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            if (currentDest != dest) {
                                                viewModel.playSfx(RetroSfx.TAB)
                                                currentDest = dest
                                            } else {
                                                viewModel.playSfx(RetroSfx.TAP)
                                            }
                                        },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes),
                                            )
                                        },
                                        label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                        modifier = Modifier.testTag("nav_${dest.route}"),
                                    )
                                }
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            Spacer(modifier = Modifier.weight(0.5f))
                            AppDestination.entries.forEach { dest ->
                                val selected = currentDest == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        viewModel.playSfx(if (currentDest != dest) RetroSfx.TAB else RetroSfx.TAP)
                                        currentDest = dest
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    modifier = Modifier.testTag("rail_${dest.route}"),
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Box(modifier = Modifier.weight(1f)) {
                            when (currentDest) {
                                AppDestination.PRAYER -> PrayerHomeScreen(
                                    dashboard = dashboard,
                                    prefs = prefs,
                                    todayLogs = todayLogs,
                                    onToggleSound = viewModel::toggleSoundEnabled,
                                    onToggleAzan = viewModel::toggleAzanForPrayer,
                                    onTogglePrayerDone = viewModel::quickToggleTodayPrayer,
                                    onSelectPalette = viewModel::setPalette,
                                    onNavigateTo = { route ->
                                        viewModel.playSfx(RetroSfx.TAB)
                                        AppDestination.entries.firstOrNull { it.route == route }?.let {
                                            currentDest = it
                                        }
                                    },
                                    onOpenLocationPicker = {
                                        viewModel.playSfx(RetroSfx.TAP)
                                        showLocationDialog = true
                                    },
                                )
                                AppDestination.QIBLA -> QiblaScreen(
                                    cityName = prefs.cityName,
                                    qiblaBearing = dashboard.qiblaBearing,
                                    distanceKm = dashboard.distanceToKaabaKm,
                                    onPlaySfx = viewModel::playSfx,
                                    onOpenLocationPicker = {
                                        viewModel.playSfx(RetroSfx.TAP)
                                        showLocationDialog = true
                                    },
                                )
                                AppDestination.QURAN -> QuranScreen(
                                    prefs = prefs,
                                    readerState = readerState,
                                    audioState = audioState,
                                    bookmarks = bookmarks,
                                    offlineAudio = offlineAudio,
                                    onOpenSurah = viewModel::openSurah,
                                    onCloseSurah = viewModel::closeSurah,
                                    onPlayOrToggleSurah = viewModel::playOrToggleSurah,
                                    onDownloadSurah = viewModel::downloadSurahAudio,
                                    onDeleteOfflineAudio = viewModel::deleteOfflineAudio,
                                    onSelectTranslation = viewModel::setTranslation,
                                    onSelectReciter = viewModel::setReciter,
                                    onArabicFontSizeChange = viewModel::setArabicFontSize,
                                    onToggleTransliteration = viewModel::setShowTransliteration,
                                    onToggleTranslation = viewModel::setShowTranslation,
                                    onToggleBookmark = viewModel::toggleBookmark,
                                )
                                AppDestination.TRACKER -> TrackerScreen(
                                    selectedDateKey = selectedDateKey,
                                    selectedDayLogs = selectedDayLogs,
                                    selectedDayNote = selectedDayNote,
                                    stats = monthlyStats,
                                    onSelectDate = viewModel::selectTrackerDate,
                                    onLogPrayer = viewModel::logPrayer,
                                    onSaveNote = viewModel::saveDailyNote,
                                    onShiftMonth = viewModel::shiftMonth,
                                )
                                AppDestination.SETTINGS -> SettingsScreen(
                                    prefs = prefs,
                                    offlineAudio = offlineAudio,
                                    isFetchingLocation = isFetchingLocation,
                                    locationFeedback = locationFeedback,
                                    onSelectPalette = viewModel::setPalette,
                                    onSelectThemeMode = viewModel::setThemeMode,
                                    onToggleSoundEnabled = viewModel::toggleSoundEnabled,
                                    onSelectSoundPack = viewModel::setSoundPack,
                                    onSoundVolumeChange = viewModel::setSoundVolume,
                                    onPreviewSfx = viewModel::playSfx,
                                    onFetchGps = requestGps,
                                    onOpenLocationPicker = {
                                        viewModel.playSfx(RetroSfx.TAP)
                                        showLocationDialog = true
                                    },
                                    onSelectCalcMethod = viewModel::setCalcMethod,
                                    onSelectAsrSchool = viewModel::setAsrSchool,
                                    onToggle24Hour = viewModel::setUse24Hour,
                                    onToggleAzanPrayer = viewModel::toggleAzanForPrayer,
                                    onSelectAzanStyle = viewModel::setAzanSoundStyle,
                                    onSelectAzanLead = viewModel::setAzanLeadMinutes,
                                    onTestAzan = viewModel::triggerTestAzan,
                                    onDeleteOfflineAudio = viewModel::deleteOfflineAudio,
                                )
                            }
                        }
                        if (useRail) {
                            AudioMiniPlayerBar(
                                state = audioState,
                                onPlayPause = viewModel::toggleAudioPlayPause,
                                onPrev = viewModel::skipPrevSurah,
                                onNext = viewModel::skipNextSurah,
                                onSeek = viewModel::seekAudio,
                                onCycleSpeed = viewModel::cycleAudioSpeed,
                                onToggleRepeat = viewModel::toggleAudioRepeat,
                                onDismiss = viewModel::dismissAudioPlayer,
                            )
                        }
                    }
                }
            }
        }

        if (showLocationDialog) {
            LocationPickerDialog(
                currentCity = prefs.cityName,
                isFetchingGps = isFetchingLocation,
                onDismiss = {
                    viewModel.playSfx(RetroSfx.TAP)
                    showLocationDialog = false
                },
                onUseGps = {
                    requestGps()
                    showLocationDialog = false
                },
                onSelectCity = { city ->
                    viewModel.selectCityPreset(city)
                },
            )
        }
    }
}
