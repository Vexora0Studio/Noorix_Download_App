package com.example

import android.app.Application
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.UserPreferences
import com.example.data.repository.AiChatMessage
import com.example.data.repository.AiRole
import com.example.data.repository.V2PersistenceStore
import com.example.ui.screens.AppUpdatesScreen
import com.example.ui.theme.NoorixTheme
import com.example.updater.ApkArchiveInspection
import com.example.updater.ApkInspector
import com.example.updater.ApkIntegrityFailure
import com.example.updater.ApkIntegrityVerifier
import com.example.updater.AppUpdaterController
import com.example.updater.AppVersionComparator
import com.example.updater.GitHubReleaseUpdateClient
import com.example.updater.InstallDispatchResult
import com.example.updater.UpdateCheckUiState
import com.example.updater.UpdateDownloadUiState
import com.example.updater.UpdatePersistenceStore
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.net.InetSocketAddress
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class AppUpdaterTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var app: Application
    private lateinit var server: HttpServer
    private lateinit var baseUrl: String
    private lateinit var testScope: CoroutineScope
    private lateinit var okHttp: OkHttpClient

    @Volatile
    private var releaseResponseCode: Int = 200

    @Volatile
    private var releaseResponseJson: String = "{}"

    @Volatile
    private var apkBytes: ByteArray = ByteArray(128 * 1024) { (it % 251).toByte() }

    private val apkAttemptCounter = AtomicInteger(0)

    @Volatile
    private var failFirstApkDownload: Boolean = false

    @Volatile
    private var canInstallAllowed: Boolean = true

    @Volatile
    private var fakeArchiveInspection: ApkArchiveInspection = ApkArchiveInspection(
        parsedOk = true,
        packageName = "com.aistudio.noorix.vxmzpk",
        versionName = "3.1.0",
        versionCode = 4L,
        signatureSha256Digests = setOf(TRUSTED_CERT_SHA256)
    )

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        testScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        okHttp = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()

        // Clean any persisted updater state between tests
        File(app.filesDir, "noorix_updater_state.json").delete()
        File(app.filesDir, "noorix_updates").deleteRecursively()

        apkAttemptCounter.set(0)
        failFirstApkDownload = false
        canInstallAllowed = true

        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/repos/vexora0studio/Noorix_Download_App/releases/latest") { exchange ->
            val body = releaseResponseJson.toByteArray(Charsets.UTF_8)
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(releaseResponseCode, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
        }
        server.createContext("/assets/Noorix-v3.1.0.apk") { exchange ->
            val attempt = apkAttemptCounter.incrementAndGet()
            if (failFirstApkDownload && attempt == 1) {
                val err = "Temporary error".toByteArray()
                exchange.sendResponseHeaders(500, err.size.toLong())
                exchange.responseBody.use { it.write(err) }
                return@createContext
            }
            val payload = apkBytes
            exchange.responseHeaders.add("Content-Type", "application/vnd.android.package-archive")
            exchange.sendResponseHeaders(200, payload.size.toLong())
            exchange.responseBody.use { it.write(payload) }
        }
        server.start()
        baseUrl = "http://127.0.0.1:${server.address.port}/"
    }

    @After
    fun tearDown() {
        server.stop(0)
        testScope.cancel()
    }

    private fun createController(
        installedVersionName: String = "3.0",
        installedVersionCode: Long = 3L
    ): AppUpdaterController {
        val inspector = object : ApkInspector {
            override fun getInstalledAppSignatureDigests(packageName: String): Set<String> =
                setOf(TRUSTED_CERT_SHA256)

            override fun inspectArchive(apkFile: File): ApkArchiveInspection =
                fakeArchiveInspection
        }
        return AppUpdaterController(
            context = app,
            scope = testScope,
            releaseClient = GitHubReleaseUpdateClient(
                okHttpClient = okHttp,
                apiBaseUrl = baseUrl,
                allowInsecureLocalhostForTesting = true
            ),
            integrityVerifier = ApkIntegrityVerifier(inspector),
            persistenceStore = UpdatePersistenceStore(app),
            installedPackageName = "com.aistudio.noorix.vxmzpk",
            installedVersionName = installedVersionName,
            installedVersionCode = installedVersionCode,
            canRequestPackageInstallsProvider = { canInstallAllowed }
        )
    }

    private fun releaseJson(
        tag: String,
        name: String,
        body: String,
        publishedAt: String = "2026-12-01T10:15:30Z",
        assetSize: Long = apkBytes.size.toLong(),
        includeApkAsset: Boolean = true
    ): String {
        val assetsJson = if (includeApkAsset) {
            """
            [
              {
                "name": "Noorix-v3.1.0.apk",
                "size": $assetSize,
                "download_count": 42,
                "browser_download_url": "${baseUrl}assets/Noorix-v3.1.0.apk"
              }
            ]
            """.trimIndent()
        } else {
            "[]"
        }
        return """
        {
          "tag_name": "$tag",
          "name": "$name",
          "draft": false,
          "prerelease": false,
          "published_at": "$publishedAt",
          "body": "${body.replace("\"", "\\\"").replace("\n", "\\n")}",
          "html_url": "https://github.com/vexora0studio/Noorix_Download_App/releases/tag/$tag",
          "assets": $assetsJson
        }
        """.trimIndent()
    }

    // 1. Test: No update available (installed v3.0 == remote v3.0)
    @Test
    fun test1_noUpdateAvailableWhenLatestMatchesInstalled() {
        runBlocking {
        assertFalse(AppVersionComparator.isRemoteNewer("3.0", 3L, "v3.0"))
        assertFalse(AppVersionComparator.isRemoteNewer("3.0", 3L, "v2.9"))
        assertTrue(AppVersionComparator.isRemoteNewer("3.0", 3L, "v3.0.1"))
        assertTrue(AppVersionComparator.isRemoteNewer("3.0", 3L, "v3.1.0"))

        releaseResponseCode = 200
        releaseResponseJson = releaseJson(
            tag = "v3.0",
            name = "Noorix v3.0",
            body = "Current stable release"
        )
        val controller = createController()
        controller.checkForUpdatesSuspend("vexora0studio/Noorix_Download_App", isOnline = true)

        val state = controller.checkState.value
        assertTrue(state is UpdateCheckUiState.UpToDate)
        assertEquals("3.0", (state as UpdateCheckUiState.UpToDate).installedVersionName)
        assertTrue(controller.settingsState.value.history.isNotEmpty())
        }
    }

    // 2. Test: New version detected + 3. Test: Real metadata displayed accurately in UI
    @Test
    fun test2And3_newVersionDetectedAndRealMetadataDisplayedInUi() {
        runBlocking {
        val notes = "تحسينات حقيقية في نظام التحديث والأذان والأداء"
        releaseResponseCode = 200
        releaseResponseJson = releaseJson(
            tag = "v3.1.0",
            name = "Noorix Official v3.1.0",
            body = notes,
            publishedAt = "2026-12-01T10:15:30Z",
            assetSize = apkBytes.size.toLong()
        )
        val controller = createController()
        controller.checkForUpdatesSuspend("vexora0studio/Noorix_Download_App", isOnline = true)

        val state = controller.checkState.value as? UpdateCheckUiState.UpdateAvailable
        assertNotNull(state)
        assertEquals("v3.1.0", state!!.release.tagName)
        assertEquals("Noorix Official v3.1.0", state.release.releaseName)
        assertEquals("2026-12-01T10:15:30Z", state.release.publishedAtIso)
        assertEquals(notes, state.release.releaseNotes)
        assertEquals(apkBytes.size.toLong(), state.release.apkSizeBytes)
        assertEquals("${baseUrl}assets/Noorix-v3.1.0.apk", state.release.apkDownloadUrl)
        assertFalse(state.release.isMandatory)

        // Render AppUpdatesScreen and verify real metadata appears
        composeRule.setContent {
            val check by controller.checkState.collectAsStateWithLifecycle()
            val dl by controller.downloadState.collectAsStateWithLifecycle()
            val settings by controller.settingsState.collectAsStateWithLifecycle()
            val canInstall by controller.canInstallPackages.collectAsStateWithLifecycle()
            val msg by controller.installStatusMessage.collectAsStateWithLifecycle()
            NoorixTheme(darkTheme = false, isArabic = true) {
                AppUpdatesScreen(
                    preferences = UserPreferences(),
                    isOnline = true,
                    checkState = check,
                    downloadState = dl,
                    updaterSettings = settings,
                    canInstallPackages = canInstall,
                    installStatusMessage = msg,
                    onRefreshPermission = {},
                    onCheckForUpdates = {},
                    onStartDownload = {},
                    onCancelDownload = {},
                    onRetryDownload = {},
                    onIgnoreOptionalUpdate = { controller.ignoreOptionalUpdate(it) },
                    onClearIgnoredUpdate = { controller.clearIgnoredUpdate() },
                    onToggleAutoCheck = {},
                    onToggleAutoDownload = {},
                    onInstallVerifiedApk = { controller.prepareAndLaunchInstall(it) },
                    onDismissStatusMessage = {},
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("update_available_card").assertIsDisplayed()
        composeRule.onNodeWithText("Noorix Official v3.1.0").assertIsDisplayed()
        composeRule.onNodeWithText(notes).assertIsDisplayed()
        composeRule.onNodeWithTag("download_update_button").assertIsDisplayed()
        }
    }

    // 4. Test: Real update file download & SHA-256 verification
    @Test
    fun test4_realApkFileDownloadsStreamsToPrivateUpdatesDirAndVerifies() {
        runBlocking {
        releaseResponseCode = 200
        releaseResponseJson = releaseJson(
            tag = "v3.1.0",
            name = "Noorix v3.1.0",
            body = "Release v3.1.0"
        )
        val controller = createController()
        controller.checkForUpdatesSuspend("vexora0studio/Noorix_Download_App", isOnline = true)
        val available = controller.checkState.value as UpdateCheckUiState.UpdateAvailable

        controller.downloadAndVerifySuspend(available.release)

        val dlState = controller.downloadState.value
        assertTrue("Expected ReadyToInstall but was $dlState", dlState is UpdateDownloadUiState.ReadyToInstall)
        val ready = dlState as UpdateDownloadUiState.ReadyToInstall
        assertTrue(ready.apkFile.exists())
        assertEquals(apkBytes.size.toLong(), ready.apkFile.length())
        assertTrue(ready.integrityReport.isValid)
        assertTrue(ready.integrityReport.signatureMatchesInstalled)
        assertEquals("com.aistudio.noorix.vxmzpk", ready.integrityReport.archivePackageName)
        assertTrue(ready.integrityReport.sha256Hex.length == 64)
        }
    }

    @Test
    fun test4b_cancelDownloadCleansPartialFileAndMarksCancelled() {
        runBlocking {
            val controller = createController()
            val slowServer = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
            slowServer.createContext("/slow.apk") { exchange ->
                exchange.sendResponseHeaders(200, 10_000_000L)
                try {
                    val chunk = ByteArray(16 * 1024) { 1 }
                    repeat(50) {
                        exchange.responseBody.write(chunk)
                        exchange.responseBody.flush()
                        Thread.sleep(50L)
                    }
                } catch (_: Exception) {
                } finally {
                    runCatching { exchange.close() }
                }
            }
            slowServer.start()
            try {
                val release = com.example.updater.ParsedReleaseInfo(
                    tagName = "v3.1.0",
                    versionName = "3.1.0",
                    remoteVersionCode = 4,
                    releaseName = "Slow APK",
                    releaseNotes = "Cancel test",
                    publishedAtIso = "2026-12-01T10:00:00Z",
                    htmlUrl = "https://github.com/vexora0studio/Noorix_Download_App/releases/tag/v3.1.0",
                    apkAssetName = "slow.apk",
                    apkDownloadUrl = "http://127.0.0.1:${slowServer.address.port}/slow.apk",
                    apkSizeBytes = 10_000_000L,
                    expectedSha256 = null,
                    isMandatory = false
                )
                val job = controller.startDownload(release)
                kotlinx.coroutines.delay(180L)
                controller.cancelDownload()
                job.join()
                assertTrue(controller.downloadState.value is UpdateDownloadUiState.Cancelled)
                val updatesDir = File(app.filesDir, "noorix_updates")
                val leftoverApkOrPart = updatesDir.listFiles().orEmpty().filter {
                    it.name.endsWith(".part") || it.name == "Noorix-3.1.0.apk"
                }
                assertTrue(leftoverApkOrPart.isEmpty())
            } finally {
                slowServer.stop(0)
            }
        }
    }

    // 5. Test: Download failure and Retry recovery
    @Test
    fun test5_downloadFailureThenRetryRecoversCleanly() {
        runBlocking {
        failFirstApkDownload = true
        releaseResponseCode = 200
        releaseResponseJson = releaseJson(
            tag = "v3.1.0",
            name = "Noorix v3.1.0",
            body = "Retry test release"
        )
        val controller = createController()
        controller.checkForUpdatesSuspend("vexora0studio/Noorix_Download_App", isOnline = true)
        val available = controller.checkState.value as UpdateCheckUiState.UpdateAvailable

        // Attempt 1 fails with HTTP 500
        controller.downloadAndVerifySuspend(available.release)
        assertTrue(controller.downloadState.value is UpdateDownloadUiState.Failed)

        // Retry succeeds on attempt 2
        controller.downloadAndVerifySuspend(available.release)
        assertTrue(controller.downloadState.value is UpdateDownloadUiState.ReadyToInstall)
        }
    }

    // 6. Test: File integrity verification rejects tampering, wrong package, wrong signature, downgrade, bad checksum
    @Test
    fun test6_integrityVerifierRejectsTamperedOrInvalidApks() {
        runBlocking {
        releaseResponseCode = 200
        releaseResponseJson = releaseJson(
            tag = "v3.1.0",
            name = "Noorix v3.1.0",
            body = "Integrity test"
        )
        val controller = createController()
        controller.checkForUpdatesSuspend("vexora0studio/Noorix_Download_App", isOnline = true)
        val available = controller.checkState.value as UpdateCheckUiState.UpdateAvailable

        // 6a: Package Name mismatch
        fakeArchiveInspection = ApkArchiveInspection(
            parsedOk = true,
            packageName = "com.malicious.spoof",
            versionName = "3.1.0",
            versionCode = 4L,
            signatureSha256Digests = setOf(TRUSTED_CERT_SHA256)
        )
        controller.downloadAndVerifySuspend(available.release)
        val failedPkg = controller.downloadState.value as UpdateDownloadUiState.Failed
        assertTrue(failedPkg.reasonEn.contains("package ID", ignoreCase = true))

        // 6b: Signature mismatch
        fakeArchiveInspection = ApkArchiveInspection(
            parsedOk = true,
            packageName = "com.aistudio.noorix.vxmzpk",
            versionName = "3.1.0",
            versionCode = 4L,
            signatureSha256Digests = setOf("deadbeef".repeat(8))
        )
        controller.downloadAndVerifySuspend(available.release)
        val failedSig = controller.downloadState.value as UpdateDownloadUiState.Failed
        assertTrue(failedSig.reasonEn.contains("signing certificate", ignoreCase = true))

        // 6c: Corrupt archive
        fakeArchiveInspection = ApkArchiveInspection(parsedOk = false)
        controller.downloadAndVerifySuspend(available.release)
        val failedCorrupt = controller.downloadState.value as UpdateDownloadUiState.Failed
        assertTrue(failedCorrupt.reasonEn.contains("corrupt", ignoreCase = true))

        // 6d: Version downgrade
        fakeArchiveInspection = ApkArchiveInspection(
            parsedOk = true,
            packageName = "com.aistudio.noorix.vxmzpk",
            versionName = "2.0",
            versionCode = 2L,
            signatureSha256Digests = setOf(TRUSTED_CERT_SHA256)
        )
        controller.downloadAndVerifySuspend(available.release)
        val failedDowngrade = controller.downloadState.value as UpdateDownloadUiState.Failed
        assertTrue(failedDowngrade.reasonEn.contains("older or identical", ignoreCase = true))

        // 6e: Direct SHA-256 mismatch check
        val tmpApk = File(app.filesDir, "noorix_updates/test_direct.apk").apply {
            parentFile?.mkdirs()
            writeBytes(apkBytes)
        }
        val verifier = ApkIntegrityVerifier(
            object : ApkInspector {
                override fun getInstalledAppSignatureDigests(packageName: String) = setOf(TRUSTED_CERT_SHA256)
                override fun inspectArchive(apkFile: File) = ApkArchiveInspection(
                    parsedOk = true,
                    packageName = "com.aistudio.noorix.vxmzpk",
                    versionName = "3.1.0",
                    versionCode = 4L,
                    signatureSha256Digests = setOf(TRUSTED_CERT_SHA256)
                )
            }
        )
        val shaFail = verifier.verifyDownloadedApk(
            apkFile = tmpApk,
            expectedSizeBytes = apkBytes.size.toLong(),
            expectedSha256 = "0".repeat(64),
            installedPackageName = "com.aistudio.noorix.vxmzpk",
            installedVersionName = "3.0",
            installedVersionCode = 3L
        )
        assertFalse(shaFail.isValid)
        assertEquals(ApkIntegrityFailure.SHA256_MISMATCH, shaFail.failureReason)
        }
    }

    // 7. Test: Android system package installer dispatch & Unknown Sources permission gate
    // (Note: Test #8 PWA service worker update is N/A because Noorix is a native Android Kotlin/Compose app)
    @Test
    fun test7_androidPackageInstallerIntentAndPermissionFlow() {
        runBlocking {
        releaseResponseCode = 200
        releaseResponseJson = releaseJson(
            tag = "v3.1.0",
            name = "Noorix v3.1.0",
            body = "Installer dispatch test"
        )
        val controller = createController()
        controller.checkForUpdatesSuspend("vexora0studio/Noorix_Download_App", isOnline = true)
        val available = controller.checkState.value as UpdateCheckUiState.UpdateAvailable
        controller.downloadAndVerifySuspend(available.release)
        assertTrue(controller.downloadState.value is UpdateDownloadUiState.ReadyToInstall)

        // When install permission is denied -> requests Unknown Sources Settings screen
        canInstallAllowed = false
        val needsPerm = controller.prepareAndLaunchInstall {}
        assertTrue(needsPerm is InstallDispatchResult.NeedsUnknownSourcesPermission)
        val settingsIntent = (needsPerm as InstallDispatchResult.NeedsUnknownSourcesPermission).settingsIntent
        assertEquals(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, settingsIntent.action)
        assertEquals("package:com.aistudio.noorix.vxmzpk", settingsIntent.dataString)

        // When install permission is granted -> launches Android ACTION_VIEW APK installer via FileProvider URI
        canInstallAllowed = true
        var dispatchedIntent: Intent? = null
        val launched = controller.prepareAndLaunchInstall { dispatchedIntent = it }
        assertTrue(launched is InstallDispatchResult.LaunchedInstaller)
        assertNotNull(dispatchedIntent)
        val launchedIntent = dispatchedIntent!!
        assertEquals(Intent.ACTION_VIEW, launchedIntent.action)
        assertEquals("application/vnd.android.package-archive", launchedIntent.type)
        assertEquals("content", launchedIntent.data?.scheme)
        assertTrue(launchedIntent.data.toString().contains("com.aistudio.noorix.vxmzpk.fileprovider"))
        assertTrue((launchedIntent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0)
        }
    }

    // 9. Test: No fake update shown when source fails or has no APK asset; Mandatory updates cannot be ignored; User data preserved
    @Test
    fun test9_noFakeUpdateOnSourceFailureOrMissingApkAndUserDataPreserved() {
        runBlocking {
        // Seed existing user AI chat history before updater runs
        val v2Store = V2PersistenceStore(app)
        v2Store.saveAiChatHistory(
            listOf(AiChatMessage("msg1", AiRole.USER, "ما فضل قراءة القرآن؟", 1000L))
        )

        // Case A: GitHub API returns HTTP 500 -> Error state, zero fake updates
        releaseResponseCode = 500
        releaseResponseJson = """{"message":"Server error"}"""
        val controller = createController()
        controller.checkForUpdatesSuspend("vexora0studio/Noorix_Download_App", isOnline = true)
        assertTrue(controller.checkState.value is UpdateCheckUiState.Error)

        // Case B: Release exists but has NO .apk asset -> Download button MUST NOT be shown in UI
        releaseResponseCode = 200
        releaseResponseJson = releaseJson(
            tag = "v3.1.0",
            name = "Noorix v3.1.0 (Source Only)",
            body = "No APK attached yet",
            includeApkAsset = false
        )
        controller.checkForUpdatesSuspend("vexora0studio/Noorix_Download_App", isOnline = true)
        val noApkAvailable = controller.checkState.value as UpdateCheckUiState.UpdateAvailable
        assertFalse(noApkAvailable.release.hasDownloadableApk)

        composeRule.setContent {
            val check by controller.checkState.collectAsStateWithLifecycle()
            val dl by controller.downloadState.collectAsStateWithLifecycle()
            val settings by controller.settingsState.collectAsStateWithLifecycle()
            NoorixTheme(darkTheme = false, isArabic = true) {
                AppUpdatesScreen(
                    preferences = UserPreferences(),
                    isOnline = true,
                    checkState = check,
                    downloadState = dl,
                    updaterSettings = settings,
                    canInstallPackages = true,
                    installStatusMessage = null,
                    onRefreshPermission = {},
                    onCheckForUpdates = {},
                    onStartDownload = {},
                    onCancelDownload = {},
                    onRetryDownload = {},
                    onIgnoreOptionalUpdate = {},
                    onClearIgnoredUpdate = {},
                    onToggleAutoCheck = {},
                    onToggleAutoDownload = {},
                    onInstallVerifiedApk = { InstallDispatchResult.NotReady("", "") },
                    onDismissStatusMessage = {},
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        assertEquals(0, composeRule.onAllNodesWithTag("download_update_button").fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("no_apk_asset_notice").assertIsDisplayed()

        // Case C: Mandatory release cannot be ignored, while user data stays intact
        releaseResponseJson = releaseJson(
            tag = "v3.2.0",
            name = "[MANDATORY] Security Update v3.2.0",
            body = "Critical prayer reliability fix",
            includeApkAsset = true
        )
        controller.checkForUpdatesSuspend("vexora0studio/Noorix_Download_App", isOnline = true)
        val mandatory = controller.checkState.value as UpdateCheckUiState.UpdateAvailable
        assertTrue(mandatory.release.isMandatory)
        controller.ignoreOptionalUpdate(mandatory.release)
        assertFalse((controller.checkState.value as UpdateCheckUiState.UpdateAvailable).isIgnored)

        // Confirm existing user AI chat history was never touched
        assertEquals(1, v2Store.loadAiChatHistory().size)
        }
    }

    companion object {
        private const val TRUSTED_CERT_SHA256 =
            "a1b2c3d4e5f60718293a4b5c6d7e8f90a1b2c3d4e5f60718293a4b5c6d7e8f90"
    }
}
