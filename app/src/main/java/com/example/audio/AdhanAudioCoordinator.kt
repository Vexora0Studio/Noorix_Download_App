package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build

/**
 * Coordinates single-active audio playback across foreground Quran/Preview players and the
 * background Adhan ForegroundService, and manages Android AudioFocus + call interruption callbacks.
 */
object AdhanAudioCoordinator {
    private val lock = Any()
    private var stopForegroundPlayersCallback: (() -> Unit)? = null
    private var stopBackgroundAdhanCallback: ((Context?) -> Unit)? = null

    fun registerForegroundStopper(stopper: () -> Unit) {
        synchronized(lock) {
            stopForegroundPlayersCallback = stopper
        }
    }

    fun registerBackgroundStopper(stopper: (Context?) -> Unit) {
        synchronized(lock) {
            stopBackgroundAdhanCallback = stopper
        }
    }

    fun onForegroundPlaybackStarting(context: Context?) {
        val cb = synchronized(lock) { stopBackgroundAdhanCallback }
        try {
            cb?.invoke(context)
        } catch (_: Exception) {
        }
    }

    fun onBackgroundAdhanStarting() {
        val cb = synchronized(lock) { stopForegroundPlayersCallback }
        try {
            cb?.invoke()
        } catch (_: Exception) {
        }
    }
}

class AudioFocusController(
    context: Context,
    private val usage: Int,
    private val onFocusLostPermanent: () -> Unit,
    private val onFocusLostTransient: () -> Unit,
    private val onDuckRequested: (ducked: Boolean) -> Unit
) {
    private val audioManager = context.applicationContext
        .getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private var focusRequest: AudioFocusRequest? = null
    private var hasFocus = false

    val focusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                hasFocus = false
                onFocusLostPermanent()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                // Triggered by phone calls, voice navigation, etc.
                onFocusLostTransient()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                onDuckRequested(true)
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                hasFocus = true
                onDuckRequested(false)
            }
        }
    }

    fun requestTransientFocus(): Boolean {
        val am = audioManager ?: return true
        return try {
            val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attrs = AudioAttributes.Builder()
                    .setUsage(usage)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                    .setAudioAttributes(attrs)
                    .setWillPauseWhenDucked(true)
                    .setOnAudioFocusChangeListener(focusChangeListener)
                    .build()
                focusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    focusChangeListener,
                    if (usage == AudioAttributes.USAGE_ALARM) AudioManager.STREAM_ALARM else AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
                )
            }
            hasFocus = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            hasFocus
        } catch (_: Exception) {
            true
        }
    }

    fun abandonFocus() {
        val am = audioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(focusChangeListener)
            }
        } catch (_: Exception) {
        } finally {
            hasFocus = false
            focusRequest = null
        }
    }
}
