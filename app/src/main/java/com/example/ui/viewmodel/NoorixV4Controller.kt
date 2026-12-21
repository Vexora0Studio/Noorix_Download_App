package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import com.example.auth.GoogleAuthController
import com.example.auth.NoorixAuthState
import com.example.data.cloud.CloudAiConfig
import com.example.data.cloud.CloudAuditLog
import com.example.data.cloud.CloudContentReport
import com.example.data.cloud.CloudReleaseRecord
import com.example.data.cloud.CloudSyncStatus
import com.example.data.cloud.CloudUserRecord
import com.example.data.cloud.CommunityCategory
import com.example.data.cloud.CommunityComment
import com.example.data.cloud.CommunityPost
import com.example.data.cloud.NoorixCloudRepository
import com.example.data.cloud.V7SavedAiConversation
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerName
import com.example.data.repository.AcademyCertificate
import com.example.data.repository.AcademyCourse
import com.example.data.repository.AcademyProgressState
import com.example.data.repository.AiTelemetryState
import com.example.data.repository.IslamicEventsAndZakatCalculator
import com.example.data.repository.IslamicLibraryRepository
import com.example.data.repository.LibraryProgressState
import com.example.data.repository.SadaqahLogEntry
import com.example.data.repository.SmartNotificationSettings
import com.example.data.repository.V4PersistenceStore
import com.example.data.repository.ZakatCalculationInput
import com.example.data.repository.ZakatCalculationResult
import com.example.data.repository.ZakatSettings
import com.example.data.repository.formatDateKey
import com.example.notifications.PrayerNotificationScheduler
import com.example.security.SecurityGuard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

data class AdminDashboardUiState(
    val isLoading: Boolean = false,
    val users: List<CloudUserRecord> = emptyList(),
    val reports: List<CloudContentReport> = emptyList(),
    val allPosts: List<CommunityPost> = emptyList(),
    val auditLogs: List<CloudAuditLog> = emptyList(),
    val statusMessage: String? = null
)

