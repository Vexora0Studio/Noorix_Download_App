package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.SalahStep
import com.example.data.model.UserPreferences
import com.example.data.model.WuduStep
import com.example.data.repository.IslamicContentProvider
import com.example.ui.components.GlassCard
import com.example.ui.components.SalahPostureIllustration
import com.example.ui.components.VexoraFooter
import com.example.ui.components.WuduStepIllustration
import com.example.ui.theme.AmiriFontFamily

@Composable
fun WuduLearnScreen(
    preferences: UserPreferences,
    onSpeakText: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("wudu_learn_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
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
                            .testTag("wudu_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isAr) "رجوع" else "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "تعليم الوضوء" else "Learn Wudu",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) {
                                "٩ خطوات مصوّرة بالفرائض والسنن والنطق الصوتي"
                            } else {
                                "9 illustrated steps with obligatory, Sunnah & pronunciation"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        items(IslamicContentProvider.wuduSteps, key = { it.stepNumber }) { step ->
            WuduStepCard(step = step, isAr = isAr, onSpeakText = onSpeakText)
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}

@Composable
fun SalahLearnScreen(
    preferences: UserPreferences,
    onSpeakText: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    var showRakaatTab by remember { mutableIntStateOf(0) } // 0 = Postures, 1 = Rak'ahs

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("salah_learn_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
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
                            .testTag("salah_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isAr) "رجوع" else "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "تعليم الصلاة" else "Learn Salah",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) {
                                "صفة الصلاة خطوة بخطوة مع جدول الركعات"
                            } else {
                                "Step-by-step postures, recitations & daily Rak'ahs"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = showRakaatTab == 0,
                        onClick = { showRakaatTab = 0 },
                        label = { Text(if (isAr) "صفة الصلاة (٨)" else "Salah Steps (8)") },
                        modifier = Modifier.testTag("tab_salah")
                    )
                    FilterChip(
                        selected = showRakaatTab == 1,
                        onClick = { showRakaatTab = 1 },
                        label = { Text(if (isAr) "عدد الركعات" else "Rak'ahs Table") },
                        modifier = Modifier.testTag("tab_rakaat")
                    )
                }
            }
        }

        if (showRakaatTab == 0) {
            items(IslamicContentProvider.salahSteps, key = { it.stepNumber }) { step ->
                SalahStepCard(step = step, isAr = isAr, onSpeakText = onSpeakText)
            }
        } else {
            item {
                RakaatSummaryCard(isAr = isAr)
            }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}

@Composable
fun LearnScreen(
    preferences: UserPreferences,
    onSpeakText: (String, String, String) -> Unit,
    onSwitchToAdhkar: () -> Unit
) {
    val isAr = preferences.language == AppLanguage.ARABIC
    var selectedSection by remember { mutableIntStateOf(0) } // 0 = Wudu, 1 = Salah, 2 = Rakaat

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "تعليم الوضوء والصلاة" else "Learn Wudu & Salah",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) {
                                "دليل تفاعلي خطوة بخطوة مع النطق الصوتي"
                            } else {
                                "Interactive visual guide with voice pronunciation"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onSwitchToAdhkar,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "الأذكار" else "Adhkar", style = MaterialTheme.typography.labelSmall)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedSection == 0,
                        onClick = { selectedSection = 0 },
                        label = { Text(if (isAr) "الوضوء" else "Wudu (9)") },
                        modifier = Modifier.testTag("tab_wudu")
                    )
                    FilterChip(
                        selected = selectedSection == 1,
                        onClick = { selectedSection = 1 },
                        label = { Text(if (isAr) "صفة الصلاة" else "Salah (8)") },
                        modifier = Modifier.testTag("tab_salah")
                    )
                    FilterChip(
                        selected = selectedSection == 2,
                        onClick = { selectedSection = 2 },
                        label = { Text(if (isAr) "الركعات" else "Rak'ahs") },
                        modifier = Modifier.testTag("tab_rakaat")
                    )
                }
            }
        }

        when (selectedSection) {
            0 -> items(IslamicContentProvider.wuduSteps, key = { it.stepNumber }) { step ->
                WuduStepCard(step = step, isAr = isAr, onSpeakText = onSpeakText)
            }
            1 -> items(IslamicContentProvider.salahSteps, key = { it.stepNumber }) { step ->
                SalahStepCard(step = step, isAr = isAr, onSpeakText = onSpeakText)
            }
            2 -> item { RakaatSummaryCard(isAr = isAr) }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}

