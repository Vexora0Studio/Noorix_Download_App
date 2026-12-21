package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.ArabicFontChoice
import com.example.data.model.DEFAULT_HOME_SECTION_ORDER
import com.example.data.model.PrayerName
import com.example.data.model.QuranBookmark
import com.example.data.model.ReadingPalette
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "noorix_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ARABIC_FONT_CHOICE = stringPreferencesKey("arabic_font_choice")
        val FONT_SCALE = floatPreferencesKey("font_scale_multiplier")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast_enabled")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion_enabled")
        val LARGE_BUTTONS = booleanPreferencesKey("large_buttons_enabled")
        val VISUAL_EFFECTS = booleanPreferencesKey("visual_effects_enabled")
        val EASY_MODE = booleanPreferencesKey("easy_mode_enabled")
        val CHILD_MODE = booleanPreferencesKey("child_mode_enabled")
        val HOME_SECTION_ORDER = stringPreferencesKey("home_section_order")
        val HIDDEN_HOME_SECTIONS = stringSetPreferencesKey("hidden_home_sections")
        val FAVORITE_RECITERS = stringSetPreferencesKey("favorite_reciter_ids")
        val LAST_AUDIO_SURAH = intPreferencesKey("last_audio_surah")
        val LAST_AUDIO_POSITION_MS = intPreferencesKey("last_audio_position_ms")
        val USE_AUTO_LOCATION = booleanPreferencesKey("use_auto_location")
        val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
        val CUSTOM_LOCATION_LABEL = stringPreferencesKey("custom_location_label")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val CALC_METHOD = intPreferencesKey("calc_method")
        val ASR_SCHOOL = intPreferencesKey("asr_school")
        val ADHAN_VOICE_ID = stringPreferencesKey("adhan_voice_id")
        val ADHAN_VOLUME = floatPreferencesKey("adhan_volume")
        val ADHAN_MUTED = booleanPreferencesKey("adhan_muted")
        val ADHAN_UNLOCKED = booleanPreferencesKey("adhan_unlocked")
        val LAST_TRIGGERED_PRAYER = stringPreferencesKey("last_triggered_prayer")
        val ADHAN_PRAYER_FAJR = booleanPreferencesKey("adhan_fajr")
        val ADHAN_PRAYER_DHUHR = booleanPreferencesKey("adhan_dhuhr")
        val ADHAN_PRAYER_ASR = booleanPreferencesKey("adhan_asr")
        val ADHAN_PRAYER_MAGHRIB = booleanPreferencesKey("adhan_maghrib")
        val ADHAN_PRAYER_ISHA = booleanPreferencesKey("adhan_isha")
        val PRAYER_NOTIFICATIONS = booleanPreferencesKey("prayer_notifications")
        val ADHKAR_REMINDERS = booleanPreferencesKey("adhkar_reminders")
        val QURAN_FONT_SIZE = floatPreferencesKey("quran_font_size")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val BOOKMARKS_JSON = stringPreferencesKey("bookmarks_json")
        val FAVORITE_ADHKAR = stringSetPreferencesKey("favorite_adhkar")
        val TASBEEH_COUNT = intPreferencesKey("tasbeeh_count")
        val TASBEEH_TOTAL = intPreferencesKey("tasbeeh_total")
        val TASBEEH_TARGET = intPreferencesKey("tasbeeh_target")
        val TASBEEH_INDEX = intPreferencesKey("tasbeeh_index")
        val LAST_SYNC_EPOCH = androidx.datastore.preferences.core.longPreferencesKey("last_sync_epoch")
        val GITHUB_RELEASE_REPO = stringPreferencesKey("github_release_repo")
        val DST_OFFSET_HOURS = intPreferencesKey("dst_offset_hours")
        val NIGHT_COMFORT_READER = booleanPreferencesKey("night_comfort_reader")
        val READING_PALETTE = stringPreferencesKey("reading_palette")
        val SIGN_IN_NOTE_SEEN = booleanPreferencesKey("sign_in_note_seen")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val langCode = prefs[Keys.LANGUAGE] ?: AppLanguage.ARABIC.code
        val language = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.ARABIC
        val legacyDark = prefs[Keys.DARK_THEME] ?: false
        val themeModeCode = prefs[Keys.THEME_MODE]
        val themeMode = if (themeModeCode != null) {
            AppThemeMode.entries.firstOrNull { it.code == themeModeCode } ?: AppThemeMode.LIGHT
        } else {
            if (legacyDark) AppThemeMode.DARK else AppThemeMode.LIGHT
        }
        val fontChoiceCode = prefs[Keys.ARABIC_FONT_CHOICE] ?: ArabicFontChoice.CAIRO.code
        val arabicFontChoice = ArabicFontChoice.entries.firstOrNull { it.code == fontChoiceCode } ?: ArabicFontChoice.CAIRO
        val paletteCode = prefs[Keys.READING_PALETTE] ?: ReadingPalette.DEFAULT.code
        val readingPalette = ReadingPalette.entries.firstOrNull { it.code == paletteCode } ?: ReadingPalette.DEFAULT
        val savedOrderRaw = prefs[Keys.HOME_SECTION_ORDER]
        val parsedOrder = decodeSectionOrder(savedOrderRaw)

        val prayerAdhanMap = mapOf(
            PrayerName.FAJR to (prefs[Keys.ADHAN_PRAYER_FAJR] ?: true),
            PrayerName.DHUHR to (prefs[Keys.ADHAN_PRAYER_DHUHR] ?: true),
            PrayerName.ASR to (prefs[Keys.ADHAN_PRAYER_ASR] ?: true),
            PrayerName.MAGHRIB to (prefs[Keys.ADHAN_PRAYER_MAGHRIB] ?: true),
            PrayerName.ISHA to (prefs[Keys.ADHAN_PRAYER_ISHA] ?: true)
        )
        UserPreferences(
            language = language,
            darkTheme = legacyDark,
            themeMode = themeMode,
            arabicFontChoice = arabicFontChoice,
            fontScaleMultiplier = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.45f),
            highContrastEnabled = prefs[Keys.HIGH_CONTRAST] ?: false,
            reduceMotionEnabled = prefs[Keys.REDUCE_MOTION] ?: false,
            largeButtonsEnabled = prefs[Keys.LARGE_BUTTONS] ?: false,
            visualEffectsEnabled = prefs[Keys.VISUAL_EFFECTS] ?: true,
            easyModeEnabled = prefs[Keys.EASY_MODE] ?: false,
            childModeEnabled = prefs[Keys.CHILD_MODE] ?: false,
            homeSectionOrder = parsedOrder,
            hiddenHomeSections = prefs[Keys.HIDDEN_HOME_SECTIONS] ?: emptySet(),
            favoriteReciterIds = prefs[Keys.FAVORITE_RECITERS] ?: emptySet(),
            lastAudioSurahNumber = (prefs[Keys.LAST_AUDIO_SURAH] ?: 1).coerceIn(1, 114),
            lastAudioPositionMs = (prefs[Keys.LAST_AUDIO_POSITION_MS] ?: 0).coerceAtLeast(0),
            useAutoLocation = prefs[Keys.USE_AUTO_LOCATION] ?: true,
            selectedCityId = prefs[Keys.SELECTED_CITY_ID] ?: "makkah",
            customLocationLabel = prefs[Keys.CUSTOM_LOCATION_LABEL] ?: "مكة المكرمة، السعودية",
            latitude = prefs[Keys.LATITUDE] ?: 21.4225,
            longitude = prefs[Keys.LONGITUDE] ?: 39.8262,
            calculationMethodId = prefs[Keys.CALC_METHOD] ?: 4,
            asrSchoolId = prefs[Keys.ASR_SCHOOL] ?: 0,
            selectedAdhanVoiceId = prefs[Keys.ADHAN_VOICE_ID] ?: "makkah",
            adhanVolume = prefs[Keys.ADHAN_VOLUME] ?: 0.85f,
            isAdhanMuted = prefs[Keys.ADHAN_MUTED] ?: false,
            isAdhanUnlocked = prefs[Keys.ADHAN_UNLOCKED] ?: false,
            lastTriggeredPrayerKey = prefs[Keys.LAST_TRIGGERED_PRAYER] ?: "",
            prayerAdhanEnabled = prayerAdhanMap,
            prayerNotificationsEnabled = prefs[Keys.PRAYER_NOTIFICATIONS] ?: true,
            adhkarRemindersEnabled = prefs[Keys.ADHKAR_REMINDERS] ?: false,
            quranFontSizeSp = prefs[Keys.QURAN_FONT_SIZE] ?: 26f,
            selectedReciterId = prefs[Keys.RECITER_ID] ?: "ar.alafasy",
            lastSurahNumber = prefs[Keys.LAST_SURAH] ?: 1,
            lastAyahNumber = prefs[Keys.LAST_AYAH] ?: 1,
            bookmarks = decodeBookmarks(prefs[Keys.BOOKMARKS_JSON]),
            favoriteAdhkarIds = prefs[Keys.FAVORITE_ADHKAR] ?: emptySet(),
            tasbeehCount = prefs[Keys.TASBEEH_COUNT] ?: 0,
            tasbeehTotalAllTime = prefs[Keys.TASBEEH_TOTAL] ?: 0,
            tasbeehTarget = prefs[Keys.TASBEEH_TARGET] ?: 33,
            selectedTasbeehIndex = prefs[Keys.TASBEEH_INDEX] ?: 0,
            lastSyncedEpochMillis = prefs[Keys.LAST_SYNC_EPOCH] ?: 0L,
            githubReleaseRepo = prefs[Keys.GITHUB_RELEASE_REPO] ?: "vexora0studio/Noorix_Download_App",
            dstOffsetHours = (prefs[Keys.DST_OFFSET_HOURS] ?: 0).coerceIn(-1, 1),
            nightComfortReader = prefs[Keys.NIGHT_COMFORT_READER] ?: false,
            readingPalette = readingPalette
        )
    }

    val signInNoteSeenFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.SIGN_IN_NOTE_SEEN] ?: false
    }

    suspend fun setSignInNoteSeen(seen: Boolean) {
        context.dataStore.edit { it[Keys.SIGN_IN_NOTE_SEEN] = seen }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit {
            it[Keys.DARK_THEME] = enabled
            it[Keys.THEME_MODE] = if (enabled) AppThemeMode.DARK.code else AppThemeMode.LIGHT.code
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit {
            it[Keys.THEME_MODE] = mode.code
            it[Keys.DARK_THEME] = (mode == AppThemeMode.DARK)
        }
    }

    suspend fun setArabicFontChoice(choice: ArabicFontChoice) {
        context.dataStore.edit { it[Keys.ARABIC_FONT_CHOICE] = choice.code }
    }

    suspend fun setReadingPalette(palette: ReadingPalette) {
        context.dataStore.edit { it[Keys.READING_PALETTE] = palette.code }
    }

    suspend fun setFontScaleMultiplier(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.45f) }
    }

    suspend fun setHighContrastEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun setReduceMotionEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REDUCE_MOTION] = enabled }
    }

    suspend fun setLargeButtonsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LARGE_BUTTONS] = enabled }
    }

    suspend fun setVisualEffectsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VISUAL_EFFECTS] = enabled }
    }

    suspend fun setEasyModeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.EASY_MODE] = enabled }
    }

    suspend fun setChildModeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CHILD_MODE] = enabled }
    }

    suspend fun setHomeSectionOrder(order: List<String>) {
        val cleaned = normalizeSectionOrder(order)
        context.dataStore.edit { it[Keys.HOME_SECTION_ORDER] = cleaned.joinToString(",") }
    }

    suspend fun toggleHomeSectionVisibility(sectionId: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.HIDDEN_HOME_SECTIONS] ?: emptySet()).toMutableSet()
            if (current.contains(sectionId)) current.remove(sectionId) else current.add(sectionId)
            prefs[Keys.HIDDEN_HOME_SECTIONS] = current
        }
    }

    suspend fun resetHomeCustomization() {
        context.dataStore.edit {
            it.remove(Keys.HOME_SECTION_ORDER)
            it.remove(Keys.HIDDEN_HOME_SECTIONS)
        }
    }

    suspend fun toggleFavoriteReciter(editionId: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITE_RECITERS] ?: emptySet()).toMutableSet()
            if (current.contains(editionId)) current.remove(editionId) else current.add(editionId)
            prefs[Keys.FAVORITE_RECITERS] = current
        }
    }

    suspend fun setLastAudioPlayback(surahNumber: Int, positionMs: Int) {
        context.dataStore.edit {
            it[Keys.LAST_AUDIO_SURAH] = surahNumber.coerceIn(1, 114)
            it[Keys.LAST_AUDIO_POSITION_MS] = positionMs.coerceAtLeast(0)
        }
    }

    suspend fun setLocation(
        useAuto: Boolean,
        cityId: String,
        label: String,
        latitude: Double,
        longitude: Double,
        methodId: Int? = null
    ) {
        context.dataStore.edit {
            it[Keys.USE_AUTO_LOCATION] = useAuto
            it[Keys.SELECTED_CITY_ID] = cityId
            it[Keys.CUSTOM_LOCATION_LABEL] = label
            it[Keys.LATITUDE] = latitude
            it[Keys.LONGITUDE] = longitude
            if (methodId != null) {
                it[Keys.CALC_METHOD] = methodId
            }
        }
    }

    suspend fun setCalculationMethod(methodId: Int) {
        context.dataStore.edit { it[Keys.CALC_METHOD] = methodId }
    }

    suspend fun setAsrSchool(schoolId: Int) {
        context.dataStore.edit { it[Keys.ASR_SCHOOL] = schoolId }
    }

    suspend fun setAdhanVoice(voiceId: String) {
        context.dataStore.edit { it[Keys.ADHAN_VOICE_ID] = voiceId }
    }

    suspend fun setAdhanVolume(volume: Float) {
        context.dataStore.edit { it[Keys.ADHAN_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun setAdhanMuted(muted: Boolean) {
        context.dataStore.edit { it[Keys.ADHAN_MUTED] = muted }
    }

    suspend fun setAdhanUnlocked(unlocked: Boolean) {
        context.dataStore.edit { it[Keys.ADHAN_UNLOCKED] = unlocked }
    }

    suspend fun setLastTriggeredPrayerKey(key: String) {
        context.dataStore.edit { it[Keys.LAST_TRIGGERED_PRAYER] = key }
    }

    suspend fun setPrayerAdhanEnabled(prayer: PrayerName, enabled: Boolean) {
        val key = when (prayer) {
            PrayerName.FAJR -> Keys.ADHAN_PRAYER_FAJR
            PrayerName.DHUHR -> Keys.ADHAN_PRAYER_DHUHR
            PrayerName.ASR -> Keys.ADHAN_PRAYER_ASR
            PrayerName.MAGHRIB -> Keys.ADHAN_PRAYER_MAGHRIB
            PrayerName.ISHA -> Keys.ADHAN_PRAYER_ISHA
            PrayerName.SUNRISE -> return
        }
        context.dataStore.edit { it[key] = enabled }
    }

    suspend fun setPrayerNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRAYER_NOTIFICATIONS] = enabled }
    }

    suspend fun setAdhkarRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ADHKAR_REMINDERS] = enabled }
    }

    suspend fun setQuranFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.QURAN_FONT_SIZE] = sizeSp.coerceIn(18f, 40f) }
    }

    suspend fun setReciter(reciterId: String) {
        context.dataStore.edit { it[Keys.RECITER_ID] = reciterId }
    }

    suspend fun setLastReadingPosition(surahNumber: Int, ayahNumber: Int) {
        context.dataStore.edit {
            it[Keys.LAST_SURAH] = surahNumber
            it[Keys.LAST_AYAH] = ayahNumber
        }
    }

    suspend fun toggleBookmark(bookmark: QuranBookmark) {
        context.dataStore.edit { prefs ->
            val current = decodeBookmarks(prefs[Keys.BOOKMARKS_JSON]).toMutableList()
            val existingIdx = current.indexOfFirst {
                it.surahNumber == bookmark.surahNumber && it.ayahNumber == bookmark.ayahNumber
            }
            if (existingIdx >= 0) {
                current.removeAt(existingIdx)
            } else {
                current.add(0, bookmark)
            }
            prefs[Keys.BOOKMARKS_JSON] = encodeBookmarks(current)
        }
    }

    suspend fun toggleFavoriteAdhkar(id: String) {
        context.dataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITE_ADHKAR] ?: emptySet()).toMutableSet()
            if (current.contains(id)) current.remove(id) else current.add(id)
            prefs[Keys.FAVORITE_ADHKAR] = current
        }
    }

    suspend fun updateTasbeeh(count: Int, totalAllTime: Int, target: Int, selectedIndex: Int) {
        context.dataStore.edit {
            it[Keys.TASBEEH_COUNT] = count
            it[Keys.TASBEEH_TOTAL] = totalAllTime
            it[Keys.TASBEEH_TARGET] = target
            it[Keys.TASBEEH_INDEX] = selectedIndex
        }
    }

    suspend fun setLastSyncedEpochMillis(epochMillis: Long) {
        context.dataStore.edit { it[Keys.LAST_SYNC_EPOCH] = epochMillis }
    }

    suspend fun setGithubReleaseRepo(repoSlug: String) {
        val cleaned = repoSlug.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .trim('/')
        if (cleaned.contains("/")) {
            context.dataStore.edit { it[Keys.GITHUB_RELEASE_REPO] = cleaned }
        }
    }

    suspend fun setDstOffsetHours(offsetHours: Int) {
        context.dataStore.edit { it[Keys.DST_OFFSET_HOURS] = offsetHours.coerceIn(-1, 1) }
    }

    suspend fun setNightComfortReader(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NIGHT_COMFORT_READER] = enabled }
    }

    private fun decodeSectionOrder(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return DEFAULT_HOME_SECTION_ORDER
        val parsed = raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        return normalizeSectionOrder(parsed)
    }

    private fun normalizeSectionOrder(order: List<String>): List<String> {
        val valid = order.filter { it in DEFAULT_HOME_SECTION_ORDER }.distinct()
        val missing = DEFAULT_HOME_SECTION_ORDER.filter { it !in valid }
        return valid + missing
    }

    private fun decodeBookmarks(raw: String?): List<QuranBookmark> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        QuranBookmark(
                            surahNumber = obj.getInt("surahNumber"),
                            ayahNumber = obj.getInt("ayahNumber"),
                            surahEnglishName = obj.getString("surahEnglishName"),
                            surahArabicName = obj.getString("surahArabicName"),
                            arabicSnippet = obj.getString("arabicSnippet")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeBookmarks(list: List<QuranBookmark>): String {
        val arr = JSONArray()
        list.forEach { b ->
            val obj = JSONObject()
            obj.put("surahNumber", b.surahNumber)
            obj.put("ayahNumber", b.ayahNumber)
            obj.put("surahEnglishName", b.surahEnglishName)
            obj.put("surahArabicName", b.surahArabicName)
            obj.put("arabicSnippet", b.arabicSnippet)
            arr.put(obj)
        }
        return arr.toString()
    }
}
