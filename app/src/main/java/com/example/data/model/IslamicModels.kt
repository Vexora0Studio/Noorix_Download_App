package com.example.data.model

enum class AppLanguage(val code: String, val displayName: String) {
    ENGLISH("en", "English"),
    ARABIC("ar", "العربية")
}

enum class PrayerName(
    val key: String,
    val titleEn: String,
    val titleAr: String
) {
    FAJR("Fajr", "Fajr", "الفجر"),
    SUNRISE("Sunrise", "Sunrise", "الشروق"),
    DHUHR("Dhuhr", "Dhuhr", "الظهر"),
    ASR("Asr", "Asr", "العصر"),
    MAGHRIB("Maghrib", "Maghrib", "المغرب"),
    ISHA("Isha", "Isha", "العشاء");

    companion object {
        val fiveDailyPrayers = listOf(FAJR, DHUHR, ASR, MAGHRIB, ISHA)
    }
}

data class PrayerTimeEntry(
    val prayer: PrayerName,
    val time24: String,
    val timeFormatted: String,
    val epochMillisToday: Long
)

data class PrayerSchedule(
    val locationLabel: String,
    val latitude: Double,
    val longitude: Double,
    val calculationMethodId: Int,
    val gregorianDate: String,
    val hijriDateEn: String,
    val hijriDateAr: String,
    val entries: List<PrayerTimeEntry>,
    val isFromCache: Boolean = false,
    val isCalculatedOffline: Boolean = false,
    val timezone: String = ""
)

data class CityPreset(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val countryEn: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val defaultMethodId: Int
)

data class CalcMethod(
    val id: Int,
    val nameEn: String,
    val nameAr: String
)

data class AdhanVoice(
    val id: String,
    val nameEn: String,
    val nameAr: String,
    val originEn: String,
    val originAr: String,
    val audioUrl: String
)

enum class AppThemeMode(val code: String) {
    LIGHT("light"),
    DARK("dark"),
    AUTO("auto")
}

enum class ReadingPalette(val code: String, val labelEn: String, val labelAr: String) {
    DEFAULT("default", "Default", "افتراضي"),
    WARM_NIGHT("warm_night", "Warm Night", "ليل دافئ"),
    MUTED_DAY("muted_day", "Muted Day", "نهار هادئ"),
    SEPIA_READING("sepia_reading", "Sepia Reading", "سيبيا للقراءة")
}

enum class ArabicFontChoice(val code: String, val labelEn: String, val labelAr: String) {
    CAIRO("cairo", "Cairo", "القاهرة (Cairo)"),
    AMIRI("amiri", "Amiri (Classical Naskh)", "الأميري (Amiri)"),
    TAJAWAL("tajawal", "Tajawal (Clean Modern)", "تجوال (Tajawal)"),
    SYSTEM("system", "Device System Font", "خط النظام")
}

val DEFAULT_HOME_SECTION_ORDER: List<String> = listOf(
    "greeting",
    "location",
    "prayers",
    "tasks",
    "quran",
    "adhkar",
    "reminder",
    "noorix_center",
    "ecosystem"
)

data class QuranReciter(
    val editionId: String,
    val nameEn: String,
    val nameAr: String,
    val styleEn: String = "Murattal",
    val styleAr: String = "مرتل",
    val countryEn: String = "",
    val countryAr: String = "",
    val ayahCdnBaseUrl: String = "https://cdn.islamic.network/quran/audio/128",
    val surahMp3Template: String = "",
    val everyayahDir: String = ""
)

data class SurahSummary(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishTranslation: String,
    val revelationType: String,
    val numberOfAyahs: Int
)

data class AyahItem(
    val numberInSurah: Int,
    val globalNumber: Int,
    val arabicText: String,
    val englishTranslation: String,
    val arabicTafsir: String,
    val audioUrl: String,
    val localAudioPath: String? = null
)

data class SurahDetail(
    val summary: SurahSummary,
    val reciterId: String,
    val ayahs: List<AyahItem>
)

data class VerseSearchMatch(
    val surahNumber: Int,
    val surahEnglishName: String,
    val surahArabicName: String,
    val ayahNumberInSurah: Int,
    val textSnippet: String
)

