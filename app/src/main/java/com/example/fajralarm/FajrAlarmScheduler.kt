package com.example.fajralarm

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerName
import com.example.data.model.UserPreferences
import com.example.data.repository.OfflinePrayerCalculator
import com.example.data.repository.PreferencesRepository
import kotlinx.coroutines.flow.first
import java.util.Calendar

/**
 * Reliable background AlarmManager engine for NOORIX V6.2 Smart Fajr Alarms.
 * Uses setAlarmClock when exact alarms are allowed, cancels stale intents whenever prayer
 * schedules/locations/offsets change, and manages Snooze & Dismiss transitions cleanly.
 */
class FajrAlarmScheduler(context: Context) {

    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val store = FajrAlarmStore(appContext)

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                alarmManager.canScheduleExactAlarms()
            } catch (_: Exception) {
                false
            }
        } else {
            true
        }
    }

    fun scheduleAllAlarms(
        preferences: UserPreferences,
        alarmsOverride: List<FajrAlarmProfile>? = null,
        nowMillis: Long = System.currentTimeMillis()
    ): List<FajrAlarmProfile> {
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        FajrAlarmPlaybackService.ensureFajrAlarmChannel(manager)

        val currentAlarms = alarmsOverride ?: store.loadAlarms()
        val useExact = canScheduleExactAlarms()
        val isArabic = preferences.language == AppLanguage.ARABIC
        val activeSlots = currentAlarms.map { it.slotIndex }.toSet()

        // Cancel stale slots that no longer belong to any alarm profile
        for (slot in 0..15) {
            if (slot !in activeSlots) {
                cancelMainAlarmSlot(slot)
                cancelSnoozeSlot(slot)
            }
        }

        val updatedAlarms = currentAlarms.map { profile ->
            // Clear stale expired snooze timestamps before computing next schedule
            val cleanedProfile = if (profile.lastSnoozeUntilMillis in 1..nowMillis) {
                profile.copy(lastSnoozeUntilMillis = 0L)
            } else {
                profile
            }

            if (!cleanedProfile.enabled) {
                cancelMainAlarmSlot(cleanedProfile.slotIndex)
                cancelSnoozeSlot(cleanedProfile.slotIndex)
                cleanedProfile.copy(
                    lastSnoozeUntilMillis = 0L,
                    scheduledTriggerKey = "",
                    scheduledEpochMillis = 0L
                )
            } else {
                val resolved = FajrAlarmCalculator.resolveNextTrigger(
                    alarm = cleanedProfile,
                    preferences = preferences,
                    nowMillis = nowMillis
                )
                if (resolved == null) {
                    cancelMainAlarmSlot(cleanedProfile.slotIndex)
                    cleanedProfile.copy(
                        scheduledTriggerKey = "",
                        scheduledEpochMillis = 0L
                    )
                } else {
                    if (resolved.isSnoozed) {
                        scheduleSnoozePendingIntent(
                            profile = cleanedProfile,
                            triggerAtMillis = resolved.targetEpochMillis,
                            triggerKey = resolved.triggerKey,
                            fajrTimeFormatted = resolved.todayFajrTimeFormatted,
                            fajrEpochMillis = resolved.todayFajrEpochMillis,
                            locationLabel = preferences.customLocationLabel,
                            isArabic = isArabic,
                            useExact = useExact
                        )
                    } else {
                        scheduleMainPendingIntent(
                            profile = cleanedProfile,
                            resolved = resolved,
                            locationLabel = preferences.customLocationLabel,
                            isArabic = isArabic,
                            useExact = useExact
                        )
                    }
                    cleanedProfile.copy(
                        scheduledTriggerKey = resolved.triggerKey,
                        scheduledEpochMillis = resolved.targetEpochMillis
                    )
                }
            }
        }

        val saved = store.saveAlarms(updatedAlarms)

        if (saved.any { it.enabled }) {
            scheduleDailyRefreshAlarm(nowMillis = nowMillis, useExact = useExact)
        } else {
            cancelDailyRefreshAlarm()
        }
        return saved
    }

    fun dismissAlarm(
        alarmId: String,
        isTest: Boolean = false,
        preferences: UserPreferences? = null,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        FajrAlarmPlaybackService.stopAlarm(appContext)
        store.saveActiveRingingState(FajrActiveRingingState())

        val alarms = store.loadAlarms()
        val target = alarms.firstOrNull { it.id == alarmId } ?: return
        cancelSnoozeSlot(target.slotIndex)

        if (isTest) {
            return
        }

        val todayKey = FajrAlarmCalculator.formatDayKey(nowMillis)
        val updated = target.copy(
            dismissedDateKey = todayKey,
            lastSnoozeUntilMillis = 0L,
            scheduledTriggerKey = "",
            scheduledEpochMillis = 0L
        )
        val nextList = store.upsertAlarm(updated)
        if (preferences != null) {
            scheduleAllAlarms(preferences, nextList, nowMillis)
        }
    }

    fun snoozeAlarm(
        alarmId: String,
        snoozeMinutes: Int,
        isTest: Boolean = false,
        preferences: UserPreferences? = null,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val safeMinutes = snoozeMinutes.coerceIn(1, 60)
        FajrAlarmPlaybackService.stopAlarm(appContext)
        val priorRinging = store.loadActiveRingingState()
        store.saveActiveRingingState(FajrActiveRingingState())

        val alarms = store.loadAlarms()
        val target = alarms.firstOrNull { it.id == alarmId } ?: FajrAlarmStore.defaultPrimaryAlarm()
        val snoozeTargetMillis = nowMillis + safeMinutes * 60_000L
        val snoozeKey = "snooze#${target.id}#$snoozeTargetMillis"
        val isArabic = preferences?.language != AppLanguage.ENGLISH

        val fajrTimeFormatted = priorRinging.fajrTimeFormatted.takeIf { it != "--:--" && it.isNotBlank() }
            ?: preferences?.let {
                OfflinePrayerCalculator.calculateSchedule(
                    latitude = it.latitude,
                    longitude = it.longitude,
                    locationLabel = it.customLocationLabel,
                    methodId = it.calculationMethodId,
                    asrSchoolId = it.asrSchoolId,
                    dstOffsetHours = it.dstOffsetHours
                ).entries.firstOrNull { e -> e.prayer == PrayerName.FAJR }?.timeFormatted
            } ?: "--:--"

        val updatedProfile = target.copy(
            snoozeMinutes = safeMinutes,
            lastSnoozeUntilMillis = snoozeTargetMillis,
            scheduledTriggerKey = snoozeKey,
            scheduledEpochMillis = snoozeTargetMillis
        )
        if (!isTest) {
            store.upsertAlarm(updatedProfile)
        }

        scheduleSnoozePendingIntent(
            profile = updatedProfile,
            triggerAtMillis = snoozeTargetMillis,
            triggerKey = snoozeKey,
            fajrTimeFormatted = fajrTimeFormatted,
            fajrEpochMillis = priorRinging.fajrEpochMillis,
            locationLabel = preferences?.customLocationLabel ?: priorRinging.locationLabel,
            isArabic = isArabic,
            useExact = canScheduleExactAlarms(),
            isTest = isTest
        )
    }

    fun triggerTestAlarmNow(
        profile: FajrAlarmProfile,
        preferences: UserPreferences,
        openWakeScreenActivity: Boolean = true
    ) {
        val schedule = OfflinePrayerCalculator.calculateSchedule(
            latitude = preferences.latitude,
            longitude = preferences.longitude,
            locationLabel = preferences.customLocationLabel,
            methodId = preferences.calculationMethodId,
            asrSchoolId = preferences.asrSchoolId,
            dstOffsetHours = preferences.dstOffsetHours
        )
        val fajr = schedule.entries.firstOrNull { it.prayer == PrayerName.FAJR }
        val testKey = "test#${profile.id}#${System.currentTimeMillis()}"
        val isArabic = preferences.language == AppLanguage.ARABIC
        val fajrTime = fajr?.timeFormatted ?: "04:45 AM"

        FajrAlarmPlaybackService.startAlarm(
            context = appContext,
            profile = profile,
            triggerKey = testKey,
            fajrTimeFormatted = fajrTime,
            fajrEpochMillis = fajr?.epochMillisToday ?: System.currentTimeMillis(),
            locationLabel = preferences.customLocationLabel,
            isSnooze = false,
            isTest = true,
            isArabic = isArabic
        )

        if (openWakeScreenActivity) {
            launchWakeUpActivity(profile.id, testKey)
        }
    }

    fun launchWakeUpActivity(alarmId: String, triggerKey: String) {
        try {
            val wakeIntent = Intent(appContext, FajrWakeUpActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(FajrAlarmPlaybackService.EXTRA_ALARM_ID, alarmId)
                putExtra(FajrAlarmPlaybackService.EXTRA_TRIGGER_KEY, triggerKey)
            }
            appContext.startActivity(wakeIntent)
        } catch (_: Exception) {
        }
    }

    fun countRegisteredMainAlarms(alarms: List<FajrAlarmProfile> = store.loadAlarms()): Int {
        return alarms.count { profile ->
            profile.enabled && isMainPendingIntentRegistered(profile.slotIndex)
        }
    }

    fun countRegisteredSnoozes(alarms: List<FajrAlarmProfile> = store.loadAlarms()): Int {
        return alarms.count { profile ->
            isSnoozePendingIntentRegistered(profile.slotIndex)
        }
    }

    fun isMainPendingIntentRegistered(slotIndex: Int): Boolean {
        val intent = Intent(appContext, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmReceiver.ACTION_TRIGGER_FAJR_ALARM
        }
        return PendingIntent.getBroadcast(
            appContext,
            REQUEST_CODE_MAIN_BASE + slotIndex,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) != null
    }

    fun isSnoozePendingIntentRegistered(slotIndex: Int): Boolean {
        val intent = Intent(appContext, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmReceiver.ACTION_SNOOZE_TRIGGER
        }
        return PendingIntent.getBroadcast(
            appContext,
            REQUEST_CODE_SNOOZE_BASE + slotIndex,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) != null
    }

    fun isDailyRefreshRegistered(): Boolean {
        val intent = Intent(appContext, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmReceiver.ACTION_DAILY_REFRESH
        }
        return PendingIntent.getBroadcast(
            appContext,
            REQUEST_CODE_DAILY_REFRESH,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) != null
    }

    private fun scheduleMainPendingIntent(
        profile: FajrAlarmProfile,
        resolved: ResolvedFajrTrigger,
        locationLabel: String,
        isArabic: Boolean,
        useExact: Boolean
    ) {
        val requestCode = REQUEST_CODE_MAIN_BASE + profile.slotIndex
        val intent = Intent(appContext, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmReceiver.ACTION_TRIGGER_FAJR_ALARM
            putExtra(FajrAlarmPlaybackService.EXTRA_ALARM_ID, profile.id)
            putExtra(FajrAlarmPlaybackService.EXTRA_TRIGGER_KEY, resolved.triggerKey)
            putExtra(FajrAlarmReceiver.EXTRA_TARGET_DAY_KEY, resolved.targetDayKey)
            putExtra(FajrAlarmPlaybackService.EXTRA_FAJR_TIME, resolved.todayFajrTimeFormatted)
            putExtra(FajrAlarmPlaybackService.EXTRA_FAJR_EPOCH, resolved.todayFajrEpochMillis)
            putExtra(FajrAlarmPlaybackService.EXTRA_LOCATION_LABEL, locationLabel)
            putExtra(FajrAlarmPlaybackService.EXTRA_IS_ARABIC, isArabic)
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleReliableAlarmClock(resolved.targetEpochMillis, pi, useExact, profile.id)
    }

    private fun scheduleSnoozePendingIntent(
        profile: FajrAlarmProfile,
        triggerAtMillis: Long,
        triggerKey: String,
        fajrTimeFormatted: String,
        fajrEpochMillis: Long,
        locationLabel: String,
        isArabic: Boolean,
        useExact: Boolean,
        isTest: Boolean = false
    ) {
        val requestCode = REQUEST_CODE_SNOOZE_BASE + profile.slotIndex
        val intent = Intent(appContext, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmReceiver.ACTION_SNOOZE_TRIGGER
            putExtra(FajrAlarmPlaybackService.EXTRA_ALARM_ID, profile.id)
            putExtra(FajrAlarmPlaybackService.EXTRA_TRIGGER_KEY, triggerKey)
            putExtra(FajrAlarmPlaybackService.EXTRA_FAJR_TIME, fajrTimeFormatted)
            putExtra(FajrAlarmPlaybackService.EXTRA_FAJR_EPOCH, fajrEpochMillis)
            putExtra(FajrAlarmPlaybackService.EXTRA_LOCATION_LABEL, locationLabel)
            putExtra(FajrAlarmPlaybackService.EXTRA_IS_ARABIC, isArabic)
            putExtra(FajrAlarmPlaybackService.EXTRA_IS_TEST, isTest)
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleReliableAlarmClock(triggerAtMillis, pi, useExact, profile.id)
    }

    private fun scheduleDailyRefreshAlarm(nowMillis: Long, useExact: Boolean) {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 10)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val intent = Intent(appContext, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmReceiver.ACTION_DAILY_REFRESH
        }
        val pi = PendingIntent.getBroadcast(
            appContext,
            REQUEST_CODE_DAILY_REFRESH,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (useExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            }
        } catch (_: Exception) {
            try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            } catch (_: Exception) {
            }
        }
    }

    private fun scheduleReliableAlarmClock(
        triggerAtMillis: Long,
        operation: PendingIntent,
        useExact: Boolean,
        alarmId: String
    ) {
        try {
            if (useExact) {
                val showIntent = Intent(appContext, FajrWakeUpActivity::class.java).apply {
                    putExtra(FajrAlarmPlaybackService.EXTRA_ALARM_ID, alarmId)
                }
                val showPi = PendingIntent.getActivity(
                    appContext,
                    REQUEST_CODE_SHOW_WAKE_INFO,
                    showIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerAtMillis, showPi),
                    operation
                )
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, operation)
            }
        } catch (_: SecurityException) {
            try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, operation)
            } catch (_: Exception) {
            }
        } catch (_: Exception) {
        }
    }

    fun cancelMainAlarmSlot(slotIndex: Int) {
        val intent = Intent(appContext, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmReceiver.ACTION_TRIGGER_FAJR_ALARM
        }
        PendingIntent.getBroadcast(
            appContext,
            REQUEST_CODE_MAIN_BASE + slotIndex,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )?.let { pi ->
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    fun cancelSnoozeSlot(slotIndex: Int) {
        val intent = Intent(appContext, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmReceiver.ACTION_SNOOZE_TRIGGER
        }
        PendingIntent.getBroadcast(
            appContext,
            REQUEST_CODE_SNOOZE_BASE + slotIndex,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )?.let { pi ->
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun cancelDailyRefreshAlarm() {
        val intent = Intent(appContext, FajrAlarmReceiver::class.java).apply {
            action = FajrAlarmReceiver.ACTION_DAILY_REFRESH
        }
        PendingIntent.getBroadcast(
            appContext,
            REQUEST_CODE_DAILY_REFRESH,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )?.let { pi ->
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    companion object {
        const val REQUEST_CODE_MAIN_BASE = 6000
        const val REQUEST_CODE_SNOOZE_BASE = 6500
        const val REQUEST_CODE_SHOW_WAKE_INFO = 6995
        const val REQUEST_CODE_DAILY_REFRESH = 6999

        suspend fun rescheduleAllWithLatestPrefs(context: Context): List<FajrAlarmProfile> {
            val prefs = PreferencesRepository(context).preferencesFlow.first()
            return FajrAlarmScheduler(context).scheduleAllAlarms(prefs)
        }
    }
}
