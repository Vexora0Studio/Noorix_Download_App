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
                val schedule = OfflinePrayerCalculator.calculateSchedule(
                    latitude = prefs.latitude,
                    longitude = prefs.longitude,
                    locationLabel = prefs.customLocationLabel,
                    methodId = prefs.calculationMethodId,
                    asrSchoolId = prefs.asrSchoolId
                )
                val scheduler = PrayerNotificationScheduler(context)
                scheduler.schedulePrayerReminders(
                    schedule = schedule,
                    enabled = prefs.prayerNotificationsEnabled,
                    adhanPerPrayer = prefs.prayerAdhanEnabled,
                    language = prefs.language
                )
                scheduler.scheduleAdhkarReminders(
                    enabled = prefs.adhkarRemindersEnabled,
                    language = prefs.language
                )
                Log.i(TAG, "Rescheduled offline Noorix alarms after $action")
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
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED
        )
    }
}
