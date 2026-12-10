package com.example.notifications

import com.example.R
import com.example.data.model.PrayerName

enum class AdhanSoundMode(val titleAr: String, val titleEn: String) {
    FULL_ADHAN("أذان كامل", "Full Adhan"),
    SHORT_ALERT("تنبيه قصير هادئ", "Short Alert")
}

enum class PrayerRugBackground(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val drawableResId: Int
) {
    EMERALD(
        id = "emerald",
        titleAr = "الزمرد الملكي",
        titleEn = "Royal Emerald",
        drawableResId = R.drawable.img_prayer_rug_emerald
    ),
    CLASSIC(
        id = "classic",
        titleAr = "الكلاسيكي المضيء",
        titleEn = "Classic Sanctuary",
        drawableResId = R.drawable.img_prayer_rug_classic
    ),
    TWILIGHT(
        id = "twilight",
        titleAr = "غسق المسجد",
        titleEn = "Twilight Courtyard",
        drawableResId = R.drawable.img_prayer_rug_twilight
    );

    companion object {
        fun fromId(id: String): PrayerRugBackground {
            return entries.firstOrNull { it.id == id } ?: EMERALD
        }
    }
}

data class PerPrayerSettings(
    val adhanEnabled: Boolean = true,
    val preReminderMinutes: Int = 0, // Allowed: 0, 5, 10, 15, 30
    val prayerModeEnabled: Boolean = true,
    val voiceIdOverride: String? = null
)

data class PrayerProMaxSettings(
    val soundMode: AdhanSoundMode = AdhanSoundMode.FULL_ADHAN,
    val vibrationEnabled: Boolean = true,
    val lockScreenVisibility: Boolean = true,
    val lockScreenPrivacyMinimal: Boolean = false,
    val prayerModeGlobalEnabled: Boolean = true,
    val prayerModeBackgroundId: String = PrayerRugBackground.EMERALD.id,
    val prayerModeDurationSeconds: Int = 30, // Allowed: 15, 30, 60, 0 (manual)
    val perPrayer: Map<PrayerName, PerPrayerSettings> = defaultPerPrayerMap()
) {
    fun forPrayer(prayer: PrayerName): PerPrayerSettings {
        return perPrayer[prayer] ?: PerPrayerSettings()
    }

    companion object {
        val allowedPreReminderOffsets = listOf(0, 5, 10, 15, 30)
        val allowedPrayerModeDurations = listOf(15, 30, 60, 0)

        fun defaultPerPrayerMap(): Map<PrayerName, PerPrayerSettings> {
            return PrayerName.fiveDailyPrayers.associateWith { PerPrayerSettings() }
        }
    }
}

enum class DiagnosticCheckStatus {
    PASS,
    WARNING,
    FAIL
}

data class DiagnosticItemResult(
    val key: String,
    val titleAr: String,
    val titleEn: String,
    val detailAr: String,
    val detailEn: String,
    val status: DiagnosticCheckStatus
)

data class PrayerHealthReport(
    val checkedAtMillis: Long = System.currentTimeMillis(),
    val items: List<DiagnosticItemResult> = emptyList(),
    val passCount: Int = 0,
    val warningCount: Int = 0,
    val failCount: Int = 0,
    val scheduledAlarmsCount: Int = 0,
    val cachedVoicesCount: Int = 0,
    val builtInChimeReady: Boolean = false
)
