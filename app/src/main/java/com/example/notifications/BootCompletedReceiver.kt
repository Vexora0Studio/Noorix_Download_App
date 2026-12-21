package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.repository.OfflinePrayerCalculator
import com.example.data.repository.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val TAG = "BootCompletedReceiver"

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action !in SUPPORTED_ACTIONS) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesRepository(context).preferencesFlow.first()
                val proMaxSettings = PrayerProMaxStore(context).loadSettings()
                val v2Store = com.example.data.repository.V2PersistenceStore(context)
                val v3Store = com.example.data.repository.V3PersistenceStore(context)
                val v4Store = com.example.data.repository.V4PersistenceStore(context)

                val backupTimezone = PrayerProMaxStore(context).loadOfflineScheduleBackup()
                    ?.takeIf {
                        kotlin.math.abs(it.latitude - prefs.latitude) < 0.05 &&
                            kotlin.math.abs(it.longitude - prefs.longitude) < 0.05
                    }
                    ?.timezone
                    .orEmpty()
                val schedule = OfflinePrayerCalculator.calculateSchedule(
                    latitude = prefs.latitude,
                    longitude = prefs.longitude,
                    locationLabel = prefs.customLocationLabel,
                    methodId = prefs.calculationMethodId,
                    asrSchoolId = prefs.asrSchoolId,
                    dstOffsetHours = 0,
                    timezone = backupTimezone
                )
                val smart = v4Store.loadSmartNotificationSettings()
                val dailySnapshot = v2Store.loadDailyTasks()
                val encouragingEnabled = v3Store.loadEncouragingRemindersEnabled()

                val scheduler = PrayerNotificationScheduler(context)
                scheduler.schedulePrayerReminders(
                    schedule = schedule,
                    enabled = prefs.prayerNotificationsEnabled && smart.prayerEnabled,
                    adhanPerPrayer = prefs.prayerAdhanEnabled,
                    language = prefs.language,
                    proMaxSettings = proMaxSettings,
                    dstOffsetHours = 0
                )
                scheduler.scheduleAdhkarReminders(
                    enabled = prefs.adhkarRemindersEnabled && smart.adhkarEnabled,
                    language = prefs.language,
                    dndEnabled = smart.dndEnabled,
                    dndStartHour = smart.dndStartHour,
                    dndEndHour = smart.dndEndHour
                )
                scheduler.scheduleDailyTasksReminder(
                    enabled = dailySnapshot.reminderEnabled && smart.quranReminderEnabled,
                    hour = dailySnapshot.reminderHour,
                    minute = dailySnapshot.reminderMinute,
                    language = prefs.language,
                    dndEnabled = smart.dndEnabled,
                    dndStartHour = smart.dndStartHour,
                    dndEndHour = smart.dndEndHour
                )
                scheduler.scheduleWorshipEncouragementReminders(
                    enabled = encouragingEnabled && (smart.fastingReminderEnabled || smart.eventsReminderEnabled),
                    language = prefs.language,
                    dndEnabled = smart.dndEnabled,
                    dndStartHour = smart.dndStartHour,
                    dndEndHour = smart.dndEndHour
                )
                com.example.fajralarm.FajrAlarmScheduler.rescheduleAllWithLatestPrefs(context)
                Log.i(TAG, "Rescheduled all Noorix V4.1 & V6.2 Fajr offline alarms cleanly after $action")
            } catch (e: Exception) {
                Log.e(TAG, "Failed rescheduling alarms on $action", e)
            } finally {
                pendingResult?.finish()
            }
        }
    }

    companion object {
        private val SUPPORTED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON",
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_DATE_CHANGED
        )
    }
}
