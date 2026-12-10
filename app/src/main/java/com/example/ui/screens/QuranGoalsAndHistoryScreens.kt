package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.SurahSummary
import com.example.data.model.UserPreferences
import com.example.qurancoach.MistakeHistoryEntry
import com.example.qurancoach.MistakeType
import com.example.qurancoach.QuranLearningGoals
import com.example.qurancoach.QuranPrivacyConsentState
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.ui.theme.CoachCorrectGreen
import com.example.ui.theme.CoachCurrentBlue
import com.example.ui.theme.CoachMistakeRed
import com.example.ui.theme.CoachUncertainOrange
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuranGoalsAnalyticsScreen(
    preferences: UserPreferences,
    goals: QuranLearningGoals,
    availableSurahs: List<SurahSummary>,
    privacyConsent: QuranPrivacyConsentState,
    aiRevisionPlanText: String,
    isLoadingAiPlan: Boolean,
    onUpdateTargets: (Int, Int) -> Unit,
    onToggleSurahGoal: (Int) -> Unit,
    onToggleJuzGoal: (Int) -> Unit,
    onAddCustomPlan: (String, Int, Int, Int, Int) -> Boolean,
    onRequestAiPlan: () -> Unit,
    onToggleAiConsent: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    var dailyTarget by remember(goals.dailyMemorizeAyahsTarget) { mutableIntStateOf(goals.dailyMemorizeAyahsTarget) }
    var weeklyRevTarget by remember(goals.weeklyRevisionAyahsTarget) { mutableIntStateOf(goals.weeklyRevisionAyahsTarget) }
    var planTitle by remember { mutableStateOf("") }
    var planSurahNum by remember { mutableIntStateOf(availableSurahs.firstOrNull()?.number ?: 112) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quran_goals_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("goals_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isAr) "رجوع" else "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            text = if (isAr) "أهداف الحفظ والإحصائيات" else "Memorization Goals & Analytics",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "إحصائيات التسميع الفعلية والخطط الذكية" else "Persisted Hifz analytics & custom plans",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Analytics Dashboard Grid
        item {
            GlassCard {
                Text(
                    text = if (isAr) "لوحة إحصائيات القرآن" else "Quran Analytics Dashboard",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                val minutes = (goals.totalRecitationSeconds / 60L).toInt()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricStatTile(if (isAr) "آيات محفوظة" else "Memorized", "${goals.memorizedAyahKeys.size}", Modifier.weight(1f))
                    MetricStatTile(if (isAr) "سور مكتملة" else "Surahs", "${goals.completedSurahNumbers.size}", Modifier.weight(1f))
                    MetricStatTile(if (isAr) "أجزاء مكتملة" else "Juz", "${goals.completedJuzNumbers.size}/30", Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricStatTile(if (isAr) "دقة التسميع" else "Accuracy", "${goals.averageMemorizationAccuracyPct}%", Modifier.weight(1f))
                    MetricStatTile(if (isAr) "الجلسات ($minutes د)" else "Sessions (${minutes}m)", "${goals.totalRecitationSessions}", Modifier.weight(1f))
                    MetricStatTile(if (isAr) "السلسلة اليومية" else "Streak", "${goals.activeStreakDays}d", Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isAr) {
                        "إنجاز اليوم: ${goals.todayMemorizedAyahs}/${goals.dailyMemorizeAyahsTarget} آية • مراجعة الأسبوع: ${goals.weeklyRevisedAyahs}/${goals.weeklyRevisionAyahsTarget} آية"
                    } else {
                        "Today: ${goals.todayMemorizedAyahs}/${goals.dailyMemorizeAyahsTarget} Ayahs • Weekly Revision: ${goals.weeklyRevisedAyahs}/${goals.weeklyRevisionAyahsTarget}"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                if (goals.frequentlyForgottenWords.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isAr) "كلمات تحتاج تثبيتاً إضافياً:" else "Frequently Missed Words:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        goals.frequentlyForgottenWords.entries.sortedByDescending { it.value }.take(8).forEach { (word, count) ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CoachMistakeRed.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "$word (${count}×)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CoachMistakeRed,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily & Weekly Target Editors
        item {
            GlassCard {
                Text(
                    text = if (isAr) "الأهداف اليومية والأسبوعية" else "Daily & Weekly Targets",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            IconButton(onClick = { if (dailyTarget > 1) dailyTarget-- }) { Text("-") }
                            Text(if (isAr) "يومي: $dailyTarget" else "Daily: $dailyTarget")
                            IconButton(onClick = { dailyTarget++ }) { Text("+") }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            IconButton(onClick = { if (weeklyRevTarget > 5) weeklyRevTarget -= 5 }) { Text("-") }
                            Text(if (isAr) "أسبوعي: $weeklyRevTarget" else "Weekly: $weeklyRevTarget")
                            IconButton(onClick = { weeklyRevTarget += 5 }) { Text("+") }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onUpdateTargets(dailyTarget, weeklyRevTarget) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goals_save_targets_btn")
                ) {
                    Text(if (isAr) "حفظ الأهداف" else "Save Targets")
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(if (isAr) "أهداف السور والأجزاء:" else "Surah & Juz Completion Goals:", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(30, 29, 28, 1)) { j ->
                        FilterChip(
                            selected = j in goals.targetJuzNumbers,
                            onClick = { onToggleJuzGoal(j) },
                            label = { Text(if (isAr) "جزء $j" else "Juz $j") }
                        )
                    }
                    items(availableSurahs.take(8), key = { it.number }) { s ->
                        FilterChip(
                            selected = s.number in goals.targetSurahNumbers,
                            onClick = { onToggleSurahGoal(s.number) },
                            label = { Text(if (isAr) s.arabicName else s.englishName) }
                        )
                    }
                }
            }
        }

        // Custom Plan Builder + Gemini Personalized Revision Plan
        item {
            GlassCard {
                Text(
                    text = if (isAr) "خطة حفظ مخصصة ومدرب Gemini" else "Custom Hifz Plan & AI Coach Schedule",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = planTitle,
                        onValueChange = { planTitle = it },
                        label = { Text(if (isAr) "عنوان الخطة (مثال: حفظ جزء عم)" else "Plan title (e.g. Juz Amma)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("goals_plan_title_input")
                    )
                    Button(
                        onClick = {
                            if (planTitle.isNotBlank() && onAddCustomPlan(planTitle, planSurahNum, 1, 10, dailyTarget)) {
                                planTitle = ""
                            }
                        },
                        modifier = Modifier.testTag("goals_add_plan_btn")
                    ) {
                        Text(if (isAr) "إضافة" else "Add")
                    }
                }
                goals.customPlans.take(5).forEach { p ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• ${p.titleAr} (Surah ${p.surahNumber}: ${p.dailyTargetAyahs}/day)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) "السماح لـ Gemini باقتراح خطة مراجعة" else "Allow AI Revision Plan Suggestion",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(checked = privacyConsent.allowAiCoachContextConsent, onCheckedChange = onToggleAiConsent)
                }
                OutlinedButton(
                    onClick = onRequestAiPlan,
                    enabled = !isLoadingAiPlan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goals_ai_plan_btn")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isAr) "توليد خطة مراجعة ذكية" else "Generate AI Revision Plan")
                }
                if (isLoadingAiPlan) {
                    Spacer(modifier = Modifier.height(8.dp))
                    CircularProgressIndicator(modifier = Modifier.size(22.dp))
                } else if (aiRevisionPlanText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = aiRevisionPlanText, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item { VexoraFooter(isArabic = isAr) }
    }
}

@Composable
private fun MetricStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CoachCurrentBlue)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun MistakeHistoryScreen(
    preferences: UserPreferences,
    mistakes: List<MistakeHistoryEntry>,
    onPracticeMistake: (MistakeHistoryEntry) -> Unit,
    onDeleteMistake: (String) -> Unit,
    onClearAllMistakes: () -> Unit,
    onPlayMistakeAudio: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    var filterType by remember { mutableStateOf<MistakeType?>(null) }
    var unresolvedOnly by remember { mutableStateOf(false) }
    val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US) }

    val filtered = remember(mistakes, filterType, unresolvedOnly) {
        mistakes.filter { item ->
            val typeOk = filterType == null || item.mistakeType == filterType
            val resOk = !unresolvedOnly || !item.resolved
            typeOk && resOk
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mistake_history_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("mistakes_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (isAr) "رجوع" else "Back", tint = MaterialTheme.colorScheme.primary)
                        }
                        Column {
                            Text(
                                text = if (isAr) "سجل أخطاء التلاوة (${mistakes.size})" else "Mistake History (${mistakes.size})",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) "راجع الكلمات المنسية وتدرب على الآية مباشرة" else "Review flagged words & practice each Ayah",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (mistakes.isNotEmpty()) {
                        OutlinedButton(
                            onClick = onClearAllMistakes,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoachMistakeRed),
                            modifier = Modifier.testTag("mistakes_clear_all_btn")
                        ) {
                            Text(if (isAr) "حذف الكل" else "Clear")
                        }
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterType == null && !unresolvedOnly,
                        onClick = {
                            filterType = null
                            unresolvedOnly = false
                        },
                        label = { Text(if (isAr) "الكل" else "All") }
                    )
                }
                item {
                    FilterChip(
                        selected = unresolvedOnly,
                        onClick = { unresolvedOnly = !unresolvedOnly },
                        label = { Text(if (isAr) "غير متقن بعد" else "Unresolved") }
                    )
                }
                items(MistakeType.entries) { type ->
                    FilterChip(
                        selected = filterType == type,
                        onClick = { filterType = if (filterType == type) null else type },
                        label = { Text(if (isAr) type.titleAr else type.titleEn) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        text = if (isAr) "لا توجد أخطاء مسجلة في هذا التصنيف." else "No mistakes logged under this filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            itemsIndexed(filtered, key = { _, item -> item.id }) { idx, item ->
                GlassCard(modifier = Modifier.testTag("mistake_item_$idx")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "${item.surahArabicName} • آية ${item.ayahNumber}" else "${item.surahEnglishName} • Ayah ${item.ayahNumber}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (item.resolved) CoachCorrectGreen.copy(alpha = 0.14f) else CoachMistakeRed.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (isAr) item.mistakeType.titleAr else item.mistakeType.titleEn,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (item.resolved) CoachCorrectGreen else CoachMistakeRed,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isAr) {
                            "المتوقع: «${item.expectedWord}»  •  المسموع: «${item.recognizedWord.ifBlank { "—" }}»"
                        } else {
                            "Expected: '${item.expectedWord}'  •  Heard: '${item.recognizedWord.ifBlank { "—" }}'"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${dateFmt.format(Date(item.timestampMillis))} • ${(item.confidenceScore * 100).roundToInt()}% conf",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onPracticeMistake(item) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mistake_practice_btn_$idx")
                        ) {
                            Text(if (isAr) "تدرّب على الآية" else "Practice Ayah")
                        }
                        if (!item.localRecordingPath.isNullOrBlank() && File(item.localRecordingPath).exists()) {
                            OutlinedButton(onClick = { onPlayMistakeAudio(item.localRecordingPath) }) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Replay mistake audio", modifier = Modifier.size(16.dp))
                            }
                        }
                        IconButton(
                            onClick = { onDeleteMistake(item.id) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("mistake_delete_btn_$idx")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = if (isAr) "حذف الخطأ" else "Delete mistake", tint = CoachMistakeRed)
                        }
                    }
                }
            }
        }

        item { VexoraFooter(isArabic = isAr) }
    }
}
