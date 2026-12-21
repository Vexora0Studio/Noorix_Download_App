package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.hasTestTag
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.test.core.app.ApplicationProvider
import com.example.ai.NoorixAiAssistant
import com.example.audio.AudioPlaybackState
import com.example.data.repository.VerifiedQuranBundle
import com.example.qurancoach.QuranCoachController
import com.example.ui.screens.QuranScreen
import com.example.ui.viewmodel.SurahDetailUiState
import com.example.ui.viewmodel.SurahListUiState
import com.example.data.cloud.CloudAiConfig
import com.example.data.cloud.CloudSyncStatus
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.ArabicFontChoice
import com.example.data.model.DEFAULT_HOME_SECTION_ORDER
import com.example.data.model.OfflineStorageSummary
import com.example.data.model.UserPreferences
import com.example.data.repository.IslamicContentProvider
import com.example.data.repository.NoorixRepository
import com.example.data.repository.PreferencesRepository
import com.example.data.repository.TafsirKnowledgeRepository
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NoorixAiScreen
import com.example.ui.screens.RamadanEventsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.NoorixTheme
import com.example.ui.viewmodel.AdhanPreloadState
import com.example.ui.viewmodel.NoorixViewModel
import com.example.ui.viewmodel.PrayerUiState
import com.example.updater.AppVersionRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class NoorixV70PlatformTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun versionRegistryAndAiDefaultsReflectNoorixV70() {
        val latest = AppVersionRegistry.releases.first()
        assertEquals("7.0", latest.versionName)
        assertEquals(9, latest.versionCode)
        assertEquals("gemini-4-hydrogen", NoorixAiAssistant.DEFAULT_MODEL)
        assertEquals("gemini-3.8-flash", NoorixAiAssistant.FALLBACK_FLASH_MODEL)
        assertEquals("gemini-3.5-flash-lite", NoorixAiAssistant.FAST_LITE_MODEL)
        assertTrue(NoorixAiAssistant.SUPPORTED_MODELS.contains("gemini-4-hydrogen"))
        assertEquals(9, DEFAULT_HOME_SECTION_ORDER.size)
    }

    @Test
    fun quranProMaxRecitersJuzAndTafsirDataAreValid() {
        assertEquals(12, IslamicContentProvider.quranReciters.size)
        assertEquals(30, NoorixRepository.juzRanges.size)
        assertEquals(1, NoorixRepository.juzRanges.first().juzNumber)
        assertEquals(30, NoorixRepository.juzRanges.last().juzNumber)

        val alafasyUrl = NoorixRepository.resolveAyahAudioUrl(
            reciterId = "ar.alafasy",
            surahNumber = 1,
            ayahInSurah = 2,
            globalAyahNumber = 2
        )
        assertEquals("https://cdn.islamic.network/quran/audio/128/ar.alafasy/2.mp3", alafasyUrl)

        val dosariUrl = NoorixRepository.resolveAyahAudioUrl(
            reciterId = "ar.yasseraldossari",
            surahNumber = 2,
            ayahInSurah = 255,
            globalAyahNumber = 262
        )
        assertEquals("https://everyayah.com/data/Yasser_Ad-Dussary_128kbps/002255.mp3", dosariUrl)

        val balushiUrl = NoorixRepository.resolveAyahAudioUrl(
            reciterId = "ar.hazzaalbalushi",
            surahNumber = 18,
            ayahInSurah = 1,
            globalAyahNumber = 2141
        )
        assertEquals("https://server11.mp3quran.net/hazza/018.mp3", balushiUrl)

        val fatihaInsight = TafsirKnowledgeRepository.lookupInsight(1, 1)
        assertTrue(fatihaInsight.reflectionAr.isNotBlank())
        assertTrue(fatihaInsight.childFriendlyEn.isNotBlank())
    }

    @Test
    fun preferencesRepositoryPersistsV7ThemeFontAccessibilityAndModes() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = PreferencesRepository(app)

        repo.setThemeMode(AppThemeMode.DARK)
        repo.setArabicFontChoice(ArabicFontChoice.TAJAWAL)
        repo.setFontScaleMultiplier(1.25f)
        repo.setHighContrastEnabled(true)
        repo.setReduceMotionEnabled(true)
        repo.setLargeButtonsEnabled(true)
        repo.setVisualEffectsEnabled(false)
        repo.setEasyModeEnabled(true)
        repo.setChildModeEnabled(true)
        repo.toggleFavoriteReciter("ar.yasseraldossari")

        val saved = repo.preferencesFlow.first()
        assertEquals(AppThemeMode.DARK, saved.themeMode)
        assertEquals(ArabicFontChoice.TAJAWAL, saved.arabicFontChoice)
        assertEquals(1.25f, saved.fontScaleMultiplier, 0.01f)
        assertTrue(saved.highContrastEnabled)
        assertTrue(saved.reduceMotionEnabled)
        assertTrue(saved.largeButtonsEnabled)
        assertFalse(saved.visualEffectsEnabled)
        assertTrue(saved.easyModeEnabled)
        assertTrue(saved.childModeEnabled)
        assertTrue("ar.yasseraldossari" in saved.favoriteReciterIds)

        repo.setThemeMode(AppThemeMode.LIGHT)
        repo.setEasyModeEnabled(false)
        repo.setChildModeEnabled(false)
    }

    @Test
    fun smartRevisionQueueAdvancesIntervalsAndPersists() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = NoorixViewModel(app)
        vm.v2.markSmartRevisionReviewed(surahNumber = 112, isArabic = false)
        val entry = vm.v2.memoProgress.value.revisionQueue.firstOrNull { it.surahNumber == 112 }
        assertTrue(entry != null)
        assertTrue((entry?.reviewCount ?: 0) >= 1)
        assertTrue((entry?.intervalDays ?: 0) >= 1)
    }

    @Test
    fun homeEasyModeAndRamadanGateRenderProperly() {
        val prefs = UserPreferences(
            language = AppLanguage.ENGLISH,
            easyModeEnabled = true,
            childModeEnabled = true
        )
        composeRule.setContent {
            NoorixTheme(themeMode = AppThemeMode.LIGHT, isArabic = false) {
                HomeScreen(
                    preferences = prefs,
                    isOnline = true,
                    storageSummary = OfflineStorageSummary(),
                    prayerUiState = PrayerUiState.Loading,
                    nextPrayer = null,
                    dailyReminder = IslamicContentProvider.dailyReminders.first(),
                    dailyTasksCompleted = 2,
                    dailyTasksTotal = 5,
                    dailyTasksTodayPercent = 40,
                    dailyStreakDays = 3,
                    cloudAiConfig = CloudAiConfig(ramadanSectionEnabled = true),
                    onNavigateToPrayers = {},
                    onNavigateToQuran = {},
                    onNavigateToAdhkar = {},
                    onNavigateToAfterPrayerAdhkar = {},
                    onNavigateToTasbeeh = {},
                    onNavigateToDownloads = {},
                    onNavigateToDailyTasks = {},
                    onRetryPrayers = {},
                    onSpeakText = { _, _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_easy_mode_list").assertIsDisplayed()
        composeRule.onNodeWithTag("home_easy_mode_list")
            .performScrollToNode(hasTestTag("home_exit_easy_mode_button"))
        composeRule.onNodeWithTag("home_exit_easy_mode_button").assertIsDisplayed()
    }

    @Test
    fun ramadanComingSoonScreenShowsAdminBannerAndComingSoonModules() {
        val prefs = UserPreferences(language = AppLanguage.ENGLISH)
        composeRule.setContent {
            NoorixTheme(themeMode = AppThemeMode.LIGHT, isArabic = false) {
                RamadanEventsScreen(
                    preferences = prefs,
                    schedule = null,
                    cloudAiConfig = CloudAiConfig(
                        ramadanSectionEnabled = true,
                        ramadanBannerMessageEn = "Blessed Ramadan Preparation Live"
                    ),
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ramadan_v7_hero_card").assertIsDisplayed()
        composeRule.onNodeWithTag("ramadan_events_screen_list")
            .performScrollToNode(hasTestTag("ramadan_coming_soon_modules"))
        composeRule.onNodeWithTag("ramadan_coming_soon_modules").assertIsDisplayed()
    }

    @Test
    fun noorixAiDisplaysGemini4HydrogenChipAndSettingsV7Controls() {
        var selectedModel = NoorixAiAssistant.DEFAULT_MODEL
        composeRule.setContent {
            NoorixTheme(themeMode = AppThemeMode.LIGHT, isArabic = false) {
                NoorixAiScreen(
                    preferences = UserPreferences(language = AppLanguage.ENGLISH),
                    isOnline = true,
                    messages = emptyList(),
                    streamingText = "",
                    isLoading = false,
                    errorMessage = null,
                    remainingQuota = 12,
                    selectedModel = selectedModel,
                    onSelectModel = { selectedModel = it },
                    onSendMessage = { _, _ -> },
                    onClearChat = {},
                    onDismissError = {},
                    onSpeakText = { _, _, _ -> },
                    onBack = {},
                    showBackButton = false
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ai_model_4_hydrogen").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_model_38_flash").performClick()
        assertEquals(NoorixAiAssistant.FALLBACK_FLASH_MODEL, selectedModel)
    }

    @Test
    fun settingsScreenDisplaysV7AppearanceAndUxModesCards() {
        composeRule.setContent {
            NoorixTheme(themeMode = AppThemeMode.LIGHT, isArabic = false) {
                SettingsScreen(
                    preferences = UserPreferences(language = AppLanguage.ENGLISH),
                    storageSummary = OfflineStorageSummary(),
                    canScheduleExactAlarms = true,
                    adhanPreloadState = AdhanPreloadState.NotCached,
                    dailyTasksReminderEnabled = false,
                    privateRecordingsCount = 0,
                    aiHistoryCount = 0,
                    locationStatusMessage = null,
                    onSetLanguage = {},
                    onSetDarkTheme = {},
                    cloudSyncStatus = CloudSyncStatus.SYNCED,
                    onSelectMethod = {},
                    onSelectAsrSchool = {},
                    onRequestGpsLocation = {},
                    onSelectCityPreset = {},
                    onSearchCity = { _, _ -> },
                    onSelectAdhanVoice = {},
                    onSetAdhanVolume = {},
                    onSetAdhanMuted = {},
                    onTogglePrayerAdhan = { _, _ -> },
                    onUnlockAndPreloadAdhan = {},
                    onTestAdhan = {},
                    onSelectReciter = {},
                    onTogglePrayerNotifications = {},
                    onRequestExactAlarmPermission = {},
                    onToggleAdhkarReminders = {},
                    onToggleDailyTasksReminder = {},
                    onOpenDownloadCenter = {},
                    onOpenSecurityPrivacy = {},
                    onOpenWhatsNew = {},
                    onOpenApkDownload = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_theme_auto").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_font_tajawal").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_screen_list")
            .performScrollToNode(hasTestTag("settings_v7_modes_card"))
        composeRule.onNodeWithTag("settings_v7_modes_card").assertIsDisplayed()
    }

    @Test
    fun mushafRecitationAndLearningUiWorks() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = NoorixRepository(app)
        val coach = QuranCoachController(app, kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main), repo)
        val fatiha = VerifiedQuranBundle.bundledSurahs.first()

        composeRule.setContent {
            val liveState by coach.liveUiState.collectAsState()
            val speechState by coach.speechState.collectAsState()
            val overlay by coach.readerOverlay.collectAsState()
            NoorixTheme(themeMode = AppThemeMode.DARK, isArabic = true) {
                QuranScreen(
                    preferences = UserPreferences(language = AppLanguage.ARABIC, darkTheme = true),
                    isOnline = true,
                    storageSummary = OfflineStorageSummary(),
                    surahListState = SurahListUiState.Success(VerifiedQuranBundle.bundledSurahs.map { it.summary }),
                    surahDetailState = SurahDetailUiState.Success(fatiha),
                    activeAyahIndex = 0,
                    audioState = AudioPlaybackState(),
                    verseSearchResults = emptyList(),
                    isSearchingVerses = false,
                    onRetrySurahList = {},
                    onOpenSurah = {},
                    onCloseReader = {},
                    onPlayAyah = { _, _ -> },
                    onTogglePlayPause = {},
                    onToggleRepeat = {},
                    onNextSurah = {},
                    onSelectReciter = {},
                    onChangeFontSize = {},
                    onToggleBookmark = { _, _ -> },
                    onSearchVerses = {},
                    onSpeakText = { _, _, _ -> },
                    onOpenDownloadCenter = {},
                    onDownloadSurahAudio = {},
                    onDownloadSurahText = {},
                    readerOverlay = overlay,
                    coachLiveState = liveState,
                    coachSpeechState = speechState,
                    onSyncCoachSurah = { detail, s, e -> coach.syncCoachWithLoadedSurah(detail, s, e) },
                    onToggleCoachSmartHifz = { coach.setSmartMemorizationMode(it) },
                    onSetCoachHidePercentage = { coach.setHidePercentage(it) },
                    onRevealNextCoachWord = { coach.revealNextWord() },
                    onRevealAllCoachWords = { coach.revealAllHiddenWords() },
                    onToggleCoachTokenHidden = { coach.toggleManualHideToken(it) },
                    onSubmitManualCoachTranscript = { text ->
                        coach.processLiveTranscript(
                            transcript = text,
                            isFinalResult = true,
                            isArabic = true,
                            autoIdentifySurah = false,
                            recordStatsOnFinal = true
                        )
                    }
                )
            }
        }
        composeRule.waitForIdle()

        // Verify Tarteel-style Mushaf layout & bottom floating controls
        composeRule.onNodeWithTag("mushaf_reader_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("quran_juz_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("mushaf_mistakes_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("mushaf_accuracy_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("mushaf_live_mic_fab").assertIsDisplayed()

        // Toggle Smart Hifz Eye-Off -> shows Hifz presets strip
        composeRule.onNodeWithTag("mushaf_hide_words_btn").performClick()
        composeRule.waitForIdle()
        assertTrue(coach.liveUiState.value.smartMemorizationMode)
        composeRule.onNodeWithTag("mushaf_hifz_presets_row").assertIsDisplayed()

        // Toggle Tajweed Highlight -> shows Tajweed cues banner
        composeRule.onNodeWithTag("mushaf_highlight_tajweed_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mushaf_tajweed_banner").assertIsDisplayed()

        // Open Learning Tools Dialog & evaluate manual Arabic recitation
        composeRule.onNodeWithTag("mushaf_learning_tools_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mushaf_manual_recite_input")
            .performTextInput("بسم الله الرحمن الرحيم الحمد لله رب العالمين")
        composeRule.onNodeWithTag("mushaf_manual_recite_submit").performClick()
        composeRule.waitForIdle()
        assertTrue(coach.liveUiState.value.alignment.correctCount >= 6)

        // Toggle Book button -> switches to Study & Tafsir Cards, then switch back to Mushaf
        composeRule.onNodeWithTag("mushaf_toggle_study_view_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("study_view_switch_mushaf_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("study_view_switch_mushaf_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mushaf_reader_screen").assertIsDisplayed()
    }
}
