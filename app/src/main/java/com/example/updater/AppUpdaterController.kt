package com.example.updater

import android.content.Context
import android.content.Intent
import com.example.BuildConfig
import com.example.data.repository.SecurityAlertSeverity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient

sealed interface InstallDispatchResult {
    data class LaunchedInstaller(val intent: Intent) : InstallDispatchResult
    data class NeedsUnknownSourcesPermission(val settingsIntent: Intent) : InstallDispatchResult
    data class NotReady(val reasonAr: String, val reasonEn: String) : InstallDispatchResult
}

class AppUpdaterController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val releaseClient: GitHubReleaseUpdateClient,
    private val integrityVerifier: ApkIntegrityVerifier,
    private val persistenceStore: UpdatePersistenceStore = UpdatePersistenceStore(context),
    private val installedPackageName: String = BuildConfig.APPLICATION_ID,
    private val installedVersionName: String = BuildConfig.VERSION_NAME,
    private val installedVersionCode: Long = BuildConfig.VERSION_CODE.toLong(),
    private val canRequestPackageInstallsProvider: (Context) -> Boolean = {
        AndroidUpdateInstallerHelper.canRequestPackageInstalls(it)
    },
    private val nowMillisProvider: () -> Long = { System.currentTimeMillis() }
) {
    constructor(
        context: Context,
        scope: CoroutineScope,
        okHttpClient: OkHttpClient
    ) : this(
        context = context,
        scope = scope,
        releaseClient = GitHubReleaseUpdateClient(okHttpClient),
        integrityVerifier = ApkIntegrityVerifier(AndroidApkInspector(context))
    )

    private val _settingsState = MutableStateFlow(persistenceStore.load())
    val settingsState: StateFlow<UpdateSettingsSnapshot> = _settingsState.asStateFlow()

    private val _checkState = MutableStateFlow<UpdateCheckUiState>(UpdateCheckUiState.Idle)
    val checkState: StateFlow<UpdateCheckUiState> = _checkState.asStateFlow()

    private val _downloadState = MutableStateFlow<UpdateDownloadUiState>(UpdateDownloadUiState.Idle)
    val downloadState: StateFlow<UpdateDownloadUiState> = _downloadState.asStateFlow()

    private val _canInstallPackages = MutableStateFlow(canRequestPackageInstallsProvider(context))
    val canInstallPackages: StateFlow<Boolean> = _canInstallPackages.asStateFlow()

    private val _installStatusMessage = MutableStateFlow<Pair<String, String>?>(null)
    val installStatusMessage: StateFlow<Pair<String, String>?> = _installStatusMessage.asStateFlow()

    private var checkJob: Job? = null
    private var downloadJob: Job? = null
    private var lastAttemptedRelease: ParsedReleaseInfo? = null
    private var startupAutoCheckAttempted: Boolean = false
    var onSecurityAlert: ((category: String, summaryAr: String, summaryEn: String, severity: SecurityAlertSeverity) -> Unit)? = null

    fun refreshInstallPermissionStatus() {
        _canInstallPackages.value = canRequestPackageInstallsProvider(context)
    }

    fun clearInstallStatusMessage() {
        _installStatusMessage.value = null
    }

    fun checkOnStartupIfNeeded(isOnline: Boolean, repoSlug: String) {
        if (startupAutoCheckAttempted) return
        if (!isOnline) return
        val settings = _settingsState.value
        if (!settings.autoCheckEnabled) return
        val elapsed = nowMillisProvider() - settings.lastCheckedEpochMillis
        if (settings.lastCheckedEpochMillis > 0L && elapsed in 0L until AUTO_CHECK_INTERVAL_MILLIS) {
            startupAutoCheckAttempted = true
            return
        }
        startupAutoCheckAttempted = true
        checkForUpdates(repoSlug = repoSlug, isOnline = true, isAutoCheck = true)
    }

    fun checkForUpdates(
        repoSlug: String,
        isOnline: Boolean,
        isAutoCheck: Boolean = false
    ): Job {
        checkJob?.cancel()
        val job = scope.launch {
            checkForUpdatesSuspend(repoSlug = repoSlug, isOnline = isOnline, isAutoCheck = isAutoCheck)
        }
        checkJob = job
        return job
    }

    suspend fun checkForUpdatesSuspend(
        repoSlug: String,
        isOnline: Boolean,
        isAutoCheck: Boolean = false
    ) {
        val now = nowMillisProvider()
        if (!isOnline) {
            if (!isAutoCheck) {
                val msgAr = "لا يوجد اتصال بالإنترنت. يتطلب التحقق من التحديثات اتصالاً نشطاً."
                val msgEn = "No internet connection. Checking for updates requires an active connection."
                _checkState.value = UpdateCheckUiState.Error(msgAr, msgEn, now)
                recordHistory("CHECK", "v$installedVersionName", false, msgAr, msgEn)
            }
            return
        }

        _checkState.value = UpdateCheckUiState.Checking
        when (val outcome = releaseClient.fetchLatestRelease(repoSlug)) {
            is ReleaseFetchOutcome.Failure -> {
                _checkState.value = UpdateCheckUiState.Error(
                    messageAr = outcome.messageAr,
                    messageEn = outcome.messageEn,
                    checkedAtMillis = now
                )
                if (!isAutoCheck) {
                    recordHistory(
                        actionType = "CHECK",
                        versionTag = "v$installedVersionName",
                        success = false,
                        summaryAr = outcome.messageAr,
                        summaryEn = outcome.messageEn
                    )
                }
            }

            is ReleaseFetchOutcome.ReleaseFound -> {
                val release = outcome.release
                val currentSettings = _settingsState.value.copy(lastCheckedEpochMillis = now)
                persistenceStore.save(currentSettings)
                _settingsState.value = currentSettings

                val isNewer = AppVersionComparator.isRemoteNewer(
                    installedVersionName = installedVersionName,
                    installedVersionCode = installedVersionCode,
                    remoteTagOrVersion = release.tagName,
                    remoteVersionCode = release.remoteVersionCode
                )

                if (!isNewer) {
                    _checkState.value = UpdateCheckUiState.UpToDate(
                        installedVersionName = installedVersionName,
                        installedVersionCode = installedVersionCode,
                        latestRelease = release,
                        checkedAtMillis = now
                    )
                    recordHistory(
                        actionType = "CHECK",
                        versionTag = release.tagName,
                        success = true,
                        summaryAr = "التطبيق محدّث بالفعل على الإصدار v$installedVersionName",
                        summaryEn = "App is already up to date (v$installedVersionName)"
                    )
                } else {
                    val isIgnored = !release.isMandatory &&
                        currentSettings.ignoredVersionTag.equals(release.tagName, ignoreCase = true)

                    _checkState.value = UpdateCheckUiState.UpdateAvailable(
                        installedVersionName = installedVersionName,
                        installedVersionCode = installedVersionCode,
                        release = release,
                        isIgnored = isIgnored,
                        checkedAtMillis = now
                    )
                    recordHistory(
                        actionType = "CHECK",
                        versionTag = release.tagName,
                        success = true,
                        summaryAr = if (release.isMandatory) {
                            "تم رصد تحديث إلزامي جديد (${release.tagName})"
                        } else {
                            "تم رصد تحديث جديد (${release.tagName})"
                        },
                        summaryEn = if (release.isMandatory) {
                            "Mandatory update detected (${release.tagName})"
                        } else {
                            "New update detected (${release.tagName})"
                        }
                    )

                    val canAutoDownload = isAutoCheck &&
                        currentSettings.autoDownloadEnabled &&
                        release.hasDownloadableApk &&
                        !isIgnored &&
                        (_downloadState.value is UpdateDownloadUiState.Idle ||
                            _downloadState.value is UpdateDownloadUiState.Cancelled)

                    if (canAutoDownload) {
                        startDownload(release)
                    }
                }
            }
        }
    }

    fun startDownload(release: ParsedReleaseInfo): Job {
        downloadJob?.cancel()
        lastAttemptedRelease = release
        val job = scope.launch {
            downloadAndVerifySuspend(release)
        }
        downloadJob = job
        return job
    }

    suspend fun downloadAndVerifySuspend(release: ParsedReleaseInfo) {
        lastAttemptedRelease = release
        _installStatusMessage.value = null

        if (!release.hasDownloadableApk) {
            val ar = "لا يوجد ملف APK متوافق مرفق في هذا الإصدار الرسمي."
            val en = "No compatible APK asset is attached to this official release."
            _downloadState.value = UpdateDownloadUiState.Failed(release, ar, en)
            recordHistory("DOWNLOAD", release.tagName, false, ar, en)
            return
        }

        _downloadState.value = UpdateDownloadUiState.Downloading(
            release = release,
            downloadedBytes = 0L,
            totalBytes = release.apkSizeBytes,
            progressPercent = 0,
            speedBytesPerSec = 0L
        )

        val result = try {
            releaseClient.downloadApkFile(context, release) { progress ->
                _downloadState.value = UpdateDownloadUiState.Downloading(
                    release = release,
                    downloadedBytes = progress.downloadedBytes,
                    totalBytes = progress.totalBytes,
                    progressPercent = progress.progressPercent,
                    speedBytesPerSec = progress.speedBytesPerSec
                )
            }
        } catch (_: CancellationException) {
            _downloadState.value = UpdateDownloadUiState.Cancelled(release)
            recordHistory(
                "DOWNLOAD",
                release.tagName,
                false,
                "تم إلغاء تحميل التحديث (${release.tagName})",
                "Update download cancelled (${release.tagName})"
            )
            return
        }

        val downloadedFile = result.getOrElse { err ->
            val ar = "فشل تحميل ملف التحديث: ${err.localizedMessage ?: "خطأ غير متوقع"}"
            val en = "Update download failed: ${err.localizedMessage ?: "Unexpected error"}"
            _downloadState.value = UpdateDownloadUiState.Failed(release, ar, en)
            recordHistory("DOWNLOAD", release.tagName, false, ar, en)
            return
        }

        _downloadState.value = UpdateDownloadUiState.Verifying(release)
        val report = integrityVerifier.verifyDownloadedApk(
            apkFile = downloadedFile,
            expectedSizeBytes = release.apkSizeBytes,
            expectedSha256 = release.expectedSha256,
            installedPackageName = installedPackageName,
            installedVersionName = installedVersionName,
            installedVersionCode = installedVersionCode
        )

        if (!report.isValid) {
            // Delete unverified APK immediately
            downloadedFile.delete()
            val (ar, en) = failureMessages(report.failureReason)
            _downloadState.value = UpdateDownloadUiState.Failed(release, ar, en)
            recordHistory("VERIFY", release.tagName, false, ar, en)
            onSecurityAlert?.invoke(
                "APK_VERIFICATION",
                "تم رفض حزمة تحديث (${release.tagName}): $ar",
                "Rejected update APK (${release.tagName}): $en",
                SecurityAlertSeverity.HIGH
            )
            return
        }

        _canInstallPackages.value = canRequestPackageInstallsProvider(context)
        _downloadState.value = UpdateDownloadUiState.ReadyToInstall(
            release = release,
            apkFile = downloadedFile,
            integrityReport = report
        )
        recordHistory(
            "VERIFY",
            release.tagName,
            true,
            "تم تحميل ملف التحديث والتحقق من توقيعه وسلامته (${release.tagName})",
            "Update downloaded & verified (${release.tagName})"
        )
    }

    fun cancelDownload() {
        releaseClient.cancelActiveDownload()
        downloadJob?.cancel()
        val currentRelease = when (val st = _downloadState.value) {
            is UpdateDownloadUiState.Downloading -> st.release
            is UpdateDownloadUiState.Verifying -> st.release
            else -> lastAttemptedRelease
        }
        _downloadState.value = UpdateDownloadUiState.Cancelled(currentRelease)
    }

    fun retryLastDownload() {
        val target = lastAttemptedRelease
            ?: (_checkState.value as? UpdateCheckUiState.UpdateAvailable)?.release
            ?: return
        startDownload(target)
    }

    fun ignoreOptionalUpdate(release: ParsedReleaseInfo) {
        if (release.isMandatory) return
        val nextSettings = _settingsState.value.copy(ignoredVersionTag = release.tagName)
        persistenceStore.save(nextSettings)
        _settingsState.value = nextSettings
        val currentCheck = _checkState.value
        if (currentCheck is UpdateCheckUiState.UpdateAvailable &&
            currentCheck.release.tagName == release.tagName
        ) {
            _checkState.value = currentCheck.copy(isIgnored = true)
        }
    }

    fun clearIgnoredUpdate() {
        val nextSettings = _settingsState.value.copy(ignoredVersionTag = "")
        persistenceStore.save(nextSettings)
        _settingsState.value = nextSettings
        val currentCheck = _checkState.value
        if (currentCheck is UpdateCheckUiState.UpdateAvailable) {
            _checkState.value = currentCheck.copy(isIgnored = false)
        }
    }

    fun setAutoCheckEnabled(enabled: Boolean) {
        val next = _settingsState.value.copy(autoCheckEnabled = enabled)
        persistenceStore.save(next)
        _settingsState.value = next
    }

    fun setAutoDownloadEnabled(enabled: Boolean) {
        val next = _settingsState.value.copy(autoDownloadEnabled = enabled)
        persistenceStore.save(next)
        _settingsState.value = next
    }

    fun prepareAndLaunchInstall(launchIntent: (Intent) -> Unit): InstallDispatchResult {
        val ready = _downloadState.value as? UpdateDownloadUiState.ReadyToInstall
            ?: return InstallDispatchResult.NotReady(
                reasonAr = "لم يكتمل تحميل ملف التحديث أو التحقق منه بعد.",
                reasonEn = "Update APK is not downloaded and verified yet."
            )

        if (!ready.apkFile.exists() || ready.apkFile.length() <= 0L) {
            val ar = "ملف التحديث غير موجود. يرجى إعادة التحميل."
            val en = "Update file is missing. Please download again."
            _downloadState.value = UpdateDownloadUiState.Failed(ready.release, ar, en)
            return InstallDispatchResult.NotReady(ar, en)
        }

        val canInstall = canRequestPackageInstallsProvider(context)
        _canInstallPackages.value = canInstall
        if (!canInstall) {
            val settingsIntent = AndroidUpdateInstallerHelper.createManageUnknownSourcesIntent(context)
            _installStatusMessage.value = Pair(
                "يتطلب أندرويد تفعيل إذن «تثبيت التطبيقات من هذا المصدر» أولاً، ثم عد واضغط تثبيت.",
                "Android requires enabling 'Install unknown apps' permission for Noorix first."
            )
            return InstallDispatchResult.NeedsUnknownSourcesPermission(settingsIntent)
        }

        return try {
            val installIntent = AndroidUpdateInstallerHelper.createInstallApkIntent(context, ready.apkFile)
            launchIntent(installIntent)
            recordHistory(
                actionType = "INSTALL_DISPATCH",
                versionTag = ready.release.tagName,
                success = true,
                summaryAr = "تم فتح مثبّت نظام أندرويد لتأكيد التثبيت (${ready.release.tagName})",
                summaryEn = "Opened official Android installer for user confirmation (${ready.release.tagName})"
            )
            _installStatusMessage.value = Pair(
                "تم فتح مثبّت أندرويد الرسمي. أكّد التثبيت من نافذة النظام، وستبقى جميع بياناتك محفوظة.",
                "Android system installer opened. Confirm installation to upgrade safely while keeping all data."
            )
            InstallDispatchResult.LaunchedInstaller(installIntent)
        } catch (e: Exception) {
            val ar = "تعذر فتح مثبّت النظام: ${e.localizedMessage ?: "خطأ غير متوقع"}"
            val en = "Failed to open Android package installer: ${e.localizedMessage ?: "Unknown error"}"
            recordHistory("INSTALL_DISPATCH", ready.release.tagName, false, ar, en)
            _installStatusMessage.value = Pair(ar, en)
            InstallDispatchResult.NotReady(ar, en)
        }
    }

    private fun recordHistory(
        actionType: String,
        versionTag: String,
        success: Boolean,
        summaryAr: String,
        summaryEn: String
    ) {
        val entry = UpdateHistoryEntry(
            id = "${nowMillisProvider()}_$actionType",
            timestampMillis = nowMillisProvider(),
            actionType = actionType,
            versionTag = versionTag,
            success = success,
            summaryAr = summaryAr,
            summaryEn = summaryEn
        )
        _settingsState.value = persistenceStore.appendHistory(entry)
    }

    private fun failureMessages(reason: ApkIntegrityFailure?): Pair<String, String> = when (reason) {
        ApkIntegrityFailure.FILE_MISSING_OR_EMPTY -> Pair(
            "ملف التحديث مفقود أو فارغ.",
            "Downloaded APK file is missing or empty."
        )
        ApkIntegrityFailure.SIZE_MISMATCH -> Pair(
            "فشل التحقق: حجم الملف المحمّل لا يطابق حجم الإصدار الرسمي.",
            "Integrity check failed: downloaded file size does not match release asset size."
        )
        ApkIntegrityFailure.SHA256_MISMATCH -> Pair(
            "فشل التحقق: بصمة SHA-256 لا تطابق الإصدار الرسمي وتم حذف الملف.",
            "Integrity check failed: SHA-256 checksum mismatch. File removed."
        )
        ApkIntegrityFailure.CORRUPT_APK_ARCHIVE -> Pair(
            "ملف التحديث تالف أو ليس حزمة Android APK صالحة.",
            "Downloaded file is corrupt or not a valid Android APK package."
        )
        ApkIntegrityFailure.PACKAGE_NAME_MISMATCH -> Pair(
            "تم رفض الملف: معرّف الحزمة لا يطابق تطبيق نوريكس الرسمي.",
            "Rejected: APK package ID does not match Noorix ($installedPackageName)."
        )
        ApkIntegrityFailure.VERSION_DOWNGRADE_OR_SAME -> Pair(
            "تم رفض الحزمة: رقم الإصدار ليس أحدث من الإصدار المثبت حالياً.",
            "Rejected: APK version is older or identical to the installed build."
        )
        ApkIntegrityFailure.SIGNATURE_MISMATCH -> Pair(
            "تم رفض الملف: التوقيع الرقمي لا يطابق توقيع Vexora Studio للتطبيق المثبت.",
            "Rejected: APK signing certificate does not match the installed Vexora Studio signature."
        )
        null -> Pair(
            "تعذر التحقق من سلامة ملف التحديث.",
            "Could not verify update APK integrity."
        )
    }

    companion object {
        private const val AUTO_CHECK_INTERVAL_MILLIS = 6 * 60 * 60 * 1000L
    }
}
