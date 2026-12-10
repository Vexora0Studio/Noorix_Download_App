package com.example.notifications

import android.content.Context
import com.example.audio.OfflineChimeAudioProvider
import java.io.File

object BackgroundAdhanController {

    fun stop(context: Context? = null) {
        if (context != null) {
            AdhanPlaybackService.stopAdhan(context)
        }
    }

    fun resolveVerifiedLocalFile(context: Context, voiceId: String): File? {
        val primary = File(File(context.filesDir, "noorix_offline_v1/adhan_audio"), "adhan_$voiceId.mp3")
        if (primary.exists() && primary.length() > 15_000L && !looksLikeHtmlOrJson(primary)) {
            return primary
        }
        val legacy = File(context.filesDir, "adhan_cache_$voiceId.mp3")
        if (legacy.exists() && legacy.length() > 15_000L && !looksLikeHtmlOrJson(legacy)) {
            return legacy
        }
        return null
    }

    fun ensureFallbackAudioReady(context: Context): File {
        return OfflineChimeAudioProvider.ensureShortChimeFile(context)
    }

    private fun looksLikeHtmlOrJson(file: File): Boolean {
        return try {
            val bytes = ByteArray(16)
            file.inputStream().use { it.read(bytes) }
            val text = String(bytes).trimStart()
            text.startsWith("<") || text.startsWith("{")
        } catch (_: Exception) {
            true
        }
    }
}
