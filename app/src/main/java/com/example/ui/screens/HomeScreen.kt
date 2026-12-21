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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.example.data.cloud.CloudAiConfig
import com.example.data.model.AppLanguage
import com.example.data.model.DEFAULT_HOME_SECTION_ORDER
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
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.IslamicGold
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
    cloudAiConfig: CloudAiConfig = CloudAiConfig(),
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
    onSetEasyMode: (Boolean) -> Unit = {},
    onSetChildMode: (Boolean) -> Unit = {},
    onUpdateHomeSectionOrder: (List<String>) -> Unit = {},
    onToggleHomeSectionVisibility: (String) -> Unit = {},
    onResetHomeCustomization: () -> Unit = {},
    onRetryPrayers: () -> Unit,
    onSpeakText: (String, String, String) -> Unit
) {
    val isAr = preferences.language == AppLanguage.ARABIC
    val greeting = getIslamicGreeting(isAr)
    val featuredDhikr = IslamicContentProvider.adhkarList.first()
    var showHomeCustomizer by remember { mutableStateOf(false) }

    if (showHomeCustomizer) {
        HomeSectionCustomizerDialog(
            isAr = isAr,
            sectionOrder = preferences.homeSectionOrder.ifEmpty { DEFAULT_HOME_SECTION_ORDER },
            hiddenSections = preferences.hiddenHomeSections,
            onUpdateOrder = onUpdateHomeSectionOrder,
            onToggleVisibility = onToggleHomeSectionVisibility,
            onReset = onResetHomeCustomization,
            onDismiss = { showHomeCustomizer = false }
        )
    }

    if (preferences.easyModeEnabled) {
        EasyModeHomeView(
            preferences = preferences,
            isAr = isAr,
            greeting = greeting,
            prayerUiState = prayerUiState,
            nextPrayer = nextPrayer,
            lastSurahDisplayName = lastSurahDisplayName,
            khatmahPercent = khatmahPercent,
            dailyTasksCompleted = dailyTasksCompleted,
            dailyTasksTotal = dailyTasksTotal,
            onNavigateToPrayers = onNavigateToPrayers,
            onNavigateToQuran = { onNavigateToQuran(preferences.lastSurahNumber) },
            onNavigateToAdhkar = onNavigateToAdhkar,
            onNavigateToFajrAlarm = onNavigateToFajrAlarm,
            onNavigateToDailyTasks = onNavigateToDailyTasks,
            onExitEasyMode = { onSetEasyMode(false) }
        )
        return
    }

    val orderedSections = remember(preferences.homeSectionOrder, preferences.hiddenHomeSections) {
        val base = preferences.homeSectionOrder.ifEmpty { DEFAULT_HOME_SECTION_ORDER }
        val normalized = (base + DEFAULT_HOME_SECTION_ORDER).distinct()
        normalized.filterNot { it in preferences.hiddenHomeSections }
    }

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

        orderedSections.forEach { sectionId ->
            when (sectionId) {
                "greeting" -> {
                    // 1. Noorix Logo + Islamic Greeting + Hijri & Gregorian Date + Location
                    item(key = "home_sec_greeting") {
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
                }

                "location" -> {
                    // 2. Hero Next Prayer Countdown Card (Green Edition)
                    item(key = "home_sec_location") {
            val heroBrush = Brush.linearGradient(
                colors = listOf(
                    ForestGreen,
                    EmeraldGreen,
                    Color(0xFF40916C)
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
                    if (preferences.visualEffectsEnabled) {
                        Image(
                            painter = painterResource(id = R.drawable.img_green_home_hero),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(0.18f)
                        )
                    }
                    IslamicGeometricBackground(
                        modifier = Modifier.matchParentSize(),
                        lineColor = Color.White.copy(alpha = 0.14f),
                        enabled = preferences.visualEffectsEnabled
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
                }

                "prayers" -> {
                    // 3. Five Daily Prayer Times Strip
                    if (prayerUiState is PrayerUiState.Success) {
                        item(key = "home_sec_prayers") {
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
                }

                "tasks" -> {
                    // 4. Daily Islamic Tasks Summary Card
                    item(key = "home_sec_tasks") {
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
                }

                "quran" -> {
                    // 5. Quran Reading Progress & Khatmah Card
                    item(key = "home_sec_quran") {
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
                }

                "adhkar" -> {
                    // 6. Quick Access to Adhkar & Tasbeeh
                    item(key = "home_sec_adhkar") {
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
                }

                "reminder" -> {
                    // 7. Daily Islamic Reminder
                    item(key = "home_sec_reminder") {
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
                }

                "noorix_center" -> {
                    // 8. Noorix Center Spotlight Card (v3.1) - strictly at index 7 after home_daily_reminder_card
                    item(key = "home_sec_noorix_center") {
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
                }

                "ecosystem" -> {
                    // 9. NOORIX v4.0 Ecosystem Shortcuts (strictly after index 7)
                    item(key = "home_sec_ecosystem") {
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

        // 12. NOORIX V7.0 Ramadan Mubarak Coming Soon Banner (Admin-controllable)
        if (cloudAiConfig.ramadanSectionEnabled) {
            item(key = "home_v7_ramadan") {
                GlassCard(
                    onClick = onNavigateToRamadanEvents,
                    containerColor = Color(0xFF1B4332).copy(alpha = 0.94f),
                    borderColor = IslamicGold,
                    modifier = Modifier.testTag("home_v7_ramadan_banner_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        if (preferences.visualEffectsEnabled) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ramadan_mubarak_banner),
                                contentDescription = if (isAr) "رمضان مبارك" else "Ramadan Mubarak",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .matchParentSize()
                                    .alpha(0.28f)
                            )
                        }
                        Column(modifier = Modifier.padding(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isAr) "تجربة رمضان المبارك" else "Ramadan Mubarak Experience",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = IslamicGold
                                ) {
                                    Text(
                                        text = if (isAr) "قريباً" else "COMING SOON",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0B1A13),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            val adminBanner = if (isAr) {
                                cloudAiConfig.ramadanBannerMessageAr
                            } else {
                                cloudAiConfig.ramadanBannerMessageEn
                            }
                            Text(
                                text = adminBanner.ifBlank {
                                    if (isAr) {
                                        "الإمساكية الذكية، متابعة الصيام، الختمة الرمضانية، وليلة القدر قريباً في نوريكس."
                                    } else {
                                        "Smart Imsakiyah, Fasting tracker, Khatmah planner & Laylat al-Qadr modules coming soon."
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD8F3DC)
                            )
                        }
                    }
                }
            }
        }

        // 13. NOORIX V7.0 Child Mode Safe Learning Card
        if (preferences.childModeEnabled) {
            item(key = "home_v7_child_card") {
                GlassCard(
                    onClick = onNavigateToGames,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.testTag("home_v7_child_learning_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_kids_learning_card),
                            contentDescription = if (isAr) "تعليم الأطفال" else "Kids Islamic Learning",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ChildCare,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isAr) "ركن الأطفال التعليمي الآمن" else "Safe Kids Islamic Learning",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isAr) {
                                    "تحديات الأنبياء والقرآن للأطفال مع إخفاء التفاعل الاجتماعي غير المناسب"
                                } else {
                                    "Prophet stories & Quran games for kids with social posting locked"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(onClick = onNavigateToAcademy) {
                            Text(if (isAr) "تعلم" else "Learn")
                        }
                    }
                }
            }
        }

        // 14. V7 Home Customization & Quick UX Modes Bar
        item(key = "home_v7_customize") {
            GlassCard(modifier = Modifier.testTag("home_v7_customize_row")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) "تخصيص الرئيسية وأوضاع الاستخدام" else "Customize Home & UX Modes",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(
                        onClick = { showHomeCustomizer = true },
                        modifier = Modifier.testTag("home_open_customizer_btn")
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "ترتيب الأقسام" else "Reorder")
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = preferences.easyModeEnabled,
                            onClick = { onSetEasyMode(!preferences.easyModeEnabled) },
                            label = { Text(if (isAr) "الوضع المبسّط" else "Easy Mode") },
                            modifier = Modifier.testTag("home_easy_mode_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = preferences.childModeEnabled,
                            onClick = { onSetChildMode(!preferences.childModeEnabled) },
                            label = { Text(if (isAr) "وضع الأطفال" else "Child Mode") },
                            modifier = Modifier.testTag("home_child_mode_chip")
                        )
                    }
                }
            }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}

@Composable
private fun EasyModeHomeView(
    preferences: UserPreferences,
    isAr: Boolean,
    greeting: String,
    prayerUiState: PrayerUiState,
    nextPrayer: NextPrayerCountdown?,
    lastSurahDisplayName: String?,
    khatmahPercent: Int,
    dailyTasksCompleted: Int,
    dailyTasksTotal: Int,
    onNavigateToPrayers: () -> Unit,
    onNavigateToQuran: () -> Unit,
    onNavigateToAdhkar: () -> Unit,
    onNavigateToFajrAlarm: () -> Unit,
    onNavigateToDailyTasks: () -> Unit,
    onExitEasyMode: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_easy_mode_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            GlassCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isAr) {
                        "الوضع المبسّط نشط • أزرار كبيرة وواضحة للوصول السريع"
                    } else {
                        "Easy Mode active • Large, clear essentials for effortless access"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        item {
            Button(
                onClick = onNavigateToPrayers,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                val prayerLabel = if (prayerUiState is PrayerUiState.Success && nextPrayer != null) {
                    val name = if (isAr) nextPrayer.nextPrayer.titleAr else nextPrayer.nextPrayer.titleEn
                    if (isAr) "الصلاة القادمة: $name (${nextPrayer.nextPrayerTimeFormatted})"
                    else "Next Prayer: $name (${nextPrayer.nextPrayerTimeFormatted})"
                } else {
                    if (isAr) "مواقيت الصلاة والأذان" else "Prayer Times & Adhan"
                }
                Text(prayerLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Button(
                onClick = onNavigateToQuran,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                val surahLabel = lastSurahDisplayName ?: if (isAr) "سورة ${preferences.lastSurahNumber}" else "Surah ${preferences.lastSurahNumber}"
                Text(
                    text = if (isAr) "فتح القرآن الكريم ($surahLabel • $khatmahPercent%)" else "Open Holy Quran ($surahLabel • $khatmahPercent%)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        item {
            OutlinedButton(
                onClick = onNavigateToAdhkar,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = if (isAr) "أذكار الصباح والمساء والمسبحة" else "Daily Adhkar & Tasbeeh",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onNavigateToFajrAlarm,
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(if (isAr) "منبه الفجر" else "Fajr Alarm", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onNavigateToDailyTasks,
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Text(
                        text = if (isAr) "المهام ($dailyTasksCompleted/$dailyTasksTotal)" else "Tasks ($dailyTasksCompleted/$dailyTasksTotal)",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        item {
            OutlinedButton(
                onClick = onExitEasyMode,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("home_exit_easy_mode_button"),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(if (isAr) "العودة للواجهة الكاملة" else "Switch Back to Full View")
            }
        }
    }
}

@Composable
private fun HomeSectionCustomizerDialog(
    isAr: Boolean,
    sectionOrder: List<String>,
    hiddenSections: Set<String>,
    onUpdateOrder: (List<String>) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isAr) "ترتيب وإظهار أقسام الرئيسية" else "Customize Home Sections",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                sectionOrder.forEachIndexed { idx, id ->
                    val hidden = id in hiddenSections
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = homeSectionDisplayTitle(id, isAr),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    if (idx > 0) {
                                        val mutable = sectionOrder.toMutableList()
                                        val moved = mutable.removeAt(idx)
                                        mutable.add(idx - 1, moved)
                                        onUpdateOrder(mutable)
                                    }
                                },
                                enabled = idx > 0
                            ) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = "Up", modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = {
                                    if (idx < sectionOrder.lastIndex) {
                                        val mutable = sectionOrder.toMutableList()
                                        val moved = mutable.removeAt(idx)
                                        mutable.add(idx + 1, moved)
                                        onUpdateOrder(mutable)
                                    }
                                },
                                enabled = idx < sectionOrder.lastIndex
                            ) {
                                Icon(Icons.Default.ArrowDownward, contentDescription = "Down", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onToggleVisibility(id) }) {
                                Icon(
                                    imageVector = if (hidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (hidden) "Show" else "Hide",
                                    tint = if (hidden) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isAr) "تم" else "Done")
            }
        },
        dismissButton = {
            TextButton(onClick = onReset) {
                Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isAr) "استعادة الافتراضي" else "Reset")
            }
        }
    )
}

private fun homeSectionDisplayTitle(id: String, isAr: Boolean): String = when (id) {
    "greeting" -> if (isAr) "الترحيب والتاريخ الهجري" else "Greeting & Hijri Date"
    "location" -> if (isAr) "الصلاة القادمة والعد التنازلي" else "Next Prayer Countdown"
    "prayers" -> if (isAr) "شريط الصلوات الخمس" else "Five Daily Prayers"
    "tasks" -> if (isAr) "المهام اليومية" else "Daily Tasks"
    "quran" -> if (isAr) "تقدم القرآن والختمة" else "Quran & Khatmah"
    "adhkar" -> if (isAr) "الوصول السريع للأذكار" else "Quick Adhkar"
    "reminder" -> if (isAr) "التذكرة اليومية" else "Daily Reminder"
    "noorix_center" -> if (isAr) "مركز Noorix والأوسمة" else "Noorix Center"
    "ecosystem" -> if (isAr) "منظومة الخدمات المتكاملة" else "Islamic Ecosystem"
    else -> id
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
