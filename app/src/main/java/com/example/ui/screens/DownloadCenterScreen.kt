package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AdhanVoice
import com.example.data.model.AppLanguage
import com.example.data.model.DownloadTaskState
import com.example.data.model.DownloadTaskStatus
import com.example.data.model.OfflineStorageSummary
import com.example.data.model.SurahSummary
import com.example.data.model.UserPreferences
import com.example.data.repository.IslamicContentProvider
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.ui.viewmodel.SurahListUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DownloadCenterScreen(
    preferences: UserPreferences,
    isOnline: Boolean,
    downloadTaskState: DownloadTaskState,
    storageSummary: OfflineStorageSummary,
    surahListState: SurahListUiState,
    feedbackMessage: String?,
    onBack: () -> Unit,
    onDismissFeedback: () -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadEverything: (Boolean) -> Unit,
    onDownloadAllQuranText: () -> Unit,
    onDownloadSurahAudio: (Int) -> Unit,
    onDeleteSurahAudio: (Int) -> Unit,
    onDeleteAllQuranAudio: () -> Unit,
    onDeleteAllQuranText: () -> Unit,
    onDownloadAdhanVoice: (AdhanVoice) -> Unit,
    onSelectAdhanVoice: (String) -> Unit,
    onTestAdhan: () -> Unit,
    onDeleteAdhanVoice: (String) -> Unit,
    onSelectReciter: (String) -> Unit,
    onPauseDownload: () -> Unit,
    onResumeDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onRetryDownload: () -> Unit,
    onOpenApkDownloadPage: () -> Unit
) {
    val isAr = preferences.language == AppLanguage.ARABIC
    var showEverythingDialog by remember { mutableStateOf(false) }
    var includeShortAudioInAll by remember { mutableStateOf(true) }
    var pendingDeleteAction by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var surahFilterQuery by remember { mutableStateOf("") }

    BackHandler {
        onBack()
    }

    if (showEverythingDialog) {
        val estimatedBytes = if (includeShortAudioInAll) 45L * 1024L * 1024L else 16L * 1024L * 1024L
        val availBytes = storageSummary.availableDeviceBytes
        val enoughSpace = availBytes <= 0L || availBytes > estimatedBytes + 10L * 1024L * 1024L
        AlertDialog(
            onDismissRequest = { showEverythingDialog = false },
            title = {
                Text(
                    text = if (isAr) "تجهيز التطبيق للاستخدام بدون إنترنت" else "Prepare Full Offline Mode",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isAr) {
                            "سيتم تحميل المصحف الكامل (١١٤ سورة بالنص العثماني والترجمة والتفسير) بالإضافة إلى أصوات الأذان الأربعة والتحقق من حزم الأذكار والتعليم."
                        } else {
                            "Downloads the complete Quran (114 Surahs with text, translation & Tafsir), all 4 authentic Adhan voices, and verifies Adhkar & Prayer guides."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = includeShortAudioInAll,
                            onCheckedChange = { includeShortAudioInAll = it }
                        )
                        Text(
                            text = if (isAr) {
                                "تضمين تلاوة الفاتحة وجزء عم (١٩ سورة قصيرة)"
                            } else {
                                "Include Al-Fatihah & Juz Amma audio (19 Surahs)"
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isAr) {
                                    "الحجم التقديري المطلوب: ${formatBytes(estimatedBytes, true)}"
                                } else {
                                    "Estimated download: ${formatBytes(estimatedBytes, false)}"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isAr) {
                                    "المساحة المتاحة على الجهاز: ${formatBytes(availBytes, true)}"
                                } else {
                                    "Available device space: ${formatBytes(availBytes, false)}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (enoughSpace) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.error
                                }
                            )
                        }
                    }
                    if (!isOnline) {
                        Text(
                            text = if (isAr) {
                                "يرجى الاتصال بالإنترنت لبدء التحميل."
                            } else {
                                "Connect to the internet to start downloading."
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = isOnline && enoughSpace,
                    onClick = {
                        showEverythingDialog = false
                        onDownloadEverything(includeShortAudioInAll)
                    },
                    modifier = Modifier.testTag("confirm_download_everything_button")
                ) {
                    Text(if (isAr) "بدء التحميل" else "Start Download")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEverythingDialog = false }) {
                    Text(if (isAr) "إلغاء" else "Cancel")
                }
            }
        )
    }

    pendingDeleteAction?.let { (label, action) ->
        AlertDialog(
            onDismissRequest = { pendingDeleteAction = null },
            title = { Text(if (isAr) "تأكيد الحذف" else "Confirm Delete") },
            text = {
                Text(
                    if (isAr) {
                        "هل تريد بالتأكيد حذف ($label) من الذاكرة المحلية؟ لن يتم حذف أي ملفات أخرى."
                    } else {
                        "Are you sure you want to remove \"$label\" from offline storage?"
                    }
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        action()
                        pendingDeleteAction = null
                    }
                ) {
                    Text(if (isAr) "حذف" else "Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteAction = null }) {
                    Text(if (isAr) "تراجع" else "Cancel")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("download_center_back")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Column {
                    Text(
                        text = if (isAr) "مركز التحميل والأوفلاين" else "Offline & Download Center",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isOnline) {
                            if (isAr) "متصل بالإنترنت • المزامنة متاحة" else "Online Mode • Ready to sync"
                        } else {
                            if (isAr) "وضع عدم الاتصال (أوفلاين)" else "Offline Mode • Local data active"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOnline) Color(0xFF059669) else Color(0xFFD97706)
                    )
                }
            }
            OutlinedButton(
                onClick = onCheckUpdates,
                enabled = isOnline,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.testTag("check_updates_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isAr) "تحديث" else "Sync", style = MaterialTheme.typography.labelSmall)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Feedback banner
            if (!feedbackMessage.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = feedbackMessage,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onDismissFeedback) {
                                Text(if (isAr) "حسناً" else "OK")
                            }
                        }
                    }
                }
            }

            // 1. Connection & Storage Overview Card
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isOnline) Icons.Default.Wifi else Icons.Default.CloudOff,
                                contentDescription = null,
                                tint = if (isOnline) Color(0xFF059669) else Color(0xFFD97706),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isOnline) {
                                        if (isAr) "الوضع المتصل (Online Mode)" else "Online Mode Active"
                                    } else {
                                        if (isAr) "الوضع غير المتصل (Offline Mode)" else "Offline Mode Active"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (preferences.lastSyncedEpochMillis > 0L) {
                                    val fmt = SimpleDateFormat("dd MMM • hh:mm a", if (isAr) Locale("ar") else Locale.ENGLISH)
                                    Text(
                                        text = if (isAr) {
                                            "آخر مزامنة: ${fmt.format(Date(preferences.lastSyncedEpochMillis))}"
                                        } else {
                                            "Last sync: ${fmt.format(Date(preferences.lastSyncedEpochMillis))}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Storage, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isAr) "إجمالي المحفوظات أوفلاين" else "Total Offline Storage",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                                Text(
                                    text = formatBytes(storageSummary.totalDownloadedBytes, isAr),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isAr) "المساحة المتاحة على الهاتف" else "Available Device Storage",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatBytes(storageSummary.availableDeviceBytes, isAr),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF059669)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showEverythingDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("download_everything_button")
                    ) {
                        Icon(Icons.Default.DownloadForOffline, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "تحميل الكل للاستخدام بدون إنترنت" else "Download Everything for Offline Use",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onOpenApkDownloadPage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_official_apk_page_button")
                    ) {
                        Icon(Icons.Default.Android, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "صفحة تحميل Noorix APK الرسمية" else "Official Noorix APK Download Page",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // 2. Active Download Progress Banner
            if (downloadTaskState.status != DownloadTaskStatus.IDLE) {
                item {
                    GlassCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (downloadTaskState.status) {
                                        DownloadTaskStatus.DOWNLOADING -> if (isAr) "جاري التحميل: ${downloadTaskState.currentTitle}" else "Downloading: ${downloadTaskState.currentTitle}"
                                        DownloadTaskStatus.PAUSED -> if (isAr) "متوقف مؤقتاً: ${downloadTaskState.currentTitle}" else "Paused: ${downloadTaskState.currentTitle}"
                                        DownloadTaskStatus.COMPLETED -> if (isAr) "اكتمل التحميل بنجاح" else "Download Completed"
                                        DownloadTaskStatus.FAILED -> downloadTaskState.errorMessage ?: if (isAr) "فشل التحميل" else "Download Failed"
                                        DownloadTaskStatus.IDLE -> ""
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (downloadTaskState.status == DownloadTaskStatus.FAILED) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    }
                                )
                                Text(
                                    text = "${downloadTaskState.progressPercent}% • ${formatBytes(downloadTaskState.downloadedBytes, isAr)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }

                        if (downloadTaskState.status == DownloadTaskStatus.DOWNLOADING ||
                            downloadTaskState.status == DownloadTaskStatus.PAUSED
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { downloadTaskState.progressFraction },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (downloadTaskState.status == DownloadTaskStatus.DOWNLOADING) {
                                OutlinedButton(onClick = onPauseDownload, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isAr) "إيقاف مؤقت" else "Pause")
                                }
                            } else if (downloadTaskState.status == DownloadTaskStatus.PAUSED) {
                                Button(onClick = onResumeDownload, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isAr) "استئناف" else "Resume")
                                }
                            } else if (downloadTaskState.status == DownloadTaskStatus.FAILED) {
                                Button(onClick = onRetryDownload, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isAr) "إعادة المحاولة" else "Retry")
                                }
                            }

                            if (downloadTaskState.status != DownloadTaskStatus.COMPLETED) {
                                OutlinedButton(onClick = onCancelDownload, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isAr) "إلغاء" else "Cancel")
                                }
                            }
                        }
                    }
                }
            }

            // 3. Complete Holy Quran Text Card (114 Surahs)
            item {
                val quranReady = storageSummary.quranTextSurahsDownloaded == 114
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) "نص القرآن الكريم كاملاً (١١٤ سورة)" else "Complete Holy Quran Text (114 Surahs)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) {
                                    "الرسم العثماني + الترجمة + التفسير الميسر • ${storageSummary.quranTextSurahsDownloaded}/114 سورة (${formatBytes(storageSummary.quranTextBytes, true)})"
                                } else {
                                    "Uthmani Arabic + Translation + Tafsir • ${storageSummary.quranTextSurahsDownloaded}/114 Surahs (${formatBytes(storageSummary.quranTextBytes, false)})"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (quranReady) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = "Downloaded",
                                tint = Color(0xFF059669)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (storageSummary.quranTextSurahsDownloaded / 114f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onDownloadAllQuranText,
                            enabled = isOnline && !quranReady,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("download_full_quran_button")
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (quranReady) {
                                    if (isAr) "محمّل بالكامل" else "All 114 Saved"
                                } else {
                                    if (isAr) "تحميل المصحف كاملاً" else "Download 114 Surahs"
                                }
                            )
                        }
                        if (storageSummary.quranTextSurahsDownloaded > 0) {
                            OutlinedButton(
                                onClick = {
                                    val label = if (isAr) "نصوص القرآن المحفوظة" else "Downloaded Quran Text"
                                    pendingDeleteAction = label to onDeleteAllQuranText
                                }
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Quran Text")
                            }
                        }
                    }
                }
            }

            // 4. Offline Adhan Audio Files
            item {
                GlassCard {
                    Text(
                        text = if (isAr) "ملفات الأذان بدون إنترنت" else "Offline Adhan Recordings",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isAr) {
                            "يتم التحقق من سلامة ملف MP3 قبل الحفظ ويعمل تلقائياً بدون إنترنت • ${storageSummary.adhanDownloadedCount}/4 جاهز (${formatBytes(storageSummary.adhanBytes, true)})"
                        } else {
                            "Verified MP3 audio stored locally for offline playback • ${storageSummary.adhanDownloadedCount}/4 Ready (${formatBytes(storageSummary.adhanBytes, false)})"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        storageSummary.adhanFiles.forEach { info ->
                            val isSelected = preferences.selectedAdhanVoiceId == info.voice.id
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                },
                                border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isAr) info.voice.nameAr else info.voice.nameEn,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (info.isDownloaded) {
                                                val tag = if (isAr) "متاح أوفلاين" else "Offline Ready"
                                                "$tag • ${formatBytes(info.fileSizeBytes, isAr)}"
                                            } else {
                                                if (isAr) info.voice.originAr else info.voice.originEn
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (info.isDownloaded) Color(0xFF059669) else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (!isSelected) {
                                            TextButton(onClick = { onSelectAdhanVoice(info.voice.id) }) {
                                                Text(if (isAr) "تعيين" else "Use")
                                            }
                                        }
                                        if (info.isDownloaded) {
                                            IconButton(
                                                onClick = {
                                                    onSelectAdhanVoice(info.voice.id)
                                                    onTestAdhan()
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Default.PlayArrow,
                                                    contentDescription = "Test Offline Adhan",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    val label = if (isAr) info.voice.nameAr else info.voice.nameEn
                                                    pendingDeleteAction = label to { onDeleteAdhanVoice(info.voice.id) }
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Default.DeleteOutline,
                                                    contentDescription = "Delete Adhan",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        } else {
                                            OutlinedButton(
                                                onClick = { onDownloadAdhanVoice(info.voice) },
                                                enabled = isOnline,
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isAr) "تحميل" else "Get", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Offline Packs Integrity Card (Adhkar & Wudu/Salah)
            item {
                GlassCard {
                    Text(
                        text = if (isAr) "الحزم المدمجة الجاهزة أوفلاين" else "Bundled Offline Content Packs",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OfflinePackRow(
                        title = if (isAr) "أذكار الصباح والمساء والمسبحة" else "Daily Adhkar & Digital Tasbeeh",
                        sizeText = formatBytes(storageSummary.adhkarPackBytes, isAr),
                        isReady = storageSummary.adhkarPackReady,
                        isAr = isAr
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OfflinePackRow(
                        title = if (isAr) "دليل تعليم الوضوء والصلاة المصور" else "Wudu & Salah Interactive Guide",
                        sizeText = formatBytes(storageSummary.educationPackBytes, isAr),
                        isReady = storageSummary.educationPackReady,
                        isAr = isAr
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OfflinePackRow(
                        title = if (isAr) "الحاسبة الفلكية للمواقيت وبوصلة القبلة" else "Astronomical Prayer & Qibla Engine",
                        sizeText = if (isAr) "مضّمن" else "Built-in",
                        isReady = true,
                        isAr = isAr
                    )
                }
            }

            // 6. Per-Surah Quran Audio Download Section
            item {
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isAr) "تلاوات القرآن بالصوت (أوفلاين)" else "Quran Audio Recitations (Offline)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) {
                                    "${storageSummary.quranAudioSurahsDownloaded} سورة محملة لهذا القارئ • إجمالي الصوتيات ${formatBytes(storageSummary.quranAudioBytes, true)}"
                                } else {
                                    "${storageSummary.quranAudioSurahsDownloaded} Surahs saved for reciter • ${formatBytes(storageSummary.quranAudioBytes, false)}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (storageSummary.quranAudioBytes > 0L) {
                            OutlinedButton(
                                onClick = {
                                    val label = if (isAr) "جميع ملفات التلاوة الصوتية" else "All Quran Audio Files"
                                    pendingDeleteAction = label to onDeleteAllQuranAudio
                                }
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isAr) "حذف الصوت" else "Clear Audio", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(IslamicContentProvider.quranReciters) { reciter ->
                            FilterChip(
                                selected = preferences.selectedReciterId == reciter.editionId,
                                onClick = { onSelectReciter(reciter.editionId) },
                                label = { Text(if (isAr) reciter.nameAr else reciter.nameEn) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = surahFilterQuery,
                        onValueChange = { surahFilterQuery = it },
                        label = { Text(if (isAr) "ابحث عن سورة لتحميل تلاوتها..." else "Filter Surahs to download audio...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            val surahList: List<SurahSummary> = (surahListState as? SurahListUiState.Success)?.surahs.orEmpty()
            val q = surahFilterQuery.trim().lowercase()
            val filteredSurahs = if (q.isEmpty()) {
                surahList
            } else {
                surahList.filter {
                    it.arabicName.contains(q) ||
                        it.englishName.lowercase().contains(q) ||
                        it.number.toString() == q
                }
            }

            if (filteredSurahs.isEmpty()) {
                item {
                    GlassCard {
                        Text(
                            text = if (isAr) {
                                "اضغط على \"تحميل المصحف كاملاً\" أعلاه لتنزيل فهرس الـ ١١٤ سورة للعمل بدون إنترنت."
                            } else {
                                "Tap \"Download 114 Surahs\" above to index all Surahs for offline audio downloads."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredSurahs, key = { it.number }) { surah ->
                    val audioSaved = surah.number in storageSummary.downloadedAudioSurahNumbers
                    val textSaved = surah.number in storageSummary.downloadedQuranSurahNumbers
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAr) "${surah.number}. ${surah.arabicName}" else "${surah.number}. ${surah.englishName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = buildString {
                                        append("${surah.numberOfAyahs} ${if (isAr) "آية" else "Ayahs"}")
                                        if (textSaved) append(if (isAr) " • النص محفوظ" else " • Text Saved")
                                        if (audioSaved) append(if (isAr) " • الصوت جاهز أوفلاين" else " • Audio Offline")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (audioSaved) Color(0xFF059669) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (audioSaved) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Audio Offline",
                                        tint = Color(0xFF059669),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    IconButton(
                                        onClick = {
                                            val label = if (isAr) "تلاوة ${surah.arabicName}" else "${surah.englishName} audio"
                                            pendingDeleteAction = label to { onDeleteSurahAudio(surah.number) }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.DeleteOutline,
                                            contentDescription = "Delete Surah Audio",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { onDownloadSurahAudio(surah.number) },
                                    enabled = isOnline,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isAr) "تحميل الصوت" else "Download", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            item {
                VexoraFooter(isArabic = isAr)
            }
        }
    }
}

@Composable
private fun OfflinePackRow(
    title: String,
    sizeText: String,
    isReady: Boolean,
    isAr: Boolean
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (isReady) Color(0xFF059669) else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = if (isReady) "$sizeText • ${if (isAr) "متاح" else "Ready"}" else if (isAr) "قيد التحضير" else "Pending",
                style = MaterialTheme.typography.labelSmall,
                color = if (isReady) Color(0xFF059669) else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatBytes(bytes: Long, isArabic: Boolean): String {
    if (bytes <= 0L) return if (isArabic) "0 ك.ب" else "0 KB"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format(Locale.US, "%.2f %s", gb, if (isArabic) "ج.ب" else "GB")
        mb >= 1.0 -> String.format(Locale.US, "%.1f %s", mb, if (isArabic) "م.ب" else "MB")
        else -> "${kb.roundToInt()} ${if (isArabic) "ك.ب" else "KB"}"
    }
}
