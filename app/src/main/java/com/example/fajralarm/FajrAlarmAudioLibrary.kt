package com.example.fajralarm

import android.content.Context
import android.database.Cursor
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import com.example.audio.AdhanAudioCoordinator
import com.example.audio.OfflineChimeAudioProvider
import com.example.notifications.BackgroundAdhanController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

data class ResolvedAlarmSoundSource(
    val soundId: String,
    val titleAr: String,
    val titleEn: String,
    val localFile: File? = null,
    val customUri: Uri? = null,
    val usedBuiltInFallback: Boolean = false
)

/**
 * Self-contained offline audio library for NOORIX V6.2 Smart Fajr Alarms.
 * Separated cleanly from the primary Salah Adhan notification channel/player.
 */
object FajrAlarmAudioLibrary {

    private const val SAMPLE_RATE = 22050
    private const val DIR_NAME = "noorix_fajr_alarm_v62/sounds"

    fun ensureSoundReady(
        context: Context,
        soundId: String,
        customUriString: String = "",
        customName: String = ""
    ): ResolvedAlarmSoundSource {
        val dir = File(context.filesDir, DIR_NAME).apply {
            if (!exists()) mkdirs()
        }

        if (soundId == FajrAlarmSoundOption.CUSTOM_URI_SOUND_ID && customUriString.isNotBlank()) {
            val parsed = runCatching { Uri.parse(customUriString) }.getOrNull()
            if (parsed != null && isReadableAudioUri(context, parsed)) {
                val label = customName.ifBlank { resolveUriDisplayName(context, parsed) ?: "Device Audio" }
                return ResolvedAlarmSoundSource(
                    soundId = soundId,
                    titleAr = label,
                    titleEn = label,
                    customUri = parsed,
                    usedBuiltInFallback = false
                )
            }
            // Fall back safely to peaceful Dawn Hijaz if custom file became unreachable
            val fallback = ensureDawnHijazWav(dir)
            return ResolvedAlarmSoundSource(
                soundId = "islamic_dawn_hijaz",
                titleAr = "نسيم السحر (احتياطي أوفلاين)",
                titleEn = "Dawn Hijaz (Offline Fallback)",
                localFile = fallback,
                usedBuiltInFallback = true
            )
        }

        val option = FajrAlarmSoundOption.findById(soundId)
            ?: FajrAlarmSoundOption.findById("islamic_dawn_hijaz")!!

        if (option.adhanVoiceId != null) {
            val cached = BackgroundAdhanController.resolveVerifiedLocalFile(context, option.adhanVoiceId)
            if (cached != null) {
                return ResolvedAlarmSoundSource(
                    soundId = option.id,
                    titleAr = option.titleAr,
                    titleEn = option.titleEn,
                    localFile = cached,
                    usedBuiltInFallback = false
                )
            }
            val fallback = ensureDawnHijazWav(dir)
            return ResolvedAlarmSoundSource(
                soundId = option.id,
                titleAr = option.titleAr,
                titleEn = option.titleEn,
                localFile = fallback,
                usedBuiltInFallback = true
            )
        }

        val file = when (option.id) {
            "islamic_dawn_hijaz" -> ensureDawnHijazWav(dir)
            "islamic_nahawand_peace" -> ensureNahawandWav(dir)
            "islamic_soft_chime" -> OfflineChimeAudioProvider.ensureShortChimeFile(context)
            "simple_clear_bell" -> ensureClearBellWav(dir)
            "simple_gentle_pulse" -> ensureGentlePulseWav(dir)
            else -> ensureDawnHijazWav(dir)
        }

        return ResolvedAlarmSoundSource(
            soundId = option.id,
            titleAr = option.titleAr,
            titleEn = option.titleEn,
            localFile = file,
            usedBuiltInFallback = false
        )
    }

    fun isSoundAccessible(
        context: Context,
        soundId: String,
        customUriString: String
    ): Pair<Boolean, String> {
        if (soundId == FajrAlarmSoundOption.CUSTOM_URI_SOUND_ID) {
            if (customUriString.isBlank()) {
                return false to "No custom file URI selected"
            }
            val uri = runCatching { Uri.parse(customUriString) }.getOrNull()
                ?: return false to "Invalid URI"
            val readable = isReadableAudioUri(context, uri)
            return if (readable) {
                true to (resolveUriDisplayName(context, uri) ?: customUriString)
            } else {
                false to "Selected file URI no longer readable"
            }
        }
        val resolved = ensureSoundReady(context, soundId, customUriString)
        val fileOk = resolved.localFile?.let { it.exists() && it.length() > 8_000L } ?: false
        return fileOk to resolved.titleEn
    }

