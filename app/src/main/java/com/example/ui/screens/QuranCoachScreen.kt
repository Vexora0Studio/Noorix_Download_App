package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.model.AppLanguage
import com.example.data.model.SurahSummary
import com.example.data.model.UserPreferences
import com.example.qurancoach.CoachHidePreset
import com.example.qurancoach.LiveCoachUiState
import com.example.qurancoach.LiveSpeechState
import com.example.qurancoach.LiveSpeechStatus
import com.example.qurancoach.QuranAiRecognitionEngine
import com.example.qurancoach.QuranPrivacyConsentState
import com.example.qurancoach.RecitedWordState
import com.example.qurancoach.SmartHideMode
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CoachCorrectGreen
import com.example.ui.theme.CoachCurrentBlue
import com.example.ui.theme.CoachMistakeRed
import com.example.ui.theme.CoachUncertainOrange
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuranCoachScreen(
    preferences: UserPreferences,
    liveState: LiveCoachUiState,
    speechState: LiveSpeechState,
    privacyConsent: QuranPrivacyConsentState,
    recordingState: PrivateRecordingUiState,
    onSelectSurah: (Int) -> Unit,
    onSetAyahRange: (Int, Int) -> Unit,
    onStartLiveTracking: () -> Unit,
    onPauseLiveTracking: () -> Unit,
    onResumeLiveTracking: () -> Unit,
    onStopAndSaveSession: (String?) -> Unit,
    onStartPrivateRecording: () -> Unit,
    onStopPrivateRecording: () -> Unit,
    onSubmitManualTranscript: (String) -> Unit,
    onSetConfidenceThreshold: (Float) -> Unit,
    onToggleSmartMemorization: (Boolean) -> Unit,
    onSetHideMode: (SmartHideMode) -> Unit,
    onSetHidePercentage: (Float) -> Unit,
    onToggleManualHideToken: (Int) -> Unit,
    onRevealHint: (Int) -> Unit,
    onRevealNextWord: () -> Unit,
    onRevealNextAyah: () -> Unit,
    onRevealAll: () -> Unit,
    onReshuffleHidden: () -> Unit,
    onMarkRangeMemorized: (SurahSummary, Int, Int) -> Unit,
    onToggleAudioConsent: (Boolean) -> Unit,
    onToggleAiCoachConsent: (Boolean) -> Unit,
    onOpenExams: () -> Unit,
    onOpenVoiceSearch: () -> Unit,
    onOpenGoals: () -> Unit,
    onOpenMistakeHistory: () -> Unit,
    onOpenTajweedCoach: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val isAr = preferences.language == AppLanguage.ARABIC
    var manualInput by remember { mutableStateOf("") }
    var permissionDeniedNote by remember { mutableStateOf<String?>(null) }

    val startTrackingWithConsentAudio: () -> Unit = {
        onStartLiveTracking()
        if (privacyConsent.saveMistakeAudioConsent && !recordingState.isRecording) {
            onStartPrivateRecording()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNote = null
            startTrackingWithConsentAudio()
        } else {
            permissionDeniedNote = if (isAr) {
                "يرجى منح إذن الميكروفون للاستماع المباشر، أو استخدم حقل الإدخال النصي أدناه."
            } else {
                "Grant Microphone permission for live tracking, or use text practice below."
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quran_coach_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        item {
            GlassCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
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
                                .testTag("coach_back_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isAr) "رجوع" else "Back",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column {
                            Text(
                                text = if (isAr) "مدرب القرآن الذكي v5.0" else "NOORIX AI Quran Coach v5.0",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) {
                                    "تتبع فوري للتلاوة + حفظ ذكي وتصحيح موثوق"
                                } else {
                                    "Live recitation tracking, Smart Hifz & confidence alignment"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = "${liveState.alignment.accuracyPct}%",
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Quick Module Shortcuts Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = false,
                        onClick = onOpenExams,
                        leadingIcon = { Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (isAr) "الاختبارات (٧)" else "Exams (7)") },
                        modifier = Modifier.testTag("coach_nav_exams")
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = onOpenVoiceSearch,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (isAr) "بحث بالصوت" else "Voice Search") },
                        modifier = Modifier.testTag("coach_nav_voice_search")
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = onOpenGoals,
                        leadingIcon = { Icon(Icons.Default.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (isAr) "الأهداف والإحصاء" else "Goals & Stats") },
                        modifier = Modifier.testTag("coach_nav_goals")
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = onOpenMistakeHistory,
                        leadingIcon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (isAr) "سجل الأخطاء" else "Mistakes") },
                        modifier = Modifier.testTag("coach_nav_mistakes")
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = onOpenTajweedCoach,
                        leadingIcon = { Icon(Icons.Default.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (isAr) "التجويد" else "Tajweed") },
                        modifier = Modifier.testTag("coach_nav_tajweed")
                    )
                }
            }
        }

        // Surah & Ayah Range Selector + Auto-detect banner
        item {
            GlassCard {
                Text(
                    text = if (isAr) "السورة ونطاق التدريب" else "Surah & Practice Range",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(liveState.availableSurahs, key = { it.number }) { s ->
                        FilterChip(
                            selected = s.number == liveState.activeSurah.summary.number,
                            onClick = { onSelectSurah(s.number) },
                            label = { Text("${s.number}. ${if (isAr) s.arabicName else s.englishName}") },
                            modifier = Modifier.testTag("coach_surah_chip_${s.number}")
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                val maxAyah = liveState.activeSurah.ayahs.size.coerceAtLeast(1)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            IconButton(onClick = { onSetAyahRange(liveState.startAyah - 1, liveState.endAyah) }) { Text("-") }
                            Text(if (isAr) "من آية ${liveState.startAyah}" else "From ${liveState.startAyah}")
                            IconButton(onClick = { onSetAyahRange(liveState.startAyah + 1, liveState.endAyah) }) { Text("+") }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            IconButton(onClick = { onSetAyahRange(liveState.startAyah, liveState.endAyah - 1) }) { Text("-") }
                            Text(if (isAr) "إلى ${liveState.endAyah}/$maxAyah" else "To ${liveState.endAyah}/$maxAyah")
                            IconButton(onClick = { onSetAyahRange(liveState.startAyah, liveState.endAyah + 1) }) { Text("+") }
                        }
                    }
                }
                liveState.autoDetectedMatch?.let { detected ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isAr) {
                            "تم التعرف التلقائي على سورة ${detected.surahArabicName} آية ${detected.ayahNumber}"
                        } else {
                            "Auto-detected: ${detected.surahEnglishName} Ayah ${detected.ayahNumber}"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = CoachCurrentBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Live Microphone Tracking & Controls
        item {
            val isListening = speechState.status == LiveSpeechStatus.LISTENING
            val isPaused = speechState.status == LiveSpeechStatus.PAUSED
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = if (isAr) "حالة الميكروفون" else "Mic status",
                            tint = if (isListening) CoachCorrectGreen else MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = when (speechState.status) {
                                    LiveSpeechStatus.LISTENING -> if (isAr) "جاري الاستماع للتلاوة..." else "Listening Live..."
                                    LiveSpeechStatus.PAUSED -> if (isAr) "متوقف مؤقتاً (${liveState.elapsedSeconds} ث)" else "Paused (${liveState.elapsedSeconds}s)"
                                    LiveSpeechStatus.UNAVAILABLE -> if (isAr) "الإدخال اليدوي نشط" else "Manual Check Ready"
                                    LiveSpeechStatus.IDLE -> if (isAr) "جاهز للتتبع الصوتي" else "Ready to Track"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) "العربية الفصحى / القرآن الكريم" else "Arabic Continuous Recognition",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isListening) CoachMistakeRed.copy(alpha = 0.14f) else MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = if (isListening) "MIC ON • ${liveState.elapsedSeconds}s" else "${liveState.elapsedSeconds}s",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isListening) CoachMistakeRed else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (isListening) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { speechState.liveMicLevelRms.coerceIn(0.05f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (isListening || isPaused) {
                                if (recordingState.isRecording) onStopPrivateRecording()
                                onStopAndSaveSession(recordingState.currentFilePath)
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) startTrackingWithConsentAudio()
                                else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isListening || isPaused) CoachMistakeRed else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("coach_mic_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isListening || isPaused) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (isListening || isPaused) (if (isAr) "إيقاف وحفظ" else "Stop & Save")
                            else (if (isAr) "بدء التلاوة" else "Start Live")
                        )
                    }

                    if (isListening || isPaused) {
                        OutlinedButton(
                            onClick = { if (isPaused) onResumeLiveTracking() else onPauseLiveTracking() },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("coach_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isPaused) (if (isAr) "استئناف" else "Resume") else (if (isAr) "إيقاف مؤقت" else "Pause"))
                        }
                    }
                }

                if (speechState.statusNote != null || permissionDeniedNote != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = permissionDeniedNote ?: speechState.statusNote.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CoachUncertainOrange
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = manualInput,
                        onValueChange = { manualInput = it },
                        label = { Text(if (isAr) "تحقق من تلاوتك كتابياً أو صوتياً" else "Submit / verify Arabic recitation phrase") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("coach_transcript_input")
                    )
                    Button(
                        onClick = {
                            if (manualInput.isNotBlank()) {
                                onSubmitManualTranscript(manualInput)
                            }
                        },
                        modifier = Modifier.testTag("coach_submit_transcript_button")
                    ) {
                        Text(if (isAr) "فحص" else "Check")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isAr) {
                        "عتبة الثقة لتأكيد الخطأ (${(liveState.confidenceThreshold * 100).roundToInt()}%) — الكلمات الأقل ثقة تظهر بالبرتقالي"
                    } else {
                        "Mistake confidence threshold (${(liveState.confidenceThreshold * 100).roundToInt()}%) — low certainty stays orange"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = liveState.confidenceThreshold,
                    onValueChange = onSetConfidenceThreshold,
                    valueRange = 0.45f..0.85f,
                    modifier = Modifier.testTag("coach_confidence_slider")
                )
            }
        }

        // Smart Memorization Controls Card
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "وضع الحفظ الذكي" else "Smart Memorization Mode",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "تُكشف الكلمة تلقائياً عند نطقها الصحيح" else "Spoken matches reveal hidden words automatically",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = liveState.smartMemorizationMode,
                        onCheckedChange = onToggleSmartMemorization,
                        modifier = Modifier.testTag("coach_smart_hifz_switch")
                    )
                }

                if (liveState.smartMemorizationMode) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SmartHideMode.entries) { mode ->
                            FilterChip(
                                selected = liveState.hideMode == mode,
                                onClick = { onSetHideMode(mode) },
                                label = { Text(if (isAr) mode.titleAr else mode.titleEn) },
                                modifier = Modifier.testTag("coach_hide_mode_${mode.name}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CoachHidePreset.entries) { preset ->
                            FilterChip(
                                selected = kotlin.math.abs(liveState.hidePercentage - preset.fraction) < 0.05f,
                                onClick = { onSetHidePercentage(preset.fraction) },
                                label = { Text(if (isAr) preset.titleAr else preset.titleEn) }
                            )
                        }
                    }

                    Text(
                        text = if (isAr) "نسبة الإخفاء: ${(liveState.hidePercentage * 100).roundToInt()}%" else "Hide Level: ${(liveState.hidePercentage * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = liveState.hidePercentage,
                        onValueChange = onSetHidePercentage,
                        valueRange = 0f..1f,
                        modifier = Modifier.testTag("coach_hide_percent_slider")
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRevealNextWord,
                            modifier = Modifier.testTag("coach_reveal_next_word_btn")
                        ) {
                            Text(if (isAr) "كشف الكلمة التالية" else "Next Word")
                        }
                        OutlinedButton(
                            onClick = onRevealNextAyah,
                            modifier = Modifier.testTag("coach_reveal_next_ayah_btn")
                        ) {
                            Text(if (isAr) "كشف الآية التالية" else "Next Ayah")
                        }
                        OutlinedButton(
                            onClick = onRevealAll,
                            modifier = Modifier.testTag("coach_reveal_all_btn")
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAr) "إظهار الكل" else "Show All")
                        }
                        OutlinedButton(
                            onClick = onReshuffleHidden,
                            modifier = Modifier.testTag("coach_reshuffle_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAr) "إعادة التوزيع" else "Reshuffle")
                        }
                    }
                }
            }
        }

        // Color-Coded Live Mushaf Alignment & Word Legend
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) {
                            "${liveState.activeSurah.summary.arabicName} (${liveState.startAyah}–${liveState.endAyah})"
                        } else {
                            "${liveState.activeSurah.summary.englishName} (${liveState.startAyah}–${liveState.endAyah})"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = {
                            onMarkRangeMemorized(
                                liveState.activeSurah.summary,
                                liveState.startAyah,
                                liveState.endAyah
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("coach_mark_memorized_btn")
                    ) {
                        Icon(Icons.Default.BookmarkAdded, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "تم الحفظ" else "Mark Hifz", style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CoachLegendBadge(if (isAr) "صحيح" else "Correct", CoachCorrectGreen)
                    CoachLegendBadge(if (isAr) "الحالي" else "Active", CoachCurrentBlue)
                    CoachLegendBadge(if (isAr) "خطأ مؤكد" else "Mistake", CoachMistakeRed)
                    CoachLegendBadge(if (isAr) "غير مؤكد" else "Uncertain", CoachUncertainOrange)
                }

                Spacer(modifier = Modifier.height(12.dp))
                if (liveState.isLoadingSurah) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                } else {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("coach_words_flow"),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            liveState.alignment.evaluations.forEach { eval ->
                                val idx = eval.token.globalIndex
                                val isHidden = liveState.smartMemorizationMode &&
                                    idx in liveState.hiddenTokenIndices &&
                                    idx !in liveState.revealedTokenIndices
                                val showHint = idx in liveState.hintTokenIndices
                                val wordColor = when (eval.state) {
                                    RecitedWordState.CORRECT -> CoachCorrectGreen
                                    RecitedWordState.ACTIVE_CURRENT -> CoachCurrentBlue
                                    RecitedWordState.CONFIRMED_MISTAKE -> CoachMistakeRed
                                    RecitedWordState.UNCERTAIN -> CoachUncertainOrange
                                    RecitedWordState.PENDING -> MaterialTheme.colorScheme.onSurface
                                }
                                val bgColor = when {
                                    isHidden -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                    eval.state == RecitedWordState.PENDING -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    else -> wordColor.copy(alpha = 0.14f)
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = bgColor,
                                    border = BorderStroke(
                                        width = if (eval.state == RecitedWordState.ACTIVE_CURRENT) 1.5.dp else 1.dp,
                                        color = if (eval.state == RecitedWordState.PENDING && !isHidden) {
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                        } else {
                                            wordColor
                                        }
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            if (liveState.hideMode == SmartHideMode.TAP_TO_HIDE) {
                                                onToggleManualHideToken(idx)
                                            } else if (isHidden) {
                                                if (!showHint) onRevealHint(idx)
                                                else onToggleManualHideToken(idx)
                                            }
                                        }
                                        .testTag("coach_word_$idx")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        val displayText = when {
                                            isHidden && showHint -> QuranAiRecognitionEngine.firstLetterHint(eval.token.arabicWord)
                                            isHidden -> "____"
                                            else -> eval.token.arabicWord
                                        }
                                        Text(
                                            text = displayText,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 22.sp,
                                            fontWeight = if (eval.state != RecitedWordState.PENDING) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isHidden) MaterialTheme.colorScheme.primary else wordColor,
                                            textAlign = TextAlign.Center
                                        )
                                        eval.mistakeType?.let { mType ->
                                            Text(
                                                text = if (isAr) mType.titleAr else mType.titleEn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CoachMistakeRed
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                liveState.statusMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = CoachCorrectGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(msg, style = MaterialTheme.typography.labelMedium, color = CoachCorrectGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Privacy & Explicit Consent Controls
        item {
            GlassCard {
                Text(
                    text = if (isAr) "الخصوصية والموافقات الصريحة" else "Privacy & Explicit Consents",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) "حفظ مقطع الصوت محلياً عند وجود خطأ" else "Save local audio when mistake is logged",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = privacyConsent.saveMistakeAudioConsent,
                        onCheckedChange = onToggleAudioConsent,
                        modifier = Modifier.testTag("coach_consent_audio_switch")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) "مشاركة ملخص الأداء مع مدرب Gemini التعليمي" else "Allow sending study context to Gemini Coach",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = privacyConsent.allowAiCoachContextConsent,
                        onCheckedChange = onToggleAiCoachConsent,
                        modifier = Modifier.testTag("coach_consent_ai_switch")
                    )
                }
            }
        }

        item { VexoraFooter(isArabic = isAr) }
    }
}

@Composable
private fun CoachLegendBadge(label: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
