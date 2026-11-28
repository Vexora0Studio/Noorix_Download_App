package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.updater.InstallDispatchResult
import com.example.updater.ParsedReleaseInfo
import com.example.updater.UpdateCheckUiState
import com.example.updater.UpdateDownloadUiState
import com.example.updater.UpdateHistoryEntry
import com.example.updater.UpdateSettingsSnapshot
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppUpdatesScreen(
    preferences: UserPreferences,
    isOnline: Boolean,
    checkState: UpdateCheckUiState,
    downloadState: UpdateDownloadUiState,
    updaterSettings: UpdateSettingsSnapshot,
    canInstallPackages: Boolean,
    installStatusMessage: Pair<String, String>?,
    onRefreshPermission: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onStartDownload: (ParsedReleaseInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onRetryDownload: () -> Unit,
    onIgnoreOptionalUpdate: (ParsedReleaseInfo) -> Unit,
    onClearIgnoredUpdate: () -> Unit,
    onToggleAutoCheck: (Boolean) -> Unit,
    onToggleAutoDownload: (Boolean) -> Unit,
    onInstallVerifiedApk: ((Intent) -> Unit) -> InstallDispatchResult,
    onDismissStatusMessage: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        onRefreshPermission()
    }

    val startActivitySafely: (Intent) -> Unit = { intent ->
        context.startActivity(intent)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("app_updates_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Card
        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("app_updates_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isAr) "رجوع" else "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "تحديث التطبيق" else "App Updates",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) {
                                "التحقق الرسمي من إصدارات Vexora Studio عبر GitHub Releases"
                            } else {
                                "Official Vexora Studio updates via GitHub Releases"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Installed Version + Check Button
        item {
            GlassCard(modifier = Modifier.testTag("app_updates_installed_card")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isAr) {
                                    "الإصدار المثبت حالياً: v${BuildConfig.VERSION_NAME}"
                                } else {
                                    "Installed Version: v${BuildConfig.VERSION_NAME}"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("installed_version_text")
                            )
                            Text(
                                text = if (isAr) {
                                    "رقم البناء ${BuildConfig.VERSION_CODE} • المصدر: ${preferences.githubReleaseRepo}"
                                } else {
                                    "Build ${BuildConfig.VERSION_CODE} • Source: ${preferences.githubReleaseRepo}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (updaterSettings.lastCheckedEpochMillis > 0L) {
                                Text(
                                    text = if (isAr) {
                                        "آخر فحص: ${formatEpochDate(updaterSettings.lastCheckedEpochMillis)}"
                                    } else {
                                        "Last checked: ${formatEpochDate(updaterSettings.lastCheckedEpochMillis)}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onCheckForUpdates,
                    enabled = checkState !is UpdateCheckUiState.Checking,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("check_updates_button")
                ) {
                    if (checkState is UpdateCheckUiState.Checking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isAr) "جاري التحقق من التحديثات..." else "Checking for updates...")
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isAr) "التحقق من وجود تحديثات" else "Check for Updates")
                    }
                }
            }
        }

        // Update Check Result Section
        when (checkState) {
            is UpdateCheckUiState.Idle -> {
                item {
                    GlassCard {
                        Text(
                            text = if (isAr) {
                                "اضغط «التحقق من وجود تحديثات» للاتصال بمصدر GitHub الرسمي والتحقق من أحدث إصدار."
                            } else {
                                "Tap 'Check for Updates' to contact the official GitHub Releases API."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is UpdateCheckUiState.Checking -> Unit

            is UpdateCheckUiState.UpToDate -> {
                item {
                    GlassCard(
                        containerColor = Color(0xFF10B981).copy(alpha = 0.12f),
                        borderColor = Color(0xFF059669).copy(alpha = 0.45f),
                        modifier = Modifier.testTag("update_up_to_date_card")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF059669),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isAr) "التطبيق محدّث على آخر إصدار" else "You're up to date!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF065F46)
                                )
                                val remoteTag = checkState.latestRelease?.tagName
                                Text(
                                    text = if (isAr) {
                                        "الإصدار المثبت v${checkState.installedVersionName} هو الأحدث${if (remoteTag != null) " (الأحدث المنشور: $remoteTag)" else ""}."
                                    } else {
                                        "Installed v${checkState.installedVersionName} is current${if (remoteTag != null) " (latest published: $remoteTag)" else ""}."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            is UpdateCheckUiState.Error -> {
                item {
                    GlassCard(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                        borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
                        modifier = Modifier.testTag("update_error_card")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAr) "تعذر التحقق من التحديثات" else "Update Check Failed",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = if (isAr) checkState.messageAr else checkState.messageEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onCheckForUpdates,
                            modifier = Modifier.testTag("retry_check_updates_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isAr) "إعادة المحاولة" else "Retry")
                        }
                    }
                }
            }

            is UpdateCheckUiState.UpdateAvailable -> {
                item {
                    val release = checkState.release
                    AvailableReleaseCard(
                        release = release,
                        isIgnored = checkState.isIgnored,
                        isArabic = isAr,
                        downloadState = downloadState,
                        canInstallPackages = canInstallPackages,
                        onStartDownload = { onStartDownload(release) },
                        onCancelDownload = onCancelDownload,
                        onRetryDownload = onRetryDownload,
                        onIgnoreOptional = { onIgnoreOptionalUpdate(release) },
                        onClearIgnored = onClearIgnoredUpdate,
                        onInstallVerifiedApk = {
                            when (val res = onInstallVerifiedApk(startActivitySafely)) {
                                is InstallDispatchResult.NeedsUnknownSourcesPermission -> {
                                    startActivitySafely(res.settingsIntent)
                                }
                                else -> Unit
                            }
                        }
                    )
                }
            }
        }

        // Install Status / Permission Feedback Banner
        item {
            AnimatedVisibility(visible = installStatusMessage != null) {
                installStatusMessage?.let { (msgAr, msgEn) ->
                    GlassCard(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.testTag("install_status_banner")
                    ) {
                        Text(
                            text = if (isAr) msgAr else msgEn,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedButton(onClick = onDismissStatusMessage) {
                            Text(if (isAr) "حسناً" else "OK")
                        }
                    }
                }
            }
        }

        // Auto-update Preferences Card
        item {
            GlassCard(modifier = Modifier.testTag("app_updates_preferences_card")) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAr) "خيارات التحديث والأمان" else "Update & Safety Preferences",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                UpdateSwitchRow(
                    title = if (isAr) "التحقق التلقائي من التحديثات" else "Automatic update checks",
                    subtitle = if (isAr) {
                        "التحقق دوريّاً عند فتح التطبيق وتوفر الإنترنت"
                    } else {
                        "Check automatically on startup when online"
                    },
                    checked = updaterSettings.autoCheckEnabled,
                    testTag = "auto_check_updates_switch",
                    onCheckedChange = onToggleAutoCheck
                )

                UpdateSwitchRow(
                    title = if (isAr) "التحميل التلقائي للتحديثات المتاحة" else "Auto-download new updates",
                    subtitle = if (isAr) {
                        "تحميل ملف APK والتحقق منه تلقائياً مع طلب تأكيدك قبل التثبيت"
                    } else {
                        "Download & verify new APKs automatically (still asks your confirmation to install)"
                    },
                    checked = updaterSettings.autoDownloadEnabled,
                    testTag = "auto_download_updates_switch",
                    onCheckedChange = onToggleAutoDownload
                )

                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isAr) {
                            "البيانات المحفوظة محمية: تبقى تلاوتك، المهام اليومية، سجل الحفظ، المفضلة، ومحادثات Noorix AI كما هي تماماً بعد التحديث."
                        } else {
                            "User data preserved: Quran progress, bookmarks, daily tasks, memorization, and Noorix AI history stay intact when upgrading."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }

        // History Log Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isAr) "سجل آخر عمليات التحديث" else "Update Activity Log",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (updaterSettings.history.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        text = if (isAr) "لا توجد عمليات تحديث مسجلة بعد." else "No update checks recorded yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(updaterSettings.history.take(10), key = { it.id }) { entry ->
                UpdateHistoryRow(entry = entry, isArabic = isAr)
            }
        }

        // Structured Release History & Version Management (v3.1)
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isAr) "سجل الإصدارات والمميزات الرسمية" else "Official Release Version Registry",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .testTag("app_updates_version_registry_header")
            )
        }
        items(com.example.updater.AppVersionRegistry.releases, key = { it.versionName }) { rel ->
            GlassCard {
                Text(
                    text = if (isAr) rel.titleAr else rel.titleEn,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "v${rel.versionName} (${rel.versionCode}) • ${rel.releaseDate}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                val feats = if (isAr) rel.newFeaturesAr else rel.newFeaturesEn
                feats.forEach { f ->
                    Text(
                        text = "• $f",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 1.dp)
                    )
                }
            }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}

@Composable
private fun AvailableReleaseCard(
    release: ParsedReleaseInfo,
    isIgnored: Boolean,
    isArabic: Boolean,
    downloadState: UpdateDownloadUiState,
    canInstallPackages: Boolean,
    onStartDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onRetryDownload: () -> Unit,
    onIgnoreOptional: () -> Unit,
    onClearIgnored: () -> Unit,
    onInstallVerifiedApk: () -> Unit
) {
    GlassCard(
        borderColor = if (release.isMandatory) {
            Color(0xFFD97706).copy(alpha = 0.7f)
        } else {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        },
        modifier = Modifier.testTag("update_available_card")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Default.NewReleases,
                    contentDescription = null,
                    tint = if (release.isMandatory) Color(0xFFD97706) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = release.releaseName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.testTag("available_release_name")
                    )
                    Text(
                        text = buildString {
                            append(release.tagName)
                            if (release.publishedAtIso.isNotBlank()) {
                                append(" • ")
                                append(formatIsoDate(release.publishedAtIso))
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("available_release_tag_date")
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = if (release.isMandatory) {
                    Color(0xFFF59E0B).copy(alpha = 0.18f)
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
            ) {
                Text(
                    text = if (release.isMandatory) {
                        if (isArabic) "تحديث مهم" else "Mandatory"
                    } else {
                        if (isArabic) "اختياري" else "Optional"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (release.isMandatory) Color(0xFFB45309) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        if (isIgnored && !release.isMandatory) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isArabic) "تم تجاهل تنبيه هذا الإصدار" else "This optional update is muted",
                        style = MaterialTheme.typography.labelSmall
                    )
                    OutlinedButton(onClick = onClearIgnored) {
                        Text(if (isArabic) "إظهار" else "Unmute")
                    }
                }
            }
        }

        if (release.releaseNotes.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isArabic) "ما الجديد في هذا الإصدار:" else "Release Notes:",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = release.releaseNotes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("available_release_notes")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (release.apkSizeBytes > 0L) {
                    val mb = release.apkSizeBytes / (1024.0 * 1024.0)
                    if (isArabic) {
                        String.format(Locale.US, "حجم ملف التحديث: %.2f MB", mb)
                    } else {
                        String.format(Locale.US, "Update Size: %.2f MB", mb)
                    }
                } else {
                    if (isArabic) "الحجم غير محدد في المصدر" else "Size not reported by release"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.testTag("available_release_size")
            )
            release.apkAssetName?.let { asset ->
                Text(
                    text = asset,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (downloadState) {
            is UpdateDownloadUiState.Idle, is UpdateDownloadUiState.Cancelled -> {
                if (release.hasDownloadableApk) {
                    Button(
                        onClick = onStartDownload,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("download_update_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isArabic) "تحميل وتثبيت التحديث" else "Download Update"
                        )
                    }
                    if (!release.isMandatory && !isIgnored) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onIgnoreOptional,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ignore_optional_update_button")
                        ) {
                            Icon(Icons.Default.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isArabic) "تجاهل هذا التحديث الاختياري" else "Ignore this optional update")
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("no_apk_asset_notice")
                    ) {
                        Text(
                            text = if (isArabic) {
                                "لا يوجد ملف APK متوافق مرفق مع هذا الإصدار على GitHub حالياً."
                            } else {
                                "No compatible APK file is attached to this GitHub release yet."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            is UpdateDownloadUiState.Downloading -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("update_downloading_panel")
                ) {
                    val dlMb = downloadState.downloadedBytes / (1024.0 * 1024.0)
                    val totMb = downloadState.totalBytes.coerceAtLeast(downloadState.downloadedBytes) / (1024.0 * 1024.0)
                    val speedStr = formatSpeed(downloadState.speedBytesPerSec)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isArabic) {
                                "جاري التحميل: ${downloadState.progressPercent}%"
                            } else {
                                "Downloading: ${downloadState.progressPercent}%"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$speedStr • ${String.format(Locale.US, "%.2f / %.2f MB", dlMb, totMb)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (downloadState.progressPercent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onCancelDownload,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cancel_download_button")
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isArabic) "إلغاء التحميل" else "Cancel Download")
                    }
                }
            }

            is UpdateDownloadUiState.Verifying -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("update_verifying_panel")
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isArabic) {
                            "جاري التحقق من توقيع Vexora Studio وسلامة ملف APK..."
                        } else {
                            "Verifying Vexora Studio signature & APK integrity..."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            is UpdateDownloadUiState.ReadyToInstall -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("update_ready_install_panel")
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF10B981).copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, Color(0xFF059669).copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = Color(0xFF059669),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) {
                                        "تم التحقق من التوقيع الرقمي والحزمة بنجاح"
                                    } else {
                                        "APK Integrity & Signature Verified"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF065F46)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "SHA-256: ${downloadState.integrityReport.sha256Hex.take(24)}...",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!canInstallPackages) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF59E0B).copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = Color(0xFFD97706),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isArabic) {
                                        "يلزم منح إذن تثبيت التطبيقات من مصدر نوريكس في إعدادات النظام للمتابعة."
                                    } else {
                                        "Grant 'Install unknown apps' permission for Noorix in Android Settings to install."
                                    },
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onInstallVerifiedApk,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0284C7)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("install_update_button")
                    ) {
                        Icon(Icons.Default.Android, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (!canInstallPackages) {
                                if (isArabic) "منح إذن التثبيت" else "Allow Install Permission"
                            } else {
                                if (isArabic) "تثبيت التحديث الآن" else "Install Update Now"
                            }
                        )
                    }
                }
            }

            is UpdateDownloadUiState.Failed -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("update_download_failed_panel")
                ) {
                    Text(
                        text = if (isArabic) downloadState.reasonAr else downloadState.reasonEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onRetryDownload,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("retry_download_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isArabic) "إعادة المحاولة" else "Retry Download")
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun UpdateHistoryRow(entry: UpdateHistoryEntry, isArabic: Boolean) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (entry.success) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = if (entry.success) Color(0xFF059669) else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isArabic) entry.summaryAr else entry.summaryEn,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${entry.versionTag} • ${formatEpochDate(entry.timestampMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatSpeed(bytesPerSec: Long): String {
    if (bytesPerSec <= 0L) return "0 KB/s"
    val kb = bytesPerSec / 1024.0
    return if (kb >= 1024.0) {
        String.format(Locale.US, "%.2f MB/s", kb / 1024.0)
    } else {
        String.format(Locale.US, "%.0f KB/s", kb)
    }
}

private fun formatEpochDate(epochMillis: Long): String {
    if (epochMillis <= 0L) return ""
    return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(epochMillis))
}

private fun formatIsoDate(iso: String): String {
    return iso.take(10)
}
