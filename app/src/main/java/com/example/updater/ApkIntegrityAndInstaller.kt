package com.example.updater

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.security.MessageDigest

data class ApkArchiveInspection(
    val parsedOk: Boolean,
    val packageName: String? = null,
    val versionName: String? = null,
    val versionCode: Long? = null,
    val signatureSha256Digests: Set<String> = emptySet()
)

interface ApkInspector {
    fun getInstalledAppSignatureDigests(packageName: String): Set<String>
    fun inspectArchive(apkFile: File): ApkArchiveInspection
}

class AndroidApkInspector(private val context: Context) : ApkInspector {

    override fun getInstalledAppSignatureDigests(packageName: String): Set<String> {
        return try {
            val pm = context.packageManager
            val info: PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
            }
            extractSignatureDigests(info)
        } catch (_: Exception) {
            emptySet()
        }
    }

    override fun inspectArchive(apkFile: File): ApkArchiveInspection {
        return try {
            val pm = context.packageManager
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_ACTIVITIES
            } else {
                @Suppress("DEPRECATION")
                PackageManager.GET_SIGNATURES or PackageManager.GET_ACTIVITIES
            }
            val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, flags)
                ?: return ApkArchiveInspection(parsedOk = false)
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                archiveInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                archiveInfo.versionCode.toLong()
            }
            ApkArchiveInspection(
                parsedOk = !archiveInfo.packageName.isNullOrBlank(),
                packageName = archiveInfo.packageName,
                versionName = archiveInfo.versionName,
                versionCode = versionCode,
                signatureSha256Digests = extractSignatureDigests(archiveInfo)
            )
        } catch (_: Exception) {
            ApkArchiveInspection(parsedOk = false)
        }
    }

    private fun extractSignatureDigests(info: PackageInfo): Set<String> {
        val rawSignatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo
            if (signingInfo != null) {
                if (signingInfo.hasMultipleSigners()) {
                    signingInfo.apkContentsSigners
                } else {
                    signingInfo.signingCertificateHistory
                }
            } else {
                null
            }
        } else {
            @Suppress("DEPRECATION")
            info.signatures
        } ?: return emptySet()

        val md = MessageDigest.getInstance("SHA-256")
        return rawSignatures.map { sig ->
            val bytes = md.digest(sig.toByteArray())
            bytes.joinToString("") { "%02x".format(it) }
        }.toSet()
    }
}