@Composable
private fun WuduStepCard(
    step: WuduStep,
    isAr: Boolean,
    onSpeakText: (String, String, String) -> Unit
) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WuduStepIllustration(type = step.illustration)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = if (isAr) {
                                "الخطوة ${step.stepNumber} • ${step.repeatCountAr}"
                            } else {
                                "Step ${step.stepNumber} • ${step.repeatCountEn}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (step.isObligatory) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        }
                    ) {
                        Text(
                            text = if (step.isObligatory) {
                                if (isAr) "فرض" else "Obligatory"
                            } else {
                                if (isAr) "سنة" else "Sunnah"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (step.isObligatory) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isAr) step.titleAr else step.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isAr) step.descriptionAr else step.descriptionEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = step.arabicPhrase,
                    fontFamily = AmiriFontFamily,
                    fontSize = 20.sp,
                    lineHeight = 32.sp,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!isAr) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = step.transliteration,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                onSpeakText(
                    if (isAr) step.titleAr else step.titleEn,
                    step.arabicPhrase,
                    "Arabic"
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isAr) "استمع للنطق الصوتي" else "Listen Pronunciation")
        }
    }
}

@Composable
private fun SalahStepCard(
    step: SalahStep,
    isAr: Boolean,
    onSpeakText: (String, String, String) -> Unit
) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SalahPostureIllustration(posture = step.posture)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = if (isAr) {
                                "الخطوة ${step.stepNumber} • ${step.postureNameAr}"
                            } else {
                                "Step ${step.stepNumber} • ${step.postureNameEn}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (step.isObligatory) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        }
                    ) {
                        Text(
                            text = if (step.isObligatory) {
                                if (isAr) "ركن" else "Obligatory"
                            } else {
                                if (isAr) "سنة" else "Sunnah"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (step.isObligatory) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isAr) step.titleAr else step.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isAr) step.instructionAr else step.instructionEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = step.arabicRecitation,
                    fontFamily = AmiriFontFamily,
                    fontSize = 21.sp,
                    lineHeight = 34.sp,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!isAr) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = step.transliteration,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = step.meaningEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                onSpeakText(
                    if (isAr) step.titleAr else step.titleEn,
                    step.arabicRecitation,
                    "Arabic"
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isAr) "سماع الذكر بصوت واضح" else "Hear Recitation")
        }
    }
}

@Composable
private fun RakaatSummaryCard(isAr: Boolean) {
    GlassCard {
        Text(
            text = if (isAr) "عدد ركعات الصلوات الخمس" else "Number of Rak'ahs per Prayer",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            IslamicContentProvider.prayerRakaat.forEach { info ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isAr) info.prayer.titleAr else info.prayer.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (info.witrNoteEn.isNotEmpty()) {
                                Text(
                                    text = if (isAr) info.witrNoteAr else info.witrNoteEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (info.sunnahBefore > 0) {
                                RakaaBadge(
                                    label = if (isAr) "${info.sunnahBefore} سنة قبل" else "${info.sunnahBefore} Sunnah",
                                    isFard = false
                                )
                            }
                            RakaaBadge(
                                label = if (isAr) "${info.fard} فرض" else "${info.fard} Fard",
                                isFard = true
                            )
                            if (info.sunnahAfter > 0) {
                                RakaaBadge(
                                    label = if (isAr) "${info.sunnahAfter} بعدية" else "${info.sunnahAfter} Sunnah",
                                    isFard = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RakaaBadge(label: String, isFard: Boolean) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isFard) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (isFard) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
