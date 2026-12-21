package com.example.data.repository

import com.example.data.model.AdhanVoice
import com.example.data.model.AdhkarCategory
import com.example.data.model.CalcMethod
import com.example.data.model.CityPreset
import com.example.data.model.DhikrItem
import com.example.data.model.IslamicReminder
import com.example.data.model.PrayerName
import com.example.data.model.QuranReciter
import com.example.data.model.RakaaInfo
import com.example.data.model.SalahPostureType
import com.example.data.model.SalahStep
import com.example.data.model.WuduIllustrationType
import com.example.data.model.WuduStep

object IslamicContentProvider {

    val cityPresets = listOf(
        CityPreset("makkah", "Makkah", "مكة المكرمة", "Saudi Arabia", "السعودية", 21.4225, 39.8262, 4),
        CityPreset("madinah", "Madinah", "المدينة المنورة", "Saudi Arabia", "السعودية", 24.4672, 39.6112, 4),
        CityPreset("cairo", "Cairo", "القاهرة", "Egypt", "مصر", 30.0444, 31.2357, 5),
        CityPreset("alexandria", "Alexandria", "الإسكندرية", "Egypt", "مصر", 31.2001, 29.9187, 5),
        CityPreset("giza", "Giza", "الجيزة", "Egypt", "مصر", 30.0131, 31.2089, 5),
        CityPreset("riyadh", "Riyadh", "الرياض", "Saudi Arabia", "السعودية", 24.7136, 46.6753, 4),
        CityPreset("dubai", "Dubai", "دبي", "UAE", "الإمارات", 25.2048, 55.2708, 8),
        CityPreset("amman", "Amman", "عمّان", "Jordan", "الأردن", 31.9454, 35.9284, 5),
        CityPreset("istanbul", "Istanbul", "إسطنبول", "Turkey", "تركيا", 41.0082, 28.9784, 13),
        CityPreset("jakarta", "Jakarta", "جاكرتا", "Indonesia", "إندونيسيا", -6.2088, 106.8456, 20),
        CityPreset("kuala_lumpur", "Kuala Lumpur", "كوالالمبور", "Malaysia", "ماليزيا", 3.1390, 101.6869, 17),
        CityPreset("karachi", "Karachi", "كراتشي", "Pakistan", "باكستان", 24.8607, 67.0011, 1),
        CityPreset("london", "London", "لندن", "United Kingdom", "المملكة المتحدة", 51.5074, -0.1278, 3),
        CityPreset("paris", "Paris", "باريس", "France", "فرنسا", 48.8566, 2.3522, 12),
        CityPreset("new_york", "New York", "نيويورك", "USA", "الولايات المتحدة", 40.7128, -74.0060, 2),
        CityPreset("toronto", "Toronto", "تورونتو", "Canada", "كندا", 43.6532, -79.3832, 2),
        CityPreset("casablanca", "Casablanca", "الدار البيضاء", "Morocco", "المغرب", 33.5731, -7.5898, 21),
        CityPreset("lagos", "Lagos", "لاغوس", "Nigeria", "نيجيريا", 6.5244, 3.3792, 5)
    )

    val calculationMethods = listOf(
        CalcMethod(4, "Umm Al-Qura University, Makkah", "جامعة أم القرى - مكة"),
        CalcMethod(5, "Egyptian General Authority of Survey", "الهيئة المصرية العامة للمساحة"),
        CalcMethod(3, "Muslim World League", "رابطة العالم الإسلامي"),
        CalcMethod(2, "ISNA (North America)", "الجمعية الإسلامية لأمريكا الشمالية"),
        CalcMethod(1, "University of Islamic Sciences, Karachi", "جامعة العلوم الإسلامية - كراتشي"),
        CalcMethod(13, "Diyanet İşleri Başkanlığı, Turkey", "رئاسة الشؤون الدينية - تركيا"),
        CalcMethod(8, "Gulf Region", "منطقة الخليج"),
        CalcMethod(12, "UOIF (France)", "اتحاد المنظمات الإسلامية - فرنسا")
    )

    val adhanVoices = listOf(
        AdhanVoice(
            id = "makkah",
            nameEn = "Masjid Al-Haram (Makkah)",
            nameAr = "أذان المسجد الحرام - مكة",
            originEn = "Sheikh Ali Ahmed Mulla",
            originAr = "الشيخ علي أحمد ملا",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan1.mp3"
        ),
        AdhanVoice(
            id = "madinah",
            nameEn = "Al-Masjid Al-Nabawi (Madinah)",
            nameAr = "أذان المسجد النبوي - المدينة",
            originEn = "Madinah Traditional Call",
            originAr = "أذان المسجد النبوي الشريف",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan2.mp3"
        ),
        AdhanVoice(
            id = "alafasy",
            nameEn = "Mishary Rashid Alafasy",
            nameAr = "مشاري راشد العفاسي",
            originEn = "Kuwait",
            originAr = "الكويت",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan3.mp3"
        ),
        AdhanVoice(
            id = "aqsa",
            nameEn = "Al-Aqsa Mosque Call",
            nameAr = "أذان المسجد الأقصى",
            originEn = "Jerusalem",
            originAr = "القدس الشريف",
            audioUrl = "https://www.islamcan.com/audio/adhan/azan4.mp3"
        )
    )

