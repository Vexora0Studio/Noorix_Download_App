package com.example.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class PrayerNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel(manager)

        val notificationId = intent.getIntExtra(EXTRA_ID, 1001)
        when (intent.action) {
            ACTION_STOP_ADHAN -> {
                BackgroundAdhanController.stop(context)
                manager.cancel(notificationId)
                return
            }
            ACTION_MIDNIGHT_RESCHEDULE -> {
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        rescheduleWithLatestPrefs(context)
                    } finally {
                        pending?.finish()
                    }
                }
                return
            }
        }

        val isPreReminder = intent.action == ACTION_PRE_PRAYER_REMINDER
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Noorix Prayer Reminder"
        val body = intent.getStringExtra(EXTRA_BODY) ?: "It is time for prayer."
        val playAdhanFlag = intent.getBooleanExtra(EXTRA_PLAY_ADHAN, false)
        val prayerKey = intent.getStringExtra(EXTRA_PRAYER_KEY) ?: ""
        val prayerTime = intent.getStringExtra(EXTRA_PRAYER_TIME) ?: ""
        val preMinutes = intent.getIntExtra(EXTRA_PRE_MINUTES, 0)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefsRepo = PreferencesRepository(context)
                val prefs = prefsRepo.preferencesFlow.first()
                val proMaxStore = PrayerProMaxStore(context)
                val proMaxSettings = proMaxStore.loadSettings()
                val v3Store = V3PersistenceStore(context)
                val isAr = prefs.language == AppLanguage.ARABIC
                val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val notificationsAllowed = NotificationManagerCompat.from(context).areNotificationsEnabled()

                if (isPreReminder && prayerKey.isNotBlank()) {
                    val matchedPrayer = PrayerName.fiveDailyPrayers.firstOrNull {
                        it.key.equals(prayerKey, ignoreCase = true)
                    }
                    val canonicalKey = matchedPrayer?.key ?: prayerKey
                    val preKey = "$dayKey-$canonicalKey-pre$preMinutes"
                    val isNew = proMaxStore.tryAcquireTriggerLock(preKey)
                    if (isNew) {
                        val arabicPrayerName = matchedPrayer?.titleAr ?: prayerKey
                        val engPrayerName = matchedPrayer?.titleEn ?: prayerKey
                        v3Store.appendNotificationAtomic(
                            InAppNotificationItem(
                                id = "pre-$preKey-${UUID.randomUUID()}",
                                type = InAppNotificationType.PRAYER,
                                titleAr = "اقترب موعد صلاة $arabicPrayerName",
                                titleEn = "$engPrayerName Prayer in $preMinutes min",
                                bodyAr = "تبقّى $preMinutes دقيقة على أذان $arabicPrayerName ($prayerTime)",
                                bodyEn = "$preMinutes minutes before $engPrayerName ($prayerTime)",
                                timestampMillis = System.currentTimeMillis(),
                                isRead = false,
                                actionRoute = NoorixRoutes.PRAYERS
                            )
                        )
                        if (notificationsAllowed) {
                            val preNotification = buildStandardNotification(
                                context = context,
                                channelId = PrayerNotificationScheduler.CHANNEL_PRE_REMINDER,
                                notificationId = notificationId,
                                title = title,
                                body = body,
                                prayerKey = prayerKey,
                                prayerTime = prayerTime,
                                openPrayerMode = false,
                                lockScreenVisible = proMaxSettings.lockScreenVisibility,
                                vibrationEnabled = proMaxSettings.vibrationEnabled,
                                actionRoute = NoorixRoutes.PRAYERS
                            )
                            manager.notify(notificationId, preNotification)
                        }
                    }
                    return@launch
                }

                if (prayerKey.isNotBlank()) {
                    val matchedPrayer = PrayerName.fiveDailyPrayers.firstOrNull {
                        it.key.equals(prayerKey, ignoreCase = true)
                    }
                    val canonicalKey = matchedPrayer?.key ?: prayerKey
                    val perPrayer = matchedPrayer?.let { proMaxSettings.forPrayer(it) } ?: PerPrayerSettings()
                    val prayerModeActive = proMaxSettings.prayerModeGlobalEnabled && perPrayer.prayerModeEnabled
                    val enabledForPrayer = matchedPrayer == null ||
                        ((prefs.prayerAdhanEnabled[matchedPrayer] == true) && perPrayer.adhanEnabled)
                    val shouldPlayAudio = playAdhanFlag && enabledForPrayer && !prefs.isAdhanMuted
                    val voiceId = perPrayer.voiceIdOverride ?: prefs.selectedAdhanVoiceId

                    val notifTriggerKey = "$dayKey-$canonicalKey-notif"
                    val adhanTriggerKey = "$dayKey-$canonicalKey-adhan"

                    // Always record the prayer event inside Noorix In-App Notification Center once per prayer
                    if (proMaxStore.tryAcquireTriggerLock(notifTriggerKey)) {
                        val arName = matchedPrayer?.titleAr ?: prayerKey
                        val enName = matchedPrayer?.titleEn ?: prayerKey
                        v3Store.appendNotificationAtomic(
                            InAppNotificationItem(
                                id = "prayer-$notifTriggerKey-${UUID.randomUUID()}",
                                type = InAppNotificationType.PRAYER,
                                titleAr = "حان موعد صلاة $arName",
                                titleEn = "Time for $enName Prayer",
                                bodyAr = "$prayerTime • ${prefs.customLocationLabel}",
                                bodyEn = "$prayerTime • ${prefs.customLocationLabel}",
                                timestampMillis = System.currentTimeMillis(),
                                isRead = false,
                                actionRoute = NoorixRoutes.PRAYERS
                            )
                        )
                    }

                    val canPlayFreshAdhan = shouldPlayAudio &&
                        prefs.lastTriggeredPrayerKey != "$dayKey-$canonicalKey" &&
                        proMaxStore.tryAcquireTriggerLock(adhanTriggerKey)

                    if (canPlayFreshAdhan) {
                        prefsRepo.setLastTriggeredPrayerKey("$dayKey-$canonicalKey")
                        AdhanPlaybackService.startAdhan(
                            context = context,
                            notificationId = notificationId,
                            title = title,
                            body = body,
                            voiceId = voiceId,
                            volume = prefs.adhanVolume,
                            isMuted = prefs.isAdhanMuted,
                            soundMode = proMaxSettings.soundMode,
                            prayerKey = prayerKey,
                            prayerTime = prayerTime,
                            prayerModeEnabled = prayerModeActive,
                            lockScreenVisible = proMaxSettings.lockScreenVisibility,
                            vibrationEnabled = proMaxSettings.vibrationEnabled,
                            isArabic = isAr,
                            triggerKey = adhanTriggerKey
                        )
                    } else if (notificationsAllowed) {
                        // Silent or fallback notification without duplicating Adhan audio
                        val openIntent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                            putExtra(EXTRA_PLAY_ADHAN, false)
                            putExtra(EXTRA_OPEN_PRAYER_MODE, prayerModeActive)
                            putExtra(EXTRA_PRAYER_KEY, prayerKey)
                            putExtra(EXTRA_PRAYER_TIME, prayerTime)
                        }
                        val openPi = PendingIntent.getActivity(
                            context,
                            notificationId,
                            openIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        val builder = NotificationCompat.Builder(context, PrayerNotificationScheduler.CHANNEL_PRE_REMINDER)
                            .setSmallIcon(R.mipmap.ic_launcher)
                            .setContentTitle(title)
                            .setContentText(body)
                            .setPriority(NotificationCompat.PRIORITY_HIGH)
                            .setCategory(NotificationCompat.CATEGORY_ALARM)
                            .setVisibility(
                                if (proMaxSettings.lockScreenVisibility) {
                                    NotificationCompat.VISIBILITY_PUBLIC
                                } else {
                                    NotificationCompat.VISIBILITY_PRIVATE
                                }
                            )
                            .setAutoCancel(true)
                            .setContentIntent(openPi)
                            .addAction(
                                R.mipmap.ic_launcher,
                                if (isAr) "فتح نوريكس" else "Open Noorix",
                                openPi
                            )

                        if (!proMaxSettings.vibrationEnabled) {
                            builder.setVibrate(longArrayOf(0L))
                        }
                        if (prayerModeActive && canPostFullScreenIntent(manager)) {
                            builder.setFullScreenIntent(openPi, true)
                        }
                        manager.notify(notificationId, builder.build())
                    }

                    // Reschedule tomorrow's exact solar cycle cleanly with DST offset
                    rescheduleWithLatestPrefs(context)
                    return@launch
                }

                // General reminders (Adhkar / Daily Tasks / Encouraging reminders)
                val notifType = when (notificationId) {
                    3001, 3002 -> InAppNotificationType.ADHKAR
                    3003 -> InAppNotificationType.SYSTEM
                    else -> InAppNotificationType.REMINDER
                }
                val route = when (notificationId) {
                    3001, 3002 -> NoorixRoutes.ADHKAR
                    3003 -> NoorixRoutes.DAILY_TASKS
                    else -> NoorixRoutes.HOME
                }
                v3Store.appendNotificationAtomic(
                    InAppNotificationItem(
                        id = "rem-$dayKey-$notificationId-${UUID.randomUUID()}",
                        type = notifType,
                        titleAr = title,
                        titleEn = title,
                        bodyAr = body,
                        bodyEn = body,
                        timestampMillis = System.currentTimeMillis(),
                        isRead = false,
                        actionRoute = route
                    )
                )
                if (notificationsAllowed) {
                    val notif = buildStandardNotification(
                        context = context,
                        channelId = PrayerNotificationScheduler.CHANNEL_GENERAL_REMINDERS,
                        notificationId = notificationId,
                        title = title,
                        body = body,
                        prayerKey = "",
                        prayerTime = "",
                        openPrayerMode = false,
                        lockScreenVisible = proMaxSettings.lockScreenVisibility,
                        vibrationEnabled = proMaxSettings.vibrationEnabled,
                        actionRoute = route
                    )
                    manager.notify(notificationId, notif)
                }
            } finally {
                pendingResult?.finish()
            }
        }
    }

    private fun canPostFullScreenIntent(manager: NotificationManager): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            try {
                manager.canUseFullScreenIntent()
            } catch (_: Exception) {
                false
            }
        } else {
            true
        }
    }

    private fun buildStandardNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String,
        prayerKey: String,
        prayerTime: String,
        openPrayerMode: Boolean,
        lockScreenVisible: Boolean,
        vibrationEnabled: Boolean,
        actionRoute: String
    ): android.app.Notification {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_PLAY_ADHAN, false)
            putExtra(EXTRA_OPEN_PRAYER_MODE, openPrayerMode)
            putExtra(EXTRA_PRAYER_KEY, prayerKey)
            putExtra(EXTRA_PRAYER_TIME, prayerTime)
            putExtra(EXTRA_ACTION_ROUTE, actionRoute)
        }
        val openPi = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(
                if (lockScreenVisible) NotificationCompat.VISIBILITY_PUBLIC else NotificationCompat.VISIBILITY_PRIVATE
            )
            .setAutoCancel(true)
            .setContentIntent(openPi)
            .apply {
                if (!vibrationEnabled) setVibrate(longArrayOf(0L))
            }
            .build()
    }

    companion object {
        const val CHANNEL_ID = PrayerNotificationScheduler.CHANNEL_GENERAL_REMINDERS
        const val ACTION_PRAYER_ALERT = "com.example.noorix.ACTION_PRAYER_ALERT"
        const val ACTION_STOP_ADHAN = "com.example.noorix.ACTION_STOP_ADHAN"
        const val ACTION_PRE_PRAYER_REMINDER = "com.example.noorix.ACTION_PRE_PRAYER_REMINDER"
        const val ACTION_MIDNIGHT_RESCHEDULE = "com.example.noorix.ACTION_MIDNIGHT_RESCHEDULE"

        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_ID = "extra_id"
        const val EXTRA_PLAY_ADHAN = "extra_play_adhan"
        const val EXTRA_OPEN_PRAYER_MODE = "extra_open_prayer_mode"
        const val EXTRA_PRAYER_KEY = "extra_prayer_key"
        const val EXTRA_PRAYER_TIME = "extra_prayer_time"
        const val EXTRA_PRE_MINUTES = "extra_pre_minutes"
        const val EXTRA_ACTION_ROUTE = "extra_action_route"

        fun ensureChannel(manager: NotificationManager) {
            PrayerNotificationScheduler.ensureNotificationChannels(manager)
        }

        suspend fun rescheduleWithLatestPrefs(context: Context) {
            val prefs = PreferencesRepository(context).preferencesFlow.first()
            val proMaxStore = PrayerProMaxStore(context)
            val proMaxSettings = proMaxStore.loadSettings()
            val backupTimezone = proMaxStore.loadOfflineScheduleBackup()
                ?.takeIf {
                    kotlin.math.abs(it.latitude - prefs.latitude) < 0.05 &&
                        kotlin.math.abs(it.longitude - prefs.longitude) < 0.05
                }
                ?.timezone
                .orEmpty()
            val nextSchedule = OfflinePrayerCalculator.calculateSchedule(
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                locationLabel = prefs.customLocationLabel,
                methodId = prefs.calculationMethodId,
                asrSchoolId = prefs.asrSchoolId,
                dstOffsetHours = 0,
                timezone = backupTimezone
            )
            PrayerNotificationScheduler(context).schedulePrayerReminders(
                schedule = nextSchedule,
                enabled = prefs.prayerNotificationsEnabled,
                adhanPerPrayer = prefs.prayerAdhanEnabled,
                language = prefs.language,
                proMaxSettings = proMaxSettings,
                dstOffsetHours = 0
            )
            com.example.fajralarm.FajrAlarmScheduler.rescheduleAllWithLatestPrefs(context)
        }
    }
}
