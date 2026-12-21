package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.PrivateRecordingUiState
import com.example.audio.WordMatchStatus
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.data.repository.MemorizationProgressState
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.viewmodel.MemoDifficulty
import com.example.ui.viewmodel.MemorizationSessionUiState
import kotlin.math.roundToInt

/**
 * Dedicated screen 1/3: Quran Memorization Planner & Full Hifz Studio.
 */
@Composable
fun QuranMemorizationScreen(
    preferences: UserPreferences,
    memoUi: MemorizationSessionUiState,
    memoProgress: MemorizationProgressState,
    recordingState: PrivateRecordingUiState,
    onSelectSurah: (Int) -> Unit,
    onSetAyahRange: (Int, Int) -> Unit,
    onSetDifficulty: (MemoDifficulty) -> Unit,
    onHideRandom: () -> Unit,
    onToggleManualHide: (Int) -> Unit,
    onRevealSingle: (Int) -> Unit,
    onRevealAll: () -> Unit,
    onCompleteExercise: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onTogglePlayback: () -> Unit,
    onDeleteRecording: () -> Unit,
    onSubmitTranscript: (String) -> Unit,
    onSubmitSelfAssessment: (Int) -> Unit,
    onOpenHideWordsScreen: (() -> Unit)? = null,
    onOpenVoiceRecitationScreen: (() -> Unit)? = null,
    onOpenAiCoachScreen: (() -> Unit)? = null,
    onOpenExamsScreen: (() -> Unit)? = null,
    onOpenMistakeHistoryScreen: (() -> Unit)? = null,
    onMarkRevisionReviewed: (Int) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quran_memorization_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MemorizationTopHeader(
                title = if (isAr) "حفظ القرآن الكريم" else "Quran Memorization",
                subtitle = if (isAr) {
                    "نص قرآني موثّق • ${memoProgress.completedExercisesCount} جلسة حفظ مكتملة"
                } else {
                    "Verified Mushaf text • ${memoProgress.completedExercisesCount} sessions saved"
                },
                isAr = isAr,
                onBack = onBack
            )
        }

        if (onOpenAiCoachScreen != null && onOpenExamsScreen != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenAiCoachScreen,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("memo_open_ai_coach_btn")
                    ) {
                        Text(if (isAr) "المدرب الذكي v5" else "AI Coach v5", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenExamsScreen,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("memo_open_exams_btn")
                    ) {
                        Text(if (isAr) "الاختبارات" else "Exams", maxLines = 1)
                    }
                    if (onOpenMistakeHistoryScreen != null) {
                        OutlinedButton(
                            onClick = onOpenMistakeHistoryScreen,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("memo_open_mistakes_btn")
                        ) {
                            Text(if (isAr) "الأخطاء" else "Mistakes", maxLines = 1)
                        }
                    }
                }
            }
        }

        if (onOpenHideWordsScreen != null && onOpenVoiceRecitationScreen != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenHideWordsScreen,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isAr) "إخفاء الكلمات" else "Hide Words", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenVoiceRecitationScreen,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isAr) "التسميع الصوتي" else "Recite Audio", maxLines = 1)
                    }
                }
            }
        }

        item {
            SurahRangeAndDifficultyCard(
                isAr = isAr,
                memoUi = memoUi,
                showDifficulty = true,
                onSelectSurah = onSelectSurah,
                onSetAyahRange = onSetAyahRange,
                onSetDifficulty = onSetDifficulty
            )
        }

        item {
            SmartRevisionQueueCard(
                isAr = isAr,
                memoProgress = memoProgress,
                onSelectSurah = onSelectSurah,
                onMarkRevisionReviewed = onMarkRevisionReviewed
            )
        }

        item {
            HideWordsExerciseCard(
                isAr = isAr,
                memoUi = memoUi,
                onHideRandom = onHideRandom,
                onToggleManualHide = onToggleManualHide,
                onRevealSingle = onRevealSingle,
                onRevealAll = onRevealAll,
                onCompleteExercise = onCompleteExercise
            )
        }

        item {
            VoiceRecitationPracticeCard(
                isAr = isAr,
                memoUi = memoUi,
                recordingState = recordingState,
                onStartRecording = onStartRecording,
                onStopRecording = onStopRecording,
                onTogglePlayback = onTogglePlayback,
                onDeleteRecording = onDeleteRecording,
                onSubmitTranscript = onSubmitTranscript,
                onSubmitSelfAssessment = onSubmitSelfAssessment
            )
        }

        item { VexoraFooter(isArabic = isAr) }
    }
}