    val quranReciters = listOf(
        QuranReciter(
            editionId = "ar.alafasy",
            nameEn = "Mishary Rashid Alafasy",
            nameAr = "مشاري راشد العفاسي",
            styleEn = "Murattal",
            styleAr = "مرتل",
            countryEn = "Kuwait",
            countryAr = "الكويت",
            ayahCdnBaseUrl = "https://cdn.islamic.network/quran/audio/128/ar.alafasy"
        ),
        QuranReciter(
            editionId = "ar.abdulbasitmurattal",
            nameEn = "Abdul Basit (Murattal)",
            nameAr = "عبد الباسط عبد الصمد",
            styleEn = "Murattal",
            styleAr = "مرتل",
            countryEn = "Egypt",
            countryAr = "مصر",
            ayahCdnBaseUrl = "https://everyayah.com/data/Abdul_Basit_Murattal_192kbps",
            everyayahDir = "Abdul_Basit_Murattal_192kbps"
        ),
        QuranReciter(
            editionId = "ar.husary",
            nameEn = "Mahmoud Khalil Al-Husary",
            nameAr = "محمود خليل الحصري",
            styleEn = "Murattal • Tajweed",
            styleAr = "مرتل • تعليمي",
            countryEn = "Egypt",
            countryAr = "مصر",
            ayahCdnBaseUrl = "https://cdn.islamic.network/quran/audio/128/ar.husary"
        ),
        QuranReciter(
            editionId = "ar.minshawi",
            nameEn = "Mohamed Siddiq El-Minshawi",
            nameAr = "محمد صديق المنشاوي",
            styleEn = "Murattal",
            styleAr = "مرتل خاشع",
            countryEn = "Egypt",
            countryAr = "مصر",
            ayahCdnBaseUrl = "https://cdn.islamic.network/quran/audio/128/ar.minshawi"
        ),
        QuranReciter(
            editionId = "ar.mahermuaiqly",
            nameEn = "Maher Al Muaiqly",
            nameAr = "ماهر المعيقلي",
            styleEn = "Haramain • Murattal",
            styleAr = "إمام الحرم • مرتل",
            countryEn = "Saudi Arabia",
            countryAr = "السعودية",
            ayahCdnBaseUrl = "https://cdn.islamic.network/quran/audio/128/ar.mahermuaiqly"
        ),
        QuranReciter(
            editionId = "ar.yasseraldossari",
            nameEn = "Yasser Al-Dosari",
            nameAr = "ياسر الدوسري",
            styleEn = "Haramain • Hadr",
            styleAr = "إمام الحرم • خاشع",
            countryEn = "Saudi Arabia",
            countryAr = "السعودية",
            ayahCdnBaseUrl = "https://everyayah.com/data/Yasser_Ad-Dussary_128kbps",
            everyayahDir = "Yasser_Ad-Dussary_128kbps"
        ),
        QuranReciter(
            editionId = "ar.abdurrahmaansudais",
            nameEn = "Abdulrahman Al-Sudais",
            nameAr = "عبد الرحمن السديس",
            styleEn = "Haramain",
            styleAr = "إمام الحرم المكي",
            countryEn = "Saudi Arabia",
            countryAr = "السعودية",
            ayahCdnBaseUrl = "https://everyayah.com/data/Abdurrahmaan_As-Sudais_192kbps",
            everyayahDir = "Abdurrahmaan_As-Sudais_192kbps"
        ),
        QuranReciter(
            editionId = "ar.saoodshuraym",
            nameEn = "Saud Al-Shuraim",
            nameAr = "سعود الشريم",
            styleEn = "Haramain • Crisp",
            styleAr = "الحرم المكي • متقن",
            countryEn = "Saudi Arabia",
            countryAr = "السعودية",
            ayahCdnBaseUrl = "https://everyayah.com/data/Saood_ash-Shuraym_128kbps",
            everyayahDir = "Saood_ash-Shuraym_128kbps"
        ),
        QuranReciter(
            editionId = "ar.faresabbad",
            nameEn = "Fares Abbad",
            nameAr = "فارس عباد",
            styleEn = "Calm Murattal",
            styleAr = "تلاوة هادئة",
            countryEn = "Yemen",
            countryAr = "اليمن",
            ayahCdnBaseUrl = "https://everyayah.com/data/Fares_Abbad_64kbps",
            everyayahDir = "Fares_Abbad_64kbps"
        ),
        QuranReciter(
            editionId = "ar.hazzaalbalushi",
            nameEn = "Hazaa Al-Balushi",
            nameAr = "هزاع البلوشي",
            styleEn = "Melodic Surah",
            styleAr = "ترتيل عذب",
            countryEn = "Oman",
            countryAr = "عُمان",
            ayahCdnBaseUrl = "",
            surahMp3Template = "https://server11.mp3quran.net/hazza/{SSS}.mp3"
        ),
        QuranReciter(
            editionId = "ar.ahmedajamy",
            nameEn = "Ahmed ibn Ali Al-Ajmi",
            nameAr = "أحمد بن علي العجمي",
            styleEn = "Murattal",
            styleAr = "مرتل مؤثر",
            countryEn = "Saudi Arabia",
            countryAr = "السعودية",
            ayahCdnBaseUrl = "https://cdn.islamic.network/quran/audio/128/ar.ahmedajamy"
        ),
        QuranReciter(
            editionId = "ar.idrisabkar",
            nameEn = "Idris Abkar",
            nameAr = "إدريس أبكر",
            styleEn = "Reverent Surah",
            styleAr = "تلاوة خاشعة",
            countryEn = "Saudi Arabia",
            countryAr = "السعودية",
            ayahCdnBaseUrl = "",
            surahMp3Template = "https://server6.mp3quran.net/abkar/{SSS}.mp3"
        ),
        QuranReciter(
            editionId = "ar.hudhaify",
            nameEn = "Ali Al-Hudhaify",
            nameAr = "علي الحذيفي",
            styleEn = "Murattal",
            styleAr = "مرتل",
            countryEn = "Saudi Arabia",
            countryAr = "السعودية",
            ayahCdnBaseUrl = "https://cdn.islamic.network/quran/audio/128/ar.hudhaify",
            everyayahDir = "Hudhaify_128kbps"
        ),
        QuranReciter(
            editionId = "ar.shaatree",
            nameEn = "Abu Bakr Ash-Shaatree",
            nameAr = "أبو بكر الشاطري",
            styleEn = "Murattal",
            styleAr = "مرتل",
            countryEn = "Saudi Arabia",
            countryAr = "السعودية",
            ayahCdnBaseUrl = "https://cdn.islamic.network/quran/audio/128/ar.shaatree",
            everyayahDir = "Abu_Bakr_Ash-Shaatree_128kbps"
        ),
        QuranReciter(
            editionId = "ar.muhammadayyoub",
            nameEn = "Muhammad Ayyoub",
            nameAr = "محمد أيوب",
            styleEn = "Murattal",
            styleAr = "مرتل",
            countryEn = "Saudi Arabia",
            countryAr = "السعودية",
            ayahCdnBaseUrl = "https://cdn.islamic.network/quran/audio/128/ar.muhammadayyoub",
            everyayahDir = "Muhammad_Ayyoub_128kbps"
        ),
        QuranReciter(
            editionId = "ar.muhammadjibreel",
            nameEn = "Muhammad Jibreel",
            nameAr = "محمد جبريل",
            styleEn = "Murattal",
            styleAr = "مرتل",
            countryEn = "Egypt",
            countryAr = "مصر",
            ayahCdnBaseUrl = "https://cdn.islamic.network/quran/audio/128/ar.muhammadjibreel"
        ),
        QuranReciter(
            editionId = "ar.nasseralqatami",
            nameEn = "Nasser Al-Qatami",
            nameAr = "ناصر القطامي",
            styleEn = "Murattal",
            styleAr = "مرتل",
            countryEn = "Saudi Arabia",
            countryAr = "السعودية",
            ayahCdnBaseUrl = "https://everyayah.com/data/Nasser_Alqatami_128kbps",
            everyayahDir = "Nasser_Alqatami_128kbps"
        ),
        QuranReciter(
            editionId = "ar.yasersalamah",
            nameEn = "Yaser Salamah",
            nameAr = "ياسر سلامة",
            styleEn = "Murattal",
            styleAr = "مرتل",
            countryEn = "Egypt",
            countryAr = "مصر",
            ayahCdnBaseUrl = "https://everyayah.com/data/Yaser_Salamah_128kbps",
            everyayahDir = "Yaser_Salamah_128kbps"
        ),
        QuranReciter(
            editionId = "ar.muhammadaltablaway",
            nameEn = "Mohammad Al-Tablaway",
            nameAr = "محمد الطبلاوي",
            styleEn = "Murattal",
            styleAr = "مرتل",
            countryEn = "Egypt",
            countryAr = "مصر",
            ayahCdnBaseUrl = "https://everyayah.com/data/Mohammad_al_Tablaway_128kbps",
            everyayahDir = "Mohammad_al_Tablaway_128kbps"
        ),
        QuranReciter(
            editionId = "ar.abdullaahjuhaynee",
            nameEn = "Abdullah Al-Juhaynee",
            nameAr = "عبد الله عواد الجهني",
            styleEn = "Murattal",
            styleAr = "مرتل",
            countryEn = "Saudi Arabia",
            countryAr = "السعودية",
            ayahCdnBaseUrl = "https://everyayah.com/data/Abdullaah_3awwaad_Al-Juhaynee_128kbps",
            everyayahDir = "Abdullaah_3awwaad_Al-Juhaynee_128kbps"
        ),
        QuranReciter(
            editionId = "ar.muhsinalqasim",
            nameEn = "Muhsin Al-Qasim",
            nameAr = "محسن القاسم",
            styleEn = "Murattal",
            styleAr = "مرتل",
            countryEn = "Saudi Arabia",
            countryAr = "السعودية",
            ayahCdnBaseUrl = "https://everyayah.com/data/Muhsin_Al_Qasim_192kbps",
            everyayahDir = "Muhsin_Al_Qasim_192kbps"
        )
    )

