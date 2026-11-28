package com.example.updater

/**
 * Structured Release History & Version Management Registry for NOORIX (Vexora Studio).
 * Provides clear bilingual changelogs across versions inside App Updates & What's New.
 */
data class AppVersionReleaseNote(
    val versionName: String,
    val versionCode: Int,
    val releaseDate: String,
    val titleAr: String,
    val titleEn: String,
    val newFeaturesAr: List<String>,
    val newFeaturesEn: List<String>,
    val fixesAr: List<String>,
    val fixesEn: List<String>
)

object AppVersionRegistry {

    val releases: List<AppVersionReleaseNote> = listOf(
        AppVersionReleaseNote(
            versionName = "3.1",
            versionCode = 4,
            releaseDate = "2026-11-28",
            titleAr = "Noorix v3.1 — التحديث الذكي والمركز المتكامل",
            titleEn = "Noorix v3.1 — Smart AI & Unified Center Update",
            newFeaturesAr = listOf(
                "ترقية Noorix AI (Gemini 3.8 Flash): سياق محادثة متعدد الأدوار، إجابات مباشرة، وضع الطول (تلقائي/مختصر/مفصّل)، تحليل الصور، نسخ ومشاركة الإجابات، وميزة المحادثة الجديدة.",
                "إطلاق «مركز Noorix» الموحد لمتابعة ختم القرآن (%)، السلاسل اليومية، المفضلة، التحديات، والشارات.",
                "نظام متابعة قراءة القرآن وإحصائيات الختمة مع تسجيل السور المقروءة.",
                "أذكار يومية متجددة + إشعارات داخلية (In-App Notifications) وإشعارات تشجيعية للعبادات.",
                "ترقية الألعاب التعليمية إلى ٥ مستويات مع نظام النقاط والمكافآت والشارات والحفظ التلقائي وتحديات إسلامية جديدة.",
                "تنبيهات الأمان عند رصد أي نشاط غير طبيعي وسجل واضح لإدارة الإصدارات."
            ),
            newFeaturesEn = listOf(
                "Upgraded Noorix AI (Gemini 3.8 Flash): multi-turn chat context, direct answers, response length selector, photo vision analysis, copy/share actions, and New Chat sessions.",
                "Unified Noorix Center tracking Quran Khatmah %, daily streaks, saved favorites, challenges, and badges.",
                "Quran reading tracker & Khatmah completion statistics across all 114 Surahs.",
                "Renewed daily Adhkar highlights, internal in-app notifications center, and encouraging worship reminders.",
                "Educational games expanded to 5 progressive levels, XP/rewards, achievement badges, auto-save, and new Islamic challenges.",
                "Abnormal security activity alert logging and structured version management changelog."
            ),
            fixesAr = listOf(
                "معالجة تشغيل الأذان والمهام بعد إعادة التشغيل بأمان (BootCompletedReceiver).",
                "تحسين سلاسة الانتقالات بين الشاشات والتجاوب على الهواتف والأجهزة اللوحية."
            ),
            fixesEn = listOf(
                "Hardened BootCompletedReceiver async handling across background restarts.",
                "Refined screen transition animations and responsive tablet/phone layouts."
            )
        ),
        AppVersionReleaseNote(
            versionName = "3.0",
            versionCode = 3,
            releaseDate = "2026-11-28",
            titleAr = "Noorix v3.0 — نظام التحديث الرسمي من داخل التطبيق",
            titleEn = "Noorix v3.0 — Official In-App Updater",
            newFeaturesAr = listOf(
                "التحقق المباشر من إصدارات Vexora Studio عبر GitHub Releases API.",
                "تحميل ملف APK داخل التطبيق مع نسبة التقدم والسرعة والإلغاء وإعادة المحاولة.",
                "التحقق من توقيع Vexora Studio ومعرّف الحزمة قبل فتح مثبّت أندرويد الرسمي."
            ),
            newFeaturesEn = listOf(
                "Direct release checking via official GitHub Releases API.",
                "Streaming in-app APK download with progress, speed, cancel, and retry.",
                "Pre-install package ID, version downgrade, and signing certificate verification."
            ),
            fixesAr = listOf(
                "منع تعارض الإشعارات المجدولة عند غياب الإنترنت."
            ),
            fixesEn = listOf(
                "Improved offline resilience for update checks and alarm rescheduling."
            )
        ),
        AppVersionReleaseNote(
            versionName = "2.0",
            versionCode = 2,
            releaseDate = "2026-11-27",
            titleAr = "Noorix v2.0 — التنظيم الشامل والمساعد الذكي",
            titleEn = "Noorix v2.0 — App Organization & Islamic AI",
            newFeaturesAr = listOf(
                "شريط تنقل سفلي منظم في ٥ أقسام رئيسية (الرئيسية، العبادة، التعلم، Noorix AI، الإعدادات).",
                "شاشات مخصصة لتعليم الوضوء والصلاة وحفظ القرآن وإخفاء الكلمات والتسميع الصوتي والألعاب.",
                "نظام المهام الإسلامية اليومية والتحليلات الأسبوعية والشهرية."
            ),
            newFeaturesEn = listOf(
                "Structured 5-tab navigation (Home, Worship, Learning, Noorix AI, Settings).",
                "Dedicated screens for Wudu, Salah, Quran Memorization, Hide Words, Voice Recitation, and Games.",
                "Daily Islamic tasks checklist with weekly/monthly analytics."
            ),
            fixesAr = listOf(
                "تثبيت حفظ البيانات أوفلاين وتقليل حجم حزم التخزين."
            ),
            fixesEn = listOf(
                "Stabilized offline Surah caching and storage summaries."
            )
        )
    )
}
