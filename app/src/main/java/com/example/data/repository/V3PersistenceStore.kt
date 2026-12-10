package com.example.data.repository

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar

enum class AiResponseMode(val titleAr: String, val titleEn: String) {
    AUTO("تلقائي", "Auto"),
    CONCISE("مختصر", "Concise"),
    DETAILED("مفصّل", "Detailed")
}

data class AiChatSession(
    val id: String,
    val title: String,
    val messages: List<AiChatMessage>,
    val updatedAtMillis: Long
)

data class QuranReadingTrackerState(
    val readSurahNumbers: Set<Int> = emptySet(),
    val khatmahCount: Int = 0,
    val dailyPagesTarget: Int = 4,
    val pagesReadToday: Int = 0,
    val lastReadDateKey: String = "",
    val readingStreakDays: Int = 0
) {
    fun completionPercent(surahAyahCounts: Map<Int, Int>): Int {
        if (readSurahNumbers.isEmpty()) return 0
        if (surahAyahCounts.isNotEmpty()) {
            val totalAyahs = surahAyahCounts.values.sum().coerceAtLeast(1)
            val readAyahs = readSurahNumbers.sumOf { surahAyahCounts[it] ?: 0 }
            return ((readAyahs * 100f) / totalAyahs).toInt().coerceIn(0, 100)
        }
        return ((readSurahNumbers.size * 100f) / 114f).toInt().coerceIn(0, 100)
    }

    fun readAyahsEstimate(surahAyahCounts: Map<Int, Int>): Int {
        if (surahAyahCounts.isNotEmpty()) {
            return readSurahNumbers.sumOf { surahAyahCounts[it] ?: 0 }
        }
        return readSurahNumbers.size * 54
    }
}

enum class NotificationFilterCategory(
    val key: String,
    val titleAr: String,
    val titleEn: String
) {
    ALL("ALL", "الكل", "All"),
    PRAYER("PRAYER", "الصلاة", "Prayer"),
    ADHKAR("ADHKAR", "الأذكار", "Adhkar"),
    QURAN("QURAN", "القرآن", "Quran"),
    UPDATES("UPDATES", "التحديثات", "Updates"),
    NOORIX_AI("NOORIX_AI", "Noorix AI", "Noorix AI"),
    SYSTEM("SYSTEM", "النظام", "System")
}

enum class InAppNotificationType(
    val titleAr: String,
    val titleEn: String,
    val category: NotificationFilterCategory
) {
    PRAYER("الصلاة والأذان", "Prayer & Adhan", NotificationFilterCategory.PRAYER),
    ADHKAR("الأذكار", "Adhkar", NotificationFilterCategory.ADHKAR),
    QURAN("القرآن الكريم", "Quran", NotificationFilterCategory.QURAN),
    UPDATE("تحديث التطبيق", "App Update", NotificationFilterCategory.UPDATES),
    NOORIX_AI("مساعد نوريكس", "Noorix AI", NotificationFilterCategory.NOORIX_AI),
    SYSTEM("النظام والتنبيهات", "System", NotificationFilterCategory.SYSTEM),
    // Legacy entries preserved for V2/V3 compatibility
    REMINDER("تذكير عبادة", "Worship Reminder", NotificationFilterCategory.ADHKAR),
    CHALLENGE("تحدي اليوم", "Daily Challenge", NotificationFilterCategory.SYSTEM),
    ACHIEVEMENT("إنجاز جديد", "Achievement", NotificationFilterCategory.SYSTEM),
    SECURITY("تنبيه أمني", "Security Alert", NotificationFilterCategory.SYSTEM)
}

object NotificationSyncBus {
    private val _revision = MutableStateFlow(0L)
    val revision: StateFlow<Long> = _revision.asStateFlow()

    fun notifyChanged() {
        _revision.value = _revision.value + 1L
    }
}

data class InAppNotificationItem(
    val id: String,
    val type: InAppNotificationType,
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val timestampMillis: Long,
    val isRead: Boolean = false,
    val actionRoute: String = ""
)

enum class SecurityAlertSeverity {
    INFO, WARNING, HIGH
}

data class SecurityAlertEntry(
    val id: String,
    val category: String,
    val summaryAr: String,
    val summaryEn: String,
    val timestampMillis: Long,
    val severity: SecurityAlertSeverity = SecurityAlertSeverity.WARNING
)

data class AchievementBadge(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
    val unlocked: Boolean
)

/**
 * Persistence store for NOORIX v3.1 features:
 * - Multi-session Noorix AI chat archive + response mode
 * - Quran Khatmah reading tracker & completion stats
 * - Internal In-App Notifications
 * - Security abnormal activity alert log
 */
