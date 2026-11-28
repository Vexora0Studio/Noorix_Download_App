package com.example.updater

import android.content.Context
import com.example.data.network.GitHubReleaseDto
import com.example.security.SecurityGuard
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.coroutineContext

sealed interface ReleaseFetchOutcome {
    data class ReleaseFound(val release: ParsedReleaseInfo) : ReleaseFetchOutcome
    data class Failure(
        val messageAr: String,
        val messageEn: String,
        val httpCode: Int? = null
    ) : ReleaseFetchOutcome
}

data class DownloadProgressSnapshot(
    val downloadedBytes: Long,
    val totalBytes: Long,
    val progressPercent: Int,
    val speedBytesPerSec: Long
)

class GitHubReleaseUpdateClient(
    private val okHttpClient: OkHttpClient,
    private val apiBaseUrl: String = OFFICIAL_GITHUB_API_BASE,
    private val allowInsecureLocalhostForTesting: Boolean = false
) {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val releaseAdapter = moshi.adapter(GitHubReleaseDto::class.java)

    @Volatile
    private var activeDownloadCall: Call? = null

    suspend fun fetchLatestRelease(repoSlug: String): ReleaseFetchOutcome = withContext(Dispatchers.IO) {
        val cleanSlug = SecurityGuard.sanitizeRepoSlug(repoSlug)
            ?: return@withContext ReleaseFetchOutcome.Failure(
                messageAr = "تنسيق مستودع GitHub غير صالح.",
                messageEn = "Invalid GitHub repository format (expected owner/repo)."
            )

        val base = apiBaseUrl.trimEnd('/') + "/"
        val endpoint = "${base}repos/$cleanSlug/releases/latest"
        if (!isAllowedUrl(endpoint)) {
            return@withContext ReleaseFetchOutcome.Failure(
                messageAr = "تم حظر رابط التحقق غير الآمن.",
                messageEn = "Blocked untrusted update endpoint URL."
            )
        }

        try {
            val request = Request.Builder()
                .url(endpoint)
                .header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .header("User-Agent", "Noorix-Android-Updater")
                .get()
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                val code = response.code
                if (!response.isSuccessful) {
                    val arMsg = when (code) {
                        404 -> "لا توجد إصدارات منشورة رسمياً بعد في هذا المستودع."
                        403, 429 -> "تم تجاوز حد الطلبات من GitHub مؤقتاً، حاول لاحقاً."
                        else -> "تعذر جلب بيانات التحديث من الخادم (HTTP $code)."
                    }
                    val enMsg = when (code) {
                        404 -> "No published GitHub releases found yet for this repository."
                        403, 429 -> "GitHub API rate limit reached temporarily. Please try again shortly."
                        else -> "Unable to reach release server (HTTP $code)."
                    }
                    return@withContext ReleaseFetchOutcome.Failure(arMsg, enMsg, httpCode = code)
                }

                val json = response.body?.string()
                if (json.isNullOrBlank()) {
                    return@withContext ReleaseFetchOutcome.Failure(
                        messageAr = "استجابة خادم التحديثات فارغة.",
                        messageEn = "Empty response from release server.",
                        httpCode = code
                    )
                }

                val dto = releaseAdapter.fromJson(json)
                if (dto == null || dto.draft || dto.tagName.isBlank()) {
                    return@withContext ReleaseFetchOutcome.Failure(
                        messageAr = "تعذر قراءة بيانات الإصدار الرسمي.",
                        messageEn = "Unable to parse official release metadata.",
                        httpCode = code
                    )
                }

                val parsed = parseReleaseDto(dto)
                    ?: return@withContext ReleaseFetchOutcome.Failure(
                        messageAr = "الإصدار لا يحتوي على رقم نسخة صالح.",
                        messageEn = "Release payload is missing a valid version tag.",
                        httpCode = code
                    )

                ReleaseFetchOutcome.ReleaseFound(parsed)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            ReleaseFetchOutcome.Failure(
                messageAr = "تعذر الاتصال بمصدر التحديثات الرسمي (GitHub). تأكد من الاتصال بالإنترنت.",
                messageEn = "Could not connect to official GitHub Releases source. Check your connection."
            )
        }
    }

    suspend fun downloadApkFile(
        context: Context,
        release: ParsedReleaseInfo,
        onProgress: (DownloadProgressSnapshot) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val downloadUrl = release.apkDownloadUrl?.trim().orEmpty()
        val assetName = release.apkAssetName?.trim().orEmpty()
        if (downloadUrl.isBlank() || assetName.isBlank() || !isAllowedUrl(downloadUrl)) {
            return@withContext Result.failure(
                IllegalArgumentException("Release has no valid HTTPS APK asset URL.")
            )
        }

        val finalFile = AndroidUpdateInstallerHelper.resolveSafeUpdateApkFile(
            context = context,
            rawFileName = "Noorix-${AppVersionComparator.normalizeVersionTag(release.tagName)}.apk"
        )
        val partFile = File(finalFile.parentFile, "${finalFile.name}.part")

        // Remove stale APK files in updates folder to keep app storage clean
        finalFile.parentFile?.listFiles()?.forEach { existing ->
            if (existing.isFile && existing.absolutePath != finalFile.absolutePath) {
                existing.delete()
            }
        }
        if (finalFile.exists()) finalFile.delete()
        if (partFile.exists()) partFile.delete()

        val request = Request.Builder()
            .url(downloadUrl)
            .header("User-Agent", "Noorix-Android-Updater")
            .get()
            .build()

        val call = okHttpClient.newCall(request)
        activeDownloadCall = call

        try {
            call.execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("HTTP ${response.code} while downloading update")
                    )
                }
                val body = response.body
                    ?: return@withContext Result.failure(IllegalStateException("Empty download body"))

                val contentLength = body.contentLength()
                val totalBytes = when {
                    contentLength > 0L -> contentLength
                    release.apkSizeBytes > 0L -> release.apkSizeBytes
                    else -> -1L
                }

                var downloaded = 0L
                var windowStartMillis = System.currentTimeMillis()
                var windowBytes = 0L
                var currentSpeed = 0L
                var lastEmitMillis = 0L

                body.byteStream().use { input ->
                    FileOutputStream(partFile).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            coroutineContext.ensureActive()
                            output.write(buffer, 0, read)
                            downloaded += read
                            windowBytes += read

                            val now = System.currentTimeMillis()
                            val elapsedWindow = now - windowStartMillis
                            if (elapsedWindow >= 350L) {
                                currentSpeed = (windowBytes * 1000L) / elapsedWindow.coerceAtLeast(1L)
                                windowStartMillis = now
                                windowBytes = 0L
                            }
                            if (now - lastEmitMillis >= 120L || (totalBytes > 0L && downloaded >= totalBytes)) {
                                val pct = if (totalBytes > 0L) {
                                    ((downloaded * 100L) / totalBytes).toInt().coerceIn(0, 100)
                                } else {
                                    0
                                }
                                onProgress(
                                    DownloadProgressSnapshot(
                                        downloadedBytes = downloaded,
                                        totalBytes = totalBytes.coerceAtLeast(downloaded),
                                        progressPercent = pct,
                                        speedBytesPerSec = currentSpeed
                                    )
                                )
                                lastEmitMillis = now
                            }
                        }
                        output.flush()
                    }
                }

                if (downloaded <= 0L) {
                    partFile.delete()
                    return@withContext Result.failure(IllegalStateException("Downloaded APK is empty"))
                }
                if (contentLength > 0L && downloaded != contentLength) {
                    partFile.delete()
                    return@withContext Result.failure(IllegalStateException("Incomplete APK download ($downloaded/$contentLength bytes)"))
                }

                if (finalFile.exists()) finalFile.delete()
                if (!partFile.renameTo(finalFile)) {
                    partFile.copyTo(finalFile, overwrite = true)
                    partFile.delete()
                }
                onProgress(
                    DownloadProgressSnapshot(
                        downloadedBytes = downloaded,
                        totalBytes = downloaded,
                        progressPercent = 100,
                        speedBytesPerSec = currentSpeed
                    )
                )
                Result.success(finalFile)
            }
        } catch (e: CancellationException) {
            partFile.delete()
            throw e
        } catch (e: Exception) {
            partFile.delete()
            Result.failure(e)
        } finally {
            if (activeDownloadCall == call) {
                activeDownloadCall = null
            }
        }
    }

    fun cancelActiveDownload() {
        activeDownloadCall?.cancel()
    }

    private fun isAllowedUrl(url: String): Boolean {
        if (allowInsecureLocalhostForTesting) {
            if (url.startsWith("http://127.0.0.1:") || url.startsWith("http://localhost:")) {
                return true
            }
        }
        return SecurityGuard.isSafeExternalHttpsUrl(url)
    }

    internal fun parseReleaseDto(dto: GitHubReleaseDto): ParsedReleaseInfo? {
        val tag = dto.tagName.trim()
        if (tag.isBlank()) return null

        val apkAsset = dto.assets.firstOrNull { asset ->
            val name = asset.name.trim()
            val url = asset.browserDownloadUrl.trim()
            name.endsWith(".apk", ignoreCase = true) && isAllowedUrl(url)
        }

        val bodyText = dto.body?.trim().orEmpty()
        val titleText = dto.name?.trim().orEmpty().ifBlank { tag }
        val combinedMeta = "$tag\n$titleText\n$bodyText"

        val isMandatory = MANDATORY_MARKERS.any { marker ->
            combinedMeta.contains(marker, ignoreCase = true)
        }

        val shaMatch = Regex("""(?:sha-?256)\s*[:=]\s*([a-fA-F0-9]{64})""", RegexOption.IGNORE_CASE)
            .find(bodyText)
            ?.groupValues
            ?.getOrNull(1)
            ?.lowercase()

        val versionCodeMatch = Regex("""versionCode\s*[:=]\s*(\d+)""", RegexOption.IGNORE_CASE)
            .find(bodyText)
            ?.groupValues
            ?.getOrNull(1)
            ?.toIntOrNull()

        return ParsedReleaseInfo(
            tagName = tag,
            versionName = AppVersionComparator.normalizeVersionTag(tag),
            remoteVersionCode = versionCodeMatch,
            releaseName = titleText,
            releaseNotes = bodyText,
            publishedAtIso = dto.publishedAt?.trim().orEmpty(),
            htmlUrl = dto.htmlUrl.trim(),
            apkAssetName = apkAsset?.name?.trim(),
            apkDownloadUrl = apkAsset?.browserDownloadUrl?.trim(),
            apkSizeBytes = (apkAsset?.size ?: 0L).coerceAtLeast(0L),
            expectedSha256 = shaMatch,
            isMandatory = isMandatory
        )
    }

    companion object {
        const val OFFICIAL_GITHUB_API_BASE = "https://api.github.com/"
        const val OFFICIAL_GITHUB_REPO = "vexora0studio/Noorix_Download_App"

        private val MANDATORY_MARKERS = listOf(
            "[MANDATORY]",
            "[REQUIRED]",
            "[CRITICAL]",
            "mandatory: true",
            "تحديث إلزامي",
            "تحديث إجباري"
        )
    }
}
