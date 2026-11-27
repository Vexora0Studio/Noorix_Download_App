package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.audio.RecitationRecorderAndMatcher
import com.example.audio.WordMatchStatus
import com.example.data.repository.AiChatMessage
import com.example.data.repository.AiRole
import com.example.data.repository.DailyTaskCategory
import com.example.data.repository.DailyTaskItem
import com.example.data.repository.DailyTasksSnapshot
import com.example.data.repository.V2PersistenceStore
import com.example.data.repository.VerifiedQuranBundle
import com.example.data.repository.formatDateKey
import com.example.security.SecurityGuard
import com.example.security.SlidingWindowRateLimiter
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
    fun versionMetadataMatchesNoorixV2() {
        assertEquals("2.0", BuildConfig.VERSION_NAME)
        assertEquals(2, BuildConfig.VERSION_CODE)
        assertEquals("com.aistudio.noorix.vxmzpk", BuildConfig.APPLICATION_ID)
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
}