class V3PersistenceStore(context: Context) {

    private val storeDir = File(context.filesDir, "noorix_v2_data").apply {
        if (!exists()) mkdirs()
    }
    private val aiSessionsFile = File(storeDir, "ai_chat_sessions.json")
    private val aiPrefsFile = File(storeDir, "ai_prefs_v31.json")
    private val quranTrackerFile = File(storeDir, "quran_reading_tracker.json")
    private val notificationsFile = File(storeDir, "in_app_notifications.json")
    private val securityAlertsFile = File(storeDir, "security_alerts.json")
    private val dailyPromptDateFile = File(storeDir, "daily_nudge_date.txt")
    private val encouragingPrefFile = File(storeDir, "encouraging_reminders.txt")

    // ---------------- AI Sessions & Preferences ----------------

    fun loadAiResponseMode(): AiResponseMode {
        return try {
            if (!aiPrefsFile.exists()) return AiResponseMode.AUTO
            val obj = JSONObject(aiPrefsFile.readText())
            AiResponseMode.entries.firstOrNull { it.name == obj.optString("mode") } ?: AiResponseMode.AUTO
        } catch (_: Exception) {
            AiResponseMode.AUTO
        }
    }

    fun saveAiResponseMode(mode: AiResponseMode) {
        try {
            aiPrefsFile.writeText(JSONObject().put("mode", mode.name).toString())
        } catch (_: Exception) {
        }
    }

