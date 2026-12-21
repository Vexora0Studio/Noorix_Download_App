package com.example.notifications

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import com.example.MainActivity
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerName
import com.example.data.model.PrayerSchedule
import com.example.data.repository.IslamicContentProvider
import com.example.data.repository.OfflinePrayerCalculator
import java.util.Calendar

class PrayerNotificationScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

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

    fun schedulePrayerReminders(
        schedule: PrayerSchedule,
        enabled: Boolean,
        adhanPerPrayer: Map<PrayerName, Boolean>,
        language: AppLanguage,
        proMaxSettings: PrayerProMaxSettings? = null,
        dstOffsetHours: Int = 0
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureNotificationChannels(manager)

        val store = PrayerProMaxStore(context)
        val settings = proMaxSettings ?: store.loadSettings()
        store.saveOfflineScheduleBackup(schedule)

        val now = System.currentTimeMillis()
        val useExact = canScheduleExactAlarms()
        val isAr = language == AppLanguage.ARABIC
        val tomorrowSchedule = OfflinePrayerCalculator.calculateTomorrowSchedule(
            latitude = schedule.latitude,
            longitude = schedule.longitude,
            locationLabel = schedule.locationLabel,
            methodId = schedule.calculationMethodId,
            asrSchoolId = 0,
            dstOffsetHours = 0,
            timezone = schedule.timezone
        )

        PrayerName.fiveDailyPrayers.forEachIndexed { index, prayer ->
            val requestCode = REQUEST_CODE_PRAYER_BASE + index
            val preRequestCode = REQUEST_CODE_PRE_PRAYER_BASE + index
            val todayEntry = schedule.entries.firstOrNull { it.prayer == prayer }
            val tomorrowEntry = tomorrowSchedule.entries.firstOrNull { it.prayer == prayer }
            val perCfg = settings.forPrayer(prayer)
            val adhanEnabledForPrayer = (adhanPerPrayer[prayer] ?: perCfg.adhanEnabled) && perCfg.adhanEnabled

            if (!enabled || todayEntry == null || todayEntry.epochMillisToday <= 0L) {
                cancelAlarm(requestCode)
                cancelAlarm(preRequestCode)
                return@forEachIndexed
            }

            // 1. Exact Prayer Time Trigger (uses genuine tomorrow astronomical time if today's passed)
            val useTomorrowForMain = todayEntry.epochMillisToday <= now
            val targetEntry = if (useTomorrowForMain && tomorrowEntry != null) tomorrowEntry else todayEntry
            val triggerAtMillis = if (useTomorrowForMain) {
                tomorrowEntry?.epochMillisToday ?: (todayEntry.epochMillisToday + 86_400_000L)
            } else {
                todayEntry.epochMillisToday
            }

            val title = if (isAr) {
                "حان الآن موعد صلاة ${prayer.titleAr}"
            } else {
                "Time for ${prayer.titleEn} Prayer"
            }
            val body = if (settings.lockScreenPrivacyMinimal) {
                if (isAr) "${targetEntry.timeFormatted} • تنبيه صلاة" else "${targetEntry.timeFormatted} • Prayer Time"
            } else {
                if (isAr) {
                    "${targetEntry.timeFormatted} • ${schedule.locationLabel}"
                } else {
                    "${targetEntry.timeFormatted} • ${schedule.locationLabel} • Tap to open Noorix"
                }
            }

            val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                action = PrayerNotificationReceiver.ACTION_PRAYER_ALERT
                putExtra(PrayerNotificationReceiver.EXTRA_TITLE, title)
                putExtra(PrayerNotificationReceiver.EXTRA_BODY, body)
                putExtra(PrayerNotificationReceiver.EXTRA_ID, requestCode)
                putExtra(PrayerNotificationReceiver.EXTRA_PLAY_ADHAN, adhanEnabledForPrayer)
                putExtra(PrayerNotificationReceiver.EXTRA_PRAYER_KEY, prayer.key)
                putExtra(PrayerNotificationReceiver.EXTRA_PRAYER_TIME, targetEntry.timeFormatted)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            scheduleReliableAlarm(triggerAtMillis, pi, useExact)

            // 2. Pre-Prayer Reminder (5 / 10 / 15 / 30 min before prayer)
            val preMins = perCfg.preReminderMinutes
            if (preMins > 0) {
                val offsetMs = preMins * 60_000L
                val todayPreMillis = todayEntry.epochMillisToday - offsetMs
                val tomorrowPreMillis = (tomorrowEntry?.epochMillisToday
                    ?: (todayEntry.epochMillisToday + 86_400_000L)) - offsetMs
                val preTriggerAt = if (todayPreMillis > now) todayPreMillis else tomorrowPreMillis
                val preEntryTime = if (todayPreMillis > now) todayEntry.timeFormatted else (tomorrowEntry?.timeFormatted ?: todayEntry.timeFormatted)

                val preTitle = if (isAr) {
                    "اقترب موعد صلاة ${prayer.titleAr}"
                } else {
                    "${prayer.titleEn} Prayer in $preMins min"
                }
                val preBody = if (isAr) {
                    "تبقّى $preMins دقيقة على أذان ${prayer.titleAr} ($preEntryTime)"
                } else {
                    "$preMins minutes remaining until ${prayer.titleEn} ($preEntryTime)"
                }
                val preIntent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                    action = PrayerNotificationReceiver.ACTION_PRE_PRAYER_REMINDER
                    putExtra(PrayerNotificationReceiver.EXTRA_TITLE, preTitle)
                    putExtra(PrayerNotificationReceiver.EXTRA_BODY, preBody)
                    putExtra(PrayerNotificationReceiver.EXTRA_ID, preRequestCode)
                    putExtra(PrayerNotificationReceiver.EXTRA_PRAYER_KEY, prayer.key)
                    putExtra(PrayerNotificationReceiver.EXTRA_PRAYER_TIME, preEntryTime)
                    putExtra(PrayerNotificationReceiver.EXTRA_PRE_MINUTES, preMins)
                }
                val prePi = PendingIntent.getBroadcast(
                    context,
                    preRequestCode,
                    preIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                scheduleReliableAlarm(preTriggerAt, prePi, useExact)
            } else {
                cancelAlarm(preRequestCode)
            }
        }

        // 3. Midnight Solar Rollover Alarm so tomorrow's times always schedule even if app stays closed
        if (enabled) {
            scheduleMidnightReschedule(useExact)
        } else {
            cancelAlarm(REQUEST_CODE_MIDNIGHT_RESCHEDULE)
        }
    }

    private fun scheduleReliableAlarm(
        triggerAtMillis: Long,
        operation: PendingIntent,
        useExact: Boolean
    ) {
        try {
            if (useExact) {
                val showIntent = PendingIntent.getActivity(
                    context,
                    REQUEST_CODE_SHOW_APP,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
                alarmManager.setAlarmClock(info, operation)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, operation)
            }
        } catch (_: SecurityException) {
            try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, operation)
            } catch (_: Exception) {
            }
        } catch (_: Exception) {
        }
    }

    private fun scheduleMidnightReschedule(useExact: Boolean) {
        val midnightCal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 5)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
            action = PrayerNotificationReceiver.ACTION_MIDNIGHT_RESCHEDULE
            putExtra(PrayerNotificationReceiver.EXTRA_ID, REQUEST_CODE_MIDNIGHT_RESCHEDULE)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_MIDNIGHT_RESCHEDULE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            if (useExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, midnightCal.timeInMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, midnightCal.timeInMillis, pi)
            }
        } catch (_: Exception) {
            try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, midnightCal.timeInMillis, pi)
            } catch (_: Exception) {
            }
        }
    }

    fun countScheduledPrayerAlarms(): Int {
        var count = 0
        for (index in PrayerName.fiveDailyPrayers.indices) {
            val code = REQUEST_CODE_PRAYER_BASE + index
            val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                action = PrayerNotificationReceiver.ACTION_PRAYER_ALERT
            }
            val existing = PendingIntent.getBroadcast(
                context,
                code,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (existing != null) count++
        }
        return count
    }

    fun scheduleAdhkarReminders(
        enabled: Boolean,
        language: AppLanguage,
        dndEnabled: Boolean = false,
        dndStartHour: Int = 22,
        dndEndHour: Int = 5
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureNotificationChannels(manager)

        val morningCode = 3001
        val eveningCode = 3002

        if (!enabled) {
            cancelAlarm(morningCode)
            cancelAlarm(eveningCode)
            return
        }

        val isAr = language == AppLanguage.ARABIC
        if (dndEnabled && isWithinQuietHours(7, dndStartHour, dndEndHour)) {
            cancelAlarm(morningCode)
        } else {
            scheduleDailyHour(
                requestCode = morningCode,
                hour = 7,
                minute = 0,
                title = if (isAr) "أذكار الصباح • نوريكس" else "Morning Adhkar • Noorix",
                body = if (isAr) "ابدأ يومك بذكر الله وطمأنينة القلب" else "Start your morning with authentic remembrance of Allah"
            )
        }
        if (dndEnabled && isWithinQuietHours(17, dndStartHour, dndEndHour)) {
            cancelAlarm(eveningCode)
        } else {
            scheduleDailyHour(
                requestCode = eveningCode,
                hour = 17,
                minute = 30,
                title = if (isAr) "أذكار المساء • نوريكس" else "Evening Adhkar • Noorix",
                body = if (isAr) "لا تنسَ أذكار المساء اليوم" else "Take a peaceful moment for your evening Adhkar"
            )
        }
    }

    fun scheduleDailyTasksReminder(
        enabled: Boolean,
        hour: Int,
        minute: Int,
        language: AppLanguage,
        dndEnabled: Boolean = false,
        dndStartHour: Int = 22,
        dndEndHour: Int = 5
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureNotificationChannels(manager)
        val dailyTaskCode = 3003
        val safeHour = hour.coerceIn(0, 23)
        if (!enabled || (dndEnabled && isWithinQuietHours(safeHour, dndStartHour, dndEndHour))) {
            cancelAlarm(dailyTaskCode)
            return
        }
        val isAr = language == AppLanguage.ARABIC
        scheduleDailyHour(
            requestCode = dailyTaskCode,
            hour = safeHour,
            minute = minute.coerceIn(0, 59),
            title = if (isAr) "مهامك الإسلامية اليومية • نوريكس" else "Daily Islamic Tasks • Noorix",
            body = if (isAr) "راجع قائمة عباداتك اليومية وتقدّمك في القرآن والأذكار" else "Review your daily worship checklist and Quran revision"
        )
    }

    fun scheduleWorshipEncouragementReminders(
        enabled: Boolean,
        language: AppLanguage,
        dndEnabled: Boolean = false,
        dndStartHour: Int = 22,
        dndEndHour: Int = 5
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureNotificationChannels(manager)
        val requestCode = 3004
        if (!enabled || (dndEnabled && isWithinQuietHours(13, dndStartHour, dndEndHour))) {
            cancelAlarm(requestCode)
            return
        }
        val isAr = language == AppLanguage.ARABIC
        val prompts = IslamicContentProvider.encouragingWorshipPrompts
        val dayIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val picked = prompts[dayIndex % prompts.size]
        val title = if (isAr) picked.first.first else picked.first.second
        val body = if (isAr) picked.second.first else picked.second.second
        scheduleDailyHour(
            requestCode = requestCode,
            hour = 13,
            minute = 30,
            title = "$title • Noorix",
            body = body
        )
    }

    private fun scheduleDailyHour(
        requestCode: Int,
        hour: Int,
        minute: Int,
        title: String,
        body: String
    ) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
            putExtra(PrayerNotificationReceiver.EXTRA_TITLE, title)
            putExtra(PrayerNotificationReceiver.EXTRA_BODY, body)
            putExtra(PrayerNotificationReceiver.EXTRA_ID, requestCode)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pi
            )
        } catch (_: Exception) {
        }
    }

    private fun cancelAlarm(requestCode: Int) {
        val intent = Intent(context, PrayerNotificationReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
        }
        val prayerAlertIntent = Intent(context, PrayerNotificationReceiver::class.java).apply {
            action = PrayerNotificationReceiver.ACTION_PRAYER_ALERT
        }
        PendingIntent.getBroadcast(
            context,
            requestCode,
            prayerAlertIntent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )?.let { alarmManager.cancel(it) }

        val preIntent = Intent(context, PrayerNotificationReceiver::class.java).apply {
            action = PrayerNotificationReceiver.ACTION_PRE_PRAYER_REMINDER
        }
        PendingIntent.getBroadcast(
            context,
            requestCode,
            preIntent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )?.let { alarmManager.cancel(it) }
    }

    companion object {
        const val REQUEST_CODE_PRAYER_BASE = 2000
        const val REQUEST_CODE_PRE_PRAYER_BASE = 2100
        const val REQUEST_CODE_MIDNIGHT_RESCHEDULE = 2999
        const val REQUEST_CODE_SHOW_APP = 2950

        const val CHANNEL_ADHAN_ALERT = "noorix_adhan_alert_v41"
        const val CHANNEL_PRE_REMINDER = "noorix_pre_prayer_v41"
        const val CHANNEL_GENERAL_REMINDERS = "noorix_prayer_reminders"

        fun ensureNotificationChannels(manager: NotificationManager) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

            // 1. Silent channel for active Adhan FGS (audio is played reliably by AdhanPlaybackService + AudioFocus)
            val adhanChannel = NotificationChannel(
                CHANNEL_ADHAN_ALERT,
                "Adhan & Prayer Mode Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "High-priority prayer notifications paired with Noorix Adhan Engine"
                setSound(null, null)
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(adhanChannel)

            // 2. Pre-prayer alerts channel with gentle default chime
            val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val preChannel = NotificationChannel(
                CHANNEL_PRE_REMINDER,
                "Pre-Prayer Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Customizable 5 to 30 minute alerts before Salah times"
                setSound(
                    defaultUri,
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(preChannel)

            // 3. General Adhkar / Daily Tasks / Encouragement reminders
            val generalChannel = NotificationChannel(
                CHANNEL_GENERAL_REMINDERS,
                "Adhkar & Daily Worship Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily Adhkar, worship tasks, and gentle Islamic reminders"
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(generalChannel)
        }

        fun isWithinQuietHours(hour: Int, startHour: Int, endHour: Int): Boolean {
            val h = ((hour % 24) + 24) % 24
            val s = ((startHour % 24) + 24) % 24
            val e = ((endHour % 24) + 24) % 24
            if (s == e) return false
            return if (s < e) {
                h in s until e
            } else {
                h >= s || h < e
            }
        }
    }
}
