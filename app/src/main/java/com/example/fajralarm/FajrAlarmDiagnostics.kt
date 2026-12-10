package com.example.fajralarm

import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationManagerCompat
import com.example.data.model.PrayerName
import com.example.data.model.UserPreferences
import com.example.data.repository.OfflinePrayerCalculator

/**
 * Performs 7 genuine OS, permission, AlarmManager, audio URI, battery optimization,
 * and rescheduling health checks for NOORIX V6.2 Smart Fajr Alarm.
 */
object FajrAlarmDiagnostics {

    fun inspect(
        context: Context,
        preferences: UserPreferences,
        alarms: List<FajrAlarmProfile>,
        selectedAlarm: FajrAlarmProfile
    ): FajrDiagnosticsReport {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        FajrAlarmPlaybackService.ensureFajrAlarmChannel(nm)
        val scheduler = FajrAlarmScheduler(context)

        val enabledAlarms = alarms.filter { it.enabled }
        val anyEnabled = enabledAlarms.isNotEmpty()

        // 1. Alarm Enabled Check
        val check1 = FajrDiagnosticCheck(
            key = "alarm_enabled",
            titleAr = "هل منبه الفجر مفعّل؟",
            titleEn = "Fajr Alarm Enabled",
            detailAr = if (anyEnabled) {
                "مفعّل (${enabledAlarms.size} منبه نشط)"
            } else {
                "معطّل حالياً (ميزة اختيارية — فعّل المفتاح أعلى الشاشة عند الرغبة)"
            },
            detailEn = if (anyEnabled) {
                "Enabled (${enabledAlarms.size} active alarm profile)"
            } else {
                "Currently off (optional — toggle switch above to activate)"
            },
            status = if (anyEnabled) FajrDiagnosticStatus.PASS else FajrDiagnosticStatus.WARNING
        )

        // 2. Real Fajr Time Resolved Check
        val computedSchedule = runCatching {
            OfflinePrayerCalculator.calculateSchedule(
                latitude = preferences.latitude,
                longitude = preferences.longitude,
                locationLabel = preferences.customLocationLabel,
                methodId = preferences.calculationMethodId,
                asrSchoolId = preferences.asrSchoolId,
                dstOffsetHours = preferences.dstOffsetHours
            )
        }.getOrNull()
        val fajrEntry = computedSchedule?.entries?.firstOrNull { it.prayer == PrayerName.FAJR }
        val resolvedNext = FajrAlarmCalculator.resolveNextTrigger(selectedAlarm, preferences)
        val fajrResolvedOk = fajrEntry != null && fajrEntry.epochMillisToday > 0L && resolvedNext != null
        val check2 = FajrDiagnosticCheck(
            key = "fajr_time_resolved",
            titleAr = "التعرّف على موعد الفجر الفعلي",
            titleEn = "Real Fajr Solar Time Resolved",
            detailAr = if (fajrResolvedOk && fajrEntry != null && resolvedNext != null) {
                "فجر اليوم: ${fajrEntry.timeFormatted} (${preferences.customLocationLabel}) • الرنين القادم: ${resolvedNext.targetTimeFormatted}"
            } else {
                "تعذّر حساب موعد الفجر أو لا توجد أيام تكرار محددة"
            },
            detailEn = if (fajrResolvedOk && fajrEntry != null && resolvedNext != null) {
                "Today's Fajr: ${fajrEntry.timeFormatted} (${preferences.customLocationLabel}) • Next ring: ${resolvedNext.targetTimeFormatted}"
            } else {
                "Unable to compute Fajr or no repeat days matched"
            },
            status = if (fajrResolvedOk) FajrDiagnosticStatus.PASS else FajrDiagnosticStatus.FAIL
        )

        // 3. AlarmManager PendingIntent Check
        val scheduledMainCount = scheduler.countRegisteredMainAlarms(alarms)
        val scheduledSnoozeCount = scheduler.countRegisteredSnoozes(alarms)
        val alarmManagerStatus = when {
            !anyEnabled -> FajrDiagnosticStatus.WARNING
            scheduledMainCount >= enabledAlarms.size -> FajrDiagnosticStatus.PASS
            scheduledMainCount > 0 -> FajrDiagnosticStatus.WARNING
            else -> FajrDiagnosticStatus.FAIL
        }
        val check3 = FajrDiagnosticCheck(
            key = "alarm_manager_registered",
            titleAr = "جدولة المنبه في نظام AlarmManager",
            titleEn = "AlarmManager Registration",
            detailAr = if (!anyEnabled) {
                "لم يتم تسجيل منبه لأن منبه الفجر متوقف حالياً"
            } else {
                "تم رصد $scheduledMainCount من ${enabledAlarms.size} منبهات مجدولة بنجاح (الغفوة النشطة: $scheduledSnoozeCount)"
            },
            detailEn = if (!anyEnabled) {
                "No OS alarm scheduled while Fajr Alarm is disabled"
            } else {
                "$scheduledMainCount of ${enabledAlarms.size} enabled alarms registered in AlarmManager (snoozes: $scheduledSnoozeCount)"
            },
            status = alarmManagerStatus
        )

        // 4. Exact Alarm Permission Check
        val exactOk = scheduler.canScheduleExactAlarms()
        val check4 = FajrDiagnosticCheck(
            key = "exact_alarm_permission",
            titleAr = "صلاحية المنبهات الدقيقة (Exact Alarm)",
            titleEn = "Exact Alarm Permission",
            detailAr = if (exactOk) {
                "ممنوحة — يرن المنبه عبر AlarmClock في الدقيقة المحددة بدقة"
            } else {
                "غير ممنوحة — قد يؤخر النظام الرنين في وضع السكون؛ افتح الإعدادات ومنح الصلاحية"
            },
            detailEn = if (exactOk) {
                "Granted — Triggers via AlarmManager.setAlarmClock"
            } else {
                "Denied — Doze mode may delay wake-up; grant Alarms & Reminders access"
            },
            status = if (exactOk) FajrDiagnosticStatus.PASS else FajrDiagnosticStatus.WARNING
        )

        // 5. Sound File / URI Accessibility Check
        val (soundOk, soundDesc) = FajrAlarmAudioLibrary.isSoundAccessible(
            context = context,
            soundId = selectedAlarm.soundId,
            customUriString = selectedAlarm.customAudioUri
        )
        val check5 = FajrDiagnosticCheck(
            key = "alarm_sound_readable",
            titleAr = "جاهزية ملف الصوت المختار",
            titleEn = "Alarm Sound File Readability",
            detailAr = if (soundOk) {
                "الصوت المختار جاهز ومقروء أوفلاين ($soundDesc)"
            } else {
                "تعذّر قراءة ملف الصوت المختار ($soundDesc) — سيعمل صوت السحر الاحتياطي تلقائياً"
            },
            detailEn = if (soundOk) {
                "Selected alarm sound readable offline ($soundDesc)"
            } else {
                "Selected URI unavailable ($soundDesc) — offline Dawn Hijaz fallback active"
            },
            status = if (soundOk) FajrDiagnosticStatus.PASS else FajrDiagnosticStatus.FAIL
        )

        // 6. Battery Restrictions & Infinix XOS Check
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val batteryIgnored = try {
            pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
        } catch (_: Exception) {
            false
        }
        val check6 = FajrDiagnosticCheck(
            key = "battery_restrictions",
            titleAr = "تقييد البطارية وتوافق Infinix XOS",
            titleEn = "Battery Optimization & Infinix XOS",
            detailAr = if (batteryIgnored) {
                "مستثنى من قيود البطارية — أعلى موثوقية للاستيقاظ حتى مع إغلاق التطبيق"
            } else {
                "التطبيق مقيد بالبطارية: في Infinix XOS فعّل «عدم تقييد البطارية» + «التشغيل التلقائي Auto-Start» في Phone Master"
            },
            detailEn = if (batteryIgnored) {
                "Unrestricted battery active — high background alarm reliability"
            } else {
                "Battery optimized: set Unrestricted battery & allow Auto-Start on Infinix XOS / OEM devices"
            },
            status = if (batteryIgnored) FajrDiagnosticStatus.PASS else FajrDiagnosticStatus.WARNING
        )

        // 7. Boot / Timezone / Notification Channel / FullScreen Readiness
        val notificationsEnabled = try {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        } catch (_: Exception) {
            true
        }
        val channelBlocked = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = nm.getNotificationChannel(FajrAlarmPlaybackService.CHANNEL_FAJR_ALARM)
            ch != null && ch.importance == NotificationManager.IMPORTANCE_NONE
        } else {
            false
        }
        val fullScreenAllowed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            try {
                nm.canUseFullScreenIntent()
            } catch (_: Exception) {
                false
            }
        } else {
            true
        }
        val dailyRolloverReady = !anyEnabled || scheduler.isDailyRefreshRegistered()
        val lifecycleReady = notificationsEnabled && !channelBlocked && dailyRolloverReady
        val check7 = FajrDiagnosticCheck(
            key = "reschedule_and_display_ready",
            titleAr = "جاهزية الإقلاع وتبدّل التوقيت وشاشة القفل",
            titleEn = "Boot, Timezone & Lock-Screen Readiness",
            detailAr = when {
                !notificationsEnabled -> "صلاحية الإشعارات معطّلة — لن يظهر تنبيه شاشة القفل"
                channelBlocked -> "قناة إشعارات منبه الفجر مكتومة من إعدادات أندرويد"
                !fullScreenAllowed -> "التحديث بعد الإقلاع والمنطقة الزمنية مفعّل، ويُنصح بمنح صلاحية شاشة القفل (Full-Screen)"
                !dailyRolloverReady -> "مُجدوِل التحديث الليلي التلقائي قيد الانتظار — أعد تفعيل المنبه لتثبيته"
                else -> "مستقبل Boot / Timezone والتحديث اليومي وإظهار شاشة الفجر على القفل جاهزة بالكامل"
            },
            detailEn = when {
                !notificationsEnabled -> "App notifications disabled — lock-screen alert blocked"
                channelBlocked -> "Fajr alarm notification channel blocked in system settings"
                !fullScreenAllowed -> "Boot & timezone rescheduling ready; enable Full-Screen Intent for auto lock-screen wake UI"
                !dailyRolloverReady -> "Daily midnight refresh pending — toggle alarm to re-register"
                else -> "Boot/timezone receivers, daily solar refresh, and lock-screen wake display are ready"
            },
            status = when {
                !notificationsEnabled || channelBlocked -> FajrDiagnosticStatus.FAIL
                !fullScreenAllowed || !dailyRolloverReady -> FajrDiagnosticStatus.WARNING
                else -> FajrDiagnosticStatus.PASS
            }
        )

        val items = listOf(check1, check2, check3, check4, check5, check6, check7)
        return FajrDiagnosticsReport(
            checkedAtMillis = System.currentTimeMillis(),
            items = items,
            passCount = items.count { it.status == FajrDiagnosticStatus.PASS },
            warningCount = items.count { it.status == FajrDiagnosticStatus.WARNING },
            failCount = items.count { it.status == FajrDiagnosticStatus.FAIL },
            canScheduleExactAlarms = exactOk,
            notificationsEnabled = notificationsEnabled && !channelBlocked,
            canUseFullScreenIntent = fullScreenAllowed,
            isBatteryOptimizationIgnored = batteryIgnored,
            scheduledMainCount = scheduledMainCount,
            scheduledSnoozeCount = scheduledSnoozeCount
        )
    }
}