    fun isReadableAudioUri(context: Context, uri: Uri): Boolean {
        if (uri.scheme.equals("file", ignoreCase = true)) {
            val path = uri.path ?: return false
            val f = File(path)
            return f.exists() && f.canRead() && f.length() > 0L
        }
        return try {
            context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                afd.length != 0L
            } ?: false
        } catch (_: Exception) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.read() >= 0
                } ?: false
            } catch (_: Exception) {
                false
            }
        }
    }

    fun resolveUriDisplayName(context: Context, uri: Uri): String? {
        if (uri.scheme.equals("file", ignoreCase = true)) {
            return uri.lastPathSegment
        }
        var cursor: Cursor? = null
        return try {
            cursor = context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )
            if (cursor != null && cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) cursor.getString(idx) else uri.lastPathSegment
            } else {
                uri.lastPathSegment
            }
        } catch (_: Exception) {
            uri.lastPathSegment
        } finally {
            try {
                cursor?.close()
            } catch (_: Exception) {
            }
        }
    }

    private fun ensureDawnHijazWav(dir: File): File {
        val file = File(dir, "noorix_fajr_dawn_hijaz.wav")
        if (OfflineChimeAudioProvider.isValidWaveFile(file)) return file
        val notes = listOf(
            293.66 to 0.0,
            311.13 to 0.55,
            369.99 to 1.15,
            392.00 to 1.75,
            440.00 to 2.40,
            523.25 to 3.10,
            440.00 to 3.85,
            392.00 to 4.55,
            369.99 to 5.20,
            293.66 to 5.85
        )
        synthesizeNotesToWav(file, notes, totalSeconds = 7.4, decayRate = 1.9, overtoneMix = 0.25)
        return file
    }

    private fun ensureNahawandWav(dir: File): File {
        val file = File(dir, "noorix_fajr_nahawand.wav")
        if (OfflineChimeAudioProvider.isValidWaveFile(file)) return file
        val notes = listOf(
            261.63 to 0.0,   // C4
            293.66 to 0.65,  // D4
            311.13 to 1.30,  // Eb4
            392.00 to 1.95,  // G4
            415.30 to 2.65,  // Ab4
            392.00 to 3.35,  // G4
            349.23 to 4.05,  // F4
            311.13 to 4.75,  // Eb4
            261.63 to 5.45   // C4
        )
        synthesizeNotesToWav(file, notes, totalSeconds = 7.0, decayRate = 1.7, overtoneMix = 0.20)
        return file
    }

    private fun ensureClearBellWav(dir: File): File {
        val file = File(dir, "noorix_fajr_clear_bell.wav")
        if (OfflineChimeAudioProvider.isValidWaveFile(file)) return file
        val notes = listOf(
            659.25 to 0.0,
            783.99 to 0.35,
            659.25 to 1.20,
            783.99 to 1.55,
            880.00 to 2.40,
            783.99 to 2.85,
            659.25 to 3.60
        )
        synthesizeNotesToWav(file, notes, totalSeconds = 5.0, decayRate = 3.2, overtoneMix = 0.35)
        return file
    }

    private fun ensureGentlePulseWav(dir: File): File {
        val file = File(dir, "noorix_fajr_gentle_pulse.wav")
        if (OfflineChimeAudioProvider.isValidWaveFile(file)) return file
        val notes = listOf(
            523.25 to 0.0,
            523.25 to 0.45,
            659.25 to 1.25,
            659.25 to 1.70,
            587.33 to 2.50,
            523.25 to 2.95
        )
        synthesizeNotesToWav(file, notes, totalSeconds = 4.4, decayRate = 2.8, overtoneMix = 0.18)
        return file
    }

    private fun synthesizeNotesToWav(
        target: File,
        notesHz: List<Pair<Double, Double>>,
        totalSeconds: Double,
        decayRate: Double,
        overtoneMix: Double
    ) {
        val totalSamples = (SAMPLE_RATE * totalSeconds).toInt()
        val pcmBytes = ByteArray(totalSamples * 2)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            var mix = 0.0
            for ((freq, startSec) in notesHz) {
                val dt = t - startSec
                if (dt >= 0.0 && dt < 2.2) {
                    val attack = (dt / 0.025).coerceIn(0.0, 1.0)
                    val env = attack * exp(-dt * decayRate)
                    val fundamental = sin(2.0 * PI * freq * dt) * (1.0 - overtoneMix)
                    val overtone = sin(2.0 * PI * (freq * 2.0) * dt) * overtoneMix * exp(-dt * 1.4)
                    mix += (fundamental + overtone) * env
                }
            }
            val sample = (mix * 0.52 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            pcmBytes[i * 2] = (sample and 0xFF).toByte()
            pcmBytes[i * 2 + 1] = ((sample ushr 8) and 0xFF).toByte()
        }

        val dataSize = pcmBytes.size
        val byteRate = SAMPLE_RATE * 2
        val header = ByteArray(44)
        header[0] = 'R'.code.toByte(); header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte(); header[3] = 'F'.code.toByte()
        writeIntLE(header, 4, 36 + dataSize)
        header[8] = 'W'.code.toByte(); header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte(); header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte(); header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte(); header[15] = ' '.code.toByte()
        writeIntLE(header, 16, 16)
        writeShortLE(header, 20, 1)
        writeShortLE(header, 22, 1)
        writeIntLE(header, 24, SAMPLE_RATE)
        writeIntLE(header, 28, byteRate)
        writeShortLE(header, 32, 2)
        writeShortLE(header, 34, 16)
        header[36] = 'd'.code.toByte(); header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte(); header[39] = 'a'.code.toByte()
        writeIntLE(header, 40, dataSize)

        val tmp = File(target.parentFile, "${target.name}.tmp")
        FileOutputStream(tmp).use { fos ->
            fos.write(header)
            fos.write(pcmBytes)
            fos.flush()
        }
        if (target.exists()) target.delete()
        tmp.renameTo(target)
    }

    private fun writeIntLE(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value ushr 8) and 0xFF).toByte()
        buf[offset + 2] = ((value ushr 16) and 0xFF).toByte()
        buf[offset + 3] = ((value ushr 24) and 0xFF).toByte()
    }

    private fun writeShortLE(buf: ByteArray, offset: Int, value: Int) {
        buf[offset] = (value and 0xFF).toByte()
        buf[offset + 1] = ((value ushr 8) and 0xFF).toByte()
    }
}