    val wuduSteps = listOf(
        WuduStep(
            stepNumber = 1,
            titleEn = "Intention (Niyyah) & Bismillah",
            titleAr = "النية والتسمية",
            descriptionEn = "Make a sincere intention in your heart to perform Wudu for purity and prayer, then say Bismillah.",
            descriptionAr = "انوِ في قلبك الوضوء للطهارة والصلاة، ثم قل: بسم الله.",
            arabicPhrase = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            transliteration = "Bismillāh (In the name of Allah)",
            repeatCountEn = "1 time",
            repeatCountAr = "مرة واحدة",
            illustration = WuduIllustrationType.INTENTION,
            isObligatory = true
        ),
        WuduStep(
            stepNumber = 2,
            titleEn = "Wash Both Hands",
            titleAr = "غسل اليدين إلى الرسغين",
            descriptionEn = "Wash both hands thoroughly up to the wrists, rubbing between the fingers three times, starting with the right hand.",
            descriptionAr = "اغسل يديك جيداً إلى الرسغين ثلاث مرات، مع تخليل ما بين الأصابع والبدء باليمنى.",
            arabicPhrase = "غَسْلُ الْكَفَّيْنِ ثَلَاثًا",
            transliteration = "Start with the right hand",
            repeatCountEn = "3 times",
            repeatCountAr = "٣ مرات",
            illustration = WuduIllustrationType.HANDS,
            isObligatory = false
        ),
        WuduStep(
            stepNumber = 3,
            titleEn = "Rinse the Mouth (Madmadah)",
            titleAr = "المضمضة",
            descriptionEn = "Take water into your right hand, swirl it thoroughly around your mouth, and spit it out three times.",
            descriptionAr = "خذ ماءً بكفك اليمنى، وحرّكه جيداً داخل فمك ثم أخرجه ثلاث مرات.",
            arabicPhrase = "الْمَضْمَضَةُ ثَلَاثًا",
            transliteration = "Al-Madmadah",
            repeatCountEn = "3 times",
            repeatCountAr = "٣ مرات",
            illustration = WuduIllustrationType.MOUTH,
            isObligatory = false
        ),
        WuduStep(
            stepNumber = 4,
            titleEn = "Rinse the Nose (Istinshaq)",
            titleAr = "الاستنشاق والاستنثار",
            descriptionEn = "Gently inhale water into the nostrils using your right hand and blow it out using your left hand three times.",
            descriptionAr = "استنشق الماء برفق بيدك اليمنى، ثم استنثر بيدك اليسرى ثلاث مرات.",
            arabicPhrase = "الِاسْتِنْشَاقُ وَالِاسْتِنْثَارُ ثَلَاثًا",
            transliteration = "Al-Istinshāq wal-Istinthār",
            repeatCountEn = "3 times",
            repeatCountAr = "٣ مرات",
            illustration = WuduIllustrationType.NOSE,
            isObligatory = false
        ),
        WuduStep(
            stepNumber = 5,
            titleEn = "Wash the Entire Face",
            titleAr = "غسل الوجه كاملاً",
            descriptionEn = "Wash the face completely from the hairline to the bottom of the chin and from ear to ear three times.",
            descriptionAr = "اغسل وجهك كاملاً من منبت شعر الرأس إلى أسفل الذقن، ومن الأذن إلى الأذن ثلاث مرات.",
            arabicPhrase = "غَسْلُ الْوَجْهِ ثَلَاثًا",
            transliteration = "From hairline to chin, ear to ear",
            repeatCountEn = "3 times",
            repeatCountAr = "٣ مرات",
            illustration = WuduIllustrationType.FACE,
            isObligatory = true
        ),
        WuduStep(
            stepNumber = 6,
            titleEn = "Wash Arms up to Elbows",
            titleAr = "غسل اليدين إلى المرفقين",
            descriptionEn = "Wash the right arm from the fingertips up to and including the elbow three times, then do the same for the left arm.",
            descriptionAr = "اغسل ذراعك الأيمن من أطراف الأصابع إلى المرفقين ثلاث مرات، ثم الأيسر كذلك.",
            arabicPhrase = "غَسْلُ الْيَدَيْنِ إِلَى الْمِرْفَقَيْنِ",
            transliteration = "Right arm 3x, then left arm 3x",
            repeatCountEn = "3 times each",
            repeatCountAr = "٣ مرات لكل ذراع",
            illustration = WuduIllustrationType.ARMS,
            isObligatory = true
        ),
        WuduStep(
            stepNumber = 7,
            titleEn = "Wipe the Head & Ears (Masah)",
            titleAr = "مسح الرأس والأذنين",
            descriptionEn = "With wet hands, wipe over the head from front to back and back to front once, then wipe inside and behind the ears.",
            descriptionAr = "امسح رأسك بيديك المبللتين من مقدمته إلى مؤخرته ثم عد إلى المقدمة مرة واحدة، ثم امسح أذنيك.",
            arabicPhrase = "مَسْحُ الرَّأْسِ وَالْأُذُنَيْنِ",
            transliteration = "Mas-ḥur-Ra'si wal-Udhunayn",
            repeatCountEn = "1 time",
            repeatCountAr = "مرة واحدة",
            illustration = WuduIllustrationType.HEAD_EARS,
            isObligatory = true
        ),
        WuduStep(
            stepNumber = 8,
            titleEn = "Wash Both Feet to Ankles",
            titleAr = "غسل الرجلين إلى الكعبين",
            descriptionEn = "Wash the right foot thoroughly up to and including the ankles three times, cleaning between the toes, then the left foot.",
            descriptionAr = "اغسل قدمك اليمنى إلى الكعبين ثلاث مرات مع تخليل الأصابع، ثم اليسرى كذلك.",
            arabicPhrase = "غَسْلُ الرِّجْلَيْنِ إِلَى الْكَعْبَيْنِ",
            transliteration = "Right foot 3x, then left foot 3x",
            repeatCountEn = "3 times each",
            repeatCountAr = "٣ مرات لكل قدم",
            illustration = WuduIllustrationType.FEET,
            isObligatory = true
        ),
        WuduStep(
            stepNumber = 9,
            titleEn = "Dua After Completing Wudu",
            titleAr = "الدعاء بعد الفراغ من الوضوء",
            descriptionEn = "Recite the Shahadah and ask Allah to make you among the repentant and the purified.",
            descriptionAr = "اقرأ الشهادة وادعُ الله أن يجعلك من التوابين والمتطهرين.",
            arabicPhrase = "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ. اللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ وَاجْعَلْنِي مِنَ الْمُتَطَهِّرِينَ",
            transliteration = "Ash-hadu allā ilāha illallāhu waḥdahu lā sharīka lah, wa ash-hadu anna Muḥammadan 'abduhu wa rasūluh. Allāhummaj-'alnī minat-tawwābīn waj-'alnī minal-mutaṭahhirīn.",
            repeatCountEn = "1 time",
            repeatCountAr = "مرة واحدة",
            illustration = WuduIllustrationType.DUA,
            isObligatory = false
        )
    )

