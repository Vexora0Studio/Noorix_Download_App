package com.example.qurancoach

import android.app.Application
import com.example.data.model.SurahDetail
import com.example.data.model.SurahSummary
import com.example.data.repository.NoorixRepository
import com.example.data.repository.VerifiedQuranBundle
import com.example.data.repository.formatDateKey
import com.example.security.SecurityGuard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.random.Random

data class LiveCoachUiState(
    val availableSurahs: List<SurahSummary> = VerifiedQuranBundle.bundledSurahs.map { it.summary },
    val activeSurah: SurahDetail = VerifiedQuranBundle.bundledSurahs.first(),
    val startAyah: Int = 1,
    val endAyah: Int = VerifiedQuranBundle.bundledSurahs.first().ayahs.size,
    val tokens: List<QuranWordToken> = emptyList(),
    val alignment: RecitationAlignmentSnapshot = RecitationAlignmentSnapshot(emptyList()),
    val smartMemorizationMode: Boolean = false,
    val hideMode: SmartHideMode = SmartHideMode.WORD_PERCENTAGE,
    val hidePercentage: Float = 0.4f,
    val hiddenTokenIndices: Set<Int> = emptySet(),
    val revealedTokenIndices: Set<Int> = emptySet(),
    val hintTokenIndices: Set<Int> = emptySet(),
    val recognizedTranscript: String = "",
    val elapsedSeconds: Int = 0,
    val autoDetectedMatch: SurahDetectionMatch? = null,
    val isLoadingSurah: Boolean = false,
    val confidenceThreshold: Float = QuranAiRecognitionEngine.DEFAULT_CONFIDENCE_THRESHOLD,
    val statusMessage: String? = null
)

data class VoiceSearchUiState(
    val query: String = "",
    val isSearching: Boolean = false,
    val matches: List<SurahDetectionMatch> = emptyList(),
    val statusMessage: String? = null
)

data class TajweedCoachUiState(
    val selectedSurah: SurahDetail = VerifiedQuranBundle.bundledSurahs.first(),
    val selectedAyahNumber: Int = 1,
    val localCues: List<TajweedRuleHint> = emptyList(),
    val isLoadingAi: Boolean = false,
    val aiExplanation: String = "",
    val aiStreamingText: String = "",
    val errorMessage: String? = null
)

data class ReaderCoachOverlayState(
    val inlineHideEnabled: Boolean = false,
    val inlineHideFraction: Float = 0.35f,
    val revealedReaderWordKeys: Set<String> = emptySet(),
    val loopEnabled: Boolean = false,
    val loopFromAyah: Int = 1,
    val loopToAyah: Int = 3,
    val ayahRepeatTarget: Int = 1,
    val ayahRepeatRemaining: Int = 0
)

/**
 * Coordinates all NOORIX V5.0 AI Quran & Memorization Coach features:
 * - Live recitation tracking (SpeechRecognizer + confidence-aware alignment + auto Surah/Ayah detect)
 * - Smart Memorization Mode (custom hide %, hide complete Ayahs, tap-to-hide, reveal next word/Ayah/hint)
 * - 7 Memorization Examination modes + post-test analytics
 * - Voice Quran Search across bundled + offline/cached 114 Surahs
 * - Smart Goals, Streaks, Frequently Forgotten Words & Analytics
 * - Mistake History with audio consent & targeted Ayah practice
 * - Educational Tajweed & Revision Coach via Gemini Firebase AI Logic
 */