/**
 * Dedicated screen 2/3: Interactive Hide Missing Quran Words Trainer.
 */
@Composable
fun HideMissingWordsScreen(
    preferences: UserPreferences,
    memoUi: MemorizationSessionUiState,
    memoProgress: MemorizationProgressState,
    onSelectSurah: (Int) -> Unit,
    onSetAyahRange: (Int, Int) -> Unit,
    onSetDifficulty: (MemoDifficulty) -> Unit,
    onHideRandom: () -> Unit,
    onToggleManualHide: (Int) -> Unit,
    onRevealSingle: (Int) -> Unit,
    onRevealAll: () -> Unit,
    onCompleteExercise: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("hide_words_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MemorizationTopHeader(
                title = if (isAr) "إخفاء الكلمات القرآنية" else "Hide Missing Quran Words",
                subtitle = if (isAr) {
                    "اختبر حفظك بإخفاء نسبة من الكلمات أو باللمس اليدوي (${memoProgress.completedExercisesCount} مكتمل)"
                } else {
                    "Test recall by hiding words automatically or tapping to hide (${memoProgress.completedExercisesCount} done)"
                },
                isAr = isAr,
                onBack = onBack
            )
        }

        item {
            SurahRangeAndDifficultyCard(
                isAr = isAr,
                memoUi = memoUi,
                showDifficulty = true,
                onSelectSurah = onSelectSurah,
                onSetAyahRange = onSetAyahRange,
                onSetDifficulty = onSetDifficulty
            )
        }

        item {
            HideWordsExerciseCard(
                isAr = isAr,
                memoUi = memoUi,
                onHideRandom = onHideRandom,
                onToggleManualHide = onToggleManualHide,
                onRevealSingle = onRevealSingle,
                onRevealAll = onRevealAll,
                onCompleteExercise = onCompleteExercise
            )
        }

        item { VexoraFooter(isArabic = isAr) }
    }
}

