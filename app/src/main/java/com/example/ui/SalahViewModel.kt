package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.NoorSalahApp
import com.example.audio.AudioPlayerState
import com.example.azan.AzanReceiver
import com.example.azan.AzanScheduler
import com.example.data.local.BookmarkEntity
import com.example.data.local.DailyNoteEntity
import com.example.data.local.OfflineAudioEntity
import com.example.data.local.PrayerLogEntity
import com.example.data.local.UserPreferences
import com.example.data.model.AsrSchool
import com.example.data.model.AyahItem
import com.example.data.model.AzanSoundStyle
import com.example.data.model.CalculationMethod
import com.example.data.model.CityPreset
import com.example.data.model.PrayerName
import com.example.data.model.PrayerStatus
import com.example.data.model.PrayerTimeEntry
import com.example.data.model.QuranReciter
import com.example.data.model.QuranTranslation
import com.example.data.quran.ALL_SURAHS
import com.example.prayer.PrayerTimeCalculator
import com.example.sound.RetroSfx
import com.example.sound.SoundPack
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.ThemeMode
import com.example.widget.SalahWidgetProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class PrayerDashboardState(
    val entries: List<PrayerTimeEntry> = emptyList(),
    val nextPrayer: PrayerTimeEntry? = null,
    val countdownText: String = "--:--:--",
    val hijriDate: String = "",
    val gregorianDate: String = "",
    val todayDateKey: String = "",
    val progressFraction: Float = 0f,
    val qiblaBearing: Double = 0.0,
    val distanceToKaabaKm: Double = 0.0,
)

data class MonthlyStatsState(
    val year: Int = 2026,
    val month: Int = 1, // 1..12
    val monthLabel: String = "",
    val daysInMonth: Int = 30,
    val firstDayOfWeekOffset: Int = 0, // 0=Sun..6=Sat
    val dayCompletionMap: Map<Int, Int> = emptyMap(), // dayOfMonth -> completed count (0..5)
    val dayLogsMap: Map<Int, Map<PrayerName, PrayerStatus>> = emptyMap(),
    val totalCompleted: Int = 0,
    val totalPossible: Int = 0,
    val consistencyPercent: Int = 0,
    val currentStreakDays: Int = 0,
    val bestStreakDays: Int = 0,
    val perPrayerPercent: Map<PrayerName, Int> = emptyMap(),
    val weeklyTrendCounts: List<Pair<String, Int>> = emptyList(),
    val totalLoggedRecords: Int = 0,
)

