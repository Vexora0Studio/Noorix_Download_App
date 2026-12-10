package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.IslamicReminder
import com.example.data.model.OfflineStorageSummary
import com.example.data.model.PrayerName
import com.example.data.model.UserPreferences
import com.example.data.repository.IslamicContentProvider
import com.example.data.repository.QuranReadingTrackerState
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
    dailyTasksCompleted: Int,
    dailyTasksTotal: Int,
    dailyTasksTodayPercent: Int,
    dailyStreakDays: Int,
    lastSurahDisplayName: String? = null,
    quranTracker: QuranReadingTrackerState = QuranReadingTrackerState(),
    khatmahPercent: Int = 0,
    xpLevel: Int = 1,
    unreadNotificationsCount: Int = 0,
    onNavigateToPrayers: () -> Unit,
    onNavigateToQuran: (Int?) -> Unit,
    onNavigateToAdhkar: () -> Unit,
    onNavigateToAfterPrayerAdhkar: () -> Unit,
    onNavigateToTasbeeh: () -> Unit,
    onNavigateToDownloads: () -> Unit,
    onNavigateToDailyTasks: () -> Unit,
    onNavigateToNoorixCenter: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToGames: () -> Unit = {},
    onNavigateToIslamicLife: () -> Unit = {},
    onNavigateToHadith: () -> Unit = {},
    onNavigateToRamadanEvents: () -> Unit = {},
    onNavigateToZakatCharity: () -> Unit = {},
    onNavigateToLibrary: () -> Unit = {},
    onNavigateToAcademy: () -> Unit = {},
    onNavigateToCommunity: () -> Unit = {},
    onNavigateToQuranCoach: () -> Unit = {},
    onNavigateToQuranExams: () -> Unit = {},
    onNavigateToVoiceSearch: () -> Unit = {},
    onNavigateToQuranGoals: () -> Unit = {},
    onNavigateToFajrAlarm: () -> Unit = {},
    onRetryPrayers: () -> Unit,
    onSpeakText: (String, String, String) -> Unit
) {
    val isAr = preferences.language == AppLanguage.ARABIC
    val greeting = getIslamicGreeting(isAr)
    val featuredDhikr = IslamicContentProvider.adhkarList.first()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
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
                                "وضع أوفلاين نشط • المواقيت والقبلة والأذكار والمحفوظات جاهزة"
                            } else {
                                "Offline Mode active • Timings, Qibla, Adhkar & downloads are ready"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 1. Noorix Logo + Islamic Greeting + Hijri & Gregorian Date + Location
        item {
            GlassCard(modifier = Modifier.testTag("home_greeting_card")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.noorix_logo),
                            contentDescription = "Noorix Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                    RoundedCornerShape(15.dp)
                                )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = greeting,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(3.dp))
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
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onNavigateToPrayers)
                            .testTag("home_location_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = if (isAr) "الموقع الحالي" else "Current Location",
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
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onNavigateToNoorixCenter)
                            .testTag("home_noorix_center_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isAr) "مركز Noorix • Lv.$xpLevel" else "Noorix Center • Lv.$xpLevel",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onNavigateToNotifications)
                            .testTag("home_notifications_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (unreadNotificationsCount > 0) "$unreadNotificationsCount" else if (isAr) "الإشعارات" else "Alerts",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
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
                                        text = if (isAr) "جاري حساب المواقيت..." else "Calculating timings...",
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

        // 3. Five Daily Prayer Times Strip
        if (prayerUiState is PrayerUiState.Success) {
            item {
                GlassCard(modifier = Modifier.testTag("home_prayers_strip")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "الصلوات الخمس اليوم" else "Five Daily Prayers",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "التفاصيل والأذان" else "Details & Adhan",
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
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = entry.timeFormatted,
                                            style = MaterialTheme.typography.labelMedium,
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

        // 4. Daily Islamic Tasks Summary Card
        item {
            GlassCard(
                onClick = onNavigateToDailyTasks,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
                modifier = Modifier.testTag("home_daily_tasks_card")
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
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.TaskAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isAr) "المهام الإسلامية اليومية" else "Daily Islamic Tasks",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) {
                                    "$dailyTasksCompleted من $dailyTasksTotal مهام اليوم • نسبة الإنجاز $dailyTasksTodayPercent%"
                                } else {
                                    "$dailyTasksCompleted/$dailyTasksTotal completed today • $dailyTasksTodayPercent%"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFF59E0B).copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (isAr) "$dailyStreakDays ي" else "${dailyStreakDays}d",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { dailyTasksTodayPercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        }

        // 5. Quran Reading Progress & Khatmah Card
        item {
            val trackerProgress = if (khatmahPercent > 0) khatmahPercent / 100f else (preferences.lastSurahNumber.coerceIn(1, 114) / 114f)
            GlassCard(
                onClick = { onNavigateToQuran(preferences.lastSurahNumber) },
                modifier = Modifier.testTag("home_quran_progress_card")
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
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isAr) "تقدّم قراءة القرآن والختمة" else "Quran & Khatmah Progress",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            val surahLabel = lastSurahDisplayName
                                ?: if (isAr) "سورة ${preferences.lastSurahNumber}" else "Surah ${preferences.lastSurahNumber}"
                            Text(
                                text = if (isAr) {
                                    "$surahLabel • آية ${preferences.lastAyahNumber} • الختمة $khatmahPercent% (${quranTracker.readSurahNumbers.size}/114)"
                                } else {
                                    "$surahLabel • Ayah ${preferences.lastAyahNumber} • Khatmah $khatmahPercent% (${quranTracker.readSurahNumbers.size}/114)"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Button(
                        onClick = { onNavigateToQuran(preferences.lastSurahNumber) },
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("home_continue_quran_button")
                    ) {
                        Text(if (isAr) "متابعة" else "Resume", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { trackerProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        }

        // 6. Quick Access to Adhkar & Tasbeeh
        item {
            GlassCard(modifier = Modifier.testTag("home_quick_adhkar_card")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isAr) "وصول سريع للأذكار" else "Quick Access to Adhkar",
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

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = featuredDhikr.arabicText,
                    fontFamily = AmiriFontFamily,
                    fontSize = 19.sp,
                    lineHeight = 32.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onNavigateToAdhkar,
                            label = { Text(if (isAr) "الصباح والمساء" else "Morning & Evening") },
                            leadingIcon = {
                                Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onNavigateToAfterPrayerAdhkar,
                            label = { Text(if (isAr) "أذكار بعد الصلاة" else "After Prayer") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onNavigateToTasbeeh,
                            label = { Text(if (isAr) "المسبحة (${preferences.tasbeehCount})" else "Tasbeeh (${preferences.tasbeehCount})") },
                            leadingIcon = {
                                Icon(Icons.Default.TouchApp, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                }
            }
        }

        // 7. Daily Islamic Reminder
        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.testTag("home_daily_reminder_card")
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

        // 8. Noorix Center Spotlight Card (v3.1) - strictly at index 7 after home_daily_reminder_card
        item {
            GlassCard(
                onClick = onNavigateToNoorixCenter,
                modifier = Modifier.testTag("home_noorix_center_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "مركز Noorix • الإنجازات والتحدي اليومي" else "Noorix Center • Badges & Daily Challenge",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) {
                                "الختمات: ${quranTracker.khatmahCount} • صفحات اليوم: ${quranTracker.pagesReadToday}/${quranTracker.dailyPagesTarget} • المستوى $xpLevel"
                            } else {
                                "Khatmahs: ${quranTracker.khatmahCount} • Pages today: ${quranTracker.pagesReadToday}/${quranTracker.dailyPagesTarget} • XP Lv.$xpLevel"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    OutlinedButton(onClick = onNavigateToGames) {
                        Text(if (isAr) "تحدي" else "Challenge", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // 9. NOORIX v4.0 Ecosystem Shortcuts (strictly after index 7)
        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.testTag("home_v4_ecosystem_card")
            ) {
                Text(
                    text = if (isAr) "منظومة NOORIX v4.0 المتكاملة" else "NOORIX v4.0 Digital Ecosystem",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onNavigateToIslamicLife,
                            label = { Text(if (isAr) "حياتي الإسلامية" else "Islamic Life") },
                            modifier = Modifier.testTag("home_v4_islamic_life_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onNavigateToHadith,
                            label = { Text(if (isAr) "الأحاديث الستة" else "Hadith Center") },
                            modifier = Modifier.testTag("home_v4_hadith_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onNavigateToRamadanEvents,
                            label = { Text(if (isAr) "رمضان والمواسم" else "Ramadan & Events") },
                            modifier = Modifier.testTag("home_v4_ramadan_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onNavigateToZakatCharity,
                            label = { Text(if (isAr) "الزكاة والصدقة" else "Zakat & Charity") },
                            modifier = Modifier.testTag("home_v4_zakat_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onNavigateToLibrary,
                            label = { Text(if (isAr) "المكتبة الإسلامية" else "Library") },
                            modifier = Modifier.testTag("home_v4_library_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onNavigateToAcademy,
                            label = { Text(if (isAr) "أكاديمية نوريكس" else "Academy") },
                            modifier = Modifier.testTag("home_v4_academy_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onNavigateToCommunity,
                            label = { Text(if (isAr) "المجتمع" else "Community") },
                            modifier = Modifier.testTag("home_v4_community_chip")
                        )
                    }
                }
            }
        }

        // 10. NOORIX V5.0 AI Quran Coach Spotlight (strictly after index 8)
        item {
            GlassCard(
                onClick = onNavigateToQuranCoach,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f),
                modifier = Modifier.testTag("home_v5_quran_coach_card")
            ) {
                Text(
                    text = if (isAr) "مدرب القرآن والحفظ الذكي v5.0" else "NOORIX V5.0 AI Quran Coach",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isAr) {
                        "تتبع فوري للتلاوة، إخفاء الكلمات الذكي، ٧ اختبارات، بحث صوتي وأهداف الحفظ"
                    } else {
                        "Live recitation tracking, Smart Hifz, 7 Exams, Voice Search & Goals"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onNavigateToQuranCoach,
                            label = { Text(if (isAr) "التلاوة الذكية" else "Live Coach") },
                            modifier = Modifier.testTag("home_v5_coach_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onNavigateToQuranExams,
                            label = { Text(if (isAr) "الاختبارات" else "Exams") },
                            modifier = Modifier.testTag("home_v5_exams_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onNavigateToVoiceSearch,
                            label = { Text(if (isAr) "بحث بالصوت" else "Voice Search") },
                            modifier = Modifier.testTag("home_v5_search_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onNavigateToQuranGoals,
                            label = { Text(if (isAr) "الأهداف والإحصاء" else "Goals") },
                            modifier = Modifier.testTag("home_v5_goals_chip")
                        )
                    }
                }
            }
        }

        // 11. NOORIX V6.2 Smart Fajr Alarm Card (strictly after index 9)
        item {
            GlassCard(
                onClick = onNavigateToFajrAlarm,
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
                modifier = Modifier.testTag("home_v62_fajr_alarm_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "منبه الفجر الذكي v6.2" else "Smart Fajr Alarm Pro v6.2",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isAr) {
                                "منبه استيقاظ اختياري مرتبط آلياً بأذان الفجر مع غفوة وأصوات مستقلة"
                            } else {
                                "Optional dawn alarm synced with real Fajr solar time, snooze & custom audio"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onNavigateToFajrAlarm,
                        modifier = Modifier.testTag("home_v62_fajr_alarm_btn")
                    ) {
                        Text(if (isAr) "ضبط" else "Open", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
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
