package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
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
    val currentPositionMs: Int = 0,
    val durationMs: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val errorMessage: String? = null
)

class AdhanAndQuranAudioPlayer(private val appContext: Context? = null) {

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private val playerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var positionJob: Job? = null

    private var mediaPlayer: MediaPlayer? = null
    private var playbackGeneration: Long = 0L
    private var onTrackCompleted: (() -> Unit)? = null
    private var audioFocusController: AudioFocusController? = null
    private var currentVolume: Float = 0.85f
    private var currentMuted: Boolean = false
    private var currentSpeed: Float = 1.0f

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
        fallbackUrls: List<String> = emptyList(),
        errorMessageOverride: String? = null,
        onPrepared: (() -> Unit)? = null,
        onCompleted: (() -> Unit)? = null
    ) {
        // Ensure background Adhan FGS stops cleanly before foreground Quran or voice preview plays
        AdhanAudioCoordinator.onForegroundPlaybackStarting(appContext)

        val generation = ++playbackGeneration
        val useLocal = localFile != null && localFile.exists() && localFile.length() > 10_000L
        val adhanChimeFallback = if (!useLocal && kind == AudioSourceKind.ADHAN && appContext != null) {
            // Guaranteed built-in chime fallback if streaming fails offline
            OfflineChimeAudioProvider.ensureShortChimeFile(appContext).absolutePath
        } else {
            null
        }

        val candidates = buildList {
            if (useLocal) {
                add(localFile!!.absolutePath)
            }
            if (url.isNotBlank()) {
                add(url)
            }
            addAll(fallbackUrls.filter { it.isNotBlank() })
            if (!adhanChimeFallback.isNullOrBlank()) {
                add(adhanChimeFallback)
            }
        }.distinct()

        val primarySource = candidates.firstOrNull()
        if (primarySource == null) {
            showError(
                kind = kind,
                title = title,
                subtitle = subtitle,
                message = errorMessageOverride ?: "Audio playback unavailable."
            )
            return
        }

        startMediaPlayer(
            dataSource = primarySource,
            fallbackQueue = candidates.drop(1),
            kind = kind,
            title = title,
            subtitle = subtitle,
            volume = volume,
            isMuted = isMuted,
            repeat = repeat,
            errorMessageOverride = errorMessageOverride,
            generation = generation,
            onPrepared = onPrepared,
            onCompleted = onCompleted
        )
    }

    fun showError(
        kind: AudioSourceKind,
        title: String,
        subtitle: String,
        message: String
    ) {
        playbackGeneration++
        stopAudioInternal()
        _state.value = _state.value.copy(
            kind = kind,
            title = title,
            subtitle = subtitle,
            isPreparing = false,
            isPlaying = false,
            currentPositionMs = 0,
            durationMs = 0,
            errorMessage = message
        )
    }

    private fun startMediaPlayer(
        dataSource: String,
        fallbackQueue: List<String>,
        kind: AudioSourceKind,
        title: String,
        subtitle: String,
        volume: Float,
        isMuted: Boolean,
        repeat: Boolean,
        errorMessageOverride: String?,
        generation: Long,
        onPrepared: (() -> Unit)?,
        onCompleted: (() -> Unit)?
    ) {
        if (generation != playbackGeneration) return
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
            currentPositionMs = 0,
            durationMs = 0,
            playbackSpeed = currentSpeed,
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
                    if (generation != playbackGeneration) return@setOnPreparedListener
                    applyPlaybackSpeedSafely(mp, currentSpeed)
                    mp.start()
                    val (pos, dur) = readPlayerClock(mp)
                    _state.value = _state.value.copy(
                        isPreparing = false,
                        isPlaying = true,
                        currentPositionMs = pos,
                        durationMs = dur,
                        playbackSpeed = currentSpeed,
                        errorMessage = null
                    )
                    startPositionTicker()
                    onPrepared?.invoke()
                }

                setOnCompletionListener {
                    if (generation != playbackGeneration) return@setOnCompletionListener
                    if (!_state.value.isRepeatEnabled) {
                        positionJob?.cancel()
                        audioFocusController?.abandonFocus()
                        val dur = _state.value.durationMs.coerceAtLeast(0)
                        _state.value = _state.value.copy(
                            isPreparing = false,
                            isPlaying = false,
                            currentPositionMs = dur,
                            durationMs = dur
                        )
                        onTrackCompleted?.invoke()
                    }
                }

                setOnErrorListener { _, what, extra ->
                    if (generation != playbackGeneration) return@setOnErrorListener true
                    Log.e(TAG, "MediaPlayer error what=$what extra=$extra for $dataSource")
                    val nextSource = fallbackQueue.firstOrNull { it.isNotBlank() && it != dataSource }
                    if (nextSource != null) {
                        val nextIndex = fallbackQueue.indexOf(nextSource)
                        val remaining = fallbackQueue.drop(nextIndex + 1)
                        Log.i(TAG, "Retrying with fallback source: $nextSource")
                        startMediaPlayer(
                            dataSource = nextSource,
                            fallbackQueue = remaining,
                            kind = kind,
                            title = title,
                            subtitle = subtitle,
                            volume = currentVolume,
                            isMuted = isMuted,
                            repeat = repeat,
                            errorMessageOverride = errorMessageOverride,
                            generation = generation,
                            onPrepared = onPrepared,
                            onCompleted = onCompleted
                        )
                    } else {
                        _state.value = _state.value.copy(
                            isPreparing = false,
                            isPlaying = false,
                            errorMessage = errorMessageOverride
                                ?: "تعذر تشغيل الصوت. يرجى التحقق من الاتصال بالإنترنت أو إعادة تحميل ملف الصوت."
                        )
                        stopAudioInternal()
                    }
                    true
                }

                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            if (generation != playbackGeneration) return
            Log.e(TAG, "Failed to initialize MediaPlayer", e)
            val nextSource = fallbackQueue.firstOrNull { it.isNotBlank() && it != dataSource }
            if (nextSource != null) {
                val nextIndex = fallbackQueue.indexOf(nextSource)
                val remaining = fallbackQueue.drop(nextIndex + 1)
                Log.i(TAG, "Retrying after init failure with fallback source: $nextSource")
                startMediaPlayer(
                    dataSource = nextSource,
                    fallbackQueue = remaining,
                    kind = kind,
                    title = title,
                    subtitle = subtitle,
                    volume = currentVolume,
                    isMuted = isMuted,
                    repeat = repeat,
                    errorMessageOverride = errorMessageOverride,
                    generation = generation,
                    onPrepared = onPrepared,
                    onCompleted = onCompleted
                )
            } else {
                _state.value = _state.value.copy(
                    isPreparing = false,
                    isPlaying = false,
                    errorMessage = errorMessageOverride ?: e.localizedMessage ?: "Audio playback failed."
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
                positionJob?.cancel()
                val (pos, dur) = readPlayerClock(player)
                _state.value = _state.value.copy(
                    isPlaying = false,
                    currentPositionMs = pos,
                    durationMs = dur
                )
            } else {
                audioFocusController?.requestTransientFocus()
                applyPlaybackSpeedSafely(player, currentSpeed)
                player.start()
                _state.value = _state.value.copy(isPlaying = true)
                startPositionTicker()
            }
        } catch (e: Exception) {
            Log.e(TAG, "togglePlayPause failed", e)
        }
    }

    fun seekTo(positionMs: Int) {
        val player = mediaPlayer ?: return
        try {
            val (_, dur) = readPlayerClock(player)
            val clamped = positionMs.coerceIn(0, dur)
            player.seekTo(clamped)
            _state.value = _state.value.copy(currentPositionMs = clamped, durationMs = dur)
        } catch (e: Exception) {
            Log.w(TAG, "seekTo failed", e)
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        currentSpeed = clamped
        _state.value = _state.value.copy(playbackSpeed = clamped)
        val player = mediaPlayer ?: return
        applyPlaybackSpeedSafely(player, clamped)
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
        playbackGeneration++
        stopAudioInternal()
        _state.value = _state.value.copy(
            kind = AudioSourceKind.NONE,
            title = "",
            subtitle = "",
            isPreparing = false,
            isPlaying = false,
            currentPositionMs = 0,
            durationMs = 0,
            errorMessage = null
        )
    }

    fun clearError() {
        _state.value = _state.value.copy(errorMessage = null)
    }

    private fun startPositionTicker() {
        positionJob?.cancel()
        positionJob = playerScope.launch {
            while (isActive) {
                val mp = mediaPlayer ?: break
                try {
                    if (mp === mediaPlayer && mp.isPlaying) {
                        val (pos, dur) = readPlayerClock(mp)
                        _state.value = _state.value.copy(
                            currentPositionMs = pos,
                            durationMs = dur
                        )
                    } else {
                        break
                    }
                } catch (_: Exception) {
                    break
                }
                delay(250L)
            }
        }
    }

    private fun readPlayerClock(mp: MediaPlayer): Pair<Int, Int> {
        val rawDur = try {
            mp.duration.coerceAtLeast(0)
        } catch (_: Exception) {
            _state.value.durationMs.coerceAtLeast(0)
        }
        val rawPos = try {
            mp.currentPosition.coerceAtLeast(0)
        } catch (_: Exception) {
            _state.value.currentPositionMs.coerceAtLeast(0)
        }
        val clampedPos = rawPos.coerceIn(0, rawDur)
        return clampedPos to rawDur
    }

    private fun applyPlaybackSpeedSafely(mp: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val wasPlaying = mp.isPlaying
                val params = (try { mp.playbackParams } catch (_: Exception) { PlaybackParams() })
                    .setSpeed(speed)
                mp.playbackParams = params
                if (!wasPlaying && mp.isPlaying) {
                    mp.pause()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Playback speed $speed unsupported on this stream/device", e)
            }
        }
    }

    private fun stopAudioInternal() {
        positionJob?.cancel()
        positionJob = null
        releasePlayer()
        audioFocusController?.abandonFocus()
        audioFocusController = null
    }

    private fun releasePlayer() {
        positionJob?.cancel()
        positionJob = null
        val oldPlayer = mediaPlayer
        mediaPlayer = null
        if (oldPlayer != null) {
            try {
                oldPlayer.setOnPreparedListener(null)
                oldPlayer.setOnCompletionListener(null)
                oldPlayer.setOnErrorListener(null)
            } catch (_: Exception) {
            }
            try {
                oldPlayer.stop()
            } catch (_: Exception) {
            }
            try {
                oldPlayer.release()
            } catch (_: Exception) {
            }
        }
    }
}