class QuranCoachController(
    private val application: Application,
    private val scope: CoroutineScope,
    private val repository: NoorixRepository
) {
    private val store = V5PersistenceStore(application)
    private val speechController = LiveSpeechRecognizerController(application)
    private val geminiCoach = GeminiQuranCoachService()

    private var surahPool: List<SurahDetail> = VerifiedQuranBundle.bundledSurahs
    private var timerJob: Job? = null

    val speechState: StateFlow<LiveSpeechState> = speechController.state

    private val initialPersisted = store.loadState()

    private val _goals = MutableStateFlow(initialPersisted.goals)
    val goals: StateFlow<QuranLearningGoals> = _goals.asStateFlow()

    private val _mistakeHistory = MutableStateFlow(initialPersisted.mistakeHistory)
    val mistakeHistory: StateFlow<List<MistakeHistoryEntry>> = _mistakeHistory.asStateFlow()

    private val _examHistory = MutableStateFlow(initialPersisted.examResults)
    val examHistory: StateFlow<List<QuranExamResult>> = _examHistory.asStateFlow()

    private val _privacyConsent = MutableStateFlow(initialPersisted.privacyConsent)
    val privacyConsent: StateFlow<QuranPrivacyConsentState> = _privacyConsent.asStateFlow()

    private val _liveUiState = MutableStateFlow(LiveCoachUiState())
    val liveUiState: StateFlow<LiveCoachUiState> = _liveUiState.asStateFlow()

    private val _activeExam = MutableStateFlow<QuranExamSession?>(null)
    val activeExam: StateFlow<QuranExamSession?> = _activeExam.asStateFlow()

    private val _activeExamAlignment = MutableStateFlow<RecitationAlignmentSnapshot?>(null)
    val activeExamAlignment: StateFlow<RecitationAlignmentSnapshot?> = _activeExamAlignment.asStateFlow()

    private val _lastExamResult = MutableStateFlow<QuranExamResult?>(null)
    val lastExamResult: StateFlow<QuranExamResult?> = _lastExamResult.asStateFlow()

    private val _voiceSearchState = MutableStateFlow(VoiceSearchUiState())
    val voiceSearchState: StateFlow<VoiceSearchUiState> = _voiceSearchState.asStateFlow()

    private val _tajweedState = MutableStateFlow(TajweedCoachUiState())
    val tajweedState: StateFlow<TajweedCoachUiState> = _tajweedState.asStateFlow()

    private val _readerOverlay = MutableStateFlow(ReaderCoachOverlayState())
    val readerOverlay: StateFlow<ReaderCoachOverlayState> = _readerOverlay.asStateFlow()

    private val _aiRevisionPlanText = MutableStateFlow("")
    val aiRevisionPlanText: StateFlow<String> = _aiRevisionPlanText.asStateFlow()

    private val _isLoadingAiPlan = MutableStateFlow(false)
    val isLoadingAiPlan: StateFlow<Boolean> = _isLoadingAiPlan.asStateFlow()

    init {
        val defaultSurah = VerifiedQuranBundle.bundledSurahs.first()
        initializeCoachTokens(defaultSurah, 1, defaultSurah.ayahs.size.coerceAtMost(7))
        selectTajweedAyah(defaultSurah.summary.number, 1)
        scope.launch { refreshLocalSurahPool() }
    }

    suspend fun refreshLocalSurahPool() = withContext(Dispatchers.IO) {
        val loaded = mutableListOf<SurahDetail>()
        val bundledMap = VerifiedQuranBundle.bundledSurahs.associateBy { it.summary.number }
        for (sNum in 1..114) {
            val localOffline = repository.downloadManager.loadOfflineSurahDetail(sNum, "ar.alafasy")
            val candidate = localOffline ?: bundledMap[sNum]
            if (candidate != null) loaded.add(candidate)
        }
        if (loaded.isNotEmpty()) {
            surahPool = loaded.sortedBy { it.summary.number }
            withContext(Dispatchers.Main) {
                _liveUiState.value = _liveUiState.value.copy(
                    availableSurahs = surahPool.map { it.summary }
                )
            }
        }
    }

    fun loadedSurahPool(): List<SurahDetail> = surahPool

    // ---------------- Live Recitation Tracking & Smart Memorization ----------------

    fun selectCoachSurah(
        surahNumber: Int,
        startAyah: Int = 1,
        endAyah: Int? = null,
        isOnline: Boolean = true,
        isArabic: Boolean = true
    ) {
        val cached = surahPool.firstOrNull { it.summary.number == surahNumber }
        if (cached != null) {
            val safeEnd = (endAyah ?: cached.ayahs.size.coerceAtMost(10)).coerceIn(1, cached.ayahs.size)
            initializeCoachTokens(cached, startAyah.coerceIn(1, safeEnd), safeEnd)
            return
        }
        _liveUiState.value = _liveUiState.value.copy(isLoadingSurah = true, statusMessage = null)
        scope.launch {
            repository.fetchSurahDetail(surahNumber, "ar.alafasy", isOnline).fold(
                onSuccess = { detail ->
                    surahPool = (surahPool.filterNot { it.summary.number == detail.summary.number } + detail)
                        .sortedBy { it.summary.number }
                    val safeEnd = (endAyah ?: detail.ayahs.size.coerceAtMost(10)).coerceIn(1, detail.ayahs.size)
                    initializeCoachTokens(detail, startAyah.coerceIn(1, safeEnd), safeEnd)
                },
                onFailure = {
                    _liveUiState.value = _liveUiState.value.copy(
                        isLoadingSurah = false,
                        statusMessage = if (isArabic) {
                            "السورة غير محملة أوفلاين حالياً."
                        } else {
                            "Surah is not cached offline yet."
                        }
                    )
                }
            )
        }
    }

    fun syncCoachWithLoadedSurah(
        detail: SurahDetail,
        startAyah: Int = 1,
        endAyah: Int = detail.ayahs.size
    ) {
        if (surahPool.none { it.summary.number == detail.summary.number }) {
            surahPool = (surahPool + detail).sortedBy { it.summary.number }
        }
        val maxAyah = detail.ayahs.size.coerceAtLeast(1)
        val safeStart = startAyah.coerceIn(1, maxAyah)
        val safeEnd = endAyah.coerceIn(safeStart, maxAyah)
        val cur = _liveUiState.value
        val sameRange = cur.activeSurah.summary.number == detail.summary.number &&
            cur.startAyah == safeStart &&
            cur.endAyah == safeEnd &&
            cur.tokens.isNotEmpty()
        if (!sameRange && !speechController.state.value.isListening) {
            initializeCoachTokens(detail, safeStart, safeEnd)
        }
    }

    fun setCoachAyahRange(startAyah: Int, endAyah: Int) {
        val cur = _liveUiState.value
        val maxAyah = cur.activeSurah.ayahs.size.coerceAtLeast(1)
        val safeStart = startAyah.coerceIn(1, maxAyah)
        val safeEnd = endAyah.coerceIn(safeStart, maxAyah)
        initializeCoachTokens(cur.activeSurah, safeStart, safeEnd)
    }

    fun setSmartMemorizationMode(enabled: Boolean) {
        val cur = _liveUiState.value
        val next = cur.copy(smartMemorizationMode = enabled)
        _liveUiState.value = if (enabled) {
            applyHiddenPattern(next)
        } else {
            next.copy(hiddenTokenIndices = emptySet(), revealedTokenIndices = emptySet(), hintTokenIndices = emptySet())
        }
    }

    fun setHideMode(mode: SmartHideMode) {
        val next = _liveUiState.value.copy(hideMode = mode, smartMemorizationMode = true)
        _liveUiState.value = applyHiddenPattern(next)
    }

    fun setHidePercentage(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        val next = _liveUiState.value.copy(
            hidePercentage = clamped,
            smartMemorizationMode = true,
            hideMode = if (_liveUiState.value.hideMode == SmartHideMode.TAP_TO_HIDE) {
                SmartHideMode.WORD_PERCENTAGE
            } else {
                _liveUiState.value.hideMode
            }
        )
        _liveUiState.value = applyHiddenPattern(next)
    }

    fun setConfidenceThreshold(threshold: Float) {
        _liveUiState.value = _liveUiState.value.copy(confidenceThreshold = threshold.coerceIn(0.4f, 0.9f))
    }

    fun toggleManualHideToken(tokenIndex: Int) {
        val cur = _liveUiState.value
        val nextHidden = cur.hiddenTokenIndices.toMutableSet()
        if (tokenIndex in nextHidden) nextHidden.remove(tokenIndex) else nextHidden.add(tokenIndex)
        _liveUiState.value = cur.copy(
            smartMemorizationMode = true,
            hideMode = SmartHideMode.TAP_TO_HIDE,
            hiddenTokenIndices = nextHidden,
            revealedTokenIndices = cur.revealedTokenIndices - tokenIndex
        )
    }

    fun revealHintForToken(tokenIndex: Int) {
        val cur = _liveUiState.value
        _liveUiState.value = cur.copy(hintTokenIndices = cur.hintTokenIndices + tokenIndex)
    }

    fun revealNextWord() {
        val cur = _liveUiState.value
        val nextHidden = cur.hiddenTokenIndices
            .filter { it !in cur.revealedTokenIndices }
            .minOrNull() ?: return
        _liveUiState.value = cur.copy(revealedTokenIndices = cur.revealedTokenIndices + nextHidden)
    }

    fun revealNextAyah() {
        val cur = _liveUiState.value
        val firstHiddenToken = cur.tokens.firstOrNull {
            it.globalIndex in cur.hiddenTokenIndices && it.globalIndex !in cur.revealedTokenIndices
        } ?: return
        val targetAyah = firstHiddenToken.ayahNumber
        val ayahTokenIndices = cur.tokens
            .filter { it.ayahNumber == targetAyah && it.globalIndex in cur.hiddenTokenIndices }
            .map { it.globalIndex }
            .toSet()
        _liveUiState.value = cur.copy(revealedTokenIndices = cur.revealedTokenIndices + ayahTokenIndices)
    }

    fun revealAllHiddenWords() {
        val cur = _liveUiState.value
        _liveUiState.value = cur.copy(revealedTokenIndices = cur.hiddenTokenIndices)
    }

    fun reshuffleHiddenWords() {
        _liveUiState.value = applyHiddenPattern(_liveUiState.value.copy(smartMemorizationMode = true))
    }

    fun startLiveTracking(isArabic: Boolean) {
        startSessionTimer()
        speechController.startListening(
            locale = "ar-SA",
            continuous = true,
            isArabicUi = isArabic,
            preserveAccumulatedTranscript = false
        ) { transcript, confidences, overallConf, isFinal ->
            processLiveTranscript(
                transcript = transcript,
                wordConfidences = confidences,
                overallConfidence = overallConf,
                isFinalResult = isFinal,
                isArabic = isArabic,
                recordStatsOnFinal = isFinal
            )
        }
    }

    fun pauseLiveTracking() {
        stopSessionTimer()
        speechController.pauseListening()
    }

    fun resumeLiveTracking(isArabic: Boolean) {
        startSessionTimer()
        speechController.resumeListening(isArabic)
    }

    fun stopLiveTrackingAndSaveSession(
        isArabic: Boolean,
        optionalRecordingPath: String? = null
    ) {
        stopSessionTimer()
        speechController.stopListening()
        val cur = _liveUiState.value
        if (cur.recognizedTranscript.isNotBlank()) {
            recordSessionAnalyticsAndMistakes(
                surah = cur.activeSurah,
                startAyah = cur.startAyah,
                endAyah = cur.endAyah,
                alignment = cur.alignment,
                durationSeconds = cur.elapsedSeconds.coerceAtLeast(1),
                optionalRecordingPath = optionalRecordingPath,
                isRevision = false
            )
            _liveUiState.value = cur.copy(
                statusMessage = if (isArabic) {
                    "تم حفظ الجلسة (${cur.alignment.accuracyPct}%) في سجل التقدم والأخطاء."
                } else {
                    "Session saved (${cur.alignment.accuracyPct}%) to analytics & mistake history."
                }
            )
        }
    }

    fun processLiveTranscript(
        transcript: String,
        wordConfidences: List<Float> = emptyList(),
        overallConfidence: Float = 0.88f,
        isFinalResult: Boolean = true,
        isArabic: Boolean = true,
        autoIdentifySurah: Boolean = true,
        recordStatsOnFinal: Boolean = false
    ) {
        var cur = _liveUiState.value
        var detected: SurahDetectionMatch? = cur.autoDetectedMatch

        // Automatically detect Surah & Ayah if spoken phrase strongly matches a different Ayah/Surah
        if (autoIdentifySurah && transcript.split(Regex("\\s+")).count { it.isNotBlank() } >= 3) {
            val localAlignmentCheck = QuranAiRecognitionEngine.alignRecitation(
                tokens = cur.tokens,
                recognizedTranscript = transcript,
                wordConfidences = wordConfidences,
                overallConfidence = overallConfidence,
                isFinalResult = isFinalResult,
                confidenceThreshold = cur.confidenceThreshold
            )
            val currentMatchRatio = if (localAlignmentCheck.evaluations.isEmpty()) 0f
            else localAlignmentCheck.correctCount.toFloat() /
                transcript.split(Regex("\\s+")).count { it.isNotBlank() }.coerceAtLeast(1)

            if (currentMatchRatio < 0.35f) {
                val best = QuranAiRecognitionEngine.detectAndSearchSurahAyah(transcript, surahPool, 1).firstOrNull()
                if (best != null && best.confidenceScore >= 0.60f && best.surahNumber != cur.activeSurah.summary.number) {
                    val matchedSurah = surahPool.firstOrNull { it.summary.number == best.surahNumber }
                    if (matchedSurah != null) {
                        val endAyah = (best.ayahNumber + 4).coerceAtMost(matchedSurah.ayahs.size)
                        initializeCoachTokens(matchedSurah, best.ayahNumber, endAyah)
                        cur = _liveUiState.value
                        detected = best
                    }
                }
            }
        }

        val alignment = QuranAiRecognitionEngine.alignRecitation(
            tokens = cur.tokens,
            recognizedTranscript = transcript,
            wordConfidences = wordConfidences,
            overallConfidence = overallConfidence,
            isFinalResult = isFinalResult,
            confidenceThreshold = cur.confidenceThreshold
        )

        // Automatically reveal correctly spoken words when Smart Memorization mode is active!
        val autoRevealed = if (cur.smartMemorizationMode) {
            cur.revealedTokenIndices + alignment.evaluations
                .filter { it.state == RecitedWordState.CORRECT }
                .map { it.token.globalIndex }
        } else {
            cur.revealedTokenIndices
        }

        _liveUiState.value = cur.copy(
            recognizedTranscript = transcript,
            alignment = alignment,
            revealedTokenIndices = autoRevealed,
            autoDetectedMatch = detected,
            statusMessage = if (isFinalResult) {
                if (isArabic) {
                    "الدقة: ${alignment.accuracyPct}% • صحيح: ${alignment.correctCount} • أخطاء مؤكدة: ${alignment.confirmedMistakeCount}"
                } else {
                    "Accuracy: ${alignment.accuracyPct}% • Correct: ${alignment.correctCount} • Confirmed mistakes: ${alignment.confirmedMistakeCount}"
                }
            } else null
        )

        if (recordStatsOnFinal && isFinalResult && alignment.evaluations.isNotEmpty()) {
            recordSessionAnalyticsAndMistakes(
                surah = cur.activeSurah,
                startAyah = cur.startAyah,
                endAyah = cur.endAyah,
                alignment = alignment,
                durationSeconds = cur.elapsedSeconds.coerceAtLeast(1),
                optionalRecordingPath = null,
                isRevision = cur.smartMemorizationMode
            )
        }
    }

    // ---------------- Memorization Examinations (All 7 Modes) ----------------

    fun startExam(
        type: QuranExamType,
        selectedSurahNumber: Int = _liveUiState.value.activeSurah.summary.number,
        selectedJuzNumber: Int = 30,
        customStartAyah: Int = 1,
        customEndAyah: Int = 5
    ) {
        val random = Random(System.currentTimeMillis())
        val fallbackSurah = surahPool.first()

        val session: QuranExamSession = when (type) {
            QuranExamType.RANDOM_AYAH -> {
                val surah = surahPool[random.nextInt(surahPool.size)]
                val ayahNum = surah.ayahs[random.nextInt(surah.ayahs.size)].numberInSurah
                buildExamSession(type, surah, selectedJuzNumber, ayahNum, ayahNum)
            }
            QuranExamType.SURAH_TEST -> {
                val surah = surahPool.firstOrNull { it.summary.number == selectedSurahNumber } ?: fallbackSurah
                buildExamSession(type, surah, computeJuz(surah.summary.number), 1, surah.ayahs.size)
            }
            QuranExamType.JUZ_TEST -> {
                val range = QuranAiRecognitionEngine.surahsInJuz(selectedJuzNumber)
                val candidates = surahPool.filter { it.summary.number in range }
                val chosen = if (candidates.isNotEmpty()) candidates[random.nextInt(candidates.size)] else fallbackSurah
                val endAyah = chosen.ayahs.size.coerceAtMost(8)
                buildExamSession(type, chosen, selectedJuzNumber, 1, endAyah)
            }
            QuranExamType.DAILY_REVISION -> {
                val targetSurahNum = _mistakeHistory.value.firstOrNull { !it.resolved }?.surahNumber
                    ?: _goals.value.targetSurahNumbers.firstOrNull()
                    ?: 112
                val surah = surahPool.firstOrNull { it.summary.number == targetSurahNum } ?: fallbackSurah
                buildExamSession(type, surah, computeJuz(surah.summary.number), 1, surah.ayahs.size.coerceAtMost(7))
            }
            QuranExamType.PREVIOUS_MEMORIZATION -> {
                val memSurahs = _goals.value.memorizedAyahKeys
                    .mapNotNull { it.substringBefore(":").toIntOrNull() }
                    .distinct()
                val chosenNum = memSurahs.firstOrNull() ?: _goals.value.completedSurahNumbers.firstOrNull() ?: 112
                val surah = surahPool.firstOrNull { it.summary.number == chosenNum } ?: fallbackSurah
                buildExamSession(type, surah, computeJuz(surah.summary.number), 1, surah.ayahs.size.coerceAtMost(7))
            }
            QuranExamType.RANDOM_CONTINUATION -> {
                val multiAyahSurahs = surahPool.filter { it.ayahs.size >= 3 }
                val surah = if (multiAyahSurahs.isNotEmpty()) {
                    multiAyahSurahs[random.nextInt(multiAyahSurahs.size)]
                } else fallbackSurah
                val maxPrompt = (surah.ayahs.size - 1).coerceAtLeast(1)
                val promptIdx = random.nextInt(maxPrompt)
                val promptAyah = surah.ayahs[promptIdx]
                val nextStart = promptAyah.numberInSurah + 1
                val nextEnd = (nextStart + 2).coerceAtMost(surah.ayahs.size)
                buildExamSession(
                    type = type,
                    surah = surah,
                    juz = computeJuz(surah.summary.number),
                    startAyah = nextStart,
                    endAyah = nextEnd,
                    promptAyahNumber = promptAyah.numberInSurah,
                    promptAyahText = promptAyah.arabicText
                )
            }
            QuranExamType.CUSTOM_RANGE -> {
                val surah = surahPool.firstOrNull { it.summary.number == selectedSurahNumber } ?: fallbackSurah
                val s = customStartAyah.coerceIn(1, surah.ayahs.size)
                val e = customEndAyah.coerceIn(s, surah.ayahs.size)
                buildExamSession(type, surah, computeJuz(surah.summary.number), s, e)
            }
        }
        _activeExam.value = session
        _activeExamAlignment.value = null
        _lastExamResult.value = null
    }

    fun submitExamResponse(
        spokenOrTypedTranscript: String,
        overallConfidence: Float = 0.90f,
        isArabic: Boolean = true
    ): QuranExamResult? {
        val exam = _activeExam.value ?: return null
        val alignment = QuranAiRecognitionEngine.alignRecitation(
            tokens = exam.expectedTokens,
            recognizedTranscript = spokenOrTypedTranscript,
            overallConfidence = overallConfidence,
            isFinalResult = true,
            confidenceThreshold = _liveUiState.value.confidenceThreshold
        )
        _activeExamAlignment.value = alignment

        val elapsedSec = ((System.currentTimeMillis() - exam.startedAtMillis) / 1000L)
            .toInt()
            .coerceAtLeast(1)
        val total = exam.expectedTokens.size.coerceAtLeast(1)
        val incorrect = alignment.confirmedMistakeCount + alignment.extraAddedWords.size
        val missing = alignment.missingCount
        val recommendationAr = when {
            alignment.accuracyPct >= 90 -> "أداء متقن في ${exam.surahArabicName}. يُنصح بالمراجعة الأسبوعية للحفاظ على التثبيت."
            alignment.accuracyPct >= 70 -> "جيد جداً! ركّز على مراجعة الآيات ${exam.startAyah}–${exam.endAyah} من ${exam.surahArabicName} وسماع القارئ."
            else -> "يُوصى بإعادة تكرار ${exam.surahArabicName} (${exam.startAyah}–${exam.endAyah}) مع وضع إخفاء الكلمات ٣٠٪ قبل إعادة الاختبار."
        }
        val recommendationEn = when {
            alignment.accuracyPct >= 90 -> "Strong mastery in ${exam.surahEnglishName}. Maintain with weekly revision."
            alignment.accuracyPct >= 70 -> "Good progress! Review ${exam.surahEnglishName} (${exam.startAyah}–${exam.endAyah}) with reciter playback."
            else -> "Repeat ${exam.surahEnglishName} (${exam.startAyah}–${exam.endAyah}) using 30% word-hiding before re-testing."
        }

        val result = QuranExamResult(
            id = "exam_${UUID.randomUUID().toString().take(8)}",
            examType = exam.examType,
            surahNumber = exam.surahNumber,
            surahArabicName = exam.surahArabicName,
            surahEnglishName = exam.surahEnglishName,
            startAyah = exam.startAyah,
            endAyah = exam.endAyah,
            totalExpectedWords = total,
            correctWords = alignment.correctCount,
            incorrectWords = incorrect,
            missingWords = missing,
            uncertainWords = alignment.uncertainCount,
            accuracyPct = alignment.accuracyPct,
            durationSeconds = elapsedSec,
            recommendedRevisionAr = recommendationAr,
            recommendedRevisionEn = recommendationEn,
            timestampMillis = System.currentTimeMillis()
        )
        _lastExamResult.value = result
        _examHistory.value = (listOf(result) + _examHistory.value).take(100)

        val surahObj = surahPool.firstOrNull { it.summary.number == exam.surahNumber }
        if (surahObj != null) {
            recordSessionAnalyticsAndMistakes(
                surah = surahObj,
                startAyah = exam.startAyah,
                endAyah = exam.endAyah,
                alignment = alignment,
                durationSeconds = elapsedSec,
                optionalRecordingPath = null,
                isRevision = exam.examType == QuranExamType.DAILY_REVISION || exam.examType == QuranExamType.PREVIOUS_MEMORIZATION
            )
        } else {
            persistCurrentState()
        }
        return result
    }

    // ---------------- Voice Quran Search ----------------

    fun searchQuranByVoiceOrText(query: String, isOnline: Boolean, isArabic: Boolean) {
        val clean = query.trim()
        if (clean.length < 2) {
            _voiceSearchState.value = VoiceSearchUiState(query = query)
            return
        }
        _voiceSearchState.value = VoiceSearchUiState(query = clean, isSearching = true)
        scope.launch {
            val localMatches = withContext(Dispatchers.Default) {
                QuranAiRecognitionEngine.detectAndSearchSurahAyah(clean, surahPool, maxResults = 25)
            }
            val finalMatches = if (localMatches.isNotEmpty() || !isOnline) {
                localMatches
            } else {
                val online = repository.searchVerses(clean, isOnline = true).getOrNull().orEmpty()
                online.map { m ->
                    SurahDetectionMatch(
                        surahNumber = m.surahNumber,
                        surahArabicName = m.surahArabicName,
                        surahEnglishName = m.surahEnglishName,
                        ayahNumber = m.ayahNumberInSurah,
                        ayahArabicText = m.textSnippet,
                        matchedWordCount = clean.split(" ").count { it.isNotBlank() },
                        confidenceScore = 0.78f
                    )
                }
            }
            _voiceSearchState.value = VoiceSearchUiState(
                query = clean,
                isSearching = false,
                matches = finalMatches,
                statusMessage = if (finalMatches.isEmpty()) {
                    if (isArabic) "لم يتم العثور على آية مطابقة في السور المتاحة حالياً." else "No matching Ayah found in loaded Surahs."
                } else null
            )
        }
    }

    fun startVoiceSearchListening(isOnline: Boolean, isArabic: Boolean) {
        speechController.startListening(
            locale = "ar-SA",
            continuous = false,
            isArabicUi = isArabic
        ) { transcript, _, _, isFinal ->
            if (transcript.isNotBlank()) {
                _voiceSearchState.value = _voiceSearchState.value.copy(query = transcript)
                if (isFinal) {
                    searchQuranByVoiceOrText(transcript, isOnline, isArabic)
                }
            }
        }
    }

    fun stopVoiceSearchListening() {
        speechController.stopListening()
    }

    // ---------------- Goals, Plans & Analytics ----------------

    fun updateDailyAndWeeklyTargets(dailyAyahs: Int, weeklyRevisionAyahs: Int) {
        val next = _goals.value.copy(
            dailyMemorizeAyahsTarget = dailyAyahs.coerceIn(1, 50),
            weeklyRevisionAyahsTarget = weeklyRevisionAyahs.coerceIn(1, 300)
        )
        _goals.value = next
        persistCurrentState()
    }

    fun toggleTargetSurahGoal(surahNumber: Int) {
        val cur = _goals.value.targetSurahNumbers
        val nextSet = if (surahNumber in cur) cur - surahNumber else cur + surahNumber
        _goals.value = _goals.value.copy(targetSurahNumbers = nextSet)
        persistCurrentState()
    }

    fun toggleTargetJuzGoal(juzNumber: Int) {
        val cur = _goals.value.targetJuzNumbers
        val nextSet = if (juzNumber in cur) cur - juzNumber else cur + juzNumber
        _goals.value = _goals.value.copy(targetJuzNumbers = nextSet)
        persistCurrentState()
    }

    fun addCustomMemorizationPlan(
        rawTitle: String,
        surahNumber: Int,
        startAyah: Int,
        endAyah: Int,
        dailyTarget: Int
    ): Boolean {
        val cleanTitle = SecurityGuard.sanitizeUserInput(rawTitle, 60)
        if (cleanTitle.isRejected) return false
        val plan = QuranCustomPlan(
            id = "plan_${UUID.randomUUID().toString().take(8)}",
            titleAr = cleanTitle.cleanText,
            titleEn = cleanTitle.cleanText,
            surahNumber = surahNumber.coerceIn(1, 114),
            startAyah = startAyah.coerceAtLeast(1),
            endAyah = endAyah.coerceAtLeast(startAyah),
            dailyTargetAyahs = dailyTarget.coerceIn(1, 30)
        )
        _goals.value = _goals.value.copy(customPlans = listOf(plan) + _goals.value.customPlans)
        persistCurrentState()
        return true
    }

    fun markAyahsMemorized(surah: SurahSummary, startAyah: Int, endAyah: Int) {
        val today = formatDateKey()
        val prev = _goals.value
        val newKeys = (startAyah..endAyah).map { "${surah.number}:$it" }.toSet()
        val mergedKeys = prev.memorizedAyahKeys + newKeys
        val surahMemorizedCount = mergedKeys.count { it.startsWith("${surah.number}:") }
        val nextCompletedSurahs = if (surahMemorizedCount >= surah.numberOfAyahs) {
            prev.completedSurahNumbers + surah.number
        } else prev.completedSurahNumbers

        val nextCompletedJuz = prev.completedJuzNumbers.toMutableSet()
        for (juz in 1..30) {
            val range = QuranAiRecognitionEngine.surahsInJuz(juz)
            if (range.all { it in nextCompletedSurahs }) nextCompletedJuz.add(juz)
        }

        val addedToday = (newKeys - prev.memorizedAyahKeys).size.coerceAtLeast(1)
        val baseToday = if (prev.todayActivityDateKey == today) prev.todayMemorizedAyahs else 0
        val nextStreak = computeNextStreak(prev.lastActivityDateKey, prev.activeStreakDays, today)

        _goals.value = prev.copy(
            memorizedAyahKeys = mergedKeys,
            completedSurahNumbers = nextCompletedSurahs,
            completedJuzNumbers = nextCompletedJuz,
            todayActivityDateKey = today,
            lastActivityDateKey = today,
            todayMemorizedAyahs = baseToday + addedToday,
            activeStreakDays = nextStreak
        )
        persistCurrentState()
    }

    fun generateAiRevisionPlan(isOnline: Boolean, isArabic: Boolean) {
        if (!_privacyConsent.value.allowAiCoachContextConsent) {
            _aiRevisionPlanText.value = if (isArabic) {
                "يرجى تفعيل موافقة «مشاركة ملخص الأداء مع المدرب الذكي» أولاً."
            } else {
                "Please enable 'Share learning summary with AI Coach' consent first."
            }
            return
        }
        val g = _goals.value
        val topForgotten = g.frequentlyForgottenWords.entries.sortedByDescending { it.value }.take(5)
            .joinToString("، ") { "${it.key} (${it.value}x)" }
        val prompt = if (isArabic) {
            """
            أنشئ خطة مراجعة وحفظ قرآنية مختصرة وعملية بناءً على هذه الإحصائيات الفعلية:
            - الآيات المحفوظة: ${g.memorizedAyahKeys.size}
            - الهدف اليومي: ${g.dailyMemorizeAyahsTarget} آيات، الهدف الأسبوعي للمراجعة: ${g.weeklyRevisionAyahsTarget} آية
            - متوسط دقة التسميع: ${g.averageMemorizationAccuracyPct}%
            - الكلمات المتكرر نسيانها: ${topForgotten.ifBlank { "لا يوجد" }}
            قدّم جدولاً من ٣–٥ خطوات واضحة.
            """.trimIndent()
        } else {
            """
            Create a practical 3–5 step Quran memorization & revision schedule based on these real user stats:
            - Memorized Ayahs: ${g.memorizedAyahKeys.size}
            - Daily target: ${g.dailyMemorizeAyahsTarget} Ayahs, Weekly revision target: ${g.weeklyRevisionAyahsTarget} Ayahs
            - Average recitation accuracy: ${g.averageMemorizationAccuracyPct}%
            - Frequently missed words: ${topForgotten.ifBlank { "None recorded yet" }}
            """.trimIndent()
        }
        _isLoadingAiPlan.value = true
        _aiRevisionPlanText.value = ""
        scope.launch {
            val res = geminiCoach.streamEducationalExplanation(prompt, isOnline, isArabic) { streamed ->
                _aiRevisionPlanText.value = streamed
            }
            _isLoadingAiPlan.value = false
            res.onFailure { err ->
                _aiRevisionPlanText.value = err.message.orEmpty()
            }
        }
    }

    // ---------------- Mistake History ----------------

    fun deleteMistakeEntry(mistakeId: String) {
        val target = _mistakeHistory.value.firstOrNull { it.id == mistakeId }
        target?.localRecordingPath?.let { path ->
            try { File(path).delete() } catch (_: Exception) {}
        }
        _mistakeHistory.value = _mistakeHistory.value.filterNot { it.id == mistakeId }
        persistCurrentState()
    }

    fun clearAllMistakes() {
        _mistakeHistory.value.forEach { m ->
            m.localRecordingPath?.let { path ->
                try { File(path).delete() } catch (_: Exception) {}
            }
        }
        _mistakeHistory.value = emptyList()
        persistCurrentState()
    }

    fun markMistakePracticed(mistakeId: String) {
        _mistakeHistory.value = _mistakeHistory.value.map { m ->
            if (m.id == mistakeId) m.copy(practicedCount = m.practicedCount + 1, resolved = m.practicedCount + 1 >= 2)
            else m
        }
        persistCurrentState()
    }

    // ---------------- Separate Educational Tajweed Module ----------------

    fun selectTajweedAyah(surahNumber: Int, ayahNumber: Int) {
        val surah = surahPool.firstOrNull { it.summary.number == surahNumber }
            ?: VerifiedQuranBundle.bundledSurahs.first()
        val ayah = surah.ayahs.firstOrNull { it.numberInSurah == ayahNumber } ?: surah.ayahs.first()
        val cues = QuranAiRecognitionEngine.extractEducationalTajweedCues(ayah.arabicText)
        _tajweedState.value = _tajweedState.value.copy(
            selectedSurah = surah,
            selectedAyahNumber = ayah.numberInSurah,
            localCues = cues,
            errorMessage = null
        )
    }

    fun requestAiTajweedExplanation(isOnline: Boolean, isArabic: Boolean) {
        if (!_privacyConsent.value.allowAiCoachContextConsent) {
            _tajweedState.value = _tajweedState.value.copy(
                errorMessage = if (isArabic) {
                    "يرجى تفعيل خيار «الموافقة على إرسال نص الآية لـ Gemini للتعليم» قبل المتابعة."
                } else {
                    "Please enable consent to send the Ayah context for AI Tajweed study tips."
                }
            )
            return
        }
        val state = _tajweedState.value
        val ayah = state.selectedSurah.ayahs.firstOrNull { it.numberInSurah == state.selectedAyahNumber } ?: return
        val prompt = if (isArabic) {
            "اشرح أهم أحكام التجويد التعليمية (مثل القلقلة والغنة والمدود والإدغام والإخفاء) في هذه الآية بأسلوب تعليمي واضح ومبسط: ${state.selectedSurah.summary.arabicName} آية ${ayah.numberInSurah}: ﴿${ayah.arabicText}﴾."
        } else {
            "Explain the main educational Tajweed rules (such as Qalqalah, Ghunnah, Madd, Idgham, Ikhfa) in Surah ${state.selectedSurah.summary.englishName}, Ayah ${ayah.numberInSurah}: ${ayah.arabicText}."
        }
        _tajweedState.value = state.copy(isLoadingAi = true, aiStreamingText = "", errorMessage = null)
        scope.launch {
            val res = geminiCoach.streamEducationalExplanation(prompt, isOnline, isArabic) { chunk ->
                _tajweedState.value = _tajweedState.value.copy(aiStreamingText = chunk)
            }
            res.fold(
                onSuccess = { full ->
                    _tajweedState.value = _tajweedState.value.copy(
                        isLoadingAi = false,
                        aiExplanation = full,
                        aiStreamingText = ""
                    )
                },
                onFailure = { err ->
                    _tajweedState.value = _tajweedState.value.copy(
                        isLoadingAi = false,
                        aiStreamingText = "",
                        errorMessage = err.message
                    )
                }
            )
        }
    }

    // ---------------- Existing Quran Reader Coach Overlay Controls ----------------

    fun setReaderInlineHide(enabled: Boolean, fraction: Float = _readerOverlay.value.inlineHideFraction) {
        _readerOverlay.value = _readerOverlay.value.copy(
            inlineHideEnabled = enabled,
            inlineHideFraction = fraction.coerceIn(0f, 1f),
            revealedReaderWordKeys = emptySet()
        )
    }

    fun toggleRevealReaderWord(wordKey: String) {
        val cur = _readerOverlay.value.revealedReaderWordKeys
        val next = if (wordKey in cur) cur - wordKey else cur + wordKey
        _readerOverlay.value = _readerOverlay.value.copy(revealedReaderWordKeys = next)
    }

    fun setReaderLoopRange(enabled: Boolean, fromAyah: Int, toAyah: Int, repeatPerAyah: Int) {
        val safeFrom = fromAyah.coerceAtLeast(1)
        val safeTo = toAyah.coerceAtLeast(safeFrom)
        val safeRepeat = repeatPerAyah.coerceIn(1, 20)
        _readerOverlay.value = _readerOverlay.value.copy(
            loopEnabled = enabled,
            loopFromAyah = safeFrom,
            loopToAyah = safeTo,
            ayahRepeatTarget = safeRepeat,
            ayahRepeatRemaining = safeRepeat - 1
        )
    }

    fun consumeOrResetAyahRepeat(): Boolean {
        val cur = _readerOverlay.value
        if (cur.ayahRepeatTarget <= 1) return false
        return if (cur.ayahRepeatRemaining > 0) {
            _readerOverlay.value = cur.copy(ayahRepeatRemaining = cur.ayahRepeatRemaining - 1)
            true
        } else {
            _readerOverlay.value = cur.copy(ayahRepeatRemaining = cur.ayahRepeatTarget - 1)
            false
        }
    }

    // ---------------- Privacy Consents ----------------

    fun setSaveMistakeAudioConsent(enabled: Boolean) {
        _privacyConsent.value = _privacyConsent.value.copy(saveMistakeAudioConsent = enabled)
        persistCurrentState()
    }

    fun setAllowAiCoachContextConsent(enabled: Boolean) {
        _privacyConsent.value = _privacyConsent.value.copy(allowAiCoachContextConsent = enabled)
        persistCurrentState()
    }

    fun clearAllV5UserData() {
        clearAllMistakes()
        _goals.value = QuranLearningGoals()
        _examHistory.value = emptyList()
        _privacyConsent.value = QuranPrivacyConsentState()
        store.clearAllV5Data()
    }

    fun release() {
        stopSessionTimer()
        speechController.release()
    }

    // ---------------- Internal Helpers ----------------

    private fun initializeCoachTokens(surah: SurahDetail, startAyah: Int, endAyah: Int) {
        val tokens = QuranAiRecognitionEngine.tokenizeSurahRange(surah, startAyah, endAyah)
        val base = _liveUiState.value.copy(
            availableSurahs = surahPool.map { it.summary },
            activeSurah = surah,
            startAyah = startAyah,
            endAyah = endAyah,
            tokens = tokens,
            alignment = RecitationAlignmentSnapshot(
                evaluations = tokens.mapIndexed { i, t ->
                    AlignedWordEvaluation(
                        token = t,
                        state = if (i == 0) RecitedWordState.ACTIVE_CURRENT else RecitedWordState.PENDING
                    )
                }
            ),
            revealedTokenIndices = emptySet(),
            hintTokenIndices = emptySet(),
            recognizedTranscript = "",
            elapsedSeconds = 0,
            isLoadingSurah = false,
            statusMessage = null
        )
        _liveUiState.value = if (base.smartMemorizationMode) applyHiddenPattern(base) else base
    }

    private fun applyHiddenPattern(state: LiveCoachUiState): LiveCoachUiState {
        val tokens = state.tokens
        if (tokens.isEmpty()) return state
        val hidden: Set<Int> = when (state.hideMode) {
            SmartHideMode.COMPLETE_AYAHS -> {
                val ayahNums = tokens.map { it.ayahNumber }.distinct()
                val toHideCount = (ayahNums.size * state.hidePercentage).roundToInt()
                    .coerceIn(if (state.hidePercentage > 0f) 1 else 0, ayahNums.size)
                val targetAyahs = ayahNums.shuffled(Random(System.currentTimeMillis())).take(toHideCount).toSet()
                tokens.filter { it.ayahNumber in targetAyahs }.map { it.globalIndex }.toSet()
            }
            SmartHideMode.WORD_PERCENTAGE -> {
                val count = (tokens.size * state.hidePercentage).roundToInt()
                    .coerceIn(if (state.hidePercentage > 0f) 1 else 0, tokens.size)
                tokens.map { it.globalIndex }.shuffled(Random(System.currentTimeMillis())).take(count).toSet()
            }
            SmartHideMode.TAP_TO_HIDE -> state.hiddenTokenIndices
        }
        return state.copy(
            hiddenTokenIndices = hidden,
            revealedTokenIndices = emptySet(),
            hintTokenIndices = emptySet()
        )
    }

    private fun buildExamSession(
        type: QuranExamType,
        surah: SurahDetail,
        juz: Int,
        startAyah: Int,
        endAyah: Int,
        promptAyahNumber: Int? = null,
        promptAyahText: String = ""
    ): QuranExamSession {
        val tokens = QuranAiRecognitionEngine.tokenizeSurahRange(surah, startAyah, endAyah)
        val ayahsList = surah.ayahs
            .filter { it.numberInSurah in startAyah..endAyah }
            .map { it.numberInSurah to it.arabicText }
        return QuranExamSession(
            id = "session_${UUID.randomUUID().toString().take(8)}",
            examType = type,
            surahNumber = surah.summary.number,
            surahArabicName = surah.summary.arabicName,
            surahEnglishName = surah.summary.englishName,
            juzNumber = juz,
            startAyah = startAyah,
            endAyah = endAyah,
            promptAyahNumber = promptAyahNumber,
            promptAyahText = promptAyahText,
            expectedArabicTextsByAyah = ayahsList,
            expectedTokens = tokens,
            startedAtMillis = System.currentTimeMillis()
        )
    }

    private fun recordSessionAnalyticsAndMistakes(
        surah: SurahDetail,
        startAyah: Int,
        endAyah: Int,
        alignment: RecitationAlignmentSnapshot,
        durationSeconds: Int,
        optionalRecordingPath: String?,
        isRevision: Boolean
    ) {
        val today = formatDateKey()
        val curGoals = _goals.value
        val nextStreak = computeNextStreak(curGoals.lastActivityDateKey, curGoals.activeStreakDays, today)
        val updatedForgotten = curGoals.frequentlyForgottenWords.toMutableMap()
        alignment.detectedMistakes.forEach { m ->
            val key = m.expectedWord
            if (key.isNotBlank()) {
                updatedForgotten[key] = (updatedForgotten[key] ?: 0) + 1
            }
        }

        val passedAyahKeys = if (alignment.accuracyPct >= 75) {
            (startAyah..endAyah).map { "${surah.summary.number}:$it" }.toSet()
        } else emptySet()

        val mergedMemorized = curGoals.memorizedAyahKeys + passedAyahKeys
        val surahMemorizedCount = mergedMemorized.count { it.startsWith("${surah.summary.number}:") }
        val completedSurahs = if (surahMemorizedCount >= surah.summary.numberOfAyahs) {
            curGoals.completedSurahNumbers + surah.summary.number
        } else curGoals.completedSurahNumbers
        val completedJuz = curGoals.completedJuzNumbers.toMutableSet().apply {
            for (j in 1..30) {
                if (QuranAiRecognitionEngine.surahsInJuz(j).all { it in completedSurahs }) add(j)
            }
        }
        val baseTodayMemo = if (curGoals.todayActivityDateKey == today) curGoals.todayMemorizedAyahs else 0
        val newTodayMemo = baseTodayMemo + (passedAyahKeys - curGoals.memorizedAyahKeys).size

        _goals.value = curGoals.copy(
            memorizedAyahKeys = mergedMemorized,
            completedSurahNumbers = completedSurahs,
            completedJuzNumbers = completedJuz,
            activeStreakDays = nextStreak,
            lastActivityDateKey = today,
            todayActivityDateKey = today,
            todayMemorizedAyahs = newTodayMemo,
            weeklyRevisedAyahs = curGoals.weeklyRevisedAyahs + if (isRevision) (endAyah - startAyah + 1) else 0,
            totalRecitationSessions = curGoals.totalRecitationSessions + 1,
            totalRecitationSeconds = curGoals.totalRecitationSeconds + durationSeconds.coerceAtLeast(1),
            totalEvaluatedWords = curGoals.totalEvaluatedWords + alignment.evaluations.size,
            totalCorrectWords = curGoals.totalCorrectWords + alignment.correctCount,
            frequentlyForgottenWords = updatedForgotten
        )

        val approvedPath = if (_privacyConsent.value.saveMistakeAudioConsent) optionalRecordingPath else null
        val newMistakes = alignment.detectedMistakes.map { m ->
            MistakeHistoryEntry(
                id = "err_${UUID.randomUUID().toString().take(8)}",
                surahNumber = surah.summary.number,
                surahArabicName = surah.summary.arabicName,
                surahEnglishName = surah.summary.englishName,
                ayahNumber = m.ayahNumber,
                expectedWord = m.expectedWord,
                recognizedWord = m.recognizedWord,
                mistakeType = m.mistakeType,
                confidenceScore = m.confidenceScore,
                timestampMillis = System.currentTimeMillis(),
                localRecordingPath = approvedPath
            )
        }
        if (newMistakes.isNotEmpty()) {
            _mistakeHistory.value = (newMistakes + _mistakeHistory.value).take(300)
        }
        persistCurrentState()
    }

    private fun computeNextStreak(lastDateKey: String, currentStreak: Int, todayKey: String): Int {
        if (lastDateKey == todayKey) return currentStreak.coerceAtLeast(1)
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        return if (lastDateKey == formatDateKey(yesterday)) currentStreak + 1 else 1
    }

    private fun startSessionTimer() {
        timerJob?.cancel()
        timerJob = scope.launch {
            while (true) {
                delay(1000L)
                _liveUiState.value = _liveUiState.value.copy(
                    elapsedSeconds = _liveUiState.value.elapsedSeconds + 1
                )
            }
        }
    }

    private fun stopSessionTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun computeJuz(surahNumber: Int): Int {
        for (juz in 1..30) {
            if (surahNumber in QuranAiRecognitionEngine.surahsInJuz(juz)) return juz
        }
        return 30
    }

    private fun persistCurrentState() {
        store.saveState(
            V5PersistedState(
                goals = _goals.value,
                mistakeHistory = _mistakeHistory.value,
                examResults = _examHistory.value,
                privacyConsent = _privacyConsent.value
            )
        )
    }
}
