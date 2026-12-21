package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.model.AdhanVoice
import com.example.data.model.ApkReleaseAsset
import com.example.data.model.ApkReleaseInfo
import com.example.data.model.AyahItem
import com.example.data.model.PrayerName
import com.example.data.model.PrayerSchedule
import com.example.data.model.PrayerTimeEntry
import com.example.data.model.SurahDetail
import com.example.data.model.SurahSummary
import com.example.data.model.VerseSearchMatch
import com.example.data.network.AlAdhanApiService
import com.example.data.network.AlAdhanDataDto
import com.example.data.network.AlQuranCloudApiService
import com.example.data.network.GitHubPagesReleaseInfoDto
import com.example.data.network.GitHubReleaseDto
import com.example.data.network.GitHubReleasesApiService
import com.example.data.network.SurahEditionsResponseDto
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private const val TAG = "NoorixRepository"

class NoorixRepository(private val context: Context) {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    internal val httpClient: OkHttpClient
        get() = okHttpClient

    private val alAdhanApi: AlAdhanApiService = Retrofit.Builder()
        .baseUrl("https://api.aladhan.com/v1/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(AlAdhanApiService::class.java)

    private val alQuranApi: AlQuranCloudApiService = Retrofit.Builder()
        .baseUrl("https://api.alquran.cloud/v1/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(AlQuranCloudApiService::class.java)

    private val gitHubReleasesApi: GitHubReleasesApiService = Retrofit.Builder()
        .baseUrl("https://api.github.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(GitHubReleasesApiService::class.java)

    private val prayerCacheFile = File(context.filesDir, "cached_prayer_schedule.json")
    private val surahListCacheFile = File(context.filesDir, "cached_surahs.json")

    val downloadManager = OfflineDownloadManager(context, okHttpClient, alQuranApi)

    suspend fun fetchPrayerSchedule(
        latitude: Double,
        longitude: Double,
        locationLabel: String,
        methodId: Int,
        asrSchoolId: Int = 0,
        dstOffsetHours: Int = 0,
        isOnline: Boolean = true
    ): Result<PrayerSchedule> = withContext(Dispatchers.IO) {
        if (isOnline) {
            try {
                val timestampSeconds = System.currentTimeMillis() / 1000L
                val response = alAdhanApi.getTimingsByCoordinates(
                    timestampSeconds = timestampSeconds,
                    latitude = latitude,
                    longitude = longitude,
                    method = methodId,
                    school = asrSchoolId
                )
                val data = response.data ?: return@withContext Result.failure(
                    IllegalStateException("Prayer API returned empty data.")
                )
                val schedule = mapPrayerSchedule(
                    data = data,
                    locationLabel = locationLabel,
                    latitude = latitude,
                    longitude = longitude,
                    methodId = methodId,
                    dstOffsetHours = 0,
                    isFromCache = false
                )
                savePrayerCache(data, locationLabel, latitude, longitude, methodId, asrSchoolId)
                return@withContext Result.success(schedule)
            } catch (e: Exception) {
                Log.w(TAG, "fetchPrayerSchedule online call failed, using offline fallback", e)
            }
        }

        // Offline or network error: check exact matching cache for today first, else compute locally
        val cached = loadMatchingPrayerCache(latitude, longitude, methodId, asrSchoolId, 0)
        if (cached != null) {
            Result.success(cached)
        } else {
            val localCalculated = OfflinePrayerCalculator.calculateSchedule(
                latitude = latitude,
                longitude = longitude,
                locationLabel = locationLabel,
                methodId = methodId,
                asrSchoolId = asrSchoolId,
                dstOffsetHours = 0
            )
            Result.success(localCalculated)
        }
    }

    suspend fun fetchPrayerScheduleByCityName(
        city: String,
        country: String,
        methodId: Int,
        asrSchoolId: Int = 0,
        dstOffsetHours: Int = 0
    ): Result<PrayerSchedule> = withContext(Dispatchers.IO) {
        try {
            val response = alAdhanApi.getTimingsByCity(
                city = city.trim(),
                country = country.trim(),
                method = methodId,
                school = asrSchoolId
            )
            val data = response.data ?: return@withContext Result.failure(
                IllegalStateException("City not found in prayer schedule API.")
            )
            val resolvedLat = data.meta?.latitude?.takeIf { it != 0.0 } ?: 0.0
            val resolvedLng = data.meta?.longitude?.takeIf { it != 0.0 } ?: 0.0
            val label = if (country.isNotBlank()) "$city, $country" else city
            val schedule = mapPrayerSchedule(
                data = data,
                locationLabel = label,
                latitude = resolvedLat,
                longitude = resolvedLng,
                methodId = methodId,
                dstOffsetHours = 0,
                isFromCache = false
            )
            if (resolvedLat != 0.0 || resolvedLng != 0.0) {
                savePrayerCache(data, label, resolvedLat, resolvedLng, methodId, asrSchoolId)
            }
            Result.success(schedule)
        } catch (e: Exception) {
            Log.e(TAG, "fetchPrayerScheduleByCityName failed", e)
            Result.failure(e)
        }
    }

    fun getCachedAdhanFile(voiceId: String): File {
        return downloadManager.getAdhanFile(voiceId)
    }

    fun isAdhanFileVerified(voiceId: String): Boolean {
        return downloadManager.isAdhanDownloaded(voiceId)
    }

    suspend fun preloadAndVerifyAdhan(voice: AdhanVoice): Result<File> {
        return downloadManager.downloadAdhanVoice(voice, trackProgress = false)
    }

    suspend fun fetchAllSurahs(isOnline: Boolean = true): Result<List<SurahSummary>> = withContext(Dispatchers.IO) {
        val offlineIdx = downloadManager.loadOfflineSurahIndex()
        if (!isOnline) {
            val cached = offlineIdx ?: loadSurahListCache()
            return@withContext if (cached != null) {
                Result.success(cached)
            } else {
                Result.failure(IllegalStateException("Surah index not yet cached offline."))
            }
        }
        try {
            val response = alQuranApi.getAllSurahs()
            val list = response.data.map {
                SurahSummary(
                    number = it.number,
                    arabicName = it.name,
                    englishName = it.englishName,
                    englishTranslation = it.englishNameTranslation,
                    revelationType = it.revelationType,
                    numberOfAyahs = it.numberOfAyahs
                )
            }
            saveSurahListCache(response)
            Result.success(list)
        } catch (e: Exception) {
            Log.e(TAG, "fetchAllSurahs failed", e)
            val cached = offlineIdx ?: loadSurahListCache()
            if (cached != null) {
                Result.success(cached)
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchSurahDetail(
        surahNumber: Int,
        reciterId: String,
        isOnline: Boolean = true
    ): Result<SurahDetail> = withContext(Dispatchers.IO) {
        // 1. Always prefer verified offline Surah store first (instant + includes localAudioPath!)
        val offlineDetail = downloadManager.loadOfflineSurahDetail(surahNumber, reciterId)
        if (offlineDetail != null) {
            return@withContext Result.success(offlineDetail)
        }

        val cacheFile = File(context.filesDir, "cached_surah_${surahNumber}.json")
        if (!isOnline) {
            val cached = loadSurahDetailCache(cacheFile, reciterId)
                ?: VerifiedQuranBundle.getBundledSurah(surahNumber)
            return@withContext if (cached != null) {
                Result.success(cached)
            } else {
                Result.failure(IllegalStateException("هذه السورة غير محملة للاستخدام بدون إنترنت بعد."))
            }
        }

        try {
            val isAlQuranAudioEd = reciterId in alQuranCloudAudioEditions
            val editions = if (isAlQuranAudioEd) {
                "quran-uthmani,en.sahih,ar.muyassar,$reciterId"
            } else {
                "quran-uthmani,en.sahih,ar.muyassar"
            }
            val response = alQuranApi.getSurahWithEditions(surahNumber, editions)
            val detail = mapSurahEditions(response, reciterId)
                ?: return@withContext Result.failure(IllegalStateException("Empty or incomplete Surah response"))
            saveSurahDetailCache(cacheFile, response)
            Result.success(detail)
        } catch (e: Exception) {
            Log.e(TAG, "fetchSurahDetail failed", e)
            val cached = loadSurahDetailCache(cacheFile, reciterId)
                ?: VerifiedQuranBundle.getBundledSurah(surahNumber)
            if (cached != null) {
                Result.success(cached)
            } else {
                Result.failure(e)
            }
        }
    }

    private suspend fun mapSurahEditions(
        response: SurahEditionsResponseDto,
        reciterId: String
    ): SurahDetail? {
        val edList = response.data
        if (edList.isEmpty()) return null
        val arabicEd = edList.firstOrNull { it.edition.identifier == "quran-uthmani" } ?: edList[0]
        if (arabicEd.ayahs.isEmpty() || arabicEd.ayahs.size != arabicEd.numberOfAyahs) {
            return null
        }
        val englishEd = edList.firstOrNull { it.edition.identifier == "en.sahih" }
        val tafsirEd = edList.firstOrNull { it.edition.identifier == "ar.muyassar" }
        val audioEd = edList.firstOrNull { it.edition.identifier == reciterId }

        val verifiedText = UthmaniTextStore.getSurahText(context, arabicEd.number)
        val ayahs = arabicEd.ayahs.mapIndexed { idx, ar ->
            val enText = englishEd?.ayahs?.getOrNull(idx)?.text.orEmpty()
            val tafsirText = tafsirEd?.ayahs?.getOrNull(idx)?.text.orEmpty()
            val audioUrl = resolveAyahAudioUrl(
                reciterId = reciterId,
                surahNumber = arabicEd.number,
                ayahInSurah = ar.numberInSurah,
                globalAyahNumber = ar.number,
                apiAudioUrl = audioEd?.ayahs?.getOrNull(idx)?.audio
            )
            val localFile = downloadManager.getLocalAyahAudioFile(reciterId, arabicEd.number, ar.numberInSurah)
            val localPath = if (localFile.exists() && localFile.length() > 2048L) localFile.absolutePath else null

            AyahItem(
                numberInSurah = ar.numberInSurah,
                globalNumber = ar.number,
                arabicText = verifiedText[ar.numberInSurah] ?: ar.text,
                englishTranslation = enText,
                arabicTafsir = tafsirText,
                audioUrl = audioUrl,
                localAudioPath = localPath
            )
        }

        val summary = SurahSummary(
            number = arabicEd.number,
            arabicName = arabicEd.name,
            englishName = arabicEd.englishName,
            englishTranslation = arabicEd.englishNameTranslation,
            revelationType = arabicEd.revelationType,
            numberOfAyahs = arabicEd.numberOfAyahs
        )
        return SurahDetail(summary = summary, reciterId = reciterId, ayahs = ayahs)
    }

    private fun saveSurahDetailCache(file: File, dto: SurahEditionsResponseDto) {
        try {
            val json = moshi.adapter(SurahEditionsResponseDto::class.java).toJson(dto)
            file.writeText(json)
        } catch (_: Exception) {
        }
    }

    private suspend fun loadSurahDetailCache(file: File, reciterId: String): SurahDetail? {
        if (!file.exists()) return null
        return try {
            val dto = moshi.adapter(SurahEditionsResponseDto::class.java)
                .fromJson(file.readText()) ?: return null
            mapSurahEditions(dto, reciterId)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun searchVerses(keyword: String, isOnline: Boolean = true): Result<List<VerseSearchMatch>> = withContext(Dispatchers.IO) {
        val clean = keyword.trim()
        if (clean.length < 2) return@withContext Result.success(emptyList())

        // Always try local offline search first if full Quran is downloaded, or whenever offline
        val offlineMatches = downloadManager.searchOfflineVerses(clean)
        if (!isOnline || offlineMatches.isNotEmpty()) {
            return@withContext Result.success(offlineMatches)
        }

        try {
            val hasArabic = clean.any { it in '\u0600'..'\u06FF' }
            val edition = if (hasArabic) "quran-uthmani" else "en.sahih"
            val response = alQuranApi.searchQuran(clean, edition)
            val matches = response.data?.matches?.take(25)?.map { m ->
                VerseSearchMatch(
                    surahNumber = m.surah.number,
                    surahEnglishName = m.surah.englishName,
                    surahArabicName = m.surah.name,
                    ayahNumberInSurah = m.numberInSurah,
                    textSnippet = m.text
                )
            }.orEmpty()
            Result.success(matches)
        } catch (e: Exception) {
            Log.e(TAG, "searchVerses failed", e)
            Result.success(offlineMatches)
        }
    }

    suspend fun fetchApkReleases(repoSlug: String): Result<List<ApkReleaseInfo>> = withContext(Dispatchers.IO) {
        val cleaned = repoSlug.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .trim('/')
        val parts = cleaned.split("/").filter { it.isNotBlank() }
        if (parts.size != 2) {
            return@withContext Result.failure(IllegalArgumentException("Invalid GitHub repository format (expected owner/repo)."))
        }
        val (owner, repo) = parts
        var lastError: Exception? = null
        val githubReleases = try {
            val dtos = gitHubReleasesApi.getReleases(owner = owner, repo = repo, perPage = 15)
            parseGitHubApkReleases(dtos)
        } catch (e: Exception) {
            lastError = e
            Log.w(TAG, "fetchApkReleases GitHub Releases check failed for $owner/$repo", e)
            emptyList()
        }
        if (githubReleases.isNotEmpty()) {
            return@withContext Result.success(githubReleases)
        }

        val pagesFallback = fetchVerifiedPagesApk(owner, repo)
        if (pagesFallback != null) {
            return@withContext Result.success(listOf(pagesFallback))
        }

        if (lastError != null) {
            Result.failure(lastError)
        } else {
            Result.success(emptyList())
        }
    }

    private fun fetchVerifiedPagesApk(owner: String, repo: String): ApkReleaseInfo? {
        val pagesBase = "https://${owner.lowercase(Locale.US)}.github.io/$repo/"
        val metadataUrl = "${pagesBase}apk/release-info.json"
        return try {
            val metaReq = Request.Builder().url(metadataUrl).get().build()
            val bodyJson = okHttpClient.newCall(metaReq).execute().use { resp ->
                if (!resp.isSuccessful) return null
                resp.body?.string()
            } ?: return null

            val dto = moshi.adapter(GitHubPagesReleaseInfoDto::class.java).fromJson(bodyJson) ?: return null
            val rawUrl = dto.downloadUrl.trim()
            val resolvedApkUrl = when {
                rawUrl.startsWith("https://") -> rawUrl
                rawUrl.isNotBlank() -> pagesBase + rawUrl.removePrefix("./").removePrefix("/")
                else -> return null
            }
            if (!resolvedApkUrl.endsWith(".apk", ignoreCase = true)) return null

            val headReq = Request.Builder().url(resolvedApkUrl).head().build()
            val contentLength = okHttpClient.newCall(headReq).execute().use { headResp ->
                if (!headResp.isSuccessful) return null
                headResp.header("Content-Length")?.toLongOrNull() ?: dto.sizeBytes
            }

            val tag = dto.tagName.trim().ifBlank { return null }
            val name = dto.fileName.trim().ifBlank { resolvedApkUrl.substringAfterLast("/") }
            ApkReleaseInfo(
                tagName = tag,
                releaseName = dto.releaseName.trim().ifBlank { tag },
                publishedAtIso = dto.publishedAtIso.trim(),
                releaseNotes = dto.releaseNotes.trim(),
                htmlUrl = pagesBase,
                apkAsset = ApkReleaseAsset(
                    name = name,
                    sizeBytes = contentLength.coerceAtLeast(0L),
                    downloadUrl = resolvedApkUrl,
                    downloadCount = 0
                )
            )
        } catch (e: Exception) {
            Log.d(TAG, "Pages hosted APK fallback unavailable for $owner/$repo", e)
            null
        }
    }

    private fun mapPrayerSchedule(
        data: AlAdhanDataDto,
        locationLabel: String,
        latitude: Double,
        longitude: Double,
        methodId: Int,
        dstOffsetHours: Int = 0,
        isFromCache: Boolean
    ): PrayerSchedule {
        val scheduleTimezone = data.meta?.timezone.orEmpty().trim()
        val resolvedTimeZone = OfflinePrayerCalculator.resolveTimeZone(scheduleTimezone)
        val t = data.timings
        val pairs = listOf(
            PrayerName.FAJR to cleanTime(t.fajr),
            PrayerName.SUNRISE to cleanTime(t.sunrise),
            PrayerName.DHUHR to cleanTime(t.dhuhr),
            PrayerName.ASR to cleanTime(t.asr),
            PrayerName.MAGHRIB to cleanTime(t.maghrib),
            PrayerName.ISHA to cleanTime(t.isha)
        )
        val entries = pairs.map { (prayer, time24) ->
            PrayerTimeEntry(
                prayer = prayer,
                time24 = time24,
                timeFormatted = formatTime12h(time24),
                epochMillisToday = parseTodayEpoch(time24, resolvedTimeZone)
            )
        }
        val h = data.date.hijri
        val hijriEn = "${h.weekday.en}, ${h.day} ${h.month.en} ${h.year} AH"
        val hijriAr = "${h.weekday.ar}، ${h.day} ${h.month.ar} ${h.year} هـ"
        return PrayerSchedule(
            locationLabel = locationLabel,
            latitude = latitude,
            longitude = longitude,
            calculationMethodId = methodId,
            gregorianDate = data.date.readable,
            hijriDateEn = hijriEn,
            hijriDateAr = hijriAr,
            entries = entries,
            isFromCache = isFromCache,
            timezone = scheduleTimezone
        )
    }

    private fun cleanTime(raw: String): String {
        return raw.substringBefore(" ").trim().take(5)
    }

    private fun formatTime12h(time24: String): String {
        return try {
            val parts = time24.split(":")
            val hour = parts[0].toInt()
            val minute = parts[1].toInt()
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
            }
            SimpleDateFormat("h:mm a", Locale.ENGLISH).format(cal.time)
        } catch (_: Exception) {
            time24
        }
    }

    private fun parseTodayEpoch(
        time24: String,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        return try {
            val parts = time24.split(":")
            val hour = parts[0].toInt()
            val minute = parts[1].toInt()
            Calendar.getInstance(timeZone).apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        } catch (_: Exception) {
            0L
        }
    }

    private fun savePrayerCache(
        data: AlAdhanDataDto,
        locationLabel: String,
        latitude: Double,
        longitude: Double,
        methodId: Int,
        asrSchoolId: Int
    ) {
        try {
            val dayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
            val json = moshi.adapter(AlAdhanDataDto::class.java).toJson(data)
            val wrapper = org.json.JSONObject().apply {
                put("dayKey", dayKey)
                put("locationLabel", locationLabel)
                put("latitude", latitude)
                put("longitude", longitude)
                put("methodId", methodId)
                put("asrSchoolId", asrSchoolId)
                put("data", json)
            }
            prayerCacheFile.writeText(wrapper.toString())
        } catch (_: Exception) {
        }
    }

    private fun loadMatchingPrayerCache(
        latitude: Double,
        longitude: Double,
        methodId: Int,
        asrSchoolId: Int,
        dstOffsetHours: Int = 0
    ): PrayerSchedule? {
        if (!prayerCacheFile.exists()) return null
        return try {
            val wrapper = org.json.JSONObject(prayerCacheFile.readText())
            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
            val cachedDay = wrapper.optString("dayKey", "")
            val cachedLat = wrapper.optDouble("latitude", Double.NaN)
            val cachedLng = wrapper.optDouble("longitude", Double.NaN)
            val cachedMethod = wrapper.optInt("methodId", -1)
            val cachedAsr = wrapper.optInt("asrSchoolId", -1)

            val sameLocation = kotlin.math.abs(cachedLat - latitude) < 0.05 &&
                kotlin.math.abs(cachedLng - longitude) < 0.05
            if (cachedDay != todayKey || !sameLocation || cachedMethod != methodId || cachedAsr != asrSchoolId) {
                return null
            }

            val dataJson = wrapper.getString("data")
            val data = moshi.adapter(AlAdhanDataDto::class.java).fromJson(dataJson) ?: return null
            mapPrayerSchedule(
                data = data,
                locationLabel = wrapper.optString("locationLabel", "Cached Location"),
                latitude = latitude,
                longitude = longitude,
                methodId = methodId,
                dstOffsetHours = 0,
                isFromCache = true
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun saveSurahListCache(dto: com.example.data.network.SurahListResponseDto) {
        try {
            val json = moshi.adapter(com.example.data.network.SurahListResponseDto::class.java).toJson(dto)
            surahListCacheFile.writeText(json)
        } catch (_: Exception) {
        }
    }

    private fun loadSurahListCache(): List<SurahSummary>? {
        if (!surahListCacheFile.exists()) return null
        return try {
            val dto = moshi.adapter(com.example.data.network.SurahListResponseDto::class.java)
                .fromJson(surahListCacheFile.readText()) ?: return null
            dto.data.map {
                SurahSummary(
                    number = it.number,
                    arabicName = it.name,
                    englishName = it.englishName,
                    englishTranslation = it.englishNameTranslation,
                    revelationType = it.revelationType,
                    numberOfAyahs = it.numberOfAyahs
                )
            }
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private const val KAABA_LAT = 21.422487
        private const val KAABA_LNG = 39.826206

        /**
         * Calculates true Great-Circle Qibla bearing in degrees clockwise from True North (0..360).
         */
        fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
            val phi1 = Math.toRadians(latitude)
            val phi2 = Math.toRadians(KAABA_LAT)
            val deltaLambda = Math.toRadians(KAABA_LNG - longitude)
            val y = sin(deltaLambda) * cos(phi2)
            val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
            val bearingDeg = Math.toDegrees(atan2(y, x))
            return (bearingDeg + 360.0) % 360.0
        }

        /**
         * Calculates Great-Circle distance to Makkah in kilometers.
         */
        fun calculateDistanceToMakkahKm(latitude: Double, longitude: Double): Double {
            val r = 6371.0
            val dLat = Math.toRadians(KAABA_LAT - latitude)
            val dLon = Math.toRadians(KAABA_LNG - longitude)
            val lat1 = Math.toRadians(latitude)
            val lat2 = Math.toRadians(KAABA_LAT)
            val a = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
            val c = 2 * atan2(sqrt(a), sqrt(1 - a))
            return r * c
        }

        /**
         * Parses GitHub Releases DTOs into verified APK release metadata.
         * Never invents version numbers, file sizes, release dates, or URLs.
         */
        fun parseGitHubApkReleases(dtos: List<GitHubReleaseDto>): List<ApkReleaseInfo> {
            return dtos.asSequence()
                .filter { !it.draft }
                .mapNotNull { release ->
                    val apkAsset = release.assets.firstOrNull { asset ->
                        asset.name.trim().endsWith(".apk", ignoreCase = true) &&
                            asset.browserDownloadUrl.trim().startsWith("https://")
                    } ?: return@mapNotNull null

                    val tag = release.tagName.trim()
                    val title = release.name?.trim().orEmpty().ifBlank { tag }
                    if (tag.isBlank() && title.isBlank()) return@mapNotNull null

                    ApkReleaseInfo(
                        tagName = tag.ifBlank { title },
                        releaseName = title,
                        publishedAtIso = release.publishedAt?.trim().orEmpty(),
                        releaseNotes = release.body?.trim().orEmpty(),
                        htmlUrl = release.htmlUrl.trim(),
                        apkAsset = ApkReleaseAsset(
                            name = apkAsset.name.trim(),
                            sizeBytes = apkAsset.size.coerceAtLeast(0L),
                            downloadUrl = apkAsset.browserDownloadUrl.trim(),
                            downloadCount = apkAsset.downloadCount.coerceAtLeast(0)
                        )
                    )
                }
                .toList()
        }

        fun shiftTimeEntriesByHours(
            entries: List<PrayerTimeEntry>,
            offsetHours: Int
        ): List<PrayerTimeEntry> {
            val safe = offsetHours.coerceIn(-2, 2)
            if (safe == 0) return entries
            return entries.map { entry ->
                val parts = entry.time24.split(":")
                if (parts.size != 2) return@map entry
                val origHour = parts[0].toIntOrNull() ?: return@map entry
                val minute = parts[1].toIntOrNull() ?: return@map entry
                val shiftedHour = ((origHour + safe) % 24 + 24) % 24
                val shifted24 = String.format(Locale.US, "%02d:%02d", shiftedHour, minute)
                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, shiftedHour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                entry.copy(
                    time24 = shifted24,
                    timeFormatted = SimpleDateFormat("h:mm a", Locale.ENGLISH).format(cal.time),
                    epochMillisToday = cal.timeInMillis
                )
            }
        }

        private val alQuranCloudAudioEditions = setOf(
            "ar.alafasy",
            "ar.husary",
            "ar.minshawi",
            "ar.mahermuaiqly",
            "ar.ahmedajamy"
        )

        fun resolveAyahAudioUrl(
            reciterId: String,
            surahNumber: Int,
            ayahInSurah: Int,
            globalAyahNumber: Int,
            apiAudioUrl: String? = null
        ): String {
            val reciter = IslamicContentProvider.quranReciters.firstOrNull { it.editionId == reciterId }
            if (reciter != null) {
                val useEveryayahPrimary = reciter.everyayahDir.isNotBlank() &&
                    (reciter.ayahCdnBaseUrl.isBlank() || reciter.ayahCdnBaseUrl.contains("everyayah.com", ignoreCase = true))
                if (useEveryayahPrimary) {
                    val sss = surahNumber.toString().padStart(3, '0')
                    val aaa = ayahInSurah.toString().padStart(3, '0')
                    return "https://everyayah.com/data/${reciter.everyayahDir.trim('/')}/$sss$aaa.mp3"
                }
                if (reciter.ayahCdnBaseUrl.contains("everyayah.com", ignoreCase = true)) {
                    val sss = surahNumber.toString().padStart(3, '0')
                    val aaa = ayahInSurah.toString().padStart(3, '0')
                    return "${reciter.ayahCdnBaseUrl.trimEnd('/')}/$sss$aaa.mp3"
                }
                if (reciter.ayahCdnBaseUrl.isBlank() && reciter.surahMp3Template.isNotBlank()) {
                    val sss = surahNumber.toString().padStart(3, '0')
                    return reciter.surahMp3Template.replace("{SSS}", sss)
                }
                if (!apiAudioUrl.isNullOrBlank() && apiAudioUrl.contains(reciterId)) {
                    return apiAudioUrl
                }
                if (reciter.ayahCdnBaseUrl.isNotBlank()) {
                    return "${reciter.ayahCdnBaseUrl.trimEnd('/')}/$globalAyahNumber.mp3"
                }
            }
            if (!apiAudioUrl.isNullOrBlank()) return apiAudioUrl
            return "https://cdn.islamic.network/quran/audio/128/$reciterId/$globalAyahNumber.mp3"
        }

        data class JuzRangeInfo(
            val juzNumber: Int,
            val startSurah: Int,
            val endSurah: Int,
            val nameAr: String,
            val nameEn: String
        )

        private val juzStartSurahs = intArrayOf(
            1, 2, 2, 3, 4, 4, 5, 6, 7, 8,
            9, 11, 12, 15, 17, 18, 21, 23, 25, 27,
            29, 33, 36, 39, 41, 46, 51, 58, 67, 78
        )

        val juzRanges: List<JuzRangeInfo> = listOf(
            JuzRangeInfo(1, 1, 2, "الم", "Alif-Lam-Mim"),
            JuzRangeInfo(2, 2, 2, "سيقول", "Sayaqul"),
            JuzRangeInfo(3, 2, 3, "تلك الرسل", "Tilkal-Rusul"),
            JuzRangeInfo(4, 3, 4, "لن تنالوا", "Lan Tanalu"),
            JuzRangeInfo(5, 4, 4, "والمحصنات", "Wal-Muhsanat"),
            JuzRangeInfo(6, 4, 5, "لا يحب الله", "La Yuhibbullahu"),
            JuzRangeInfo(7, 5, 6, "وإذا سمعوا", "Wa Idha Sami'u"),
            JuzRangeInfo(8, 6, 7, "ولو أننا", "Wa Law Annana"),
            JuzRangeInfo(9, 7, 8, "قال الملأ", "Qalal-Mala'u"),
            JuzRangeInfo(10, 8, 9, "واعلموا", "Wa'lamu"),
            JuzRangeInfo(11, 9, 11, "يعتذرون", "Ya'tadhiruna"),
            JuzRangeInfo(12, 11, 12, "وما من دابة", "Wa Ma Min Dabbah"),
            JuzRangeInfo(13, 12, 14, "وما أبرئ", "Wa Ma Ubarri'u"),
            JuzRangeInfo(14, 15, 16, "ربما", "Rubama"),
            JuzRangeInfo(15, 17, 18, "سبحان الذي", "Subhanalladhi"),
            JuzRangeInfo(16, 18, 20, "قال ألم", "Qala Alam"),
            JuzRangeInfo(17, 21, 22, "اقترب للناس", "Iqtaraba"),
            JuzRangeInfo(18, 23, 25, "قد أفلح", "Qad Aflaha"),
            JuzRangeInfo(19, 25, 27, "وقال الذين", "Wa Qalalladhina"),
            JuzRangeInfo(20, 27, 29, "أمن خلق", "Amman Khalaqa"),
            JuzRangeInfo(21, 29, 33, "اتل ما أوحي", "Utlu Ma Uhiya"),
            JuzRangeInfo(22, 33, 36, "ومن يقنت", "Wa Man Yaqnut"),
            JuzRangeInfo(23, 36, 39, "وما لي", "Wa Ma Liya"),
            JuzRangeInfo(24, 39, 41, "فمن أظلم", "Faman Azlamu"),
            JuzRangeInfo(25, 41, 45, "إليه يرد", "Ilayhi Yuraddu"),
            JuzRangeInfo(26, 46, 51, "حم", "Ha-Mim"),
            JuzRangeInfo(27, 51, 57, "قال فما خطبكم", "Qala Fama Khatbukum"),
            JuzRangeInfo(28, 58, 66, "قد سمع الله", "Qad Sami'allahu"),
            JuzRangeInfo(29, 67, 77, "تبارك الذي", "Tabarakalladhi"),
            JuzRangeInfo(30, 78, 114, "عمّ", "Amma")
        )

        /**
         * Returns the canonical starting Juz (1..30) for a given Surah number (1..114).
         */
        fun computeJuzForSurah(surahNumber: Int): Int {
            val s = surahNumber.coerceIn(1, 114)
            var juz = 1
            for (i in juzStartSurahs.indices) {
                if (s >= juzStartSurahs[i]) {
                    juz = i + 1
                } else {
                    break
                }
            }
            return juz
        }
    }
}
