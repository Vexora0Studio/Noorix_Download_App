package com.example.qurancoach

/**
 * Word highlighting states in the V5.0 AI Quran Coach (inspired by Tarteel):
 * - CORRECT (Green): Confident normalized Arabic match.
 * - ACTIVE_CURRENT (Blue): Current expected word cursor waiting for/receiving recitation.
 * - CONFIRMED_MISTAKE (Red): High-confidence mismatch (missing, added, replaced, repeated).
 * - UNCERTAIN (Orange): Low-confidence or partial ASR hypothesis; never falsely flagged red.
 * - PENDING (Neutral): Upcoming unrecited word.
 */
enum class RecitedWordState {
    CORRECT,
    ACTIVE_CURRENT,
    CONFIRMED_MISTAKE,
    UNCERTAIN,
    PENDING
}

enum class MistakeType(val titleAr: String, val titleEn: String) {
    MISSING("كلمة ناقصة", "Missing Word"),
    ADDED("كلمة زائدة", "Extra Word"),
    REPLACED("كلمة مستبدلة", "Replaced Word"),
    REPEATED("تكرار كلمة", "Repeated Word")
}

enum class SmartHideMode(val titleAr: String, val titleEn: String) {
    WORD_PERCENTAGE("إخفاء نسبة من الكلمات", "Hide Words %"),
    COMPLETE_AYAHS("إخفاء الآيات كاملة", "Hide Complete Ayahs"),
    TAP_TO_HIDE("تحديد الكلمات يدوياً", "Tap Words to Hide")
}

enum class CoachHidePreset(val fraction: Float, val titleAr: String, val titleEn: String) {
    EASY(0.25f, "سهل (٢٥٪)", "Easy (25%)"),
    MEDIUM(0.50f, "متوسط (٥٠٪)", "Medium (50%)"),
    HARD(0.75f, "صعب (٧٥٪)", "Hard (75%)"),
    FULL(1.00f, "كامل (١٠٠٪)", "Full (100%)")
}

data class QuranWordToken(
    val globalIndex: Int,
    val ayahNumber: Int,
    val indexInAyah: Int,
    val arabicWord: String,
    val normalizedWord: String
)

data class AlignedWordEvaluation(
    val token: QuranWordToken,
    val state: RecitedWordState,
    val recognizedWord: String? = null,
    val confidenceScore: Float = 1f,
    val mistakeType: MistakeType? = null
)

data class DetectedMistakeCandidate(
    val ayahNumber: Int,
    val wordIndex: Int,
    val expectedWord: String,
    val recognizedWord: String,
    val mistakeType: MistakeType,
    val confidenceScore: Float
)

data class RecitationAlignmentSnapshot(
    val evaluations: List<AlignedWordEvaluation>,
    val extraAddedWords: List<String> = emptyList(),
    val detectedMistakes: List<DetectedMistakeCandidate> = emptyList(),
    val correctCount: Int = 0,
    val confirmedMistakeCount: Int = 0,
    val missingCount: Int = 0,
    val uncertainCount: Int = 0,
    val accuracyPct: Int = 0,
    val cursorWordIndex: Int = 0,
    val confirmedAyahNumber: Int = 0
)

data class SurahDetectionMatch(
    val surahNumber: Int,
    val surahArabicName: String,
    val surahEnglishName: String,
    val ayahNumber: Int,
    val ayahArabicText: String,
    val matchedWordCount: Int,
    val confidenceScore: Float
)

