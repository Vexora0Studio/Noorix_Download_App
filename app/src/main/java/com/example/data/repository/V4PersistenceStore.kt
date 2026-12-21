package com.example.data.repository

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class SadaqahLogEntry(
    val id: String,
    val amount: Double,
    val currency: String,
    val category: String,
    val dateKey: String,
    val note: String = "",
    val timestampMillis: Long = System.currentTimeMillis()
)

data class ZakatSettings(
    val currency: String = "EGP",
    val goldPricePerGram: Double = 3900.0,
    val silverPricePerGram: Double = 52.0
)

data class SmartNotificationSettings(
    val prayerEnabled: Boolean = true,
    val adhkarEnabled: Boolean = true,
    val quranReminderEnabled: Boolean = true,
    val fastingReminderEnabled: Boolean = true,
    val eventsReminderEnabled: Boolean = true,
    val dndEnabled: Boolean = false,
    val dndStartHour: Int = 22,
    val dndEndHour: Int = 5
)

data class AiTelemetryState(
    val totalRequests: Int = 0,
    val failedRequests: Int = 0,
    val lastLatencyMs: Long = 0L,
    val avgLatencyMs: Long = 0L
)

data class AcademyCertificate(
    val id: String,
    val courseId: String,
    val courseTitleAr: String,
    val courseTitleEn: String,
    val learnerName: String,
    val scorePct: Int,
    val issuedDateKey: String,
    val issuedTimestampMillis: Long = System.currentTimeMillis()
)

data class AcademyProgressState(
    val completedLessonIds: Set<String> = emptySet(),
    val lessonQuizScores: Map<String, Int> = emptyMap(),
    val certificates: List<AcademyCertificate> = emptyList()
)

data class LibraryProgressState(
    val readArticleIds: Set<String> = emptySet(),
    val bookmarkedArticleIds: Set<String> = emptySet()
)

class V4PersistenceStore(private val context: Context) {

    private val dataDir: File by lazy {
        File(context.filesDir, "noorix_v2_data").apply { mkdirs() }
    }

    private val prayerCheckInsFile = File(dataDir, "v4_prayer_checkins.json")
    private val hadithFavoritesFile = File(dataDir, "v4_hadith_favorites.json")
    private val libraryProgressFile = File(dataDir, "v4_library_progress.json")
    private val academyProgressFile = File(dataDir, "v4_academy_progress.json")
    private val sadaqahFile = File(dataDir, "v4_sadaqah_log.json")
    private val zakatSettingsFile = File(dataDir, "v4_zakat_settings.json")
    private val smartNotifFile = File(dataDir, "v4_smart_notifications.json")
    private val aiConfigFile = File(dataDir, "v4_ai_config.json")

    // ---------------- Daily 5-Prayer Check-in ----------------