data class QuranBookmark(
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahEnglishName: String,
    val surahArabicName: String,
    val arabicSnippet: String
)

enum class WuduIllustrationType {
    INTENTION,
    HANDS,
    MOUTH,
    NOSE,
    FACE,
    ARMS,
    HEAD_EARS,
    FEET,
    DUA
}

data class WuduStep(
    val stepNumber: Int,
    val titleEn: String,
    val titleAr: String,
    val descriptionEn: String,
    val descriptionAr: String,
    val arabicPhrase: String,
    val transliteration: String,
    val repeatCountEn: String,
    val repeatCountAr: String,
    val illustration: WuduIllustrationType,
    val isObligatory: Boolean = false
)

enum class SalahPostureType {
    QIYAM_NIYYAH,
    TAKBIR,
    QIYAM_RECITATION,
    RUKU,
    ITIDAL,
    SUJUD,
    JALSAH,
    TASHAHHUD_TASLEEM
}

data class SalahStep(
    val stepNumber: Int,
    val titleEn: String,
    val titleAr: String,
    val postureNameEn: String,
    val postureNameAr: String,
    val instructionEn: String,
    val instructionAr: String,
    val arabicRecitation: String,
    val transliteration: String,
    val meaningEn: String,
    val posture: SalahPostureType,
    val isObligatory: Boolean = true
)

data class RakaaInfo(
    val prayer: PrayerName,
    val sunnahBefore: Int,
    val fard: Int,
    val sunnahAfter: Int,
    val witrNoteEn: String = "",
    val witrNoteAr: String = ""
)

enum class AdhkarCategory(val key: String, val titleEn: String, val titleAr: String) {
    MORNING("morning", "Morning", "الصباح"),
    EVENING("evening", "Evening", "المساء"),
    AFTER_PRAYER("after_prayer", "After Prayer", "بعد الصلاة"),
    SLEEP_WAKE("sleep_wake", "Sleep & Wake", "النوم والاستيقاظ"),
    TRAVEL("travel", "Travel", "السفر"),
    FOOD("food", "Food & Home", "الطعام والمنزل"),
    PRAYER_MISC("prayer_misc", "Prayer & Mosque", "الصلاة والمسجد"),
    GENERAL("general", "Comprehensive Dua", "أدعية جامعة"),
    FAVORITES("favorites", "Favorites", "المفضلة")
}

data class DhikrItem(
    val id: String,
    val category: AdhkarCategory,
    val titleEn: String,
    val titleAr: String,
    val arabicText: String,
    val transliteration: String,
    val meaningEn: String,
    val referenceEn: String,
    val referenceAr: String,
    val targetCount: Int
)

data class IslamicReminder(
    val titleEn: String,
    val titleAr: String,
    val arabicText: String,
    val translationEn: String,
    val sourceEn: String,
    val sourceAr: String
)

