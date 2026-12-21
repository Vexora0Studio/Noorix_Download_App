package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.cloud.CloudSyncStatus
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.ArabicFontChoice
import com.example.data.model.AsrSchool
import com.example.data.model.CityPreset
import com.example.data.model.OfflineStorageSummary
import com.example.data.model.PrayerName
import com.example.data.model.ReadingPalette
import com.example.data.model.UserPreferences
import com.example.data.repository.IslamicContentProvider
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.ui.viewmodel.AdhanPreloadState
import com.example.updater.UpdateCheckUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    storageSummary: OfflineStorageSummary,
    canScheduleExactAlarms: Boolean,
    adhanPreloadState: AdhanPreloadState,
    dailyTasksReminderEnabled: Boolean,
    encouragingRemindersEnabled: Boolean = true,
    privateRecordingsCount: Int,
    aiHistoryCount: Int,
    securityAlertsCount: Int = 0,
    locationStatusMessage: String?,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit = {},
    onSelectReadingPalette: (ReadingPalette) -> Unit = {},
    onSelectArabicFont: (ArabicFontChoice) -> Unit = {},
    onSetFontScale: (Float) -> Unit = {},
    onSetHighContrast: (Boolean) -> Unit = {},
    onSetReduceMotion: (Boolean) -> Unit = {},
    onSetLargeButtons: (Boolean) -> Unit = {},
    onSetVisualEffects: (Boolean) -> Unit = {},
    onSetEasyMode: (Boolean) -> Unit = {},
    onSetChildMode: (Boolean) -> Unit = {},
    cloudSyncStatus: CloudSyncStatus = CloudSyncStatus.LOCAL_ONLY,
    onSyncCloudNow: () -> Unit = {},
    onSelectMethod: (Int) -> Unit,
    onSelectAsrSchool: (Int) -> Unit,
    onRequestGpsLocation: () -> Unit,
    onSelectCityPreset: (CityPreset) -> Unit,
    onSearchCity: (String, String) -> Unit,
    onSelectAdhanVoice: (String) -> Unit,
    onSetAdhanVolume: (Float) -> Unit,
    onSetAdhanMuted: (Boolean) -> Unit,
    onTogglePrayerAdhan: (PrayerName, Boolean) -> Unit,
    onUnlockAndPreloadAdhan: () -> Unit,
    onTestAdhan: () -> Unit,
    onSelectReciter: (String) -> Unit,
    onTogglePrayerNotifications: (Boolean) -> Unit,
    onRequestExactAlarmPermission: () -> Unit,
    onToggleAdhkarReminders: (Boolean) -> Unit,
    onToggleDailyTasksReminder: (Boolean) -> Unit,
    onToggleEncouragingReminders: (Boolean) -> Unit = {},
    onOpenDownloadCenter: () -> Unit,
    onOpenSecurityPrivacy: () -> Unit,
    onOpenAppUpdates: () -> Unit = {},
    updateCheckState: UpdateCheckUiState = UpdateCheckUiState.Idle,
    onOpenWhatsNew: () -> Unit,
    onOpenApkDownload: () -> Unit,
    onOpenNoorixCenter: () -> Unit = {},
    isSignedIn: Boolean = false,
    userDisplayName: String = "",
    isAdminVerified: Boolean = false,
    onOpenProfile: () -> Unit = {},
    onOpenSmartNotifications: () -> Unit = {},
    onOpenCommunity: () -> Unit = {},
    onOpenAdminPanel: () -> Unit = {},
    onOpenAdhanSoundManager: () -> Unit = {},
    onOpenPrayerHealth: () -> Unit = {},
    onOpenFajrAlarm: () -> Unit = {}
) {
    val isAr = preferences.language == AppLanguage.ARABIC
    var showLocationEditor by remember { mutableStateOf(false) }
    var showMethodEditor by remember { mutableStateOf(false) }
    var showAdhanDetails by remember { mutableStateOf(false) }
    var manualCity by remember { mutableStateOf("") }
    var manualCountry by remember { mutableStateOf("") }

    val currentMethod = IslamicContentProvider.calculationMethods
        .firstOrNull { it.id == preferences.calculationMethodId }
    val currentVoice = IslamicContentProvider.adhanVoices
        .firstOrNull { it.id == preferences.selectedAdhanVoiceId }
        ?: IslamicContentProvider.adhanVoices.first()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Screen Title
        item {
            GlassCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Text(
                    text = if (isAr) "الإعدادات" else "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isAr) {
                        "تخصيص اللغة، المظهر، المواقيت، الأذان، الإشعارات، والتخزين"
                    } else {
                        "Customize language, theme, prayer methods, Adhan, notifications & storage"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 1. Language & Theme
        item {
            GlassCard(modifier = Modifier.testTag("settings_language_theme_card")) {
                SettingsSectionHeader(
                    icon = Icons.Default.Language,
                    title = if (isAr) "اللغة والمظهر" else "Language & Appearance"
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (isAr) "لغة التطبيق" else "App Language",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = preferences.language == AppLanguage.ARABIC,
                        onClick = { onSetLanguage(AppLanguage.ARABIC) },
                        label = { Text("العربية") },
                        modifier = Modifier.testTag("settings_lang_ar")
                    )
                    FilterChip(
                        selected = preferences.language == AppLanguage.ENGLISH,
                        onClick = { onSetLanguage(AppLanguage.ENGLISH) },
                        label = { Text("English") },
                        modifier = Modifier.testTag("settings_lang_en")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (preferences.darkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isAr) "المظهر الليلي" else "Dark Theme",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (preferences.darkTheme) {
                                    if (isAr) "الوضع الليلي الأخضر العميق" else "Deep Emerald Dark mode active"
                                } else {
                                    if (isAr) "الوضع الفاتح الأخضر والكريمي" else "Green & Cream Light mode active"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = preferences.darkTheme,
                        onCheckedChange = onSetDarkTheme,
                        modifier = Modifier.testTag("settings_dark_theme_switch")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isAr) "وضع السمة (فاتح / داكن / تلقائي)" else "Theme Mode (Light / Dark / Auto)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppThemeMode.entries.forEach { mode ->
                        val label = when (mode) {
                            AppThemeMode.LIGHT -> if (isAr) "فاتح" else "Light"
                            AppThemeMode.DARK -> if (isAr) "داكن" else "Dark"
                            AppThemeMode.AUTO -> if (isAr) "تلقائي" else "Auto"
                        }
                        FilterChip(
                            selected = preferences.themeMode == mode,
                            onClick = { onSetThemeMode(mode) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("settings_theme_${mode.code}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isAr) "ألوان راحة العين" else "Eye-Comfort Palette",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReadingPalette.entries.forEach { palette ->
                        FilterChip(
                            selected = preferences.readingPalette == palette,
                            onClick = { onSelectReadingPalette(palette) },
                            label = { Text(if (isAr) palette.labelAr else palette.labelEn) },
                            modifier = Modifier.testTag("settings_palette_${palette.code}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isAr) "الخط العربي" else "Arabic Font Family",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ArabicFontChoice.entries.forEach { fontChoice ->
                        FilterChip(
                            selected = preferences.arabicFontChoice == fontChoice,
                            onClick = { onSelectArabicFont(fontChoice) },
                            label = { Text(if (isAr) fontChoice.labelAr else fontChoice.labelEn) },
                            modifier = Modifier.testTag("settings_font_${fontChoice.code}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isAr) {
                        "حجم الخط العام: ${(preferences.fontScaleMultiplier * 100).roundToInt()}%"
                    } else {
                        "App Font Scale: ${(preferences.fontScaleMultiplier * 100).roundToInt()}%"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = preferences.fontScaleMultiplier,
                    onValueChange = onSetFontScale,
                    valueRange = 0.85f..1.45f,
                    modifier = Modifier.testTag("settings_font_scale_slider")
                )

                SettingsSwitchRow(
                    title = if (isAr) "تباين عالٍ لوضوح النصوص" else "High Contrast Mode",
                    subtitle = if (isAr) "تعزيز وضوح الحواف والنصوص للقراءة المريحة" else "Sharper borders & legible text contrast",
                    checked = preferences.highContrastEnabled,
                    onCheckedChange = onSetHighContrast,
                    switchTag = "settings_high_contrast_switch"
                )
                SettingsSwitchRow(
                    title = if (isAr) "تقليل الحركات والانتقالات" else "Reduce Motion",
                    subtitle = if (isAr) "إيقاف حركات الانتقال السريعة" else "Minimize screen transition animations",
                    checked = preferences.reduceMotionEnabled,
                    onCheckedChange = onSetReduceMotion,
                    switchTag = "settings_reduce_motion_switch"
                )
                SettingsSwitchRow(
                    title = if (isAr) "أزرار ونصوص كبيرة" else "Large Buttons & Labels",
                    subtitle = if (isAr) "تكبير مقاس الأزرار لسهولة الاستخدام" else "Enlarged controls for effortless tapping",
                    checked = preferences.largeButtonsEnabled,
                    onCheckedChange = onSetLargeButtons,
                    switchTag = "settings_large_buttons_switch"
                )
                SettingsSwitchRow(
                    title = if (isAr) "الزخارف الهندسية الإسلامية" else "Geometric Visual Effects",
                    subtitle = if (isAr) "عرض النقوش الخفيفة في الخلفية" else "Subtle Islamic geometric canvas overlay",
                    checked = preferences.visualEffectsEnabled,
                    onCheckedChange = onSetVisualEffects,
                    switchTag = "settings_visual_effects_switch"
                )
            }
        }

        // 2. Prayer Calculation Method & Location
        item {
            GlassCard(modifier = Modifier.testTag("settings_prayer_location_card")) {
                SettingsSectionHeader(
                    icon = Icons.Default.Calculate,
                    title = if (isAr) "الموقع وحساب مواقيت الصلاة" else "Location & Prayer Calculation"
                )
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${if (isAr) "الموقع:" else "Location:"} ${preferences.customLocationLabel}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                if (currentMethod != null) {
                    Text(
                        text = "${if (isAr) "الطريقة:" else "Method:"} ${if (isAr) currentMethod.nameAr else currentMethod.nameEn}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (locationStatusMessage != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = locationStatusMessage,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showLocationEditor = !showLocationEditor },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.LocationCity, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "تغيير المدينة" else "Change City")
                    }
                    OutlinedButton(
                        onClick = { showMethodEditor = !showMethodEditor },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "طريقة الحساب" else "Method")
                    }
                }

                AnimatedVisibility(visible = showLocationEditor) {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        Button(
                            onClick = onRequestGpsLocation,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isAr) "تحديد موقعي تلقائياً (GPS)" else "Detect My Location (GPS)")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(IslamicContentProvider.cityPresets, key = { it.id }) { city ->
                                FilterChip(
                                    selected = preferences.selectedCityId == city.id,
                                    onClick = { onSelectCityPreset(city) },
                                    label = { Text(if (isAr) city.nameAr else city.nameEn) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = manualCity,
                                onValueChange = { manualCity = it },
                                label = { Text(if (isAr) "المدينة" else "City") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = manualCountry,
                                onValueChange = { manualCountry = it },
                                label = { Text(if (isAr) "الدولة" else "Country") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    if (manualCity.isNotBlank()) {
                                        onSearchCity(manualCity, manualCountry)
                                    }
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Search, contentDescription = "Search City")
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = showMethodEditor) {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IslamicContentProvider.calculationMethods.forEach { method ->
                                FilterChip(
                                    selected = preferences.calculationMethodId == method.id,
                                    onClick = { onSelectMethod(method.id) },
                                    label = { Text(if (isAr) method.nameAr else method.nameEn) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isAr) "مذهب صلاة العصر" else "Asr Calculation School",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AsrSchool.entries.forEach { school ->
                                FilterChip(
                                    selected = preferences.asrSchoolId == school.id,
                                    onClick = { onSelectAsrSchool(school.id) },
                                    label = { Text(if (isAr) school.nameAr else school.nameEn) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Adhan, Audio & Reciter Settings
        item {
            GlassCard(modifier = Modifier.testTag("settings_adhan_audio_card")) {
                SettingsSectionHeader(
                    icon = Icons.Default.GraphicEq,
                    title = if (isAr) "الأذان والصوتيات" else "Adhan & Audio Settings"
                )
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${if (isAr) "صوت المؤذن:" else "Adhan Voice:"} ${if (isAr) currentVoice.nameAr else currentVoice.nameEn}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(IslamicContentProvider.adhanVoices, key = { it.id }) { voice ->
                        FilterChip(
                            selected = preferences.selectedAdhanVoiceId == voice.id,
                            onClick = { onSelectAdhanVoice(voice.id) },
                            label = { Text(if (isAr) voice.nameAr else voice.nameEn) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (preferences.isAdhanMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAr) {
                                "مستوى الصوت ${(preferences.adhanVolume * 100).roundToInt()}%"
                            } else {
                                "Volume ${(preferences.adhanVolume * 100).roundToInt()}%"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isAr) "كتم" else "Mute", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = preferences.isAdhanMuted,
                            onCheckedChange = onSetAdhanMuted
                        )
                    }
                }

                Slider(
                    value = preferences.adhanVolume,
                    onValueChange = onSetAdhanVolume,
                    enabled = !preferences.isAdhanMuted
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onTestAdhan,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "تجربة الأذان" else "Test Adhan")
                    }
                    OutlinedButton(
                        onClick = {
                            if (adhanPreloadState !is AdhanPreloadState.Ready) onUnlockAndPreloadAdhan()
                            else showAdhanDetails = !showAdhanDetails
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            if (adhanPreloadState is AdhanPreloadState.Ready) {
                                if (isAr) "الصلوات المفعّلة" else "Prayer Toggles"
                            } else {
                                if (isAr) "تجهيز الأذان" else "Preload Audio"
                            }
                        )
                    }
                }

                AnimatedVisibility(visible = showAdhanDetails) {
                    Column(modifier = Modifier.padding(top = 10.dp)) {
                        Text(
                            text = if (isAr) "تفعيل الأذان لكل صلاة" else "Per-Prayer Adhan Toggles",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrayerName.fiveDailyPrayers.forEach { prayer ->
                                val enabled = preferences.prayerAdhanEnabled[prayer] ?: true
                                FilterChip(
                                    selected = enabled,
                                    onClick = { onTogglePrayerAdhan(prayer, !enabled) },
                                    label = { Text(if (isAr) prayer.titleAr else prayer.titleEn) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenAdhanSoundManager,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_open_adhan_sound_manager")
                ) {
                    Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (isAr) {
                            "مدير أصوات المؤذنين والمعاينة الفورية"
                        } else {
                            "Adhan Sound & Muezzin Manager"
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isAr) "القارئ الافتراضي للقرآن الكريم" else "Default Quran Reciter",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(IslamicContentProvider.quranReciters, key = { it.editionId }) { reciter ->
                        FilterChip(
                            selected = preferences.selectedReciterId == reciter.editionId,
                            onClick = { onSelectReciter(reciter.editionId) },
                            label = { Text(if (isAr) reciter.nameAr else reciter.nameEn) }
                        )
                    }
                }
            }
        }

        // 4. Notifications & Reminders
        item {
            GlassCard(modifier = Modifier.testTag("settings_notifications_card")) {
                SettingsSectionHeader(
                    icon = Icons.Default.NotificationsActive,
                    title = if (isAr) "الإشعارات والتنبيهات" else "Notifications & Reminders"
                )
                Spacer(modifier = Modifier.height(8.dp))

                SettingsSwitchRow(
                    title = if (isAr) "تنبيهات الأذان والصلوات الخمس" else "Prayer Time Notifications",
                    subtitle = if (canScheduleExactAlarms) {
                        if (isAr) "جدولة دقيقة مفعّلة على الجهاز" else "Exact alarm precision active"
                    } else {
                        if (isAr) "مفعّل (انقر لمنح دقة المنبه)" else "Active (tap below for exact precision)"
                    },
                    checked = preferences.prayerNotificationsEnabled,
                    onCheckedChange = onTogglePrayerNotifications
                )

                if (!canScheduleExactAlarms) {
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = onRequestExactAlarmPermission,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (isAr) "منح صلاحية المنبه الدقيق للنظام" else "Grant Exact Alarm Permission")
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                SettingsSwitchRow(
                    title = if (isAr) "تذكير أذكار الصباح والمساء" else "Morning & Evening Adhkar Reminders",
                    subtitle = if (isAr) "إشعارات يومية لطيفة للأذكار" else "Daily remembrance notifications",
                    checked = preferences.adhkarRemindersEnabled,
                    onCheckedChange = onToggleAdhkarReminders
                )

                Spacer(modifier = Modifier.height(6.dp))
                SettingsSwitchRow(
                    title = if (isAr) "تذكير المهام اليومية (٨:٣٠ م)" else "Daily Tasks Reminder (8:30 PM)",
                    subtitle = if (isAr) "متابعة إنجاز وردك اليومي" else "Evening reminder to check daily worship",
                    checked = dailyTasksReminderEnabled,
                    onCheckedChange = onToggleDailyTasksReminder
                )

                Spacer(modifier = Modifier.height(6.dp))
                SettingsSwitchRow(
                    title = if (isAr) "رسائل تحفيزية للعبادة والقرآن" else "Encouraging Worship Reminders",
                    subtitle = if (isAr) "تنبيه يومي لطيف للقرآن والتحديات (١:٣٠ م)" else "Gentle daily Quran & challenge nudge (1:30 PM)",
                    checked = encouragingRemindersEnabled,
                    onCheckedChange = onToggleEncouragingReminders,
                    switchTag = "settings_encouraging_reminders_switch"
                )

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenPrayerHealth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_open_prayer_health")
                ) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (isAr) {
                            "فحص صحة الأذان والتنبيهات (Prayer Health)"
                        } else {
                            "Noorix Prayer Health Diagnostics"
                        }
                    )
                }
            }
        }

        // 5. Offline Downloads & Storage Management
        item {
            GlassCard(
                onClick = onOpenDownloadCenter,
                modifier = Modifier.testTag("settings_downloads_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudDownload,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            val usedMb = storageSummary.totalDownloadedBytes / (1024f * 1024f)
                            Text(
                                text = if (isAr) "التحميل الأوفلاين وإدارة التخزين" else "Offline Downloads & Storage",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) {
                                    "نصوص ${storageSummary.quranTextSurahsDownloaded}/114 • صوت ${storageSummary.quranAudioSurahsDownloaded} • المستخدم ${"%.1f".format(usedMb)} MB"
                                } else {
                                    "Text ${storageSummary.quranTextSurahsDownloaded}/114 • Audio ${storageSummary.quranAudioSurahsDownloaded} • ${"%.1f".format(usedMb)} MB used"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 6. Privacy & Security
        item {
            GlassCard(
                onClick = onOpenSecurityPrivacy,
                modifier = Modifier.testTag("settings_privacy_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(Color(0xFF10B981).copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = Color(0xFF059669)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (isAr) "الخصوصية والأمان" else "Privacy & Security",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) {
                                    "$privateRecordingsCount تسجيل خاص • $aiHistoryCount رسالة AI • $securityAlertsCount تنبيه أمني"
                                } else {
                                    "$privateRecordingsCount private recordings • $aiHistoryCount AI messages • $securityAlertsCount alerts"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 7. App Updates (Real GitHub In-App Updater)
        item {
            val updateAvailable = updateCheckState as? UpdateCheckUiState.UpdateAvailable
            GlassCard(
                onClick = onOpenAppUpdates,
                modifier = Modifier.testTag("settings_app_updates_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(13.dp))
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isAr) "تحديث التطبيق" else "App Updates",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (updateAvailable != null) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF0284C7)
                                    ) {
                                        Text(
                                            text = updateAvailable.release.tagName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = when {
                                    updateAvailable != null -> if (isAr) {
                                        "يتوفر تحديث جديد (${updateAvailable.release.tagName}) • اضغط للتحميل والتثبيت"
                                    } else {
                                        "New update available (${updateAvailable.release.tagName}) • Tap to update"
                                    }
                                    updateCheckState is UpdateCheckUiState.UpToDate -> if (isAr) {
                                        "الإصدار المثبت v${BuildConfig.VERSION_NAME} هو الأحدث"
                                    } else {
                                        "Installed v${BuildConfig.VERSION_NAME} is up to date"
                                    }
                                    else -> if (isAr) {
                                        "الإصدار المثبت v${BuildConfig.VERSION_NAME} • التحقق الرسمي عبر GitHub Releases"
                                    } else {
                                        "Installed v${BuildConfig.VERSION_NAME} • Check official GitHub Releases"
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (updateAvailable != null) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 8. About Noorix, What's New & APK Download
        item {
            GlassCard(modifier = Modifier.testTag("settings_about_card")) {
                SettingsSectionHeader(
                    icon = Icons.Default.Info,
                    title = if (isAr) "حول نوريكس" else "About Noorix"
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.noorix_logo),
                        contentDescription = "Noorix Icon",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(15.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NOORIX",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isAr) {
                                "المطوّر: Vexora Studio • الإصدار v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                            } else {
                                "Developer: Vexora Studio • Version v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenWhatsNew,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_whats_new_btn")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "جديد v7.0" else "What's New v7.0")
                    }
                    OutlinedButton(
                        onClick = onOpenApkDownload,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_apk_page_btn")
                    ) {
                        Icon(Icons.Default.Android, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isAr) "تحميل APK" else "APK Page")
                    }
                }
            }
        }

        // 9. Noorix Center Shortcut (v3.1) - strictly at index 9 after settings_about_card
        item {
            GlassCard(
                onClick = onOpenNoorixCenter,
                modifier = Modifier.testTag("settings_noorix_center_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "مركز Noorix (الختمة والأوسمة والمفضلة)" else "Noorix Center (Khatmah, Badges & Favorites)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "عرض جميع الإنجازات والأذكار المتجددة والإشعارات" else "Open achievements, highlights, and tracker",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // 10. Personal Profile & Cloud Sync (v4.0 - strictly after index 9)
        item {
            GlassCard(
                onClick = onOpenProfile,
                modifier = Modifier.testTag("settings_profile_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isAr) "الملف الشخصي والمزامنة السحابية" else "Personal Profile & Cloud Sync",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isSignedIn) {
                                    if (isAr) "متصل: $userDisplayName • تصدير النسخ الاحتياطي" else "Signed in: $userDisplayName • Backup & Sync"
                                } else {
                                    if (isAr) "اختياري عبر Google Sign-In لحفظ التقدم عبر الأجهزة" else "Optional Google Sign-In for cloud sync & backup"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // 11. Smart Notifications Center & DND (v4.0)
        item {
            GlassCard(
                onClick = onOpenSmartNotifications,
                modifier = Modifier.testTag("settings_smart_notifications_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = Color(0xFF4F46E5),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isAr) "مركز التنبيهات الذكية وساعات الهدوء" else "Smart Notifications & Quiet Hours (DND)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) "تحكم دقيق بالإشعارات ومنع الإزعاج الليلي" else "Granular alert toggles & Do-Not-Disturb schedule",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // 12. Noorix Community (v4.0)
        item {
            GlassCard(
                onClick = onOpenCommunity,
                modifier = Modifier.testTag("settings_community_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.Forum,
                            contentDescription = null,
                            tint = Color(0xFF059669),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isAr) "مجتمع نوريكس التفاعلي" else "Noorix Community Space",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) "تأملات، فوائد حديثية، أدعية، ونقاشات بإشراف آمن" else "Moderated reflections, Hadith benefits & Dua sharing",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // 13. Smart Fajr Alarm Pro (v6.2 - strictly after index 12)
        item {
            GlassCard(
                onClick = onOpenFajrAlarm,
                modifier = Modifier.testTag("settings_fajr_alarm_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = Color(0xFF0F766E),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isAr) "منبه الفجر الذكي (v6.2)" else "Smart Fajr Alarm Pro (v6.2)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isAr) "ضبط منبه الفجر والأصوات والغفوة وفحص النظام" else "Fajr wake-up offset, sound library, snooze & diagnostics",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // 14. V7 Modes & Cloud Sync (after index 13 to keep earlier test indices intact)
        item {
            GlassCard(modifier = Modifier.testTag("settings_v7_modes_card")) {
                SettingsSectionHeader(
                    icon = Icons.Rounded.AutoAwesome,
                    title = if (isAr) "أوضاع نوريكس V7 والمزامنة" else "Noorix V7 UX Modes & Cloud Sync"
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSwitchRow(
                    title = if (isAr) "الوضع السهل (Easy Mode)" else "Easy Mode (Seniors & Simplicity)",
                    subtitle = if (isAr) "واجهة رئيسية مبسطة بأزرار كبيرة" else "Simplified Home dashboard with large buttons",
                    checked = preferences.easyModeEnabled,
                    onCheckedChange = onSetEasyMode,
                    switchTag = "settings_easy_mode_switch"
                )
                SettingsSwitchRow(
                    title = if (isAr) "وضع الأطفال الآمن (Child Mode)" else "Child Mode (Family Safe)",
                    subtitle = if (isAr) "تبسيط المحتوى وقفل المجتمع العام" else "Kid-friendly learning and gated community posting",
                    checked = preferences.childModeEnabled,
                    onCheckedChange = onSetChildMode,
                    switchTag = "settings_child_mode_switch"
                )
                Spacer(modifier = Modifier.height(6.dp))
                val syncStatusText = when (cloudSyncStatus) {
                    CloudSyncStatus.LOCAL_ONLY -> if (isAr) "حفظ محلي فقط" else "Local Only"
                    CloudSyncStatus.OFFLINE -> if (isAr) "غير متصل بالإنترنت" else "Offline"
                    CloudSyncStatus.SYNCING -> if (isAr) "جاري المزامنة..." else "Syncing..."
                    CloudSyncStatus.SYNCED -> if (isAr) "تمت المزامنة بنجاح" else "Synced to Cloud"
                    CloudSyncStatus.ERROR -> if (isAr) "تعذرت المزامنة مؤقتاً" else "Sync Error"
                }
                Text(
                    text = if (isAr) {
                        "حالة المزامنة السحابية: $syncStatusText"
                    } else {
                        "Cloud Sync Status: $syncStatusText"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onSyncCloudNow,
                    enabled = isSignedIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_sync_cloud_now_btn")
                ) {
                    Text(
                        if (isSignedIn) {
                            if (isAr) "مزامنة البيانات السحابية الآن" else "Sync Cloud Data Now"
                        } else {
                            if (isAr) "سجّل بحساب Google لتفعيل المزامنة" else "Sign in with Google to Sync"
                        }
                    )
                }
            }
        }

        // 15. Admin Control Panel V7 (visible strictly to server-verified admin)
        if (isAdminVerified) {
            item {
                GlassCard(
                    onClick = onOpenAdminPanel,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.testTag("settings_admin_panel_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isAr) "لوحة تحكم المسؤولين V7" else "Admin Control Panel V7",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isAr) "إدارة المستخدمين، الذكاء الاصطناعي، رمضان، والإصدارات" else "Users, AI config, Ramadan toggle, moderation & releases",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    icon: ImageVector,
    title: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    switchTag: String? = null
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
            modifier = if (switchTag != null) Modifier.testTag(switchTag) else Modifier
        )
    }
}
