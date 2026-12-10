package com.example

import android.app.Application
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.core.app.ApplicationProvider
import com.example.ai.NoorixAiAssistant
import com.example.data.model.AdhkarCategory
import com.example.data.model.PrayerName
import com.example.data.model.PrayerSchedule
import com.example.data.model.PrayerTimeEntry
import com.example.data.repository.HadithBook
import com.example.data.repository.HadithSunnahRepository
import com.example.data.repository.IslamicEventsAndZakatCalculator
import com.example.data.repository.IslamicLibraryRepository
import com.example.data.repository.LibraryCategory
import com.example.data.repository.NoorixRepository
import com.example.data.repository.SadaqahLogEntry
import com.example.data.repository.SmartNotificationSettings
import com.example.data.repository.V4PersistenceStore
import com.example.data.repository.ZakatCalculationInput
import com.example.notifications.PrayerNotificationScheduler
import com.example.ui.navigation.NoorixAppShell
import com.example.ui.navigation.NoorixMainTab
import com.example.ui.navigation.NoorixRoutes
import com.example.ui.viewmodel.NoorixViewModel
import com.example.ui.viewmodel.QuranGameType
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
class NoorixV4EcosystemTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun zakatCalculatorComputesGoldSilverNisabAndHawlAccurately() {
        // Above 85g gold nisab (85 * 3900 = 331,500) -> 2.5% due
        val resDue = IslamicEventsAndZakatCalculator.calculateZakat(
            ZakatCalculationInput(
                cashAndSavings = 400_000.0,
                goldGrams = 10.0,
                silverGrams = 0.0,
                investmentsAndGoods = 0.0,
                shortTermDebts = 39_000.0,
                goldPricePerGram = 3900.0,
                silverPricePerGram = 52.0,
                useSilverNisabStandard = false,
                hawlCompleted = true
            )
        )
        assertTrue(resDue.isNisabMet)
        assertTrue(resDue.isZakatDue)
        assertEquals(400_000.0, resDue.netZakatableWealth, 0.01)
        assertEquals(10_000.0, resDue.zakatAmountDue, 0.01)

        // Below nisab -> 0 due
        val resBelow = IslamicEventsAndZakatCalculator.calculateZakat(
            ZakatCalculationInput(
                cashAndSavings = 5_000.0,
                goldPricePerGram = 3900.0,
                silverPricePerGram = 52.0,
                hawlCompleted = true
            )
        )
        assertFalse(resBelow.isNisabMet)
        assertFalse(resBelow.isZakatDue)
        assertEquals(0.0, resBelow.zakatAmountDue, 0.001)

