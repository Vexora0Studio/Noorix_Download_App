package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.app.Application
import android.location.Geocoder
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiTtsPlayer
import com.example.ai.TtsPlaybackState
import com.example.audio.AdhanAndQuranAudioPlayer
import com.example.audio.AudioPlaybackState
import com.example.audio.AudioSourceKind
import com.example.audio.OfflineChimeAudioProvider
import com.example.data.cloud.V7SavedAiConversation
import com.example.data.model.AdhanVoice
import com.example.data.model.ApkReleaseUiState
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.ArabicFontChoice
import com.example.data.model.AyahItem
import com.example.data.model.CityPreset
import com.example.data.model.DhikrItem
import com.example.data.model.DownloadTaskState
import com.example.data.model.IslamicReminder
import com.example.data.model.OfflineStorageSummary
import com.example.data.model.PrayerName
import com.example.data.model.PrayerSchedule
import com.example.data.model.PrayerTimeEntry
import com.example.data.model.QuranBookmark
import com.example.data.model.ReadingPalette
import com.example.data.model.SurahDetail
import com.example.data.model.SurahSummary
import com.example.data.model.UserPreferences
import com.example.data.model.VerseSearchMatch
import com.example.data.network.NetworkMonitor
import com.example.data.repository.InAppNotificationItem
import com.example.data.repository.InAppNotificationType
import com.example.data.repository.IslamicContentProvider
import com.example.data.repository.NoorixRepository
import com.example.data.repository.PreferencesRepository
import com.example.data.repository.V3PersistenceStore
import com.example.notifications.AdhanPlaybackService
import com.example.notifications.AdhanSoundMode
import com.example.notifications.BackgroundAdhanController
import com.example.notifications.PerPrayerSettings
import com.example.notifications.PrayerHealthDiagnostics
import com.example.notifications.PrayerHealthReport
import com.example.notifications.PrayerNotificationScheduler
import com.example.notifications.PrayerProMaxSettings
import com.example.notifications.PrayerProMaxStore
import com.example.fajralarm.FajrAlarmController
import com.example.notifications.ServiceAdhanState
import com.example.qurancoach.QuranCoachController
import com.example.ui.navigation.NoorixRoutes
import com.example.sensors.CompassSensorManager
import com.example.sensors.CompassState
import com.example.updater.AppUpdaterController
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.atomic.AtomicInteger

private const val TAG = "NoorixViewModel"

sealed interface PrayerUiState {
    data object Loading : PrayerUiState
    data class Success(val schedule: PrayerSchedule) : PrayerUiState
    data class Error(val message: String) : PrayerUiState
}

sealed interface SurahListUiState {
    data object Loading : SurahListUiState
    data class Success(val surahs: List<SurahSummary>) : SurahListUiState
    data class Error(val message: String) : SurahListUiState
}

sealed interface SurahDetailUiState {
    data object Idle : SurahDetailUiState
    data object Loading : SurahDetailUiState
    data class Success(val detail: SurahDetail) : SurahDetailUiState
    data class Error(val message: String) : SurahDetailUiState
}

sealed interface AdhanPreloadState {
    data object NotCached : AdhanPreloadState
    data object Preloading : AdhanPreloadState
    data object Ready : AdhanPreloadState
    data class Error(val message: String) : AdhanPreloadState
}

data class FullScreenAdhanState(
    val isVisible: Boolean = false,
    val prayerNameEn: String = "",
    val prayerNameAr: String = "",
    val prayerTimeFormatted: String = "",
    val locationLabel: String = "",
    val voiceNameEn: String = "",
    val voiceNameAr: String = "",
    val isTest: Boolean = false
)

data class NextPrayerCountdown(
    val nextPrayer: PrayerName,
    val nextPrayerTimeFormatted: String,
    val remainingFormatted: String,
    val progressFraction: Float
)

class NoorixViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    private val repository = NoorixRepository(application)
    private val notificationScheduler = PrayerNotificationScheduler(application)
    private val proMaxStore = PrayerProMaxStore(application)
    private val compassManager = CompassSensorManager(application)
    private val networkMonitor = NetworkMonitor(application)
    val audioPlayer = AdhanAndQuranAudioPlayer(application)
    val ttsPlayer = GeminiTtsPlayer()
    val v2 = NoorixV2FeatureController(
        application = application,
        scope = viewModelScope,
        repository = repository,
        notificationScheduler = notificationScheduler
    )
    val v4 = NoorixV4Controller(
        application = application,
        scope = viewModelScope,
        notificationScheduler = notificationScheduler
    )
    val updater = AppUpdaterController(
        context = application,
        scope = viewModelScope,
        okHttpClient = repository.httpClient
    )
    val quranCoach = QuranCoachController(
        application = application,
        scope = viewModelScope,
        repository = repository
    )
    private val pendingPrefsWrites = AtomicInteger(0)
    private var prefetchAyahJob: Job? = null
    private val _preferences = MutableStateFlow(UserPreferences())
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    private val _signInNoteSeen = MutableStateFlow(true)
    val signInNoteSeen: StateFlow<Boolean> = _signInNoteSeen.asStateFlow()

    val fajrAlarm = FajrAlarmController(
        application = application,
        scope = viewModelScope,
        preferencesProvider = { _preferences.value }
    )

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
    val downloadTaskState: StateFlow<DownloadTaskState> = repository.downloadManager.taskState
    val storageSummary: StateFlow<OfflineStorageSummary> = repository.downloadManager.storageSummary

    val compassState: StateFlow<CompassState> = compassManager.state
    val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state
    val ttsState: StateFlow<TtsPlaybackState> = ttsPlayer.state

    private val _prayerUiState = MutableStateFlow<PrayerUiState>(PrayerUiState.Loading)
    val prayerUiState: StateFlow<PrayerUiState> = _prayerUiState.asStateFlow()

    private val _nextPrayer = MutableStateFlow<NextPrayerCountdown?>(null)
    val nextPrayer: StateFlow<NextPrayerCountdown?> = _nextPrayer.asStateFlow()

    private val _surahListState = MutableStateFlow<SurahListUiState>(SurahListUiState.Loading)
    val surahListState: StateFlow<SurahListUiState> = _surahListState.asStateFlow()

    private val _surahDetailState = MutableStateFlow<SurahDetailUiState>(SurahDetailUiState.Idle)
    val surahDetailState: StateFlow<SurahDetailUiState> = _surahDetailState.asStateFlow()

    private val _activeAyahIndex = MutableStateFlow<Int>(-1)
    val activeAyahIndex: StateFlow<Int> = _activeAyahIndex.asStateFlow()

    private val _verseSearchResults = MutableStateFlow<List<VerseSearchMatch>>(emptyList())
    val verseSearchResults: StateFlow<List<VerseSearchMatch>> = _verseSearchResults.asStateFlow()

    private val _isSearchingVerses = MutableStateFlow(false)
    val isSearchingVerses: StateFlow<Boolean> = _isSearchingVerses.asStateFlow()

    private val _locationStatusMessage = MutableStateFlow<String?>(null)
    val locationStatusMessage: StateFlow<String?> = _locationStatusMessage.asStateFlow()

    private val _adhkarProgressMap = MutableStateFlow<Map<String, Int>>(emptyMap())
    val adhkarProgressMap: StateFlow<Map<String, Int>> = _adhkarProgressMap.asStateFlow()

    private val _adhanPreloadState = MutableStateFlow<AdhanPreloadState>(AdhanPreloadState.NotCached)
    val adhanPreloadState: StateFlow<AdhanPreloadState> = _adhanPreloadState.asStateFlow()

    private val _previewingAdhanVoiceId = MutableStateFlow<String?>(null)
    val previewingAdhanVoiceId: StateFlow<String?> = _previewingAdhanVoiceId.asStateFlow()

    private val _fullScreenAdhanState = MutableStateFlow(FullScreenAdhanState())
    val fullScreenAdhanState: StateFlow<FullScreenAdhanState> = _fullScreenAdhanState.asStateFlow()

    private val _downloadFeedbackMessage = MutableStateFlow<String?>(null)
    val downloadFeedbackMessage: StateFlow<String?> = _downloadFeedbackMessage.asStateFlow()

    private val _apkReleaseState = MutableStateFlow<ApkReleaseUiState>(ApkReleaseUiState.Loading)
    val apkReleaseState: StateFlow<ApkReleaseUiState> = _apkReleaseState.asStateFlow()

    private val _prayerProMaxSettings = MutableStateFlow(proMaxStore.loadSettings())
    val prayerProMaxSettings: StateFlow<PrayerProMaxSettings> = _prayerProMaxSettings.asStateFlow()

    private val _prayerHealthReport = MutableStateFlow(PrayerHealthReport())
    val prayerHealthReport: StateFlow<PrayerHealthReport> = _prayerHealthReport.asStateFlow()

    val serviceAdhanState: StateFlow<ServiceAdhanState> = AdhanPlaybackService.serviceState

    private var lastAutoTriggeredPrayerKey: String? = null
    private var lastScheduleDayOfYear: Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    private var lastTimezoneId: String = TimeZone.getDefault().id
    private var isRefreshingDayOrTimezone: Boolean = false
    private var activeDownloadJob: Job? = null
    private var lastDownloadAction: (() -> Unit)? = null
    private var wasOfflinePreviously: Boolean = !networkMonitor.isOnline.value

    init {
        v2.selectedAiModelProvider = { v4.selectedAiModel.value }
        v2.onAiTelemetryRecorded = { latencyMs, success, err ->
            v4.recordAiTelemetry(latencyMs, success, err)
        }
        updater.onSecurityAlert = { category, summaryAr, summaryEn, severity ->
            v2.recordSecurityAlert(category, summaryAr, summaryEn, severity)
        }
        viewModelScope.launch {
            prefsRepo.preferencesFlow.collect { persisted ->
                if (pendingPrefsWrites.get() == 0) {
                    _preferences.value = persisted
                }
            }
        }
        viewModelScope.launch {
            prefsRepo.signInNoteSeenFlow.collect { seen ->
                _signInNoteSeen.value = seen
            }
        }
        viewModelScope.launch {
            val initialPrefs = prefsRepo.preferencesFlow.first()
            if (pendingPrefsWrites.get() == 0) {
                _preferences.value = initialPrefs
            }
            withContext(Dispatchers.IO) {
                OfflineChimeAudioProvider.ensureShortChimeFile(application)
            }
            lastAutoTriggeredPrayerKey = initialPrefs.lastTriggeredPrayerKey.takeIf { it.isNotBlank() }
            compassManager.updateLocation(initialPrefs.latitude, initialPrefs.longitude)
            repository.downloadManager.refreshStorageSummary(initialPrefs.selectedReciterId)
            // Proactively ensure selected Adhan voice is cached offline whenever online
            refreshAdhanPreloadStatus(
                voiceId = initialPrefs.selectedAdhanVoiceId,
                autoPreloadIfUnlocked = initialPrefs.isAdhanUnlocked || isOnline.value
            )
            refreshPrayerTimes(
                lat = initialPrefs.latitude,
                lng = initialPrefs.longitude,
                label = initialPrefs.customLocationLabel,
                methodId = initialPrefs.calculationMethodId,
                asrSchoolId = initialPrefs.asrSchoolId
            )
            loadAllSurahs()
            v2.ensureDailyNotifications()
            val smart = v4.smartNotifications.value
            notificationScheduler.scheduleWorshipEncouragementReminders(
                enabled = v2.encouragingRemindersEnabled.value && (smart.fastingReminderEnabled || smart.eventsReminderEnabled),
                language = initialPrefs.language,
                dndEnabled = smart.dndEnabled,
                dndStartHour = smart.dndStartHour,
                dndEndHour = smart.dndEndHour
            )
            refreshPrayerHealthReport(deepVerify = false)
        }
        observeNetworkChanges()
        startCountdownTicker()
    }

    private fun observeNetworkChanges() {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                if (online && wasOfflinePreviously) {
                    syncWhenOnlineRestored()
                }
                wasOfflinePreviously = !online
            }
        }
    }

    private fun syncWhenOnlineRestored() {
        val currentPrayer = (_prayerUiState.value as? PrayerUiState.Success)?.schedule
        val needsPrayerSync = currentPrayer == null || currentPrayer.isCalculatedOffline || currentPrayer.isFromCache
        if (needsPrayerSync) {
            refreshPrayerTimesFromCurrentPrefs()
        }
        if (_surahListState.value !is SurahListUiState.Success) {
            loadAllSurahs()
        }
        viewModelScope.launch {
            prefsRepo.setLastSyncedEpochMillis(System.currentTimeMillis())
        }
    }

    fun canScheduleExactAlarms(): Boolean = notificationScheduler.canScheduleExactAlarms()

    fun startCompass() {
        val prefs = preferences.value
        compassManager.updateLocation(prefs.latitude, prefs.longitude)
        compassManager.start()
    }

    fun stopCompass() {
        compassManager.stop()
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
            val state = _prayerUiState.value
            if (state is PrayerUiState.Success) {
                notificationScheduler.schedulePrayerReminders(
                    schedule = state.schedule,
                    enabled = preferences.value.prayerNotificationsEnabled,
                    adhanPerPrayer = preferences.value.prayerAdhanEnabled,
                    language = language,
                    proMaxSettings = _prayerProMaxSettings.value,
                    dstOffsetHours = 0
                )
            }
            notificationScheduler.scheduleAdhkarReminders(
                enabled = preferences.value.adhkarRemindersEnabled,
                language = language
            )
            val tasksSnapshot = v2.dailyTasks.value
            notificationScheduler.scheduleDailyTasksReminder(
                enabled = tasksSnapshot.reminderEnabled,
                hour = tasksSnapshot.reminderHour,
                minute = tasksSnapshot.reminderMinute,
                language = language
            )
            notificationScheduler.scheduleWorshipEncouragementReminders(
                enabled = v2.encouragingRemindersEnabled.value,
                language = language
            )
            fajrAlarm.reloadAndRescheduleFromPrefs()
        }
    }

    fun toggleDarkTheme() {
        viewModelScope.launch {
            prefsRepo.setDarkTheme(!preferences.value.darkTheme)
        }
    }

    // ---------------- V7 Theme, Accessibility, UX Modes & Home Customization ----------------

    fun setThemeMode(mode: AppThemeMode) {
        updatePreferenceOptimistically(
            transform = { it.copy(themeMode = mode, darkTheme = mode == AppThemeMode.DARK) },
            persist = { prefsRepo.setThemeMode(mode) }
        )
    }

    fun setArabicFontChoice(choice: ArabicFontChoice) {
        updatePreferenceOptimistically(
            transform = { it.copy(arabicFontChoice = choice) },
            persist = { prefsRepo.setArabicFontChoice(choice) }
        )
    }

    fun setReadingPalette(palette: ReadingPalette) {
        updatePreferenceOptimistically(
            transform = { it.copy(readingPalette = palette) },
            persist = { prefsRepo.setReadingPalette(palette) }
        )
    }

    fun markSignInNoteSeen() {
        _signInNoteSeen.value = true
        viewModelScope.launch {
            prefsRepo.setSignInNoteSeen(true)
        }
    }

    fun setFontScaleMultiplier(scale: Float) {
        val clamped = scale.coerceIn(0.85f, 1.45f)
        updatePreferenceOptimistically(
            transform = { it.copy(fontScaleMultiplier = clamped) },
            persist = { prefsRepo.setFontScaleMultiplier(clamped) }
        )
    }

    fun setHighContrastEnabled(enabled: Boolean) {
        updatePreferenceOptimistically(
            transform = { it.copy(highContrastEnabled = enabled) },
            persist = { prefsRepo.setHighContrastEnabled(enabled) }
        )
    }

    fun setReduceMotionEnabled(enabled: Boolean) {
        updatePreferenceOptimistically(
            transform = { it.copy(reduceMotionEnabled = enabled) },
            persist = { prefsRepo.setReduceMotionEnabled(enabled) }
        )
    }

    fun setLargeButtonsEnabled(enabled: Boolean) {
        updatePreferenceOptimistically(
            transform = { it.copy(largeButtonsEnabled = enabled) },
            persist = { prefsRepo.setLargeButtonsEnabled(enabled) }
        )
    }

    fun setVisualEffectsEnabled(enabled: Boolean) {
        updatePreferenceOptimistically(
            transform = { it.copy(visualEffectsEnabled = enabled) },
            persist = { prefsRepo.setVisualEffectsEnabled(enabled) }
        )
    }

    fun setEasyModeEnabled(enabled: Boolean) {
        updatePreferenceOptimistically(
            transform = { it.copy(easyModeEnabled = enabled) },
            persist = { prefsRepo.setEasyModeEnabled(enabled) }
        )
    }

    fun setChildModeEnabled(enabled: Boolean) {
        updatePreferenceOptimistically(
            transform = { it.copy(childModeEnabled = enabled) },
            persist = { prefsRepo.setChildModeEnabled(enabled) }
        )
    }

    fun setHomeSectionOrder(order: List<String>) {
        viewModelScope.launch {
            prefsRepo.setHomeSectionOrder(order)
        }
    }

    fun toggleHomeSectionVisibility(sectionId: String) {
        viewModelScope.launch {
            prefsRepo.toggleHomeSectionVisibility(sectionId)
        }
    }

    fun resetHomeCustomization() {
        viewModelScope.launch {
            prefsRepo.resetHomeCustomization()
        }
    }

    fun toggleFavoriteReciter(editionId: String) {
        viewModelScope.launch {
            prefsRepo.toggleFavoriteReciter(editionId)
        }
    }

    fun syncV7AllSlicesNow(isArabic: Boolean) {
        val prefs = preferences.value
        val tracker = v2.quranTracker.value
        val memo = v2.memoProgress.value
        val tasksSnap = v2.dailyTasks.value

        val quranJson = JSONObject().apply {
            put("lastSurah", prefs.lastSurahNumber)
            put("lastAyah", prefs.lastAyahNumber)
            put("khatmahCount", tracker.khatmahCount)
            put("readSurahsCount", tracker.readSurahNumbers.size)
            put("pagesToday", tracker.pagesReadToday)
        }.toString()

        val memoJson = JSONObject().apply {
            put("completedExercises", memo.completedExercisesCount)
            put("revisionQueueCount", memo.revisionQueue.size)
            put("streakDays", tasksSnap.currentStreakDays())
        }.toString()

        val favJson = JSONObject().apply {
            put("bookmarksCount", prefs.bookmarks.size)
            put("favoriteReciters", JSONArray(prefs.favoriteReciterIds.toList()))
            put("favoriteAdhkar", JSONArray(prefs.favoriteAdhkarIds.toList()))
            put("hadithFavorites", JSONArray(v4.hadithFavorites.value.toList()))
        }.toString()

        val prayerJson = JSONObject().apply {
            put("locationLabel", prefs.customLocationLabel)
            put("calcMethodId", prefs.calculationMethodId)
            put("asrSchoolId", prefs.asrSchoolId)
            put("dstOffsetHours", prefs.dstOffsetHours)
            put("selectedAdhanVoiceId", prefs.selectedAdhanVoiceId)
        }.toString()

        val settingsJson = JSONObject().apply {
            put("language", prefs.language.code)
            put("themeMode", prefs.themeMode.code)
            put("arabicFont", prefs.arabicFontChoice.code)
            put("fontScale", prefs.fontScaleMultiplier.toDouble())
            put("easyMode", prefs.easyModeEnabled)
            put("childMode", prefs.childModeEnabled)
            put("highContrast", prefs.highContrastEnabled)
            put("reduceMotion", prefs.reduceMotionEnabled)
        }.toString()

        v4.syncV7StateSlice("quran_progress", quranJson)
        v4.syncV7StateSlice("memorization", memoJson)
        v4.syncV7StateSlice("favorites", favJson)
        v4.syncV7StateSlice("prayer_settings", prayerJson)
        v4.syncV7StateSlice("user_settings", settingsJson)
        v4.syncProfileAndDailyLifeNow(
            isArabic = isArabic,
            preferredLanguageCode = prefs.language.code,
            khatmahPct = tracker.completionPercent(v2.surahAyahCounts.value),
            totalXp = v2.gamesProgress.value.totalPoints,
            streakDays = tasksSnap.currentStreakDays(),
            adhkarCompletedCount = _adhkarProgressMap.value.count { it.value > 0 },
            quranPagesRead = tracker.pagesReadToday
        )
    }

    fun saveActiveAiSessionToCloud(sessionId: String, titleOverride: String? = null) {
        val session = v2.aiSessions.value.firstOrNull { it.id == sessionId }
        val msgs = session?.messages ?: v2.aiMessages.value
        if (msgs.isEmpty()) return
        val arr = JSONArray()
        msgs.takeLast(40).forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("role", m.role.name)
                    put("text", m.text)
                    put("timestamp", m.timestampMillis)
                }
            )
        }
        val title = titleOverride?.takeIf { it.isNotBlank() }
            ?: session?.title
            ?: msgs.firstOrNull()?.text?.take(48)
            ?: "Noorix AI Chat"
        v4.syncSavedAiConversation(
            conversationId = sessionId.ifBlank { "conv_${System.currentTimeMillis()}" },
            title = title,
            messagesJson = arr.toString(),
            isFavorite = true,
            modelUsed = v4.selectedAiModel.value
        )
    }

    fun seekAudioTo(positionMs: Int) {
        audioPlayer.seekTo(positionMs)
        viewModelScope.launch {
            prefsRepo.setLastAudioPlayback(preferences.value.lastAudioSurahNumber, positionMs)
        }
    }

    fun setAudioPlaybackSpeed(speed: Float) {
        audioPlayer.setPlaybackSpeed(speed)
    }

    fun refreshPrayerTimesFromCurrentPrefs() {
        val prefs = preferences.value
        refreshPrayerTimes(
            lat = prefs.latitude,
            lng = prefs.longitude,
            label = prefs.customLocationLabel,
            methodId = prefs.calculationMethodId,
            asrSchoolId = prefs.asrSchoolId
        )
    }

    private fun refreshPrayerTimes(
        lat: Double,
        lng: Double,
        label: String,
        methodId: Int,
        asrSchoolId: Int
    ) {
        viewModelScope.launch {
            isRefreshingDayOrTimezone = true
            _prayerUiState.value = PrayerUiState.Loading
            val result = repository.fetchPrayerSchedule(
                latitude = lat,
                longitude = lng,
                locationLabel = label,
                methodId = methodId,
                asrSchoolId = asrSchoolId,
                dstOffsetHours = 0,
                isOnline = isOnline.value
            )
            result.fold(
                onSuccess = { schedule ->
                    lastScheduleDayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
                    lastTimezoneId = TimeZone.getDefault().id
                    _prayerUiState.value = PrayerUiState.Success(schedule)
                    updateCountdown(schedule)
                    checkInAppPrayerTrigger(schedule)
                    if (!schedule.isCalculatedOffline && !schedule.isFromCache) {
                        prefsRepo.setLastSyncedEpochMillis(System.currentTimeMillis())
                    }
                    notificationScheduler.schedulePrayerReminders(
                        schedule = schedule,
                        enabled = preferences.value.prayerNotificationsEnabled,
                        adhanPerPrayer = preferences.value.prayerAdhanEnabled,
                        language = preferences.value.language,
                        proMaxSettings = _prayerProMaxSettings.value,
                        dstOffsetHours = 0
                    )
                    fajrAlarm.reloadAndRescheduleFromPrefs()
                    refreshPrayerHealthReport(deepVerify = false)
                },
                onFailure = { error ->
                    val isAr = preferences.value.language == AppLanguage.ARABIC
                    _prayerUiState.value = PrayerUiState.Error(
                        if (isAr) {
                            "تعذر جلب مواقيت الصلاة. يرجى التحقق من الاتصال بالإنترنت."
                        } else {
                            error.localizedMessage ?: "Unable to fetch prayer times. Please check your internet connection."
                        }
                    )
                }
            )
            isRefreshingDayOrTimezone = false
        }
    }

    @SuppressLint("MissingPermission")
    fun detectDeviceLocation() {
        viewModelScope.launch {
            _locationStatusMessage.value = null
            try {
                val fusedClient = LocationServices.getFusedLocationProviderClient(getApplication<Application>())
                fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                    .addOnSuccessListener { location ->
                        if (location != null) {
                            viewModelScope.launch {
                                val resolvedName = reverseGeocodeLabel(location.latitude, location.longitude)
                                prefsRepo.setLocation(
                                    useAuto = true,
                                    cityId = "gps",
                                    label = resolvedName,
                                    latitude = location.latitude,
                                    longitude = location.longitude
                                )
                                compassManager.updateLocation(location.latitude, location.longitude)
                                refreshPrayerTimes(
                                    lat = location.latitude,
                                    lng = location.longitude,
                                    label = resolvedName,
                                    methodId = preferences.value.calculationMethodId,
                                    asrSchoolId = preferences.value.asrSchoolId
                                )
                            }
                        } else {
                            val isAr = preferences.value.language == AppLanguage.ARABIC
                            _locationStatusMessage.value = if (isAr) {
                                "تعذر تحديد الموقع عبر GPS حالياً. يمكنك اختيار المدينة يدوياً."
                            } else {
                                "GPS location temporarily unavailable. Select a city manually below."
                            }
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "Location detection failed", e)
                        val isAr = preferences.value.language == AppLanguage.ARABIC
                        _locationStatusMessage.value = if (isAr) {
                            "تعذر قراءة موقع GPS. يرجى اختيار المدينة يدوياً."
                        } else {
                            "Could not read GPS location. Select a city manually below."
                        }
                    }
            } catch (e: Exception) {
                Log.e(TAG, "detectDeviceLocation exception", e)
                val isAr = preferences.value.language == AppLanguage.ARABIC
                _locationStatusMessage.value = if (isAr) {
                    "الموقع الجغرافي غير متاح على هذا الجهاز. يرجى اختيار المدينة يدوياً."
                } else {
                    "Location unavailable on this device. Please choose a city manually."
                }
            }
        }
    }

    private suspend fun reverseGeocodeLabel(lat: Double, lng: Double): String = withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(getApplication(), Locale.getDefault())
            @Suppress("DEPRECATION")
            val list = geocoder.getFromLocation(lat, lng, 1)
            val addr = list?.firstOrNull()
            val city = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
            val country = addr?.countryName
            when {
                !city.isNullOrBlank() && !country.isNullOrBlank() -> "$city, $country"
                !city.isNullOrBlank() -> city
                !country.isNullOrBlank() -> country
                else -> String.format(Locale.US, "%.2f°, %.2f°", lat, lng)
            }
        } catch (_: Exception) {
            String.format(Locale.US, "%.2f°, %.2f°", lat, lng)
        }
    }

    fun selectPresetCity(city: CityPreset) {
        viewModelScope.launch {
            _locationStatusMessage.value = null
            val label = if (preferences.value.language == AppLanguage.ARABIC) {
                "${city.nameAr}، ${city.countryAr}"
            } else {
                "${city.nameEn}, ${city.countryEn}"
            }
            prefsRepo.setLocation(
                useAuto = false,
                cityId = city.id,
                label = label,
                latitude = city.latitude,
                longitude = city.longitude,
                methodId = city.defaultMethodId
            )
            compassManager.updateLocation(city.latitude, city.longitude)
            refreshPrayerTimes(
                lat = city.latitude,
                lng = city.longitude,
                label = label,
                methodId = city.defaultMethodId,
                asrSchoolId = preferences.value.asrSchoolId
            )
        }
    }

    fun searchManualCity(cityName: String, countryName: String) {
        if (cityName.isBlank()) return
        viewModelScope.launch {
            _prayerUiState.value = PrayerUiState.Loading
            _locationStatusMessage.value = null
            val prefs = preferences.value
            val result = repository.fetchPrayerScheduleByCityName(
                city = cityName,
                country = countryName,
                methodId = prefs.calculationMethodId,
                asrSchoolId = prefs.asrSchoolId,
                dstOffsetHours = 0
            )
            result.fold(
                onSuccess = { schedule ->
                    val resolvedLat = if (schedule.latitude != 0.0) schedule.latitude else prefs.latitude
                    val resolvedLng = if (schedule.longitude != 0.0) schedule.longitude else prefs.longitude
                    prefsRepo.setLocation(
                        useAuto = false,
                        cityId = "custom",
                        label = schedule.locationLabel,
                        latitude = resolvedLat,
                        longitude = resolvedLng
                    )
                    compassManager.updateLocation(resolvedLat, resolvedLng)
                    val updatedSchedule = schedule.copy(latitude = resolvedLat, longitude = resolvedLng)
                    _prayerUiState.value = PrayerUiState.Success(updatedSchedule)
                    updateCountdown(updatedSchedule)
                    notificationScheduler.schedulePrayerReminders(
                        schedule = updatedSchedule,
                        enabled = prefs.prayerNotificationsEnabled,
                        adhanPerPrayer = prefs.prayerAdhanEnabled,
                        language = prefs.language,
                        proMaxSettings = _prayerProMaxSettings.value,
                        dstOffsetHours = 0
                    )
                    fajrAlarm.reloadAndRescheduleFromPrefs()
                    refreshPrayerHealthReport(deepVerify = false)
                },
                onFailure = {
                    val isAr = preferences.value.language == AppLanguage.ARABIC
                    _locationStatusMessage.value = if (isAr) {
                        "لم يتم العثور على المدينة \"$cityName\". يرجى التحقق من الاسم أو اختيار مدينة من القائمة."
                    } else {
                        "City \"$cityName\" was not found. Check spelling or pick a city preset."
                    }
                    refreshPrayerTimesFromCurrentPrefs()
                }
            )
        }
    }

    fun setCalculationMethod(methodId: Int) {
        viewModelScope.launch {
            prefsRepo.setCalculationMethod(methodId)
            val prefs = preferences.value
            refreshPrayerTimes(
                lat = prefs.latitude,
                lng = prefs.longitude,
                label = prefs.customLocationLabel,
                methodId = methodId,
                asrSchoolId = prefs.asrSchoolId
            )
        }
    }

    fun setAsrSchool(schoolId: Int) {
        viewModelScope.launch {
            prefsRepo.setAsrSchool(schoolId)
            val prefs = preferences.value
            refreshPrayerTimes(
                lat = prefs.latitude,
                lng = prefs.longitude,
                label = prefs.customLocationLabel,
                methodId = prefs.calculationMethodId,
                asrSchoolId = schoolId
            )
        }
    }

    fun setDstOffsetHours(offsetHours: Int) {
        viewModelScope.launch {
            prefsRepo.setDstOffsetHours(offsetHours)
            val prefs = preferences.value
            refreshPrayerTimes(
                lat = prefs.latitude,
                lng = prefs.longitude,
                label = prefs.customLocationLabel,
                methodId = prefs.calculationMethodId,
                asrSchoolId = prefs.asrSchoolId
            )
        }
    }

    fun setNightComfortReader(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setNightComfortReader(enabled)
        }
    }

    fun clearAllLocalAndCloudAccountData(isArabic: Boolean) {
        v4.deleteCloudAndLocalProfile(isArabic = isArabic) {
            v2.clearAiChat()
            v2.clearNotifications()
            v2.clearSecurityAlerts()
            v2.deleteAllPrivateRecordings()
            quranCoach.clearAllV5UserData()
            fajrAlarm.clearAllUserFajrAlarms()
        }
    }

    private fun updatePreferenceOptimistically(
        transform: (UserPreferences) -> UserPreferences,
        persist: suspend () -> Unit
    ) {
        pendingPrefsWrites.incrementAndGet()
        _preferences.value = transform(_preferences.value)
        viewModelScope.launch {
            try {
                persist()
            } finally {
                val remaining = pendingPrefsWrites.decrementAndGet()
                if (remaining == 0) {
                    _preferences.value = prefsRepo.preferencesFlow.first()
                }
            }
        }
    }

    fun setAdhanVoice(voiceId: String) {
        updatePreferenceOptimistically(
            transform = { it.copy(selectedAdhanVoiceId = voiceId) },
            persist = {
                prefsRepo.setAdhanVoice(voiceId)
                refreshAdhanPreloadStatus(voiceId, autoPreloadIfUnlocked = _preferences.value.isAdhanUnlocked)
            }
        )
    }

    fun setAdhanVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        updatePreferenceOptimistically(
            transform = { it.copy(adhanVolume = clamped) },
            persist = {
                prefsRepo.setAdhanVolume(clamped)
                audioPlayer.updateVolume(clamped, _preferences.value.isAdhanMuted)
            }
        )
    }

    fun setAdhanMuted(muted: Boolean) {
        updatePreferenceOptimistically(
            transform = { it.copy(isAdhanMuted = muted) },
            persist = {
                prefsRepo.setAdhanMuted(muted)
                audioPlayer.updateVolume(_preferences.value.adhanVolume, muted)
            }
        )
    }

    fun setPrayerAdhanEnabled(prayer: PrayerName, enabled: Boolean) {
        val nextMap = _preferences.value.prayerAdhanEnabled + (prayer to enabled)
        updatePreferenceOptimistically(
            transform = { it.copy(prayerAdhanEnabled = it.prayerAdhanEnabled + (prayer to enabled)) },
            persist = {
                prefsRepo.setPrayerAdhanEnabled(prayer, enabled)
                val current = _prayerProMaxSettings.value
                val updatedPer = current.perPrayer.toMutableMap().apply {
                    this[prayer] = current.forPrayer(prayer).copy(adhanEnabled = enabled)
                }
                val nextProMax = current.copy(perPrayer = updatedPer)
                _prayerProMaxSettings.value = nextProMax
                proMaxStore.saveSettings(nextProMax)

                val state = _prayerUiState.value
                if (state is PrayerUiState.Success) {
                    notificationScheduler.schedulePrayerReminders(
                        schedule = state.schedule,
                        enabled = _preferences.value.prayerNotificationsEnabled,
                        adhanPerPrayer = nextMap,
                        language = _preferences.value.language,
                        proMaxSettings = nextProMax,
                        dstOffsetHours = 0
                    )
                }
                refreshPrayerHealthReport(deepVerify = false)
            }
        )
    }

    fun setPrayerNotificationsEnabled(enabled: Boolean) {
        updatePreferenceOptimistically(
            transform = { it.copy(prayerNotificationsEnabled = enabled) },
            persist = {
                prefsRepo.setPrayerNotificationsEnabled(enabled)
                val state = _prayerUiState.value
                if (state is PrayerUiState.Success) {
                    notificationScheduler.schedulePrayerReminders(
                        schedule = state.schedule,
                        enabled = enabled,
                        adhanPerPrayer = _preferences.value.prayerAdhanEnabled,
                        language = _preferences.value.language,
                        proMaxSettings = _prayerProMaxSettings.value,
                        dstOffsetHours = 0
                    )
                }
                refreshPrayerHealthReport(deepVerify = false)
            }
        )
    }

    // ---------------- V4.1 Prayer Pro Max & Health Diagnostics Controls ----------------

    fun setAdhanSoundMode(mode: AdhanSoundMode) {
        updateProMaxSettings(_prayerProMaxSettings.value.copy(soundMode = mode))
    }

    fun setAdhanVibrationEnabled(enabled: Boolean) {
        updateProMaxSettings(_prayerProMaxSettings.value.copy(vibrationEnabled = enabled))
    }

    fun setLockScreenVisibility(enabled: Boolean) {
        updateProMaxSettings(_prayerProMaxSettings.value.copy(lockScreenVisibility = enabled))
    }

    fun setLockScreenPrivacyMinimal(minimal: Boolean) {
        updateProMaxSettings(_prayerProMaxSettings.value.copy(lockScreenPrivacyMinimal = minimal))
    }

    fun setPrayerModeGlobalEnabled(enabled: Boolean) {
        updateProMaxSettings(_prayerProMaxSettings.value.copy(prayerModeGlobalEnabled = enabled))
    }

    fun setPrayerModeBackground(bgId: String) {
        updateProMaxSettings(_prayerProMaxSettings.value.copy(prayerModeBackgroundId = bgId))
    }

    fun setPrayerModeDuration(seconds: Int) {
        updateProMaxSettings(_prayerProMaxSettings.value.copy(prayerModeDurationSeconds = seconds))
    }

    fun setPerPrayerPreReminder(prayer: PrayerName, minutes: Int) {
        val current = _prayerProMaxSettings.value
        val valid = if (minutes in PrayerProMaxSettings.allowedPreReminderOffsets) minutes else 0
        val updatedMap = current.perPrayer.toMutableMap().apply {
            this[prayer] = current.forPrayer(prayer).copy(preReminderMinutes = valid)
        }
        updateProMaxSettings(current.copy(perPrayer = updatedMap))
    }

    fun setPerPrayerModeEnabled(prayer: PrayerName, enabled: Boolean) {
        val current = _prayerProMaxSettings.value
        val updatedMap = current.perPrayer.toMutableMap().apply {
            this[prayer] = current.forPrayer(prayer).copy(prayerModeEnabled = enabled)
        }
        updateProMaxSettings(current.copy(perPrayer = updatedMap))
    }

    private fun updateProMaxSettings(next: PrayerProMaxSettings) {
        _prayerProMaxSettings.value = next
        proMaxStore.saveSettings(next)
        val state = _prayerUiState.value
        if (state is PrayerUiState.Success) {
            notificationScheduler.schedulePrayerReminders(
                schedule = state.schedule,
                enabled = preferences.value.prayerNotificationsEnabled,
                adhanPerPrayer = preferences.value.prayerAdhanEnabled,
                language = preferences.value.language,
                proMaxSettings = next,
                dstOffsetHours = 0
            )
        }
        refreshPrayerHealthReport(deepVerify = false)
    }

    fun refreshPrayerHealthReport(deepVerify: Boolean = false) {
        val app = getApplication<Application>()
        val schedule = (_prayerUiState.value as? PrayerUiState.Success)?.schedule
        _prayerHealthReport.value = PrayerHealthDiagnostics.inspectCurrentHealth(
            context = app,
            preferences = preferences.value,
            schedule = schedule,
            proMaxSettings = _prayerProMaxSettings.value,
            deepVerify = deepVerify
        )
    }

    fun runFullDiagnosticTest() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                OfflineChimeAudioProvider.ensureShortChimeFile(getApplication())
            }
            val state = _prayerUiState.value
            if (state is PrayerUiState.Success) {
                notificationScheduler.schedulePrayerReminders(
                    schedule = state.schedule,
                    enabled = preferences.value.prayerNotificationsEnabled,
                    adhanPerPrayer = preferences.value.prayerAdhanEnabled,
                    language = preferences.value.language,
                    proMaxSettings = _prayerProMaxSettings.value,
                    dstOffsetHours = 0
                )
            }
            refreshPrayerHealthReport(deepVerify = true)
        }
    }

    fun sendInstantTestNotification(): Boolean {
        val posted = PrayerHealthDiagnostics.fireInstantTestNotification(
            context = getApplication(),
            language = preferences.value.language
        )
        v2.reloadNotificationsFromDisk()
        refreshPrayerHealthReport(deepVerify = false)
        return posted
    }

    fun testBackgroundAdhanService() {
        val app = getApplication<Application>()
        val prefs = preferences.value
        val proMax = _prayerProMaxSettings.value
        val isAr = prefs.language == AppLanguage.ARABIC
        val voice = IslamicContentProvider.adhanVoices.firstOrNull {
            it.id == prefs.selectedAdhanVoiceId
        } ?: IslamicContentProvider.adhanVoices.first()
        val nowFormatted = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Calendar.getInstance().time)
        AdhanPlaybackService.startAdhan(
            context = app,
            notificationId = AdhanPlaybackService.DEFAULT_NOTIFICATION_ID,
            title = if (isAr) "اختبار خدمة الأذان في الخلفية" else "Background Adhan Service Test",
            body = if (isAr) voice.nameAr else voice.nameEn,
            voiceId = voice.id,
            volume = prefs.adhanVolume,
            isMuted = false,
            soundMode = proMax.soundMode,
            prayerKey = "test",
            prayerTime = nowFormatted,
            prayerModeEnabled = proMax.prayerModeGlobalEnabled,
            lockScreenVisible = proMax.lockScreenVisibility,
            vibrationEnabled = proMax.vibrationEnabled,
            isArabic = isAr,
            triggerKey = "diag-test-${System.currentTimeMillis()}"
        )
    }

    fun setAdhkarRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAdhkarRemindersEnabled(enabled)
            val smart = v4.smartNotifications.value
            notificationScheduler.scheduleAdhkarReminders(
                enabled = enabled,
                language = preferences.value.language,
                dndEnabled = smart.dndEnabled,
                dndStartHour = smart.dndStartHour,
                dndEndHour = smart.dndEndHour
            )
        }
    }

    fun unlockAndPreloadAdhan() {
        viewModelScope.launch {
            prefsRepo.setAdhanUnlocked(true)
            preloadSelectedAdhan()
        }
    }

    fun preloadSelectedAdhan() {
        val voice = IslamicContentProvider.adhanVoices.firstOrNull {
            it.id == preferences.value.selectedAdhanVoiceId
        } ?: IslamicContentProvider.adhanVoices.first()
        viewModelScope.launch {
            _adhanPreloadState.value = AdhanPreloadState.Preloading
            repository.preloadAndVerifyAdhan(voice).fold(
                onSuccess = {
                    _adhanPreloadState.value = AdhanPreloadState.Ready
                    repository.downloadManager.refreshStorageSummary(preferences.value.selectedReciterId)
                },
                onFailure = { err ->
                    val isAr = preferences.value.language == AppLanguage.ARABIC
                    _adhanPreloadState.value = AdhanPreloadState.Error(
                        if (isAr) {
                            "تعذر تحميل ملف الأذان مسبقاً. سيتم استخدام البث المباشر عند الاتصال."
                        } else {
                            err.localizedMessage ?: "Failed to preload Adhan MP3."
                        }
                    )
                }
            )
        }
    }

    private fun refreshAdhanPreloadStatus(voiceId: String, autoPreloadIfUnlocked: Boolean) {
        if (repository.isAdhanFileVerified(voiceId)) {
            _adhanPreloadState.value = AdhanPreloadState.Ready
        } else {
            _adhanPreloadState.value = AdhanPreloadState.NotCached
            if (autoPreloadIfUnlocked) {
                preloadSelectedAdhan()
            }
        }
    }

    fun previewAdhanVoice(voiceId: String) {
        val currentPreview = _previewingAdhanVoiceId.value
        val curAudio = audioPlayer.state.value
        if (currentPreview == voiceId &&
            (curAudio.isPlaying || curAudio.isPreparing || curAudio.errorMessage != null)
        ) {
            stopAdhanPreview()
            return
        }
        val prefs = preferences.value
        val voice = IslamicContentProvider.adhanVoices.firstOrNull { it.id == voiceId }
            ?: IslamicContentProvider.adhanVoices.first()
        ttsPlayer.stop()
        _previewingAdhanVoiceId.value = voice.id
        val isAr = prefs.language == AppLanguage.ARABIC
        val localFile = repository.getCachedAdhanFile(voice.id).takeIf { it.exists() }
        audioPlayer.playUrl(
            url = voice.audioUrl,
            kind = AudioSourceKind.ADHAN,
            title = if (isAr) voice.nameAr else voice.nameEn,
            subtitle = if (isAr) "معاينة صوت المؤذن" else "Muezzin Voice Preview",
            volume = prefs.adhanVolume.coerceAtLeast(0.25f),
            isMuted = false,
            repeat = false,
            localFile = localFile,
            onCompleted = {
                if (_previewingAdhanVoiceId.value == voice.id) {
                    _previewingAdhanVoiceId.value = null
                }
            }
        )
    }

    fun stopAdhanPreview() {
        _previewingAdhanVoiceId.value = null
        if (audioPlayer.state.value.kind == AudioSourceKind.ADHAN) {
            audioPlayer.stop()
        }
    }

    fun playTestAdhan(forcePrayerMode: Boolean = true) {
        _previewingAdhanVoiceId.value = null
        val prefs = preferences.value
        val proMax = _prayerProMaxSettings.value
        val voice = IslamicContentProvider.adhanVoices.firstOrNull {
            it.id == prefs.selectedAdhanVoiceId
        } ?: IslamicContentProvider.adhanVoices.first()
        ttsPlayer.stop()
        val isAr = prefs.language == AppLanguage.ARABIC
        val fallbackChime = OfflineChimeAudioProvider.ensureShortChimeFile(getApplication())
        val localFile = when (proMax.soundMode) {
            AdhanSoundMode.SHORT_ALERT -> fallbackChime
            AdhanSoundMode.FULL_ADHAN -> repository.getCachedAdhanFile(voice.id).takeIf { it.exists() } ?: fallbackChime
        }
        val nextPrayerEntry = (_prayerUiState.value as? PrayerUiState.Success)
            ?.schedule?.entries?.firstOrNull { it.prayer == _nextPrayer.value?.nextPrayer }
        val nowTimeFormatted = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Calendar.getInstance().time)

        if (forcePrayerMode || proMax.prayerModeGlobalEnabled) {
            _fullScreenAdhanState.value = FullScreenAdhanState(
                isVisible = true,
                prayerNameEn = nextPrayerEntry?.prayer?.titleEn ?: "Prayer Mode Preview",
                prayerNameAr = nextPrayerEntry?.prayer?.titleAr ?: "وضع الصلاة الخاشع",
                prayerTimeFormatted = nextPrayerEntry?.timeFormatted ?: nowTimeFormatted,
                locationLabel = prefs.customLocationLabel,
                voiceNameEn = voice.nameEn,
                voiceNameAr = voice.nameAr,
                isTest = true
            )
        }

        val audioUrl = if (proMax.soundMode == AdhanSoundMode.SHORT_ALERT) "" else voice.audioUrl
        audioPlayer.playUrl(
            url = audioUrl,
            kind = AudioSourceKind.ADHAN,
            title = if (isAr) voice.nameAr else voice.nameEn,
            subtitle = if (proMax.soundMode == AdhanSoundMode.SHORT_ALERT) {
                if (isAr) "تنبيه قصير هادئ" else "Short Alert Mode"
            } else {
                if (isAr) "تجربة صوت الأذان" else "Adhan Audio Preview"
            },
            volume = prefs.adhanVolume,
            isMuted = prefs.isAdhanMuted,
            repeat = false,
            localFile = localFile
        )
    }

    fun handleNotificationLaunch(
        prayerKey: String,
        prayerTime: String,
        openPrayerMode: Boolean = true
    ) {
        v2.reloadNotificationsFromDisk()
        val prefs = preferences.value
        val proMax = _prayerProMaxSettings.value
        val matchedPrayer = PrayerName.fiveDailyPrayers.firstOrNull {
            it.key.equals(prayerKey, ignoreCase = true)
        }
        val perPrayer = matchedPrayer?.let { proMax.forPrayer(it) } ?: PerPrayerSettings()
        val shouldShowPrayerMode = openPrayerMode && proMax.prayerModeGlobalEnabled && perPrayer.prayerModeEnabled
        if (!shouldShowPrayerMode) return

        val voiceId = perPrayer.voiceIdOverride ?: prefs.selectedAdhanVoiceId
        val voice = IslamicContentProvider.adhanVoices.firstOrNull {
            it.id == voiceId
        } ?: IslamicContentProvider.adhanVoices.first()
        val nowTime = prayerTime.ifBlank {
            SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Calendar.getInstance().time)
        }

        _fullScreenAdhanState.value = FullScreenAdhanState(
            isVisible = true,
            prayerNameEn = matchedPrayer?.titleEn ?: "Prayer Time",
            prayerNameAr = matchedPrayer?.titleAr ?: "حان وقت الصلاة",
            prayerTimeFormatted = nowTime,
            locationLabel = prefs.customLocationLabel,
            voiceNameEn = voice.nameEn,
            voiceNameAr = voice.nameAr,
            isTest = false
        )
    }

    fun stopAdhanPlayback() {
        _previewingAdhanVoiceId.value = null
        BackgroundAdhanController.stop(getApplication())
        if (audioPlayer.state.value.kind == AudioSourceKind.ADHAN) {
            audioPlayer.stop()
        }
    }

    fun dismissAdhanScreen() {
        _previewingAdhanVoiceId.value = null
        BackgroundAdhanController.stop(getApplication())
        if (audioPlayer.state.value.kind == AudioSourceKind.ADHAN) {
            audioPlayer.stop()
        }
        _fullScreenAdhanState.value = _fullScreenAdhanState.value.copy(isVisible = false)
    }

    fun onAppResumed() {
        v2.reloadNotificationsFromDisk()
        refreshPrayerHealthReport(deepVerify = false)
        fajrAlarm.refreshDiagnostics()
        val currentDay = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val currentTz = TimeZone.getDefault().id
        if ((currentDay != lastScheduleDayOfYear || currentTz != lastTimezoneId) && !isRefreshingDayOrTimezone) {
            refreshPrayerTimesFromCurrentPrefs()
            return
        }
        val state = _prayerUiState.value
        if (state is PrayerUiState.Success) {
            updateCountdown(state.schedule)
            checkInAppPrayerTrigger(state.schedule)
        }
    }

    fun onSystemTimeOrTimezoneChanged() {
        refreshPrayerTimesFromCurrentPrefs()
        fajrAlarm.reloadAndRescheduleFromPrefs()
    }

    // ---------------- Quran Section ----------------

    fun loadAllSurahs() {
        viewModelScope.launch {
            _surahListState.value = SurahListUiState.Loading
            repository.fetchAllSurahs(isOnline = isOnline.value).fold(
                onSuccess = { surahs ->
                    _surahListState.value = SurahListUiState.Success(surahs)
                    v2.updateSurahAyahCounts(surahs)
                    quranCoach.refreshLocalSurahPool()
                },
                onFailure = {
                    val isAr = preferences.value.language == AppLanguage.ARABIC
                    _surahListState.value = SurahListUiState.Error(
                        if (isAr) {
                            "تعذر تحميل قائمة السور. يمكنك تحميل القرآن من مركز التحميل أو التحقق من الإنترنت."
                        } else {
                            it.localizedMessage ?: "Unable to load Surahs. Download Quran in Offline Center or check connection."
                        }
                    )
                }
            )
        }
    }

    fun openSurah(surahNumber: Int, reciterOverride: String? = null) {
        val clamped = surahNumber.coerceIn(1, 114)
        val reciter = reciterOverride ?: preferences.value.selectedReciterId
        viewModelScope.launch {
            _surahDetailState.value = SurahDetailUiState.Loading
            repository.fetchSurahDetail(clamped, reciter, isOnline = isOnline.value).fold(
                onSuccess = { detail ->
                    _surahDetailState.value = SurahDetailUiState.Success(detail)
                    prefsRepo.setLastReadingPosition(clamped, 1)
                    v2.recordSurahOpened(clamped)
                },
                onFailure = {
                    val isAr = preferences.value.language == AppLanguage.ARABIC
                    _surahDetailState.value = SurahDetailUiState.Error(
                        if (isAr) {
                            "السورة رقم $clamped غير محملة أوفلاين بعد وتعذر تحميلها."
                        } else {
                            it.localizedMessage ?: "Surah $clamped is not downloaded offline yet."
                        }
                    )
                }
            )
        }
    }

    fun toggleSurahCompleted(surahNumber: Int) {
        v2.toggleSurahCompleted(surahNumber)
    }

    fun closeSurahReader() {
        prefetchAyahJob?.cancel()
        prefetchAyahJob = null
        _surahDetailState.value = SurahDetailUiState.Idle
    }

    fun playAyah(detail: SurahDetail, ayahIndex: Int) {
        val ayah = detail.ayahs.getOrNull(ayahIndex) ?: return
        prefetchAyahJob?.cancel()
        prefetchAyahJob = null
        _activeAyahIndex.value = ayahIndex
        ttsPlayer.stop()
        viewModelScope.launch {
            prefsRepo.setLastReadingPosition(detail.summary.number, ayah.numberInSurah)
            prefsRepo.setLastAudioPlayback(detail.summary.number, 0)
        }
        val prefs = preferences.value
        val isAr = prefs.language == AppLanguage.ARABIC
        val title = if (isAr) {
            "${detail.summary.arabicName} • الآية ${ayah.numberInSurah}"
        } else {
            "${detail.summary.englishName} • Ayah ${ayah.numberInSurah}"
        }
        val reciterName = IslamicContentProvider.quranReciters
            .firstOrNull { it.editionId == detail.reciterId }
            ?.let { if (isAr) it.nameAr else it.nameEn } ?: detail.reciterId
        val unavailableMessage = if (isAr) {
            "تعذر تشغيل تلاوة $reciterName لهذه الآية."
        } else {
            "Couldn't play $reciterName for this ayah."
        }

        // Full-Surah MP3 streams share the identical URL across all Ayahs in the Surah;
        // when finished, advance directly to the next Surah instead of replaying the whole Surah per Ayah.
        val isSingleMp3Surah = detail.ayahs.size > 1 &&
            ayah.audioUrl.isNotBlank() &&
            ayah.audioUrl == detail.ayahs.getOrNull(ayahIndex + 1)?.audioUrl

        val candidates = buildAyahAudioCandidates(detail, ayah)
        val localFile = findValidLocalOrPrefetchedAyahFile(
            reciterId = detail.reciterId,
            surahNumber = detail.summary.number,
            ayah = ayah
        )

        if (localFile == null && candidates.isEmpty()) {
            audioPlayer.showError(
                kind = AudioSourceKind.QURAN,
                title = title,
                subtitle = reciterName,
                message = unavailableMessage
            )
            return
        }

        audioPlayer.playUrl(
            url = candidates.firstOrNull().orEmpty(),
            kind = AudioSourceKind.QURAN,
            title = title,
            subtitle = reciterName,
            volume = prefs.adhanVolume,
            isMuted = false,
            repeat = audioPlayer.state.value.isRepeatEnabled,
            localFile = localFile,
            fallbackUrls = candidates.drop(1),
            errorMessageOverride = unavailableMessage,
            onPrepared = {
                if (!isSingleMp3Surah) {
                    prefetchNextAyah(detail, ayahIndex)
                }
            },
            onCompleted = {
                if (!audioPlayer.state.value.isRepeatEnabled) {
                    val overlay = quranCoach.readerOverlay.value
                    if (overlay.loopEnabled && !isSingleMp3Surah) {
                        if (quranCoach.consumeOrResetAyahRepeat()) {
                            playAyah(detail, ayahIndex)
                        } else {
                            val fromIdx = (overlay.loopFromAyah - 1).coerceIn(0, (detail.ayahs.size - 1).coerceAtLeast(0))
                            val toIdx = (overlay.loopToAyah - 1).coerceIn(fromIdx, (detail.ayahs.size - 1).coerceAtLeast(0))
                            val nextLoopIdx = if (ayahIndex in fromIdx until toIdx) ayahIndex + 1 else fromIdx
                            playAyah(detail, nextLoopIdx)
                        }
                    } else if (isSingleMp3Surah) {
                        v2.toggleSurahCompleted(detail.summary.number, forceComplete = true)
                        if (detail.summary.number < 114) {
                            openAndAutoPlaySurah(detail.summary.number + 1)
                        } else {
                            _activeAyahIndex.value = -1
                        }
                    } else {
                        val nextIndex = ayahIndex + 1
                        if (nextIndex < detail.ayahs.size) {
                            playAyah(detail, nextIndex)
                        } else {
                            v2.toggleSurahCompleted(detail.summary.number, forceComplete = true)
                            if (detail.summary.number < 114) {
                                openAndAutoPlaySurah(detail.summary.number + 1)
                            } else {
                                _activeAyahIndex.value = -1
                            }
                        }
                    }
                }
            }
        )
    }

    private fun buildAyahAudioCandidates(detail: SurahDetail, ayah: AyahItem): List<String> {
        val surahNumber = detail.summary.number
        val ayahInSurah = ayah.numberInSurah
        val globalAyahNumber = ayah.globalNumber
        val sss = surahNumber.toString().padStart(3, '0')
        val aaa = ayahInSurah.toString().padStart(3, '0')

        val primaryUrl = NoorixRepository.resolveAyahAudioUrl(
            reciterId = detail.reciterId,
            surahNumber = surahNumber,
            ayahInSurah = ayahInSurah,
            globalAyahNumber = globalAyahNumber,
            apiAudioUrl = ayah.audioUrl
        )

        val reciters = IslamicContentProvider.quranReciters
        val currentIdx = reciters.indexOfFirst { it.editionId == detail.reciterId }
        val nextReciter = if (reciters.size > 1) {
            val start = if (currentIdx >= 0) currentIdx + 1 else 0
            (0 until reciters.size)
                .map { reciters[(start + it) % reciters.size] }
                .firstOrNull { it.editionId != detail.reciterId && it.ayahCdnBaseUrl.isNotBlank() }
                ?: reciters.firstOrNull { it.editionId != detail.reciterId }
        } else {
            null
        }
        val nextReciterUrl = nextReciter?.let {
            NoorixRepository.resolveAyahAudioUrl(
                reciterId = it.editionId,
                surahNumber = surahNumber,
                ayahInSurah = ayahInSurah,
                globalAyahNumber = globalAyahNumber
            )
        }

        val everyAyahAlafasyUrl = "https://everyayah.com/data/Alafasy_128kbps/$sss$aaa.mp3"
        val islamicNetworkUrl = "https://cdn.islamic.network/quran/audio/128/${detail.reciterId}/$globalAyahNumber.mp3"
        val abdulBasitCdn64Url = "https://cdn.islamic.network/quran/audio/64/ar.abdulbasitmurattal/$globalAyahNumber.mp3"

        return buildList {
            addAll(withCdn64Fallback(primaryUrl))
            if (detail.reciterId == "ar.abdulbasitmurattal") {
                add(abdulBasitCdn64Url)
            }
            addAll(withCdn64Fallback(nextReciterUrl))
            add(everyAyahAlafasyUrl)
            if (detail.reciterId == "ar.abdulbasitmurattal") {
                add(abdulBasitCdn64Url)
            } else {
                addAll(withCdn64Fallback(islamicNetworkUrl))
            }
        }.filter { it.isNotBlank() }.distinct()
    }

    private fun withCdn64Fallback(url: String?): List<String> {
        if (url.isNullOrBlank()) return emptyList()
        val cdn128Segment = "cdn.islamic.network/quran/audio/128/"
        return if (url.contains(cdn128Segment)) {
            listOf(url, url.replaceFirst(cdn128Segment, "cdn.islamic.network/quran/audio/64/"))
        } else {
            listOf(url)
        }
    }

    private fun ayahPrefetchDir(): File =
        File(getApplication<Application>().cacheDir, "quran_ayah_prefetch").apply {
            if (!exists()) mkdirs()
        }

    private fun ayahPrefetchFile(reciterId: String, surahNumber: Int, ayahNumber: Int): File {
        val safeReciter = reciterId.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val sss = surahNumber.toString().padStart(3, '0')
        val aaa = ayahNumber.toString().padStart(3, '0')
        return File(ayahPrefetchDir(), "${safeReciter}_${sss}${aaa}.mp3")
    }

    private fun findValidLocalOrPrefetchedAyahFile(
        reciterId: String,
        surahNumber: Int,
        ayah: AyahItem
    ): File? {
        val downloaded = ayah.localAudioPath?.let(::File)
        if (downloaded != null && downloaded.exists() && downloaded.length() > 10_000L) {
            return downloaded
        }
        val prefetched = ayahPrefetchFile(reciterId, surahNumber, ayah.numberInSurah)
        if (prefetched.exists() && prefetched.length() > 10_000L) {
            return prefetched
        }
        return null
    }

    private fun prefetchNextAyah(detail: SurahDetail, currentIndex: Int) {
        if (!isOnline.value) return
        val nextAyah = detail.ayahs.getOrNull(currentIndex + 1) ?: return
        if (findValidLocalOrPrefetchedAyahFile(detail.reciterId, detail.summary.number, nextAyah) != null) {
            return
        }
        val candidates = buildAyahAudioCandidates(detail, nextAyah)
        if (candidates.isEmpty()) return

        val targetFile = ayahPrefetchFile(detail.reciterId, detail.summary.number, nextAyah.numberInSurah)
        prefetchAyahJob?.cancel()
        prefetchAyahJob = viewModelScope.launch(Dispatchers.IO) {
            val tmpFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
            for (url in candidates) {
                if (!isActive) return@launch
                try {
                    val request = Request.Builder().url(url).build()
                    repository.httpClient.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) return@use
                        val contentType = response.header("Content-Type").orEmpty().lowercase(Locale.ROOT)
                        if (contentType.startsWith("text/") || contentType.startsWith("application/json")) {
                            return@use
                        }
                        val body = response.body ?: return@use
                        var totalBytes = 0L
                        tmpFile.outputStream().use { out ->
                            body.byteStream().use { input ->
                                val buffer = ByteArray(8192)
                                while (true) {
                                    if (!isActive) {
                                        tmpFile.delete()
                                        return@launch
                                    }
                                    val read = input.read(buffer)
                                    if (read == -1) break
                                    out.write(buffer, 0, read)
                                    totalBytes += read
                                }
                            }
                        }
                        if (totalBytes > 10_000L && isActive) {
                            if (targetFile.exists()) targetFile.delete()
                            if (tmpFile.renameTo(targetFile)) {
                                prunePrefetchCache()
                                return@launch
                            }
                        }
                        tmpFile.delete()
                    }
                } catch (ce: CancellationException) {
                    tmpFile.delete()
                    throw ce
                } catch (e: Exception) {
                    tmpFile.delete()
                    Log.d(TAG, "Prefetch failed for $url: ${e.message}")
                }
            }
        }
    }

    private fun prunePrefetchCache(maxFiles: Int = 12) {
        val dir = ayahPrefetchDir()
        val files = dir.listFiles()?.filter { it.isFile && !it.name.endsWith(".tmp") } ?: return
        if (files.size <= maxFiles) return
        files.sortedBy { it.lastModified() }
            .take(files.size - maxFiles)
            .forEach { it.delete() }
    }

    fun openAndAutoPlaySurah(surahNumber: Int) {
        val clamped = surahNumber.coerceIn(1, 114)
        val reciter = preferences.value.selectedReciterId
        viewModelScope.launch {
            _surahDetailState.value = SurahDetailUiState.Loading
            repository.fetchSurahDetail(clamped, reciter, isOnline = isOnline.value).fold(
                onSuccess = { detail ->
                    _surahDetailState.value = SurahDetailUiState.Success(detail)
                    playAyah(detail, 0)
                },
                onFailure = {
                    _surahDetailState.value = SurahDetailUiState.Error(
                        it.localizedMessage ?: "Could not load next Surah."
                    )
                }
            )
        }
    }

    fun setReciter(reciterId: String) {
        viewModelScope.launch {
            prefsRepo.setReciter(reciterId)
            repository.downloadManager.refreshStorageSummary(reciterId)
            val current = _surahDetailState.value
            if (current is SurahDetailUiState.Success) {
                openSurah(current.detail.summary.number, reciterId)
            }
        }
    }

    fun setQuranFontSize(sizeSp: Float) {
        viewModelScope.launch { prefsRepo.setQuranFontSize(sizeSp) }
    }

    fun toggleBookmark(surah: SurahSummary, ayah: AyahItem) {
        viewModelScope.launch {
            prefsRepo.toggleBookmark(
                QuranBookmark(
                    surahNumber = surah.number,
                    ayahNumber = ayah.numberInSurah,
                    surahEnglishName = surah.englishName,
                    surahArabicName = surah.arabicName,
                    arabicSnippet = ayah.arabicText.take(80)
                )
            )
        }
    }

    fun searchVerses(keyword: String) {
        if (keyword.trim().length < 2) {
            _verseSearchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            _isSearchingVerses.value = true
            repository.searchVerses(keyword, isOnline = isOnline.value).fold(
                onSuccess = { _verseSearchResults.value = it },
                onFailure = { _verseSearchResults.value = emptyList() }
            )
            _isSearchingVerses.value = false
        }
    }

    // ---------------- Offline Download Center ----------------

    fun clearDownloadFeedback() {
        _downloadFeedbackMessage.value = null
    }

    fun downloadAllQuranText(overwrite: Boolean = false) {
        val action = {
            activeDownloadJob?.cancel()
            activeDownloadJob = viewModelScope.launch {
                val res = repository.downloadManager.downloadFullQuranText(overwriteExisting = overwrite)
                res.onSuccess {
                    loadAllSurahs()
                    prefsRepo.setLastSyncedEpochMillis(System.currentTimeMillis())
                }
            }
            Unit
        }
        lastDownloadAction = action
        action()
    }

    fun downloadSingleSurahText(surahNumber: Int) {
        viewModelScope.launch {
            val res = repository.downloadManager.downloadSingleSurahText(surahNumber)
            val isAr = preferences.value.language == AppLanguage.ARABIC
            res.fold(
                onSuccess = {
                    _downloadFeedbackMessage.value = if (isAr) {
                        "تم حفظ نص ${it.summary.arabicName} أوفلاين بنجاح."
                    } else {
                        "Saved ${it.summary.englishName} text offline."
                    }
                    val cur = _surahDetailState.value
                    if (cur is SurahDetailUiState.Success && cur.detail.summary.number == surahNumber) {
                        _surahDetailState.value = SurahDetailUiState.Success(it)
                    }
                    quranCoach.refreshLocalSurahPool()
                },
                onFailure = { err ->
                    _downloadFeedbackMessage.value = err.localizedMessage
                        ?: if (isAr) "تعذر تحميل السورة." else "Failed downloading Surah."
                }
            )
        }
    }

    fun downloadSurahAudio(surahNumber: Int) {
        val reciter = preferences.value.selectedReciterId
        val action = {
            activeDownloadJob?.cancel()
            activeDownloadJob = viewModelScope.launch {
                val res = repository.downloadManager.downloadSurahAudio(surahNumber, reciter, trackProgress = true)
                res.onSuccess {
                    val cur = _surahDetailState.value
                    if (cur is SurahDetailUiState.Success && cur.detail.summary.number == surahNumber) {
                        openSurah(surahNumber, reciter)
                    }
                }
            }
            Unit
        }
        lastDownloadAction = action
        action()
    }

    fun downloadAdhanVoice(voice: AdhanVoice) {
        val action = {
            activeDownloadJob?.cancel()
            activeDownloadJob = viewModelScope.launch {
                val res = repository.downloadManager.downloadAdhanVoice(voice, trackProgress = true)
                res.onSuccess {
                    if (voice.id == preferences.value.selectedAdhanVoiceId) {
                        _adhanPreloadState.value = AdhanPreloadState.Ready
                    }
                }
            }
            Unit
        }
        lastDownloadAction = action
        action()
    }

    fun downloadEverythingForOffline(includeShortSurahsAudio: Boolean) {
        val reciter = preferences.value.selectedReciterId
        val action = {
            activeDownloadJob?.cancel()
            activeDownloadJob = viewModelScope.launch {
                val res = repository.downloadManager.downloadEverythingForOffline(
                    reciterId = reciter,
                    includeShortSurahsAudio = includeShortSurahsAudio
                )
                res.onSuccess {
                    loadAllSurahs()
                    refreshAdhanPreloadStatus(preferences.value.selectedAdhanVoiceId, autoPreloadIfUnlocked = false)
                    prefsRepo.setLastSyncedEpochMillis(System.currentTimeMillis())
                }
            }
            Unit
        }
        lastDownloadAction = action
        action()
    }

    fun pauseDownload() {
        repository.downloadManager.pauseActiveDownload()
    }

    fun resumeDownload() {
        repository.downloadManager.resumeActiveDownload()
    }

    fun cancelDownload() {
        repository.downloadManager.cancelActiveDownload()
        activeDownloadJob?.cancel()
    }

    fun retryLastDownload() {
        lastDownloadAction?.invoke()
    }

    fun deleteAdhanVoice(voiceId: String) {
        repository.downloadManager.deleteAdhanAudio(voiceId)
        if (voiceId == preferences.value.selectedAdhanVoiceId) {
            _adhanPreloadState.value = AdhanPreloadState.NotCached
        }
    }

    fun deleteSurahAudio(surahNumber: Int) {
        val reciter = preferences.value.selectedReciterId
        repository.downloadManager.deleteSurahAudio(reciter, surahNumber)
        val cur = _surahDetailState.value
        if (cur is SurahDetailUiState.Success && cur.detail.summary.number == surahNumber) {
            openSurah(surahNumber, reciter)
        }
    }

    fun deleteAllQuranAudio() {
        repository.downloadManager.deleteAllQuranAudio()
    }

    fun deleteAllQuranText() {
        repository.downloadManager.deleteAllQuranText()
    }

    fun checkForUpdatesWhenOnline() {
        val isAr = preferences.value.language == AppLanguage.ARABIC
        if (!isOnline.value) {
            _downloadFeedbackMessage.value = if (isAr) {
                "أنت الآن في وضع عدم الاتصال. اتصل بالإنترنت للتحقق من التحديثات."
            } else {
                "You are offline. Connect to the internet to check for updates."
            }
            return
        }
        viewModelScope.launch {
            refreshPrayerTimesFromCurrentPrefs()
            loadAllSurahs()
            if (storageSummary.value.quranTextSurahsDownloaded in 1..113) {
                downloadAllQuranText(overwrite = false)
            }
            prefsRepo.setLastSyncedEpochMillis(System.currentTimeMillis())
            _downloadFeedbackMessage.value = if (isAr) {
                "تمت المزامنة وتحديث المواقيت والفهارس بنجاح."
            } else {
                "Prayer schedules and Quran index synced successfully."
            }
        }
    }

    // ---------------- Official APK Download (GitHub Releases) ----------------

    fun refreshApkReleases(repoOverride: String? = null) {
        val repoSlug = (repoOverride ?: preferences.value.githubReleaseRepo).trim()
        val isAr = preferences.value.language == AppLanguage.ARABIC
        if (repoSlug.isBlank() || !repoSlug.contains("/")) {
            _apkReleaseState.value = ApkReleaseUiState.Unavailable(
                if (isAr) "يرجى تحديد مستودع GitHub صحيح بصيغة owner/repo."
                else "Please configure a valid GitHub repository (owner/repo)."
            )
            return
        }
        viewModelScope.launch {
            _apkReleaseState.value = ApkReleaseUiState.Loading
            repository.fetchApkReleases(repoSlug).fold(
                onSuccess = { releases ->
                    if (releases.isEmpty()) {
                        _apkReleaseState.value = ApkReleaseUiState.Unavailable(
                            if (isAr) "ملف التطبيق غير متاح للتحميل حالياً."
                            else "The APK file is currently unavailable for download."
                        )
                    } else {
                        _apkReleaseState.value = ApkReleaseUiState.Available(
                            latest = releases.first(),
                            allReleases = releases
                        )
                    }
                },
                onFailure = {
                    _apkReleaseState.value = ApkReleaseUiState.Unavailable(
                        if (isAr) "ملف التطبيق غير متاح للتحميل حالياً."
                        else "The APK file is currently unavailable for download."
                    )
                }
            )
        }
    }

    fun updateGithubReleaseRepo(repoSlug: String) {
        val cleaned = repoSlug.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .trim('/')
        if (!cleaned.contains("/")) return
        viewModelScope.launch {
            prefsRepo.setGithubReleaseRepo(cleaned)
            refreshApkReleases(cleaned)
        }
    }

    // ---------------- Gemini TTS Pronunciation & Explanations ----------------

    fun speakWithGeminiTts(label: String, text: String, languageHint: String = "Arabic") {
        ttsPlayer.speak(
            scope = viewModelScope,
            label = label,
            textToSpeak = text,
            languageHint = languageHint,
            onBeforeStart = { audioPlayer.stop() }
        )
    }

    fun stopGeminiTts() {
        ttsPlayer.stop()
    }

    // ---------------- Adhkar & Tasbeeh ----------------

    fun incrementDhikrProgress(dhikr: DhikrItem) {
        val currentMap = _adhkarProgressMap.value.toMutableMap()
        val current = currentMap[dhikr.id] ?: 0
        val next = if (current >= dhikr.targetCount) 0 else current + 1
        currentMap[dhikr.id] = next
        _adhkarProgressMap.value = currentMap
        vibrateLight()
    }

    fun toggleFavoriteAdhkar(id: String) {
        viewModelScope.launch { prefsRepo.toggleFavoriteAdhkar(id) }
    }

    fun incrementTasbeeh() {
        val prefs = preferences.value
        val nextCount = prefs.tasbeehCount + 1
        val wrapped = if (prefs.tasbeehTarget > 0 && nextCount > prefs.tasbeehTarget) 1 else nextCount
        vibrateLight()
        viewModelScope.launch {
            prefsRepo.updateTasbeeh(
                count = wrapped,
                totalAllTime = prefs.tasbeehTotalAllTime + 1,
                target = prefs.tasbeehTarget,
                selectedIndex = prefs.selectedTasbeehIndex
            )
        }
    }

    fun resetTasbeeh() {
        val prefs = preferences.value
        viewModelScope.launch {
            prefsRepo.updateTasbeeh(
                count = 0,
                totalAllTime = prefs.tasbeehTotalAllTime,
                target = prefs.tasbeehTarget,
                selectedIndex = prefs.selectedTasbeehIndex
            )
        }
    }

    fun setTasbeehTarget(target: Int) {
        val prefs = preferences.value
        viewModelScope.launch {
            prefsRepo.updateTasbeeh(
                count = 0,
                totalAllTime = prefs.tasbeehTotalAllTime,
                target = target,
                selectedIndex = prefs.selectedTasbeehIndex
            )
        }
    }

    fun setTasbeehPhraseIndex(index: Int) {
        val prefs = preferences.value
        viewModelScope.launch {
            prefsRepo.updateTasbeeh(
                count = 0,
                totalAllTime = prefs.tasbeehTotalAllTime,
                target = prefs.tasbeehTarget,
                selectedIndex = index
            )
        }
    }

    fun getDailyReminder(): IslamicReminder {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val list = IslamicContentProvider.dailyReminders
        return list[dayOfYear % list.size]
    }

    private fun vibrateLight() {
        try {
            val ctx = getApplication<Application>()
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = ctx.getSystemService(VibratorManager::class.java)
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Vibrator::class.java)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(25L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(25L)
            }
        } catch (_: Exception) {
        }
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                val currentDay = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
                val currentTz = TimeZone.getDefault().id
                if ((currentDay != lastScheduleDayOfYear || currentTz != lastTimezoneId) && !isRefreshingDayOrTimezone) {
                    refreshPrayerTimesFromCurrentPrefs()
                } else {
                    val state = _prayerUiState.value
                    if (state is PrayerUiState.Success) {
                        updateCountdown(state.schedule)
                        checkInAppPrayerTrigger(state.schedule)
                    }
                }
                delay(1000L)
            }
        }
    }

    private fun updateCountdown(schedule: PrayerSchedule) {
        val now = System.currentTimeMillis()
        val five = schedule.entries.filter { it.prayer in PrayerName.fiveDailyPrayers }
        if (five.isEmpty()) return

        var nextEntry: PrayerTimeEntry? = five.firstOrNull { it.epochMillisToday > now }
        var previousMillis = five.last().epochMillisToday - 86_400_000L

        if (nextEntry == null) {
            val fajr = five.first()
            nextEntry = fajr.copy(epochMillisToday = fajr.epochMillisToday + 86_400_000L)
            previousMillis = five.last().epochMillisToday
        } else {
            val idx = five.indexOf(nextEntry)
            if (idx > 0) {
                previousMillis = five[idx - 1].epochMillisToday
            }
        }

        val diffMillis = (nextEntry.epochMillisToday - now).coerceAtLeast(0L)
        val totalSpan = (nextEntry.epochMillisToday - previousMillis).coerceAtLeast(1L)
        val elapsed = (now - previousMillis).coerceIn(0L, totalSpan)
        val fraction = elapsed.toFloat() / totalSpan.toFloat()

        val hours = diffMillis / 3_600_000L
        val minutes = (diffMillis % 3_600_000L) / 60_000L
        val seconds = (diffMillis % 60_000L) / 1000L
        val formatted = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)

        _nextPrayer.value = NextPrayerCountdown(
            nextPrayer = nextEntry.prayer,
            nextPrayerTimeFormatted = nextEntry.timeFormatted,
            remainingFormatted = formatted,
            progressFraction = fraction
        )
    }

    private fun checkInAppPrayerTrigger(schedule: PrayerSchedule) {
        val now = System.currentTimeMillis()
        val prefs = preferences.value
        val proMax = _prayerProMaxSettings.value
        if (!prefs.prayerNotificationsEnabled) return
        val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
        val v3Store = V3PersistenceStore(getApplication())

        for (entry in schedule.entries) {
            if (entry.prayer !in PrayerName.fiveDailyPrayers) continue
            val delta = now - entry.epochMillisToday
            if (delta in 0L..90_000L) {
                val triggerKey = "$dayKey-${entry.prayer.key}"
                val adhanLockKey = "$dayKey-${entry.prayer.key}-adhan"
                val notifLockKey = "$dayKey-${entry.prayer.key}-notif"
                val alreadyHandled = lastAutoTriggeredPrayerKey == triggerKey ||
                    prefs.lastTriggeredPrayerKey == triggerKey ||
                    proMaxStore.isTriggerAlreadyConsumed(adhanLockKey)

                if (!alreadyHandled && proMaxStore.tryAcquireTriggerLock(adhanLockKey)) {
                    lastAutoTriggeredPrayerKey = triggerKey
                    viewModelScope.launch {
                        prefsRepo.setLastTriggeredPrayerKey(triggerKey)
                    }

                    if (proMaxStore.tryAcquireTriggerLock(notifLockKey)) {
                        v3Store.appendNotificationAtomic(
                            InAppNotificationItem(
                                id = "fg-$notifLockKey",
                                type = InAppNotificationType.PRAYER,
                                titleAr = "حان موعد صلاة ${entry.prayer.titleAr}",
                                titleEn = "Time for ${entry.prayer.titleEn} Prayer",
                                bodyAr = "${entry.timeFormatted} • ${schedule.locationLabel}",
                                bodyEn = "${entry.timeFormatted} • ${schedule.locationLabel}",
                                timestampMillis = System.currentTimeMillis(),
                                isRead = false,
                                actionRoute = NoorixRoutes.PRAYERS
                            )
                        )
                    }

                    val perPrayer = proMax.forPrayer(entry.prayer)
                    val voiceId = perPrayer.voiceIdOverride ?: prefs.selectedAdhanVoiceId
                    val voice = IslamicContentProvider.adhanVoices.firstOrNull {
                        it.id == voiceId
                    } ?: IslamicContentProvider.adhanVoices.first()
                    val isAr = prefs.language == AppLanguage.ARABIC
                    val fallbackChime = OfflineChimeAudioProvider.ensureShortChimeFile(getApplication())
                    val localFile = when (proMax.soundMode) {
                        AdhanSoundMode.SHORT_ALERT -> fallbackChime
                        AdhanSoundMode.FULL_ADHAN ->
                            repository.getCachedAdhanFile(voice.id).takeIf { it.exists() } ?: fallbackChime
                    }

                    if (proMax.prayerModeGlobalEnabled && perPrayer.prayerModeEnabled) {
                        _fullScreenAdhanState.value = FullScreenAdhanState(
                            isVisible = true,
                            prayerNameEn = entry.prayer.titleEn,
                            prayerNameAr = entry.prayer.titleAr,
                            prayerTimeFormatted = entry.timeFormatted,
                            locationLabel = schedule.locationLabel,
                            voiceNameEn = voice.nameEn,
                            voiceNameAr = voice.nameAr,
                            isTest = false
                        )
                    }

                    val audioEnabled = (prefs.prayerAdhanEnabled[entry.prayer] == true) &&
                        perPrayer.adhanEnabled &&
                        !prefs.isAdhanMuted
                    if (audioEnabled) {
                        ttsPlayer.stop()
                        audioPlayer.playUrl(
                            url = if (proMax.soundMode == AdhanSoundMode.SHORT_ALERT) "" else voice.audioUrl,
                            kind = AudioSourceKind.ADHAN,
                            title = if (isAr) "أذان ${entry.prayer.titleAr}" else "${entry.prayer.titleEn} Adhan",
                            subtitle = if (isAr) voice.nameAr else voice.nameEn,
                            volume = prefs.adhanVolume,
                            isMuted = false,
                            repeat = false,
                            localFile = localFile
                        )
                    }

                    notificationScheduler.schedulePrayerReminders(
                        schedule = schedule,
                        enabled = prefs.prayerNotificationsEnabled,
                        adhanPerPrayer = prefs.prayerAdhanEnabled,
                        language = prefs.language,
                        proMaxSettings = proMax,
                        dstOffsetHours = 0
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        prefetchAyahJob?.cancel()
        prefetchAyahJob = null
        networkMonitor.unregister()
        compassManager.stop()
        audioPlayer.stop()
        ttsPlayer.stop()
        v2.release()
        v4.release()
        quranCoach.release()
        fajrAlarm.release()
    }
}
