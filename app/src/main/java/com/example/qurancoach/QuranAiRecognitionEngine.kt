package com.example.qurancoach

import com.example.data.model.SurahDetail
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Core deterministic Arabic Quran text normalization, confidence-aware word alignment,
 * mistake classification (missing/added/replaced/repeated), automatic Surah/Ayah detection,
 * voice Quran search across loaded Surahs, and educational Tajweed cue extraction.
 */
object QuranAiRecognitionEngine {

    private val arabicDiacriticsRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
    private val nonArabicWordCharsRegex = Regex("[^\\p{L}\\p{Nd}\\s]")

    const val DEFAULT_CONFIDENCE_THRESHOLD = 0.62f

    fun normalizeQuranArabic(text: String): String {
        return arabicDiacriticsRegex.replace(text, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ٱ', 'ا')
            .replace('ٲ', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .let { nonArabicWordCharsRegex.replace(it, " ") }
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun tokenizeSurahRange(
        surah: SurahDetail,
        startAyah: Int,
        endAyah: Int
    ): List<QuranWordToken> {
        val boundedStart = startAyah.coerceIn(1, surah.ayahs.size.coerceAtLeast(1))
        val boundedEnd = endAyah.coerceIn(boundedStart, surah.ayahs.size.coerceAtLeast(1))
        val result = mutableListOf<QuranWordToken>()
        var globalIdx = 0
        surah.ayahs
            .filter { it.numberInSurah in boundedStart..boundedEnd }
            .forEach { ayah ->
                var inAyahIdx = 0
                ayah.arabicText.trim().split(Regex("\\s+"))
                    .filter { it.isNotBlank() }
                    .forEach { word ->
                        val norm = normalizeQuranArabic(word)
                        if (norm.isNotEmpty()) {
                            result.add(
                                QuranWordToken(
                                    globalIndex = globalIdx++,
                                    ayahNumber = ayah.numberInSurah,
                                    indexInAyah = inAyahIdx++,
                                    arabicWord = word,
                                    normalizedWord = norm
                                )
                            )
                        }
                    }
            }
        return result
    }

    fun levenshteinSimilarity(a: String, b: String): Float {
        if (a == b) return 1f
        val maxLen = max(a.length, b.length)
        if (maxLen == 0) return 1f
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val temp = dp[j]
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[j] = min(min(dp[j] + 1, dp[j - 1] + 1), prev + cost)
                prev = temp
            }
        }
        return (1f - (dp[b.length].toFloat() / maxLen.toFloat())).coerceIn(0f, 1f)
    }

    fun isWordMatch(expectedNorm: String, spokenNorm: String): Boolean {
        if (expectedNorm.isEmpty() || spokenNorm.isEmpty()) return false
        if (expectedNorm == spokenNorm) return true
        // Handle minor Uthmani spelling differences such as "الرحمن"/"الرحمان" or "مالك"/"ملك"
        if (expectedNorm.length >= 4 && spokenNorm.length >= 4) {
            val sim = levenshteinSimilarity(expectedNorm, spokenNorm)
            if (sim >= 0.78f) return true
        } else if (expectedNorm.length >= 3 && spokenNorm.length >= 3) {
            if (levenshteinSimilarity(expectedNorm, spokenNorm) >= 0.80f) return true
        }
        return false
    }

    /**
     * Confidence-aware sequential word alignment.
     * - Low ASR confidence (< confidenceThreshold) or partial non-final trailing words mark UNCERTAIN (Orange),
     *   never falsely reporting RED errors.
     * - Final/confident mismatches distinguish MISSING (skipped word), REPLACED (wrong word),
     *   ADDED (extra inserted word), and REPEATED (consecutive duplicate of prior word).
     */
    fun alignRecitation(
        tokens: List<QuranWordToken>,
        recognizedTranscript: String,
        wordConfidences: List<Float> = emptyList(),
        overallConfidence: Float = 0.90f,
        isFinalResult: Boolean = true,
        confidenceThreshold: Float = DEFAULT_CONFIDENCE_THRESHOLD
    ): RecitationAlignmentSnapshot {
        if (tokens.isEmpty()) {
            return RecitationAlignmentSnapshot(evaluations = emptyList())
        }

        val rawSpokenWords = recognizedTranscript.trim()
            .split(Regex("\\s+"))
            .filter { normalizeQuranArabic(it).isNotEmpty() }
        val spokenNorms = rawSpokenWords.map { normalizeQuranArabic(it) }

        if (spokenNorms.isEmpty()) {
            val evals = tokens.mapIndexed { idx, token ->
                AlignedWordEvaluation(
                    token = token,
                    state = if (idx == 0) RecitedWordState.ACTIVE_CURRENT else RecitedWordState.PENDING
                )
            }
            return RecitationAlignmentSnapshot(
                evaluations = evals,
                cursorWordIndex = 0,
                confirmedAyahNumber = tokens.first().ayahNumber
            )
        }

        val evaluations = tokens.map {
            AlignedWordEvaluation(token = it, state = RecitedWordState.PENDING)
        }.toMutableList()
        val extraAddedWords = mutableListOf<String>()
        val mistakes = mutableListOf<DetectedMistakeCandidate>()

        var expIdx = 0
        var spkIdx = 0
        var lastMatchedExpectedIdx = -1
        var confirmedAyahNumber = tokens.first().ayahNumber
        var lastMatchedAyahNumber = -1
        var matchedAyahStreak = 0

        fun confidenceForSpoken(index: Int): Float {
            return wordConfidences.getOrNull(index)?.coerceIn(0f, 1f)
                ?: overallConfidence.coerceIn(0f, 1f)
        }

        while (expIdx < tokens.size && spkIdx < spokenNorms.size) {
            val expected = tokens[expIdx]
            val spokenNorm = spokenNorms[spkIdx]
            val rawSpoken = rawSpokenWords[spkIdx]
            val conf = confidenceForSpoken(spkIdx)
            val isTrailingHypothesis = !isFinalResult && spkIdx == spokenNorms.lastIndex

            // 1. Direct match at cursor
            if (isWordMatch(expected.normalizedWord, spokenNorm)) {
                val state = if (conf < confidenceThreshold && isTrailingHypothesis) {
                    RecitedWordState.UNCERTAIN
                } else {
                    RecitedWordState.CORRECT
                }
                evaluations[expIdx] = AlignedWordEvaluation(
                    token = expected,
                    state = state,
                    recognizedWord = rawSpoken,
                    confidenceScore = conf
                )
                lastMatchedExpectedIdx = expIdx
                val matchedAyah = expected.ayahNumber
                if (matchedAyah == lastMatchedAyahNumber) {
                    matchedAyahStreak++
                } else {
                    lastMatchedAyahNumber = matchedAyah
                    matchedAyahStreak = 1
                }
                if (matchedAyah != confirmedAyahNumber && matchedAyahStreak >= 2) {
                    confirmedAyahNumber = matchedAyah
                }
                expIdx++
                spkIdx++
                continue
            }

            // 2. Check REPEATED word (user repeated the previous word)
            if (lastMatchedExpectedIdx >= 0 &&
                isWordMatch(tokens[lastMatchedExpectedIdx].normalizedWord, spokenNorm)
            ) {
                extraAddedWords.add(rawSpoken)
                if (conf >= confidenceThreshold) {
                    mistakes.add(
                        DetectedMistakeCandidate(
                            ayahNumber = tokens[lastMatchedExpectedIdx].ayahNumber,
                            wordIndex = tokens[lastMatchedExpectedIdx].globalIndex,
                            expectedWord = tokens[lastMatchedExpectedIdx].arabicWord,
                            recognizedWord = rawSpoken,
                            mistakeType = MistakeType.REPEATED,
                            confidenceScore = conf
                        )
                    )
                }
                spkIdx++
                continue
            }

            // 3. Lookahead in expected tokens (did the user skip 1..3 expected words? -> MISSING)
            var skippedMatchExpIdx = -1
            val expLookLimit = min(tokens.lastIndex, expIdx + 3)
            val maxLookAyah = tokens[expIdx].ayahNumber + 1
            for (lookExp in (expIdx + 1)..expLookLimit) {
                if (tokens[lookExp].ayahNumber > maxLookAyah) break
                if (isWordMatch(tokens[lookExp].normalizedWord, spokenNorm)) {
                    skippedMatchExpIdx = lookExp
                    break
                }
            }
            if (skippedMatchExpIdx > expIdx) {
                for (missingIdx in expIdx until skippedMatchExpIdx) {
                    val missedToken = tokens[missingIdx]
                    val confirmed = isFinalResult && conf >= confidenceThreshold
                    evaluations[missingIdx] = AlignedWordEvaluation(
                        token = missedToken,
                        state = if (confirmed) RecitedWordState.CONFIRMED_MISTAKE else RecitedWordState.UNCERTAIN,
                        recognizedWord = null,
                        confidenceScore = conf,
                        mistakeType = if (confirmed) MistakeType.MISSING else null
                    )
                    if (confirmed) {
                        mistakes.add(
                            DetectedMistakeCandidate(
                                ayahNumber = missedToken.ayahNumber,
                                wordIndex = missedToken.globalIndex,
                                expectedWord = missedToken.arabicWord,
                                recognizedWord = "",
                                mistakeType = MistakeType.MISSING,
                                confidenceScore = conf
                            )
                        )
                    }
                }
                expIdx = skippedMatchExpIdx
                continue
            }

            // 4. Lookahead in spoken tokens (did the user insert an extra ADDED word before expected?)
            var spokenMatchIdx = -1
            val spkLookLimit = min(spokenNorms.lastIndex, spkIdx + 2)
            for (lookSpk in (spkIdx + 1)..spkLookLimit) {
                if (isWordMatch(expected.normalizedWord, spokenNorms[lookSpk])) {
                    spokenMatchIdx = lookSpk
                    break
                }
            }
            if (spokenMatchIdx > spkIdx) {
                for (extraIdx in spkIdx until spokenMatchIdx) {
                    val extraRaw = rawSpokenWords[extraIdx]
                    val extraConf = confidenceForSpoken(extraIdx)
                    extraAddedWords.add(extraRaw)
                    if (isFinalResult && extraConf >= confidenceThreshold) {
                        mistakes.add(
                            DetectedMistakeCandidate(
                                ayahNumber = expected.ayahNumber,
                                wordIndex = expected.globalIndex,
                                expectedWord = expected.arabicWord,
                                recognizedWord = extraRaw,
                                mistakeType = MistakeType.ADDED,
                                confidenceScore = extraConf
                            )
                        )
                    }
                }
                spkIdx = spokenMatchIdx
                continue
            }

            // 5. Neither matched nearby: REPLACED (if confident & final) or UNCERTAIN (Orange if low confidence/ambiguous)
            val similarity = levenshteinSimilarity(expected.normalizedWord, spokenNorm)
            val isConfidentSubstitution = isFinalResult && conf >= confidenceThreshold && similarity < 0.72f
            if (isConfidentSubstitution) {
                evaluations[expIdx] = AlignedWordEvaluation(
                    token = expected,
                    state = RecitedWordState.CONFIRMED_MISTAKE,
                    recognizedWord = rawSpoken,
                    confidenceScore = conf,
                    mistakeType = MistakeType.REPLACED
                )
                mistakes.add(
                    DetectedMistakeCandidate(
                        ayahNumber = expected.ayahNumber,
                        wordIndex = expected.globalIndex,
                        expectedWord = expected.arabicWord,
                        recognizedWord = rawSpoken,
                        mistakeType = MistakeType.REPLACED,
                        confidenceScore = conf
                    )
                )
            } else {
                evaluations[expIdx] = AlignedWordEvaluation(
                    token = expected,
                    state = RecitedWordState.UNCERTAIN,
                    recognizedWord = rawSpoken,
                    confidenceScore = conf,
                    mistakeType = null
                )
            }
            expIdx++
            spkIdx++
        }

        // Trailing unreached words when final recitation stopped early
        val cursorIdx = expIdx.coerceAtMost(tokens.lastIndex)
        if (isFinalResult && spokenNorms.isNotEmpty() && expIdx < tokens.size && overallConfidence >= confidenceThreshold) {
            // Leave remaining words either MISSING (when in exam/full grading) or PENDING for interactive continuation;
            // we mark MISSING count cleanly without polluting active tracking cursor when not complete.
            if (expIdx in 0 until tokens.size) {
                evaluations[expIdx] = evaluations[expIdx].copy(state = RecitedWordState.ACTIVE_CURRENT)
            }
        } else if (expIdx < tokens.size) {
            evaluations[expIdx] = evaluations[expIdx].copy(state = RecitedWordState.ACTIVE_CURRENT)
        }

        val correctCount = evaluations.count { it.state == RecitedWordState.CORRECT }
        val confirmedMistakeCount = evaluations.count { it.state == RecitedWordState.CONFIRMED_MISTAKE }
        val uncertainCount = evaluations.count { it.state == RecitedWordState.UNCERTAIN }
        val missingCount = if (isFinalResult) {
            (tokens.size - expIdx).coerceAtLeast(0) +
                mistakes.count { it.mistakeType == MistakeType.MISSING }
        } else {
            mistakes.count { it.mistakeType == MistakeType.MISSING }
        }
        val accuracyPct = ((correctCount * 100f) / tokens.size.coerceAtLeast(1)).toInt().coerceIn(0, 100)

        return RecitationAlignmentSnapshot(
            evaluations = evaluations,
            extraAddedWords = extraAddedWords,
            detectedMistakes = mistakes,
            correctCount = correctCount,
            confirmedMistakeCount = confirmedMistakeCount,
            missingCount = missingCount,
            uncertainCount = uncertainCount,
            accuracyPct = accuracyPct,
            cursorWordIndex = cursorIdx,
            confirmedAyahNumber = confirmedAyahNumber
        )
    }

    /**
     * Searches & auto-identifies Surah + Ayah from partial Arabic recitation or voice search transcript.
     * Supports multiple ranked matches across all Surahs in [surahPool].
     */
    fun detectAndSearchSurahAyah(
        spokenOrQueryText: String,
        surahPool: List<SurahDetail>,
        maxResults: Int = 20
    ): List<SurahDetectionMatch> {
        val normQuery = normalizeQuranArabic(spokenOrQueryText)
        if (normQuery.length < 2) return emptyList()
        val queryWords = normQuery.split(" ").filter { it.isNotBlank() }
        if (queryWords.isEmpty()) return emptyList()

        val ranked = mutableListOf<SurahDetectionMatch>()
        for (surah in surahPool) {
            for (ayah in surah.ayahs) {
                val normAyah = normalizeQuranArabic(ayah.arabicText)
                if (normAyah.isBlank()) continue
                val ayahWords = normAyah.split(" ").filter { it.isNotBlank() }

                val exactSubstring = normAyah.contains(normQuery)
                var matchedCount = 0
                if (exactSubstring) {
                    matchedCount = queryWords.size
                } else {
                    for (qw in queryWords) {
                        if (ayahWords.any { aw -> isWordMatch(aw, qw) }) {
                            matchedCount++
                        }
                    }
                }

                if (matchedCount == 0) continue

                val ratioQuery = matchedCount.toFloat() / queryWords.size.toFloat()
                val orderBonus = if (exactSubstring) 0.45f else 0f
                // Prevent generic 1-word matches from flooding when query has multiple words
                val minRequiredRatio = if (queryWords.size >= 3) 0.45f else 0.5f
                if (!exactSubstring && ratioQuery < minRequiredRatio) continue

                val score = (ratioQuery * 0.55f + orderBonus +
                    min(0.15f, matchedCount * 0.03f)).coerceIn(0f, 1f)

                ranked.add(
                    SurahDetectionMatch(
                        surahNumber = surah.summary.number,
                        surahArabicName = surah.summary.arabicName,
                        surahEnglishName = surah.summary.englishName,
                        ayahNumber = ayah.numberInSurah,
                        ayahArabicText = ayah.arabicText,
                        matchedWordCount = matchedCount,
                        confidenceScore = score
                    )
                )
            }
        }

        return ranked
            .sortedWith(
                compareByDescending<SurahDetectionMatch> { it.confidenceScore }
                    .thenByDescending { it.matchedWordCount }
                    .thenBy { it.surahNumber }
                    .thenBy { it.ayahNumber }
            )
            .take(maxResults)
    }

    /**
     * Generates a contextual first-letter Arabic hint for a hidden or missed word.
     */
    fun firstLetterHint(arabicWord: String): String {
        val norm = normalizeQuranArabic(arabicWord)
        val first = arabicWord.firstOrNull { it !in '\u064B'..'\u065F' && it != '\u0670' } ?: norm.firstOrNull()
        return if (first != null) "$first•••" else "•••"
    }

    /**
     * Deterministic rule extraction for educational Tajweed study guidance (not audio Makharij scoring).
     */
    fun extractEducationalTajweedCues(arabicAyahText: String): List<TajweedRuleHint> {
        val hints = mutableListOf<TajweedRuleHint>()
        val words = arabicAyahText.trim().split(Regex("\\s+")).filter { it.isNotBlank() }

        val qalqalahChars = setOf('ق', 'ط', 'ب', 'ج', 'د')
        val qalqalahWords = words.filter { w ->
            val stripped = normalizeQuranArabic(w)
            w.contains('\u0652') && stripped.any { it in qalqalahChars }
        }
        if (qalqalahWords.isNotEmpty() || words.any { normalizeQuranArabic(it).lastOrNull() in qalqalahChars }) {
            hints.add(
                TajweedRuleHint(
                    ruleNameAr = "القلقلة (قطب جد)",
                    ruleNameEn = "Qalqalah (Echoing Stop)",
                    summaryAr = "اهتزاز الصوت عند النطق بحروف (ق ط ب ج د) إذا كانت ساكنة أو عند الوقف عليها.",
                    summaryEn = "Slight echoing bounce on letters ق ط ب ج د when sukooned or stopped upon.",
                    matchedSampleWords = qalqalahWords.ifEmpty {
                        words.filter { normalizeQuranArabic(it).lastOrNull() in qalqalahChars }
                    }.take(3)
                )
            )
        }

        val ghunnahWords = words.filter { w ->
            w.contains("نّ") || w.contains("مّ") ||
                (w.contains('\u0651') && (w.contains('ن') || w.contains('م')))
        }
        if (ghunnahWords.isNotEmpty()) {
            hints.add(
                TajweedRuleHint(
                    ruleNameAr = "غنة النون والميم المشددتين",
                    ruleNameEn = "Ghunnah (Mushaddadah Noon/Meem)",
                    summaryAr = "غنة ظاهرة بمقدار حركتين من الخيشوم عند النون أو الميم المشددة.",
                    summaryEn = "Hold nasal resonance (Ghunnah) for 2 counts on doubled Noon (نّ) or Meem (مّ).",
                    matchedSampleWords = ghunnahWords.take(3)
                )
            )
        }

        val maddWords = words.filter { w ->
            w.contains('\u0653') || w.contains('\u0670') || w.contains("آ")
        }
        if (maddWords.isNotEmpty()) {
            hints.add(
                TajweedRuleHint(
                    ruleNameAr = "المدود وإطالة الصوت",
                    ruleNameEn = "Madd (Elongation)",
                    summaryAr = "إطالة الصوت بحرف المد حسب نوعه (الطبيعي حركتان، المتصل والمنفصل ٤-٥، اللازم ٦ حركات).",
                    summaryEn = "Elongate marked vowels: 2 counts natural, 4–5 connected/separated, or 6 heavy Madd.",
                    matchedSampleWords = maddWords.take(3)
                )
            )
        }

        if (hints.isEmpty() && words.isNotEmpty()) {
            hints.add(
                TajweedRuleHint(
                    ruleNameAr = "المد الطبيعي وإتمام الحركات",
                    ruleNameEn = "Natural Madd & Clear Vowels",
                    summaryAr = "احرص على إتمام الحركات (الفتحة والضمة والكسرة) ومد حروف المد الطبيعي بمقدار حركتين.",
                    summaryEn = "Maintain crisp short vowels and 2-count natural elongation without rushing endings.",
                    matchedSampleWords = words.take(3)
                )
            )
        }
        return hints
    }

    /**
     * Approximate canonical Surah ranges per Juz (1..30) so Juz exams & goals map across all 114 Surahs.
     */
    fun surahsInJuz(juz: Int): IntRange = when (juz.coerceIn(1, 30)) {
        1 -> 1..2
        2 -> 2..2
        3 -> 2..3
        4 -> 3..4
        5 -> 4..4
        6 -> 4..5
        7 -> 5..6
        8 -> 6..7
        9 -> 7..8
        10 -> 8..9
        11 -> 9..11
        12 -> 11..12
        13 -> 12..14
        14 -> 15..16
        15 -> 17..18
        16 -> 18..20
        17 -> 21..22
        18 -> 23..25
        19 -> 25..27
        20 -> 27..29
        21 -> 29..33
        22 -> 33..36
        23 -> 36..39
        24 -> 39..41
        25 -> 41..45
        26 -> 46..51
        27 -> 51..57
        28 -> 58..66
        29 -> 67..77
        else -> 78..114
    }
}
