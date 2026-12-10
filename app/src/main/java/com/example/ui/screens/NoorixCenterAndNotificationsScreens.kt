package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.data.repository.InAppNotificationItem
import com.example.data.repository.InAppNotificationType
import com.example.data.repository.IslamicContentProvider
import com.example.data.repository.MemorizationProgressState
import com.example.data.repository.NoorixAchievementsCalculator
import com.example.data.repository.NotificationFilterCategory
import com.example.data.repository.QuranGamesProgressState
import com.example.data.repository.QuranReadingTrackerState
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoorixCenterScreen(
    preferences: UserPreferences,
    quranTracker: QuranReadingTrackerState,
    surahAyahCounts: Map<Int, Int>,
    gamesProgress: QuranGamesProgressState,
    memoProgress: MemorizationProgressState,
    dailyStreakDays: Int,
    dailyTasksCompleted: Int,
    dailyTasksTotal: Int,
    unreadNotificationsCount: Int,
    securityAlertsCount: Int,
    onIncrementPagesRead: () -> Unit,
    onOpenQuran: (Int?) -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenDailyTasks: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenAppUpdates: () -> Unit,
    onSpeakText: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    val khatmahPct = quranTracker.completionPercent(surahAyahCounts)
    val badges = NoorixAchievementsCalculator.buildBadges(
        gamesProgress = gamesProgress,
        quranTracker = quranTracker,
        dailyStreakDays = dailyStreakDays,
        surahAyahCounts = surahAyahCounts,
        memoCompletedCount = memoProgress.completedExercisesCount
    )
    val unlockedCount = badges.count { it.unlocked }
    val renewedAdhkar = IslamicContentProvider.getDailyRenewedAdhkar(
        Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    )
    val favoriteAdhkar = IslamicContentProvider.adhkarList.filter { it.id in preferences.favoriteAdhkarIds }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("noorix_center_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.50f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("noorix_center_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isAr) "رجوع" else "Back",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column {
                            Text(
                                text = if (isAr) "مركز Noorix المتكامل" else "Noorix Unified Center",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) {
                                    "متابعة الختمة • التحديات • المفضلة • الإنجازات"
                                } else {
                                    "Khatmah Tracker • Challenges • Favorites • Badges"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onOpenNotifications)
                            .testTag("center_notifications_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = if (isAr) "الإشعارات" else "Notifications",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$unreadNotificationsCount",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Quran Reading & Khatmah Stats Card
        item {
            GlassCard(
                modifier = Modifier.testTag("center_khatmah_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoStories,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "متابعة قراءة القرآن والختمة" else "Quran Reading & Khatmah Tracker",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "$khatmahPct%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { khatmahPct / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CenterStatPill(
                        label = if (isAr) "السور المقروءة: ${quranTracker.readSurahNumbers.size}/114"
                        else "Surahs Read: ${quranTracker.readSurahNumbers.size}/114"
                    )
                    CenterStatPill(
                        label = if (isAr) "الختمات: ${quranTracker.khatmahCount}"
                        else "Khatmahs: ${quranTracker.khatmahCount}"
                    )
                    CenterStatPill(
                        label = if (isAr) "صفحات اليوم: ${quranTracker.pagesReadToday}/${quranTracker.dailyPagesTarget}"
                        else "Today: ${quranTracker.pagesReadToday}/${quranTracker.dailyPagesTarget} pages"
                    )
                    CenterStatPill(
                        label = if (isAr) "سلسلة القراءة: ${quranTracker.readingStreakDays} يوم"
                        else "Streak: ${quranTracker.readingStreakDays}d"
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onIncrementPagesRead,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("center_add_page_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "تسجيل صفحة (+1)" else "Log Page (+1)")
                    }
                    Button(
                        onClick = { onOpenQuran(preferences.lastSurahNumber) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "فتح المصحف" else "Open Quran")
                    }
                }
            }
        }

        // XP Level, Streak & Badges Card
        item {
            GlassCard(modifier = Modifier.testTag("center_achievements_card")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFD97706))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isAr) "المستوى والأوسمة ($unlockedCount/${badges.size})"
                                else "XP Level & Badges ($unlockedCount/${badges.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) {
                                    "المستوى ${gamesProgress.xpLevel} • ${gamesProgress.totalPoints} نقطة • مهام اليوم $dailyTasksCompleted/$dailyTasksTotal"
                                } else {
                                    "Level ${gamesProgress.xpLevel} • ${gamesProgress.totalPoints} XP • Today $dailyTasksCompleted/$dailyTasksTotal tasks"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    badges.forEach { badge ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (badge.unlocked) {
                                Color(0xFF10B981).copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (badge.unlocked) Color(0xFF059669).copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (badge.unlocked) Icons.Default.CheckCircle else Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = if (badge.unlocked) Color(0xFF059669) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isAr) badge.titleAr else badge.titleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (badge.unlocked) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Challenge + Daily Tasks Quick Card
        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.50f),
                modifier = Modifier.testTag("center_daily_challenges_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Color(0xFFEA580C))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isAr) "التحدي الإسلامي اليومي والالتزام" else "Daily Islamic Challenges & Streak",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) {
                                    "سلسلة المهام اليومية: $dailyStreakDays يوم • ٥ مستويات تعليمية"
                                } else {
                                    "Daily tasks streak: $dailyStreakDays days • 5 game tiers"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onOpenGames,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Extension, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "التحديات" else "Challenges")
                    }
                    OutlinedButton(
                        onClick = onOpenDailyTasks,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.TaskAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "المهام" else "Tasks")
                    }
                }
            }
        }

        // Daily Renewed Adhkar Highlight
        item {
            GlassCard(modifier = Modifier.testTag("center_renewed_adhkar_card")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) "أذكار اليوم المتجددة" else "Today's Renewed Adhkar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onOpenAdhkar) {
                        Text(if (isAr) "فتح الكل" else "View All")
                    }
                }
                renewedAdhkar.forEach { dhikr ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAr) dhikr.titleAr else dhikr.titleEn,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = dhikr.arabicText,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = {
                                    onSpeakText(
                                        if (isAr) dhikr.titleAr else dhikr.titleEn,
                                        dhikr.arabicText,
                                        "Arabic"
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = if (isAr) "استماع" else "Listen",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Favorites (Bookmarks + Favorite Adhkar)
        item {
            GlassCard(modifier = Modifier.testTag("center_favorites_card")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) {
                            "المفضلة المحفوظة (${preferences.bookmarks.size + favoriteAdhkar.size})"
                        } else {
                            "Saved Favorites (${preferences.bookmarks.size + favoriteAdhkar.size})"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                if (preferences.bookmarks.isEmpty() && favoriteAdhkar.isEmpty()) {
                    Text(
                        text = if (isAr) {
                            "أضف آيات أو أذكاراً إلى المفضلة لتظهر هنا للوصول السريع."
                        } else {
                            "Bookmark Ayahs or favorite Adhkar to access them quickly here."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    preferences.bookmarks.take(4).forEach { bm ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable { onOpenQuran(bm.surahNumber) }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${if (isAr) bm.surahArabicName else bm.surahEnglishName} (${bm.surahNumber}:${bm.ayahNumber})",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = bm.arabicSnippet,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    favoriteAdhkar.take(4).forEach { d ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable { onOpenAdhkar() }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isAr) d.titleAr else d.titleEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Security & Updates Quick Links
        item {
            GlassCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenSecurity,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            if (isAr) "الأمان ($securityAlertsCount)" else "Security ($securityAlertsCount)",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenAppUpdates,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            if (isAr) "التحديثات" else "Updates",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
fun InAppNotificationsScreen(
    preferences: UserPreferences,
    notifications: List<InAppNotificationItem>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onDeleteNotification: (String) -> Unit = {},
    onClearAll: () -> Unit,
    onReloadNotifications: () -> Unit = {},
    onOpenRoute: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    LaunchedEffect(Unit) {
        onReloadNotifications()
    }
    val isAr = preferences.language == AppLanguage.ARABIC
    var selectedCategory by remember { mutableStateOf(NotificationFilterCategory.ALL) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    val sortedFiltered = remember(notifications, selectedCategory) {
        notifications
            .filter { item ->
                selectedCategory == NotificationFilterCategory.ALL ||
                    item.type.category == selectedCategory
            }
            .sortedByDescending { it.timestampMillis }
    }
    val unreadCount = notifications.count { !it.isRead }

    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = {
                Text(if (isAr) "مسح جميع الإشعارات؟" else "Clear All Notifications?")
            },
            text = {
                Text(
                    if (isAr) {
                        "سيتم حذف جميع الإشعارات المحفوظة داخل التطبيق نهائياً."
                    } else {
                        "All saved in-app notifications will be permanently removed."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirmDialog = false
                        onClearAll()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("notif_clear_confirm_button")
                ) {
                    Text(if (isAr) "تأكيد المسح" else "Clear All")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearConfirmDialog = false },
                    modifier = Modifier.testTag("notif_clear_cancel_button")
                ) {
                    Text(if (isAr) "إلغاء" else "Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("notifications_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("notifications_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isAr) "رجوع" else "Back",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column {
                            Text(
                                text = if (isAr) "الإشعارات والتنبيهات" else "In-App Notifications",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) {
                                    "$unreadCount غير مقروءة • ${notifications.size} إجمالي"
                                } else {
                                    "$unreadCount unread • ${notifications.size} total"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onMarkAllRead,
                        enabled = unreadCount > 0,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("notifications_mark_all_read")
                    ) {
                        Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "تحديد كمقروء" else "Mark All Read")
                    }
                    OutlinedButton(
                        onClick = { showClearConfirmDialog = true },
                        enabled = notifications.isNotEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("notifications_clear_all")
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "مسح الكل" else "Clear All")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(NotificationFilterCategory.entries, key = { it.key }) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = {
                                Text(if (isAr) cat.titleAr else cat.titleEn)
                            },
                            modifier = Modifier.testTag("notif_filter_${cat.key}")
                        )
                    }
                }
            }
        }

        if (sortedFiltered.isEmpty()) {
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsNone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "لا توجد إشعارات في هذا التصنيف" else "No notifications in this category",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(sortedFiltered, key = { it.id }) { item ->
                val accent = when (item.type) {
                    InAppNotificationType.PRAYER -> Color(0xFF059669)
                    InAppNotificationType.ADHKAR, InAppNotificationType.REMINDER -> Color(0xFF0D9488)
                    InAppNotificationType.QURAN -> Color(0xFF0284C7)
                    InAppNotificationType.UPDATE -> Color(0xFF2563EB)
                    InAppNotificationType.NOORIX_AI -> Color(0xFF7C3AED)
                    InAppNotificationType.ACHIEVEMENT -> Color(0xFF059669)
                    InAppNotificationType.SECURITY -> Color(0xFFDC2626)
                    InAppNotificationType.CHALLENGE -> Color(0xFFEA580C)
                    InAppNotificationType.SYSTEM -> MaterialTheme.colorScheme.primary
                }
                GlassCard(
                    containerColor = if (item.isRead) {
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                    } else {
                        accent.copy(alpha = 0.10f)
                    },
                    borderColor = if (item.isRead) {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    } else {
                        accent.copy(alpha = 0.55f)
                    },
                    onClick = {
                        onMarkRead(item.id)
                        if (item.actionRoute.isNotBlank()) {
                            onOpenRoute(item.actionRoute)
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accent.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (isAr) item.type.titleAr else item.type.titleEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = SimpleDateFormat("MM-dd HH:mm", Locale.US).format(Date(item.timestampMillis)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(
                                onClick = { onDeleteNotification(item.id) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("notif_delete_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = if (isAr) "حذف الإشعار" else "Delete Notification",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isAr) item.titleAr else item.titleEn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (isAr) item.bodyAr else item.bodyEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}

@Composable
private fun CenterStatPill(label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
