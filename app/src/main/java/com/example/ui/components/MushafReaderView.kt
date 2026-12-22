package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.AudioPlaybackState
import com.example.audio.AudioSourceKind
import com.example.audio.CalmCuePlayer
import com.example.data.model.AppLanguage
import com.example.data.model.AyahItem
import com.example.data.model.ReadingPalette
import com.example.data.model.SurahDetail
import com.example.data.model.SurahSummary
import com.example.data.model.UserPreferences
import com.example.data.repository.NoorixRepository
import com.example.qurancoach.LiveCoachUiState
import com.example.qurancoach.LiveSpeechState
import com.example.qurancoach.QuranAiRecognitionEngine
import com.example.qurancoach.ReaderCoachOverlayState
import com.example.qurancoach.RecitedWordState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CoachCorrectGreen
import com.example.ui.theme.CoachCurrentBlue
import com.example.ui.theme.CoachMistakeRed
import com.example.ui.theme.CoachUncertainOrange
import com.example.ui.theme.IslamicGold
import com.example.ui.theme.MutedDayBackground
import com.example.ui.theme.MutedDayOutline
import com.example.ui.theme.MutedDayPrimary
import com.example.ui.theme.MutedDaySurface
import com.example.ui.theme.MutedDaySurfaceVariant
import com.example.ui.theme.MutedDayTextPrimary
import com.example.ui.theme.MutedDayTextSecondary
import com.example.ui.theme.SepiaBackground
import com.example.ui.theme.SepiaOutline
import com.example.ui.theme.SepiaPrimary
import com.example.ui.theme.SepiaSurface
import com.example.ui.theme.SepiaSurfaceVariant
import com.example.ui.theme.SepiaTextPrimary
import com.example.ui.theme.SepiaTextSecondary
import com.example.ui.theme.WarmNightBackground
import com.example.ui.theme.WarmNightOutline
import com.example.ui.theme.WarmNightPrimary
import com.example.ui.theme.WarmNightSurface
import com.example.ui.theme.WarmNightSurfaceVariant
import com.example.ui.theme.WarmNightTextPrimary
import com.example.ui.theme.WarmNightTextSecondary
import com.example.ui.theme.rememberUthmaniFamily
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val SURAH_START_PAGES = intArrayOf(
    1, 2, 50, 77, 106, 128, 151, 177, 187, 208,
    221, 235, 249, 255, 262, 267, 282, 293, 305, 312,
    322, 332, 342, 350, 359, 367, 377, 385, 396, 404,
    411, 415, 418, 428, 434, 440, 446, 453, 458, 467,
    477, 483, 489, 496, 499, 502, 507, 511, 515, 518,
    520, 523, 526, 528, 531, 534, 537, 542, 545, 549,
    551, 553, 554, 556, 558, 560, 562, 564, 566, 568,
    570, 572, 574, 575, 577, 578, 580, 582, 583, 585,
    586, 587, 587, 589, 590, 591, 591, 592, 593, 594,
    594, 595, 596, 596, 597, 597, 598, 598, 599, 599,
    600, 600, 601, 601, 601, 602, 602, 602, 603, 603,
    603, 604, 604, 604
)

fun toArabicIndicDigits(value: Int): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return value.toString().map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}

private fun mushafStartPageForSurah(surahNumber: Int): Int {
    return SURAH_START_PAGES.getOrElse((surahNumber - 1).coerceIn(0, 113)) { 1 }
}

private fun computeMushafPageJuzHizb(
    surahNumber: Int,
    pageOffset: Int,
    totalPagesForSurah: Int
): Triple<Int, Int, Int> {
    val basePage = mushafStartPageForSurah(surahNumber)
    val nextSurahPage = if (surahNumber < 114) mushafStartPageForSurah(surahNumber + 1) else 604
    val span = (nextSurahPage - basePage).coerceAtLeast(1)
    val scaledOffset = if (totalPagesForSurah <= 1) 0 else (pageOffset * span) / totalPagesForSurah
    val page = (basePage + scaledOffset).coerceIn(1, 604)
    val juz = if (pageOffset == 0) NoorixRepository.computeJuzForSurah(surahNumber) else ((page - 1) / 20 + 1).coerceIn(1, 30)
    val hizb = ((page - 1) / 10 + 1).coerceIn(1, 60)
    return Triple(page, juz, hizb)
}

private fun normalizeArabicLettersOnly(text: String): String = buildString(text.length) {
    for (ch in text) {
        when (ch) {
            '\u0640' -> Unit
            in '\u064B'..'\u065F' -> Unit
            '\u0670' -> Unit
            in '\u06D6'..'\u06ED' -> Unit
            '\u0671', '\u0622', '\u0623', '\u0625' -> append('\u0627')
            else -> append(ch)
        }
    }
}

