package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.IslamicReminder
import com.example.data.model.OfflineStorageSummary
import com.example.data.model.PrayerName
import com.example.data.model.UserPreferences
import com.example.data.repository.IslamicContentProvider
import com.example.ui.components.GlassCard
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.VexoraFooter
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.viewmodel.NextPrayerCountdown
import com.example.ui.viewmodel.PrayerUiState
import java.util.Calendar

@Composable
fun HomeScreen(
    preferences: UserPreferences,
    isOnline: Boolean,
    storageSummary: OfflineStorageSummary,
    prayerUiState: PrayerUiState,
    nextPrayer: NextPrayerCountdown?,
    dailyReminder: IslamicReminder,
    onNavigateToPrayers: () -> Unit,
    onNavigateToQuran: (Int?) -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToLearn: () -> Unit,
    onNavigateToAdhkar: () -> Unit,
    onNavigateToDownloads: () -> Unit,
    onNavigateToApkDownload: () -> Unit,
    onNavigateToAi: () -> Unit,
    onNavigateToDailyTasks: () -> Unit,
    onNavigateToMemorization: () -> Unit,
    onNavigateToGames: () -> Unit,
    onNavigateToSecurity: () -> Unit,
    onNavigateToWhatsNew: () -> Unit,
    dailyTasksTodayPercent: Int,
    onRetryPrayers: () -> Unit,
    onSpeakText: (String, String, String) -> Unit
) {
    val isAr = preferences.language == AppLanguage.ARABIC
    val greeting = getIslamicGreeting(isAr)
    val featuredDhikr = IslamicContentProvider.adhkarList.first()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!isOnline) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF59E0B).copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onNavigateToDownloads)
                        .testTag("home_offline_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = "Offline Mode",
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) {
                                "أنت تعمل الآن أوفلاين • المواقيت والقبلة والأذكار والمحفوظات متاحة بدون إنترنت"
                            } else {
                                "Offline Mode active • Local prayer timings, Qibla, Adhkar & downloads are ready"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 1. Greeting, Hijri & Gregorian Date, Location Banner
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val hijriText = when (prayerUiState) {
                            is PrayerUiState.Success -> if (isAr) {
                                prayerUiState.schedule.hijriDateAr
                            } else {
                                prayerUiState.schedule.hijriDateEn
                            }
                            else -> if (isAr) "جاري تحميل التاريخ الهجري..." else "Loading Hijri date..."
                        }
                        Text(
                            text = hijriText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (prayerUiState is PrayerUiState.Success) {
                            Text(
                                text = prayerUiState.schedule.gregorianDate,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onNavigateToPrayers)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = preferences.customLocationLabel.substringBefore(","),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 2. Hero Next Prayer Countdown Card
        item {
            val heroBrush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF0284C7),
                    Color(0xFF0EA5E9),
                    Color(0xFF38BDF8)
                )
            )
            Surface(
                shape = RoundedCornerShape(26.dp),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .clickable(onClick = onNavigateToPrayers)
                    .testTag("home_next_prayer_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(heroBrush)
                ) {
                    IslamicGeometricBackground(
                        modifier = Modifier.matchParentSize(),
                        lineColor = Color.White.copy(alpha = 0.14f)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = if (isAr) "الصلاة القادمة" else "NEXT PRAYER",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (nextPrayer != null) {
                                Text(
                                    text = nextPrayer.nextPrayerTimeFormatted,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        when (prayerUiState) {
                            is PrayerUiState.Loading -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        modifier = Modifier.size(22.dp),
                                        strokeWidth = 2.5.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = if (isAr) "جاري حساب المواقيت..." else "Calculating accurate timings...",
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }

                            is PrayerUiState.Error -> {
                                Text(
                                    text = prayerUiState.message,
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = onRetryPrayers,
                                    border = BorderStroke(1.dp, Color.White),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                ) {
                                    Text(if (isAr) "إعادة المحاولة" else "Retry")
                                }
                            }

                            is PrayerUiState.Success -> {
                                val next = nextPrayer
                                if (next != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        Text(
                                            text = if (isAr) next.nextPrayer.titleAr else next.nextPrayer.titleEn,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = next.remainingFormatted,
                                            fontFamily = OutfitFontFamily,
                                            fontSize = 32.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    LinearProgressIndicator(
                                        progress = { next.progressFraction },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = Color.White,
                                        trackColor = Color.White.copy(alpha = 0.25f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Five Daily Prayers Strip
        if (prayerUiState is PrayerUiState.Success) {
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "مواقيت اليوم" else "Today's Five Prayers",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "الكل" else "Details",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onNavigateToPrayers)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        prayerUiState.schedule.entries
                            .filter { it.prayer in PrayerName.fiveDailyPrayers }
                            .forEach { entry ->
                                val isNext = nextPrayer?.nextPrayer == entry.prayer
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isNext) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (isAr) entry.prayer.titleAr else entry.prayer.titleEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isNext) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = entry.time24,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isNext) Color.White else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                    }
                }
            }
        }

        // 4. Quick Access Shortcuts (Quran, Qibla, Wudu & Salah, Daily Adhkar)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardShortcutTile(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_quran"),
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        title = if (isAr) "القرآن الكريم" else "Holy Quran",
                        subtitle = if (isAr) {
                            "متابعة سورة ${preferences.lastSurahNumber}"
                        } else {
                            "Continue Surah ${preferences.lastSurahNumber}"
                        },
                        onClick = { onNavigateToQuran(preferences.lastSurahNumber) }
                    )
                    DashboardShortcutTile(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_qibla"),
                        icon = Icons.Default.Explore,
                        title = if (isAr) "اتجاه القبلة" else "Qibla Compass",
                        subtitle = if (isAr) "بوصلة مكة الدقيقة" else "Live Kaaba Bearing",
                        onClick = onNavigateToQibla
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardShortcutTile(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_learn"),
                        icon = Icons.Default.School,
                        title = if (isAr) "تعليم الوضوء والصلاة" else "Learn Wudu & Salah",
                        subtitle = if (isAr) "شرح مصور بالصوت" else "Step-by-step guide",
                        onClick = onNavigateToLearn
                    )
                    DashboardShortcutTile(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_adhkar"),
                        icon = Icons.Default.Favorite,
                        title = if (isAr) "الأذكار والتسبيح" else "Daily Adhkar",
                        subtitle = if (isAr) "المسبحة الإلكترونية" else "Morning, Evening & Tasbeeh",
                        onClick = onNavigateToAdhkar
                    )
                }
                GlassCard(
                    onClick = onNavigateToDownloads,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.testTag("shortcut_download_center")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DownloadForOffline,
                                    contentDescription = "Offline Download Center",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isAr) "مركز التحميل والأوفلاين" else "Offline Download Center",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isAr) {
                                        "${storageSummary.quranTextSurahsDownloaded}/114 سورة • ${storageSummary.adhanDownloadedCount}/4 أذان محفوظ"
                                    } else {
                                        "${storageSummary.quranTextSurahsDownloaded}/114 Surahs • ${storageSummary.adhanDownloadedCount}/4 Adhans offline"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Text(
                            text = if (isAr) "إدارة" else "Manage",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                GlassCard(
                    onClick = onNavigateToApkDownload,
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    modifier = Modifier.testTag("shortcut_official_apk_download")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Android,
                                    contentDescription = "Noorix Official APK Download",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isAr) "صفحة تحميل Noorix APK الرسمية" else "Noorix Official APK Download",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isAr) "إصدارات Vexora Studio ودليل التثبيت" else "GitHub Releases & Android install guide",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = if (isAr) "فتح" else "Open",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                // NOORIX v2.0 Major Update Hub
                GlassCard(
                    onClick = onNavigateToWhatsNew,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    modifier = Modifier.testTag("home_v2_whats_new_banner")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) "NOORIX v2.0 • التحديث الرئيسي الجديد" else "NOORIX v2.0 • Major Update",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isAr) {
                                    "المساعد الذكي • المهام اليومية • الحفظ • ألعاب القرآن • الأمان"
                                } else {
                                    "Noorix AI • Daily Tasks • Memorization • 2D Games • Security"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = if (isAr) "الجديد" else "What's New",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardShortcutTile(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_noorix_ai"),
                        icon = Icons.Rounded.AutoAwesome,
                        title = "Noorix AI",
                        subtitle = if (isAr) "مساعد إسلامي ذكي" else "Islamic AI Assistant",
                        onClick = onNavigateToAi
                    )
                    DashboardShortcutTile(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_daily_tasks"),
                        icon = Icons.Default.TaskAlt,
                        title = if (isAr) "المهام اليومية" else "Daily Tasks",
                        subtitle = if (isAr) "إنجاز اليوم $dailyTasksTodayPercent%" else "Today $dailyTasksTodayPercent%",
                        onClick = onNavigateToDailyTasks
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardShortcutTile(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_memorization"),
                        icon = Icons.Default.Psychology,
                        title = if (isAr) "حفظ القرآن" else "Memorization",
                        subtitle = if (isAr) "إخفاء كلمات وتسميع" else "Hide Words & Recite",
                        onClick = onNavigateToMemorization
                    )
                    DashboardShortcutTile(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shortcut_quran_games"),
                        icon = Icons.Default.Extension,
                        title = if (isAr) "ألعاب القرآن" else "Quran Games",
                        subtitle = if (isAr) "٥ ألعاب تعليمية 2D" else "5 Offline 2D Games",
                        onClick = onNavigateToGames
                    )
                }
                GlassCard(
                    onClick = onNavigateToSecurity,
                    modifier = Modifier.testTag("shortcut_security_privacy")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = "Security and Privacy",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isAr) "الأمان والخصوصية" else "Security & Privacy",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isAr) "إدارة التسجيلات المحلية، المحادثات، وحماية الحساب" else "Local audio privacy, AI history & security info",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = if (isAr) "فتح" else "Open",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // 5. Daily Adhkar Highlight Card
        item {
            GlassCard(onClick = onNavigateToAdhkar) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isAr) "ذكر اليوم" else "Daily Adhkar Spotlight",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) featuredDhikr.titleAr else featuredDhikr.titleEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            onSpeakText(
                                if (isAr) featuredDhikr.titleAr else featuredDhikr.titleEn,
                                featuredDhikr.arabicText,
                                "Arabic"
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Listen",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "استمع" else "Listen", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = featuredDhikr.arabicText,
                    fontFamily = AmiriFontFamily,
                    fontSize = 20.sp,
                    lineHeight = 34.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 6. Daily Islamic Reminder
        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) dailyReminder.titleAr else dailyReminder.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = dailyReminder.arabicText,
                    fontFamily = AmiriFontFamily,
                    fontSize = 21.sp,
                    lineHeight = 34.sp,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!isAr) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "\"${dailyReminder.translationEn}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isAr) dailyReminder.sourceAr else dailyReminder.sourceEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}

@Composable
private fun DashboardShortcutTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun getIslamicGreeting(isArabic: Boolean): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return if (isArabic) {
        when (hour) {
            in 4..11 -> "السلام عليكم • صباح النور"
            in 12..17 -> "السلام عليكم • طاب يومك"
            else -> "السلام عليكم • مساء الخير"
        }
    } else {
        when (hour) {
            in 4..11 -> "As-Salamu Alaykum • Good Morning"
            in 12..17 -> "As-Salamu Alaykum • Good Afternoon"
            else -> "As-Salamu Alaykum • Good Evening"
        }
    }
}
