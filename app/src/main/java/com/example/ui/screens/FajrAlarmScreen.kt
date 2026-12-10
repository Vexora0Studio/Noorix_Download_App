package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.fajralarm.FajrAlarmAudioLibrary
import com.example.fajralarm.FajrAlarmCalculator
import com.example.fajralarm.FajrAlarmController
import com.example.fajralarm.FajrAlarmProfile
import com.example.fajralarm.FajrAlarmSoundOption
import com.example.fajralarm.FajrOffsetOption
import com.example.fajralarm.FajrRepeatPattern
import com.example.fajralarm.FajrSoundCategory
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FajrAlarmScreen(
    controller: FajrAlarmController,
    preferences: UserPreferences,
    onRequestExactAlarmPermission: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isArabic = preferences.language == AppLanguage.ARABIC

    val alarms by controller.alarms.collectAsStateWithLifecycle()
    val selectedId by controller.selectedAlarmId.collectAsStateWithLifecycle()
    val diagnostics by controller.diagnostics.collectAsStateWithLifecycle()
    val previewingSoundId by controller.previewingSoundId.collectAsStateWithLifecycle()

    val activeProfile = alarms.firstOrNull { it.id == selectedId }
        ?: alarms.firstOrNull()
        ?: controller.currentSelectedAlarm()

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var selectedSoundCategory by remember(activeProfile.id, activeProfile.soundId) {
        val cat = when {
            activeProfile.soundId == FajrAlarmSoundOption.CUSTOM_URI_SOUND_ID -> FajrSoundCategory.CUSTOM_FILE
            else -> FajrAlarmSoundOption.findById(activeProfile.soundId)?.category ?: FajrSoundCategory.ISLAMIC_WAKE
        }
        mutableStateOf(cat)
    }

    LaunchedEffect(Unit) {
        controller.refreshDiagnostics()
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(30_000L)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        controller.refreshDiagnostics()
    }

    val openAudioFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            val displayName = FajrAlarmAudioLibrary.resolveUriDisplayName(context, uri)
                ?: if (isArabic) "ملف صوتي مخصص" else "Custom Audio"
            controller.selectCustomDeviceAudio(activeProfile.id, uri, displayName)
            selectedSoundCategory = FajrSoundCategory.CUSTOM_FILE
        }
    }

    BackHandler {
        controller.stopPreview()
        onBack()
    }

    val resolvedTrigger = remember(activeProfile, preferences, nowMillis) {
        FajrAlarmCalculator.resolveNextTrigger(activeProfile, preferences, nowMillis)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("fajr_alarm_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Index 0: Header Bar
        item {
            GlassCard(
                modifier = Modifier.widthIn(max = 640.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            controller.stopPreview()
                            onBack()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("fajr_alarm_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isArabic) "رجوع" else "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabic) stringResource(R.string.fajr_alarm_title) else "Smart Fajr Alarm Pro",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isArabic) {
                                "منبه استيقاظ اختياري مرتبط تلقائياً بموعد الفجر الفعلي"
                            } else {
                                "Optional wake-up system synced automatically with real Fajr solar time"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Index 1: Multiple Fajr Alarms Switcher
        item {
            GlassCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isArabic) "المنبهات (${alarms.size}/${FajrAlarmProfile.MAX_ALARMS})" else "Fajr Alarms (${alarms.size}/${FajrAlarmProfile.MAX_ALARMS})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (alarms.size > 1) {
                            IconButton(
                                onClick = { controller.deleteAlarm(activeProfile.id) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("fajr_delete_alarm_button")
                                    .semantics {
                                        contentDescription = if (isArabic) "حذف المنبه المحدد" else "Delete selected alarm"
                                    }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        if (alarms.size < FajrAlarmProfile.MAX_ALARMS) {
                            OutlinedButton(
                                onClick = { controller.createNewAlarm() },
                                modifier = Modifier.testTag("fajr_add_alarm_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isArabic) "منبه جديد" else "Add Alarm")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(alarms, key = { it.id }) { item ->
                        val isSel = item.id == activeProfile.id
                        FilterChip(
                            selected = isSel,
                            onClick = { controller.selectAlarm(item.id) },
                            label = {
                                val statusDot = if (item.enabled) "● " else "○ "
                                Text("$statusDot${item.label}")
                            },
                            modifier = Modifier.testTag("fajr_alarm_tab_${item.slotIndex}")
                        )
                    }
                }
            }
        }

        // Index 2: Primary Enable Toggle + Next Fajr Trigger & Test Alarm Button
        item {
            GlassCard(
                modifier = Modifier.widthIn(max = 640.dp),
                containerColor = if (activeProfile.enabled) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NightsStay,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = activeProfile.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (activeProfile.enabled) {
                                    if (isArabic) "مفعّل وسيعمل تلقائياً حتى مع إغلاق التطبيق" else "Enabled — runs reliably via background AlarmManager"
                                } else {
                                    if (isArabic) "معطّل (اختياري) — فعّله عند الرغبة" else "Disabled (optional) — turn on whenever needed"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = activeProfile.enabled,
                        onCheckedChange = { enabled ->
                            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                                if (!granted) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            }
                            controller.setAlarmEnabled(activeProfile.id, enabled)
                        },
                        modifier = Modifier.testTag("fajr_alarm_enable_switch")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val todayFajrText = resolvedTrigger?.todayFajrTimeFormatted ?: "--:--"
                        Text(
                            text = if (isArabic) {
                                "أذان الفجر الفعلي (${preferences.customLocationLabel}): $todayFajrText"
                            } else {
                                "Real Fajr Adhan (${preferences.customLocationLabel}): $todayFajrText"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (resolvedTrigger != null) {
                            val dateLbl = if (isArabic) resolvedTrigger.targetDateLabelAr else resolvedTrigger.targetDateLabelEn
                            val countdown = FajrAlarmCalculator.formatCountdown(resolvedTrigger.remainingMillis, isArabic)
                            Text(
                                text = if (resolvedTrigger.isSnoozed) {
                                    if (isArabic) {
                                        "موعد الغفوة القادم: ${resolvedTrigger.targetTimeFormatted} • $countdown"
                                    } else {
                                        "Snooze trigger: ${resolvedTrigger.targetTimeFormatted} • $countdown"
                                    }
                                } else {
                                    if (isArabic) {
                                        "موعد الرنين القادم: ${resolvedTrigger.targetTimeFormatted} ($dateLbl) • $countdown"
                                    } else {
                                        "Next alarm ring: ${resolvedTrigger.targetTimeFormatted} ($dateLbl) • $countdown"
                                    }
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("fajr_next_trigger_summary")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { controller.triggerTestAlarmNow(activeProfile.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("fajr_test_alarm_now_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isArabic) stringResource(R.string.fajr_test_alarm_now) else "Test Alarm Now",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Index 3: Smart Wake-Up Offset & Manual Time Picker
        item {
            GlassCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Text(
                    text = if (isArabic) "توقيت الاستيقاظ بالنسبة للفجر" else "Wake-Up Time Relative to Fajr",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isArabic) {
                        "يتحدث يومياً تلقائياً مع تغير أذان الفجر"
                    } else {
                        "Automatically recalculates daily whenever Fajr shifts"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FajrOffsetOption.entries.forEach { option ->
                        FilterChip(
                            selected = activeProfile.offsetOption == option,
                            onClick = { controller.setOffsetOption(activeProfile.id, option) },
                            label = { Text(if (isArabic) option.titleAr else option.titleEn) },
                            modifier = Modifier.testTag("fajr_offset_${option.name.lowercase()}")
                        )
                    }
                }

                if (activeProfile.offsetOption == FajrOffsetOption.MANUAL_TIME) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isArabic) {
                                    "الوقت اليدوي: ${FajrAlarmCalculator.formatManualTime(activeProfile.manualHour, activeProfile.manualMinute)}"
                                } else {
                                    "Manual Time: ${FajrAlarmCalculator.formatManualTime(activeProfile.manualHour, activeProfile.manualMinute)}"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("fajr_manual_time_display")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            controller.setManualTime(
                                                activeProfile.id,
                                                (activeProfile.manualHour + 23) % 24,
                                                activeProfile.manualMinute
                                            )
                                        },
                                        modifier = Modifier.testTag("fajr_manual_hour_minus")
                                    ) {
                                        Icon(Icons.Rounded.Remove, contentDescription = if (isArabic) "إنقاص ساعة" else "Decrease hour")
                                    }
                                    Text(if (isArabic) "ساعة" else "Hr", style = MaterialTheme.typography.labelLarge)
                                    IconButton(
                                        onClick = {
                                            controller.setManualTime(
                                                activeProfile.id,
                                                (activeProfile.manualHour + 1) % 24,
                                                activeProfile.manualMinute
                                            )
                                        },
                                        modifier = Modifier.testTag("fajr_manual_hour_plus")
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = if (isArabic) "زيادة ساعة" else "Increase hour")
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            controller.setManualTime(
                                                activeProfile.id,
                                                activeProfile.manualHour,
                                                (activeProfile.manualMinute + 55) % 60
                                            )
                                        },
                                        modifier = Modifier.testTag("fajr_manual_min_minus")
                                    ) {
                                        Icon(Icons.Rounded.Remove, contentDescription = if (isArabic) "إنقاص 5 دقائق" else "Decrease 5 min")
                                    }
                                    Text(if (isArabic) "دقيقة" else "Min", style = MaterialTheme.typography.labelLarge)
                                    IconButton(
                                        onClick = {
                                            controller.setManualTime(
                                                activeProfile.id,
                                                activeProfile.manualHour,
                                                (activeProfile.manualMinute + 5) % 60
                                            )
                                        },
                                        modifier = Modifier.testTag("fajr_manual_min_plus")
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = if (isArabic) "زيادة 5 دقائق" else "Increase 5 min")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Index 4: Repeat Days & Snooze Duration Controls
        item {
            GlassCard(modifier = Modifier.widthIn(max = 640.dp)) {
                Text(
                    text = if (isArabic) "التكرار والغفوة" else "Repeat Days & Snooze",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FajrRepeatPattern.entries.forEach { pattern ->
                        FilterChip(
                            selected = activeProfile.repeatPattern == pattern,
                            onClick = { controller.setRepeatPattern(activeProfile.id, pattern) },
                            label = { Text(if (isArabic) pattern.titleAr else pattern.titleEn) },
                            modifier = Modifier.testTag("fajr_repeat_${pattern.name.lowercase()}")
                        )
                    }
                }

                if (activeProfile.repeatPattern == FajrRepeatPattern.SPECIFIC_DAYS ||
                    activeProfile.repeatPattern == FajrRepeatPattern.CUSTOM_DAYS
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FajrRepeatPattern.ORDERED_DAYS.forEach { (dayConst, arName, enName) ->
                            val selected = dayConst in activeProfile.customDays
                            FilterChip(
                                selected = selected,
                                onClick = { controller.toggleCustomDay(activeProfile.id, dayConst) },
                                label = { Text(if (isArabic) arName else enName) },
                                modifier = Modifier.testTag("fajr_day_chip_$dayConst")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (isArabic) "مدة الغفوة الافتراضية" else "Default Snooze Duration",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FajrAlarmProfile.snoozePresets.forEach { mins ->
                        FilterChip(
                            selected = activeProfile.snoozeMinutes == mins,
                            onClick = { controller.setSnoozeMinutes(activeProfile.id, mins) },
                            label = { Text(if (isArabic) "$mins دقائق" else "$mins min") },
                            modifier = Modifier.testTag("fajr_snooze_preset_$mins")
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                controller.setSnoozeMinutes(
                                    activeProfile.id,
                                    (activeProfile.snoozeMinutes - 1).coerceAtLeast(1)
                                )
                            },
                            modifier = Modifier.testTag("fajr_snooze_minus")
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = if (isArabic) "إنقاص الغفوة" else "Decrease snooze")
                        }
                        Text(
                            text = if (isArabic) "مخصص: ${activeProfile.snoozeMinutes} د" else "Custom: ${activeProfile.snoozeMinutes}m",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("fajr_snooze_value_text")
                        )
                        IconButton(
                            onClick = {
                                controller.setSnoozeMinutes(
                                    activeProfile.id,
                                    (activeProfile.snoozeMinutes + 1).coerceAtMost(60)
                                )
                            },
                            modifier = Modifier.testTag("fajr_snooze_plus")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = if (isArabic) "زيادة الغفوة" else "Increase snooze")
                        }
                    }
                }
            }
        }

        // Index 5: Sound Library
        item {
            Column(modifier = Modifier.widthIn(max = 640.dp)) {
                FajrSoundPickerSection(
                    profile = activeProfile,
                    selectedCategory = selectedSoundCategory,
                    previewingSoundId = previewingSoundId,
                    isArabic = isArabic,
                    onSelectCategory = { selectedSoundCategory = it },
                    onSelectBuiltInSound = { soundId ->
                        controller.selectBuiltInSound(activeProfile.id, soundId)
                    },
                    onPickCustomAudio = {
                        openAudioFileLauncher.launch(arrayOf("audio/*"))
                    },
                    onTogglePreview = { soundId ->
                        controller.togglePreviewSound(activeProfile, soundId)
                    },
                    onVolumeChange = { vol -> controller.setVolume(activeProfile.id, vol) },
                    onVibrationChange = { enabled -> controller.setVibrationEnabled(activeProfile.id, enabled) },
                    onMaxRingMinutesChange = { mins ->
                        controller.setMaxRingDurationMinutes(activeProfile.id, mins)
                    }
                )
            }
        }

        // Index 6: Wake-Up Screen Background & Lock Screen Wake
        item {
            Column(modifier = Modifier.widthIn(max = 640.dp)) {
                FajrWakeBackgroundSection(
                    profile = activeProfile,
                    isArabic = isArabic,
                    onSelectBackground = { bgId ->
                        controller.setWakeBackground(activeProfile.id, bgId)
                    },
                    onToggleLockScreenWake = { enabled ->
                        controller.setLockScreenWakeEnabled(activeProfile.id, enabled)
                    }
                )
            }
        }

        // Index 7: 7-Point Smart Diagnostics
        item {
            Column(modifier = Modifier.widthIn(max = 640.dp)) {
                FajrDiagnosticsSection(
                    report = diagnostics,
                    isArabic = isArabic,
                    onRefresh = { controller.refreshDiagnostics() },
                    onRequestExactAlarm = onRequestExactAlarmPermission,
                    onOpenBatterySettings = {
                        try {
                            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                            } else {
                                Intent(Settings.ACTION_SETTINGS)
                            }
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            try {
                                context.startActivity(
                                    Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                                )
                            } catch (_: Exception) {
                            }
                        }
                    },
                    onOpenNotificationSettings = {
                        try {
                            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                }
                            } else {
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                            }
                            context.startActivity(intent)
                        } catch (_: Exception) {
                        }
                    }
                )
            }
        }

        // Index 8: Footer
        item {
            VexoraFooter(isArabic = isArabic)
        }
    }
}
