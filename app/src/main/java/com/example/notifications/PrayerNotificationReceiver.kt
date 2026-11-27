package com.example.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerName
import com.example.data.repository.OfflinePrayerCalculator
import com.example.data.repository.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PrayerNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel(manager)

        val notificationId = intent.getIntExtra(EXTRA_ID, 1001)
        if (intent.action == ACTION_STOP_ADHAN) {
            BackgroundAdhanController.stop()
            manager.cancel(notificationId)
            return
        }

        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Noorix Prayer Reminder"
        val body = intent.getStringExtra(EXTRA_BODY) ?: "It is time for prayer."
        val playAdhanFlag = intent.getBooleanExtra(EXTRA_PLAY_ADHAN, false)
        val prayerKey = intent.getStringExtra(EXTRA_PRAYER_KEY) ?: ""
        val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME) ?: ""

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefsRepo = PreferencesRepository(context)
                val prefs = prefsRepo.preferencesFlow.first()
                val isAr = prefs.language == AppLanguage.ARABIC
                val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val triggerKey = if (prayerKey.isNotBlank()) "$dayKey-$prayerKey" else ""

                val launchIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(EXTRA_PLAY_ADHAN, playAdhanFlag)
                    putExtra(EXTRA_PRAYER_KEY, prayerKey)
                    putExtra(EXTRA_PRAYER_TIME, prayerTime)
                }
                val openPendingIntent = PendingIntent.getActivity(
                    context,
                    notificationId,
                    launchIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_ALARM)
                    .setAutoCancel(true)
                    .setContentIntent(openPendingIntent)
                    .addAction(
                        R.mipmap.ic_launcher,
                        if (isAr) "فتح نوريكس" else "Open Noorix",
                        openPendingIntent
                    )

                if (playAdhanFlag && prayerKey.isNotBlank()) {
                    val stopIntent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                        action = ACTION_STOP_ADHAN
                        putExtra(EXTRA_ID, notificationId)
                    }
                    val stopPi = PendingIntent.getBroadcast(
                        context,
                        notificationId + 500,
                        stopIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    builder.addAction(
                        R.mipmap.ic_launcher,
                        if (isAr) "إيقاف الأذان" else "Stop Adhan",
                        stopPi
                    )

                    val matchedPrayer = PrayerName.fiveDailyPrayers.firstOrNull { it.key == prayerKey }
                    val enabledForPrayer = matchedPrayer == null || (prefs.prayerAdhanEnabled[matchedPrayer] == true)
                    val notAlreadyTriggered = triggerKey.isNotBlank() && prefs.lastTriggeredPrayerKey != triggerKey

                    if (enabledForPrayer && !prefs.isAdhanMuted && notAlreadyTriggered) {
                        val startedLocal = BackgroundAdhanController.playLocalIfReady(
                            context = context,
                            voiceId = prefs.selectedAdhanVoiceId,
                            volume = prefs.adhanVolume,
                            isMuted = prefs.isAdhanMuted,
                            triggerKey = triggerKey
                        )
                        if (startedLocal) {
                            prefsRepo.setLastTriggeredPrayerKey(triggerKey)
                        }
                    }

                    // Reschedule tomorrow's cycle automatically offline
                    val nextSchedule = OfflinePrayerCalculator.calculateSchedule(
                        latitude = prefs.latitude,
                        longitude = prefs.longitude,
                        locationLabel = prefs.customLocationLabel,
                        methodId = prefs.calculationMethodId,
                        asrSchoolId = prefs.asrSchoolId
                    )
                    PrayerNotificationScheduler(context).schedulePrayerReminders(
                        schedule = nextSchedule,
                        enabled = prefs.prayerNotificationsEnabled,
                        adhanPerPrayer = prefs.prayerAdhanEnabled,
                        language = prefs.language
                    )
                }

                manager.notify(notificationId, builder.build())
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val CHANNEL_ID = "noorix_prayer_reminders"
        const val ACTION_STOP_ADHAN = "com.example.noorix.ACTION_STOP_ADHAN"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_ID = "extra_id"
        const val EXTRA_PLAY_ADHAN = "extra_play_adhan"
        const val EXTRA_PRAYER_KEY = "extra_prayer_key"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"

        fun ensureChannel(manager: NotificationManager) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Prayer & Adhkar Reminders",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifications for daily Salah times and Adhkar reminders"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }
}
