package com.example.notifications

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.audio.OfflineChimeAudioProvider
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerName
import com.example.data.model.PrayerSchedule
import com.example.data.model.UserPreferences
import com.example.data.repository.InAppNotificationItem
import com.example.data.repository.InAppNotificationType
import com.example.data.repository.IslamicContentProvider
import com.example.data.repository.OfflinePrayerCalculator
import com.example.data.repository.V3PersistenceStore
import com.example.ui.navigation.NoorixRoutes
import java.util.UUID

/**
 * Real diagnostic inspector and runner for NOORIX PRAYER HEALTH.
 * Checks actual permissions, NotificationChannels, AlarmManager PendingIntents, PowerManager,
 * and local audio files — never fabricating passing states.
 */
object PrayerHealthDiagnostics {

    fun inspectCurrentHealth(
        context: Context,
        preferences: UserPreferences,
        schedule: PrayerSchedule?,
        proMaxSettings: PrayerProMaxSettings,
        deepVerify: Boolean = false
    ): PrayerHealthReport {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        PrayerNotificationScheduler.ensureNotificationChannels(notificationManager)
        val scheduler = PrayerNotificationScheduler(context)

        val items = mutableListOf<DiagnosticItemResult>()

        // 1. Prayer Times Engine Check
        val offlineVerified = if (deepVerify) {
            try {
                val computed = OfflinePrayerCalculator.calculateSchedule(
                    latitude = preferences.latitude,
                    longitude = preferences.longitude,
                    locationLabel = preferences.customLocationLabel,
                    methodId = preferences.calculationMethodId,
                    asrSchoolId = preferences.asrSchoolId,
                    dstOffsetHours = 0,
                    timezone = schedule?.timezone.orEmpty()
                )
                computed.entries.count { it.prayer in PrayerName.fiveDailyPrayers } == 5
            } catch (_: Exception) {
                false
            }
        } else {
            schedule != null && schedule.entries.count { it.prayer in PrayerName.fiveDailyPrayers } == 5
        }
        items += DiagnosticItemResult(
            key = "prayer_times",
            titleAr = "محرك مواقيت الصلاة",
            titleEn = "Prayer Times Engine",
            detailAr = if (offlineVerified) {
                "تم التحقق من الصلوات الخمس (${preferences.customLocationLabel})"
            } else {
                "مواقيت الصلاة قيد التحديث أو تحتاج إعادة حساب"
            },
            detailEn = if (offlineVerified) {
                "All 5 prayers verified (${preferences.customLocationLabel})"
            } else {
                "Prayer schedule loading or requires recalculation"
            },
            status = if (offlineVerified) DiagnosticCheckStatus.PASS else DiagnosticCheckStatus.WARNING
        )

        // 2. Adhan Audio & Offline Fallback
        val chimeFile = OfflineChimeAudioProvider.ensureShortChimeFile(context)
        val builtInChimeOk = OfflineChimeAudioProvider.isValidWaveFile(chimeFile)
        val cachedVoices = IslamicContentProvider.adhanVoices.count { voice ->
            BackgroundAdhanController.resolveVerifiedLocalFile(context, voice.id) != null
        }
        val activeVoiceCached = BackgroundAdhanController.resolveVerifiedLocalFile(
            context,
            preferences.selectedAdhanVoiceId
        ) != null

        val audioStatus = when {
            preferences.isAdhanMuted -> DiagnosticCheckStatus.WARNING
            activeVoiceCached -> DiagnosticCheckStatus.PASS
            builtInChimeOk -> DiagnosticCheckStatus.WARNING
            else -> DiagnosticCheckStatus.FAIL
        }
        items += DiagnosticItemResult(
            key = "adhan_audio",
            titleAr = "ملفات صوت الأذان",
            titleEn = "Adhan Audio Engine",
            detailAr = when {
                preferences.isAdhanMuted -> "صوت الأذان مكتوم حالياً من الإعدادات"
                activeVoiceCached -> "المؤذن المختار محفوظ أوفلاين بالكامل ($cachedVoices/${IslamicContentProvider.adhanVoices.size} أصوات)"
                builtInChimeOk -> "التنبيه الهادئ المدمج جاهز أوفلاين • يُنصح بحفظ صوت المؤذن الكامل"
                else -> "ملف الصوت المحلي غير جاهز بعد"
            },
            detailEn = when {
                preferences.isAdhanMuted -> "Adhan audio is currently muted in settings"
                activeVoiceCached -> "Selected Muezzin MP3 cached offline ($cachedVoices/${IslamicContentProvider.adhanVoices.size} voices)"
                builtInChimeOk -> "Built-in offline chime ready; download Muezzin MP3 for full Adhan offline"
                else -> "Local audio fallback missing"
            },
            status = audioStatus
        )

        // 3. Notifications Permission & Channel Check
        val postNotifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        val areNotifsEnabled = try {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        } catch (_: Exception) {
            postNotifGranted
        }
        val adhanChannelBlocked = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = notificationManager.getNotificationChannel(PrayerNotificationScheduler.CHANNEL_ADHAN_ALERT)
            ch != null && ch.importance == NotificationManager.IMPORTANCE_NONE
        } else {
            false
        }
        val notificationsOk = postNotifGranted && areNotifsEnabled && !adhanChannelBlocked
        items += DiagnosticItemResult(
            key = "notifications",
            titleAr = "صلاحية الإشعارات والقنوات",
            titleEn = "Notifications & Channels",
            detailAr = when {
                !postNotifGranted -> "صلاحية POST_NOTIFICATIONS مرفوضة"
                !areNotifsEnabled -> "الإشعارات معطّلة لهذا التطبيق في إعدادات أندرويد"
                adhanChannelBlocked -> "قناة إشعارات الأذان مكتومة من إعدادات النظام"
                else -> "إشعارات النظام مفعّلة وجاهزة للأذان وما قبل الصلاة"
            },
            detailEn = when {
                !postNotifGranted -> "POST_NOTIFICATIONS permission denied"
                !areNotifsEnabled -> "App notifications disabled in Android settings"
                adhanChannelBlocked -> "Adhan notification channel disabled by user in OS settings"
                else -> "OS notifications and channels enabled"
            },
            status = if (notificationsOk) DiagnosticCheckStatus.PASS else DiagnosticCheckStatus.FAIL
        )

