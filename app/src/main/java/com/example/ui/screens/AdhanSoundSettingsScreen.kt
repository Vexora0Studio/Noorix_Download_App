package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.audio.AudioSourceKind
import com.example.data.model.AdhanVoice
import com.example.data.model.AppLanguage
import com.example.data.model.OfflineStorageSummary
import com.example.data.model.PrayerName
import com.example.data.model.UserPreferences
import com.example.data.repository.IslamicContentProvider
import com.example.notifications.AdhanSoundMode
import com.example.notifications.PrayerHealthReport
import com.example.notifications.PrayerProMaxSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.ui.viewmodel.AdhanPreloadState
import kotlin.math.roundToInt

@Composable
fun AdhanSoundSettingsScreen(
    preferences: UserPreferences,
    isOnline: Boolean,
    storageSummary: OfflineStorageSummary,
    audioState: AudioPlaybackState,
    previewingVoiceId: String?,
    adhanPreloadState: AdhanPreloadState,
    canScheduleExactAlarms: Boolean,
    proMaxSettings: PrayerProMaxSettings = PrayerProMaxSettings(),
    prayerHealthReport: PrayerHealthReport = PrayerHealthReport(),
    onSelectAdhanVoice: (String) -> Unit,
    onPreviewAdhanVoice: (String) -> Unit,
    onStopAdhanPreview: () -> Unit,
    onTestFullScreenAdhan: () -> Unit,
    onSetAdhanVolume: (Float) -> Unit,
    onSetAdhanMuted: (Boolean) -> Unit,
    onTogglePrayerAdhan: (PrayerName, Boolean) -> Unit,
    onTogglePrayerNotifications: (Boolean) -> Unit,
    onRequestExactAlarmPermission: () -> Unit,
    onUnlockAndPreloadAdhan: () -> Unit,
    onDownloadAdhanVoice: (AdhanVoice) -> Unit,
    onOpenDownloadCenter: () -> Unit,
    onSelectSoundMode: (AdhanSoundMode) -> Unit = {},
    onToggleVibration: (Boolean) -> Unit = {},
    onToggleLockScreenVisibility: (Boolean) -> Unit = {},
    onToggleLockScreenPrivacyMinimal: (Boolean) -> Unit = {},
    onSelectPreReminder: (PrayerName, Int) -> Unit = { _, _ -> },
    onTogglePerPrayerMode: (PrayerName, Boolean) -> Unit = { _, _ -> },
    onToggleGlobalPrayerMode: (Boolean) -> Unit = {},
    onSelectPrayerModeBackground: (String) -> Unit = {},
    onSelectPrayerModeDuration: (Int) -> Unit = {},
    onOpenPrayerHealth: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler {
        onStopAdhanPreview()
        onBack()
    }
    val isAr = preferences.language == AppLanguage.ARABIC
    val activeVoice = IslamicContentProvider.adhanVoices.firstOrNull {
        it.id == preferences.selectedAdhanVoiceId
    } ?: IslamicContentProvider.adhanVoices.first()
    val offlineInfoById = storageSummary.adhanFiles.associateBy { it.voice.id }
    val activeAdhanPlayback = audioState.kind == AudioSourceKind.ADHAN

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("adhan_sound_settings_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Index 0: Header Card + Prayer Health quick icon
        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            onStopAdhanPreview()
                            onBack()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("adhan_sound_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isAr) "رجوع" else "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "إدارة صوت الأذان والمؤذنين" else "Adhan Sound & Muezzin",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) {
                                "الأذان الكامل أو التنبيه الهادئ، التذكير المسبق، ووضع الصلاة"
                            } else {
                                "Full Adhan or short alert, pre-prayer alerts & Prayer Mode"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOpenPrayerHealth,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("adhan_header_health_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.HealthAndSafety,
                            contentDescription = if (isAr) "صحة الأذان" else "Prayer Health",
                            tint = Color(0xFF059669)
                        )
                    }
                }
            }
        }

        // Index 1: Active Muezzin Summary + Sound Mode Selector + Simulate
        item {
            GlassCard(modifier = Modifier.testTag("adhan_sound_active_card")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isAr) "المؤذن المختار للإشعارات" else "Active Notification Muezzin",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) activeVoice.nameAr else activeVoice.nameEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) activeVoice.originAr else activeVoice.originEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val isReady = adhanPreloadState is AdhanPreloadState.Ready && preferences.isAdhanUnlocked
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isReady) Color(0xFF10B981).copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (isReady) {
                                if (isAr) "جاهز أوفلاين" else "Offline Ready"
                            } else {
                                if (isAr) "بديل مدمج ✓" else "Chime Ready"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isReady) Color(0xFF059669) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                AdhanSoundModeSelector(
                    isAr = isAr,
                    selectedMode = proMaxSettings.soundMode,
                    onSelectMode = onSelectSoundMode
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onTestFullScreenAdhan,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("adhan_sound_fullscreen_test_button")
                    ) {
                        Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAr) "محاكاة تنبيه الأذان" else "Simulate Adhan Alert",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val isReady = adhanPreloadState is AdhanPreloadState.Ready && preferences.isAdhanUnlocked
                    OutlinedButton(
                        onClick = onUnlockAndPreloadAdhan,
                        colors = if (isReady) {
                            ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF059669))
                        } else {
                            ButtonDefaults.outlinedButtonColors()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("adhan_sound_preload_button")
                    ) {
                        if (adhanPreloadState is AdhanPreloadState.Preloading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isReady) {
                                if (isAr) "مفعّل محلياً ✓" else "Cached ✓"
                            } else {
                                if (isAr) "تجهيز أوفلاين" else "Preload Audio"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Index 2: Muezzin Voices Section Header
        item {
            Column(modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    text = if (isAr) "اختر وعاين صوت المؤذن" else "Select & Preview Muezzin Voices",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isAr) {
                        "اضغط «معاينة» للاستماع الفوري، أو اضغط البطاقة لتعيين الصوت لتنبيهات الصلاة"
                    } else {
                        "Tap Preview to audition any voice, or select a card as your prayer Adhan voice"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Indices 3..6: 4 Individual Muezzin Voice Cards
        items(IslamicContentProvider.adhanVoices, key = { it.id }) { voice ->
            val isSelected = preferences.selectedAdhanVoiceId == voice.id
            val isPreviewTarget = previewingVoiceId == voice.id && activeAdhanPlayback
            val isPreparingThis = isPreviewTarget && audioState.isPreparing
            val isPlayingThis = isPreviewTarget && audioState.isPlaying
            val offlineInfo = offlineInfoById[voice.id]
            val isDownloaded = offlineInfo?.isDownloaded == true

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
                } else {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                },
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                    }
                ),
                tonalElevation = if (isSelected) 4.dp else 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onSelectAdhanVoice(voice.id) }
                    .testTag("adhan_voice_card_${voice.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = { onSelectAdhanVoice(voice.id) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("adhan_select_button_${voice.id}")
                            ) {
                                Icon(
                                    imageVector = if (isSelected) {
                                        Icons.Default.CheckCircle
                                    } else {
                                        Icons.Default.RadioButtonUnchecked
                                    },
                                    contentDescription = if (isAr) "اختيار ${voice.nameAr}" else "Select ${voice.nameEn}",
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAr) voice.nameAr else voice.nameEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isAr) voice.originAr else voice.originEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isDownloaded) {
                                Color(0xFF10B981).copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                            }
                        ) {
                            Text(
                                text = if (isDownloaded) {
                                    val kb = ((offlineInfo?.fileSizeBytes ?: 0L) / 1024L).coerceAtLeast(1L)
                                    if (isAr) "محفوظ • ${kb}KB" else "Offline • ${kb}KB"
                                } else {
                                    if (isAr) "متاح عبر الإنترنت" else "Online"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDownloaded) Color(0xFF059669) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onPreviewAdhanVoice(voice.id) },
                            colors = if (isPlayingThis || isPreparingThis) {
                                ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                            } else {
                                ButtonDefaults.buttonColors()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("adhan_preview_button_${voice.id}")
                        ) {
                            if (isPreparingThis) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onTertiary,
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (isPlayingThis) Icons.Default.Stop else Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isPreparingThis -> if (isAr) "جارٍ التحضير..." else "Loading..."
                                    isPlayingThis -> if (isAr) "إيقاف المعاينة" else "Stop Preview"
                                    else -> if (isAr) "معاينة الصوت" else "Preview Voice"
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (!isDownloaded) {
                            OutlinedButton(
                                onClick = { onDownloadAdhanVoice(voice) },
                                enabled = isOnline,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("adhan_download_button_${voice.id}")
                            ) {
                                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isAr) "حفظ" else "Save")
                            }
                        } else if (!isSelected) {
                            OutlinedButton(
                                onClick = { onSelectAdhanVoice(voice.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(if (isAr) "تعيين" else "Set Active")
                            }
                        }
                    }

                    AnimatedVisibility(visible = isPreviewTarget && audioState.errorMessage != null) {
                        Text(
                            text = audioState.errorMessage.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }

        // Index 7: Volume, Vibration, Lockscreen & Per-Prayer Pro Max Toggles
        item {
            GlassCard(modifier = Modifier.testTag("adhan_volume_controls_card")) {
                Text(
                    text = if (isAr) "إعدادات الصوت وإشعارات الصلوات" else "Notification Audio & Prayer Toggles",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isAr) "تفعيل إشعارات الأذان" else "Prayer Adhan Notifications",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isAr) "تشغيل صوت المؤذن عند دخول وقت الصلاة" else "Trigger Muezzin audio at scheduled prayer times",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = preferences.prayerNotificationsEnabled,
                        onCheckedChange = onTogglePrayerNotifications,
                        modifier = Modifier.testTag("adhan_master_notifications_switch")
                    )
                }

                if (preferences.prayerNotificationsEnabled && !canScheduleExactAlarms) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onRequestExactAlarmPermission,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isAr) "منح صلاحية المنبه الدقيق للنظام" else "Grant Exact Alarm Permission")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (preferences.isAdhanMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAr) {
                                "مستوى صوت الأذان (${(preferences.adhanVolume * 100).roundToInt()}%)"
                            } else {
                                "Adhan Volume (${(preferences.adhanVolume * 100).roundToInt()}%)"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isAr) "كتم الإشعار" else "Mute", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = preferences.isAdhanMuted,
                            onCheckedChange = onSetAdhanMuted,
                            modifier = Modifier.testTag("adhan_sound_mute_switch")
                        )
                    }
                }

                Slider(
                    value = preferences.adhanVolume,
                    onValueChange = onSetAdhanVolume,
                    enabled = !preferences.isAdhanMuted,
                    modifier = Modifier.testTag("adhan_sound_volume_slider")
                )

                Spacer(modifier = Modifier.height(8.dp))
                LockScreenAndVibrationControls(
                    isAr = isAr,
                    proMaxSettings = proMaxSettings,
                    onToggleVibration = onToggleVibration,
                    onToggleLockScreenVisibility = onToggleLockScreenVisibility,
                    onToggleLockScreenMinimal = onToggleLockScreenPrivacyMinimal
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (isAr) "تخصيص كل صلاة (الأذان + التذكير المسبق + وضع الصلاة)" else "Per-Prayer Audio, Pre-Reminder & Prayer Mode",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrayerName.fiveDailyPrayers.forEach { prayer ->
                        val enabled = preferences.prayerAdhanEnabled[prayer] ?: true
                        val perPrayer = proMaxSettings.forPrayer(prayer)
                        PrayerProMaxPerPrayerCard(
                            isAr = isAr,
                            prayer = prayer,
                            adhanEnabled = enabled,
                            perPrayer = perPrayer,
                            onToggleAdhan = { onTogglePrayerAdhan(prayer, it) },
                            onSelectPreReminder = { mins -> onSelectPreReminder(prayer, mins) },
                            onTogglePrayerMode = { pm -> onTogglePerPrayerMode(prayer, pm) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenDownloadCenter,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isAr) "إدارة جميع التنزيلات أوفلاين" else "Open Offline Download Center")
                }
            }
        }

        // Index 8: Optional NOORIX PRAYER MODE Customization Card
        item {
            PrayerModeCustomizationCard(
                isAr = isAr,
                proMaxSettings = proMaxSettings,
                onToggleGlobalPrayerMode = onToggleGlobalPrayerMode,
                onSelectBackground = onSelectPrayerModeBackground,
                onSelectDuration = onSelectPrayerModeDuration,
                onPreviewPrayerMode = onTestFullScreenAdhan
            )
        }

        // Index 9: NOORIX PRAYER HEALTH Shortcut Card
        item {
            PrayerHealthSummaryShortcutCard(
                isAr = isAr,
                report = prayerHealthReport,
                onOpenPrayerHealth = onOpenPrayerHealth
            )
        }

        // Index 10: Footer
        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}
