package com.example.fajralarm

import androidx.annotation.DrawableRes
import com.example.R
import java.util.Calendar

/**
 * Smart Fajr wake-up offset options relative to real astronomical Fajr Adhan time,
 * plus exact manual clock time.
 */
enum class FajrOffsetOption(
    val minutesBefore: Int?,
    val titleAr: String,
    val titleEn: String
) {
    BEFORE_60(60, "قبل الفجر بساعة", "1 hour before Fajr"),
    BEFORE_45(45, "قبل الفجر بـ 45 دقيقة", "45 min before Fajr"),
    BEFORE_30(30, "قبل الفجر بـ 30 دقيقة", "30 min before Fajr"),
    BEFORE_20(20, "قبل الفجر بـ 20 دقيقة", "20 min before Fajr"),
    BEFORE_15(15, "قبل الفجر بـ 15 دقيقة", "15 min before Fajr"),
    BEFORE_10(10, "قبل الفجر بـ 10 دقائق", "10 min before Fajr"),
    BEFORE_5(5, "قبل الفجر بـ 5 دقائق", "5 min before Fajr"),
    AT_FAJR(0, "عند أذان الفجر مباشرة", "At Fajr Adhan"),
    MANUAL_TIME(null, "تحديد وقت يدوي", "Manual Time");

    companion object {
        fun fromName(name: String?): FajrOffsetOption {
            return entries.firstOrNull { it.name == name } ?: BEFORE_15
        }
    }
}

/**
 * Recurring repeat patterns for Smart Fajr Alarms.
 * Days follow [java.util.Calendar] constants (SUNDAY = 1 .. SATURDAY = 7).
 */
enum class FajrRepeatPattern(
    val titleAr: String,
    val titleEn: String
) {
    DAILY("يومياً", "Daily"),
    WEEKDAYS("أيام الأسبوع", "Weekdays"),
    SPECIFIC_DAYS("أيام محددة", "Specific Days"),
    FRIDAY_ONLY("الجمعة فقط", "Fridays Only"),
    CUSTOM_DAYS("تكرار مخصص", "Custom Repeat");

    fun matchesDayOfWeek(calendarDayOfWeek: Int, customDays: Set<Int>): Boolean {
        return when (this) {
            DAILY -> true
            WEEKDAYS -> calendarDayOfWeek in setOf(
                Calendar.MONDAY,
                Calendar.TUESDAY,
                Calendar.WEDNESDAY,
                Calendar.THURSDAY,
                Calendar.FRIDAY
            )
            FRIDAY_ONLY -> calendarDayOfWeek == Calendar.FRIDAY
            SPECIFIC_DAYS, CUSTOM_DAYS -> {
                val effective = if (customDays.isEmpty()) ALL_DAYS else customDays
                calendarDayOfWeek in effective
            }
        }
    }

    companion object {
        val ALL_DAYS: Set<Int> = setOf(
            Calendar.SATURDAY,
            Calendar.SUNDAY,
            Calendar.MONDAY,
            Calendar.TUESDAY,
            Calendar.WEDNESDAY,
            Calendar.THURSDAY,
            Calendar.FRIDAY
        )

        val ORDERED_DAYS: List<Triple<Int, String, String>> = listOf(
            Triple(Calendar.SATURDAY, "السبت", "Sat"),
            Triple(Calendar.SUNDAY, "الأحد", "Sun"),
            Triple(Calendar.MONDAY, "الإثنين", "Mon"),
            Triple(Calendar.TUESDAY, "الثلاثاء", "Tue"),
            Triple(Calendar.WEDNESDAY, "الأربعاء", "Wed"),
            Triple(Calendar.THURSDAY, "الخميس", "Thu"),
            Triple(Calendar.FRIDAY, "الجمعة", "Fri")
        )

        fun fromName(name: String?): FajrRepeatPattern {
            return entries.firstOrNull { it.name == name } ?: DAILY
        }
    }
}

enum class FajrSoundCategory(
    val titleAr: String,
    val titleEn: String
) {
    FAJR_ADHAN("أذان الفجر والمؤذنين", "Fajr Adhan Voices"),
    ISLAMIC_WAKE("أصوات إسلامية هادئة", "Peaceful Islamic Tones"),
    SIMPLE_TONE("تنبيهات بسيطة", "Simple Alert Tones"),
    CUSTOM_FILE("ملف صوتي من الهاتف", "Device Audio File")
}