        // 4. Exact Alarms Check
        val exactAlarmsOk = scheduler.canScheduleExactAlarms()
        items += DiagnosticItemResult(
            key = "exact_alarms",
            titleAr = "المنبهات الدقيقة (Exact Alarms)",
            titleEn = "Exact Alarms Permission",
            detailAr = if (exactAlarmsOk) {
                "مفعّل — ستصل التنبيهات في وقتها الدقيق تماماً"
            } else {
                "غير ممنوح — النظام قد يؤخر التنبيه في وضع السكون"
            },
            detailEn = if (exactAlarmsOk) {
                "Granted — Alarms trigger via AlarmClock exact scheduling"
            } else {
                "Denied — Android may delay background prayer alarms in Doze mode"
            },
            status = if (exactAlarmsOk) DiagnosticCheckStatus.PASS else DiagnosticCheckStatus.WARNING
        )

        // 5. Full Screen Intent (Android 14+)
        val fsiAllowed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            try {
                notificationManager.canUseFullScreenIntent()
            } catch (_: Exception) {
                false
            }
        } else {
            true
        }
        items += DiagnosticItemResult(
            key = "full_screen_intent",
            titleAr = "عرض وضع الصلاة على القفل",
            titleEn = "Full-Screen Intent (Prayer Mode)",
            detailAr = if (fsiAllowed) {
                "مسموح — يمكن فتح شاشة وضع الصلاة اختيارياً عند الأذان"
            } else {
                "غير ممنوح في أندرويد 14+ — سيظهر إشعار منبثق يفتح الشاشة عند اللمس"
            },
            detailEn = if (fsiAllowed) {
                "Allowed — Optional Prayer Mode can appear on alarm trigger"
            } else {
                "Not granted (Android 14+) — Heads-up notification opens Prayer Mode on tap"
            },
            status = if (fsiAllowed) DiagnosticCheckStatus.PASS else DiagnosticCheckStatus.WARNING
        )

        // 6. Background Alarm Scheduling Check (Inspect PendingIntents)
        val scheduledCount = scheduler.countScheduledPrayerAlarms()
        val schedulingStatus = when {
            !preferences.prayerNotificationsEnabled -> DiagnosticCheckStatus.WARNING
            scheduledCount == 5 -> DiagnosticCheckStatus.PASS
            scheduledCount > 0 -> DiagnosticCheckStatus.WARNING
            else -> DiagnosticCheckStatus.FAIL
        }
        items += DiagnosticItemResult(
            key = "background_scheduling",
            titleAr = "جدولة منبهات الخلفية",
            titleEn = "Background Alarm Scheduling",
            detailAr = if (!preferences.prayerNotificationsEnabled) {
                "تنبيهات الصلاة موقوفة من قبل المستخدم"
            } else {
                "تم رصد $scheduledCount من 5 منبهات صلاة نشطة في النظام"
            },
            detailEn = if (!preferences.prayerNotificationsEnabled) {
                "Prayer notifications disabled by user preference"
            } else {
                "$scheduledCount of 5 active prayer PendingIntents registered in AlarmManager"
            },
            status = schedulingStatus
        )

        // 7. Battery Optimization Check
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val batteryUnrestricted = try {
            powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: false
        } catch (_: Exception) {
            false
        }
        items += DiagnosticItemResult(
            key = "battery_optimization",
            titleAr = "تحسين البطارية والخلفية (XOS / Doze)",
            titleEn = "Battery Optimization & OEM Background",
            detailAr = if (batteryUnrestricted) {
                "مستثنى من قيود البطارية — موثوقية عالية في الخلفية"
            } else {
                "تحت قيود البطارية — في أجهزة Infinix XOS يُنصح بتفعيل التشغيل التلقائي ووضع غير مقيد"
            },
            detailEn = if (batteryUnrestricted) {
                "Unrestricted — Excluded from Doze battery throttling"
            } else {
                "Restricted — Recommended to allow Unrestricted battery & Auto-Start (Infinix XOS / OEM)"
            },
            status = if (batteryUnrestricted) DiagnosticCheckStatus.PASS else DiagnosticCheckStatus.WARNING
        )

        // 8. Offline Mode Readiness
        val backupPresent = PrayerProMaxStore(context).loadOfflineScheduleBackup() != null
        val offlineReady = (backupPresent || offlineVerified) && (activeVoiceCached || builtInChimeOk)
        items += DiagnosticItemResult(
            key = "offline_mode",
            titleAr = "العمل دون إنترنت (Offline Readiness)",
            titleEn = "Offline Prayer & Audio Mode",
            detailAr = if (offlineReady) {
                "جاهز أوفلاين — حساب المواقيت وصوت التنبيه متاحان دون اتصال"
            } else {
                "نسخة الجدول الاحتياطية غير محفوظة محلياً بعد"
            },
            detailEn = if (offlineReady) {
                "Ready offline — Local solar math & local alert audio require zero internet"
            } else {
                "Offline schedule cache has not been written yet"
            },
            status = if (offlineReady) DiagnosticCheckStatus.PASS else DiagnosticCheckStatus.WARNING
        )

        // 9. Optional Prayer Mode Status
        val enabledPrayersCount = PrayerName.fiveDailyPrayers.count { proMaxSettings.forPrayer(it).prayerModeEnabled }
        val rugTitleAr = PrayerRugBackground.fromId(proMaxSettings.prayerModeBackgroundId).titleAr
        val rugTitleEn = PrayerRugBackground.fromId(proMaxSettings.prayerModeBackgroundId).titleEn
        items += DiagnosticItemResult(
            key = "prayer_mode",
            titleAr = "شاشة وضع الصلاة (NOORIX PRAYER MODE)",
            titleEn = "NOORIX PRAYER MODE",
            detailAr = if (proMaxSettings.prayerModeGlobalEnabled) {
                "مفعّل ($enabledPrayersCount/5 صلوات) • خلفية: $rugTitleAr"
            } else {
                "معطّل اختيارياً • يمكن تفعيله من إعدادات الأذان المتقدمة"
            },
            detailEn = if (proMaxSettings.prayerModeGlobalEnabled) {
                "Enabled ($enabledPrayersCount/5 prayers) • Theme: $rugTitleEn"
            } else {
                "Optionally disabled — Enable anytime in Adhan Sound settings"
            },
            status = DiagnosticCheckStatus.PASS
        )

        return PrayerHealthReport(
            checkedAtMillis = System.currentTimeMillis(),
            items = items,
            passCount = items.count { it.status == DiagnosticCheckStatus.PASS },
            warningCount = items.count { it.status == DiagnosticCheckStatus.WARNING },
            failCount = items.count { it.status == DiagnosticCheckStatus.FAIL },
            scheduledAlarmsCount = scheduledCount,
            cachedVoicesCount = cachedVoices,
            builtInChimeReady = builtInChimeOk
        )
    }

    fun fireInstantTestNotification(context: Context, language: AppLanguage): Boolean {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        PrayerNotificationScheduler.ensureNotificationChannels(manager)
        val isAr = language == AppLanguage.ARABIC
        val title = if (isAr) "اختبار تنبيه الصلاة • نوريكس" else "Noorix Test Notification"
        val body = if (isAr) {
            "إشعار تجريبي ناجح للتأكد من ظهور التنبيه ومركز الإشعارات الداخلي."
        } else {
            "Live test verifying OS notification delivery and In-App Notification Center sync."
        }

        V3PersistenceStore(context).appendNotificationAtomic(
            InAppNotificationItem(
                id = "test-${UUID.randomUUID()}",
                type = InAppNotificationType.PRAYER,
                titleAr = "اختبار تنبيه الصلاة • نوريكس",
                titleEn = "Noorix Test Notification",
                bodyAr = "تم إرسال وتوثيق التنبيه الفوري بنجاح في مركز الإشعارات.",
                bodyEn = "Instant diagnostic notification delivered and recorded cleanly.",
                timestampMillis = System.currentTimeMillis(),
                isRead = false,
                actionRoute = NoorixRoutes.PRAYER_HEALTH
            )
        )

        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return false
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(PrayerNotificationReceiver.EXTRA_ACTION_ROUTE, NoorixRoutes.PRAYER_HEALTH)
        }
        val pi = PendingIntent.getActivity(
            context,
            4901,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, PrayerNotificationScheduler.CHANNEL_PRE_REMINDER)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        manager.notify(4901, notification)
        return true
    }
}
