package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.OfflineStorageSummary
import com.example.data.model.UserPreferences
import com.example.data.repository.QuranReadingTrackerState
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.ui.viewmodel.NextPrayerCountdown

@Composable
fun WorshipHubScreen(
    preferences: UserPreferences,
    storageSummary: OfflineStorageSummary,
    nextPrayer: NextPrayerCountdown?,
    dailyTasksPercent: Int,
    quranTracker: QuranReadingTrackerState = QuranReadingTrackerState(),
    khatmahPercent: Int = 0,
    onOpenPrayers: () -> Unit,
    onOpenAdhan: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenQuranAudio: () -> Unit,
    onOpenMorningEveningAdhkar: () -> Unit,
    onOpenAfterPrayerAdhkar: () -> Unit,
    onOpenTasbeeh: () -> Unit,
    onOpenDailyTasks: () -> Unit,
    onOpenNoorixCenter: () -> Unit = {},
    onOpenIslamicLife: () -> Unit = {},
    onOpenRamadanEvents: () -> Unit = {},
    onOpenZakatCharity: () -> Unit = {},
    onOpenSmartNotifications: () -> Unit = {},
    onOpenFajrAlarm: () -> Unit = {}
) {
    val isAr = preferences.language == AppLanguage.ARABIC

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("worship_hub_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "قسم العبادة" else "Worship Section",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) {
                                "كل أدوات الصلاة والقرآن والأذكار في مكان واحد منظم"
                            } else {
                                "Prayer, Qibla, Quran, Audio & Adhkar organized cleanly"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (nextPrayer != null) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (isAr) nextPrayer.nextPrayer.titleAr else nextPrayer.nextPrayer.titleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                                Text(
                                    text = nextPrayer.nextPrayerTimeFormatted,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Row 1: Prayer Times & Adhan
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WorshipFeatureCard(
                    icon = Icons.Filled.AccessTimeFilled,
                    title = if (isAr) "مواقيت الصلاة" else "Prayer Times",
                    subtitle = if (isAr) {
                        preferences.customLocationLabel.substringBefore(",")
                    } else {
                        preferences.customLocationLabel.substringBefore(",")
                    },
                    badge = nextPrayer?.remainingFormatted,
                    accent = Color(0xFF0284C7),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worship_card_prayers"),
                    onClick = onOpenPrayers
                )
                WorshipFeatureCard(
                    icon = Icons.Filled.NotificationsActive,
                    title = if (isAr) "الأذان" else "Adhan",
                    subtitle = if (isAr) "أصوات، تنبيهات، واختبار" else "Voices, Alerts & Test",
                    badge = if (preferences.isAdhanMuted) {
                        if (isAr) "صامت" else "Muted"
                    } else {
                        if (isAr) "نشط" else "Active"
                    },
                    accent = Color(0xFF0EA5E9),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worship_card_adhan"),
                    onClick = onOpenAdhan
                )
            }
        }

        // Row 2: Qibla Compass & Holy Quran
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WorshipFeatureCard(
                    icon = Icons.Filled.Explore,
                    title = if (isAr) "بوصلة القبلة" else "Qibla Compass",
                    subtitle = if (isAr) "اتجاه الكعبة أوفلاين" else "Offline Sensor Compass",
                    badge = if (isAr) "جاهز" else "Live",
                    accent = Color(0xFF0369A1),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worship_card_qibla"),
                    onClick = onOpenQibla
                )
                WorshipFeatureCard(
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    title = if (isAr) "القرآن الكريم" else "Holy Quran",
                    subtitle = if (isAr) {
                        "١١٤ سورة • ${storageSummary.quranTextSurahsDownloaded} أوفلاين"
                    } else {
                        "114 Surahs • ${storageSummary.quranTextSurahsDownloaded} offline"
                    },
                    badge = "${preferences.lastSurahNumber}/114",
                    accent = Color(0xFF059669),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worship_card_quran"),
                    onClick = onOpenQuran
                )
            }
        }

        // Row 3: Quran Audio & Morning/Evening Adhkar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WorshipFeatureCard(
                    icon = Icons.Filled.GraphicEq,
                    title = if (isAr) "تلاوات القرآن الصوتية" else "Quran Audio",
                    subtitle = if (isAr) {
                        "${storageSummary.quranAudioSurahsDownloaded} سورة محمّلة صوتياً"
                    } else {
                        "${storageSummary.quranAudioSurahsDownloaded} audio Surahs saved"
                    },
                    badge = if (isAr) "قرّاء" else "Reciters",
                    accent = Color(0xFF2563EB),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worship_card_quran_audio"),
                    onClick = onOpenQuranAudio
                )
                WorshipFeatureCard(
                    icon = Icons.Filled.WbTwilight,
                    title = if (isAr) "أذكار الصباح والمساء" else "Morning & Evening",
                    subtitle = if (isAr) "حصن المسلم اليومي" else "Authentic Daily Adhkar",
                    badge = if (isAr) "مأثور" else "Adhkar",
                    accent = Color(0xFFD97706),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worship_card_morning_evening"),
                    onClick = onOpenMorningEveningAdhkar
                )
            }
        }

        // Row 4: After-Prayer Adhkar & Digital Tasbeeh
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WorshipFeatureCard(
                    icon = Icons.Filled.Favorite,
                    title = if (isAr) "أذكار بعد الصلاة" else "After-Prayer Adhkar",
                    subtitle = if (isAr) "التسبيح والأدعية المسنونة" else "Post-Salah Remembrances",
                    badge = if (isAr) "سنة" else "Sunnah",
                    accent = Color(0xFF0D9488),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worship_card_after_prayer"),
                    onClick = onOpenAfterPrayerAdhkar
                )
                WorshipFeatureCard(
                    icon = Icons.Filled.TouchApp,
                    title = if (isAr) "المسبحة الإلكترونية" else "Digital Tasbeeh",
                    subtitle = if (isAr) {
                        "العدّاد: ${preferences.tasbeehCount} / ${if (preferences.tasbeehTarget == 0) "∞" else preferences.tasbeehTarget}"
                    } else {
                        "Count: ${preferences.tasbeehCount} / ${if (preferences.tasbeehTarget == 0) "∞" else preferences.tasbeehTarget}"
                    },
                    badge = "${preferences.tasbeehTotalAllTime}",
                    accent = Color(0xFF0284C7),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worship_card_tasbeeh"),
                    onClick = onOpenTasbeeh
                )
            }
        }

        // Full-Width Daily Tasks Card in Worship Hub
        item {
            GlassCard(
                onClick = onOpenDailyTasks,
                modifier = Modifier.testTag("worship_card_daily_tasks")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TaskAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isAr) "متابعة العبادات والمهام اليومية" else "Daily Worship Checklist & Tracker",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) {
                                    "إنجاز اليوم: $dailyTasksPercent% • التحدي الأسبوعي والإنجازات"
                                } else {
                                    "Today's completion: $dailyTasksPercent% • Weekly stats & streaks"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "$dailyTasksPercent%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Noorix Center & Khatmah Tracker Card (index 6)
        item {
            GlassCard(
                onClick = onOpenNoorixCenter,
                modifier = Modifier.testTag("worship_card_noorix_center")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "مركز Noorix ومتابعة الختمة" else "Noorix Center & Khatmah Tracker",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) {
                                "نسبة الختمة $khatmahPercent% • ${quranTracker.readSurahNumbers.size}/114 سورة • المفضلة والأذكار المتجددة"
                            } else {
                                "Khatmah $khatmahPercent% • ${quranTracker.readSurahNumbers.size}/114 Surahs • Favorites & Highlights"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "$khatmahPercent%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // NOORIX v4.0 Worship Modules (strictly after index 6)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WorshipFeatureCard(
                    icon = Icons.Filled.Dashboard,
                    title = if (isAr) "حياتي الإسلامية اليومية" else "Daily Islamic Life",
                    subtitle = if (isAr) "لوحة الصلوات والأذكار والقرآن والصيام" else "Unified Prayer, Quran & Fasting tracker",
                    badge = "v4.0",
                    accent = Color(0xFF0284C7),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worship_card_islamic_life"),
                    onClick = onOpenIslamicLife
                )
                WorshipFeatureCard(
                    icon = Icons.Filled.CalendarMonth,
                    title = if (isAr) "رمضان والمواسم الهجرية" else "Ramadan & Hijri Events",
                    subtitle = if (isAr) "العد التنازلي والإفطار والسحور" else "Countdowns, Iftar & Suhoor guidance",
                    badge = if (isAr) "هجري" else "Hijri",
                    accent = Color(0xFF0D9488),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worship_card_ramadan_events"),
                    onClick = onOpenRamadanEvents
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WorshipFeatureCard(
                    icon = Icons.Filled.VolunteerActivism,
                    title = if (isAr) "مركز الزكاة والصدقات" else "Zakat & Charity Center",
                    subtitle = if (isAr) "حاسبة النصاب 85جم وسجل الصدقات" else "Nisab calculator & Sadaqah tracker",
                    badge = "2.5%",
                    accent = Color(0xFFC59632),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worship_card_zakat_charity"),
                    onClick = onOpenZakatCharity
                )
                WorshipFeatureCard(
                    icon = Icons.Filled.Notifications,
                    title = if (isAr) "التنبيهات الذكية والهدوء" else "Smart Alerts & DND",
                    subtitle = if (isAr) "تخصيص التنبيهات وساعات عدم الإزعاج" else "Category alerts & quiet hours",
                    badge = "DND",
                    accent = Color(0xFF4F46E5),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("worship_card_smart_notifications"),
                    onClick = onOpenSmartNotifications
                )
            }
        }

        // NOORIX v6.2 Smart Fajr Alarm Pro (strictly after index 9)
        item {
            WorshipFeatureCard(
                icon = Icons.Filled.WbTwilight,
                title = if (isAr) "منبه الفجر الذكي" else "Smart Fajr Alarm Pro",
                subtitle = if (isAr) {
                    "استيقاظ تلقائي قبل الفجر أو عنده مع غفوة وشاشة قفل"
                } else {
                    "Solar-synced wake-up alarm, custom tones, snooze & diagnostics"
                },
                badge = "v6.2",
                accent = Color(0xFF0F766E),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("worship_card_fajr_alarm"),
                onClick = onOpenFajrAlarm
            )
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}

@Composable
private fun WorshipFeatureCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String?,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            if (!badge.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
