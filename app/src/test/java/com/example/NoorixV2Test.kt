package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.audio.RecitationRecorderAndMatcher
import com.example.audio.WordMatchStatus
import com.example.data.repository.AiChatMessage
import com.example.data.repository.AiChatSession
import com.example.data.repository.AiResponseMode
import com.example.data.repository.AiRole
import com.example.data.repository.DailyTaskCategory
import com.example.data.repository.DailyTaskItem
import com.example.data.repository.DailyTasksSnapshot
import com.example.data.repository.InAppNotificationItem
import com.example.data.repository.InAppNotificationType
import com.example.data.repository.NoorixAchievementsCalculator
import com.example.data.repository.QuranReadingTrackerState
import com.example.data.repository.SecurityAlertEntry
import com.example.data.repository.SecurityAlertSeverity
import com.example.data.repository.V2PersistenceStore
import com.example.data.repository.V3PersistenceStore
import com.example.data.repository.VerifiedQuranBundle
import com.example.data.repository.formatDateKey
import com.example.security.SecurityGuard
import com.example.security.SlidingWindowRateLimiter
import com.example.ui.viewmodel.NoorixViewModel
import com.example.ui.viewmodel.QuranGameType
import com.example.updater.AppVersionRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
class NoorixV2Test {

    @Test
    fun versionMetadataMatchesNoorixV31() {
        assertEquals("3.1", BuildConfig.VERSION_NAME)
        assertEquals(4, BuildConfig.VERSION_CODE)
        assertEquals("com.aistudio.noorix.vxmzpk", BuildConfig.APPLICATION_ID)
        assertEquals("3.1", AppVersionRegistry.releases.first().versionName)
        assertEquals(4, AppVersionRegistry.releases.first().versionCode)
        assertTrue(AppVersionRegistry.releases.size >= 3)
    }

    @Test
    fun securityGuardBlocksXssSqlAndPathTraversal() {
        val xss = SecurityGuard.sanitizeUserInput("<script>alert(1)</script>")
        assertTrue(xss.isRejected)

        val sql = SecurityGuard.sanitizeUserInput("test'; DROP TABLE users;--")
        assertTrue(sql.isRejected)

        val tagsOnly = SecurityGuard.sanitizeUserInput("<b>   </b>")
        assertTrue(tagsOnly.isRejected)

        val valid = SecurityGuard.sanitizeUserInput("ما معنى سورة الفاتحة؟")
        assertFalse(valid.isRejected)
        assertEquals("ما معنى سورة الفاتحة؟", valid.cleanText)

        assertEquals("vexora0studio/Noorix_Download_App", SecurityGuard.sanitizeRepoSlug("https://github.com/vexora0studio/Noorix_Download_App/"))
        assertNull(SecurityGuard.sanitizeRepoSlug("invalid slug!"))

        assertTrue(SecurityGuard.isSafeExternalHttpsUrl("https://github.com/vexora0studio/Noorix_Download_App/releases"))
        assertFalse(SecurityGuard.isSafeExternalHttpsUrl("http://github.com/evil.apk"))
        assertFalse(SecurityGuard.isSafeExternalHttpsUrl("javascript:alert(1)"))

        val app = ApplicationProvider.getApplicationContext<Application>()
        val safeFile = SecurityGuard.resolvePrivateRecordingFile(app, "rec_123.m4a")
        assertTrue(safeFile.path.contains(SecurityGuard.PRIVATE_RECORDINGS_DIR))

        var traversalRejected = false
        try {
            SecurityGuard.resolvePrivateRecordingFile(app, "../secret.m4a")
        } catch (_: IllegalArgumentException) {
            traversalRejected = true
        }
        assertTrue(traversalRejected)
    }

    @Test
    fun rateLimiterEnforcesSlidingWindow() {
        val limiter = SlidingWindowRateLimiter(maxRequests = 3, windowMillis = 60_000L)
        assertTrue(limiter.tryAcquire(1_000L).allowed)
        assertTrue(limiter.tryAcquire(2_000L).allowed)
        assertTrue(limiter.tryAcquire(3_000L).allowed)
        val blocked = limiter.tryAcquire(4_000L)
        assertFalse(blocked.allowed)
        assertTrue(blocked.retryAfterSeconds > 0)
        // After window expires
        assertTrue(limiter.tryAcquire(62_000L).allowed)
    }

