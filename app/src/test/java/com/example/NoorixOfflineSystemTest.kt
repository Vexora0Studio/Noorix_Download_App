package com.example

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerName
import com.example.data.network.GitHubReleaseAssetDto
import com.example.data.network.GitHubReleaseDto
import com.example.data.repository.IslamicContentProvider
import com.example.data.repository.NoorixRepository
import com.example.data.repository.OfflineDownloadManager
import com.example.data.repository.OfflinePrayerCalculator
import com.example.notifications.BootCompletedReceiver
import com.example.notifications.PrayerNotificationScheduler
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NoorixOfflineSystemTest {

    @Test
    fun `offline prayer calculator produces valid ascending timings and hijri date`() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Africa/Cairo")).apply {
            set(2026, Calendar.MAY, 15, 9, 0, 0)
        }
        val standard = OfflinePrayerCalculator.calculateSchedule(
            latitude = 30.0444,
            longitude = 31.2357,
            locationLabel = "Cairo, Egypt",
            methodId = 5,
            asrSchoolId = 0,
            calendar = cal
        )
        val hanafi = OfflinePrayerCalculator.calculateSchedule(
            latitude = 30.0444,
            longitude = 31.2357,
            locationLabel = "Cairo, Egypt",
            methodId = 5,
            asrSchoolId = 1,
            calendar = cal
        )

        assertTrue(standard.isCalculatedOffline)
        assertEquals(6, standard.entries.size)
        for (i in 0 until standard.entries.lastIndex) {
            assertTrue(
                "Expected ${standard.entries[i].prayer} < ${standard.entries[i + 1].prayer}",
                standard.entries[i].epochMillisToday < standard.entries[i + 1].epochMillisToday
            )
        }
        val stdAsr = standard.entries.first { it.prayer == PrayerName.ASR }.epochMillisToday
        val hanafiAsr = hanafi.entries.first { it.prayer == PrayerName.ASR }.epochMillisToday
        assertTrue("Hanafi Asr should be later than Standard Asr", hanafiAsr > stdAsr)
        assertTrue(standard.hijriDateAr.contains("هـ"))
        assertTrue(standard.hijriDateEn.contains("AH"))
    }

    @Test
    fun `qibla bearing and distance from cairo are accurate offline`() {
        val bearing = NoorixRepository.calculateQiblaBearing(30.0444, 31.2357)
        val distanceKm = NoorixRepository.calculateDistanceToMakkahKm(30.0444, 31.2357)
        assertTrue("Expected bearing near 136 deg, was $bearing", bearing in 130.0..142.0)
        assertTrue("Expected distance near 1286 km, was $distanceKm", distanceKm in 1200.0..1350.0)
    }

    @Test
    fun `offline download manager verifies audio headers and rejects html`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = NoorixRepository(context)
        val mgr: OfflineDownloadManager = repo.downloadManager

        val tempDir = File(context.cacheDir, "test_audio_verify").apply { mkdirs() }
        val validMp3 = File(tempDir, "valid_id3.mp3").apply {
            val bytes = ByteArray(20_000)
            bytes[0] = 'I'.code.toByte()
            bytes[1] = 'D'.code.toByte()
            bytes[2] = '3'.code.toByte()
            bytes[3] = 3
            writeBytes(bytes)
        }
        val fakeHtml = File(tempDir, "fake.mp3").apply {
            writeBytes(("<!DOCTYPE html><html>" + "x".repeat(20_000)).toByteArray())
        }
        val tinyMp3 = File(tempDir, "tiny.mp3").apply {
            writeBytes(byteArrayOf('I'.code.toByte(), 'D'.code.toByte(), '3'.code.toByte(), 3))
        }

        assertTrue(mgr.verifyAudioFileIntegrity(validMp3, minBytes = 15_000L))
        assertFalse(mgr.verifyAudioFileIntegrity(fakeHtml, minBytes = 15_000L))
        assertFalse(mgr.verifyAudioFileIntegrity(tinyMp3, minBytes = 15_000L))
        tempDir.deleteRecursively()
    }

    @Test
    fun `offline quran storage supports reading local audio path and normalized arabic search`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = NoorixRepository(context)
        val mgr = repo.downloadManager

        val quranTextDir = File(context.filesDir, "noorix_offline_v1/quran_text").apply { mkdirs() }
        val surah1 = JSONObject().apply {
            put("number", 1)
            put("arabicName", "سُورَةُ ٱلْفَاتِحَةِ")
            put("englishName", "Al-Faatiha")
            put("englishTranslation", "The Opening")
            put("revelationType", "Meccan")
            put("numberOfAyahs", 1)
            put(
                "ayahs",
                JSONArray().put(
                    JSONObject().apply {
                        put("numberInSurah", 1)
                        put("globalNumber", 1)
                        put("arabicText", "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ")
                        put("englishTranslation", "In the name of Allah")
                        put("arabicTafsir", "أبتدئ قراءة القرآن باسم الله")
                    }
                )
            )
        }
        File(quranTextDir, "surah_001.json").writeText(surah1.toString())

        val ayahMp3 = mgr.getLocalAyahAudioFile("ar.alafasy", 1, 1).apply {
            parentFile?.mkdirs()
            val bytes = ByteArray(4096)
            bytes[0] = 'I'.code.toByte()
            bytes[1] = 'D'.code.toByte()
            bytes[2] = '3'.code.toByte()
            writeBytes(bytes)
        }

        val detail = mgr.loadOfflineSurahDetail(1, "ar.alafasy")
        assertNotNull(detail)
        assertEquals(ayahMp3.absolutePath, detail!!.ayahs.first().localAudioPath)

        val searchHits = mgr.searchOfflineVerses("الرحيم")
        assertTrue("Expected offline normalized Arabic search to match", searchHits.isNotEmpty())

        mgr.deleteSurahAudio("ar.alafasy", 1)
        assertFalse(ayahMp3.exists())
        mgr.deleteAllQuranText()
        assertFalse(mgr.isSurahTextDownloaded(1))
    }

    @Test
    fun `bundled offline packs and educational content integrity hold`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = NoorixRepository(context)
        val summary = repo.downloadManager.refreshStorageSummary()

        assertTrue(summary.adhkarPackReady)
        assertTrue(summary.educationPackReady)
        assertTrue(IslamicContentProvider.wuduSteps.size >= 8)
        assertTrue(IslamicContentProvider.salahSteps.size >= 8)
        assertEquals(5, IslamicContentProvider.prayerRakaat.size)
        assertTrue(IslamicContentProvider.adhkarList.isNotEmpty())
    }

    @Test
    fun `prayer notification scheduler registers 5 daily alarms and boot receiver runs`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val scheduler = PrayerNotificationScheduler(context)
        val schedule = OfflinePrayerCalculator.calculateSchedule(
            latitude = 30.0444,
            longitude = 31.2357,
            locationLabel = "Cairo",
            methodId = 5,
            asrSchoolId = 0
        )

        scheduler.schedulePrayerReminders(
            schedule = schedule,
            enabled = true,
            adhanPerPrayer = PrayerName.fiveDailyPrayers.associateWith { true },
            language = AppLanguage.ARABIC
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val scheduledCount = shadowOf(alarmManager).scheduledAlarms.size
        assertTrue("Expected 5 prayer alarms scheduled, got $scheduledCount", scheduledCount >= 5)

        val receiver = BootCompletedReceiver()
        receiver.onReceive(context, Intent(Intent.ACTION_BOOT_COMPLETED))
    }

    @Test
    fun `github release parser keeps only non-draft https apk assets and invents nothing`() {
        val dtos = listOf(
            GitHubReleaseDto(
                tagName = "v1.4.0-draft",
                name = "Draft Build",
                draft = true,
                publishedAt = "2026-05-10T10:00:00Z",
                assets = listOf(
                    GitHubReleaseAssetDto(
                        name = "Noorix_Download_App-draft.apk",
                        size = 22_000_000L,
                        browserDownloadUrl = "https://github.com/vexora-studio/noorix/releases/download/v1.4.0-draft/Noorix.apk"
                    )
                )
            ),
            GitHubReleaseDto(
                tagName = "v1.3.0",
                name = "Source Archive Only",
                draft = false,
                publishedAt = "2026-05-05T10:00:00Z",
                assets = listOf(
                    GitHubReleaseAssetDto(
                        name = "source.zip",
                        size = 5_000_000L,
                        browserDownloadUrl = "https://github.com/vexora-studio/noorix/releases/download/v1.3.0/source.zip"
                    )
                )
            ),
            GitHubReleaseDto(
                tagName = "v1.2.0",
                name = "Noorix Official APK v1.2.0",
                draft = false,
                publishedAt = "2026-05-01T12:30:00Z",
                htmlUrl = "https://github.com/vexora-studio/noorix/releases/tag/v1.2.0",
                assets = listOf(
                    GitHubReleaseAssetDto(
                        name = "checksums.sha256",
                        size = 128L,
                        browserDownloadUrl = "https://github.com/vexora-studio/noorix/releases/download/v1.2.0/checksums.sha256"
                    ),
                    GitHubReleaseAssetDto(
                        name = "Noorix_Download_App-v1.2.0.apk",
                        size = 24_650_120L,
                        downloadCount = 420,
                        browserDownloadUrl = "https://github.com/vexora-studio/noorix/releases/download/v1.2.0/Noorix_Download_App-v1.2.0.apk"
                    )
                )
            )
        )

        val parsed = NoorixRepository.parseGitHubApkReleases(dtos)
        assertEquals(1, parsed.size)
        val release = parsed.first()
        assertEquals("v1.2.0", release.tagName)
        assertEquals("Noorix_Download_App-v1.2.0.apk", release.apkAsset.name)
        assertEquals(24_650_120L, release.apkAsset.sizeBytes)
        assertEquals(420, release.apkAsset.downloadCount)
        assertEquals(
            "https://github.com/vexora-studio/noorix/releases/download/v1.2.0/Noorix_Download_App-v1.2.0.apk",
            release.apkAsset.downloadUrl
        )

        val emptyParsed = NoorixRepository.parseGitHubApkReleases(listOf(dtos[0], dtos[1]))
        assertTrue(emptyParsed.isEmpty())
    }
}
