package com.example.ui.viewmodel

import android.app.Application
import com.example.ai.NoorixAiAssistant
import com.example.audio.PrivateRecordingUiState
import com.example.audio.RecitationComparisonResult
import com.example.audio.RecitationRecorderAndMatcher
import com.example.audio.RecitationWordDiff
import com.example.audio.WordMatchStatus
import com.example.data.model.AppLanguage
import com.example.data.model.SurahDetail
import com.example.data.model.SurahSummary
import com.example.data.repository.AiChatMessage
import com.example.data.repository.AiRole
import com.example.data.repository.DailyTaskCategory
import com.example.data.repository.DailyTaskItem
import com.example.data.repository.DailyTasksSnapshot
import com.example.data.repository.MemorizationProgressState
import com.example.data.repository.MemorizationSessionRecord
import com.example.data.repository.NoorixRepository
import com.example.data.repository.PrivacySettingsState
import com.example.data.repository.QuranGamesProgressState
import com.example.data.repository.V2PersistenceStore
import com.example.data.repository.VerifiedQuizQuestion
import com.example.data.repository.VerifiedQuranBundle
import com.example.data.repository.formatDateKey
import com.example.notifications.PrayerNotificationScheduler
import com.example.security.SecurityGuard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.random.Random

enum class MemoDifficulty(
    val fraction: Float,
    val titleAr: String,
    val titleEn: String
) {
    EASY(0.25f, "سهل (٢٥٪)", "Easy (25%)"),
    MEDIUM(0.50f, "متوسط (٥٠٪)", "Medium (50%)"),
    HARD(0.75f, "متقدم (٧٥٪)", "Hard (75%)")
}

data class MemoWordToken(
    val index: Int,
    val ayahNumber: Int,
    val word: String
)

data class MemorizationSessionUiState(
    val availableSurahs: List<SurahSummary> = VerifiedQuranBundle.bundledSurahs.map { it.summary },
    val activeSurah: SurahDetail = VerifiedQuranBundle.bundledSurahs.first(),
    val startAyah: Int = 1,
    val endAyah: Int = 7,
    val difficulty: MemoDifficulty = MemoDifficulty.EASY,
    val tokens: List<MemoWordToken> = emptyList(),
    val hiddenIndices: Set<Int> = emptySet(),
    val revealedIndices: Set<Int> = emptySet(),
    val isLoadingSurah: Boolean = false,
    val statusMessage: String? = null,
    val comparisonResult: RecitationComparisonResult? = null
)

enum class QuranGameType(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String
) {
    COMPLETE_VERSE(
        id = "complete_verse",
        titleAr = "أكمل الآية",
        titleEn = "Complete the Verse",
        descAr = "اختر الكلمة الصحيحة لإتمام الآية الكريمة من النص الموثق",
        descEn = "Select the authentic missing word to complete the verse"
    ),
    ARRANGE_WORDS(
        id = "arrange_words",
        titleAr = "رتّب الكلمات",
        titleEn = "Arrange the Words",
        descAr = "أعد ترتيب كلمات الآية المبعثرة بالترتيب الصحيح",
        descEn = "Tap shuffled words in sequence to reconstruct the verse"
    ),
    SURAH_QUIZ(
        id = "surah_quiz",
        titleAr = "اختبار السور",
        titleEn = "Surah Quiz",
        descAr = "أسئلة عن أسماء السور وعدد الآيات وأماكن النزول",
        descEn = "Surah names, verse counts, and Meccan/Madinan facts"
    ),
    MEMORY_CHALLENGE(
        id = "memory_challenge",
        titleAr = "تحدي الحفظ",
        titleEn = "Memorization Challenge",
        descAr = "استرجع الكلمات المخفية من الآية بالتدريج",
        descEn = "Recall progressively hidden words in authentic verses"
    ),
    QURAN_KNOWLEDGE(
        id = "quran_knowledge",
        titleAr = "معرفة القرآن",
        titleEn = "Quran Knowledge Quiz",
        descAr = "معلومات قرآنية موثقة عبر مستويات متعددة",
        descEn = "Verified Quran facts across multiple difficulty levels"
    )
}