data class FajrAlarmSoundOption(
    val id: String,
    val category: FajrSoundCategory,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val adhanVoiceId: String? = null
) {
    companion object {
        const val CUSTOM_URI_SOUND_ID = "custom_device_audio"

        val builtInOptions: List<FajrAlarmSoundOption> = listOf(
            FajrAlarmSoundOption(
                id = "fajr_adhan_makkah",
                category = FajrSoundCategory.FAJR_ADHAN,
                titleAr = "أذان الفجر — الحرم المكي",
                titleEn = "Fajr Adhan — Makkah",
                subtitleAr = "نداء أذان الفجر بصوت المسجد الحرام (مع نغمة فجر احتياطية أوفلاين)",
                subtitleEn = "Makkah Fajr call with guaranteed offline Hijaz fallback",
                adhanVoiceId = "makkah"
            ),
            FajrAlarmSoundOption(
                id = "fajr_adhan_madinah",
                category = FajrSoundCategory.FAJR_ADHAN,
                titleAr = "أذان الفجر — المسجد النبوي",
                titleEn = "Fajr Adhan — Madinah",
                subtitleAr = "أذان الفجر الروحاني من المدينة المنورة",
                subtitleEn = "Madinah Fajr Adhan voice",
                adhanVoiceId = "madinah"
            ),
            FajrAlarmSoundOption(
                id = "fajr_adhan_alafasy",
                category = FajrSoundCategory.FAJR_ADHAN,
                titleAr = "أذان الفجر — مشاري العفاسي",
                titleEn = "Fajr Adhan — Mishary Alafasy",
                subtitleAr = "نداء الفجر بصوت القارئ الشيخ مشاري العفاسي",
                subtitleEn = "Fajr Adhan recited by Mishary Alafasy",
                adhanVoiceId = "alafasy"
            ),
            FajrAlarmSoundOption(
                id = "fajr_adhan_aqsa",
                category = FajrSoundCategory.FAJR_ADHAN,
                titleAr = "أذان الفجر — المسجد الأقصى",
                titleEn = "Fajr Adhan — Al-Aqsa",
                subtitleAr = "نداء الفجر التراثي من رحاب المسجد الأقصى",
                subtitleEn = "Al-Aqsa Mosque Fajr Adhan style",
                adhanVoiceId = "aqsa"
            ),
            FajrAlarmSoundOption(
                id = "islamic_dawn_hijaz",
                category = FajrSoundCategory.ISLAMIC_WAKE,
                titleAr = "نسيم السحر — مقام الحجاز",
                titleEn = "Dawn Breeze — Hijaz Chime",
                subtitleAr = "رنين إسلامي هادئ يتصاعد بلطف لإيقاظ مريح دون إزعاج",
                subtitleEn = "Warm ascending Hijaz melody generated 100% offline",
                adhanVoiceId = null
            ),
            FajrAlarmSoundOption(
                id = "islamic_nahawand_peace",
                category = FajrSoundCategory.ISLAMIC_WAKE,
                titleAr = "إشراقة الفجر — مقام نهاوند",
                titleEn = "Fajr Serenity — Nahawand",
                subtitleAr = "ألحان وترية هادئة ومطمئنة لصلاة الفجر",
                subtitleEn = "Soft resonant Nahawand harmonic wake-up tones",
                adhanVoiceId = null
            ),
            FajrAlarmSoundOption(
                id = "islamic_soft_chime",
                category = FajrSoundCategory.ISLAMIC_WAKE,
                titleAr = "تنبيه نوريكس الفجري الهادئ",
                titleEn = "Noorix Gentle Dawn Bell",
                subtitleAr = "نغمة نوريكس الإسلامية المدمجة للعمل الفوري دون إنترنت",
                subtitleEn = "Noorix built-in tranquil chime ready offline",
                adhanVoiceId = null
            ),
            FajrAlarmSoundOption(
                id = "simple_clear_bell",
                category = FajrSoundCategory.SIMPLE_TONE,
                titleAr = "رنين منبه نقي وواضح",
                titleEn = "Clear Morning Bell",
                subtitleAr = "نبضات جرس واضحة ومتكررة لمن يفضل الصوت التقليدي",
                subtitleEn = "Crisp repeating wake-up chime",
                adhanVoiceId = null
            ),
            FajrAlarmSoundOption(
                id = "simple_gentle_pulse",
                category = FajrSoundCategory.SIMPLE_TONE,
                titleAr = "نبض تنبيه متدرج",
                titleEn = "Gradual Pulse Alert",
                subtitleAr = "إيقاع متدرج منتظم يوقظ بلطف وثبات",
                subtitleEn = "Steady double-pulse wake alert",
                adhanVoiceId = null
            )
        )

        fun findById(id: String): FajrAlarmSoundOption? {
            return builtInOptions.firstOrNull { it.id == id }
        }
    }
}

