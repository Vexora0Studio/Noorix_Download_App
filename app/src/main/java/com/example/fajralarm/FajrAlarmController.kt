package com.example.fajralarm

import android.app.Application
import android.net.Uri
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * State & command coordinator for NOORIX V6.2 Smart Fajr Alarm Pro.
 * Attached inside NoorixViewModel and keeps AlarmManager synchronized with all alarm edits
 * as well as Prayer Times / Location / Method / Asr / DST / Language updates.
 */
class FajrAlarmController(
    private val application: Application,
    private val scope: CoroutineScope,
    private val preferencesProvider: () -> UserPreferences
) {
    private val store = FajrAlarmStore(application)
    private val scheduler = FajrAlarmScheduler(application)
    val previewPlayer = FajrAlarmPreviewPlayer(application)

    private val _alarms = MutableStateFlow(store.loadAlarms())
    val alarms: StateFlow<List<FajrAlarmProfile>> = _alarms.asStateFlow()

    private val _selectedAlarmId = MutableStateFlow(
        _alarms.value.firstOrNull()?.id ?: "fajr_primary"
    )
    val selectedAlarmId: StateFlow<String> = _selectedAlarmId.asStateFlow()

    private val _diagnostics = MutableStateFlow(
        FajrAlarmDiagnostics.inspect(
            context = application,
            preferences = preferencesProvider(),
            alarms = _alarms.value,
            selectedAlarm = currentSelectedAlarm()
        )
    )
    val diagnostics: StateFlow<FajrDiagnosticsReport> = _diagnostics.asStateFlow()

    val ringingState: StateFlow<FajrActiveRingingState> = FajrAlarmStore.liveRingingState
    val previewingSoundId: StateFlow<String?> = previewPlayer.previewingSoundId

    init {
        store.loadActiveRingingState()
    }

    fun currentSelectedAlarm(): FajrAlarmProfile {
        val list = _alarms.value
        return list.firstOrNull { it.id == _selectedAlarmId.value }
            ?: list.firstOrNull()
            ?: FajrAlarmStore.defaultPrimaryAlarm()
    }

    fun selectAlarm(alarmId: String) {
        if (_alarms.value.any { it.id == alarmId }) {
            _selectedAlarmId.value = alarmId
            refreshDiagnostics()
        }
    }

    fun createNewAlarm(): String? {
        val list = _alarms.value
        if (list.size >= FajrAlarmProfile.MAX_ALARMS) return null
        val isAr = preferencesProvider().language == AppLanguage.ARABIC
        val num = list.size + 1
        val newId = "fajr_${UUID.randomUUID().toString().take(8)}"
        val slot = store.allocateNextSlotIndex()
        val created = FajrAlarmProfile(
            id = newId,
            slotIndex = slot,
            label = if (isAr) "منبه فجر إضافي $num" else "Fajr Alarm $num",
            enabled = true,
            offsetOption = FajrOffsetOption.BEFORE_10
        )
        val nextList = store.upsertAlarm(created)
        _alarms.value = nextList
        _selectedAlarmId.value = newId
        rescheduleNow(nextList)
        return newId
    }

    fun deleteAlarm(alarmId: String) {
        val current = _alarms.value
        if (current.size <= 1) {
            // Keep primary profile clean and disabled if user deletes the sole alarm
            val disabled = current.first().copy(enabled = false, lastSnoozeUntilMillis = 0L)
            val saved = store.saveAlarms(listOf(disabled))
            _alarms.value = saved
            _selectedAlarmId.value = saved.first().id
            rescheduleNow(saved)
            return
        }
        val toRemove = current.firstOrNull { it.id == alarmId }
        if (toRemove != null) {
            scheduler.cancelMainAlarmSlot(toRemove.slotIndex)
            scheduler.cancelSnoozeSlot(toRemove.slotIndex)
        }
        val remaining = store.deleteAlarm(alarmId)
        _alarms.value = remaining
        if (_selectedAlarmId.value == alarmId) {
            _selectedAlarmId.value = remaining.first().id
        }
        rescheduleNow(remaining)
    }

    fun setAlarmEnabled(alarmId: String, enabled: Boolean) {
        updateAlarm(alarmId) { profile ->
            profile.copy(
                enabled = enabled,
                dismissedDateKey = if (enabled) "" else profile.dismissedDateKey,
                lastSnoozeUntilMillis = if (enabled) profile.lastSnoozeUntilMillis else 0L
            )
        }
    }

    fun setAlarmLabel(alarmId: String, label: String) {
        val clean = label.trim().take(40)
        if (clean.isBlank()) return
        updateAlarm(alarmId) { it.copy(label = clean) }
    }

    fun setOffsetOption(alarmId: String, option: FajrOffsetOption) {
        updateAlarm(alarmId) {
            it.copy(
                offsetOption = option,
                dismissedDateKey = "",
                lastSnoozeUntilMillis = 0L
            )
        }
    }

    fun setManualTime(alarmId: String, hour: Int, minute: Int) {
        updateAlarm(alarmId) {
            it.copy(
                offsetOption = FajrOffsetOption.MANUAL_TIME,
                manualHour = hour.coerceIn(0, 23),
                manualMinute = minute.coerceIn(0, 59),
                dismissedDateKey = "",
                lastSnoozeUntilMillis = 0L
            )
        }
    }

    fun setRepeatPattern(alarmId: String, pattern: FajrRepeatPattern) {
        updateAlarm(alarmId) {
            it.copy(
                repeatPattern = pattern,
                dismissedDateKey = ""
            )
        }
    }

    fun toggleCustomDay(alarmId: String, calendarDayOfWeek: Int) {
        updateAlarm(alarmId) { profile ->
            val current = profile.customDays.toMutableSet()
            if (calendarDayOfWeek in current) {
                if (current.size > 1) current.remove(calendarDayOfWeek)
            } else {
                current.add(calendarDayOfWeek)
            }
            val nextPattern = if (profile.repeatPattern == FajrRepeatPattern.SPECIFIC_DAYS ||
                profile.repeatPattern == FajrRepeatPattern.CUSTOM_DAYS
            ) {
                profile.repeatPattern
            } else {
                FajrRepeatPattern.SPECIFIC_DAYS
            }
            profile.copy(
                repeatPattern = nextPattern,
                customDays = current,
                dismissedDateKey = ""
            )
        }
    }

    fun selectBuiltInSound(alarmId: String, soundId: String) {
        updateAlarm(alarmId) { it.copy(soundId = soundId) }
    }

    fun selectCustomDeviceAudio(alarmId: String, uri: Uri, displayName: String) {
        updateAlarm(alarmId) {
            it.copy(
                soundId = FajrAlarmSoundOption.CUSTOM_URI_SOUND_ID,
                customAudioUri = uri.toString(),
                customAudioName = displayName
            )
        }
    }

    fun setVolume(alarmId: String, volume: Float) {
        val clamped = volume.coerceIn(0.05f, 1.0f)
        updateAlarm(alarmId) { it.copy(volume = clamped) }
        previewPlayer.updateVolume(clamped)
    }

    fun setVibrationEnabled(alarmId: String, enabled: Boolean) {
        updateAlarm(alarmId) { it.copy(vibrationEnabled = enabled) }
    }

    fun setSnoozeMinutes(alarmId: String, minutes: Int) {
        updateAlarm(alarmId) { it.copy(snoozeMinutes = minutes.coerceIn(1, 60)) }
    }

    fun setMaxRingDurationMinutes(alarmId: String, minutes: Int) {
        updateAlarm(alarmId) { it.copy(maxRingDurationMinutes = minutes.coerceIn(1, 30)) }
    }

    fun setWakeBackground(alarmId: String, backgroundId: String) {
        updateAlarm(alarmId) { it.copy(wakeBackgroundId = backgroundId) }
    }

    fun setLockScreenWakeEnabled(alarmId: String, enabled: Boolean) {
        updateAlarm(alarmId) { it.copy(lockScreenWakeEnabled = enabled) }
    }

    fun togglePreviewSound(profile: FajrAlarmProfile, soundId: String) {
        previewPlayer.togglePreview(
            soundId = soundId,
            customUri = profile.customAudioUri,
            customName = profile.customAudioName,
            volume = profile.volume
        )
    }

    fun stopPreview() {
        previewPlayer.stop()
    }

    fun triggerTestAlarmNow(alarmId: String = _selectedAlarmId.value) {
        previewPlayer.stop()
        val profile = _alarms.value.firstOrNull { it.id == alarmId } ?: currentSelectedAlarm()
        scheduler.triggerTestAlarmNow(
            profile = profile,
            preferences = preferencesProvider(),
            openWakeScreenActivity = true
        )
    }

    fun dismissActiveAlarm(alarmId: String, isTest: Boolean) {
        scheduler.dismissAlarm(
            alarmId = alarmId,
            isTest = isTest,
            preferences = preferencesProvider()
        )
        _alarms.value = store.loadAlarms()
        refreshDiagnostics()
    }

    fun snoozeActiveAlarm(alarmId: String, snoozeMinutes: Int, isTest: Boolean) {
        scheduler.snoozeAlarm(
            alarmId = alarmId,
            snoozeMinutes = snoozeMinutes,
            isTest = isTest,
            preferences = preferencesProvider()
        )
        _alarms.value = store.loadAlarms()
        refreshDiagnostics()
    }

    fun reloadAndRescheduleFromPrefs() {
        rescheduleNow(_alarms.value)
    }

    fun refreshDiagnostics() {
        scope.launch {
            val prefs = preferencesProvider()
            val list = _alarms.value
            val selected = currentSelectedAlarm()
            val report = withContext(Dispatchers.IO) {
                FajrAlarmAudioLibrary.ensureSoundReady(
                    context = application,
                    soundId = selected.soundId,
                    customUriString = selected.customAudioUri,
                    customName = selected.customAudioName
                )
                FajrAlarmDiagnostics.inspect(
                    context = application,
                    preferences = prefs,
                    alarms = list,
                    selectedAlarm = selected
                )
            }
            _diagnostics.value = report
        }
    }

    fun clearAllUserFajrAlarms() {
        previewPlayer.stop()
        FajrAlarmPlaybackService.stopAlarm(application)
        store.saveActiveRingingState(FajrActiveRingingState())
        _alarms.value.forEach {
            scheduler.cancelMainAlarmSlot(it.slotIndex)
            scheduler.cancelSnoozeSlot(it.slotIndex)
        }
        val reset = store.saveAlarms(listOf(FajrAlarmStore.defaultPrimaryAlarm()))
        _alarms.value = reset
        _selectedAlarmId.value = reset.first().id
        store.clearAllFajrLocks()
        refreshDiagnostics()
    }

    fun release() {
        previewPlayer.stop()
    }

    private fun updateAlarm(
        alarmId: String,
        transform: (FajrAlarmProfile) -> FajrAlarmProfile
    ) {
        val current = _alarms.value
        val idx = current.indexOfFirst { it.id == alarmId }
        if (idx < 0) return
        val updated = current.toMutableList()
        updated[idx] = transform(updated[idx])
        val saved = store.saveAlarms(updated)
        _alarms.value = saved
        rescheduleNow(saved)
    }

    private fun rescheduleNow(alarmsSnapshot: List<FajrAlarmProfile>) {
        val prefs = preferencesProvider()
        val rescheduled = scheduler.scheduleAllAlarms(
            preferences = prefs,
            alarmsOverride = alarmsSnapshot
        )
        _alarms.value = rescheduled
        refreshDiagnostics()
    }
}