data class ActiveGameRound(
    val gameType: QuranGameType,
    val isDailyChallenge: Boolean = false,
    val difficulty: Int = 1,
    val questionIndex: Int = 0,
    val totalQuestions: Int = 5,
    val score: Int = 0,
    val promptTitleAr: String = "",
    val promptTitleEn: String = "",
    val verseDisplayAr: String = "",
    val optionsAr: List<String> = emptyList(),
    val optionsEn: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val arrangeTargetWords: List<String> = emptyList(),
    val arrangePoolWords: List<IndexedValue<String>> = emptyList(),
    val arrangeSelectedIndices: List<Int> = emptyList(),
    val explanationAr: String = "",
    val explanationEn: String = "",
    val isAnswered: Boolean = false,
    val isLastAnswerCorrect: Boolean = false,
    val isFinished: Boolean = false
)

class NoorixV2FeatureController(
    private val application: Application,
    private val scope: CoroutineScope,
    private val repository: NoorixRepository,
    private val notificationScheduler: PrayerNotificationScheduler
) {
    private val store = V2PersistenceStore(application)
    private val aiAssistant = NoorixAiAssistant()
    val recorderAndMatcher = RecitationRecorderAndMatcher()

    // ---------------- Noorix AI ----------------
    private val _aiMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    private val _aiStreamingText = MutableStateFlow("")
    val aiStreamingText: StateFlow<String> = _aiStreamingText.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _remainingAiQuota = MutableStateFlow(aiAssistant.remainingQuotaInMinute())
    val remainingAiQuota: StateFlow<Int> = _remainingAiQuota.asStateFlow()

    // ---------------- Daily Tasks ----------------
    private val _dailyTasks = MutableStateFlow(DailyTasksSnapshot())
    val dailyTasks: StateFlow<DailyTasksSnapshot> = _dailyTasks.asStateFlow()

    private val _dailyTaskError = MutableStateFlow<String?>(null)
    val dailyTaskError: StateFlow<String?> = _dailyTaskError.asStateFlow()

    // ---------------- Quran Memorization ----------------
    private val _memoUi = MutableStateFlow(MemorizationSessionUiState())
    val memoUi: StateFlow<MemorizationSessionUiState> = _memoUi.asStateFlow()

    private val _memoProgress = MutableStateFlow(MemorizationProgressState())
    val memoProgress: StateFlow<MemorizationProgressState> = _memoProgress.asStateFlow()

    val recordingState: StateFlow<PrivateRecordingUiState> = recorderAndMatcher.recordingState

    // ---------------- Quran 2D Games ----------------
    private val _gamesProgress = MutableStateFlow(QuranGamesProgressState())
    val gamesProgress: StateFlow<QuranGamesProgressState> = _gamesProgress.asStateFlow()

    private val _activeGameRound = MutableStateFlow<ActiveGameRound?>(null)
    val activeGameRound: StateFlow<ActiveGameRound?> = _activeGameRound.asStateFlow()

    // ---------------- Security & Privacy ----------------
    private val _privacySettings = MutableStateFlow(PrivacySettingsState())
    val privacySettings: StateFlow<PrivacySettingsState> = _privacySettings.asStateFlow()

    private val _privateRecordingsCount = MutableStateFlow(0)
    val privateRecordingsCount: StateFlow<Int> = _privateRecordingsCount.asStateFlow()

    private var activeSurahPool: List<SurahDetail> = VerifiedQuranBundle.bundledSurahs

    init {
        val loadedPrivacy = store.loadPrivacySettings()
        _privacySettings.value = loadedPrivacy
        if (loadedPrivacy.saveAiChatHistory) {
            _aiMessages.value = store.loadAiChatHistory()
        }
        _dailyTasks.value = store.loadDailyTasks()
        _memoProgress.value = store.loadMemorizationProgress()
        _gamesProgress.value = store.loadGamesProgress()
        refreshPrivateRecordingsCount()
        initializeMemorizationTokens(VerifiedQuranBundle.bundledSurahs.first(), 1, 7, MemoDifficulty.EASY)
        scope.launch(Dispatchers.IO) {
            loadLocalAvailableSurahsForMemoAndGames()
        }
    }

    // ---------------- AI Actions ----------------

    fun sendAiMessage(rawPrompt: String, isOnline: Boolean, isArabic: Boolean) {
        if (_isAiLoading.value) return
        val sanitized = SecurityGuard.sanitizeUserInput(rawPrompt, SecurityGuard.MAX_AI_PROMPT_LENGTH)
        if (sanitized.isRejected) {
            _aiError.value = if (isArabic) sanitized.rejectionReasonAr else sanitized.rejectionReasonEn
            return
        }
        _aiError.value = null
        val userMsg = AiChatMessage(
            id = UUID.randomUUID().toString(),
            role = AiRole.USER,
            text = sanitized.cleanText,
            timestampMillis = System.currentTimeMillis()
        )
        val historyBeforeSend = _aiMessages.value.map { it.role.name to it.text }
        val updatedWithUser = _aiMessages.value + userMsg
        _aiMessages.value = updatedWithUser
        if (_privacySettings.value.saveAiChatHistory) {
            store.saveAiChatHistory(updatedWithUser)
        }

        _isAiLoading.value = true
        _aiStreamingText.value = ""

        scope.launch {
            val result = aiAssistant.streamAnswer(
                prompt = sanitized.cleanText,
                recentHistory = historyBeforeSend,
                isOnline = isOnline,
                isArabic = isArabic,
                onChunk = { accumulated -> _aiStreamingText.value = accumulated }
            )
            _remainingAiQuota.value = aiAssistant.remainingQuotaInMinute()
            _isAiLoading.value = false
            _aiStreamingText.value = ""
            result.fold(
                onSuccess = { reply ->
                    val botMsg = AiChatMessage(
                        id = UUID.randomUUID().toString(),
                        role = AiRole.ASSISTANT,
                        text = reply,
                        timestampMillis = System.currentTimeMillis(),
                        hasVerifiedSourceNote = true
                    )
                    val updated = _aiMessages.value + botMsg
                    _aiMessages.value = updated
                    if (_privacySettings.value.saveAiChatHistory) {
                        store.saveAiChatHistory(updated)
                    }
                },
                onFailure = { err ->
                    _aiError.value = err.message
                }
            )
        }
    }

    fun clearAiChat() {
        _aiMessages.value = emptyList()
        _aiStreamingText.value = ""
        _aiError.value = null
        store.clearAiChatHistory()
    }

    fun dismissAiError() {
        _aiError.value = null
    }

    // ---------------- Daily Tasks Actions ----------------

    fun toggleDailyTask(taskId: String) {
        val current = _dailyTasks.value
        val today = current.todayKey()
        val existingSet = current.completionsByDate[today].orEmpty().toMutableSet()
        if (existingSet.contains(taskId)) {
            existingSet.remove(taskId)
        } else {
            existingSet.add(taskId)
        }
        val nextMap = current.completionsByDate.toMutableMap()
        nextMap[today] = existingSet
        val updated = current.copy(completionsByDate = nextMap)
        _dailyTasks.value = updated
        store.saveDailyTasks(updated)
    }

    fun addCustomDailyTask(rawTitle: String, rawSubtitle: String, isArabic: Boolean): Boolean {
        val cleanTitle = SecurityGuard.sanitizeUserInput(rawTitle, SecurityGuard.MAX_CUSTOM_TASK_LENGTH)
        if (cleanTitle.isRejected) {
            _dailyTaskError.value = if (isArabic) cleanTitle.rejectionReasonAr else cleanTitle.rejectionReasonEn
            return false
        }
        val cleanSub = if (rawSubtitle.isBlank()) {
            ""
        } else {
            val subRes = SecurityGuard.sanitizeUserInput(rawSubtitle, 120)
            if (subRes.isRejected) "" else subRes.cleanText
        }
        _dailyTaskError.value = null
        val newTask = DailyTaskItem(
            id = "custom_${System.currentTimeMillis()}",
            titleAr = cleanTitle.cleanText,
            titleEn = cleanTitle.cleanText,
            subtitleAr = cleanSub.ifBlank { "مهمة عبادة مخصصة" },
            subtitleEn = cleanSub.ifBlank { "Custom worship goal" },
            category = DailyTaskCategory.CUSTOM,
            isCustom = true
        )
        val updated = _dailyTasks.value.copy(tasks = _dailyTasks.value.tasks + newTask)
        _dailyTasks.value = updated
        store.saveDailyTasks(updated)
        return true
    }

    fun deleteCustomDailyTask(taskId: String) {
        val current = _dailyTasks.value
        val target = current.tasks.firstOrNull { it.id == taskId && it.isCustom } ?: return
        val updatedTasks = current.tasks.filterNot { it.id == target.id }
        val updatedCompletions = current.completionsByDate.mapValues { (_, set) -> set - target.id }
        val updated = current.copy(tasks = updatedTasks, completionsByDate = updatedCompletions)
        _dailyTasks.value = updated
        store.saveDailyTasks(updated)
    }

    fun setDailyTaskGoal(goal: Int) {
        val current = _dailyTasks.value
        val bounded = goal.coerceIn(1, current.tasks.size.coerceAtLeast(1))
        val updated = current.copy(dailyGoalCount = bounded)
        _dailyTasks.value = updated
        store.saveDailyTasks(updated)
    }

    fun setDailyTasksReminder(enabled: Boolean, language: AppLanguage) {
        val current = _dailyTasks.value
        val updated = current.copy(reminderEnabled = enabled)
        _dailyTasks.value = updated
        store.saveDailyTasks(updated)
        notificationScheduler.scheduleDailyTasksReminder(
            enabled = enabled,
            hour = updated.reminderHour,
            minute = updated.reminderMinute,
            language = language
        )
    }

    fun clearDailyTaskError() {
        _dailyTaskError.value = null
    }

    // ---------------- Memorization & Recitation Actions ----------------

    private suspend fun loadLocalAvailableSurahsForMemoAndGames() {
        val offlineList = mutableListOf<SurahDetail>()
        val bundledNumbers = VerifiedQuranBundle.bundledSurahs.map { it.summary.number }.toSet()
        for (surahNum in 1..114) {
            if (surahNum in bundledNumbers) {
                VerifiedQuranBundle.getBundledSurah(surahNum)?.let { offlineList.add(it) }
            } else if (repository.downloadManager.isSurahTextDownloaded(surahNum)) {
                repository.downloadManager.loadOfflineSurahDetail(surahNum, "ar.alafasy")?.let {
                    offlineList.add(it)
                }
            }
        }
        if (offlineList.isNotEmpty()) {
            activeSurahPool = offlineList.sortedBy { it.summary.number }
            withContext(Dispatchers.Main) {
                _memoUi.value = _memoUi.value.copy(
                    availableSurahs = activeSurahPool.map { it.summary }
                )
            }
        }
    }

    fun selectMemoSurah(surahNumber: Int, isOnline: Boolean, isArabic: Boolean) {
        val bundled = activeSurahPool.firstOrNull { it.summary.number == surahNumber }
        if (bundled != null) {
            initializeMemorizationTokens(
                surah = bundled,
                startAyah = 1,
                endAyah = bundled.ayahs.size.coerceAtMost(8),
                difficulty = _memoUi.value.difficulty
            )
            return
        }
        _memoUi.value = _memoUi.value.copy(isLoadingSurah = true, statusMessage = null)
        scope.launch {
            val res = repository.fetchSurahDetail(surahNumber, "ar.alafasy", isOnline)
            res.fold(
                onSuccess = { detail ->
                    activeSurahPool = (activeSurahPool.filterNot { it.summary.number == detail.summary.number } + detail)
                        .sortedBy { it.summary.number }
                    initializeMemorizationTokens(
                        surah = detail,
                        startAyah = 1,
                        endAyah = detail.ayahs.size.coerceAtMost(6),
                        difficulty = _memoUi.value.difficulty
                    )
                },
                onFailure = {
                    _memoUi.value = _memoUi.value.copy(
                        isLoadingSurah = false,
                        statusMessage = if (isArabic) {
                            "تعذر تحميل السورة. تأكد من تنزيلها أوفلاين أو توفر الإنترنت."
                        } else {
                            "Could not load Surah. Download it offline or connect to the internet."
                        }
                    )
                }
            )
        }
    }

    fun setMemoAyahRange(startAyah: Int, endAyah: Int) {
        val current = _memoUi.value
        val maxAyah = current.activeSurah.ayahs.size.coerceAtLeast(1)
        val safeStart = startAyah.coerceIn(1, maxAyah)
        val safeEnd = endAyah.coerceIn(safeStart, maxAyah)
        initializeMemorizationTokens(current.activeSurah, safeStart, safeEnd, current.difficulty)
    }

    fun setMemoDifficulty(difficulty: MemoDifficulty) {
        val current = _memoUi.value
        initializeMemorizationTokens(current.activeSurah, current.startAyah, current.endAyah, difficulty)
    }

    fun regenerateHiddenWords() {
        val current = _memoUi.value
        val indices = pickRandomHiddenIndices(current.tokens.size, current.difficulty.fraction)
        _memoUi.value = current.copy(
            hiddenIndices = indices,
            revealedIndices = emptySet(),
            comparisonResult = null,
            statusMessage = null
        )
    }

    fun toggleManualWordHidden(wordIndex: Int) {
        val current = _memoUi.value
        val nextHidden = current.hiddenIndices.toMutableSet()
        if (nextHidden.contains(wordIndex)) {
            nextHidden.remove(wordIndex)
        } else {
            nextHidden.add(wordIndex)
        }
        _memoUi.value = current.copy(
            hiddenIndices = nextHidden,
            revealedIndices = current.revealedIndices - wordIndex
        )
    }

    fun revealSingleWord(wordIndex: Int) {
        val current = _memoUi.value
        _memoUi.value = current.copy(revealedIndices = current.revealedIndices + wordIndex)
    }

    fun revealAllWords() {
        val current = _memoUi.value
        _memoUi.value = current.copy(revealedIndices = current.hiddenIndices)
    }

    fun completeMemorizationExercise(isArabic: Boolean) {
        val current = _memoUi.value
        val prev = _memoProgress.value
        val fullRangeDone = current.startAyah == 1 && current.endAyah >= current.activeSurah.ayahs.size
        val nextMastered = if (fullRangeDone) prev.masteredSurahs + current.activeSurah.summary.number else prev.masteredSurahs
        val record = MemorizationSessionRecord(
            surahNumber = current.activeSurah.summary.number,
            surahNameAr = current.activeSurah.summary.arabicName,
            surahNameEn = current.activeSurah.summary.englishName,
            startAyah = current.startAyah,
            endAyah = current.endAyah,
            difficultyName = current.difficulty.name,
            timestampMillis = System.currentTimeMillis()
        )
        val updated = prev.copy(
            completedExercisesCount = prev.completedExercisesCount + 1,
            totalWordsPracticed = prev.totalWordsPracticed + current.tokens.size,
            masteredSurahs = nextMastered,
            recentSessions = (listOf(record) + prev.recentSessions).take(25)
        )
        _memoProgress.value = updated
        store.saveMemorizationProgress(updated)
        _memoUi.value = current.copy(
            statusMessage = if (isArabic) {
                "تم حفظ تمرين الحفظ في سجل التقدم المحلي بنجاح."
            } else {
                "Memorization exercise saved locally."
            }
        )
    }

    fun startPrivateRecording(isArabic: Boolean) {
        if (!_privacySettings.value.allowVoiceRecordingLocally) {
            _memoUi.value = _memoUi.value.copy(
                statusMessage = if (isArabic) {
                    "التسجيل الصوتي المحلي معطّل من إعدادات الأمان والخصوصية."
                } else {
                    "Local voice recording is disabled in Security & Privacy settings."
                }
            )
            return
        }
        recorderAndMatcher.startRecording(application, isArabic)
        refreshPrivateRecordingsCount()
    }

    fun stopPrivateRecording() {
        recorderAndMatcher.stopRecording()
        refreshPrivateRecordingsCount()
    }

    fun togglePrivatePlayback(isArabic: Boolean) {
        recorderAndMatcher.togglePlayback(isArabic)
    }

    fun deleteCurrentPrivateRecording() {
        recorderAndMatcher.deleteCurrentRecording()
        refreshPrivateRecordingsCount()
    }

    fun submitRecitationTranscript(recognizedTranscript: String, isArabic: Boolean) {
        val current = _memoUi.value
        if (current.tokens.isEmpty()) return
        val expectedWords = current.tokens.map { it.word }
        val result = RecitationRecorderAndMatcher.compareRecitationWords(expectedWords, recognizedTranscript)
        _memoUi.value = current.copy(
            comparisonResult = result,
            statusMessage = if (isArabic) {
                "تمت مطابقة ${result.matchedWordsCount} من أصل ${result.totalExpectedWords} كلمة (${result.matchPercentage}%)."
            } else {
                "Matched ${result.matchedWordsCount} of ${result.totalExpectedWords} words (${result.matchPercentage}%)."
            }
        )
    }

    fun submitManualSelfAssessment(correctWordCount: Int, isArabic: Boolean) {
        val current = _memoUi.value
        val expectedWords = current.tokens.map { it.word }
        if (expectedWords.isEmpty()) return
        val clamped = correctWordCount.coerceIn(0, expectedWords.size)
        val diffs = expectedWords.mapIndexed { idx, w ->
            RecitationWordDiff(
                expectedWord = w,
                status = if (idx < clamped) WordMatchStatus.MATCHED else WordMatchStatus.MISSING
            )
        }
        val pct = ((clamped * 100f) / expectedWords.size).toInt().coerceIn(0, 100)
        _memoUi.value = current.copy(
            comparisonResult = RecitationComparisonResult(
                recognizedTranscript = "",
                totalExpectedWords = expectedWords.size,
                matchedWordsCount = clamped,
                wordDiffs = diffs,
                matchPercentage = pct,
                isManualSelfAssessment = true
            ),
            statusMessage = if (isArabic) {
                "تم تسجيل التقييم الذاتي للتلاوة ($clamped / ${expectedWords.size})."
            } else {
                "Self-assessment recorded ($clamped / ${expectedWords.size})."
            }
        )
    }

    fun clearMemoStatus() {
        _memoUi.value = _memoUi.value.copy(statusMessage = null)
    }

    private fun initializeMemorizationTokens(
        surah: SurahDetail,
        startAyah: Int,
        endAyah: Int,
        difficulty: MemoDifficulty
    ) {
        val boundedStart = startAyah.coerceIn(1, surah.ayahs.size.coerceAtLeast(1))
        val boundedEnd = endAyah.coerceIn(boundedStart, surah.ayahs.size.coerceAtLeast(1))
        val tokens = mutableListOf<MemoWordToken>()
        var idx = 0
        surah.ayahs
            .filter { it.numberInSurah in boundedStart..boundedEnd }
            .forEach { ayah ->
                ayah.arabicText.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.forEach { word ->
                    tokens.add(MemoWordToken(index = idx++, ayahNumber = ayah.numberInSurah, word = word))
                }
            }
        val hidden = pickRandomHiddenIndices(tokens.size, difficulty.fraction)
        _memoUi.value = _memoUi.value.copy(
            availableSurahs = activeSurahPool.map { it.summary },
            activeSurah = surah,
            startAyah = boundedStart,
            endAyah = boundedEnd,
            difficulty = difficulty,
            tokens = tokens,
            hiddenIndices = hidden,
            revealedIndices = emptySet(),
            isLoadingSurah = false,
            comparisonResult = null,
            statusMessage = null
        )
    }

    private fun pickRandomHiddenIndices(totalWords: Int, fraction: Float): Set<Int> {
        if (totalWords <= 0) return emptySet()
        val count = (totalWords * fraction).toInt().coerceAtLeast(1).coerceAtMost(totalWords)
        return (0 until totalWords).shuffled(Random(System.currentTimeMillis())).take(count).toSet()
    }

    // ---------------- Quran 2D Games Actions ----------------

    fun startGame(gameType: QuranGameType, difficulty: Int = 1, isDailyChallenge: Boolean = false) {
        _activeGameRound.value = buildQuestionForRound(
            gameType = gameType,
            isDailyChallenge = isDailyChallenge,
            difficulty = difficulty.coerceIn(1, 3),
            questionIndex = 0,
            totalQuestions = 5,
            currentScore = 0
        )
    }

    fun answerOptionInGame(selectedIndex: Int) {
        val round = _activeGameRound.value ?: return
        if (round.isAnswered || round.isFinished) return
        val correct = selectedIndex == round.correctOptionIndex
        val gained = if (correct) 10 * round.difficulty else 0
        _activeGameRound.value = round.copy(
            score = round.score + gained,
            isAnswered = true,
            isLastAnswerCorrect = correct
        )
    }

    fun tapArrangeWord(poolItemIndex: Int) {
        val round = _activeGameRound.value ?: return
        if (round.isAnswered || round.isFinished) return
        if (round.arrangeSelectedIndices.contains(poolItemIndex)) return
        val nextSelected = round.arrangeSelectedIndices + poolItemIndex
        if (nextSelected.size == round.arrangeTargetWords.size) {
            val builtWords = nextSelected.mapNotNull { idx ->
                round.arrangePoolWords.firstOrNull { it.index == idx }?.value
            }
            val correct = builtWords == round.arrangeTargetWords
            val gained = if (correct) 15 * round.difficulty else 0
            _activeGameRound.value = round.copy(
                arrangeSelectedIndices = nextSelected,
                score = round.score + gained,
                isAnswered = true,
                isLastAnswerCorrect = correct
            )
        } else {
            _activeGameRound.value = round.copy(arrangeSelectedIndices = nextSelected)
        }
    }

    fun undoArrangeWord() {
        val round = _activeGameRound.value ?: return
        if (round.isAnswered || round.arrangeSelectedIndices.isEmpty()) return
        _activeGameRound.value = round.copy(
            arrangeSelectedIndices = round.arrangeSelectedIndices.dropLast(1)
        )
    }

    fun nextGameQuestion() {
        val round = _activeGameRound.value ?: return
        val nextIdx = round.questionIndex + 1
        if (nextIdx >= round.totalQuestions) {
            val prev = _gamesProgress.value
            val todayKey = formatDateKey()
            val prevBest = prev.bestScoresByGame[round.gameType.id] ?: 0
            val nextBestMap = prev.bestScoresByGame.toMutableMap()
            if (round.score > prevBest) {
                nextBestMap[round.gameType.id] = round.score
            }
            val updated = prev.copy(
                totalPoints = prev.totalPoints + round.score,
                roundsCompleted = prev.roundsCompleted + 1,
                dailyChallengeDateKey = if (round.isDailyChallenge) todayKey else prev.dailyChallengeDateKey,
                dailyChallengeCompleted = if (round.isDailyChallenge) true else prev.dailyChallengeCompleted,
                bestScoresByGame = nextBestMap
            )
            _gamesProgress.value = updated
            store.saveGamesProgress(updated)
            _activeGameRound.value = round.copy(isFinished = true)
            return
        }
        _activeGameRound.value = buildQuestionForRound(
            gameType = round.gameType,
            isDailyChallenge = round.isDailyChallenge,
            difficulty = round.difficulty,
            questionIndex = nextIdx,
            totalQuestions = round.totalQuestions,
            currentScore = round.score
        )
    }

    fun closeActiveGame() {
        _activeGameRound.value = null
    }

    private fun buildQuestionForRound(
        gameType: QuranGameType,
        isDailyChallenge: Boolean,
        difficulty: Int,
        questionIndex: Int,
        totalQuestions: Int,
        currentScore: Int
    ): ActiveGameRound {
        val surahCandidates = activeSurahPool.ifEmpty { VerifiedQuranBundle.bundledSurahs }
        val allVerses = surahCandidates.flatMap { surah ->
            surah.ayahs.mapNotNull { ayah ->
                val words = ayah.arabicText.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                if (words.size >= 3) Triple(surah.summary, ayah.numberInSurah, words) else null
            }
        }
        val distractionWordsPool = allVerses.flatMap { it.third }.distinct()

        return when (gameType) {
            QuranGameType.COMPLETE_VERSE, QuranGameType.MEMORY_CHALLENGE -> {
                val chosen = allVerses.random()
                val hideIdx = chosen.third.indices.random()
                val missingWord = chosen.third[hideIdx]
                val distractors = distractionWordsPool
                    .filter { it != missingWord }
                    .shuffled()
                    .take(3)
                val options = (listOf(missingWord) + distractors).shuffled()
                val correctIdx = options.indexOf(missingWord).coerceAtLeast(0)
                val maskedVerse = chosen.third.mapIndexed { idx, w ->
                    if (idx == hideIdx) "______" else w
                }.joinToString(" ")
                val fullVerse = chosen.third.joinToString(" ")
                ActiveGameRound(
                    gameType = gameType,
                    isDailyChallenge = isDailyChallenge,
                    difficulty = difficulty,
                    questionIndex = questionIndex,
                    totalQuestions = totalQuestions,
                    score = currentScore,
                    promptTitleAr = "${chosen.first.arabicName} • الآية ${chosen.second}",
                    promptTitleEn = "${chosen.first.englishName} • Ayah ${chosen.second}",
                    verseDisplayAr = maskedVerse,
                    optionsAr = options,
                    optionsEn = options,
                    correctOptionIndex = correctIdx,
                    explanationAr = "الآية الكاملة: $fullVerse",
                    explanationEn = "Complete verse: $fullVerse"
                )
            }

            QuranGameType.ARRANGE_WORDS -> {
                val filtered = allVerses.filter { it.third.size in 3..8 }.ifEmpty { allVerses }
                val chosen = filtered.random()
                val indexedWords = chosen.third.mapIndexed { i, w -> IndexedValue(i, w) }
                var shuffled = indexedWords.shuffled()
                if (shuffled.map { it.value } == chosen.third && indexedWords.size > 1) {
                    shuffled = indexedWords.reversed()
                }
                val fullVerse = chosen.third.joinToString(" ")
                ActiveGameRound(
                    gameType = gameType,
                    isDailyChallenge = isDailyChallenge,
                    difficulty = difficulty,
                    questionIndex = questionIndex,
                    totalQuestions = totalQuestions,
                    score = currentScore,
                    promptTitleAr = "رتّب كلمات ${chosen.first.arabicName} (الآية ${chosen.second})",
                    promptTitleEn = "Arrange words of ${chosen.first.englishName} (Ayah ${chosen.second})",
                    arrangeTargetWords = chosen.third,
                    arrangePoolWords = shuffled,
                    explanationAr = "الترتيب الصحيح: $fullVerse",
                    explanationEn = "Verified order: $fullVerse"
                )
            }

            QuranGameType.SURAH_QUIZ -> {
                val q = pickQuizQuestion(VerifiedQuranBundle.surahQuizBank, difficulty, questionIndex)
                ActiveGameRound(
                    gameType = gameType,
                    isDailyChallenge = isDailyChallenge,
                    difficulty = difficulty,
                    questionIndex = questionIndex,
                    totalQuestions = totalQuestions,
                    score = currentScore,
                    promptTitleAr = q.questionAr,
                    promptTitleEn = q.questionEn,
                    optionsAr = q.optionsAr,
                    optionsEn = q.optionsEn,
                    correctOptionIndex = q.correctIndex,
                    explanationAr = q.explanationAr,
                    explanationEn = q.explanationEn
                )
            }

            QuranGameType.QURAN_KNOWLEDGE -> {
                val q = pickQuizQuestion(VerifiedQuranBundle.quranKnowledgeBank, difficulty, questionIndex)
                ActiveGameRound(
                    gameType = gameType,
                    isDailyChallenge = isDailyChallenge,
                    difficulty = difficulty,
                    questionIndex = questionIndex,
                    totalQuestions = totalQuestions,
                    score = currentScore,
                    promptTitleAr = q.questionAr,
                    promptTitleEn = q.questionEn,
                    optionsAr = q.optionsAr,
                    optionsEn = q.optionsEn,
                    correctOptionIndex = q.correctIndex,
                    explanationAr = q.explanationAr,
                    explanationEn = q.explanationEn
                )
            }
        }
    }

    private fun pickQuizQuestion(
        bank: List<VerifiedQuizQuestion>,
        difficulty: Int,
        questionIndex: Int
    ): VerifiedQuizQuestion {
        val matching = bank.filter { it.difficulty <= difficulty }.ifEmpty { bank }
        val pool = matching.shuffled()
        return pool[questionIndex % pool.size]
    }

    // ---------------- Security & Privacy Actions ----------------

    fun setSaveAiChatHistory(enabled: Boolean) {
        val updated = _privacySettings.value.copy(saveAiChatHistory = enabled)
        _privacySettings.value = updated
        store.savePrivacySettings(updated)
        if (!enabled) {
            store.clearAiChatHistory()
        } else {
            store.saveAiChatHistory(_aiMessages.value)
        }
    }

    fun setAllowVoiceRecordingLocally(enabled: Boolean) {
        val updated = _privacySettings.value.copy(allowVoiceRecordingLocally = enabled)
        _privacySettings.value = updated
        store.savePrivacySettings(updated)
        if (!enabled) {
            recorderAndMatcher.clearAllRecordingsState()
        }
    }

    fun deleteAllPrivateRecordings(): Int {
        recorderAndMatcher.clearAllRecordingsState()
        val count = SecurityGuard.deleteAllPrivateRecordings(application)
        refreshPrivateRecordingsCount()
        return count
    }

    fun refreshPrivateRecordingsCount() {
        _privateRecordingsCount.value = SecurityGuard.listPrivateRecordings(application).size
    }

    fun release() {
        recorderAndMatcher.release()
    }
}
