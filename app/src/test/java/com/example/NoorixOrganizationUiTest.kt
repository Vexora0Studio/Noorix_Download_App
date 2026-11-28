package com.example

import android.app.Application
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.NoorixSplashOverlay
import com.example.ui.navigation.NoorixAppShell
import com.example.ui.navigation.NoorixMainTab
import com.example.ui.navigation.NoorixRoutes
import com.example.ui.theme.NoorixTheme
import com.example.ui.viewmodel.NoorixViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class NoorixOrganizationUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun launchShell(showSplash: Boolean = false): NoorixViewModel {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = NoorixViewModel(app)
        composeRule.setContent {
            val launcher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) {}
            NoorixAppShell(
                viewModel = vm,
                isLocationGranted = false,
                canScheduleExactAlarms = true,
                onRequestLocation = {},
                onRequestNotificationToggle = {},
                notificationPermissionLauncher = launcher,
                showAnimatedSplash = showSplash
            )
        }
        composeRule.waitForIdle()
        return vm
    }

    @Test
    fun routeResolverMapsAllSubScreensToParentMainTabs() {
        assertEquals(NoorixMainTab.HOME, NoorixRoutes.resolveActiveTab(NoorixRoutes.HOME))
        assertEquals(NoorixMainTab.HOME, NoorixRoutes.resolveActiveTab(NoorixRoutes.NOORIX_CENTER))
        assertEquals(NoorixMainTab.HOME, NoorixRoutes.resolveActiveTab(NoorixRoutes.NOTIFICATIONS))
        assertEquals(NoorixMainTab.WORSHIP, NoorixRoutes.resolveActiveTab(NoorixRoutes.WORSHIP))
        assertEquals(NoorixMainTab.WORSHIP, NoorixRoutes.resolveActiveTab(NoorixRoutes.PRAYERS))
        assertEquals(NoorixMainTab.WORSHIP, NoorixRoutes.resolveActiveTab(NoorixRoutes.QIBLA))
        assertEquals(NoorixMainTab.WORSHIP, NoorixRoutes.resolveActiveTab(NoorixRoutes.QURAN))
        assertEquals(NoorixMainTab.WORSHIP, NoorixRoutes.resolveActiveTab(NoorixRoutes.ADHKAR))
        assertEquals(NoorixMainTab.WORSHIP, NoorixRoutes.resolveActiveTab(NoorixRoutes.TASBEEH))
        assertEquals(NoorixMainTab.WORSHIP, NoorixRoutes.resolveActiveTab(NoorixRoutes.DAILY_TASKS))
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.LEARNING))
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.LEARN_WUDU))
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.LEARN_SALAH))
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.MEMORIZATION))
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.HIDE_WORDS))
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.VOICE_RECITATION))
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.QURAN_GAMES))
        assertEquals(NoorixMainTab.NOORIX_AI, NoorixRoutes.resolveActiveTab(NoorixRoutes.NOORIX_AI))
        assertEquals(NoorixMainTab.SETTINGS, NoorixRoutes.resolveActiveTab(NoorixRoutes.SETTINGS))
        assertEquals(NoorixMainTab.SETTINGS, NoorixRoutes.resolveActiveTab(NoorixRoutes.DOWNLOADS))
        assertEquals(NoorixMainTab.SETTINGS, NoorixRoutes.resolveActiveTab(NoorixRoutes.APP_UPDATES))
        assertEquals(NoorixMainTab.SETTINGS, NoorixRoutes.resolveActiveTab(NoorixRoutes.SECURITY))
        assertEquals(NoorixMainTab.SETTINGS, NoorixRoutes.resolveActiveTab(NoorixRoutes.WHATS_NEW))
    }

    @Test
    fun splashOverlayDisplaysIdentityAndDismissesOnTap() {
        composeRule.setContent {
            var visible by remember { mutableStateOf(true) }
            NoorixTheme(darkTheme = false, isArabic = true) {
                NoorixSplashOverlay(
                    visible = visible,
                    isArabic = true,
                    onDismiss = { visible = false }
                )
            }
        }
        composeRule.onNodeWithTag("noorix_splash_overlay").assertIsDisplayed()
        composeRule.onNodeWithText("رفيقك الإسلامي اليومي").assertIsDisplayed()
        composeRule.onNodeWithTag("noorix_splash_overlay").performClick()
        composeRule.waitForIdle()
        assertEquals(0, composeRule.onAllNodesWithTag("noorix_splash_overlay").fetchSemanticsNodes().size)
    }

    @Test
    fun fiveMainBottomNavigationTabsSwitchScreensCleanly() {
        launchShell()

        // All 5 tabs visible with Arabic labels
        composeRule.onNodeWithTag("nav_tab_home").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_tab_worship").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_tab_learning").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_tab_ai").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_tab_settings").assertIsDisplayed()

        // Home dashboard cards
        composeRule.onNodeWithTag("home_screen_list").assertIsDisplayed()
        composeRule.onNodeWithTag("home_greeting_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_next_prayer_card").assertIsDisplayed()

        // Scroll Home to verify Daily Tasks, Quran Progress, Quick Adhkar, Reminder
        composeRule.onNodeWithTag("home_screen_list").performScrollToIndex(3)
        composeRule.onNodeWithTag("home_daily_tasks_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_screen_list").performScrollToIndex(4)
        composeRule.onNodeWithTag("home_quran_progress_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_screen_list").performScrollToIndex(5)
        composeRule.onNodeWithTag("home_quick_adhkar_card").assertIsDisplayed()
        composeRule.onNodeWithTag("home_screen_list").performScrollToIndex(6)
        composeRule.onNodeWithTag("home_daily_reminder_card").assertIsDisplayed()

        // Switch to Worship
        composeRule.onNodeWithTag("nav_tab_worship").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("worship_hub_list").assertIsDisplayed()

        // Switch to Learning
        composeRule.onNodeWithTag("nav_tab_learning").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learning_hub_list").assertIsDisplayed()

        // Switch to Noorix AI
        composeRule.onNodeWithTag("nav_tab_ai").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ai_clear_chat_button").assertIsDisplayed()

        // Switch to Settings
        composeRule.onNodeWithTag("nav_tab_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen_list").assertIsDisplayed()
    }

    @Test
    fun worshipCardsNavigateAndReturnCleanly() {
        launchShell()

        composeRule.onNodeWithTag("nav_tab_worship").performClick()
        composeRule.waitForIdle()

        // Open Qibla and re-tap Worship tab to return cleanly
        composeRule.onNodeWithTag("worship_hub_list").performScrollToIndex(2)
        composeRule.onNodeWithTag("worship_card_qibla").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("qibla_location_button").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_tab_worship").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("worship_hub_list").assertIsDisplayed()

        // Open Digital Tasbeeh directly from Worship
        composeRule.onNodeWithTag("worship_hub_list").performScrollToIndex(4)
        composeRule.onNodeWithTag("worship_card_tasbeeh").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tasbeeh_tap_button").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_tab_worship").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("worship_hub_list").assertIsDisplayed()

        // Open Daily Tasks & verify task toggle + quick dhikr counter
        composeRule.onNodeWithTag("worship_hub_list").performScrollToIndex(5)
        composeRule.onNodeWithTag("worship_card_daily_tasks").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("daily_tasks_dhikr_counter").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun learningHubOpensAllSixDedicatedScreensAndBackNavigates() {
        launchShell()

        composeRule.onNodeWithTag("nav_tab_learning").performClick()
        composeRule.waitForIdle()

        // 1. Dedicated Wudu Screen
        composeRule.onNodeWithTag("learning_card_wudu").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("wudu_learn_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("wudu_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learning_hub_list").assertIsDisplayed()

        // 2. Dedicated Salah Screen
        composeRule.onNodeWithTag("learning_card_salah").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("salah_learn_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("salah_back_button").performClick()
        composeRule.waitForIdle()

        // 3. Dedicated Quran Memorization Screen
        composeRule.onNodeWithTag("learning_hub_list").performScrollToIndex(3)
        composeRule.onNodeWithTag("learning_card_memorization").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quran_memorization_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("memo_back_button").performClick()
        composeRule.waitForIdle()

        // 4. Dedicated Hide Missing Quran Words Screen
        composeRule.onNodeWithTag("learning_hub_list").performScrollToIndex(4)
        composeRule.onNodeWithTag("learning_card_hide_words").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hide_words_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("memo_back_button").performClick()
        composeRule.waitForIdle()

        // 5. Dedicated Voice Recitation Screen
        composeRule.onNodeWithTag("learning_hub_list").performScrollToIndex(5)
        composeRule.onNodeWithTag("learning_card_voice_recitation").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("voice_recitation_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("memo_back_button").performClick()
        composeRule.waitForIdle()

        // 6. Dedicated Quran 2D Games Screen
        composeRule.onNodeWithTag("learning_hub_list").performScrollToIndex(6)
        composeRule.onNodeWithTag("learning_card_quran_games").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("game_daily_challenge_card").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("game_option_0").assertIsDisplayed()
    }

    @Test
    fun settingsDisplaysAllCategoriesAndOpensSubScreens() {
        launchShell()

        composeRule.onNodeWithTag("nav_tab_settings").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_language_theme_card").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_screen_list").performScrollToIndex(2)
        composeRule.onNodeWithTag("settings_prayer_location_card").assertIsDisplayed()

        composeRule.onNodeWithTag("settings_screen_list").performScrollToIndex(3)
        composeRule.onNodeWithTag("settings_adhan_audio_card").assertIsDisplayed()

        composeRule.onNodeWithTag("settings_screen_list").performScrollToIndex(4)
        composeRule.onNodeWithTag("settings_notifications_card").assertIsDisplayed()

        composeRule.onNodeWithTag("settings_screen_list").performScrollToIndex(5)
        composeRule.onNodeWithTag("settings_downloads_card").assertIsDisplayed()

        composeRule.onNodeWithTag("settings_screen_list").performScrollToIndex(6)
        composeRule.onNodeWithTag("settings_privacy_card").assertIsDisplayed()

        composeRule.onNodeWithTag("settings_screen_list").performScrollToIndex(7)
        composeRule.onNodeWithTag("settings_app_updates_card").assertIsDisplayed()

        composeRule.onNodeWithTag("settings_screen_list").performScrollToIndex(8)
        composeRule.onNodeWithTag("settings_about_card").assertIsDisplayed()
        composeRule.onNodeWithText("NOORIX").assertIsDisplayed()

        // Navigate into App Updates from Settings and back
        composeRule.onNodeWithTag("settings_screen_list").performScrollToIndex(7)
        composeRule.onNodeWithTag("settings_app_updates_card").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("app_updates_installed_card").assertIsDisplayed()
        composeRule.onNodeWithTag("check_updates_button").assertIsDisplayed()
        composeRule.onNodeWithTag("app_updates_back_btn").performClick()
        composeRule.waitForIdle()

        // Navigate into Security & Privacy from Settings
        composeRule.onNodeWithTag("settings_screen_list").performScrollToIndex(6)
        composeRule.onNodeWithTag("settings_privacy_card").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("security_delete_recordings_btn").assertIsDisplayed()
    }

    @Test
    fun v31NoorixCenterNotificationsAiModesAndFiveLevelGamesWork() {
        launchShell()

        // 1. Open In-App Notifications from top header
        composeRule.onNodeWithTag("header_notifications_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("notifications_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("notifications_back_btn").performClick()
        composeRule.waitForIdle()

        // 2. Open Noorix Center from Home chip
        composeRule.onNodeWithTag("home_noorix_center_chip").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("noorix_center_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("noorix_center_back_btn").performClick()
        composeRule.waitForIdle()

        // 3. Verify Noorix AI v3.1 controls (New Chat, Sessions, Response Mode, Vision attach)
        composeRule.onNodeWithTag("nav_tab_ai").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("ai_new_chat_button").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_sessions_button").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_mode_CONCISE").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("ai_attach_image_button").assertIsDisplayed()

        // 4. Verify 5 difficulty levels in Educational Games
        composeRule.onNodeWithTag("nav_tab_learning").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learning_hub_list").performScrollToIndex(6)
        composeRule.onNodeWithTag("learning_card_quran_games").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("game_difficulty_5").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
    }
}
