package com.example.data.repository

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Source of the Uthmani Quran text used on the mushaf page.
 * The text is fetched once per surah from quran.com API v4 and cached on disk, so the
 * reader shows byte-identical mushaf text afterwards without hitting the network again.
 */
object UthmaniTextStore {
    private const val TAG = "UthmaniTextStore"
    private const val BASE_URL = "https://api.quran.com/api/v4/quran/verses/uthmani"

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun getSurahText(context: Context, surahNumber: Int): Map<Int, String> =
        withContext(Dispatchers.IO) {
            val dir = File(context.filesDir, "quran_uthmani_v4").apply { if (!exists()) mkdirs() }
            val file = File(dir, "surah_$surahNumber.json")
            if (file.exists() && file.length() > 0L) {
                parse(file.readText()).takeIf { it.isNotEmpty() }?.let { return@withContext it }
            }
            try {
                val request = Request.Builder().url("$BASE_URL?chapter_number=$surahNumber").build()
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (!response.isSuccessful || body.isBlank()) return@withContext emptyMap()
                    val parsed = parse(body)
                    if (parsed.isNotEmpty()) {
                        try {
                            file.writeText(body)
                        } catch (e: Exception) {
                            Log.w(TAG, "could not cache surah $surahNumber", e)
                        }
                    }
                    parsed
                }
            } catch (e: Exception) {
                Log.w(TAG, "fetch failed for surah $surahNumber", e)
                emptyMap()
            }
        }

    private fun parse(body: String): Map<Int, String> = try {
        val verses = JSONObject(body).optJSONArray("verses") ?: return emptyMap()
        val result = LinkedHashMap<Int, String>()
        for (i in 0 until verses.length()) {
            val verse = verses.optJSONObject(i) ?: continue
            val key = verse.optString("verse_key")
            val ayah = key.substringAfter(':', "").toIntOrNull() ?: continue
            val text = verse.optString("text_uthmani")
            if (text.isNotBlank()) result[ayah] = text
        }
        result
    } catch (e: Exception) {
        Log.w(TAG, "could not parse uthmani response", e)
        emptyMap()
    }
}
