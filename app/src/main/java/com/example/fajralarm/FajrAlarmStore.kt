package com.example.fajralarm

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

/**
 * Thread-safe persistent store for NOORIX V6.2 Smart Fajr Alarms, active wake-up ringing state,
 * and atomic trigger deduplication locks across BroadcastReceiver, ForegroundService, and UI.
 */
class FajrAlarmStore(context: Context) {

    private val appContext = context.applicationContext
    private val storeDir = File(appContext.filesDir, "noorix_fajr_alarm_v62").apply {
        if (!exists()) mkdirs()
    }
    private val alarmsFile = File(storeDir, "fajr_alarms.json")
    private val ringingFile = File(storeDir, "active_ringing_v62.json")
    private val lockPrefs = appContext.getSharedPreferences(
        "noorix_fajr_alarm_locks",
        Context.MODE_PRIVATE
    )

    fun loadAlarms(): List<FajrAlarmProfile> {
        synchronized(fileLock) {
            val loaded = readAlarmsLocked()
            val list = if (loaded.isEmpty()) listOf(defaultPrimaryAlarm()) else loaded
            _liveAlarms.value = list
            return list
        }
    }

    fun getAlarmById(alarmId: String): FajrAlarmProfile? {
        return loadAlarms().firstOrNull { it.id == alarmId }
    }

    fun saveAlarms(alarms: List<FajrAlarmProfile>): List<FajrAlarmProfile> {
        synchronized(fileLock) {
            val sanitized = (if (alarms.isEmpty()) listOf(defaultPrimaryAlarm()) else alarms)
                .take(FajrAlarmProfile.MAX_ALARMS)
                .mapIndexed { idx, profile ->
                    profile.copy(
                        slotIndex = if (profile.slotIndex in 0 until 400) profile.slotIndex else idx,
                        manualHour = profile.manualHour.coerceIn(0, 23),
                        manualMinute = profile.manualMinute.coerceIn(0, 59),
                        volume = profile.volume.coerceIn(0.05f, 1.0f),
                        snoozeMinutes = profile.snoozeMinutes.coerceIn(1, 60),
                        maxRingDurationMinutes = profile.maxRingDurationMinutes.coerceIn(1, 30)
                    )
                }
            writeAlarmsAtomicLocked(sanitized)
            _liveAlarms.value = sanitized
            return sanitized
        }
    }

    fun upsertAlarm(profile: FajrAlarmProfile): List<FajrAlarmProfile> {
        synchronized(fileLock) {
            val current = readAlarmsLocked().ifEmpty { listOf(defaultPrimaryAlarm()) }.toMutableList()
            val idx = current.indexOfFirst { it.id == profile.id }
            if (idx >= 0) {
                current[idx] = profile
            } else {
                val usedSlots = current.map { it.slotIndex }.toSet()
                val freeSlot = (0 until 400).firstOrNull { it !in usedSlots } ?: current.size
                current += profile.copy(slotIndex = freeSlot)
            }
            return saveAlarms(current)
        }
    }

    fun deleteAlarm(alarmId: String): List<FajrAlarmProfile> {
        synchronized(fileLock) {
            val current = readAlarmsLocked().ifEmpty { listOf(defaultPrimaryAlarm()) }
            val remaining = current.filterNot { it.id == alarmId }
            val next = if (remaining.isEmpty()) {
                listOf(defaultPrimaryAlarm())
            } else {
                remaining
            }
            return saveAlarms(next)
        }
    }

    fun allocateNextSlotIndex(): Int {
        synchronized(fileLock) {
            val used = readAlarmsLocked().map { it.slotIndex }.toSet()
            return (0 until 400).firstOrNull { it !in used } ?: 0
        }
    }

    fun saveActiveRingingState(state: FajrActiveRingingState) {
        synchronized(fileLock) {
            try {
                if (!state.isRinging) {
                    if (ringingFile.exists()) ringingFile.delete()
                } else {
                    val obj = JSONObject().apply {
                        put("isRinging", state.isRinging)
                        put("alarmId", state.alarmId)
                        put("alarmLabel", state.alarmLabel)
                        put("triggerKey", state.triggerKey)
                        put("isSnoozeTrigger", state.isSnoozeTrigger)
                        put("isTestAlarm", state.isTestAlarm)
                        put("fajrTimeFormatted", state.fajrTimeFormatted)
                        put("fajrEpochMillis", state.fajrEpochMillis)
                        put("locationLabel", state.locationLabel)
                        put("soundId", state.soundId)
                        put("soundTitleAr", state.soundTitleAr)
                        put("soundTitleEn", state.soundTitleEn)
                        put("snoozeMinutes", state.snoozeMinutes)
                        put("wakeBackgroundId", state.wakeBackgroundId)
                        put("startedAtMillis", state.startedAtMillis)
                        put("usedBuiltInFallback", state.usedBuiltInFallback)
                    }
                    writeStringAtomic(ringingFile, obj.toString())
                }
            } catch (_: Exception) {
            }
            _liveRingingState.value = state
        }
    }

