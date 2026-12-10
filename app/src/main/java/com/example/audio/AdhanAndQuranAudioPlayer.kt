package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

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

class AdhanAndQuranAudioPlayer(private val appContext: Context? = null) {

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var onTrackCompleted: (() -> Unit)? = null
    private var audioFocusController: AudioFocusController? = null
    private var currentVolume: Float = 0.85f
    private var currentMuted: Boolean = false

    init {
        AdhanAudioCoordinator.registerForegroundStopper {
            stop()
        }
    }

    fun playUrl(
        url: String,
        kind: AudioSourceKind,
        title: String,
        subtitle: String,
        volume: Float = _state.value.volume,
        isMuted: Boolean = _state.value.isMuted,
        repeat: Boolean = _state.value.isRepeatEnabled,
        localFile: File? = null,
        onCompleted: (() -> Unit)? = null
    ) {
        // Ensure background Adhan FGS stops cleanly before foreground Quran or voice preview plays
        AdhanAudioCoordinator.onForegroundPlaybackStarting(appContext)

        val useLocal = localFile != null && localFile.exists() && localFile.length() > 10_000L
        val resolvedFallback = when {
            useLocal -> url
            kind == AudioSourceKind.ADHAN && appContext != null -> {
                // Guaranteed built-in chime fallback if streaming fails offline
                OfflineChimeAudioProvider.ensureShortChimeFile(appContext).absolutePath
            }
            else -> null
        }

        startMediaPlayer(
            dataSource = if (useLocal) localFile!!.absolutePath else url,
            fallbackUrl = resolvedFallback,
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
        currentVolume = volume.coerceIn(0f, 1f)
        currentMuted = isMuted

        if (appContext != null) {
            val usage = if (kind == AudioSourceKind.ADHAN) {
                AudioAttributes.USAGE_ALARM
            } else {
                AudioAttributes.USAGE_MEDIA
            }
            audioFocusController?.abandonFocus()
            audioFocusController = AudioFocusController(
                context = appContext,
                usage = usage,
                onFocusLostPermanent = { stop() },
                onFocusLostTransient = {
                    try {
                        if (mediaPlayer?.isPlaying == true) {
                            mediaPlayer?.pause()
                            _state.value = _state.value.copy(isPlaying = false)
                        }
                    } catch (_: Exception) {
                    }
                },
                onDuckRequested = { duck ->
                    val effective = when {
                        currentMuted -> 0f
                        duck -> currentVolume * 0.25f
                        else -> currentVolume
                    }
                    try {
                        mediaPlayer?.setVolume(effective, effective)
                    } catch (_: Exception) {
                    }
                }
            ).also { it.requestTransientFocus() }
        }

        _state.value = _state.value.copy(
            kind = kind,
            title = title,
            subtitle = subtitle,
            isPreparing = true,
            isPlaying = false,
            isRepeatEnabled = repeat,
            volume = currentVolume,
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
                val effectiveVol = if (isMuted) 0f else currentVolume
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
                        audioFocusController?.abandonFocus()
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
                        Log.i(TAG, "Retrying with fallback source: $fallbackUrl")
                        startMediaPlayer(
                            dataSource = fallbackUrl,
                            fallbackUrl = null,
                            kind = kind,
                            title = title,
                            subtitle = subtitle,
                            volume = currentVolume,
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
                        stopAudioInternal()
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
                    volume = currentVolume,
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
                stopAudioInternal()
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
                audioFocusController?.requestTransientFocus()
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
        currentVolume = clamped
        currentMuted = isMuted
        _state.value = _state.value.copy(volume = clamped, isMuted = isMuted)
        val effective = if (isMuted) 0f else clamped
        try {
            mediaPlayer?.setVolume(effective, effective)
        } catch (_: Exception) {
        }
    }

    fun stop() {
        stopAudioInternal()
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

    private fun stopAudioInternal() {
        releasePlayer()
        audioFocusController?.abandonFocus()
        audioFocusController = null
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
