package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.example.audio.AudioPlaybackState
import com.example.audio.AudioSourceKind
import com.example.data.model.AppLanguage
import com.example.data.model.AyahItem
import com.example.data.model.OfflineStorageSummary
import com.example.data.model.ReadingPalette
import com.example.data.model.SurahDetail
import com.example.data.model.SurahSummary
import com.example.data.model.UserPreferences
import com.example.data.model.VerseSearchMatch
import com.example.data.repository.IslamicContentProvider
import com.example.data.repository.NoorixRepository
import com.example.data.repository.QuranReadingTrackerState
import com.example.data.repository.TafsirKnowledgeRepository
import com.example.qurancoach.LiveCoachUiState
import com.example.qurancoach.LiveSpeechState
import com.example.qurancoach.ReaderCoachOverlayState
import com.example.ui.components.GlassCard
import com.example.ui.components.MushafPageReader
import com.example.ui.components.VexoraFooter
import com.example.ui.components.toArabicIndicDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CoachCorrectGreen
import com.example.ui.theme.NightReaderBorder
import com.example.ui.theme.NightReaderCard
import com.example.ui.theme.NightReaderSecondary
import com.example.ui.theme.NightReaderSurface
import com.example.ui.theme.NightReaderText
import com.example.ui.viewmodel.SurahDetailUiState
import com.example.ui.viewmodel.SurahListUiState
import kotlin.math.roundToInt