/**
 * In-app sound preview controller for the Fajr Alarm sound selector.
 */
class FajrAlarmPreviewPlayer(context: Context) {

    private val appContext = context.applicationContext
    private var player: MediaPlayer? = null

    private val _previewingSoundId = MutableStateFlow<String?>(null)
    val previewingSoundId: StateFlow<String?> = _previewingSoundId.asStateFlow()

    fun togglePreview(
        soundId: String,
        customUri: String,
        customName: String,
        volume: Float
    ) {
        if (_previewingSoundId.value == soundId) {
            stop()
            return
        }
        play(soundId, customUri, customName, volume)
    }

    fun play(
        soundId: String,
        customUri: String,
        customName: String,
        volume: Float
    ) {
        stop()
        AdhanAudioCoordinator.onForegroundPlaybackStarting(appContext)
        val resolved = FajrAlarmAudioLibrary.ensureSoundReady(
            context = appContext,
            soundId = soundId,
            customUriString = customUri,
            customName = customName
        )
        val v = volume.coerceIn(0.05f, 1.0f)
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                if (resolved.customUri != null) {
                    setDataSource(appContext, resolved.customUri)
                } else if (resolved.localFile != null) {
                    setDataSource(resolved.localFile.absolutePath)
                }
                setVolume(v, v)
                setOnPreparedListener { ready ->
                    ready.start()
                    _previewingSoundId.value = soundId
                }
                setOnCompletionListener {
                    stop()
                }
                setOnErrorListener { _, _, _ ->
                    stop()
                    true
                }
                prepareAsync()
            }
            player = mp
            _previewingSoundId.value = soundId
        } catch (_: Exception) {
            stop()
        }
    }

    fun updateVolume(volume: Float) {
        val v = volume.coerceIn(0.05f, 1.0f)
        try {
            player?.setVolume(v, v)
        } catch (_: Exception) {
        }
    }

    fun stop() {
        try {
            player?.stop()
        } catch (_: Exception) {
        }
        try {
            player?.release()
        } catch (_: Exception) {
        }
        player = null
        _previewingSoundId.value = null
    }
}
