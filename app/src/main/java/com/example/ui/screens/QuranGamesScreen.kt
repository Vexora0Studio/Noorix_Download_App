package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.data.repository.NoorixAchievementsCalculator
import com.example.data.repository.QuranGamesProgressState
import com.example.data.repository.QuranReadingTrackerState
import com.example.data.repository.formatDateKey
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.viewmodel.ActiveGameRound
import com.example.ui.viewmodel.QuranGameType
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuranGamesScreen(
    preferences: UserPreferences,
    progress: QuranGamesProgressState,
    activeRound: ActiveGameRound?,
    onStartGame: (QuranGameType, Int, Boolean) -> Unit,
    onSelectOption: (Int) -> Unit,
    onTapArrangeWord: (Int) -> Unit,
    onUndoArrangeWord: () -> Unit,
    onNextQuestion: () -> Unit,
    onCloseRound: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = {
        if (activeRound != null) onCloseRound() else onBack()
    })

    val isAr = preferences.language == AppLanguage.ARABIC
    var selectedDifficulty by remember { mutableIntStateOf(1) }
    val dailyDoneToday = progress.dailyChallengeCompleted &&
        progress.dailyChallengeDateKey == formatDateKey()

    if (activeRound != null) {
        ActiveQuranGamePlayView(
            round = activeRound,
            isAr = isAr,
            onSelectOption = onSelectOption,
            onTapArrangeWord = onTapArrangeWord,
            onUndoArrangeWord = onUndoArrangeWord,
            onNextQuestion = onNextQuestion,
            onReplay = {
                onStartGame(activeRound.gameType, activeRound.difficulty, activeRound.isDailyChallenge)
            },
            onClose = onCloseRound
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + 2D Star Canvas Badge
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
                        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isAr) "رجوع" else "Back",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column {
                            Text(
                                text = if (isAr) "ألعاب وتحديات نوريكس التعليمية" else "Noorix Educational Games",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) {
                                    "أوفلاين • المستوى ${progress.xpLevel} • ${progress.totalPoints} نقطة • حفظ تلقائي"
                                } else {
                                    "Offline • XP Lv.${progress.xpLevel} • ${progress.totalPoints} pts • Auto-saved"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    QuranStarBadge2D(modifier = Modifier.size(44.dp))
                }

                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        1 to (if (isAr) "١. مبتدئ" else "1. Beginner"),
                        2 to (if (isAr) "٢. متوسط" else "2. Intermediate"),
                        3 to (if (isAr) "٣. متقدم" else "3. Advanced"),
                        4 to (if (isAr) "٤. حافظ" else "4. Hafiz"),
                        5 to (if (isAr) "٥. متقن" else "5. Master")
                    ).forEach { (lvl, label) ->
                        FilterChip(
                            selected = selectedDifficulty == lvl,
                            onClick = { selectedDifficulty = lvl },
                            label = { Text(label) },
                            modifier = Modifier.testTag("game_difficulty_$lvl")
                        )
                    }
                }
            }
        }

        // XP Badges Card
        item {
            val badges = NoorixAchievementsCalculator.buildBadges(
                gamesProgress = progress,
                quranTracker = QuranReadingTrackerState(),
                dailyStreakDays = 0,
                surahAyahCounts = emptyMap(),
                memoCompletedCount = 0
            )
            GlassCard(modifier = Modifier.testTag("games_badges_card")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFD97706))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) {
                                "الشارات والمكافآت (${progress.unlockedBadges.size}/${badges.size})"
                            } else {
                                "Badges & Rewards (${progress.unlockedBadges.size}/${badges.size})"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    badges.forEach { badge ->
                        val earned = badge.unlocked || badge.id in progress.unlockedBadges
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (earned) Color(0xFF10B981).copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Text(
                                text = if (isAr) badge.titleAr else badge.titleEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (earned) Color(0xFF047857) else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (earned) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Daily Challenge Card
        item {
            GlassCard(
                containerColor = if (dailyDoneToday) {
                    Color(0xFF10B981).copy(alpha = 0.14f)
                } else {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                },
                onClick = { onStartGame(QuranGameType.COMPLETE_VERSE, selectedDifficulty, true) },
                modifier = Modifier.testTag("game_daily_challenge_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (dailyDoneToday) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (dailyDoneToday) Color(0xFF059669) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isAr) "التحدي القرآني اليومي" else "Daily Quran Challenge",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (dailyDoneToday) {
                                    if (isAr) "أتممت تحدي اليوم بنجاح!" else "Completed today!"
                                } else {
                                    if (isAr) "٥ أسئلة سريعة لترسيخ الآيات الموثقة" else "5 quick authentic verse challenges"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = if (isAr) "ابدأ" else "Play",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 5 Game Cards
        items(QuranGameType.entries, key = { it.id }) { game ->
            val best = progress.bestScoresByGame[game.id] ?: 0
            GlassCard(
                onClick = { onStartGame(game, selectedDifficulty, false) },
                modifier = Modifier.testTag("quran_game_${game.id}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.Extension,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isAr) game.titleAr else game.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) game.descAr else game.descEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (best > 0) {
                                Text(
                                    text = if (isAr) "أعلى نتيجة: $best" else "Best score: $best",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF059669),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = if (isAr) "تشغيل اللعبة" else "Start Game",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveQuranGamePlayView(
    round: ActiveGameRound,
    isAr: Boolean,
    onSelectOption: (Int) -> Unit,
    onTapArrangeWord: (Int) -> Unit,
    onUndoArrangeWord: () -> Unit,
    onNextQuestion: () -> Unit,
    onReplay: () -> Unit,
    onClose: () -> Unit
) {
    val progressAnim by animateFloatAsState(
        targetValue = (round.questionIndex + if (round.isFinished || round.isAnswered) 1 else 0) /
            round.totalQuestions.toFloat().coerceAtLeast(1f),
        label = "gameProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close Game")
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isAr) round.gameType.titleAr else round.gameType.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${round.questionIndex + 1} / ${round.totalQuestions}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Stars, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${round.score}", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progressAnim },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )
        }

        if (round.isFinished) {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    QuranStarBadge2D(modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isAr) "أحسنت! اكتملت الجولة" else "Well Done! Round Complete",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isAr) "النتيجة المكتسبة: ${round.score} نقطة" else "Points Earned: ${round.score}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onClose, modifier = Modifier.weight(1f)) {
                            Text(if (isAr) "عودة للألعاب" else "All Games")
                        }
                        Button(onClick = onReplay, modifier = Modifier.weight(1f)) {
                            Text(if (isAr) "جولة جديدة" else "Play Again")
                        }
                    }
                }
            }
        } else {
            GlassCard {
                Text(
                    text = if (isAr) round.promptTitleAr else round.promptTitleEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                if (round.verseDisplayAr.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = round.verseDisplayAr,
                        fontFamily = AmiriFontFamily,
                        fontSize = 24.sp,
                        lineHeight = 40.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (round.gameType == QuranGameType.ARRANGE_WORDS) {
                    // Selected slots
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FlowRow(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (round.arrangeSelectedIndices.isEmpty()) {
                                    Text(
                                        text = if (isAr) "اضغط على الكلمات أدناه بالترتيب..." else "Tap words below in verse order...",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    round.arrangeSelectedIndices.forEach { poolIdx ->
                                        val word = round.arrangePoolWords.firstOrNull { it.index == poolIdx }?.value.orEmpty()
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = word,
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 20.sp,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            round.arrangePoolWords.forEach { entry ->
                                val used = round.arrangeSelectedIndices.contains(entry.index)
                                OutlinedButton(
                                    onClick = { onTapArrangeWord(entry.index) },
                                    enabled = !used && !round.isAnswered
                                ) {
                                    Text(entry.value, fontFamily = AmiriFontFamily, fontSize = 19.sp)
                                }
                            }
                        }
                    }

                    if (!round.isAnswered && round.arrangeSelectedIndices.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(onClick = onUndoArrangeWord) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isAr) "تراجع" else "Undo")
                        }
                    }
                } else {
                    val options = if (isAr) round.optionsAr else round.optionsEn
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        options.forEachIndexed { idx, opt ->
                            val isCorrectOpt = idx == round.correctOptionIndex
                            val containerColor = when {
                                !round.isAnswered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                isCorrectOpt -> Color(0xFF10B981).copy(alpha = 0.22f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = containerColor,
                                border = BorderStroke(
                                    1.dp,
                                    if (round.isAnswered && isCorrectOpt) Color(0xFF059669) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                ),
                                onClick = { if (!round.isAnswered) onSelectOption(idx) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("game_option_$idx")
                            ) {
                                Text(
                                    text = opt,
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = round.isAnswered) {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (round.isLastAnswerCorrect) {
                                Color(0xFF10B981).copy(alpha = 0.16f)
                            } else {
                                Color(0xFFF59E0B).copy(alpha = 0.16f)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (round.isLastAnswerCorrect) {
                                        if (isAr) "إجابة صحيحة! بارك الله فيك" else "Correct! Well done."
                                    } else {
                                        if (isAr) "لنتعلم الصواب:" else "Verified answer:"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    color = if (round.isLastAnswerCorrect) Color(0xFF047857) else Color(0xFFB45309)
                                )
                                Text(
                                    text = if (isAr) round.explanationAr else round.explanationEn,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onNextQuestion,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (round.questionIndex + 1 >= round.totalQuestions) {
                                    if (isAr) "عرض النتيجة" else "Finish Round"
                                } else {
                                    if (isAr) "السؤال التالي" else "Next Question"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuranStarBadge2D(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val accent = MaterialTheme.colorScheme.tertiary
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.44f
        drawCircle(color = primary.copy(alpha = 0.14f), radius = r)
        for (i in 0 until 8) {
            val angle = Math.toRadians(i * 45.0)
            val x2 = cx + (r * 0.85f * cos(angle)).toFloat()
            val y2 = cy + (r * 0.85f * sin(angle)).toFloat()
            drawLine(color = primary, start = Offset(cx, cy), end = Offset(x2, y2), strokeWidth = 2.5f)
        }
        drawCircle(color = accent, radius = r * 0.3f)
    }
}