enum class AsrSchool(val id: Int, val nameEn: String, val nameAr: String) {
    STANDARD(0, "Standard (Shafi, Maliki, Hanbali)", "الجمهور (الشافعي والمالكي والحنبلي)"),
    HANAFI(1, "Hanafi", "الحنفي")
}

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ARABIC,
    val darkTheme: Boolean = false,
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val arabicFontChoice: ArabicFontChoice = ArabicFontChoice.CAIRO,
    val fontScaleMultiplier: Float = 1.0f,
    val highContrastEnabled: Boolean = false,
    val reduceMotionEnabled: Boolean = false,
    val largeButtonsEnabled: Boolean = false,
    val visualEffectsEnabled: Boolean = true,
    val easyModeEnabled: Boolean = false,
    val childModeEnabled: Boolean = false,
    val homeSectionOrder: List<String> = DEFAULT_HOME_SECTION_ORDER,
    val hiddenHomeSections: Set<String> = emptySet(),
    val favoriteReciterIds: Set<String> = emptySet(),
    val lastAudioSurahNumber: Int = 1,
    val lastAudioPositionMs: Int = 0,
    val useAutoLocation: Boolean = true,
    val selectedCityId: String = "makkah",
    val customLocationLabel: String = "مكة المكرمة، السعودية",
    val latitude: Double = 21.4225,
    val longitude: Double = 39.8262,
    val calculationMethodId: Int = 4,
    val asrSchoolId: Int = 0,
    val selectedAdhanVoiceId: String = "makkah",
    val adhanVolume: Float = 0.85f,
    val isAdhanMuted: Boolean = false,
    val isAdhanUnlocked: Boolean = false,
    val lastTriggeredPrayerKey: String = "",
    val prayerAdhanEnabled: Map<PrayerName, Boolean> = mapOf(
        PrayerName.FAJR to true,
        PrayerName.DHUHR to true,
        PrayerName.ASR to true,
        PrayerName.MAGHRIB to true,
        PrayerName.ISHA to true
    ),
    val prayerNotificationsEnabled: Boolean = true,
    val adhkarRemindersEnabled: Boolean = false,
    val quranFontSizeSp: Float = 26f,
    val selectedReciterId: String = "ar.alafasy",
    val lastSurahNumber: Int = 1,
    val lastAyahNumber: Int = 1,
    val bookmarks: List<QuranBookmark> = emptyList(),
    val favoriteAdhkarIds: Set<String> = emptySet(),
    val tasbeehCount: Int = 0,
    val tasbeehTotalAllTime: Int = 0,
    val tasbeehTarget: Int = 33,
    val selectedTasbeehIndex: Int = 0,
    val lastSyncedEpochMillis: Long = 0L,
    val githubReleaseRepo: String = "vexora0studio/Noorix_Download_App",
    val dstOffsetHours: Int = 0,
    val nightComfortReader: Boolean = false,
    val readingPalette: ReadingPalette = ReadingPalette.DEFAULT
)

enum class DownloadTaskStatus {
    IDLE,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED
}

enum class DownloadTaskKind {
    NONE,
    QURAN_TEXT,
    QURAN_SURAH_AUDIO,
    ADHAN_AUDIO,
    EVERYTHING
}

data class DownloadTaskState(
    val kind: DownloadTaskKind = DownloadTaskKind.NONE,
    val status: DownloadTaskStatus = DownloadTaskStatus.IDLE,
    val currentTitle: String = "",
    val completedItems: Int = 0,
    val totalItems: Int = 0,
    val downloadedBytes: Long = 0L,
    val errorMessage: String? = null
) {
    val progressFraction: Float
        get() = if (totalItems > 0) (completedItems.toFloat() / totalItems.toFloat()).coerceIn(0f, 1f) else 0f

    val progressPercent: Int
        get() = (progressFraction * 100f).toInt().coerceIn(0, 100)
}

data class AdhanOfflineInfo(
    val voice: AdhanVoice,
    val isDownloaded: Boolean,
    val fileSizeBytes: Long
)

data class OfflineStorageSummary(
    val quranTextSurahsDownloaded: Int = 0,
    val quranTextBytes: Long = 0L,
    val quranAudioSurahsDownloaded: Int = 0,
    val quranAudioBytes: Long = 0L,
    val adhanDownloadedCount: Int = 0,
    val adhanBytes: Long = 0L,
    val adhkarPackReady: Boolean = false,
    val adhkarPackBytes: Long = 0L,
    val educationPackReady: Boolean = false,
    val educationPackBytes: Long = 0L,
    val availableDeviceBytes: Long = 0L,
    val downloadedQuranSurahNumbers: Set<Int> = emptySet(),
    val downloadedAudioSurahNumbers: Set<Int> = emptySet(),
    val adhanFiles: List<AdhanOfflineInfo> = emptyList()
) {
    val totalDownloadedBytes: Long
        get() = quranTextBytes + quranAudioBytes + adhanBytes + adhkarPackBytes + educationPackBytes
}

data class ApkReleaseAsset(
    val name: String,
    val sizeBytes: Long,
    val downloadUrl: String,
    val downloadCount: Int
)

data class ApkReleaseInfo(
    val tagName: String,
    val releaseName: String,
    val publishedAtIso: String,
    val releaseNotes: String,
    val htmlUrl: String,
    val apkAsset: ApkReleaseAsset
)

sealed interface ApkReleaseUiState {
    data object Loading : ApkReleaseUiState
    data class Available(
        val latest: ApkReleaseInfo,
        val allReleases: List<ApkReleaseInfo>
    ) : ApkReleaseUiState
    data class Unavailable(val reason: String? = null) : ApkReleaseUiState
}
