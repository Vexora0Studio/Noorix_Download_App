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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.PrayerName
import com.example.notifications.AdhanSoundMode
import com.example.notifications.PerPrayerSettings
import com.example.notifications.PrayerHealthReport
import com.example.notifications.PrayerProMaxSettings
import com.example.notifications.PrayerRugBackground
import com.example.ui.components.GlassCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdhanSoundModeSelector(
    isAr: Boolean,
    selectedMode: AdhanSoundMode,
    onSelectMode: (AdhanSoundMode) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (isAr) "نمط صوت التنبيه عند الأذان" else "Notification Audio Mode",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AdhanSoundMode.entries.forEach { mode ->
                val selected = selectedMode == mode
                FilterChip(
                    selected = selected,
                    onClick = { onSelectMode(mode) },
                    label = {
                        Text(
                            text = if (isAr) mode.titleAr else mode.titleEn,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("adhan_sound_mode_${mode.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
fun LockScreenAndVibrationControls(
    isAr: Boolean,
    proMaxSettings: PrayerProMaxSettings,
    onToggleVibration: (Boolean) -> Unit,
    onToggleLockScreenVisibility: (Boolean) -> Unit,
    onToggleLockScreenMinimal: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Vibration, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isAr) "اهتزاز عند الأذان" else "Vibration on Prayer Alert",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (isAr) "تنبيه حسي لطيف مع الإشعار" else "Gentle haptic pulse on prayer arrival",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = proMaxSettings.vibrationEnabled,
                onCheckedChange = onToggleVibration,
                modifier = Modifier.testTag("adhan_vibration_switch")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isAr) "الظهور على شاشة القفل" else "Show on Lock Screen",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (isAr) "إظهار موعد الصلاة على شاشة القفل" else "Display prayer notification over lock screen",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = proMaxSettings.lockScreenVisibility,
                onCheckedChange = onToggleLockScreenVisibility,
                modifier = Modifier.testTag("adhan_lockscreen_switch")
            )
        }

        if (proMaxSettings.lockScreenVisibility) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = if (isAr) "إخفاء التفاصيل الحساسة على القفل" else "Minimal Lock-Screen Privacy",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (isAr) "إظهار نص مختصر فقط على شاشة القفل" else "Show redacted prayer summary on locked screen",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = proMaxSettings.lockScreenPrivacyMinimal,
                    onCheckedChange = onToggleLockScreenMinimal,
                    modifier = Modifier.testTag("adhan_lockscreen_privacy_switch")
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerProMaxPerPrayerCard(
    isAr: Boolean,
    prayer: PrayerName,
    adhanEnabled: Boolean,
    perPrayer: PerPrayerSettings,
    onToggleAdhan: (Boolean) -> Unit,
    onSelectPreReminder: (Int) -> Unit,
    onTogglePrayerMode: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAr) prayer.titleAr else prayer.titleEn,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (adhanEnabled) {
                            if (isAr) "صوت الأذان مفعّل" else "Adhan Audio Enabled"
                        } else {
                            if (isAr) "إشعار صامت فقط" else "Silent Notification Only"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (adhanEnabled) Color(0xFF059669) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = adhanEnabled,
                    onCheckedChange = onToggleAdhan,
                    modifier = Modifier.testTag("adhan_prayer_toggle_${prayer.key.lowercase()}")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isAr) "تذكير ما قبل الصلاة" else "Pre-Prayer Reminder",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PrayerProMaxSettings.allowedPreReminderOffsets.forEach { mins ->
                    FilterChip(
                        selected = perPrayer.preReminderMinutes == mins,
                        onClick = { onSelectPreReminder(mins) },
                        label = {
                            Text(
                                text = if (mins == 0) {
                                    if (isAr) "إيقاف" else "Off"
                                } else {
                                    if (isAr) "$mins د" else "${mins}m"
                                },
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("pre_reminder_${prayer.key}_$mins")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isAr) "فتح وضع الصلاة لهذه الصلاة" else "Open Prayer Mode for ${prayer.titleEn}",
                    style = MaterialTheme.typography.labelMedium
                )
                Switch(
                    checked = perPrayer.prayerModeEnabled,
                    onCheckedChange = onTogglePrayerMode,
                    modifier = Modifier.testTag("prayer_mode_toggle_${prayer.key}")
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerModeCustomizationCard(
    isAr: Boolean,
    proMaxSettings: PrayerProMaxSettings,
    onToggleGlobalPrayerMode: (Boolean) -> Unit,
    onSelectBackground: (String) -> Unit,
    onSelectDuration: (Int) -> Unit,
    onPreviewPrayerMode: () -> Unit
) {
    GlassCard(modifier = Modifier.testTag("prayer_mode_settings_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Mosque, contentDescription = null, tint = Color(0xFF059669))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isAr) "شاشة وضع الصلاة (NOORIX PRAYER MODE)" else "NOORIX PRAYER MODE (Optional)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isAr) {
                            "شاشة هادئة بخلفية سجادة صلاة عند دخول الوقت اختيارياً"
                        } else {
                            "Optional full-screen Islamic prayer rug sanctuary on prayer arrival"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = proMaxSettings.prayerModeGlobalEnabled,
                onCheckedChange = onToggleGlobalPrayerMode,
                modifier = Modifier.testTag("prayer_mode_global_switch")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = if (isAr) "اختر خلفية سجادة الصلاة" else "Prayer Rug Background",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PrayerRugBackground.entries.forEach { rug ->
                val selected = proMaxSettings.prayerModeBackgroundId == rug.id
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) Color(0xFF059669) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectBackground(rug.id) }
                        .testTag("prayer_rug_${rug.id}")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                        ) {
                            Image(
                                painter = painterResource(id = rug.drawableResId),
                                contentDescription = if (isAr) rug.titleAr else rug.titleEn,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFFFBBF24),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = if (isAr) rug.titleAr else rug.titleEn,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = if (isAr) "مدة الإغلاق التلقائي" else "Auto-Close Timer",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PrayerProMaxSettings.allowedPrayerModeDurations.forEach { seconds ->
                FilterChip(
                    selected = proMaxSettings.prayerModeDurationSeconds == seconds,
                    onClick = { onSelectDuration(seconds) },
                    label = {
                        Text(
                            if (seconds == 0) {
                                if (isAr) "إغلاق يدوي" else "Manual"
                            } else {
                                if (isAr) "${seconds} ثانية" else "${seconds}s"
                            }
                        )
                    },
                    modifier = Modifier.testTag("prayer_mode_duration_$seconds")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onPreviewPrayerMode,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("prayer_mode_preview_button")
        ) {
            Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isAr) "معاينة وضع الصلاة الآن" else "Preview Prayer Mode Now")
        }
    }
}

@Composable
fun PrayerHealthSummaryShortcutCard(
    isAr: Boolean,
    report: PrayerHealthReport,
    onOpenPrayerHealth: () -> Unit
) {
    GlassCard(
        onClick = onOpenPrayerHealth,
        modifier = Modifier.testTag("prayer_health_shortcut_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF059669).copy(alpha = 0.14f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.HealthAndSafety,
                        contentDescription = null,
                        tint = Color(0xFF059669),
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isAr) "فحص صحة الأذان والتنبيهات" else "NOORIX PRAYER HEALTH",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isAr) {
                            "${report.passCount} سليم • ${report.warningCount} تنبيه • ${report.failCount} عطل"
                        } else {
                            "${report.passCount} Passed • ${report.warningCount} Warnings • ${report.failCount} Failed"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (report.failCount > 0) MaterialTheme.colorScheme.error else Color(0xFF059669)
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
