package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.ui.graphics.vector.ImageVector

enum class NoorixMainTab(
    val route: String,
    val titleAr: String,
    val titleEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(
        route = NoorixRoutes.HOME,
        titleAr = "الرئيسية",
        titleEn = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_home"
    ),
    WORSHIP(
        route = NoorixRoutes.WORSHIP,
        titleAr = "العبادة",
        titleEn = "Worship",
        selectedIcon = Icons.Filled.Mosque,
        unselectedIcon = Icons.Outlined.Mosque,
        testTag = "nav_tab_worship"
    ),
    LEARNING(
        route = NoorixRoutes.LEARNING,
        titleAr = "التعلم",
        titleEn = "Learning",
        selectedIcon = Icons.Filled.School,
        unselectedIcon = Icons.Outlined.School,
        testTag = "nav_tab_learning"
    ),
    NOORIX_AI(
        route = NoorixRoutes.NOORIX_AI,
        titleAr = "Noorix AI",
        titleEn = "Noorix AI",
        selectedIcon = Icons.Rounded.AutoAwesome,
        unselectedIcon = Icons.Rounded.AutoAwesome,
        testTag = "nav_tab_ai"
    ),
    SETTINGS(
        route = NoorixRoutes.SETTINGS,
        titleAr = "الإعدادات",
        titleEn = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_tab_settings"
    )
}

object NoorixRoutes {
    // 5 Primary Bottom Navigation Destinations
    const val HOME = "home"
    const val WORSHIP = "worship"
    const val LEARNING = "learning"
    const val NOORIX_AI = "noorix_ai"
    const val SETTINGS = "settings"

    // Worship Sub-Destinations
    const val PRAYERS = "prayers"
    const val ADHAN_SETTINGS = "adhan_settings"
    const val QIBLA = "qibla"
    const val QURAN = "quran"
    const val QURAN_AUDIO = "quran_audio"
    const val ADHKAR = "adhkar"
    const val ADHKAR_AFTER_PRAYER = "adhkar_after_prayer"
    const val TASBEEH = "tasbeeh"
    const val DAILY_TASKS = "daily_tasks"

    // Learning Sub-Destinations (each feature has its own dedicated route)
    const val LEARN_WUDU = "learn_wudu"
    const val LEARN_SALAH = "learn_salah"
    const val MEMORIZATION = "memorization"
    const val HIDE_WORDS = "hide_words"
    const val VOICE_RECITATION = "voice_recitation"
    const val QURAN_GAMES = "quran_games"

    // Home / Dashboard Sub-Destinations (v3.1)
    const val NOORIX_CENTER = "noorix_center"
    const val NOTIFICATIONS = "notifications"

    // Settings Sub-Destinations
    const val DOWNLOADS = "downloads"
    const val APP_UPDATES = "app_updates"
    const val SECURITY = "security_privacy"
    const val WHATS_NEW = "whats_new_v2"
    const val APK_DOWNLOAD = "apk_download"

    fun resolveActiveTab(route: String?): NoorixMainTab = when (route) {
        HOME, NOORIX_CENTER, NOTIFICATIONS, null -> NoorixMainTab.HOME
        WORSHIP, PRAYERS, ADHAN_SETTINGS, QIBLA, QURAN, QURAN_AUDIO,
        ADHKAR, ADHKAR_AFTER_PRAYER, TASBEEH, DAILY_TASKS -> NoorixMainTab.WORSHIP
        LEARNING, LEARN_WUDU, LEARN_SALAH, MEMORIZATION,
        HIDE_WORDS, VOICE_RECITATION, QURAN_GAMES -> NoorixMainTab.LEARNING
        NOORIX_AI -> NoorixMainTab.NOORIX_AI
        SETTINGS, DOWNLOADS, APP_UPDATES, SECURITY, WHATS_NEW, APK_DOWNLOAD -> NoorixMainTab.SETTINGS
        else -> NoorixMainTab.HOME
    }
}
