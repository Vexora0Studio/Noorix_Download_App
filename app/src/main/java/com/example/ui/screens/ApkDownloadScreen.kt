package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ApkReleaseInfo
import com.example.data.model.ApkReleaseUiState
import com.example.data.model.AppLanguage
import com.example.data.model.UserPreferences
import com.example.data.repository.NoorixRepository
import com.example.ui.components.GlassCard
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.viewmodel.NextPrayerCountdown
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class ApkFeatureSpec(
    val icon: ImageVector,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String
)

private data class LivePreviewScreenCard(
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val highlightAr: String,
    val highlightEn: String,
    val accentColor: Color,
    val icon: ImageVector,
    val onOpen: () -> Unit
)

@Composable
fun ApkDownloadScreen(
    preferences: UserPreferences,
    isOnline: Boolean,
    apkReleaseState: ApkReleaseUiState,
    nextPrayer: NextPrayerCountdown?,
    onBack: () -> Unit,
    onRefreshReleases: () -> Unit,
    onUpdateGithubRepo: (String) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToPrayers: () -> Unit,
    onTestAdhanPreview: () -> Unit,
    onNavigateToQibla: () -> Unit,
    onNavigateToQuran: () -> Unit,
    onNavigateToAdhkar: () -> Unit
) {
    val isAr = preferences.language == AppLanguage.ARABIC
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    var showRepoDialog by remember { mutableStateOf(false) }
    var repoInput by remember(preferences.githubReleaseRepo) { mutableStateOf(preferences.githubReleaseRepo) }
    var showAllReleasesDialog by remember { mutableStateOf(false) }

    BackHandler {
        onBack()
    }

    val openUrlInBrowser: (String) -> Unit = { url ->
        if (url.startsWith("https://") || url.startsWith("http://")) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (_: Exception) {
            }
        }
    }

    if (showRepoDialog) {
        AlertDialog(
            onDismissRequest = { showRepoDialog = false },
            title = {
                Text(
                    text = if (isAr) "إعداد مصدر GitHub Releases" else "Configure GitHub Releases Source",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isAr) {
                            "أدخل اسم المستودع الرسمي بصيغة owner/repo للتحقق من أحدث ملفات Noorix APK المنشورة."
                        } else {
                            "Enter the official GitHub repository (owner/repo) to fetch published Noorix APK releases."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = repoInput,
                        onValueChange = { repoInput = it },
                        label = { Text(if (isAr) "المستودع (مثال: vexora0studio/Noorix_Download_App)" else "Repository (owner/repo)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("github_repo_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateGithubRepo(repoInput)
                        showRepoDialog = false
                    },
                    enabled = repoInput.trim().contains("/"),
                    modifier = Modifier.testTag("save_github_repo_button")
                ) {
                    Text(if (isAr) "حفظ وتحديث" else "Save & Refresh")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRepoDialog = false }) {
                    Text(if (isAr) "إلغاء" else "Cancel")
                }
            }
        )
    }

    if (showAllReleasesDialog) {
        val releasesList: List<ApkReleaseInfo> = when (apkReleaseState) {
            is ApkReleaseUiState.Available -> apkReleaseState.allReleases
            else -> emptyList()
        }
        AlertDialog(
            onDismissRequest = { showAllReleasesDialog = false },
            title = {
                Text(
                    text = if (isAr) "جميع إصدارات Noorix APK" else "All Noorix APK Releases",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                if (releasesList.isEmpty()) {
                    Text(
                        text = if (isAr) {
                            "ملف التطبيق غير متاح للتحميل حالياً."
                        } else {
                            "The APK file is currently unavailable for download."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        releasesList.take(6).forEach { rel ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = rel.tagName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = formatApkSize(rel.apkAsset.sizeBytes, isAr),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = rel.apkAsset.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (rel.publishedAtIso.isNotBlank()) {
                                        Text(
                                            text = formatReleaseDate(rel.publishedAtIso, isAr),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = { openUrlInBrowser(rel.apkAsset.downloadUrl) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (isAr) "تنزيل هذا الإصدار" else "Download Release", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        openUrlInBrowser("https://github.com/${preferences.githubReleaseRepo}/releases")
                    }
                ) {
                    Text("GitHub Releases")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAllReleasesDialog = false }) {
                    Text(if (isAr) "إغلاق" else "Close")
                }
            }
        )
    }

    val features = remember {
        listOf(
            ApkFeatureSpec(
                icon = Icons.Default.AccessTimeFilled,
                titleAr = "مواقيت الصلاة",
                titleEn = "Prayer Times",
                descAr = "حساب دقيق للصلوات الخمس مع تحديد الموقع تلقائياً واختيار المدن والحساب الفلكي أوفلاين.",
                descEn = "Accurate 5 daily prayers with GPS auto-location, city presets & offline astronomy."
            ),
            ApkFeatureSpec(
                icon = Icons.Default.NotificationsActive,
                titleAr = "الأذان والتنبيهات",
                titleEn = "Adhan & Alerts",
                descAr = "تنبيهات دقيقة وأصوات أذان متعددة قابلة للتخصيص لكل صلاة مع شاشة أذان كاملة.",
                descEn = "Customizable per-prayer notifications, authentic Adhan voices & full-screen alert."
            ),
            ApkFeatureSpec(
                icon = Icons.AutoMirrored.Filled.MenuBook,
                titleAr = "القرآن الكريم",
                titleEn = "Holy Quran",
                descAr = "المصحف الكامل ١١٤ سورة بالرسم العثماني والتفسير الميسر والتلاوة الصوتية والعلامات المرجعية.",
                descEn = "All 114 Surahs in Uthmani script with Tafsir, reciters, bookmarks & search."
            ),
            ApkFeatureSpec(
                icon = Icons.Default.Explore,
                titleAr = "اتجاه القبلة",
                titleEn = "Qibla Direction",
                descAr = "بوصلة ذكية تشير إلى الكعبة المشرفة بالدرجات والمسافة إلى مكة مع معايرة دقيقة.",
                descEn = "Interactive compass pointing to the Kaaba with degrees, distance & calibration."
            ),
            ApkFeatureSpec(
                icon = Icons.Default.Favorite,
                titleAr = "أذكار الصباح والمساء",
                titleEn = "Morning & Evening Adhkar",
                descAr = "مجموعة موثقة من الأذكار اليومية مع عداد تفاعلي ومفضلة وتذكيرات ذكية.",
                descEn = "Verified daily Adhkar collection with tap counters, favorites & reminders."
            ),
            ApkFeatureSpec(
                icon = Icons.Default.School,
                titleAr = "تعليم الوضوء والصلاة",
                titleEn = "Wudu & Salah Learning",
                descAr = "شرح تعليمي مصور خطوة بخطوة للوضوء وحركات الصلاة من التكبير حتى التسليم.",
                descEn = "Step-by-step illustrated guide for Wudu and Salah postures with audio."
            ),
            ApkFeatureSpec(
                icon = Icons.Default.RadioButtonChecked,
                titleAr = "المسبحة الإلكترونية",
                titleEn = "Digital Tasbeeh",
                descAr = "عداد تسبيح مريح بأهداف ٣٣ و٩٩ و١٠٠ واهتزاز خفيف وحفظ تلقائي للإجمالي.",
                descEn = "Tactile Tasbeeh counter with 33/99/100 goals, haptic feedback & lifetime total."
            ),
            ApkFeatureSpec(
                icon = Icons.Default.CloudDone,
                titleAr = "العمل بدون إنترنت",
                titleEn = "Offline Mode",
                descAr = "مركز تحميل متكامل لحفظ القرآن والأذان والعمل بسلاسة تامة بدون اتصال بالإنترنت.",
                descEn = "Full offline download center for Quran, Adhan audio & prayer schedules."
            )
        )
    }

    val previewCards = remember(nextPrayer, preferences.customLocationLabel) {
        val qiblaDeg = NoorixRepository.calculateQiblaBearing(preferences.latitude, preferences.longitude).roundToInt()
        listOf(
            LivePreviewScreenCard(
                titleAr = "الصفحة الرئيسية",
                titleEn = "Home Dashboard",
                subtitleAr = "ملخص اليوم والتاريخ الهجري والصلاة القادمة",
                subtitleEn = "Daily summary, Hijri date & next prayer",
                highlightAr = nextPrayer?.let { "${it.nextPrayer.titleAr} • ${it.remainingFormatted}" } ?: "رفيقك الإسلامي اليومي",
                highlightEn = nextPrayer?.let { "${it.nextPrayer.titleEn} • ${it.remainingFormatted}" } ?: "Daily Islamic Overview",
                accentColor = Color(0xFF0284C7),
                icon = Icons.Rounded.NightsStay,
                onOpen = onNavigateToHome
            ),
            LivePreviewScreenCard(
                titleAr = "مواقيت الصلاة",
                titleEn = "Prayer Times",
                subtitleAr = "جدول الفجر والظهر والعصر والمغرب والعشاء",
                subtitleEn = "Fajr, Dhuhr, Asr, Maghrib & Isha schedule",
                highlightAr = preferences.customLocationLabel.substringBefore("،").substringBefore(","),
                highlightEn = preferences.customLocationLabel.substringBefore(","),
                accentColor = Color(0xFF0EA5E9),
                icon = Icons.Default.AccessTimeFilled,
                onOpen = onNavigateToPrayers
            ),
            LivePreviewScreenCard(
                titleAr = "شاشة الأذان",
                titleEn = "Adhan Screen",
                subtitleAr = "واجهة أذان بملء الشاشة مع التحكم بالصوت",
                subtitleEn = "Full-screen Adhan alert with volume control",
                highlightAr = "معاينة الأذان المباشرة",
                highlightEn = "Live Adhan Preview",
                accentColor = Color(0xFF0369A1),
                icon = Icons.Default.NotificationsActive,
                onOpen = onTestAdhanPreview
            ),
            LivePreviewScreenCard(
                titleAr = "بوصلة القبلة",
                titleEn = "Qibla Compass",
                subtitleAr = "زاوية الكعبة المشرفة بالدرجات الحقيقية",
                subtitleEn = "True bearing to the Holy Kaaba",
                highlightAr = "زاوية القبلة: $qiblaDeg°",
                highlightEn = "Qibla Bearing: $qiblaDeg°",
                accentColor = Color(0xFF0284C7),
                icon = Icons.Default.Explore,
                onOpen = onNavigateToQibla
            ),
            LivePreviewScreenCard(
                titleAr = "القرآن الكريم",
                titleEn = "Holy Quran",
                subtitleAr = "١١٤ سورة كاملة بالرسم العثماني والتلاوة",
                subtitleEn = "All 114 Surahs with Uthmani text & audio",
                highlightAr = "سورة رقم ${preferences.lastSurahNumber} • الآية ${preferences.lastAyahNumber}",
                highlightEn = "Surah ${preferences.lastSurahNumber} • Ayah ${preferences.lastAyahNumber}",
                accentColor = Color(0xFF0D9488),
                icon = Icons.AutoMirrored.Filled.MenuBook,
                onOpen = onNavigateToQuran
            ),
            LivePreviewScreenCard(
                titleAr = "الأذكار",
                titleEn = "Adhkar & Tasbeeh",
                subtitleAr = "أذكار الصباح والمساء والمسبحة الإلكترونية",
                subtitleEn = "Morning/Evening Adhkar & Tasbeeh counter",
                highlightAr = "الإجمالي: ${preferences.tasbeehTotalAllTime} تسبيحة",
                highlightEn = "Total: ${preferences.tasbeehTotalAllTime} Tasbeeh",
                accentColor = Color(0xFF2563EB),
                icon = Icons.Default.Favorite,
                onOpen = onNavigateToAdhkar
            )
        )
    }

    val installationSteps = remember(isAr) {
        if (isAr) {
            listOf(
                "اضغط على زر تحميل Noorix APK الآن.",
                "انتظر اكتمال تنزيل الملف على جهازك.",
                "افتح ملف APK من الإشعارات أو مدير الملفات.",
                "فعّل السماح بتثبيت التطبيقات من هذا المصدر عند الطلب.",
                "اضغط تثبيت وانتظر بضع ثوانٍ.",
                "افتح تطبيق Noorix واستمتع بجميع المميزات."
            )
        } else {
            listOf(
                "Tap the Download Noorix APK Now button.",
                "Wait for the APK file download to complete on your device.",
                "Open the downloaded APK from notifications or your File Manager.",
                "Enable Install from this source when prompted by Android.",
                "Tap Install and wait a few seconds for setup to finish.",
                "Open Noorix and enjoy all online and offline Islamic features."
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Navigation Bar for Official APK Download Page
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
                    modifier = Modifier.testTag("apk_download_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (isAr) "رجوع" else "Back"
                    )
                }
                Column {
                    Text(
                        text = if (isAr) "Noorix Official Download" else "Noorix Official Download",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isAr) "الصفحة الرسمية لتحميل APK • Vexora Studio" else "Official Android APK • Vexora Studio",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onRefreshReleases,
                modifier = Modifier.testTag("refresh_apk_releases_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = if (isAr) "تحديث الإصدارات" else "Refresh Releases",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Indices in LazyColumn:
        // 0 = Hero Section
        // 1 = Features Section Header + Cards
        // 2 = APK Download Section
        // 3 = Live Screen Previews Gallery
        // 4 = Installation Instructions & Security Notice
        // 5 = Official Footer
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 0. HERO SECTION
            item(key = "hero_section") {
                val heroGradient = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0369A1),
                        Color(0xFF0EA5E9),
                        Color(0xFF7DD3FC)
                    )
                )
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("apk_hero_section")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(heroGradient)
                    ) {
                        IslamicGeometricBackground(
                            modifier = Modifier.matchParentSize(),
                            lineColor = Color.White.copy(alpha = 0.14f)
                        )
                        CrescentMoonBackdrop(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(132.dp)
                                .padding(12.dp)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.22f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NightsStay,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (isAr) "الإصدار الرسمي • Vexora Studio" else "Official Release • Vexora Studio",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Image(
                                painter = painterResource(id = R.drawable.noorix_logo),
                                contentDescription = "Noorix Official App Icon",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Noorix",
                                fontFamily = OutfitFontFamily,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "رفيقك الإسلامي اليومي",
                                fontFamily = AmiriFontFamily,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Your Daily Islamic Companion",
                                fontFamily = OutfitFontFamily,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White.copy(alpha = 0.9f),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = if (isAr) {
                                    "تطبيق Noorix هو رفيقك الإسلامي اليومي، يساعدك على معرفة مواقيت الصلاة والأذان وقراءة القرآن الكريم ومعرفة اتجاه القبلة والأذكار، مع إمكانية استخدام الموارد المحمّلة بدون إنترنت."
                                } else {
                                    "Noorix is your daily Islamic companion for accurate prayer times, Adhan alerts, the Holy Quran, Qibla direction, and daily Adhkar — with downloaded resources ready offline."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.96f),
                                textAlign = TextAlign.Center,
                                lineHeight = 23.sp
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        coroutineScope.launch { listState.animateScrollToItem(2) }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = Color(0xFF0369A1)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("hero_download_apk_button")
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isAr) "تحميل التطبيق APK" else "Download APK",
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        coroutineScope.launch { listState.animateScrollToItem(1) }
                                    },
                                    border = BorderStroke(1.2.dp, Color.White),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("hero_explore_features_button")
                                ) {
                                    Text(
                                        text = if (isAr) "استكشف المميزات" else "Explore Features",
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 1. APPLICATION FEATURES SECTION (8 Cards)
            item(key = "features_section") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("apk_features_section"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeading(
                        title = if (isAr) "مميزات تطبيق Noorix" else "Noorix App Features",
                        subtitle = if (isAr) "تجربة إسلامية متكاملة أونلاين وأوفلاين" else "Complete daily worship toolkit online & offline"
                    )
                    features.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { feat ->
                                GlassCard(modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = feat.icon,
                                            contentDescription = if (isAr) feat.titleAr else feat.titleEn,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (isAr) feat.titleAr else feat.titleEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (isAr) feat.descAr else feat.descEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // 2. APK DOWNLOAD SECTION (REAL GITHUB RELEASES ONLY)
            item(key = "apk_download_card") {
                GlassCard(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    modifier = Modifier.testTag("apk_download_section_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Android,
                                    contentDescription = "Android APK",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isAr) "تحميل Noorix APK الرسمي" else "Official Noorix APK Download",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "GitHub Releases • ${preferences.githubReleaseRepo}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = { showRepoDialog = true },
                            modifier = Modifier.testTag("configure_github_repo_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = if (isAr) "تعديل مستودع GitHub" else "Configure GitHub Repository",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Fixed Verified App Metadata Rows
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ApkMetaRow(
                                label = if (isAr) "التطبيق (Application)" else "Application",
                                value = "Noorix_Download_App"
                            )
                            ApkMetaRow(
                                label = if (isAr) "المطور (Developer)" else "Developer",
                                value = "Vexora Studio"
                            )
                            ApkMetaRow(
                                label = if (isAr) "المنصة (Platform)" else "Platform",
                                value = "Android"
                            )
                            ApkMetaRow(
                                label = if (isAr) "الصيغة (Format)" else "Format",
                                value = "APK"
                            )

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

                            when (apkReleaseState) {
                                is ApkReleaseUiState.Loading -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Text(
                                            text = if (isAr) "جاري التحقق من الإصدار الرسمي على GitHub..." else "Checking GitHub Releases for official APK...",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }

                                is ApkReleaseUiState.Available -> {
                                    val latest = apkReleaseState.latest
                                    ApkMetaRow(
                                        label = if (isAr) "الإصدار الفعلي" else "Actual Version",
                                        value = latest.tagName,
                                        highlight = true
                                    )
                                    ApkMetaRow(
                                        label = if (isAr) "حجم ملف APK" else "APK File Size",
                                        value = formatApkSize(latest.apkAsset.sizeBytes, isAr)
                                    )
                                    ApkMetaRow(
                                        label = if (isAr) "تاريخ الإصدار" else "Release Date",
                                        value = formatReleaseDate(latest.publishedAtIso, isAr)
                                    )
                                    ApkMetaRow(
                                        label = if (isAr) "حالة التوفر" else "Availability",
                                        value = if (isAr) "متاح للتحميل المباشر (${latest.apkAsset.name})" else "Available (${latest.apkAsset.name})",
                                        statusColor = Color(0xFF059669)
                                    )
                                }

                                is ApkReleaseUiState.Unavailable -> {
                                    ApkMetaRow(
                                        label = if (isAr) "الإصدار الفعلي" else "Actual Version",
                                        value = if (isAr) "غير متوفر" else "Not published"
                                    )
                                    ApkMetaRow(
                                        label = if (isAr) "حجم ملف APK" else "APK File Size",
                                        value = "—"
                                    )
                                    ApkMetaRow(
                                        label = if (isAr) "تاريخ الإصدار" else "Release Date",
                                        value = "—"
                                    )
                                    ApkMetaRow(
                                        label = if (isAr) "حالة التوفر" else "Availability",
                                        value = if (isAr) "غير متاح للتحميل حالياً" else "Unavailable",
                                        statusColor = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    if (apkReleaseState is ApkReleaseUiState.Unavailable) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("apk_unavailable_notice")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (!isOnline && isAr) {
                                        "ملف التطبيق غير متاح للتحميل حالياً. (أنت غير متصل بالإنترنت)"
                                    } else if (isAr) {
                                        "ملف التطبيق غير متاح للتحميل حالياً."
                                    } else {
                                        "ملف التطبيق غير متاح للتحميل حالياً. (The APK file is currently unavailable for download.)"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val latestAvailable = (apkReleaseState as? ApkReleaseUiState.Available)?.latest
                    Button(
                        onClick = {
                            latestAvailable?.let { openUrlInBrowser(it.apkAsset.downloadUrl) }
                        },
                        enabled = latestAvailable != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("main_apk_download_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "تحميل Noorix APK الآن" else "Download Noorix APK Now",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { showAllReleasesDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("all_releases_button")
                    ) {
                        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "عرض جميع الإصدارات" else "View All Releases",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // 3. REAL INTERACTIVE SCREEN PREVIEW GALLERY (Zero Fake Screenshots)
            item(key = "live_screens_gallery") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("apk_screens_gallery"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeading(
                        title = if (isAr) "معاينة شاشات التطبيق الفعلية" else "Live App Screens Showcase",
                        subtitle = if (isAr) "اضغط على أي شاشة لتجربتها مباشرة داخل Noorix" else "Tap any screen preview to open it live inside Noorix"
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(previewCards, key = { it.titleEn }) { card ->
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                shadowElevation = 6.dp,
                                border = BorderStroke(1.dp, card.accentColor.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .width(210.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable(onClick = card.onOpen)
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(108.dp)
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(card.accentColor, card.accentColor.copy(alpha = 0.68f))
                                                )
                                            )
                                            .padding(14.dp)
                                    ) {
                                        IslamicGeometricBackground(
                                            modifier = Modifier.matchParentSize(),
                                            lineColor = Color.White.copy(alpha = 0.16f)
                                        )
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Icon(
                                                imageVector = card.icon,
                                                contentDescription = if (isAr) card.titleAr else card.titleEn,
                                                tint = Color.White,
                                                modifier = Modifier.size(28.dp)
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color.White.copy(alpha = 0.2f)
                                            ) {
                                                Text(
                                                    text = if (isAr) card.highlightAr else card.highlightEn,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = if (isAr) card.titleAr else card.titleEn,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (isAr) card.subtitleAr else card.subtitleEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            minLines = 2,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. ARABIC INSTALLATION INSTRUCTIONS & SECURITY NOTICE
            item(key = "installation_guide") {
                GlassCard(modifier = Modifier.testTag("apk_install_instructions")) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) "طريقة تثبيت التطبيق على أندرويد" else "How to Install Noorix APK",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        installationSteps.forEachIndexed { index, stepText ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stepText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0EA5E9).copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("official_security_notice")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = if (isAr) {
                                    "حمّل التطبيق من صفحة Vexora Studio الرسمية فقط."
                                } else {
                                    "Download the application only from the official Vexora Studio page."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // 5. OFFICIAL NOORIX APK DOWNLOAD PAGE FOOTER
            item(key = "official_apk_footer") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "NOORIX",
                                fontFamily = OutfitFontFamily,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "رفيقك الإسلامي اليومي.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Developed by Vexora Studio.",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Official APK Download Page.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ApkMetaRow(
    label: String,
    value: String,
    highlight: Boolean = false,
    statusColor: Color? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (highlight || statusColor != null) FontWeight.Bold else FontWeight.SemiBold,
            color = statusColor ?: if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun CrescentMoonBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension * 0.36f
        val center = Offset(size.width * 0.56f, size.height * 0.44f)
        drawCircle(
            color = Color.White.copy(alpha = 0.14f),
            radius = radius,
            center = center
        )
        drawCircle(
            color = Color(0xFF0EA5E9).copy(alpha = 0.45f),
            radius = radius * 0.82f,
            center = Offset(center.x + radius * 0.28f, center.y - radius * 0.16f)
        )
        val starCenter = Offset(size.width * 0.25f, size.height * 0.3f)
        val starPath = Path()
        val outerR = radius * 0.24f
        val innerR = outerR * 0.42f
        for (i in 0 until 16) {
            val angle = Math.toRadians(i * 22.5)
            val r = if (i % 2 == 0) outerR else innerR
            val px = starCenter.x + (r * cos(angle)).toFloat()
            val py = starCenter.y + (r * sin(angle)).toFloat()
            if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
        }
        starPath.close()
        drawPath(starPath, color = Color.White.copy(alpha = 0.28f), style = Stroke(width = 1.5.dp.toPx()))
    }
}

private fun formatApkSize(bytes: Long, isArabic: Boolean): String {
    if (bytes <= 0L) return if (isArabic) "غير محدد" else "Unknown"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1.0) {
        String.format(Locale.US, "%.1f %s", mb, if (isArabic) "م.ب (MB)" else "MB")
    } else {
        val kb = (bytes / 1024.0).roundToInt()
        "$kb ${if (isArabic) "ك.ب (KB)" else "KB"}"
    }
}

private fun formatReleaseDate(iso: String, isArabic: Boolean): String {
    if (iso.isBlank()) return "—"
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = parser.parse(iso) ?: return iso.take(10)
        val formatter = SimpleDateFormat("dd MMM yyyy", if (isArabic) Locale("ar") else Locale.ENGLISH)
        formatter.format(date)
    } catch (_: Exception) {
        iso.take(10)
    }
}