enum class QuranExamType(
    val titleAr: String,
    val titleEn: String,
    val descriptionAr: String,
    val descriptionEn: String
) {
    RANDOM_AYAH(
        "اختبار آية عشوائية",
        "Random Ayah Test",
        "اختيار آية عشوائية من المصحف المتاح لإكمالها أو تسميعها.",
        "Recite a randomly selected Ayah from memory."
    ),
    SURAH_TEST(
        "اختبار سورة كاملة",
        "Full Surah Exam",
        "تسميع سورة مختارة كاملة وتقييم دقة كل كلمة.",
        "Recite a chosen Surah end-to-end with word accuracy scoring."
    ),
    JUZ_TEST(
        "اختبار جزء قرآني",
        "Juz Exam",
        "مجموعة آيات مختارة من الجزء المحدد لقياس الإتقان.",
        "Recite representative verses from a selected Juz (1–30)."
    ),
    DAILY_REVISION(
        "اختبار المراجعة اليومية",
        "Daily Revision Test",
        "اختبار يركّز على ما تحفظه حالياً والآيات التي فيها أخطاء متكررة.",
        "Targets your recently memorized Surahs and recent mistakes."
    ),
    PREVIOUS_MEMORIZATION(
        "اختبار المحفوظ السابق",
        "Previous Memorization Test",
        "مراجعة الآيات المحفوظة سابقاً للتثبيت ومنع النسيان.",
        "Tests previously memorized Ayahs to reinforce retention."
    ),
    RANDOM_CONTINUATION(
        "اختبار إكمال الآيات (أكمل من هنا)",
        "Random Continuation",
        "تُعرض لك آية البداية وتُسمّع ما يليها من حفظك.",
        "Shows a starting Ayah prompt; recite the following Ayahs."
    ),
    CUSTOM_RANGE(
        "اختبار مخصص (سورة ونطاق آيات)",
        "Custom Range Exam",
        "حدد السورة ونطاق الآيات الدقيق لبدء الاختبار.",
        "Pick an exact Surah and Ayah range to examine."
    )
}

data class QuranExamSession(
    val id: String,
    val examType: QuranExamType,
    val surahNumber: Int,
    val surahArabicName: String,
    val surahEnglishName: String,
    val juzNumber: Int,
    val startAyah: Int,
    val endAyah: Int,
    val promptAyahNumber: Int? = null,
    val promptAyahText: String = "",
    val expectedArabicTextsByAyah: List<Pair<Int, String>>,
    val expectedTokens: List<QuranWordToken>,
    val startedAtMillis: Long
)

data class QuranExamResult(
    val id: String,
    val examType: QuranExamType,
    val surahNumber: Int,
    val surahArabicName: String,
    val surahEnglishName: String,
    val startAyah: Int,
    val endAyah: Int,
    val totalExpectedWords: Int,
    val correctWords: Int,
    val incorrectWords: Int,
    val missingWords: Int,
    val uncertainWords: Int,
    val accuracyPct: Int,
    val durationSeconds: Int,
    val recommendedRevisionAr: String,
    val recommendedRevisionEn: String,
    val timestampMillis: Long
)

data class MistakeHistoryEntry(
    val id: String,
    val surahNumber: Int,
    val surahArabicName: String,
    val surahEnglishName: String,
    val ayahNumber: Int,
    val expectedWord: String,
    val recognizedWord: String,
    val mistakeType: MistakeType,
    val confidenceScore: Float,
    val timestampMillis: Long,
    val localRecordingPath: String? = null,
    val practicedCount: Int = 0,
    val resolved: Boolean = false
)

data class QuranCustomPlan(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val surahNumber: Int,
    val startAyah: Int,
    val endAyah: Int,
    val dailyTargetAyahs: Int,
    val completedAyahs: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class QuranLearningGoals(
    val dailyMemorizeAyahsTarget: Int = 5,
    val weeklyRevisionAyahsTarget: Int = 25,
    val targetSurahNumbers: Set<Int> = setOf(1, 112, 113, 114),
    val targetJuzNumbers: Set<Int> = setOf(30),
    val customPlans: List<QuranCustomPlan> = emptyList(),
    val memorizedAyahKeys: Set<String> = emptySet(),
    val completedSurahNumbers: Set<Int> = emptySet(),
    val completedJuzNumbers: Set<Int> = emptySet(),
    val activeStreakDays: Int = 0,
    val lastActivityDateKey: String = "",
    val todayActivityDateKey: String = "",
    val todayMemorizedAyahs: Int = 0,
    val weeklyRevisedAyahs: Int = 0,
    val totalRecitationSessions: Int = 0,
    val totalRecitationSeconds: Long = 0L,
    val totalEvaluatedWords: Int = 0,
    val totalCorrectWords: Int = 0,
    val frequentlyForgottenWords: Map<String, Int> = emptyMap()
) {
    val averageMemorizationAccuracyPct: Int
        get() = if (totalEvaluatedWords <= 0) 0 else ((totalCorrectWords * 100f) / totalEvaluatedWords).toInt().coerceIn(0, 100)
}

data class QuranPrivacyConsentState(
    val saveMistakeAudioConsent: Boolean = false,
    val allowAiCoachContextConsent: Boolean = false
)

data class TajweedRuleHint(
    val ruleNameAr: String,
    val ruleNameEn: String,
    val summaryAr: String,
    val summaryEn: String,
    val matchedSampleWords: List<String>
)