    fun loadPrayerCheckIns(): Map<String, Set<String>> {
        if (!prayerCheckInsFile.exists()) return emptyMap()
        return try {
            val obj = JSONObject(prayerCheckInsFile.readText())
            val out = mutableMapOf<String, Set<String>>()
            obj.keys().forEach { dateKey ->
                val arr = obj.optJSONArray(dateKey) ?: return@forEach
                val set = mutableSetOf<String>()
                for (i in 0 until arr.length()) {
                    arr.optString(i).takeIf { it.isNotBlank() }?.let(set::add)
                }
                out[dateKey] = set
            }
            out
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun savePrayerCheckIns(map: Map<String, Set<String>>) {
        try {
            val obj = JSONObject()
            map.entries.sortedByDescending { it.key }.take(90).forEach { (dateKey, set) ->
                obj.put(dateKey, JSONArray().apply { set.forEach { put(it) } })
            }
            writeAtomic(prayerCheckInsFile, obj.toString())
        } catch (_: Exception) {
        }
    }

    // ---------------- Hadith Favorites ----------------

    fun loadHadithFavorites(): Set<String> {
        if (!hadithFavoritesFile.exists()) return emptySet()
        return try {
            val arr = JSONArray(hadithFavoritesFile.readText())
            buildSet {
                for (i in 0 until arr.length()) {
                    arr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                }
            }
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun saveHadithFavorites(ids: Set<String>) {
        try {
            val arr = JSONArray().apply { ids.forEach { put(it) } }
            writeAtomic(hadithFavoritesFile, arr.toString())
        } catch (_: Exception) {
        }
    }

    // ---------------- Islamic Library Progress ----------------

    fun loadLibraryProgress(): LibraryProgressState {
        if (!libraryProgressFile.exists()) return LibraryProgressState()
        return try {
            val obj = JSONObject(libraryProgressFile.readText())
            val readArr = obj.optJSONArray("read") ?: JSONArray()
            val favArr = obj.optJSONArray("bookmarked") ?: JSONArray()
            val readSet = buildSet {
                for (i in 0 until readArr.length()) readArr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
            }
            val favSet = buildSet {
                for (i in 0 until favArr.length()) favArr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
            }
            LibraryProgressState(readArticleIds = readSet, bookmarkedArticleIds = favSet)
        } catch (_: Exception) {
            LibraryProgressState()
        }
    }

    fun saveLibraryProgress(state: LibraryProgressState) {
        try {
            val obj = JSONObject().apply {
                put("read", JSONArray().apply { state.readArticleIds.forEach { put(it) } })
                put("bookmarked", JSONArray().apply { state.bookmarkedArticleIds.forEach { put(it) } })
            }
            writeAtomic(libraryProgressFile, obj.toString())
        } catch (_: Exception) {
        }
    }

    // ---------------- Noorix Academy Progress & Certificates ----------------

    fun loadAcademyProgress(): AcademyProgressState {
        if (!academyProgressFile.exists()) return AcademyProgressState()
        return try {
            val obj = JSONObject(academyProgressFile.readText())
            val completedArr = obj.optJSONArray("completed") ?: JSONArray()
            val completed = buildSet {
                for (i in 0 until completedArr.length()) {
                    completedArr.optString(i).takeIf { it.isNotBlank() }?.let(::add)
                }
            }
            val scoresObj = obj.optJSONObject("scores") ?: JSONObject()
            val scores = mutableMapOf<String, Int>()
            scoresObj.keys().forEach { k -> scores[k] = scoresObj.optInt(k, 0) }
            val certArr = obj.optJSONArray("certificates") ?: JSONArray()
            val certs = buildList {
                for (i in 0 until certArr.length()) {
                    val c = certArr.optJSONObject(i) ?: continue
                    add(
                        AcademyCertificate(
                            id = c.optString("id"),
                            courseId = c.optString("courseId"),
                            courseTitleAr = c.optString("courseTitleAr"),
                            courseTitleEn = c.optString("courseTitleEn"),
                            learnerName = c.optString("learnerName"),
                            scorePct = c.optInt("scorePct", 100),
                            issuedDateKey = c.optString("issuedDateKey"),
                            issuedTimestampMillis = c.optLong("issuedTimestampMillis", 0L)
                        )
                    )
                }
            }
            AcademyProgressState(completedLessonIds = completed, lessonQuizScores = scores, certificates = certs)
        } catch (_: Exception) {
            AcademyProgressState()
        }
    }

    fun saveAcademyProgress(state: AcademyProgressState) {
        try {
            val scoresObj = JSONObject().apply {
                state.lessonQuizScores.forEach { (k, v) -> put(k, v) }
            }
            val certArr = JSONArray().apply {
                state.certificates.forEach { cert ->
                    put(
                        JSONObject().apply {
                            put("id", cert.id)
                            put("courseId", cert.courseId)
                            put("courseTitleAr", cert.courseTitleAr)
                            put("courseTitleEn", cert.courseTitleEn)
                            put("learnerName", cert.learnerName)
                            put("scorePct", cert.scorePct)
                            put("issuedDateKey", cert.issuedDateKey)
                            put("issuedTimestampMillis", cert.issuedTimestampMillis)
                        }
                    )
                }
            }
            val obj = JSONObject().apply {
                put("completed", JSONArray().apply { state.completedLessonIds.forEach { put(it) } })
                put("scores", scoresObj)
                put("certificates", certArr)
            }
            writeAtomic(academyProgressFile, obj.toString())
        } catch (_: Exception) {
        }
    }

    // ---------------- Sadaqah & Zakat ----------------

    fun loadSadaqahEntries(): List<SadaqahLogEntry> {
        if (!sadaqahFile.exists()) return emptyList()
        return try {
            val arr = JSONArray(sadaqahFile.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        SadaqahLogEntry(
                            id = o.optString("id"),
                            amount = o.optDouble("amount", 0.0),
                            currency = o.optString("currency", "EGP"),
                            category = o.optString("category", "General"),
                            dateKey = o.optString("dateKey"),
                            note = o.optString("note", ""),
                            timestampMillis = o.optLong("timestampMillis", 0L)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveSadaqahEntries(entries: List<SadaqahLogEntry>) {
        try {
            val arr = JSONArray().apply {
                entries.take(200).forEach { e ->
                    put(
                        JSONObject().apply {
                            put("id", e.id)
                            put("amount", e.amount)
                            put("currency", e.currency)
                            put("category", e.category)
                            put("dateKey", e.dateKey)
                            put("note", e.note)
                            put("timestampMillis", e.timestampMillis)
                        }
                    )
                }
            }
            writeAtomic(sadaqahFile, arr.toString())
        } catch (_: Exception) {
        }
    }

    fun loadZakatSettings(): ZakatSettings {
        if (!zakatSettingsFile.exists()) return ZakatSettings()
        return try {
            val o = JSONObject(zakatSettingsFile.readText())
            ZakatSettings(
                currency = o.optString("currency", "EGP"),
                goldPricePerGram = o.optDouble("goldPricePerGram", 3900.0),
                silverPricePerGram = o.optDouble("silverPricePerGram", 52.0)
            )
        } catch (_: Exception) {
            ZakatSettings()
        }
    }

    fun saveZakatSettings(settings: ZakatSettings) {
        try {
            val o = JSONObject().apply {
                put("currency", settings.currency)
                put("goldPricePerGram", settings.goldPricePerGram)
                put("silverPricePerGram", settings.silverPricePerGram)
            }
            writeAtomic(zakatSettingsFile, o.toString())
        } catch (_: Exception) {
        }
    }

    // ---------------- Smart Notifications & DND ----------------

    fun loadSmartNotificationSettings(): SmartNotificationSettings {
        if (!smartNotifFile.exists()) return SmartNotificationSettings()
        return try {
            val o = JSONObject(smartNotifFile.readText())
            SmartNotificationSettings(
                prayerEnabled = o.optBoolean("prayerEnabled", true),
                adhkarEnabled = o.optBoolean("adhkarEnabled", true),
                quranReminderEnabled = o.optBoolean("quranReminderEnabled", true),
                fastingReminderEnabled = o.optBoolean("fastingReminderEnabled", true),
                eventsReminderEnabled = o.optBoolean("eventsReminderEnabled", true),
                dndEnabled = o.optBoolean("dndEnabled", false),
                dndStartHour = o.optInt("dndStartHour", 22).coerceIn(0, 23),
                dndEndHour = o.optInt("dndEndHour", 5).coerceIn(0, 23)
            )
        } catch (_: Exception) {
            SmartNotificationSettings()
        }
    }

    fun saveSmartNotificationSettings(settings: SmartNotificationSettings) {
        try {
            val o = JSONObject().apply {
                put("prayerEnabled", settings.prayerEnabled)
                put("adhkarEnabled", settings.adhkarEnabled)
                put("quranReminderEnabled", settings.quranReminderEnabled)
                put("fastingReminderEnabled", settings.fastingReminderEnabled)
                put("eventsReminderEnabled", settings.eventsReminderEnabled)
                put("dndEnabled", settings.dndEnabled)
                put("dndStartHour", settings.dndStartHour)
                put("dndEndHour", settings.dndEndHour)
            }
            writeAtomic(smartNotifFile, o.toString())
        } catch (_: Exception) {
        }
    }

    // ---------------- AI Model Selection & Telemetry ----------------

    fun loadSelectedAiModel(): String {
        if (!aiConfigFile.exists()) return "gemini-4-hydrogen"
        return try {
            val raw = JSONObject(aiConfigFile.readText()).optString("selectedModel", "gemini-4-hydrogen")
            when (raw) {
                "gemini-3.5-flash-lite", "gemini-3.8-flash", "gemini-4-hydrogen" -> raw
                else -> "gemini-4-hydrogen"
            }
        } catch (_: Exception) {
            "gemini-4-hydrogen"
        }
    }

    fun loadAiTelemetry(): AiTelemetryState {
        if (!aiConfigFile.exists()) return AiTelemetryState()
        return try {
            val o = JSONObject(aiConfigFile.readText())
            AiTelemetryState(
                totalRequests = o.optInt("totalRequests", 0),
                failedRequests = o.optInt("failedRequests", 0),
                lastLatencyMs = o.optLong("lastLatencyMs", 0L),
                avgLatencyMs = o.optLong("avgLatencyMs", 0L)
            )
        } catch (_: Exception) {
            AiTelemetryState()
        }
    }

    fun saveAiModelAndTelemetry(model: String, telemetry: AiTelemetryState) {
        try {
            val o = JSONObject().apply {
                put("selectedModel", model)
                put("totalRequests", telemetry.totalRequests)
                put("failedRequests", telemetry.failedRequests)
                put("lastLatencyMs", telemetry.lastLatencyMs)
                put("avgLatencyMs", telemetry.avgLatencyMs)
            }
            writeAtomic(aiConfigFile, o.toString())
        } catch (_: Exception) {
        }
    }

    // ---------------- Export Backup & Clear ----------------

    fun exportBackupJson(
        displayName: String,
        khatmahPct: Int,
        totalXp: Int,
        streakDays: Int
    ): String {
        val checkIns = loadPrayerCheckIns()
        val hadithFavs = loadHadithFavorites()
        val lib = loadLibraryProgress()
        val academy = loadAcademyProgress()
        val sadaqah = loadSadaqahEntries()
        val zakat = loadZakatSettings()
        val notif = loadSmartNotificationSettings()
        val telemetry = loadAiTelemetry()

        val root = JSONObject().apply {
            put("app", "Noorix")
            put("version", "4.0")
            put("exportedAtMillis", System.currentTimeMillis())
            put(
                "summary",
                JSONObject().apply {
                    put("displayName", displayName)
                    put("khatmahPct", khatmahPct)
                    put("totalXp", totalXp)
                    put("streakDays", streakDays)
                }
            )
            put("prayerCheckInsCount", checkIns.size)
            put("hadithFavorites", JSONArray().apply { hadithFavs.forEach { put(it) } })
            put("libraryReadCount", lib.readArticleIds.size)
            put("academyCompletedLessons", academy.completedLessonIds.size)
            put("academyCertificatesCount", academy.certificates.size)
            put("sadaqahEntriesCount", sadaqah.size)
            put("sadaqahEntries", JSONArray().apply {
                sadaqah.forEach { entry ->
                    put(JSONObject().apply {
                        put("id", entry.id)
                        put("amount", entry.amount)
                        put("currency", entry.currency)
                        put("category", entry.category)
                        put("note", entry.note)
                        put("dateKey", entry.dateKey)
                    })
                }
            })
            put("zakatCurrency", zakat.currency)
            put("dndEnabled", notif.dndEnabled)
            put("aiModel", loadSelectedAiModel())
            put("aiTotalRequests", telemetry.totalRequests)
        }
        return root.toString(2)
    }

    fun clearAllV4LocalData() {
        listOf(
            prayerCheckInsFile,
            hadithFavoritesFile,
            libraryProgressFile,
            academyProgressFile,
            sadaqahFile,
            zakatSettingsFile,
            smartNotifFile,
            aiConfigFile
        ).forEach { file ->
            try {
                if (file.exists()) file.delete()
            } catch (_: Exception) {
            }
        }
    }

    private fun writeAtomic(target: File, content: String) {
        val temp = File(dataDir, "${target.name}.tmp")
        temp.writeText(content)
        if (!temp.renameTo(target)) {
            target.writeText(content)
            temp.delete()
        }
    }
}
