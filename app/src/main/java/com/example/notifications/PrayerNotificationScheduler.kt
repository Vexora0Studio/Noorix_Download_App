package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerName
import com.example.data.model.PrayerSchedule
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
        language: AppLanguage
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        PrayerNotificationReceiver.ensureChannel(manager)

        val now = System.currentTimeMillis()
        val useExact = canScheduleExactAlarms()

        PrayerName.fiveDailyPrayers.forEachIndexed { index, prayer ->
            val requestCode = 2000 + index
            val entry = schedule.entries.firstOrNull { it.prayer == prayer }
            if (!enabled || entry == null || entry.epochMillisToday <= 0L) {
                cancelAlarm(requestCode)
                return@forEachIndexed
            }

            // If today's prayer time already passed, schedule tomorrow's occurrence so Fajr/etc. never get dropped.
            val triggerAtMillis = if (entry.epochMillisToday <= now) {
                entry.epochMillisToday + 86_400_000L
            } else {
                entry.epochMillisToday
            }

            val isAr = language == AppLanguage.ARABIC
            val title = if (isAr) {
                "حان الآن موعد صلاة ${prayer.titleAr}"
            } else {
                "Time for ${prayer.titleEn} Prayer"
            }
            val body = if (isAr) {
                "${entry.timeFormatted} • ${schedule.locationLabel}"
            } else {
                "${entry.timeFormatted} • ${schedule.locationLabel} • Tap to open Noorix"
            }

            val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                putExtra(PrayerNotificationReceiver.EXTRA_TITLE, title)
                putExtra(PrayerNotificationReceiver.EXTRA_BODY, body)
                putExtra(PrayerNotificationReceiver.EXTRA_ID, requestCode)
                putExtra(PrayerNotificationReceiver.EXTRA_PLAY_ADHAN, adhanPerPrayer[prayer] == true)
                putExtra(PrayerNotificationReceiver.EXTRA_PRAYER_KEY, prayer.key)
                putExtra(PrayerNotificationReceiver.EXTRA_PRAYER_TIME, entry.timeFormatted)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            try {
                if (useExact) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
                }
            } catch (_: SecurityException) {
                try {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
                } catch (_: Exception) {
                }
            } catch (_: Exception) {
            }
        }
    }

    fun scheduleAdhkarReminders(enabled: Boolean, language: AppLanguage) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        PrayerNotificationReceiver.ensureChannel(manager)

        val morningCode = 3001
        val eveningCode = 3002

        if (!enabled) {
            cancelAlarm(morningCode)
            cancelAlarm(eveningCode)
            return
        }

        val isAr = language == AppLanguage.ARABIC
        scheduleDailyHour(
            requestCode = morningCode,
            hour = 7,
            minute = 0,
            title = if (isAr) "أذكار الصباح • نوريكس" else "Morning Adhkar • Noorix",
            body = if (isAr) "ابدأ يومك بذكر الله وطمأنينة القلب" else "Start your morning with authentic remembrance of Allah"
        )
        scheduleDailyHour(
            requestCode = eveningCode,
            hour = 17,
            minute = 30,
            title = if (isAr) "أذكار المساء • نوريكس" else "Evening Adhkar • Noorix",
            body = if (isAr) "لا تنسَ أذكار المساء اليوم" else "Take a peaceful moment for your evening Adhkar"
        )
    }

    fun scheduleDailyTasksReminder(
        enabled: Boolean,
        hour: Int,
        minute: Int,
        language: AppLanguage
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        PrayerNotificationReceiver.ensureChannel(manager)
        val dailyTaskCode = 3003
        if (!enabled) {
            cancelAlarm(dailyTaskCode)
            return
        }
        val isAr = language == AppLanguage.ARABIC
        scheduleDailyHour(
            requestCode = dailyTaskCode,
            hour = hour.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59),
            title = if (isAr) "مهامك الإسلامية اليومية • نوريكس" else "Daily Islamic Tasks • Noorix",
            body = if (isAr) "راجع قائمة عباداتك اليومية وتقدّمك في القرآن والأذكار" else "Review your daily worship checklist and Quran revision"
        )
    }

    fun scheduleWorshipEncouragementReminders(enabled: Boolean, language: AppLanguage) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        PrayerNotificationReceiver.ensureChannel(manager)
        val requestCode = 3004
        if (!enabled) {
            cancelAlarm(requestCode)
            return
        }
        val isAr = language == AppLanguage.ARABIC
        val prompts = com.example.data.repository.IslamicContentProvider.encouragingWorshipPrompts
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
    }
}
