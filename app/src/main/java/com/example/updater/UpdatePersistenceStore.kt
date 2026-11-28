package com.example.updater

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Persists updater settings and recent update operation history separately from user worship/Quran DataStore
 * so updating or clearing updater state never affects user progress, bookmarks, tasks, or AI chat history.
 */
class UpdatePersistenceStore(context: Context) {

    private val stateFile = File(context.filesDir, "noorix_updater_state.json")

    @Synchronized
    fun load(): UpdateSettingsSnapshot {
        if (!stateFile.exists()) return UpdateSettingsSnapshot()
        return try {
            val obj = JSONObject(stateFile.readText())
            val historyArr = obj.optJSONArray("history") ?: JSONArray()
            val history = buildList {
                for (i in 0 until historyArr.length()) {
                    val item = historyArr.optJSONObject(i) ?: continue
                    add(
                        UpdateHistoryEntry(
                            id = item.optString("id"),
                            timestampMillis = item.optLong("timestampMillis", 0L),
                            actionType = item.optString("actionType"),
                            versionTag = item.optString("versionTag"),
                            success = item.optBoolean("success", false),
                            summaryAr = item.optString("summaryAr"),
                            summaryEn = item.optString("summaryEn")
                        )
                    )
                }
            }
            UpdateSettingsSnapshot(
                autoCheckEnabled = obj.optBoolean("autoCheckEnabled", true),
                autoDownloadEnabled = obj.optBoolean("autoDownloadEnabled", false),
                lastCheckedEpochMillis = obj.optLong("lastCheckedEpochMillis", 0L),
                ignoredVersionTag = obj.optString("ignoredVersionTag", ""),
                history = history
            )
        } catch (_: Exception) {
            UpdateSettingsSnapshot()
        }
    }

    @Synchronized
    fun save(snapshot: UpdateSettingsSnapshot) {
        val historyArr = JSONArray()
        snapshot.history.take(MAX_HISTORY_ITEMS).forEach { entry ->
            historyArr.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("timestampMillis", entry.timestampMillis)
                    put("actionType", entry.actionType)
                    put("versionTag", entry.versionTag)
                    put("success", entry.success)
                    put("summaryAr", entry.summaryAr)
                    put("summaryEn", entry.summaryEn)
                }
            )
        }
        val root = JSONObject().apply {
            put("autoCheckEnabled", snapshot.autoCheckEnabled)
            put("autoDownloadEnabled", snapshot.autoDownloadEnabled)
            put("lastCheckedEpochMillis", snapshot.lastCheckedEpochMillis)
            put("ignoredVersionTag", snapshot.ignoredVersionTag)
            put("history", historyArr)
        }
        val tmp = File(stateFile.parentFile, "noorix_updater_state.json.tmp")
        tmp.writeText(root.toString())
        if (stateFile.exists()) {
            stateFile.delete()
        }
        tmp.renameTo(stateFile)
    }

    @Synchronized
    fun appendHistory(entry: UpdateHistoryEntry): UpdateSettingsSnapshot {
        val current = load()
        val updated = current.copy(
            history = (listOf(entry) + current.history).take(MAX_HISTORY_ITEMS)
        )
        save(updated)
        return updated
    }

    companion object {
        private const val MAX_HISTORY_ITEMS = 25
    }
}
