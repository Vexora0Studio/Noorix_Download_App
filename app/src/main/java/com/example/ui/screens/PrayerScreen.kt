package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.AsrSchool
import com.example.data.model.CityPreset
import com.example.data.model.OfflineStorageSummary
import com.example.data.model.PrayerName
import com.example.data.model.UserPreferences
import com.example.data.repository.IslamicContentProvider
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.ui.viewmodel.AdhanPreloadState
import com.example.ui.viewmodel.NextPrayerCountdown
import com.example.ui.viewmodel.PrayerUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrayerScreen(
    preferences: UserPreferences,
    storageSummary: OfflineStorageSummary,
    canScheduleExactAlarms: Boolean,
    prayerUiState: PrayerUiState,
    nextPrayer: NextPrayerCountdown?,
    adhanPreloadState: AdhanPreloadState,
    locationStatusMessage: String?,
    onRequestGpsLocation: () -> Unit,
    onSelectCityPreset: (CityPreset) -> Unit,
    onSearchCity: (String, String) -> Unit,
    onSelectMethod: (Int) -> Unit,
    onSelectAsrSchool: (Int) -> Unit,
    onSelectAdhanVoice: (String) -> Unit,
    onSetAdhanVolume: (Float) -> Unit,
    onSetAdhanMuted: (Boolean) -> Unit,
    onTogglePrayerAdhan: (PrayerName, Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onRequestExactAlarmPermission: () -> Unit,
    onUnlockAndPreloadAdhan: () -> Unit,
    onTestAdhan: () -> Unit,
    onOpenDownloadCenter: () -> Unit,
    onRetry: () -> Unit,
    todayCheckedPrayers: Set<String> = emptySet(),
    onTogglePrayerCheckIn: (PrayerName) -> Unit = {},
    onSelectDstOffset: (Int) -> Unit = {},
    onOpenAdhanSoundManager: () -> Unit = {},
    onOpenPrayerHealth: () -> Unit = {},
    initialFocusAdhan: Boolean = false,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }
    val isAr = preferences.language == AppLanguage.ARABIC
    val listState = rememberLazyListState()
    androidx.compose.runtime.LaunchedEffect(initialFocusAdhan) {
        if (initialFocusAdhan) {
            listState.animateScrollToItem(2)
        }
    }
    var showCityPicker by remember { mutableStateOf(false) }
    var showMethodPicker by remember { mutableStateOf(false) }
    var manualCityInput by remember { mutableStateOf("") }
    var manualCountryInput by remember { mutableStateOf("") }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Location & Calculation Header
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isAr) "رجوع" else "Back",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = if (initialFocusAdhan) {
                            if (isAr) "إعدادات الأذان والصوت" else "Adhan Voices & Alerts"
                        } else {
                            if (isAr) "مواقيت الصلاة والأذان" else "Prayer Times & Adhan"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = preferences.customLocationLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                val currentMethod = IslamicContentProvider.calculationMethods
                    .firstOrNull { it.id == preferences.calculationMethodId }
                if (currentMethod != null) {
                    Text(
                        text = if (isAr) currentMethod.nameAr else currentMethod.nameEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (locationStatusMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = locationStatusMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRequestGpsLocation,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("detect_location_button")
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isAr) "تحديد موقعي" else "Auto GPS")
                    }
                    OutlinedButton(
                        onClick = { showCityPicker = !showCityPicker },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("manual_city_button")
                    ) {
                        Icon(Icons.Default.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isAr) "اختيار مدينة" else "Choose City")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showMethodPicker = !showMethodPicker },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (isAr) "تغيير طريقة الحساب الفقهي" else "Change Calculation Method"
                    )
                }

                if (showCityPicker) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = manualCityInput,
                        onValueChange = { manualCityInput = it },
                        label = { Text(if (isAr) "اسم المدينة (بالإنجليزية)" else "City name (e.g. Cairo)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = manualCountryInput,
                            onValueChange = { manualCountryInput = it },
                            label = { Text(if (isAr) "الدولة (اختياري)" else "Country (optional)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                onSearchCity(manualCityInput, manualCountryInput)
                                showCityPicker = false
                            }
                        ) {
                            Icon(Icons.Default.Search, contentDescription = "Search City")
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IslamicContentProvider.cityPresets.forEach { city ->
                            FilterChip(
                                selected = preferences.selectedCityId == city.id,
                                onClick = {
                                    onSelectCityPreset(city)
                                    showCityPicker = false
                                },
                                label = { Text(if (isAr) city.nameAr else city.nameEn) }
                            )
                        }
                    }
                }

                if (showMethodPicker) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isAr) "طريقة الحساب الفقهي" else "Calculation Authority",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        IslamicContentProvider.calculationMethods.forEach { method ->
                            val selected = method.id == preferences.calculationMethodId
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onSelectMethod(method.id)
                                    }
                            ) {
                                Text(
                                    text = if (isAr) method.nameAr else method.nameEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isAr) "مذهب حساب صلاة العصر" else "Asr Juristic School",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AsrSchool.entries.forEach { school ->
                            val selected = preferences.asrSchoolId == school.id
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectAsrSchool(school.id) },
                                label = {
                                    Text(
                                        text = if (school == AsrSchool.STANDARD) {
                                            if (isAr) "الجمهور" else "Standard"
                                        } else {
                                            if (isAr) "الحنفي" else "Hanafi"
                                        }
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("asr_school_${school.id}")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (isAr) "تعديل التوقيت الصيفي (DST)" else "Daylight Saving Time (DST Offset)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            -1 to "-1h",
                            0 to (if (isAr) "تلقائي (0)" else "Auto (0)"),
                            1 to "+1h"
                        ).forEach { (offset, label) ->
                            FilterChip(
                                selected = preferences.dstOffsetHours == offset,
                                onClick = { onSelectDstOffset(offset) },
                                label = { Text(label) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dst_offset_$offset")
                            )
                        }
                    }
                }
            }
        }

        // 2. Daily Prayer Schedule List
        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) "جدول الصلوات اليومي" else "Daily Prayer Schedule",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (nextPrayer != null) {
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${if (isAr) "المتبقي:" else "Next in"} ${nextPrayer.remainingFormatted}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isAr) {
                                    "متابعة اليوم: ${todayCheckedPrayers.size}/5"
                                } else {
                                    "Checked today: ${todayCheckedPrayers.size}/5"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF059669),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                when (prayerUiState) {
                    is PrayerUiState.Loading -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(26.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(if (isAr) "جاري جلب المواقيت الموثوقة..." else "Loading verified prayer timings...")
                        }
                    }

                    is PrayerUiState.Error -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = prayerUiState.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(onClick = onRetry) {
                                Text(if (isAr) "إعادة المحاولة" else "Retry")
                            }
                        }
                    }

                    is PrayerUiState.Success -> {
                        if (prayerUiState.schedule.isCalculatedOffline || prayerUiState.schedule.isFromCache) {
                            Text(
                                text = if (prayerUiState.schedule.isCalculatedOffline) {
                                    if (isAr) {
                                        "وضع عدم الاتصال: المواقيت محسوبة فلكياً بدقة محلياً على جهازك."
                                    } else {
                                        "Offline mode: timings calculated locally via solar equations."
                                    }
                                } else {
                                    if (isAr) {
                                        "وضع عدم الاتصال: يتم عرض آخر مواقيت محفوظة لليوم."
                                    } else {
                                        "Offline mode: showing cached verified timings for today."
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            prayerUiState.schedule.entries.forEach { entry ->
                                val isUpcoming = nextPrayer?.nextPrayer == entry.prayer
                                val isFivePrayer = entry.prayer in PrayerName.fiveDailyPrayers
                                val adhanEnabled = preferences.prayerAdhanEnabled[entry.prayer] == true
                                val isPrayed = isFivePrayer && entry.prayer.key in todayCheckedPrayers

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isUpcoming) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    },
                                    border = if (isUpcoming) {
                                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
                                    } else null,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        if (isFivePrayer) {
                                            IconButton(
                                                onClick = { onTogglePrayerCheckIn(entry.prayer) },
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .testTag("prayer_checkin_${entry.prayer.key}")
                                            ) {
                                                Icon(
                                                    imageVector = if (isPrayed) {
                                                        Icons.Default.CheckCircle
                                                    } else {
                                                        Icons.Default.RadioButtonUnchecked
                                                    },
                                                    contentDescription = if (isAr) "تسجيل أداء ${entry.prayer.titleAr}" else "Mark ${entry.prayer.titleEn} prayed",
                                                    tint = when {
                                                        isUpcoming -> Color.White
                                                        isPrayed -> Color(0xFF059669)
                                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                    }
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isAr) entry.prayer.titleAr else entry.prayer.titleEn,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isUpcoming) Color.White else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isUpcoming) {
                                                Text(
                                                    text = if (isAr) "الصلاة القادمة" else "Upcoming Prayer",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.9f)
                                                )
                                            } else if (isPrayed) {
                                                Text(
                                                    text = if (isAr) "تمت الصلاة ✓" else "Completed ✓",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFF059669)
                                                )
                                            }
                                        }

                                        Text(
                                            text = entry.timeFormatted,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isUpcoming) Color.White else MaterialTheme.colorScheme.primary
                                        )

                                        if (isFivePrayer) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            IconButton(
                                                onClick = { onTogglePrayerAdhan(entry.prayer, !adhanEnabled) }
                                            ) {
                                                Icon(
                                                    imageVector = if (adhanEnabled) {
                                                        Icons.Default.VolumeUp
                                                    } else {
                                                        Icons.Default.VolumeOff
                                                    },
                                                    contentDescription = "Toggle Adhan for ${entry.prayer.titleEn}",
                                                    tint = if (isUpcoming) {
                                                        Color.White
                                                    } else if (adhanEnabled) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Adhan Voices, Volume, Mute, Test Adhan & Notifications
        item {
            GlassCard {
                Text(
                    text = if (isAr) "إعدادات الأذان والتنبيهات" else "Adhan Voices & Reminders",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Notifications switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isAr) "تنبيهات دخول وقت الصلاة" else "Prayer Time Notifications",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (isAr) "إرسال إشعار عند حلول كل صلاة" else "Alert via Android notification when prayer begins",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = preferences.prayerNotificationsEnabled,
                        onCheckedChange = onToggleNotifications
                    )
                }

                if (preferences.prayerNotificationsEnabled && !canScheduleExactAlarms) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = if (isAr) {
                                    "لضمان دقة منبهات الأذان في الوقت المحدد أوفلاين، فعّل إذن «المنبهات والتذكيرات الدقيقة»."
                                } else {
                                    "Grant \"Alarms & Reminders\" permission so offline Adhan alarms fire at the exact minute."
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = onRequestExactAlarmPermission,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("grant_exact_alarm_button")
                            ) {
                                Text(if (isAr) "تفعيل المنبهات الدقيقة" else "Allow Exact Alarms")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (isAr) "اختر صوت المؤذن" else "Select Adhan Voice",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    IslamicContentProvider.adhanVoices.forEach { voice ->
                        val selected = preferences.selectedAdhanVoiceId == voice.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectAdhanVoice(voice.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (isAr) voice.nameAr else voice.nameEn,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    Text(
                                        text = if (isAr) voice.originAr else voice.originEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (selected) {
                                    Text(
                                        text = if (isAr) "مختار" else "Active",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Mute & Volume Slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAr) {
                            "مستوى صوت الأذان (${(preferences.adhanVolume * 100).roundToInt()}%)"
                        } else {
                            "Adhan Volume (${(preferences.adhanVolume * 100).roundToInt()}%)"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isAr) "كتم" else "Mute",
                            style = MaterialTheme.typography.labelMedium
                        )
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

                Spacer(modifier = Modifier.height(10.dp))

                // Adhan Unlock & Audio Preload Verification Card
                val isReady = adhanPreloadState is AdhanPreloadState.Ready && preferences.isAdhanUnlocked
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isReady) {
                        Color(0xFF10B981).copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isReady) Color(0xFF059669).copy(alpha = 0.5f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            when (adhanPreloadState) {
                                is AdhanPreloadState.Preloading -> {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                }
                                is AdhanPreloadState.Ready -> {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF059669),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                else -> {
                                    Icon(
                                        imageVector = Icons.Default.CloudDownload,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isAr) "حالة تجهيز وتفعيل الأذان" else "Adhan Unlock & Audio Preload",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                val statusText = when (adhanPreloadState) {
                                    is AdhanPreloadState.Preloading -> if (isAr) "جاري تحميل ملف الأذان والتحقق منه..." else "Downloading & verifying Adhan MP3..."
                                    is AdhanPreloadState.Ready -> if (preferences.isAdhanUnlocked) {
                                        if (isAr) "مفعّل ومخزّن محلياً وجاهز للتشغيل" else "Unlocked, verified & cached locally"
                                    } else {
                                        if (isAr) "ملف الأذان مخزّن — اضغط لتفعيل التشغيل" else "File cached — tap below to unlock playback"
                                    }
                                    is AdhanPreloadState.Error -> adhanPreloadState.message
                                    is AdhanPreloadState.NotCached -> if (isAr) {
                                        "اضغط لتفعيل صوت الأذان وحفظه محلياً لتفادي الانقطاع"
                                    } else {
                                        "Tap to unlock & preload Adhan audio for instant playback"
                                    }
                                }
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (adhanPreloadState is AdhanPreloadState.Error) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onUnlockAndPreloadAdhan,
                                colors = if (isReady) {
                                    ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                                } else {
                                    ButtonDefaults.buttonColors()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("unlock_preload_adhan_button")
                            ) {
                                Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isReady) {
                                        if (isAr) "مفعّل وجاهز" else "Enabled & Ready"
                                    } else {
                                        if (isAr) "تفعيل وتجهيز الأذان" else "Enable Adhan"
                                    },
                                    maxLines = 1
                                )
                            }

                            OutlinedButton(
                                onClick = onTestAdhan,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("test_adhan_button")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isAr) "تجربة الأذان" else "Test Adhan", maxLines = 1)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onOpenAdhanSoundManager,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prayer_open_adhan_sound_manager")
                        ) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (isAr) {
                                    "مدير أصوات المؤذنين والمعاينة"
                                } else {
                                    "Adhan Sound & Muezzin Manager"
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onOpenPrayerHealth,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prayer_open_prayer_health")
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (isAr) {
                                    "فحص صحة الأذان والإشعارات"
                                } else {
                                    "Noorix Prayer Health Diagnostics"
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onOpenDownloadCenter,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prayer_manage_offline_adhan_button")
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (isAr) {
                                    "إدارة وتحميل أصوات الأذان أوفلاين (${storageSummary.adhanDownloadedCount}/4)"
                                } else {
                                    "Manage Offline Adhan Audio (${storageSummary.adhanDownloadedCount}/4)"
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isAr) {
                                "ملاحظة مهمة: يتطلب التشغيل التلقائي للأذان تفاعلاً مسبقاً أو بقاء التطبيق مفتوحاً، كما تعتمد التنبيهات في الخلفية على أذونات النظام وإعدادات البطارية ولا يُضمن تشغيل الصوت تلقائياً إذا أُغلق التطبيق بالكامل من النظام."
                            } else {
                                "Audio & Background Note: Automatic Adhan playback requires prior user interaction or an active session. Scheduled Android notifications alert you at each prayer time, though background audio cannot be guaranteed when the OS closes the app."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        item {
            VexoraFooter(isArabic = isAr)
        }
    }
}