private fun stripDuplicateBismillahPrefix(surahNumber: Int, ayahNumber: Int, rawText: String): String {
    if (surahNumber == 1 || surahNumber == 9 || ayahNumber != 1) return rawText
    val words = rawText.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    val targetWords = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
        .trim()
        .split(Regex("\\s+"))
        .map { normalizeArabicLettersOnly(it) }
    if (words.size > targetWords.size &&
        words.take(targetWords.size).map { normalizeArabicLettersOnly(it) } == targetWords
    ) {
        return words.drop(targetWords.size).joinToString(" ").trim()
    }
    return rawText
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MushafPageReader(
    detail: SurahDetail,
    preferences: UserPreferences,
    activeAyahIndex: Int,
    audioState: AudioPlaybackState,
    isSurahRead: Boolean,
    quranPagesReadToday: Int,
    quranDailyPagesTarget: Int,
    mushafDarkStyle: Boolean,
    readingPalette: ReadingPalette = ReadingPalette.DEFAULT,
    readerOverlay: ReaderCoachOverlayState,
    coachLiveState: LiveCoachUiState,
    coachSpeechState: LiveSpeechState,
    onBack: () -> Unit,
    onToggleSettings: () -> Unit,
    onToggleHifzPanel: () -> Unit,
    onSwitchToStudyCards: () -> Unit,
    onToggleMushafTheme: () -> Unit,
    onPlayAyah: (SurahDetail, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleRepeat: (Boolean) -> Unit,
    onNextSurah: (Int) -> Unit,
    onToggleSurahCompleted: (Int) -> Unit,
    onIncrementPagesRead: () -> Unit,
    onToggleBookmark: (SurahSummary, AyahItem) -> Unit,
    onInspectAyah: (AyahItem) -> Unit,
    onSyncCoachSurah: (SurahDetail, Int, Int) -> Unit,
    onStartLiveRecitation: () -> Unit,
    onStopAndSaveRecitation: () -> Unit,
    onToggleSmartHifz: (Boolean) -> Unit,
    onSetHidePercentage: (Float) -> Unit,
    onRevealNextWord: () -> Unit,
    onRevealAllWords: () -> Unit,
    onToggleCoachTokenHidden: (Int) -> Unit,
    onToggleRevealReaderWord: (String) -> Unit,
    onSubmitManualTranscript: (String) -> Unit,
    onOpenQuranExams: () -> Unit,
    onOpenTajweedCoach: () -> Unit,
    onOpenMistakeHistory: () -> Unit,
    onOpenQuranGoals: () -> Unit,
    onOpenVoiceSearch: () -> Unit
) {
    val context = LocalContext.current
    val quranFont = rememberUthmaniFamily(AmiriFontFamily)
    val isAr = preferences.language == AppLanguage.ARABIC
    val ayahsPerPage = when {
        detail.summary.number == 1 -> 7
        detail.summary.number == 2 -> 5
        preferences.quranFontSizeSp >= 27f -> 5
        preferences.quranFontSizeSp >= 23f -> 7
        else -> 9
    }
    val ayahPages = remember(detail.summary.number, ayahsPerPage, detail.ayahs.size) {
        detail.ayahs.chunked(ayahsPerPage).ifEmpty { listOf(emptyList()) }
    }
    var currentPageIndex by remember(detail.summary.number) { mutableIntStateOf(0) }
    val safePageIndex = currentPageIndex.coerceIn(0, (ayahPages.size - 1).coerceAtLeast(0))
    val visibleAyahs = ayahPages.getOrElse(safePageIndex) { detail.ayahs }
    val pageStartAyah = visibleAyahs.firstOrNull()?.numberInSurah ?: 1
    val pageEndAyah = visibleAyahs.lastOrNull()?.numberInSurah ?: detail.ayahs.size

    var highlightTajweed by remember { mutableStateOf(false) }
    var focusedAyah by remember(detail.summary.number, safePageIndex) {
        mutableStateOf(visibleAyahs.firstOrNull())
    }
    var showLearningToolsSheet by remember { mutableStateOf(false) }
    var showQuickFindDialog by remember { mutableStateOf(false) }
    var micPermissionMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(detail.summary.number, pageStartAyah, pageEndAyah) {
        onSyncCoachSurah(detail, pageStartAyah, pageEndAyah)
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionMessage = null
            onSyncCoachSurah(detail, pageStartAyah, pageEndAyah)
            CalmCuePlayer.playMicOpen()
            onStartLiveRecitation()
        } else {
            micPermissionMessage = if (isAr) {
                "يرجى السماح بصلاحية الميكروفون للتلاوة الحية، أو افتح أدوات التسميع الكتابي."
            } else {
                "Allow microphone access for live tracking, or use text practice in Tools."
            }
        }
    }

    val triggerMicToggle: () -> Unit = {
        if (coachSpeechState.isListening) {
            onStopAndSaveRecitation()
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                micPermissionMessage = null
                onSyncCoachSurah(detail, pageStartAyah, pageEndAyah)
                CalmCuePlayer.playMicOpen()
                onStartLiveRecitation()
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val mushafColors = remember(readingPalette, mushafDarkStyle) {
        resolveMushafPaletteColors(readingPalette, mushafDarkStyle)
    }
    val canvasBg = mushafColors.canvasBg
    val topBarBg = mushafColors.topBarBg
    val inkPrimary = mushafColors.inkPrimary
    val inkSecondary = mushafColors.inkSecondary
    val borderColor = mushafColors.borderColor
    val pillBg = mushafColors.pillBg
    val emeraldAccent = Color(0xFF22C58B)

    val (mushafPageNum, currentJuz, currentHizb) = remember(
        detail.summary.number,
        safePageIndex,
        ayahPages.size
    ) {
        computeMushafPageJuzHizb(detail.summary.number, safePageIndex, ayahPages.size)
    }

    val isBookmarkedOnPage = visibleAyahs.any { ayah ->
        preferences.bookmarks.any { it.surahNumber == detail.summary.number && it.ayahNumber == ayah.numberInSurah }
    }

    val coachSyncedToSurah = coachLiveState.activeSurah.summary.number == detail.summary.number
    val isHifzActive = coachLiveState.smartMemorizationMode || readerOverlay.inlineHideEnabled
    val hasRecitedWords = coachSyncedToSurah && coachLiveState.alignment.evaluations.any {
        it.state == RecitedWordState.CORRECT ||
            it.state == RecitedWordState.CONFIRMED_MISTAKE ||
            it.state == RecitedWordState.UNCERTAIN
    }
    val accuracyDisplay = if (hasRecitedWords) coachLiveState.alignment.accuracyPct else 100
    val mistakesDisplay = if (coachSyncedToSurah) coachLiveState.alignment.confirmedMistakeCount else 0

    // Lookup Coach Word Evaluations by Ayah & In-Ayah Index
    val evalByAyahAndIndex = remember(coachLiveState.alignment, coachSyncedToSurah) {
        if (!coachSyncedToSurah) emptyMap()
        else coachLiveState.alignment.evaluations.associateBy {
            it.token.ayahNumber to it.token.indexInAyah
        }
    }

    val activeAyahInDetail = detail.ayahs.getOrNull(activeAyahIndex)
    val tajweedFocusAyah = focusedAyah ?: activeAyahInDetail ?: visibleAyahs.firstOrNull()
    val tajweedHints = remember(highlightTajweed, tajweedFocusAyah?.globalNumber) {
        if (highlightTajweed && tajweedFocusAyah != null) {
            QuranAiRecognitionEngine.extractEducationalTajweedCues(tajweedFocusAyah.arabicText)
        } else {
            emptyList()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(canvasBg)
            .testTag("mushaf_reader_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top Tarteel-Style Mushaf Header
            Surface(
                color = topBarBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("quran_reader_back")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = if (isAr) "فهرس السور" else "Surah Index",
                            tint = inkPrimary
                        )
                    }

                    // Center Pill: Surah Name + صفحة | جزء | حزب + Bookmark
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = pillBg,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                val target = tajweedFocusAyah ?: visibleAyahs.firstOrNull()
                                if (target != null) onToggleBookmark(detail.summary, target)
                            }
                            .testTag("quran_juz_pill")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(
                                imageVector = if (isBookmarkedOnPage) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = if (isAr) "إضافة علامة" else "Bookmark page",
                                tint = if (isBookmarkedOnPage) IslamicGold else inkSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (isAr) detail.summary.arabicName else detail.summary.englishName,
                                    fontFamily = quranFont,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = inkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isAr) {
                                        "صفحة ${toArabicIndicDigits(mushafPageNum)} | جزء ${toArabicIndicDigits(currentJuz)} | حزب ${toArabicIndicDigits(currentHizb)}"
                                    } else {
                                        "Page $mushafPageNum | Juz $currentJuz | Hizb $currentHizb"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = inkSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = { showQuickFindDialog = true },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("mushaf_search_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = if (isAr) "الانتقال إلى آية أو البحث" else "Jump to Ayah or Search",
                            tint = inkPrimary
                        )
                    }

                    // Daily Pages Goal Progress Ring
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { onOpenQuranGoals() }
                            .testTag("mushaf_goal_ring")
                    ) {
                        val goalFraction = (quranPagesReadToday.toFloat() / quranDailyPagesTarget.coerceAtLeast(1).toFloat())
                            .coerceIn(0f, 1f)
                        Canvas(modifier = Modifier.size(30.dp)) {
                            drawArc(
                                color = borderColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = if (goalFraction >= 1f) emeraldAccent else Color(0xFFB94A48),
                                startAngle = -90f,
                                sweepAngle = (goalFraction.coerceAtLeast(0.15f)) * 360f,
                                useCenter = false,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = toArabicIndicDigits(quranDailyPagesTarget.coerceAtLeast(1)),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = inkPrimary
                        )
                    }

                    IconButton(
                        onClick = onToggleHifzPanel,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("quran_reader_hifz_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = if (isAr) "أدوات الحفظ والتكرار" else "Hifz & Loop Tools",
                            tint = if (isHifzActive || readerOverlay.loopEnabled) emeraldAccent else inkSecondary
                        )
                    }

                    IconButton(
                        onClick = onToggleSettings,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("quran_settings_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = if (isAr) "إعدادات القراءة" else "Reader Settings",
                            tint = inkPrimary
                        )
                    }
                }
            }

            // 2. Main Ornate Mushaf Page Area with thin side margin lines
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Vertical left page-margin rule matching screenshots
                Box(
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(borderColor)
                )

                val pageWordLists = remember(detail.summary.number, visibleAyahs) {
                    visibleAyahs.map { ayah ->
                        stripDuplicateBismillahPrefix(
                            detail.summary.number,
                            ayah.numberInSurah,
                            ayah.arabicText
                        ).split(Regex("\\s+")).filter { it.isNotBlank() }
                    }
                }
                val textMeasurer = rememberTextMeasurer()
                val density = LocalDensity.current
                val basmalaText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
                val showBasmalaHeader = safePageIndex == 0 && detail.summary.number != 1 && detail.summary.number != 9

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    val baseFontSp = preferences.quranFontSizeSp
                    val minFontSp = minOf(18f, baseFontSp)
                    val baseBasmalaSp = (baseFontSp + 2f).coerceIn(22f, 36f)
                    val availWidthPx = constraints.maxWidth
                    val availHeightPx = constraints.maxHeight

                    val effectiveFontSp = remember(
                        pageWordLists,
                        safePageIndex,
                        showBasmalaHeader,
                        baseFontSp,
                        quranFont,
                        availWidthPx,
                        availHeightPx,
                        density.density,
                        density.fontScale
                    ) {
                        if (availHeightPx <= 0 || availWidthPx <= 0 || !constraints.hasBoundedHeight) {
                            return@remember baseFontSp
                        }
                        val flowWidthPx = (availWidthPx - with(density) { 32.dp.roundToPx() }).coerceAtLeast(100)
                        val wordPadHPx = with(density) { 6.dp.roundToPx() }
                        val wordPadVPx = with(density) { 4.dp.roundToPx() }
                        val hGapPx = with(density) { 6.dp.roundToPx() }
                        val vGapPx = with(density) { 12.dp.roundToPx() }
                        val rosetteSizePx = with(density) { 32.dp.roundToPx() }
                        val fixedOverheadPx = with(density) {
                            val pagePadding = 16.dp
                            val bannerH = if (safePageIndex == 0) 62.dp else 0.dp
                            val basmalaGap = if (showBasmalaHeader) 14.dp else 0.dp
                            val belowFlowSpacer = 14.dp
                            val navRowH = 56.dp
                            val bottomSpacer = 16.dp
                            val safety = 8.dp
                            (pagePadding + bannerH + basmalaGap + belowFlowSpacer + navRowH + bottomSpacer + safety).roundToPx()
                        }

                        var candidate = baseFontSp
                        var best = minFontSp
                        while (candidate >= minFontSp - 0.01f) {
                            val c = candidate.coerceAtLeast(minFontSp)
                            val scale = if (baseFontSp > 0f) c / baseFontSp else 1f
                            val wordStyle = TextStyle(
                                fontFamily = quranFont,
                                fontSize = c.sp,
                                lineHeight = (c * 1.55f).sp
                            )
                            val basmalaHeightPx = if (showBasmalaHeader) {
                                val bSize = baseBasmalaSp * scale
                                textMeasurer.measure(
                                    text = basmalaText,
                                    style = TextStyle(
                                        fontFamily = quranFont,
                                        fontSize = bSize.sp,
                                        lineHeight = (bSize * 1.55f).sp,
                                        textAlign = TextAlign.Center
                                    ),
                                    constraints = androidx.compose.ui.unit.Constraints(maxWidth = flowWidthPx)
                                ).size.height
                            } else {
                                0
                            }

                            var lineW = 0
                            var lineH = 0
                            var flowH = 0
                            for (ayahWords in pageWordLists) {
                                for (word in ayahWords) {
                                    val size = textMeasurer.measure(text = word, style = wordStyle).size
                                    val itemW = size.width + wordPadHPx
                                    val itemH = size.height + wordPadVPx
                                    if (lineW > 0 && lineW + hGapPx + itemW > flowWidthPx) {
                                        flowH += lineH + vGapPx
                                        lineW = itemW
                                        lineH = itemH
                                    } else {
                                        lineW += (if (lineW > 0) hGapPx else 0) + itemW
                                        if (itemH > lineH) lineH = itemH
                                    }
                                }
                                if (lineW > 0 && lineW + hGapPx + rosetteSizePx > flowWidthPx) {
                                    flowH += lineH + vGapPx
                                    lineW = rosetteSizePx
                                    lineH = rosetteSizePx
                                } else {
                                    lineW += (if (lineW > 0) hGapPx else 0) + rosetteSizePx
                                    if (rosetteSizePx > lineH) lineH = rosetteSizePx
                                }
                            }
                            if (lineH > 0) flowH += lineH

                            if (fixedOverheadPx + basmalaHeightPx + flowH <= availHeightPx) {
                                best = c
                                break
                            }
                            if (c <= minFontSp) break
                            candidate -= 0.5f
                        }
                        best
                    }
                    val pageScaleFactor = if (baseFontSp > 0f) effectiveFontSp / baseFontSp else 1f
                    val effectiveBasmalaSp = baseBasmalaSp * pageScaleFactor

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                    // Ornate Surah Header Frame on Page 1
                    if (safePageIndex == 0) {
                        MushafSurahBanner(
                            surahArabicName = detail.summary.arabicName,
                            mushafDarkStyle = mushafColors.isLightInk,
                            outerStrokeOverride = mushafColors.bannerOuterStroke,
                            innerFillOverride = mushafColors.bannerInnerFill,
                            filigreeFillOverride = mushafColors.bannerFiligreeFill,
                            textColorOverride = mushafColors.bannerTextColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        )
                        if (showBasmalaHeader) {
                            Text(
                                text = basmalaText,
                                fontFamily = quranFont,
                                fontSize = effectiveBasmalaSp.sp,
                                lineHeight = (effectiveBasmalaSp * 1.55f).sp,
                                color = inkPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 14.dp)
                            )
                        }
                    }

                    // Flowing RTL Centered Quranic Mushaf Typography + Interactive Word Alignment + Inline Ayah Rosettes
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            visibleAyahs.forEach { ayah ->
                                val cleanText = remember(detail.summary.number, ayah.numberInSurah, ayah.arabicText) {
                                    stripDuplicateBismillahPrefix(
                                        detail.summary.number,
                                        ayah.numberInSurah,
                                        ayah.arabicText
                                    )
                                }
                                val isPlayingAyah = audioState.kind == AudioSourceKind.QURAN &&
                                    detail.ayahs.getOrNull(activeAyahIndex)?.numberInSurah == ayah.numberInSurah
                                val isFocusedAyah = tajweedFocusAyah?.numberInSurah == ayah.numberInSurah
                                val words = remember(cleanText) {
                                    cleanText.split(Regex("\\s+")).filter { it.isNotBlank() }
                                }
                                val inlineStep = ((1f / readerOverlay.inlineHideFraction.coerceAtLeast(0.2f)).roundToInt())
                                    .coerceIn(2, 5)

                                words.forEachIndexed { wIdx, word ->
                                    val eval = evalByAyahAndIndex[ayah.numberInSurah to wIdx]
                                    val tokenIndex = eval?.token?.globalIndex

                                    val hiddenByCoach = coachSyncedToSurah &&
                                        coachLiveState.smartMemorizationMode &&
                                        tokenIndex != null &&
                                        tokenIndex in coachLiveState.hiddenTokenIndices &&
                                        tokenIndex !in coachLiveState.revealedTokenIndices

                                    val readerWordKey = "${detail.summary.number}:${ayah.numberInSurah}:$wIdx"
                                    val hiddenByReaderOverlay = readerOverlay.inlineHideEnabled &&
                                        ((wIdx + ayah.numberInSurah) % inlineStep == 0) &&
                                        readerWordKey !in readerOverlay.revealedReaderWordKeys

                                    val isWordHidden = hiddenByCoach || hiddenByReaderOverlay

                                    val tajweedWordColor = if (highlightTajweed) {
                                        resolveTajweedWordAccent(word, mushafColors.isLightInk)
                                    } else {
                                        null
                                    }

                                    val wordColor = when {
                                        isWordHidden -> Color.Transparent
                                        eval?.state == RecitedWordState.CORRECT -> emeraldAccent
                                        eval?.state == RecitedWordState.CONFIRMED_MISTAKE -> CoachMistakeRed
                                        eval?.state == RecitedWordState.UNCERTAIN -> CoachUncertainOrange
                                        eval?.state == RecitedWordState.ACTIVE_CURRENT -> {
                                            if (hasRecitedWords || coachSpeechState.isListening) Color(0xFF38BDF8) else inkPrimary
                                        }
                                        tajweedWordColor != null -> tajweedWordColor
                                        isPlayingAyah -> if (readingPalette == ReadingPalette.DEFAULT) emeraldAccent else inkPrimary
                                        else -> inkPrimary
                                    }

                                    val wordBg = when {
                                        isWordHidden -> mushafColors.hiddenWordBg
                                        eval?.state == RecitedWordState.ACTIVE_CURRENT && (hasRecitedWords || coachSpeechState.isListening) -> {
                                            Color(0xFF38BDF8).copy(alpha = 0.16f)
                                        }
                                        eval?.state == RecitedWordState.CONFIRMED_MISTAKE -> CoachMistakeRed.copy(alpha = 0.18f)
                                        isFocusedAyah && highlightTajweed -> IslamicGold.copy(alpha = 0.14f)
                                        isPlayingAyah -> mushafColors.ayahHighlightBg
                                        else -> Color.Transparent
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(wordBg)
                                            .clickable {
                                                focusedAyah = ayah
                                                if (hiddenByCoach && tokenIndex != null) {
                                                    onToggleCoachTokenHidden(tokenIndex)
                                                } else if (hiddenByReaderOverlay) {
                                                    onToggleRevealReaderWord(readerWordKey)
                                                } else if (coachLiveState.smartMemorizationMode && tokenIndex != null) {
                                                    onToggleCoachTokenHidden(tokenIndex)
                                                }
                                            }
                                            .padding(horizontal = 3.dp, vertical = 2.dp)
                                    ) {
                                        if (isWordHidden) {
                                            Text(
                                                text = "ــــــ",
                                                fontFamily = quranFont,
                                                fontSize = effectiveFontSp.sp,
                                                color = emeraldAccent.copy(alpha = 0.72f),
                                                textDecoration = TextDecoration.Underline
                                            )
                                        } else {
                                            Text(
                                                text = word,
                                                fontFamily = quranFont,
                                                fontSize = effectiveFontSp.sp,
                                                lineHeight = (effectiveFontSp * 1.55f).sp,
                                                color = wordColor
                                            )
                                        }
                                    }
                                }

                                // Ornate inline Ayah Rosette
                                MushafAyahRosette(
                                    ayahNumber = ayah.numberInSurah,
                                    darkStyle = mushafColors.isLightInk,
                                    highlighted = isFocusedAyah || isPlayingAyah,
                                    ringColorOverride = mushafColors.ayahRingColor,
                                    textColorOverride = mushafColors.inkPrimary,
                                    onClick = {
                                        focusedAyah = ayah
                                        onInspectAyah(ayah)
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Optional Tajweed Cues strip when Highlight mode is active
                    AnimatedVisibility(visible = highlightTajweed && tajweedHints.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = pillBg,
                            border = BorderStroke(1.dp, IslamicGold.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .testTag("mushaf_tajweed_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isAr) {
                                            "أحكام التجويد • آية ${toArabicIndicDigits(tajweedFocusAyah?.numberInSurah ?: 1)}"
                                        } else {
                                            "Tajweed Highlights • Ayah ${tajweedFocusAyah?.numberInSurah ?: 1}"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = IslamicGold
                                    )
                                    TextButton(
                                        onClick = onOpenTajweedCoach,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (isAr) "المدرب المتقدم" else "AI Coach",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = emeraldAccent
                                        )
                                    }
                                }
                                tajweedHints.take(2).forEach { cue ->
                                    Text(
                                        text = if (isAr) {
                                            "• ${cue.ruleNameAr}: ${cue.summaryAr}"
                                        } else {
                                            "• ${cue.ruleNameEn}: ${cue.summaryEn}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = inkPrimary
                                    )
                                }
                            }
                        }
                    }

                    // Focused Ayah Quick Actions + Page Navigation
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (safePageIndex > 0) {
                                    currentPageIndex = safePageIndex - 1
                                }
                            },
                            enabled = safePageIndex > 0,
                            border = BorderStroke(1.dp, borderColor),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAr) "السابقة" else "Prev", color = inkPrimary, style = MaterialTheme.typography.labelSmall)
                        }

                        OutlinedButton(
                            onClick = { onToggleSurahCompleted(detail.summary.number) },
                            border = BorderStroke(1.dp, if (isSurahRead) emeraldAccent else borderColor),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("quran_mark_surah_read_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (isSurahRead) emeraldAccent else inkSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isSurahRead) {
                                    if (isAr) "مقروءة ✓" else "Read ✓"
                                } else {
                                    if (isAr) "تحديد كمقروءة" else "Mark Read"
                                },
                                color = if (isSurahRead) emeraldAccent else inkPrimary,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        if (safePageIndex < ayahPages.lastIndex) {
                            OutlinedButton(
                                onClick = {
                                    currentPageIndex = safePageIndex + 1
                                    onIncrementPagesRead()
                                },
                                border = BorderStroke(1.dp, borderColor),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(if (isAr) "التالية" else "Next Page", color = inkPrimary, style = MaterialTheme.typography.labelSmall)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.ChevronLeft, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        } else if (detail.summary.number < 114) {
                            OutlinedButton(
                                onClick = {
                                    onIncrementPagesRead()
                                    onNextSurah(detail.summary.number + 1)
                                },
                                border = BorderStroke(1.dp, borderColor),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(if (isAr) "السورة التالية" else "Next Surah", color = inkPrimary, style = MaterialTheme.typography.labelSmall)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.ChevronLeft, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        } else {
                            Spacer(modifier = Modifier.width(72.dp))
                        }
                    }

                    // Extra bottom breathing room for floating bottom bar
                    Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }

        // 3. Bottom Tarteel-Style Floating Bar (.navigationBarsPadding)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!micPermissionMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CoachMistakeRed.copy(alpha = 0.9f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = micPermissionMessage ?: "",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            if (coachSpeechState.isListening && coachLiveState.recognizedTranscript.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = topBarBg.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, emeraldAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = coachLiveState.recognizedTranscript,
                        fontFamily = quranFont,
                        fontSize = 16.sp,
                        color = inkPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Quick Smart Hifz Presets Row when Hifz Eye-Off is active
            AnimatedVisibility(visible = isHifzActive) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mushaf_hifz_presets_row")
                ) {
                    item {
                        FilterChip(
                            selected = kotlin.math.abs(coachLiveState.hidePercentage - 0.25f) < 0.05f,
                            onClick = { onSetHidePercentage(0.25f) },
                            label = { Text(if (isAr) "إخفاء ٢٥٪" else "Hide 25%") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = kotlin.math.abs(coachLiveState.hidePercentage - 0.50f) < 0.05f,
                            onClick = { onSetHidePercentage(0.50f) },
                            label = { Text(if (isAr) "إخفاء ٥٠٪" else "Hide 50%") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = kotlin.math.abs(coachLiveState.hidePercentage - 0.75f) < 0.05f,
                            onClick = { onSetHidePercentage(0.75f) },
                            label = { Text(if (isAr) "إخفاء ٧٥٪" else "Hide 75%") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onRevealNextWord,
                            label = { Text(if (isAr) "كشف كلمة" else "Reveal Word") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onRevealAllWords,
                            label = { Text(if (isAr) "كشف الكل" else "Reveal All") }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mushaf_recitation_quick_row"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val quickActions: List<Triple<String, String, () -> Unit>> = listOf(
                    Triple(if (isAr) "أخطاء" else "Mistakes", "mushaf_quick_mistakes_btn", onOpenMistakeHistory),
                    Triple(if (isAr) "وقف" else "Stop", "mushaf_quick_stop_btn", onStopAndSaveRecitation),
                    Triple(if (isAr) "تلميح" else "Hint", "mushaf_quick_hint_btn", onRevealNextWord)
                )
                quickActions.forEach { (label, tag, action) ->
                    Surface(
                        onClick = action,
                        shape = RoundedCornerShape(50),
                        color = pillBg,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag(tag)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = inkPrimary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Surface(
                    onClick = triggerMicToggle,
                    shape = RoundedCornerShape(50),
                    color = if (coachSpeechState.isListening) CoachMistakeRed else pillBg,
                    border = BorderStroke(1.dp, if (coachSpeechState.isListening) CoachMistakeRed else borderColor),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mushaf_quick_mic_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (coachSpeechState.isListening) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = if (coachSpeechState.isListening) {
                                if (isAr) "إيقاف وحفظ التلاوة" else "Stop & Save Recitation"
                            } else {
                                if (isAr) "بدء التلاوة الحية" else "Start Live Recitation"
                            },
                            tint = if (coachSpeechState.isListening) Color.White else inkPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left cluster: Status Pills + 4 Circular Action Buttons
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mistakes Pill
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (mistakesDisplay > 0) Color(0xFFD95B72) else pillBg,
                            border = BorderStroke(1.dp, if (mistakesDisplay > 0) Color(0xFFD95B72) else borderColor),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onOpenMistakeHistory() }
                                .testTag("mushaf_mistakes_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RecordVoiceOver,
                                    contentDescription = if (isAr) "الأخطاء" else "Mistakes",
                                    tint = if (mistakesDisplay > 0) Color.White else inkPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = toArabicIndicDigits(mistakesDisplay),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (mistakesDisplay > 0) Color.White else inkPrimary
                                )
                            }
                        }

                        // Accuracy & Pages Pill
                        val isGoldPace = hasRecitedWords || quranPagesReadToday > 0
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isGoldPace) Color(0xFFD8CA2A) else pillBg,
                            border = BorderStroke(1.dp, if (isGoldPace) Color(0xFFD8CA2A) else borderColor),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onOpenQuranGoals() }
                                .testTag("mushaf_accuracy_pill")
                        ) {
                            Text(
                                text = if (isAr) {
                                    "%${toArabicIndicDigits(accuracyDisplay)}  |  ${toArabicIndicDigits(quranPagesReadToday)} /ص"
                                } else {
                                    "$accuracyDisplay%  |  $quranPagesReadToday p"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isGoldPace) Color(0xFF1A1E14) else inkPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // 4 Circular Action Buttons matching screenshots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Book -> Switch to Ayah Study & Tafsir Cards
                        MushafCircleActionButton(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = if (isAr) "عرض التفسير والآيات" else "Study & Tafsir Cards",
                            active = false,
                            pillBg = pillBg,
                            borderColor = borderColor,
                            activeColor = emeraldAccent,
                            inkPrimary = inkPrimary,
                            onClick = onSwitchToStudyCards,
                            modifier = Modifier.testTag("mushaf_toggle_study_view_btn")
                        )
                        // 2. Eye-Off -> Smart Memorization Word Hiding
                        MushafCircleActionButton(
                            icon = if (isHifzActive) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (isAr) "إخفاء كلمات للحفظ" else "Hide Words for Hifz",
                            active = isHifzActive,
                            pillBg = pillBg,
                            borderColor = borderColor,
                            activeColor = emeraldAccent,
                            inkPrimary = inkPrimary,
                            onClick = { onToggleSmartHifz(!isHifzActive) },
                            modifier = Modifier.testTag("mushaf_hide_words_btn")
                        )
                        // 3. Highlight -> Tajweed & Focus Cues
                        MushafCircleActionButton(
                            icon = Icons.Default.AutoFixHigh,
                            contentDescription = if (isAr) "تمييز أحكام التجويد" else "Highlight Tajweed",
                            active = highlightTajweed,
                            pillBg = pillBg,
                            borderColor = borderColor,
                            activeColor = IslamicGold,
                            inkPrimary = inkPrimary,
                            onClick = { highlightTajweed = !highlightTajweed },
                            modifier = Modifier.testTag("mushaf_highlight_tajweed_btn")
                        )
                        // 4. Layers -> Quran Learning Tools, Audio & Exams Sheet
                        MushafCircleActionButton(
                            icon = Icons.Default.Layers,
                            contentDescription = if (isAr) "أدوات تعلم القرآن والاستماع" else "Quran Learning & Audio Tools",
                            active = showLearningToolsSheet,
                            pillBg = pillBg,
                            borderColor = borderColor,
                            activeColor = emeraldAccent,
                            inkPrimary = inkPrimary,
                            onClick = { showLearningToolsSheet = true },
                            modifier = Modifier.testTag("mushaf_learning_tools_btn")
                        )
                        // 5. Play/Pause -> Listen to Recitation
                        MushafCircleActionButton(
                            icon = if (audioState.kind == AudioSourceKind.QURAN && audioState.isPlaying) {
                                Icons.Default.Pause
                            } else {
                                Icons.Default.PlayArrow
                            },
                            contentDescription = if (isAr) "استماع للآيات" else "Listen to Recitation",
                            active = audioState.kind == AudioSourceKind.QURAN && audioState.isPlaying,
                            pillBg = pillBg,
                            borderColor = borderColor,
                            activeColor = emeraldAccent,
                            inkPrimary = inkPrimary,
                            onClick = {
                                val startIdx = detail.ayahs.indexOfFirst {
                                    it.numberInSurah == (tajweedFocusAyah?.numberInSurah ?: pageStartAyah)
                                }.coerceAtLeast(0)
                                if (audioState.kind == AudioSourceKind.QURAN) {
                                    onTogglePlayPause()
                                } else {
                                    onPlayAyah(detail, startIdx)
                                }
                            },
                            modifier = Modifier.testTag("mushaf_listen_recitation_btn")
                        )
                    }
                }

                // Right prominent Glowing Green Mic FAB
                MushafGlowingMicFab(
                    isListening = coachSpeechState.isListening,
                    contentDescription = if (coachSpeechState.isListening) {
                        if (isAr) "إيقاف وحفظ التلاوة" else "Stop & Save Recitation"
                    } else {
                        if (isAr) "بدء التلاوة الحية" else "Start Live Recitation"
                    },
                    onClick = triggerMicToggle,
                    modifier = Modifier.testTag("mushaf_live_mic_fab")
                )
            }
        }
        }
    }

    if (showQuickFindDialog) {
        var ayahJumpText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showQuickFindDialog = false },
            title = {
                Text(
                    if (isAr) "الانتقال أو البحث الصوتي" else "Jump to Ayah or Voice Search",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = ayahJumpText,
                        onValueChange = { ayahJumpText = it.filter(Char::isDigit) },
                        label = {
                            Text(
                                if (isAr) "رقم الآية (1–${detail.ayahs.size})" else "Ayah Number (1–${detail.ayahs.size})"
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            showQuickFindDialog = false
                            onOpenVoiceSearch()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isAr) "فتح البحث الصوتي في القرآن" else "Open Voice Quran Search")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val targetNum = ayahJumpText.toIntOrNull()?.coerceIn(1, detail.ayahs.size)
                        if (targetNum != null) {
                            val pageIdx = ayahPages.indexOfFirst { page ->
                                page.any { it.numberInSurah == targetNum }
                            }
                            if (pageIdx >= 0) currentPageIndex = pageIdx
                            focusedAyah = detail.ayahs.firstOrNull { it.numberInSurah == targetNum }
                        }
                        showQuickFindDialog = false
                    }
                ) {
                    Text(if (isAr) "انتقال" else "Go")
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuickFindDialog = false }) {
                    Text(if (isAr) "إلغاء" else "Cancel")
                }
            }
        )
    }

    if (showLearningToolsSheet) {
        var manualTextInput by remember { mutableStateOf("") }
        val isPlayingSurah = audioState.kind == AudioSourceKind.QURAN && audioState.isPlaying
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(onClick = { showLearningToolsSheet = false })
                .testTag("mushaf_learning_tools_sheet")
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .clickable(enabled = false, onClick = {})
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "استوديو تعلم وتلاوة القرآن" else "Quran Learning & Recitation Studio",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { showLearningToolsSheet = false }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isAr) "إغلاق" else "Close"
                            )
                        }
                    }

                    // Audio Listen & Repeat Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val startIdx = detail.ayahs.indexOfFirst {
                                    it.numberInSurah == (tajweedFocusAyah?.numberInSurah ?: pageStartAyah)
                                }.coerceAtLeast(0)
                                if (audioState.kind == AudioSourceKind.QURAN) {
                                    onTogglePlayPause()
                                } else {
                                    onPlayAyah(detail, startIdx)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isPlayingSurah) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (isPlayingSurah) {
                                    if (isAr) "إيقاف التلاوة" else "Pause Audio"
                                } else {
                                    if (isAr) "استماع للآيات" else "Listen Audio"
                                }
                            )
                        }
                        OutlinedButton(
                            onClick = { onToggleRepeat(!audioState.isRepeatEnabled) }
                        ) {
                            Text(
                                if (audioState.isRepeatEnabled) {
                                    if (isAr) "التكرار: يعمل" else "Loop: On"
                                } else {
                                    if (isAr) "تكرار الآية" else "Repeat"
                                }
                            )
                        }
                    }

                    // Mushaf Theme Switcher
                    OutlinedButton(
                        onClick = onToggleMushafTheme,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (mushafDarkStyle) {
                                if (isAr) "تبديل إلى ورق المصحف الكلاسيكي" else "Switch to Classic Cream Paper"
                            } else {
                                if (isAr) "تبديل إلى المصحف الداكن (ترتيل)" else "Switch to Dark Tarteel Mushaf"
                            }
                        )
                    }

                    // Text-Input Recitation Evaluation Fallback
                    Text(
                        text = if (isAr) "تسميع كتابي فوري للآيات الظاهرة:" else "Check Typed Recitation on This Page:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = manualTextInput,
                        onValueChange = { manualTextInput = it },
                        label = { Text(if (isAr) "اكتب ما تحفظه للتصحيح..." else "Type memorized Arabic words...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mushaf_manual_recite_input")
                    )
                    Button(
                        onClick = {
                            if (manualTextInput.isNotBlank()) {
                                onSyncCoachSurah(detail, pageStartAyah, pageEndAyah)
                                onSubmitManualTranscript(manualTextInput)
                                showLearningToolsSheet = false
                            }
                        },
                        enabled = manualTextInput.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mushaf_manual_recite_submit")
                    ) {
                        Text(if (isAr) "تصحيح التلاوة على المصحف" else "Check Recitation on Mushaf")
                    }

                    // Direct Shortcuts to Learning Modules
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                showLearningToolsSheet = false
                                onOpenQuranExams()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAr) "الاختبارات (٧)" else "Exams (7)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                showLearningToolsSheet = false
                                onOpenTajweedCoach()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAr) "مدرب التجويد" else "Tajweed", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                showLearningToolsSheet = false
                                onOpenMistakeHistory()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAr) "سجل الأخطاء" else "Mistakes", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                showLearningToolsSheet = false
                                onOpenQuranGoals()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isAr) "الأهداف والإحصاء" else "Goals", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MushafCircleActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean,
    pillBg: Color,
    borderColor: Color,
    activeColor: Color,
    inkPrimary: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = if (active) activeColor.copy(alpha = 0.22f) else pillBg,
        border = BorderStroke(1.dp, if (active) activeColor else borderColor),
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) activeColor else inkPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun MushafGlowingMicFab(
    isListening: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulse = if (isListening) {
        val transition = rememberInfiniteTransition(label = "mushaf_mic_glow")
        val animated by transition.animateFloat(
            initialValue = 0.88f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
        animated
    } else {
        0.96f
    }
    val coreColor = if (isListening) Color(0xFFEF4444) else Color(0xFF34D399)
    val glowColor = if (isListening) Color(0xFFF87171) else Color(0xFF6EE7B7)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(72.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.55f),
                        glowColor.copy(alpha = 0.16f),
                        Color.Transparent
                    )
                ),
                radius = (size.minDimension / 2f) * pulse
            )
        }
        Surface(
            shape = CircleShape,
            color = coreColor,
            shadowElevation = 6.dp,
            modifier = Modifier.size(56.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                    contentDescription = contentDescription,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

private data class MushafPaletteColors(
    val canvasBg: Color,
    val topBarBg: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val borderColor: Color,
    val pillBg: Color,
    val hiddenWordBg: Color,
    val bannerOuterStroke: Color,
    val bannerInnerFill: Color,
    val bannerFiligreeFill: Color,
    val bannerTextColor: Color,
    val ayahRingColor: Color,
    val ayahHighlightBg: Color,
    val isLightInk: Boolean
)

private fun resolveMushafPaletteColors(
    readingPalette: ReadingPalette,
    mushafDarkStyle: Boolean
): MushafPaletteColors = when (readingPalette) {
    ReadingPalette.WARM_NIGHT -> MushafPaletteColors(
        canvasBg = WarmNightBackground,
        topBarBg = WarmNightSurface,
        inkPrimary = WarmNightTextPrimary,
        inkSecondary = WarmNightTextSecondary,
        borderColor = WarmNightOutline,
        pillBg = WarmNightSurfaceVariant,
        hiddenWordBg = WarmNightSurfaceVariant,
        bannerOuterStroke = WarmNightOutline,
        bannerInnerFill = WarmNightSurface,
        bannerFiligreeFill = WarmNightTextSecondary,
        bannerTextColor = WarmNightTextPrimary,
        ayahRingColor = WarmNightTextSecondary,
        ayahHighlightBg = WarmNightPrimary.copy(alpha = 0.22f),
        isLightInk = true
    )
    ReadingPalette.MUTED_DAY -> MushafPaletteColors(
        canvasBg = MutedDayBackground,
        topBarBg = MutedDaySurface,
        inkPrimary = MutedDayTextPrimary,
        inkSecondary = MutedDayTextSecondary,
        borderColor = MutedDayOutline,
        pillBg = MutedDaySurfaceVariant,
        hiddenWordBg = MutedDaySurfaceVariant,
        bannerOuterStroke = MutedDayOutline,
        bannerInnerFill = MutedDaySurface,
        bannerFiligreeFill = MutedDayTextSecondary,
        bannerTextColor = MutedDayTextPrimary,
        ayahRingColor = MutedDayTextSecondary,
        ayahHighlightBg = MutedDayPrimary.copy(alpha = 0.22f),
        isLightInk = false
    )
    ReadingPalette.SEPIA_READING -> MushafPaletteColors(
        canvasBg = SepiaBackground,
        topBarBg = SepiaSurface,
        inkPrimary = SepiaTextPrimary,
        inkSecondary = SepiaTextSecondary,
        borderColor = SepiaOutline,
        pillBg = SepiaSurfaceVariant,
        hiddenWordBg = SepiaSurfaceVariant,
        bannerOuterStroke = SepiaOutline,
        bannerInnerFill = SepiaSurface,
        bannerFiligreeFill = SepiaTextSecondary,
        bannerTextColor = SepiaTextPrimary,
        ayahRingColor = SepiaTextSecondary,
        ayahHighlightBg = SepiaPrimary.copy(alpha = 0.22f),
        isLightInk = false
    )
    ReadingPalette.DEFAULT -> if (mushafDarkStyle) {
        MushafPaletteColors(
            canvasBg = Color(0xFF141514),
            topBarBg = Color(0xFF1C1D1B),
            inkPrimary = Color(0xFFF3F0E8),
            inkSecondary = Color(0xFFA8ABA3),
            borderColor = Color(0xFF3A3C37),
            pillBg = Color(0xFF262724),
            hiddenWordBg = Color(0xFF282B27),
            bannerOuterStroke = Color(0xFFE7E2D4),
            bannerInnerFill = Color(0xFF1A1B19),
            bannerFiligreeFill = Color(0xFFDAD5C6),
            bannerTextColor = Color(0xFFF6F3EB),
            ayahRingColor = Color(0xFFCBC8BD),
            ayahHighlightBg = Color(0xFF22C58B).copy(alpha = 0.14f),
            isLightInk = true
        )
    } else {
        MushafPaletteColors(
            canvasBg = Color(0xFFFAF5E8),
            topBarBg = Color(0xFFF1E9D4),
            inkPrimary = Color(0xFF1D241C),
            inkSecondary = Color(0xFF5D6358),
            borderColor = Color(0xFFD5C6A1),
            pillBg = Color(0xFFEAE0C6),
            hiddenWordBg = Color(0xFFE6DEC5),
            bannerOuterStroke = Color(0xFF2F3E2E),
            bannerInnerFill = Color(0xFFF3EBCE),
            bannerFiligreeFill = Color(0xFF3A4D39),
            bannerTextColor = Color(0xFF1F2B1D),
            ayahRingColor = Color(0xFF3E563C),
            ayahHighlightBg = Color(0xFF22C58B).copy(alpha = 0.14f),
            isLightInk = false
        )
    }
}

@Composable
fun MushafSurahBanner(
    surahArabicName: String,
    mushafDarkStyle: Boolean,
    modifier: Modifier = Modifier,
    outerStrokeOverride: Color? = null,
    innerFillOverride: Color? = null,
    filigreeFillOverride: Color? = null,
    textColorOverride: Color? = null
) {
    val quranFont = rememberUthmaniFamily(AmiriFontFamily)
    val outerStroke = outerStrokeOverride ?: if (mushafDarkStyle) Color(0xFFE7E2D4) else Color(0xFF2F3E2E)
    val innerFill = innerFillOverride ?: if (mushafDarkStyle) Color(0xFF1A1B19) else Color(0xFFF3EBCE)
    val filigreeFill = filigreeFillOverride ?: if (mushafDarkStyle) Color(0xFFDAD5C6) else Color(0xFF3A4D39)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.height(50.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Outer double frame
            drawRect(
                color = outerStroke,
                topLeft = Offset(2f, 2f),
                size = Size(w - 4f, h - 4f),
                style = Stroke(width = 2.dp.toPx())
            )
            drawRect(
                color = outerStroke.copy(alpha = 0.7f),
                topLeft = Offset(7f, 7f),
                size = Size(w - 14f, h - 14f),
                style = Stroke(width = 1.dp.toPx())
            )
            // Side ornate filigree panels + side medallions
            val medallionRadius = h * 0.28f
            val leftMedallionX = w * 0.18f
            val rightMedallionX = w * 0.82f
            val centerY = h / 2f

            // Botanical scroll arcs on left & right wings
            val step = 12.dp.toPx()
            var x = 14f
            while (x < w * 0.28f) {
                drawArc(
                    color = filigreeFill.copy(alpha = 0.45f),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(x, h * 0.24f),
                    size = Size(step, h * 0.52f),
                    style = Stroke(width = 1.1.dp.toPx())
                )
                drawArc(
                    color = filigreeFill.copy(alpha = 0.45f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w - x - step, h * 0.24f),
                    size = Size(step, h * 0.52f),
                    style = Stroke(width = 1.1.dp.toPx())
                )
                x += step * 0.9f
            }

            // Central dark pointed cartouche
            val cartouchePath = Path().apply {
                moveTo(w * 0.27f, centerY)
                quadraticTo(w * 0.30f, h * 0.14f, w * 0.35f, h * 0.14f)
                lineTo(w * 0.65f, h * 0.14f)
                quadraticTo(w * 0.70f, h * 0.14f, w * 0.73f, centerY)
                quadraticTo(w * 0.70f, h * 0.86f, w * 0.65f, h * 0.86f)
                lineTo(w * 0.35f, h * 0.86f)
                quadraticTo(w * 0.30f, h * 0.86f, w * 0.27f, centerY)
                close()
            }
            drawPath(cartouchePath, color = innerFill)
            drawPath(cartouchePath, color = outerStroke, style = Stroke(width = 1.6.dp.toPx()))

            // Side circular medallions
            listOf(leftMedallionX, rightMedallionX).forEach { cx ->
                drawCircle(color = innerFill, radius = medallionRadius, center = Offset(cx, centerY))
                drawCircle(
                    color = outerStroke,
                    radius = medallionRadius,
                    center = Offset(cx, centerY),
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }
        }
        Text(
            text = surahArabicName,
            fontFamily = quranFont,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = textColorOverride ?: if (mushafDarkStyle) Color(0xFFF6F3EB) else Color(0xFF1F2B1D),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun MushafAyahRosette(
    ayahNumber: Int,
    darkStyle: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit,
    ringColorOverride: Color? = null,
    textColorOverride: Color? = null
) {
    val quranFont = rememberUthmaniFamily(AmiriFontFamily)
    val ringColor = when {
        highlighted -> Color(0xFF22C58B)
        ringColorOverride != null -> ringColorOverride
        darkStyle -> Color(0xFFCBC8BD)
        else -> Color(0xFF3E563C)
    }
    val textColor = when {
        highlighted -> Color(0xFF22C58B)
        textColorOverride != null -> textColorOverride
        darkStyle -> Color(0xFFF3F0E8)
        else -> Color(0xFF1D241C)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("mushaf_ayah_rosette_$ayahNumber")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension * 0.41f
            val center = Offset(size.width / 2f, size.height / 2f)
            // Scalloped 8-petal Islamic ayah rosette outline
            val petalPath = Path()
            val pts = 16
            for (i in 0 until pts) {
                val angle = Math.toRadians((i * 360.0 / pts) - 90.0)
                val rad = if (i % 2 == 0) r * 1.08f else r * 0.88f
                val px = center.x + (rad * cos(angle)).toFloat()
                val py = center.y + (rad * sin(angle)).toFloat()
                if (i == 0) petalPath.moveTo(px, py) else petalPath.lineTo(px, py)
            }
            petalPath.close()
            drawPath(petalPath, color = ringColor, style = Stroke(width = 1.3.dp.toPx()))
            drawCircle(
                color = ringColor.copy(alpha = 0.72f),
                radius = r * 0.72f,
                center = center,
                style = Stroke(width = 0.9.dp.toPx())
            )
            // Top ornament crown dot
            drawCircle(
                color = ringColor,
                radius = 1.6.dp.toPx(),
                center = Offset(center.x, center.y - r * 1.16f)
            )
        }
        Text(
            text = toArabicIndicDigits(ayahNumber),
            fontFamily = quranFont,
            fontSize = if (ayahNumber >= 100) 10.sp else 12.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

private fun resolveTajweedWordAccent(word: String, darkStyle: Boolean): Color? {
    val qalqalahChars = setOf('ق', 'ط', 'ب', 'ج', 'د')
    val norm = QuranAiRecognitionEngine.normalizeQuranArabic(word)
    return when {
        word.contains('\u0653') || word.contains("آ") -> {
            if (darkStyle) Color(0xFFF59E0B) else Color(0xFFB45309) // Madd
        }
        word.contains("نّ") || word.contains("مّ") ||
            (word.contains('\u0651') && (word.contains('ن') || word.contains('م'))) -> {
            if (darkStyle) Color(0xFF34D399) else Color(0xFF047857) // Ghunnah
        }
        word.contains('\u0652') && norm.any { it in qalqalahChars } -> {
            if (darkStyle) Color(0xFF38BDF8) else Color(0xFF0369A1) // Qalqalah
        }
        else -> null
    }
}
