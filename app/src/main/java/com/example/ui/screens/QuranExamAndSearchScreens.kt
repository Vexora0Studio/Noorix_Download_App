package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.AppLanguage
import com.example.data.model.SurahSummary
import com.example.data.model.UserPreferences
import com.example.qurancoach.LiveSpeechState
import com.example.qurancoach.LiveSpeechStatus
import com.example.qurancoach.QuranExamResult
import com.example.qurancoach.QuranExamSession
import com.example.qurancoach.QuranExamType
import com.example.qurancoach.VoiceSearchUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CoachCorrectGreen
import com.example.ui.theme.CoachCurrentBlue
import com.example.ui.theme.CoachMistakeRed
import com.example.ui.theme.CoachUncertainOrange
import kotlin.math.roundToInt

@Composable
fun QuranExamsScreen(
    preferences: UserPreferences,
    availableSurahs: List<SurahSummary>,
    activeExam: QuranExamSession?,
    lastResult: QuranExamResult?,
    examHistory: List<QuranExamResult>,
    onStartExam: (QuranExamType, Int, Int, Int, Int) -> Unit,
    onSubmitExamResponse: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    var selectedSurahNum by remember { mutableIntStateOf(availableSurahs.firstOrNull()?.number ?: 112) }
    var selectedJuz by remember { mutableIntStateOf(30) }
    var customStart by remember { mutableIntStateOf(1) }
    var customEnd by remember { mutableIntStateOf(4) }
    var responseInput by remember(activeExam?.id) { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quran_exams_screen"),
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
                            .testTag("exam_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isAr) "رجوع" else "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            text = if (isAr) "اختبارات الحفظ والمراجعة (٧ أنواع)" else "Memorization Exams (7 Modes)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "تقارير دقة الكلمات وتوصيات المراجعة الفورية" else "Detailed word scoring & revision insights",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Exam Parameter Pickers (Surah, Juz, Custom Range)
        item {
            GlassCard {
                Text(
                    text = if (isAr) "إعدادات الاختبار (السورة / الجزء / النطاق)" else "Exam Scope (Surah / Juz / Range)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableSurahs, key = { it.number }) { s ->
                        FilterChip(
                            selected = selectedSurahNum == s.number,
                            onClick = {
                                selectedSurahNum = s.number
                                customStart = 1
                                customEnd = s.numberOfAyahs.coerceAtMost(5)
                            },
                            label = { Text("${s.number}. ${if (isAr) s.arabicName else s.englishName}") }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            IconButton(onClick = { if (selectedJuz > 1) selectedJuz-- }) { Text("-") }
                            Text(if (isAr) "جزء $selectedJuz" else "Juz $selectedJuz")
                            IconButton(onClick = { if (selectedJuz < 30) selectedJuz++ }) { Text("+") }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            IconButton(onClick = { if (customEnd > customStart) customEnd-- }) { Text("-") }
                            Text(if (isAr) "آيات $customStart–$customEnd" else "Ayahs $customStart–$customEnd")
                            IconButton(onClick = { customEnd++ }) { Text("+") }
                        }
                    }
                }
            }
        }

        // 7 Exam Type Cards
        items(QuranExamType.entries, key = { it.name }) { examType ->
            GlassCard(
                onClick = { onStartExam(examType, selectedSurahNum, selectedJuz, customStart, customEnd) },
                modifier = Modifier.testTag("exam_type_${examType.name}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) examType.titleAr else examType.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) examType.descriptionAr else examType.descriptionEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Active Exam Session Card
        if (activeExam != null) {
            item {
                GlassCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    modifier = Modifier.testTag("active_exam_card")
                ) {
                    Text(
                        text = if (isAr) {
                            "${activeExam.examType.titleAr} • ${activeExam.surahArabicName} (${activeExam.startAyah}–${activeExam.endAyah})"
                        } else {
                            "${activeExam.examType.titleEn} • ${activeExam.surahEnglishName} (${activeExam.startAyah}–${activeExam.endAyah})"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (activeExam.promptAyahText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isAr) "أكمل من بعد هذه الآية (${activeExam.promptAyahNumber}):" else "Continue after Ayah ${activeExam.promptAyahNumber}:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CoachCurrentBlue
                                )
                                Text(
                                    text = activeExam.promptAyahText,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 21.sp,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = responseInput,
                        onValueChange = { responseInput = it },
                        label = { Text(if (isAr) "اكتب أو ألصق التسميع لتقييم الاختبار" else "Enter recited Arabic verses for grading") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exam_response_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            if (responseInput.isNotBlank()) onSubmitExamResponse(responseInput)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exam_submit_btn")
                    ) {
                        Text(if (isAr) "تصحيح الاختبار وعرض التقرير" else "Grade Exam & View Report")
                    }
                }
            }
        }

        // Post-Test Report
        if (lastResult != null) {
            item {
                GlassCard(
                    borderColor = CoachCorrectGreen,
                    modifier = Modifier.testTag("exam_result_card")
                ) {
                    Text(
                        text = if (isAr) "تقرير نتيجة الاختبار: ${lastResult.accuracyPct}%" else "Exam Result Report: ${lastResult.accuracyPct}%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (lastResult.accuracyPct >= 75) CoachCorrectGreen else CoachMistakeRed
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isAr) {
                            "كلمات صحيحة: ${lastResult.correctWords} • أخطاء: ${lastResult.incorrectWords} • مفقودة: ${lastResult.missingWords} • غير مؤكدة: ${lastResult.uncertainWords} • المدة: ${lastResult.durationSeconds}ث"
                        } else {
                            "Correct: ${lastResult.correctWords} • Incorrect: ${lastResult.incorrectWords} • Missing: ${lastResult.missingWords} • Uncertain: ${lastResult.uncertainWords} • Time: ${lastResult.durationSeconds}s"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (isAr) lastResult.recommendedRevisionAr else lastResult.recommendedRevisionEn,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (examHistory.isNotEmpty()) {
            item {
                Text(
                    text = if (isAr) "الاختبارات السابقة (${examHistory.size})" else "Recent Exam History (${examHistory.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(examHistory.take(10), key = { it.id }) { res ->
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) "${res.examType.titleAr} • ${res.surahArabicName}" else "${res.examType.titleEn} • ${res.surahEnglishName}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) "الآيات ${res.startAyah}–${res.endAyah}" else "Ayahs ${res.startAyah}–${res.endAyah}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${res.accuracyPct}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (res.accuracyPct >= 75) CoachCorrectGreen else CoachUncertainOrange
                        )
                    }
                }
            }
        }

        item { VexoraFooter(isArabic = isAr) }
    }
}

@Composable
fun VoiceQuranSearchScreen(
    preferences: UserPreferences,
    searchState: VoiceSearchUiState,
    speechState: LiveSpeechState,
    onQueryChange: (String) -> Unit,
    onStartVoiceSearch: () -> Unit,
    onStopVoiceSearch: () -> Unit,
    onOpenInReader: (Int) -> Unit,
    onPracticeInCoach: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val isAr = preferences.language == AppLanguage.ARABIC
    var query by remember(searchState.query) { mutableStateOf(searchState.query) }

    val voicePermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartVoiceSearch()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("voice_quran_search_screen"),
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
                            .testTag("voice_search_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isAr) "رجوع" else "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            text = if (isAr) "البحث الصوتي في القرآن" else "Voice Quran Search",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "اتلُ جزءاً من أي آية للانتقال إلى السورة والموضع فوراً" else "Recite or type any phrase to jump to matching Ayahs",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        item {
            GlassCard {
                val isListening = speechState.status == LiveSpeechStatus.LISTENING
                Button(
                    onClick = {
                        if (isListening) {
                            onStopVoiceSearch()
                        } else {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) onStartVoiceSearch()
                            else voicePermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voice_search_mic_btn")
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.GraphicEq else Icons.Default.Mic,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isListening) (if (isAr) "جاري الاستماع... اضغط للإيقاف" else "Listening... Tap to Stop")
                        else (if (isAr) "ابحث بتلاوة جزء من الآية" else "Speak a Quranic Phrase")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text(if (isAr) "أو اكتب كلمات من الآية..." else "Or type Arabic words...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("voice_search_input")
                    )
                    Button(
                        onClick = { onQueryChange(query) },
                        modifier = Modifier.testTag("voice_search_submit_btn")
                    ) {
                        Text(if (isAr) "بحث" else "Find")
                    }
                }

                if (speechState.statusNote != null || searchState.statusMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = searchState.statusMessage ?: speechState.statusNote.orEmpty(),
                        style = MaterialTheme.typography.labelMedium,
                        color = CoachUncertainOrange
                    )
                }
            }
        }

        if (searchState.isSearching) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator()
                }
            }
        } else {
            itemsIndexed(searchState.matches, key = { idx, m -> "${m.surahNumber}:${m.ayahNumber}_$idx" }) { idx, match ->
                GlassCard(modifier = Modifier.testTag("voice_search_result_$idx")) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) {
                                "${match.surahArabicName} • آية ${match.ayahNumber}"
                            } else {
                                "${match.surahEnglishName} • Ayah ${match.ayahNumber}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CoachCorrectGreen.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${(match.confidenceScore * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CoachCorrectGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = match.ayahArabicText,
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenInReader(match.surahNumber) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("voice_search_open_reader_$idx")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAr) "فتح في المصحف" else "Open Reader")
                        }
                        Button(
                            onClick = { onPracticeInCoach(match.surahNumber, match.ayahNumber) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("voice_search_practice_$idx")
                        ) {
                            Text(if (isAr) "تدريب مع المدرب" else "Practice Coach")
                        }
                    }
                }
            }
        }

        item { VexoraFooter(isArabic = isAr) }
    }
}
