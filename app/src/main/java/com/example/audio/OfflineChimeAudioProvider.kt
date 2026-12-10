package com.example.audio

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates and verifies a genuine, tranquil 16-bit PCM WAV Islamic chime alert stored locally
 * so NOORIX always has an instant, high-clarity 100% offline audio alert for SHORT_ALERT mode
 * and as an offline safety fallback when full Muezzin MP3 recordings have not yet been cached.
 */
object OfflineChimeAudioProvider {

    private const val SAMPLE_RATE = 22050
    private const val CHIME_FILENAME = "noorix_short_adhan_chime.wav"
    private const val MIN_VALID_WAV_BYTES = 16_000L

    fun ensureShortChimeFile(context: Context): File {
        val dir = File(context.filesDir, "noorix_offline_v1/adhan_audio").apply {
            if (!exists()) mkdirs()
        }
        val outFile = File(dir, CHIME_FILENAME)
        if (isValidWaveFile(outFile)) {
            return outFile
        }
        writeTranquilHijazChimeWav(outFile)
        return outFile
    }

    fun isValidWaveFile(file: File): Boolean {
        if (!file.exists() || file.length() < MIN_VALID_WAV_BYTES) return false
        return try {
            val header = ByteArray(4)
            file.inputStream().use { it.read(header) }
            header[0] == 'R'.code.toByte() &&
                header[1] == 'I'.code.toByte() &&
                header[2] == 'F'.code.toByte() &&
                header[3] == 'F'.code.toByte()
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Synthesizes a reverent 6.5-second acoustic bell/chime phrase inspired by classic Hijaz intervals
     * (D4 -> Eb4 -> F#4 -> G4 -> A4 -> G4 -> F#4 -> D4) with warm harmonic overtones & soft decay.
     */
    private fun writeTranquilHijazChimeWav(target: File) {
        val notesHz = listOf(
            293.66 to 0.0,   // D4
            311.13 to 0.70,  // Eb4
            369.99 to 1.40,  // F#4
            392.00 to 2.15,  // G4
            440.00 to 3.00,  // A4
            392.00 to 3.95,  // G4
            369.99 to 4.75,  // F#4
            293.66 to 5.45   // D4 resolve
        )
        val totalSeconds = 7.0
        val totalSamples = (SAMPLE_RATE * totalSeconds).toInt()
        val pcmBytes = ByteArray(totalSamples * 2)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            var mix = 0.0
            for ((freq, startSec) in notesHz) {
                val dt = t - startSec
                if (dt >= 0.0 && dt < 2.2) {
                    val attack = (dt / 0.025).coerceIn(0.0, 1.0)
                    val decay = exp(-dt * 2.1)
                    val env = attack * decay
                    val fundamental = sin(2.0 * PI * freq * dt) * 0.65
                    val harmonic2 = sin(2.0 * PI * (freq * 2.0) * dt) * 0.22 * exp(-dt * 1.5)
                    val harmonic3 = sin(2.0 * PI * (freq * 3.0) * dt) * 0.08 * exp(-dt * 3.0)
                    mix += (fundamental + harmonic2 + harmonic3) * env
                }
            }
            val sampleVal = (mix * 0.55 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            pcmBytes[i * 2] = (sampleVal and 0xFF).toByte()
            pcmBytes[i * 2 + 1] = ((sampleVal ushr 8) and 0xFF).toByte()
        }

        val dataSize = pcmBytes.size
        val byteRate = SAMPLE_RATE * 2
        val header = ByteArray(44)
        // "RIFF"
        header[0] = 'R'.code.toByte(); header[1] = 'I'.code.toByte(); header[2] = 'F'.code.toByte(); header[3] = 'F'.code.toByte()
        writeIntLE(header, 4, 36 + dataSize)
        // "WAVE"
        header[8] = 'W'.code.toByte(); header[9] = 'A'.code.toByte(); header[10] = 'V'.code.toByte(); header[11] = 'E'.code.toByte()
        // "fmt "
        header[12] = 'f'.code.toByte(); header[13] = 'm'.code.toByte(); header[14] = 't'.code.toByte(); header[15] = ' '.code.toByte()
        writeIntLE(header, 16, 16)
        writeShortLE(header, 20, 1) // PCM
        writeShortLE(header, 22, 1) // Mono
        writeIntLE(header, 24, SAMPLE_RATE)
        writeIntLE(header, 28, byteRate)
        writeShortLE(header, 32, 2) // Block align
        writeShortLE(header, 34, 16) // Bits per sample
        // "data"
        header[36] = 'd'.code.toByte(); header[37] = 'a'.code.toByte(); header[38] = 't'.code.toByte(); header[39] = 'a'.code.toByte()
        writeIntLE(header, 40, dataSize)

        val tempFile = File(target.parentFile, "${target.name}.tmp")
        FileOutputStream(tempFile).use { fos ->
            fos.write(header)
            fos.write(pcmBytes)
            fos.flush()
        }
        if (target.exists()) target.delete()
        tempFile.renameTo(target)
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