    val salahSteps = listOf(
        SalahStep(
            stepNumber = 1,
            titleEn = "Face Qibla & Form Intention",
            titleAr = "استقبال القبلة والنية",
            postureNameEn = "Standing (Qiyam)",
            postureNameAr = "القيام",
            instructionEn = "Stand upright facing the Qibla with calmness and humility, and form the sincere intention in your heart for the specific prayer.",
            instructionAr = "قف معتدلاً متجهاً إلى القبلة بخشوع وطمأنينة، وانوِ في قلبك الصلاة التي تريد أداءها.",
            arabicRecitation = "النِّيَّةُ مَحَلُّهَا الْقَلْبُ",
            transliteration = "Intention is made silently in the heart",
            meaningEn = "Focus your heart solely on standing before Allah.",
            posture = SalahPostureType.QIYAM_NIYYAH
        ),
        SalahStep(
            stepNumber = 2,
            titleEn = "Takbiratul Ihram",
            titleAr = "تكبيرة الإحرام",
            postureNameEn = "Hands Raised to Ears/Shoulders",
            postureNameAr = "رفع اليدين والتكبير",
            instructionEn = "Raise both hands to ear or shoulder level with palms facing Qibla and say 'Allahu Akbar', then place your right hand over your left on your chest.",
            instructionAr = "ارفع يديك حذو منكبيك أو أذنيك وقل: «الله أكبر»، ثم ضع يدك اليمنى على اليسرى على صدرك.",
            arabicRecitation = "اللَّهُ أَكْبَرُ",
            transliteration = "Allāhu Akbar",
            meaningEn = "Allah is the Greatest.",
            posture = SalahPostureType.TAKBIR
        ),
        SalahStep(
            stepNumber = 3,
            titleEn = "Opening Dua & Surah Al-Fatihah",
            titleAr = "دعاء الاستفتاح والفاتحة",
            postureNameEn = "Standing (Qiyam)",
            postureNameAr = "القيام والقراءة",
            instructionEn = "Recite the opening supplication quietly, seek refuge in Allah, say Bismillah, recite Surah Al-Fatihah, and follow it with another short Surah in the first two Rak'ahs.",
            instructionAr = "اقرأ دعاء الاستفتاح سراً، ثم استعذ وبسمل واقرأ سورة الفاتحة، وبعدها ما تيسر من القرآن في الركعتين الأوليين.",
            arabicRecitation = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، وَتَبَارَكَ اسْمُكَ، وَتَعَالَىٰ جَدُّكَ، وَلَا إِلَٰهَ غَيْرُكَ",
            transliteration = "Subḥānaka Allāhumma wa biḥamdika, wa tabāraka-smuka, wa ta'ālā jadduka, wa lā ilāha ghayruk.",
            meaningEn = "Glory be to You, O Allah, and praise be to You; blessed is Your Name, exalted is Your majesty, and there is no deity besides You.",
            posture = SalahPostureType.QIYAM_RECITATION
        ),
        SalahStep(
            stepNumber = 4,
            titleEn = "Bowing (Ruku)",
            titleAr = "الركوع",
            postureNameEn = "Bowing with Straight Back",
            postureNameAr = "الركوع باطمئنان",
            instructionEn = "Say 'Allahu Akbar' and bow down keeping your back flat and level, placing your hands firmly on your knees, and recite the Tasbeeh 3 times.",
            instructionAr = "كبّر واركع مع تسوية ظهرك ووضع يديك على ركبتيك باطمئنان، وقل ثلاث مرات: «سبحان ربي العظيم».",
            arabicRecitation = "سُبْحَانَ رَبِّيَ الْعَظِيمِ",
            transliteration = "Subḥāna Rabbiyal-'Aẓīm (3 times)",
            meaningEn = "Glory be to my Lord, the Supreme.",
            posture = SalahPostureType.RUKU
        ),
        SalahStep(
            stepNumber = 5,
            titleEn = "Rising from Ruku (I'tidal)",
            titleAr = "الرفع من الركوع والاعتدال",
            postureNameEn = "Standing Upright",
            postureNameAr = "الاعتدال قائماً",
            instructionEn = "Rise back up to a straight standing posture while raising your hands, saying 'Sami'Allahu liman hamidah', then once upright say 'Rabbana wa lakal-hamd'.",
            instructionAr = "ارفع رأسك حتى تعتدل قائماً رافعاً يديك وقل: «سمع الله لمن حمده»، فإذا استويت قائماً فقل: «ربنا ولك الحمد».",
            arabicRecitation = "سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ — رَبَّنَا وَلَكَ الْحَمْدُ",
            transliteration = "Sami'Allāhu liman ḥamidah — Rabbanā wa lakal-ḥamd",
            meaningEn = "Allah hears those who praise Him — Our Lord, to You belongs all praise.",
            posture = SalahPostureType.ITIDAL
        ),
        SalahStep(
            stepNumber = 6,
            titleEn = "Prostration (Sujud)",
            titleAr = "السجود",
            postureNameEn = "Prostrating on 7 Bones",
            postureNameAr = "السجود على الأعضاء السبعة",
            instructionEn = "Say 'Allahu Akbar' and prostrate on seven body parts: forehead with nose, both palms, both knees, and toes of both feet. Recite the Tasbeeh 3 times.",
            instructionAr = "كبّر واسجد على الأعضاء السبعة: الجبهة مع الأنف، والكفين، والركبتين، وأطراف القدمين، وقل ثلاث مرات: «سبحان ربي الأعلى».",
            arabicRecitation = "سُبْحَانَ رَبِّيَ الْأَعْلَىٰ",
            transliteration = "Subḥāna Rabbiyal-A'lā (3 times)",
            meaningEn = "Glory be to my Lord, the Most High.",
            posture = SalahPostureType.SUJUD
        ),
        SalahStep(
            stepNumber = 7,
            titleEn = "Sitting Between Two Sujuds (Jalsah)",
            titleAr = "الجلوس بين السجدتين",
            postureNameEn = "Sitting Upright",
            postureNameAr = "الجلوس مطمئناً",
            instructionEn = "Say 'Allahu Akbar', sit calmly with hands resting on thighs, ask Allah for forgiveness, then say 'Allahu Akbar' and perform the second Sujud.",
            instructionAr = "كبّر واجلس مطمئناً واضعاً يديك على فخذيك، وقل: «رب اغفر لي»، ثم كبّر واسجد السجدة الثانية.",
            arabicRecitation = "رَبِّ اغْفِرْ لِي، رَبِّ اغْفِرْ لِي",
            transliteration = "Rabbighfir lī, Rabbighfir lī",
            meaningEn = "My Lord, forgive me; My Lord, forgive me.",
            posture = SalahPostureType.JALSAH
        ),
        SalahStep(
            stepNumber = 8,
            titleEn = "Tashahhud, Salawat & Tasleem",
            titleAr = "التشهد والصلاة الإبراهيمية والتسليم",
            postureNameEn = "Final Sitting & Turning Head",
            postureNameAr = "التشهد الأخير والتسليم",
            instructionEn = "In the final sitting, recite At-Tahiyyat and Salawat upon the Prophet ﷺ, then conclude by turning your head to the right and left saying 'As-salamu alaykum wa rahmatullah'.",
            instructionAr = "في الجلسة الأخيرة اقرأ التحيات والصلاة الإبراهيمية، ثم سلّم عن يمينك ويسارك قائلاً: «السلام عليكم ورحمة الله».",
            arabicRecitation = "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ، السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ... السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
            transliteration = "At-taḥiyyātu lillāhi waṣ-ṣalawātu waṭ-ṭayyibāt... As-salāmu 'alaykum wa raḥmatullāh.",
            meaningEn = "All greetings, prayers, and pure things belong to Allah... Peace and mercy of Allah be upon you.",
            posture = SalahPostureType.TASHAHHUD_TASLEEM
        )
    )

