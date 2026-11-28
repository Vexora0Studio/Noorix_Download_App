package com.example.updater

import java.io.File

/**
 * Verified GitHub Release metadata parsed strictly from official API responses.
 * No fields are ever fabricated.
 */
data class ParsedReleaseInfo(
    val tagName: String,
    val versionName: String,
    val remoteVersionCode: Int?,
    val releaseName: String,
    val releaseNotes: String,
    val publishedAtIso: String,
    val htmlUrl: String,
    val apkAssetName: String?,
    val apkDownloadUrl: String?,
    val apkSizeBytes: Long,
    val expectedSha256: String?,
    val isMandatory: Boolean
) {
    val hasDownloadableApk: Boolean
        get() = !apkDownloadUrl.isNullOrBlank() && !apkAssetName.isNullOrBlank()
}

sealed interface UpdateCheckUiState {
    data object Idle : UpdateCheckUiState
    data object Checking : UpdateCheckUiState
    data class UpToDate(
        val installedVersionName: String,
        val installedVersionCode: Long,
        val latestRelease: ParsedReleaseInfo?,
        val checkedAtMillis: Long
    ) : UpdateCheckUiState

    data class UpdateAvailable(
        val installedVersionName: String,
        val installedVersionCode: Long,
        val release: ParsedReleaseInfo,
        val isIgnored: Boolean,
        val checkedAtMillis: Long
    ) : UpdateCheckUiState

    data class Error(
        val messageAr: String,
        val messageEn: String,
        val checkedAtMillis: Long
    ) : UpdateCheckUiState
}

enum class ApkIntegrityFailure {
    FILE_MISSING_OR_EMPTY,
    SIZE_MISMATCH,
    SHA256_MISMATCH,
    CORRUPT_APK_ARCHIVE,
    PACKAGE_NAME_MISMATCH,
    VERSION_DOWNGRADE_OR_SAME,
    SIGNATURE_MISMATCH
}

data class ApkIntegrityReport(
    val isValid: Boolean,
    val fileSizeBytes: Long,
    val sha256Hex: String,
    val archivePackageName: String? = null,
    val archiveVersionName: String? = null,
    val archiveVersionCode: Long? = null,
    val signatureMatchesInstalled: Boolean = false,
    val failureReason: ApkIntegrityFailure? = null
)

sealed interface UpdateDownloadUiState {
    data object Idle : UpdateDownloadUiState
    data class Downloading(
        val release: ParsedReleaseInfo,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val progressPercent: Int,
        val speedBytesPerSec: Long
    ) : UpdateDownloadUiState

    data class Verifying(
        val release: ParsedReleaseInfo
    ) : UpdateDownloadUiState

    data class ReadyToInstall(
        val release: ParsedReleaseInfo,
        val apkFile: File,
        val integrityReport: ApkIntegrityReport
    ) : UpdateDownloadUiState

    data class Cancelled(
        val release: ParsedReleaseInfo?
    ) : UpdateDownloadUiState

    data class Failed(
        val release: ParsedReleaseInfo?,
        val reasonAr: String,
        val reasonEn: String
    ) : UpdateDownloadUiState
}

data class UpdateHistoryEntry(
    val id: String,
    val timestampMillis: Long,
    val actionType: String,
    val versionTag: String,
    val success: Boolean,
    val summaryAr: String,
    val summaryEn: String
)

data class UpdateSettingsSnapshot(
    val autoCheckEnabled: Boolean = true,
    val autoDownloadEnabled: Boolean = false,
    val lastCheckedEpochMillis: Long = 0L,
    val ignoredVersionTag: String = "",
    val history: List<UpdateHistoryEntry> = emptyList()
)
