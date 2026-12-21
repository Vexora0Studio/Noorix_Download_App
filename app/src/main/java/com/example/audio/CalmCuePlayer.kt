package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin

/**
 * A very short, soft two-note chime played when the recitation microphone opens.
 * Synthesised in code so no audio asset is bundled. Slow attack and long decay keep it
 * a calm cue rather than an alert beep.
 */
object CalmCuePlayer {
    private const val SAMPLE_RATE = 44100
    private const val AMPLITUDE = 0.15
    private const val NOTE_MS = 200
    private const val GAP_MS = 60
    private val NOTES_HZ = doubleArrayOf(523.25, 659.25)

    @Volatile
    private var lastPlayedAt = 0L

    fun playMicOpen() {
        val now = System.currentTimeMillis()
        if (now - lastPlayedAt < 800L) return
        lastPlayedAt = now
        thread(name = "noorix-calm-cue") {
            val noteFrames = SAMPLE_RATE * NOTE_MS / 1000
            val gapFrames = SAMPLE_RATE * GAP_MS / 1000
            val totalFrames = NOTES_HZ.size * (noteFrames + gapFrames)
            val buffer = ShortArray(totalFrames)
            var cursor = 0
            for (freq in NOTES_HZ) {
                for (i in 0 until noteFrames) {
                    val progress = i.toDouble() / noteFrames
                    val attack = (progress / 0.20).coerceAtMost(1.0)
                    val release = ((1.0 - progress) / 0.60).coerceAtMost(1.0)
                    val value = sin(2.0 * PI * freq * i / SAMPLE_RATE) * attack * release * AMPLITUDE
                    buffer[cursor++] = (value * Short.MAX_VALUE).toInt().toShort()
                }
                cursor += gapFrames
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            try {
                track.write(buffer, 0, buffer.size)
                track.play()
                Thread.sleep(totalFrames * 1000L / SAMPLE_RATE + 120L)
            } catch (_: Exception) {
            } finally {
                try { track.stop() } catch (_: Exception) { }
                track.release()
            }
        }
    }
}