    val prayerRakaat = listOf(
        RakaaInfo(PrayerName.FAJR, sunnahBefore = 2, fard = 2, sunnahAfter = 0),
        RakaaInfo(PrayerName.DHUHR, sunnahBefore = 4, fard = 4, sunnahAfter = 2),
        RakaaInfo(PrayerName.ASR, sunnahBefore = 0, fard = 4, sunnahAfter = 0),
        RakaaInfo(PrayerName.MAGHRIB, sunnahBefore = 0, fard = 3, sunnahAfter = 2),
        RakaaInfo(
            PrayerName.ISHA,
            sunnahBefore = 0,
            fard = 4,
            sunnahAfter = 2,
            witrNoteEn = "+ Witr (1 or 3)",
            witrNoteAr = "+ الوتر (١ أو ٣)"
        )
    )

    val adhkarList = listOf(
        // Morning
        DhikrItem(
            id = "m_1",
            category = AdhkarCategory.MORNING,
            titleEn = "Ayat al-Kursi",
            titleAr = "آية الكرسي",
            arabicText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            transliteration = "Allāhu lā ilāha illā Huwal-Ḥayyul-Qayyūm, lā ta'khudhuhū sinatun wa lā nawm...",
            meaningEn = "Allah — there is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep...",
            referenceEn = "Quran 2:255 • Protection until evening",
            referenceAr = "سورة البقرة ٢٥٥ • حرز من الشيطان حتى يمسي",
            targetCount = 1
        ),
        DhikrItem(
            id = "m_2",
            category = AdhkarCategory.MORNING,
            titleEn = "Morning Supplication of Dominion",
            titleAr = "أصبحنا وأصبح الملك لله",
            arabicText = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "Aṣbaḥnā wa aṣbaḥal-mulku lillāh, wal-ḥamdu lillāh, lā ilāha illallāhu waḥdahū lā sharīka lah, lahul-mulku wa lahul-ḥamdu wa Huwa 'alā kulli shay'in qadīr.",
            meaningEn = "We have reached the morning and at this very time all sovereignty belongs to Allah, and all praise is for Allah.",
            referenceEn = "Sahih Muslim 2723",
            referenceAr = "صحيح مسلم ٢٧٢٣",
            targetCount = 1
        ),
        DhikrItem(
            id = "m_3",
            category = AdhkarCategory.MORNING,
            titleEn = "Sayyid al-Istighfar",
            titleAr = "سيد الاستغفار",
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            transliteration = "Allāhumma Anta Rabbī lā ilāha illā Anta, khalaqtanī wa ana 'abduka...",
            meaningEn = "O Allah, You are my Lord, none has the right to be worshipped except You. You created me and I am Your servant...",
            referenceEn = "Sahih Al-Bukhari 6306",
            referenceAr = "صحيح البخاري ٦٣٠٦",
            targetCount = 1
        ),
        DhikrItem(
            id = "m_4",
            category = AdhkarCategory.MORNING,
            titleEn = "Seeking Protection in Allah's Name",
            titleAr = "بسم الله الذي لا يضر مع اسمه شيء",
            arabicText = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ",
            transliteration = "Bismillāhilladhī lā yaḍurru ma'asmihī shay'un fil-arḍi wa lā fis-samā'i wa Huwas-Samī'ul-'Alīm.",
            meaningEn = "In the name of Allah, with whose name nothing on earth or in heaven can cause harm, and He is the All-Hearing, All-Knowing.",
            referenceEn = "Abu Dawud & At-Tirmidhi",
            referenceAr = "أبو داود والترمذي",
            targetCount = 3
        ),
        DhikrItem(
            id = "m_5",
            category = AdhkarCategory.MORNING,
            titleEn = "SubhanAllahi wa Bihamdih",
            titleAr = "سبحان الله وبحمده",
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            transliteration = "Subḥānallāhi wa biḥamdih",
            meaningEn = "Glory be to Allah and praise be to Him.",
            referenceEn = "Sahih Muslim 2692",
            referenceAr = "صحيح مسلم ٢٦٩٢",
            targetCount = 100
        ),

        // Evening
        DhikrItem(
            id = "e_1",
            category = AdhkarCategory.EVENING,
            titleEn = "Evening Supplication of Dominion",
            titleAr = "أمسينا وأمسى الملك لله",
            arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            transliteration = "Amsaynā wa amsal-mulku lillāh, wal-ḥamdu lillāh, lā ilāha illallāhu waḥdahū lā sharīka lah...",
            meaningEn = "We have reached the evening and at this very time all sovereignty belongs to Allah, and all praise is for Allah.",
            referenceEn = "Sahih Muslim 2723",
            referenceAr = "صحيح مسلم ٢٧٢٣",
            targetCount = 1
        ),
        DhikrItem(
            id = "e_2",
            category = AdhkarCategory.EVENING,
            titleEn = "Al-Mu'awwidhat (3 Quls)",
            titleAr = "المعوذات الثلاث",
            arabicText = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
            transliteration = "Recite Surah Al-Ikhlas, Al-Falaq, and An-Nas three times each.",
            meaningEn = "Say: He is Allah, the One; Allah, the Eternal Refuge...",
            referenceEn = "Abu Dawud 5082 • Suffices for protection",
            referenceAr = "أبو داود ٥٠٨٢ • تكفيك من كل شيء",
            targetCount = 3
        ),
        DhikrItem(
            id = "e_3",
            category = AdhkarCategory.EVENING,
            titleEn = "Protection in Allah's Perfect Words",
            titleAr = "أعوذ بكلمات الله التامات",
            arabicText = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            transliteration = "A'ūdhu bikalimātillāhit-tāmmāti min sharri mā khalaq.",
            meaningEn = "I seek refuge in the perfect words of Allah from the evil of what He has created.",
            referenceEn = "Sahih Muslim 2709",
            referenceAr = "صحيح مسلم ٢٧٠٩",
            targetCount = 3
        ),
        DhikrItem(
            id = "e_4",
            category = AdhkarCategory.EVENING,
            titleEn = "HasbiyAllahu La Ilaha Illa Huwa",
            titleAr = "حسبي الله لا إله إلا هو",
            arabicText = "حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            transliteration = "Ḥasbiyallāhu lā ilāha illā Huwa 'alayhi tawakkaltu wa Huwa Rabbul-'Arshil-'Aẓīm.",
            meaningEn = "Allah is sufficient for me; there is no deity except Him. On Him I rely, and He is the Lord of the Mighty Throne.",
            referenceEn = "Abu Dawud 5081",
            referenceAr = "أبو داود ٥٠٨١",
            targetCount = 7
        ),

        // After Prayer
        DhikrItem(
            id = "p_1",
            category = AdhkarCategory.AFTER_PRAYER,
            titleEn = "Istighfar & Salam Supplication",
            titleAr = "الاستغفار ودعاء السلام",
            arabicText = "أَسْتَغْفِرُ اللَّهَ (ثَلَاثًا) — اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            transliteration = "Astaghfirullāh (3x) — Allāhumma Antas-Salāmu wa minkas-salāmu, tabārakta yā Dhal-Jalāli wal-Ikrām.",
            meaningEn = "I seek the forgiveness of Allah (3x). O Allah, You are Peace and from You comes peace. Blessed are You, O Possessor of Majesty and Honor.",
            referenceEn = "Sahih Muslim 591",
            referenceAr = "صحيح مسلم ٥٩١",
            targetCount = 1
        ),
        DhikrItem(
            id = "p_2",
            category = AdhkarCategory.AFTER_PRAYER,
            titleEn = "SubhanAllah (After Salah)",
            titleAr = "سبحان الله بعد الصلاة",
            arabicText = "سُبْحَانَ اللَّهِ",
            transliteration = "Subḥānallāh",
            meaningEn = "Glory be to Allah.",
            referenceEn = "Sahih Muslim 597",
            referenceAr = "صحيح مسلم ٥٩٧",
            targetCount = 33
        ),
        DhikrItem(
            id = "p_3",
            category = AdhkarCategory.AFTER_PRAYER,
            titleEn = "Alhamdulillah (After Salah)",
            titleAr = "الحمد لله بعد الصلاة",
            arabicText = "الْحَمْدُ لِلَّهِ",
            transliteration = "Al-ḥamdulillāh",
            meaningEn = "All praise belongs to Allah.",
            referenceEn = "Sahih Muslim 597",
            referenceAr = "صحيح مسلم ٥٩٧",
            targetCount = 33
        ),
        DhikrItem(
            id = "p_4",
            category = AdhkarCategory.AFTER_PRAYER,
            titleEn = "Allahu Akbar (After Salah)",
            titleAr = "الله أكبر بعد الصلاة",
            arabicText = "اللَّهُ أَكْبَرُ",
            transliteration = "Allāhu Akbar",
            meaningEn = "Allah is the Greatest.",
            referenceEn = "Sahih Muslim 597",
            referenceAr = "صحيح مسلم ٥٩٧",
            targetCount = 33
        ),

        // Sleep & Wake
        DhikrItem(
            id = "s_1",
            category = AdhkarCategory.SLEEP_WAKE,
            titleEn = "Before Sleeping",
            titleAr = "دعاء النوم",
            arabicText = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            transliteration = "Bismika Allāhumma amūtu wa aḥyā.",
            meaningEn = "In Your name, O Allah, I die and I live.",
            referenceEn = "Sahih Al-Bukhari 6324",
            referenceAr = "صحيح البخاري ٦٣٢٤",
            targetCount = 1
        ),
        DhikrItem(
            id = "s_2",
            category = AdhkarCategory.SLEEP_WAKE,
            titleEn = "Submitting One's Soul to Allah",
            titleAr = "اللهم قني عذابك يوم تبعث عبادك",
            arabicText = "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ",
            transliteration = "Allāhumma qinī 'adhābaka yawma tab'athu 'ibādak.",
            meaningEn = "O Allah, protect me from Your punishment on the Day You resurrect Your servants.",
            referenceEn = "Abu Dawud 5045",
            referenceAr = "أبو داود ٥٠٤٥",
            targetCount = 3
        ),
        DhikrItem(
            id = "s_3",
            category = AdhkarCategory.SLEEP_WAKE,
            titleEn = "Upon Waking Up",
            titleAr = "دعاء الاستيقاظ من النوم",
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ",
            transliteration = "Al-ḥamdulillāhilladhī aḥyānā ba'da mā amātanā wa ilayhin-nushūr.",
            meaningEn = "All praise is for Allah who gave us life after having taken it from us, and unto Him is the resurrection.",
            referenceEn = "Sahih Al-Bukhari 6312",
            referenceAr = "صحيح البخاري ٦٣١٢",
            targetCount = 1
        ),

        // Travel
        DhikrItem(
            id = "t_1",
            category = AdhkarCategory.TRAVEL,
            titleEn = "Supplication for Travel",
            titleAr = "دعاء السفر والركوب",
            arabicText = "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَٰذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ وَإِنَّا إِلَىٰ رَبِّنَا لَمُنقَلِبُونَ، اللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَٰذَا الْبِرَّ وَالتَّقْوَىٰ، وَمِنَ الْعَمَلِ مَا تَرْضَىٰ",
            transliteration = "Subḥānalladhī sakhkhara lanā hādhā wa mā kunnā lahu muqrinīn wa innā ilā Rabbinā lamunqalibūn...",
            meaningEn = "Glory be to Him who has subjected this to us, and we could never have done it by ourselves. O Allah, we ask You for righteousness and piety on this journey.",
            referenceEn = "Sahih Muslim 1342 / Quran 43:13-14",
            referenceAr = "صحيح مسلم ١٣٤٢ • سورة الزخرف ١٣-١٤",
            targetCount = 1
        ),
        DhikrItem(
            id = "t_2",
            category = AdhkarCategory.TRAVEL,
            titleEn = "Returning from Travel",
            titleAr = "ذكر الرجوع من السفر",
            arabicText = "آيِبُونَ تَائِبُونَ عَابِدُونَ سَاجِدُونَ لِرَبِّنَا حَامِدُونَ",
            transliteration = "Āyibūna, tā'ibūna, 'ābidūna, li-Rabbinā ḥāmidūn.",
            meaningEn = "We return, repent, worship, and praise our Lord.",
            referenceEn = "Sahih Al-Bukhari 1797",
            referenceAr = "صحيح البخاري ١٧٩٧",
            targetCount = 1
        ),

        // Food & Home
        DhikrItem(
            id = "f_1",
            category = AdhkarCategory.FOOD,
            titleEn = "Before Eating",
            titleAr = "الذكر قبل الطعام",
            arabicText = "بِسْمِ اللَّهِ (وإن نسي في أوله: بِسْمِ اللَّهِ أَوَّلَهُ وَآخِرَهُ)",
            transliteration = "Bismillāh (if forgotten initially: Bismillāhi awwalahu wa ākhirah).",
            meaningEn = "In the name of Allah (if forgotten at start: In the name of Allah at its beginning and its end).",
            referenceEn = "Abu Dawud 3767 / Tirmidhi 1858",
            referenceAr = "أبو داود ٣٧٦٧ • الترمذي ١٨٥٨",
            targetCount = 1
        ),
        DhikrItem(
            id = "f_2",
            category = AdhkarCategory.FOOD,
            titleEn = "After Finishing Food",
            titleAr = "الذكر بعد الفراغ من الطعام",
            arabicText = "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَٰذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
            transliteration = "Al-ḥamdulillāhilladhī aṭ'amanī hādhā wa razaqanīhi min ghayri ḥawlin minnī wa lā quwwah.",
            meaningEn = "All praise is due to Allah who has fed me this and provided it for me without any might or power on my part.",
            referenceEn = "Tirmidhi 3458 (Hasan)",
            referenceAr = "سنن الترمذي ٣٤٥٨",
            targetCount = 1
        ),
        DhikrItem(
            id = "f_3",
            category = AdhkarCategory.FOOD,
            titleEn = "Leaving the Home",
            titleAr = "دعاء الخروج من المنزل",
            arabicText = "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            transliteration = "Bismillāh, tawakkaltu 'alallāh, wa lā ḥawla wa lā quwwata illā billāh.",
            meaningEn = "In the name of Allah, I place my trust in Allah, and there is no power nor strength except through Allah.",
            referenceEn = "Abu Dawud 5095 / Tirmidhi 3426",
            referenceAr = "أبو داود ٥٠٩٥ • الترمذي ٣٤٢٦",
            targetCount = 1
        ),

        // Prayer & Mosque
        DhikrItem(
            id = "pm_1",
            category = AdhkarCategory.PRAYER_MISC,
            titleEn = "Entering the Mosque",
            titleAr = "دعاء دخول المسجد",
            arabicText = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            transliteration = "Allāhumma-ftaḥ lī abwāba raḥmatik.",
            meaningEn = "O Allah, open for me the gates of Your mercy.",
            referenceEn = "Sahih Muslim 713",
            referenceAr = "صحيح مسلم ٧١٣",
            targetCount = 1
        ),
        DhikrItem(
            id = "pm_2",
            category = AdhkarCategory.PRAYER_MISC,
            titleEn = "Leaving the Mosque",
            titleAr = "دعاء الخروج من المسجد",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            transliteration = "Allāhumma innī as'aluka min faḍlik.",
            meaningEn = "O Allah, I ask You from Your bounty.",
            referenceEn = "Sahih Muslim 713",
            referenceAr = "صحيح مسلم ٧١٣",
            targetCount = 1
        ),
        DhikrItem(
            id = "pm_3",
            category = AdhkarCategory.PRAYER_MISC,
            titleEn = "During Rukū' and Sujūd",
            titleAr = "دعاء الاستغفار بين السجدتين",
            arabicText = "رَبِّ اغْفِرْ لِي، رَبِّ اغْفِرْ لِي",
            transliteration = "Rabbighfir lī, Rabbighfir lī.",
            meaningEn = "My Lord, forgive me; my Lord, forgive me.",
            referenceEn = "Abu Dawud 874 / Ibn Majah 897",
            referenceAr = "أبو داود ٨٧٤ • ابن ماجه ٨٩٧",
            targetCount = 2
        ),

        // General Comprehensive Duas
        DhikrItem(
            id = "g_1",
            category = AdhkarCategory.GENERAL,
            titleEn = "Good in This World & Hereafter",
            titleAr = "الدعاء الجامع (ربنا آتنا في الدنيا حسنة)",
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            transliteration = "Rabbanā ātinā fid-dunyā ḥasanatan wa fil-ākhirati ḥasanatan wa qinā 'adhāban-nār.",
            meaningEn = "Our Lord, give us in this world good and in the Hereafter good and protect us from the punishment of the Fire.",
            referenceEn = "Quran 2:201 / Sahih Al-Bukhari 4522",
            referenceAr = "سورة البقرة ٢٠١ • صحيح البخاري ٤٥٢٢",
            targetCount = 1
        ),
        DhikrItem(
            id = "g_2",
            category = AdhkarCategory.GENERAL,
            titleEn = "Guidance, Piety & Self-Sufficiency",
            titleAr = "سؤال الهدى والتقى والعفاف والغنى",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى",
            transliteration = "Allāhumma innī as'alukal-hudā wat-tuqā wal-'afāfa wal-ghinā.",
            meaningEn = "O Allah, I ask You for guidance, piety, chastity, and contentment.",
            referenceEn = "Sahih Muslim 2721",
            referenceAr = "صحيح مسلم ٢٧٢١",
            targetCount = 1
        ),
        DhikrItem(
            id = "g_3",
            category = AdhkarCategory.GENERAL,
            titleEn = "Sayyid al-Istighfar (Master Seeking Forgiveness)",
            titleAr = "سيد الاستغفار",
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            transliteration = "Allāhumma Anta Rabbī lā ilāha illā Anta, khalaqtanī wa anā 'abduka...",
            meaningEn = "O Allah, You are my Lord; there is none worthy of worship besides You. You created me and I am Your servant...",
            referenceEn = "Sahih Al-Bukhari 6306",
            referenceAr = "صحيح البخاري ٦٣٠٦",
            targetCount = 1
        )
    )

