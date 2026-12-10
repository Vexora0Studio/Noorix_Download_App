package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.fajralarm.FajrAlarmProfile
import com.example.fajralarm.FajrAlarmSoundOption
import com.example.fajralarm.FajrDiagnosticStatus
import com.example.fajralarm.FajrDiagnosticsReport
import com.example.fajralarm.FajrSoundCategory
import com.example.fajralarm.FajrWakeBackground
import com.example.ui.components.GlassCard
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FajrSoundPickerSection(
    profile: FajrAlarmProfile,
    selectedCategory: FajrSoundCategory,
    previewingSoundId: String?,
    isArabic: Boolean,
    onSelectCategory: (FajrSoundCategory) -> Unit,
    onSelectBuiltInSound: (String) -> Unit,
    onPickCustomAudio: () -> Unit,
    onTogglePreview: (String) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onMaxRingMinutesChange: (Int) -> Unit
) {
    GlassCard {
        Text(
            text = if (isArabic) "مكتبة أصوات منبه الفجر" else "Fajr Alarm Sound Library",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (isArabic) {
                "مفصولة عن صوت الأذان العام — تدعم أذان الفجر والأصوات الهادئة وملفات جهازك"
            } else {
                "Isolated from main Adhan audio — choose Fajr Adhan, peaceful tones, or a device file"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FajrSoundCategory.entries.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { onSelectCategory(category) },
                    label = {
                        Text(if (isArabic) category.titleAr else category.titleEn)
                    },
                    modifier = Modifier.testTag("fajr_sound_cat_${category.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedCategory == FajrSoundCategory.CUSTOM_FILE) {
            val isCustomActive = profile.soundId == FajrAlarmSoundOption.CUSTOM_URI_SOUND_ID &&
                profile.customAudioUri.isNotBlank()
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(
                    1.dp,
                    if (isCustomActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (isCustomActive) {
                            if (isArabic) "الملف المختار: ${profile.customAudioName}" else "Selected File: ${profile.customAudioName}"
                        } else {
                            if (isArabic) "لم يتم اختيار ملف صوتي من الهاتف بعد" else "No phone audio file selected yet"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onPickCustomAudio,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fajr_pick_custom_audio_button")
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isArabic) "اختيار ملف صوتي" else "Choose Audio File")
                        }
                        if (isCustomActive) {
                            val isPlaying = previewingSoundId == FajrAlarmSoundOption.CUSTOM_URI_SOUND_ID
                            OutlinedButton(
                                onClick = { onTogglePreview(FajrAlarmSoundOption.CUSTOM_URI_SOUND_ID) },
                                modifier = Modifier.testTag("fajr_preview_custom_audio_button")
                            ) {
                                Icon(
                                    if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isArabic) "معاينة" else "Preview"
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val options = FajrAlarmSoundOption.builtInOptions.filter { it.category == selectedCategory }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { opt ->
                    val selected = profile.soundId == opt.id
                    val isPlaying = previewingSoundId == opt.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectBuiltInSound(opt.id) }
                            .testTag("fajr_sound_option_${opt.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isArabic) opt.titleAr else opt.titleEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isArabic) opt.subtitleAr else opt.subtitleEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { onTogglePreview(opt.id) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("fajr_preview_sound_${opt.id}")
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) {
                                        if (isArabic) "إيقاف المعاينة" else "Stop Preview"
                                    } else {
                                        if (isArabic) "تجربة الصوت" else "Preview Sound"
                                    },
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isArabic) "مستوى صوت المنبه" else "Alarm Volume",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${(profile.volume * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = profile.volume,
            onValueChange = onVolumeChange,
            valueRange = 0.1f..1.0f,
            modifier = Modifier.testTag("fajr_alarm_volume_slider")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabic) "الاهتزاز عند الرنين" else "Vibration",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (isArabic) "تفعيل اهتزاز الإيقاظ مع الصوت" else "Vibrate while Fajr alarm rings",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = profile.vibrationEnabled,
                onCheckedChange = onVibrationChange,
                modifier = Modifier.testTag("fajr_vibration_switch")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (isArabic) "أقصى مدة رنين مستمر قبل الإيقاف التلقائي" else "Max Continuous Ring Duration",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FajrAlarmProfile.maxRingDurationOptions.forEach { mins ->
                FilterChip(
                    selected = profile.maxRingDurationMinutes == mins,
                    onClick = { onMaxRingMinutesChange(mins) },
                    label = { Text(if (isArabic) "$mins د" else "${mins}m") },
                    modifier = Modifier.testTag("fajr_max_duration_$mins")
                )
            }
        }
    }
}

@Composable
fun FajrWakeBackgroundSection(
    profile: FajrAlarmProfile,
    isArabic: Boolean,
    onSelectBackground: (String) -> Unit,
    onToggleLockScreenWake: (Boolean) -> Unit
) {
    GlassCard {
        Text(
            text = if (isArabic) "مظهر شاشة الاستيقاظ للفجر" else "Wake-Up Screen Appearance",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (isArabic) {
                "اختر خلفية سجادة الصلاة أو إطلالة الفجر الهادئة"
            } else {
                "Select a realistic prayer mat or tranquil dawn background"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(FajrWakeBackground.entries, key = { it.id }) { bg ->
                val selected = profile.wakeBackgroundId == bg.id
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier
                        .width(124.dp)
                        .height(108.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectBackground(bg.id) }
                        .testTag("fajr_bg_${bg.id}")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(bg.drawableRes),
                            contentDescription = if (isArabic) bg.titleAr else bg.titleEn,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            color = Color(0xAA07111E),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = if (isArabic) bg.titleAr else bg.titleEn,
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabic) "الفتح التلقائي فوق شاشة القفل" else "Show Over Lock Screen",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (isArabic) {
                        "إظهار شاشة الفجر مع أزرار الإيقاف والغفوة مباشرة"
                    } else {
                        "Wake screen with Stop and Snooze buttons immediately"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = profile.lockScreenWakeEnabled,
                onCheckedChange = onToggleLockScreenWake,
                modifier = Modifier.testTag("fajr_lock_screen_switch")
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FajrDiagnosticsSection(
    report: FajrDiagnosticsReport,
    isArabic: Boolean,
    onRefresh: () -> Unit,
    onRequestExactAlarm: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenNotificationSettings: () -> Unit
) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabic) "فحص النظام وصحة المنبه" else "Smart Alarm Diagnostics",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isArabic) {
                        "ناجح: ${report.passCount} • تنبيه: ${report.warningCount} • يتطلب إجراء: ${report.failCount}"
                    } else {
                        "Pass: ${report.passCount} • Warning: ${report.warningCount} • Action needed: ${report.failCount}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("fajr_diagnostics_refresh_button")
                    .semantics {
                        contentDescription = if (isArabic) "تحديث الفحص" else "Refresh diagnostics"
                    }
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            report.items.forEach { item ->
                val icon = when (item.status) {
                    FajrDiagnosticStatus.PASS -> Icons.Rounded.CheckCircle
                    FajrDiagnosticStatus.WARNING -> Icons.Rounded.Warning
                    FajrDiagnosticStatus.FAIL -> Icons.Rounded.Error
                }
                val tint = when (item.status) {
                    FajrDiagnosticStatus.PASS -> Color(0xFF10B981)
                    FajrDiagnosticStatus.WARNING -> Color(0xFFF59E0B)
                    FajrDiagnosticStatus.FAIL -> MaterialTheme.colorScheme.error
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.40f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fajr_diag_item_${item.key}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = item.status.name,
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isArabic) item.titleAr else item.titleEn,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isArabic) item.detailAr else item.detailEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!report.canScheduleExactAlarms) {
                OutlinedButton(
                    onClick = onRequestExactAlarm,
                    modifier = Modifier.testTag("fajr_fix_exact_alarm_btn")
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isArabic) "منح المنبه الدقيق" else "Grant Exact Alarm")
                }
            }
            if (!report.isBatteryOptimizationIgnored) {
                OutlinedButton(
                    onClick = onOpenBatterySettings,
                    modifier = Modifier.testTag("fajr_fix_battery_btn")
                ) {
                    Icon(Icons.Rounded.BatteryChargingFull, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isArabic) "استثناء البطارية (XOS)" else "Unrestricted Battery")
                }
            }
            OutlinedButton(
                onClick = onOpenNotificationSettings,
                modifier = Modifier.testTag("fajr_fix_notifications_btn")
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isArabic) "إعدادات الإشعارات" else "Notification Settings")
            }
        }
    }
}