    fun loadActiveRingingState(): FajrActiveRingingState {
        synchronized(fileLock) {
            val loaded = try {
                if (!ringingFile.exists()) {
                    FajrActiveRingingState()
                } else {
                    val obj = JSONObject(ringingFile.readText())
                    FajrActiveRingingState(
                        isRinging = obj.optBoolean("isRinging", false),
                        alarmId = obj.optString("alarmId", ""),
                        alarmLabel = obj.optString("alarmLabel", ""),
                        triggerKey = obj.optString("triggerKey", ""),
                        isSnoozeTrigger = obj.optBoolean("isSnoozeTrigger", false),
                        isTestAlarm = obj.optBoolean("isTestAlarm", false),
                        fajrTimeFormatted = obj.optString("fajrTimeFormatted", "--:--"),
                        fajrEpochMillis = obj.optLong("fajrEpochMillis", 0L),
                        locationLabel = obj.optString("locationLabel", ""),
                        soundId = obj.optString("soundId", "islamic_dawn_hijaz"),
                        soundTitleAr = obj.optString("soundTitleAr", ""),
                        soundTitleEn = obj.optString("soundTitleEn", ""),
                        snoozeMinutes = obj.optInt("snoozeMinutes", 10),
                        wakeBackgroundId = obj.optString("wakeBackgroundId", FajrWakeBackground.DAWN_MIHRAB.id),
                        startedAtMillis = obj.optLong("startedAtMillis", 0L),
                        usedBuiltInFallback = obj.optBoolean("usedBuiltInFallback", false)
                    )
                }
            } catch (_: Exception) {
                FajrActiveRingingState()
            }
            _liveRingingState.value = loaded
            return loaded
        }
    }

    /**
     * Atomically checks if [triggerKey] has already been fired so AlarmManager or OEM retries
     * never play or ring a Fajr trigger twice.
     */
    fun tryAcquireFajrTriggerLock(triggerKey: String): Boolean {
        if (triggerKey.isBlank()) return true
        synchronized(triggerLock) {
            val last = lockPrefs.getString("last_key", "")
            val history = lockPrefs.getStringSet("recent_keys", emptySet()) ?: emptySet()
            if (last == triggerKey || triggerKey in history) {
                return false
            }
            val nextHistory = (listOf(triggerKey) + history.toList()).take(48).toSet()
            lockPrefs.edit()
                .putString("last_key", triggerKey)
                .putStringSet("recent_keys", nextHistory)
                .commit()
            return true
        }
    }

    fun releaseFajrTriggerLock(triggerKey: String) {
        if (triggerKey.isBlank()) return
        synchronized(triggerLock) {
            val last = lockPrefs.getString("last_key", "")
            val history = (lockPrefs.getStringSet("recent_keys", emptySet()) ?: emptySet()).toMutableSet()
            history.remove(triggerKey)
            lockPrefs.edit().apply {
                if (last == triggerKey) putString("last_key", "")
                putStringSet("recent_keys", history)
            }.commit()
        }
    }

    fun clearAllFajrLocks() {
        synchronized(triggerLock) {
            lockPrefs.edit().clear().commit()
        }
    }

