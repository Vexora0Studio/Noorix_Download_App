package com.example.qurancoach

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class V5PersistedState(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val goals: QuranLearningGoals = QuranLearningGoals(),
    val mistakeHistory: List<MistakeHistoryEntry> = emptyList(),
    val examResults: List<QuranExamResult> = emptyList(),
    val privacyConsent: QuranPrivacyConsentState = QuranPrivacyConsentState()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

/**
 * Versioned atomic JSON persistence store for NOORIX V5.0 AI Quran Coach data.
 * Non-destructive: stored in its own directory alongside existing V2/V3/V4 stores,
 * preserves older app data, and safely migrates future schema versions.
 */
class V5PersistenceStore(private val context: Context) {

    private val storeDir = File(context.filesDir, "noorix_v5_store").apply { mkdirs() }
    private val stateFile = File(storeDir, "v5_quran_coach_state.json")

    @Synchronized
    fun loadState(): V5PersistedState {
        return try {
            if (!stateFile.exists()) return V5PersistedState()
            val raw = stateFile.readText()
            if (raw.isBlank()) return V5PersistedState()
            val root = JSONObject(raw)
            val version = root.optInt("schemaVersion", 0)
            val migrated = migrateIfNeeded(root, version)
            parseState(migrated)
        } catch (_: Exception) {
            V5PersistedState()
        }
    }

    @Synchronized
    fun saveState(state: V5PersistedState) {
        try {
            val root = JSONObject().apply {
                put("schemaVersion", V5PersistedState.CURRENT_SCHEMA_VERSION)
                put("goals", serializeGoals(state.goals))
                put("mistakeHistory", serializeMistakes(state.mistakeHistory.take(300)))
                put("examResults", serializeExams(state.examResults.take(100)))
                put("privacyConsent", JSONObject().apply {
                    put("saveMistakeAudioConsent", state.privacyConsent.saveMistakeAudioConsent)
                    put("allowAiCoachContextConsent", state.privacyConsent.allowAiCoachContextConsent)
                })
            }
            val temp = File(storeDir, "${stateFile.name}.tmp")
            temp.writeText(root.toString())
            if (!temp.renameTo(stateFile)) {
                temp.copyTo(stateFile, overwrite = true)
                temp.delete()
            }
        } catch (_: Exception) {
        }
    }

    @Synchronized
    fun clearAllV5Data() {
        try {
            if (stateFile.exists()) stateFile.delete()
        } catch (_: Exception) {
        }
    }

    private fun migrateIfNeeded(root: JSONObject, foundVersion: Int): JSONObject {
        if (foundVersion <= 0) {
            root.put("schemaVersion", V5PersistedState.CURRENT_SCHEMA_VERSION)
        }
        return root
    }

    private fun parseState(root: JSONObject): V5PersistedState {
        val goals = parseGoals(root.optJSONObject("goals"))
        val mistakes = parseMistakes(root.optJSONArray("mistakeHistory"))
        val exams = parseExams(root.optJSONArray("examResults"))
        val consentObj = root.optJSONObject("privacyConsent")
        val consent = QuranPrivacyConsentState(
            saveMistakeAudioConsent = consentObj?.optBoolean("saveMistakeAudioConsent", false) ?: false,
            allowAiCoachContextConsent = consentObj?.optBoolean("allowAiCoachContextConsent", false) ?: false
        )
        return V5PersistedState(
            schemaVersion = V5PersistedState.CURRENT_SCHEMA_VERSION,
            goals = goals,
            mistakeHistory = mistakes,
            examResults = exams,
            privacyConsent = consent
        )
    }

    private fun parseGoals(obj: JSONObject?): QuranLearningGoals {
        if (obj == null) return QuranLearningGoals()
        val plansArr = obj.optJSONArray("customPlans") ?: JSONArray()
        val plans = (0 until plansArr.length()).mapNotNull { i ->
            val p = plansArr.optJSONObject(i) ?: return@mapNotNull null
            QuranCustomPlan(
                id = p.optString("id"),
                titleAr = p.optString("titleAr"),
                titleEn = p.optString("titleEn"),
                surahNumber = p.optInt("surahNumber", 1),
                startAyah = p.optInt("startAyah", 1),
                endAyah = p.optInt("endAyah", 7),
                dailyTargetAyahs = p.optInt("dailyTargetAyahs", 3),
                completedAyahs = p.optInt("completedAyahs", 0),
                createdAtMillis = p.optLong("createdAtMillis", 0L)
            )
        }
        val forgottenObj = obj.optJSONObject("frequentlyForgottenWords") ?: JSONObject()
        val forgottenMap = mutableMapOf<String, Int>()
        forgottenObj.keys().forEach { k ->
            val count = forgottenObj.optInt(k, 0)
            if (k.isNotBlank() && count > 0) forgottenMap[k] = count
        }

        return QuranLearningGoals(
            dailyMemorizeAyahsTarget = obj.optInt("dailyMemorizeAyahsTarget", 5).coerceIn(1, 50),
            weeklyRevisionAyahsTarget = obj.optInt("weeklyRevisionAyahsTarget", 25).coerceIn(1, 300),
            targetSurahNumbers = parseIntSet(obj.optJSONArray("targetSurahNumbers"), setOf(1, 112, 113, 114)),
            targetJuzNumbers = parseIntSet(obj.optJSONArray("targetJuzNumbers"), setOf(30)),
            customPlans = plans,
            memorizedAyahKeys = parseStringSet(obj.optJSONArray("memorizedAyahKeys")),
            completedSurahNumbers = parseIntSet(obj.optJSONArray("completedSurahNumbers"), emptySet()),
            completedJuzNumbers = parseIntSet(obj.optJSONArray("completedJuzNumbers"), emptySet()),
            activeStreakDays = obj.optInt("activeStreakDays", 0),
            lastActivityDateKey = obj.optString("lastActivityDateKey", ""),
            todayActivityDateKey = obj.optString("todayActivityDateKey", ""),
            todayMemorizedAyahs = obj.optInt("todayMemorizedAyahs", 0),
            weeklyRevisedAyahs = obj.optInt("weeklyRevisedAyahs", 0),
            totalRecitationSessions = obj.optInt("totalRecitationSessions", 0),
            totalRecitationSeconds = obj.optLong("totalRecitationSeconds", 0L),
            totalEvaluatedWords = obj.optInt("totalEvaluatedWords", 0),
            totalCorrectWords = obj.optInt("totalCorrectWords", 0),
            frequentlyForgottenWords = forgottenMap
        )
    }

    private fun serializeGoals(goals: QuranLearningGoals): JSONObject {
        val plansArr = JSONArray().apply {
            goals.customPlans.forEach { p ->
                put(JSONObject().apply {
                    put("id", p.id)
                    put("titleAr", p.titleAr)
                    put("titleEn", p.titleEn)
                    put("surahNumber", p.surahNumber)
                    put("startAyah", p.startAyah)
                    put("endAyah", p.endAyah)
                    put("dailyTargetAyahs", p.dailyTargetAyahs)
                    put("completedAyahs", p.completedAyahs)
                    put("createdAtMillis", p.createdAtMillis)
                })
            }
        }
        val forgottenObj = JSONObject().apply {
            goals.frequentlyForgottenWords.entries
                .sortedByDescending { it.value }
                .take(40)
                .forEach { (word, count) -> put(word, count) }
        }
        return JSONObject().apply {
            put("dailyMemorizeAyahsTarget", goals.dailyMemorizeAyahsTarget)
            put("weeklyRevisionAyahsTarget", goals.weeklyRevisionAyahsTarget)
            put("targetSurahNumbers", JSONArray().apply { goals.targetSurahNumbers.forEach { put(it) } })
            put("targetJuzNumbers", JSONArray().apply { goals.targetJuzNumbers.forEach { put(it) } })
            put("customPlans", plansArr)
            put("memorizedAyahKeys", JSONArray().apply { goals.memorizedAyahKeys.forEach { put(it) } })
            put("completedSurahNumbers", JSONArray().apply { goals.completedSurahNumbers.forEach { put(it) } })
            put("completedJuzNumbers", JSONArray().apply { goals.completedJuzNumbers.forEach { put(it) } })
            put("activeStreakDays", goals.activeStreakDays)
            put("lastActivityDateKey", goals.lastActivityDateKey)
            put("todayActivityDateKey", goals.todayActivityDateKey)
            put("todayMemorizedAyahs", goals.todayMemorizedAyahs)
            put("weeklyRevisedAyahs", goals.weeklyRevisedAyahs)
            put("totalRecitationSessions", goals.totalRecitationSessions)
            put("totalRecitationSeconds", goals.totalRecitationSeconds)
            put("totalEvaluatedWords", goals.totalEvaluatedWords)
            put("totalCorrectWords", goals.totalCorrectWords)
            put("frequentlyForgottenWords", forgottenObj)
        }
    }

    private fun parseMistakes(arr: JSONArray?): List<MistakeHistoryEntry> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { idx ->
            val o = arr.optJSONObject(idx) ?: return@mapNotNull null
            val typeStr = o.optString("mistakeType", MistakeType.MISSING.name)
            val mType = MistakeType.entries.firstOrNull { it.name == typeStr } ?: MistakeType.MISSING
            MistakeHistoryEntry(
                id = o.optString("id", "m_$idx"),
                surahNumber = o.optInt("surahNumber", 1),
                surahArabicName = o.optString("surahArabicName"),
                surahEnglishName = o.optString("surahEnglishName"),
                ayahNumber = o.optInt("ayahNumber", 1),
                expectedWord = o.optString("expectedWord"),
                recognizedWord = o.optString("recognizedWord"),
                mistakeType = mType,
                confidenceScore = o.optDouble("confidenceScore", 0.85).toFloat(),
                timestampMillis = o.optLong("timestampMillis", 0L),
                localRecordingPath = o.optString("localRecordingPath").takeIf { it.isNotBlank() },
                practicedCount = o.optInt("practicedCount", 0),
                resolved = o.optBoolean("resolved", false)
            )
        }
    }

    private fun serializeMistakes(items: List<MistakeHistoryEntry>): JSONArray {
        return JSONArray().apply {
            items.forEach { m ->
                put(JSONObject().apply {
                    put("id", m.id)
                    put("surahNumber", m.surahNumber)
                    put("surahArabicName", m.surahArabicName)
                    put("surahEnglishName", m.surahEnglishName)
                    put("ayahNumber", m.ayahNumber)
                    put("expectedWord", m.expectedWord)
                    put("recognizedWord", m.recognizedWord)
                    put("mistakeType", m.mistakeType.name)
                    put("confidenceScore", m.confidenceScore.toDouble())
                    put("timestampMillis", m.timestampMillis)
                    put("localRecordingPath", m.localRecordingPath ?: "")
                    put("practicedCount", m.practicedCount)
                    put("resolved", m.resolved)
                })
            }
        }
    }

    private fun parseExams(arr: JSONArray?): List<QuranExamResult> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { idx ->
            val o = arr.optJSONObject(idx) ?: return@mapNotNull null
            val tName = o.optString("examType", QuranExamType.CUSTOM_RANGE.name)
            val examType = QuranExamType.entries.firstOrNull { it.name == tName } ?: QuranExamType.CUSTOM_RANGE
            QuranExamResult(
                id = o.optString("id", "e_$idx"),
                examType = examType,
                surahNumber = o.optInt("surahNumber", 1),
                surahArabicName = o.optString("surahArabicName"),
                surahEnglishName = o.optString("surahEnglishName"),
                startAyah = o.optInt("startAyah", 1),
                endAyah = o.optInt("endAyah", 7),
                totalExpectedWords = o.optInt("totalExpectedWords", 0),
                correctWords = o.optInt("correctWords", 0),
                incorrectWords = o.optInt("incorrectWords", 0),
                missingWords = o.optInt("missingWords", 0),
                uncertainWords = o.optInt("uncertainWords", 0),
                accuracyPct = o.optInt("accuracyPct", 0),
                durationSeconds = o.optInt("durationSeconds", 0),
                recommendedRevisionAr = o.optString("recommendedRevisionAr"),
                recommendedRevisionEn = o.optString("recommendedRevisionEn"),
                timestampMillis = o.optLong("timestampMillis", 0L)
            )
        }
    }

    private fun serializeExams(items: List<QuranExamResult>): JSONArray {
        return JSONArray().apply {
            items.forEach { e ->
                put(JSONObject().apply {
                    put("id", e.id)
                    put("examType", e.examType.name)
                    put("surahNumber", e.surahNumber)
                    put("surahArabicName", e.surahArabicName)
                    put("surahEnglishName", e.surahEnglishName)
                    put("startAyah", e.startAyah)
                    put("endAyah", e.endAyah)
                    put("totalExpectedWords", e.totalExpectedWords)
                    put("correctWords", e.correctWords)
                    put("incorrectWords", e.incorrectWords)
                    put("missingWords", e.missingWords)
                    put("uncertainWords", e.uncertainWords)
                    put("accuracyPct", e.accuracyPct)
                    put("durationSeconds", e.durationSeconds)
                    put("recommendedRevisionAr", e.recommendedRevisionAr)
                    put("recommendedRevisionEn", e.recommendedRevisionEn)
                    put("timestampMillis", e.timestampMillis)
                })
            }
        }
    }

    private fun parseIntSet(arr: JSONArray?, fallback: Set<Int>): Set<Int> {
        if (arr == null) return fallback
        return (0 until arr.length()).map { arr.optInt(it) }.filter { it > 0 }.toSet()
    }

    private fun parseStringSet(arr: JSONArray?): Set<String> {
        if (arr == null) return emptySet()
        return (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }.toSet()
    }
}