        // Hawl not completed -> 0 due even if above nisab
        val resNoHawl = IslamicEventsAndZakatCalculator.calculateZakat(
            ZakatCalculationInput(
                cashAndSavings = 500_000.0,
                goldPricePerGram = 3900.0,
                hawlCompleted = false
            )
        )
        assertTrue(resNoHawl.isNisabMet)
        assertFalse(resNoHawl.isZakatDue)
        assertEquals(0.0, resNoHawl.zakatAmountDue, 0.001)
    }

    @Test
    fun hijriEventsAndSuhoorIftarWorkOffline() {
        val snap = IslamicEventsAndZakatCalculator.currentHijriSnapshot()
        assertTrue(snap.monthOneBased in 1..12)
        assertTrue(snap.day in 1..30)
        val events = IslamicEventsAndZakatCalculator.buildUpcomingEvents()
        assertTrue(events.size >= 5)

        val schedule = PrayerSchedule(
            locationLabel = "Cairo, Egypt",
            latitude = 30.0444,
            longitude = 31.2357,
            calculationMethodId = 5,
            gregorianDate = "2026-03-01",
            hijriDateEn = "11 Ramadan 1447",
            hijriDateAr = "١١ رمضان ١٤٤٧",
            entries = listOf(
                PrayerTimeEntry(PrayerName.FAJR, "04:55", "4:55 AM", 0L),
                PrayerTimeEntry(PrayerName.DHUHR, "12:08", "12:08 PM", 0L),
                PrayerTimeEntry(PrayerName.ASR, "15:25", "3:25 PM", 0L),
                PrayerTimeEntry(PrayerName.MAGHRIB, "17:54", "5:54 PM", 0L),
                PrayerTimeEntry(PrayerName.ISHA, "19:11", "7:11 PM", 0L)
            )
        )
        val (suhoor, iftar) = IslamicEventsAndZakatCalculator.getSuhoorAndIftarTimes(schedule)
        assertEquals("4:55 AM", suhoor)
        assertEquals("5:54 PM", iftar)
    }

    @Test
    fun sixBooksHadithLibraryAndAcademyArePopulated() {
        assertEquals(6, HadithBook.entries.size)
        val representedBooks = HadithSunnahRepository.allHadiths.map { it.book }.toSet()
        assertEquals(HadithBook.entries.toSet(), representedBooks)
        val daily = HadithSunnahRepository.getHadithOfTheDay(15)
        assertTrue(daily.arabicText.isNotBlank())
        assertTrue(HadithSunnahRepository.filter("النيات", null, null).isNotEmpty())

        assertEquals(10, LibraryCategory.entries.size)
        assertTrue(IslamicLibraryRepository.articles.isNotEmpty())
        assertTrue(IslamicLibraryRepository.academyCourses.isNotEmpty())

        val firstCourse = IslamicLibraryRepository.academyCourses.first()
        val cert = IslamicLibraryRepository.createUnofficialCertificate(
            course = firstCourse,
            learnerName = "Omar",
            scorePct = 100,
            issuedDateKey = "2026-11-29"
        )
        assertEquals(firstCourse.id, cert.courseId)
        assertEquals(100, cert.scorePct)
    }

    @Test
    fun v4ModelsTenGamesExpandedAdhkarDstJuzQuietHoursAndPersistenceWork() {
        assertEquals(10, QuranGameType.entries.size)
        assertTrue(AdhkarCategory.entries.containsAll(
            listOf(
                AdhkarCategory.TRAVEL,
                AdhkarCategory.FOOD,
                AdhkarCategory.PRAYER_MISC,
                AdhkarCategory.GENERAL
            )
        ))
        assertTrue(NoorixAiAssistant.DEFAULT_MODEL in NoorixAiAssistant.SUPPORTED_MODELS)
        assertTrue(NoorixAiAssistant.FAST_LITE_MODEL in NoorixAiAssistant.SUPPORTED_MODELS)

        // Juz calculation
        assertEquals(1, NoorixRepository.computeJuzForSurah(1))
        assertEquals(30, NoorixRepository.computeJuzForSurah(114))

        // DST +1h shift
        val baseEntries = listOf(
            PrayerTimeEntry(PrayerName.FAJR, "04:30", "4:30 AM", 1000L),
            PrayerTimeEntry(PrayerName.MAGHRIB, "18:00", "6:00 PM", 2000L)
        )
        val shifted = NoorixRepository.shiftTimeEntriesByHours(baseEntries, 1)
        assertEquals("05:30", shifted[0].time24)
        assertEquals("19:00", shifted[1].time24)

        // DND overnight quiet hours (22..05)
        assertTrue(PrayerNotificationScheduler.isWithinQuietHours(23, 22, 5))
        assertTrue(PrayerNotificationScheduler.isWithinQuietHours(3, 22, 5))
        assertFalse(PrayerNotificationScheduler.isWithinQuietHours(12, 22, 5))

        // Persistence roundtrip + backup JSON
        val app = ApplicationProvider.getApplicationContext<Application>()
        val store = V4PersistenceStore(app)
        store.clearAllV4LocalData()
        store.savePrayerCheckIns(mapOf("2026-11-29" to setOf("fajr", "dhuhr")))
        assertEquals(setOf("fajr", "dhuhr"), store.loadPrayerCheckIns()["2026-11-29"])

        store.saveSadaqahEntries(
            listOf(SadaqahLogEntry("s1", 150.0, "EGP", "Feed the poor", "2026-11-29"))
        )
        assertEquals(1, store.loadSadaqahEntries().size)

        store.saveSmartNotificationSettings(SmartNotificationSettings(dndEnabled = true, dndStartHour = 23, dndEndHour = 6))
        assertTrue(store.loadSmartNotificationSettings().dndEnabled)

        val backupJson = store.exportBackupJson("Noorix Tester", khatmahPct = 42, totalXp = 320, streakDays = 5)
        assertTrue(backupJson.contains("Noorix Tester"))
        assertTrue(backupJson.contains("Feed the poor"))
        store.clearAllV4LocalData()
    }

    @Test
    fun v4RoutesResolveToCorrectTabsAndNavigateCleanly() {
        assertEquals(NoorixMainTab.HOME, NoorixRoutes.resolveActiveTab(NoorixRoutes.ISLAMIC_LIFE))
        assertEquals(NoorixMainTab.HOME, NoorixRoutes.resolveActiveTab(NoorixRoutes.COMMUNITY))
        assertEquals(NoorixMainTab.WORSHIP, NoorixRoutes.resolveActiveTab(NoorixRoutes.RAMADAN_EVENTS))
        assertEquals(NoorixMainTab.WORSHIP, NoorixRoutes.resolveActiveTab(NoorixRoutes.ZAKAT_CHARITY))
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.HADITH_SUNNAH))
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.ISLAMIC_LIBRARY))
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.ISLAMIC_ACADEMY))
        assertEquals(NoorixMainTab.SETTINGS, NoorixRoutes.resolveActiveTab(NoorixRoutes.PROFILE))
        assertEquals(NoorixMainTab.SETTINGS, NoorixRoutes.resolveActiveTab(NoorixRoutes.SMART_NOTIFICATIONS))
        assertEquals(NoorixMainTab.SETTINGS, NoorixRoutes.resolveActiveTab(NoorixRoutes.ADMIN_PANEL))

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
                showAnimatedSplash = false
            )
        }
        composeRule.waitForIdle()

        // Navigate Worship -> Zakat & Charity -> Back
        composeRule.onNodeWithTag("nav_tab_worship").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("worship_hub_list").performScrollToIndex(9)
        composeRule.onNodeWithTag("worship_card_zakat_charity").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("zakat_charity_screen_list").assertIsDisplayed()

        // Navigate Learning -> Hadith & Sunnah -> Library -> Academy
        composeRule.onNodeWithTag("nav_tab_learning").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learning_hub_list").performScrollToIndex(8)
        composeRule.onNodeWithTag("learning_card_hadith_sunnah").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hadith_sunnah_list").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_learning").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learning_hub_list").performScrollToIndex(9)
        composeRule.onNodeWithTag("learning_card_islamic_library").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("islamic_library_list").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_learning").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learning_hub_list").performScrollToIndex(10)
        composeRule.onNodeWithTag("learning_card_islamic_academy").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("islamic_academy_list").assertIsDisplayed()

        // Navigate Settings -> Profile (shows optional Google Sign-In CTA) -> Smart Notifications -> Community
        composeRule.onNodeWithTag("nav_tab_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen_list").performScrollToIndex(10)
        composeRule.onNodeWithTag("settings_profile_card").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("profile_signin_button").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_back_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_screen_list").performScrollToIndex(11)
        composeRule.onNodeWithTag("settings_smart_notifications_card").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("smart_notif_dnd_switch").assertIsDisplayed()
        composeRule.onNodeWithTag("smart_notif_back_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_screen_list").performScrollToIndex(12)
        composeRule.onNodeWithTag("settings_community_card").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("community_signin_button").assertIsDisplayed()
    }

    @Test
    fun adhanSoundManagementModuleAllowsPreviewAndSelection() {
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
                showAnimatedSplash = false
            )
        }
        composeRule.waitForIdle()

        // Open Adhan Sound Manager from Worship Hub
        composeRule.onNodeWithTag("nav_tab_worship").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("worship_card_adhan").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("adhan_sound_settings_list").assertIsDisplayed()
        composeRule.onNodeWithTag("adhan_sound_active_card").assertIsDisplayed()

        // Scroll to Alafasy Muezzin card, select it, and trigger preview toggle
        composeRule.onNodeWithTag("adhan_sound_settings_list").performScrollToIndex(5)
        composeRule.onNodeWithTag("adhan_select_button_alafasy").performClick()
        composeRule.waitForIdle()
        assertEquals("alafasy", vm.preferences.value.selectedAdhanVoiceId)

        composeRule.onNodeWithTag("adhan_preview_button_alafasy").performClick()
        composeRule.waitForIdle()
        assertEquals("alafasy", vm.previewingAdhanVoiceId.value)

        // Toggle again stops preview
        composeRule.onNodeWithTag("adhan_preview_button_alafasy").performClick()
        composeRule.waitForIdle()
        assertEquals(null, vm.previewingAdhanVoiceId.value)

        // Scroll to per-prayer toggles card and toggle Fajr Adhan notification
        val initialFajr = vm.preferences.value.prayerAdhanEnabled[PrayerName.FAJR] ?: true
        composeRule.onNodeWithTag("adhan_sound_settings_list").performScrollToIndex(7)
        composeRule.onNodeWithTag("adhan_prayer_toggle_fajr").performClick()
        composeRule.waitForIdle()
        assertEquals(!initialFajr, vm.preferences.value.prayerAdhanEnabled[PrayerName.FAJR])

        // Return and verify entry from Settings also opens Adhan Sound Manager
        composeRule.onNodeWithTag("adhan_sound_settings_list").performScrollToIndex(0)
        composeRule.onNodeWithTag("adhan_sound_back_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("nav_tab_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_screen_list").performScrollToIndex(3)
        composeRule.onNodeWithTag("settings_open_adhan_sound_manager").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("adhan_sound_settings_list").assertIsDisplayed()
    }
}
