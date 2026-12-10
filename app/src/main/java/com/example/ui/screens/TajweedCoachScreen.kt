package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.rounded.AutoAwesome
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.SurahDetail
import com.example.data.model.SurahSummary
import com.example.data.model.UserPreferences
import com.example.qurancoach.QuranPrivacyConsentState
import com.example.qurancoach.TajweedCoachUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CoachUncertainOrange

@Composable
fun TajweedCoachScreen(
    preferences: UserPreferences,
    availableSurahs: List<SurahSummary>,
    tajweedState: TajweedCoachUiState,
    privacyConsent: QuranPrivacyConsentState,
    onSelectSurahAyah: (Int, Int) -> Unit,
    onPlayReciterAyah: (SurahDetail, Int) -> Unit,
    onToggleAiConsent: (Boolean) -> Unit,
    onRequestAiTajweedExplanation: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    val activeSurah = tajweedState.selectedSurah
    val activeAyahIdx = (tajweedState.selectedAyahNumber - 1).coerceIn(0, (activeSurah.ayahs.size - 1).coerceAtLeast(0))
    val activeAyah = activeSurah.ayahs.getOrNull(activeAyahIdx)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("tajweed_coach_screen"),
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
                            .testTag("tajweed_back_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isAr) "رجوع" else "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column {
                        Text(
                            text = if (isAr) "معلّم التجويد الإرشادي" else "Educational Tajweed Coach",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "تحليل قواعد التجويد وملاحظات التعلم منفصلة عن مطابقة الكلمات" else "Dedicated Tajweed study cues & reciter listening",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Honest Transparency Disclaimer
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CoachUncertainOrange.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isAr) {
                        "تنبيه أمانة علمية: التعرف الصوتي يطابق الكلمات ولا يقيّم مخارج الحروف والغنن بدقة التلقي المباشر؛ لذلك خُصصت هذه الشاشة لتعليم القواعد والاستماع للقارئ المتقن."
                    } else {
                        "Transparency Note: Speech recognition verifies word recall, not classical Makharij phonetics. Use these rule cues, reciter audio, and a qualified teacher for Tajweed mastery."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Surah & Ayah Selector + Verse Display + Reciter Playback
        item {
            GlassCard {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableSurahs, key = { it.number }) { s ->
                        FilterChip(
                            selected = s.number == activeSurah.summary.number,
                            onClick = { onSelectSurahAyah(s.number, 1) },
                            label = { Text("${s.number}. ${if (isAr) s.arabicName else s.englishName}") }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            if (tajweedState.selectedAyahNumber > 1) {
                                onSelectSurahAyah(activeSurah.summary.number, tajweedState.selectedAyahNumber - 1)
                            }
                        }) { Text("-") }
                        Text(
                            text = if (isAr) "آية ${tajweedState.selectedAyahNumber}/${activeSurah.ayahs.size}" else "Ayah ${tajweedState.selectedAyahNumber}/${activeSurah.ayahs.size}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = {
                            if (tajweedState.selectedAyahNumber < activeSurah.ayahs.size) {
                                onSelectSurahAyah(activeSurah.summary.number, tajweedState.selectedAyahNumber + 1)
                            }
                        }) { Text("+") }
                    }

                    OutlinedButton(
                        onClick = { onPlayReciterAyah(activeSurah, activeAyahIdx) },
                        modifier = Modifier.testTag("tajweed_play_reciter_btn")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "استمع للقارئ" else "Reciter")
                    }
                }

                if (activeAyah != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = activeAyah.arabicText,
                        fontFamily = AmiriFontFamily,
                        fontSize = 24.sp,
                        lineHeight = 40.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Offline Deterministic Rule Cues
        item {
            Text(
                text = if (isAr) "أحكام التجويد المرصودة في الآية (${tajweedState.localCues.size})" else "Detected Educational Rule Cues (${tajweedState.localCues.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(tajweedState.localCues) { cue ->
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) cue.ruleNameAr else cue.ruleNameEn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isAr) cue.summaryAr else cue.summaryEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (cue.matchedSampleWords.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = cue.matchedSampleWords.joinToString(" • "),
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Opt-In Gemini Tajweed Study Explanation
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) "السماح بشرح هذه الآية عبر Gemini AI" else "Consent to send Ayah for Gemini study tips",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = privacyConsent.allowAiCoachContextConsent,
                        onCheckedChange = onToggleAiConsent,
                        modifier = Modifier.testTag("tajweed_ai_consent_switch")
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onRequestAiTajweedExplanation,
                    enabled = !tajweedState.isLoadingAi,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tajweed_ask_ai_btn")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isAr) "شرح التجويد بالذكاء الاصطناعي" else "Explain Tajweed with Gemini")
                }

                if (tajweedState.isLoadingAi) {
                    Spacer(modifier = Modifier.height(8.dp))
                    CircularProgressIndicator(modifier = Modifier.size(22.dp))
                }
                val answer = tajweedState.aiStreamingText.ifBlank { tajweedState.aiExplanation }
                if (answer.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = answer, style = MaterialTheme.typography.bodySmall)
                }
                tajweedState.errorMessage?.let { err ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = err, style = MaterialTheme.typography.labelMedium, color = CoachUncertainOrange)
                }
            }
        }

        item { VexoraFooter(isArabic = isAr) }
    }
}
