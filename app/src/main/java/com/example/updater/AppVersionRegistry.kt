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
            versionName = "7.0",
            versionCode = 9,
            releaseDate = "2026-12-11",
            titleAr = "Noorix v7.0 — النسخة الخضراء الشاملة | القرآن برو | السحابة",
            titleEn = "Noorix v7.0 — Green Edition | Quran Pro | Cloud Sync",
            newFeaturesAr = listOf(
                "هوية بصرية إسلامية خضراء متكاملة (الأخضر الغابي والزمردي والكريمي والذهبي الهادئ) مع أوضاع فاتح/داكن/تلقائي.",
                "استوديو الخطوط وإمكانية الوصول: خطوط Cairo وAmiri وTajawal، تكبير الخط، التباين العالي، تقليل الحركة، والأزرار الكبيرة.",
                "تجربة استخدام مرنة: الوضع السهل لكبار السن، وضع الأطفال الآمن، وترتيب وإخفاء أقسام الصفحة الرئيسية.",
                "القرآن برو ماكس: تصفية الأجزاء الـ ٣٠، التفسير الموثق داخل القارئ، ١٢ قارئاً مع المفضلة، شريط التقديم وسرعة التلاوة، وطابور المراجعة الذكي.",
                "تجربة رمضان المبارك (قريباً) مع تحكم الإدارة في الإظهار والرسائل السحابية.",
                "ترقية Noorix AI V7 بنموذج Gemini 4 Hydrogen وحفظ المحادثات في السحابة، ومزامنة شاملة لبياناتك مع مؤشر الحالة المباشر."
            ),
            newFeaturesEn = listOf(
                "Complete Green Islamic Palette (Forest, Emerald, Cream & Antique Gold) with Light, Dark, and Auto theme modes.",
                "Typography & Accessibility Studio: Cairo, Amiri & Tajawal Arabic fonts, dynamic font scale, high contrast, reduce motion, and large buttons.",
                "Flexible UX Modes: Easy Mode for simplicity, Family-safe Child Mode, and customizable Home screen section ordering & visibility.",
                "Quran Pro Max: 30 Juz filter, in-reader verified Tafsir inspector, 12 reciters with favorites, audio seekbar & speed control, and Smart Spaced Revision Queue.",
                "Ramadan Mubarak Experience (Coming Soon) with live Admin remote visibility toggles and custom bilingual banners.",
                "Noorix AI V7 powered by Gemini 4 Hydrogen, Cloud Saved Conversations, study quizzes, and live Cloud Sync status tracking."
            ),
            fixesAr = listOf(
                "مزامنة فئات الحالة السبع بسلاسة عبر Cloud Firestore وتصحيح حالة اعتماد منشورات المجتمع في لوحة الإدارة."
            ),
            fixesEn = listOf(
                "Streamlined multi-slice Firestore Cloud Sync and aligned admin community moderation approval statuses with Firestore security rules."
            )
        ),
        AppVersionReleaseNote(
            versionName = "6.2",
            versionCode = 8,
            releaseDate = "2026-12-10",
            titleAr = "Noorix v6.2 — منبه الفجر الذكي (Fajr Alarm Pro)",
            titleEn = "Noorix v6.2 — Smart Fajr Alarm Pro",
            newFeaturesAr = listOf(
                "منبه فجر ذكي اختياري مرتبط آلياً بموعد أذان الفجر الحقيقي حسب موقعك وطريقة الحساب والتوقيت الصيفي مع تحديث يومي تلقائي.",
                "٩ أوضاع مرنة للتنبيه: قبل الفجر بـ ٥ أو ١٠ أو ١٥ أو ٢٠ أو ٣٠ أو ٤٥ دقيقة أو ساعة، أو عند أذان الفجر مباشرة، أو بتحديد وقت يدوي.",
                "مكتبة أصوات منبه مستقلة تماماً عن صوت الأذان العام: أذان الفجر لمؤذنين متعددين، أصوات إسلامية هادئة (الحجاز والنهاوند)، تنبيهات بسيطة، واختيار ملف صوتي من الهاتف مع المعاينة والتحكم في الصوت والاهتزاز.",
                "شاشة استيقاظ ليلية مريحة للعين وفوق شاشة القفل مع ساعة رقمية واضحة، توقيت الفجر، إيقاف المنبه، وغفوة قابلة للتخصيص (٥/١٠/١٥ دقيقة أو مخصص).",
                "دعم منبهات متعددة وتكرار مرن (يومياً، أيام الأسبوع، الجمعة فقط، أو أيام محددة) مع فحص ذكي لصحة المنبه من ٧ نقاط."
            ),
            newFeaturesEn = listOf(
                "Optional Smart Fajr Alarm dynamically linked to your real astronomical Fajr Adhan time, location, calculation method, Asr school, and DST offset with daily automatic rescheduling.",
                "9 flexible wake-up timing options: 5, 10, 15, 20, 30, 45, or 60 min before Fajr, At Fajr Adhan, or Manual Time.",
                "Dedicated Alarm Sound Library isolated from regular Adhan playback: Fajr Adhan voices, peaceful offline Hijaz & Nahawand tones, simple chimes, and local device audio picker with preview & volume control.",
                "Night-friendly Lock-Screen Fajr Wake-Up Activity displaying dawn prayer mat imagery, live digital clock, Fajr Adhan time, Stop button, and selectable Snooze presets or custom minutes.",
                "Multiple Fajr alarm profiles, recurring weekday rules, background AlarmManager scheduling, stale-alarm deduplication, and 7-point OS diagnostics."
            ),
            fixesAr = listOf(
                "ضمان إيقاف المنبه عند ضغط الإيقاف دون تكرار لا نهائي لنفس اليوم، وإلغاء المواعيد القديمة فور تغيّر وقت الفجر أو الموقع أو المنطقة الزمنية."
            ),
            fixesEn = listOf(
                "Guaranteed same-day duplicate prevention after dismissal and automatic cancellation of stale triggers whenever Fajr calculation inputs or timezones change."
            )
        ),
        AppVersionReleaseNote(
            versionName = "5.0",
            versionCode = 7,
            releaseDate = "2026-12-10",
            titleAr = "Noorix v5.0 — مدرب القرآن والحفظ بالذكاء الاصطناعي",
            titleEn = "Noorix v5.0 — AI Quran Recitation & Memorization Coach",
            newFeaturesAr = listOf(
                "تتبع حي للتلاوة بالعربية الفصحى (ar-SA) مع التعرّف التلقائي على السورة والآية وتلوين كل كلمة: أخضر للصحيح، أزرق للحالي، أحمر للخطأ المؤكد، وبرتقالي للكلمات غير المؤكدة.",
                "وضع الحفظ الذكي: إخفاء نسبة مخصصة من الكلمات (٢٥٪/٥٠٪/٧٥٪/١٠٠٪) أو الآيات كاملة أو باللمس، وكشف الكلمات تلقائياً بمجرد نطقها الصحيح مع تلميح الحرف الأول وكشف الكلمة/الآية التالية.",
                "نظام اختبارات الحفظ الشامل (٧ أنماط: آية عشوائية، سورة كاملة، جزء، مراجعة يومية، المحفوظ السابق، أكمل من هنا، ونطاق مخصص) مع تقارير مفصلة.",
                "البحث الصوتي في القرآن للانتقال الفوري إلى السورة والآية الصحيحة داخل المصحف أو المدرب.",
                "لوحة أهداف الحفظ والإحصائيات والكلمات المتكرر نسيانها وسجل الأخطاء القابل للمراجعة والتدريب المستهدف.",
                "وحدة تعليم التجويد الإرشادي المنفصلة مع الاستماع للقارئ وشرح Gemini التعليمي بموافقة صريحة، وتطوير قارئ المصحف بإخفاء الكلمات المضمن وتكرار نطاق الآيات."
            ),
            newFeaturesEn = listOf(
                "Live Arabic Quran recitation tracking (ar-SA) with automatic Surah/Ayah detection and confidence-aware word highlighting (Green correct, Blue active, Red confirmed mistake, Orange uncertain).",
                "Smart Memorization Mode with customizable hiding % presets, full-Ayah hiding, tap-to-hide, first-letter hints, reveal next word/Ayah, and automatic spoken-match revealing.",
                "All 7 Memorization Examination modes (Random Ayah, Full Surah, Juz, Daily Revision, Previous Hifz, Random Continuation, Custom Range) with post-test accuracy reports.",
                "Voice Quran Search matching spoken or typed Arabic phrases across loaded 114 Surahs and jumping directly to Reader or Coach.",
                "Smart Goals & Analytics dashboard tracking memorized Ayahs, completed Surahs/Juz, active streaks, frequently forgotten words, Mistake History replay/practice, and opt-in Gemini revision plans.",
                "Separate Educational Tajweed Coach module + upgraded Quran Reader with inline word-hiding toggle and custom Ayah range/repeat looping."
            ),
            fixesAr = listOf(
                "منع الإبلاغ الكاذب باللون الأحمر عند انخفاض ثقة التعرف الصوتي، وحفظ بيانات v5.0 بشكل ذري مع صيغة محمية متوافقة مع بيانات v2/v3/v4."
            ),
            fixesEn = listOf(
                "Suppressed false red errors on low-confidence partial speech recognition hypotheses and added atomic schema-versioned V5 persistence preserving V2/V3/V4 stores."
            )
        ),
        AppVersionReleaseNote(
            versionName = "4.1",
            versionCode = 6,
            releaseDate = "2026-12-03",
            titleAr = "Noorix v4.1 — PRAYER PRO MAX (الأذان الذكي والتشخيص)",
            titleEn = "Noorix v4.1 — PRAYER PRO MAX (Pro Adhan Engine & Diagnostics)",
            newFeaturesAr = listOf(
                "محرك الأذان المتقدم عبر خدمة خلفية مخصصة (Foreground Service) مع إدارة التركيز الصوتي (Audio Focus) ومنع تداخل الأصوات والمكالمات.",
                "وضع الأذان الكامل أو التنبيه القصير (Short Alert) أوفلاين بالكامل دون انتظار تحميل لحظة الصلاة، مع نغمة تنبيه مدمجة.",
                "شاشة الصلاة الاختيارية «NOORIX PRAYER MODE» بصور سجادات صلاة واقعية عالية الجودة ومؤقت إغلاق تلقائي وتحكم لكل صلاة.",
                "تنبيهات ما قبل الصلاة (5، 10، 15، 30 دقيقة) وتخصيص كل صلاة على حدة مع احترام التوقيت الصيفي وإعادة الجدولة بعد إعادة التشغيل.",
                "مركز تشخيص «NOORIX PRAYER HEALTH» لفحص الصوت والإشعارات والمنبهات الدقيقة والبطارية (بما فيها هواتف Infinix/XOS وأندرويد 12-16).",
                "ترقية مركز الإشعارات الداخلي بالفلاتر وحذف كل إشعار والتحديث التلقائي من المنبهات الخلفية."
            ),
            newFeaturesEn = listOf(
                "Pro Adhan Audio Engine running in a dedicated mediaPlayback Foreground Service with Audio Focus, call interruption handling, and duplicate prevention.",
                "Full Adhan vs. Short Alert modes guaranteed offline without downloading at prayer time, backed by cached Muezzin voices and a built-in chime fallback.",
                "Optional NOORIX PRAYER MODE screen with realistic woven prayer rug artwork, live clock, selectable auto-dismiss duration, and per-prayer toggles.",
                "Customizable pre-prayer reminders (5, 10, 15, 30 min) per Salah, midnight solar rescheduling, and full Boot/Timezone/DST support.",
                "NOORIX PRAYER HEALTH diagnostic suite verifying alarms, channels, notifications, offline audio, and battery optimization guidance.",
                "Upgraded In-App Notification Center with category filters, single-item delete, clear-all confirmation, and automatic background delivery sync."
            ),
            fixesAr = listOf(
                "إصلاح توقف صوت الأذان في الخلفية عند إغلاق البث، وربط الإشعارات الداخلية بتخزين ذري متزامن مع الخلفية.",
                "فصل قنوات الإشعارات لمنع تعارض صوت النظام مع صوت المؤذن، وتصحيح تطبيق فارق التوقيت الصيفي (DST) عند إعادة التشغيل."
            ),
            fixesEn = listOf(
                "Fixed background Adhan cut-offs caused by async MediaPlayer finishing outside ForegroundService.",
                "Fixed background-to-in-app notification sync, channel sound collision, DST offset in BootCompletedReceiver, and midnight schedule rollover."
            )
        ),
        AppVersionReleaseNote(
            versionName = "4.0",
            versionCode = 5,
            releaseDate = "2026-11-28",
            titleAr = "Noorix v4.0 — المنظومة الإسلامية الرقمية الشاملة",
            titleEn = "Noorix v4.0 — Ultimate Islamic Digital Ecosystem",
            newFeaturesAr = listOf(
                "ترقية Noorix AI v4.0 (Gemini 3.8 Flash & 3.5 Flash-Lite): البحث في الرسائل، إعادة تسمية الجلسات، إحصائيات الأداء وزمن الاستجابة الفعلي، وبطاقات الآيات.",
                "مركز الحديث والسنّة النبوية عبر الكتب الستة الموثقة + المكتبة الإسلامية وأكاديمية نوريكس التفاعلية بالشهادات التعليمية.",
                "مركز رمضان والمناسبات الهجرية (العد التنازلي وليلة القدر والأيام البيض وصيام الإثنين والخميس) وحاسبة الزكاة وسجل الصدقات.",
                "توسيع القرآن والأذكار والصلاة: وضع القراءة الليلية المريح للعين، أذكار السفر والطعام والمسجد، متتبع الصلوات الخمس وتعديل التوقيت الصيفي (DST).",
                "ألعاب تعليمية موسعة إلى ١٠ تحديات × ٥ مستويات (الأنبياء، السيرة، الحديث، تحدي الأطفال).",
                "لوحة الحياة الإسلامية، مجتمع نوريكس اختيارياً عبر Google Sign-In، الملف الشخصي ومزامنة السحابة، الإشعارات الذكية بوضع عدم الإزعاج، ولوحة الإدارة V4."
            ),
            newFeaturesEn = listOf(
                "Noorix AI v4.0 (Gemini 3.8 Flash & 3.5 Flash-Lite): in-chat search, session rename, real latency telemetry, and formatted verse cards.",
                "Verified Hadith & Sunnah Center across all Six Books (Al-Kutub as-Sittah) + Islamic Library & Interactive Noorix Academy with educational certificates.",
                "Ramadan & Hijri Events hub (live countdowns, Laylat al-Qadr, White Days, Sunnah fasting) + Zakat Calculator & private Sadaqah log.",
                "Holy Quran Night Comfort reader mode, expanded Adhkar (Travel, Food, Prayer/Mosque, Comprehensive), 5-Prayer Check-in & DST +/-1h offset.",
                "Educational Games expanded to 10 modes × 5 levels (Prophets, Seerah, Hadith, Kids Challenge).",
                "Daily Islamic Life Dashboard, optional Google-signed Community, Personal Cloud Profile & JSON Backup, Smart DND Notifications & Server-RBAC Admin Panel V4."
            ),
            fixesAr = listOf(
                "توحيد تدفقات المزامنة السحابية عبر Firebase Firestore بقواعد تحقق صارمة.",
                "تعزيز سرعة الأداء والتوافق الكامل مع الشاشات الصغيرة واللوحية."
            ),
            fixesEn = listOf(
                "Hardened zero-trust Firestore Cloud Sync & Community security rules.",
                "Polished responsive Sky Blue & Calm Gold UI across compact phones and tablets."
            )
        ),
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