class ApkIntegrityVerifier(
    private val apkInspector: ApkInspector
) {
    fun verifyDownloadedApk(
        apkFile: File,
        expectedSizeBytes: Long,
        expectedSha256: String?,
        installedPackageName: String,
        installedVersionName: String,
        installedVersionCode: Long
    ): ApkIntegrityReport {
        if (!apkFile.exists() || !apkFile.isFile || apkFile.length() <= 0L) {
            return ApkIntegrityReport(
                isValid = false,
                fileSizeBytes = 0L,
                sha256Hex = "",
                failureReason = ApkIntegrityFailure.FILE_MISSING_OR_EMPTY
            )
        }

        val actualSize = apkFile.length()
        if (expectedSizeBytes > 0L && actualSize != expectedSizeBytes) {
            return ApkIntegrityReport(
                isValid = false,
                fileSizeBytes = actualSize,
                sha256Hex = "",
                failureReason = ApkIntegrityFailure.SIZE_MISMATCH
            )
        }

        val actualSha256 = computeSha256Hex(apkFile)
        if (!expectedSha256.isNullOrBlank() && !actualSha256.equals(expectedSha256.trim(), ignoreCase = true)) {
            return ApkIntegrityReport(
                isValid = false,
                fileSizeBytes = actualSize,
                sha256Hex = actualSha256,
                failureReason = ApkIntegrityFailure.SHA256_MISMATCH
            )
        }

        val archive = apkInspector.inspectArchive(apkFile)
        if (!archive.parsedOk || archive.packageName.isNullOrBlank()) {
            return ApkIntegrityReport(
                isValid = false,
                fileSizeBytes = actualSize,
                sha256Hex = actualSha256,
                failureReason = ApkIntegrityFailure.CORRUPT_APK_ARCHIVE
            )
        }

        if (archive.packageName != installedPackageName) {
            return ApkIntegrityReport(
                isValid = false,
                fileSizeBytes = actualSize,
                sha256Hex = actualSha256,
                archivePackageName = archive.packageName,
                archiveVersionName = archive.versionName,
                archiveVersionCode = archive.versionCode,
                failureReason = ApkIntegrityFailure.PACKAGE_NAME_MISMATCH
            )
        }

        val archiveCode = archive.versionCode ?: 0L
        val archiveVerName = archive.versionName.orEmpty()
        val isUpgradeBySemVer = archiveVerName.isNotBlank() &&
            AppVersionComparator.isRemoteNewer(
                installedVersionName = installedVersionName,
                installedVersionCode = installedVersionCode,
                remoteTagOrVersion = archiveVerName,
                remoteVersionCode = archiveCode.toInt()
            )
        val isUpgradeByCode = archiveCode > installedVersionCode
        if (archiveCode < installedVersionCode || (!isUpgradeByCode && !isUpgradeBySemVer)) {
            return ApkIntegrityReport(
                isValid = false,
                fileSizeBytes = actualSize,
                sha256Hex = actualSha256,
                archivePackageName = archive.packageName,
                archiveVersionName = archive.versionName,
                archiveVersionCode = archive.versionCode,
                failureReason = ApkIntegrityFailure.VERSION_DOWNGRADE_OR_SAME
            )
        }

        val installedSigs = apkInspector.getInstalledAppSignatureDigests(installedPackageName)
        val archiveSigs = archive.signatureSha256Digests
        val sigMatch = installedSigs.isNotEmpty() &&
            archiveSigs.isNotEmpty() &&
            installedSigs.intersect(archiveSigs).isNotEmpty()

        if (!sigMatch) {
            return ApkIntegrityReport(
                isValid = false,
                fileSizeBytes = actualSize,
                sha256Hex = actualSha256,
                archivePackageName = archive.packageName,
                archiveVersionName = archive.versionName,
                archiveVersionCode = archive.versionCode,
                signatureMatchesInstalled = false,
                failureReason = ApkIntegrityFailure.SIGNATURE_MISMATCH
            )
        }

        return ApkIntegrityReport(
            isValid = true,
            fileSizeBytes = actualSize,
            sha256Hex = actualSha256,
            archivePackageName = archive.packageName,
            archiveVersionName = archive.versionName,
            archiveVersionCode = archive.versionCode,
            signatureMatchesInstalled = true,
            failureReason = null
        )
    }

    companion object {
        fun computeSha256Hex(file: File): String {
            val digest = MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buffer = ByteArray(8192)
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    digest.update(buffer, 0, read)
                }
            }
            return digest.digest().joinToString("") { "%02x".format(it) }
        }
    }
}

object AndroidUpdateInstallerHelper {

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun createManageUnknownSourcesIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun createInstallApkIntent(context: Context, apkFile: File): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
        }
    }

    fun getUpdatesDirectory(context: Context): File {
        return File(context.filesDir, "noorix_updates").apply {
            if (!exists()) mkdirs()
        }
    }

    fun resolveSafeUpdateApkFile(context: Context, rawFileName: String): File {
        val safeName = rawFileName
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .let { if (it.endsWith(".apk", ignoreCase = true)) it else "$it.apk" }
        val dir = getUpdatesDirectory(context).canonicalFile
        val target = File(dir, safeName).canonicalFile
        require(target.path.startsWith(dir.path + File.separator)) {
            "Path traversal attempt rejected for update APK"
        }
        return target
    }
}
