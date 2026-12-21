package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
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
import com.example.data.repository.AiChatSession
import com.example.data.repository.AiResponseMode
import com.example.data.repository.AiRole
import com.example.data.repository.DailyTaskCategory
import com.example.data.repository.DailyTaskItem
import com.example.data.repository.DailyTasksSnapshot
import com.example.data.repository.InAppNotificationItem
import com.example.data.repository.InAppNotificationType
import com.example.data.repository.IslamicContentProvider
import com.example.data.repository.MemorizationProgressState
import com.example.data.repository.MemorizationSessionRecord
import com.example.data.repository.NoorixAchievementsCalculator
import com.example.data.repository.NotificationSyncBus
import com.example.data.repository.NoorixRepository
import com.example.data.repository.PrivacySettingsState
import com.example.data.repository.QuranGamesProgressState
import com.example.data.repository.QuranReadingTrackerState
import com.example.data.repository.SecurityAlertEntry
import com.example.data.repository.SecurityAlertSeverity
import com.example.data.repository.SmartRevisionEntry
import com.example.data.repository.V2PersistenceStore
import com.example.data.repository.V3PersistenceStore
import com.example.data.repository.VerifiedQuizQuestion
import com.example.data.repository.VerifiedQuranBundle
import com.example.data.repository.formatDateKey
import com.example.notifications.PrayerNotificationScheduler
import com.example.security.SecurityGuard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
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
        descAr = "معلومات قرآنية موثقة عبر ٥ مستويات متدرجة",
        descEn = "Verified Quran facts across 5 progressive difficulty levels"
    ),
    ISLAMIC_CHALLENGE(
        id = "islamic_challenge",
        titleAr = "تحديات إسلامية",
        titleEn = "Islamic Challenge",
        descAr = "أسئلة شرعية وثقافية إسلامية في أركان الإسلام والوضوء والصلاة والسنن",
        descEn = "Islamic knowledge across pillars of faith, Wudu, Salah, and Sunnah"
    ),
    PROPHETS_QUIZ(
        id = "prophets_quiz",
        titleAr = "اختبر معلوماتك عن الأنبياء",
        titleEn = "Prophets Quiz",
        descAr = "أسئلة موثقة من قصص الأنبياء وأولي العزم عليهم السلام",
        descEn = "Verified questions from the lives of the Prophets (PBUT)"
    ),
    SEERAH_CHALLENGE(
        id = "seerah_challenge",
        titleAr = "تحدي السيرة النبوية",
        titleEn = "Prophetic Seerah Challenge",
        descAr = "محطات السيرة العطرة من الميلاد والهجرة إلى فتح مكة",
        descEn = "Key milestones from the blessed Seerah of Prophet Muhammad ﷺ"
    ),
    HADITH_CHALLENGE(
        id = "hadith_challenge",
        titleAr = "تحدي الأحاديث",
        titleEn = "Hadith Challenge",
        descAr = "إكمال وفهم أحاديث صحيحة من الكتب الستة",
        descEn = "Complete and reflect on authentic Hadiths from the Six Books"
    ),
    KIDS_CHALLENGE(
        id = "kids_challenge",
        titleAr = "ألعاب الأطفال الإسلامية",
        titleEn = "Kids Islamic Challenge",
        descAr = "أسئلة مبسطة وممتعة للأطفال عن الآداب الإسلامية والصلوات",
        descEn = "Fun, age-friendly Islamic manners and pillars quiz for kids"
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
    private val v3Store = V3PersistenceStore(application)
    private val aiAssistant = NoorixAiAssistant()
    val recorderAndMatcher = RecitationRecorderAndMatcher()

    var selectedAiModelProvider: () -> String = { NoorixAiAssistant.DEFAULT_MODEL }
    var onAiTelemetryRecorded: ((latencyMs: Long, success: Boolean, errorSummary: String?) -> Unit)? = null

    // ---------------- Noorix AI (v4.0 Multi-Session + Dual Model + Search + Vision) ----------------
    private val _aiSessions = MutableStateFlow<List<AiChatSession>>(emptyList())
    val aiSessions: StateFlow<List<AiChatSession>> = _aiSessions.asStateFlow()

    private val _activeAiSessionId = MutableStateFlow(UUID.randomUUID().toString())
    val activeAiSessionId: StateFlow<String> = _activeAiSessionId.asStateFlow()

    private val _aiResponseMode = MutableStateFlow(AiResponseMode.AUTO)
    val aiResponseMode: StateFlow<AiResponseMode> = _aiResponseMode.asStateFlow()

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

    // ---------------- Quran Reading Tracker (v3.1) ----------------
    private val _quranTracker = MutableStateFlow(QuranReadingTrackerState())
    val quranTracker: StateFlow<QuranReadingTrackerState> = _quranTracker.asStateFlow()

    private val _surahAyahCounts = MutableStateFlow(
        VerifiedQuranBundle.bundledSurahs.associate { it.summary.number to it.ayahs.size }
    )
    val surahAyahCounts: StateFlow<Map<Int, Int>> = _surahAyahCounts.asStateFlow()

    // ---------------- Quran Memorization ----------------
    private val _memoUi = MutableStateFlow(MemorizationSessionUiState())
    val memoUi: StateFlow<MemorizationSessionUiState> = _memoUi.asStateFlow()

    private val _memoProgress = MutableStateFlow(MemorizationProgressState())
    val memoProgress: StateFlow<MemorizationProgressState> = _memoProgress.asStateFlow()

    val recordingState: StateFlow<PrivateRecordingUiState> = recorderAndMatcher.recordingState

    // ---------------- Quran & Islamic Games (v3.1 5-Level + Badges) ----------------
    private val _gamesProgress = MutableStateFlow(QuranGamesProgressState())
    val gamesProgress: StateFlow<QuranGamesProgressState> = _gamesProgress.asStateFlow()

    private val _activeGameRound = MutableStateFlow<ActiveGameRound?>(null)
    val activeGameRound: StateFlow<ActiveGameRound?> = _activeGameRound.asStateFlow()

    // ---------------- Notifications & Security Alerts (v3.1) ----------------
    private val _notifications = MutableStateFlow<List<InAppNotificationItem>>(emptyList())
    val notifications: StateFlow<List<InAppNotificationItem>> = _notifications.asStateFlow()

    val unreadNotificationsCount: StateFlow<Int> = _notifications
        .map { list -> list.count { !it.isRead } }
        .stateIn(scope, SharingStarted.Eagerly, 0)

    private val _securityAlerts = MutableStateFlow<List<SecurityAlertEntry>>(emptyList())
    val securityAlerts: StateFlow<List<SecurityAlertEntry>> = _securityAlerts.asStateFlow()

    private val _encouragingRemindersEnabled = MutableStateFlow(true)
    val encouragingRemindersEnabled: StateFlow<Boolean> = _encouragingRemindersEnabled.asStateFlow()

    // ---------------- Security & Privacy ----------------
    private val _privacySettings = MutableStateFlow(PrivacySettingsState())
    val privacySettings: StateFlow<PrivacySettingsState> = _privacySettings.asStateFlow()

    private val _privateRecordingsCount = MutableStateFlow(0)
    val privateRecordingsCount: StateFlow<Int> = _privateRecordingsCount.asStateFlow()

    private var activeSurahPool: List<SurahDetail> = VerifiedQuranBundle.bundledSurahs

    init {
        val loadedPrivacy = store.loadPrivacySettings()
        _privacySettings.value = loadedPrivacy
        _aiResponseMode.value = v3Store.loadAiResponseMode()

        if (loadedPrivacy.saveAiChatHistory) {
            val savedSessions = v3Store.loadAiSessions()
            if (savedSessions.isNotEmpty()) {
                _aiSessions.value = savedSessions
                _activeAiSessionId.value = savedSessions.first().id
                _aiMessages.value = savedSessions.first().messages
            } else {
                val legacy = store.loadAiChatHistory()
                if (legacy.isNotEmpty()) {
                    _aiMessages.value = legacy
                    val initialSession = AiChatSession(
                        id = _activeAiSessionId.value,
                        title = legacy.firstOrNull { it.role == AiRole.USER }?.text?.take(38) ?: "Noorix AI",
                        messages = legacy,
                        updatedAtMillis = legacy.lastOrNull()?.timestampMillis ?: System.currentTimeMillis()
                    )
                    _aiSessions.value = listOf(initialSession)
                    v3Store.saveAiSessions(_aiSessions.value)
                }
            }
        }

        _dailyTasks.value = store.loadDailyTasks()
        _quranTracker.value = v3Store.loadQuranTracker()
        _memoProgress.value = store.loadMemorizationProgress()
        _gamesProgress.value = store.loadGamesProgress()
        _notifications.value = v3Store.loadNotifications()
        _securityAlerts.value = v3Store.loadSecurityAlerts()
        _encouragingRemindersEnabled.value = v3Store.loadEncouragingRemindersEnabled()
        refreshPrivateRecordingsCount()
        initializeMemorizationTokens(VerifiedQuranBundle.bundledSurahs.first(), 1, 7, MemoDifficulty.EASY)
        scope.launch(Dispatchers.IO) {
            loadLocalAvailableSurahsForMemoAndGames()
        }
        scope.launch {
            NotificationSyncBus.revision.collect { rev ->
                if (rev > 0L) {
                    reloadNotificationsFromDisk()
                }
            }
        }
    }

    // ---------------- AI Actions ----------------

    fun setAiResponseMode(mode: AiResponseMode) {
        _aiResponseMode.value = mode
        v3Store.saveAiResponseMode(mode)
    }

    fun startNewAiSession() {
        if (_isAiLoading.value) return
        val currentMsgs = _aiMessages.value
        if (currentMsgs.isNotEmpty() && _privacySettings.value.saveAiChatHistory) {
            persistCurrentSessionSnapshot(currentMsgs)
        }
        _activeAiSessionId.value = UUID.randomUUID().toString()
        _aiMessages.value = emptyList()
        _aiStreamingText.value = ""
        _aiError.value = null
        store.clearAiChatHistory()
    }

    fun switchAiSession(sessionId: String) {
        if (_isAiLoading.value) return
        val target = _aiSessions.value.firstOrNull { it.id == sessionId } ?: return
        _activeAiSessionId.value = target.id
        _aiMessages.value = target.messages
        _aiStreamingText.value = ""
        _aiError.value = null
        if (_privacySettings.value.saveAiChatHistory) {
            store.saveAiChatHistory(target.messages)
        }
    }

    fun deleteAiSession(sessionId: String) {
        val next = _aiSessions.value.filterNot { it.id == sessionId }
        _aiSessions.value = next
        v3Store.saveAiSessions(next)
        if (_activeAiSessionId.value == sessionId) {
            val replacement = next.firstOrNull()
            if (replacement != null) {
                _activeAiSessionId.value = replacement.id
                _aiMessages.value = replacement.messages
                if (_privacySettings.value.saveAiChatHistory) {
                    store.saveAiChatHistory(replacement.messages)
                }
            } else {
                _activeAiSessionId.value = UUID.randomUUID().toString()
                _aiMessages.value = emptyList()
                store.clearAiChatHistory()
            }
        }
    }

    fun renameAiSession(sessionId: String, rawTitle: String) {
        val clean = SecurityGuard.sanitizeUserInput(rawTitle, 60)
        if (clean.isRejected) return
        val next = _aiSessions.value.map { session ->
            if (session.id == sessionId) session.copy(title = clean.cleanText) else session
        }
        _aiSessions.value = next
        v3Store.saveAiSessions(next)
    }

    fun searchAiMessages(query: String): List<AiChatMessage> {
        val clean = query.trim().lowercase()
        if (clean.isBlank()) return _aiMessages.value
        return _aiMessages.value.filter { it.text.lowercase().contains(clean) }
    }

    fun sendAiMessage(
        rawPrompt: String,
        isOnline: Boolean,
        isArabic: Boolean,
        attachedImage: Bitmap? = null
    ) {
        if (_isAiLoading.value) return
        val effectivePrompt = if (rawPrompt.isBlank() && attachedImage != null) {
            if (isArabic) "اشرح محتوى هذه الصورة بوضوح ودقة." else "Explain the contents of this image clearly."
        } else {
            rawPrompt
        }

        val suspiciousReason = SecurityGuard.classifySuspiciousInputReason(effectivePrompt)
        val sanitized = SecurityGuard.sanitizeUserInput(effectivePrompt, SecurityGuard.MAX_AI_PROMPT_LENGTH)
        if (sanitized.isRejected) {
            if (suspiciousReason != null) {
                recordSecurityAlert(
                    category = "AI_INPUT_GUARD",
                    summaryAr = suspiciousReason.first,
                    summaryEn = suspiciousReason.second,
                    severity = SecurityAlertSeverity.HIGH
                )
            }
            _aiError.value = if (isArabic) sanitized.rejectionReasonAr else sanitized.rejectionReasonEn
            return
        }

        _aiError.value = null
        val userMsg = AiChatMessage(
            id = UUID.randomUUID().toString(),
            role = AiRole.USER,
            text = sanitized.cleanText,
            timestampMillis = System.currentTimeMillis(),
            hasImageAttachment = attachedImage != null
        )
        val historyBeforeSend = _aiMessages.value.map { it.role.name to it.text }
        val updatedWithUser = _aiMessages.value + userMsg
        _aiMessages.value = updatedWithUser
        syncActiveAiSession(updatedWithUser)

        _isAiLoading.value = true
        _aiStreamingText.value = ""

        scope.launch {
            val result = aiAssistant.streamAnswer(
                prompt = sanitized.cleanText,
                recentHistory = historyBeforeSend,
                isOnline = isOnline,
                isArabic = isArabic,
                responseMode = _aiResponseMode.value,
                modelName = selectedAiModelProvider(),
                attachedImage = attachedImage,
                onTelemetry = onAiTelemetryRecorded,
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
                    syncActiveAiSession(updated)
                },
                onFailure = { err ->
                    val errMsg = err.message.orEmpty()
                    if (errMsg.contains("Rate limit", ignoreCase = true) || errMsg.contains("الحد المؤقت")) {
                        recordSecurityAlert(
                            category = "AI_RATE_LIMIT",
                            summaryAr = "تم تفعيل محدد المعدل لحماية Noorix AI من كثرة الطلبات المتتالية.",
                            summaryEn = "Sliding-window rate limiter temporarily paused rapid AI requests.",
                            severity = SecurityAlertSeverity.WARNING
                        )
                    }
                    _aiError.value = err.message
                }
            )
        }
    }

    private fun syncActiveAiSession(messages: List<AiChatMessage>) {
        if (!_privacySettings.value.saveAiChatHistory) return
        store.saveAiChatHistory(messages)
        persistCurrentSessionSnapshot(messages)
    }

    private fun persistCurrentSessionSnapshot(messages: List<AiChatMessage>) {
        if (messages.isEmpty()) return
        val activeId = _activeAiSessionId.value
        val title = messages.firstOrNull { it.role == AiRole.USER }?.text
            ?.replace('\n', ' ')
            ?.trim()
            ?.take(40)
            ?.ifBlank { "Noorix AI" } ?: "Noorix AI"
        val updatedSession = AiChatSession(
            id = activeId,
            title = title,
            messages = messages.takeLast(60),
            updatedAtMillis = System.currentTimeMillis()
        )
        val others = _aiSessions.value.filterNot { it.id == activeId }
        val next = (listOf(updatedSession) + others).take(20)
        _aiSessions.value = next
        v3Store.saveAiSessions(next)
    }

    fun clearAiChat() {
        val activeId = _activeAiSessionId.value
        _aiMessages.value = emptyList()
        _aiStreamingText.value = ""
        _aiError.value = null
        val remaining = _aiSessions.value.filterNot { it.id == activeId }
        _aiSessions.value = remaining
        v3Store.saveAiSessions(remaining)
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
        val suspicious = SecurityGuard.classifySuspiciousInputReason(rawTitle)
        val cleanTitle = SecurityGuard.sanitizeUserInput(rawTitle, SecurityGuard.MAX_CUSTOM_TASK_LENGTH)
        if (cleanTitle.isRejected) {
            if (suspicious != null) {
                recordSecurityAlert(
                    category = "TASK_INPUT_GUARD",
                    summaryAr = suspicious.first,
                    summaryEn = suspicious.second,
                    severity = SecurityAlertSeverity.HIGH
                )
            }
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

    // ---------------- Quran Reading & Khatmah Tracker (v3.1) ----------------

    fun updateSurahAyahCounts(surahs: List<SurahSummary>) {
        if (surahs.isEmpty()) return
        val map = _surahAyahCounts.value.toMutableMap()
        surahs.forEach { s ->
            if (s.number in 1..114 && s.numberOfAyahs > 0) {
                map[s.number] = s.numberOfAyahs
            }
        }
        _surahAyahCounts.value = map
    }

    fun recordSurahOpened(surahNumber: Int) {
        if (surahNumber !in 1..114) return
        val current = _quranTracker.value
        val today = formatDateKey()
        val (todayPages, nextStreak) = computeUpdatedStreak(current, today, addPage = false)
        if (current.lastReadDateKey == today && current.readingStreakDays == nextStreak) return
        val updated = current.copy(
            pagesReadToday = todayPages,
            lastReadDateKey = today,
            readingStreakDays = nextStreak
        )
        _quranTracker.value = updated
        v3Store.saveQuranTracker(updated)
    }

    fun toggleSurahCompleted(surahNumber: Int, forceComplete: Boolean? = null) {
        if (surahNumber !in 1..114) return
        val current = _quranTracker.value
        val alreadyRead = surahNumber in current.readSurahNumbers
        val markComplete = forceComplete ?: !alreadyRead
        if (markComplete == alreadyRead) return

        val today = formatDateKey()
        val (todayPages, nextStreak) = computeUpdatedStreak(
            current = current,
            todayKey = today,
            addPage = markComplete
        )
        val candidateSet = if (markComplete) {
            current.readSurahNumbers + surahNumber
        } else {
            current.readSurahNumbers - surahNumber
        }

        val completedFullKhatmah = candidateSet.size >= 114
        val updated = current.copy(
            readSurahNumbers = if (completedFullKhatmah) emptySet() else candidateSet,
            khatmahCount = if (completedFullKhatmah) current.khatmahCount + 1 else current.khatmahCount,
            pagesReadToday = todayPages,
            lastReadDateKey = today,
            readingStreakDays = nextStreak
        )
        _quranTracker.value = updated
        v3Store.saveQuranTracker(updated)

        if (completedFullKhatmah) {
            pushNotification(
                type = InAppNotificationType.ACHIEVEMENT,
                titleAr = "مبارك! أتممت ختمة القرآن الكريم",
                titleEn = "Mubarak! Full Quran Khatmah Completed",
                bodyAr = "تم تسجيل الختمة رقم ${updated.khatmahCount} في سجل متابعة القرآن وبدء ختمة جديدة.",
                bodyEn = "Khatmah #${updated.khatmahCount} recorded! Your next Khatmah cycle has begun.",
                actionRoute = "noorix_center"
            )
        }
        evaluateAndSyncBadges()
    }

    fun setDailyPagesTarget(target: Int) {
        val updated = _quranTracker.value.copy(dailyPagesTarget = target.coerceIn(1, 30))
        _quranTracker.value = updated
        v3Store.saveQuranTracker(updated)
    }

    fun incrementPagesReadToday(delta: Int = 1) {
        val current = _quranTracker.value
        val today = formatDateKey()
        val isNewDay = current.lastReadDateKey != today
        val basePages = if (isNewDay) 0 else current.pagesReadToday
        val nextPages = (basePages + delta).coerceIn(0, 604)
        val (_, nextStreak) = computeUpdatedStreak(current, today, addPage = false)
        val updated = current.copy(
            pagesReadToday = nextPages,
            lastReadDateKey = today,
            readingStreakDays = if (nextPages > 0) nextStreak.coerceAtLeast(1) else current.readingStreakDays
        )
        _quranTracker.value = updated
        v3Store.saveQuranTracker(updated)
        evaluateAndSyncBadges()
    }

    private fun computeUpdatedStreak(
        current: QuranReadingTrackerState,
        todayKey: String,
        addPage: Boolean
    ): Pair<Int, Int> {
        val isSameDay = current.lastReadDateKey == todayKey
        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayKey = formatDateKey(yesterdayCal)
        val nextPages = if (isSameDay) {
            current.pagesReadToday + if (addPage) 1 else 0
        } else {
            if (addPage) 1 else 0
        }
        val nextStreak = when {
            isSameDay -> current.readingStreakDays.coerceAtLeast(1)
            current.lastReadDateKey == yesterdayKey -> current.readingStreakDays + 1
            else -> 1
        }
        return nextPages to nextStreak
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
        val nowMillis = System.currentTimeMillis()
        val record = MemorizationSessionRecord(
            surahNumber = current.activeSurah.summary.number,
            surahNameAr = current.activeSurah.summary.arabicName,
            surahNameEn = current.activeSurah.summary.englishName,
            startAyah = current.startAyah,
            endAyah = current.endAyah,
            difficultyName = current.difficulty.name,
            timestampMillis = nowMillis
        )
        val nextQueue = upsertSmartRevisionEntry(
            existing = prev.revisionQueue,
            surahNumber = current.activeSurah.summary.number,
            surahNameAr = current.activeSurah.summary.arabicName,
            surahNameEn = current.activeSurah.summary.englishName,
            startAyah = current.startAyah,
            endAyah = current.endAyah,
            nowMillis = nowMillis
        )
        val updated = prev.copy(
            completedExercisesCount = prev.completedExercisesCount + 1,
            totalWordsPracticed = prev.totalWordsPracticed + current.tokens.size,
            masteredSurahs = nextMastered,
            recentSessions = (listOf(record) + prev.recentSessions).take(25),
            revisionQueue = nextQueue
        )
        _memoProgress.value = updated
        store.saveMemorizationProgress(updated)
        evaluateAndSyncBadges()
        _memoUi.value = current.copy(
            statusMessage = if (isArabic) {
                "تم حفظ تمرين الحفظ وجدولة المراجعة الذكية بنجاح."
            } else {
                "Memorization exercise saved and scheduled in Smart Revision."
            }
        )
    }

    fun markSmartRevisionReviewed(surahNumber: Int, isArabic: Boolean) {
        val prev = _memoProgress.value
        val nowMillis = System.currentTimeMillis()
        val surahSummary = activeSurahPool.firstOrNull { it.summary.number == surahNumber }?.summary
            ?: VerifiedQuranBundle.getBundledSurah(surahNumber)?.summary
        val existingEntry = prev.revisionQueue.firstOrNull { it.surahNumber == surahNumber }
        val nextQueue = upsertSmartRevisionEntry(
            existing = prev.revisionQueue,
            surahNumber = surahNumber,
            surahNameAr = existingEntry?.surahNameAr ?: surahSummary?.arabicName ?: "سورة $surahNumber",
            surahNameEn = existingEntry?.surahNameEn ?: surahSummary?.englishName ?: "Surah $surahNumber",
            startAyah = existingEntry?.startAyah ?: 1,
            endAyah = existingEntry?.endAyah ?: (surahSummary?.numberOfAyahs ?: 7),
            nowMillis = nowMillis
        )
        val updated = prev.copy(revisionQueue = nextQueue)
        _memoProgress.value = updated
        store.saveMemorizationProgress(updated)
        _memoUi.value = _memoUi.value.copy(
            statusMessage = if (isArabic) {
                "تمت مراجعة السورة وتحديث موعد المراجعة القادمة تلقائياً."
            } else {
                "Revision recorded! Next spaced review scheduled automatically."
            }
        )
    }

    private fun upsertSmartRevisionEntry(
        existing: List<SmartRevisionEntry>,
        surahNumber: Int,
        surahNameAr: String,
        surahNameEn: String,
        startAyah: Int,
        endAyah: Int,
        nowMillis: Long
    ): List<SmartRevisionEntry> {
        val cur = existing.firstOrNull { it.surahNumber == surahNumber }
        val nextInterval = when {
            cur == null -> 1
            cur.intervalDays < 2 -> 2
            cur.intervalDays < 4 -> 4
            cur.intervalDays < 7 -> 7
            cur.intervalDays < 14 -> 14
            else -> 30
        }
        val entry = SmartRevisionEntry(
            surahNumber = surahNumber,
            surahNameAr = surahNameAr,
            surahNameEn = surahNameEn,
            startAyah = startAyah,
            endAyah = endAyah,
            intervalDays = nextInterval,
            reviewCount = (cur?.reviewCount ?: 0) + 1,
            lastReviewedMillis = nowMillis
        )
        return (listOf(entry) + existing.filterNot { it.surahNumber == surahNumber }).take(40)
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

    // ---------------- Quran & Islamic Games (5 Levels + Auto-Save + XP/Badges) ----------------

    fun startGame(gameType: QuranGameType, difficulty: Int = 1, isDailyChallenge: Boolean = false) {
        _activeGameRound.value = buildQuestionForRound(
            gameType = gameType,
            isDailyChallenge = isDailyChallenge,
            difficulty = difficulty.coerceIn(1, 5),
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
        val nextRoundScore = round.score + gained
        _activeGameRound.value = round.copy(
            score = nextRoundScore,
            isAnswered = true,
            isLastAnswerCorrect = correct
        )
        // Auto-save immediately on every answered question
        recordQuestionScoreIncrement(
            gained = gained,
            gameId = round.gameType.id,
            roundScore = nextRoundScore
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
            val nextRoundScore = round.score + gained
            _activeGameRound.value = round.copy(
                arrangeSelectedIndices = nextSelected,
                score = nextRoundScore,
                isAnswered = true,
                isLastAnswerCorrect = correct
            )
            // Auto-save immediately when arrange verse completes
            recordQuestionScoreIncrement(
                gained = gained,
                gameId = round.gameType.id,
                roundScore = nextRoundScore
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
            val withCompletion = prev.copy(
                roundsCompleted = prev.roundsCompleted + 1,
                dailyChallengeDateKey = if (round.isDailyChallenge) todayKey else prev.dailyChallengeDateKey,
                dailyChallengeCompleted = if (round.isDailyChallenge) true else prev.dailyChallengeCompleted,
                bestScoresByGame = nextBestMap
            )
            val synced = syncBadgesAndLevel(withCompletion)
            _gamesProgress.value = synced
            store.saveGamesProgress(synced)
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

    private fun recordQuestionScoreIncrement(
        gained: Int,
        gameId: String,
        roundScore: Int
    ) {
        val prev = _gamesProgress.value
        val nextTotal = prev.totalPoints + gained
        val nextBestMap = prev.bestScoresByGame.toMutableMap()
        if (roundScore > (nextBestMap[gameId] ?: 0)) {
            nextBestMap[gameId] = roundScore
        }
        val interim = prev.copy(
            totalPoints = nextTotal,
            bestScoresByGame = nextBestMap
        )
        val synced = syncBadgesAndLevel(interim)
        _gamesProgress.value = synced
        store.saveGamesProgress(synced)
    }

    private fun evaluateAndSyncBadges() {
        val synced = syncBadgesAndLevel(_gamesProgress.value)
        if (synced != _gamesProgress.value) {
            _gamesProgress.value = synced
            store.saveGamesProgress(synced)
        }
    }

    private fun syncBadgesAndLevel(progress: QuranGamesProgressState): QuranGamesProgressState {
        val newLevel = NoorixAchievementsCalculator.computeXpLevel(progress.totalPoints)
        val computedBadges = NoorixAchievementsCalculator.buildBadges(
            gamesProgress = progress,
            quranTracker = _quranTracker.value,
            dailyStreakDays = _dailyTasks.value.currentStreakDays(),
            surahAyahCounts = _surahAyahCounts.value,
            memoCompletedCount = _memoProgress.value.completedExercisesCount
        )
        val newlyUnlocked = computedBadges.filter { it.unlocked && it.id !in progress.unlockedBadges }
        newlyUnlocked.forEach { badge ->
            pushNotification(
                type = InAppNotificationType.ACHIEVEMENT,
                titleAr = "وسام جديد: ${badge.titleAr}",
                titleEn = "New Badge: ${badge.titleEn}",
                bodyAr = badge.descAr,
                bodyEn = badge.descEn,
                actionRoute = "noorix_center"
            )
        }
        if (newLevel > progress.xpLevel) {
            pushNotification(
                type = InAppNotificationType.ACHIEVEMENT,
                titleAr = "ارتقاء إلى المستوى $newLevel",
                titleEn = "Leveled Up to XP Level $newLevel",
                bodyAr = "واصل التقدم في الألعاب التعليمية وتلاوة القرآن الكريم.",
                bodyEn = "Keep building your streak in Quran reading and educational challenges.",
                actionRoute = "quran_games"
            )
        }
        val allBadgeIds = progress.unlockedBadges + computedBadges.filter { it.unlocked }.map { it.id }
        return progress.copy(
            xpLevel = newLevel,
            unlockedBadges = allBadgeIds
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
                val lengthFiltered = when {
                    difficulty <= 2 -> allVerses.filter { it.third.size in 3..8 }
                    difficulty == 3 -> allVerses.filter { it.third.size in 4..12 }
                    else -> allVerses.filter { it.third.size >= 5 }
                }.ifEmpty { allVerses }
                val chosen = lengthFiltered.random()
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
                val maxWords = (5 + difficulty * 2).coerceAtMost(14)
                val filtered = allVerses.filter { it.third.size in 3..maxWords }.ifEmpty { allVerses }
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
                quizQuestionToRound(gameType, isDailyChallenge, difficulty, questionIndex, totalQuestions, currentScore, q)
            }

            QuranGameType.QURAN_KNOWLEDGE -> {
                val q = pickQuizQuestion(VerifiedQuranBundle.quranKnowledgeBank, difficulty, questionIndex)
                quizQuestionToRound(gameType, isDailyChallenge, difficulty, questionIndex, totalQuestions, currentScore, q)
            }

            QuranGameType.ISLAMIC_CHALLENGE -> {
                val q = pickQuizQuestion(VerifiedQuranBundle.islamicChallengeBank, difficulty, questionIndex)
                quizQuestionToRound(gameType, isDailyChallenge, difficulty, questionIndex, totalQuestions, currentScore, q)
            }

            QuranGameType.PROPHETS_QUIZ -> {
                val q = pickQuizQuestion(VerifiedQuranBundle.prophetsQuizBank, difficulty, questionIndex)
                quizQuestionToRound(gameType, isDailyChallenge, difficulty, questionIndex, totalQuestions, currentScore, q)
            }

            QuranGameType.SEERAH_CHALLENGE -> {
                val q = pickQuizQuestion(VerifiedQuranBundle.seerahChallengeBank, difficulty, questionIndex)
                quizQuestionToRound(gameType, isDailyChallenge, difficulty, questionIndex, totalQuestions, currentScore, q)
            }

            QuranGameType.HADITH_CHALLENGE -> {
                val q = pickQuizQuestion(VerifiedQuranBundle.hadithChallengeBank, difficulty, questionIndex)
                quizQuestionToRound(gameType, isDailyChallenge, difficulty, questionIndex, totalQuestions, currentScore, q)
            }

            QuranGameType.KIDS_CHALLENGE -> {
                val q = pickQuizQuestion(VerifiedQuranBundle.kidsChallengeBank, difficulty, questionIndex)
                quizQuestionToRound(gameType, isDailyChallenge, difficulty, questionIndex, totalQuestions, currentScore, q)
            }
        }
    }

    private fun quizQuestionToRound(
        gameType: QuranGameType,
        isDailyChallenge: Boolean,
        difficulty: Int,
        questionIndex: Int,
        totalQuestions: Int,
        currentScore: Int,
        q: VerifiedQuizQuestion
    ): ActiveGameRound = ActiveGameRound(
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

    private fun pickQuizQuestion(
        bank: List<VerifiedQuizQuestion>,
        difficulty: Int,
        questionIndex: Int
    ): VerifiedQuizQuestion {
        val exactMatch = bank.filter { it.difficulty == difficulty }
        val pool = if (exactMatch.size >= 2) {
            exactMatch.shuffled()
        } else {
            bank.filter { it.difficulty <= difficulty }.ifEmpty { bank }.shuffled()
        }
        return pool[questionIndex % pool.size]
    }

    // ---------------- In-App Notifications & Security Alerts (v3.1) ----------------

    fun ensureDailyNotifications() {
        val today = formatDateKey()
        if (v3Store.getLastDailyNudgeDateKey() == today) return
        v3Store.setLastDailyNudgeDateKey(today)
        val dayIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val prompts = IslamicContentProvider.encouragingWorshipPrompts
        val picked = prompts[dayIndex % prompts.size]
        pushNotification(
            type = InAppNotificationType.REMINDER,
            titleAr = picked.first.first,
            titleEn = picked.first.second,
            bodyAr = picked.second.first,
            bodyEn = picked.second.second,
            actionRoute = "noorix_center"
        )
        pushNotification(
            type = InAppNotificationType.CHALLENGE,
            titleAr = "تحدي اليوم متاح الآن",
            titleEn = "Today's Islamic Challenge Is Ready",
            bodyAr = "افتح التحديات التعليمية بمستوياتها الخمسة وارفع نقاطك وشاراتك.",
            bodyEn = "Open the 5-level educational challenges to earn XP and unlock badges.",
            actionRoute = "quran_games"
        )
    }

    fun reloadNotificationsFromDisk() {
        _notifications.value = v3Store.loadNotifications()
    }

    fun pushNotification(
        type: InAppNotificationType,
        titleAr: String,
        titleEn: String,
        bodyAr: String,
        bodyEn: String,
        actionRoute: String = ""
    ) {
        val item = InAppNotificationItem(
            id = UUID.randomUUID().toString(),
            type = type,
            titleAr = titleAr,
            titleEn = titleEn,
            bodyAr = bodyAr,
            bodyEn = bodyEn,
            timestampMillis = System.currentTimeMillis(),
            isRead = false,
            actionRoute = actionRoute
        )
        _notifications.value = v3Store.appendNotificationAtomic(item)
    }

    fun markNotificationRead(id: String) {
        val next = _notifications.value.map { if (it.id == id) it.copy(isRead = true) else it }
        _notifications.value = next
        v3Store.saveNotifications(next)
    }

    fun markAllNotificationsRead() {
        val next = _notifications.value.map { it.copy(isRead = true) }
        _notifications.value = next
        v3Store.saveNotifications(next)
    }

    fun deleteNotification(id: String) {
        _notifications.value = v3Store.deleteNotificationAtomic(id)
    }

    fun clearNotifications() {
        _notifications.value = emptyList()
        v3Store.saveNotifications(emptyList())
    }

    fun recordSecurityAlert(
        category: String,
        summaryAr: String,
        summaryEn: String,
        severity: SecurityAlertSeverity = SecurityAlertSeverity.WARNING
    ) {
        val entry = SecurityAlertEntry(
            id = UUID.randomUUID().toString(),
            category = category,
            summaryAr = summaryAr,
            summaryEn = summaryEn,
            timestampMillis = System.currentTimeMillis(),
            severity = severity
        )
        val updated = v3Store.appendSecurityAlert(entry)
        _securityAlerts.value = updated
        pushNotification(
            type = InAppNotificationType.SECURITY,
            titleAr = "تنبيه حماية وأمان",
            titleEn = "Security Protection Alert",
            bodyAr = summaryAr,
            bodyEn = summaryEn,
            actionRoute = "security_privacy"
        )
    }

    fun clearSecurityAlerts() {
        v3Store.clearSecurityAlerts()
        _securityAlerts.value = emptyList()
    }

    fun setEncouragingRemindersEnabled(enabled: Boolean, language: AppLanguage) {
        _encouragingRemindersEnabled.value = enabled
        v3Store.saveEncouragingRemindersEnabled(enabled)
        notificationScheduler.scheduleWorshipEncouragementReminders(enabled, language)
    }

    // ---------------- Security & Privacy Actions ----------------

    fun setSaveAiChatHistory(enabled: Boolean) {
        val updated = _privacySettings.value.copy(saveAiChatHistory = enabled)
        _privacySettings.value = updated
        store.savePrivacySettings(updated)
        if (!enabled) {
            store.clearAiChatHistory()
            v3Store.clearAiSessions()
            _aiSessions.value = emptyList()
        } else {
            syncActiveAiSession(_aiMessages.value)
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
