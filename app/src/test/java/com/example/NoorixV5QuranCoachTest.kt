package com.example

import android.app.Application
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.SurahSummary
import com.example.data.repository.NoorixRepository
import com.example.data.repository.VerifiedQuranBundle
import com.example.qurancoach.LiveSpeechRecognizerController
import com.example.qurancoach.MistakeType
import com.example.qurancoach.QuranAiRecognitionEngine
import com.example.qurancoach.QuranCoachController
import com.example.qurancoach.QuranExamType
import com.example.qurancoach.RecitedWordState
import com.example.qurancoach.SmartHideMode
import com.example.qurancoach.V5PersistedState
import com.example.qurancoach.V5PersistenceStore
import com.example.ui.navigation.NoorixAppShell
import com.example.ui.navigation.NoorixMainTab
import com.example.ui.navigation.NoorixRoutes
import com.example.ui.viewmodel.NoorixViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class NoorixV5QuranCoachTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun arabicNormalizationAndConfidenceAwareWordAlignmentWorkAccurately() {
        assertEquals(
            "بسم الله الرحمن الرحيم",
            QuranAiRecognitionEngine.normalizeQuranArabic("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ")
        )

        val ikhlas = VerifiedQuranBundle.bundledSurahs.first { it.summary.number == 112 }
        val tokens = QuranAiRecognitionEngine.tokenizeSurahRange(ikhlas, 1, 2)

        // Exact spoken recitation with high confidence -> all green CORRECT
        val exactText = ikhlas.ayahs.take(2).joinToString(" ") { it.arabicText }
        val exactSnap = QuranAiRecognitionEngine.alignRecitation(
            tokens = tokens,
            recognizedTranscript = exactText,
            overallConfidence = 0.94f,
            isFinalResult = true
        )
        assertEquals(tokens.size, exactSnap.correctCount)
        assertEquals(0, exactSnap.confirmedMistakeCount)
        assertEquals(100, exactSnap.accuracyPct)

        // Low-confidence hypothesis -> UNCERTAIN (Orange), never false RED
        val lowConfSnap = QuranAiRecognitionEngine.alignRecitation(
            tokens = tokens,
            recognizedTranscript = "قل هذا شيء اخر",
            overallConfidence = 0.41f,
            isFinalResult = false
        )
        assertEquals(0, lowConfSnap.confirmedMistakeCount)
        assertTrue(lowConfSnap.uncertainCount > 0)

        // Confirmed final mistake -> detects REPLACED / MISSING / ADDED
        val replacedSnap = QuranAiRecognitionEngine.alignRecitation(
            tokens = tokens,
            recognizedTranscript = "قل هو النور احد الله الصمد",
            overallConfidence = 0.92f,
            isFinalResult = true
        )
        assertTrue(replacedSnap.confirmedMistakeCount >= 1)
        assertTrue(
            replacedSnap.detectedMistakes.any {
                it.mistakeType == MistakeType.REPLACED || it.mistakeType == MistakeType.MISSING
            }
        )
    }

    @Test
    fun autoDetectAndVoiceQuranSearchFindMultipleMatchingSurahs() {
        val pool = VerifiedQuranBundle.bundledSurahs
        val matches = QuranAiRecognitionEngine.detectAndSearchSurahAyah("قل هو الله احد", pool, maxResults = 10)
        assertTrue(matches.isNotEmpty())
        assertEquals(112, matches.first().surahNumber)
        assertEquals(1, matches.first().ayahNumber)

        val qulMatches = QuranAiRecognitionEngine.detectAndSearchSurahAyah("قل", pool, maxResults = 20)
        assertTrue(qulMatches.map { it.surahNumber }.toSet().size >= 2)
    }

    @Test
    fun smartMemorizationHideRevealHintAndLoopControlsWork() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        V5PersistenceStore(app).clearAllV5Data()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        val repo = NoorixRepository(app)
        val controller = QuranCoachController(app, scope, repo)

        // Select Al-Fatiha (1) range 1..4
        controller.selectCoachSurah(1, startAyah = 1, endAyah = 4, isOnline = false, isArabic = true)
        controller.setHideMode(SmartHideMode.WORD_PERCENTAGE)
        controller.setHidePercentage(0.5f)
        val live = controller.liveUiState.value
        assertTrue(live.smartMemorizationMode)
        assertTrue(live.hiddenTokenIndices.isNotEmpty())

        // First-letter hint + reveal next word + reveal next Ayah
        val firstHidden = live.hiddenTokenIndices.minOrNull()!!
        controller.revealHintForToken(firstHidden)
        assertTrue(firstHidden in controller.liveUiState.value.hintTokenIndices)
        assertTrue(QuranAiRecognitionEngine.firstLetterHint(live.tokens[firstHidden].arabicWord).endsWith("•••"))

        controller.revealNextWord()
        assertTrue(firstHidden in controller.liveUiState.value.revealedTokenIndices)

        controller.revealNextAyah()
        assertTrue(controller.liveUiState.value.revealedTokenIndices.isNotEmpty())

        // Reader overlay inline hide + loop repeat counter
        controller.setReaderInlineHide(enabled = true, fraction = 0.4f)
        controller.toggleRevealReaderWord("1:1:0")
        assertTrue("1:1:0" in controller.readerOverlay.value.revealedReaderWordKeys)

        controller.setReaderLoopRange(enabled = true, fromAyah = 1, toAyah = 3, repeatPerAyah = 3)
        assertTrue(controller.consumeOrResetAyahRepeat())
        assertTrue(controller.consumeOrResetAyahRepeat())
        assertFalse(controller.consumeOrResetAyahRepeat())

        controller.release()
    }

    @Test
    fun allSevenExamModesMistakesGoalsAndV5PersistenceRoundtrip() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val store = V5PersistenceStore(app)
        store.clearAllV5Data()

        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        val controller = QuranCoachController(app, scope, NoorixRepository(app))

        // Privacy defaults MUST be opt-in false
        assertFalse(controller.privacyConsent.value.saveMistakeAudioConsent)
        assertFalse(controller.privacyConsent.value.allowAiCoachContextConsent)

        // Start every exam mode cleanly
        QuranExamType.entries.forEach { examType ->
            controller.startExam(
                type = examType,
                selectedSurahNumber = 112,
                selectedJuzNumber = 30,
                customStartAyah = 1,
                customEndAyah = 4
            )
            val session = controller.activeExam.value
            assertNotNull(session)
            assertEquals(examType, session!!.examType)
        }

        // Submit Custom Range exam with a mistake to test analytics & mistake log
        controller.startExam(QuranExamType.CUSTOM_RANGE, selectedSurahNumber = 112, customStartAyah = 1, customEndAyah = 2)
        val result = controller.submitExamResponse("قل هو النور احد الله الصمد", overallConfidence = 0.91f, isArabic = true)
        assertNotNull(result)
        assertEquals(1, controller.examHistory.value.size)
        assertTrue(controller.mistakeHistory.value.isNotEmpty())
        assertTrue(controller.goals.value.frequentlyForgottenWords.isNotEmpty())

        // Practice & delete mistake + goals plan
        val firstMistakeId = controller.mistakeHistory.value.first().id
        controller.markMistakePracticed(firstMistakeId)
        assertEquals(1, controller.mistakeHistory.value.first().practicedCount)
        controller.deleteMistakeEntry(firstMistakeId)

        controller.updateDailyAndWeeklyTargets(7, 35)
        assertTrue(controller.addCustomMemorizationPlan("خطة سورة الإخلاص", 112, 1, 4, 2))
        controller.toggleAudioConsentSafelyForTest(store)

        val reloaded = store.loadState()
        assertEquals(V5PersistedState.CURRENT_SCHEMA_VERSION, reloaded.schemaVersion)
        assertEquals(7, reloaded.goals.dailyMemorizeAyahsTarget)
        assertEquals(1, reloaded.goals.customPlans.size)
        assertEquals(1, reloaded.examResults.size)

        controller.clearAllV5UserData()
        assertTrue(controller.examHistory.value.isEmpty())
        assertTrue(controller.mistakeHistory.value.isEmpty())
        assertFalse(controller.privacyConsent.value.saveMistakeAudioConsent)

        assertEquals(com.example.qurancoach.LiveSpeechStatus.IDLE, controller.speechState.value.status)
        controller.release()
    }

    private fun QuranCoachController.toggleAudioConsentSafelyForTest(store: V5PersistenceStore) {
        setSaveMistakeAudioConsent(true)
        assertTrue(privacyConsent.value.saveMistakeAudioConsent)
        assertTrue(store.loadState().privacyConsent.saveMistakeAudioConsent)
    }

    @Test
    fun v5RoutesResolveToLearningAndNavigateAcrossAllNewScreens() {
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.QURAN_COACH))
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.QURAN_EXAMS))
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.VOICE_QURAN_SEARCH))
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.QURAN_GOALS_ANALYTICS))
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.MISTAKE_HISTORY))
        assertEquals(NoorixMainTab.LEARNING, NoorixRoutes.resolveActiveTab(NoorixRoutes.TAJWEED_COACH))

        val app = ApplicationProvider.getApplicationContext<Application>()
        V5PersistenceStore(app).clearAllV5Data()
        val fatiha = VerifiedQuranBundle.bundledSurahs.first { it.summary.number == 1 }
        val quranTextDir = java.io.File(app.filesDir, "noorix_offline_v1/quran_text").apply { mkdirs() }
        val fatihaJson = org.json.JSONObject().apply {
            put("number", fatiha.summary.number)
            put("arabicName", fatiha.summary.arabicName)
            put("englishName", fatiha.summary.englishName)
            put("englishTranslation", fatiha.summary.englishTranslation)
            put("revelationType", fatiha.summary.revelationType)
            put("numberOfAyahs", fatiha.ayahs.size)
            put("ayahs", org.json.JSONArray().apply {
                fatiha.ayahs.forEach { a ->
                    put(org.json.JSONObject().apply {
                        put("numberInSurah", a.numberInSurah)
                        put("globalNumber", a.globalNumber)
                        put("arabicText", a.arabicText)
                        put("englishTranslation", a.englishTranslation)
                        put("arabicTafsir", a.arabicTafsir)
                    })
                }
            })
        }
        java.io.File(quranTextDir, "surah_001.json").writeText(fatihaJson.toString())
        val vm = NoorixViewModel(app)
        composeRule.setContent {
            val launcher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) {}
            NoorixAppShell(
                viewModel = vm,
                isLocationGranted = false,
                canScheduleExactAlarms = true,
                onRequestLocation = {},
                onRequestNotificationToggle = {},
                notificationPermissionLauncher = launcher,
                showAnimatedSplash = false
            )
        }
        composeRule.waitForIdle()

        // Navigate Home -> Learning Hub -> V5 AI Quran Coach
        composeRule.onNodeWithTag("nav_tab_learning").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("learning_hub_list").performScrollToIndex(11)
        composeRule.onNodeWithTag("learning_card_quran_coach").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quran_coach_screen").assertIsDisplayed()

        // Navigate Coach -> Exams -> start & submit Custom exam
        composeRule.onNodeWithTag("coach_nav_exams").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quran_exams_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("quran_exams_screen").performScrollToIndex(8)
        composeRule.onNodeWithTag("exam_type_${QuranExamType.CUSTOM_RANGE.name}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quran_exams_screen").performScrollToIndex(9)
        composeRule.onNodeWithTag("active_exam_card").assertIsDisplayed()
        composeRule.onNodeWithTag("exam_response_input").performTextInput("بسم الله الرحمن الرحيم")
        composeRule.onNodeWithTag("exam_submit_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quran_exams_screen").performScrollToIndex(10)
        composeRule.onNodeWithTag("exam_result_card").assertIsDisplayed()
        composeRule.onNodeWithTag("quran_exams_screen").performScrollToIndex(0)
        composeRule.onNodeWithTag("exam_back_button").performClick()
        composeRule.waitForIdle()

        // Navigate Coach -> Voice Search -> execute text search
        composeRule.onNodeWithTag("coach_nav_voice_search").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("voice_quran_search_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("voice_search_input").performTextInput("قل هو الله أحد")
        composeRule.onNodeWithTag("voice_search_submit_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("voice_search_back_button").performClick()
        composeRule.waitForIdle()

        // Navigate Coach -> Goals & Analytics
        composeRule.onNodeWithTag("coach_nav_goals").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quran_goals_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("goals_back_button").performClick()
        composeRule.waitForIdle()

        // Navigate Coach -> Mistake History & Tajweed Coach
        composeRule.onNodeWithTag("quran_coach_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("coach_back_button").performClick()
        composeRule.waitForIdle()

        // Verify Learning Hub V5 cards 12..16 + Quran Reader inline Hifz panel
        composeRule.onNodeWithTag("learning_hub_list").performScrollToIndex(15)
        composeRule.onNodeWithTag("learning_card_mistake_history").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mistake_history_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("mistakes_back_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("learning_hub_list").performScrollToIndex(16)
        composeRule.onNodeWithTag("learning_card_tajweed_coach").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tajweed_coach_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("tajweed_back_button").performClick()
        composeRule.waitForIdle()

        // Open Quran Reader via Worship Hub -> verify Voice Search button -> open Surah 1 -> toggle Hifz / Loop panel
        composeRule.onNodeWithTag("nav_tab_worship").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("worship_hub_list").performScrollToIndex(2)
        composeRule.onNodeWithTag("worship_card_quran").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quran_voice_search_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("continue_quran_button").performClick()
        composeRule.waitUntil(timeoutMillis = 8_000) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            try { Thread.sleep(20) } catch (_: Exception) {}
            vm.surahDetailState.value is com.example.ui.viewmodel.SurahDetailUiState.Success
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quran_reader_hifz_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quran_reader_hifz_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("quran_reader_inline_hide_switch").performClick()
        composeRule.waitForIdle()
        assertTrue(vm.quranCoach.readerOverlay.value.inlineHideEnabled)
    }
}
