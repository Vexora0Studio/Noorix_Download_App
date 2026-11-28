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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WaterDrop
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
import com.example.data.model.UserPreferences
import com.example.data.repository.MemorizationProgressState
import com.example.data.repository.QuranGamesProgressState
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter

@Composable
fun LearningHubScreen(
    preferences: UserPreferences,
    memoProgress: MemorizationProgressState,
    gamesProgress: QuranGamesProgressState,
    onOpenLearnWudu: () -> Unit,
    onOpenLearnSalah: () -> Unit,
    onOpenMemorization: () -> Unit,
    onOpenHideWords: () -> Unit,
    onOpenVoiceRecitation: () -> Unit,
    onOpenQuranGames: () -> Unit,
    onOpenNoorixCenter: () -> Unit = {}
) {
    val isAr = preferences.language == AppLanguage.ARABIC

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("learning_hub_list"),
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
                            text = if (isAr) "قسم التعلم والحفظ" else "Learning & Memorization",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) {
                                "شاشة مستقلة لكل مهارة: الوضوء، الصلاة، الحفظ، إخفاء الكلمات، التسميع والألعاب"
                            } else {
                                "Dedicated screens for Wudu, Salah, Hifz, Hide Words, Voice & 2D Games"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${gamesProgress.totalPoints}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = if (isAr) "Lv.${gamesProgress.xpLevel} نقطة" else "Lv.${gamesProgress.xpLevel} Pts",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }

        // 1. Learn Wudu
        item {
            LearningDestinationCard(
                icon = Icons.Filled.WaterDrop,
                title = if (isAr) "تعليم الوضوء" else "Learn Wudu",
                subtitle = if (isAr) {
                    "٩ خطوات مصوّرة بالفرائض والسنن والنطق الصوتي"
                } else {
                    "9 illustrated steps with obligatory & Sunnah audio guide"
                },
                badge = if (isAr) "٩ خطوات" else "9 Steps",
                accent = Color(0xFF0284C7),
                testTag = "learning_card_wudu",
                onClick = onOpenLearnWudu
            )
        }

        // 2. Learn Salah
        item {
            LearningDestinationCard(
                icon = Icons.Filled.Mosque,
                title = if (isAr) "تعليم الصلاة" else "Learn Salah",
                subtitle = if (isAr) {
                    "صفة الصلاة بالصور التوضيحية وجدول الركعات الخمس"
                } else {
                    "Posture illustrations, recitations & daily Rak'ahs guide"
                },
                badge = if (isAr) "٨ أركان" else "8 Steps",
                accent = Color(0xFF0369A1),
                testTag = "learning_card_salah",
                onClick = onOpenLearnSalah
            )
        }

        // 3. Quran Memorization
        item {
            LearningDestinationCard(
                icon = Icons.Filled.BookmarkAdded,
                title = if (isAr) "حفظ القرآن" else "Quran Memorization",
                subtitle = if (isAr) {
                    "اختيار السورة ونطاق الآيات ومتابعة جلسات الحفظ (${memoProgress.completedExercisesCount} مكتملة)"
                } else {
                    "Surah & Ayah range planner and complete Hifz studio (${memoProgress.completedExercisesCount} done)"
                },
                badge = "${memoProgress.completedExercisesCount}",
                accent = Color(0xFF059669),
                testTag = "learning_card_memorization",
                onClick = onOpenMemorization
            )
        }

        // 4. Hide Missing Quran Words
        item {
            LearningDestinationCard(
                icon = Icons.Filled.VisibilityOff,
                title = if (isAr) "إخفاء الكلمات القرآنية" else "Hide Missing Quran Words",
                subtitle = if (isAr) {
                    "تدريب تفاعلي لإخفاء الكلمات (٢٥٪ / ٥٠٪ / ٧٥٪) أو باللمس"
                } else {
                    "Interactive blank-word recall with 25% / 50% / 75% or tap-to-hide"
                },
                badge = if (isAr) "اختبار الحفظ" else "Practice",
                accent = Color(0xFF2563EB),
                testTag = "learning_card_hide_words",
                onClick = onOpenHideWords
            )
        }

        // 5. Voice Recitation
        item {
            LearningDestinationCard(
                icon = Icons.Filled.Mic,
                title = if (isAr) "التسميع الصوتي" else "Voice Recitation",
                subtitle = if (isAr) {
                    "تسجيل محلي خاص على جهازك + مقارنة الكلمات وتقييم التلاوة"
                } else {
                    "Device-private recording, replay, Arabic speech match & self-check"
                },
                badge = if (isAr) "خاص محلياً" else "Private",
                accent = Color(0xFF0D9488),
                testTag = "learning_card_voice_recitation",
                onClick = onOpenVoiceRecitation
            )
        }

        // 6. Quran & Islamic 2D Educational Games
        item {
            val highestGameScore = gamesProgress.bestScoresByGame.values.maxOrNull() ?: 0
            LearningDestinationCard(
                icon = Icons.Filled.Extension,
                title = if (isAr) "ألعاب القرآن والتحديات الإسلامية" else "Quran & Islamic 2D Games",
                subtitle = if (isAr) {
                    "٦ ألعاب تفاعلية × ٥ مستويات صعوبة وحفظ فوري • أعلى نتيجة: $highestGameScore"
                } else {
                    "6 interactive games × 5 difficulty levels + auto-save • Best: $highestGameScore"
                },
                badge = if (isAr) "٥ مستويات" else "5 Levels",
                accent = Color(0xFFD97706),
                testTag = "learning_card_quran_games",
                onClick = onOpenQuranGames
            )
        }

        // 7. Noorix Center Badges & XP
        item {
            LearningDestinationCard(
                icon = Icons.Filled.EmojiEvents,
                title = if (isAr) "الأوسمة ومستويات الإنجاز" else "Badges & Achievement Levels",
                subtitle = if (isAr) {
                    "المستوى ${gamesProgress.xpLevel} • ${gamesProgress.unlockedBadges.size} وسام مفتوح في مركز Noorix"
                } else {
                    "XP Level ${gamesProgress.xpLevel} • ${gamesProgress.unlockedBadges.size} badges unlocked in Noorix Center"
                },
                badge = "Lv.${gamesProgress.xpLevel}",
                accent = Color(0xFF0284C7),
                testTag = "learning_card_noorix_center",
                onClick = onOpenNoorixCenter
            )
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}

@Composable
private fun LearningDestinationCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    GlassCard(
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = accent.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
