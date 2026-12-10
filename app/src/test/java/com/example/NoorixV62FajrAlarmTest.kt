package com.example

import android.Manifest
import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.core.app.ApplicationProvider
import com.example.audio.OfflineChimeAudioProvider
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerName
import com.example.data.model.UserPreferences
import com.example.data.repository.InAppNotificationType
import com.example.data.repository.OfflinePrayerCalculator
import com.example.data.repository.PreferencesRepository
import com.example.data.repository.V3PersistenceStore
import com.example.fajralarm.FajrActiveRingingState
import com.example.fajralarm.FajrAlarmAudioLibrary
import com.example.fajralarm.FajrAlarmCalculator
import com.example.fajralarm.FajrAlarmController
import com.example.fajralarm.FajrAlarmDiagnostics
import com.example.fajralarm.FajrAlarmPlaybackService
import com.example.fajralarm.FajrAlarmProfile
import com.example.fajralarm.FajrAlarmReceiver
import com.example.fajralarm.FajrAlarmScheduler
import com.example.fajralarm.FajrAlarmSoundOption
import com.example.fajralarm.FajrAlarmStore
import com.example.fajralarm.FajrDiagnosticStatus
import com.example.fajralarm.FajrOffsetOption
import com.example.fajralarm.FajrRepeatPattern
import com.example.fajralarm.FajrSoundCategory
import com.example.fajralarm.FajrWakeBackground
import com.example.fajralarm.FajrWakeUpActivity
import com.example.fajralarm.FajrWakeUpScreen
import com.example.notifications.BootCompletedReceiver
import com.example.notifications.PrayerNotificationScheduler
import com.example.ui.navigation.NoorixMainTab
import com.example.ui.navigation.NoorixRoutes
import com.example.ui.screens.FajrAlarmScreen
import com.example.ui.theme.NoorixTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowMediaPlayer
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class NoorixV62FajrAlarmTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val store = FajrAlarmStore(app)
        store.clearAllFajrLocks()
        store.saveActiveRingingState(FajrActiveRingingState())
        store.saveAlarms(listOf(FajrAlarmStore.defaultPrimaryAlarm()))
        V3PersistenceStore(app).saveNotifications(emptyList())
    }

    private fun waitUntil(timeoutMs: Long = 2500L, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (condition()) return
            Thread.sleep(40L)
        }
        assertTrue("Condition timed out after ${timeoutMs}ms", condition())
    }

    private fun makkahPrefs(
        language: AppLanguage = AppLanguage.ARABIC,
        dstOffsetHours: Int = 0
    ): UserPreferences {
        return UserPreferences(
            language = language,
            customLocationLabel = "Makkah",
            latitude = 21.4225,
            longitude = 39.8262,
            calculationMethodId = 4,
            asrSchoolId = 0,
            dstOffsetHours = dstOffsetHours
        )
    }

    private fun midnightCalendar(): Calendar {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 5)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    @Test
    fun primaryFajrAlarmStartsDisabledByDefaultAndSupportsPreFajrOffsets() {
        val store = FajrAlarmStore(app)
        val defaultPrimary = store.loadAlarms().first()
        assertFalse(defaultPrimary.enabled)

        val prefs = makkahPrefs()
        val cal = midnightCalendar()
        val now = cal.timeInMillis
        val schedule = OfflinePrayerCalculator.calculateSchedule(
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            locationLabel = prefs.customLocationLabel,
            methodId = prefs.calculationMethodId,
            asrSchoolId = prefs.asrSchoolId,
            calendar = cal,
            dstOffsetHours = prefs.dstOffsetHours
        )
        val todayFajrEpoch = schedule.entries.first { it.prayer == PrayerName.FAJR }.epochMillisToday

        val preOffsets = listOf(
            FajrOffsetOption.BEFORE_5 to 5,
            FajrOffsetOption.BEFORE_10 to 10,
            FajrOffsetOption.BEFORE_15 to 15,
            FajrOffsetOption.BEFORE_20 to 20,
            FajrOffsetOption.BEFORE_30 to 30,
            FajrOffsetOption.BEFORE_45 to 45,
            FajrOffsetOption.BEFORE_60 to 60
        )

        val scheduler = FajrAlarmScheduler(app)
        preOffsets.forEach { (option, minsBefore) ->
            val profile = defaultPrimary.copy(
                enabled = true,
                offsetOption = option,
                repeatPattern = FajrRepeatPattern.DAILY
            )
            val resolved = FajrAlarmCalculator.resolveNextTrigger(
                alarm = profile,
                preferences = prefs,
                nowMillis = now,
                baseCalendar = cal
            )
            assertNotNull(resolved)
            assertEquals(todayFajrEpoch - minsBefore * 60_000L, resolved!!.targetEpochMillis)

            val saved = scheduler.scheduleAllAlarms(
                preferences = prefs,
                alarmsOverride = listOf(profile),
                nowMillis = now
            )
            assertTrue(scheduler.isMainPendingIntentRegistered(saved.first().slotIndex))
            assertTrue(scheduler.isDailyRefreshRegistered())
        }
    }

    @Test
    fun atFajrAndManualTimeModesResolveAndScheduleAccurately() {
        val prefs = makkahPrefs()
        val cal = midnightCalendar()
        val now = cal.timeInMillis

        val atFajrProfile = FajrAlarmProfile(
            id = "fajr_at",
            slotIndex = 0,
            enabled = true,
            offsetOption = FajrOffsetOption.AT_FAJR
        )
        val atFajrResolved = FajrAlarmCalculator.resolveNextTrigger(
            alarm = atFajrProfile,
            preferences = prefs,
            nowMillis = now,
            baseCalendar = cal
        )!!
        assertEquals(atFajrResolved.todayFajrEpochMillis, atFajrResolved.targetEpochMillis)

        val manualProfile = FajrAlarmProfile(
            id = "fajr_manual",
            slotIndex = 1,
            enabled = true,
            offsetOption = FajrOffsetOption.MANUAL_TIME,
            manualHour = 4,
            manualMinute = 25
        )
        val manualResolved = FajrAlarmCalculator.resolveNextTrigger(
            alarm = manualProfile,
            preferences = prefs,
            nowMillis = now,
            baseCalendar = cal
        )!!
        val targetCal = Calendar.getInstance().apply { timeInMillis = manualResolved.targetEpochMillis }
        assertEquals(4, targetCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(25, targetCal.get(Calendar.MINUTE))

        val scheduler = FajrAlarmScheduler(app)
        scheduler.scheduleAllAlarms(prefs, listOf(atFajrProfile, manualProfile), nowMillis = now)
        val am = app.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val scheduledCount = shadowOf(am).scheduledAlarms.size
        assertTrue(scheduledCount >= 2)
    }

    @Test
    fun closedAppReceiverTriggerStartsPlaybackServiceWakeActivityAndInAppNotification() {
        val prefs = makkahPrefs()
        runBlocking {
            PreferencesRepository(app).setLocation(false, "makkah", "Makkah", 21.4225, 39.8262, 4)
        }
        val cal = midnightCalendar()
        val now = cal.timeInMillis
        val scheduler = FajrAlarmScheduler(app)
        val enabledProfile = FajrAlarmStore.defaultPrimaryAlarm().copy(
            enabled = true,
            offsetOption = FajrOffsetOption.BEFORE_15,
            lockScreenWakeEnabled = true
        )
        val saved = scheduler.scheduleAllAlarms(prefs, listOf(enabledProfile), nowMillis = now).first()

        // Ensure background receiver fires properly even when no UI Activity/ViewModel exists
        shadowOf(app).clearStartedServices()
        shadowOf(app).clearNextStartedActivities()

        val receiver = FajrAlarmReceiver()
        val triggerIntent = Intent(app, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmReceiver.ACTION_TRIGGER_FAJR_ALARM
            putExtra(FajrAlarmPlaybackService.EXTRA_ALARM_ID, saved.id)
            putExtra(FajrAlarmPlaybackService.EXTRA_TRIGGER_KEY, saved.scheduledTriggerKey)
            putExtra(FajrAlarmReceiver.EXTRA_TARGET_DAY_KEY, FajrAlarmCalculator.formatDayKey(now))
            putExtra(FajrAlarmPlaybackService.EXTRA_FAJR_TIME, "04:40 AM")
            putExtra(FajrAlarmPlaybackService.EXTRA_LOCATION_LABEL, "Makkah")
            putExtra(FajrAlarmPlaybackService.EXTRA_IS_ARABIC, true)
        }

        receiver.onReceive(app, triggerIntent)

        waitUntil {
            V3PersistenceStore(app).loadNotifications().any { it.type == InAppNotificationType.PRAYER }
        }

        val startedService = shadowOf(app).nextStartedService
        assertNotNull(startedService)
        assertEquals(FajrAlarmPlaybackService::class.java.name, startedService.component?.className)
        assertEquals(FajrAlarmPlaybackService.ACTION_START_FAJR_ALARM, startedService.action)

        val startedActivity = shadowOf(app).nextStartedActivity
        assertNotNull(startedActivity)
        assertEquals(FajrWakeUpActivity::class.java.name, startedActivity.component?.className)

        val notif = V3PersistenceStore(app).loadNotifications().first()
        assertEquals(InAppNotificationType.PRAYER, notif.type)
        assertTrue(notif.bodyAr.contains("04:40 AM"))
    }

    @Test
    fun wakeUpScreenDisplaysClockFajrDetailsStopAndSnoozeAndTestAlarmWorks() {
        val chime = FajrAlarmAudioLibrary.ensureSoundReady(app, "islamic_dawn_hijaz").localFile!!
        ShadowMediaPlayer.addMediaInfo(
            DataSource.toDataSource(chime.absolutePath),
            ShadowMediaPlayer.MediaInfo(5_000, 0)
        )

        var stopped = false
        var snoozedMinutes = -1

        composeRule.setContent {
            NoorixTheme(darkTheme = true, isArabic = true) {
                FajrWakeUpScreen(
                    ringingState = FajrActiveRingingState(
                        isRinging = true,
                        alarmId = "fajr_primary",
                        alarmLabel = "منبه الفجر الأساسي",
                        fajrTimeFormatted = "04:42 AM",
                        locationLabel = "مكة المكرمة",
                        soundId = "islamic_dawn_hijaz",
                        soundTitleAr = "نسيم السحر — مقام الحجاز",
                        snoozeMinutes = 10,
                        wakeBackgroundId = FajrWakeBackground.DAWN_MIHRAB.id
                    ),
                    isArabic = true,
                    onStopAlarm = { stopped = true },
                    onSnoozeAlarm = { snoozedMinutes = it }
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fajr_wake_clock_text").assertIsDisplayed()
        composeRule.onNodeWithTag("fajr_wake_headline").assertIsDisplayed()
        composeRule.onNodeWithText("حان وقت الاستيقاظ لصلاة الفجر").assertIsDisplayed()
        composeRule.onNodeWithTag("fajr_wake_snooze_preset_15").performClick()
        composeRule.onNodeWithTag("fajr_wake_snooze_button").performClick()
        assertEquals(15, snoozedMinutes)

        composeRule.onNodeWithTag("fajr_wake_stop_button").performClick()
        assertTrue(stopped)

        // Verify triggerTestAlarmNow starts service & opens FajrWakeUpActivity and service runs cleanly
        shadowOf(app).clearStartedServices()
        shadowOf(app).clearNextStartedActivities()
        val controller = FajrAlarmController(
            application = app,
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
            preferencesProvider = { makkahPrefs() }
        )
        controller.triggerTestAlarmNow("fajr_primary")

        val testServiceIntent = shadowOf(app).nextStartedService
        assertNotNull(testServiceIntent)
        assertTrue(testServiceIntent.getBooleanExtra(FajrAlarmPlaybackService.EXTRA_IS_TEST, false))
        val testWakeActivityIntent = shadowOf(app).nextStartedActivity
        assertNotNull(testWakeActivityIntent)
        assertEquals(FajrWakeUpActivity::class.java.name, testWakeActivityIntent.component?.className)

        val svc = Robolectric.buildService(FajrAlarmPlaybackService::class.java).create().get()
        svc.onStartCommand(testServiceIntent, 0, 1)
        assertTrue(FajrAlarmPlaybackService.ringingServiceActive.value)
        assertTrue(FajrAlarmStore(app).loadActiveRingingState().isRinging)

        svc.onStartCommand(
            Intent(app, FajrAlarmPlaybackService::class.java).apply {
                action = FajrAlarmPlaybackService.ACTION_STOP_FAJR_ALARM
            },
            0,
            2
        )
        assertFalse(FajrAlarmPlaybackService.ringingServiceActive.value)
    }

    @Test
    fun offlineSolarCalculationAndOfflineSoundLibraryWorkWithoutInternet() {
        val soundIds = listOf(
            "islamic_dawn_hijaz",
            "islamic_nahawand_peace",
            "islamic_soft_chime",
            "simple_clear_bell",
            "simple_gentle_pulse",
            "fajr_adhan_makkah"
        )
        soundIds.forEach { soundId ->
            val resolved = FajrAlarmAudioLibrary.ensureSoundReady(app, soundId)
            val soundFile = resolved.localFile
            assertNotNull(soundFile)
            assertTrue("Missing offline sound file for $soundId", soundFile!!.exists())
            assertTrue("Invalid WAVE header for $soundId", OfflineChimeAudioProvider.isValidWaveFile(soundFile))
            val (accessible, _) = FajrAlarmAudioLibrary.isSoundAccessible(app, soundId, "")
            assertTrue("Sound not accessible offline: $soundId", accessible)
        }
    }

    @Test
    fun bootTimezoneAndDstChangesRescheduleFajrAlarmAccurately() {
        val prefsNoDst = makkahPrefs(dstOffsetHours = 0)
        val prefsWithDst = makkahPrefs(dstOffsetHours = 1)
        val cal = midnightCalendar()
        val now = cal.timeInMillis

        val profile = FajrAlarmStore.defaultPrimaryAlarm().copy(
            enabled = true,
            offsetOption = FajrOffsetOption.BEFORE_15
        )
        val triggerNoDst = FajrAlarmCalculator.resolveNextTrigger(profile, prefsNoDst, now, cal)!!
        val triggerDst = FajrAlarmCalculator.resolveNextTrigger(profile, prefsWithDst, now, cal)!!
        assertEquals(60 * 60_000L, triggerDst.targetEpochMillis - triggerNoDst.targetEpochMillis)

        // Enable persisted alarm & clear AlarmManager state, then fire BootCompletedReceiver actions
        runBlocking {
            PreferencesRepository(app).setLocation(false, "makkah", "Makkah", 21.4225, 39.8262, 4)
            PreferencesRepository(app).setDstOffsetHours(1)
        }
        val scheduler = FajrAlarmScheduler(app)
        FajrAlarmStore(app).saveAlarms(listOf(profile))
        scheduler.cancelMainAlarmSlot(profile.slotIndex)
        assertFalse(scheduler.isMainPendingIntentRegistered(profile.slotIndex))

        val bootReceiver = BootCompletedReceiver()
        listOf(Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIMEZONE_CHANGED).forEach { action ->
            scheduler.cancelMainAlarmSlot(profile.slotIndex)
            bootReceiver.onReceive(app, Intent(action))
            waitUntil { scheduler.isMainPendingIntentRegistered(profile.slotIndex) }
            assertTrue(scheduler.isMainPendingIntentRegistered(profile.slotIndex))
        }
    }

    @Test
    fun updatingFajrSchedulePreventsStaleOldAlarmTrigger() {
        val prefs = makkahPrefs()
        val cal = midnightCalendar()
        val now = cal.timeInMillis
        val scheduler = FajrAlarmScheduler(app)

        val initial = FajrAlarmStore.defaultPrimaryAlarm().copy(
            enabled = true,
            offsetOption = FajrOffsetOption.BEFORE_15
        )
        val firstSaved = scheduler.scheduleAllAlarms(prefs, listOf(initial), nowMillis = now).first()
        val staleOldKey = firstSaved.scheduledTriggerKey

        // Change offset to 30m before Fajr -> new scheduledTriggerKey differs from staleOldKey
        val updatedSaved = scheduler.scheduleAllAlarms(
            prefs,
            listOf(firstSaved.copy(offsetOption = FajrOffsetOption.BEFORE_30)),
            nowMillis = now
        ).first()
        assertNotEquals(staleOldKey, updatedSaved.scheduledTriggerKey)

        shadowOf(app).clearStartedServices()
        shadowOf(app).clearNextStartedActivities()

        val staleIntent = Intent(app, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmReceiver.ACTION_TRIGGER_FAJR_ALARM
            putExtra(FajrAlarmPlaybackService.EXTRA_ALARM_ID, updatedSaved.id)
            putExtra(FajrAlarmPlaybackService.EXTRA_TRIGGER_KEY, staleOldKey)
        }
        FajrAlarmReceiver().onReceive(app, staleIntent)
        Thread.sleep(250L)

        // Old trigger must be strictly ignored
        val nextSvc = shadowOf(app).nextStartedService
        assertEquals(null, nextSvc)
        assertTrue(V3PersistenceStore(app).loadNotifications().isEmpty())
    }

    @Test
    fun stopAlarmPreventsSameDayInfiniteLoopAndSchedulesNextDay() {
        val prefs = makkahPrefs()
        val cal = midnightCalendar()
        val now = cal.timeInMillis
        val todayKey = FajrAlarmCalculator.formatDayKey(now, cal)

        val scheduler = FajrAlarmScheduler(app)
        val enabled = FajrAlarmStore.defaultPrimaryAlarm().copy(
            enabled = true,
            offsetOption = FajrOffsetOption.BEFORE_15
        )
        val saved = scheduler.scheduleAllAlarms(prefs, listOf(enabled), nowMillis = now).first()
        FajrAlarmStore(app).saveActiveRingingState(
            FajrActiveRingingState(isRinging = true, alarmId = saved.id, triggerKey = saved.scheduledTriggerKey)
        )

        scheduler.dismissAlarm(
            alarmId = saved.id,
            isTest = false,
            preferences = prefs,
            nowMillis = now
        )

        assertFalse(FajrAlarmStore(app).loadActiveRingingState().isRinging)
        val reloaded = FajrAlarmStore(app).getAlarmById(saved.id)!!
        assertEquals(todayKey, reloaded.dismissedDateKey)
        assertEquals(0L, reloaded.lastSnoozeUntilMillis)

        // Resolving trigger later same day skips today and targets strictly tomorrow (>12h ahead)
        val nextResolved = FajrAlarmCalculator.resolveNextTrigger(reloaded, prefs, now, cal)!!
        assertNotEquals(todayKey, nextResolved.targetDayKey)
        assertTrue(nextResolved.targetEpochMillis - saved.scheduledEpochMillis >= 20 * 60 * 60_000L)

        // Firing today's dismissed dayKey must be rejected
        shadowOf(app).clearStartedServices()
        val duplicateSameDayIntent = Intent(app, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmReceiver.ACTION_TRIGGER_FAJR_ALARM
            putExtra(FajrAlarmPlaybackService.EXTRA_ALARM_ID, reloaded.id)
            putExtra(FajrAlarmPlaybackService.EXTRA_TRIGGER_KEY, reloaded.scheduledTriggerKey)
            putExtra(FajrAlarmReceiver.EXTRA_TARGET_DAY_KEY, todayKey)
        }
        FajrAlarmReceiver().onReceive(app, duplicateSameDayIntent)
        Thread.sleep(250L)
        assertEquals(null, shadowOf(app).nextStartedService)
    }

    @Test
    fun snoozePresetsAndCustomDurationScheduleRetriggerAndClearOnStop() {
        val prefs = makkahPrefs()
        val now = 1_760_000_000_000L
        val scheduler = FajrAlarmScheduler(app)
        val active = FajrAlarmStore.defaultPrimaryAlarm().copy(enabled = true)
        FajrAlarmStore(app).saveAlarms(listOf(active))
        FajrAlarmStore(app).saveActiveRingingState(
            FajrActiveRingingState(isRinging = true, alarmId = active.id, fajrTimeFormatted = "04:45 AM")
        )

        // Custom snooze (7 minutes)
        scheduler.snoozeAlarm(
            alarmId = active.id,
            snoozeMinutes = 7,
            isTest = false,
            preferences = prefs,
            nowMillis = now
        )
        assertFalse(FajrAlarmStore(app).loadActiveRingingState().isRinging)
        assertTrue(scheduler.isSnoozePendingIntentRegistered(active.slotIndex))

        val reloaded = FajrAlarmStore(app).getAlarmById(active.id)!!
        assertEquals(7, reloaded.snoozeMinutes)
        assertEquals(now + 7 * 60_000L, reloaded.lastSnoozeUntilMillis)

        val snoozeResolved = FajrAlarmCalculator.resolveNextTrigger(reloaded, prefs, nowMillis = now + 1000L)!!
        assertTrue(snoozeResolved.isSnoozed)
        assertEquals(now + 7 * 60_000L, snoozeResolved.targetEpochMillis)

        // Snooze trigger fires alarm again
        shadowOf(app).clearStartedServices()
        shadowOf(app).clearNextStartedActivities()
        val snoozeIntent = Intent(app, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmReceiver.ACTION_SNOOZE_TRIGGER
            putExtra(FajrAlarmPlaybackService.EXTRA_ALARM_ID, reloaded.id)
            putExtra(FajrAlarmPlaybackService.EXTRA_TRIGGER_KEY, reloaded.scheduledTriggerKey)
            putExtra(FajrAlarmPlaybackService.EXTRA_FAJR_TIME, "04:45 AM")
            putExtra(FajrAlarmPlaybackService.EXTRA_IS_ARABIC, true)
        }
        FajrAlarmReceiver().onReceive(app, snoozeIntent)
        waitUntil { shadowOf(app).nextStartedService != null }
        assertNotNull(shadowOf(app).nextStartedActivity)

        // Stopping clears snooze PendingIntent cleanly
        scheduler.dismissAlarm(reloaded.id, isTest = false, preferences = prefs, nowMillis = now + 7 * 60_000L)
        assertFalse(scheduler.isSnoozePendingIntentRegistered(active.slotIndex))
    }

    @Test
    fun soundChangeCustomDeviceFileVolumeVibrationAndAdhanIsolationWorkCleanly() {
        val repo = PreferencesRepository(app)
        runBlocking {
            repo.setAdhanVoice("makkah")
        }
        val controller = FajrAlarmController(
            application = app,
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
            preferencesProvider = { makkahPrefs() }
        )

        // Switch built-in sound, volume, vibration, and duration
        controller.selectBuiltInSound("fajr_primary", "islamic_nahawand_peace")
        controller.setVolume("fajr_primary", 0.65f)
        controller.setVibrationEnabled("fajr_primary", false)
        controller.setMaxRingDurationMinutes("fajr_primary", 10)

        val edited = controller.currentSelectedAlarm()
        assertEquals("islamic_nahawand_peace", edited.soundId)
        assertEquals(0.65f, edited.volume, 0.01f)
        assertFalse(edited.vibrationEnabled)
        assertEquals(10, edited.maxRingDurationMinutes)

        // Main prayer Adhan voice remains completely isolated and unchanged
        val currentPrefs = runBlocking { repo.preferencesFlow.first() }
        assertEquals("makkah", currentPrefs.selectedAdhanVoiceId)
        assertNotEquals(
            PrayerNotificationScheduler.CHANNEL_ADHAN_ALERT,
            FajrAlarmPlaybackService.CHANNEL_FAJR_ALARM
        )

        // Select custom audio file URI from phone and verify readability check passes
        val sourceWav = FajrAlarmAudioLibrary.ensureSoundReady(app, "simple_clear_bell").localFile!!
        val customCopy = File(app.cacheDir, "my_fajr_tone.wav").apply {
            sourceWav.copyTo(this, overwrite = true)
        }
        controller.selectCustomDeviceAudio("fajr_primary", Uri.fromFile(customCopy), "my_fajr_tone.wav")
        val afterCustom = controller.currentSelectedAlarm()
        assertEquals(FajrAlarmSoundOption.CUSTOM_URI_SOUND_ID, afterCustom.soundId)
        val (accessible, desc) = FajrAlarmAudioLibrary.isSoundAccessible(
            app,
            afterCustom.soundId,
            afterCustom.customAudioUri
        )
        assertTrue(accessible)
        assertTrue(desc.contains("my_fajr_tone.wav"))
    }

    @Test
    fun disableReenableMultiAlarmRepeatPatternsAndSevenPointDiagnosticsWork() {
        val prefs = makkahPrefs()
        val controller = FajrAlarmController(
            application = app,
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
            preferencesProvider = { prefs }
        )
        val scheduler = FajrAlarmScheduler(app)

        // Enable, then add second alarm with FRIDAY_ONLY pattern
        controller.setAlarmEnabled("fajr_primary", true)
        assertTrue(scheduler.isMainPendingIntentRegistered(0))

        val secondId = controller.createNewAlarm()
        assertNotNull(secondId)
        controller.setRepeatPattern(secondId!!, FajrRepeatPattern.FRIDAY_ONLY)
        assertEquals(2, controller.alarms.value.size)

        val secondResolved = FajrAlarmCalculator.resolveNextTrigger(
            alarm = controller.alarms.value.first { it.id == secondId },
            preferences = prefs
        )!!
        val fridayCal = Calendar.getInstance().apply { timeInMillis = secondResolved.targetEpochMillis }
        assertEquals(Calendar.FRIDAY, fridayCal.get(Calendar.DAY_OF_WEEK))

        // Disable both alarms -> AlarmManager intents must be cancelled cleanly
        controller.setAlarmEnabled("fajr_primary", false)
        controller.setAlarmEnabled(secondId, false)
        assertFalse(scheduler.isMainPendingIntentRegistered(0))
        assertFalse(scheduler.isMainPendingIntentRegistered(1))

        // Delete extra alarm, re-enable primary, verify all 7 diagnostic checks accurately reflect state
        controller.deleteAlarm(secondId)
        assertEquals(1, controller.alarms.value.size)
        controller.setAlarmEnabled("fajr_primary", true)

        val report = FajrAlarmDiagnostics.inspect(
            context = app,
            preferences = prefs,
            alarms = controller.alarms.value,
            selectedAlarm = controller.currentSelectedAlarm()
        )
        assertEquals(7, report.items.size)
        val keys = report.items.map { it.key }.toSet()
        assertTrue("alarm_enabled" in keys)
        assertTrue("fajr_time_resolved" in keys)
        assertTrue("alarm_manager_registered" in keys)
        assertTrue("exact_alarm_permission" in keys)
        assertTrue("alarm_sound_readable" in keys)
        assertTrue("battery_restrictions" in keys)
        assertTrue("reschedule_and_display_ready" in keys)
        assertEquals(
            FajrDiagnosticStatus.PASS,
            report.items.first { it.key == "alarm_enabled" }.status
        )
        assertEquals(
            FajrDiagnosticStatus.PASS,
            report.items.first { it.key == "fajr_time_resolved" }.status
        )
        assertEquals(
            FajrDiagnosticStatus.PASS,
            report.items.first { it.key == "alarm_manager_registered" }.status
        )
        assertEquals(
            FajrDiagnosticStatus.PASS,
            report.items.first { it.key == "alarm_sound_readable" }.status
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            assertEquals(
                if (report.canScheduleExactAlarms) FajrDiagnosticStatus.PASS else FajrDiagnosticStatus.WARNING,
                report.items.first { it.key == "exact_alarm_permission" }.status
            )
        }
        assertEquals(NoorixMainTab.WORSHIP, NoorixRoutes.resolveActiveTab(NoorixRoutes.FAJR_ALARM))
    }

    @Test
    fun uiFajrAlarmScreenSupportsEnableOffsetsRepeatSoundsAndTestTrigger() {
        val prefs = makkahPrefs(language = AppLanguage.ENGLISH)
        val controller = FajrAlarmController(
            application = app,
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate),
            preferencesProvider = { prefs }
        )

        composeRule.setContent {
            NoorixTheme(darkTheme = false, isArabic = false) {
                FajrAlarmScreen(
                    controller = controller,
                    preferences = prefs,
                    onRequestExactAlarmPermission = {},
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()

        // Enable alarm
        composeRule.onNodeWithTag("fajr_alarm_enable_switch").assertIsDisplayed().performClick()
        assertTrue(controller.currentSelectedAlarm().enabled)

        // Change offset to 30 min before Fajr
        composeRule.onNodeWithTag("fajr_alarm_screen_list").performScrollToIndex(3)
        composeRule.onNodeWithTag("fajr_offset_before_30").assertIsDisplayed().performClick()
        assertEquals(FajrOffsetOption.BEFORE_30, controller.currentSelectedAlarm().offsetOption)

        // Change repeat pattern to Weekdays
        composeRule.onNodeWithTag("fajr_alarm_screen_list").performScrollToIndex(4)
        composeRule.onNodeWithTag("fajr_repeat_weekdays").assertIsDisplayed().performClick()
        assertEquals(FajrRepeatPattern.WEEKDAYS, controller.currentSelectedAlarm().repeatPattern)

        // Switch sound category to Simple Alert Tones and select Clear Bell
        composeRule.onNodeWithTag("fajr_alarm_screen_list").performScrollToIndex(5)
        composeRule.onNodeWithTag("fajr_sound_cat_${FajrSoundCategory.SIMPLE_TONE.name.lowercase()}")
            .assertIsDisplayed()
            .performClick()
        composeRule.onNodeWithTag("fajr_sound_option_simple_clear_bell").assertIsDisplayed().performClick()
        assertEquals("simple_clear_bell", controller.currentSelectedAlarm().soundId)

        // Scroll back to Test Alarm Now button & trigger
        shadowOf(app).clearStartedServices()
        composeRule.onNodeWithTag("fajr_alarm_screen_list").performScrollToIndex(2)
        composeRule.onNodeWithTag("fajr_test_alarm_now_button").assertIsDisplayed().performClick()
        assertNotNull(shadowOf(app).nextStartedService)
    }
}
