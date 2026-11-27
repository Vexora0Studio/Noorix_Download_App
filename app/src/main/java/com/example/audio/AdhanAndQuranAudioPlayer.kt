package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "NoorixAudioPlayer"

enum class AudioSourceKind {
    NONE,
    QURAN,
    ADHAN
}

data class AudioPlaybackState(
    val kind: AudioSourceKind = AudioSourceKind.NONE,
    val title: String = "",
    val subtitle: String = "",
    val isPreparing: Boolean = false,
    val isPlaying: Boolean = false,
    val isRepeatEnabled: Boolean = false,
    val volume: Float = 0.85f,
    val isMuted: Boolean = false,
    val errorMessage: String? = null
)

class AdhanAndQuranAudioPlayer {

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var onTrackCompleted: (() -> Unit)? = null

    fun playUrl(
        url: String,
        kind: AudioSourceKind,
        title: String,
        subtitle: String,
        volume: Float = _state.value.volume,
        isMuted: Boolean = _state.value.isMuted,
        repeat: Boolean = _state.value.isRepeatEnabled,
        localFile: java.io.File? = null,
        onCompleted: (() -> Unit)? = null
    ) {
        val useLocal = localFile != null && localFile.exists() && localFile.length() > 10_000L
        startMediaPlayer(
            dataSource = if (useLocal) localFile!!.absolutePath else url,
            fallbackUrl = if (useLocal) url else null,
            kind = kind,
            title = title,
            subtitle = subtitle,
            volume = volume,
            isMuted = isMuted,
            repeat = repeat,
            onCompleted = onCompleted
        )
    }

    private fun startMediaPlayer(
        dataSource: String,
        fallbackUrl: String?,
        kind: AudioSourceKind,
        title: String,
        subtitle: String,
        volume: Float,
        isMuted: Boolean,
        repeat: Boolean,
        onCompleted: (() -> Unit)?
    ) {
        releasePlayer()
        onTrackCompleted = onCompleted

        _state.value = _state.value.copy(
            kind = kind,
            title = title,
            subtitle = subtitle,
            isPreparing = true,
            isPlaying = false,
            isRepeatEnabled = repeat,
            volume = volume.coerceIn(0f, 1f),
            isMuted = isMuted,
            errorMessage = null
        )

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(
                            if (kind == AudioSourceKind.ADHAN) {
                                AudioAttributes.USAGE_ALARM
                            } else {
                                AudioAttributes.USAGE_MEDIA
                            }
                        )
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(dataSource)
                val effectiveVol = if (isMuted) 0f else volume.coerceIn(0f, 1f)
                setVolume(effectiveVol, effectiveVol)
                isLooping = repeat

                setOnPreparedListener { mp ->
                    mp.start()
                    _state.value = _state.value.copy(
                        isPreparing = false,
                        isPlaying = true,
                        errorMessage = null
                    )
                }

                setOnCompletionListener {
                    if (!_state.value.isRepeatEnabled) {
                        _state.value = _state.value.copy(
                            isPreparing = false,
                            isPlaying = false
                        )
                        onTrackCompleted?.invoke()
                    }
                }

                setOnErrorListener { _, what, extra ->
                    Log.e(TAG, "MediaPlayer error what=$what extra=$extra for $dataSource")
                    if (!fallbackUrl.isNullOrBlank() && fallbackUrl != dataSource) {
                        Log.i(TAG, "Retrying with remote fallback URL: $fallbackUrl")
                        startMediaPlayer(
                            dataSource = fallbackUrl,
                            fallbackUrl = null,
                            kind = kind,
                            title = title,
                            subtitle = subtitle,
                            volume = volume,
                            isMuted = isMuted,
                            repeat = repeat,
                            onCompleted = onCompleted
                        )
                    } else {
                        _state.value = _state.value.copy(
                            isPreparing = false,
                            isPlaying = false,
                            errorMessage = "تعذر تشغيل الصوت. يرجى التحقق من الاتصال بالإنترنت أو إعادة تحميل ملف الأذان."
                        )
                        releasePlayer()
                    }
                    true
                }

                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize MediaPlayer", e)
            if (!fallbackUrl.isNullOrBlank() && fallbackUrl != dataSource) {
                startMediaPlayer(
                    dataSource = fallbackUrl,
                    fallbackUrl = null,
                    kind = kind,
                    title = title,
                    subtitle = subtitle,
                    volume = volume,
                    isMuted = isMuted,
                    repeat = repeat,
                    onCompleted = onCompleted
                )
            } else {
                _state.value = _state.value.copy(
                    isPreparing = false,
                    isPlaying = false,
                    errorMessage = e.localizedMessage ?: "Audio playback failed."
                )
                releasePlayer()
            }
        }
    }

    fun togglePlayPause() {
        val player = mediaPlayer ?: return
        try {
            if (player.isPlaying) {
                player.pause()
                _state.value = _state.value.copy(isPlaying = false)
            } else {
                player.start()
                _state.value = _state.value.copy(isPlaying = true)
            }
        } catch (e: Exception) {
            Log.e(TAG, "togglePlayPause failed", e)
        }
    }

    fun setRepeat(enabled: Boolean) {
        _state.value = _state.value.copy(isRepeatEnabled = enabled)
        try {
            mediaPlayer?.isLooping = enabled
        } catch (_: Exception) {
        }
    }

    fun updateVolume(volume: Float, isMuted: Boolean) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.value = _state.value.copy(volume = clamped, isMuted = isMuted)
        val effective = if (isMuted) 0f else clamped
        try {
            mediaPlayer?.setVolume(effective, effective)
        } catch (_: Exception) {
        }
    }

    fun stop() {
        releasePlayer()
        _state.value = _state.value.copy(
            kind = AudioSourceKind.NONE,
            title = "",
            subtitle = "",
            isPreparing = false,
            isPlaying = false,
            errorMessage = null
        )
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    private fun releasePlayer() {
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
