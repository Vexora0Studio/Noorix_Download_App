package com.example.ui.theme

import android.content.Context
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Amiri Quran, downloaded once and cached, then used for the mushaf text.
 * Amiri Quran carries the full set of Quranic annotation marks, which the bundled
 * subset fonts do not, so the ayah markers and sajdah signs draw as in the mushaf.
 */
object UthmaniFont {
    private const val FILE_NAME = "AmiriQuran-Regular.ttf"
    private const val FONT_URL =
        "https://raw.githubusercontent.com/google/fonts/main/ofl/amiriquran/AmiriQuran-Regular.ttf"
    private const val MIN_BYTES = 100_000L

    var family: FontFamily? by mutableStateOf(null)
        private set

    private fun fontFile(context: Context): File =
        File(File(context.filesDir, "fonts").apply { if (!exists()) mkdirs() }, FILE_NAME)

    suspend fun load(context: Context): FontFamily? {
        family?.let { return it }
        val file = fontFile(context)
        if (!file.exists() || file.length() < MIN_BYTES) {
            withContext(Dispatchers.IO) { download(file) }
        }
        if (!file.exists() || file.length() < MIN_BYTES) return null
        val loaded = withContext(Dispatchers.IO) {
            runCatching { FontFamily(Typeface.createFromFile(file)) }.getOrNull()
        }
        if (loaded != null) family = loaded
        return loaded
    }

    private fun download(target: File) {
        try {
            val connection = (URL(FONT_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 30_000
                instanceFollowRedirects = true
            }
            connection.inputStream.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
            connection.disconnect()
        } catch (_: Exception) {
        }
    }
}

@Composable
fun rememberUthmaniFamily(fallback: FontFamily): FontFamily {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        if (UthmaniFont.family == null) UthmaniFont.load(context)
    }
    return UthmaniFont.family ?: fallback
}
