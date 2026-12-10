package com.example.fajralarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerName
import com.example.data.repository.InAppNotificationItem
import com.example.data.repository.InAppNotificationType
import com.example.data.repository.OfflinePrayerCalculator
import com.example.data.repository.PreferencesRepository
import com.example.data.repository.V3PersistenceStore
import com.example.ui.navigation.NoorixRoutes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * BroadcastReceiver handling NOORIX V6.2 Smart Fajr Alarm triggers, Snooze re-triggers,
 * Dismiss/Snooze notification actions, and daily Fajr recalculation rollovers.
 */
class FajrAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                handleAction(context, intent, action)
            } finally {
                pendingResult?.finish()
            }
        }
    }

    private suspend fun handleAction(context: Context, intent: Intent, action: String) {
        val store = FajrAlarmStore(context)
        val scheduler = FajrAlarmScheduler(context)
        val prefs = PreferencesRepository(context).preferencesFlow.first()
        val isArabic = prefs.language == AppLanguage.ARABIC
        val alarmId = intent.getStringExtra(FajrAlarmPlaybackService.EXTRA_ALARM_ID).orEmpty()
        val triggerKey = intent.getStringExtra(FajrAlarmPlaybackService.EXTRA_TRIGGER_KEY).orEmpty()
        val isTest = intent.getBooleanExtra(FajrAlarmPlaybackService.EXTRA_IS_TEST, false)

        when (action) {
            ACTION_DISMISS_ALARM -> {
                val targetId = alarmId.ifBlank { store.loadActiveRingingState().alarmId }
                if (targetId.isNotBlank()) {
                    scheduler.dismissAlarm(
                        alarmId = targetId,
                        isTest = isTest,
                        preferences = prefs
                    )
                } else {
                    FajrAlarmPlaybackService.stopAlarm(context)
                    store.saveActiveRingingState(FajrActiveRingingState())
                }
            }

            ACTION_SNOOZE_ALARM -> {
                val active = store.loadActiveRingingState()
                val targetId = alarmId.ifBlank { active.alarmId }
                val mins = intent.getIntExtra(
                    FajrAlarmPlaybackService.EXTRA_SNOOZE_MINUTES,
                    active.snoozeMinutes.coerceIn(1, 60)
                )
                if (targetId.isNotBlank()) {
                    scheduler.snoozeAlarm(
                        alarmId = targetId,
                        snoozeMinutes = mins,
                        isTest = isTest,
                        preferences = prefs
                    )
                }
            }

            ACTION_DAILY_REFRESH -> {
                scheduler.scheduleAllAlarms(prefs)
            }

            ACTION_TRIGGER_FAJR_ALARM -> {
                val profile = store.getAlarmById(alarmId) ?: return
                // 1. Respect disable/delete state immediately
                if (!profile.enabled) return

                // 2. Reject stale old alarms if user changed Fajr method, city, DST, or offset
                if (triggerKey.isNotBlank() &&
                    profile.scheduledTriggerKey.isNotBlank() &&
                    profile.scheduledTriggerKey != triggerKey
                ) {
                    return
                }

                val targetDayKey = intent.getStringExtra(EXTRA_TARGET_DAY_KEY).orEmpty()
                    .ifBlank { FajrAlarmCalculator.formatDayKey(System.currentTimeMillis()) }

                // 3. Prevent duplicate firing on the same calendar day once dismissed
                if (profile.dismissedDateKey == targetDayKey) {
                    return
                }

                // 4. Atomic cross-component trigger deduplication lock
                if (!store.tryAcquireFajrTriggerLock(triggerKey)) {
                    return
                }

                val todaySchedule = OfflinePrayerCalculator.calculateSchedule(
                    latitude = prefs.latitude,
                    longitude = prefs.longitude,
                    locationLabel = prefs.customLocationLabel,
                    methodId = prefs.calculationMethodId,
                    asrSchoolId = prefs.asrSchoolId,
                    dstOffsetHours = prefs.dstOffsetHours
                )
                val todayFajr = todaySchedule.entries.firstOrNull { it.prayer == PrayerName.FAJR }
                val fajrFormatted = intent.getStringExtra(FajrAlarmPlaybackService.EXTRA_FAJR_TIME)
                    ?.takeIf { it.isNotBlank() }
                    ?: todayFajr?.timeFormatted
                    ?: "--:--"
                val fajrEpoch = intent.getLongExtra(
                    FajrAlarmPlaybackService.EXTRA_FAJR_EPOCH,
                    todayFajr?.epochMillisToday ?: System.currentTimeMillis()
                )
                val locationLabel = intent.getStringExtra(FajrAlarmPlaybackService.EXTRA_LOCATION_LABEL)
                    ?.takeIf { it.isNotBlank() }
                    ?: prefs.customLocationLabel

                FajrAlarmPlaybackService.startAlarm(
                    context = context,
                    profile = profile,
                    triggerKey = triggerKey,
                    fajrTimeFormatted = fajrFormatted,
                    fajrEpochMillis = fajrEpoch,
                    locationLabel = locationLabel,
                    isSnooze = false,
                    isTest = false,
                    isArabic = isArabic
                )
                if (profile.lockScreenWakeEnabled) {
                    scheduler.launchWakeUpActivity(profile.id, triggerKey)
                }

                V3PersistenceStore(context).appendNotificationAtomic(
                    InAppNotificationItem(
                        id = "fajr-alarm-$triggerKey-${UUID.randomUUID()}",
                        type = InAppNotificationType.PRAYER,
                        titleAr = "منبه الفجر • ${profile.label}",
                        titleEn = "Fajr Alarm • ${profile.label}",
                        bodyAr = "حان وقت الاستيقاظ لصلاة الفجر (أذان الفجر: $fajrFormatted)",
                        bodyEn = "Time to wake up for Fajr Prayer (Fajr Adhan: $fajrFormatted)",
                        timestampMillis = System.currentTimeMillis(),
                        isRead = false,
                        actionRoute = NoorixRoutes.FAJR_ALARM
                    )
                )

                // Clear active snooze and schedule tomorrow's solar shift cleanly
                val updated = profile.copy(
                    lastSnoozeUntilMillis = 0L,
                    dismissedDateKey = ""
                )
                val nextList = store.upsertAlarm(updated)
                scheduler.scheduleAllAlarms(
                    preferences = prefs,
                    alarmsOverride = nextList,
                    nowMillis = System.currentTimeMillis() + 60_000L
                )
            }

            ACTION_SNOOZE_TRIGGER -> {
                val profile = store.getAlarmById(alarmId) ?: FajrAlarmStore.defaultPrimaryAlarm()
                if (!isTest && !profile.enabled) return
                if (!store.tryAcquireFajrTriggerLock(triggerKey)) return

                val fajrFormatted = intent.getStringExtra(FajrAlarmPlaybackService.EXTRA_FAJR_TIME)
                    ?.takeIf { it.isNotBlank() } ?: "--:--"
                val fajrEpoch = intent.getLongExtra(FajrAlarmPlaybackService.EXTRA_FAJR_EPOCH, 0L)
                val locationLabel = intent.getStringExtra(FajrAlarmPlaybackService.EXTRA_LOCATION_LABEL)
                    ?.takeIf { it.isNotBlank() } ?: prefs.customLocationLabel

                if (!isTest) {
                    store.upsertAlarm(profile.copy(lastSnoozeUntilMillis = 0L))
                }

                FajrAlarmPlaybackService.startAlarm(
                    context = context,
                    profile = profile,
                    triggerKey = triggerKey,
                    fajrTimeFormatted = fajrFormatted,
                    fajrEpochMillis = fajrEpoch,
                    locationLabel = locationLabel,
                    isSnooze = true,
                    isTest = isTest,
                    isArabic = isArabic
                )
                if (profile.lockScreenWakeEnabled) {
                    scheduler.launchWakeUpActivity(profile.id, triggerKey)
                }
            }
        }
    }

    companion object {
        const val ACTION_TRIGGER_FAJR_ALARM = "com.example.noorix.fajr.ACTION_TRIGGER"
        const val ACTION_SNOOZE_TRIGGER = "com.example.noorix.fajr.ACTION_SNOOZE_TRIGGER"
        const val ACTION_DISMISS_ALARM = "com.example.noorix.fajr.ACTION_DISMISS"
        const val ACTION_SNOOZE_ALARM = "com.example.noorix.fajr.ACTION_SNOOZE"
        const val ACTION_DAILY_REFRESH = "com.example.noorix.fajr.ACTION_DAILY_REFRESH"

        const val EXTRA_TARGET_DAY_KEY = "extra_fajr_target_day_key"
    }
}
