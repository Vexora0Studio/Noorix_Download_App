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
import com.example.data.model.AdhanVoice
import com.example.data.model.ApkReleaseUiState
import com.example.data.model.AppLanguage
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
import com.example.data.model.SurahDetail
import com.example.data.model.SurahSummary
import com.example.data.model.UserPreferences
import com.example.data.model.VerseSearchMatch
import com.example.data.network.NetworkMonitor
import com.example.data.repository.IslamicContentProvider
import com.example.data.repository.NoorixRepository
import com.example.data.repository.PreferencesRepository
import com.example.notifications.BackgroundAdhanController
import com.example.notifications.PrayerNotificationScheduler
import com.example.sensors.CompassSensorManager
import com.example.sensors.CompassState
import com.example.updater.AppUpdaterController
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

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
    private val compassManager = CompassSensorManager(application)
    private val networkMonitor = NetworkMonitor(application)
    val audioPlayer = AdhanAndQuranAudioPlayer()
    val ttsPlayer = GeminiTtsPlayer()
    val v2 = NoorixV2FeatureController(
        application = application,
        scope = viewModelScope,
        repository = repository,
        notificationScheduler = notificationScheduler
    )
    val updater = AppUpdaterController(
        context = application,
        scope = viewModelScope,
        okHttpClient = repository.httpClient
    )

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
    val downloadTaskState: StateFlow<DownloadTaskState> = repository.downloadManager.taskState
    val storageSummary: StateFlow<OfflineStorageSummary> = repository.downloadManager.storageSummary

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserPreferences()
    )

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

    private val _fullScreenAdhanState = MutableStateFlow(FullScreenAdhanState())
    val fullScreenAdhanState: StateFlow<FullScreenAdhanState> = _fullScreenAdhanState.asStateFlow()

    private val _downloadFeedbackMessage = MutableStateFlow<String?>(null)
    val downloadFeedbackMessage: StateFlow<String?> = _downloadFeedbackMessage.asStateFlow()

    private val _apkReleaseState = MutableStateFlow<ApkReleaseUiState>(ApkReleaseUiState.Loading)
    val apkReleaseState: StateFlow<ApkReleaseUiState> = _apkReleaseState.asStateFlow()

    private var lastAutoTriggeredPrayerKey: String? = null
    private var lastScheduleDayOfYear: Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    private var lastTimezoneId: String = TimeZone.getDefault().id
    private var isRefreshingDayOrTimezone: Boolean = false
    private var activeDownloadJob: Job? = null
    private var lastDownloadAction: (() -> Unit)? = null
    private var wasOfflinePreviously: Boolean = !networkMonitor.isOnline.value

    init {
        updater.onSecurityAlert = { category, summaryAr, summaryEn, severity ->
            v2.recordSecurityAlert(category, summaryAr, summaryEn, severity)
        }
        viewModelScope.launch {
            val initialPrefs = prefsRepo.preferencesFlow.first()
            lastAutoTriggeredPrayerKey = initialPrefs.lastTriggeredPrayerKey.takeIf { it.isNotBlank() }
            compassManager.updateLocation(initialPrefs.latitude, initialPrefs.longitude)
            repository.downloadManager.refreshStorageSummary(initialPrefs.selectedReciterId)
            refreshAdhanPreloadStatus(initialPrefs.selectedAdhanVoiceId, autoPreloadIfUnlocked = initialPrefs.isAdhanUnlocked)
            refreshPrayerTimes(
                lat = initialPrefs.latitude,
                lng = initialPrefs.longitude,
                label = initialPrefs.customLocationLabel,
                methodId = initialPrefs.calculationMethodId,
                asrSchoolId = initialPrefs.asrSchoolId
            )
            loadAllSurahs()
            v2.ensureDailyNotifications()
            notificationScheduler.scheduleWorshipEncouragementReminders(
                enabled = v2.encouragingRemindersEnabled.value,
                language = initialPrefs.language
            )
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
                    language = language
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
        }
    }

    fun toggleDarkTheme() {
        viewModelScope.launch {
            prefsRepo.setDarkTheme(!preferences.value.darkTheme)
        }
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
                        language = preferences.value.language
                    )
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
                asrSchoolId = prefs.asrSchoolId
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
                        language = prefs.language
                    )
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

    fun setAdhanVoice(voiceId: String) {
        viewModelScope.launch {
            prefsRepo.setAdhanVoice(voiceId)
            refreshAdhanPreloadStatus(voiceId, autoPreloadIfUnlocked = preferences.value.isAdhanUnlocked)
        }
    }

    fun setAdhanVolume(volume: Float) {
        viewModelScope.launch {
            prefsRepo.setAdhanVolume(volume)
            audioPlayer.updateVolume(volume, preferences.value.isAdhanMuted)
        }
    }

    fun setAdhanMuted(muted: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAdhanMuted(muted)
            audioPlayer.updateVolume(preferences.value.adhanVolume, muted)
        }
    }

    fun setPrayerAdhanEnabled(prayer: PrayerName, enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setPrayerAdhanEnabled(prayer, enabled)
            val state = _prayerUiState.value
            if (state is PrayerUiState.Success) {
                notificationScheduler.schedulePrayerReminders(
                    schedule = state.schedule,
                    enabled = preferences.value.prayerNotificationsEnabled,
                    adhanPerPrayer = preferences.value.prayerAdhanEnabled + (prayer to enabled),
                    language = preferences.value.language
                )
            }
        }
    }

    fun setPrayerNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setPrayerNotificationsEnabled(enabled)
            val state = _prayerUiState.value
            if (state is PrayerUiState.Success) {
                notificationScheduler.schedulePrayerReminders(
                    schedule = state.schedule,
                    enabled = enabled,
                    adhanPerPrayer = preferences.value.prayerAdhanEnabled,
                    language = preferences.value.language
                )
            }
        }
    }

    fun setAdhkarRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAdhkarRemindersEnabled(enabled)
            notificationScheduler.scheduleAdhkarReminders(enabled, preferences.value.language)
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

    fun playTestAdhan() {
        val prefs = preferences.value
        val voice = IslamicContentProvider.adhanVoices.firstOrNull {
            it.id == prefs.selectedAdhanVoiceId
        } ?: IslamicContentProvider.adhanVoices.first()
        ttsPlayer.stop()
        val isAr = prefs.language == AppLanguage.ARABIC
        val localFile = repository.getCachedAdhanFile(voice.id).takeIf { it.exists() }
        val nextPrayerEntry = (_prayerUiState.value as? PrayerUiState.Success)
            ?.schedule?.entries?.firstOrNull { it.prayer == _nextPrayer.value?.nextPrayer }
        val nowTimeFormatted = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(Calendar.getInstance().time)

        _fullScreenAdhanState.value = FullScreenAdhanState(
            isVisible = true,
            prayerNameEn = nextPrayerEntry?.prayer?.titleEn ?: "Adhan Preview",
            prayerNameAr = nextPrayerEntry?.prayer?.titleAr ?: "معاينة الأذان",
            prayerTimeFormatted = nextPrayerEntry?.timeFormatted ?: nowTimeFormatted,
            locationLabel = prefs.customLocationLabel,
            voiceNameEn = voice.nameEn,
            voiceNameAr = voice.nameAr,
            isTest = true
        )

        audioPlayer.playUrl(
            url = voice.audioUrl,
            kind = AudioSourceKind.ADHAN,
            title = if (isAr) voice.nameAr else voice.nameEn,
            subtitle = if (isAr) "تجربة صوت الأذان" else "Adhan Audio Preview",
            volume = prefs.adhanVolume,
            isMuted = prefs.isAdhanMuted,
            repeat = false,
            localFile = localFile
        )
    }

    fun handleNotificationLaunch(prayerKey: String, prayerTime: String) {
        val prefs = preferences.value
        val matchedPrayer = PrayerName.fiveDailyPrayers.firstOrNull { it.key == prayerKey }
        val voice = IslamicContentProvider.adhanVoices.firstOrNull {
            it.id == prefs.selectedAdhanVoiceId
        } ?: IslamicContentProvider.adhanVoices.first()
        val isAr = prefs.language == AppLanguage.ARABIC
        val localFile = repository.getCachedAdhanFile(voice.id).takeIf { it.exists() }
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

        val shouldPlay = (matchedPrayer == null || prefs.prayerAdhanEnabled[matchedPrayer] == true) && !prefs.isAdhanMuted
        if (shouldPlay) {
            ttsPlayer.stop()
            audioPlayer.playUrl(
                url = voice.audioUrl,
                kind = AudioSourceKind.ADHAN,
                title = if (isAr) "أذان ${matchedPrayer?.titleAr ?: "الصلاة"}" else "${matchedPrayer?.titleEn ?: "Prayer"} Adhan",
                subtitle = if (isAr) voice.nameAr else voice.nameEn,
                volume = prefs.adhanVolume,
                isMuted = false,
                repeat = false,
                localFile = localFile
            )
        }
    }

    fun stopAdhanPlayback() {
        BackgroundAdhanController.stop()
        if (audioPlayer.state.value.kind == AudioSourceKind.ADHAN) {
            audioPlayer.stop()
        }
    }

    fun dismissAdhanScreen() {
        BackgroundAdhanController.stop()
        if (audioPlayer.state.value.kind == AudioSourceKind.ADHAN) {
            audioPlayer.stop()
        }
        _fullScreenAdhanState.value = _fullScreenAdhanState.value.copy(isVisible = false)
    }

    fun onAppResumed() {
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
    }

    // ---------------- Quran Section ----------------

    fun loadAllSurahs() {
        viewModelScope.launch {
            _surahListState.value = SurahListUiState.Loading
            repository.fetchAllSurahs(isOnline = isOnline.value).fold(
                onSuccess = { surahs ->
                    _surahListState.value = SurahListUiState.Success(surahs)
                    v2.updateSurahAyahCounts(surahs)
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
        _surahDetailState.value = SurahDetailUiState.Idle
    }

    fun playAyah(detail: SurahDetail, ayahIndex: Int) {
        val ayah = detail.ayahs.getOrNull(ayahIndex) ?: return
        _activeAyahIndex.value = ayahIndex
        ttsPlayer.stop()
        viewModelScope.launch {
            prefsRepo.setLastReadingPosition(detail.summary.number, ayah.numberInSurah)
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

        val localFile = ayah.localAudioPath?.let(::File)
        audioPlayer.playUrl(
            url = ayah.audioUrl,
            kind = AudioSourceKind.QURAN,
            title = title,
            subtitle = reciterName,
            volume = prefs.adhanVolume,
            isMuted = false,
            repeat = audioPlayer.state.value.isRepeatEnabled,
            localFile = localFile,
            onCompleted = {
                if (!audioPlayer.state.value.isRepeatEnabled) {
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
        )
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
        val todayKey = schedule.gregorianDate
        for (entry in schedule.entries) {
            if (entry.prayer !in PrayerName.fiveDailyPrayers) continue
            val delta = now - entry.epochMillisToday
            // 90-second catch-up window handles short screen-off / sleep pauses without missing a prayer
            if (delta in 0L..90_000L) {
                val triggerKey = "$todayKey-${entry.prayer.key}"
                if (lastAutoTriggeredPrayerKey != triggerKey && prefs.lastTriggeredPrayerKey != triggerKey) {
                    lastAutoTriggeredPrayerKey = triggerKey
                    viewModelScope.launch {
                        prefsRepo.setLastTriggeredPrayerKey(triggerKey)
                    }
                    val voice = IslamicContentProvider.adhanVoices.firstOrNull {
                        it.id == prefs.selectedAdhanVoiceId
                    } ?: IslamicContentProvider.adhanVoices.first()
                    val isAr = prefs.language == AppLanguage.ARABIC
                    val localFile = repository.getCachedAdhanFile(voice.id).takeIf { it.exists() }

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

                    if (prefs.prayerAdhanEnabled[entry.prayer] == true && !prefs.isAdhanMuted) {
                        ttsPlayer.stop()
                        audioPlayer.playUrl(
                            url = voice.audioUrl,
                            kind = AudioSourceKind.ADHAN,
                            title = if (isAr) "أذان ${entry.prayer.titleAr}" else "${entry.prayer.titleEn} Adhan",
                            subtitle = if (isAr) voice.nameAr else voice.nameEn,
                            volume = prefs.adhanVolume,
                            isMuted = false,
                            repeat = false,
                            localFile = localFile
                        )
                    }

                    // Recalculate and reschedule next prayer reminders after this prayer fires
                    notificationScheduler.schedulePrayerReminders(
                        schedule = schedule,
                        enabled = prefs.prayerNotificationsEnabled,
                        adhanPerPrayer = prefs.prayerAdhanEnabled,
                        language = prefs.language
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        networkMonitor.unregister()
        compassManager.stop()
        audioPlayer.stop()
        ttsPlayer.stop()
        v2.release()
    }
}