    fun loadAiSessions(): List<AiChatSession> {
        return try {
            if (!aiSessionsFile.exists()) return emptyList()
            val arr = JSONArray(aiSessionsFile.readText())
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val msgsArr = obj.optJSONArray("messages") ?: JSONArray()
                val msgs = (0 until msgsArr.length()).mapNotNull { mIdx ->
                    val m = msgsArr.optJSONObject(mIdx) ?: return@mapNotNull null
                    AiChatMessage(
                        id = m.optString("id", mIdx.toString()),
                        role = if (m.optString("role") == "ASSISTANT") AiRole.ASSISTANT else AiRole.USER,
                        text = m.optString("text", ""),
                        timestampMillis = m.optLong("timestampMillis", 0L),
                        hasVerifiedSourceNote = m.optBoolean("hasVerifiedSourceNote", false),
                        hasImageAttachment = m.optBoolean("hasImageAttachment", false)
                    )
                }
                AiChatSession(
                    id = obj.optString("id", idx.toString()),
                    title = obj.optString("title", "Conversation"),
                    messages = msgs,
                    updatedAtMillis = obj.optLong("updatedAtMillis", 0L)
                )
            }.sortedByDescending { it.updatedAtMillis }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveAiSessions(sessions: List<AiChatSession>) {
        try {
            val arr = JSONArray()
            sessions.take(20).forEach { session ->
                val msgsArr = JSONArray()
                session.messages.takeLast(60).forEach { msg ->
                    msgsArr.put(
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
                arr.put(
                    JSONObject().apply {
                        put("id", session.id)
                        put("title", session.title)
                        put("updatedAtMillis", session.updatedAtMillis)
                        put("messages", msgsArr)
                    }
                )
            }
            aiSessionsFile.writeText(arr.toString())
        } catch (_: Exception) {
        }
    }

    fun clearAiSessions() {
        try {
            if (aiSessionsFile.exists()) aiSessionsFile.delete()
        } catch (_: Exception) {
        }
    }

    // ---------------- Quran Reading & Khatmah Tracker ----------------

    fun loadQuranTracker(): QuranReadingTrackerState {
        return try {
            if (!quranTrackerFile.exists()) return QuranReadingTrackerState()
            val root = JSONObject(quranTrackerFile.readText())
            val readArr = root.optJSONArray("readSurahNumbers") ?: JSONArray()
            val readSet = (0 until readArr.length())
                .map { readArr.optInt(it) }
                .filter { it in 1..114 }
                .toSet()
            QuranReadingTrackerState(
                readSurahNumbers = readSet,
                khatmahCount = root.optInt("khatmahCount", 0).coerceAtLeast(0),
                dailyPagesTarget = root.optInt("dailyPagesTarget", 4).coerceIn(1, 30),
                pagesReadToday = root.optInt("pagesReadToday", 0).coerceAtLeast(0),
                lastReadDateKey = root.optString("lastReadDateKey", ""),
                readingStreakDays = root.optInt("readingStreakDays", 0).coerceAtLeast(0)
            )
        } catch (_: Exception) {
            QuranReadingTrackerState()
        }
    }

    fun saveQuranTracker(state: QuranReadingTrackerState) {
        try {
            val readArr = JSONArray().apply { state.readSurahNumbers.sorted().forEach { put(it) } }
            val root = JSONObject().apply {
                put("readSurahNumbers", readArr)
                put("khatmahCount", state.khatmahCount)
                put("dailyPagesTarget", state.dailyPagesTarget)
                put("pagesReadToday", state.pagesReadToday)
                put("lastReadDateKey", state.lastReadDateKey)
                put("readingStreakDays", state.readingStreakDays)
            }
            quranTrackerFile.writeText(root.toString())
        } catch (_: Exception) {
        }
    }

    // ---------------- In-App Notifications ----------------

    fun loadNotifications(): List<InAppNotificationItem> {
        synchronized(notificationsFileLock) {
            return try {
                if (!notificationsFile.exists()) return emptyList()
                val arr = JSONArray(notificationsFile.readText())
                (0 until arr.length()).mapNotNull { idx ->
                    val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                    val type = InAppNotificationType.entries.firstOrNull {
                        it.name == obj.optString("type")
                    } ?: InAppNotificationType.SYSTEM
                    InAppNotificationItem(
                        id = obj.optString("id", idx.toString()),
                        type = type,
                        titleAr = obj.optString("titleAr", ""),
                        titleEn = obj.optString("titleEn", ""),
                        bodyAr = obj.optString("bodyAr", ""),
                        bodyEn = obj.optString("bodyEn", ""),
                        timestampMillis = obj.optLong("timestampMillis", 0L),
                        isRead = obj.optBoolean("isRead", false),
                        actionRoute = obj.optString("actionRoute", "")
                    )
                }.sortedByDescending { it.timestampMillis }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    fun appendNotificationAtomic(item: InAppNotificationItem): List<InAppNotificationItem> {
        synchronized(notificationsFileLock) {
            val current = loadNotifications().filterNot { it.id == item.id }
            val next = (listOf(item) + current)
                .sortedByDescending { it.timestampMillis }
                .take(80)
            saveNotifications(next)
            NotificationSyncBus.notifyChanged()
            return next
        }
    }

    fun deleteNotificationAtomic(id: String): List<InAppNotificationItem> {
        synchronized(notificationsFileLock) {
            val next = loadNotifications().filterNot { it.id == id }
            saveNotifications(next)
            NotificationSyncBus.notifyChanged()
            return next
        }
    }

    fun saveNotifications(items: List<InAppNotificationItem>) {
        synchronized(notificationsFileLock) {
            try {
                val arr = JSONArray()
                items.sortedByDescending { it.timestampMillis }.take(80).forEach { item ->
                    arr.put(
                        JSONObject().apply {
                            put("id", item.id)
                            put("type", item.type.name)
                            put("titleAr", item.titleAr)
                            put("titleEn", item.titleEn)
                            put("bodyAr", item.bodyAr)
                            put("bodyEn", item.bodyEn)
                            put("timestampMillis", item.timestampMillis)
                            put("isRead", item.isRead)
                            put("actionRoute", item.actionRoute)
                        }
                    )
                }
                notificationsFile.writeText(arr.toString())
            } catch (_: Exception) {
            }
        }
    }

    companion object {
        private val notificationsFileLock = Any()
    }

    fun getLastDailyNudgeDateKey(): String {
        return try {
            if (dailyPromptDateFile.exists()) dailyPromptDateFile.readText().trim() else ""
        } catch (_: Exception) {
            ""
        }
    }

    fun setLastDailyNudgeDateKey(dateKey: String) {
        try {
            dailyPromptDateFile.writeText(dateKey)
        } catch (_: Exception) {
        }
    }

    // ---------------- Security Alerts ----------------

    fun loadSecurityAlerts(): List<SecurityAlertEntry> {
        return try {
            if (!securityAlertsFile.exists()) return emptyList()
            val arr = JSONArray(securityAlertsFile.readText())
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val severity = SecurityAlertSeverity.entries.firstOrNull {
                    it.name == obj.optString("severity")
                } ?: SecurityAlertSeverity.WARNING
                SecurityAlertEntry(
                    id = obj.optString("id", idx.toString()),
                    category = obj.optString("category", "SECURITY"),
                    summaryAr = obj.optString("summaryAr", ""),
                    summaryEn = obj.optString("summaryEn", ""),
                    timestampMillis = obj.optLong("timestampMillis", 0L),
                    severity = severity
                )
            }.sortedByDescending { it.timestampMillis }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun appendSecurityAlert(entry: SecurityAlertEntry): List<SecurityAlertEntry> {
        val next = (listOf(entry) + loadSecurityAlerts()).take(30)
        saveSecurityAlerts(next)
        return next
    }

    fun saveSecurityAlerts(alerts: List<SecurityAlertEntry>) {
        try {
            val arr = JSONArray()
            alerts.take(30).forEach { a ->
                arr.put(
                    JSONObject().apply {
                        put("id", a.id)
                        put("category", a.category)
                        put("summaryAr", a.summaryAr)
                        put("summaryEn", a.summaryEn)
                        put("timestampMillis", a.timestampMillis)
                        put("severity", a.severity.name)
                    }
                )
            }
            securityAlertsFile.writeText(arr.toString())
        } catch (_: Exception) {
        }
    }

    fun clearSecurityAlerts() {
        try {
            if (securityAlertsFile.exists()) securityAlertsFile.delete()
        } catch (_: Exception) {
        }
    }

    fun loadEncouragingRemindersEnabled(): Boolean {
        return try {
            if (!encouragingPrefFile.exists()) true else encouragingPrefFile.readText().trim() != "false"
        } catch (_: Exception) {
            true
        }
    }

    fun saveEncouragingRemindersEnabled(enabled: Boolean) {
        try {
            encouragingPrefFile.writeText(enabled.toString())
        } catch (_: Exception) {
        }
    }
}

object NoorixAchievementsCalculator {

    fun computeXpLevel(totalPoints: Int): Int {
        return when {
            totalPoints >= 800 -> 5
            totalPoints >= 450 -> 4
            totalPoints >= 220 -> 3
            totalPoints >= 80 -> 2
            else -> 1
        }
    }

    fun buildBadges(
        gamesProgress: QuranGamesProgressState,
        quranTracker: QuranReadingTrackerState,
        dailyStreakDays: Int,
        surahAyahCounts: Map<Int, Int>,
        memoCompletedCount: Int
    ): List<AchievementBadge> {
        val khatmahPct = quranTracker.completionPercent(surahAyahCounts)
        return listOf(
            AchievementBadge(
                id = "first_quran_step",
                titleAr = "أول خطوة مع القرآن",
                titleEn = "First Quran Step",
                descAr = "قراءة سورة أو إتمام تمرين حفظ قرآني",
                descEn = "Mark a Surah read or complete a memorization exercise",
                unlocked = quranTracker.readSurahNumbers.isNotEmpty() || memoCompletedCount >= 1
            ),
            AchievementBadge(
                id = "khatmah_25",
                titleAr = "ربع الختمة",
                titleEn = "Quarter Khatmah",
                descAr = "الوصول إلى ٢٥٪ من قراءة القرآن الكريم",
                descEn = "Reach 25% Quran reading completion",
                unlocked = khatmahPct >= 25 || quranTracker.khatmahCount >= 1
            ),
            AchievementBadge(
                id = "khatmah_100",
                titleAr = "خاتم القرآن",
                titleEn = "Khatmah Completer",
                descAr = "إتمام ختمة كاملة للقرآن الكريم",
                descEn = "Complete a full Holy Quran Khatmah",
                unlocked = quranTracker.khatmahCount >= 1
            ),
            AchievementBadge(
                id = "streak_3",
                titleAr = "ثبات ٣ أيام",
                titleEn = "3-Day Streak",
                descAr = "الالتزام بالعبادات أو القراءة ٣ أيام متواصلة",
                descEn = "Maintain a 3-day worship or Quran streak",
                unlocked = dailyStreakDays >= 3 || quranTracker.readingStreakDays >= 3
            ),
            AchievementBadge(
                id = "daily_champion",
                titleAr = "بطل التحدي اليومي",
                titleEn = "Daily Champion",
                descAr = "إتمام التحدي اليومي في الألعاب التعليمية",
                descEn = "Complete a Daily Challenge round",
                unlocked = gamesProgress.dailyChallengeCompleted ||
                    "daily_champion" in gamesProgress.unlockedBadges
            ),
            AchievementBadge(
                id = "games_100",
                titleAr = "نجم المعرفة (١٠٠ نقطة)",
                titleEn = "Knowledge Star (100 pts)",
                descAr = "جمع ١٠٠ نقطة في الألعاب الإسلامية والقرآنية",
                descEn = "Earn 100 points in educational games",
                unlocked = gamesProgress.totalPoints >= 100
            ),
            AchievementBadge(
                id = "games_500",
                titleAr = "متقن التحديات (٥٠٠ نقطة)",
                titleEn = "Challenge Master (500 pts)",
                descAr = "جمع ٥٠٠ نقطة عبر المستويات المتقدمة",
                descEn = "Earn 500 points across advanced levels",
                unlocked = gamesProgress.totalPoints >= 500
            )
        )
    }

    fun pickDailyChallengeQuestionIndex(cal: Calendar = Calendar.getInstance()): Int {
        return cal.get(Calendar.DAY_OF_YEAR)
    }
}
