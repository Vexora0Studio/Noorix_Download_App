package com.example

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioPlaybackState
import com.example.audio.OfflineChimeAudioProvider
import com.example.data.model.AppLanguage
import com.example.data.model.OfflineStorageSummary
import com.example.data.model.PrayerName
import com.example.data.model.UserPreferences
import com.example.data.repository.InAppNotificationItem
import com.example.data.repository.InAppNotificationType
import com.example.data.repository.OfflinePrayerCalculator
import com.example.data.repository.PreferencesRepository
import com.example.data.repository.V3PersistenceStore
import com.example.notifications.AdhanPlaybackService
import com.example.notifications.AdhanSoundMode
import com.example.notifications.BootCompletedReceiver
import com.example.notifications.DiagnosticCheckStatus
import com.example.notifications.PrayerHealthDiagnostics
import com.example.notifications.PrayerNotificationReceiver
import com.example.notifications.PrayerNotificationScheduler
import com.example.notifications.PrayerProMaxSettings
import com.example.notifications.PrayerProMaxStore
import com.example.notifications.PrayerRugBackground
import com.example.notifications.ServiceAdhanState
import com.example.ui.navigation.NoorixMainTab
import com.example.ui.navigation.NoorixRoutes
import com.example.ui.screens.AdhanSoundSettingsScreen
import com.example.ui.screens.FullScreenAdhanOverlay
import com.example.ui.screens.InAppNotificationsScreen
import com.example.ui.screens.PrayerHealthScreen
import com.example.ui.theme.NoorixTheme
import com.example.ui.viewmodel.AdhanPreloadState
import com.example.ui.viewmodel.FullScreenAdhanState
import com.example.ui.viewmodel.NoorixViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaPlayer
import org.robolectric.shadows.util.DataSource
import java.util.Calendar
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class NoorixV41PrayerProMaxTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun offlineChimeGeneratesValidWaveFile() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val file = OfflineChimeAudioProvider.ensureShortChimeFile(app)
        assertTrue(file.exists())
        assertTrue(file.length() > 44L)
        assertTrue(OfflineChimeAudioProvider.isValidWaveFile(file))
    }

    @Test
    fun allFivePrayersAndPreRemindersScheduleProperlyAndUseSilentAlertChannel() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val scheduler = PrayerNotificationScheduler(app)
        val proMaxStore = PrayerProMaxStore(app)
        val settings = PrayerProMaxSettings(
            perPrayer = PrayerName.fiveDailyPrayers.associateWith { prayer ->
                com.example.notifications.PerPrayerSettings(
                    adhanEnabled = true,
                    preReminderMinutes = if (prayer == PrayerName.FAJR) 15 else 10,
                    prayerModeEnabled = true
                )
            }
        )
        proMaxStore.saveSettings(settings)

        val schedule = OfflinePrayerCalculator.calculateSchedule(
            latitude = 21.4225,
            longitude = 39.8262,
            locationLabel = "Makkah",
            methodId = 4,
            asrSchoolId = 0
        )

        scheduler.schedulePrayerReminders(
            schedule = schedule,
            enabled = true,
            adhanPerPrayer = PrayerName.fiveDailyPrayers.associateWith { true },
            language = AppLanguage.ARABIC,
            proMaxSettings = settings,
            dstOffsetHours = 0
        )

        assertEquals(5, scheduler.countScheduledPrayerAlarms())

        // Verify silent Adhan alert channel so OS ringtone never overlaps with MediaPlayer
        val channel = manager.getNotificationChannel(PrayerNotificationScheduler.CHANNEL_ADHAN_ALERT)
        assertNotNull(channel)
        assertNull(channel.sound)
        assertTrue(channel.importance >= NotificationManager.IMPORTANCE_HIGH)

        // Verify pre-prayer reminder PendingIntent exists for Fajr
        val preIntent = Intent(app, PrayerNotificationReceiver::class.java).apply {
            action = PrayerNotificationReceiver.ACTION_PRE_PRAYER_REMINDER
        }
        val prePi = PendingIntent.getBroadcast(
            app,
            2100,
            preIntent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        assertNotNull(prePi)
    }

    @Test
    fun tomorrowScheduleCalculatorAdvancesCalendarSafelyWithDst() {
        val base = OfflinePrayerCalculator.calculateSchedule(
            latitude = 30.0444,
            longitude = 31.2357,
            locationLabel = "Cairo",
            methodId = 5,
            asrSchoolId = 0,
            dstOffsetHours = 0
        )
        val tomorrow = OfflinePrayerCalculator.calculateTomorrowSchedule(
            latitude = 30.0444,
            longitude = 31.2357,
            locationLabel = "Cairo",
            methodId = 5,
            asrSchoolId = 0,
            dstOffsetHours = 1
        )
        val todayFajr = base.entries.first { it.prayer == PrayerName.FAJR }.epochMillisToday
        val tomorrowFajr = tomorrow.entries.first { it.prayer == PrayerName.FAJR }.epochMillisToday
        val diffHours = (tomorrowFajr - todayFajr) / (60f * 60f * 1000f)
        // With +1h DST shift on tomorrow vs 0h today, difference is around ~25h
        assertTrue(diffHours in 23.5f..26.5f)
    }

    @Test
    fun bootTimezoneAndDateReceiversRespectDstOffsetHours() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        runBlocking {
            val repo = PreferencesRepository(app)
            repo.setLocation(false, "cairo", "Cairo", 30.0444, 31.2357, 5)
            repo.setDstOffsetHours(1)
            repo.setPrayerNotificationsEnabled(true)
        }

        val receiver = BootCompletedReceiver()
        listOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED
        ).forEach { action ->
            val pending = receiver.onReceive(app, Intent(action))
            assertNotNull(action)
        }
        // Give coroutine a moment to complete disk/alarm scheduling
        Thread.sleep(350)

        val backup = PrayerProMaxStore(app).loadOfflineScheduleBackup()
        assertNotNull(backup)
        val scheduler = PrayerNotificationScheduler(app)
        assertEquals(5, scheduler.countScheduledPrayerAlarms())
    }

    @Test
    fun duplicatePreventionBlocksRepeatedNotificationsAndAdhanSamePrayerSameDay() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val proMaxStore = PrayerProMaxStore(app)
        val v3 = V3PersistenceStore(app)
        v3.saveNotifications(emptyList())
        proMaxStore.clearAllTriggerLocks()

        val receiver = PrayerNotificationReceiver()
        val intent = Intent(app, PrayerNotificationReceiver::class.java).apply {
            action = PrayerNotificationReceiver.ACTION_PRAYER_ALERT
            putExtra(PrayerNotificationReceiver.EXTRA_ID, 1001)
            putExtra(PrayerNotificationReceiver.EXTRA_TITLE, "Dhuhr")
            putExtra(PrayerNotificationReceiver.EXTRA_BODY, "12:15 PM")
            putExtra(PrayerNotificationReceiver.EXTRA_PLAY_ADHAN, false)
            putExtra(PrayerNotificationReceiver.EXTRA_PRAYER_KEY, "dhuhr")
            putExtra(PrayerNotificationReceiver.EXTRA_PRAYER_TIME, "12:15 PM")
        }

        receiver.onReceive(app, intent)
        Thread.sleep(250)
        val firstCount = v3.loadNotifications().count { it.type == InAppNotificationType.PRAYER }
        assertEquals(1, firstCount)

        // Second broadcast same prayer/day must be blocked by atomic lock
        receiver.onReceive(app, intent)
        Thread.sleep(250)
        val secondCount = v3.loadNotifications().count { it.type == InAppNotificationType.PRAYER }
        assertEquals(1, secondCount)
    }

    @Test
    fun prePrayerReminderReceiverPostsNotificationAndUpdatesInAppCenter() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        PrayerProMaxStore(app).clearAllTriggerLocks()
        val v3 = V3PersistenceStore(app)
        v3.saveNotifications(emptyList())

        val receiver = PrayerNotificationReceiver()
        val intent = Intent(app, PrayerNotificationReceiver::class.java).apply {
            action = PrayerNotificationReceiver.ACTION_PRE_PRAYER_REMINDER
            putExtra(PrayerNotificationReceiver.EXTRA_ID, 2102)
            putExtra(PrayerNotificationReceiver.EXTRA_TITLE, "Asr in 15 min")
            putExtra(PrayerNotificationReceiver.EXTRA_BODY, "15 minutes until Asr")
            putExtra(PrayerNotificationReceiver.EXTRA_PRAYER_KEY, "asr")
            putExtra(PrayerNotificationReceiver.EXTRA_PRAYER_TIME, "3:30 PM")
            putExtra(PrayerNotificationReceiver.EXTRA_PRE_MINUTES, 15)
        }
        receiver.onReceive(app, intent)
        Thread.sleep(300)

        val notifications = v3.loadNotifications()
        assertEquals(1, notifications.size)
        assertEquals(InAppNotificationType.PRAYER, notifications.first().type)
        assertTrue(notifications.first().titleEn.contains("15 min"))

        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val posted = shadowOf(nm).getNotification(2102)
        assertNotNull(posted)
    }

    @Test
    fun adhanPlaybackServiceHandlesShortChimeStopAndAudioFocusCallInterruption() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val chimeFile = OfflineChimeAudioProvider.ensureShortChimeFile(app)
        ShadowMediaPlayer.addMediaInfo(
            DataSource.toDataSource(chimeFile.absolutePath),
            ShadowMediaPlayer.MediaInfo(4_000, 0)
        )

        val controller = Robolectric.buildService(AdhanPlaybackService::class.java).create()
        val service = controller.get()

        val startIntent = Intent(app, AdhanPlaybackService::class.java).apply {
            action = AdhanPlaybackService.ACTION_PLAY_ADHAN
            putExtra(AdhanPlaybackService.EXTRA_SOUND_MODE, AdhanSoundMode.SHORT_ALERT.name)
            putExtra(AdhanPlaybackService.EXTRA_PRAYER_KEY, "Fajr")
            putExtra(AdhanPlaybackService.EXTRA_VOICE_ID, "makkah")
            putExtra(AdhanPlaybackService.EXTRA_TITLE, "Fajr Adhan")
            putExtra(AdhanPlaybackService.EXTRA_BODY, "Al-Haram")
            putExtra(AdhanPlaybackService.EXTRA_TRIGGER_KEY, "test-fgs-${System.nanoTime()}")
        }
        service.onStartCommand(startIntent, 0, 1)
        assertTrue(AdhanPlaybackService.serviceState.value.isActive)
        assertTrue(AdhanPlaybackService.serviceState.value.usedBuiltInFallback)

        // Ducking preserves active playback; incoming phone call (transient focus loss) stops cleanly
        service.simulateAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK)
        assertTrue(AdhanPlaybackService.serviceState.value.isActive)
        service.simulateAudioFocusChange(AudioManager.AUDIOFOCUS_GAIN)
        assertTrue(AdhanPlaybackService.serviceState.value.isActive)
        service.simulateAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT)
        assertFalse(AdhanPlaybackService.serviceState.value.isActive)
        assertTrue(AdhanPlaybackService.serviceState.value.lastInterruptedByFocusLoss)

        // Start again and test permanent focus loss + explicit ACTION_STOP_ADHAN
        val startIntent2 = Intent(startIntent).apply {
            putExtra(AdhanPlaybackService.EXTRA_TRIGGER_KEY, "test-fgs-loss-${System.nanoTime()}")
        }
        service.onStartCommand(startIntent2, 0, 2)
        assertTrue(AdhanPlaybackService.serviceState.value.isActive)
        service.simulateAudioFocusChange(AudioManager.AUDIOFOCUS_LOSS)
        assertFalse(AdhanPlaybackService.serviceState.value.isActive)
        assertTrue(AdhanPlaybackService.serviceState.value.lastInterruptedByFocusLoss)

        val startIntent3 = Intent(startIntent).apply {
            putExtra(AdhanPlaybackService.EXTRA_TRIGGER_KEY, "test-fgs-stop-${System.nanoTime()}")
        }
        service.onStartCommand(startIntent3, 0, 3)
        assertTrue(AdhanPlaybackService.serviceState.value.isActive)
        service.onStartCommand(Intent(app, AdhanPlaybackService::class.java).apply {
            action = AdhanPlaybackService.ACTION_STOP_ADHAN
        }, 0, 4)
        assertFalse(AdhanPlaybackService.serviceState.value.isActive)
        assertFalse(AdhanPlaybackService.serviceState.value.lastInterruptedByFocusLoss)
    }

    @Test
    fun diagnosticsAccuratelyReportDeniedPermissionsAndFallbackGracefully() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        shadowOf(app).denyPermissions(Manifest.permission.SCHEDULE_EXACT_ALARM)

        val scheduler = PrayerNotificationScheduler(app)
        val schedule = OfflinePrayerCalculator.calculateSchedule(
            latitude = 21.4225,
            longitude = 39.8262,
            locationLabel = "Makkah",
            methodId = 4,
            asrSchoolId = 0
        )
        // Must gracefully fall back to inexact alarms without crashing
        scheduler.schedulePrayerReminders(
            schedule = schedule,
            enabled = true,
            adhanPerPrayer = PrayerName.fiveDailyPrayers.associateWith { true },
            language = AppLanguage.ENGLISH
        )

        val report = PrayerHealthDiagnostics.inspectCurrentHealth(
            context = app,
            preferences = UserPreferences(),
            schedule = schedule,
            proMaxSettings = PrayerProMaxSettings(),
            deepVerify = true
        )
        val notifDiag = report.items.first { it.key == "notifications" }
        val exactDiag = report.items.first { it.key == "exact_alarms" }
        assertEquals(DiagnosticCheckStatus.FAIL, notifDiag.status)
        val expectedExactStatus = if (scheduler.canScheduleExactAlarms()) {
            DiagnosticCheckStatus.PASS
        } else {
            DiagnosticCheckStatus.WARNING
        }
        assertEquals(expectedExactStatus, exactDiag.status)
        assertTrue(report.failCount >= 1)
    }

    @Test
    fun prayerModeRespectsGlobalAndPerPrayerTogglesAndPersistsSettings() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = NoorixViewModel(app)
        vm.setPrayerModeBackground(PrayerRugBackground.CLASSIC.id)
        vm.setPrayerModeDuration(60)
        vm.setPrayerModeGlobalEnabled(true)
        vm.setPerPrayerModeEnabled(PrayerName.FAJR, false)

        val reloaded = PrayerProMaxStore(app).loadSettings()
        assertEquals(PrayerRugBackground.CLASSIC.id, reloaded.prayerModeBackgroundId)
        assertEquals(60, reloaded.prayerModeDurationSeconds)
        assertFalse(reloaded.forPrayer(PrayerName.FAJR).prayerModeEnabled)

        // Disabled for Fajr -> overlay must stay hidden
        vm.handleNotificationLaunch(prayerKey = "fajr", prayerTime = "4:30 AM", openPrayerMode = true)
        assertFalse(vm.fullScreenAdhanState.value.isVisible)

        // Enabled for Dhuhr -> overlay must open
        vm.setPerPrayerModeEnabled(PrayerName.DHUHR, true)
        vm.handleNotificationLaunch(prayerKey = "dhuhr", prayerTime = "12:10 PM", openPrayerMode = true)
        assertTrue(vm.fullScreenAdhanState.value.isVisible)
        vm.dismissAdhanScreen()
        assertFalse(vm.fullScreenAdhanState.value.isVisible)

        assertEquals(NoorixMainTab.WORSHIP, NoorixRoutes.resolveActiveTab(NoorixRoutes.PRAYER_HEALTH))
    }

    @Test
    fun uiAdhanSoundSettingsAllowsShortAlertPreRemindersAndPrayerRugSelection() {
        var selectedMode = AdhanSoundMode.FULL_ADHAN
        var selectedRug = PrayerRugBackground.EMERALD.id
        var fajrPreReminder = 0

        composeRule.setContent {
            NoorixTheme(darkTheme = false, isArabic = false) {
                AdhanSoundSettingsScreen(
                    preferences = UserPreferences(language = AppLanguage.ENGLISH),
                    isOnline = true,
                    storageSummary = OfflineStorageSummary(),
                    audioState = AudioPlaybackState(),
                    previewingVoiceId = null,
                    adhanPreloadState = AdhanPreloadState.Ready,
                    canScheduleExactAlarms = true,
                    proMaxSettings = PrayerProMaxSettings(),
                    onSelectAdhanVoice = {},
                    onPreviewAdhanVoice = {},
                    onStopAdhanPreview = {},
                    onTestFullScreenAdhan = {},
                    onSetAdhanVolume = {},
                    onSetAdhanMuted = {},
                    onTogglePrayerAdhan = { _, _ -> },
                    onTogglePrayerNotifications = {},
                    onRequestExactAlarmPermission = {},
                    onUnlockAndPreloadAdhan = {},
                    onDownloadAdhanVoice = {},
                    onOpenDownloadCenter = {},
                    onSelectSoundMode = { selectedMode = it },
                    onSelectPreReminder = { p, m -> if (p == PrayerName.FAJR) fajrPreReminder = m },
                    onSelectPrayerModeBackground = { selectedRug = it },
                    onBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("adhan_sound_mode_short_alert").performClick()
        assertEquals(AdhanSoundMode.SHORT_ALERT, selectedMode)

        composeRule.onNodeWithTag("adhan_sound_settings_list").performScrollToIndex(7)
        composeRule.onNodeWithTag("pre_reminder_${PrayerName.FAJR.key}_15").performScrollTo().performClick()
        assertEquals(15, fajrPreReminder)

        composeRule.onNodeWithTag("adhan_sound_settings_list").performScrollToIndex(8)
        composeRule.onNodeWithTag("prayer_rug_twilight").performScrollTo().performClick()
        assertEquals("twilight", selectedRug)
    }

    @Test
    fun uiPrayerHealthScreenTriggersFullDiagnosticTest() {
        var runFullDiagClicked = false
        composeRule.setContent {
            NoorixTheme(darkTheme = false, isArabic = false) {
                PrayerHealthScreen(
                    preferences = UserPreferences(language = AppLanguage.ENGLISH),
                    report = PrayerHealthDiagnostics.inspectCurrentHealth(
                        ApplicationProvider.getApplicationContext(),
                        UserPreferences(language = AppLanguage.ENGLISH),
                        null,
                        PrayerProMaxSettings()
                    ),
                    serviceAdhanState = ServiceAdhanState(),
                    onRunFullDiagnostic = { runFullDiagClicked = true },
                    onSendInstantTestNotification = {},
                    onTestBackgroundAdhanService = {},
                    onStopBackgroundAdhan = {},
                    onRequestExactAlarmPermission = {},
                    onBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("diag_run_full_test_button").assertIsDisplayed().performClick()
        assertTrue(runFullDiagClicked)
    }

    @Test
    fun uiNotificationCenterSupportsCategoryFilterSingleDeleteAndClearAllConfirm() {
        val notificationsState = listOf(
            InAppNotificationItem("p1", InAppNotificationType.PRAYER, "صلاة", "Prayer", "حان الوقت", "Time", 200L),
            InAppNotificationItem("q1", InAppNotificationType.QURAN, "قرآن", "Quran", "ورد اليوم", "Daily", 100L)
        )
        var deletedId = ""
        var clearedAll = false

        composeRule.setContent {
            NoorixTheme(darkTheme = false, isArabic = false) {
                InAppNotificationsScreen(
                    preferences = UserPreferences(language = AppLanguage.ENGLISH),
                    notifications = notificationsState,
                    onMarkRead = {},
                    onMarkAllRead = {},
                    onDeleteNotification = { deletedId = it },
                    onClearAll = { clearedAll = true },
                    onOpenRoute = {},
                    onBack = {}
                )
            }
        }
        composeRule.onNodeWithTag("notif_filter_PRAYER").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("notif_delete_p1").assertIsDisplayed().performClick()
        assertEquals("p1", deletedId)

        composeRule.onNodeWithTag("notifications_clear_all").performClick()
        composeRule.onNodeWithTag("notif_clear_confirm_button").assertIsDisplayed().performClick()
        assertTrue(clearedAll)
    }
}
