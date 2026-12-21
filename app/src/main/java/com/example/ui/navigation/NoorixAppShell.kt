package com.example.ui.navigation

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.audio.AudioSourceKind
import com.example.data.model.AdhkarCategory
import com.example.data.model.AppLanguage
import com.example.data.repository.IslamicContentProvider
import com.example.data.repository.formatDateKey
import com.example.ui.components.ActiveAudioAndTtsBanner
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.NoorixSplashOverlay
import com.example.ui.components.NoorixTopHeader
import com.example.ui.screens.AdhanSoundSettingsScreen
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.AdminControlPanelV4Screen
import com.example.ui.screens.ApkDownloadScreen
import com.example.ui.screens.AppUpdatesScreen
import com.example.ui.screens.DailyIslamicLifeScreen
import com.example.ui.screens.DailyTasksScreen
import com.example.ui.screens.DownloadCenterScreen
import com.example.ui.screens.FajrAlarmScreen
import com.example.ui.screens.FullScreenAdhanOverlay
import com.example.ui.screens.HadithSunnahScreen
import com.example.ui.screens.HideMissingWordsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InAppNotificationsScreen
import com.example.ui.screens.IslamicAcademyScreen
import com.example.ui.screens.IslamicLibraryScreen
import com.example.ui.screens.LearningHubScreen
import com.example.ui.screens.MistakeHistoryScreen
import com.example.ui.screens.NoorixAiScreen
import com.example.ui.screens.NoorixCenterScreen
import com.example.ui.screens.NoorixCommunityScreen
import com.example.ui.screens.PrayerHealthScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranCoachScreen
import com.example.ui.screens.QuranExamsScreen
import com.example.ui.screens.QuranGamesScreen
import com.example.ui.screens.QuranGoalsAnalyticsScreen
import com.example.ui.screens.QuranMemorizationScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.RamadanEventsScreen
import com.example.ui.screens.SalahLearnScreen
import com.example.ui.screens.SecurityPrivacyScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SmartNotificationsScreen
import com.example.ui.screens.TajweedCoachScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.screens.VoiceQuranSearchScreen
import com.example.ui.screens.VoiceRecitationScreen
import com.example.ui.screens.WhatsNewV2Screen
import com.example.ui.screens.WorshipHubScreen
import com.example.ui.screens.WuduLearnScreen
import com.example.ui.screens.ZakatAndCharityScreen
import com.example.ui.theme.NoorixTheme
import com.example.ui.viewmodel.NoorixViewModel
import com.example.ui.viewmodel.PrayerUiState
import com.example.ui.viewmodel.SurahListUiState
import com.example.updater.UpdateCheckUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun NoorixAppShell(
    viewModel: NoorixViewModel,
    isLocationGranted: Boolean,
    canScheduleExactAlarms: Boolean,
    onRequestLocation: () -> Unit,
    onRequestNotificationToggle: (Boolean) -> Unit,
    notificationPermissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    showAnimatedSplash: Boolean = true,
    pendingLaunchRoute: String? = null,
    pendingLaunchSeq: Int = 0,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val downloadTaskState by viewModel.downloadTaskState.collectAsStateWithLifecycle()
    val storageSummary by viewModel.storageSummary.collectAsStateWithLifecycle()
    val downloadFeedbackMessage by viewModel.downloadFeedbackMessage.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val signInNoteSeen by viewModel.signInNoteSeen.collectAsStateWithLifecycle()
    val signInNoteScope = rememberCoroutineScope()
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
    val previewingAdhanVoiceId by viewModel.previewingAdhanVoiceId.collectAsStateWithLifecycle()
    val fullScreenAdhanState by viewModel.fullScreenAdhanState.collectAsStateWithLifecycle()
    val apkReleaseState by viewModel.apkReleaseState.collectAsStateWithLifecycle()

    // NOORIX v2.0 + v3.1 StateFlows
    val aiSessions by viewModel.v2.aiSessions.collectAsStateWithLifecycle()
    val activeAiSessionId by viewModel.v2.activeAiSessionId.collectAsStateWithLifecycle()
    val aiResponseMode by viewModel.v2.aiResponseMode.collectAsStateWithLifecycle()
    val aiMessages by viewModel.v2.aiMessages.collectAsStateWithLifecycle()
    val aiStreamingText by viewModel.v2.aiStreamingText.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.v2.isAiLoading.collectAsStateWithLifecycle()
    val aiError by viewModel.v2.aiError.collectAsStateWithLifecycle()
    val remainingAiQuota by viewModel.v2.remainingAiQuota.collectAsStateWithLifecycle()
    val dailyTasksSnapshot by viewModel.v2.dailyTasks.collectAsStateWithLifecycle()
    val dailyTaskError by viewModel.v2.dailyTaskError.collectAsStateWithLifecycle()
    val quranTracker by viewModel.v2.quranTracker.collectAsStateWithLifecycle()
    val surahAyahCounts by viewModel.v2.surahAyahCounts.collectAsStateWithLifecycle()
    val memoUi by viewModel.v2.memoUi.collectAsStateWithLifecycle()
    val memoProgress by viewModel.v2.memoProgress.collectAsStateWithLifecycle()
    val recordingState by viewModel.v2.recordingState.collectAsStateWithLifecycle()
    val gamesProgress by viewModel.v2.gamesProgress.collectAsStateWithLifecycle()
    val activeGameRound by viewModel.v2.activeGameRound.collectAsStateWithLifecycle()
    val privacySettings by viewModel.v2.privacySettings.collectAsStateWithLifecycle()
    val privateRecordingsCount by viewModel.v2.privateRecordingsCount.collectAsStateWithLifecycle()
    val notifications by viewModel.v2.notifications.collectAsStateWithLifecycle()
    val unreadNotificationsCount by viewModel.v2.unreadNotificationsCount.collectAsStateWithLifecycle()
    val securityAlerts by viewModel.v2.securityAlerts.collectAsStateWithLifecycle()
    val encouragingRemindersEnabled by viewModel.v2.encouragingRemindersEnabled.collectAsStateWithLifecycle()

    val khatmahPercent = remember(quranTracker, surahAyahCounts) {
        quranTracker.completionPercent(surahAyahCounts)
    }

    // NOORIX v3.0 In-App Updater StateFlows
    val updateCheckState by viewModel.updater.checkState.collectAsStateWithLifecycle()
    val updateDownloadState by viewModel.updater.downloadState.collectAsStateWithLifecycle()
    val updaterSettings by viewModel.updater.settingsState.collectAsStateWithLifecycle()
    val canInstallPackages by viewModel.updater.canInstallPackages.collectAsStateWithLifecycle()
    val installStatusMessage by viewModel.updater.installStatusMessage.collectAsStateWithLifecycle()

    // NOORIX v4.0 Ecosystem StateFlows
    val authState by viewModel.v4.authState.collectAsStateWithLifecycle()
    val isAdminVerified by viewModel.v4.isAdminVerified.collectAsStateWithLifecycle()
    val prayerCheckIns by viewModel.v4.prayerCheckIns.collectAsStateWithLifecycle()
    val hadithFavorites by viewModel.v4.hadithFavorites.collectAsStateWithLifecycle()
    val libraryProgress by viewModel.v4.libraryProgress.collectAsStateWithLifecycle()
    val academyProgress by viewModel.v4.academyProgress.collectAsStateWithLifecycle()
    val sadaqahEntries by viewModel.v4.sadaqahEntries.collectAsStateWithLifecycle()
    val zakatSettings by viewModel.v4.zakatSettings.collectAsStateWithLifecycle()
    val lastZakatResult by viewModel.v4.lastZakatResult.collectAsStateWithLifecycle()
    val smartNotifications by viewModel.v4.smartNotifications.collectAsStateWithLifecycle()
    val cloudAiConfig by viewModel.v4.cloudAiConfig.collectAsStateWithLifecycle()
    val communityPosts by viewModel.v4.communityPosts.collectAsStateWithLifecycle()
    val likedPostIds by viewModel.v4.likedPostIds.collectAsStateWithLifecycle()
    val activePostComments by viewModel.v4.activePostComments.collectAsStateWithLifecycle()
    val communityMessage by viewModel.v4.communityMessage.collectAsStateWithLifecycle()
    val profileStatusMessage by viewModel.v4.profileStatusMessage.collectAsStateWithLifecycle()
    val adminState by viewModel.v4.adminState.collectAsStateWithLifecycle()
    val selectedAiModel by viewModel.v4.selectedAiModel.collectAsStateWithLifecycle()
    val aiTelemetry by viewModel.v4.aiTelemetry.collectAsStateWithLifecycle()
    val cloudSyncStatus by viewModel.v4.cloudSyncStatus.collectAsStateWithLifecycle()
    val savedAiConversations by viewModel.v4.savedAiConversations.collectAsStateWithLifecycle()

    // NOORIX v4.1 Prayer Pro Max & Diagnostics StateFlows
    val prayerProMaxSettings by viewModel.prayerProMaxSettings.collectAsStateWithLifecycle()
    val prayerHealthReport by viewModel.prayerHealthReport.collectAsStateWithLifecycle()
    val serviceAdhanState by viewModel.serviceAdhanState.collectAsStateWithLifecycle()

    // NOORIX v5.0 AI Quran & Memorization Coach StateFlows
    val coachLiveState by viewModel.quranCoach.liveUiState.collectAsStateWithLifecycle()
    val coachSpeechState by viewModel.quranCoach.speechState.collectAsStateWithLifecycle()
    val coachGoals by viewModel.quranCoach.goals.collectAsStateWithLifecycle()
    val coachMistakes by viewModel.quranCoach.mistakeHistory.collectAsStateWithLifecycle()
    val coachActiveExam by viewModel.quranCoach.activeExam.collectAsStateWithLifecycle()
    val coachLastExamResult by viewModel.quranCoach.lastExamResult.collectAsStateWithLifecycle()
    val coachExamHistory by viewModel.quranCoach.examHistory.collectAsStateWithLifecycle()
    val coachVoiceSearch by viewModel.quranCoach.voiceSearchState.collectAsStateWithLifecycle()
    val coachTajweed by viewModel.quranCoach.tajweedState.collectAsStateWithLifecycle()
    val coachReaderOverlay by viewModel.quranCoach.readerOverlay.collectAsStateWithLifecycle()
    val coachPrivacyConsent by viewModel.quranCoach.privacyConsent.collectAsStateWithLifecycle()
    val coachAiRevisionPlan by viewModel.quranCoach.aiRevisionPlanText.collectAsStateWithLifecycle()
    val coachIsLoadingPlan by viewModel.quranCoach.isLoadingAiPlan.collectAsStateWithLifecycle()

    val todayCheckedPrayers = prayerCheckIns[formatDateKey()].orEmpty()
    val currentSchedule = (prayerUiState as? PrayerUiState.Success)?.schedule
    val adhkarCompletedCount = remember(adhkarProgressMap) {
        IslamicContentProvider.adhkarList.count { (adhkarProgressMap[it.id] ?: 0) >= it.targetCount }
    }
    val adhkarTotalCount = IslamicContentProvider.adhkarList.size

    val isArabic = preferences.language == AppLanguage.ARABIC
    var splashVisible by remember { mutableStateOf(showAnimatedSplash) }
    LaunchedEffect(showAnimatedSplash) {
        if (showAnimatedSplash) {
            delay(750L)
            splashVisible = false
        }
    }
    LaunchedEffect(isOnline, preferences.githubReleaseRepo) {
        viewModel.updater.checkOnStartupIfNeeded(
            isOnline = isOnline,
            repoSlug = preferences.githubReleaseRepo
        )
    }
    var lastHandledActionRouteSeq by remember { mutableStateOf(0) }
    LaunchedEffect(pendingLaunchSeq, pendingLaunchRoute) {
        if (pendingLaunchSeq > lastHandledActionRouteSeq && !pendingLaunchRoute.isNullOrBlank()) {
            lastHandledActionRouteSeq = pendingLaunchSeq
            navController.navigate(pendingLaunchRoute) {
                launchSingleTop = true
            }
        }
    }

    val lastSurahDisplayName = remember(surahListState, preferences.lastSurahNumber, isArabic) {
        val surahs = (surahListState as? SurahListUiState.Success)?.surahs
        val found = surahs?.firstOrNull { it.number == preferences.lastSurahNumber }
        if (found != null) {
            if (isArabic) found.arabicName else found.englishName
        } else {
            null
        }
    }

    val requestExactAlarm: () -> Unit = {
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
    }

    val toggleDailyTasksReminder: (Boolean) -> Unit = { enabled ->
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        viewModel.v2.setDailyTasksReminder(enabled, preferences.language)
    }

    val toggleAdhkarReminders: (Boolean) -> Unit = { enabled ->
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        viewModel.setAdhkarRemindersEnabled(enabled)
    }

    val toggleEncouragingReminders: (Boolean) -> Unit = { enabled ->
        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        viewModel.v2.setEncouragingRemindersEnabled(enabled, preferences.language)
    }

    NoorixTheme(
        darkTheme = preferences.darkTheme,
        themeMode = preferences.themeMode,
        readingPalette = preferences.readingPalette,
        isArabic = isArabic,
        arabicFontChoice = preferences.arabicFontChoice,
        fontScaleMultiplier = preferences.fontScaleMultiplier,
        highContrastEnabled = preferences.highContrastEnabled,
        largeButtonsEnabled = preferences.largeButtonsEnabled
    ) {
        CompositionLocalProvider(
            LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route ?: NoorixRoutes.HOME
            val activeTab = NoorixRoutes.resolveActiveTab(currentRoute)

            val bgBrush = Brush.verticalGradient(
                colors = listOf(
                    MaterialTheme.colorScheme.background,
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                    MaterialTheme.colorScheme.background
                )
            )

            val navigateToMainTab: (NoorixMainTab) -> Unit = { tab ->
                if (activeTab == tab && currentRoute != tab.route) {
                    navController.popBackStack(tab.route, inclusive = false)
                } else {
                    navController.navigate(tab.route) {
                        popUpTo(NoorixRoutes.HOME) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }

            val navigateToDestination: (String) -> Unit = { route ->
                navController.navigate(route) {
                    launchSingleTop = true
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgBrush)
            ) {
                val useNavRail = maxWidth >= 600.dp

                Box(modifier = Modifier.fillMaxSize()) {
                    IslamicGeometricBackground(
                        modifier = Modifier.fillMaxSize(),
                        enabled = preferences.visualEffectsEnabled
                    )

                    Scaffold(
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        bottomBar = {
                            if (!useNavRail) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                    tonalElevation = 6.dp
                                ) {
                                    NoorixMainTab.entries.forEach { tab ->
                                        val selected = activeTab == tab
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateToMainTab(tab) },
                                            modifier = Modifier.testTag(tab.testTag),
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
                                    NoorixMainTab.entries.forEach { tab ->
                                        val selected = activeTab == tab
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { navigateToMainTab(tab) },
                                            modifier = Modifier.testTag("${tab.testTag}_rail"),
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
                                        unreadNotificationsCount = unreadNotificationsCount,
                                        cloudSyncStatus = cloudSyncStatus,
                                        onToggleLanguage = {
                                            val next = if (isArabic) AppLanguage.ENGLISH else AppLanguage.ARABIC
                                            viewModel.setLanguage(next)
                                        },
                                        onToggleTheme = { viewModel.toggleDarkTheme() },
                                        onOpenDownloadCenter = { navigateToDestination(NoorixRoutes.DOWNLOADS) },
                                        onOpenNotifications = { navigateToDestination(NoorixRoutes.NOTIFICATIONS) }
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

                                    val availableUpdate = (updateCheckState as? UpdateCheckUiState.UpdateAvailable)
                                        ?.takeIf { (!it.isIgnored || it.release.isMandatory) && currentRoute != NoorixRoutes.APP_UPDATES }
                                    AnimatedVisibility(visible = availableUpdate != null) {
                                        availableUpdate?.let { update ->
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (update.release.isMandatory) {
                                                    Color(0xFFF59E0B).copy(alpha = 0.16f)
                                                } else {
                                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                                },
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (update.release.isMandatory) Color(0xFFD97706) else MaterialTheme.colorScheme.primary
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                                                    .clickable { navigateToDestination(NoorixRoutes.APP_UPDATES) }
                                                    .testTag("in_app_update_banner")
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.SystemUpdate,
                                                            contentDescription = null,
                                                            tint = if (update.release.isMandatory) {
                                                                Color(0xFFD97706)
                                                            } else {
                                                                MaterialTheme.colorScheme.primary
                                                            },
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text(
                                                            text = if (isArabic) {
                                                                "تحديث جديد متاح (${update.release.tagName}) • اضغط للتحديث"
                                                            } else {
                                                                "Update ${update.release.tagName} available • Tap to update"
                                                            },
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    val enterMs = if (preferences.reduceMotionEnabled) 0 else 220
                                    val exitMs = if (preferences.reduceMotionEnabled) 0 else 180
                                    NavHost(
                                        navController = navController,
                                        startDestination = NoorixRoutes.HOME,
                                        enterTransition = {
                                            slideInHorizontally(tween(enterMs)) { it / 16 } + fadeIn(tween(enterMs))
                                        },
                                        exitTransition = {
                                            slideOutHorizontally(tween(exitMs)) { -it / 16 } + fadeOut(tween(exitMs))
                                        },
                                        popEnterTransition = {
                                            slideInHorizontally(tween(enterMs)) { -it / 16 } + fadeIn(tween(enterMs))
                                        },
                                        popExitTransition = {
                                            slideOutHorizontally(tween(exitMs)) { it / 16 } + fadeOut(tween(exitMs))
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth()
                                    ) {
                                        // 1. HOME
                                        composable(NoorixRoutes.HOME) {
                                            val completedToday = dailyTasksSnapshot.completedTodayIds().size
                                            HomeScreen(
                                                preferences = preferences,
                                                isOnline = isOnline,
                                                storageSummary = storageSummary,
                                                prayerUiState = prayerUiState,
                                                nextPrayer = nextPrayer,
                                                dailyReminder = viewModel.getDailyReminder(),
                                                dailyTasksCompleted = completedToday,
                                                dailyTasksTotal = dailyTasksSnapshot.tasks.size,
                                                dailyTasksTodayPercent = dailyTasksSnapshot.todayCompletionPercent(),
                                                dailyStreakDays = dailyTasksSnapshot.currentStreakDays(),
                                                lastSurahDisplayName = lastSurahDisplayName,
                                                quranTracker = quranTracker,
                                                khatmahPercent = khatmahPercent,
                                                xpLevel = gamesProgress.xpLevel,
                                                unreadNotificationsCount = unreadNotificationsCount,
                                                cloudAiConfig = cloudAiConfig,
                                                onNavigateToPrayers = { navigateToDestination(NoorixRoutes.PRAYERS) },
                                                onNavigateToQuran = { surahNum ->
                                                    navigateToDestination(NoorixRoutes.QURAN)
                                                    if (surahNum != null) {
                                                        viewModel.openSurah(surahNum)
                                                    }
                                                },
                                                onNavigateToAdhkar = { navigateToDestination(NoorixRoutes.ADHKAR) },
                                                onNavigateToAfterPrayerAdhkar = { navigateToDestination(NoorixRoutes.ADHKAR_AFTER_PRAYER) },
                                                onNavigateToTasbeeh = { navigateToDestination(NoorixRoutes.TASBEEH) },
                                                onNavigateToDownloads = { navigateToDestination(NoorixRoutes.DOWNLOADS) },
                                                onNavigateToDailyTasks = { navigateToDestination(NoorixRoutes.DAILY_TASKS) },
                                                onNavigateToNoorixCenter = { navigateToDestination(NoorixRoutes.NOORIX_CENTER) },
                                                onNavigateToNotifications = { navigateToDestination(NoorixRoutes.NOTIFICATIONS) },
                                                onNavigateToGames = { navigateToDestination(NoorixRoutes.QURAN_GAMES) },
                                                onNavigateToIslamicLife = { navigateToDestination(NoorixRoutes.ISLAMIC_LIFE) },
                                                onNavigateToHadith = { navigateToDestination(NoorixRoutes.HADITH_SUNNAH) },
                                                onNavigateToRamadanEvents = { navigateToDestination(NoorixRoutes.RAMADAN_EVENTS) },
                                                onNavigateToZakatCharity = { navigateToDestination(NoorixRoutes.ZAKAT_CHARITY) },
                                                onNavigateToLibrary = { navigateToDestination(NoorixRoutes.ISLAMIC_LIBRARY) },
                                                onNavigateToAcademy = { navigateToDestination(NoorixRoutes.ISLAMIC_ACADEMY) },
                                                onNavigateToCommunity = { navigateToDestination(NoorixRoutes.COMMUNITY) },
                                                onNavigateToQuranCoach = { navigateToDestination(NoorixRoutes.QURAN_COACH) },
                                                onNavigateToQuranExams = { navigateToDestination(NoorixRoutes.QURAN_EXAMS) },
                                                onNavigateToVoiceSearch = { navigateToDestination(NoorixRoutes.VOICE_QURAN_SEARCH) },
                                                onNavigateToQuranGoals = { navigateToDestination(NoorixRoutes.QURAN_GOALS_ANALYTICS) },
                                                onNavigateToFajrAlarm = { navigateToDestination(NoorixRoutes.FAJR_ALARM) },
                                                onSetEasyMode = { viewModel.setEasyModeEnabled(it) },
                                                onSetChildMode = { viewModel.setChildModeEnabled(it) },
                                                onUpdateHomeSectionOrder = { viewModel.setHomeSectionOrder(it) },
                                                onToggleHomeSectionVisibility = { viewModel.toggleHomeSectionVisibility(it) },
                                                onResetHomeCustomization = { viewModel.resetHomeCustomization() },
                                                onRetryPrayers = { viewModel.refreshPrayerTimesFromCurrentPrefs() },
                                                onSpeakText = { label, text, lang ->
                                                    viewModel.speakWithGeminiTts(label, text, lang)
                                                }
                                            )
                                        }

                                        // 1b. NOORIX CENTER & IN-APP NOTIFICATIONS (v3.1)
                                        composable(NoorixRoutes.NOORIX_CENTER) {
                                            NoorixCenterScreen(
                                                preferences = preferences,
                                                quranTracker = quranTracker,
                                                surahAyahCounts = surahAyahCounts,
                                                gamesProgress = gamesProgress,
                                                memoProgress = memoProgress,
                                                dailyStreakDays = dailyTasksSnapshot.currentStreakDays(),
                                                dailyTasksCompleted = dailyTasksSnapshot.completedTodayIds().size,
                                                dailyTasksTotal = dailyTasksSnapshot.tasks.size,
                                                unreadNotificationsCount = unreadNotificationsCount,
                                                securityAlertsCount = securityAlerts.size,
                                                onIncrementPagesRead = { viewModel.v2.incrementPagesReadToday(1) },
                                                onOpenQuran = { surahNum ->
                                                    navigateToDestination(NoorixRoutes.QURAN)
                                                    if (surahNum != null) viewModel.openSurah(surahNum)
                                                },
                                                onOpenAdhkar = { navigateToDestination(NoorixRoutes.ADHKAR) },
                                                onOpenDailyTasks = { navigateToDestination(NoorixRoutes.DAILY_TASKS) },
                                                onOpenGames = { navigateToDestination(NoorixRoutes.QURAN_GAMES) },
                                                onOpenNotifications = { navigateToDestination(NoorixRoutes.NOTIFICATIONS) },
                                                onOpenSecurity = { navigateToDestination(NoorixRoutes.SECURITY) },
                                                onOpenAppUpdates = { navigateToDestination(NoorixRoutes.APP_UPDATES) },
                                                onSpeakText = { label, text, lang ->
                                                    viewModel.speakWithGeminiTts(label, text, lang)
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.NOTIFICATIONS) {
                                            InAppNotificationsScreen(
                                                preferences = preferences,
                                                notifications = notifications,
                                                onMarkRead = { viewModel.v2.markNotificationRead(it) },
                                                onMarkAllRead = { viewModel.v2.markAllNotificationsRead() },
                                                onDeleteNotification = { viewModel.v2.deleteNotification(it) },
                                                onClearAll = { viewModel.v2.clearNotifications() },
                                                onReloadNotifications = { viewModel.v2.reloadNotificationsFromDisk() },
                                                onOpenRoute = { route ->
                                                    if (route.isNotBlank()) {
                                                        navigateToDestination(route)
                                                    }
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        // 2. WORSHIP HUB
                                        composable(NoorixRoutes.WORSHIP) {
                                            WorshipHubScreen(
                                                preferences = preferences,
                                                storageSummary = storageSummary,
                                                nextPrayer = nextPrayer,
                                                dailyTasksPercent = dailyTasksSnapshot.todayCompletionPercent(),
                                                quranTracker = quranTracker,
                                                khatmahPercent = khatmahPercent,
                                                onOpenPrayers = { navigateToDestination(NoorixRoutes.PRAYERS) },
                                                onOpenAdhan = { navigateToDestination(NoorixRoutes.ADHAN_SETTINGS) },
                                                onOpenQibla = { navigateToDestination(NoorixRoutes.QIBLA) },
                                                onOpenQuran = { navigateToDestination(NoorixRoutes.QURAN) },
                                                onOpenQuranAudio = { navigateToDestination(NoorixRoutes.QURAN_AUDIO) },
                                                onOpenMorningEveningAdhkar = { navigateToDestination(NoorixRoutes.ADHKAR) },
                                                onOpenAfterPrayerAdhkar = { navigateToDestination(NoorixRoutes.ADHKAR_AFTER_PRAYER) },
                                                onOpenTasbeeh = { navigateToDestination(NoorixRoutes.TASBEEH) },
                                                onOpenDailyTasks = { navigateToDestination(NoorixRoutes.DAILY_TASKS) },
                                                onOpenNoorixCenter = { navigateToDestination(NoorixRoutes.NOORIX_CENTER) },
                                                onOpenIslamicLife = { navigateToDestination(NoorixRoutes.ISLAMIC_LIFE) },
                                                onOpenRamadanEvents = { navigateToDestination(NoorixRoutes.RAMADAN_EVENTS) },
                                                onOpenZakatCharity = { navigateToDestination(NoorixRoutes.ZAKAT_CHARITY) },
                                                onOpenSmartNotifications = { navigateToDestination(NoorixRoutes.SMART_NOTIFICATIONS) },
                                                onOpenFajrAlarm = { navigateToDestination(NoorixRoutes.FAJR_ALARM) }
                                            )
                                        }

                                        // 3. LEARNING HUB
                                        composable(NoorixRoutes.LEARNING) {
                                            LearningHubScreen(
                                                preferences = preferences,
                                                memoProgress = memoProgress,
                                                gamesProgress = gamesProgress,
                                                onOpenLearnWudu = { navigateToDestination(NoorixRoutes.LEARN_WUDU) },
                                                onOpenLearnSalah = { navigateToDestination(NoorixRoutes.LEARN_SALAH) },
                                                onOpenMemorization = { navigateToDestination(NoorixRoutes.MEMORIZATION) },
                                                onOpenHideWords = { navigateToDestination(NoorixRoutes.HIDE_WORDS) },
                                                onOpenVoiceRecitation = { navigateToDestination(NoorixRoutes.VOICE_RECITATION) },
                                                onOpenQuranGames = { navigateToDestination(NoorixRoutes.QURAN_GAMES) },
                                                onOpenNoorixCenter = { navigateToDestination(NoorixRoutes.NOORIX_CENTER) },
                                                onOpenHadithSunnah = { navigateToDestination(NoorixRoutes.HADITH_SUNNAH) },
                                                onOpenIslamicLibrary = { navigateToDestination(NoorixRoutes.ISLAMIC_LIBRARY) },
                                                onOpenIslamicAcademy = { navigateToDestination(NoorixRoutes.ISLAMIC_ACADEMY) },
                                                onOpenQuranCoach = { navigateToDestination(NoorixRoutes.QURAN_COACH) },
                                                onOpenQuranExams = { navigateToDestination(NoorixRoutes.QURAN_EXAMS) },
                                                onOpenVoiceQuranSearch = { navigateToDestination(NoorixRoutes.VOICE_QURAN_SEARCH) },
                                                onOpenQuranGoals = { navigateToDestination(NoorixRoutes.QURAN_GOALS_ANALYTICS) },
                                                onOpenMistakeHistory = { navigateToDestination(NoorixRoutes.MISTAKE_HISTORY) },
                                                onOpenTajweedCoach = { navigateToDestination(NoorixRoutes.TAJWEED_COACH) }
                                            )
                                        }

                                        // 4. NOORIX AI
                                        composable(NoorixRoutes.NOORIX_AI) {
                                            NoorixAiScreen(
                                                preferences = preferences,
                                                isOnline = isOnline,
                                                messages = aiMessages,
                                                streamingText = aiStreamingText,
                                                isLoading = isAiLoading,
                                                errorMessage = aiError,
                                                remainingQuota = remainingAiQuota,
                                                sessions = aiSessions,
                                                activeSessionId = activeAiSessionId,
                                                responseMode = aiResponseMode,
                                                selectedModel = selectedAiModel,
                                                aiTelemetry = aiTelemetry,
                                                savedCloudConversations = savedAiConversations,
                                                isSignedIn = authState.isSignedIn,
                                                onNewSession = { viewModel.v2.startNewAiSession() },
                                                onSelectSession = { viewModel.v2.switchAiSession(it) },
                                                onDeleteSession = { viewModel.v2.deleteAiSession(it) },
                                                onRenameSession = { id, title -> viewModel.v2.renameAiSession(id, title) },
                                                onSaveSessionToCloud = { sessionId ->
                                                    viewModel.saveActiveAiSessionToCloud(sessionId)
                                                },
                                                onDeleteCloudConversation = { convId ->
                                                    viewModel.v4.deleteSavedAiConversation(convId)
                                                },
                                                onSelectResponseMode = { viewModel.v2.setAiResponseMode(it) },
                                                onSelectModel = { viewModel.v4.setSelectedAiModel(it) },
                                                onSendMessage = { prompt, image ->
                                                    viewModel.v2.sendAiMessage(prompt, isOnline, isArabic, image)
                                                },
                                                onClearChat = { viewModel.v2.clearAiChat() },
                                                onDismissError = { viewModel.v2.dismissAiError() },
                                                onSpeakText = { label, text, lang ->
                                                    viewModel.speakWithGeminiTts(label, text, lang)
                                                },
                                                onBack = { navigateToMainTab(NoorixMainTab.HOME) },
                                                showBackButton = false
                                            )
                                        }

                                        // 5. SETTINGS
                                        composable(NoorixRoutes.SETTINGS) {
                                            SettingsScreen(
                                                preferences = preferences,
                                                storageSummary = storageSummary,
                                                canScheduleExactAlarms = canScheduleExactAlarms,
                                                adhanPreloadState = adhanPreloadState,
                                                dailyTasksReminderEnabled = dailyTasksSnapshot.reminderEnabled,
                                                encouragingRemindersEnabled = encouragingRemindersEnabled,
                                                privateRecordingsCount = privateRecordingsCount,
                                                aiHistoryCount = aiMessages.size,
                                                securityAlertsCount = securityAlerts.size,
                                                locationStatusMessage = locationStatusMessage,
                                                onSetLanguage = { viewModel.setLanguage(it) },
                                                onSetDarkTheme = {
                                                    if (preferences.darkTheme != it) {
                                                        viewModel.toggleDarkTheme()
                                                    }
                                                },
                                                onSetThemeMode = { viewModel.setThemeMode(it) },
                                                onSelectReadingPalette = { viewModel.setReadingPalette(it) },
                                                onSelectArabicFont = { viewModel.setArabicFontChoice(it) },
                                                onSetFontScale = { viewModel.setFontScaleMultiplier(it) },
                                                onSetHighContrast = { viewModel.setHighContrastEnabled(it) },
                                                onSetReduceMotion = { viewModel.setReduceMotionEnabled(it) },
                                                onSetLargeButtons = { viewModel.setLargeButtonsEnabled(it) },
                                                onSetVisualEffects = { viewModel.setVisualEffectsEnabled(it) },
                                                onSetEasyMode = { viewModel.setEasyModeEnabled(it) },
                                                onSetChildMode = { viewModel.setChildModeEnabled(it) },
                                                cloudSyncStatus = cloudSyncStatus,
                                                onSyncCloudNow = { viewModel.syncV7AllSlicesNow(isArabic) },
                                                onSelectMethod = { viewModel.setCalculationMethod(it) },
                                                onSelectAsrSchool = { viewModel.setAsrSchool(it) },
                                                onRequestGpsLocation = onRequestLocation,
                                                onSelectCityPreset = { viewModel.selectPresetCity(it) },
                                                onSearchCity = { city, country ->
                                                    viewModel.searchManualCity(city, country)
                                                },
                                                onSelectAdhanVoice = { viewModel.setAdhanVoice(it) },
                                                onSetAdhanVolume = { viewModel.setAdhanVolume(it) },
                                                onSetAdhanMuted = { viewModel.setAdhanMuted(it) },
                                                onTogglePrayerAdhan = { prayer, enabled ->
                                                    viewModel.setPrayerAdhanEnabled(prayer, enabled)
                                                },
                                                onUnlockAndPreloadAdhan = { viewModel.unlockAndPreloadAdhan() },
                                                onTestAdhan = { viewModel.playTestAdhan() },
                                                onSelectReciter = { viewModel.setReciter(it) },
                                                onTogglePrayerNotifications = onRequestNotificationToggle,
                                                onRequestExactAlarmPermission = requestExactAlarm,
                                                onToggleAdhkarReminders = toggleAdhkarReminders,
                                                onToggleDailyTasksReminder = toggleDailyTasksReminder,
                                                onToggleEncouragingReminders = toggleEncouragingReminders,
                                                onOpenDownloadCenter = { navigateToDestination(NoorixRoutes.DOWNLOADS) },
                                                onOpenSecurityPrivacy = { navigateToDestination(NoorixRoutes.SECURITY) },
                                                onOpenAppUpdates = { navigateToDestination(NoorixRoutes.APP_UPDATES) },
                                                updateCheckState = updateCheckState,
                                                onOpenWhatsNew = { navigateToDestination(NoorixRoutes.WHATS_NEW) },
                                                onOpenApkDownload = { navigateToDestination(NoorixRoutes.APK_DOWNLOAD) },
                                                onOpenNoorixCenter = { navigateToDestination(NoorixRoutes.NOORIX_CENTER) },
                                                isSignedIn = authState.isSignedIn,
                                                userDisplayName = authState.displayName,
                                                isAdminVerified = isAdminVerified,
                                                onOpenProfile = { navigateToDestination(NoorixRoutes.PROFILE) },
                                                onOpenSmartNotifications = { navigateToDestination(NoorixRoutes.SMART_NOTIFICATIONS) },
                                                onOpenCommunity = { navigateToDestination(NoorixRoutes.COMMUNITY) },
                                                onOpenAdminPanel = { navigateToDestination(NoorixRoutes.ADMIN_PANEL) },
                                                onOpenAdhanSoundManager = { navigateToDestination(NoorixRoutes.ADHAN_SETTINGS) },
                                                onOpenPrayerHealth = { navigateToDestination(NoorixRoutes.PRAYER_HEALTH) },
                                                onOpenFajrAlarm = { navigateToDestination(NoorixRoutes.FAJR_ALARM) }
                                            )
                                        }

                                        // --- WORSHIP SUB-SCREENS ---
                                        composable(NoorixRoutes.PRAYERS) {
                                            PrayerScreen(
                                                preferences = preferences,
                                                storageSummary = storageSummary,
                                                canScheduleExactAlarms = canScheduleExactAlarms,
                                                prayerUiState = prayerUiState,
                                                nextPrayer = nextPrayer,
                                                adhanPreloadState = adhanPreloadState,
                                                locationStatusMessage = locationStatusMessage,
                                                onRequestGpsLocation = onRequestLocation,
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
                                                onToggleNotifications = onRequestNotificationToggle,
                                                onRequestExactAlarmPermission = requestExactAlarm,
                                                onUnlockAndPreloadAdhan = { viewModel.unlockAndPreloadAdhan() },
                                                onTestAdhan = { viewModel.playTestAdhan() },
                                                onOpenDownloadCenter = { navigateToDestination(NoorixRoutes.DOWNLOADS) },
                                                onRetry = { viewModel.refreshPrayerTimesFromCurrentPrefs() },
                                                todayCheckedPrayers = todayCheckedPrayers,
                                                onTogglePrayerCheckIn = { viewModel.v4.togglePrayerCheckIn(it) },
                                                onSelectDstOffset = { viewModel.setDstOffsetHours(it) },
                                                onOpenAdhanSoundManager = { navigateToDestination(NoorixRoutes.ADHAN_SETTINGS) },
                                                onOpenPrayerHealth = { navigateToDestination(NoorixRoutes.PRAYER_HEALTH) },
                                                initialFocusAdhan = false,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.ADHAN_SETTINGS) {
                                            AdhanSoundSettingsScreen(
                                                preferences = preferences,
                                                isOnline = isOnline,
                                                storageSummary = storageSummary,
                                                audioState = audioState,
                                                previewingVoiceId = previewingAdhanVoiceId,
                                                adhanPreloadState = adhanPreloadState,
                                                canScheduleExactAlarms = canScheduleExactAlarms,
                                                proMaxSettings = prayerProMaxSettings,
                                                prayerHealthReport = prayerHealthReport,
                                                onSelectAdhanVoice = { viewModel.setAdhanVoice(it) },
                                                onPreviewAdhanVoice = { viewModel.previewAdhanVoice(it) },
                                                onStopAdhanPreview = { viewModel.stopAdhanPreview() },
                                                onTestFullScreenAdhan = { viewModel.playTestAdhan(forcePrayerMode = true) },
                                                onSetAdhanVolume = { viewModel.setAdhanVolume(it) },
                                                onSetAdhanMuted = { viewModel.setAdhanMuted(it) },
                                                onTogglePrayerAdhan = { prayer, enabled ->
                                                    viewModel.setPrayerAdhanEnabled(prayer, enabled)
                                                },
                                                onTogglePrayerNotifications = onRequestNotificationToggle,
                                                onRequestExactAlarmPermission = requestExactAlarm,
                                                onUnlockAndPreloadAdhan = { viewModel.unlockAndPreloadAdhan() },
                                                onDownloadAdhanVoice = { viewModel.downloadAdhanVoice(it) },
                                                onOpenDownloadCenter = { navigateToDestination(NoorixRoutes.DOWNLOADS) },
                                                onSelectSoundMode = { viewModel.setAdhanSoundMode(it) },
                                                onToggleVibration = { viewModel.setAdhanVibrationEnabled(it) },
                                                onToggleLockScreenVisibility = { viewModel.setLockScreenVisibility(it) },
                                                onToggleLockScreenPrivacyMinimal = { viewModel.setLockScreenPrivacyMinimal(it) },
                                                onSelectPreReminder = { prayer, mins ->
                                                    viewModel.setPerPrayerPreReminder(prayer, mins)
                                                },
                                                onTogglePerPrayerMode = { prayer, enabled ->
                                                    viewModel.setPerPrayerModeEnabled(prayer, enabled)
                                                },
                                                onToggleGlobalPrayerMode = { viewModel.setPrayerModeGlobalEnabled(it) },
                                                onSelectPrayerModeBackground = { viewModel.setPrayerModeBackground(it) },
                                                onSelectPrayerModeDuration = { viewModel.setPrayerModeDuration(it) },
                                                onOpenPrayerHealth = { navigateToDestination(NoorixRoutes.PRAYER_HEALTH) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.PRAYER_HEALTH) {
                                            LaunchedEffect(Unit) {
                                                viewModel.refreshPrayerHealthReport(deepVerify = false)
                                            }
                                            PrayerHealthScreen(
                                                preferences = preferences,
                                                report = prayerHealthReport,
                                                serviceAdhanState = serviceAdhanState,
                                                onRunFullDiagnostic = { viewModel.runFullDiagnosticTest() },
                                                onSendInstantTestNotification = { viewModel.sendInstantTestNotification() },
                                                onTestBackgroundAdhanService = { viewModel.testBackgroundAdhanService() },
                                                onStopBackgroundAdhan = { viewModel.stopAdhanPlayback() },
                                                onRequestExactAlarmPermission = requestExactAlarm,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.FAJR_ALARM) {
                                            FajrAlarmScreen(
                                                controller = viewModel.fajrAlarm,
                                                preferences = preferences,
                                                onRequestExactAlarmPermission = requestExactAlarm,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.QIBLA) {
                                            QiblaScreen(
                                                preferences = preferences,
                                                isOnline = isOnline,
                                                compassState = compassState,
                                                isLocationPermissionGranted = isLocationGranted,
                                                locationStatusMessage = locationStatusMessage,
                                                onStartCompass = { viewModel.startCompass() },
                                                onStopCompass = { viewModel.stopCompass() },
                                                onRequestLocation = onRequestLocation,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.QURAN) {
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
                                                onOpenDownloadCenter = { navigateToDestination(NoorixRoutes.DOWNLOADS) },
                                                onDownloadSurahAudio = { viewModel.downloadSurahAudio(it) },
                                                onDownloadSurahText = { viewModel.downloadSingleSurahText(it) },
                                                initialAudioMode = false,
                                                quranTracker = quranTracker,
                                                surahAyahCounts = surahAyahCounts,
                                                onToggleSurahCompleted = { viewModel.toggleSurahCompleted(it) },
                                                onToggleNightComfort = { viewModel.setNightComfortReader(it) },
                                                readerOverlay = coachReaderOverlay,
                                                onToggleReaderInlineHide = { en, frac -> viewModel.quranCoach.setReaderInlineHide(en, frac) },
                                                onToggleRevealReaderWord = { viewModel.quranCoach.toggleRevealReaderWord(it) },
                                                onSetReaderLoopRange = { en, from, to, rep -> viewModel.quranCoach.setReaderLoopRange(en, from, to, rep) },
                                                onOpenVoiceQuranSearch = { navigateToDestination(NoorixRoutes.VOICE_QURAN_SEARCH) },
                                                onOpenCoachForSurah = { surahNum ->
                                                    viewModel.quranCoach.selectCoachSurah(surahNum, 1, null, isOnline, isArabic)
                                                    navigateToDestination(NoorixRoutes.QURAN_COACH)
                                                },
                                                onToggleFavoriteReciter = { viewModel.toggleFavoriteReciter(it) },
                                                onSeekAudioTo = { viewModel.seekAudioTo(it) },
                                                onSetPlaybackSpeed = { viewModel.setAudioPlaybackSpeed(it) },
                                                coachLiveState = coachLiveState,
                                                coachSpeechState = coachSpeechState,
                                                onSyncCoachSurah = { detail, startAyah, endAyah ->
                                                    viewModel.quranCoach.syncCoachWithLoadedSurah(detail, startAyah, endAyah)
                                                },
                                                onStartLiveRecitation = { viewModel.quranCoach.startLiveTracking(isArabic) },
                                                onStopAndSaveRecitation = { viewModel.quranCoach.stopLiveTrackingAndSaveSession(isArabic) },
                                                onToggleCoachSmartHifz = { viewModel.quranCoach.setSmartMemorizationMode(it) },
                                                onSetCoachHidePercentage = { viewModel.quranCoach.setHidePercentage(it) },
                                                onRevealNextCoachWord = { viewModel.quranCoach.revealNextWord() },
                                                onRevealAllCoachWords = { viewModel.quranCoach.revealAllHiddenWords() },
                                                onToggleCoachTokenHidden = { viewModel.quranCoach.toggleManualHideToken(it) },
                                                onSubmitManualCoachTranscript = { text ->
                                                    viewModel.quranCoach.processLiveTranscript(
                                                        transcript = text,
                                                        isFinalResult = true,
                                                        isArabic = isArabic,
                                                        autoIdentifySurah = false,
                                                        recordStatsOnFinal = true
                                                    )
                                                },
                                                onOpenQuranExams = { navigateToDestination(NoorixRoutes.QURAN_EXAMS) },
                                                onOpenTajweedCoach = { navigateToDestination(NoorixRoutes.TAJWEED_COACH) },
                                                onOpenMistakeHistory = { navigateToDestination(NoorixRoutes.MISTAKE_HISTORY) },
                                                onOpenQuranGoals = { navigateToDestination(NoorixRoutes.QURAN_GOALS_ANALYTICS) },
                                                onIncrementPagesRead = { viewModel.v2.incrementPagesReadToday(1) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.QURAN_AUDIO) {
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
                                                onOpenDownloadCenter = { navigateToDestination(NoorixRoutes.DOWNLOADS) },
                                                onDownloadSurahAudio = { viewModel.downloadSurahAudio(it) },
                                                onDownloadSurahText = { viewModel.downloadSingleSurahText(it) },
                                                initialAudioMode = true,
                                                quranTracker = quranTracker,
                                                surahAyahCounts = surahAyahCounts,
                                                onToggleSurahCompleted = { viewModel.toggleSurahCompleted(it) },
                                                onToggleNightComfort = { viewModel.setNightComfortReader(it) },
                                                readerOverlay = coachReaderOverlay,
                                                onToggleReaderInlineHide = { en, frac -> viewModel.quranCoach.setReaderInlineHide(en, frac) },
                                                onToggleRevealReaderWord = { viewModel.quranCoach.toggleRevealReaderWord(it) },
                                                onSetReaderLoopRange = { en, from, to, rep -> viewModel.quranCoach.setReaderLoopRange(en, from, to, rep) },
                                                onOpenVoiceQuranSearch = { navigateToDestination(NoorixRoutes.VOICE_QURAN_SEARCH) },
                                                onOpenCoachForSurah = { surahNum ->
                                                    viewModel.quranCoach.selectCoachSurah(surahNum, 1, null, isOnline, isArabic)
                                                    navigateToDestination(NoorixRoutes.QURAN_COACH)
                                                },
                                                onToggleFavoriteReciter = { viewModel.toggleFavoriteReciter(it) },
                                                onSeekAudioTo = { viewModel.seekAudioTo(it) },
                                                onSetPlaybackSpeed = { viewModel.setAudioPlaybackSpeed(it) },
                                                coachLiveState = coachLiveState,
                                                coachSpeechState = coachSpeechState,
                                                onSyncCoachSurah = { detail, startAyah, endAyah ->
                                                    viewModel.quranCoach.syncCoachWithLoadedSurah(detail, startAyah, endAyah)
                                                },
                                                onStartLiveRecitation = { viewModel.quranCoach.startLiveTracking(isArabic) },
                                                onStopAndSaveRecitation = { viewModel.quranCoach.stopLiveTrackingAndSaveSession(isArabic) },
                                                onToggleCoachSmartHifz = { viewModel.quranCoach.setSmartMemorizationMode(it) },
                                                onSetCoachHidePercentage = { viewModel.quranCoach.setHidePercentage(it) },
                                                onRevealNextCoachWord = { viewModel.quranCoach.revealNextWord() },
                                                onRevealAllCoachWords = { viewModel.quranCoach.revealAllHiddenWords() },
                                                onToggleCoachTokenHidden = { viewModel.quranCoach.toggleManualHideToken(it) },
                                                onSubmitManualCoachTranscript = { text ->
                                                    viewModel.quranCoach.processLiveTranscript(
                                                        transcript = text,
                                                        isFinalResult = true,
                                                        isArabic = isArabic,
                                                        autoIdentifySurah = false,
                                                        recordStatsOnFinal = true
                                                    )
                                                },
                                                onOpenQuranExams = { navigateToDestination(NoorixRoutes.QURAN_EXAMS) },
                                                onOpenTajweedCoach = { navigateToDestination(NoorixRoutes.TAJWEED_COACH) },
                                                onOpenMistakeHistory = { navigateToDestination(NoorixRoutes.MISTAKE_HISTORY) },
                                                onOpenQuranGoals = { navigateToDestination(NoorixRoutes.QURAN_GOALS_ANALYTICS) },
                                                onIncrementPagesRead = { viewModel.v2.incrementPagesReadToday(1) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.ADHKAR) {
                                            AdhkarScreen(
                                                preferences = preferences,
                                                adhkarProgressMap = adhkarProgressMap,
                                                onIncrementDhikr = { viewModel.incrementDhikrProgress(it) },
                                                onToggleFavorite = { viewModel.toggleFavoriteAdhkar(it) },
                                                onToggleAdhkarReminders = toggleAdhkarReminders,
                                                onIncrementTasbeeh = { viewModel.incrementTasbeeh() },
                                                onResetTasbeeh = { viewModel.resetTasbeeh() },
                                                onSetTasbeehTarget = { viewModel.setTasbeehTarget(it) },
                                                onSetTasbeehPhraseIndex = { viewModel.setTasbeehPhraseIndex(it) },
                                                onSpeakText = { label, text, lang ->
                                                    viewModel.speakWithGeminiTts(label, text, lang)
                                                },
                                                onSwitchToLearn = { navigateToDestination(NoorixRoutes.LEARN_SALAH) },
                                                initialTasbeehMode = false,
                                                initialCategory = AdhkarCategory.MORNING,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.ADHKAR_AFTER_PRAYER) {
                                            AdhkarScreen(
                                                preferences = preferences,
                                                adhkarProgressMap = adhkarProgressMap,
                                                onIncrementDhikr = { viewModel.incrementDhikrProgress(it) },
                                                onToggleFavorite = { viewModel.toggleFavoriteAdhkar(it) },
                                                onToggleAdhkarReminders = toggleAdhkarReminders,
                                                onIncrementTasbeeh = { viewModel.incrementTasbeeh() },
                                                onResetTasbeeh = { viewModel.resetTasbeeh() },
                                                onSetTasbeehTarget = { viewModel.setTasbeehTarget(it) },
                                                onSetTasbeehPhraseIndex = { viewModel.setTasbeehPhraseIndex(it) },
                                                onSpeakText = { label, text, lang ->
                                                    viewModel.speakWithGeminiTts(label, text, lang)
                                                },
                                                onSwitchToLearn = { navigateToDestination(NoorixRoutes.LEARN_SALAH) },
                                                initialTasbeehMode = false,
                                                initialCategory = AdhkarCategory.AFTER_PRAYER,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.TASBEEH) {
                                            AdhkarScreen(
                                                preferences = preferences,
                                                adhkarProgressMap = adhkarProgressMap,
                                                onIncrementDhikr = { viewModel.incrementDhikrProgress(it) },
                                                onToggleFavorite = { viewModel.toggleFavoriteAdhkar(it) },
                                                onToggleAdhkarReminders = toggleAdhkarReminders,
                                                onIncrementTasbeeh = { viewModel.incrementTasbeeh() },
                                                onResetTasbeeh = { viewModel.resetTasbeeh() },
                                                onSetTasbeehTarget = { viewModel.setTasbeehTarget(it) },
                                                onSetTasbeehPhraseIndex = { viewModel.setTasbeehPhraseIndex(it) },
                                                onSpeakText = { label, text, lang ->
                                                    viewModel.speakWithGeminiTts(label, text, lang)
                                                },
                                                onSwitchToLearn = { navigateToDestination(NoorixRoutes.LEARN_SALAH) },
                                                initialTasbeehMode = true,
                                                initialCategory = AdhkarCategory.MORNING,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.DAILY_TASKS) {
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
                                                onToggleReminder = toggleDailyTasksReminder,
                                                onIncrementTasbeeh = { viewModel.incrementTasbeeh() },
                                                onOpenDailyChallenge = { navigateToDestination(NoorixRoutes.QURAN_GAMES) },
                                                onClearError = { viewModel.v2.clearDailyTaskError() },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        // --- LEARNING SUB-SCREENS (6 Dedicated Screens) ---
                                        composable(NoorixRoutes.LEARN_WUDU) {
                                            WuduLearnScreen(
                                                preferences = preferences,
                                                onSpeakText = { label, text, lang ->
                                                    viewModel.speakWithGeminiTts(label, text, lang)
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.LEARN_SALAH) {
                                            SalahLearnScreen(
                                                preferences = preferences,
                                                onSpeakText = { label, text, lang ->
                                                    viewModel.speakWithGeminiTts(label, text, lang)
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.MEMORIZATION) {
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
                                                onOpenHideWordsScreen = { navigateToDestination(NoorixRoutes.HIDE_WORDS) },
                                                onOpenVoiceRecitationScreen = { navigateToDestination(NoorixRoutes.VOICE_RECITATION) },
                                                onOpenAiCoachScreen = { navigateToDestination(NoorixRoutes.QURAN_COACH) },
                                                onOpenExamsScreen = { navigateToDestination(NoorixRoutes.QURAN_EXAMS) },
                                                onOpenMistakeHistoryScreen = { navigateToDestination(NoorixRoutes.MISTAKE_HISTORY) },
                                                onMarkRevisionReviewed = { surahNum ->
                                                    viewModel.v2.markSmartRevisionReviewed(surahNum, isArabic)
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.HIDE_WORDS) {
                                            HideMissingWordsScreen(
                                                preferences = preferences,
                                                memoUi = memoUi,
                                                memoProgress = memoProgress,
                                                onSelectSurah = { viewModel.v2.selectMemoSurah(it, isOnline, isArabic) },
                                                onSetAyahRange = { s, e -> viewModel.v2.setMemoAyahRange(s, e) },
                                                onSetDifficulty = { viewModel.v2.setMemoDifficulty(it) },
                                                onHideRandom = { viewModel.v2.regenerateHiddenWords() },
                                                onToggleManualHide = { viewModel.v2.toggleManualWordHidden(it) },
                                                onRevealSingle = { viewModel.v2.revealSingleWord(it) },
                                                onRevealAll = { viewModel.v2.revealAllWords() },
                                                onCompleteExercise = { viewModel.v2.completeMemorizationExercise(isArabic) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.VOICE_RECITATION) {
                                            VoiceRecitationScreen(
                                                preferences = preferences,
                                                memoUi = memoUi,
                                                recordingState = recordingState,
                                                onSelectSurah = { viewModel.v2.selectMemoSurah(it, isOnline, isArabic) },
                                                onSetAyahRange = { s, e -> viewModel.v2.setMemoAyahRange(s, e) },
                                                onStartRecording = { viewModel.v2.startPrivateRecording(isArabic) },
                                                onStopRecording = { viewModel.v2.stopPrivateRecording() },
                                                onTogglePlayback = { viewModel.v2.togglePrivatePlayback(isArabic) },
                                                onDeleteRecording = { viewModel.v2.deleteCurrentPrivateRecording() },
                                                onSubmitTranscript = { viewModel.v2.submitRecitationTranscript(it, isArabic) },
                                                onSubmitSelfAssessment = { viewModel.v2.submitManualSelfAssessment(it, isArabic) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.QURAN_GAMES) {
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

                                        // --- SETTINGS SUB-SCREENS ---
                                        composable(NoorixRoutes.DOWNLOADS) {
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
                                                onOpenApkDownloadPage = { navigateToDestination(NoorixRoutes.APK_DOWNLOAD) }
                                            )
                                        }

                                        composable(NoorixRoutes.SECURITY) {
                                            SecurityPrivacyScreen(
                                                preferences = preferences,
                                                privacySettings = privacySettings,
                                                privateRecordingsCount = privateRecordingsCount,
                                                aiHistoryCount = aiMessages.size,
                                                securityAlerts = securityAlerts,
                                                onToggleSaveAiHistory = { viewModel.v2.setSaveAiChatHistory(it) },
                                                onToggleLocalRecording = { viewModel.v2.setAllowVoiceRecordingLocally(it) },
                                                onClearAiChat = { viewModel.v2.clearAiChat() },
                                                onDeleteAllRecordings = { viewModel.v2.deleteAllPrivateRecordings() },
                                                onClearSecurityAlerts = { viewModel.v2.clearSecurityAlerts() },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.APP_UPDATES) {
                                            AppUpdatesScreen(
                                                preferences = preferences,
                                                isOnline = isOnline,
                                                checkState = updateCheckState,
                                                downloadState = updateDownloadState,
                                                updaterSettings = updaterSettings,
                                                canInstallPackages = canInstallPackages,
                                                installStatusMessage = installStatusMessage,
                                                onRefreshPermission = { viewModel.updater.refreshInstallPermissionStatus() },
                                                onCheckForUpdates = {
                                                    viewModel.updater.checkForUpdates(
                                                        repoSlug = preferences.githubReleaseRepo,
                                                        isOnline = isOnline,
                                                        isAutoCheck = false
                                                    )
                                                },
                                                onStartDownload = { viewModel.updater.startDownload(it) },
                                                onCancelDownload = { viewModel.updater.cancelDownload() },
                                                onRetryDownload = { viewModel.updater.retryLastDownload() },
                                                onIgnoreOptionalUpdate = { viewModel.updater.ignoreOptionalUpdate(it) },
                                                onClearIgnoredUpdate = { viewModel.updater.clearIgnoredUpdate() },
                                                onToggleAutoCheck = { viewModel.updater.setAutoCheckEnabled(it) },
                                                onToggleAutoDownload = { viewModel.updater.setAutoDownloadEnabled(it) },
                                                onInstallVerifiedApk = { launch ->
                                                    viewModel.updater.prepareAndLaunchInstall(launch)
                                                },
                                                onDismissStatusMessage = { viewModel.updater.clearInstallStatusMessage() },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.WHATS_NEW) {
                                            WhatsNewV2Screen(
                                                preferences = preferences,
                                                onOpenAi = { navigateToMainTab(NoorixMainTab.NOORIX_AI) },
                                                onOpenDailyTasks = { navigateToDestination(NoorixRoutes.DAILY_TASKS) },
                                                onOpenMemorization = { navigateToDestination(NoorixRoutes.MEMORIZATION) },
                                                onOpenGames = { navigateToDestination(NoorixRoutes.QURAN_GAMES) },
                                                onOpenSecurity = { navigateToDestination(NoorixRoutes.SECURITY) },
                                                onOpenApkDownload = { navigateToDestination(NoorixRoutes.APK_DOWNLOAD) },
                                                onOpenAppUpdates = { navigateToDestination(NoorixRoutes.APP_UPDATES) },
                                                onOpenNoorixCenter = { navigateToDestination(NoorixRoutes.NOORIX_CENTER) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.APK_DOWNLOAD) {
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
                                                onNavigateToHome = { navigateToMainTab(NoorixMainTab.HOME) },
                                                onNavigateToPrayers = { navigateToDestination(NoorixRoutes.PRAYERS) },
                                                onTestAdhanPreview = { viewModel.playTestAdhan() },
                                                onNavigateToQibla = { navigateToDestination(NoorixRoutes.QIBLA) },
                                                onNavigateToQuran = { navigateToDestination(NoorixRoutes.QURAN) },
                                                onNavigateToAdhkar = { navigateToDestination(NoorixRoutes.ADHKAR) }
                                            )
                                        }

                                        // --- NOORIX v4.0 ECOSYSTEM SCREENS ---
                                        composable(NoorixRoutes.ISLAMIC_LIFE) {
                                            DailyIslamicLifeScreen(
                                                preferences = preferences,
                                                todayPrayersCount = todayCheckedPrayers.size,
                                                adhkarCompletedCount = adhkarCompletedCount,
                                                adhkarTotalCount = adhkarTotalCount,
                                                quranTracker = quranTracker,
                                                khatmahPercent = khatmahPercent,
                                                dailyTasksPercent = dailyTasksSnapshot.todayCompletionPercent(),
                                                streakDays = dailyTasksSnapshot.currentStreakDays(),
                                                onOpenPrayers = { navigateToDestination(NoorixRoutes.PRAYERS) },
                                                onOpenQuran = { navigateToDestination(NoorixRoutes.QURAN) },
                                                onOpenAdhkar = { navigateToDestination(NoorixRoutes.ADHKAR) },
                                                onOpenRamadanEvents = { navigateToDestination(NoorixRoutes.RAMADAN_EVENTS) },
                                                onOpenZakatCharity = { navigateToDestination(NoorixRoutes.ZAKAT_CHARITY) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.RAMADAN_EVENTS) {
                                            RamadanEventsScreen(
                                                preferences = preferences,
                                                schedule = currentSchedule,
                                                cloudAiConfig = cloudAiConfig,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.ZAKAT_CHARITY) {
                                            ZakatAndCharityScreen(
                                                preferences = preferences,
                                                zakatSettings = zakatSettings,
                                                lastResult = lastZakatResult,
                                                sadaqahEntries = sadaqahEntries,
                                                onComputeZakat = { viewModel.v4.computeZakat(it) },
                                                onUpdateCurrency = { viewModel.v4.updateZakatCurrency(it) },
                                                onAddSadaqah = { amount, cat, note ->
                                                    viewModel.v4.addSadaqahEntry(amount, cat, note, isArabic)
                                                },
                                                onDeleteSadaqah = { viewModel.v4.deleteSadaqahEntry(it) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.HADITH_SUNNAH) {
                                            HadithSunnahScreen(
                                                preferences = preferences,
                                                favoriteIds = hadithFavorites,
                                                onToggleFavorite = { viewModel.v4.toggleHadithFavorite(it) },
                                                onSpeakText = { label, text, lang ->
                                                    viewModel.speakWithGeminiTts(label, text, lang)
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.ISLAMIC_LIBRARY) {
                                            IslamicLibraryScreen(
                                                preferences = preferences,
                                                libraryProgress = libraryProgress,
                                                onMarkArticleRead = { viewModel.v4.markArticleRead(it) },
                                                onToggleArticleBookmark = { viewModel.v4.toggleArticleBookmark(it) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.ISLAMIC_ACADEMY) {
                                            IslamicAcademyScreen(
                                                preferences = preferences,
                                                academyProgress = academyProgress,
                                                onSubmitLessonQuiz = { course, lessonId, selectedIdx ->
                                                    viewModel.v4.submitAcademyLessonQuiz(course, lessonId, selectedIdx)
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.COMMUNITY) {
                                            key(authState.uid) {
                                                NoorixCommunityScreen(
                                                    preferences = preferences,
                                                    authState = authState,
                                                    cloudAiConfig = cloudAiConfig,
                                                    posts = communityPosts,
                                                    likedPostIds = likedPostIds,
                                                    activePostComments = activePostComments,
                                                    statusMessage = communityMessage,
                                                    onSignIn = { actCtx ->
                                                        viewModel.v4.signInWithGoogle(
                                                            activityContext = actCtx,
                                                            isArabic = isArabic,
                                                            preferredLanguageCode = preferences.language.code,
                                                            khatmahPct = khatmahPercent,
                                                            totalXp = gamesProgress.totalPoints,
                                                            streakDays = dailyTasksSnapshot.currentStreakDays()
                                                        )
                                                    },
                                                    onCreatePost = { cat, title, body ->
                                                        viewModel.v4.createCommunityPost(cat, title, body, isArabic)
                                                    },
                                                    onDeleteOwnPost = { viewModel.v4.deleteOwnCommunityPost(it) },
                                                    onToggleLike = { viewModel.v4.toggleLikePost(it) },
                                                    onLoadComments = { viewModel.v4.loadCommentsForPost(it) },
                                                    onAddComment = { postId, body ->
                                                        viewModel.v4.addCommentToPost(postId, body, isArabic)
                                                    },
                                                    onReportPost = { postId, reason ->
                                                        viewModel.v4.reportPost(postId, reason, isArabic)
                                                    },
                                                    onClearMessage = { viewModel.v4.clearCommunityMessage() },
                                                    onBack = { navController.popBackStack() }
                                                )
                                            }
                                        }

                                        composable(NoorixRoutes.PROFILE) {
                                            key(authState.uid) {
                                                UserProfileScreen(
                                                    preferences = preferences,
                                                    authState = authState,
                                                    isAdminVerified = isAdminVerified,
                                                    khatmahPercent = khatmahPercent,
                                                    totalXp = gamesProgress.totalPoints,
                                                    streakDays = dailyTasksSnapshot.currentStreakDays(),
                                                    certificatesCount = academyProgress.certificates.size,
                                                    statusMessage = profileStatusMessage,
                                                    onSignIn = { actCtx ->
                                                        viewModel.v4.signInWithGoogle(
                                                            activityContext = actCtx,
                                                            isArabic = isArabic,
                                                            preferredLanguageCode = preferences.language.code,
                                                            khatmahPct = khatmahPercent,
                                                            totalXp = gamesProgress.totalPoints,
                                                            streakDays = dailyTasksSnapshot.currentStreakDays()
                                                        )
                                                    },
                                                    onSignOut = { viewModel.v4.signOut() },
                                                    onSyncNow = {
                                                        viewModel.v4.syncProfileAndDailyLifeNow(
                                                            isArabic = isArabic,
                                                            preferredLanguageCode = preferences.language.code,
                                                            khatmahPct = khatmahPercent,
                                                            totalXp = gamesProgress.totalPoints,
                                                            streakDays = dailyTasksSnapshot.currentStreakDays(),
                                                            adhkarCompletedCount = adhkarCompletedCount,
                                                            quranPagesRead = quranTracker.pagesReadToday
                                                        )
                                                    },
                                                    onExportBackupJson = {
                                                        viewModel.v4.exportBackupJson(
                                                            khatmahPct = khatmahPercent,
                                                            totalXp = gamesProgress.totalPoints,
                                                            streakDays = dailyTasksSnapshot.currentStreakDays()
                                                        )
                                                    },
                                                    onDeleteAllAccountAndLocalData = {
                                                        viewModel.clearAllLocalAndCloudAccountData(isArabic)
                                                    },
                                                    onClearStatus = { viewModel.v4.clearProfileStatus() },
                                                    onOpenAdminPanel = { navigateToDestination(NoorixRoutes.ADMIN_PANEL) },
                                                    onBack = { navController.popBackStack() }
                                                )
                                            }
                                        }

                                        composable(NoorixRoutes.SMART_NOTIFICATIONS) {
                                            SmartNotificationsScreen(
                                                preferences = preferences,
                                                settings = smartNotifications,
                                                onUpdateSettings = { next ->
                                                    viewModel.v4.updateSmartNotifications(
                                                        next = next,
                                                        language = preferences.language,
                                                        dailyTasksReminderEnabled = dailyTasksSnapshot.reminderEnabled,
                                                        dailyTasksHour = dailyTasksSnapshot.reminderHour,
                                                        dailyTasksMinute = dailyTasksSnapshot.reminderMinute,
                                                        encouragingEnabled = encouragingRemindersEnabled
                                                    )
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.ADMIN_PANEL) {
                                            key(authState.uid) {
                                                AdminControlPanelV4Screen(
                                                    preferences = preferences,
                                                    isAdminVerified = isAdminVerified,
                                                    adminState = adminState,
                                                    cloudAiConfig = cloudAiConfig,
                                                    onRefresh = { viewModel.v4.loadAdminDashboard() },
                                                    onToggleUserBan = { uid, role, nextBanned ->
                                                        viewModel.v4.adminToggleUserBan(uid, role, nextBanned)
                                                    },
                                                    onSetUserRole = { uid, nextRole, banned ->
                                                        viewModel.v4.adminSetUserRole(uid, nextRole, banned)
                                                    },
                                                    onSaveAiConfig = { cfg ->
                                                        viewModel.v4.adminSaveAiConfig(cfg, isArabic)
                                                    },
                                                    onPublishRelease = { vName, vCode, tAr, tEn, nAr, nEn, url, mandatory ->
                                                        viewModel.v4.adminPublishRelease(
                                                            vName, vCode, tAr, tEn, nAr, nEn, url, mandatory, isArabic
                                                        )
                                                    },
                                                    onResolveReport = { rId, postId, hide, dismiss ->
                                                        viewModel.v4.adminResolveReport(rId, postId, hide, dismiss)
                                                    },
                                                    onSetPostStatus = { postId, status ->
                                                        viewModel.v4.adminSetPostStatus(postId, status)
                                                    },
                                                    onBack = { navController.popBackStack() }
                                                )
                                            }
                                        }

                                        // --- NOORIX V5.0 AI QURAN & MEMORIZATION COACH SCREENS ---
                                        composable(NoorixRoutes.QURAN_COACH) {
                                            QuranCoachScreen(
                                                preferences = preferences,
                                                liveState = coachLiveState,
                                                speechState = coachSpeechState,
                                                privacyConsent = coachPrivacyConsent,
                                                recordingState = recordingState,
                                                onSelectSurah = { viewModel.quranCoach.selectCoachSurah(it, 1, null, isOnline, isArabic) },
                                                onSetAyahRange = { s, e -> viewModel.quranCoach.setCoachAyahRange(s, e) },
                                                onStartLiveTracking = { viewModel.quranCoach.startLiveTracking(isArabic) },
                                                onPauseLiveTracking = { viewModel.quranCoach.pauseLiveTracking() },
                                                onResumeLiveTracking = { viewModel.quranCoach.resumeLiveTracking(isArabic) },
                                                onStopAndSaveSession = { path -> viewModel.quranCoach.stopLiveTrackingAndSaveSession(isArabic, path) },
                                                onStartPrivateRecording = { viewModel.v2.startPrivateRecording(isArabic) },
                                                onStopPrivateRecording = { viewModel.v2.stopPrivateRecording() },
                                                onSubmitManualTranscript = { text ->
                                                    viewModel.quranCoach.processLiveTranscript(text, isArabic = isArabic, recordStatsOnFinal = true)
                                                },
                                                onSetConfidenceThreshold = { viewModel.quranCoach.setConfidenceThreshold(it) },
                                                onToggleSmartMemorization = { viewModel.quranCoach.setSmartMemorizationMode(it) },
                                                onSetHideMode = { viewModel.quranCoach.setHideMode(it) },
                                                onSetHidePercentage = { viewModel.quranCoach.setHidePercentage(it) },
                                                onToggleManualHideToken = { viewModel.quranCoach.toggleManualHideToken(it) },
                                                onRevealHint = { viewModel.quranCoach.revealHintForToken(it) },
                                                onRevealNextWord = { viewModel.quranCoach.revealNextWord() },
                                                onRevealNextAyah = { viewModel.quranCoach.revealNextAyah() },
                                                onRevealAll = { viewModel.quranCoach.revealAllHiddenWords() },
                                                onReshuffleHidden = { viewModel.quranCoach.reshuffleHiddenWords() },
                                                onMarkRangeMemorized = { summary, s, e -> viewModel.quranCoach.markAyahsMemorized(summary, s, e) },
                                                onToggleAudioConsent = { viewModel.quranCoach.setSaveMistakeAudioConsent(it) },
                                                onToggleAiCoachConsent = { viewModel.quranCoach.setAllowAiCoachContextConsent(it) },
                                                onOpenExams = { navigateToDestination(NoorixRoutes.QURAN_EXAMS) },
                                                onOpenVoiceSearch = { navigateToDestination(NoorixRoutes.VOICE_QURAN_SEARCH) },
                                                onOpenGoals = { navigateToDestination(NoorixRoutes.QURAN_GOALS_ANALYTICS) },
                                                onOpenMistakeHistory = { navigateToDestination(NoorixRoutes.MISTAKE_HISTORY) },
                                                onOpenTajweedCoach = { navigateToDestination(NoorixRoutes.TAJWEED_COACH) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.QURAN_EXAMS) {
                                            QuranExamsScreen(
                                                preferences = preferences,
                                                availableSurahs = coachLiveState.availableSurahs,
                                                activeExam = coachActiveExam,
                                                lastResult = coachLastExamResult,
                                                examHistory = coachExamHistory,
                                                onStartExam = { type, sNum, juz, sAyah, eAyah ->
                                                    viewModel.quranCoach.startExam(type, sNum, juz, sAyah, eAyah)
                                                },
                                                onSubmitExamResponse = { text ->
                                                    viewModel.quranCoach.submitExamResponse(text, isArabic = isArabic)
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.VOICE_QURAN_SEARCH) {
                                            VoiceQuranSearchScreen(
                                                preferences = preferences,
                                                searchState = coachVoiceSearch,
                                                speechState = coachSpeechState,
                                                onQueryChange = { viewModel.quranCoach.searchQuranByVoiceOrText(it, isOnline, isArabic) },
                                                onStartVoiceSearch = { viewModel.quranCoach.startVoiceSearchListening(isOnline, isArabic) },
                                                onStopVoiceSearch = { viewModel.quranCoach.stopVoiceSearchListening() },
                                                onOpenInReader = { sNum ->
                                                    navigateToDestination(NoorixRoutes.QURAN)
                                                    viewModel.openSurah(sNum)
                                                },
                                                onPracticeInCoach = { sNum, aNum ->
                                                    viewModel.quranCoach.selectCoachSurah(sNum, aNum, aNum + 2, isOnline, isArabic)
                                                    navigateToDestination(NoorixRoutes.QURAN_COACH)
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.QURAN_GOALS_ANALYTICS) {
                                            QuranGoalsAnalyticsScreen(
                                                preferences = preferences,
                                                goals = coachGoals,
                                                availableSurahs = coachLiveState.availableSurahs,
                                                privacyConsent = coachPrivacyConsent,
                                                aiRevisionPlanText = coachAiRevisionPlan,
                                                isLoadingAiPlan = coachIsLoadingPlan,
                                                onUpdateTargets = { d, w -> viewModel.quranCoach.updateDailyAndWeeklyTargets(d, w) },
                                                onToggleSurahGoal = { viewModel.quranCoach.toggleTargetSurahGoal(it) },
                                                onToggleJuzGoal = { viewModel.quranCoach.toggleTargetJuzGoal(it) },
                                                onAddCustomPlan = { title, s, start, end, daily ->
                                                    viewModel.quranCoach.addCustomMemorizationPlan(title, s, start, end, daily)
                                                },
                                                onRequestAiPlan = { viewModel.quranCoach.generateAiRevisionPlan(isOnline, isArabic) },
                                                onToggleAiConsent = { viewModel.quranCoach.setAllowAiCoachContextConsent(it) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.MISTAKE_HISTORY) {
                                            MistakeHistoryScreen(
                                                preferences = preferences,
                                                mistakes = coachMistakes,
                                                onPracticeMistake = { entry ->
                                                    viewModel.quranCoach.markMistakePracticed(entry.id)
                                                    viewModel.quranCoach.selectCoachSurah(entry.surahNumber, entry.ayahNumber, entry.ayahNumber + 1, isOnline, isArabic)
                                                    navigateToDestination(NoorixRoutes.QURAN_COACH)
                                                },
                                                onDeleteMistake = { viewModel.quranCoach.deleteMistakeEntry(it) },
                                                onClearAllMistakes = { viewModel.quranCoach.clearAllMistakes() },
                                                onPlayMistakeAudio = { path ->
                                                    val f = File(path)
                                                    if (f.exists()) {
                                                        viewModel.audioPlayer.playUrl(
                                                            url = "",
                                                            kind = AudioSourceKind.QURAN,
                                                            title = if (isArabic) "مراجعة تسجيل خطأ" else "Mistake Replay",
                                                            subtitle = "NOORIX V5.0",
                                                            volume = preferences.adhanVolume,
                                                            isMuted = false,
                                                            repeat = false,
                                                            localFile = f
                                                        )
                                                    }
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(NoorixRoutes.TAJWEED_COACH) {
                                            TajweedCoachScreen(
                                                preferences = preferences,
                                                availableSurahs = coachLiveState.availableSurahs,
                                                tajweedState = coachTajweed,
                                                privacyConsent = coachPrivacyConsent,
                                                onSelectSurahAyah = { s, a -> viewModel.quranCoach.selectTajweedAyah(s, a) },
                                                onPlayReciterAyah = { detail, idx -> viewModel.playAyah(detail, idx) },
                                                onToggleAiConsent = { viewModel.quranCoach.setAllowAiCoachContextConsent(it) },
                                                onRequestAiTajweedExplanation = { viewModel.quranCoach.requestAiTajweedExplanation(isOnline, isArabic) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Full-Screen Mosque Adhan Screen Overlay (NOORIX PRAYER MODE)
                    FullScreenAdhanOverlay(
                        adhanState = fullScreenAdhanState,
                        preferences = preferences,
                        audioState = audioState,
                        proMaxSettings = prayerProMaxSettings,
                        serviceAdhanState = serviceAdhanState,
                        onSetVolume = { viewModel.setAdhanVolume(it) },
                        onSetMuted = { viewModel.setAdhanMuted(it) },
                        onStopAdhan = { viewModel.stopAdhanPlayback() },
                        onDismiss = { viewModel.dismissAdhanScreen() },
                        onNavigateToQuran = { navigateToDestination(NoorixRoutes.QURAN) },
                        onNavigateToQibla = { navigateToDestination(NoorixRoutes.QIBLA) }
                    )

                    // Startup Animated Splash Screen
                    NoorixSplashOverlay(
                        visible = splashVisible,
                        isArabic = isArabic,
                        onDismiss = { splashVisible = false }
                    )

                    if (!splashVisible && !authState.isSignedIn && !signInNoteSeen) {
                        AlertDialog(
                            onDismissRequest = { viewModel.markSignInNoteSeen() },
                            title = {
                                Text(if (isArabic) "حساب نوريكس" else "Noorix account")
                            },
                            text = {
                                Text(
                                    if (isArabic) {
                                        "يمكنك استخدام نوريكس بدون حساب. سجّل الدخول بجوجل فقط إذا أردت حفظ تلاواتك وتقدّمك."
                                    } else {
                                        "You can use Noorix without an account. Sign in with Google only if you want your recitations and progress saved."
                                    }
                                )
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        viewModel.markSignInNoteSeen()
                                        signInNoteScope.launch {
                                            runCatching {
                                                viewModel.v4.authController.signInWithGoogle(context, isArabic)
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("sign_in_note_google_button")
                                ) {
                                    Text(if (isArabic) "تسجيل الدخول بجوجل" else "Sign in with Google")
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = { viewModel.markSignInNoteSeen() },
                                    modifier = Modifier.testTag("sign_in_note_later_button")
                                ) {
                                    Text(if (isArabic) "لاحقاً" else "Later")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