data class ReaderState(
    val surahNumber: Int? = null,
    val isLoading: Boolean = false,
    val ayahs: List<AyahItem> = emptyList(),
    val error: String? = null,
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class SalahViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as NoorSalahApp
    private val container = app.container
    private val prefsRepo = container.preferencesRepository
    private val prayerDao = container.database.prayerLogDao()
    private val quranDao = container.database.quranDao()
    val soundEngine = container.soundEngine

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())

    private val _selectedMonthCal = MutableStateFlow(Calendar.getInstance())
    private val _selectedTrackerDateKey = MutableStateFlow(todayKey(TimeZone.getDefault().id))
    val selectedTrackerDateKey: StateFlow<String> = _selectedTrackerDateKey.asStateFlow()

    private val _isFetchingLocation = MutableStateFlow(false)
    val isFetchingLocation: StateFlow<Boolean> = _isFetchingLocation.asStateFlow()

    private val _locationFeedback = MutableStateFlow<String?>(null)
    val locationFeedback: StateFlow<String?> = _locationFeedback.asStateFlow()

    private val _readerState = MutableStateFlow(ReaderState())
    val readerState: StateFlow<ReaderState> = _readerState.asStateFlow()

    val audioState: StateFlow<AudioPlayerState> = container.audioPlayer.state

    val bookmarks: StateFlow<List<BookmarkEntity>> = quranDao.observeBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val offlineAudio: StateFlow<List<OfflineAudioEntity>> = quranDao.observeOfflineAudio()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLogs: StateFlow<List<PrayerLogEntity>> = prayerDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedDayLogs: StateFlow<Map<PrayerName, PrayerStatus>> = _selectedTrackerDateKey
        .flatMapLatest { dateKey -> prayerDao.observeDay(dateKey) }
        .combine(_selectedTrackerDateKey) { list, _ ->
            PrayerName.obligatory.associateWith { prayer ->
                val code = list.firstOrNull { it.prayerName == prayer.name }?.statusCode ?: 0
                PrayerStatus.fromCode(code)
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            PrayerName.obligatory.associateWith { PrayerStatus.UNLOGGED },
        )

    val selectedDayNote: StateFlow<DailyNoteEntity?> = _selectedTrackerDateKey
        .flatMapLatest { dateKey -> prayerDao.observeNote(dateKey) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val dashboard: StateFlow<PrayerDashboardState> = combine(preferences, _nowMillis) { prefs, now ->
        computeDashboard(prefs, now)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), computeDashboard(UserPreferences(), System.currentTimeMillis()))

    val monthlyStats: StateFlow<MonthlyStatsState> = combine(allLogs, _selectedMonthCal, preferences) { logs, monthCal, prefs ->
        computeMonthlyStats(logs, monthCal, prefs.timeZoneId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MonthlyStatsState())

    val todayLogs: StateFlow<Map<PrayerName, PrayerStatus>> = combine(allLogs, preferences) { logs, prefs ->
        val key = todayKey(prefs.timeZoneId)
        val filtered = logs.filter { it.dateKey == key }
        PrayerName.obligatory.associateWith { prayer ->
            val code = filtered.firstOrNull { it.prayerName == prayer.name }?.statusCode ?: 0
            PrayerStatus.fromCode(code)
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        PrayerName.obligatory.associateWith { PrayerStatus.UNLOGGED },
    )

    init {
        // Keep sound engine synced live with user preferences
        viewModelScope.launch {
            preferences.collect { prefs ->
                soundEngine.enabled = prefs.soundEnabled
                soundEngine.volume = prefs.soundVolume
                soundEngine.pack = prefs.soundPack
            }
        }
        // Schedule Azan alarms cleanly on preference change
        viewModelScope.launch {
            preferences.collect { prefs ->
                AzanScheduler.scheduleAll(app, prefs)
                SalahWidgetProvider.refresh(app)
            }
        }
        // 1-second clock ticker for crisp live countdown
        viewModelScope.launch {
            while (isActive) {
                _nowMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    fun playSfx(sfx: RetroSfx) = soundEngine.play(sfx)

    fun setPalette(palette: AppThemePalette) {
        viewModelScope.launch {
            prefsRepo.setPalette(palette)
            soundEngine.play(RetroSfx.THEME_CHANGE)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsRepo.setThemeMode(mode)
            soundEngine.play(RetroSfx.TAP)
        }
    }

    fun toggleSoundEnabled() {
        val next = !preferences.value.soundEnabled
        viewModelScope.launch {
            prefsRepo.setSoundEnabled(next)
            soundEngine.enabled = next
            if (next) soundEngine.play(RetroSfx.TOGGLE_ON, force = true)
        }
    }

    fun setSoundPack(pack: SoundPack) {
        viewModelScope.launch {
            prefsRepo.setSoundPack(pack)
            soundEngine.pack = pack
            soundEngine.play(RetroSfx.PRAYER_CHECK, force = true)
        }
    }

    fun setSoundVolume(vol: Float) {
        viewModelScope.launch {
            prefsRepo.setSoundVolume(vol)
            soundEngine.volume = vol
        }
    }

    fun setCalcMethod(method: CalculationMethod) {
        viewModelScope.launch {
            prefsRepo.setCalcMethod(method)
            soundEngine.play(RetroSfx.TAP)
        }
    }

    fun setAsrSchool(school: AsrSchool) {
        viewModelScope.launch {
            prefsRepo.setAsrSchool(school)
            soundEngine.play(RetroSfx.TAP)
        }
    }

    fun setUse24Hour(use24h: Boolean) {
        viewModelScope.launch {
            prefsRepo.setUse24Hour(use24h)
            soundEngine.play(if (use24h) RetroSfx.TOGGLE_ON else RetroSfx.TOGGLE_OFF)
        }
    }

    fun setAzanSoundStyle(style: AzanSoundStyle) {
        viewModelScope.launch {
            prefsRepo.setAzanSoundStyle(style)
            if (style != AzanSoundStyle.SILENT) {
                soundEngine.playAzanChime(style.id, 0.65f)
            } else {
                soundEngine.play(RetroSfx.TOGGLE_OFF)
            }
        }
    }

    fun setAzanLeadMinutes(minutes: Int) {
        viewModelScope.launch {
            prefsRepo.setAzanLeadMinutes(minutes)
            soundEngine.play(RetroSfx.TAP)
        }
    }

    fun toggleAzanForPrayer(prayer: PrayerName) {
        val next = prayer !in preferences.value.enabledAzanPrayers
        viewModelScope.launch {
            prefsRepo.setAzanEnabled(prayer, next)
            soundEngine.play(if (next) RetroSfx.TOGGLE_ON else RetroSfx.TOGGLE_OFF)
        }
    }

    fun triggerTestAzan() {
        val prefs = preferences.value
        val nextName = dashboard.value.nextPrayer?.prayer?.displayName ?: "Dhuhr"
        val nextTime = dashboard.value.nextPrayer?.formattedTime ?: "12:15 PM"
        AzanReceiver.showAzanNotification(
            context = app,
            prayerName = nextName,
            timeLabel = nextTime,
            city = prefs.cityName,
            soundStyle = prefs.azanSoundStyle.id,
            soundEngine = soundEngine,
        )
    }

    fun selectCityPreset(city: CityPreset) {
        viewModelScope.launch {
            prefsRepo.setLocation(city.name, city.latitude, city.longitude, city.timeZoneId)
            _locationFeedback.value = "Updated to ${city.name}, ${city.country}"
            soundEngine.play(RetroSfx.TOGGLE_ON)
        }
    }

    fun fetchGpsLocation() {
        viewModelScope.launch {
            _isFetchingLocation.value = true
            _locationFeedback.value = null
            val resolved = container.locationHelper.fetchCurrentLocation()
            _isFetchingLocation.value = false
            if (resolved != null) {
                prefsRepo.setLocation(
                    city = resolved.cityName,
                    lat = resolved.latitude,
                    lng = resolved.longitude,
                    timeZoneId = resolved.timeZoneId,
                )
                _locationFeedback.value = "GPS set to ${resolved.cityName}"
                soundEngine.play(RetroSfx.TOGGLE_ON)
            } else {
                _locationFeedback.value = "Couldn't read GPS right now. Pick a city below."
                soundEngine.play(RetroSfx.TOGGLE_OFF)
            }
        }
    }

    fun clearLocationFeedback() {
        _locationFeedback.value = null
    }

    // ---- Prayer Tracker ----

    fun logPrayer(dateKey: String, prayer: PrayerName, status: PrayerStatus) {
        viewModelScope.launch {
            if (status == PrayerStatus.UNLOGGED) {
                prayerDao.delete(dateKey, prayer.name)
                soundEngine.play(RetroSfx.TOGGLE_OFF)
            } else {
                prayerDao.upsert(
                    PrayerLogEntity(
                        dateKey = dateKey,
                        prayerName = prayer.name,
                        statusCode = status.code,
                    )
                )
                val dayLogs = prayerDao.getDayOnce(dateKey)
                val completedCount = dayLogs.count {
                    it.statusCode == PrayerStatus.ON_TIME.code || it.statusCode == PrayerStatus.LATE.code
                }
                if (status == PrayerStatus.ON_TIME || status == PrayerStatus.LATE) {
                    if (completedCount >= 5) {
                        soundEngine.play(RetroSfx.ALL_COMPLETE)
                    } else {
                        soundEngine.play(RetroSfx.PRAYER_CHECK)
                    }
                } else {
                    soundEngine.play(RetroSfx.TOGGLE_OFF)
                }
            }
            SalahWidgetProvider.refresh(app)
        }
    }

    fun quickToggleTodayPrayer(prayer: PrayerName) {
        val current = todayLogs.value[prayer] ?: PrayerStatus.UNLOGGED
        val next = if (current == PrayerStatus.ON_TIME) PrayerStatus.UNLOGGED else PrayerStatus.ON_TIME
        logPrayer(todayKey(preferences.value.timeZoneId), prayer, next)
    }

    fun selectTrackerDate(dateKey: String) {
        _selectedTrackerDateKey.value = dateKey
        soundEngine.play(RetroSfx.TAP)
    }

    fun saveDailyNote(dateKey: String, note: String) {
        viewModelScope.launch {
            prayerDao.upsertNote(DailyNoteEntity(dateKey = dateKey, note = note.trim()))
            soundEngine.play(RetroSfx.TOGGLE_ON)
        }
    }

    fun shiftMonth(delta: Int) {
        val next = (_selectedMonthCal.value.clone() as Calendar).apply {
            add(Calendar.MONTH, delta)
        }
        _selectedMonthCal.value = next
        soundEngine.play(RetroSfx.TAB)
    }

    // ---- Quran Reader & Offline Audio ----

    fun openSurah(surahNumber: Int) {
        soundEngine.play(RetroSfx.TAP)
        viewModelScope.launch {
            prefsRepo.setLastReadSurah(surahNumber)
            _readerState.value = ReaderState(surahNumber = surahNumber, isLoading = true)
            val result = container.quranRepository.loadSurahAyahs(
                surahNumber = surahNumber,
                translation = preferences.value.selectedTranslation,
            )
            result.onSuccess { ayahs ->
                _readerState.value = ReaderState(surahNumber = surahNumber, isLoading = false, ayahs = ayahs)
            }.onFailure { err ->
                _readerState.value = ReaderState(
                    surahNumber = surahNumber,
                    isLoading = false,
                    error = "Connect to the internet once to download Surah text for offline reading. (${err.localizedMessage ?: "offline"})",
                )
            }
        }
    }

    fun closeSurah() {
        soundEngine.play(RetroSfx.TAP)
        _readerState.value = ReaderState()
    }

    fun setTranslation(translation: QuranTranslation) {
        viewModelScope.launch {
            prefsRepo.setTranslation(translation)
            soundEngine.play(RetroSfx.TAP)
            val openNum = _readerState.value.surahNumber
            if (openNum != null) {
                openSurahSilent(openNum, translation)
            }
        }
    }

    private fun openSurahSilent(surahNumber: Int, translation: QuranTranslation) {
        viewModelScope.launch {
            _readerState.update { it.copy(isLoading = true, error = null) }
            container.quranRepository.loadSurahAyahs(surahNumber, translation)
                .onSuccess { ayahs ->
                    _readerState.value = ReaderState(surahNumber = surahNumber, isLoading = false, ayahs = ayahs)
                }
                .onFailure {
                    _readerState.update {
                        it.copy(isLoading = false, error = "Couldn't fetch this translation offline yet.")
                    }
                }
        }
    }

    fun setArabicFontSize(sizeSp: Float) {
        viewModelScope.launch { prefsRepo.setArabicFontSize(sizeSp) }
    }

    fun setShowTransliteration(show: Boolean) {
        viewModelScope.launch {
            prefsRepo.setShowTransliteration(show)
            soundEngine.play(if (show) RetroSfx.TOGGLE_ON else RetroSfx.TOGGLE_OFF)
        }
    }

    fun setShowTranslation(show: Boolean) {
        viewModelScope.launch {
            prefsRepo.setShowTranslation(show)
            soundEngine.play(if (show) RetroSfx.TOGGLE_ON else RetroSfx.TOGGLE_OFF)
        }
    }

    fun setReciter(reciter: QuranReciter) {
        viewModelScope.launch {
            prefsRepo.setReciter(reciter)
            soundEngine.play(RetroSfx.TAP)
        }
    }

    fun toggleBookmark(surahNumber: Int, ayah: AyahItem) {
        viewModelScope.launch {
            val exists = bookmarks.value.any {
                it.surahNumber == surahNumber && it.ayahNumber == ayah.numberInSurah
            }
            if (exists) {
                quranDao.removeBookmark(surahNumber, ayah.numberInSurah)
                soundEngine.play(RetroSfx.TOGGLE_OFF)
            } else {
                val surahName = ALL_SURAHS.firstOrNull { it.number == surahNumber }?.nameEnglish ?: "Surah $surahNumber"
                val trans = ayah.translations[preferences.value.selectedTranslation]
                    ?: ayah.translations.values.firstOrNull().orEmpty()
                quranDao.addBookmark(
                    BookmarkEntity(
                        surahNumber = surahNumber,
                        ayahNumber = ayah.numberInSurah,
                        surahName = surahName,
                        arabicSnippet = ayah.arabic,
                        translationSnippet = trans,
                    )
                )
                soundEngine.play(RetroSfx.PRAYER_CHECK)
            }
        }
    }

    fun playOrToggleSurah(surahNumber: Int) {
        soundEngine.play(RetroSfx.PLAY_PAUSE)
        container.audioPlayer.playOrToggle(surahNumber, preferences.value.selectedReciter)
    }

    fun toggleAudioPlayPause() {
        soundEngine.play(RetroSfx.PLAY_PAUSE)
        container.audioPlayer.togglePlayPause()
    }

    fun seekAudio(positionMs: Int) = container.audioPlayer.seekTo(positionMs)

    fun skipNextSurah() {
        soundEngine.play(RetroSfx.TAB)
        container.audioPlayer.skipNext()
    }

    fun skipPrevSurah() {
        soundEngine.play(RetroSfx.TAB)
        container.audioPlayer.skipPrevious()
    }

    fun cycleAudioSpeed() {
        soundEngine.play(RetroSfx.TAP)
        container.audioPlayer.cycleSpeed()
    }

    fun toggleAudioRepeat() {
        soundEngine.play(RetroSfx.TAP)
        container.audioPlayer.toggleRepeat()
    }

    fun dismissAudioPlayer() {
        soundEngine.play(RetroSfx.TOGGLE_OFF)
        container.audioPlayer.stopAndDismiss()
    }

    fun downloadSurahAudio(surahNumber: Int) {
        soundEngine.play(RetroSfx.TAP)
        container.audioPlayer.downloadSurah(surahNumber, preferences.value.selectedReciter)
    }

    fun deleteOfflineAudio(entry: OfflineAudioEntity) {
        soundEngine.play(RetroSfx.TOGGLE_OFF)
        container.audioPlayer.deleteOfflineSurah(entry.surahNumber, entry.reciterId)
    }

    private fun computeDashboard(prefs: UserPreferences, nowMillis: Long): PrayerDashboardState {
        val tz = TimeZone.getTimeZone(prefs.timeZoneId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        val entries = PrayerTimeCalculator.calculateDailyTimes(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            timeZoneId = prefs.timeZoneId,
            method = prefs.calcMethod,
            asrSchool = prefs.asrSchool,
            use24Hour = prefs.use24Hour,
            nowMillis = nowMillis,
        )

        var nextEntry = entries.firstOrNull { it.isNext }
        var targetEpoch = nextEntry?.epochMillis ?: 0L
        var prevEpoch = entries.filter { it.prayer.isObligatory && it.epochMillis <= nowMillis }.lastOrNull()?.epochMillis
            ?: (nowMillis - 3_600_000L * 4)

        if (nextEntry == null) {
            // After Isha — count down to tomorrow's Fajr
            val tomorrow = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
            val tomorrowEntries = PrayerTimeCalculator.calculateDailyTimes(
                year = tomorrow.get(Calendar.YEAR),
                month = tomorrow.get(Calendar.MONTH) + 1,
                day = tomorrow.get(Calendar.DAY_OF_MONTH),
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                timeZoneId = prefs.timeZoneId,
                method = prefs.calcMethod,
                asrSchool = prefs.asrSchool,
                use24Hour = prefs.use24Hour,
                nowMillis = nowMillis,
            )
            nextEntry = tomorrowEntries.firstOrNull { it.prayer == PrayerName.FAJR }?.copy(isNext = true)
            targetEpoch = nextEntry?.epochMillis ?: (nowMillis + 3_600_000L * 6)
        }

        val remainingSec = ((targetEpoch - nowMillis) / 1000L).coerceAtLeast(0L)
        val hh = remainingSec / 3600
        val mm = (remainingSec % 3600) / 60
        val ss = remainingSec % 60
        val countdown = String.format(Locale.US, "%02d:%02d:%02d", hh, mm, ss)

        val span = (targetEpoch - prevEpoch).coerceAtLeast(1L)
        val progress = ((nowMillis - prevEpoch).toFloat() / span.toFloat()).coerceIn(0f, 1f)

        val gregFmt = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).apply { timeZone = tz }
        return PrayerDashboardState(
            entries = entries,
            nextPrayer = nextEntry,
            countdownText = countdown,
            hijriDate = PrayerTimeCalculator.getHijriDateString(cal),
            gregorianDate = gregFmt.format(cal.time),
            todayDateKey = todayKey(prefs.timeZoneId),
            progressFraction = progress,
            qiblaBearing = PrayerTimeCalculator.calculateQiblaBearing(prefs.latitude, prefs.longitude),
            distanceToKaabaKm = PrayerTimeCalculator.distanceToKaabaKm(prefs.latitude, prefs.longitude),
        )
    }

    private fun computeMonthlyStats(
        allLogs: List<PrayerLogEntity>,
        monthCal: Calendar,
        timeZoneId: String,
    ): MonthlyStatsState {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val year = monthCal.get(Calendar.YEAR)
        val month = monthCal.get(Calendar.MONTH) + 1
        val prefix = String.format(Locale.US, "%04d-%02d-", year, month)
        val monthLogs = allLogs.filter { it.dateKey.startsWith(prefix) }

        val cal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val firstOffset = cal.get(Calendar.DAY_OF_WEEK) - 1
        val monthLabel = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)

        val dayCompletion = mutableMapOf<Int, Int>()
        val dayLogsMap = mutableMapOf<Int, MutableMap<PrayerName, PrayerStatus>>()
        var totalCompleted = 0

        for (log in monthLogs) {
            val day = log.dateKey.substringAfterLast('-').toIntOrNull() ?: continue
            val prayer = PrayerName.fromKey(log.prayerName)
            val status = PrayerStatus.fromCode(log.statusCode)
            dayLogsMap.getOrPut(day) { mutableMapOf() }[prayer] = status
            if (status == PrayerStatus.ON_TIME || status == PrayerStatus.LATE) {
                dayCompletion[day] = (dayCompletion[day] ?: 0) + 1
                totalCompleted++
            }
        }

        val todayCal = Calendar.getInstance(tz)
        val elapsedDays = when {
            year == todayCal.get(Calendar.YEAR) && month == todayCal.get(Calendar.MONTH) + 1 ->
                todayCal.get(Calendar.DAY_OF_MONTH)
            cal.timeInMillis < todayCal.timeInMillis -> daysInMonth
            else -> 1
        }
        val totalPossible = elapsedDays * 5
        val consistency = if (totalPossible > 0) ((totalCompleted * 100f) / totalPossible).toInt().coerceIn(0, 100) else 0

        val perPrayer = PrayerName.obligatory.associateWith { prayer ->
            val count = monthLogs.count {
                it.prayerName == prayer.name &&
                    (it.statusCode == PrayerStatus.ON_TIME.code || it.statusCode == PrayerStatus.LATE.code)
            }
            if (elapsedDays > 0) ((count * 100f) / elapsedDays).toInt().coerceIn(0, 100) else 0
        }

        // Compute streaks across all logs (a day counts if all 5 or at least 1? Let's count 5/5 perfect days? Better: any day with >= 1 prayer? No, industry standard for Salah tracker is completed 5/5 days OR streak of consecutive days with all 5 prayers — let's use days with >= 5/5 OR if none, fallback clearly! Actually counting days with all 5 prayers keeps it honest and motivating.)
        val byDate = allLogs.groupBy { it.dateKey }
            .mapValues { (_, list) ->
                list.count {
                    it.statusCode == PrayerStatus.ON_TIME.code || it.statusCode == PrayerStatus.LATE.code
                }
            }
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }
        var currentStreak = 0
        val cursor = Calendar.getInstance(tz)
        for (i in 0..365) {
            val k = fmt.format(cursor.time)
            val cnt = byDate[k] ?: 0
            if (cnt >= 5) {
                currentStreak++
            } else if (i > 0) {
                break
            }
            cursor.add(Calendar.DAY_OF_MONTH, -1)
        }

        val sortedPerfectDays = byDate.filterValues { it >= 5 }.keys.sorted()
        var bestStreak = 0
        var run = 0
        var prevDate: Calendar? = null
        for (dk in sortedPerfectDays) {
            val d = fmt.parse(dk) ?: continue
            val c = Calendar.getInstance(tz).apply { time = d }
            if (prevDate != null) {
                val diffDays = ((c.timeInMillis - prevDate.timeInMillis) / 86_400_000L).toInt()
                run = if (diffDays == 1) run + 1 else 1
            } else {
                run = 1
            }
            if (run > bestStreak) bestStreak = run
            prevDate = c
        }

        // Weekly trend (last 7 days)
        val dayFmt = SimpleDateFormat("EEE", Locale.getDefault()).apply { timeZone = tz }
        val trend = buildList {
            val wCal = Calendar.getInstance(tz).apply { add(Calendar.DAY_OF_MONTH, -6) }
            repeat(7) {
                val k = fmt.format(wCal.time)
                add(dayFmt.format(wCal.time).take(3) to (byDate[k] ?: 0))
                wCal.add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        return MonthlyStatsState(
            year = year,
            month = month,
            monthLabel = monthLabel,
            daysInMonth = daysInMonth,
            firstDayOfWeekOffset = firstOffset,
            dayCompletionMap = dayCompletion,
            dayLogsMap = dayLogsMap,
            totalCompleted = totalCompleted,
            totalPossible = totalPossible,
            consistencyPercent = consistency,
            currentStreakDays = currentStreak,
            bestStreakDays = bestStreak,
            perPrayerPercent = perPrayer,
            weeklyTrendCounts = trend,
            totalLoggedRecords = allLogs.size,
        )
    }

    companion object {
        fun todayKey(timeZoneId: String): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US)
                .apply { timeZone = TimeZone.getTimeZone(timeZoneId) }
                .format(Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).time)
    }
}
