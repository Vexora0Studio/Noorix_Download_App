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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WorkspacePremium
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
    onOpenNoorixCenter: () -> Unit = {},
    onOpenHadithSunnah: () -> Unit = {},
    onOpenIslamicLibrary: () -> Unit = {},
    onOpenIslamicAcademy: () -> Unit = {},
    onOpenQuranCoach: () -> Unit = {},
    onOpenQuranExams: () -> Unit = {},
    onOpenVoiceQuranSearch: () -> Unit = {},
    onOpenQuranGoals: () -> Unit = {},
    onOpenMistakeHistory: () -> Unit = {},
    onOpenTajweedCoach: () -> Unit = {}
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
                    "١٠ ألعاب تفاعلية × ٥ مستويات صعوبة وحفظ فوري • أعلى نتيجة: $highestGameScore"
                } else {
                    "10 interactive games × 5 difficulty levels + auto-save • Best: $highestGameScore"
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

        // 8. Hadith & Sunnah Center (v4.0) - strictly after index 7
        item {
            LearningDestinationCard(
                icon = Icons.AutoMirrored.Filled.MenuBook,
                title = if (isAr) "الأحاديث النبوية والكتب الستة" else "Hadith & Six Books Center",
                subtitle = if (isAr) {
                    "حديث اليوم، الكتب الستة الموثقة، درجة الحديث والشرح"
                } else {
                    "Hadith of the Day, Al-Kutub as-Sittah, grading & Sharh commentary"
                },
                badge = if (isAr) "٦ كتب" else "6 Books",
                accent = Color(0xFF059669),
                testTag = "learning_card_hadith_sunnah",
                onClick = onOpenHadithSunnah
            )
        }

        // 9. Islamic Library (v4.0)
        item {
            LearningDestinationCard(
                icon = Icons.Filled.AutoStories,
                title = if (isAr) "المكتبة الإسلامية الموثقة" else "Authentic Islamic Library",
                subtitle = if (isAr) {
                    "١٠ أقسام: السيرة، الأنبياء، الصحابة، الفقه، العقيدة، التفسير والأخلاق"
                } else {
                    "10 categories: Seerah, Prophets, Sahabah, Fiqh, Aqeedah & Ethics"
                },
                badge = if (isAr) "١٠ أقسام" else "10 Topics",
                accent = Color(0xFF2563EB),
                testTag = "learning_card_islamic_library",
                onClick = onOpenIslamicLibrary
            )
        }

        // 10. Noorix Academy (v4.0)
        item {
            LearningDestinationCard(
                icon = Icons.Filled.WorkspacePremium,
                title = if (isAr) "أكاديمية نوريكس للدورات" else "Noorix Islamic Academy",
                subtitle = if (isAr) {
                    "دورات التجويد ومخارج الحروف والصلاة والعقيدة مع اختبارات وشهادة إتمام"
                } else {
                    "Tajweed, Makharij, Salah & Aqeedah courses with quizzes & completion certificate"
                },
                badge = if (isAr) "أكاديمية" else "Courses",
                accent = Color(0xFFC59632),
                testTag = "learning_card_islamic_academy",
                onClick = onOpenIslamicAcademy
            )
        }

        // 11. V5.0 AI Quran Recitation & Smart Hifz Coach
        item {
            LearningDestinationCard(
                icon = Icons.Filled.GraphicEq,
                title = if (isAr) "مدرب التلاوة والحفظ الذكي v5.0" else "AI Quran Coach v5.0",
                subtitle = if (isAr) {
                    "تتبع حي بالذكاء، تلوين الكلمات، إخفاء الكلمات/الآيات، وكشف التسميع بالصوت"
                } else {
                    "Live Arabic tracking, color feedback, Smart Hifz & word auto-reveal"
                },
                badge = "v5.0",
                accent = Color(0xFF0284C7),
                testTag = "learning_card_quran_coach",
                onClick = onOpenQuranCoach
            )
        }

        // 12. V5.0 Memorization Examinations (7 Modes)
        item {
            LearningDestinationCard(
                icon = Icons.Filled.Quiz,
                title = if (isAr) "اختبارات الحفظ الشاملة" else "Memorization Exams",
                subtitle = if (isAr) {
                    "٧ أنماط اختبار (آية عشوائية، سورة، جزء، مراجعة، أكمل من هنا، نطاق مخصص)"
                } else {
                    "7 exam modes (Random Ayah, Surah, Juz, Revision, Continuation & Range)"
                },
                badge = if (isAr) "٧ أوضاع" else "7 Modes",
                accent = Color(0xFF059669),
                testTag = "learning_card_quran_exams",
                onClick = onOpenQuranExams
            )
        }

        // 13. V5.0 Voice Quran Search
        item {
            LearningDestinationCard(
                icon = Icons.Filled.Search,
                title = if (isAr) "البحث الصوتي في القرآن" else "Voice Quran Search",
                subtitle = if (isAr) {
                    "اتلُ أي عبارة للوصول الفوري إلى السورة والآية في المصحف أو المدرب"
                } else {
                    "Speak or type a Quran phrase to jump straight to matching Ayahs"
                },
                badge = if (isAr) "بحث ذكي" else "Search",
                accent = Color(0xFF0EA5E9),
                testTag = "learning_card_voice_search",
                onClick = onOpenVoiceQuranSearch
            )
        }

        // 14. V5.0 Smart Goals & Quran Analytics
        item {
            LearningDestinationCard(
                icon = Icons.Filled.TrendingUp,
                title = if (isAr) "أهداف الحفظ والإحصائيات" else "Hifz Goals & Analytics",
                subtitle = if (isAr) {
                    "لوحة التقدم، الكلمات المتكرر نسيانها، الخطط المخصصة، وخطة Gemini للمراجعة"
                } else {
                    "Progress metrics, missed words tracker, custom plans & AI schedule"
                },
                badge = if (isAr) "تحليلات" else "Analytics",
                accent = Color(0xFF2563EB),
                testTag = "learning_card_quran_goals",
                onClick = onOpenQuranGoals
            )
        }

        // 15. V5.0 Mistake History
        item {
            LearningDestinationCard(
                icon = Icons.Filled.History,
                title = if (isAr) "سجل أخطاء التلاوة" else "Recitation Mistake History",
                subtitle = if (isAr) {
                    "مراجعة الكلمات الناقصة والمستبدلة والتدريب المباشر على الآيات"
                } else {
                    "Review missed/replaced words with direct targeted Ayah practice"
                },
                badge = if (isAr) "مراجعة" else "Review",
                accent = Color(0xFFD97706),
                testTag = "learning_card_mistake_history",
                onClick = onOpenMistakeHistory
            )
        }

        // 16. V5.0 Separate Educational Tajweed Module
        item {
            LearningDestinationCard(
                icon = Icons.Filled.RecordVoiceOver,
                title = if (isAr) "معلّم التجويد الإرشادي" else "Educational Tajweed Coach",
                subtitle = if (isAr) {
                    "أحكام القلقلة والغنة والمدود مع الاستماع للقارئ وشرح Gemini الإرشادي"
                } else {
                    "Educational Tajweed cues, reciter audio & opt-in Gemini study guide"
                },
                badge = if (isAr) "تجويد" else "Tajweed",
                accent = Color(0xFF0D9488),
                testTag = "learning_card_tajweed_coach",
                onClick = onOpenTajweedCoach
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
