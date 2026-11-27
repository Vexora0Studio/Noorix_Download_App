package com.example.ai

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiTtsPlayer"
private const val TTS_MODEL_NAME = "gemini-3.8-flash-tts"

sealed interface TtsPlaybackState {
    data object Idle : TtsPlaybackState
    data class Loading(val label: String) : TtsPlaybackState
    data class Speaking(val label: String) : TtsPlaybackState
    data class Error(val message: String) : TtsPlaybackState
}

/**
 * Text-to-Speech engine powered by Firebase AI Logic (`gemini-3.8-flash-tts`).
 * Streams PCM audio bytes returned as InlineDataPart directly to an Android AudioTrack.
 */
class GeminiTtsPlayer {

    private val ttsModel by lazy {
        Firebase.ai.generativeModel(
            modelName = TTS_MODEL_NAME,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
            }
        )
    }

    private val _state = MutableStateFlow<TtsPlaybackState>(TtsPlaybackState.Idle)
    val state: StateFlow<TtsPlaybackState> = _state.asStateFlow()

    private var activeJob: Job? = null
    private var activeTrack: AudioTrack? = null

    fun speak(
        scope: CoroutineScope,
        label: String,
        textToSpeak: String,
        languageHint: String = "Arabic",
        onBeforeStart: () -> Unit = {}
    ) {
        stop()
        onBeforeStart()
        activeJob = scope.launch {
            _state.value = TtsPlaybackState.Loading(label)
            try {
                val prompt = buildString {
                    append("Read the following $languageHint Islamic text aloud clearly, calmly, and respectfully with accurate pronunciation. ")
                    append("Do not add extra commentary; speak only the text provided:\n\n")
                    append(textToSpeak)
                }

                var sampleRate = 24000
                var receivedAudioBytes = false

                withTimeout(60_000L) {
                    withContext(Dispatchers.IO) {
                        var track: AudioTrack? = null
                        try {
                            ttsModel.generateContentStream(prompt).collect { response ->
                                val parts = response.candidates.firstOrNull()?.content?.parts.orEmpty()
                                for (part in parts) {
                                    if (part is InlineDataPart) {
                                        val bytes = part.inlineData
                                        if (bytes.isEmpty()) continue
                                        val mimeRate = parseSampleRate(part.mimeType)
                                        if (mimeRate != null) {
                                            sampleRate = mimeRate
                                        }
                                        if (track == null) {
                                            track = createAudioTrack(sampleRate)
                                            activeTrack = track
                                            track?.play()
                                            _state.value = TtsPlaybackState.Speaking(label)
                                        }
                                        receivedAudioBytes = true
                                        track?.write(bytes, 0, bytes.size)
                                    }
                                }
                            }
                            track?.stop()
                        } finally {
                            try {
                                track?.release()
                            } catch (_: Exception) {
                            }
                            if (activeTrack === track) {
                                activeTrack = null
                            }
                        }
                    }
                }

                if (receivedAudioBytes) {
                    _state.value = TtsPlaybackState.Idle
                } else {
                    _state.value = TtsPlaybackState.Error("Gemini TTS returned no audio data.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini TTS timed out", e)
                _state.value = TtsPlaybackState.Error("Voice synthesis timed out. Please check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini TTS failed", e)
                _state.value = TtsPlaybackState.Error(
                    e.localizedMessage ?: "Unable to synthesize speech via Gemini TTS."
                )
            }
        }
    }

    fun stop() {
        activeJob?.cancel()
        activeJob = null
        try {
            activeTrack?.pause()
            activeTrack?.flush()
            activeTrack?.release()
        } catch (_: Exception) {
        }
        activeTrack = null
        if (_state.value !is TtsPlaybackState.Idle) {
            _state.value = TtsPlaybackState.Idle
        }
    }

    fun clearError() {
        if (_state.value is TtsPlaybackState.Error) {
            _state.value = TtsPlaybackState.Idle
        }
    }

    private fun parseSampleRate(mimeType: String): Int? {
        val match = Regex("""rate=(\d+)""").find(mimeType)
        return match?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    private fun createAudioTrack(sampleRate: Int): AudioTrack {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(8192)

        return AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
    }
}