@Composable
fun QuranScreen(
    preferences: UserPreferences,
    isOnline: Boolean,
    storageSummary: OfflineStorageSummary,
    surahListState: SurahListUiState,
    surahDetailState: SurahDetailUiState,
    activeAyahIndex: Int,
    audioState: AudioPlaybackState,
    verseSearchResults: List<VerseSearchMatch>,
    isSearchingVerses: Boolean,
    onRetrySurahList: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onCloseReader: () -> Unit,
    onPlayAyah: (SurahDetail, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleRepeat: (Boolean) -> Unit,
    onNextSurah: (Int) -> Unit,
    onSelectReciter: (String) -> Unit,
    onChangeFontSize: (Float) -> Unit,
    onToggleBookmark: (SurahSummary, AyahItem) -> Unit,
    onSearchVerses: (String) -> Unit,
    onSpeakText: (String, String, String) -> Unit,
    onOpenDownloadCenter: () -> Unit,
    onDownloadSurahAudio: (Int) -> Unit,
    onDownloadSurahText: (Int) -> Unit,
    initialAudioMode: Boolean = false,
    quranTracker: QuranReadingTrackerState = QuranReadingTrackerState(),
    surahAyahCounts: Map<Int, Int> = emptyMap(),
    onToggleSurahCompleted: (Int) -> Unit = {},
    onToggleNightComfort: (Boolean) -> Unit = {},
    readerOverlay: ReaderCoachOverlayState = ReaderCoachOverlayState(),
    onToggleReaderInlineHide: (Boolean, Float) -> Unit = { _, _ -> },
    onToggleRevealReaderWord: (String) -> Unit = {},
    onSetReaderLoopRange: (Boolean, Int, Int, Int) -> Unit = { _, _, _, _ -> },
    onOpenVoiceQuranSearch: () -> Unit = {},
    onOpenCoachForSurah: (Int) -> Unit = {},
    onToggleFavoriteReciter: (String) -> Unit = {},
    onSeekAudioTo: (Int) -> Unit = {},
    onSetPlaybackSpeed: (Float) -> Unit = {},
    coachLiveState: LiveCoachUiState = LiveCoachUiState(),
    coachSpeechState: LiveSpeechState = LiveSpeechState(),
    onSyncCoachSurah: (SurahDetail, Int, Int) -> Unit = { _, _, _ -> },
    onStartLiveRecitation: () -> Unit = {},
    onStopAndSaveRecitation: () -> Unit = {},
    onToggleCoachSmartHifz: (Boolean) -> Unit = {},
    onSetCoachHidePercentage: (Float) -> Unit = {},
    onRevealNextCoachWord: () -> Unit = {},
    onRevealAllCoachWords: () -> Unit = {},
    onToggleCoachTokenHidden: (Int) -> Unit = {},
    onSubmitManualCoachTranscript: (String) -> Unit = {},
    onOpenQuranExams: () -> Unit = {},
    onOpenTajweedCoach: () -> Unit = {},
    onOpenMistakeHistory: () -> Unit = {},
    onOpenQuranGoals: () -> Unit = {},
    onIncrementPagesRead: () -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val isAr = preferences.language == AppLanguage.ARABIC

    BackHandler(enabled = surahDetailState !is SurahDetailUiState.Idle || onBack != null) {
        if (surahDetailState !is SurahDetailUiState.Idle) {
            onCloseReader()
        } else {
            onBack?.invoke()
        }
    }

    if (surahDetailState !is SurahDetailUiState.Idle) {
        SurahReaderView(
            preferences = preferences,
            isOnline = isOnline,
            storageSummary = storageSummary,
            surahDetailState = surahDetailState,
            activeAyahIndex = activeAyahIndex,
            audioState = audioState,
            initialAudioMode = initialAudioMode,
            isSurahRead = (surahDetailState as? SurahDetailUiState.Success)?.detail?.summary?.number in quranTracker.readSurahNumbers,
            quranPagesReadToday = quranTracker.pagesReadToday,
            quranDailyPagesTarget = quranTracker.dailyPagesTarget,
            onToggleSurahCompleted = onToggleSurahCompleted,
            onIncrementPagesRead = onIncrementPagesRead,
            onBack = onCloseReader,
            onPlayAyah = onPlayAyah,
            onTogglePlayPause = onTogglePlayPause,
            onToggleRepeat = onToggleRepeat,
            onNextSurah = onNextSurah,
            onSelectReciter = onSelectReciter,
            onChangeFontSize = onChangeFontSize,
            onToggleBookmark = onToggleBookmark,
            onSpeakText = onSpeakText,
            onDownloadSurahAudio = onDownloadSurahAudio,
            onDownloadSurahText = onDownloadSurahText,
            onToggleNightComfort = onToggleNightComfort,
            readerOverlay = readerOverlay,
            onToggleReaderInlineHide = onToggleReaderInlineHide,
            onToggleRevealReaderWord = onToggleRevealReaderWord,
            onSetReaderLoopRange = onSetReaderLoopRange,
            onOpenCoachForSurah = onOpenCoachForSurah,
            onSeekAudioTo = onSeekAudioTo,
            onSetPlaybackSpeed = onSetPlaybackSpeed,
            coachLiveState = coachLiveState,
            coachSpeechState = coachSpeechState,
            onSyncCoachSurah = onSyncCoachSurah,
            onStartLiveRecitation = onStartLiveRecitation,
            onStopAndSaveRecitation = onStopAndSaveRecitation,
            onToggleCoachSmartHifz = onToggleCoachSmartHifz,
            onSetCoachHidePercentage = onSetCoachHidePercentage,
            onRevealNextCoachWord = onRevealNextCoachWord,
            onRevealAllCoachWords = onRevealAllCoachWords,
            onToggleCoachTokenHidden = onToggleCoachTokenHidden,
            onSubmitManualCoachTranscript = onSubmitManualCoachTranscript,
            onOpenQuranExams = onOpenQuranExams,
            onOpenTajweedCoach = onOpenTajweedCoach,
            onOpenMistakeHistory = onOpenMistakeHistory,
            onOpenQuranGoals = onOpenQuranGoals,
            onOpenVoiceQuranSearch = onOpenVoiceQuranSearch,
            onRetry = { onOpenSurah(preferences.lastSurahNumber) }
        )
        return
    }

    var searchQuery by remember { mutableStateOf("") }
    var reciterSearch by remember { mutableStateOf("") }
    var selectedJuzFilter by remember { mutableIntStateOf(0) } // 0 = All 114
    var showBookmarksOnly by remember { mutableStateOf(false) }
    var showAudioDownloadedOnly by remember(initialAudioMode) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + Continue Reading
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isAr) "رجوع" else "Back",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = if (initialAudioMode) {
                            if (isAr) "تلاوات القرآن الصوتية" else "Quran Audio Recitations"
                        } else {
                            if (isAr) "القرآن الكريم" else "The Holy Quran"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) {
                                "آخر موضع قراءة: سورة ${preferences.lastSurahNumber} • آية ${preferences.lastAyahNumber}"
                            } else {
                                "Last read: Surah ${preferences.lastSurahNumber}, Ayah ${preferences.lastAyahNumber}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Button(
                        onClick = { onOpenSurah(preferences.lastSurahNumber) },
                        modifier = Modifier.testTag("continue_quran_button")
                    ) {
                        Text(if (isAr) "متابعة" else "Resume")
                    }
                }
                val khatmahPct = quranTracker.completionPercent(surahAyahCounts)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isAr) {
                        "تقدم الختمة: $khatmahPct% • ${quranTracker.readSurahNumbers.size}/114 سورة • الختمات: ${quranTracker.khatmahCount}"
                    } else {
                        "Khatmah Progress: $khatmahPct% • ${quranTracker.readSurahNumbers.size}/114 Surahs • Completed: ${quranTracker.khatmahCount}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF059669),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.testTag("quran_khatmah_summary_text")
                )

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        onSearchVerses(it)
                    },
                    label = {
                        Text(
                            if (isAr) "ابحث عن سورة أو آية..." else "Search Surahs or verses (2+ chars)..."
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                searchQuery = ""
                                onSearchVerses("")
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_search_input")
                )

                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        FilterChip(
                            selected = !showBookmarksOnly && !showAudioDownloadedOnly && selectedJuzFilter == 0,
                            onClick = {
                                showBookmarksOnly = false
                                showAudioDownloadedOnly = false
                                selectedJuzFilter = 0
                            },
                            label = { Text(if (isAr) "جميع السور (١١٤)" else "All Surahs (114)") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = showAudioDownloadedOnly && !showBookmarksOnly,
                            onClick = {
                                showBookmarksOnly = false
                                showAudioDownloadedOnly = !showAudioDownloadedOnly
                            },
                            label = {
                                Text(
                                    if (isAr) {
                                        "الصوت المحمّل (${storageSummary.quranAudioSurahsDownloaded})"
                                    } else {
                                        "Audio Saved (${storageSummary.quranAudioSurahsDownloaded})"
                                    }
                                )
                            }
                        )
                    }
                    item {
                        FilterChip(
                            selected = showBookmarksOnly,
                            onClick = { showBookmarksOnly = !showBookmarksOnly },
                            label = {
                                Text(
                                    if (isAr) {
                                        "العلامات (${preferences.bookmarks.size})"
                                    } else {
                                        "Bookmarks (${preferences.bookmarks.size})"
                                    }
                                )
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_juz_filter_row"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedJuzFilter == 0,
                            onClick = { selectedJuzFilter = 0 },
                            label = { Text(if (isAr) "كل الأجزاء (٣٠)" else "All 30 Juz") }
                        )
                    }
                    items(NoorixRepository.juzRanges, key = { it.juzNumber }) { juz ->
                        FilterChip(
                            selected = selectedJuzFilter == juz.juzNumber,
                            onClick = {
                                selectedJuzFilter = if (selectedJuzFilter == juz.juzNumber) 0 else juz.juzNumber
                                showBookmarksOnly = false
                            },
                            label = {
                                Text(
                                    if (isAr) "جزء ${juz.juzNumber} • ${juz.nameAr}" else "Juz ${juz.juzNumber} (${juz.nameEn})"
                                )
                            }
                        )
                    }
                }
                if (initialAudioMode) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val allReciters = remember(preferences.favoriteReciterIds) {
                        IslamicContentProvider.quranReciters.sortedByDescending {
                            it.editionId in preferences.favoriteReciterIds
                        }
                    }
                    val visibleReciters = remember(reciterSearch, allReciters) {
                        val rq = reciterSearch.trim().lowercase()
                        if (rq.isBlank()) allReciters else allReciters.filter {
                            it.nameEn.lowercase().contains(rq) ||
                                it.nameAr.contains(rq) ||
                                it.countryAr.contains(rq) ||
                                it.countryEn.lowercase().contains(rq)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isAr) "دليل القراء (${toArabicIndicDigits(allReciters.size)} قارئاً):" else "${allReciters.size} Reciters Directory:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(
                            onClick = { onOpenSurah(preferences.lastAudioSurahNumber) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                if (isAr) "استئناف سورة ${preferences.lastAudioSurahNumber}" else "Resume Surah ${preferences.lastAudioSurahNumber}",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                    OutlinedTextField(
                        value = reciterSearch,
                        onValueChange = { reciterSearch = it },
                        label = { Text(if (isAr) "ابحث عن قارئ بالاسم أو البلد..." else "Search ${allReciters.size} reciters by name or country...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reciter_search_input")
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("reciters_directory_row")
                    ) {
                        items(visibleReciters, key = { it.editionId }) { reciter ->
                            val selected = preferences.selectedReciterId == reciter.editionId
                            val isFav = reciter.editionId in preferences.favoriteReciterIds
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                },
                                border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectReciter(reciter.editionId) }
                                    .testTag("reciter_card_${reciter.editionId}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = if (isAr) reciter.nameAr else reciter.nameEn,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (isAr) {
                                                "${reciter.styleAr} • ${reciter.countryAr}"
                                            } else {
                                                "${reciter.styleEn} • ${reciter.countryEn}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { onToggleFavoriteReciter(reciter.editionId) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = "Favorite Reciter",
                                            tint = if (isFav) Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (audioState.kind == AudioSourceKind.QURAN) {
                        Spacer(modifier = Modifier.height(8.dp))
                        AudioProPlayerControlsBar(
                            isAr = isAr,
                            audioState = audioState,
                            onTogglePlayPause = onTogglePlayPause,
                            onToggleRepeat = onToggleRepeat,
                            onSeekAudioTo = onSeekAudioTo,
                            onSetPlaybackSpeed = onSetPlaybackSpeed
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenDownloadCenter,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quran_open_downloads_button")
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (isAr) {
                                "التنزيلات (${storageSummary.quranTextSurahsDownloaded}/114)"
                            } else {
                                "Downloads (${storageSummary.quranTextSurahsDownloaded}/114)"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenVoiceQuranSearch,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quran_voice_search_btn")
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (isAr) "بحث صوتي" else "Voice Search",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isAr) "تعلم القرآن والتلاوة الذكية:" else "Quran Learning & Recitation:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_learning_studio_row")
                ) {
                    item {
                        FilterChip(
                            selected = false,
                            onClick = { onOpenCoachForSurah(preferences.lastSurahNumber) },
                            leadingIcon = { Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(if (isAr) "تسميع وتلاوة حية" else "Live Recitation") },
                            modifier = Modifier.testTag("quran_hub_live_coach_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onOpenTajweedCoach,
                            leadingIcon = { Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(if (isAr) "تعلم التجويد" else "Tajweed Coach") },
                            modifier = Modifier.testTag("quran_hub_tajweed_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onOpenQuranExams,
                            label = { Text(if (isAr) "الاختبارات (٧)" else "Exams (7)") },
                            modifier = Modifier.testTag("quran_hub_exams_chip")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onOpenMistakeHistory,
                            label = { Text(if (isAr) "الأخطاء" else "Mistakes") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = onOpenQuranGoals,
                            label = { Text(if (isAr) "أهداف الحفظ" else "Hifz Goals") }
                        )
                    }
                }
            }
        }

        // Verse Search Results if query >= 2
        if (searchQuery.trim().length >= 2 && !showBookmarksOnly) {
            item {
                Text(
                    text = if (isAr) "نتائج البحث في الآيات" else "Verse Search Matches",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (isSearchingVerses) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp))
                    }
                }
            } else if (verseSearchResults.isNotEmpty()) {
                items(verseSearchResults.take(8)) { match ->
                    GlassCard(onClick = { onOpenSurah(match.surahNumber) }) {
                        Text(
                            text = if (isAr) {
                                "${match.surahArabicName} • ${match.surahNumber}:${match.ayahNumberInSurah}"
                            } else {
                                "${match.surahEnglishName} (${match.surahArabicName}) • ${match.surahNumber}:${match.ayahNumberInSurah}"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = match.textSnippet,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Bookmarks tab
        if (showBookmarksOnly) {
            if (preferences.bookmarks.isEmpty()) {
                item {
                    GlassCard {
                        Text(
                            text = if (isAr) {
                                "لا توجد علامات مرجعية محفوظة بعد. افتح أي سورة واضغط على أيقونة الحفظ."
                            } else {
                                "No saved bookmarks yet. Open any Surah and tap the bookmark icon on an Ayah."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                items(preferences.bookmarks) { bm ->
                    GlassCard(onClick = { onOpenSurah(bm.surahNumber) }) {
                        Text(
                            text = if (isAr) {
                                "${bm.surahArabicName} • (${bm.surahNumber}:${bm.ayahNumber})"
                            } else {
                                "${bm.surahArabicName} • ${bm.surahEnglishName} (${bm.surahNumber}:${bm.ayahNumber})"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = bm.arabicSnippet,
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            when (surahListState) {
                is SurahListUiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }

                is SurahListUiState.Error -> {
                    item {
                        GlassCard {
                            Text(
                                text = surahListState.message,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = onRetrySurahList) {
                                Text(if (isAr) "إعادة المحاولة" else "Retry")
                            }
                        }
                    }
                }

                is SurahListUiState.Success -> {
                    val q = searchQuery.trim().lowercase()
                    val juzRange = if (selectedJuzFilter in 1..30) {
                        NoorixRepository.juzRanges.firstOrNull { it.juzNumber == selectedJuzFilter }
                    } else {
                        null
                    }
                    val baseList = surahListState.surahs.filter { surah ->
                        val audioOk = !showAudioDownloadedOnly || (surah.number in storageSummary.downloadedAudioSurahNumbers)
                        val juzOk = juzRange == null || (surah.number in juzRange.startSurah..juzRange.endSurah)
                        audioOk && juzOk
                    }
                    val filtered = if (q.isEmpty()) {
                        baseList
                    } else {
                        baseList.filter {
                            it.englishName.lowercase().contains(q) ||
                                it.englishTranslation.lowercase().contains(q) ||
                                it.arabicName.contains(q) ||
                                it.number.toString() == q
                        }
                    }

                    items(filtered, key = { it.number }) { surah ->
                        val isTextOffline = surah.number in storageSummary.downloadedQuranSurahNumbers
                        val isAudioOffline = surah.number in storageSummary.downloadedAudioSurahNumbers
                        GlassCard(
                            onClick = { onOpenSurah(surah.number) },
                            modifier = Modifier.testTag("surah_item_${surah.number}")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${surah.number}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    val revType = if (isAr) {
                                        if (surah.revelationType.equals("Meccan", ignoreCase = true)) "مكية" else "مدنية"
                                    } else {
                                        surah.revelationType
                                    }
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = if (isAr) surah.arabicName else surah.englishName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (surah.number in quranTracker.readSurahNumbers) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Surah Completed",
                                                    tint = Color(0xFF10B981),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            if (isTextOffline || isAudioOffline) {
                                                Icon(
                                                    imageVector = Icons.Default.CloudDone,
                                                    contentDescription = "Available Offline",
                                                    tint = Color(0xFF059669),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (isAr) {
                                                "$revType • ${surah.numberOfAyahs} آية${if (isAudioOffline) " • صوت أوفلاين" else ""}"
                                            } else {
                                                "${surah.englishTranslation} • ${surah.numberOfAyahs} Ayahs${if (isAudioOffline) " • Audio Offline" else ""}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isAudioOffline) Color(0xFF059669) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (!isAr) {
                                    Text(
                                        text = surah.arabicName,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 22.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}

@Composable
private fun SurahReaderView(
    preferences: UserPreferences,
    isOnline: Boolean,
    storageSummary: OfflineStorageSummary,
    surahDetailState: SurahDetailUiState,
    activeAyahIndex: Int,
    audioState: AudioPlaybackState,
    initialAudioMode: Boolean = false,
    isSurahRead: Boolean = false,
    quranPagesReadToday: Int = 0,
    quranDailyPagesTarget: Int = 4,
    onToggleSurahCompleted: (Int) -> Unit = {},
    onIncrementPagesRead: () -> Unit = {},
    onBack: () -> Unit,
    onPlayAyah: (SurahDetail, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleRepeat: (Boolean) -> Unit,
    onNextSurah: (Int) -> Unit,
    onSelectReciter: (String) -> Unit,
    onChangeFontSize: (Float) -> Unit,
    onToggleBookmark: (SurahSummary, AyahItem) -> Unit,
    onSpeakText: (String, String, String) -> Unit,
    onDownloadSurahAudio: (Int) -> Unit,
    onDownloadSurahText: (Int) -> Unit,
    onToggleNightComfort: (Boolean) -> Unit = {},
    readerOverlay: ReaderCoachOverlayState = ReaderCoachOverlayState(),
    onToggleReaderInlineHide: (Boolean, Float) -> Unit = { _, _ -> },
    onToggleRevealReaderWord: (String) -> Unit = {},
    onSetReaderLoopRange: (Boolean, Int, Int, Int) -> Unit = { _, _, _, _ -> },
    onOpenCoachForSurah: (Int) -> Unit = {},
    onSeekAudioTo: (Int) -> Unit = {},
    onSetPlaybackSpeed: (Float) -> Unit = {},
    coachLiveState: LiveCoachUiState = LiveCoachUiState(),
    coachSpeechState: LiveSpeechState = LiveSpeechState(),
    onSyncCoachSurah: (SurahDetail, Int, Int) -> Unit = { _, _, _ -> },
    onStartLiveRecitation: () -> Unit = {},
    onStopAndSaveRecitation: () -> Unit = {},
    onToggleCoachSmartHifz: (Boolean) -> Unit = {},
    onSetCoachHidePercentage: (Float) -> Unit = {},
    onRevealNextCoachWord: () -> Unit = {},
    onRevealAllCoachWords: () -> Unit = {},
    onToggleCoachTokenHidden: (Int) -> Unit = {},
    onSubmitManualCoachTranscript: (String) -> Unit = {},
    onOpenQuranExams: () -> Unit = {},
    onOpenTajweedCoach: () -> Unit = {},
    onOpenMistakeHistory: () -> Unit = {},
    onOpenQuranGoals: () -> Unit = {},
    onOpenVoiceQuranSearch: () -> Unit = {},
    onRetry: () -> Unit
) {
    val context = LocalContext.current
    val isAr = preferences.language == AppLanguage.ARABIC
    var isMushafMode by remember(initialAudioMode) { mutableStateOf(!initialAudioMode) }
    var mushafDarkStyle by remember { mutableStateOf(preferences.nightComfortReader) }
    var showSettings by remember { mutableStateOf(false) }
    var showHifzBar by remember { mutableStateOf(false) }
    var showTranslation by remember(isAr) { mutableStateOf(!isAr) }
    var showTafsir by remember(isAr) { mutableStateOf(isAr) }
    var inspectedAyah by remember { mutableStateOf<AyahItem?>(null) }
    val nightComfort = preferences.nightComfortReader
    val hasCustomPalette = preferences.readingPalette != ReadingPalette.DEFAULT
    val useNightReaderColors = nightComfort && !hasCustomPalette
    val readerSurfaceColor = when {
        hasCustomPalette -> MaterialTheme.colorScheme.background
        useNightReaderColors -> NightReaderSurface
        else -> Color.Transparent
    }
    val readerCardColor = when {
        hasCustomPalette -> MaterialTheme.colorScheme.surface
        useNightReaderColors -> NightReaderCard
        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
    }
    val readerCardBorder = when {
        hasCustomPalette -> MaterialTheme.colorScheme.outline
        useNightReaderColors -> NightReaderBorder
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
    }
    val readerTextPrimary = if (useNightReaderColors) NightReaderText else MaterialTheme.colorScheme.onSurface
    val readerTextSecondary = if (useNightReaderColors) NightReaderSecondary else MaterialTheme.colorScheme.onSurfaceVariant
    val readerPillColor = when {
        hasCustomPalette -> MaterialTheme.colorScheme.surfaceVariant
        useNightReaderColors -> NightReaderCard
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val readerTafsirBg = when {
        hasCustomPalette -> MaterialTheme.colorScheme.surfaceVariant
        useNightReaderColors -> NightReaderSurface
        else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
    }

    val readerSettingsOverlayCard: @Composable () -> Unit = {
        GlassCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isAr) "نمط المصحف (ترتيل)" else "Tarteel Mushaf View",
                    fontWeight = FontWeight.SemiBold
                )
                Switch(
                    checked = isMushafMode,
                    onCheckedChange = { isMushafMode = it },
                    modifier = Modifier.testTag("quran_mushaf_mode_switch")
                )
            }
            Text(
                text = if (isAr) {
                    "حجم الخط العربي (${preferences.quranFontSizeSp.roundToInt()}sp)"
                } else {
                    "Arabic Font Size (${preferences.quranFontSizeSp.roundToInt()}sp)"
                },
                style = MaterialTheme.typography.labelLarge
            )
            Slider(
                value = preferences.quranFontSizeSp,
                onValueChange = onChangeFontSize,
                valueRange = 18f..40f
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isAr) "الترجمة الإنجليزية" else "English Translation")
                Switch(checked = showTranslation, onCheckedChange = { showTranslation = it })
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isAr) "التفسير الميسر" else "Tafsir Al-Muyassar")
                Switch(checked = showTafsir, onCheckedChange = { showTafsir = it })
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isAr) "وضع القراءة المريح للعين" else "Eye-Comfort Night Reader")
                Switch(
                    checked = if (isMushafMode) mushafDarkStyle else nightComfort,
                    onCheckedChange = { enabled ->
                        mushafDarkStyle = enabled
                        onToggleNightComfort(enabled)
                    },
                    modifier = Modifier.testTag("quran_night_reader_switch")
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isAr) "القارئ:" else "Reciter:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(IslamicContentProvider.quranReciters) { reciter ->
                    FilterChip(
                        selected = preferences.selectedReciterId == reciter.editionId,
                        onClick = { onSelectReciter(reciter.editionId) },
                        label = { Text(if (isAr) reciter.nameAr else reciter.nameEn) }
                    )
                }
            }
        }
    }

    val readerHifzOverlayCard: @Composable (SurahDetail) -> Unit = { detail ->
        val maxAyah = detail.ayahs.size.coerceAtLeast(1)
        var loopFrom by remember(detail.summary.number) { mutableIntStateOf(readerOverlay.loopFromAyah.coerceIn(1, maxAyah)) }
        var loopTo by remember(detail.summary.number) { mutableIntStateOf(readerOverlay.loopToAyah.coerceIn(loopFrom, maxAyah)) }
        GlassCard(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("quran_reader_hifz_panel")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isAr) "إخفاء كلمات للمراجعة" else "Inline Hifz Word Hiding")
                Switch(
                    checked = readerOverlay.inlineHideEnabled,
                    onCheckedChange = { onToggleReaderInlineHide(it, readerOverlay.inlineHideFraction) },
                    modifier = Modifier.testTag("quran_reader_inline_hide_switch")
                )
            }
            if (readerOverlay.inlineHideEnabled) {
                Slider(
                    value = readerOverlay.inlineHideFraction,
                    onValueChange = { onToggleReaderInlineHide(true, it) },
                    valueRange = 0.2f..0.85f
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (isAr) "تكرار نطاق آيات ($loopFrom–$loopTo)" else "Loop Ayahs ($loopFrom–$loopTo)")
                Switch(
                    checked = readerOverlay.loopEnabled,
                    onCheckedChange = { enabled ->
                        onSetReaderLoopRange(enabled, loopFrom, loopTo, readerOverlay.ayahRepeatTarget)
                    },
                    modifier = Modifier.testTag("quran_reader_loop_switch")
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = { if (loopFrom > 1) loopFrom-- }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("-") }
                Text("$loopFrom")
                OutlinedButton(onClick = { if (loopFrom < loopTo) loopFrom++ }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("+") }
                Text("→")
                OutlinedButton(onClick = { if (loopTo > loopFrom) loopTo-- }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("-") }
                Text("$loopTo")
                OutlinedButton(onClick = { if (loopTo < maxAyah) loopTo++ }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("+") }
                Spacer(modifier = Modifier.weight(1f))
                listOf(1, 3, 5).forEach { rep ->
                    FilterChip(
                        selected = readerOverlay.ayahRepeatTarget == rep,
                        onClick = { onSetReaderLoopRange(readerOverlay.loopEnabled, loopFrom, loopTo, rep) },
                        label = { Text("${rep}x") }
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = { onOpenCoachForSurah(detail.summary.number) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quran_reader_open_coach_btn")
            ) {
                Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isAr) "تدريب حي في مدرب القرآن v5.0" else "Practice in AI Coach v5.0")
            }
        }
    }

    if (isMushafMode && surahDetailState is SurahDetailUiState.Success) {
        val detail = surahDetailState.detail
        Box(modifier = Modifier.fillMaxSize()) {
            MushafPageReader(
                detail = detail,
                preferences = preferences,
                activeAyahIndex = activeAyahIndex,
                audioState = audioState,
                isSurahRead = isSurahRead,
                quranPagesReadToday = quranPagesReadToday,
                quranDailyPagesTarget = quranDailyPagesTarget,
                mushafDarkStyle = mushafDarkStyle,
                readingPalette = preferences.readingPalette,
                readerOverlay = readerOverlay,
                coachLiveState = coachLiveState,
                coachSpeechState = coachSpeechState,
                onBack = onBack,
                onToggleSettings = {
                    showSettings = !showSettings
                    if (showSettings) showHifzBar = false
                },
                onToggleHifzPanel = {
                    showHifzBar = !showHifzBar
                    if (showHifzBar) showSettings = false
                },
                onSwitchToStudyCards = { isMushafMode = false },
                onToggleMushafTheme = {
                    val next = !mushafDarkStyle
                    mushafDarkStyle = next
                    onToggleNightComfort(next)
                },
                onPlayAyah = onPlayAyah,
                onTogglePlayPause = onTogglePlayPause,
                onToggleRepeat = onToggleRepeat,
                onNextSurah = onNextSurah,
                onToggleSurahCompleted = onToggleSurahCompleted,
                onIncrementPagesRead = onIncrementPagesRead,
                onToggleBookmark = onToggleBookmark,
                onInspectAyah = { ayah -> inspectedAyah = ayah },
                onSyncCoachSurah = onSyncCoachSurah,
                onStartLiveRecitation = onStartLiveRecitation,
                onStopAndSaveRecitation = onStopAndSaveRecitation,
                onToggleSmartHifz = onToggleCoachSmartHifz,
                onSetHidePercentage = onSetCoachHidePercentage,
                onRevealNextWord = onRevealNextCoachWord,
                onRevealAllWords = onRevealAllCoachWords,
                onToggleCoachTokenHidden = onToggleCoachTokenHidden,
                onToggleRevealReaderWord = onToggleRevealReaderWord,
                onSubmitManualTranscript = onSubmitManualCoachTranscript,
                onOpenQuranExams = onOpenQuranExams,
                onOpenTajweedCoach = onOpenTajweedCoach,
                onOpenMistakeHistory = onOpenMistakeHistory,
                onOpenQuranGoals = onOpenQuranGoals,
                onOpenVoiceSearch = onOpenVoiceQuranSearch
            )

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = 62.dp)
            ) {
                if (audioState.kind == AudioSourceKind.QURAN) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)) {
                        AudioProPlayerControlsBar(
                            isAr = isAr,
                            audioState = audioState,
                            onTogglePlayPause = onTogglePlayPause,
                            onToggleRepeat = onToggleRepeat,
                            onSeekAudioTo = onSeekAudioTo,
                            onSetPlaybackSpeed = onSetPlaybackSpeed
                        )
                    }
                }
                if (showSettings) {
                    readerSettingsOverlayCard()
                }
                if (showHifzBar) {
                    readerHifzOverlayCard(detail)
                }
            }
        }
    } else {
        Surface(
            color = readerSurfaceColor,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
            // Reader Top Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("quran_reader_back")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Surahs",
                            tint = readerTextPrimary
                        )
                    }
                    if (surahDetailState is SurahDetailUiState.Success) {
                        val s = surahDetailState.detail.summary
                        val juzNum = remember(s.number) { NoorixRepository.computeJuzForSurah(s.number) }
                        val revLabel = if (isAr) {
                            if (s.revelationType.equals("Meccan", ignoreCase = true)) "مكية" else "مدنية"
                        } else {
                            s.revelationType
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isAr) s.arabicName else "${s.number}. ${s.englishName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = readerTextPrimary
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = readerPillColor,
                                    modifier = Modifier.testTag("quran_juz_pill")
                                ) {
                                    Text(
                                        text = if (isAr) "الجزء $juzNum" else "Juz $juzNum",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (useNightReaderColors) NightReaderText else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "$revLabel • ${s.numberOfAyahs} ${if (isAr) "آية" else "Ayahs"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = readerTextSecondary
                            )
                        }
                    }
                }
            if (surahDetailState is SurahDetailUiState.Success) {
                val sNum = surahDetailState.detail.summary.number
                val audioReady = sNum in storageSummary.downloadedAudioSurahNumbers
                val textReady = sNum in storageSummary.downloadedQuranSurahNumbers
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!textReady && isOnline) {
                        IconButton(onClick = { onDownloadSurahText(sNum) }) {
                            Icon(
                                Icons.Default.CloudDownload,
                                contentDescription = "Save Surah Text Offline",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(
                        onClick = { if (!audioReady && isOnline) onDownloadSurahAudio(sNum) },
                        enabled = audioReady || isOnline
                    ) {
                        Icon(
                            imageVector = if (audioReady) Icons.Default.CheckCircle else Icons.Default.CloudDownload,
                            contentDescription = if (audioReady) "Audio Available Offline" else "Download Surah Audio",
                            tint = if (audioReady) Color(0xFF059669) else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            IconButton(
                onClick = { showHifzBar = !showHifzBar },
                modifier = Modifier.testTag("quran_reader_hifz_toggle")
            ) {
                Icon(
                    Icons.Default.GraphicEq,
                    contentDescription = if (isAr) "أدوات الحفظ والتكرار" else "Hifz & Loop Tools",
                    tint = if (readerOverlay.inlineHideEnabled || readerOverlay.loopEnabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            IconButton(
                onClick = { showSettings = !showSettings },
                modifier = Modifier.testTag("quran_settings_toggle")
            ) {
                Icon(Icons.Default.Tune, contentDescription = "Reader Settings")
            }
        }

        if (showSettings) {
            readerSettingsOverlayCard()
        }

        if (showHifzBar && surahDetailState is SurahDetailUiState.Success) {
            readerHifzOverlayCard(surahDetailState.detail)
        }

        when (surahDetailState) {
            is SurahDetailUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            is SurahDetailUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard {
                        Text(surahDetailState.message, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(onClick = onRetry) {
                            Text(if (isAr) "إعادة المحاولة" else "Retry")
                        }
                    }
                }
            }

            is SurahDetailUiState.Success -> {
                val detail = surahDetailState.detail
                val isPlayingThisSurah = audioState.kind == AudioSourceKind.QURAN && audioState.isPlaying

                // Playback controls bar
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(
                            onClick = {
                                if (audioState.kind == AudioSourceKind.QURAN) {
                                    onTogglePlayPause()
                                } else {
                                    onPlayAyah(detail, 0)
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlayingThisSurah) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (isPlayingThisSurah) {
                                    if (isAr) "إيقاف" else "Pause"
                                } else {
                                    if (isAr) "تشغيل السورة" else "Play Surah"
                                }
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { isMushafMode = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("study_view_switch_mushaf_btn")
                            ) {
                                Text(
                                    text = if (isAr) "المصحف" else "Mushaf",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            OutlinedButton(
                                onClick = { onToggleSurahCompleted(detail.summary.number) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("quran_mark_surah_read_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isSurahRead) Color(0xFF059669) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    if (isSurahRead) {
                                        if (isAr) "تمت قراءتها ✓" else "Read ✓"
                                    } else {
                                        if (isAr) "تحديد كمقروءة" else "Mark Read"
                                    },
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            IconButton(onClick = { onToggleRepeat(!audioState.isRepeatEnabled) }) {
                                Icon(
                                    imageVector = Icons.Default.Repeat,
                                    contentDescription = "Repeat Ayah",
                                    tint = if (audioState.isRepeatEnabled) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            if (detail.summary.number < 114) {
                                OutlinedButton(
                                    onClick = { onNextSurah(detail.summary.number + 1) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(if (isAr) "التالية" else "Next")
                                    Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        }
                    }
                if (audioState.kind == AudioSourceKind.QURAN) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)) {
                        AudioProPlayerControlsBar(
                            isAr = isAr,
                            audioState = audioState,
                            onTogglePlayPause = onTogglePlayPause,
                            onToggleRepeat = onToggleRepeat,
                            onSeekAudioTo = onSeekAudioTo,
                            onSetPlaybackSpeed = onSetPlaybackSpeed
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(detail.ayahs, key = { _, a -> a.globalNumber }) { index, ayah ->
                        val isActive = index == activeAyahIndex && audioState.kind == AudioSourceKind.QURAN
                        val isBookmarked = preferences.bookmarks.any {
                            it.surahNumber == detail.summary.number && it.ayahNumber == ayah.numberInSurah
                        }

                        GlassCard(
                            containerColor = when {
                                isActive && hasCustomPalette -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                isActive -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                else -> readerCardColor
                            },
                            borderColor = when {
                                isActive -> MaterialTheme.colorScheme.primary
                                else -> readerCardBorder
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${detail.summary.number}:${ayah.numberInSurah}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onPlayAyah(detail, index) }) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Play Ayah ${ayah.numberInSurah}",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    val ttsText = if (isAr && ayah.arabicTafsir.isNotBlank()) {
                                        ayah.arabicTafsir
                                    } else {
                                        ayah.englishTranslation
                                    }
                                    if (ttsText.isNotBlank()) {
                                        IconButton(
                                            onClick = {
                                                onSpeakText(
                                                    if (isAr) {
                                                        "تفسير ${detail.summary.arabicName} (${ayah.numberInSurah})"
                                                    } else {
                                                        "${detail.summary.englishName} ${ayah.numberInSurah}"
                                                    },
                                                    ttsText,
                                                    if (isAr) "Arabic" else "English"
                                                )
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = "Listen to Tafsir or translation",
                                                tint = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { inspectedAyah = ayah },
                                        modifier = Modifier.testTag("ayah_inspector_${ayah.numberInSurah}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MenuBook,
                                            contentDescription = if (isAr) "تفسير الآية والمصدر" else "Ayah Tafsir Inspector",
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    if (!preferences.childModeEnabled) {
                                        IconButton(
                                            onClick = {
                                                val shareBody = buildString {
                                                    append(ayah.arabicText)
                                                    append("\n\n")
                                                    append("— ${detail.summary.arabicName} (${detail.summary.number}:${ayah.numberInSurah})")
                                                    if (ayah.englishTranslation.isNotBlank()) {
                                                        append("\n")
                                                        append(ayah.englishTranslation)
                                                    }
                                                }
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, shareBody)
                                                }
                                                context.startActivity(
                                                    Intent.createChooser(intent, if (isAr) "مشاركة الآية" else "Share Ayah")
                                                )
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Share,
                                                contentDescription = if (isAr) "مشاركة الآية" else "Share Ayah",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onToggleBookmark(detail.summary, ayah) }) {
                                        Icon(
                                            imageVector = if (isBookmarked) {
                                                Icons.Default.Bookmark
                                            } else {
                                                Icons.Default.BookmarkBorder
                                            },
                                            contentDescription = "Bookmark Ayah",
                                            tint = if (isBookmarked) {
                                                MaterialTheme.colorScheme.tertiary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            if (readerOverlay.inlineHideEnabled) {
                                @OptIn(ExperimentalLayoutApi::class)
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.Start),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val words = ayah.arabicText.split(Regex("\\s+")).filter { it.isNotBlank() }
                                        val step = ((1f / readerOverlay.inlineHideFraction.coerceAtLeast(0.2f)).roundToInt()).coerceIn(2, 5)
                                        words.forEachIndexed { wIdx, word ->
                                            val wKey = "${detail.summary.number}:${ayah.numberInSurah}:$wIdx"
                                            val isMasked = ((wIdx + ayah.numberInSurah) % step == 0) &&
                                                wKey !in readerOverlay.revealedReaderWordKeys
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isMasked) {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                } else if (wKey in readerOverlay.revealedReaderWordKeys) {
                                                    CoachCorrectGreen.copy(alpha = 0.14f)
                                                } else {
                                                    Color.Transparent
                                                },
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        if (isMasked) onToggleRevealReaderWord(wKey)
                                                    }
                                            ) {
                                                Text(
                                                    text = if (isMasked) "____" else word,
                                                    fontFamily = AmiriFontFamily,
                                                    fontSize = preferences.quranFontSizeSp.sp,
                                                    color = if (isMasked) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else if (useNightReaderColors && !isActive) {
                                                        NightReaderText
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurface
                                                    },
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = ayah.arabicText,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = preferences.quranFontSizeSp.sp,
                                    lineHeight = (preferences.quranFontSizeSp * 1.7f).sp,
                                    color = if (useNightReaderColors && !isActive) NightReaderText else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            if (showTranslation && ayah.englishTranslation.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = ayah.englishTranslation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (useNightReaderColors && !isActive) NightReaderSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (showTafsir && ayah.arabicTafsir.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = readerTafsirBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = if (isAr) "التفسير الميسر" else "Tafsir Al-Muyassar",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = ayah.arabicTafsir,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 17.sp,
                                            lineHeight = 28.sp,
                                            color = readerTextPrimary,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        VexoraFooter(isArabic = isAr)
                    }
                }
            }

            SurahDetailUiState.Idle -> {}
        }
    }
    }
    }

    val activeInspect = inspectedAyah
    val activeDetail = (surahDetailState as? SurahDetailUiState.Success)?.detail
    if (activeInspect != null && activeDetail != null) {
        val insight = remember(activeDetail.summary.number, activeInspect.numberInSurah) {
            TafsirKnowledgeRepository.lookupInsight(activeDetail.summary.number, activeInspect.numberInSurah)
        }
        AlertDialog(
            onDismissRequest = { inspectedAyah = null },
            title = {
                Text(
                    text = if (isAr) {
                        "تفسير ${activeDetail.summary.arabicName} • آية ${activeInspect.numberInSurah}"
                    } else {
                        "${activeDetail.summary.englishName} (${activeDetail.summary.number}:${activeInspect.numberInSurah})"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = activeInspect.arabicText,
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        lineHeight = 32.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (activeInspect.arabicTafsir.isNotBlank()) {
                        Text(
                            text = activeInspect.arabicTafsir,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (activeInspect.englishTranslation.isNotBlank()) {
                        Text(
                            text = activeInspect.englishTranslation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isAr) "المصدر: ${insight.sourceAr}" else "Source: ${insight.sourceEn}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val asbab = if (isAr) insight.asbabAlNuzulAr else insight.asbabAlNuzulEn
                            if (!asbab.isNullOrBlank()) {
                                Text(
                                    text = if (isAr) "سبب النزول: $asbab" else "Occasion: $asbab",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                text = if (preferences.childModeEnabled) {
                                    if (isAr) "شرح مبسط للصغار: ${insight.childFriendlyAr}" else "Kids Note: ${insight.childFriendlyEn}"
                                } else {
                                    if (isAr) insight.reflectionAr else insight.reflectionEn
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            val idx = activeDetail.ayahs.indexOfFirst {
                                it.numberInSurah == activeInspect.numberInSurah
                            }.coerceAtLeast(0)
                            onPlayAyah(activeDetail, idx)
                        }
                    ) {
                        Text(if (isAr) "استماع للآية" else "Play Ayah")
                    }
                    Button(onClick = { inspectedAyah = null }) {
                        Text(if (isAr) "إغلاق" else "Close")
                    }
                }
            }
        )
    }
}

@Composable
private fun AudioProPlayerControlsBar(
    isAr: Boolean,
    audioState: AudioPlaybackState,
    onTogglePlayPause: () -> Unit,
    onToggleRepeat: (Boolean) -> Unit,
    onSeekAudioTo: (Int) -> Unit,
    onSetPlaybackSpeed: (Float) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audio_pro_controls_bar")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = audioState.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = audioState.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onTogglePlayPause) {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause Audio",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { onToggleRepeat(!audioState.isRepeatEnabled) }) {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = "Repeat",
                            tint = if (audioState.isRepeatEnabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
            val durationMs = audioState.durationMs.coerceAtLeast(0)
            val positionMs = audioState.currentPositionMs.coerceIn(0, durationMs)
            val sliderMaxMs = durationMs.coerceAtLeast(1)
            Slider(
                value = positionMs.toFloat(),
                onValueChange = { onSeekAudioTo(it.toInt()) },
                valueRange = 0f..sliderMaxMs.toFloat(),
                enabled = durationMs > 0
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatAudioMs(positionMs)} / ${formatAudioMs(durationMs)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { speed ->
                        val selected = kotlin.math.abs(audioState.playbackSpeed - speed) < 0.05f
                        FilterChip(
                            selected = selected,
                            onClick = { onSetPlaybackSpeed(speed) },
                            label = {
                                Text(
                                    text = if (speed == 1.0f) "1x" else "${speed}x",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun formatAudioMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    return "$min:${sec.toString().padStart(2, '0')}"
}