/**
 * Dedicated screen 3/3: Private Voice Recitation & Speech Word Verification.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceRecitationScreen(
    preferences: UserPreferences,
    memoUi: MemorizationSessionUiState,
    recordingState: PrivateRecordingUiState,
    onSelectSurah: (Int) -> Unit,
    onSetAyahRange: (Int, Int) -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onTogglePlayback: () -> Unit,
    onDeleteRecording: () -> Unit,
    onSubmitTranscript: (String) -> Unit,
    onSubmitSelfAssessment: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    var hidePreviewText by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("voice_recitation_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MemorizationTopHeader(
                title = if (isAr) "التسميع الصوتي" else "Voice Recitation",
                subtitle = if (isAr) {
                    "تسجيل خاص محلياً ومقارنة الكلمات مع المصحف الموثّق"
                } else {
                    "Device-private recording & Arabic word accuracy verification"
                },
                isAr = isAr,
                onBack = onBack
            )
        }

        item {
            SurahRangeAndDifficultyCard(
                isAr = isAr,
                memoUi = memoUi,
                showDifficulty = false,
                onSelectSurah = onSelectSurah,
                onSetAyahRange = onSetAyahRange,
                onSetDifficulty = {}
            )
        }

        // Verse reference toggle card
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) "نص الآيات للمراجعة" else "Verses Reference",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    FilterChip(
                        selected = hidePreviewText,
                        onClick = { hidePreviewText = !hidePreviewText },
                        label = {
                            Text(
                                if (hidePreviewText) {
                                    if (isAr) "إظهار الآيات" else "Show Text"
                                } else {
                                    if (isAr) "إخفاء للتسميع غيباً" else "Hide to Recite"
                                }
                            )
                        }
                    )
                }
                if (!hidePreviewText && memoUi.tokens.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = memoUi.tokens.joinToString(" ") { it.word },
                            fontFamily = AmiriFontFamily,
                            fontSize = 22.sp,
                            lineHeight = 36.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else if (hidePreviewText) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isAr) {
                            "النص مخفي الآن — اتلُ من حفظك ثم استمع لتلاوتك أو طابقها بالأسفل."
                        } else {
                            "Verses are hidden — recite from memory, then replay or compare below."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            VoiceRecitationPracticeCard(
                isAr = isAr,
                memoUi = memoUi,
                recordingState = recordingState,
                onStartRecording = onStartRecording,
                onStopRecording = onStopRecording,
                onTogglePlayback = onTogglePlayback,
                onDeleteRecording = onDeleteRecording,
                onSubmitTranscript = onSubmitTranscript,
                onSubmitSelfAssessment = onSubmitSelfAssessment
            )
        }

        item { VexoraFooter(isArabic = isAr) }
    }
}

@Composable
private fun MemorizationTopHeader(
    title: String,
    subtitle: String,
    isAr: Boolean,
    onBack: () -> Unit
) {
    GlassCard(
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("memo_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = if (isAr) "رجوع" else "Back",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SurahRangeAndDifficultyCard(
    isAr: Boolean,
    memoUi: MemorizationSessionUiState,
    showDifficulty: Boolean,
    onSelectSurah: (Int) -> Unit,
    onSetAyahRange: (Int, Int) -> Unit,
    onSetDifficulty: (MemoDifficulty) -> Unit
) {
    GlassCard {
        Text(
            text = if (isAr) "اختر السورة ونطاق الآيات" else "Select Surah & Verse Range",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(memoUi.availableSurahs, key = { it.number }) { surah ->
                val selected = surah.number == memoUi.activeSurah.summary.number
                FilterChip(
                    selected = selected,
                    onClick = { onSelectSurah(surah.number) },
                    label = {
                        Text("${surah.number}. ${if (isAr) surah.arabicName else surah.englishName}")
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        val maxAyah = memoUi.activeSurah.ayahs.size.coerceAtLeast(1)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { onSetAyahRange(memoUi.startAyah - 1, memoUi.endAyah) }) { Text("-") }
                    Text(
                        text = if (isAr) "من آية ${memoUi.startAyah}" else "From ${memoUi.startAyah}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    IconButton(onClick = { onSetAyahRange(memoUi.startAyah + 1, memoUi.endAyah) }) { Text("+") }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { onSetAyahRange(memoUi.startAyah, memoUi.endAyah - 1) }) { Text("-") }
                    Text(
                        text = if (isAr) "إلى ${memoUi.endAyah}/$maxAyah" else "To ${memoUi.endAyah}/$maxAyah",
                        style = MaterialTheme.typography.labelLarge
                    )
                    IconButton(onClick = { onSetAyahRange(memoUi.startAyah, memoUi.endAyah + 1) }) { Text("+") }
                }
            }
        }

        if (showDifficulty) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isAr) "مستوى الإخفاء" else "Difficulty Level",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MemoDifficulty.entries.forEach { diff ->
                    FilterChip(
                        selected = memoUi.difficulty == diff,
                        onClick = { onSetDifficulty(diff) },
                        label = { Text(if (isAr) diff.titleAr else diff.titleEn) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HideWordsExerciseCard(
    isAr: Boolean,
    memoUi: MemorizationSessionUiState,
    onHideRandom: () -> Unit,
    onToggleManualHide: (Int) -> Unit,
    onRevealSingle: (Int) -> Unit,
    onRevealAll: () -> Unit,
    onCompleteExercise: () -> Unit
) {
    var manualTapHideMode by remember { mutableStateOf(false) }

    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isAr) "اختبار إخفاء الكلمات" else "Hide Quran Words Exercise",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            FilterChip(
                selected = manualTapHideMode,
                onClick = { manualTapHideMode = !manualTapHideMode },
                label = {
                    Text(if (isAr) "إخفاء باللمس" else "Tap-to-Hide")
                }
            )
        }
        Text(
            text = if (isAr) {
                if (manualTapHideMode) "اضغط على أي كلمة لإخفائها أو إظهارها يدوياً"
                else "اضغط على الفراغ لاختبار تذكّرك وإظهار الكلمة"
            } else {
                if (manualTapHideMode) "Tap any Arabic word below to toggle hiding it"
                else "Tap any blank slot below to reveal the word"
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (memoUi.isLoadingSurah) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    memoUi.tokens.forEach { token ->
                        val isHidden = memoUi.hiddenIndices.contains(token.index)
                        val isRevealed = memoUi.revealedIndices.contains(token.index)
                        val showBlank = isHidden && !isRevealed

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                showBlank -> MaterialTheme.colorScheme.primaryContainer
                                isHidden && isRevealed -> Color(0xFF10B981).copy(alpha = 0.16f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (showBlank) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (manualTapHideMode) {
                                        onToggleManualHide(token.index)
                                    } else if (showBlank) {
                                        onRevealSingle(token.index)
                                    }
                                }
                                .testTag("memo_word_${token.index}")
                        ) {
                            Text(
                                text = if (showBlank) "______" else token.word,
                                fontFamily = AmiriFontFamily,
                                fontSize = 22.sp,
                                color = if (showBlank) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (showBlank) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onHideRandom,
                modifier = Modifier
                    .weight(1f)
                    .testTag("memo_hide_random_button")
            ) {
                Icon(Icons.Default.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isAr) "إخفاء" else "Shuffle", maxLines = 1)
            }
            OutlinedButton(
                onClick = onRevealAll,
                modifier = Modifier
                    .weight(1f)
                    .testTag("memo_show_all_button")
            ) {
                Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isAr) "إظهار الكل" else "Show All", maxLines = 1)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onHideRandom,
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isAr) "إعادة التمرين" else "Repeat", maxLines = 1)
            }
            Button(
                onClick = onCompleteExercise,
                modifier = Modifier
                    .weight(1f)
                    .testTag("memo_save_progress_button")
            ) {
                Icon(Icons.Default.BookmarkAdded, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isAr) "حفظ الإنجاز" else "Save Done", maxLines = 1)
            }
        }

        if (memoUi.statusMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = memoUi.statusMessage,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF059669),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VoiceRecitationPracticeCard(
    isAr: Boolean,
    memoUi: MemorizationSessionUiState,
    recordingState: PrivateRecordingUiState,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onTogglePlayback: () -> Unit,
    onDeleteRecording: () -> Unit,
    onSubmitTranscript: (String) -> Unit,
    onSubmitSelfAssessment: (Int) -> Unit
) {
    val context = LocalContext.current
    var speechUnavailableMsg by remember { mutableStateOf<String?>(null) }
    var selfCheckSlider by remember(memoUi.tokens.size) {
        mutableFloatStateOf(memoUi.tokens.size.toFloat())
    }

    val speechCompareLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()
            if (spoken.isNotBlank()) {
                onSubmitTranscript(spoken)
                speechUnavailableMsg = null
            }
        }
    }

    val micActionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartRecording()
        }
    }

    val speechPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
                putExtra(
                    RecognizerIntent.EXTRA_PROMPT,
                    if (isAr) "اتلُ الآيات الآن للمطابقة..." else "Recite the Arabic verses now..."
                )
            }
            try {
                speechCompareLauncher.launch(intent)
            } catch (_: Exception) {
                speechUnavailableMsg = if (isAr) {
                    "خدمة التعرف الصوتي على الجهاز غير متوفرة أو غير مفعّلة. استخدم التسجيل المحلي والتقييم الذاتي أدناه."
                } else {
                    "On-device speech recognizer unavailable. Use private recording playback & self-assessment below."
                }
            }
        }
    }

    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = Color(0xFF059669),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isAr) "التسميع الصوتي الخاص (محلي بالكامل)" else "Private Voice Recitation (Device-Only)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isAr) {
                "تُحفظ التسجيلات الصوتية في التخزين الخاص للتطبيق على جهازك فقط ولا تُرفع لأي خادم. التعرف الصوتي أداة مساعدة ولا يغني عن تقييم التجويد عند معلم متقن."
            } else {
                "Recordings stay privately inside app-local storage and are never uploaded. Word comparison does not evaluate formal Tajweed rules."
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    if (recordingState.isRecording) {
                        onStopRecording()
                    } else {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) onStartRecording()
                        else micActionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (recordingState.isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("memo_record_button")
            ) {
                Icon(
                    imageVector = if (recordingState.isRecording) Icons.Default.Stop else Icons.Default.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    if (recordingState.isRecording) {
                        if (isAr) "إيقاف التسجيل" else "Stop"
                    } else {
                        if (isAr) "تسجيل تلاوتك" else "Record"
                    }
                )
            }

            OutlinedButton(
                onClick = onTogglePlayback,
                enabled = recordingState.currentFilePath != null && !recordingState.isRecording,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (recordingState.isPlayingBack) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (recordingState.isPlayingBack) (if (isAr) "إيقاف" else "Pause") else (if (isAr) "استماع" else "Replay"))
            }

            IconButton(
                onClick = onDeleteRecording,
                enabled = recordingState.currentFilePath != null,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = if (isAr) "حذف التسجيل" else "Delete Recording",
                    tint = if (recordingState.currentFilePath != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (granted) {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
                        putExtra(
                            RecognizerIntent.EXTRA_PROMPT,
                            if (isAr) "اتلُ الآيات الآن للمطابقة..." else "Recite the Arabic verses now..."
                        )
                    }
                    try {
                        speechCompareLauncher.launch(intent)
                    } catch (_: Exception) {
                        speechUnavailableMsg = if (isAr) {
                            "خدمة التعرف الصوتي على الجهاز غير متوفرة حالياً."
                        } else {
                            "On-device speech recognition is unavailable."
                        }
                    }
                } else {
                    speechPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("memo_compare_speech_button")
        ) {
            Text(
                if (isAr) "تحقق من الكلمات بالتسميع الصوتي"
                else "Compare Recitation via Speech Recognition"
            )
        }

        if (speechUnavailableMsg != null || recordingState.errorMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = speechUnavailableMsg ?: recordingState.errorMessage.orEmpty(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (memoUi.statusMessage != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = memoUi.statusMessage,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF059669),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        val maxWords = memoUi.tokens.size.coerceAtLeast(1)
        Text(
            text = if (isAr) {
                "تقييم ذاتي يدوي (بعد الاستماع لتلاوتك): ${selfCheckSlider.roundToInt()} / $maxWords كلمة صحيحة"
            } else {
                "Manual Self-Check (after replay): ${selfCheckSlider.roundToInt()} / $maxWords words accurate"
            },
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
        Slider(
            value = selfCheckSlider,
            onValueChange = { selfCheckSlider = it },
            valueRange = 0f..maxWords.toFloat()
        )
        OutlinedButton(
            onClick = { onSubmitSelfAssessment(selfCheckSlider.roundToInt()) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isAr) "اعتماد التقييم الذاتي" else "Save Self-Assessment")
        }

        memoUi.comparisonResult?.let { cmp ->
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = if (isAr) {
                            "نتيجة المطابقة: ${cmp.matchedWordsCount}/${cmp.totalExpectedWords} (${cmp.matchPercentage}%)"
                        } else {
                            "Match Score: ${cmp.matchedWordsCount}/${cmp.totalExpectedWords} (${cmp.matchPercentage}%)"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            cmp.wordDiffs.forEach { diff ->
                                val ok = diff.status == WordMatchStatus.MATCHED
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (ok) {
                                        Color(0xFF10B981).copy(alpha = 0.16f)
                                    } else {
                                        Color(0xFFF59E0B).copy(alpha = 0.22f)
                                    }
                                ) {
                                    Text(
                                        text = diff.expectedWord,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 18.sp,
                                        color = if (ok) Color(0xFF047857) else Color(0xFFB45309),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartRevisionQueueCard(
    isAr: Boolean,
    memoProgress: MemorizationProgressState,
    onSelectSurah: (Int) -> Unit,
    onMarkRevisionReviewed: (Int) -> Unit
) {
    val nowMillis = remember { System.currentTimeMillis() }
    val activeQueue = remember(memoProgress.revisionQueue) {
        if (memoProgress.revisionQueue.isNotEmpty()) {
            memoProgress.revisionQueue
        } else {
            listOf(
                com.example.data.repository.SmartRevisionEntry(1, "سورة الفاتحة", "Al-Fatihah", 1, 7, 1, 0, 0L),
                com.example.data.repository.SmartRevisionEntry(112, "سورة الإخلاص", "Al-Ikhlas", 1, 4, 1, 0, 0L),
                com.example.data.repository.SmartRevisionEntry(113, "سورة الفلق", "Al-Falaq", 1, 5, 1, 0, 0L),
                com.example.data.repository.SmartRevisionEntry(114, "سورة الناس", "An-Nas", 1, 6, 1, 0, 0L)
            )
        }
    }
    val dueCount = remember(activeQueue, nowMillis) { activeQueue.count { it.isDue(nowMillis) } }

    GlassCard(modifier = Modifier.testTag("smart_revision_queue_card")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isAr) "طابور المراجعة الذكية المتباعدة" else "Smart Spaced Revision Queue",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isAr) {
                        "$dueCount مستحق للمراجعة الآن • يتضاعف الفاصل تلقائياً عند التثبيت"
                    } else {
                        "$dueCount due for review • intervals scale from 1d to 30d"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = if (isAr) "${activeQueue.size} سور" else "${activeQueue.size} tracked",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            activeQueue.take(4).forEach { entry ->
                val due = entry.isDue(nowMillis)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (due) {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) entry.surahNameAr else entry.surahNameEn,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) {
                                    "الآيات ${entry.startAyah}–${entry.endAyah} • مراجعات: ${entry.reviewCount} • فاصل: ${entry.intervalDays} ي"
                                } else {
                                    "Ayah ${entry.startAyah}–${entry.endAyah} • Reviews: ${entry.reviewCount} • Every ${entry.intervalDays}d"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (due) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { onSelectSurah(entry.surahNumber) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(if (isAr) "تدريب" else "Practice", style = MaterialTheme.typography.labelSmall)
                            }
                            Button(
                                onClick = { onMarkRevisionReviewed(entry.surahNumber) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("mark_revision_${entry.surahNumber}")
                            ) {
                                Text(if (isAr) "تمت المراجعة" else "Reviewed", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