    val tasbeehPhrases = listOf(
        Triple("سُبْحَانَ اللَّهِ", "Subḥānallāh", "Glory be to Allah"),
        Triple("الْحَمْدُ لِلَّهِ", "Al-ḥamdulillāh", "All praise is for Allah"),
        Triple("اللَّهُ أَكْبَرُ", "Allāhu Akbar", "Allah is the Greatest"),
        Triple("أَسْتَغْفِرُ اللَّهَ", "Astaghfirullāh", "I seek Allah's forgiveness"),
        Triple("لَا إِلَٰهَ إِلَّا اللَّهُ", "Lā ilāha illallāh", "There is no deity except Allah"),
        Triple("اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ", "Allāhumma ṣalli 'alā Muḥammad", "O Allah, send blessings upon Muhammad")
    )

    val dailyReminders = listOf(
        IslamicReminder(
            titleEn = "Hearts Find Peace in Remembrance",
            titleAr = "ألا بذكر الله تطمئن القلوب",
            arabicText = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            translationEn = "Unquestionably, by the remembrance of Allah hearts are assured.",
            sourceEn = "Surah Ar-Ra'd 13:28",
            sourceAr = "سورة الرعد • الآية ٢٨"
        ),
        IslamicReminder(
            titleEn = "Consistency Beloved to Allah",
            titleAr = "أحب الأعمال إلى الله أدومها",
            arabicText = "أَحَبُّ الْأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ",
            translationEn = "The most beloved deeds to Allah are those that are most consistent, even if they are small.",
            sourceEn = "Sahih Al-Bukhari 6464",
            sourceAr = "صحيح البخاري ٦٤٦٤"
        ),
        IslamicReminder(
            titleEn = "Gratitude Multiplies Blessings",
            titleAr = "لئن شكرتم لأزيدنكم",
            arabicText = "لَئِن شَكَرْتُمْ لَأَزِيدَنَّكُمْ",
            translationEn = "If you are grateful, I will surely increase you in favor.",
            sourceEn = "Surah Ibrahim 14:7",
            sourceAr = "سورة إبراهيم • الآية ٧"
        ),
        IslamicReminder(
            titleEn = "Ease After Every Hardship",
            titleAr = "إن مع العسر يسرا",
            arabicText = "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            translationEn = "For indeed, with hardship will be ease. Indeed, with hardship will be ease.",
            sourceEn = "Surah Ash-Sharh 94:5-6",
            sourceAr = "سورة الشرح • الآية ٥-٦"
        )
    )