    private fun readAlarmsLocked(): List<FajrAlarmProfile> {
        return try {
            if (!alarmsFile.exists()) return emptyList()
            val arr = JSONArray(alarmsFile.readText())
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val daysArr = obj.optJSONArray("customDays") ?: JSONArray()
                val days = (0 until daysArr.length())
                    .map { daysArr.optInt(it, -1) }
                    .filter { it in 1..7 }
                    .toSet()
                    .ifEmpty { FajrRepeatPattern.ALL_DAYS }
                FajrAlarmProfile(
                    id = obj.optString("id", "fajr_$i"),
                    slotIndex = obj.optInt("slotIndex", i).coerceIn(0, 399),
                    label = obj.optString("label", "منبه الفجر"),
                    enabled = obj.optBoolean("enabled", false),
                    offsetOption = FajrOffsetOption.fromName(obj.optString("offsetOption")),
                    manualHour = obj.optInt("manualHour", 4).coerceIn(0, 23),
                    manualMinute = obj.optInt("manualMinute", 30).coerceIn(0, 59),
                    repeatPattern = FajrRepeatPattern.fromName(obj.optString("repeatPattern")),
                    customDays = days,
                    soundId = obj.optString("soundId", "islamic_dawn_hijaz"),
                    customAudioUri = obj.optString("customAudioUri", ""),
                    customAudioName = obj.optString("customAudioName", ""),
                    volume = obj.optDouble("volume", 0.90).toFloat().coerceIn(0.05f, 1.0f),
                    vibrationEnabled = obj.optBoolean("vibrationEnabled", true),
                    snoozeMinutes = obj.optInt("snoozeMinutes", 10).coerceIn(1, 60),
                    maxRingDurationMinutes = obj.optInt("maxRingDurationMinutes", 5).coerceIn(1, 30),
                    wakeBackgroundId = FajrWakeBackground.fromId(obj.optString("wakeBackgroundId")).id,
                    lockScreenWakeEnabled = obj.optBoolean("lockScreenWakeEnabled", true),
                    dismissedDateKey = obj.optString("dismissedDateKey", ""),
                    lastSnoozeUntilMillis = obj.optLong("lastSnoozeUntilMillis", 0L),
                    scheduledTriggerKey = obj.optString("scheduledTriggerKey", ""),
                    scheduledEpochMillis = obj.optLong("scheduledEpochMillis", 0L)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun writeAlarmsAtomicLocked(alarms: List<FajrAlarmProfile>) {
        try {
            val arr = JSONArray()
            alarms.forEach { a ->
                val daysArr = JSONArray().apply { a.customDays.sorted().forEach { put(it) } }
                arr.put(
                    JSONObject().apply {
                        put("id", a.id)
                        put("slotIndex", a.slotIndex)
                        put("label", a.label)
                        put("enabled", a.enabled)
                        put("offsetOption", a.offsetOption.name)
                        put("manualHour", a.manualHour)
                        put("manualMinute", a.manualMinute)
                        put("repeatPattern", a.repeatPattern.name)
                        put("customDays", daysArr)
                        put("soundId", a.soundId)
                        put("customAudioUri", a.customAudioUri)
                        put("customAudioName", a.customAudioName)
                        put("volume", a.volume.toDouble())
                        put("vibrationEnabled", a.vibrationEnabled)
                        put("snoozeMinutes", a.snoozeMinutes)
                        put("maxRingDurationMinutes", a.maxRingDurationMinutes)
                        put("wakeBackgroundId", a.wakeBackgroundId)
                        put("lockScreenWakeEnabled", a.lockScreenWakeEnabled)
                        put("dismissedDateKey", a.dismissedDateKey)
                        put("lastSnoozeUntilMillis", a.lastSnoozeUntilMillis)
                        put("scheduledTriggerKey", a.scheduledTriggerKey)
                        put("scheduledEpochMillis", a.scheduledEpochMillis)
                    }
                )
            }
            writeStringAtomic(alarmsFile, arr.toString())
        } catch (_: Exception) {
        }
    }

    private fun writeStringAtomic(target: File, content: String) {
        val tmp = File(target.parentFile, "${target.name}.tmp")
        FileOutputStream(tmp).use { fos ->
            fos.write(content.toByteArray(Charsets.UTF_8))
            fos.flush()
        }
        if (target.exists()) target.delete()
        tmp.renameTo(target)
    }

    companion object {
        private val fileLock = Any()
        private val triggerLock = Any()

        private val _liveAlarms = MutableStateFlow<List<FajrAlarmProfile>>(emptyList())
        val liveAlarms: StateFlow<List<FajrAlarmProfile>> = _liveAlarms.asStateFlow()

        private val _liveRingingState = MutableStateFlow(FajrActiveRingingState())
        val liveRingingState: StateFlow<FajrActiveRingingState> = _liveRingingState.asStateFlow()

        fun defaultPrimaryAlarm(): FajrAlarmProfile {
            return FajrAlarmProfile(
                id = "fajr_primary",
                slotIndex = 0,
                label = "منبه الفجر الأساسي",
                enabled = false
            )
        }
    }
}