    @Test
    fun dailyTasksWeeklyMonthlyAndStreakWorkOffline() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val store = V2PersistenceStore(app)
        val todayCal = Calendar.getInstance()
        val yesterdayCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        val twoDaysAgoCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -2) }

        val custom = DailyTaskItem(
            id = "custom_1",
            titleAr = "قراءة سورة الملك",
            titleEn = "Read Surah Al-Mulk",
            subtitleAr = "قبل النوم",
            subtitleEn = "Before sleep",
            category = DailyTaskCategory.CUSTOM,
            isCustom = true
        )
        val snapshot = DailyTasksSnapshot(
            tasks = com.example.data.repository.defaultIslamicDailyTasks() + custom,
            completionsByDate = mapOf(
                formatDateKey(todayCal) to setOf("five_prayers", "morning_adhkar", "custom_1"),
                formatDateKey(yesterdayCal) to setOf("five_prayers", "read_quran"),
                formatDateKey(twoDaysAgoCal) to setOf("five_prayers")
            ),
            dailyGoalCount = 2
        )
        store.saveDailyTasks(snapshot)
        val reloaded = store.loadDailyTasks()

        assertEquals(10, reloaded.tasks.size)
        assertEquals(3, reloaded.currentStreakDays(todayCal))
        assertTrue(reloaded.todayGoalMet(todayCal))
        assertEquals(7, reloaded.weeklyStats(todayCal).size)
        assertEquals(3, reloaded.monthlySummary(todayCal).activeDaysIn30)
        assertTrue(reloaded.earnedMilestones(todayCal).first { it.id == "consistent_3" }.unlocked)
    }

    @Test
    fun aiChatHistoryPersistsAndClearsCleanly() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val store = V2PersistenceStore(app)
        store.clearAiChatHistory()
        assertTrue(store.loadAiChatHistory().isEmpty())

        val msgs = listOf(
            AiChatMessage("1", AiRole.USER, "اشرح أركان الوضوء", 100L),
            AiChatMessage("2", AiRole.ASSISTANT, "أركان الوضوء غسل الوجه واليدين...", 200L, true)
        )
        store.saveAiChatHistory(msgs)
        assertEquals(2, store.loadAiChatHistory().size)
        store.clearAiChatHistory()
        assertTrue(store.loadAiChatHistory().isEmpty())
    }

    @Test
    fun verifiedQuranAndRecitationWordMatchingWorkAccurately() {
        val ikhlas = VerifiedQuranBundle.getBundledSurah(112)
        assertNotNull(ikhlas)
        assertEquals(4, ikhlas!!.ayahs.size)

        val expectedWords = ikhlas.ayahs.first().arabicText.split(Regex("\\s+")).filter { it.isNotBlank() }
        // Spoken text without tashkeel should still match canonical Uthmani text
        val resultAllMatch = RecitationRecorderAndMatcher.compareRecitationWords(
            expectedArabicWords = expectedWords,
            recognizedTranscript = "قل هو الله أحد"
        )
        assertEquals(4, resultAllMatch.matchedWordsCount)
        assertEquals(100, resultAllMatch.matchPercentage)

        val resultPartial = RecitationRecorderAndMatcher.compareRecitationWords(
            expectedArabicWords = expectedWords,
            recognizedTranscript = "قل الله أحد"
        )
        assertEquals(3, resultPartial.matchedWordsCount)
        assertEquals(WordMatchStatus.MISSING, resultPartial.wordDiffs[1].status)
    }

    @Test
    fun v3PersistenceStorePersistsSessionsKhatmahNotificationsAndSecurityAlerts() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val v3 = V3PersistenceStore(app)

        // Response Mode & Multi-Session AI Chat
        v3.saveAiResponseMode(AiResponseMode.DETAILED)
        assertEquals(AiResponseMode.DETAILED, v3.loadAiResponseMode())

        val sessions = listOf(
            AiChatSession(
                id = "sess_1",
                title = "تفسير سورة العصر",
                messages = listOf(
                    AiChatMessage("m1", AiRole.USER, "فسر سورة العصر", 10L),
                    AiChatMessage("m2", AiRole.ASSISTANT, "أقسم الله بالعصر...", 20L, hasVerifiedSourceNote = true)
                ),
                updatedAtMillis = 20L
            )
        )
        v3.saveAiSessions(sessions)
        val reloadedSessions = v3.loadAiSessions()
        assertEquals(1, reloadedSessions.size)
        assertEquals("sess_1", reloadedSessions.first().id)

        // Khatmah Reading Tracker
        val ayahCounts = mapOf(1 to 7, 112 to 4, 114 to 6, 2 to 286)
        val tracker = QuranReadingTrackerState(
            readSurahNumbers = setOf(1, 112),
            khatmahCount = 1,
            dailyPagesTarget = 5,
            pagesReadToday = 3,
            readingStreakDays = 4
        )
        v3.saveQuranTracker(tracker)
        val reloadedTracker = v3.loadQuranTracker()
        assertEquals(setOf(1, 112), reloadedTracker.readSurahNumbers)
        assertEquals(1, reloadedTracker.khatmahCount)
        assertTrue(reloadedTracker.completionPercent(ayahCounts) > 0)

        // Notifications & Security Alerts
        v3.saveNotifications(
            listOf(
                InAppNotificationItem(
                    id = "n1",
                    type = InAppNotificationType.CHALLENGE,
                    titleAr = "تحدي",
                    titleEn = "Challenge",
                    bodyAr = "تفاصيل",
                    bodyEn = "Details",
                    timestampMillis = 100L,
                    isRead = false
                )
            )
        )
        assertEquals(1, v3.loadNotifications().size)

        v3.clearSecurityAlerts()
        v3.appendSecurityAlert(
            SecurityAlertEntry(
                id = "s1",
                category = "XSS_SCRIPT_INJECTION",
                summaryAr = "تم حظر وسم برمجي",
                summaryEn = "Blocked script injection",
                timestampMillis = 200L,
                severity = SecurityAlertSeverity.HIGH
            )
        )
        assertEquals(1, v3.loadSecurityAlerts().size)
        assertNotNull(SecurityGuard.classifySuspiciousInputReason("<script>alert(1)</script>"))
        assertEquals(5, NoorixAchievementsCalculator.computeXpLevel(1200))
    }

    @Test
    fun fiveLevelGamesAutoSaveImmediatelyAndLogSecurityAlerts() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        V2PersistenceStore(app).saveGamesProgress(com.example.data.repository.QuranGamesProgressState())
        V3PersistenceStore(app).clearSecurityAlerts()

        val vm = NoorixViewModel(app)
        // Start Islamic Challenge at difficulty level 5
        vm.v2.startGame(QuranGameType.ISLAMIC_CHALLENGE, difficulty = 5, isDailyChallenge = true)
        val round = vm.v2.activeGameRound.value
        assertNotNull(round)
        assertEquals(5, round!!.difficulty)
        assertEquals(QuranGameType.ISLAMIC_CHALLENGE, round.gameType)

        // Answering a single question must auto-save immediately without finishing the round
        vm.v2.answerOptionInGame(round.correctOptionIndex)
        val savedAfterOneQuestion = V2PersistenceStore(app).loadGamesProgress()
        assertEquals(50, savedAfterOneQuestion.totalPoints)
        assertEquals(50, savedAfterOneQuestion.bestScoresByGame[QuranGameType.ISLAMIC_CHALLENGE.id])

        // Sending suspicious XSS input into AI must record a persistent SecurityAlertEntry
        vm.v2.sendAiMessage("<script>alert('xss')</script>", isOnline = false, isArabic = true)
        assertTrue(vm.v2.securityAlerts.value.isNotEmpty())
        assertTrue(vm.v2.notifications.value.any { it.type == InAppNotificationType.SECURITY })
    }
}
