package com.example.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import java.io.File

private const val TAG = "BgAdhanController"

object BackgroundAdhanController {
    private val lock = Any()
    private var mediaPlayer: MediaPlayer? = null
    private var lastTriggerKey: String? = null

    fun playLocalIfReady(
        context: Context,
        voiceId: String,
        volume: Float,
        isMuted: Boolean,
        triggerKey: String,
        onCompleted: (() -> Unit)? = null
    ): Boolean {
        if (isMuted) return false
        val file = resolveVerifiedLocalFile(context, voiceId) ?: return false

        synchronized(lock) {
            if (lastTriggerKey == triggerKey && mediaPlayer?.isPlaying == true) {
                return true
            }
            lastTriggerKey = triggerKey
            releaseInternal()

            return try {
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    setDataSource(file.absolutePath)
                    val vol = volume.coerceIn(0f, 1f)
                    setVolume(vol, vol)
                    setOnPreparedListener { it.start() }
                    setOnCompletionListener {
                        synchronized(lock) { releaseInternal() }
                        onCompleted?.invoke()
                    }
                    setOnErrorListener { _, what, extra ->
                        Log.e(TAG, "Background MediaPlayer error what=$what extra=$extra")
                        synchronized(lock) { releaseInternal() }
                        true
                    }
                    prepareAsync()
                }
                mediaPlayer = player
                true
            } catch (e: Exception) {
                Log.e(TAG, "Failed playing offline background Adhan", e)
                releaseInternal()
                false
            }
        }
    }

    fun stop() {
        synchronized(lock) {
            releaseInternal()
        }
    }

    fun resolveVerifiedLocalFile(context: Context, voiceId: String): File? {
        val primary = File(File(context.filesDir, "noorix_offline_v1/adhan_audio"), "adhan_$voiceId.mp3")
        if (primary.exists() && primary.length() > 15_000L) return primary
        val legacy = File(context.filesDir, "adhan_cache_$voiceId.mp3")
        if (legacy.exists() && legacy.length() > 15_000L) return legacy
        return null
    }

    private fun releaseInternal() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}
