package com.example.data.repository

import com.example.data.model.AyahItem
import com.example.data.model.SurahDetail
import com.example.data.model.SurahSummary

data class VerifiedQuizQuestion(
    val id: String,
    val questionAr: String,
    val questionEn: String,
    val optionsAr: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int,
    val explanationAr: String,
    val explanationEn: String,
    val difficulty: Int // 1=Easy, 2=Medium, 3=Hard
)

/**
 * Verified canonical Arabic Quran text & factual Surah/Quran structure metadata.
 * Memorization exercises and 2D educational games use ONLY these verified texts
 * and locally downloaded authentic Surahs from OfflineDownloadManager (never AI-generated).
 */
object VerifiedQuranBundle {

    val bundledSurahs: List<SurahDetail> = listOf(
        SurahDetail(
            summary = SurahSummary(1, "سُورَةُ ٱلْفَاتِحَةِ", "Al-Faatiha", "The Opening", "Meccan", 7),
            reciterId = "verified-local",
            ayahs = listOf(
                ayah(1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "In the name of Allah, the Entirely Merciful, the Especially Merciful."),
                ayah(2, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "All praise is due to Allah, Lord of the worlds."),
                ayah(3, 3, "الرَّحْمَٰنِ الرَّحِيمِ", "The Entirely Merciful, the Especially Merciful."),
                ayah(4, 4, "مَالِكِ يَوْمِ الدِّينِ", "Sovereign of the Day of Recompense."),
                ayah(5, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "It is You we worship and You we ask for help."),
                ayah(6, 6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Guide us to the straight path."),
                ayah(7, 7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "The path of those upon whom You have bestowed favor, not of those who have evoked anger or of those who are astray.")
            )
        ),
        SurahDetail(
            summary = SurahSummary(94, "سُورَةُ الشَّرْحِ", "Ash-Sharh", "The Relief", "Meccan", 8),
            reciterId = "verified-local",
            ayahs = listOf(
                ayah(1, 6091, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "Did We not expand for you your breast?"),
                ayah(2, 6092, "وَوَضَعْنَا عَنكَ وِزْرَكَ", "And We removed from you your burden."),
                ayah(3, 6093, "الَّذِي أَنقَضَ ظَهْرَكَ", "Which had weighed upon your back."),
                ayah(4, 6094, "وَرَفَعْنَا لَكَ ذِكْرَكَ", "And raised high for you your repute."),
                ayah(5, 6095, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "For indeed, with hardship will be ease."),
                ayah(6, 6096, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "Indeed, with hardship will be ease."),
                ayah(7, 6097, "فَإِذَا فَرَغْتَ فَانصَبْ", "So when you have finished, then stand up for worship."),
                ayah(8, 6098, "وَإِلَىٰ رَبِّكَ فَارْغَب", "And to your Lord direct your longing.")
            )
        ),
        SurahDetail(
            summary = SurahSummary(95, "سُورَةُ التِّينِ", "At-Tin", "The Fig", "Meccan", 8),
            reciterId = "verified-local",
            ayahs = listOf(
                ayah(1, 6099, "وَالتِّينِ وَالزَّيْتُونِ", "By the fig and the olive"),
                ayah(2, 6100, "وَطُورِ سِينِينَ", "And Mount Sinai"),
                ayah(3, 6101, "وَهَٰذَا الْبَلَدِ الْأَمِينِ", "And this secure city [Makkah],"),
                ayah(4, 6102, "لَقَدْ خَلَقْنَا الْإِنسَانَ فِي أَحْسَنِ تَقْوِيمٍ", "We have certainly created man in the best of stature;"),
                ayah(5, 6103, "ثُمَّ رَدَدْنَاهُ أَسْفَلَ سَافِلِينَ", "Then We return him to the lowest of the low,"),
                ayah(6, 6104, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ فَلَهُمْ أَجْرٌ غَيْرُ مَمْنُونٍ", "Except for those who believe and do righteous deeds, for they will have a reward uninterrupted."),
                ayah(7, 6105, "فَمَا يُكَذِّبُكَ بَعْدُ بِالدِّينِ", "So what yet causes you to deny the Recompense?"),
                ayah(8, 6106, "أَلَيْسَ اللَّهُ بِأَحْكَمِ الْحَاكِمِينَ", "Is not Allah the most just of judges?")
            )
        ),
        SurahDetail(
            summary = SurahSummary(97, "سُورَةُ الْقَدْرِ", "Al-Qadr", "The Power", "Meccan", 5),
            reciterId = "verified-local",
            ayahs = listOf(
                ayah(1, 6126, "إِنَّا أَنزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "Indeed, We sent the Quran down during the Night of Decree."),
                ayah(2, 6127, "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ", "And what can make you know what is the Night of Decree?"),
                ayah(3, 6128, "لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ", "The Night of Decree is better than a thousand months."),
                ayah(4, 6129, "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍ", "The angels and the Spirit descend therein by permission of their Lord for every matter."),
                ayah(5, 6130, "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ", "Peace it is until the emergence of dawn.")
            )
        ),
        SurahDetail(
            summary = SurahSummary(103, "سُورَةُ الْعَصْرِ", "Al-Asr", "The Declining Day", "Meccan", 3),
            reciterId = "verified-local",
            ayahs = listOf(
                ayah(1, 6177, "وَالْعَصْرِ", "By time,"),
                ayah(2, 6178, "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ", "Indeed, mankind is in loss,"),
                ayah(3, 6179, "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ", "Except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience.")
            )
        ),
        SurahDetail(
            summary = SurahSummary(105, "سُورَةُ الْفِيلِ", "Al-Fil", "The Elephant", "Meccan", 5),
            reciterId = "verified-local",
            ayahs = listOf(
                ayah(1, 6189, "أَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ بِأَصْحَابِ الْفِيلِ", "Have you not considered how your Lord dealt with the companions of the elephant?"),
                ayah(2, 6190, "أَلَمْ يَجْعَلْ كَيْدَهُمْ فِي تَضْلِيلٍ", "Did He not make their plan into misguidance?"),
                ayah(3, 6191, "وَأَرْسَلَ عَلَيْهِمْ طَيْرًا أَبَابِيلَ", "And He sent against them birds in flocks,"),
                ayah(4, 6192, "تَرْمِيهِم بِحِجَارَةٍ مِّن سِجِّيلٍ", "Striking them with stones of hard clay,"),
                ayah(5, 6193, "فَجَعَلَهُمْ كَعَصْفٍ مَّأْكُولٍ", "And He made them like eaten straw.")
            )
        ),
        SurahDetail(
            summary = SurahSummary(106, "سُورَةُ قُرَيْشٍ", "Quraysh", "Quraysh", "Meccan", 4),
            reciterId = "verified-local",
            ayahs = listOf(
                ayah(1, 6194, "لِإِيلَافِ قُرَيْشٍ", "For the accustomed security of the Quraysh -"),
                ayah(2, 6195, "إِيلَافِهِمْ رِحْلَةَ الشِّتَاءِ وَالصَّيْفِ", "Their accustomed security in the caravan of winter and summer -"),
                ayah(3, 6196, "فَلْيَعْبُدُوا رَبَّ هَٰذَا الْبَيْتِ", "Let them worship the Lord of this House,"),
                ayah(4, 6197, "الَّذِي أَطْعَمَهُم مِّن جُوعٍ وَآمَنَهُم مِّنْ خَوْفٍ", "Who has fed them, saving them from hunger and made them safe, saving them from fear.")
            )
        ),
        SurahDetail(
            summary = SurahSummary(107, "سُورَةُ الْمَاعُونِ", "Al-Ma'un", "The Small Kindnesses", "Meccan", 7),
            reciterId = "verified-local",
            ayahs = listOf(
                ayah(1, 6198, "أَرَأَيْتَ الَّذِي يُكَذِّبُ بِالدِّينِ", "Have you seen the one who denies the Recompense?"),
                ayah(2, 6199, "فَذَٰلِكَ الَّذِي يَدُعُّ الْيَتِيمَ", "For that is the one who drives away the orphan"),
                ayah(3, 6200, "وَلَا يَحُضُّ عَلَىٰ طَعَامِ الْمِسْكِينِ", "And does not encourage the feeding of the poor."),
                ayah(4, 6201, "فَوَيْلٌ لِّلْمُصَلِّينَ", "So woe to those who pray"),
                ayah(5, 6202, "الَّذِينَ هُمْ عَن صَلَاتِهِمْ سَاهُونَ", "Who are heedless of their prayer -"),
                ayah(6, 6203, "الَّذِينَ هُمْ يُرَاءُونَ", "Those who make show of their deeds"),
                ayah(7, 6204, "وَيَمْنَعُونَ الْمَاعُونَ", "And withhold simple assistance.")
            )
        ),
        SurahDetail(
            summary = SurahSummary(108, "سُورَةُ الْكَوْثَرِ", "Al-Kawthar", "The Abundance", "Meccan", 3),
            reciterId = "verified-local",
            ayahs = listOf(
                ayah(1, 6205, "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "Indeed, We have granted you Al-Kawthar."),
                ayah(2, 6206, "فَصَلِّ لِرَبِّكَ وَانْحَرْ", "So pray to your Lord and sacrifice."),
                ayah(3, 6207, "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ", "Indeed, your enemy is the one cut off.")
            )
        ),
        SurahDetail(
            summary = SurahSummary(109, "سُورَةُ الْكَافِرُونَ", "Al-Kafirun", "The Disbelievers", "Meccan", 6),
            reciterId = "verified-local",
            ayahs = listOf(
                ayah(1, 6208, "قُلْ يَا أَيُّهَا الْكَافِرُونَ", "Say, O disbelievers,"),
                ayah(2, 6209, "لَا أَعْبُدُ مَا تَعْبُدُونَ", "I do not worship what you worship."),
                ayah(3, 6210, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "Nor are you worshippers of what I worship."),
                ayah(4, 6211, "وَلَا أَنَا عَابِدٌ مَّا عَبَدتُّمْ", "Nor will I be a worshipper of what you worship."),
                ayah(5, 6212, "وَلَا أَنتُمْ عَابِدُونَ مَا أَعْبُدُ", "Nor will you be worshippers of what I worship."),
                ayah(6, 6213, "لَكُمْ دِينُكُمْ وَلِيَ دِينِ", "For you is your religion, and for me is my religion.")
            )
        ),
        SurahDetail(
            summary = SurahSummary(110, "سُورَةُ النَّصْرِ", "An-Nasr", "The Divine Support", "Madinan", 3),
            reciterId = "verified-local",
            ayahs = listOf(
                ayah(1, 6214, "إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ", "When the victory of Allah has come and the conquest,"),
                ayah(2, 6215, "وَرَأَيْتَ النَّاسَ يَدْخُلُونَ فِي دِينِ اللَّهِ أَفْوَاجًا", "And you see the people entering into the religion of Allah in multitudes,"),
                ayah(3, 6216, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَاسْتَغْفِرْهُ إِنَّهُ كَانَ تَوَّابًا", "Then exalt Him with praise of your Lord and ask forgiveness of Him. Indeed, He is ever Accepting of repentance.")
            )
        ),
        SurahDetail(
            summary = SurahSummary(111, "سُورَةُ الْمَسَدِ", "Al-Masad", "The Palm Fiber", "Meccan", 5),
            reciterId = "verified-local",
            ayahs = listOf(
                ayah(1, 6217, "تَبَّتْ يَدَا أَبِي لَهَبٍ وَتَبَّ", "May the hands of Abu Lahab be ruined, and ruined is he."),
                ayah(2, 6218, "مَا أَغْنَىٰ عَنْهُ مَالُهُ وَمَا كَسَبَ", "His wealth will not avail him or that which he gained."),
                ayah(3, 6219, "سَيَصْلَىٰ نَارًا ذَاتَ لَهَبٍ", "He will enter to burn in a Fire of blazing flame"),
                ayah(4, 6220, "وَامْرَأَتُهُ حَمَّالَةَ الْحَطَبِ", "And his wife [as well] - the carrier of firewood."),
                ayah(5, 6221, "فِي جِيدِهَا حَبْلٌ مِّن مَّسَدٍ", "Around her neck is a rope of twisted fiber.")
            )
        ),
        SurahDetail(
            summary = SurahSummary(112, "سُورَةُ الْإِخْلَاصِ", "Al-Ikhlas", "The Sincerity", "Meccan", 4),
            reciterId = "verified-local",
            ayahs = listOf(
                ayah(1, 6222, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Say, He is Allah, Who is One,"),
                ayah(2, 6223, "اللَّهُ الصَّمَدُ", "Allah, the Eternal Refuge."),
                ayah(3, 6224, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "He neither begets nor is born,"),
                ayah(4, 6225, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Nor is there to Him any equivalent.")
            )
        ),
        SurahDetail(
            summary = SurahSummary(113, "سُورَةُ الْفَلَقِ", "Al-Falaq", "The Daybreak", "Meccan", 5),
            reciterId = "verified-local",
            ayahs = listOf(
                ayah(1, 6226, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Say, I seek refuge in the Lord of daybreak"),
                ayah(2, 6227, "مِن شَرِّ مَا خَلَقَ", "From the evil of that which He created"),
                ayah(3, 6228, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "And from the evil of darkness when it settles"),
                ayah(4, 6229, "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "And from the evil of the blowers in knots"),
                ayah(5, 6230, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "And from the evil of an envier when he envies.")
            )
        ),
        SurahDetail(
            summary = SurahSummary(114, "سُورَةُ النَّاسِ", "An-Nas", "Mankind", "Meccan", 6),
            reciterId = "verified-local",
            ayahs = listOf(
                ayah(1, 6231, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Say, I seek refuge in the Lord of mankind,"),
                ayah(2, 6232, "مَلِكِ النَّاسِ", "The Sovereign of mankind,"),
                ayah(3, 6233, "إِلَٰهِ النَّاسِ", "The God of mankind,"),
                ayah(4, 6234, "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "From the evil of the retreating whisperer -"),
                ayah(5, 6235, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Who whispers in the breasts of mankind -"),
                ayah(6, 6236, "مِنَ الْجِنَّةِ وَالنَّاسِ", "From among the jinn and mankind.")
            )
        )
    )

    fun getBundledSurah(surahNumber: Int): SurahDetail? =
        bundledSurahs.firstOrNull { it.summary.number == surahNumber }

    val surahQuizBank: List<VerifiedQuizQuestion> = listOf(
        VerifiedQuizQuestion(
            id = "sq1",
            questionAr = "ما عدد آيات سورة الفاتحة؟",
            questionEn = "How many verses (Ayahs) are in Surah Al-Faatiha?",
            optionsAr = listOf("٥ آيات", "٧ آيات", "١٠ آيات", "٦ آيات"),
            optionsEn = listOf("5 Ayahs", "7 Ayahs", "10 Ayahs", "6 Ayahs"),
            correctIndex = 1,
            explanationAr = "سورة الفاتحة مكية وعدد آياتها ٧ آيات وتُسمى أم الكتاب.",
            explanationEn = "Surah Al-Faatiha is Meccan and consists of 7 verified Ayahs.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "sq2",
            questionAr = "ما هي أقصر سورة في القرآن الكريم وعدد آياتها ٣ آيات؟",
            questionEn = "Which Surah is known as the shortest Surah (3 Ayahs, shortest text)?",
            optionsAr = listOf("سورة الكوثر", "سورة الإخلاص", "سورة الناس", "سورة الفيل"),
            optionsEn = listOf("Surah Al-Kawthar", "Surah Al-Ikhlas", "Surah An-Nas", "Surah Al-Fil"),
            correctIndex = 0,
            explanationAr = "سورة الكوثر (السورة ١٠٨) هي أقصر سورة في القرآن الكريم.",
            explanationEn = "Surah Al-Kawthar (Surah 108) has 3 short Ayahs.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "sq3",
            questionAr = "ما نوع سورة النصر من حيث النزول؟",
            questionEn = "Where was Surah An-Nasr (110) revealed?",
            optionsAr = listOf("مكية", "مدنية", "غير محددة", "نزلت في الحبشة"),
            optionsEn = listOf("Meccan", "Madinan", "Unspecified", "Abyssinia"),
            correctIndex = 1,
            explanationAr = "سورة النصر سورة مدنية عدد آياتها ٣ آيات.",
            explanationEn = "Surah An-Nasr is a Madinan Surah of 3 Ayahs.",
            difficulty = 2
        ),
        VerifiedQuizQuestion(
            id = "sq4",
            questionAr = "ما ترتيب سورة الإخلاص في المصحف الشريف؟",
            questionEn = "What is the Mushaf number of Surah Al-Ikhlas?",
            optionsAr = listOf("١١٠", "١١٢", "١١٣", "١١٤"),
            optionsEn = listOf("110", "112", "113", "114"),
            correctIndex = 1,
            explanationAr = "سورة الإخلاص رقمها ١١٢ وتليها الفلق (١١٣) والناس (١١٤).",
            explanationEn = "Surah Al-Ikhlas is Surah 112, followed by Al-Falaq (113) and An-Nas (114).",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "sq5",
            questionAr = "أي سورة تبدأ بقوله تعالى: «وَالْعَصْرِ»؟",
            questionEn = "Which Surah begins with «وَالْعَصْرِ» (By time)?",
            optionsAr = listOf("سورة القدر", "سورة العصر", "سورة التين", "سورة الشرح"),
            optionsEn = listOf("Surah Al-Qadr", "Surah Al-Asr", "Surah At-Tin", "Surah Ash-Sharh"),
            correctIndex = 1,
            explanationAr = "سورة العصر ترتيبها ١٠٣ وعدد آياتها ٣ آيات.",
            explanationEn = "Surah Al-Asr is Surah 103 and contains 3 Ayahs.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "sq6",
            questionAr = "في أي سورة ورد قوله تعالى: «فَإِنَّ مَعَ الْعُسْرِ يُسْرًا»؟",
            questionEn = "In which Surah does «فَإِنَّ مَعَ الْعُسْرِ يُسْرًا» appear?",
            optionsAr = listOf("سورة الشرح", "سورة قريش", "سورة الفلق", "سورة التين"),
            optionsEn = listOf("Surah Ash-Sharh", "Surah Quraysh", "Surah Al-Falaq", "Surah At-Tin"),
            correctIndex = 0,
            explanationAr = "وردت في الآية ٥ و٦ من سورة الشرح (السورة ٩٤).",
            explanationEn = "It appears in verses 5 and 6 of Surah Ash-Sharh (Surah 94).",
            difficulty = 2
        ),
        VerifiedQuizQuestion(
            id = "sq7",
            questionAr = "ما عدد آيات سورة النبأ أو سورة الناس؟ (اختر عدد آيات سورة الناس)",
            questionEn = "How many verses are in the final Surah of the Quran, Surah An-Nas (114)?",
            optionsAr = listOf("٥ آيات", "٦ آيات", "٤ آيات", "٧ آيات"),
            optionsEn = listOf("5 Ayahs", "6 Ayahs", "4 Ayahs", "7 Ayahs"),
            correctIndex = 1,
            explanationAr = "سورة الناس هي السورة ١١٤ وعدد آياتها ٦ آيات.",
            explanationEn = "Surah An-Nas (Surah 114) has 6 Ayahs.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "sq8",
            questionAr = "أي سورة في القرآن الكريم لا تبدأ بالبسملة؟",
            questionEn = "Which Surah in the Holy Quran does not begin with Bismillah?",
            optionsAr = listOf("سورة التوبة", "سورة الأنفال", "سورة النمل", "سورة يس"),
            optionsEn = listOf("Surah At-Tawbah", "Surah Al-Anfal", "Surah An-Naml", "Surah Ya-Sin"),
            correctIndex = 0,
            explanationAr = "سورة التوبة (السورة رقم ٩) هي الوحيدة التي لا تبدأ بالبسملة.",
            explanationEn = "Surah At-Tawbah (Surah 9) is the only Surah without an opening Bismillah.",
            difficulty = 2
        ),
        VerifiedQuizQuestion(
            id = "sq9",
            questionAr = "ما هي السورة التي تحتوي على بسملتين (في أولها وفي منتصفها)؟",
            questionEn = "Which Surah contains two instances of Bismillah (opening + inside the Surah)?",
            optionsAr = listOf("سورة النمل", "سورة النحل", "سورة القصص", "سورة مريم"),
            optionsEn = listOf("Surah An-Naml", "Surah An-Nahl", "Surah Al-Qasas", "Surah Maryam"),
            correctIndex = 0,
            explanationAr = "توجد البسملة الثانية في سورة النمل الآية ٣٠ في رسالة نبي الله سليمان عليه السلام.",
            explanationEn = "The second Bismillah appears in Surah An-Naml verse 30.",
            difficulty = 3
        )
    )

    val quranKnowledgeBank: List<VerifiedQuizQuestion> = listOf(
        VerifiedQuizQuestion(
            id = "qk1",
            questionAr = "كم عدد سور القرآن الكريم؟",
            questionEn = "How many Surahs are in the Holy Quran?",
            optionsAr = listOf("١١٠ سور", "١١٤ سورة", "١٢٠ سورة", "١١٢ سورة"),
            optionsEn = listOf("110 Surahs", "114 Surahs", "120 Surahs", "112 Surahs"),
            correctIndex = 1,
            explanationAr = "يتكون المصحف الشريف من ١١٤ سورة مرتبة من الفاتحة إلى الناس.",
            explanationEn = "The Mushaf contains 114 Surahs from Al-Faatiha to An-Nas.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "qk2",
            questionAr = "كم عدد أجزاء القرآن الكريم؟",
            questionEn = "How many Juz (parts) divide the Holy Quran?",
            optionsAr = listOf("٢٠ جزءاً", "٢٥ جزءاً", "٣٠ جزءاً", "٤٠ جزءاً"),
            optionsEn = listOf("20 Juz", "25 Juz", "30 Juz", "40 Juz"),
            correctIndex = 2,
            explanationAr = "يُقسم القرآن الكريم إلى ٣٠ جزءاً لتسهيل التلاوة الشهرية والختم.",
            explanationEn = "The Quran is divided into 30 Juz to facilitate daily/monthly reading.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "qk3",
            questionAr = "ما أطول سورة في القرآن الكريم؟",
            questionEn = "Which is the longest Surah in the Holy Quran?",
            optionsAr = listOf("سورة آل عمران", "سورة البقرة", "سورة النساء", "سورة المائدة"),
            optionsEn = listOf("Al Imran", "Al-Baqarah", "An-Nisa", "Al-Ma'idah"),
            correctIndex = 1,
            explanationAr = "سورة البقرة مدنية وعدد آياتها ٢٨٦ آية وهي أطول سور القرآن.",
            explanationEn = "Surah Al-Baqarah has 286 verses and is the longest Surah.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "qk4",
            questionAr = "في أي شهر نزل القرآن الكريم؟",
            questionEn = "In which Islamic month was the revelation of the Quran begun?",
            optionsAr = listOf("شعبان", "رمضان", "ذو الحجة", "محرم"),
            optionsEn = listOf("Sha'ban", "Ramadan", "Dhul-Hijjah", "Muharram"),
            correctIndex = 1,
            explanationAr = "قال تعالى: ﴿شَهْرُ رَمَضَانَ الَّذِي أُنزِلَ فِيهِ الْقُرْآنُ﴾.",
            explanationEn = "As stated in Surah Al-Baqarah (2:185): Ramadan.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "qk5",
            questionAr = "ما هي السورتان اللتان تُعرفان بالمعوذتين؟",
            questionEn = "Which two Surahs are known together as Al-Mu'awwidhatayn?",
            optionsAr = listOf("الفلق والناس", "الإخلاص والكوثر", "الكافرون والنصر", "العصر والتين"),
            optionsEn = listOf("Al-Falaq & An-Nas", "Al-Ikhlas & Al-Kawthar", "Al-Kafirun & An-Nasr", "Al-Asr & At-Tin"),
            correctIndex = 0,
            explanationAr = "المعوذتان هما سورة الفلق (١١٣) وسورة الناس (١١٤).",
            explanationEn = "Al-Falaq (113) and An-Nas (114) are Al-Mu'awwidhatayn.",
            difficulty = 2
        ),
        VerifiedQuizQuestion(
            id = "qk6",
            questionAr = "ما اسم السورة التي سُميت بقلب القرآن في بعض المأثور وتبدأ بـ «يس»؟",
            questionEn = "Which Surah opens with the letters «يس»?",
            optionsAr = listOf("سورة يس", "سورة طه", "سورة ق", "سورة ص"),
            optionsEn = listOf("Surah Ya-Sin", "Surah Ta-Ha", "Surah Qaf", "Surah Sad"),
            correctIndex = 0,
            explanationAr = "سورة يس هي السورة رقم ٣٦ في المصحف الشريف.",
            explanationEn = "Surah Ya-Sin is Surah 36 in the Quran.",
            difficulty = 2
        ),
        VerifiedQuizQuestion(
            id = "qk7",
            questionAr = "ما رقم آية الكرسي في سورة البقرة؟",
            questionEn = "What is the verse number of Ayat al-Kursi in Surah Al-Baqarah?",
            optionsAr = listOf("الآية ٢٥٠", "الآية ٢٥٥", "الآية ٢٨٦", "الآية ١٨٥"),
            optionsEn = listOf("Verse 250", "Verse 255", "Verse 286", "Verse 185"),
            correctIndex = 1,
            explanationAr = "آية الكرسي هي الآية ٢٥٥ من سورة البقرة.",
            explanationEn = "Ayat al-Kursi is verse 255 of Surah Al-Baqarah.",
            difficulty = 2
        ),
        VerifiedQuizQuestion(
            id = "qk8",
            questionAr = "ما اسم الليلة المباركة التي أُنزل فيها القرآن وهي خير من ألف شهر؟",
            questionEn = "What is the blessed night described as better than a thousand months?",
            optionsAr = listOf("ليلة القدر", "ليلة الجمعة", "أول محرم", "النصف من شعبان"),
            optionsEn = listOf("Laylat al-Qadr", "Friday night", "1st Muharram", "Mid-Sha'ban"),
            correctIndex = 0,
            explanationAr = "ذكرت سورة القدر: ﴿لَيْلَةُ الْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ﴾.",
            explanationEn = "Surah Al-Qadr states: Laylat al-Qadr is better than a thousand months.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "qk9",
            questionAr = "ما هو عدد آيات القرآن الكريم المتعارف عليه برواية حفص عن عاصم؟",
            questionEn = "What is the standard verse count of the Holy Quran in Hafs 'an Asim?",
            optionsAr = listOf("٦٢٣٦ آية", "٦٠٠٠ آية", "٦٦٦٦ آية", "٦١٠٠ آية"),
            optionsEn = listOf("6,236 Ayahs", "6,000 Ayahs", "6,666 Ayahs", "6,100 Ayahs"),
            correctIndex = 0,
            explanationAr = "عدد آيات المصحف الشريف برواية حفص هو ٦٢٣٦ آية.",
            explanationEn = "The Quran in the Hafs 'an Asim narration has 6,236 verses.",
            difficulty = 4
        ),
        VerifiedQuizQuestion(
            id = "qk10",
            questionAr = "كم عدد السجدات في القرآن الكريم (سجدات التلاوة)؟",
            questionEn = "How many places of prostration (Sajdah al-Tilawah) exist in the Quran (commonly counted)?",
            optionsAr = listOf("١٠ سجدات", "١٥ سجدة", "٧ سجدات", "٢٠ سجدة"),
            optionsEn = listOf("10", "15", "7", "20"),
            correctIndex = 1,
            explanationAr = "توجد ١٥ سجدة تلاوة في المصحف الشريف وفق رواية حفص.",
            explanationEn = "There are 15 marked places of prostration in the Hafs Mushaf.",
            difficulty = 5
        )
    )

    val islamicChallengeBank: List<VerifiedQuizQuestion> = listOf(
        VerifiedQuizQuestion(
            id = "ic1",
            questionAr = "كم عدد أركان الإسلام التي بُني عليها؟",
            questionEn = "How many Pillars of Islam are there?",
            optionsAr = listOf("٤ أركان", "٥ أركان", "٦ أركان", "٧ أركان"),
            optionsEn = listOf("4 Pillars", "5 Pillars", "6 Pillars", "7 Pillars"),
            correctIndex = 1,
            explanationAr = "أركان الإسلام خمسة: الشهادتان، إقام الصلاة، إيتاء الزكاة، صوم رمضان، وحج البيت لمن استطاع إليه سبيلاً.",
            explanationEn = "The 5 Pillars of Islam are Shahadah, Salah, Zakah, Sawm (Ramadan), and Hajj.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "ic2",
            questionAr = "كم عدد أركان الإيمان؟",
            questionEn = "How many Pillars of Faith (Iman) are there?",
            optionsAr = listOf("٥ أركان", "٦ أركان", "٤ أركان", "٧ أركان"),
            optionsEn = listOf("5 Pillars", "6 Pillars", "4 Pillars", "7 Pillars"),
            correctIndex = 1,
            explanationAr = "أركان الإيمان ستة: الإيمان بالله، وملائكته، وكتبه، ورسله، واليوم الآخر، والقدر خيره وشره.",
            explanationEn = "Belief in Allah, His angels, His books, His messengers, the Last Day, and Divine Decree.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "ic3",
            questionAr = "ما عدد فروض الوضوء الأساسية المذكورة في آية الوضوء (المائدة: ٦)؟",
            questionEn = "Which of these is an obligatory (Fard) step of Wudu?",
            optionsAr = listOf("السواك", "غسل الوجه واليدين للمرفقين ومسح الرأس وغسل الرجلين", "التكبير ثلاثاً", "الاستسقاء"),
            optionsEn = listOf("Siwak only", "Washing face, arms to elbows, wiping head, washing feet", "Reciting Tashahhud", "Standing only"),
            correctIndex = 1,
            explanationAr = "فروض الوضوء في سورة المائدة: غسل الوجه، واليدين إلى المرفقين، ومسح الرأس، وغسل الرجلين إلى الكعبين.",
            explanationEn = "Surah Al-Ma'idah 5:6 specifies washing the face, arms to elbows, wiping head, and washing feet to ankles.",
            difficulty = 2
        ),
        VerifiedQuizQuestion(
            id = "ic4",
            questionAr = "كم عدد ركعات الصلوات الخمس المفروضة في اليوم والليلة؟",
            questionEn = "What is the total number of obligatory Rak'ahs across all five daily prayers?",
            optionsAr = listOf("١٥ ركعة", "١٧ ركعة", "٢٠ ركعة", "١٢ ركعة"),
            optionsEn = listOf("15 Rak'ahs", "17 Rak'ahs", "20 Rak'ahs", "12 Rak'ahs"),
            correctIndex = 1,
            explanationAr = "الفجر (٢) + الظهر (٤) + العصر (٤) + المغرب (٣) + العشاء (٤) = ١٧ ركعة.",
            explanationEn = "Fajr (2) + Dhuhr (4) + Asr (4) + Maghrib (3) + Isha (4) = 17 Rak'ahs.",
            difficulty = 2
        ),
        VerifiedQuizQuestion(
            id = "ic5",
            questionAr = "في أي صلاة تُقرأ سورة الكهف وتُلقى الخطبتان أسبوعياً؟",
            questionEn = "Which weekly congregational prayer has two Khutbahs (sermons)?",
            optionsAr = listOf("صلاة الفجر", "صلاة الجمعة", "صلاة الوتر", "صلاة الضحى"),
            optionsEn = listOf("Fajr Prayer", "Jumu'ah (Friday) Prayer", "Witr Prayer", "Duha Prayer"),
            correctIndex = 1,
            explanationAr = "صلاة الجمعة ركعتان يسبقهما خطبتان، ويُستحب قراءة سورة الكهف يوم الجمعة.",
            explanationEn = "Jumu'ah prayer consists of 2 Rak'ahs preceded by two sermons.",
            difficulty = 3
        ),
        VerifiedQuizQuestion(
            id = "ic6",
            questionAr = "ما هو الدعاء المأثور الذي يُعرف بسيد الاستغفار؟",
            questionEn = "Which authentic phrase begins Sayyid al-Istighfar?",
            optionsAr = listOf("اللهم أنت ربي لا إله إلا أنت خلقتني وأنا عبدك", "سبحان الله وبحمده", "لا حول ولا قوة إلا بالله", "حسبي الله ونعم الوكيل"),
            optionsEn = listOf("Allāhumma Anta Rabbī lā ilāha illā Anta...", "Subḥānallāhi wa biḥamdih", "Lā ḥawla wa lā quwwata illā billāh", "Ḥasbunallāh"),
            correctIndex = 0,
            explanationAr = "رواه البخاري: «اللهم أنت ربي لا إله إلا أنت، خلقتني وأنا عبدك...».",
            explanationEn = "Narrated in Sahih Al-Bukhari 6306: 'Allāhumma Anta Rabbī lā ilāha illā Anta...'",
            difficulty = 4
        ),
        VerifiedQuizQuestion(
            id = "ic7",
            questionAr = "كم عدد الأشهر الحرم في التقويم الهجري؟",
            questionEn = "How many Sacred Months (Al-Ashhur Al-Hurum) are in the Hijri calendar?",
            optionsAr = listOf("شهران", "٣ أشهر", "٤ أشهر", "٥ أشهر"),
            optionsEn = listOf("2 months", "3 months", "4 months", "5 months"),
            correctIndex = 2,
            explanationAr = "الأشهر الحرم أربعة: ذو القعدة، وذو الحجة، والمحرم، ورجب (التوبة: ٣٦).",
            explanationEn = "Four Sacred Months: Dhul-Qa'dah, Dhul-Hijjah, Muharram, and Rajab (Quran 9:36).",
            difficulty = 5
        )
    )

    val prophetsQuizBank: List<VerifiedQuizQuestion> = listOf(
        VerifiedQuizQuestion(
            id = "pq1",
            questionAr = "من هو أول الأنبياء وأبو البشر؟",
            questionEn = "Who was the first Prophet and the father of humanity?",
            optionsAr = listOf("نوح عليه السلام", "آدم عليه السلام", "إبراهيم عليه السلام", "إدريس عليه السلام"),
            optionsEn = listOf("Nuh (AS)", "Adam (AS)", "Ibrahim (AS)", "Idris (AS)"),
            correctIndex = 1,
            explanationAr = "آدم عليه السلام هو أول الأنبياء وأبو البشر جميعاً.",
            explanationEn = "Prophet Adam (AS) was the first human and prophet.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "pq2",
            questionAr = "من هو النبي الذي بنى السفينة بأمر الله ونجا مع المؤمنين؟",
            questionEn = "Which Prophet built the Ark by Allah's command?",
            optionsAr = listOf("هود عليه السلام", "نوح عليه السلام", "صالح عليه السلام", "لوط عليه السلام"),
            optionsEn = listOf("Hud (AS)", "Nuh (AS)", "Salih (AS)", "Lut (AS)"),
            correctIndex = 1,
            explanationAr = "أمر الله نبيّه نوحاً عليه السلام بصنع الفلك فنجا والمؤمنون.",
            explanationEn = "Prophet Nuh (AS) constructed the Ark under Allah's revelation.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "pq3",
            questionAr = "من النبي الملقب بخليل الله الذي بنى الكعبة مع ابنه إسماعيل؟",
            questionEn = "Which Prophet is honored as Khalilullah and raised the foundations of the Kaaba with Isma'il?",
            optionsAr = listOf("موسى عليه السلام", "داود عليه السلام", "إبراهيم عليه السلام", "يوسف عليه السلام"),
            optionsEn = listOf("Musa (AS)", "Dawud (AS)", "Ibrahim (AS)", "Yusuf (AS)"),
            correctIndex = 2,
            explanationAr = "رفع إبراهيم وإسماعيل عليهما السلام القواعد من البيت الحرام (البقرة: ١٢٧).",
            explanationEn = "Ibrahim (AS) and Isma'il (AS) raised the foundations of the Sacred House (Quran 2:127).",
            difficulty = 2
        ),
        VerifiedQuizQuestion(
            id = "pq4",
            questionAr = "من النبي الذي كلمه الله تكليماً وأُنزل عليه التوراة؟",
            questionEn = "Which Prophet spoke directly with Allah (Kalimullah) and received the Torah?",
            optionsAr = listOf("عيسى عليه السلام", "موسى عليه السلام", "زكريا عليه السلام", "يحيى عليه السلام"),
            optionsEn = listOf("Isa (AS)", "Musa (AS)", "Zakariyya (AS)", "Yahya (AS)"),
            correctIndex = 1,
            explanationAr = "قال تعالى: ﴿وَكَلَّمَ اللَّهُ مُوسَىٰ تَكْلِيمًا﴾.",
            explanationEn = "Quran 4:164 states Allah spoke directly to Musa (AS).",
            difficulty = 2
        ),
        VerifiedQuizQuestion(
            id = "pq5",
            questionAr = "من هم أولو العزم من الرسل الخمسة؟",
            questionEn = "Who are the five Ulu al-'Azm (Messengers of Firm Resolve)?",
            optionsAr = listOf(
                "نوح، إبراهيم، موسى، عيسى، محمد عليهم السلام",
                "آدم، هود، صالح، يوسف، سليمان",
                "داود، سليمان، يونس، أيوب، زكريا",
                "إسماعيل، إسحاق، يعقوب، يحيى، هارون"
            ),
            optionsEn = listOf(
                "Nuh, Ibrahim, Musa, Isa, and Muhammad (PBUT)",
                "Adam, Hud, Salih, Yusuf, Sulayman",
                "Dawud, Sulayman, Yunus, Ayyub, Zakariyya",
                "Isma'il, Ishaq, Ya'qub, Yahya, Harun"
            ),
            correctIndex = 0,
            explanationAr = "أولو العزم من الرسل خمسة: نوح وإبراهيم وموسى وعيسى ومحمد صلى الله عليه وسلم.",
            explanationEn = "The five Ulu al-'Azm are Nuh, Ibrahim, Musa, Isa, and Muhammad (peace be upon them).",
            difficulty = 3
        ),
        VerifiedQuizQuestion(
            id = "pq6",
            questionAr = "ما السورة التي سُميت بسورة يوسف وذكرت قصته كاملة بأحسن القصص؟",
            questionEn = "How many verses are in Surah Yusuf, which narrates his story in full?",
            optionsAr = listOf("٩٠ آية", "١١١ آية", "٩٩ آية", "١٢٠ آية"),
            optionsEn = listOf("90 Ayahs", "111 Ayahs", "99 Ayahs", "120 Ayahs"),
            correctIndex = 1,
            explanationAr = "سورة يوسف ترتيبها ١٢ وعدد آياتها ١١١ آية.",
            explanationEn = "Surah Yusuf (Surah 12) has 111 verses.",
            difficulty = 4
        )
    )

    val seerahChallengeBank: List<VerifiedQuizQuestion> = listOf(
        VerifiedQuizQuestion(
            id = "sc1",
            questionAr = "في أي مدينة وُلد النبي محمد صلى الله عليه وسلم؟",
            questionEn = "In which city was Prophet Muhammad ﷺ born?",
            optionsAr = listOf("المدينة المنورة", "مكة المكرمة", "الطائف", "القدس"),
            optionsEn = listOf("Madinah", "Makkah", "Taif", "Jerusalem"),
            correctIndex = 1,
            explanationAr = "وُلد النبي محمد صلى الله عليه وسلم في مكة المكرمة في عام الفيل.",
            explanationEn = "Prophet Muhammad ﷺ was born in Makkah in the Year of the Elephant.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "sc2",
            questionAr = "ما اسم الغار الذي كان يتعبد فيه النبي ﷺ ونزل فيه الوحي أول مرة؟",
            questionEn = "Which cave did Prophet Muhammad ﷺ receive the first revelation in?",
            optionsAr = listOf("غار ثور", "غار حراء", "غار أحد", "جبل عرفة"),
            optionsEn = listOf("Cave of Thawr", "Cave of Hira", "Cave of Uhud", "Mount Arafah"),
            correctIndex = 1,
            explanationAr = "نزل جبريل عليه السلام بأولى آيات سورة العلق في غار حراء بجبل النور.",
            explanationEn = "Angel Jibril brought the first verses of Surah Al-'Alaq in the Cave of Hira.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "sc3",
            questionAr = "من هو الصديق الذي رافق النبي صلى الله عليه وسلم في هجرته إلى المدينة؟",
            questionEn = "Which Companion accompanied the Prophet ﷺ during the Hijrah to Madinah?",
            optionsAr = listOf("عمر بن الخطاب رضي الله عنه", "أبو بكر الصديق رضي الله عنه", "عثمان بن عفان رضي الله عنه", "علي بن أبي طالب رضي الله عنه"),
            optionsEn = listOf("Umar ibn al-Khattab (RA)", "Abu Bakr as-Siddiq (RA)", "Uthman ibn Affan (RA)", "Ali ibn Abi Talib (RA)"),
            correctIndex = 1,
            explanationAr = "رافق أبو بكر الصديق رضي الله عنه رسول الله ﷺ في الهجرة وغار ثور.",
            explanationEn = "Abu Bakr as-Siddiq (RA) accompanied the Prophet ﷺ in the Hijrah and the Cave of Thawr.",
            difficulty = 2
        ),
        VerifiedQuizQuestion(
            id = "sc4",
            questionAr = "في أي سنة هجرية وقعت غزوة بدر الكبرى؟",
            questionEn = "In which Hijri year did the Battle of Badr take place?",
            optionsAr = listOf("١ هـ", "٢ هـ", "٥ هـ", "٨ هـ"),
            optionsEn = listOf("1 AH", "2 AH", "5 AH", "8 AH"),
            correctIndex = 1,
            explanationAr = "وقعت غزوة بدر الكبرى في السابع عشر من رمضان سنة ٢ هـ.",
            explanationEn = "Badr occurred in Ramadan of the 2nd year of Hijrah (2 AH).",
            difficulty = 3
        ),
        VerifiedQuizQuestion(
            id = "sc5",
            questionAr = "في أي سنة هجرية كان فتح مكة المكرمة؟",
            questionEn = "In which Hijri year did the Conquest of Makkah (Fath Makkah) happen?",
            optionsAr = listOf("٦ هـ", "٨ هـ", "١٠ هـ", "٤ هـ"),
            optionsEn = listOf("6 AH", "8 AH", "10 AH", "4 AH"),
            correctIndex = 1,
            explanationAr = "كان فتح مكة في شهر رمضان من السنة الثامنة للهجرة.",
            explanationEn = "The Conquest of Makkah took place in Ramadan 8 AH.",
            difficulty = 4
        )
    )

    val hadithChallengeBank: List<VerifiedQuizQuestion> = listOf(
        VerifiedQuizQuestion(
            id = "hc1",
            questionAr = "أكمل الحديث الصحيح: «إنما الأعمال بالنيات، وإنما لكل امرئ ما ...»",
            questionEn = "Complete the authentic Hadith: 'Actions are only by intentions, and every person shall have only what they...'",
            optionsAr = listOf("عمل", "نوى", "تمنى", "قال"),
            optionsEn = listOf("worked", "intended", "wished", "said"),
            correctIndex = 1,
            explanationAr = "متفق عليه (البخاري رقم ١ ومسلم ١٩٠٧): «إنما الأعمال بالنيات، وإنما لكل امرئ ما نوى».",
            explanationEn = "Agreed upon (Bukhari #1, Muslim #1907): '...only what they intended.'",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "hc2",
            questionAr = "في أي كتاب يبدأ الإمام النووي كتابه «الأربعين النووية»؟",
            questionEn = "What is the first Hadith in Imam an-Nawawi's Forty Hadith collection?",
            optionsAr = listOf("حديث جبريل", "إنما الأعمال بالنيات", "الدين النصيحة", "من حسن إسلام المرء"),
            optionsEn = listOf("Hadith Jibril", "Actions are by intentions", "Religion is sincerity", "Leaving what does not concern"),
            correctIndex = 1,
            explanationAr = "استهل الإمام النووي رحمه الله الأربعين النووية بحديث «إنما الأعمال بالنيات».",
            explanationEn = "Imam an-Nawawi began his 40 Hadith with 'Innama al-a'malu bin-niyyat'.",
            difficulty = 2
        ),
        VerifiedQuizQuestion(
            id = "hc3",
            questionAr = "ما معنى قول النبي ﷺ في الصحيحين: «خيركم من تعلم القرآن وعلمه»؟",
            questionEn = "According to Sahih al-Bukhari (5027), who are the best among the community?",
            optionsAr = listOf(
                "من تعلم القرآن وعلّمه",
                "من أكثر المال",
                "من أطال السفر",
                "من أكثر الخصام"
            ),
            optionsEn = listOf(
                "Those who learn the Quran and teach it",
                "Those who gather wealth",
                "Those who travel most",
                "Those who debate most"
            ),
            correctIndex = 0,
            explanationAr = "رواه البخاري (٥٠٢٧): «خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ».",
            explanationEn = "Narrated in Sahih al-Bukhari (5027): 'The best of you are those who learn the Quran and teach it.'",
            difficulty = 2
        ),
        VerifiedQuizQuestion(
            id = "hc4",
            questionAr = "كم عدد كتب الحديث الستة المشهورة (الكتب الستة / أمهات الحديث)؟",
            questionEn = "How many major canonical Hadith collections make up Al-Kutub as-Sittah?",
            optionsAr = listOf("٤ كتب", "٦ كتب", "٨ كتب", "١٠ كتب"),
            optionsEn = listOf("4 books", "6 books", "8 books", "10 books"),
            correctIndex = 1,
            explanationAr = "الكتب الستة هي: صحيح البخاري، صحيح مسلم، سنن أبي داود، جامع الترمذي، سنن النسائي، وسنن ابن ماجه.",
            explanationEn = "The Six Books are Bukhari, Muslim, Abu Dawud, Tirmidhi, Nasa'i, and Ibn Majah.",
            difficulty = 3
        ),
        VerifiedQuizQuestion(
            id = "hc5",
            questionAr = "ما اسم الكلمة التي قال عنها النبي ﷺ في صحيح البخاري: «كلمتان خفيفتان على اللسان ثقيلتان في الميزان...»؟",
            questionEn = "Which two phrases are 'light on the tongue, heavy on the Scale' in Sahih al-Bukhari?",
            optionsAr = listOf(
                "سبحان الله وبحمده، سبحان الله العظيم",
                "لا حول ولا قوة إلا بالله",
                "أستغفر الله وأتوب إليه",
                "الله أكبر كبيرا"
            ),
            optionsEn = listOf(
                "SubhanAllahi wa bihamdihi, SubhanAllahil-'Azim",
                "La hawla wa la quwwata illa billah",
                "Astaghfirullah wa atubu ilayh",
                "Allahu Akbar kabira"
            ),
            correctIndex = 0,
            explanationAr = "آخر حديث في صحيح البخاري (٧٥٦٣): «سبحان الله وبحمده، سبحان الله العظيم».",
            explanationEn = "Concluding Hadith of Sahih al-Bukhari (7563): SubhanAllahi wa bihamdihi, SubhanAllahil-'Azim.",
            difficulty = 3
        )
    )

    val kidsChallengeBank: List<VerifiedQuizQuestion> = listOf(
        VerifiedQuizQuestion(
            id = "kc1",
            questionAr = "ماذا نقول قبل أن نبدأ في الأكل أو الشرب؟",
            questionEn = "What do we say before starting to eat or drink?",
            optionsAr = listOf("الحمد لله", "بسم الله", "سبحان الله", "السلام عليكم"),
            optionsEn = listOf("Alhamdulillah", "Bismillah", "SubhanAllah", "As-salamu alaykum"),
            correctIndex = 1,
            explanationAr = "علّمنا النبي ﷺ: «سمّ الله، وكل بيمينك» أي نقول بسم الله.",
            explanationEn = "The Prophet ﷺ taught us to say Bismillah and eat with the right hand.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "kc2",
            questionAr = "بأي يد نأكل ونشرب اتباعاً لسنة النبي ﷺ؟",
            questionEn = "Which hand should we eat and drink with following the Sunnah?",
            optionsAr = listOf("اليد اليسرى", "اليد اليمنى", "أي يد", "كلتا اليدين معاً"),
            optionsEn = listOf("Left hand", "Right hand", "Either hand", "Both hands"),
            correctIndex = 1,
            explanationAr = "نأكل ونشرب باليد اليمنى اتباعاً للهدي النبوي.",
            explanationEn = "Following the Prophetic Sunnah, we eat and drink with our right hand.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "kc3",
            questionAr = "كم عدد الصلوات المفروضة في كل يوم وليلة؟",
            questionEn = "How many obligatory daily prayers do Muslims pray every day?",
            optionsAr = listOf("٣ صلوات", "٥ صلوات", "٧ صلوات", "٤ صلوات"),
            optionsEn = listOf("3 prayers", "5 prayers", "7 prayers", "4 prayers"),
            correctIndex = 1,
            explanationAr = "الصلوات المفروضة خمس: الفجر والظهر والعصر والمغرب والعشاء.",
            explanationEn = "Five daily prayers: Fajr, Dhuhr, Asr, Maghrib, and Isha.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "kc4",
            questionAr = "ما هي التحية الإسلامية الجميلة عندما نلتقي بالمسلمين؟",
            questionEn = "What is the beautiful Islamic greeting when meeting fellow Muslims?",
            optionsAr = listOf("السلام عليكم ورحمة الله وبركاته", "صباح النور فقط", "مرحبا فقط", "وداعاً"),
            optionsEn = listOf("As-salamu alaykum wa rahmatullahi wa barakatuh", "Good day only", "Hey", "Goodbye"),
            correctIndex = 0,
            explanationAr = "تحية الإسلام هي: السلام عليكم ورحمة الله وبركاته.",
            explanationEn = "The Islamic greeting spreads peace: As-salamu alaykum.",
            difficulty = 1
        ),
        VerifiedQuizQuestion(
            id = "kc5",
            questionAr = "ما هو أفضل شهر نصوم فيه من الفجر إلى المغرب؟",
            questionEn = "What is the blessed month in which Muslims fast from dawn to sunset?",
            optionsAr = listOf("شهر شوال", "شهر رمضان", "شهر صفر", "شهر رجب"),
            optionsEn = listOf("Shawwal", "Ramadan", "Safar", "Rajab"),
            correctIndex = 1,
            explanationAr = "شهر رمضان المبارك هو الشهر التاسع في التقويم الهجري وشهر الصيام والقرآن.",
            explanationEn = "Ramadan is the 9th Hijri month, the month of fasting and the Quran.",
            difficulty = 1
        )
    )

    private fun ayah(inSurah: Int, global: Int, ar: String, en: String): AyahItem = AyahItem(
        numberInSurah = inSurah,
        globalNumber = global,
        arabicText = ar,
        englishTranslation = en,
        arabicTafsir = "",
        audioUrl = ""
    )
}
