package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import com.example.security.SecurityGuard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

enum class WordMatchStatus {
    MATCHED,
    MISSING
}

data class RecitationWordDiff(
    val expectedWord: String,
    val status: WordMatchStatus
)

data class RecitationComparisonResult(
    val recognizedTranscript: String,
    val totalExpectedWords: Int,
    val matchedWordsCount: Int,
    val wordDiffs: List<RecitationWordDiff>,
    val matchPercentage: Int,
    val isManualSelfAssessment: Boolean = false
)

data class PrivateRecordingUiState(
    val isRecording: Boolean = false,
    val isPlayingBack: Boolean = false,
    val currentFilePath: String? = null,
    val currentFileName: String? = null,
    val errorMessage: String? = null
)

/**
 * Handles private local voice recording (saved strictly inside app-private filesDir,
 * never uploaded externally) and Arabic diacritic-normalized word comparison
 * for Quran memorization self-practice.
 */
class RecitationRecorderAndMatcher {

    private val _recordingState = MutableStateFlow(PrivateRecordingUiState())
    val recordingState: StateFlow<PrivateRecordingUiState> = _recordingState.asStateFlow()

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null

    fun startRecording(context: Context, isArabic: Boolean) {
        stopPlayback()
        stopRecordingInternal()
        try {
            val fileName = "recitation_${System.currentTimeMillis()}.m4a"
            val outputFile = SecurityGuard.resolvePrivateRecordingFile(context, fileName)
            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setAudioEncodingBitRate(96_000)
            mr.setAudioSamplingRate(44_100)
            mr.setOutputFile(outputFile.absolutePath)
            mr.prepare()
            mr.start()
            recorder = mr
            _recordingState.value = PrivateRecordingUiState(
                isRecording = true,
                isPlayingBack = false,
                currentFilePath = outputFile.absolutePath,
                currentFileName = outputFile.name,
                errorMessage = null
            )
        } catch (e: Exception) {
            stopRecordingInternal()
            _recordingState.value = _recordingState.value.copy(
                isRecording = false,
                errorMessage = if (isArabic) {
                    "تعذر بدء التسجيل المحلي. تأكد من منح إذن الميكروفون."
                } else {
                    "Could not start private microphone recording. Verify mic permission."
                }
            )
        }
    }

    fun stopRecording() {
        stopRecordingInternal()
        _recordingState.value = _recordingState.value.copy(isRecording = false)
    }

    fun togglePlayback(isArabic: Boolean) {
        if (_recordingState.value.isPlayingBack) {
            stopPlayback()
            return
        }
        val path = _recordingState.value.currentFilePath ?: return
        val file = File(path)
        if (!file.exists()) {
            _recordingState.value = _recordingState.value.copy(
                currentFilePath = null,
                currentFileName = null,
                isPlayingBack = false
            )
            return
        }
        stopRecording()
        stopPlayback()
        try {
            val mp = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                setOnCompletionListener {
                    _recordingState.value = _recordingState.value.copy(isPlayingBack = false)
                }
                start()
            }
            player = mp
            _recordingState.value = _recordingState.value.copy(isPlayingBack = true, errorMessage = null)
        } catch (_: Exception) {
            stopPlayback()
            _recordingState.value = _recordingState.value.copy(
                isPlayingBack = false,
                errorMessage = if (isArabic) "تعذر تشغيل التسجيل المحلي." else "Unable to play local recording."
            )
        }
    }

    fun stopPlayback() {
        try {
            player?.stop()
        } catch (_: Exception) {
        }
        try {
            player?.release()
        } catch (_: Exception) {
        }
        player = null
        _recordingState.value = _recordingState.value.copy(isPlayingBack = false)
    }

    fun deleteCurrentRecording() {
        stopRecording()
        stopPlayback()
        val path = _recordingState.value.currentFilePath
        if (!path.isNullOrBlank()) {
            try {
                File(path).delete()
            } catch (_: Exception) {
            }
        }
        _recordingState.value = PrivateRecordingUiState()
    }

    fun clearAllRecordingsState() {
        stopRecording()
        stopPlayback()
        _recordingState.value = PrivateRecordingUiState()
    }

    private fun stopRecordingInternal() {
        try {
            recorder?.stop()
        } catch (_: Exception) {
        }
        try {
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
    }

    fun release() {
        stopRecordingInternal()
        stopPlayback()
    }

    companion object {
        private val arabicDiacriticsRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")
        private val punctuationRegex = Regex("[^\\p{L}\\p{Nd}\\s]")

        fun normalizeArabicForMatching(text: String): String {
            return arabicDiacriticsRegex.replace(text, "")
                .replace('أ', 'ا')
                .replace('إ', 'ا')
                .replace('آ', 'ا')
                .replace('ٱ', 'ا')
                .replace('ى', 'ي')
                .replace('ة', 'ه')
                .replace('ؤ', 'و')
                .replace('ئ', 'ي')
                .let { punctuationRegex.replace(it, " ") }
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        /**
         * Word-by-word approximate comparison between canonical Arabic Quran words
         * and recognized transcript. Does NOT evaluate Tajweed, Makharij, or Madd rules.
         */
        fun compareRecitationWords(
            expectedArabicWords: List<String>,
            recognizedTranscript: String
        ): RecitationComparisonResult {
            val spokenNormWords = normalizeArabicForMatching(recognizedTranscript)
                .split(" ")
                .filter { it.isNotBlank() }

            var searchCursor = 0
            val diffs = mutableListOf<RecitationWordDiff>()
            var matched = 0

            expectedArabicWords.forEach { rawWord ->
                val targetNorm = normalizeArabicForMatching(rawWord)
                if (targetNorm.isEmpty()) return@forEach

                // Look ahead up to 3 words in transcript so slight skips don't break all following matches
                var foundAt = -1
                val limit = (searchCursor + 3).coerceAtMost(spokenNormWords.lastIndex)
                for (i in searchCursor..limit) {
                    val spoken = spokenNormWords.getOrNull(i) ?: continue
                    if (spoken == targetNorm ||
                        (targetNorm.length >= 3 && spoken.contains(targetNorm)) ||
                        (spoken.length >= 3 && targetNorm.contains(spoken))
                    ) {
                        foundAt = i
                        break
                    }
                }

                if (foundAt >= 0) {
                    matched++
                    searchCursor = foundAt + 1
                    diffs.add(RecitationWordDiff(expectedWord = rawWord, status = WordMatchStatus.MATCHED))
                } else {
                    diffs.add(RecitationWordDiff(expectedWord = rawWord, status = WordMatchStatus.MISSING))
                }
            }

            val total = diffs.size.coerceAtLeast(1)
            val pct = ((matched * 100f) / total).toInt().coerceIn(0, 100)
            return RecitationComparisonResult(
                recognizedTranscript = recognizedTranscript,
                totalExpectedWords = diffs.size,
                matchedWordsCount = matched,
                wordDiffs = diffs,
                matchPercentage = pct,
                isManualSelfAssessment = false
            )
        }
    }
}