    fun getDailyRenewedAdhkar(dayOfYear: Int): List<DhikrItem> {
        if (adhkarList.isEmpty()) return emptyList()
        val count = minOf(3, adhkarList.size)
        val start = dayOfYear.coerceAtLeast(0) % adhkarList.size
        return (0 until count).map { offset ->
            adhkarList[(start + offset * 4) % adhkarList.size]
        }.distinctBy { it.id }
    }

    val encouragingWorshipPrompts: List<Pair<Pair<String, String>, Pair<String, String>>> = listOf(
        Pair(
            "تشجيع يومي على القرآن" to "Daily Quran Encouragement",
            "بضع آيات اليوم تقربك خطوة مباركة نحو إتمام ختمتك — افتح مصحفك الآن ولو لصفحة واحدة." to
                "A few verses today move your Khatmah forward — open the Quran for even a single page."
        ),
        Pair(
            "حصّن يومك بذكر الله" to "Daily Adhkar Boost",
            "خصص دقيقة لأذكار الصباح أو المساء المتجددة لتنال السكينة والبركة في وقتك." to
                "Take one mindful minute for today's renewed Adhkar and Tasbeeh."
        ),
        Pair(
            "التحدي الإسلامي اليومي جاهز" to "Daily Islamic Challenge Ready",
            "اختبر حفظك ومعلوماتك الشرعية في التحدي اليومي واكسب نقاطاً وشارات جديدة!" to
                "Complete today's educational Islamic challenge to earn XP and unlock badges!"
        )
    )
}
