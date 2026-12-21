package com.example.notifications

import android.content.Context
import com.example.data.model.PrayerName
import com.example.data.model.PrayerSchedule
import com.example.data.model.PrayerTimeEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Thread-safe persistent store for NOORIX V4.1 Prayer Pro Max settings,
 * offline prayer schedule backup, and duplicate-trigger lock across receivers & UI.
 */
class PrayerProMaxStore(context: Context) {

    private val storeDir = File(context.filesDir, "noorix_v2_data").apply {
        if (!exists()) mkdirs()
    }
    private val settingsFile = File(storeDir, "prayer_pro_max_settings.json")
    private val scheduleBackupFile = File(storeDir, "prayer_schedule_offline_backup.json")
    private val triggerLockPrefs = context.applicationContext
        .getSharedPreferences("noorix_prayer_trigger_locks", Context.MODE_PRIVATE)

    fun loadSettings(): PrayerProMaxSettings {
        synchronized(fileLock) {
            return try {
                if (!settingsFile.exists()) return PrayerProMaxSettings()
                val obj = JSONObject(settingsFile.readText())
                val mode = AdhanSoundMode.entries.firstOrNull {
                    it.name == obj.optString("soundMode")
                } ?: AdhanSoundMode.FULL_ADHAN

                val perObj = obj.optJSONObject("perPrayer") ?: JSONObject()
                val perMap = PrayerName.fiveDailyPrayers.associateWith { prayer ->
                    val pObj = perObj.optJSONObject(prayer.key)
                    if (pObj == null) {
                        PerPrayerSettings()
                    } else {
                        val rawPre = pObj.optInt("preReminderMinutes", 0)
                        val validPre = if (rawPre in PrayerProMaxSettings.allowedPreReminderOffsets) rawPre else 0
                        PerPrayerSettings(
                            adhanEnabled = pObj.optBoolean("adhanEnabled", true),
                            preReminderMinutes = validPre,
                            prayerModeEnabled = pObj.optBoolean("prayerModeEnabled", true),
                            voiceIdOverride = pObj.optString("voiceIdOverride", "").takeIf { it.isNotBlank() }
                        )
                    }
                }

                val rawDuration = obj.optInt("prayerModeDurationSeconds", 30)
                val validDuration = if (rawDuration in PrayerProMaxSettings.allowedPrayerModeDurations) {
                    rawDuration
                } else {
                    30
                }
                PrayerProMaxSettings(
                    soundMode = mode,
                    vibrationEnabled = obj.optBoolean("vibrationEnabled", true),
                    lockScreenVisibility = obj.optBoolean("lockScreenVisibility", true),
                    lockScreenPrivacyMinimal = obj.optBoolean("lockScreenPrivacyMinimal", false),
                    prayerModeGlobalEnabled = obj.optBoolean("prayerModeGlobalEnabled", true),
                    prayerModeBackgroundId = PrayerRugBackground.fromId(
                        obj.optString("prayerModeBackgroundId", PrayerRugBackground.EMERALD.id)
                    ).id,
                    prayerModeDurationSeconds = validDuration,
                    perPrayer = perMap
                )
            } catch (_: Exception) {
                PrayerProMaxSettings()
            }
        }
    }

    fun saveSettings(settings: PrayerProMaxSettings) {
        synchronized(fileLock) {
            try {
                val perObj = JSONObject()
                PrayerName.fiveDailyPrayers.forEach { prayer ->
                    val cfg = settings.forPrayer(prayer)
                    perObj.put(
                        prayer.key,
                        JSONObject().apply {
                            put("adhanEnabled", cfg.adhanEnabled)
                            put("preReminderMinutes", cfg.preReminderMinutes)
                            put("prayerModeEnabled", cfg.prayerModeEnabled)
                            put("voiceIdOverride", cfg.voiceIdOverride ?: "")
                        }
                    )
                }
                val root = JSONObject().apply {
                    put("soundMode", settings.soundMode.name)
                    put("vibrationEnabled", settings.vibrationEnabled)
                    put("lockScreenVisibility", settings.lockScreenVisibility)
                    put("lockScreenPrivacyMinimal", settings.lockScreenPrivacyMinimal)
                    put("prayerModeGlobalEnabled", settings.prayerModeGlobalEnabled)
                    put("prayerModeBackgroundId", settings.prayerModeBackgroundId)
                    put("prayerModeDurationSeconds", settings.prayerModeDurationSeconds)
                    put("perPrayer", perObj)
                }
                settingsFile.writeText(root.toString())
                _liveSettings.value = settings
            } catch (_: Exception) {
            }
        }
    }

