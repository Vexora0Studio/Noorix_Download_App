package com.example.qurancoach

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class LiveSpeechStatus {
    IDLE,
    LISTENING,
    PAUSED,
    UNAVAILABLE
}

data class LiveSpeechState(
    val status: LiveSpeechStatus = LiveSpeechStatus.IDLE,
    val liveMicLevelRms: Float = 0f,
    val partialTranscript: String = "",
    val accumulatedFinalTranscript: String = "",
    val lastConfidence: Float = 0.85f,
    val lastWordConfidences: List<Float> = emptyList(),
    val statusNote: String? = null
) {
    val isListening: Boolean
        get() = status == LiveSpeechStatus.LISTENING
}

/**
 * Continuous Arabic SpeechRecognizer controller for live Quran recitation tracking
 * and voice Quran search. Handles partial hypotheses, confidence arrays, pause/resume,
 * and automatic continuous re-listening across pause intervals without crashing on headless
 * or recognizer-less environments.
 */
class LiveSpeechRecognizerController(
    private val context: Context
) {
    private val _state = MutableStateFlow(LiveSpeechState())
    val state: StateFlow<LiveSpeechState> = _state.asStateFlow()

    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var activeLocale: String = "ar-SA"
    private var continuousMode: Boolean = true
    private var shouldKeepListening: Boolean = false
    private var onTranscriptCallback: ((transcript: String, confidences: List<Float>, overallConfidence: Float, isFinal: Boolean) -> Unit)? = null

    fun startListening(
        locale: String = "ar-SA",
        continuous: Boolean = true,
        isArabicUi: Boolean = true,
        preserveAccumulatedTranscript: Boolean = false,
        onTranscript: (transcript: String, confidences: List<Float>, overallConfidence: Float, isFinal: Boolean) -> Unit
    ) {
        activeLocale = locale
        continuousMode = continuous
        shouldKeepListening = true
        onTranscriptCallback = onTranscript

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            shouldKeepListening = false
            _state.value = _state.value.copy(
                status = LiveSpeechStatus.UNAVAILABLE,
                liveMicLevelRms = 0f,
                statusNote = if (isArabicUi) {
                    "التعرف الصوتي المباشر غير متوفر على هذا الجهاز. يمكنك استخدام الإدخال اليدوي أو نافذة النظام أو التسجيل المحلي."
                } else {
                    "Live speech recognition is unavailable on this device. Use manual recitation input or system voice dialog."
                }
            )
            return
        }

        if (!preserveAccumulatedTranscript) {
            _state.value = LiveSpeechState(status = LiveSpeechStatus.LISTENING)
        } else {
            _state.value = _state.value.copy(
                status = LiveSpeechStatus.LISTENING,
                statusNote = null
            )
        }

        mainHandler.post { startRecognizerSession(isArabicUi) }
    }

    fun pauseListening() {
        shouldKeepListening = false
        mainHandler.post {
            try {
                speechRecognizer?.stopListening()
                speechRecognizer?.cancel()
            } catch (_: Exception) {
            }
        }
        _state.value = _state.value.copy(
            status = LiveSpeechStatus.PAUSED,
            liveMicLevelRms = 0f
        )
    }

    fun resumeListening(isArabicUi: Boolean = true) {
        val cb = onTranscriptCallback ?: return
        startListening(
            locale = activeLocale,
            continuous = continuousMode,
            isArabicUi = isArabicUi,
            preserveAccumulatedTranscript = true,
            onTranscript = cb
        )
    }

    fun stopListening() {
        shouldKeepListening = false
        mainHandler.post { destroyRecognizer() }
        _state.value = _state.value.copy(
            status = LiveSpeechStatus.IDLE,
            liveMicLevelRms = 0f
        )
    }

    fun clearTranscript() {
        _state.value = _state.value.copy(
            partialTranscript = "",
            accumulatedFinalTranscript = "",
            lastConfidence = 0.85f,
            lastWordConfidences = emptyList(),
            statusNote = null
        )
    }

    fun release() {
        shouldKeepListening = false
        onTranscriptCallback = null
        mainHandler.post { destroyRecognizer() }
    }

    private fun startRecognizerSession(isArabicUi: Boolean) {
        if (!shouldKeepListening) return
        try {
            destroyRecognizer()
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer = recognizer
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _state.value = _state.value.copy(status = LiveSpeechStatus.LISTENING, statusNote = null)
                }

                override fun onBeginningOfSpeech() {}

                override fun onRmsChanged(rmsdB: Float) {
                    val norm = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    _state.value = _state.value.copy(liveMicLevelRms = norm)
                }

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    _state.value = _state.value.copy(liveMicLevelRms = 0f)
                }

                override fun onError(error: Int) {
                    val recoverable = error == SpeechRecognizer.ERROR_NO_MATCH ||
                        error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT
                    if (recoverable && continuousMode && shouldKeepListening) {
                        mainHandler.postDelayed({ startRecognizerSession(isArabicUi) }, 220L)
                        return
                    }
                    shouldKeepListening = false
                    _state.value = _state.value.copy(
                        status = if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                            LiveSpeechStatus.IDLE
                        } else {
                            LiveSpeechStatus.PAUSED
                        },
                        liveMicLevelRms = 0f,
                        statusNote = mapSpeechError(error, isArabicUi)
                    )
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val phrase = matches?.firstOrNull().orEmpty().trim()
                    val scores = results?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)
                    val overallConf = scores?.firstOrNull()?.takeIf { it in 0f..1f } ?: 0.86f
                    if (phrase.isNotBlank()) {
                        val merged = listOf(_state.value.accumulatedFinalTranscript, phrase)
                            .filter { it.isNotBlank() }
                            .joinToString(" ")
                        val wordsCount = merged.split(Regex("\\s+")).count { it.isNotBlank() }
                        val confList = List(wordsCount) { overallConf }
                        _state.value = _state.value.copy(
                            accumulatedFinalTranscript = merged,
                            partialTranscript = "",
                            lastConfidence = overallConf,
                            lastWordConfidences = confList
                        )
                        onTranscriptCallback?.invoke(merged, confList, overallConf, true)
                    }
                    if (continuousMode && shouldKeepListening) {
                        mainHandler.postDelayed({ startRecognizerSession(isArabicUi) }, 160L)
                    } else {
                        shouldKeepListening = false
                        _state.value = _state.value.copy(
                            status = LiveSpeechStatus.IDLE,
                            liveMicLevelRms = 0f
                        )
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val partial = matches?.firstOrNull().orEmpty().trim()
                    if (partial.isNotBlank()) {
                        val combined = listOf(_state.value.accumulatedFinalTranscript, partial)
                            .filter { it.isNotBlank() }
                            .joinToString(" ")
                        // Partial results have lower certainty until finalized -> confidence 0.58f marks ambiguous trailing words orange instead of false red errors
                        val prevFinalCount = _state.value.accumulatedFinalTranscript
                            .split(Regex("\\s+")).count { it.isNotBlank() }
                        val partialCount = partial.split(Regex("\\s+")).count { it.isNotBlank() }
                        val confList = List(prevFinalCount) { _state.value.lastConfidence } +
                            List(partialCount) { 0.58f }
                        _state.value = _state.value.copy(partialTranscript = partial)
                        onTranscriptCallback?.invoke(combined, confList, 0.72f, false)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, activeLocale)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, activeLocale)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }
            recognizer.startListening(intent)
        } catch (_: Exception) {
            shouldKeepListening = false
            _state.value = _state.value.copy(
                status = LiveSpeechStatus.UNAVAILABLE,
                liveMicLevelRms = 0f,
                statusNote = if (isArabicUi) {
                    "تعذر تشغيل ميكروفون التعرف الصوتي على هذا الجهاز."
                } else {
                    "Unable to launch live speech recognition on this device."
                }
            )
        }
    }

    private fun destroyRecognizer() {
        try {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        }
        speechRecognizer = null
    }

    private fun mapSpeechError(error: Int, isArabic: Boolean): String {
        return when (error) {
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                if (isArabic) "يرجى منح إذن الميكروفون للمتابعة." else "Microphone permission is required."
            SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                if (isArabic) "تعذر الاتصال بخدمة التعرف الصوتي الآن. يمكنك استخدام الإدخال اليدوي." else "Speech service network issue. Use manual input or offline text check."
            else ->
                if (isArabic) "توقف الاستماع مؤقتاً — اضغط استئناف للمتابعة." else "Listening paused — tap Resume to continue."
        }
    }
}
