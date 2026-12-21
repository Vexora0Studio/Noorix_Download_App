package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.cloud.CloudAiConfig
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerSchedule
import com.example.data.model.UserPreferences
import com.example.data.repository.IslamicEventsAndZakatCalculator
import com.example.data.repository.QuranReadingTrackerState
import com.example.data.repository.SadaqahLogEntry
import com.example.data.repository.ZakatCalculationInput
import com.example.data.repository.ZakatCalculationResult
import com.example.data.repository.ZakatSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.VexoraFooter
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.IslamicGold
import java.util.Locale

@Composable
fun DailyIslamicLifeScreen(
    preferences: UserPreferences,
    todayPrayersCount: Int,
    adhkarCompletedCount: Int,
    adhkarTotalCount: Int,
    quranTracker: QuranReadingTrackerState,
    khatmahPercent: Int,
    dailyTasksPercent: Int,
    streakDays: Int,
    onOpenPrayers: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenRamadanEvents: () -> Unit,
    onOpenZakatCharity: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    val hijri = remember { IslamicEventsAndZakatCalculator.currentHijriSnapshot() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("islamic_life_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (isAr) "رجوع" else "Back", tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "لوحة حياتي الإسلامية اليومية" else "Daily Islamic Life Dashboard",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${hijri.day} ${if (isAr) hijri.monthNameAr else hijri.monthNameEn} ${hijri.year} هـ",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(Icons.Default.Dashboard, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            GlassCard {
                Text(
                    text = if (isAr) "ملخص العبادة اليومي" else "Today's Worship Summary",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                LifeMetricRow(
                    title = if (isAr) "الصلوات الخمس المسجلة اليوم" else "Daily 5-Prayer Check-ins",
                    value = "$todayPrayersCount / 5",
                    fraction = todayPrayersCount / 5f,
                    actionLabel = if (isAr) "الصلوات" else "Prayers",
                    onClick = onOpenPrayers
                )
                Spacer(modifier = Modifier.height(10.dp))
                LifeMetricRow(
                    title = if (isAr) "ورد القرآن اليومي والختمة" else "Daily Quran & Khatmah",
                    value = "${quranTracker.pagesReadToday}/${quranTracker.dailyPagesTarget} • $khatmahPercent%",
                    fraction = (quranTracker.pagesReadToday / quranTracker.dailyPagesTarget.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                    actionLabel = if (isAr) "المصحف" else "Quran",
                    onClick = onOpenQuran
                )
                Spacer(modifier = Modifier.height(10.dp))
                LifeMetricRow(
                    title = if (isAr) "الأذكار اليومية والمهام ($streakDays يوم التزام)" else "Adhkar & Daily Tasks ($streakDays-day streak)",
                    value = "$adhkarCompletedCount/$adhkarTotalCount • $dailyTasksPercent%",
                    fraction = (dailyTasksPercent / 100f).coerceIn(0f, 1f),
                    actionLabel = if (isAr) "الأذكار" else "Adhkar",
                    onClick = onOpenAdhkar
                )
            }
        }

        item {
            GlassCard {
                Text(
                    text = if (isAr) "حالة الصيام والموسم الهجري" else "Fasting & Hijri Season",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                val seasonNote = when {
                    hijri.isRamadan -> if (isAr) "أيام شهر رمضان المبارك — صيام الفريضة." else "Blessed month of Ramadan — obligatory fasting."
                    hijri.isWhiteDay -> if (isAr) "اليوم من الأيام البيض (١٣–١٥) — يُسن الصيام." else "Today is one of the White Days (13–15) — Sunnah fasting."
                    hijri.isMonOrThuFastingDay -> if (isAr) "اليوم الاثنين أو الخميس — يُستحب صيام النافلة." else "Today is Monday or Thursday — Sunnah fasting day."
                    else -> if (isAr) "استعد للأيام البيض والمواسم المباركة القادمة." else "Prepare for upcoming White Days & Hijri seasons."
                }
                Text(text = seasonNote, style = MaterialTheme.typography.bodyMedium)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onOpenRamadanEvents, modifier = Modifier.weight(1f)) {
                        Text(if (isAr) "رمضان والمواسم" else "Hijri Events")
                    }
                    OutlinedButton(onClick = onOpenZakatCharity, modifier = Modifier.weight(1f)) {
                        Text(if (isAr) "الزكاة والصدقة" else "Zakat & Charity")
                    }
                }
            }
        }

        item { VexoraFooter(isArabic = isAr) }
    }
}

@Composable
private fun LifeMetricRow(
    title: String,
    value: String,
    fraction: Float,
    actionLabel: String,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Text(text = value, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            }
            OutlinedButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                Text(actionLabel, style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
    }
}

private data class RamadanComingSoonModule(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String
)

private val ramadanComingSoonModules = listOf(
    RamadanComingSoonModule("imsakiyah", "إمساكية رمضان الذكية", "Smart Ramadan Imsakiyah", "جدول شهري كامل للسحور والإفطار", "Full 30-day Suhoor & Iftar calendar"),
    RamadanComingSoonModule("suhoor_alert", "منبه السحور والإفطار", "Suhoor & Iftar Alerts", "تنبيهات ذكية قبل الفجر والمغرب", "Dedicated pre-dawn & sunset alerts"),
    RamadanComingSoonModule("ramadan_adhkar", "أذكار وأدعية رمضان", "Ramadan Adhkar & Duas", "أدعية الإفطار والتهجد مأثورة", "Authentic Iftar & Qiyam supplications"),
    RamadanComingSoonModule("khatmah", "خطة ختمة رمضان", "Ramadan Khatmah Planner", "توزيع الأجزاء اليومية حسب وقتك", "Custom Juz pacing for full completion"),
    RamadanComingSoonModule("fasting", "متابعة الصيام والقضاء", "Fasting & Qada Tracker", "سجل أيام الصيام والأعذار", "Daily fasting log & make-up days"),
    RamadanComingSoonModule("qiyam", "مرافق القيام والتهجد", "Qiyam & Tahajjud Companion", "تنبيه الثلث الأخير من الليل", "Last-third night prayer tracker"),
    RamadanComingSoonModule("last10", "برنامج العشر الأواخر", "Last 10 Nights Mode", "تنظيم الاعتكاف والطاعات", "Focused worship checklist"),
    RamadanComingSoonModule("qadr", "ليالي القدر الوترية", "Laylatul Qadr Nights", "تتبع الليالي الفردية وأدعيتها", "Odd-night reminders & authentic Dua"),
    RamadanComingSoonModule("sadaqah", "تحدي صدقة رمضان", "Ramadan Sadaqah Streak", "متابعة الصدقة اليومية وإفطار صائم", "Daily charity & iftar feeding goals"),
    RamadanComingSoonModule("challenges", "تحديات نوريكس الرمضانية", "Ramadan Family Challenges", "مسابقات قرآنية وإيمانية", "Daily faith & Quran family quests"),
    RamadanComingSoonModule("daily_dua", "دعاء كل يوم في رمضان", "Daily Ramadan Dua", "بطاقة دعاء يومي قابلة للمشاركة", "Shareable daily supplication card")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RamadanEventsScreen(
    preferences: UserPreferences,
    schedule: PrayerSchedule?,
    cloudAiConfig: CloudAiConfig = CloudAiConfig(),
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    val hijri = remember { IslamicEventsAndZakatCalculator.currentHijriSnapshot() }
    val events = remember { IslamicEventsAndZakatCalculator.buildUpcomingEvents() }
    val (suhoorEnd, iftarTime) = remember(schedule) { IslamicEventsAndZakatCalculator.getSuhoorAndIftarTimes(schedule) }
    val ramadanEvent = remember(events) { events.firstOrNull { it.id == "ramadan" } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ramadan_events_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (isAr) "رجوع" else "Back", tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "رمضان والمواسم الإسلامية" else "Ramadan & Islamic Events",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${hijri.day} ${if (isAr) hijri.monthNameAr else hijri.monthNameEn} ${hijri.year} هـ",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            GlassCard(
                containerColor = ForestGreen,
                borderColor = IslamicGold,
                modifier = Modifier.testTag("ramadan_v7_hero_card")
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (preferences.visualEffectsEnabled) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ramadan_mubarak_banner),
                            contentDescription = if (isAr) "رمضان مبارك" else "Ramadan Mubarak",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .alpha(0.28f)
                        )
                    }
                    Column(modifier = Modifier.padding(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isAr) "رمضان مبارك — تجربة V7" else "Ramadan Mubarak — V7 Preview",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = IslamicGold
                            ) {
                                Text(
                                    text = if (isAr) "قريباً" else "COMING SOON",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0B1A13),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val countdownMsg = when {
                            hijri.isRamadan -> if (isAr) "نحن الآن في شهر رمضان المبارك — تقبل الله طاعتكم" else "Blessed Ramadan is active now — May Allah accept your fasts"
                            ramadanEvent != null -> if (isAr) "العد التنازلي التقريبي: متبقي ${ramadanEvent.daysRemaining} يوم على غرة رمضان" else "Approx. Hijri countdown: ${ramadanEvent.daysRemaining} days until 1 Ramadan"
                            else -> ""
                        }
                        if (countdownMsg.isNotBlank()) {
                            Text(
                                text = countdownMsg,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFF3C65F)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        val adminBanner = if (isAr) cloudAiConfig.ramadanBannerMessageAr else cloudAiConfig.ramadanBannerMessageEn
                        Text(
                            text = when {
                                !cloudAiConfig.ramadanSectionEnabled -> if (isAr) {
                                    "تنبيه: تم إيقاف عرض بطاقة رمضان الرئيسية مؤقتاً من لوحة الإدارة."
                                } else {
                                    "Notice: Home Ramadan spotlight is temporarily paused by Admin."
                                }
                                adminBanner.isNotBlank() -> adminBanner
                                else -> if (isAr) {
                                    "ستتوفر حزمة رمضان المتكاملة قريباً بإذن الله مع الإمساكية والختمة ومتابعة الصيام وليلة القدر."
                                } else {
                                    "The full interactive Ramadan suite is coming soon, including Smart Imsakiyah, Khatmah planner & Laylatul Qadr tools."
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFD8F3DC)
                        )
                    }
                }
            }
        }

        item {
            GlassCard(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f), borderColor = IslamicGold) {
                Text(
                    text = if (isAr) "مواقيت السحور والإفطار اليوم" else "Today's Suhoor & Iftar Times",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text(if (isAr) "نهاية السحور (الفجر)" else "Suhoor Ends (Fajr)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(suhoorEnd, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(if (isAr) "موعد الإفطار (المغرب)" else "Iftar Time (Maghrib)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(iftarTime, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.testTag("ramadan_coming_soon_modules")) {
                Text(
                    text = if (isAr) "وحدات رمضان القادمة (قريباً)" else "Upcoming Ramadan Modules (Coming Soon)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ramadanComingSoonModules.forEach { mod ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isAr) mod.titleAr else mod.titleEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isAr) mod.descAr else mod.descEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = IslamicGold.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = if (isAr) "قريباً" else "Soon",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        items(events, key = { it.id }) { ev ->
            GlassCard(modifier = Modifier.testTag("hijri_event_${ev.id}")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) ev.titleAr else ev.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) ev.targetHijriLabelAr else ev.targetHijriLabelEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (ev.isToday) Color(0xFF10B981).copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = if (ev.isToday) {
                                if (isAr) "الآن" else "Active Now"
                            } else {
                                if (isAr) "متبقي ${ev.daysRemaining} يوم" else "${ev.daysRemaining}d left"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (ev.isToday) Color(0xFF047857) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isAr) ev.guidanceAr else ev.guidanceEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item { VexoraFooter(isArabic = isAr) }
    }
}

@Composable
fun ZakatAndCharityScreen(
    preferences: UserPreferences,
    zakatSettings: ZakatSettings,
    lastResult: ZakatCalculationResult?,
    sadaqahEntries: List<SadaqahLogEntry>,
    onComputeZakat: (ZakatCalculationInput) -> ZakatCalculationResult,
    onUpdateCurrency: (String) -> Unit,
    onAddSadaqah: (Double, String, String) -> Boolean,
    onDeleteSadaqah: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isAr = preferences.language == AppLanguage.ARABIC
    val uriHandler = LocalUriHandler.current

    var cashInput by remember { mutableStateOf("0") }
    var goldGramsInput by remember { mutableStateOf("0") }
    var silverGramsInput by remember { mutableStateOf("0") }
    var investInput by remember { mutableStateOf("0") }
    var debtsInput by remember { mutableStateOf("0") }
    var goldPriceInput by remember(zakatSettings.goldPricePerGram) { mutableStateOf(zakatSettings.goldPricePerGram.toInt().toString()) }
    var silverPriceInput by remember(zakatSettings.silverPricePerGram) { mutableStateOf(zakatSettings.silverPricePerGram.toInt().toString()) }
    var currencyInput by remember(zakatSettings.currency) { mutableStateOf(zakatSettings.currency) }
    var useSilverNisab by remember { mutableStateOf(false) }
    var hawlMet by remember { mutableStateOf(true) }

    var sadaqahAmountInput by remember { mutableStateOf("") }
    var sadaqahNoteInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("zakat_charity_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = if (isAr) "رجوع" else "Back", tint = MaterialTheme.colorScheme.primary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isAr) "الزكاة والصدقات الموثقة" else "Zakat & Charity Center",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isAr) "حاسبة النصاب (85 جم ذهب / 595 جم فضة) • 2.5%" else "85g Gold / 595g Silver Nisab Calculator • 2.5%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(Icons.Default.VolunteerActivism, contentDescription = null, tint = Color(0xFFC59632))
                }
            }
        }

        // Zakat Calculator Card
        item {
            GlassCard {
                Text(
                    text = if (isAr) "حاسبة زكاة المال الدقيقة" else "Accurate Zakat Calculator",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = currencyInput,
                        onValueChange = {
                            currencyInput = it.uppercase().take(6)
                            onUpdateCurrency(currencyInput)
                        },
                        label = { Text(if (isAr) "العملة" else "Currency") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = goldPriceInput,
                        onValueChange = { goldPriceInput = it },
                        label = { Text(if (isAr) "سعر جرام الذهب" else "Gold /g price") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = silverPriceInput,
                        onValueChange = { silverPriceInput = it },
                        label = { Text(if (isAr) "سعر جرام الفضة" else "Silver /g") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = cashInput,
                    onValueChange = { cashInput = it },
                    label = { Text(if (isAr) "النقد والمدخرات" else "Cash & Bank Savings") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("zakat_cash_input")
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = goldGramsInput,
                        onValueChange = { goldGramsInput = it },
                        label = { Text(if (isAr) "جرامات الذهب" else "Gold (g)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = silverGramsInput,
                        onValueChange = { silverGramsInput = it },
                        label = { Text(if (isAr) "جرامات الفضة" else "Silver (g)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = investInput,
                        onValueChange = { investInput = it },
                        label = { Text(if (isAr) "أسهم وعروض تجارة" else "Investments/Goods") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = debtsInput,
                        onValueChange = { debtsInput = it },
                        label = { Text(if (isAr) "ديون حالّة عليك" else "Short-term Debts") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !useSilverNisab,
                        onClick = { useSilverNisab = false },
                        label = { Text(if (isAr) "نصاب الذهب (٨٥جم)" else "Gold Nisab (85g)") }
                    )
                    FilterChip(
                        selected = useSilverNisab,
                        onClick = { useSilverNisab = true },
                        label = { Text(if (isAr) "نصاب الفضة (٥٩٥جم)" else "Silver Nisab (595g)") }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isAr) "تم حول هجري كامل على النصاب" else "Full Hijri year (Hawl) passed")
                    Switch(checked = hawlMet, onCheckedChange = { hawlMet = it })
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        onComputeZakat(
                            ZakatCalculationInput(
                                cashAndSavings = cashInput.toDoubleOrNull() ?: 0.0,
                                goldGrams = goldGramsInput.toDoubleOrNull() ?: 0.0,
                                silverGrams = silverGramsInput.toDoubleOrNull() ?: 0.0,
                                investmentsAndGoods = investInput.toDoubleOrNull() ?: 0.0,
                                shortTermDebts = debtsInput.toDoubleOrNull() ?: 0.0,
                                goldPricePerGram = goldPriceInput.toDoubleOrNull() ?: zakatSettings.goldPricePerGram,
                                silverPricePerGram = silverPriceInput.toDoubleOrNull() ?: zakatSettings.silverPricePerGram,
                                useSilverNisabStandard = useSilverNisab,
                                hawlCompleted = hawlMet
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("zakat_calculate_button")
                ) {
                    Text(if (isAr) "احسب الزكاة المستحقة" else "Calculate Zakat Due")
                }

                lastResult?.let { res ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (res.isZakatDue) Color(0xFF10B981).copy(alpha = 0.14f) else MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("zakat_result_box")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = String.format(
                                    Locale.US,
                                    if (isAr) "الزكاة الواجبة: %.2f %s" else "Zakat Due: %.2f %s",
                                    res.zakatAmountDue,
                                    zakatSettings.currency
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (res.isZakatDue) Color(0xFF047857) else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    if (isAr) "صافي المال: %.2f • حد النصاب: %.2f" else "Net Wealth: %.2f • Nisab: %.2f",
                                    res.netZakatableWealth,
                                    res.activeNisabThreshold
                                ),
                                style = MaterialTheme.typography.labelSmall
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isAr) res.explanationAr else res.explanationEn,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }

        // Sadaqah Log
        item {
            GlassCard {
                Text(
                    text = if (isAr) "سجل الصدقات اليومية (${sadaqahEntries.size})" else "Personal Sadaqah Log (${sadaqahEntries.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sadaqahAmountInput,
                        onValueChange = { sadaqahAmountInput = it },
                        label = { Text(if (isAr) "المبلغ" else "Amount") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = sadaqahNoteInput,
                        onValueChange = { sadaqahNoteInput = it },
                        label = { Text(if (isAr) "ملاحظة (اختياري)" else "Note (optional)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val amt = sadaqahAmountInput.toDoubleOrNull() ?: 0.0
                        if (onAddSadaqah(amt, if (isAr) "صدقة" else "Sadaqah", sadaqahNoteInput)) {
                            sadaqahAmountInput = ""
                            sadaqahNoteInput = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isAr) "تسجيل صدقة جديدة" else "Log Sadaqah")
                }
                sadaqahEntries.take(8).forEach { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${entry.amount} ${entry.currency} • ${entry.dateKey}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            if (entry.note.isNotBlank()) {
                                Text(entry.note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(onClick = { onDeleteSadaqah(entry.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        // Daily Good Deeds & Verified Directory (Info Only, NO fake payment gateway)
        item {
            GlassCard {
                Text(
                    text = if (isAr) "أعمال خيرية يومية ميسرة" else "Simple Daily Charity Deeds",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                IslamicEventsAndZakatCalculator.dailyCharityDeeds.forEach { deed ->
                    Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isAr) deed.titleAr else deed.titleEn, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isAr) "دليل المؤسسات الخيرية الرسمية (معلومات فقط - التبرع عبر مواقعها الرسمية)" else "Official Charity Directory (Info Only — Opens Official Websites)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                IslamicEventsAndZakatCalculator.verifiedCharityDirectory.forEach { org ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isAr) org.nameAr else org.nameEn, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Text(if (isAr) org.focusAr else org.focusEn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { runCatching { uriHandler.openUri(org.officialUrl) } }) {
                            Icon(Icons.Default.OpenInNew, contentDescription = org.nameEn, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        item { VexoraFooter(isArabic = isAr) }
    }
}
