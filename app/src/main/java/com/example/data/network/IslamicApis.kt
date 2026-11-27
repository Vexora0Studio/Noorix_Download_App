package com.example.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query

// ---------------- AlAdhan API DTOs ----------------

@JsonClass(generateAdapter = true)
data class AlAdhanResponseDto(
    val code: Int,
    val status: String,
    val data: AlAdhanDataDto?
)

@JsonClass(generateAdapter = true)
data class AlAdhanDataDto(
    val timings: AlAdhanTimingsDto,
    val date: AlAdhanDateWrapperDto,
    val meta: AlAdhanMetaDto? = null
)

@JsonClass(generateAdapter = true)
data class AlAdhanMetaDto(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timezone: String = ""
)

@JsonClass(generateAdapter = true)
data class AlAdhanTimingsDto(
    @Json(name = "Fajr") val fajr: String,
    @Json(name = "Sunrise") val sunrise: String,
    @Json(name = "Dhuhr") val dhuhr: String,
    @Json(name = "Asr") val asr: String,
    @Json(name = "Maghrib") val maghrib: String,
    @Json(name = "Isha") val isha: String
)

@JsonClass(generateAdapter = true)
data class AlAdhanDateWrapperDto(
    val readable: String,
    val hijri: AlAdhanHijriDto
)

@JsonClass(generateAdapter = true)
data class AlAdhanHijriDto(
    val date: String,
    val day: String,
    val year: String,
    val month: AlAdhanHijriMonthDto,
    val weekday: AlAdhanHijriWeekdayDto
)

@JsonClass(generateAdapter = true)
data class AlAdhanHijriMonthDto(
    val number: Int,
    val en: String,
    val ar: String
)

@JsonClass(generateAdapter = true)
data class AlAdhanHijriWeekdayDto(
    val en: String,
    val ar: String
)

interface AlAdhanApiService {
    @GET("timings/{timestamp}")
    suspend fun getTimingsByCoordinates(
        @Path("timestamp") timestampSeconds: Long,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int,
        @Query("school") school: Int = 0
    ): AlAdhanResponseDto

    @GET("timingsByCity")
    suspend fun getTimingsByCity(
        @Query("city") city: String,
        @Query("country") country: String,
        @Query("method") method: Int,
        @Query("school") school: Int = 0
    ): AlAdhanResponseDto
}

// ---------------- AlQuran Cloud API DTOs ----------------

@JsonClass(generateAdapter = true)
data class SurahListResponseDto(
    val code: Int,
    val status: String,
    val data: List<SurahMetaDto>
)

@JsonClass(generateAdapter = true)
data class SurahMetaDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val numberOfAyahs: Int,
    val revelationType: String
)

@JsonClass(generateAdapter = true)
data class SurahEditionsResponseDto(
    val code: Int,
    val status: String,
    val data: List<SurahEditionDto>
)

@JsonClass(generateAdapter = true)
data class SurahEditionDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val revelationType: String,
    val numberOfAyahs: Int,
    val ayahs: List<AyahDto>,
    val edition: QuranEditionMetaDto
)

@JsonClass(generateAdapter = true)
data class QuranEditionMetaDto(
    val identifier: String,
    val language: String,
    val name: String
)

@JsonClass(generateAdapter = true)
data class AyahDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val audio: String? = null
)

@JsonClass(generateAdapter = true)
data class QuranSearchResponseDto(
    val code: Int,
    val status: String,
    val data: QuranSearchDataDto?
)

@JsonClass(generateAdapter = true)
data class QuranSearchDataDto(
    val count: Int,
    val matches: List<QuranSearchMatchDto>
)

@JsonClass(generateAdapter = true)
data class QuranSearchMatchDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int,
    val surah: SurahMetaDto
)

@JsonClass(generateAdapter = true)
data class FullQuranResponseDto(
    val code: Int,
    val status: String,
    val data: FullQuranDataDto?
)

@JsonClass(generateAdapter = true)
data class FullQuranDataDto(
    val surahs: List<FullQuranSurahDto>
)

@JsonClass(generateAdapter = true)
data class FullQuranSurahDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val revelationType: String,
    val ayahs: List<AyahDto>
)

interface AlQuranCloudApiService {
    @GET("surah")
    suspend fun getAllSurahs(): SurahListResponseDto

    @GET("surah/{surahNumber}/editions/{editions}")
    suspend fun getSurahWithEditions(
        @Path("surahNumber") surahNumber: Int,
        @Path("editions") editions: String
    ): SurahEditionsResponseDto

    @GET("quran/{edition}")
    suspend fun getFullQuranEdition(
        @Path("edition") edition: String
    ): FullQuranResponseDto

    @GET("search/{keyword}/all/{edition}")
    suspend fun searchQuran(
        @Path("keyword") keyword: String,
        @Path("edition") edition: String
    ): QuranSearchResponseDto
}

// ---------------- GitHub Releases API DTOs ----------------

@JsonClass(generateAdapter = true)
data class GitHubReleaseDto(
    @Json(name = "tag_name") val tagName: String = "",
    val name: String? = null,
    val draft: Boolean = false,
    val prerelease: Boolean = false,
    @Json(name = "published_at") val publishedAt: String? = null,
    val body: String? = null,
    @Json(name = "html_url") val htmlUrl: String = "",
    val assets: List<GitHubReleaseAssetDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class GitHubReleaseAssetDto(
    val name: String = "",
    val size: Long = 0L,
    @Json(name = "download_count") val downloadCount: Int = 0,
    @Json(name = "browser_download_url") val browserDownloadUrl: String = ""
)

@JsonClass(generateAdapter = true)
data class GitHubPagesReleaseInfoDto(
    val tagName: String = "",
    val releaseName: String = "",
    val versionCode: Int = 1,
    val publishedAtIso: String = "",
    val sha256: String = "",
    val fileName: String = "",
    val sizeBytes: Long = 0L,
    val downloadUrl: String = "",
    val releaseNotes: String = ""
)

interface GitHubReleasesApiService {
    @Headers("Accept: application/vnd.github+json")
    @GET("repos/{owner}/{repo}/releases")
    suspend fun getReleases(
        @Path("owner") owner: String,
        @Path("repo") repo: String,
        @Query("per_page") perPage: Int = 10
    ): List<GitHubReleaseDto>
}
