package com.example.data.repository

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class AiChatMessage(
    val id: String,
    val role: AiRole,
    val text: String,
    val timestampMillis: Long,
    val hasVerifiedSourceNote: Boolean = false,
    val hasImageAttachment: Boolean = false
)

enum class AiRole {
    USER,
    ASSISTANT
}

enum class DailyTaskCategory(val titleAr: String, val titleEn: String) {
    WORSHIP("العبادة والصلوات", "Worship & Prayers"),
    QURAN("القرآن والحفظ", "Quran & Hifz"),
    ADHKAR("الأذكار والتسبيح", "Adhkar & Dhikr"),
    FRIDAY("سنن الجمعة", "Friday Sunnah"),
    CUSTOM("مهامي الخاصة", "My Goals")
}

data class DailyTaskItem(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val category: DailyTaskCategory,
    val isCustom: Boolean = false,
    val fridayRecommended: Boolean = false
)

data class DailyTasksSnapshot(
    val tasks: List<DailyTaskItem> = defaultIslamicDailyTasks(),
    val completionsByDate: Map<String, Set<String>> = emptyMap(),
    val dailyGoalCount: Int = 6,
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 30
) {
    fun todayKey(cal: Calendar = Calendar.getInstance()): String = formatDateKey(cal)

    fun completedTodayIds(cal: Calendar = Calendar.getInstance()): Set<String> =
        completionsByDate[todayKey(cal)].orEmpty()

    fun todayCompletionPercent(cal: Calendar = Calendar.getInstance()): Int {
        if (tasks.isEmpty()) return 0
        val done = completedTodayIds(cal).count { id -> tasks.any { it.id == id } }
        return ((done * 100f) / tasks.size).toInt().coerceIn(0, 100)
    }

    fun todayGoalMet(cal: Calendar = Calendar.getInstance()): Boolean {
        val done = completedTodayIds(cal).count { id -> tasks.any { it.id == id } }
        return done >= dailyGoalCount.coerceIn(1, tasks.size.coerceAtLeast(1))
    }

    /**
     * Weekly stats for the last 7 days (dateKey -> percentage 0..100).
     */
    fun weeklyStats(cal: Calendar = Calendar.getInstance()): List<Pair<String, Int>> {
        val list = mutableListOf<Pair<String, Int>>()
        val total = tasks.size.coerceAtLeast(1)
        for (offset in 6 downTo 0) {
            val day = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = formatDateKey(day)
            val done = completionsByDate[key]?.count { id -> tasks.any { it.id == id } } ?: 0
            list.add(key to ((done * 100f) / total).toInt().coerceIn(0, 100))
        }
        return list
    }

    /**
     * Monthly summary over the past 30 days.
     */
    fun monthlySummary(cal: Calendar = Calendar.getInstance()): MonthlyTaskStats {
        var activeDays = 0
        var totalCompletedTasks = 0
        var goalMetDays = 0
        val goal = dailyGoalCount.coerceIn(1, tasks.size.coerceAtLeast(1))
        for (offset in 0 until 30) {
            val day = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = formatDateKey(day)
            val done = completionsByDate[key]?.size ?: 0
            if (done > 0) activeDays++
            if (done >= goal) goalMetDays++
            totalCompletedTasks += done
        }
        return MonthlyTaskStats(
            activeDaysIn30 = activeDays,
            goalMetDaysIn30 = goalMetDays,
            totalCompletedChecksIn30 = totalCompletedTasks
        )
    }

    fun currentStreakDays(cal: Calendar = Calendar.getInstance()): Int {
        var streak = 0
        val checkCal = cal.clone() as Calendar
        // If today has 0 tasks yet, check starting from yesterday so active morning users keep streak
        val todayCount = completionsByDate[formatDateKey(checkCal)]?.size ?: 0
        if (todayCount == 0) {
            checkCal.add(Calendar.DAY_OF_YEAR, -1)
        }
        for (i in 0 until 365) {
            val key = formatDateKey(checkCal)
            if ((completionsByDate[key]?.size ?: 0) > 0) {
                streak++
                checkCal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }

    fun earnedMilestones(cal: Calendar = Calendar.getInstance()): List<WorshipMilestone> {
        val streak = currentStreakDays(cal)
        val totalChecks = completionsByDate.values.sumOf { it.size }
        val monthly = monthlySummary(cal)
        return listOf(
            WorshipMilestone(
                id = "first_step",
                titleAr = "بداية مباركة",
                titleEn = "Blessed Start",
                descAr = "إتمام أول مهمة عبادة يومية",
                descEn = "Completed your first daily worship check",
                unlocked = totalChecks >= 1
            ),
            WorshipMilestone(
                id = "consistent_3",
                titleAr = "ثبات ٣ أيام",
                titleEn = "3-Day Consistency",
                descAr = "الاستمرار على الأذكار والصلوات لمدة ٣ أيام متتالية",
                descEn = "Active worship routine for 3 consecutive days",
                unlocked = streak >= 3
            ),
            WorshipMilestone(
                id = "week_7",
                titleAr = "أسبوع من الطاعة",
                titleEn = "7-Day Steadfastness",
                descAr = "سلسلة متواصلة لمدة ٧ أيام",
                descEn = "7 consecutive active days",
                unlocked = streak >= 7
            ),
            WorshipMilestone(
                id = "month_goal",
                titleAr = "همة الشهر",
                titleEn = "Monthly Dedication",
                descAr = "تحقيق الهدف اليومي ١٥ يوماً خلال الشهر",
                descEn = "Reached daily goal on 15 days in a 30-day span",
                unlocked = monthly.goalMetDaysIn30 >= 15
            )
        )
    }
}

data class MonthlyTaskStats(
    val activeDaysIn30: Int,
    val goalMetDaysIn30: Int,
    val totalCompletedChecksIn30: Int
)

data class WorshipMilestone(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
    val unlocked: Boolean
)

data class MemorizationSessionRecord(
    val surahNumber: Int,
    val surahNameAr: String,
    val surahNameEn: String,
    val startAyah: Int,
    val endAyah: Int,
    val difficultyName: String,
    val timestampMillis: Long
)

data class SmartRevisionEntry(
    val surahNumber: Int,
    val surahNameAr: String,
    val surahNameEn: String,
    val startAyah: Int = 1,
    val endAyah: Int = 7,
    val intervalDays: Int = 1,
    val reviewCount: Int = 0,
    val lastReviewedMillis: Long = 0L
) {
    val nextDueMillis: Long
        get() = lastReviewedMillis + intervalDays.toLong() * 24L * 60L * 60L * 1000L

    fun isDue(nowMillis: Long = System.currentTimeMillis()): Boolean = nowMillis >= nextDueMillis
}

data class MemorizationProgressState(
    val completedExercisesCount: Int = 0,
    val totalWordsPracticed: Int = 0,
    val masteredSurahs: Set<Int> = emptySet(),
    val recentSessions: List<MemorizationSessionRecord> = emptyList(),
    val revisionQueue: List<SmartRevisionEntry> = emptyList()
)

data class QuranGamesProgressState(
    val totalPoints: Int = 0,
    val roundsCompleted: Int = 0,
    val dailyChallengeDateKey: String = "",
    val dailyChallengeCompleted: Boolean = false,
    val bestScoresByGame: Map<String, Int> = emptyMap(),
    val xpLevel: Int = 1,
    val unlockedBadges: Set<String> = emptySet()
)

data class PrivacySettingsState(
    val saveAiChatHistory: Boolean = true,
    val allowVoiceRecordingLocally: Boolean = true,
    val offlinePrivacyModeNoteAck: Boolean = true
)

fun formatDateKey(cal: Calendar = Calendar.getInstance()): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return sdf.format(cal.time)
}

fun defaultIslamicDailyTasks(): List<DailyTaskItem> = listOf(
    DailyTaskItem(
        id = "five_prayers",
        titleAr = "أداء الصلوات الخمس في وقتها",
        titleEn = "Pray all 5 daily prayers on time",
        subtitleAr = "الفجر • الظهر • العصر • المغرب • العشاء",
        subtitleEn = "Fajr • Dhuhr • Asr • Maghrib • Isha",
        category = DailyTaskCategory.WORSHIP
    ),
    DailyTaskItem(
        id = "read_quran",
        titleAr = "قراءة ورد القرآن الكريم",
        titleEn = "Read daily Holy Quran portion",
        subtitleAr = "ولو صفحة أو بضع آيات بتدبر",
        subtitleEn = "Even one page or a few verses with reflection",
        category = DailyTaskCategory.QURAN
    ),
    DailyTaskItem(
        id = "morning_adhkar",
        titleAr = "أذكار الصباح",
        titleEn = "Morning Adhkar",
        subtitleAr = "بعد الفجر وحتى قبل الظهر",
        subtitleEn = "After Fajr through the morning",
        category = DailyTaskCategory.ADHKAR
    ),
    DailyTaskItem(
        id = "evening_adhkar",
        titleAr = "أذكار المساء",
        titleEn = "Evening Adhkar",
        subtitleAr = "بعد العصر أو المغرب",
        subtitleEn = "After Asr or Maghrib",
        category = DailyTaskCategory.ADHKAR
    ),
    DailyTaskItem(
        id = "after_prayer_adhkar",
        titleAr = "أذكار بعد الصلاة",
        titleEn = "Adhkar After Prayer",
        subtitleAr = "أستغفر الله، آية الكرسي، والتسبيح",
        subtitleEn = "Istighfar, Ayat al-Kursi & Tasbih",
        category = DailyTaskCategory.ADHKAR
    ),
    DailyTaskItem(
        id = "tasbeeh_istighfar",
        titleAr = "التسبيح والاستغفار",
        titleEn = "Tasbeeh & Istighfar",
        subtitleAr = "١٠٠ تسبيحة واستغفار خلال اليوم",
        subtitleEn = "Dhikr & seeking forgiveness throughout the day",
        category = DailyTaskCategory.ADHKAR
    ),
    DailyTaskItem(
        id = "surah_kahf_friday",
        titleAr = "قراءة سورة الكهف يوم الجمعة",
        titleEn = "Read Surah Al-Kahf on Friday",
        subtitleAr = "نور ما بين الجمعتين",
        subtitleEn = "Recommended every Friday",
        category = DailyTaskCategory.FRIDAY,
        fridayRecommended = true
    ),
    DailyTaskItem(
        id = "salawat_prophet",
        titleAr = "الصلاة على النبي ﷺ",
        titleEn = "Send Salawat upon the Prophet ﷺ",
        subtitleAr = "اللهم صلِّ وسلم على نبينا محمد",
        subtitleEn = "Abundant prayers and peace upon Prophet Muhammad ﷺ",
        category = DailyTaskCategory.FRIDAY
    ),
    DailyTaskItem(
        id = "quran_review",
        titleAr = "مراجعة الحفظ القرآني",
        titleEn = "Review Quran Memorization",
        subtitleAr = "تثبيت السور والآيات المحفوظة يومياً",
        subtitleEn = "Daily revision of memorized Surahs and verses",
        category = DailyTaskCategory.QURAN
    )
)

class V2PersistenceStore(private val context: Context) {

    private val storeDir = File(context.filesDir, "noorix_v2_data").apply {
        if (!exists()) mkdirs()
    }
    private val aiHistoryFile = File(storeDir, "ai_chat_history.json")
    private val dailyTasksFile = File(storeDir, "daily_tasks.json")
    private val memorizationFile = File(storeDir, "memorization_progress.json")
    private val gamesFile = File(storeDir, "games_progress.json")
    private val privacyFile = File(storeDir, "privacy_settings.json")

    // ---------------- AI Chat History ----------------

    fun loadAiChatHistory(): List<AiChatMessage> {
        return try {
            if (!aiHistoryFile.exists()) return emptyList()
            val arr = JSONArray(aiHistoryFile.readText())
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val roleStr = obj.optString("role", "USER")
                val role = if (roleStr == "ASSISTANT") AiRole.ASSISTANT else AiRole.USER
                AiChatMessage(
                    id = obj.optString("id", idx.toString()),
                    role = role,
                    text = obj.optString("text", ""),
                    timestampMillis = obj.optLong("timestampMillis", 0L),
                    hasVerifiedSourceNote = obj.optBoolean("hasVerifiedSourceNote", false),
                    hasImageAttachment = obj.optBoolean("hasImageAttachment", false)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveAiChatHistory(messages: List<AiChatMessage>) {
        try {
            val arr = JSONArray()
            messages.takeLast(60).forEach { msg ->
                arr.put(
                    JSONObject().apply {
                        put("id", msg.id)
                        put("role", msg.role.name)
                        put("text", msg.text)
                        put("timestampMillis", msg.timestampMillis)
                        put("hasVerifiedSourceNote", msg.hasVerifiedSourceNote)
                        put("hasImageAttachment", msg.hasImageAttachment)
                    }
                )
            }
            aiHistoryFile.writeText(arr.toString())
        } catch (_: Exception) {
        }
    }

    fun clearAiChatHistory() {
        try {
            if (aiHistoryFile.exists()) aiHistoryFile.delete()
        } catch (_: Exception) {
        }
    }

    // ---------------- Daily Tasks ----------------

    fun loadDailyTasks(): DailyTasksSnapshot {
        return try {
            if (!dailyTasksFile.exists()) return DailyTasksSnapshot()
            val root = JSONObject(dailyTasksFile.readText())
            val customArr = root.optJSONArray("customTasks") ?: JSONArray()
            val customTasks = (0 until customArr.length()).mapNotNull { i ->
                val o = customArr.optJSONObject(i) ?: return@mapNotNull null
                DailyTaskItem(
                    id = o.optString("id"),
                    titleAr = o.optString("titleAr"),
                    titleEn = o.optString("titleEn"),
                    subtitleAr = o.optString("subtitleAr"),
                    subtitleEn = o.optString("subtitleEn"),
                    category = DailyTaskCategory.CUSTOM,
                    isCustom = true
                )
            }
            val compObj = root.optJSONObject("completionsByDate") ?: JSONObject()
            val completions = mutableMapOf<String, Set<String>>()
            compObj.keys().forEach { dateKey ->
                val arr = compObj.optJSONArray(dateKey) ?: JSONArray()
                val ids = (0 until arr.length()).mapNotNull { idx ->
                    arr.optString(idx).takeIf { it.isNotBlank() }
                }.toSet()
                if (ids.isNotEmpty()) completions[dateKey] = ids
            }
            DailyTasksSnapshot(
                tasks = defaultIslamicDailyTasks() + customTasks,
                completionsByDate = completions,
                dailyGoalCount = root.optInt("dailyGoalCount", 6).coerceIn(1, 20),
                reminderEnabled = root.optBoolean("reminderEnabled", true),
                reminderHour = root.optInt("reminderHour", 20),
                reminderMinute = root.optInt("reminderMinute", 30)
            )
        } catch (_: Exception) {
            DailyTasksSnapshot()
        }
    }

    fun saveDailyTasks(snapshot: DailyTasksSnapshot) {
        try {
            val customArr = JSONArray()
            snapshot.tasks.filter { it.isCustom }.forEach { task ->
                customArr.put(
                    JSONObject().apply {
                        put("id", task.id)
                        put("titleAr", task.titleAr)
                        put("titleEn", task.titleEn)
                        put("subtitleAr", task.subtitleAr)
                        put("subtitleEn", task.subtitleEn)
                    }
                )
            }
            val compObj = JSONObject()
            // Keep up to last 90 days cleanly
            snapshot.completionsByDate.entries
                .sortedByDescending { it.key }
                .take(90)
                .forEach { (dateKey, ids) ->
                    if (ids.isNotEmpty()) {
                        val arr = JSONArray()
                        ids.forEach { arr.put(it) }
                        compObj.put(dateKey, arr)
                    }
                }
            val root = JSONObject().apply {
                put("customTasks", customArr)
                put("completionsByDate", compObj)
                put("dailyGoalCount", snapshot.dailyGoalCount)
                put("reminderEnabled", snapshot.reminderEnabled)
                put("reminderHour", snapshot.reminderHour)
                put("reminderMinute", snapshot.reminderMinute)
            }
            dailyTasksFile.writeText(root.toString())
        } catch (_: Exception) {
        }
    }

    // ---------------- Memorization Progress ----------------

    fun loadMemorizationProgress(): MemorizationProgressState {
        return try {
            if (!memorizationFile.exists()) return MemorizationProgressState()
            val root = JSONObject(memorizationFile.readText())
            val masteredArr = root.optJSONArray("masteredSurahs") ?: JSONArray()
            val mastered = (0 until masteredArr.length()).map { masteredArr.optInt(it) }.filter { it > 0 }.toSet()
            val sessionsArr = root.optJSONArray("recentSessions") ?: JSONArray()
            val sessions = (0 until sessionsArr.length()).mapNotNull { idx ->
                val o = sessionsArr.optJSONObject(idx) ?: return@mapNotNull null
                MemorizationSessionRecord(
                    surahNumber = o.optInt("surahNumber"),
                    surahNameAr = o.optString("surahNameAr"),
                    surahNameEn = o.optString("surahNameEn"),
                    startAyah = o.optInt("startAyah"),
                    endAyah = o.optInt("endAyah"),
                    difficultyName = o.optString("difficultyName"),
                    timestampMillis = o.optLong("timestampMillis")
                )
            }
            val revArr = root.optJSONArray("revisionQueue") ?: JSONArray()
            val revisions = (0 until revArr.length()).mapNotNull { idx ->
                val o = revArr.optJSONObject(idx) ?: return@mapNotNull null
                SmartRevisionEntry(
                    surahNumber = o.optInt("surahNumber"),
                    surahNameAr = o.optString("surahNameAr"),
                    surahNameEn = o.optString("surahNameEn"),
                    startAyah = o.optInt("startAyah", 1),
                    endAyah = o.optInt("endAyah", 7),
                    intervalDays = o.optInt("intervalDays", 1).coerceIn(1, 30),
                    reviewCount = o.optInt("reviewCount", 0),
                    lastReviewedMillis = o.optLong("lastReviewedMillis", 0L)
                )
            }
            MemorizationProgressState(
                completedExercisesCount = root.optInt("completedExercisesCount", 0),
                totalWordsPracticed = root.optInt("totalWordsPracticed", 0),
                masteredSurahs = mastered,
                recentSessions = sessions,
                revisionQueue = revisions
            )
        } catch (_: Exception) {
            MemorizationProgressState()
        }
    }

    fun saveMemorizationProgress(state: MemorizationProgressState) {
        try {
            val masteredArr = JSONArray().apply { state.masteredSurahs.forEach { put(it) } }
            val sessionsArr = JSONArray().apply {
                state.recentSessions.take(25).forEach { s ->
                    put(
                        JSONObject().apply {
                            put("surahNumber", s.surahNumber)
                            put("surahNameAr", s.surahNameAr)
                            put("surahNameEn", s.surahNameEn)
                            put("startAyah", s.startAyah)
                            put("endAyah", s.endAyah)
                            put("difficultyName", s.difficultyName)
                            put("timestampMillis", s.timestampMillis)
                        }
                    )
                }
            }
            val revArr = JSONArray().apply {
                state.revisionQueue.take(40).forEach { r ->
                    put(
                        JSONObject().apply {
                            put("surahNumber", r.surahNumber)
                            put("surahNameAr", r.surahNameAr)
                            put("surahNameEn", r.surahNameEn)
                            put("startAyah", r.startAyah)
                            put("endAyah", r.endAyah)
                            put("intervalDays", r.intervalDays)
                            put("reviewCount", r.reviewCount)
                            put("lastReviewedMillis", r.lastReviewedMillis)
                        }
                    )
                }
            }
            val root = JSONObject().apply {
                put("completedExercisesCount", state.completedExercisesCount)
                put("totalWordsPracticed", state.totalWordsPracticed)
                put("masteredSurahs", masteredArr)
                put("recentSessions", sessionsArr)
                put("revisionQueue", revArr)
            }
            memorizationFile.writeText(root.toString())
        } catch (_: Exception) {
        }
    }

    // ---------------- Quran Games Progress ----------------

    fun loadGamesProgress(): QuranGamesProgressState {
        return try {
            if (!gamesFile.exists()) return QuranGamesProgressState()
            val root = JSONObject(gamesFile.readText())
            val bestObj = root.optJSONObject("bestScoresByGame") ?: JSONObject()
            val bestMap = mutableMapOf<String, Int>()
            bestObj.keys().forEach { k -> bestMap[k] = bestObj.optInt(k, 0) }
            val badgesArr = root.optJSONArray("unlockedBadges") ?: JSONArray()
            val badgesSet = (0 until badgesArr.length()).mapNotNull { i ->
                badgesArr.optString(i).takeIf { it.isNotBlank() }
            }.toSet()
            QuranGamesProgressState(
                totalPoints = root.optInt("totalPoints", 0),
                roundsCompleted = root.optInt("roundsCompleted", 0),
                dailyChallengeDateKey = root.optString("dailyChallengeDateKey", ""),
                dailyChallengeCompleted = root.optBoolean("dailyChallengeCompleted", false),
                bestScoresByGame = bestMap,
                xpLevel = root.optInt("xpLevel", 1).coerceIn(1, 5),
                unlockedBadges = badgesSet
            )
        } catch (_: Exception) {
            QuranGamesProgressState()
        }
    }

    fun saveGamesProgress(state: QuranGamesProgressState) {
        try {
            val bestObj = JSONObject()
            state.bestScoresByGame.forEach { (k, v) -> bestObj.put(k, v) }
            val badgesArr = JSONArray().apply { state.unlockedBadges.forEach { put(it) } }
            val root = JSONObject().apply {
                put("totalPoints", state.totalPoints)
                put("roundsCompleted", state.roundsCompleted)
                put("dailyChallengeDateKey", state.dailyChallengeDateKey)
                put("dailyChallengeCompleted", state.dailyChallengeCompleted)
                put("bestScoresByGame", bestObj)
                put("xpLevel", state.xpLevel)
                put("unlockedBadges", badgesArr)
            }
            gamesFile.writeText(root.toString())
        } catch (_: Exception) {
        }
    }

    // ---------------- Privacy Settings ----------------

    fun loadPrivacySettings(): PrivacySettingsState {
        return try {
            if (!privacyFile.exists()) return PrivacySettingsState()
            val root = JSONObject(privacyFile.readText())
            PrivacySettingsState(
                saveAiChatHistory = root.optBoolean("saveAiChatHistory", true),
                allowVoiceRecordingLocally = root.optBoolean("allowVoiceRecordingLocally", true),
                offlinePrivacyModeNoteAck = root.optBoolean("offlinePrivacyModeNoteAck", true)
            )
        } catch (_: Exception) {
            PrivacySettingsState()
        }
    }

    fun savePrivacySettings(state: PrivacySettingsState) {
        try {
            val root = JSONObject().apply {
                put("saveAiChatHistory", state.saveAiChatHistory)
                put("allowVoiceRecordingLocally", state.allowVoiceRecordingLocally)
                put("offlinePrivacyModeNoteAck", state.offlinePrivacyModeNoteAck)
            }
            privacyFile.writeText(root.toString())
        } catch (_: Exception) {
        }
    }
}
