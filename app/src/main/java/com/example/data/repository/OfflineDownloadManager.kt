package com.example.data.repository

import android.content.Context
import android.os.StatFs
import android.util.Log
import com.example.data.model.AdhanOfflineInfo
import com.example.data.model.AdhanVoice
import com.example.data.model.AyahItem
import com.example.data.model.DownloadTaskKind
import com.example.data.model.DownloadTaskState
import com.example.data.model.DownloadTaskStatus
import com.example.data.model.OfflineStorageSummary
import com.example.data.model.SurahDetail
import com.example.data.model.SurahSummary
import com.example.data.model.VerseSearchMatch
import com.example.data.network.AlQuranCloudApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale

private const val TAG = "OfflineDownloadMgr"
private const val CACHE_VERSION_DIR = "noorix_offline_v1"
private const val MIN_REQUIRED_FREE_BYTES = 10L * 1024L * 1024L

class OfflineDownloadManager(
    private val context: Context,
    private val okHttpClient: OkHttpClient,
    private val alQuranApi: AlQuranCloudApiService
) {
    private val rootDir = File(context.filesDir, CACHE_VERSION_DIR).apply { mkdirs() }
    private val quranTextDir = File(rootDir, "quran_text").apply { mkdirs() }
    private val quranAudioDir = File(rootDir, "quran_audio").apply { mkdirs() }
    private val adhanAudioDir = File(rootDir, "adhan_audio").apply { mkdirs() }
    private val packsDir = File(rootDir, "packs").apply { mkdirs() }

    private val _taskState = MutableStateFlow(DownloadTaskState())
    val taskState: StateFlow<DownloadTaskState> = _taskState.asStateFlow()

    private val _storageSummary = MutableStateFlow(OfflineStorageSummary())
    val storageSummary: StateFlow<OfflineStorageSummary> = _storageSummary.asStateFlow()

    @Volatile
    private var pauseRequested = false

    @Volatile
    private var cancelRequested = false

    @Volatile
    private var currentReciterId = "ar.alafasy"

    init {
        ensureOfflineContentPacksStored()
        refreshStorageSummary(currentReciterId)
    }

    fun ensureOfflineContentPacksStored() {
        try {
            val adhkarFile = File(packsDir, "adhkar_pack_v1.json")
            if (!adhkarFile.exists() || adhkarFile.length() < 500L) {
                val arr = JSONArray()
                IslamicContentProvider.adhkarList.forEach { d ->
                    arr.put(
                        JSONObject().apply {
                            put("id", d.id)
                            put("category", d.category.key)
                            put("titleEn", d.titleEn)
                            put("titleAr", d.titleAr)
                            put("arabicText", d.arabicText)
                            put("referenceAr", d.referenceAr)
                            put("targetCount", d.targetCount)
                        }
                    )
                }
                val wrapper = JSONObject().apply {
                    put("version", 1)
                    put("adhkarCount", IslamicContentProvider.adhkarList.size)
                    put("tasbeehPhrases", IslamicContentProvider.tasbeehPhrases.size)
                    put("items", arr)
                }
                adhkarFile.writeText(wrapper.toString())
            }

            val eduFile = File(packsDir, "education_pack_v1.json")
            if (!eduFile.exists() || eduFile.length() < 500L) {
                val wuduArr = JSONArray()
                IslamicContentProvider.wuduSteps.forEach { w ->
                    wuduArr.put(
                        JSONObject().apply {
                            put("step", w.stepNumber)
                            put("titleAr", w.titleAr)
                            put("arabicPhrase", w.arabicPhrase)
                            put("isObligatory", w.isObligatory)
                        }
                    )
                }
                val salahArr = JSONArray()
                IslamicContentProvider.salahSteps.forEach { s ->
                    salahArr.put(
                        JSONObject().apply {
                            put("step", s.stepNumber)
                            put("titleAr", s.titleAr)
                            put("arabicRecitation", s.arabicRecitation)
                            put("isObligatory", s.isObligatory)
                        }
                    )
                }
                val wrapper = JSONObject().apply {
                    put("version", 1)
                    put("wuduSteps", wuduArr)
                    put("salahSteps", salahArr)
                }
                eduFile.writeText(wrapper.toString())
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed writing offline content packs", e)
        }
    }

    fun getAvailableDeviceBytes(): Long {
        return try {
            val stat = StatFs(context.filesDir.absolutePath)
            stat.availableBytes
        } catch (_: Exception) {
            0L
        }
    }

    fun hasSufficientStorage(estimatedBytes: Long): Boolean {
        val avail = getAvailableDeviceBytes()
        if (avail <= 0L) return true // Fallback if StatFs unavailable in test environment
        return avail > (estimatedBytes + MIN_REQUIRED_FREE_BYTES)
    }

    fun getAdhanFile(voiceId: String): File {
        val primary = File(adhanAudioDir, "adhan_$voiceId.mp3")
        if (primary.exists() && primary.length() > 15_000L) return primary
        val legacy = File(context.filesDir, "adhan_cache_$voiceId.mp3")
        if (legacy.exists() && legacy.length() > 15_000L) return legacy
        return primary
    }

    fun isAdhanDownloaded(voiceId: String): Boolean {
        val file = getAdhanFile(voiceId)
        return file.exists() && file.length() > 15_000L
    }

    fun getLocalAyahAudioFile(reciterId: String, surahNumber: Int, ayahInSurah: Int): File {
        val surahDir = File(File(quranAudioDir, reciterId), "surah_${surahNumber.toString().padStart(3, '0')}")
        val fullSurahFile = File(surahDir, "surah_full.mp3")
        if (fullSurahFile.exists() && fullSurahFile.length() > 10_000L) {
            return fullSurahFile
        }
        return File(surahDir, "ayah_${ayahInSurah.toString().padStart(3, '0')}.mp3")
    }

    fun isSurahTextDownloaded(surahNumber: Int): Boolean {
        val file = surahTextFile(surahNumber)
        return file.exists() && file.length() > 120L
    }

    fun isSurahAudioDownloaded(reciterId: String, surahNumber: Int, expectedAyahs: Int): Boolean {
        val surahDir = File(File(quranAudioDir, reciterId), "surah_${surahNumber.toString().padStart(3, '0')}")
        if (!surahDir.exists()) return false
        val fullSurahFile = File(surahDir, "surah_full.mp3")
        if (fullSurahFile.exists() && fullSurahFile.length() > 10_000L) return true
        val validFiles = surahDir.listFiles()?.count { it.extension == "mp3" && it.length() > 2048L } ?: 0
        return expectedAyahs > 0 && validFiles >= expectedAyahs
    }

    fun refreshStorageSummary(reciterId: String = currentReciterId): OfflineStorageSummary {
        currentReciterId = reciterId
        ensureOfflineContentPacksStored()

        val downloadedTextSurahs = mutableSetOf<Int>()
        var textBytes = 0L
        quranTextDir.listFiles()?.forEach { f ->
            if (f.name.startsWith("surah_") && f.extension == "json" && f.length() > 120L) {
                val num = f.name.removePrefix("surah_").removeSuffix(".json").toIntOrNull()
                if (num != null && num in 1..114) {
                    downloadedTextSurahs.add(num)
                    textBytes += f.length()
                }
            } else if (f.name == "surah_index.json") {
                textBytes += f.length()
            }
        }

        val downloadedAudioSurahs = mutableSetOf<Int>()
        var audioBytes = 0L
        quranAudioDir.listFiles()?.forEach { reciterDir ->
            if (reciterDir.isDirectory) {
                reciterDir.listFiles()?.forEach { sDir ->
                    if (sDir.isDirectory && sDir.name.startsWith("surah_")) {
                        val surahNum = sDir.name.removePrefix("surah_").toIntOrNull()
                        val files = sDir.listFiles().orEmpty()
                        var dirSize = 0L
                        var validCount = 0
                        files.forEach { mp3 ->
                            if (mp3.extension == "mp3" && mp3.length() > 2048L) {
                                dirSize += mp3.length()
                                validCount++
                            }
                        }
                        val hasFullSurah = files.any { it.name == "surah_full.mp3" && it.length() > 10_000L }
                        audioBytes += dirSize
                        if (reciterDir.name == reciterId && surahNum != null && validCount > 0) {
                            val expectedCount = getExpectedAyahCount(surahNum)
                            if (hasFullSurah || (expectedCount in 1..validCount)) {
                                downloadedAudioSurahs.add(surahNum)
                            }
                        }
                    }
                }
            }
        }

        val adhanList = IslamicContentProvider.adhanVoices.map { voice ->
            val f = getAdhanFile(voice.id)
            val ok = f.exists() && f.length() > 15_000L
            AdhanOfflineInfo(
                voice = voice,
                isDownloaded = ok,
                fileSizeBytes = if (ok) f.length() else 0L
            )
        }
        val adhanBytes = adhanList.sumOf { it.fileSizeBytes }
        val adhanCount = adhanList.count { it.isDownloaded }

        val adhkarFile = File(packsDir, "adhkar_pack_v1.json")
        val eduFile = File(packsDir, "education_pack_v1.json")

        val summary = OfflineStorageSummary(
            quranTextSurahsDownloaded = downloadedTextSurahs.size,
            quranTextBytes = textBytes,
            quranAudioSurahsDownloaded = downloadedAudioSurahs.size,
            quranAudioBytes = audioBytes,
            adhanDownloadedCount = adhanCount,
            adhanBytes = adhanBytes,
            adhkarPackReady = adhkarFile.exists() && adhkarFile.length() > 500L,
            adhkarPackBytes = if (adhkarFile.exists()) adhkarFile.length() else 0L,
            educationPackReady = eduFile.exists() && eduFile.length() > 500L,
            educationPackBytes = if (eduFile.exists()) eduFile.length() else 0L,
            availableDeviceBytes = getAvailableDeviceBytes(),
            downloadedQuranSurahNumbers = downloadedTextSurahs,
            downloadedAudioSurahNumbers = downloadedAudioSurahs,
            adhanFiles = adhanList
        )
        _storageSummary.value = summary
        return summary
    }

    fun pauseActiveDownload() {
        if (_taskState.value.status == DownloadTaskStatus.DOWNLOADING) {
            pauseRequested = true
            _taskState.value = _taskState.value.copy(status = DownloadTaskStatus.PAUSED)
        }
    }

    fun resumeActiveDownload() {
        if (_taskState.value.status == DownloadTaskStatus.PAUSED) {
            pauseRequested = false
            _taskState.value = _taskState.value.copy(status = DownloadTaskStatus.DOWNLOADING)
        }
    }

    fun cancelActiveDownload() {
        cancelRequested = true
        pauseRequested = false
        _taskState.value = DownloadTaskState(status = DownloadTaskStatus.IDLE)
    }

    private suspend fun awaitIfPaused(): Boolean {
        while (pauseRequested && !cancelRequested) {
            delay(250L)
        }
        return !cancelRequested
    }

    suspend fun downloadFullQuranText(
        overwriteExisting: Boolean = false
    ): Result<Int> = withContext(Dispatchers.IO) {
        if (!hasSufficientStorage(8L * 1024L * 1024L)) {
            val msg = "المساحة التخزينية غير كافية لتحميل القرآن الكريم كاملاً."
            _taskState.value = DownloadTaskState(
                kind = DownloadTaskKind.QURAN_TEXT,
                status = DownloadTaskStatus.FAILED,
                errorMessage = msg
            )
            return@withContext Result.failure(IllegalStateException(msg))
        }

        cancelRequested = false
        pauseRequested = false
        val alreadyCount = refreshStorageSummary().quranTextSurahsDownloaded
        if (!overwriteExisting && alreadyCount == 114) {
            _taskState.value = DownloadTaskState(
                kind = DownloadTaskKind.QURAN_TEXT,
                status = DownloadTaskStatus.COMPLETED,
                currentTitle = "114 / 114",
                completedItems = 114,
                totalItems = 114,
                downloadedBytes = _storageSummary.value.quranTextBytes
            )
            return@withContext Result.success(114)
        }

        try {
            _taskState.value = DownloadTaskState(
                kind = DownloadTaskKind.QURAN_TEXT,
                status = DownloadTaskStatus.DOWNLOADING,
                currentTitle = "النص العثماني (1/3)",
                completedItems = 0,
                totalItems = 114
            )
            val arRes = alQuranApi.getFullQuranEdition("quran-uthmani")
            val arSurahs = arRes.data?.surahs
            if (arSurahs.isNullOrEmpty() || arSurahs.size != 114) {
                throw IllegalStateException("Quran Arabic text verification failed (expected 114 Surahs).")
            }

            if (!awaitIfPaused()) return@withContext Result.failure(IllegalStateException("Cancelled"))
            _taskState.value = _taskState.value.copy(currentTitle = "الترجمة المعتمدة (2/3)", completedItems = 25)
            val enSurahs = try {
                alQuranApi.getFullQuranEdition("en.sahih").data?.surahs.orEmpty()
            } catch (_: Exception) {
                emptyList()
            }

            if (!awaitIfPaused()) return@withContext Result.failure(IllegalStateException("Cancelled"))
            _taskState.value = _taskState.value.copy(currentTitle = "التفسير الميسر (3/3)", completedItems = 50)
            val tafsirSurahs = try {
                alQuranApi.getFullQuranEdition("ar.muyassar").data?.surahs.orEmpty()
            } catch (_: Exception) {
                emptyList()
            }

            val indexArr = JSONArray()
            var savedBytes = 0L
            arSurahs.forEachIndexed { idx, arSurah ->
                if (!awaitIfPaused()) return@withContext Result.failure(IllegalStateException("Cancelled"))
                val target = surahTextFile(arSurah.number)
                val enSurah = enSurahs.getOrNull(idx)
                val tafsirSurah = tafsirSurahs.getOrNull(idx)

                indexArr.put(
                    JSONObject().apply {
                        put("number", arSurah.number)
                        put("arabicName", arSurah.name)
                        put("englishName", arSurah.englishName)
                        put("englishTranslation", arSurah.englishNameTranslation)
                        put("revelationType", arSurah.revelationType)
                        put("numberOfAyahs", arSurah.ayahs.size)
                    }
                )

                if (overwriteExisting || !target.exists() || target.length() <= 120L) {
                    val ayahsArr = JSONArray()
                    arSurah.ayahs.forEachIndexed { aIdx, arAyah ->
                        ayahsArr.put(
                            JSONObject().apply {
                                put("numberInSurah", arAyah.numberInSurah)
                                put("globalNumber", arAyah.number)
                                put("arabicText", arAyah.text)
                                put("englishTranslation", enSurah?.ayahs?.getOrNull(aIdx)?.text.orEmpty())
                                put("arabicTafsir", tafsirSurah?.ayahs?.getOrNull(aIdx)?.text.orEmpty())
                            }
                        )
                    }
                    val surahJson = JSONObject().apply {
                        put("number", arSurah.number)
                        put("arabicName", arSurah.name)
                        put("englishName", arSurah.englishName)
                        put("englishTranslation", arSurah.englishNameTranslation)
                        put("revelationType", arSurah.revelationType)
                        put("numberOfAyahs", arSurah.ayahs.size)
                        put("ayahs", ayahsArr)
                    }
                    target.writeText(surahJson.toString())
                }
                savedBytes += target.length()

                if (idx % 6 == 0 || idx == arSurahs.lastIndex) {
                    _taskState.value = DownloadTaskState(
                        kind = DownloadTaskKind.QURAN_TEXT,
                        status = if (pauseRequested) DownloadTaskStatus.PAUSED else DownloadTaskStatus.DOWNLOADING,
                        currentTitle = arSurah.name,
                        completedItems = idx + 1,
                        totalItems = 114,
                        downloadedBytes = savedBytes
                    )
                }
            }

            File(quranTextDir, "surah_index.json").writeText(indexArr.toString())
            val summary = refreshStorageSummary()
            _taskState.value = DownloadTaskState(
                kind = DownloadTaskKind.QURAN_TEXT,
                status = DownloadTaskStatus.COMPLETED,
                currentTitle = "114 / 114",
                completedItems = 114,
                totalItems = 114,
                downloadedBytes = summary.quranTextBytes
            )
            Result.success(114)
        } catch (e: Exception) {
            Log.e(TAG, "downloadFullQuranText failed", e)
            _taskState.value = DownloadTaskState(
                kind = DownloadTaskKind.QURAN_TEXT,
                status = DownloadTaskStatus.FAILED,
                errorMessage = e.localizedMessage ?: "تعذر تحميل نص القرآن الكريم."
            )
            Result.failure(e)
        }
    }

    suspend fun downloadSingleSurahText(surahNumber: Int): Result<SurahDetail> = withContext(Dispatchers.IO) {
        try {
            val editions = "quran-uthmani,en.sahih,ar.muyassar"
            val response = alQuranApi.getSurahWithEditions(surahNumber, editions)
            val edList = response.data
            if (edList.isEmpty()) {
                return@withContext Result.failure(IllegalStateException("Empty Surah response"))
            }
            val arabicEd = edList.firstOrNull { it.edition.identifier == "quran-uthmani" } ?: edList[0]
            if (arabicEd.ayahs.isEmpty() || arabicEd.ayahs.size != arabicEd.numberOfAyahs) {
                return@withContext Result.failure(IllegalStateException("Incomplete Surah text"))
            }
            val englishEd = edList.firstOrNull { it.edition.identifier == "en.sahih" }
            val tafsirEd = edList.firstOrNull { it.edition.identifier == "ar.muyassar" }

            val ayahsArr = JSONArray()
            val ayahItems = arabicEd.ayahs.mapIndexed { idx, ar ->
                val enText = englishEd?.ayahs?.getOrNull(idx)?.text.orEmpty()
                val tafsirText = tafsirEd?.ayahs?.getOrNull(idx)?.text.orEmpty()
                ayahsArr.put(
                    JSONObject().apply {
                        put("numberInSurah", ar.numberInSurah)
                        put("globalNumber", ar.number)
                        put("arabicText", ar.text)
                        put("englishTranslation", enText)
                        put("arabicTafsir", tafsirText)
                    }
                )
                val localAudio = getLocalAyahAudioFile(currentReciterId, surahNumber, ar.numberInSurah)
                    .takeIf { it.exists() && it.length() > 2048L }?.absolutePath
                AyahItem(
                    numberInSurah = ar.numberInSurah,
                    globalNumber = ar.number,
                    arabicText = ar.text,
                    englishTranslation = enText,
                    arabicTafsir = tafsirText,
                    audioUrl = NoorixRepository.resolveAyahAudioUrl(
                        reciterId = currentReciterId,
                        surahNumber = surahNumber,
                        ayahInSurah = ar.numberInSurah,
                        globalAyahNumber = ar.number
                    ),
                    localAudioPath = localAudio
                )
            }

            val surahJson = JSONObject().apply {
                put("number", arabicEd.number)
                put("arabicName", arabicEd.name)
                put("englishName", arabicEd.englishName)
                put("englishTranslation", arabicEd.englishNameTranslation)
                put("revelationType", arabicEd.revelationType)
                put("numberOfAyahs", arabicEd.numberOfAyahs)
                put("ayahs", ayahsArr)
            }
            surahTextFile(surahNumber).writeText(surahJson.toString())
            refreshStorageSummary()

            val summary = SurahSummary(
                number = arabicEd.number,
                arabicName = arabicEd.name,
                englishName = arabicEd.englishName,
                englishTranslation = arabicEd.englishNameTranslation,
                revelationType = arabicEd.revelationType,
                numberOfAyahs = arabicEd.numberOfAyahs
            )
            Result.success(SurahDetail(summary = summary, reciterId = currentReciterId, ayahs = ayahItems))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadSurahAudio(
        surahNumber: Int,
        reciterId: String,
        trackProgress: Boolean = true
    ): Result<Int> = withContext(Dispatchers.IO) {
        currentReciterId = reciterId
        if (!hasSufficientStorage(5L * 1024L * 1024L)) {
            val msg = "المساحة التخزينية غير كافية لتحميل تلاوة السورة."
            if (trackProgress) {
                _taskState.value = DownloadTaskState(
                    kind = DownloadTaskKind.QURAN_SURAH_AUDIO,
                    status = DownloadTaskStatus.FAILED,
                    errorMessage = msg
                )
            }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        if (trackProgress) {
            cancelRequested = false
            pauseRequested = false
        }

        try {
            // Ensure Surah text + global Ayah numbers exist locally first
            val detail = loadOfflineSurahDetail(surahNumber, reciterId)
                ?: downloadSingleSurahText(surahNumber).getOrThrow()

            val surahDir = File(File(quranAudioDir, reciterId), "surah_${surahNumber.toString().padStart(3, '0')}").apply {
                mkdirs()
            }

            var downloadedBytes = 0L
            val reciterInfo = IslamicContentProvider.quranReciters.firstOrNull { it.editionId == reciterId }
            val isFullSurahTemplate = reciterInfo != null &&
                reciterInfo.ayahCdnBaseUrl.isBlank() &&
                reciterInfo.surahMp3Template.isNotBlank()

            if (isFullSurahTemplate) {
                val target = File(surahDir, "surah_full.mp3")
                val audioUrl = NoorixRepository.resolveAyahAudioUrl(
                    reciterId = reciterId,
                    surahNumber = surahNumber,
                    ayahInSurah = 1,
                    globalAyahNumber = detail.ayahs.firstOrNull()?.globalNumber ?: 1
                )
                if (!target.exists() || target.length() <= 10_000L) {
                    downloadAndVerifyAudioFile(audioUrl, target, minBytes = 10_000L) { pct, bytes ->
                        if (trackProgress) {
                            _taskState.value = DownloadTaskState(
                                kind = DownloadTaskKind.QURAN_SURAH_AUDIO,
                                status = if (pauseRequested) DownloadTaskStatus.PAUSED else DownloadTaskStatus.DOWNLOADING,
                                currentTitle = "${detail.summary.arabicName} ($pct%)",
                                completedItems = pct,
                                totalItems = 100,
                                downloadedBytes = bytes
                            )
                        }
                    }.getOrThrow()
                }
                downloadedBytes = target.length()
            } else {
                detail.ayahs.forEachIndexed { idx, ayah ->
                    if (!awaitIfPaused()) return@withContext Result.failure(IllegalStateException("Cancelled"))
                    val target = File(surahDir, "ayah_${ayah.numberInSurah.toString().padStart(3, '0')}.mp3")
                    if (!target.exists() || target.length() <= 2048L) {
                        val audioUrl = NoorixRepository.resolveAyahAudioUrl(
                            reciterId = reciterId,
                            surahNumber = surahNumber,
                            ayahInSurah = ayah.numberInSurah,
                            globalAyahNumber = ayah.globalNumber,
                            apiAudioUrl = ayah.audioUrl
                        )
                        downloadAndVerifyAudioFile(audioUrl, target, minBytes = 2048L).getOrThrow()
                    }
                    downloadedBytes += target.length()

                    if (trackProgress) {
                        _taskState.value = DownloadTaskState(
                            kind = DownloadTaskKind.QURAN_SURAH_AUDIO,
                            status = if (pauseRequested) DownloadTaskStatus.PAUSED else DownloadTaskStatus.DOWNLOADING,
                            currentTitle = "${detail.summary.arabicName} (${idx + 1}/${detail.ayahs.size})",
                            completedItems = idx + 1,
                            totalItems = detail.ayahs.size,
                            downloadedBytes = downloadedBytes
                        )
                    }
                }
            }

            refreshStorageSummary(reciterId)
            if (trackProgress) {
                _taskState.value = DownloadTaskState(
                    kind = DownloadTaskKind.QURAN_SURAH_AUDIO,
                    status = DownloadTaskStatus.COMPLETED,
                    currentTitle = detail.summary.arabicName,
                    completedItems = detail.ayahs.size,
                    totalItems = detail.ayahs.size,
                    downloadedBytes = downloadedBytes
                )
            }
            Result.success(detail.ayahs.size)
        } catch (e: Exception) {
            Log.e(TAG, "downloadSurahAudio failed for surah=$surahNumber", e)
            if (trackProgress) {
                _taskState.value = DownloadTaskState(
                    kind = DownloadTaskKind.QURAN_SURAH_AUDIO,
                    status = DownloadTaskStatus.FAILED,
                    errorMessage = e.localizedMessage ?: "تعذر تحميل الصوت."
                )
            }
            Result.failure(e)
        }
    }

    suspend fun downloadAdhanVoice(
        voice: AdhanVoice,
        trackProgress: Boolean = true
    ): Result<File> = withContext(Dispatchers.IO) {
        if (!hasSufficientStorage(2L * 1024L * 1024L)) {
            val msg = "المساحة التخزينية غير كافية لتحميل الأذان."
            if (trackProgress) {
                _taskState.value = DownloadTaskState(
                    kind = DownloadTaskKind.ADHAN_AUDIO,
                    status = DownloadTaskStatus.FAILED,
                    errorMessage = msg
                )
            }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        val target = File(adhanAudioDir, "adhan_${voice.id}.mp3")
        if (target.exists() && target.length() > 15_000L) {
            refreshStorageSummary()
            return@withContext Result.success(target)
        }

        if (trackProgress) {
            _taskState.value = DownloadTaskState(
                kind = DownloadTaskKind.ADHAN_AUDIO,
                status = DownloadTaskStatus.DOWNLOADING,
                currentTitle = voice.nameAr,
                completedItems = 0,
                totalItems = 100
            )
        }

        val res = downloadAndVerifyAudioFile(
            url = voice.audioUrl,
            targetFile = target,
            minBytes = 15_000L,
            onProgressPercent = { pct, bytes ->
                if (trackProgress) {
                    _taskState.value = DownloadTaskState(
                        kind = DownloadTaskKind.ADHAN_AUDIO,
                        status = DownloadTaskStatus.DOWNLOADING,
                        currentTitle = voice.nameAr,
                        completedItems = pct,
                        totalItems = 100,
                        downloadedBytes = bytes
                    )
                }
            }
        )

        refreshStorageSummary()
        res.fold(
            onSuccess = { file ->
                if (trackProgress) {
                    _taskState.value = DownloadTaskState(
                        kind = DownloadTaskKind.ADHAN_AUDIO,
                        status = DownloadTaskStatus.COMPLETED,
                        currentTitle = voice.nameAr,
                        completedItems = 100,
                        totalItems = 100,
                        downloadedBytes = file.length()
                    )
                }
                Result.success(file)
            },
            onFailure = { err ->
                if (trackProgress) {
                    _taskState.value = DownloadTaskState(
                        kind = DownloadTaskKind.ADHAN_AUDIO,
                        status = DownloadTaskStatus.FAILED,
                        errorMessage = err.localizedMessage ?: "تعذر التحقق من ملف الأذان."
                    )
                }
                Result.failure(err)
            }
        )
    }

    suspend fun downloadEverythingForOffline(
        reciterId: String,
        includeShortSurahsAudio: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val requiredEstimate = if (includeShortSurahsAudio) 45L * 1024L * 1024L else 16L * 1024L * 1024L
        if (!hasSufficientStorage(requiredEstimate)) {
            val msg = "المساحة المتاحة على الجهاز غير كافية للتحميل الشامل."
            _taskState.value = DownloadTaskState(
                kind = DownloadTaskKind.EVERYTHING,
                status = DownloadTaskStatus.FAILED,
                errorMessage = msg
            )
            return@withContext Result.failure(IllegalStateException(msg))
        }

        cancelRequested = false
        pauseRequested = false

        try {
            ensureOfflineContentPacksStored()

            // 1. Quran Full Text (114 Surahs)
            downloadFullQuranText(overwriteExisting = false).getOrThrow()

            // 2. All 4 Adhan voices
            val voices = IslamicContentProvider.adhanVoices
            voices.forEachIndexed { idx, voice ->
                if (!awaitIfPaused()) return@withContext Result.failure(IllegalStateException("Cancelled"))
                _taskState.value = DownloadTaskState(
                    kind = DownloadTaskKind.EVERYTHING,
                    status = DownloadTaskStatus.DOWNLOADING,
                    currentTitle = voice.nameAr,
                    completedItems = idx,
                    totalItems = voices.size
                )
                downloadAdhanVoice(voice, trackProgress = false).getOrThrow()
            }

            // 3. Optional Essential Prayer Surahs Audio (Al-Fatihah + Juz Amma 97..114)
            if (includeShortSurahsAudio) {
                val surahs = listOf(1) + (97..114).toList()
                surahs.forEachIndexed { idx, surahNum ->
                    if (!awaitIfPaused()) return@withContext Result.failure(IllegalStateException("Cancelled"))
                    _taskState.value = DownloadTaskState(
                        kind = DownloadTaskKind.EVERYTHING,
                        status = DownloadTaskStatus.DOWNLOADING,
                        currentTitle = "تلاوة سورة $surahNum",
                        completedItems = idx,
                        totalItems = surahs.size
                    )
                    downloadSurahAudio(surahNum, reciterId, trackProgress = false).getOrThrow()
                }
            }

            val summary = refreshStorageSummary(reciterId)
            _taskState.value = DownloadTaskState(
                kind = DownloadTaskKind.EVERYTHING,
                status = DownloadTaskStatus.COMPLETED,
                currentTitle = "اكتمل التجهيز أوفلاين",
                completedItems = 100,
                totalItems = 100,
                downloadedBytes = summary.totalDownloadedBytes
            )
            Result.success(Unit)
        } catch (e: Exception) {
            _taskState.value = DownloadTaskState(
                kind = DownloadTaskKind.EVERYTHING,
                status = DownloadTaskStatus.FAILED,
                errorMessage = e.localizedMessage ?: "توقف التحميل الشامل بسبب خطأ في الاتصال."
            )
            Result.failure(e)
        }
    }

    fun loadOfflineSurahIndex(): List<SurahSummary>? {
        val indexFile = File(quranTextDir, "surah_index.json")
        if (!indexFile.exists()) return null
        return try {
            val arr = JSONArray(indexFile.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        SurahSummary(
                            number = obj.getInt("number"),
                            arabicName = obj.getString("arabicName"),
                            englishName = obj.getString("englishName"),
                            englishTranslation = obj.getString("englishTranslation"),
                            revelationType = obj.getString("revelationType"),
                            numberOfAyahs = obj.getInt("numberOfAyahs")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    fun loadOfflineSurahDetail(surahNumber: Int, reciterId: String): SurahDetail? {
        val file = surahTextFile(surahNumber)
        if (!file.exists()) return null
        return try {
            val obj = JSONObject(file.readText())
            val summary = SurahSummary(
                number = obj.getInt("number"),
                arabicName = obj.getString("arabicName"),
                englishName = obj.getString("englishName"),
                englishTranslation = obj.getString("englishTranslation"),
                revelationType = obj.getString("revelationType"),
                numberOfAyahs = obj.getInt("numberOfAyahs")
            )
            val ayahsArr = obj.getJSONArray("ayahs")
            if (ayahsArr.length() != summary.numberOfAyahs || ayahsArr.length() == 0) {
                return null
            }
            val ayahs = buildList {
                for (i in 0 until ayahsArr.length()) {
                    val a = ayahsArr.getJSONObject(i)
                    val numInSurah = a.getInt("numberInSurah")
                    val globalNum = a.getInt("globalNumber")
                    val localFile = getLocalAyahAudioFile(reciterId, surahNumber, numInSurah)
                    val localPath = if (localFile.exists() && localFile.length() > 2048L) {
                        localFile.absolutePath
                    } else {
                        null
                    }
                    add(
                        AyahItem(
                            numberInSurah = numInSurah,
                            globalNumber = globalNum,
                            arabicText = a.getString("arabicText"),
                            englishTranslation = a.optString("englishTranslation"),
                            arabicTafsir = a.optString("arabicTafsir"),
                            audioUrl = NoorixRepository.resolveAyahAudioUrl(
                                reciterId = reciterId,
                                surahNumber = surahNumber,
                                ayahInSurah = numInSurah,
                                globalAyahNumber = globalNum
                            ),
                            localAudioPath = localPath
                        )
                    )
                }
            }
            SurahDetail(summary = summary, reciterId = reciterId, ayahs = ayahs)
        } catch (_: Exception) {
            null
        }
    }

    fun searchOfflineVerses(keyword: String): List<VerseSearchMatch> {
        val clean = normalizeArabicForSearch(keyword.trim())
        if (clean.length < 2) return emptyList()
        val matches = mutableListOf<VerseSearchMatch>()
        for (surahNum in 1..114) {
            val file = surahTextFile(surahNum)
            if (!file.exists()) continue
            try {
                val obj = JSONObject(file.readText())
                val arName = obj.getString("arabicName")
                val enName = obj.getString("englishName")
                val ayahs = obj.getJSONArray("ayahs")
                for (i in 0 until ayahs.length()) {
                    val a = ayahs.getJSONObject(i)
                    val arText = a.getString("arabicText")
                    val enText = a.optString("englishTranslation")
                    val normAr = normalizeArabicForSearch(arText)
                    if (normAr.contains(clean, ignoreCase = true) ||
                        enText.contains(keyword.trim(), ignoreCase = true)
                    ) {
                        matches.add(
                            VerseSearchMatch(
                                surahNumber = surahNum,
                                surahEnglishName = enName,
                                surahArabicName = arName,
                                ayahNumberInSurah = a.getInt("numberInSurah"),
                                textSnippet = arText
                            )
                        )
                        if (matches.size >= 30) return matches
                    }
                }
            } catch (_: Exception) {
            }
        }
        return matches
    }

    fun deleteAdhanAudio(voiceId: String) {
        File(adhanAudioDir, "adhan_$voiceId.mp3").delete()
        File(context.filesDir, "adhan_cache_$voiceId.mp3").delete()
        refreshStorageSummary()
    }

    fun deleteSurahAudio(reciterId: String, surahNumber: Int) {
        val surahDir = File(File(quranAudioDir, reciterId), "surah_${surahNumber.toString().padStart(3, '0')}")
        surahDir.deleteRecursively()
        refreshStorageSummary(reciterId)
    }

    fun deleteAllQuranAudio() {
        quranAudioDir.deleteRecursively()
        quranAudioDir.mkdirs()
        refreshStorageSummary()
    }

    fun deleteAllQuranText() {
        quranTextDir.deleteRecursively()
        quranTextDir.mkdirs()
        refreshStorageSummary()
    }

    private fun surahTextFile(surahNumber: Int): File {
        return File(quranTextDir, "surah_${surahNumber.toString().padStart(3, '0')}.json")
    }

    private fun getExpectedAyahCount(surahNumber: Int): Int {
        val file = surahTextFile(surahNumber)
        if (!file.exists()) return -1
        return try {
            JSONObject(file.readText()).optInt("numberOfAyahs", -1)
        } catch (_: Exception) {
            -1
        }
    }

    private fun downloadAndVerifyAudioFile(
        url: String,
        targetFile: File,
        minBytes: Long,
        onProgressPercent: ((Int, Long) -> Unit)? = null
    ): Result<File> {
        val tempFile = File(targetFile.parentFile, "${targetFile.name}.part")
        return try {
            val request = Request.Builder().url(url).build()
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return Result.failure(IllegalStateException("HTTP ${response.code} downloading audio"))
                }
                val body = response.body ?: return Result.failure(IllegalStateException("Empty response body"))
                val totalLen = body.contentLength()
                var totalRead = 0L
                val buf = ByteArray(8192)
                body.byteStream().use { input ->
                    tempFile.outputStream().use { output ->
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            output.write(buf, 0, read)
                            totalRead += read
                            if (totalLen > 0 && onProgressPercent != null) {
                                val pct = ((totalRead * 100L) / totalLen).toInt().coerceIn(0, 100)
                                onProgressPercent(pct, totalRead)
                            }
                        }
                    }
                }
            }
            if (!verifyAudioFileIntegrity(tempFile, minBytes)) {
                tempFile.delete()
                return Result.failure(IllegalStateException("Corrupted or non-audio file rejected"))
            }
            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            Result.success(targetFile)
        } catch (e: Exception) {
            tempFile.delete()
            Result.failure(e)
        }
    }

    fun verifyAudioFileIntegrity(file: File, minBytes: Long): Boolean {
        if (!file.exists() || file.length() < minBytes) return false
        return try {
            val header = ByteArray(32)
            val count = file.inputStream().use { it.read(header) }
            if (count < 4) return false
            val ascii = String(header, 0, count, Charsets.US_ASCII).lowercase(Locale.US)
            if (ascii.contains("<html") || ascii.contains("<!doc") || ascii.trimStart().startsWith("{")) {
                return false
            }
            // Check MP3 ID3 tag ("ID3") or MPEG frame sync (0xFF 0xE0..0xFF)
            val hasId3 = header[0] == 'I'.code.toByte() &&
                header[1] == 'D'.code.toByte() &&
                header[2] == '3'.code.toByte()
            val hasMp3Sync = (header[0].toInt() and 0xFF) == 0xFF &&
                (header[1].toInt() and 0xE0) == 0xE0
            hasId3 || hasMp3Sync
        } catch (_: Exception) {
            false
        }
    }

    private fun normalizeArabicForSearch(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            when (ch) {
                in '\u064B'..'\u065F', '\u0670', '\u0640' -> Unit // strip harakat & tatweel
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ى' -> sb.append('ي')
                'ة' -> sb.append('ه')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }
}