    fun saveOfflineScheduleBackup(schedule: PrayerSchedule) {
        synchronized(fileLock) {
            try {
                val arr = JSONArray()
                schedule.entries.forEach { entry ->
                    arr.put(
                        JSONObject().apply {
                            put("prayer", entry.prayer.key)
                            put("time24", entry.time24)
                            put("timeFormatted", entry.timeFormatted)
                            put("epochMillisToday", entry.epochMillisToday)
                        }
                    )
                }
                val root = JSONObject().apply {
                    put("locationLabel", schedule.locationLabel)
                    put("latitude", schedule.latitude)
                    put("longitude", schedule.longitude)
                    put("calculationMethodId", schedule.calculationMethodId)
                    put("gregorianDate", schedule.gregorianDate)
                    put("hijriDateEn", schedule.hijriDateEn)
                    put("hijriDateAr", schedule.hijriDateAr)
                    put("timezone", schedule.timezone)
                    put("savedAtMillis", System.currentTimeMillis())
                    put("entries", arr)
                }
                scheduleBackupFile.writeText(root.toString())
            } catch (_: Exception) {
            }
        }
    }

    fun loadOfflineScheduleBackup(): PrayerSchedule? {
        synchronized(fileLock) {
            return try {
                if (!scheduleBackupFile.exists()) return null
                val root = JSONObject(scheduleBackupFile.readText())
                val arr = root.optJSONArray("entries") ?: return null
                val entries = (0 until arr.length()).mapNotNull { idx ->
                    val o = arr.optJSONObject(idx) ?: return@mapNotNull null
                    val prayer = PrayerName.entries.firstOrNull {
                        it.key.equals(o.optString("prayer"), ignoreCase = true)
                    } ?: return@mapNotNull null
                    PrayerTimeEntry(
                        prayer = prayer,
                        time24 = o.optString("time24", ""),
                        timeFormatted = o.optString("timeFormatted", ""),
                        epochMillisToday = o.optLong("epochMillisToday", 0L)
                    )
                }
                if (entries.isEmpty()) return null
                PrayerSchedule(
                    locationLabel = root.optString("locationLabel", ""),
                    latitude = root.optDouble("latitude", 21.4225),
                    longitude = root.optDouble("longitude", 39.8262),
                    calculationMethodId = root.optInt("calculationMethodId", 4),
                    gregorianDate = root.optString("gregorianDate", ""),
                    hijriDateEn = root.optString("hijriDateEn", ""),
                    hijriDateAr = root.optString("hijriDateAr", ""),
                    entries = entries,
                    isFromCache = true,
                    isCalculatedOffline = true,
                    timezone = root.optString("timezone", "")
                )
            } catch (_: Exception) {
                null
            }
        }
    }

    /**
     * Atomically checks if a triggerKey (e.g. "2026-12-03-fajr-adhan") has already been fired.
     * Returns true if this is a NEW trigger and marks it consumed; returns false if duplicate.
     */
    fun tryAcquireTriggerLock(triggerKey: String): Boolean {
        if (triggerKey.isBlank()) return true
        synchronized(triggerLock) {
            val previous = triggerLockPrefs.getString("last_key", "")
            val historySet = triggerLockPrefs.getStringSet("recent_keys", emptySet()) ?: emptySet()
            if (previous == triggerKey || triggerKey in historySet) {
                return false
            }
            val updatedSet = (listOf(triggerKey) + historySet.toList()).take(24).toSet()
            triggerLockPrefs.edit()
                .putString("last_key", triggerKey)
                .putStringSet("recent_keys", updatedSet)
                .commit()
            return true
        }
    }

    fun isTriggerAlreadyConsumed(triggerKey: String): Boolean {
        if (triggerKey.isBlank()) return false
        synchronized(triggerLock) {
            val previous = triggerLockPrefs.getString("last_key", "")
            val historySet = triggerLockPrefs.getStringSet("recent_keys", emptySet()) ?: emptySet()
            return previous == triggerKey || triggerKey in historySet
        }
    }

    fun clearAllTriggerLocks() {
        synchronized(triggerLock) {
            triggerLockPrefs.edit().clear().commit()
        }
    }

    companion object {
        private val fileLock = Any()
        private val triggerLock = Any()
        private val _liveSettings = MutableStateFlow<PrayerProMaxSettings?>(null)
        val liveSettings: StateFlow<PrayerProMaxSettings?> = _liveSettings.asStateFlow()
    }
}
