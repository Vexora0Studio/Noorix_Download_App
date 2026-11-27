package com.example

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.data.model.AppLanguage
import com.example.notifications.PrayerNotificationReceiver
import com.example.ui.components.ActiveAudioAndTtsBanner
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.NoorixTopHeader
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.ApkDownloadScreen
import com.example.ui.screens.DailyTasksScreen
import com.example.ui.screens.DownloadCenterScreen
import com.example.ui.screens.FullScreenAdhanOverlay
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.NoorixAiScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranGamesScreen
import com.example.ui.screens.QuranMemorizationScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SecurityPrivacyScreen
import com.example.ui.screens.WhatsNewV2Screen
import com.example.ui.theme.NoorixTheme
import com.example.ui.viewmodel.NoorixViewModel

private enum class NoorixNavTab(
    val route: String,
    val titleEn: String,
    val titleAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", "الرئيسية", Icons.Filled.Home, Icons.Outlined.Home),
    PRAYERS("prayers", "Prayers", "الصلاة", Icons.Filled.AccessTimeFilled, Icons.Outlined.AccessTime),
    QURAN("quran", "Quran", "القرآن", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    QIBLA("qibla", "Qibla", "القبلة", Icons.Filled.Explore, Icons.Outlined.Explore),
    ADHKAR("adhkar", "Adhkar", "الأذكار", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder)
}

private const val ROUTE_LEARN = "learn"
private const val ROUTE_DOWNLOADS = "downloads"
private const val ROUTE_APK_DOWNLOAD = "apk_download"
private const val ROUTE_NOORIX_AI = "noorix_ai"
private const val ROUTE_DAILY_TASKS = "daily_tasks"
private const val ROUTE_MEMORIZATION = "memorization"
private const val ROUTE_QURAN_GAMES = "quran_games"
private const val ROUTE_SECURITY = "security_privacy"
private const val ROUTE_WHATS_NEW = "whats_new_v2"

private data class NotificationAdhanLaunch(
    val seq: Int = 0,
    val shouldOpen: Boolean = false,
    val prayerKey: String = "",
    val prayerTime: String = ""
)

class MainActivity : ComponentActivity() {
    private var notificationLaunchState = mutableStateOf(NotificationAdhanLaunch())
    private var launchSeq = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mandatory Step 1: Initialize Firebase App Check with launch intent before any UI or ViewModels.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        consumeAdhanIntent(intent)

        setContent {
            val viewModel: NoorixViewModel = viewModel()
            val pendingLaunch by notificationLaunchState
            NoorixRoot(
                viewModel = viewModel,
                notificationLaunch = pendingLaunch
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeAdhanIntent(intent)
    }

    private fun consumeAdhanIntent(intent: Intent?) {
        val playAdhan = intent?.getBooleanExtra(PrayerNotificationReceiver.EXTRA_PLAY_ADHAN, false) == true
        val prayerKey = intent?.getStringExtra(PrayerNotificationReceiver.EXTRA_PRAYER_KEY).orEmpty()
        val prayerTime = intent?.getStringExtra(PrayerNotificationReceiver.EXTRA_PRAYER_TIME).orEmpty()
        if (playAdhan || prayerKey.isNotBlank()) {
            launchSeq += 1
            notificationLaunchState.value = NotificationAdhanLaunch(
                seq = launchSeq,
                shouldOpen = true,
                prayerKey = prayerKey,
                prayerTime = prayerTime
            )
        }
    }
}

@Composable
private fun NoorixRoot(
    viewModel: NoorixViewModel,
    notificationLaunch: NotificationAdhanLaunch
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val downloadTaskState by viewModel.downloadTaskState.collectAsStateWithLifecycle()
    val storageSummary by viewModel.storageSummary.collectAsStateWithLifecycle()
    val downloadFeedbackMessage by viewModel.downloadFeedbackMessage.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val prayerUiState by viewModel.prayerUiState.collectAsStateWithLifecycle()
    val nextPrayer by viewModel.nextPrayer.collectAsStateWithLifecycle()
    val compassState by viewModel.compassState.collectAsStateWithLifecycle()
    val surahListState by viewModel.surahListState.collectAsStateWithLifecycle()
    val surahDetailState by viewModel.surahDetailState.collectAsStateWithLifecycle()
    val activeAyahIndex by viewModel.activeAyahIndex.collectAsStateWithLifecycle()
    val verseSearchResults by viewModel.verseSearchResults.collectAsStateWithLifecycle()
    val isSearchingVerses by viewModel.isSearchingVerses.collectAsStateWithLifecycle()
    val locationStatusMessage by viewModel.locationStatusMessage.collectAsStateWithLifecycle()
    val adhkarProgressMap by viewModel.adhkarProgressMap.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val ttsState by viewModel.ttsState.collectAsStateWithLifecycle()
    val adhanPreloadState by viewModel.adhanPreloadState.collectAsStateWithLifecycle()
    val fullScreenAdhanState by viewModel.fullScreenAdhanState.collectAsStateWithLifecycle()
    val apkReleaseState by viewModel.apkReleaseState.collectAsStateWithLifecycle()

    // NOORIX v2.0 StateFlows
    val aiMessages by viewModel.v2.aiMessages.collectAsStateWithLifecycle()
    val aiStreamingText by viewModel.v2.aiStreamingText.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.v2.isAiLoading.collectAsStateWithLifecycle()
    val aiError by viewModel.v2.aiError.collectAsStateWithLifecycle()
    val remainingAiQuota by viewModel.v2.remainingAiQuota.collectAsStateWithLifecycle()
    val dailyTasksSnapshot by viewModel.v2.dailyTasks.collectAsStateWithLifecycle()
    val dailyTaskError by viewModel.v2.dailyTaskError.collectAsStateWithLifecycle()
    val memoUi by viewModel.v2.memoUi.collectAsStateWithLifecycle()
    val memoProgress by viewModel.v2.memoProgress.collectAsStateWithLifecycle()
    val recordingState by viewModel.v2.recordingState.collectAsStateWithLifecycle()
    val gamesProgress by viewModel.v2.gamesProgress.collectAsStateWithLifecycle()
    val activeGameRound by viewModel.v2.activeGameRound.collectAsStateWithLifecycle()
    val privacySettings by viewModel.v2.privacySettings.collectAsStateWithLifecycle()
    val privateRecordingsCount by viewModel.v2.privateRecordingsCount.collectAsStateWithLifecycle()

    val isArabic = preferences.language == AppLanguage.ARABIC
    var canScheduleExactAlarms by remember {
        mutableStateOf(viewModel.canScheduleExactAlarms())
    }
    var isLocationGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        isLocationGranted = granted
        if (granted) {
            viewModel.detectDeviceLocation()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setPrayerNotificationsEnabled(granted)
    }

    var lastHandledLaunchSeq by remember { mutableIntStateOf(0) }
    LaunchedEffect(notificationLaunch.seq) {
        if (notificationLaunch.shouldOpen && notificationLaunch.seq > lastHandledLaunchSeq) {
            lastHandledLaunchSeq = notificationLaunch.seq
            viewModel.handleNotificationLaunch(
                prayerKey = notificationLaunch.prayerKey,
                prayerTime = notificationLaunch.prayerTime
            )
        }
    }

    // Re-evaluate prayer schedule & catch up on resume after device sleep
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isLocationGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                canScheduleExactAlarms = viewModel.canScheduleExactAlarms()
                viewModel.onAppResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Listen for system timezone, time, and date changes to keep prayer schedule accurate
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                viewModel.onSystemTimeOrTimezoneChanged()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {
            }
        }
    }

    val requestLocation: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        isLocationGranted = granted
        if (granted) {
            viewModel.detectDeviceLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    val requestNotificationToggle: (Boolean) -> Unit = { enabled ->
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                viewModel.setPrayerNotificationsEnabled(true)
            } else {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            viewModel.setPrayerNotificationsEnabled(enabled)
        }
    }

    NoorixTheme(darkTheme = preferences.darkTheme, isArabic = isArabic) {
        CompositionLocalProvider(
            LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route ?: NoorixNavTab.HOME.route

            val bgBrush = Brush.verticalGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.background,
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                    MaterialTheme.colorScheme.background
                )
            )

            val navigateToTab: (String) -> Unit = { route ->
                navController.navigate(route) {
                    popUpTo(NoorixNavTab.HOME.route) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgBrush)
            ) {
                val useNavRail = maxWidth >= 600.dp

                Box(modifier = Modifier.fillMaxSize()) {
                    IslamicGeometricBackground(modifier = Modifier.fillMaxSize())

                    Scaffold(
                        containerColor = androidx.compose.ui.graphics.Color.Transparent,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        bottomBar = {
                            if (!useNavRail) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                    tonalElevation = 6.dp
                                ) {
                                    NoorixNavTab.entries.forEach { tab ->
                                        val selected = currentRoute == tab.route ||
                                            (tab == NoorixNavTab.ADHKAR && currentRoute == ROUTE_LEARN)
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateToTab(tab.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = if (isArabic) tab.titleAr else tab.titleEn
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = if (isArabic) tab.titleAr else tab.titleEn,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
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
                            if (useNavRail) {
                                NavigationRail(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .statusBarsPadding()
                                ) {
                                    NoorixNavTab.entries.forEach { tab ->
                                        val selected = currentRoute == tab.route ||
                                            (tab == NoorixNavTab.ADHKAR && currentRoute == ROUTE_LEARN)
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { navigateToTab(tab.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = if (isArabic) tab.titleAr else tab.titleEn
                                                )
                                            },
                                            label = {
                                                Text(if (isArabic) tab.titleAr else tab.titleEn)
                                            }
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .statusBarsPadding(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Column(
                                    modifier = Modifier
                                        .widthIn(max = 640.dp)
                                        .fillMaxSize()
                                ) {
                                    NoorixTopHeader(
                                        language = preferences.language,
                                        darkTheme = preferences.darkTheme,
                                        isOnline = isOnline,
                                        onToggleLanguage = {
                                            val next = if (isArabic) AppLanguage.ENGLISH else AppLanguage.ARABIC
                                            viewModel.setLanguage(next)
                                        },
                                        onToggleTheme = { viewModel.toggleDarkTheme() },
                                        onOpenDownloadCenter = { navigateToTab(ROUTE_DOWNLOADS) }
                                    )

                                    ActiveAudioAndTtsBanner(
                                        audioState = audioState,
                                        ttsState = ttsState,
                                        isArabic = isArabic,
                                        onToggleAudioPlayPause = { viewModel.audioPlayer.togglePlayPause() },
                                        onStopAudio = { viewModel.audioPlayer.stop() },
                                        onStopTts = { viewModel.stopGeminiTts() },
                                        onDismissError = {
                                            viewModel.audioPlayer.clearError()
                                            viewModel.ttsPlayer.clearError()
                                        }
                                    )

                                    NavHost(
                                        navController = navController,
                                        startDestination = NoorixNavTab.HOME.route,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                    ) {
                                        composable(NoorixNavTab.HOME.route) {
                                            HomeScreen(
                                                preferences = preferences,
                                                isOnline = isOnline,
                                                storageSummary = storageSummary,
                                                prayerUiState = prayerUiState,
                                                nextPrayer = nextPrayer,
                                                dailyReminder = viewModel.getDailyReminder(),
                                                onNavigateToPrayers = { navigateToTab(NoorixNavTab.PRAYERS.route) },
                                                onNavigateToQuran = { surahNum ->
                                                    navigateToTab(NoorixNavTab.QURAN.route)
                                                    if (surahNum != null) {
                                                        viewModel.openSurah(surahNum)
                                                    }
                                                },
                                                onNavigateToQibla = { navigateToTab(NoorixNavTab.QIBLA.route) },
                                                onNavigateToLearn = { navigateToTab(ROUTE_LEARN) },
                                                onNavigateToAdhkar = { navigateToTab(NoorixNavTab.ADHKAR.route) },
                                                onNavigateToDownloads = { navigateToTab(ROUTE_DOWNLOADS) },
                                                onNavigateToApkDownload = { navigateToTab(ROUTE_APK_DOWNLOAD) },
                                                onNavigateToAi = { navigateToTab(ROUTE_NOORIX_AI) },
                                                onNavigateToDailyTasks = { navigateToTab(ROUTE_DAILY_TASKS) },
                                                onNavigateToMemorization = { navigateToTab(ROUTE_MEMORIZATION) },
                                                onNavigateToGames = { navigateToTab(ROUTE_QURAN_GAMES) },
                                                onNavigateToSecurity = { navigateToTab(ROUTE_SECURITY) },
                                                onNavigateToWhatsNew = { navigateToTab(ROUTE_WHATS_NEW) },
                                                dailyTasksTodayPercent = dailyTasksSnapshot.todayCompletionPercent(),
                                                onRetryPrayers = { viewModel.refreshPrayerTimesFromCurrentPrefs() },
                                                onSpeakText = { label, text, lang ->
                                                    viewModel.speakWithGeminiTts(label, text, lang)
                                                }
                                            )
                                        }

                                        composable(NoorixNavTab.PRAYERS.route) {
                                            PrayerScreen(
                                                preferences = preferences,
                                                storageSummary = storageSummary,
                                                canScheduleExactAlarms = canScheduleExactAlarms,
                                                prayerUiState = prayerUiState,
                                                nextPrayer = nextPrayer,
                                                adhanPreloadState = adhanPreloadState,
                                                locationStatusMessage = locationStatusMessage,
                                                onRequestGpsLocation = requestLocation,
                                                onSelectCityPreset = { viewModel.selectPresetCity(it) },
                                                onSearchCity = { city, country ->
                                                    viewModel.searchManualCity(city, country)
                                                },
                                                onSelectMethod = { viewModel.setCalculationMethod(it) },
                                                onSelectAsrSchool = { viewModel.setAsrSchool(it) },
                                                onSelectAdhanVoice = { viewModel.setAdhanVoice(it) },
                                                onSetAdhanVolume = { viewModel.setAdhanVolume(it) },
                                                onSetAdhanMuted = { viewModel.setAdhanMuted(it) },
                                                onTogglePrayerAdhan = { prayer, enabled ->
                                                    viewModel.setPrayerAdhanEnabled(prayer, enabled)
                                                },
                                                onToggleNotifications = requestNotificationToggle,
                                                onRequestExactAlarmPermission = {
                                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                                        try {
                                                            val intent = Intent(
                                                                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                                                Uri.parse("package:${context.packageName}")
                                                            )
                                                            context.startActivity(intent)
                                                        } catch (_: Exception) {
                                                        }
                                                    }
                                                },
                                                onUnlockAndPreloadAdhan = { viewModel.unlockAndPreloadAdhan() },
                                                onTestAdhan = { viewModel.playTestAdhan() },
                                                onOpenDownloadCenter = { navigateToTab(ROUTE_DOWNLOADS) },
                                                onRetry = { viewModel.refreshPrayerTimesFromCurrentPrefs() }
                                            )
                                        }

                                        composable(NoorixNavTab.QURAN.route) {
                                            QuranScreen(
                                                preferences = preferences,
                                                isOnline = isOnline,
                                                storageSummary = storageSummary,
                                                surahListState = surahListState,
                                                surahDetailState = surahDetailState,
                                                activeAyahIndex = activeAyahIndex,
                                                audioState = audioState,
                                                verseSearchResults = verseSearchResults,
                                                isSearchingVerses = isSearchingVerses,
                                                onRetrySurahList = { viewModel.loadAllSurahs() },
                                                onOpenSurah = { viewModel.openSurah(it) },
                                                onCloseReader = { viewModel.closeSurahReader() },
                                                onPlayAyah = { detail, idx -> viewModel.playAyah(detail, idx) },
                                                onTogglePlayPause = { viewModel.audioPlayer.togglePlayPause() },
                                                onToggleRepeat = { viewModel.audioPlayer.setRepeat(it) },
                                                onNextSurah = { viewModel.openAndAutoPlaySurah(it) },
                                                onSelectReciter = { viewModel.setReciter(it) },
                                                onChangeFontSize = { viewModel.setQuranFontSize(it) },
                                                onToggleBookmark = { surah, ayah ->
                                                    viewModel.toggleBookmark(surah, ayah)
                                                },
                                                onSearchVerses = { viewModel.searchVerses(it) },
                                                onSpeakText = { label, text, lang ->
                                                    viewModel.speakWithGeminiTts(label, text, lang)
                                                },
                                                onOpenDownloadCenter = { navigateToTab(ROUTE_DOWNLOADS) },
                                                onDownloadSurahAudio = { viewModel.downloadSurahAudio(it) },
                                                onDownloadSurahText = { viewModel.downloadSingleSurahText(it) }
                                            )
                                        }

                                        composable(NoorixNavTab.QIBLA.route) {
                                            QiblaScreen(
                                                preferences = preferences,
                                                isOnline = isOnline,
                                                compassState = compassState,
                                                isLocationPermissionGranted = isLocationGranted,
                                                locationStatusMessage = locationStatusMessage,
                                                onStartCompass = { viewModel.startCompass() },
                                                onStopCompass = { viewModel.stopCompass() },
                                                onRequestLocation = requestLocation
                                            )
                                        }

                                        composable(NoorixNavTab.ADHKAR.route) {
                                            AdhkarScreen(
                                                preferences = preferences,
                                                adhkarProgressMap = adhkarProgressMap,
                                                onIncrementDhikr = { viewModel.incrementDhikrProgress(it) },
                                                onToggleFavorite = { viewModel.toggleFavoriteAdhkar(it) },
                                                onToggleAdhkarReminders = { enabled ->
                                                    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                        val granted = ContextCompat.checkSelfPermission(
                                                            context,
                                                            Manifest.permission.POST_NOTIFICATIONS
                                                        ) == PackageManager.PERMISSION_GRANTED
                                                        if (!granted) {
                                                            notificationPermissionLauncher.launch(
                                                                Manifest.permission.POST_NOTIFICATIONS
                                                            )
                                                        }
                                                    }
                                                    viewModel.setAdhkarRemindersEnabled(enabled)
                                                },
                                                onIncrementTasbeeh = { viewModel.incrementTasbeeh() },
                                                onResetTasbeeh = { viewModel.resetTasbeeh() },
                                                onSetTasbeehTarget = { viewModel.setTasbeehTarget(it) },
                                                onSetTasbeehPhraseIndex = { viewModel.setTasbeehPhraseIndex(it) },
                                                onSpeakText = { label, text, lang ->
                                                    viewModel.speakWithGeminiTts(label, text, lang)
                                                },
                                                onSwitchToLearn = { navigateToTab(ROUTE_LEARN) }
                                            )
                                        }

                                        composable(ROUTE_LEARN) {
                                            LearnScreen(
                                                preferences = preferences,
                                                onSpeakText = { label, text, lang ->
                                                    viewModel.speakWithGeminiTts(label, text, lang)
                                                },
                                                onSwitchToAdhkar = { navigateToTab(NoorixNavTab.ADHKAR.route) }
                                            )
                                        }

                                        composable(ROUTE_DOWNLOADS) {
                                            DownloadCenterScreen(
                                                preferences = preferences,
                                                isOnline = isOnline,
                                                downloadTaskState = downloadTaskState,
                                                storageSummary = storageSummary,
                                                surahListState = surahListState,
                                                feedbackMessage = downloadFeedbackMessage,
                                                onBack = { navController.popBackStack() },
                                                onDismissFeedback = { viewModel.clearDownloadFeedback() },
                                                onCheckUpdates = { viewModel.checkForUpdatesWhenOnline() },
                                                onDownloadEverything = { includeAudio ->
                                                    viewModel.downloadEverythingForOffline(includeAudio)
                                                },
                                                onDownloadAllQuranText = { viewModel.downloadAllQuranText() },
                                                onDownloadSurahAudio = { viewModel.downloadSurahAudio(it) },
                                                onDeleteSurahAudio = { viewModel.deleteSurahAudio(it) },
                                                onDeleteAllQuranAudio = { viewModel.deleteAllQuranAudio() },
                                                onDeleteAllQuranText = { viewModel.deleteAllQuranText() },
                                                onDownloadAdhanVoice = { viewModel.downloadAdhanVoice(it) },
                                                onSelectAdhanVoice = { viewModel.setAdhanVoice(it) },
                                                onTestAdhan = { viewModel.playTestAdhan() },
                                                onDeleteAdhanVoice = { viewModel.deleteAdhanVoice(it) },
                                                onSelectReciter = { viewModel.setReciter(it) },
                                                onPauseDownload = { viewModel.pauseDownload() },
                                                onResumeDownload = { viewModel.resumeDownload() },
                                                onCancelDownload = { viewModel.cancelDownload() },
                                                onRetryDownload = { viewModel.retryLastDownload() },
                                                onOpenApkDownloadPage = { navigateToTab(ROUTE_APK_DOWNLOAD) }
                                            )
                                        }

                                        composable(ROUTE_APK_DOWNLOAD) {
                                            LaunchedEffect(preferences.githubReleaseRepo) {
                                                viewModel.refreshApkReleases()
                                            }
                                            ApkDownloadScreen(
                                                preferences = preferences,
                                                isOnline = isOnline,
                                                apkReleaseState = apkReleaseState,
                                                nextPrayer = nextPrayer,
                                                onBack = { navController.popBackStack() },
                                                onRefreshReleases = { viewModel.refreshApkReleases() },
                                                onUpdateGithubRepo = { viewModel.updateGithubReleaseRepo(it) },
                                                onNavigateToHome = { navigateToTab(NoorixNavTab.HOME.route) },
                                                onNavigateToPrayers = { navigateToTab(NoorixNavTab.PRAYERS.route) },
                                                onTestAdhanPreview = { viewModel.playTestAdhan() },
                                                onNavigateToQibla = { navigateToTab(NoorixNavTab.QIBLA.route) },
                                                onNavigateToQuran = { navigateToTab(NoorixNavTab.QURAN.route) },
                                                onNavigateToAdhkar = { navigateToTab(NoorixNavTab.ADHKAR.route) }
                                            )
                                        }

                                        composable(ROUTE_NOORIX_AI) {
                                            NoorixAiScreen(
                                                preferences = preferences,
                                                isOnline = isOnline,
                                                messages = aiMessages,
                                                streamingText = aiStreamingText,
                                                isLoading = isAiLoading,
                                                errorMessage = aiError,
                                                remainingQuota = remainingAiQuota,
                                                onSendMessage = { prompt ->
                                                    viewModel.v2.sendAiMessage(prompt, isOnline, isArabic)
                                                },
                                                onClearChat = { viewModel.v2.clearAiChat() },
                                                onDismissError = { viewModel.v2.dismissAiError() },
                                                onSpeakText = { label, text, lang ->
                                                    viewModel.speakWithGeminiTts(label, text, lang)
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(ROUTE_DAILY_TASKS) {
                                            DailyTasksScreen(
                                                preferences = preferences,
                                                snapshot = dailyTasksSnapshot,
                                                errorMessage = dailyTaskError,
                                                onToggleTask = { viewModel.v2.toggleDailyTask(it) },
                                                onAddCustomTask = { title, sub ->
                                                    viewModel.v2.addCustomDailyTask(title, sub, isArabic)
                                                },
                                                onDeleteCustomTask = { viewModel.v2.deleteCustomDailyTask(it) },
                                                onSetGoal = { viewModel.v2.setDailyTaskGoal(it) },
                                                onToggleReminder = { enabled ->
                                                    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                        val granted = ContextCompat.checkSelfPermission(
                                                            context,
                                                            Manifest.permission.POST_NOTIFICATIONS
                                                        ) == PackageManager.PERMISSION_GRANTED
                                                        if (!granted) {
                                                            notificationPermissionLauncher.launch(
                                                                Manifest.permission.POST_NOTIFICATIONS
                                                            )
                                                        }
                                                    }
                                                    viewModel.v2.setDailyTasksReminder(enabled, preferences.language)
                                                },
                                                onClearError = { viewModel.v2.clearDailyTaskError() },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(ROUTE_MEMORIZATION) {
                                            QuranMemorizationScreen(
                                                preferences = preferences,
                                                memoUi = memoUi,
                                                memoProgress = memoProgress,
                                                recordingState = recordingState,
                                                onSelectSurah = { viewModel.v2.selectMemoSurah(it, isOnline, isArabic) },
                                                onSetAyahRange = { s, e -> viewModel.v2.setMemoAyahRange(s, e) },
                                                onSetDifficulty = { viewModel.v2.setMemoDifficulty(it) },
                                                onHideRandom = { viewModel.v2.regenerateHiddenWords() },
                                                onToggleManualHide = { viewModel.v2.toggleManualWordHidden(it) },
                                                onRevealSingle = { viewModel.v2.revealSingleWord(it) },
                                                onRevealAll = { viewModel.v2.revealAllWords() },
                                                onCompleteExercise = { viewModel.v2.completeMemorizationExercise(isArabic) },
                                                onStartRecording = { viewModel.v2.startPrivateRecording(isArabic) },
                                                onStopRecording = { viewModel.v2.stopPrivateRecording() },
                                                onTogglePlayback = { viewModel.v2.togglePrivatePlayback(isArabic) },
                                                onDeleteRecording = { viewModel.v2.deleteCurrentPrivateRecording() },
                                                onSubmitTranscript = { viewModel.v2.submitRecitationTranscript(it, isArabic) },
                                                onSubmitSelfAssessment = { viewModel.v2.submitManualSelfAssessment(it, isArabic) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(ROUTE_QURAN_GAMES) {
                                            QuranGamesScreen(
                                                preferences = preferences,
                                                progress = gamesProgress,
                                                activeRound = activeGameRound,
                                                onStartGame = { game, diff, isDaily ->
                                                    viewModel.v2.startGame(game, diff, isDaily)
                                                },
                                                onSelectOption = { viewModel.v2.answerOptionInGame(it) },
                                                onTapArrangeWord = { viewModel.v2.tapArrangeWord(it) },
                                                onUndoArrangeWord = { viewModel.v2.undoArrangeWord() },
                                                onNextQuestion = { viewModel.v2.nextGameQuestion() },
                                                onCloseRound = { viewModel.v2.closeActiveGame() },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(ROUTE_SECURITY) {
                                            SecurityPrivacyScreen(
                                                preferences = preferences,
                                                privacySettings = privacySettings,
                                                privateRecordingsCount = privateRecordingsCount,
                                                aiHistoryCount = aiMessages.size,
                                                onToggleSaveAiHistory = { viewModel.v2.setSaveAiChatHistory(it) },
                                                onToggleLocalRecording = { viewModel.v2.setAllowVoiceRecordingLocally(it) },
                                                onClearAiChat = { viewModel.v2.clearAiChat() },
                                                onDeleteAllRecordings = { viewModel.v2.deleteAllPrivateRecordings() },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(ROUTE_WHATS_NEW) {
                                            WhatsNewV2Screen(
                                                preferences = preferences,
                                                onOpenAi = { navigateToTab(ROUTE_NOORIX_AI) },
                                                onOpenDailyTasks = { navigateToTab(ROUTE_DAILY_TASKS) },
                                                onOpenMemorization = { navigateToTab(ROUTE_MEMORIZATION) },
                                                onOpenGames = { navigateToTab(ROUTE_QURAN_GAMES) },
                                                onOpenSecurity = { navigateToTab(ROUTE_SECURITY) },
                                                onOpenApkDownload = { navigateToTab(ROUTE_APK_DOWNLOAD) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Full-Screen Mosque Adhan Screen Overlay
                    FullScreenAdhanOverlay(
                        adhanState = fullScreenAdhanState,
                        preferences = preferences,
                        audioState = audioState,
                        onSetVolume = { viewModel.setAdhanVolume(it) },
                        onSetMuted = { viewModel.setAdhanMuted(it) },
                        onStopAdhan = { viewModel.stopAdhanPlayback() },
                        onDismiss = { viewModel.dismissAdhanScreen() },
                        onNavigateToQuran = { navigateToTab(NoorixNavTab.QURAN.route) },
                        onNavigateToQibla = { navigateToTab(NoorixNavTab.QIBLA.route) }
                    )
                }
            }
        }
    }
}