enum class FajrWakeBackground(
    val id: String,
    @DrawableRes val drawableRes: Int,
    val titleAr: String,
    val titleEn: String
) {
    DAWN_MIHRAB("dawn_mihrab", R.drawable.img_fajr_wake_dawn, "فجر المحراب", "Dawn Mihrab"),
    COURTYARD_FAJR("courtyard_fajr", R.drawable.img_fajr_courtyard, "صحن الفجر", "Dawn Courtyard"),
    EMERALD_RUG("emerald_rug", R.drawable.img_prayer_rug_emerald, "سجادة زمردية", "Emerald Prayer Mat"),
    CLASSIC_RUG("classic_rug", R.drawable.img_prayer_rug_classic, "سجادة كلاسيكية", "Classic Prayer Mat"),
    TWILIGHT_RUG("twilight_rug", R.drawable.img_prayer_rug_twilight, "سجادة السحر", "Twilight Prayer Mat");

    companion object {
        fun fromId(id: String?): FajrWakeBackground {
            return entries.firstOrNull { it.id == id } ?: DAWN_MIHRAB
        }
    }
}

data class FajrAlarmProfile(
    val id: String = "fajr_primary",
    val slotIndex: Int = 0,
    val label: String = "منبه الفجر الأساسي",
    val enabled: Boolean = false, // Strictly optional: off until the user turns it on
    val offsetOption: FajrOffsetOption = FajrOffsetOption.BEFORE_15,
    val manualHour: Int = 4,
    val manualMinute: Int = 30,
    val repeatPattern: FajrRepeatPattern = FajrRepeatPattern.DAILY,
    val customDays: Set<Int> = FajrRepeatPattern.ALL_DAYS,
    val soundId: String = "islamic_dawn_hijaz",
    val customAudioUri: String = "",
    val customAudioName: String = "",
    val volume: Float = 0.90f,
    val vibrationEnabled: Boolean = true,
    val snoozeMinutes: Int = 10,
    val maxRingDurationMinutes: Int = 5,
    val wakeBackgroundId: String = FajrWakeBackground.DAWN_MIHRAB.id,
    val lockScreenWakeEnabled: Boolean = true,
    val dismissedDateKey: String = "",
    val lastSnoozeUntilMillis: Long = 0L,
    val scheduledTriggerKey: String = "",
    val scheduledEpochMillis: Long = 0L
) {
    companion object {
        val snoozePresets: List<Int> = listOf(5, 10, 15)
        val maxRingDurationOptions: List<Int> = listOf(2, 5, 10, 15)
        const val MAX_ALARMS = 8
    }
}

data class FajrActiveRingingState(
    val isRinging: Boolean = false,
    val alarmId: String = "",
    val alarmLabel: String = "",
    val triggerKey: String = "",
    val isSnoozeTrigger: Boolean = false,
    val isTestAlarm: Boolean = false,
    val fajrTimeFormatted: String = "--:--",
    val fajrEpochMillis: Long = 0L,
    val locationLabel: String = "",
    val soundId: String = "islamic_dawn_hijaz",
    val soundTitleAr: String = "",
    val soundTitleEn: String = "",
    val snoozeMinutes: Int = 10,
    val wakeBackgroundId: String = FajrWakeBackground.DAWN_MIHRAB.id,
    val startedAtMillis: Long = 0L,
    val usedBuiltInFallback: Boolean = false
)

data class ResolvedFajrTrigger(
    val alarmId: String,
    val todayFajrTimeFormatted: String,
    val todayFajrTime24: String,
    val todayFajrEpochMillis: Long,
    val targetEpochMillis: Long,
    val targetDayKey: String,
    val targetTimeFormatted: String,
    val targetDateLabelAr: String,
    val targetDateLabelEn: String,
    val triggerKey: String,
    val isSnoozed: Boolean,
    val remainingMillis: Long
)

enum class FajrDiagnosticStatus {
    PASS, WARNING, FAIL
}

data class FajrDiagnosticCheck(
    val key: String,
    val titleAr: String,
    val titleEn: String,
    val detailAr: String,
    val detailEn: String,
    val status: FajrDiagnosticStatus
)

data class FajrDiagnosticsReport(
    val checkedAtMillis: Long = 0L,
    val items: List<FajrDiagnosticCheck> = emptyList(),
    val passCount: Int = 0,
    val warningCount: Int = 0,
    val failCount: Int = 0,
    val canScheduleExactAlarms: Boolean = false,
    val notificationsEnabled: Boolean = false,
    val canUseFullScreenIntent: Boolean = true,
    val isBatteryOptimizationIgnored: Boolean = false,
    val scheduledMainCount: Int = 0,
    val scheduledSnoozeCount: Int = 0
)
