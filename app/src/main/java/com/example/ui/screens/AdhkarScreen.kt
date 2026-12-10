package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AdhkarCategory
import com.example.data.model.AppLanguage
import com.example.data.model.DhikrItem
import com.example.data.model.UserPreferences
import com.example.data.repository.IslamicContentProvider
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.OutfitFontFamily

@Composable
fun AdhkarScreen(
    preferences: UserPreferences,
    adhkarProgressMap: Map<String, Int>,
    onIncrementDhikr: (DhikrItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleAdhkarReminders: (Boolean) -> Unit,
    onIncrementTasbeeh: () -> Unit,
    onResetTasbeeh: () -> Unit,
    onSetTasbeehTarget: (Int) -> Unit,
    onSetTasbeehPhraseIndex: (Int) -> Unit,
    onSpeakText: (String, String, String) -> Unit,
    onSwitchToLearn: () -> Unit,
    initialTasbeehMode: Boolean = false,
    initialCategory: AdhkarCategory = AdhkarCategory.MORNING,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }
    val isAr = preferences.language == AppLanguage.ARABIC
    var showTasbeehMode by remember(initialTasbeehMode) { mutableStateOf(initialTasbeehMode) }
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        if (onBack != null) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = if (isAr) "رجوع" else "Back",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (isAr) "الأذكار اليومية والمسبحة" else "Daily Adhkar & Tasbeeh",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) "حصن المسلم مع عداد تسبيح ذكي" else "Authentic remembrances & digital counter",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onSwitchToLearn,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "تعليم الصلاة" else "Learn", style = MaterialTheme.typography.labelSmall)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Mode Switch: Adhkar vs Digital Tasbeeh
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !showTasbeehMode,
                        onClick = { showTasbeehMode = false },
                        label = { Text(if (isAr) "الأذكار اليومية" else "Adhkar Collections") },
                        modifier = Modifier.testTag("mode_adhkar")
                    )
                    FilterChip(
                        selected = showTasbeehMode,
                        onClick = { showTasbeehMode = true },
                        label = { Text(if (isAr) "المسبحة الإلكترونية" else "Digital Tasbeeh") },
                        modifier = Modifier.testTag("mode_tasbeeh")
                    )
                }

                if (!showTasbeehMode) {
                    val completedCount = IslamicContentProvider.adhkarList.count { dhikr ->
                        (adhkarProgressMap[dhikr.id] ?: 0) >= dhikr.targetCount
                    }
                    val totalCount = IslamicContentProvider.adhkarList.size
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.testTag("adhkar_completion_pill")
                    ) {
                        Text(
                            text = if (isAr) {
                                "إنجاز أذكار اليوم: $completedCount / $totalCount • جميع الفئات موثقة"
                            } else {
                                "Today's Adhkar Progress: $completedCount / $totalCount • Authentic collections"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "تذكير يومي بأذكار الصباح والمساء" else "Daily Morning & Evening Reminders",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Switch(
                        checked = preferences.adhkarRemindersEnabled,
                        onCheckedChange = onToggleAdhkarReminders
                    )
                }
            }
        }

        if (showTasbeehMode) {
            item {
                val phrases = IslamicContentProvider.tasbeehPhrases
                val selectedPhrase = phrases.getOrElse(preferences.selectedTasbeehIndex) { phrases.first() }
                val target = preferences.tasbeehTarget
                val progress = if (target > 0) {
                    (preferences.tasbeehCount.toFloat() / target.toFloat()).coerceIn(0f, 1f)
                } else {
                    1f
                }

                GlassCard {
                    Text(
                        text = if (isAr) "اختر الذكر" else "Choose Dhikr",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(phrases.indices.toList()) { idx ->
                            val phrase = phrases[idx]
                            FilterChip(
                                selected = preferences.selectedTasbeehIndex == idx,
                                onClick = { onSetTasbeehPhraseIndex(idx) },
                                label = { Text(if (isAr) phrase.first else phrase.second) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = selectedPhrase.first,
                        fontFamily = AmiriFontFamily,
                        fontSize = 30.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!isAr) {
                        Text(
                            text = "${selectedPhrase.second} • ${selectedPhrase.third}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(190.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                                        )
                                    )
                                )
                                .clickable(onClick = onIncrementTasbeeh)
                                .testTag("tasbeeh_tap_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.size(182.dp),
                                strokeWidth = 8.dp,
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${preferences.tasbeehCount}",
                                    fontFamily = OutfitFontFamily,
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (target > 0) "/ $target" else if (isAr) "مفتوح" else "Open",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Icon(
                                    imageVector = Icons.Default.TouchApp,
                                    contentDescription = "Tap to count",
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(33, 99, 100, 0).forEach { t ->
                                FilterChip(
                                    selected = preferences.tasbeehTarget == t,
                                    onClick = { onSetTasbeehTarget(t) },
                                    label = { Text(if (t == 0) "∞" else "$t") }
                                )
                            }
                        }
                        OutlinedButton(onClick = onResetTasbeeh) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAr) "تصفير" else "Reset")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isAr) {
                            "إجمالي التسبيحات المحفوظة: ${preferences.tasbeehTotalAllTime}"
                        } else {
                            "Lifetime saved Tasbeeh count: ${preferences.tasbeehTotalAllTime}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            // Daily Renewed Adhkar Highlight (v3.1)
            item {
                val renewedToday = remember {
                    IslamicContentProvider.getDailyRenewedAdhkar(
                        java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
                    )
                }
                GlassCard(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.testTag("adhkar_daily_renewed_card")
                ) {
                    Text(
                        text = if (isAr) "أذكار يومية متجددة" else "Daily Renewed Adhkar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    renewedToday.forEach { dhikr ->
                        val isFav = dhikr.id in preferences.favoriteAdhkarIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAr) dhikr.titleAr else dhikr.titleEn,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = dhikr.arabicText,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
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
                            IconButton(onClick = { onToggleFavorite(dhikr.id) }) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = if (isAr) "مفضلة" else "Favorite",
                                    tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Category Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AdhkarCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(if (isAr) cat.titleAr else cat.titleEn) }
                        )
                    }
                }
            }

            val itemsToShow = if (selectedCategory == AdhkarCategory.FAVORITES) {
                IslamicContentProvider.adhkarList.filter { it.id in preferences.favoriteAdhkarIds }
            } else {
                IslamicContentProvider.adhkarList.filter { it.category == selectedCategory }
            }

            if (itemsToShow.isEmpty()) {
                item {
                    GlassCard {
                        Text(
                            text = if (isAr) {
                                "لا توجد أذكار في المفضلة بعد. اضغط على القلب لحفظ الذكر."
                            } else {
                                "No favorite Adhkar saved yet. Tap the heart icon on any remembrance to save it."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                items(itemsToShow, key = { it.id }) { dhikr ->
                    val count = adhkarProgressMap[dhikr.id] ?: 0
                    val isFav = dhikr.id in preferences.favoriteAdhkarIds
                    val isDone = count >= dhikr.targetCount

                    GlassCard(
                        borderColor = if (isDone) {
                            Color(0xFF10B981)
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAr) dhikr.titleAr else dhikr.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isAr) dhikr.referenceAr else dhikr.referenceEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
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
                                        contentDescription = "Listen via Gemini TTS",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { onToggleFavorite(dhikr.id) }) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Toggle Favorite",
                                        tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = dhikr.arabicText,
                            fontFamily = AmiriFontFamily,
                            fontSize = 21.sp,
                            lineHeight = 36.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (!isAr) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = dhikr.transliteration,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = dhikr.meaningEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onIncrementDhikr(dhikr) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isDone) {
                                    if (isAr) "مكتمل (${dhikr.targetCount}/${dhikr.targetCount}) ✓" else "Completed (${dhikr.targetCount}/${dhikr.targetCount}) ✓"
                                } else {
                                    if (isAr) "تكرار ($count / ${dhikr.targetCount})" else "Count ($count / ${dhikr.targetCount})"
                                }
                            )
                        }
                    }
                }
            }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}