class NoorixV4Controller(
    private val application: Application,
    private val scope: CoroutineScope,
    private val notificationScheduler: PrayerNotificationScheduler
) {
    val store = V4PersistenceStore(application)
    val authController = GoogleAuthController(application)
    private val cloudRepo = NoorixCloudRepository(application)

    val authState: StateFlow<NoorixAuthState> = authController.authState

    private val _isAdminVerified = MutableStateFlow(false)
    val isAdminVerified: StateFlow<Boolean> = _isAdminVerified.asStateFlow()

    // ---------------- Prayer Check-ins ----------------
    private val _prayerCheckIns = MutableStateFlow(store.loadPrayerCheckIns())
    val prayerCheckIns: StateFlow<Map<String, Set<String>>> = _prayerCheckIns.asStateFlow()

    // ---------------- Hadith Favorites ----------------
    private val _hadithFavorites = MutableStateFlow(store.loadHadithFavorites())
    val hadithFavorites: StateFlow<Set<String>> = _hadithFavorites.asStateFlow()

    // ---------------- Library & Academy ----------------
    private val _libraryProgress = MutableStateFlow(store.loadLibraryProgress())
    val libraryProgress: StateFlow<LibraryProgressState> = _libraryProgress.asStateFlow()

    private val _academyProgress = MutableStateFlow(store.loadAcademyProgress())
    val academyProgress: StateFlow<AcademyProgressState> = _academyProgress.asStateFlow()

    // ---------------- Sadaqah & Zakat ----------------
    private val _sadaqahEntries = MutableStateFlow(store.loadSadaqahEntries())
    val sadaqahEntries: StateFlow<List<SadaqahLogEntry>> = _sadaqahEntries.asStateFlow()

    private val _zakatSettings = MutableStateFlow(store.loadZakatSettings())
    val zakatSettings: StateFlow<ZakatSettings> = _zakatSettings.asStateFlow()

    private val _lastZakatResult = MutableStateFlow<ZakatCalculationResult?>(null)
    val lastZakatResult: StateFlow<ZakatCalculationResult?> = _lastZakatResult.asStateFlow()

    // ---------------- Smart Notifications & DND ----------------
    private val _smartNotifications = MutableStateFlow(store.loadSmartNotificationSettings())
    val smartNotifications: StateFlow<SmartNotificationSettings> = _smartNotifications.asStateFlow()

    // ---------------- Cloud Config, Community & Releases ----------------
    private val _cloudAiConfig = MutableStateFlow(CloudAiConfig())
    val cloudAiConfig: StateFlow<CloudAiConfig> = _cloudAiConfig.asStateFlow()

    private val _cloudReleases = MutableStateFlow<List<CloudReleaseRecord>>(emptyList())
    val cloudReleases: StateFlow<List<CloudReleaseRecord>> = _cloudReleases.asStateFlow()

    private val _communityPosts = MutableStateFlow<List<CommunityPost>>(emptyList())
    val communityPosts: StateFlow<List<CommunityPost>> = _communityPosts.asStateFlow()

    private val _likedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val likedPostIds: StateFlow<Set<String>> = _likedPostIds.asStateFlow()

    private val _activePostComments = MutableStateFlow<List<CommunityComment>>(emptyList())
    val activePostComments: StateFlow<List<CommunityComment>> = _activePostComments.asStateFlow()

    private val _communityMessage = MutableStateFlow<String?>(null)
    val communityMessage: StateFlow<String?> = _communityMessage.asStateFlow()

    private val _profileStatusMessage = MutableStateFlow<String?>(null)
    val profileStatusMessage: StateFlow<String?> = _profileStatusMessage.asStateFlow()

    private val _adminState = MutableStateFlow(AdminDashboardUiState())
    val adminState: StateFlow<AdminDashboardUiState> = _adminState.asStateFlow()

    // ---------------- AI Telemetry & Model ----------------
    private val _selectedAiModel = MutableStateFlow(store.loadSelectedAiModel())
    val selectedAiModel: StateFlow<String> = _selectedAiModel.asStateFlow()

    private val _aiTelemetry = MutableStateFlow(store.loadAiTelemetry())
    val aiTelemetry: StateFlow<AiTelemetryState> = _aiTelemetry.asStateFlow()

    // ---------------- V7 Cloud Sync & Saved AI Threads ----------------
    private val _cloudSyncStatus = MutableStateFlow(CloudSyncStatus.LOCAL_ONLY)
    val cloudSyncStatus: StateFlow<CloudSyncStatus> = _cloudSyncStatus.asStateFlow()

    private val _savedAiConversations = MutableStateFlow<List<V7SavedAiConversation>>(emptyList())
    val savedAiConversations: StateFlow<List<V7SavedAiConversation>> = _savedAiConversations.asStateFlow()

    private val _v7SyncedPayloads = MutableStateFlow<Map<String, String>>(emptyMap())
    val v7SyncedPayloads: StateFlow<Map<String, String>> = _v7SyncedPayloads.asStateFlow()

    init {
        scope.launch {
            authState.collect { auth ->
                cloudRepo.clearAllListeners()
                if (auth.isSignedIn && auth.uid.isNotBlank()) {
                    _cloudSyncStatus.value = CloudSyncStatus.SYNCING
                    val admin = cloudRepo.checkHasAdminAccess(auth.uid, auth.email, auth.isEmailVerified)
                    _isAdminVerified.value = admin
                    cloudRepo.listenToAiConfig { cfg ->
                        _cloudAiConfig.value = cfg
                    }
                    cloudRepo.listenToCommunityPosts(
                        onPosts = { posts ->
                            _communityPosts.value = posts
                            refreshLikedFlagsForPosts(posts, auth.uid)
                        },
                        onError = { err -> _communityMessage.value = err }
                    )
                    cloudRepo.fetchCloudReleases().onSuccess { _cloudReleases.value = it }
                    val statesRes = cloudRepo.fetchAllV7UserStates(auth.uid)
                    statesRes.onSuccess { _v7SyncedPayloads.value = it }
                    cloudRepo.fetchSavedAiConversations(auth.uid).onSuccess { _savedAiConversations.value = it }
                    _cloudSyncStatus.value = if (statesRes.isSuccess) CloudSyncStatus.SYNCED else CloudSyncStatus.ERROR
                } else {
                    _isAdminVerified.value = false
                    _communityPosts.value = emptyList()
                    _likedPostIds.value = emptySet()
                    _activePostComments.value = emptyList()
                    _savedAiConversations.value = emptyList()
                    _v7SyncedPayloads.value = emptyMap()
                    _cloudSyncStatus.value = CloudSyncStatus.LOCAL_ONLY
                }
            }
        }
    }

    // ---------------- Auth & Profile ----------------

    fun signInWithGoogle(
        activityContext: Context,
        isArabic: Boolean,
        preferredLanguageCode: String,
        khatmahPct: Int,
        totalXp: Int,
        streakDays: Int
    ) {
        scope.launch {
            authController.signInWithGoogle(activityContext, isArabic).onSuccess { state ->
                if (state.uid.isNotBlank()) {
                    cloudRepo.syncUserProfile(
                        uid = state.uid,
                        displayName = state.displayName,
                        email = state.email,
                        photoUrl = state.photoUrl,
                        preferredLanguage = preferredLanguageCode,
                        khatmahPct = khatmahPct,
                        totalXp = totalXp,
                        streakDays = streakDays
                    )
                    cloudRepo.appendAuditLog(state.uid, "user_signin", "Google Sign-In completed")
                    _profileStatusMessage.value = if (isArabic) {
                        "تم تسجيل الدخول ومزامنة ملفك بنجاح."
                    } else {
                        "Signed in and profile synced successfully."
                    }
                }
            }
        }
    }

    fun syncProfileAndDailyLifeNow(
        isArabic: Boolean,
        preferredLanguageCode: String,
        khatmahPct: Int,
        totalXp: Int,
        streakDays: Int,
        adhkarCompletedCount: Int,
        quranPagesRead: Int
    ) {
        val auth = authState.value
        if (!auth.isSignedIn || auth.uid.isBlank()) {
            _profileStatusMessage.value = if (isArabic) {
                "سجّل الدخول بحساب Google أولاً لتفعيل المزامنة السحابية."
            } else {
                "Sign in with Google first to sync to the cloud."
            }
            return
        }
        val today = formatDateKey()
        val prayersToday = _prayerCheckIns.value[today]?.size ?: 0
        val hijri = IslamicEventsAndZakatCalculator.currentHijriSnapshot()
        scope.launch {
            val res = cloudRepo.syncUserProfile(
                uid = auth.uid,
                displayName = auth.displayName,
                email = auth.email,
                photoUrl = auth.photoUrl,
                preferredLanguage = preferredLanguageCode,
                khatmahPct = khatmahPct,
                totalXp = totalXp,
                streakDays = streakDays
            )
            cloudRepo.syncDailyLifeLog(
                uid = auth.uid,
                dateKey = today,
                prayersCompletedCount = prayersToday,
                adhkarCompletedCount = adhkarCompletedCount,
                quranPagesRead = quranPagesRead,
                fastingObserved = hijri.isRamadan
            )
            cloudRepo.appendAuditLog(auth.uid, "profile_sync", "Synced profile and daily life log ($today)")
            _profileStatusMessage.value = res.fold(
                onSuccess = {
                    if (isArabic) "تمت المزامنة السحابية لحسابك بنجاح." else "Cloud profile and worship logs synced."
                },
                onFailure = {
                    if (isArabic) "تعذر الاتصال بالسحابة حالياً." else "Cloud sync failed. Check internet connection."
                }
            )
        }
    }

    fun signOut() {
        scope.launch {
            authController.signOut {
                cloudRepo.clearAllListeners()
            }
            _isAdminVerified.value = false
            _adminState.value = AdminDashboardUiState()
        }
    }

    fun deleteCloudAndLocalProfile(isArabic: Boolean, onLocalCleared: () -> Unit) {
        val uid = authState.value.uid
        scope.launch {
            if (uid.isNotBlank()) {
                cloudRepo.deleteUserCloudData(uid)
            }
            store.clearAllV4LocalData()
            _prayerCheckIns.value = emptyMap()
            _hadithFavorites.value = emptySet()
            _libraryProgress.value = LibraryProgressState()
            _academyProgress.value = AcademyProgressState()
            _sadaqahEntries.value = emptyList()
            _smartNotifications.value = SmartNotificationSettings()
            onLocalCleared()
            if (uid.isNotBlank()) {
                authController.signOut { cloudRepo.clearAllListeners() }
            }
            _profileStatusMessage.value = if (isArabic) {
                "تم حذف جميع بياناتك المحلية والسحابية بنجاح."
            } else {
                "All local and cloud account data has been deleted."
            }
        }
    }

    fun exportBackupJson(khatmahPct: Int, totalXp: Int, streakDays: Int): String {
        val name = authState.value.displayName.ifBlank { "Noorix User" }
        return store.exportBackupJson(name, khatmahPct, totalXp, streakDays)
    }

    fun syncV7StateSlice(stateId: String, payloadJson: String) {
        val auth = authState.value
        if (!auth.isSignedIn || auth.uid.isBlank()) {
            _cloudSyncStatus.value = CloudSyncStatus.LOCAL_ONLY
            return
        }
        scope.launch {
            _cloudSyncStatus.value = CloudSyncStatus.SYNCING
            val res = cloudRepo.syncV7UserState(auth.uid, stateId, payloadJson)
            if (res.isSuccess) {
                _v7SyncedPayloads.value = _v7SyncedPayloads.value + (stateId to payloadJson)
                _cloudSyncStatus.value = CloudSyncStatus.SYNCED
            } else {
                _cloudSyncStatus.value = CloudSyncStatus.ERROR
            }
        }
    }

    fun syncSavedAiConversation(
        conversationId: String,
        title: String,
        messagesJson: String,
        isFavorite: Boolean,
        modelUsed: String
    ) {
        val auth = authState.value
        if (!auth.isSignedIn || auth.uid.isBlank()) return
        scope.launch {
            _cloudSyncStatus.value = CloudSyncStatus.SYNCING
            val res = cloudRepo.syncSavedAiConversation(
                uid = auth.uid,
                conversationId = conversationId,
                title = title,
                messagesJson = messagesJson,
                isFavorite = isFavorite,
                modelUsed = modelUsed
            )
            if (res.isSuccess) {
                cloudRepo.fetchSavedAiConversations(auth.uid).onSuccess {
                    _savedAiConversations.value = it
                }
                _cloudSyncStatus.value = CloudSyncStatus.SYNCED
            } else {
                _cloudSyncStatus.value = CloudSyncStatus.ERROR
            }
        }
    }

    fun deleteSavedAiConversation(conversationId: String) {
        val auth = authState.value
        if (!auth.isSignedIn || auth.uid.isBlank()) return
        scope.launch {
            cloudRepo.deleteSavedAiConversation(auth.uid, conversationId).onSuccess {
                _savedAiConversations.value = _savedAiConversations.value.filterNot { it.id == conversationId }
            }
        }
    }

    fun refreshSavedAiConversations() {
        val auth = authState.value
        if (!auth.isSignedIn || auth.uid.isBlank()) return
        scope.launch {
            cloudRepo.fetchSavedAiConversations(auth.uid).onSuccess {
                _savedAiConversations.value = it
            }
        }
    }

    fun clearProfileStatus() {
        _profileStatusMessage.value = null
    }

    // ---------------- Prayer Check-ins ----------------

    fun togglePrayerCheckIn(prayer: PrayerName, dateKey: String = formatDateKey()) {
        val current = _prayerCheckIns.value.toMutableMap()
        val set = current[dateKey].orEmpty().toMutableSet()
        if (set.contains(prayer.key)) {
            set.remove(prayer.key)
        } else {
            set.add(prayer.key)
        }
        current[dateKey] = set
        _prayerCheckIns.value = current
        store.savePrayerCheckIns(current)
    }

    fun getTodayCheckedPrayers(): Set<String> = _prayerCheckIns.value[formatDateKey()].orEmpty()

    // ---------------- Hadith Favorites ----------------

    fun toggleHadithFavorite(hadithId: String) {
        val cur = _hadithFavorites.value.toMutableSet()
        if (!cur.add(hadithId)) cur.remove(hadithId)
        _hadithFavorites.value = cur
        store.saveHadithFavorites(cur)
    }

    // ---------------- Islamic Library & Academy ----------------

    fun markArticleRead(articleId: String) {
        val cur = _libraryProgress.value
        val updated = cur.copy(readArticleIds = cur.readArticleIds + articleId)
        _libraryProgress.value = updated
        store.saveLibraryProgress(updated)
    }

    fun toggleArticleBookmark(articleId: String) {
        val cur = _libraryProgress.value
        val next = cur.bookmarkedArticleIds.toMutableSet()
        if (!next.add(articleId)) next.remove(articleId)
        val updated = cur.copy(bookmarkedArticleIds = next)
        _libraryProgress.value = updated
        store.saveLibraryProgress(updated)
    }

    fun submitAcademyLessonQuiz(course: AcademyCourse, lessonId: String, selectedIndex: Int): Boolean {
        val lesson = course.lessons.firstOrNull { it.id == lessonId } ?: return false
        val isCorrect = selectedIndex == lesson.quiz.correctIndex
        val cur = _academyProgress.value
        val nextScores = cur.lessonQuizScores.toMutableMap()
        nextScores[lessonId] = if (isCorrect) 100 else (nextScores[lessonId] ?: 50)
        val nextCompleted = if (isCorrect) cur.completedLessonIds + lessonId else cur.completedLessonIds
        val courseDone = course.lessons.all { it.id in nextCompleted }
        val existingCert = cur.certificates.any { it.courseId == course.id }
        val nextCerts = if (courseDone && !existingCert) {
            val avg = course.lessons.map { nextScores[it.id] ?: 100 }.average().toInt()
            val learner = authState.value.displayName.ifBlank { "طالب علم / Noorix Learner" }
            val cert = IslamicLibraryRepository.createUnofficialCertificate(
                course = course,
                learnerName = learner,
                scorePct = avg,
                issuedDateKey = formatDateKey()
            )
            listOf(cert) + cur.certificates
        } else {
            cur.certificates
        }
        val updated = cur.copy(
            completedLessonIds = nextCompleted,
            lessonQuizScores = nextScores,
            certificates = nextCerts
        )
        _academyProgress.value = updated
        store.saveAcademyProgress(updated)
        return isCorrect
    }

    fun issueCourseCertificateIfEligible(course: AcademyCourse): AcademyCertificate? {
        val cur = _academyProgress.value
        cur.certificates.firstOrNull { it.courseId == course.id }?.let { return it }
        if (!course.lessons.all { it.id in cur.completedLessonIds }) return null
        val avg = course.lessons.map { cur.lessonQuizScores[it.id] ?: 100 }.average().toInt()
        val cert = IslamicLibraryRepository.createUnofficialCertificate(
            course = course,
            learnerName = authState.value.displayName.ifBlank { "طالب علم / Noorix Learner" },
            scorePct = avg,
            issuedDateKey = formatDateKey()
        )
        val updated = cur.copy(certificates = listOf(cert) + cur.certificates)
        _academyProgress.value = updated
        store.saveAcademyProgress(updated)
        return cert
    }

    // ---------------- Zakat & Sadaqah ----------------

    fun computeZakat(input: ZakatCalculationInput): ZakatCalculationResult {
        val nextSettings = _zakatSettings.value.copy(
            goldPricePerGram = input.goldPricePerGram,
            silverPricePerGram = input.silverPricePerGram
        )
        _zakatSettings.value = nextSettings
        store.saveZakatSettings(nextSettings)
        val result = IslamicEventsAndZakatCalculator.calculateZakat(input)
        _lastZakatResult.value = result
        return result
    }

    fun updateZakatCurrency(currency: String) {
        val next = _zakatSettings.value.copy(currency = currency.trim().ifBlank { "EGP" }.take(8))
        _zakatSettings.value = next
        store.saveZakatSettings(next)
    }

    fun addSadaqahEntry(
        amount: Double,
        category: String,
        note: String,
        isArabic: Boolean
    ): Boolean {
        if (amount <= 0.0) return false
        val safeNote = if (note.isBlank()) "" else SecurityGuard.sanitizeUserInput(note, 160).cleanText
        val entry = SadaqahLogEntry(
            id = "sad_${UUID.randomUUID().toString().replace("-", "").take(12)}",
            amount = amount,
            currency = _zakatSettings.value.currency,
            category = category.ifBlank { if (isArabic) "صدقة عامة" else "General Sadaqah" },
            dateKey = formatDateKey(),
            note = safeNote,
            timestampMillis = System.currentTimeMillis()
        )
        val next = listOf(entry) + _sadaqahEntries.value
        _sadaqahEntries.value = next
        store.saveSadaqahEntries(next)

        val uid = authState.value.uid
        if (uid.isNotBlank()) {
            scope.launch {
                cloudRepo.syncSadaqahEntry(
                    uid = uid,
                    entryId = entry.id,
                    amount = entry.amount,
                    currency = entry.currency,
                    category = entry.category,
                    dateKey = entry.dateKey,
                    note = entry.note
                )
            }
        }
        return true
    }

    fun deleteSadaqahEntry(id: String) {
        val next = _sadaqahEntries.value.filterNot { it.id == id }
        _sadaqahEntries.value = next
        store.saveSadaqahEntries(next)
    }

    // ---------------- Smart Notifications & DND ----------------

    fun updateSmartNotifications(
        next: SmartNotificationSettings,
        language: AppLanguage,
        dailyTasksReminderEnabled: Boolean,
        dailyTasksHour: Int,
        dailyTasksMinute: Int,
        encouragingEnabled: Boolean
    ) {
        _smartNotifications.value = next
        store.saveSmartNotificationSettings(next)
        notificationScheduler.scheduleAdhkarReminders(
            enabled = next.adhkarEnabled,
            language = language,
            dndEnabled = next.dndEnabled,
            dndStartHour = next.dndStartHour,
            dndEndHour = next.dndEndHour
        )
        notificationScheduler.scheduleDailyTasksReminder(
            enabled = dailyTasksReminderEnabled && next.quranReminderEnabled,
            hour = dailyTasksHour,
            minute = dailyTasksMinute,
            language = language,
            dndEnabled = next.dndEnabled,
            dndStartHour = next.dndStartHour,
            dndEndHour = next.dndEndHour
        )
        notificationScheduler.scheduleWorshipEncouragementReminders(
            enabled = encouragingEnabled && (next.fastingReminderEnabled || next.eventsReminderEnabled),
            language = language,
            dndEnabled = next.dndEnabled,
            dndStartHour = next.dndStartHour,
            dndEndHour = next.dndEndHour
        )
    }

    // ---------------- AI Model & Telemetry ----------------

    fun setSelectedAiModel(modelName: String) {
        val safe = when (modelName) {
            "gemini-3.5-flash-lite", "gemini-3.8-flash", "gemini-4-hydrogen" -> modelName
            else -> "gemini-4-hydrogen"
        }
        _selectedAiModel.value = safe
        store.saveAiModelAndTelemetry(safe, _aiTelemetry.value)
    }

    fun recordAiTelemetry(latencyMs: Long, success: Boolean, errorSummary: String?) {
        val cur = _aiTelemetry.value
        val nextTotal = cur.totalRequests + 1
        val nextFailed = if (success) cur.failedRequests else cur.failedRequests + 1
        val nextAvg = if (cur.totalRequests == 0) {
            latencyMs
        } else {
            ((cur.avgLatencyMs * cur.totalRequests) + latencyMs) / nextTotal
        }
        val next = AiTelemetryState(
            totalRequests = nextTotal,
            failedRequests = nextFailed,
            lastLatencyMs = latencyMs,
            avgLatencyMs = nextAvg
        )
        _aiTelemetry.value = next
        store.saveAiModelAndTelemetry(_selectedAiModel.value, next)
        val uid = authState.value.uid
        if (uid.isNotBlank()) {
            scope.launch {
                val summary = if (success) "AI reply (${_selectedAiModel.value})" else "AI error: ${errorSummary ?: "unknown"}"
                cloudRepo.appendAuditLog(uid, "ai_request", summary, latencyMs)
            }
        }
    }

    // ---------------- Community Actions ----------------

    fun createCommunityPost(category: CommunityCategory, title: String, body: String, isArabic: Boolean) {
        val auth = authState.value
        if (!auth.isSignedIn || auth.uid.isBlank()) {
            _communityMessage.value = if (isArabic) "يرجى تسجيل الدخول أولاً." else "Please sign in first."
            return
        }
        val cleanTitle = SecurityGuard.sanitizeUserInput(title, 140)
        val cleanBody = SecurityGuard.sanitizeUserInput(body, 1400)
        if (cleanTitle.isRejected || cleanBody.isRejected) {
            _communityMessage.value = if (isArabic) cleanTitle.rejectionReasonAr else cleanTitle.rejectionReasonEn
            return
        }
        scope.launch {
            cloudRepo.createCommunityPost(
                authorId = auth.uid,
                authorName = auth.displayName,
                category = category,
                title = cleanTitle.cleanText,
                body = cleanBody.cleanText
            ).fold(
                onSuccess = {
                    _communityMessage.value = if (isArabic) "تم نشر المشاركة بنجاح." else "Post published successfully."
                },
                onFailure = {
                    _communityMessage.value = if (isArabic) "تعذر نشر المشاركة." else "Failed publishing post."
                }
            )
        }
    }

    fun deleteOwnCommunityPost(postId: String) {
        scope.launch { cloudRepo.deleteCommunityPost(postId) }
    }

    fun toggleLikePost(postId: String) {
        val uid = authState.value.uid
        if (uid.isBlank()) return
        scope.launch {
            cloudRepo.toggleLikeCommunityPost(postId, uid).onSuccess { nowLiked ->
                val cur = _likedPostIds.value.toMutableSet()
                if (nowLiked) cur.add(postId) else cur.remove(postId)
                _likedPostIds.value = cur
            }
        }
    }

    fun loadCommentsForPost(postId: String) {
        scope.launch {
            cloudRepo.fetchPostComments(postId).onSuccess { _activePostComments.value = it }
        }
    }

    fun addCommentToPost(postId: String, body: String, isArabic: Boolean) {
        val auth = authState.value
        if (!auth.isSignedIn || auth.uid.isBlank()) return
        val clean = SecurityGuard.sanitizeUserInput(body, 550)
        if (clean.isRejected) {
            _communityMessage.value = if (isArabic) clean.rejectionReasonAr else clean.rejectionReasonEn
            return
        }
        scope.launch {
            cloudRepo.addPostComment(postId, auth.uid, auth.displayName, clean.cleanText).onSuccess {
                loadCommentsForPost(postId)
            }
        }
    }

    fun reportPost(postId: String, reason: String, isArabic: Boolean) {
        val uid = authState.value.uid
        if (uid.isBlank()) return
        val clean = SecurityGuard.sanitizeUserInput(reason, 360)
        if (clean.isRejected) {
            _communityMessage.value = if (isArabic) clean.rejectionReasonAr else clean.rejectionReasonEn
            return
        }
        scope.launch {
            cloudRepo.submitContentReport(uid, postId, clean.cleanText).fold(
                onSuccess = {
                    cloudRepo.appendAuditLog(uid, "report_submitted", "Reported post $postId")
                    _communityMessage.value = if (isArabic) "تم إرسال البلاغ للمراجعة." else "Report submitted for review."
                },
                onFailure = {
                    _communityMessage.value = if (isArabic) "تعذر إرسال البلاغ." else "Could not submit report."
                }
            )
        }
    }

    fun clearCommunityMessage() {
        _communityMessage.value = null
    }

    private fun refreshLikedFlagsForPosts(posts: List<CommunityPost>, uid: String) {
        scope.launch {
            val liked = mutableSetOf<String>()
            posts.take(25).forEach { post ->
                if (cloudRepo.isPostLikedByUser(post.id, uid)) liked.add(post.id)
            }
            _likedPostIds.value = liked
        }
    }

    // ---------------- Admin Panel V4 ----------------

    fun loadAdminDashboard() {
        if (!_isAdminVerified.value) return
        scope.launch {
            _adminState.value = _adminState.value.copy(isLoading = true, statusMessage = null)
            val users = cloudRepo.adminFetchAllUsers().getOrDefault(emptyList())
            val reports = cloudRepo.adminFetchReports().getOrDefault(emptyList())
            val posts = cloudRepo.adminFetchAllPosts().getOrDefault(emptyList())
            val logs = cloudRepo.adminFetchAuditLogs().getOrDefault(emptyList())
            _adminState.value = AdminDashboardUiState(
                isLoading = false,
                users = users,
                reports = reports,
                allPosts = posts,
                auditLogs = logs
            )
        }
    }

    fun adminToggleUserBan(targetUid: String, currentRole: String, nextBanned: Boolean) {
        if (!_isAdminVerified.value) return
        val adminUid = authState.value.uid
        scope.launch {
            cloudRepo.adminUpdateUserModeration(targetUid, currentRole, nextBanned).onSuccess {
                cloudRepo.appendAuditLog(adminUid, "admin_user_update", "Set $targetUid banned=$nextBanned")
                loadAdminDashboard()
            }
        }
    }

    fun adminSetUserRole(targetUid: String, nextRole: String, banned: Boolean) {
        if (!_isAdminVerified.value) return
        val adminUid = authState.value.uid
        scope.launch {
            cloudRepo.adminUpdateUserModeration(targetUid, nextRole, banned).onSuccess {
                cloudRepo.appendAuditLog(adminUid, "admin_user_update", "Set $targetUid role=$nextRole")
                loadAdminDashboard()
            }
        }
    }

    fun adminSaveAiConfig(config: CloudAiConfig, isArabic: Boolean) {
        if (!_isAdminVerified.value) return
        val adminUid = authState.value.uid
        scope.launch {
            cloudRepo.adminSaveAiConfig(config, adminUid).fold(
                onSuccess = {
                    cloudRepo.appendAuditLog(adminUid, "admin_ai_config", "Updated AI config model=${config.defaultModel}")
                    _adminState.value = _adminState.value.copy(
                        statusMessage = if (isArabic) "تم حفظ إعدادات الذكاء والتشغيل." else "AI & platform config saved."
                    )
                },
                onFailure = {
                    _adminState.value = _adminState.value.copy(
                        statusMessage = if (isArabic) "تعذر حفظ الإعدادات." else "Failed saving config."
                    )
                }
            )
        }
    }

    fun adminPublishRelease(
        versionName: String,
        versionCode: Int,
        titleAr: String,
        titleEn: String,
        notesAr: String,
        notesEn: String,
        downloadUrl: String,
        isMandatory: Boolean,
        isArabic: Boolean
    ) {
        if (!_isAdminVerified.value) return
        val adminUid = authState.value.uid
        scope.launch {
            cloudRepo.adminPublishAppRelease(
                versionName, versionCode, titleAr, titleEn, notesAr, notesEn, downloadUrl, isMandatory, adminUid
            ).fold(
                onSuccess = {
                    cloudRepo.appendAuditLog(adminUid, "admin_release_publish", "Published release v$versionName ($versionCode)")
                    cloudRepo.fetchCloudReleases().onSuccess { _cloudReleases.value = it }
                    _adminState.value = _adminState.value.copy(
                        statusMessage = if (isArabic) "تم نشر الإصدار في قاعدة البيانات." else "Release published to Firestore."
                    )
                },
                onFailure = {
                    _adminState.value = _adminState.value.copy(
                        statusMessage = if (isArabic) "تعذر نشر الإصدار." else "Failed publishing release."
                    )
                }
            )
        }
    }

    fun adminResolveReport(
        reportId: String,
        targetPostId: String,
        hideTargetPost: Boolean,
        dismiss: Boolean
    ) {
        if (!_isAdminVerified.value) return
        val adminUid = authState.value.uid
        scope.launch {
            cloudRepo.adminResolveReport(
                reportId = reportId,
                targetPostId = targetPostId,
                hideTargetPost = hideTargetPost,
                newStatus = if (dismiss) "dismissed" else "resolved",
                resolutionNote = if (hideTargetPost) "Hidden by admin" else "Reviewed"
            ).onSuccess {
                cloudRepo.appendAuditLog(adminUid, "admin_report_resolve", "Resolved report $reportId (hide=$hideTargetPost)")
                loadAdminDashboard()
            }
        }
    }

    fun adminSetPostStatus(postId: String, status: String) {
        if (!_isAdminVerified.value) return
        val adminUid = authState.value.uid
        scope.launch {
            cloudRepo.adminSetPostStatus(postId, status).onSuccess {
                cloudRepo.appendAuditLog(adminUid, "admin_post_moderation", "Post $postId -> $status")
                loadAdminDashboard()
            }
        }
    }

    fun release() {
        cloudRepo.clearAllListeners()
        authController.release()
    }
}
