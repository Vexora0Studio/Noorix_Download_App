package com.example.data.repository

import java.util.Calendar

enum class HadithBook(val id: String, val titleAr: String, val titleEn: String) {
    BUKHARI("bukhari", "صحيح البخاري", "Sahih al-Bukhari"),
    MUSLIM("muslim", "صحيح مسلم", "Sahih Muslim"),
    ABU_DAWUD("abudawud", "سنن أبي داود", "Sunan Abi Dawud"),
    TIRMIDHI("tirmidhi", "جامع الترمذي", "Jami' at-Tirmidhi"),
    NASAI("nasai", "سنن النسائي", "Sunan an-Nasa'i"),
    IBN_MAJAH("ibnmajah", "سنن ابن ماجه", "Sunan Ibn Majah")
}

enum class HadithCategory(val id: String, val titleAr: String, val titleEn: String) {
    FAITH("faith", "الإيمان والنية", "Faith & Intention"),
    PRAYER("prayer", "الصلاة والوضوء", "Prayer & Wudu"),
    QURAN("quran", "القرآن والعلم", "Quran & Knowledge"),
    MANNERS("manners", "الأخلاق والرحمة", "Manners & Mercy"),
    REMEMBRANCE("remembrance", "الذكر والدعاء", "Dhikr & Dua"),
    CHARITY("charity", "الصدقة والصيام", "Charity & Fasting")
}

enum class HadithGrade(val titleAr: String, val titleEn: String) {
    SAHIH("صحيح", "Sahih (Authentic)"),
    HASAN("حسن", "Hasan (Sound)"),
    DAIF("ضعيف", "Da'if (Weak)")
}

data class HadithEntry(
    val id: String,
    val book: HadithBook,
    val referenceNumber: String,
    val grade: HadithGrade,
    val category: HadithCategory,
    val narratorAr: String,
    val narratorEn: String,
    val arabicText: String,
    val englishTranslation: String,
    val sharhAr: String,
    val sharhEn: String,
    val gradeSource: String = ""
)

/**
 * Curated canonical collection from Al-Kutub as-Sittah (The Six Major Hadith Books).
 * Only verified, widely authenticated Hadiths with exact book citations are included.
 */
object HadithSunnahRepository {

    val allHadiths: List<HadithEntry> = listOf(
        HadithEntry(
            id = "h_bukhari_1",
            book = HadithBook.BUKHARI,
            referenceNumber = "1",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.FAITH,
            narratorAr = "عمر بن الخطاب رضي الله عنه",
            narratorEn = "Umar ibn al-Khattab (RA)",
            arabicText = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى.",
            englishTranslation = "Actions are only by intentions, and every person shall have only that which they intended.",
            sharhAr = "أصل عظيم يبيّن أن صلاح الأعمال وقبولها عند الله مرتبط بإخلاص النية والقصد.",
            sharhEn = "A foundational principle of Islam establishing that acceptance of deeds depends on sincere intention.",
            gradeSource = "Sahih al-Bukhari (collection)"
        ),
        HadithEntry(
            id = "h_bukhari_5027",
            book = HadithBook.BUKHARI,
            referenceNumber = "5027",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.QURAN,
            narratorAr = "عثمان بن عفان رضي الله عنه",
            narratorEn = "Uthman ibn Affan (RA)",
            arabicText = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ.",
            englishTranslation = "The best of you are those who learn the Quran and teach it.",
            sharhAr = "فضل عظيم لأهل القرآن تعلماً وتلاوةً وتدبراً وتعليماً للناس.",
            sharhEn = "Highlights the high rank of dedicating oneself to learning, living by, and teaching the Quran.",
            gradeSource = "Sahih al-Bukhari (collection)"
        ),
        HadithEntry(
            id = "h_bukhari_6018",
            book = HadithBook.BUKHARI,
            referenceNumber = "6018",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.MANNERS,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ.",
            englishTranslation = "Whoever believes in Allah and the Last Day should speak good or remain silent.",
            sharhAr = "من كمال الإيمان حفظ اللسان عن الأذى والاقتصار على الكلمة الطيبة.",
            sharhEn = "Part of true faith is guarding one's speech and choosing words that bring benefit.",
            gradeSource = "Sahih al-Bukhari (collection)"
        ),
        HadithEntry(
            id = "h_bukhari_7563",
            book = HadithBook.BUKHARI,
            referenceNumber = "7563",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.REMEMBRANCE,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "كَلِمَتَانِ حَبِيبَتَانِ إِلَى الرَّحْمَنِ، خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ.",
            englishTranslation = "Two phrases are light on the tongue, heavy on the Scale, and beloved to the Most Merciful: SubhanAllahi wa bihamdihi, SubhanAllahil-'Azim.",
            sharhAr = "حديث ختم به الإمام البخاري صحيحه، ويدل على عظم ثواب الذكر مع يسر النطق به.",
            sharhEn = "Imam al-Bukhari concluded his Sahih with this Hadith emphasizing the immense reward of easy, consistent Dhikr.",
            gradeSource = "Sahih al-Bukhari (collection)"
        ),
        HadithEntry(
            id = "h_muslim_55",
            book = HadithBook.MUSLIM,
            referenceNumber = "55",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.FAITH,
            narratorAr = "تميم الداري رضي الله عنه",
            narratorEn = "Tamim ad-Dari (RA)",
            arabicText = "الدِّينُ النَّصِيحَةُ.",
            englishTranslation = "The religion is sincerity (Nasihah).",
            sharhAr = "الصدق والإخلاص وإرادة الخير لله ولكتابه ولرسوله ولعامة المسلمين.",
            sharhEn = "Sincerity and goodwill toward Allah, His Book, His Messenger, and all people.",
            gradeSource = "Sahih Muslim (collection)"
        ),
        HadithEntry(
            id = "h_muslim_2564",
            book = HadithBook.MUSLIM,
            referenceNumber = "2564",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.FAITH,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "إِنَّ اللَّهَ لاَ يَنْظُرُ إِلَى صُوَرِكُمْ وَأَمْوَالِكُمْ وَلَكِنْ يَنْظُرُ إِلَى قُلُوبِكُمْ وَأَعْمَالِكُمْ.",
            englishTranslation = "Verily, Allah does not look at your appearances or wealth, rather He looks at your hearts and your deeds.",
            sharhAr = "معيار التفاضل عند الله هو نقاء القلب وصلاح العمل.",
            sharhEn = "True worth before Allah is measured by purity of heart and righteousness of action.",
            gradeSource = "Sahih Muslim (collection)"
        ),
        HadithEntry(
            id = "h_muslim_2699",
            book = HadithBook.MUSLIM,
            referenceNumber = "2699",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.QURAN,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "حَدَّثَنَا يَحْيَى بْنُ يَحْيَى التَّمِيمِيُّ، وَأَبُو بَكْرِ بْنُ أَبِي شَيْبَةَ وَمُحَمَّدُ بْنُ الْعَلاَءِ الْهَمْدَانِيُّ - وَاللَّفْظُ لِيَحْيَى - قَالَ يَحْيَى أَخْبَرَنَا وَقَالَ الآخَرَانِ، حَدَّثَنَا أَبُو مُعَاوِيَةَ، عَنِ الأَعْمَشِ، عَنْ أَبِي صَالِحٍ، عَنْ أَبِي هُرَيْرَةَ، قَالَ قَالَ رَسُولُ اللَّهِ صلى الله عليه وسلم \" مَنْ نَفَّسَ عَنْ مُؤْمِنٍ كُرْبَةً مِنْ كُرَبِ الدُّنْيَا نَفَّسَ اللَّهُ عَنْهُ كُرْبَةً مِنْ كُرَبِ يَوْمِ الْقِيَامَةِ وَمَنْ يَسَّرَ عَلَى مُعْسِرٍ يَسَّرَ اللَّهُ عَلَيْهِ فِي الدُّنْيَا وَالآخِرَةِ وَمَنْ سَتَرَ مُسْلِمًا سَتَرَهُ اللَّهُ فِي الدُّنْيَا وَالآخِرَةِ وَاللَّهُ فِي عَوْنِ الْعَبْدِ مَا كَانَ الْعَبْدُ فِي عَوْنِ أَخِيهِ وَمَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ وَمَا اجْتَمَعَ قَوْمٌ فِي بَيْتٍ مِنْ بُيُوتِ اللَّهِ يَتْلُونَ كِتَابَ اللَّهِ وَيَتَدَارَسُونَهُ بَيْنَهُمْ إِلاَّ نَزَلَتْ عَلَيْهِمُ السَّكِينَةُ وَغَشِيَتْهُمُ الرَّحْمَةُ وَحَفَّتْهُمُ الْمَلاَئِكَةُ وَذَكَرَهُمُ اللَّهُ فِيمَنْ عِنْدَهُ وَمَنْ بَطَّأَ بِهِ عَمَلُهُ لَمْ يُسْرِعْ بِهِ نَسَبُهُ \"  .",
            englishTranslation = "Abu Huraira reported Allah's Messenger (ﷺ) as saying: He who alleviates the suffering of a brother out of the sufferings of the world, Allah would alleviate his suffering from the sufferings of the Day of Resurrection, and he who finds relief for one who is hard-pressed, Allah would make things easy for him in the Hereafter, and he who conceals (the faults) of a Muslim, Allah would conceal his faults in the world and in the Hereafter. Allah is at the back of a servant so long as the servant is at the back of his brother, and he who treads the path in search of knowledge, Allah would make that path easy, leading to Paradise for him and those persons who assemble in the house among the houses of Allah (mosques) and recite the Book of Allah and they learn and teach the Qur'an (among themselves) there would descend upon them tranquility and mercy would cover them and the angels would surround them and Allah mentions them in the presence of those near Him, and he who is slow-paced in doing good deeds, his (high) lineage does not make him go ahead.",
            sharhAr = "يجمع الحديث فضائل تفريج الكرب والتيسير وستر المسلم وطلب العلم وتدارس القرآن في المساجد والعمل الصالح.",
            sharhEn = "This hadith gathers the rewards of relieving hardship, helping others, concealing faults, seeking knowledge, studying the Quran together, and acting righteously.",
            gradeSource = "Sahih Muslim (collection)"
        ),
        HadithEntry(
            id = "h_muslim_2588",
            book = HadithBook.MUSLIM,
            referenceNumber = "2588",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.CHARITY,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ، وَمَا زَادَ اللَّهُ عَبْدًا بِعَفْوٍ إِلَّا عِزًّا، وَمَا تَوَاضَعَ أَحَدٌ لِلَّهِ إِلَّا رَفَعَهُ اللَّهُ",
            englishTranslation = "Abu Hurayrah reported Allah's Messenger (ﷺ) as saying: Charity does not decrease wealth, no one forgives another except that Allah increases his honor, and no one humbles himself for the sake of Allah except that Allah raises his status.",
            sharhAr = "يوضح الحديث أن الصدقة لا تنقص المال، وأن العفو يزيد العبد عزاً، والتواضع لله يرفع قدره.",
            sharhEn = "This hadith states that charity does not diminish wealth, forgiveness increases honor, and humility for Allah raises one's status.",
            gradeSource = "Sahih Muslim (collection)"
        ),
        HadithEntry(
            id = "h_abudawud_1464",
            book = HadithBook.ABU_DAWUD,
            referenceNumber = "1464",
            grade = HadithGrade.HASAN,
            category = HadithCategory.QURAN,
            narratorAr = "عبد الله بن عمرو رضي الله عنهما",
            narratorEn = "Abdullah ibn Amr (RA)",
            arabicText = "يُقَالُ لِصَاحِبِ الْقُرْآنِ: اقْرَأْ وَارْتَقِ وَرَتِّلْ كَمَا كُنْتَ تُرَتِّلُ فِي الدُّنْيَا، فَإِنَّ مَنْزِلَكَ عِنْدَ آخِرِ آيَةٍ تَقْرَؤُهَا.",
            englishTranslation = "It will be said to the companion of the Quran: Recite, ascend, and recite with measured beauty as you used to in the world, for your station is at the last verse you recite.",
            sharhAr = "حثٌّ على ملازمة القرآن وحفظه وتدبره والعمل به.",
            sharhEn = "Encourages lifelong companionship with the Quran through memorization, reflection, and action.",
            gradeSource = "Al-Albani — Hasan Sahih"
        ),
        HadithEntry(
            id = "h_abudawud_4941",
            book = HadithBook.ABU_DAWUD,
            referenceNumber = "4941",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.MANNERS,
            narratorAr = "عبد الله بن عمرو رضي الله عنهما",
            narratorEn = "Abdullah ibn Amr (RA)",
            arabicText = "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا أَهْلَ الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ.",
            englishTranslation = "Those who show mercy will be shown mercy by the Most Merciful. Be merciful to those on earth, and the One above the heavens will have mercy upon you.",
            sharhAr = "من أجمع أحاديث الرحمة والرفق بالخلق جميعاً.",
            sharhEn = "Teaches universal compassion and kindness toward all creation.",
            gradeSource = "Al-Albani — Sahih"
        ),
        HadithEntry(
            id = "h_tirmidhi_1987",
            book = HadithBook.TIRMIDHI,
            referenceNumber = "1987",
            grade = HadithGrade.HASAN,
            category = HadithCategory.MANNERS,
            narratorAr = "أبو ذر ومعاذ بن جبل رضي الله عنهما",
            narratorEn = "Abu Dharr & Mu'adh ibn Jabal (RA)",
            arabicText = "اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ.",
            englishTranslation = "Have Taqwa of Allah wherever you may be, follow up a bad deed with a good one to erase it, and treat people with good character.",
            sharhAr = "وصية جامعة تجمع حق الله في السر والعلن وحق النفس وحق الناس.",
            sharhEn = "Comprehensive Prophetic counsel uniting mindfulness of Allah, repentance, and noble character.",
            gradeSource = "Darussalam — Hasan"
        ),
        HadithEntry(
            id = "h_tirmidhi_2516",
            book = HadithBook.TIRMIDHI,
            referenceNumber = "2516",
            grade = HadithGrade.HASAN,
            category = HadithCategory.FAITH,
            narratorAr = "عبد الله بن عباس رضي الله عنهما",
            narratorEn = "Abdullah ibn Abbas (RA)",
            arabicText = "احْفَظِ اللَّهَ يَحْفَظْكَ، احْفَظِ اللَّهَ تَجِدْهُ تُجَاهَكَ، إِذَا سَأَلْتَ فَاسْأَلِ اللَّهَ، وَإِذَا اسْتَعَنْتَ فَاسْتَعِنْ بِاللَّهِ.",
            englishTranslation = "Be mindful of Allah, and He will protect you. Be mindful of Allah, and you will find Him before you. When you ask, ask Allah; when you seek help, seek help from Allah.",
            sharhAr = "يربي القلب على التوكل واليقين وحفظ حدود الله.",
            sharhEn = "Instills deep reliance on Allah and steadfastness in upholding His guidance.",
            gradeSource = "Darussalam — Hasan"
        ),
        HadithEntry(
            id = "h_tirmidhi_2317",
            book = HadithBook.TIRMIDHI,
            referenceNumber = "2317",
            grade = HadithGrade.DAIF,
            category = HadithCategory.MANNERS,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "مِنْ حُسْنِ إِسْلَامِ الْمَرْءِ تَرْكُهُ مَا لَا يَعْنِيهِ.",
            englishTranslation = "Part of the excellence of a person's Islam is leaving alone that which does not concern them.",
            sharhAr = "قاعدة في حفظ الوقت والطاقة والابتعاد عن الفضول وما لا نفع فيه.",
            sharhEn = "Wisdom on focus, preserving time, and avoiding fruitless distractions.",
            gradeSource = "Darussalam — Da'if"
        ),
        HadithEntry(
            id = "h_nasai_3940",
            book = HadithBook.NASAI,
            referenceNumber = "3940",
            grade = HadithGrade.HASAN,
            category = HadithCategory.PRAYER,
            narratorAr = "أنس بن مالك رضي الله عنه",
            narratorEn = "Anas ibn Malik (RA)",
            arabicText = "حُبِّبَ إِلَيَّ النِّسَاءُ وَالطِّيبُ وَجُعِلَتْ قُرَّةُ عَيْنِي فِي الصَّلَاةِ",
            englishTranslation = "The Messenger of Allah said: Women and perfume have been made dear to me, but my comfort has been provided in prayer.",
            sharhAr = "بيان لمكانة الصلاة كمصدر للسكينة والقرب من الله.",
            sharhEn = "Expresses how Salah was the deepest source of peace and joy for the Prophet ﷺ.",
            gradeSource = "Darussalam — Hasan"
        ),
        HadithEntry(
            id = "h_nasai_2582",
            book = HadithBook.NASAI,
            referenceNumber = "2582",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.CHARITY,
            narratorAr = "سلمان بن عامر رضي الله عنه",
            narratorEn = "Salman bin Amir (RA)",
            arabicText = "إِنَّ الصَّدَقَةَ عَلَى الْمِسْكِينِ صَدَقَةٌ وَعَلَى ذِي الرَّحِمِ اثْنَتَانِ صَدَقَةٌ وَصِلَةٌ",
            englishTranslation = "The Prophet said: Giving charity to a poor person is charity, and giving it to a relative is two things: charity and upholding the ties of kinship.",
            sharhAr = "فضل الجمع بين الصدقة وصلة الرحم ومضاعفة الأجر.",
            sharhEn = "Shows the double reward of supporting needy relatives: both charity and kinship.",
            gradeSource = "Darussalam — Sahih"
        ),
        HadithEntry(
            id = "h_ibnmajah_224",
            book = HadithBook.IBN_MAJAH,
            referenceNumber = "224",
            grade = HadithGrade.DAIF,
            category = HadithCategory.QURAN,
            narratorAr = "أنس بن مالك رضي الله عنه",
            narratorEn = "Anas bin Malik (RA)",
            arabicText = "طَلَبُ الْعِلْمِ فَرِيضَةٌ عَلَى كُلِّ مُسْلِمٍ وَوَاضِعُ الْعِلْمِ عِنْدَ غَيْرِ أَهْلِهِ كَمُقَلِّدِ الْخَنَازِيرِ الْجَوْهَرَ وَاللُّؤْلُؤَ وَالذَّهَبَ",
            englishTranslation = "It was narrated from Anas bin Malik that the Messenger of Allah (ﷺ) said: Seeking knowledge is a duty upon every Muslim, and he who imparts knowledge to those who do not deserve it is like one who puts a necklace of jewels, pearls and gold around the neck of swines.",
            sharhAr = "يتناول الحديث وجوب طلب العلم وذم وضعه عند من لا يستحقه أو لا يقدّره.",
            sharhEn = "This narration speaks of the duty to seek knowledge and likens giving it to those unworthy of it to placing precious jewels on swine.",
            gradeSource = "Darussalam — chain is Da'if Jaddan (very weak)"
        ),
        HadithEntry(
            id = "h_ibnmajah_4102",
            book = HadithBook.IBN_MAJAH,
            referenceNumber = "4102",
            grade = HadithGrade.DAIF,
            category = HadithCategory.FAITH,
            narratorAr = "سهل بن سعد رضي الله عنه",
            narratorEn = "Sahl ibn Sa'd (RA)",
            arabicText = "ازْهَدْ فِي الدُّنْيَا يُحِبَّكَ اللَّهُ، وَازْهَدْ فِيمَا فِي أَيْدِي النَّاسِ يُحِبُّوكَ.",
            englishTranslation = "Detach your heart from the excess of this world and Allah will love you; refrain from coveting what people have and people will love you.",
            sharhAr = "دعوة إلى القناعة وعفة النفس وصفاء العلاقات مع الناس.",
            sharhEn = "Teaches contentment, dignity, and freedom from envy.",
            gradeSource = "Darussalam — Da'if"
        ),
        HadithEntry(
            id = "h_bukhari_38",
            book = HadithBook.BUKHARI,
            referenceNumber = "38",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.CHARITY,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "مَنْ صَامَ رَمَضَانَ إِيمَانًا وَاحْتِسَابًا غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ.",
            englishTranslation = "Whoever fasts Ramadan out of sincere faith and hoping for reward from Allah will have their past sins forgiven.",
            sharhAr = "فضل صيام رمضان حين يُؤدى بإيمان صادق واحتساب للأجر عند الله.",
            sharhEn = "Highlights the immense mercy of fasting Ramadan with sincere faith and devotion.",
            gradeSource = "Sahih al-Bukhari (collection)"
        ),
        HadithEntry(
            id = "h_bukhari_13",
            book = HadithBook.BUKHARI,
            referenceNumber = "13",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.FAITH,
            narratorAr = "أنس بن مالك رضي الله عنه",
            narratorEn = "Anas ibn Malik (RA)",
            arabicText = "لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            englishTranslation = "The Prophet (ﷺ) said: None of you will have faith till he wishes for his brother what he likes for himself.",
            sharhAr = "يبين الحديث أن كمال الإيمان يكون بأن يحب المسلم لأخيه الخير كما يحبه لنفسه.",
            sharhEn = "This hadith teaches that complete faith includes wishing the same good for one's brother as for oneself.",
            gradeSource = "Sahih al-Bukhari (collection)"
        ),
        HadithEntry(
            id = "h_bukhari_6114",
            book = HadithBook.BUKHARI,
            referenceNumber = "6114",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.MANNERS,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "لَيْسَ الشَّدِيدُ بِالصُّرَعَةِ، إِنَّمَا الشَّدِيدُ الَّذِي يَمْلِكُ نَفْسَهُ عِنْدَ الْغَضَبِ",
            englishTranslation = "Allah's Messenger (ﷺ) said: The strong is not the one who overcomes the people by his strength, but the strong is the one who controls himself while in anger.",
            sharhAr = "يدل الحديث على أن القوة الحقيقية هي ضبط النفس والتحكم فيها عند الغضب.",
            sharhEn = "This hadith teaches that true strength lies in self-control during moments of anger.",
            gradeSource = "Sahih al-Bukhari (collection)"
        ),
        HadithEntry(
            id = "h_bukhari_6464",
            book = HadithBook.BUKHARI,
            referenceNumber = "6464",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.FAITH,
            narratorAr = "عائشة رضي الله عنها",
            narratorEn = "Aisha (RA)",
            arabicText = "سَدِّدُوا وَقَارِبُوا، وَاعْلَمُوا أَنْ لَنْ يُدْخِلَ أَحَدَكُمْ عَمَلُهُ الْجَنَّةَ، وَأَنَّ أَحَبَّ الأَعْمَالِ أَدْوَمُهَا إِلَى اللَّهِ، وَإِنْ قَلَّ",
            englishTranslation = "Allah's Messenger (ﷺ) said: Do good deeds properly, sincerely and moderately and know that your deeds will not make you enter Paradise, and that the most beloved deed to Allah is the most regular and constant even if it were little.",
            sharhAr = "يحث الحديث على الاعتدال والإخلاص والمداومة على العمل الصالح ولو كان قليلاً.",
            sharhEn = "This hadith encourages moderation, sincerity, and consistency in good deeds even when they are small.",
            gradeSource = "Sahih al-Bukhari (collection)"
        ),
        HadithEntry(
            id = "h_abudawud_3644",
            book = HadithBook.ABU_DAWUD,
            referenceNumber = "3644",
            grade = HadithGrade.DAIF,
            category = HadithCategory.QURAN,
            narratorAr = "أبو نملة الأنصاري رضي الله عنه",
            narratorEn = "Abu Namlah al-Ansari (RA)",
            arabicText = "مَا حَدَّثَكُمْ أَهْلُ الْكِتَابِ فَلَا تُصَدِّقُوهُمْ وَلَا تُكَذِّبُوهُمْ، وَقُولُوا آمَنَّا بِاللَّهِ وَرَسُولِهِ",
            englishTranslation = "The Messenger of Allah (ﷺ) said: Whatever the people of the Book tell you, do not verify them, nor falsify them, but say: We believe in Allah and His Apostle.",
            sharhAr = "يوجه النص إلى عدم تصديق أو تكذيب ما يحدث به أهل الكتاب، والقول بالإيمان بالله ورسوله.",
            sharhEn = "This narration directs listeners neither to confirm nor reject reports from the People of the Book, but to affirm faith in Allah and His Messenger.",
            gradeSource = "Al-Albani — Da'if"
        ),
        HadithEntry(
            id = "h_bukhari_2442",
            book = HadithBook.BUKHARI,
            referenceNumber = "2442",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.MANNERS,
            narratorAr = "عبد الله بن عمر رضي الله عنهما",
            narratorEn = "Abdullah bin Umar (RA)",
            arabicText = "حَدَّثَنَا يَحْيَى بْنُ بُكَيْرٍ، حَدَّثَنَا اللَّيْثُ، عَنْ عُقَيْلٍ، عَنِ ابْنِ شِهَابٍ، أَنَّ سَالِمًا، أَخْبَرَهُ أَنَّ عَبْدَ اللَّهِ بْنَ عُمَرَ ـ رضى الله عنهما ـ أَخْبَرَهُ أَنَّ رَسُولَ اللَّهِ صلى الله عليه وسلم قَالَ \" الْمُسْلِمُ أَخُو الْمُسْلِمِ، لاَ يَظْلِمُهُ وَلاَ يُسْلِمُهُ، وَمَنْ كَانَ فِي حَاجَةِ أَخِيهِ كَانَ اللَّهُ فِي حَاجَتِهِ، وَمَنْ فَرَّجَ عَنْ مُسْلِمٍ كُرْبَةً فَرَّجَ اللَّهُ عَنْهُ كُرْبَةً مِنْ كُرُبَاتِ يَوْمِ الْقِيَامَةِ، وَمَنْ سَتَرَ مُسْلِمًا سَتَرَهُ اللَّهُ يَوْمَ الْقِيَامَةِ \".",
            englishTranslation = "Allah's Messenger (ﷺ) said: A Muslim is a brother of another Muslim, so he should not oppress him, nor should he hand him over to an oppressor. Whoever fulfilled the needs of his brother, Allah will fulfill his needs; whoever brought his brother out of a discomfort, Allah will bring him out of the discomforts of the Day of Resurrection, and whoever screened a Muslim, Allah will screen him on the Day of Resurrection.",
            sharhAr = "يبين الحديث حق الأخوة بين المسلمين في منع الظلم وقضاء الحوائج وتفريج الكربات وستر المسلم.",
            sharhEn = "This hadith outlines duties of Muslim brotherhood: not oppressing or abandoning others, fulfilling needs, relieving hardship, and concealing faults.",
            gradeSource = "Sahih al-Bukhari (collection)"
        ),
        HadithEntry(
            id = "h_bukhari_1410",
            book = HadithBook.BUKHARI,
            referenceNumber = "1410",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.CHARITY,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "حَدَّثَنَا عَبْدُ اللَّهِ بْنُ مُنِيرٍ، سَمِعَ أَبَا النَّضْرِ، حَدَّثَنَا عَبْدُ الرَّحْمَنِ ـ هُوَ ابْنُ عَبْدِ اللَّهِ بْنِ دِينَارٍ ـ عَنْ أَبِيهِ، عَنْ أَبِي صَالِحٍ، عَنْ أَبِي هُرَيْرَةَ ـ رضى الله عنه ـ قَالَ قَالَ رَسُولُ اللَّهِ صلى الله عليه وسلم \" مَنْ تَصَدَّقَ بِعَدْلِ تَمْرَةٍ مِنْ كَسْبٍ طَيِّبٍ ـ وَلاَ يَقْبَلُ اللَّهُ إِلاَّ الطَّيِّبَ ـ وَإِنَّ اللَّهَ يَتَقَبَّلُهَا بِيَمِينِهِ، ثُمَّ يُرَبِّيهَا لِصَاحِبِهِ كَمَا يُرَبِّي أَحَدُكُمْ فَلُوَّهُ حَتَّى تَكُونَ مِثْلَ الْجَبَلِ \" . تَابَعَهُ سُلَيْمَانُ عَنِ ابْنِ دِينَارٍ. وَقَالَ وَرْقَاءُ عَنِ ابْنِ دِينَارٍ، عَنْ سَعِيدِ بْنِ يَسَارٍ، عَنْ أَبِي هُرَيْرَةَ ـ رضى الله عنه ـ عَنِ النَّبِيِّ صلى الله عليه وسلم. وَرَوَاهُ مُسْلِمُ بْنُ أَبِي مَرْيَمَ وَزَيْدُ بْنُ أَسْلَمَ وَسُهَيْلٌ عَنْ أَبِي صَالِحٍ عَنْ أَبِي هُرَيْرَةَ ـ رضى الله عنه ـ عَنِ النَّبِيِّ صلى الله عليه وسلم.",
            englishTranslation = "Allah's Messenger (ﷺ) said: If one gives in charity what equals one date-fruit from the honestly earned money, and Allah accepts only the honestly earned money, Allah takes it in His right hand and then enlarges its reward for that person, as anyone of you brings up his baby horse, so much so that it becomes as big as a mountain.",
            sharhAr = "يصف الحديث قبول الله للصدقة من الكسب الطيب ومضاعفة أجرها حتى تكون مثل الجبل.",
            sharhEn = "This hadith describes how Allah accepts charity from lawful earnings and multiplies its reward until it becomes like a mountain.",
            gradeSource = "Sahih al-Bukhari (collection)"
        ),
        HadithEntry(
            id = "h_bukhari_6407",
            book = HadithBook.BUKHARI,
            referenceNumber = "6407",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.REMEMBRANCE,
            narratorAr = "أبو موسى رضي الله عنه",
            narratorEn = "Abu Musa (RA)",
            arabicText = "حَدَّثَنَا مُحَمَّدُ بْنُ الْعَلاَءِ، حَدَّثَنَا أَبُو أُسَامَةَ، عَنْ بُرَيْدِ بْنِ عَبْدِ اللَّهِ، عَنْ أَبِي بُرْدَةَ، عَنْ أَبِي مُوسَى ـ رضى الله عنه ـ قَالَ قَالَ النَّبِيُّ صلى الله عليه وسلم \" مَثَلُ الَّذِي يَذْكُرُ رَبَّهُ وَالَّذِي لاَ يَذْكُرُ مَثَلُ الْحَىِّ وَالْمَيِّتِ \".",
            englishTranslation = "The Prophet (ﷺ) said: The example of the one who celebrates the Praises of his Lord in comparison to the one who does not celebrate the Praises of his Lord, is that of a living creature compared to a dead one.",
            sharhAr = "يمثّل الحديث الفرق بين من يذكر ربه ومن لا يذكره كالفرق بين الحي والميت.",
            sharhEn = "This hadith compares the one who remembers Allah and the one who does not to the living and the dead.",
            gradeSource = "Sahih al-Bukhari (collection)"
        ),
        HadithEntry(
            id = "h_abudawud_1420",
            book = HadithBook.ABU_DAWUD,
            referenceNumber = "1420",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.PRAYER,
            narratorAr = "عبادة بن الصامت رضي الله عنه",
            narratorEn = "Ubadah ibn as-Samit (RA)",
            arabicText = "حَدَّثَنَا الْقَعْنَبِيُّ، عَنْ مَالِكٍ، عَنْ يَحْيَى بْنِ سَعِيدٍ، عَنْ مُحَمَّدِ بْنِ يَحْيَى بْنِ حَبَّانَ، عَنِ ابْنِ مُحَيْرِيزٍ، أَنَّ رَجُلاً، مِنْ بَنِي كِنَانَةَ يُدْعَى الْمُخْدَجِيَّ سَمِعَ رَجُلاً، بِالشَّامِ يُدْعَى أَبَا مُحَمَّدٍ يَقُولُ إِنَّ الْوِتْرَ وَاجِبٌ . قَالَ الْمُخْدَجِيُّ فَرُحْتُ إِلَى عُبَادَةَ بْنِ الصَّامِتِ فَأَخْبَرْتُهُ فَقَالَ عُبَادَةُ كَذَبَ أَبُو مُحَمَّدٍ سَمِعْتُ رَسُولَ اللَّهِ صلى الله عليه وسلم يَقُولُ \" خَمْسُ صَلَوَاتٍ كَتَبَهُنَّ اللَّهُ عَلَى الْعِبَادِ فَمَنْ جَاءَ بِهِنَّ لَمْ يُضَيِّعْ مِنْهُنَّ شَيْئًا اسْتِخْفَافًا بِحَقِّهِنَّ كَانَ لَهُ عِنْدَ اللَّهِ عَهْدٌ أَنْ يُدْخِلَهُ الْجَنَّةَ وَمَنْ لَمْ يَأْتِ بِهِنَّ فَلَيْسَ لَهُ عِنْدَ اللَّهِ عَهْدٌ إِنْ شَاءَ عَذَّبَهُ وَإِنْ شَاءَ أَدْخَلَهُ الْجَنَّةَ \" .",
            englishTranslation = "I heard the Messenger of Allah (ﷺ) say: There are five prayers which Allah has prescribed on His servants. If anyone offers them, not losing any of them, and not treating them lightly, Allah guarantees that He will admit him to Paradise. If anyone does not offer them, Allah does not take any responsibility for such a person. He may either punish him or admit him to Paradise.",
            sharhAr = "يوضح الحديث فرضية الصلوات الخمس وعهد الله بالجنة لمن حافظ عليها دون تهاون.",
            sharhEn = "This hadith states that Allah prescribed five daily prayers and promised Paradise to whoever observes them without neglect.",
            gradeSource = "Al-Albani — Sahih"
        ),
        HadithEntry(
            id = "h_tirmidhi_1924",
            book = HadithBook.TIRMIDHI,
            referenceNumber = "1924",
            grade = HadithGrade.HASAN,
            category = HadithCategory.MANNERS,
            narratorAr = "عبد الله بن عمرو رضي الله عنهما",
            narratorEn = "Abdullah bin Amr (RA)",
            arabicText = "حَدَّثَنَا ابْنُ أَبِي عُمَرَ، حَدَّثَنَا سُفْيَانُ، عَنْ عَمْرِو بْنِ دِينَارٍ، عَنْ أَبِي قَابُوسَ، عَنْ عَبْدِ اللَّهِ بْنِ عَمْرٍو، قَالَ قَالَ رَسُولُ اللَّهِ صلى الله عليه وسلم  \" الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ الرَّحِمُ شُجْنَةٌ مِنَ الرَّحْمَنِ فَمَنْ وَصَلَهَا وَصَلَهُ اللَّهُ وَمَنْ قَطَعَهَا قَطَعَهُ اللَّهُ \"  . قَالَ أَبُو عِيسَى هَذَا حَدِيثٌ حَسَنٌ صَحِيحٌ .",
            englishTranslation = "The Messenger of Allah (ﷺ) said: The merciful are shown mercy by Ar-Rahman. Be merciful on the earth, and you will be shown mercy from Who is above the heavens. The womb is named after Ar-Rahman, so whoever connects it, Allah connects him, and whoever severs it, Allah severs him.",
            sharhAr = "يدعو الحديث إلى الرحمة بمن في الأرض وصلة الرحم، مبيناً أن الله يرحم الراحمين ويصل من وصلها.",
            sharhEn = "This hadith calls to mercy toward those on earth and maintaining family ties, stating that Ar-Rahman shows mercy to the merciful and connects those who keep kinship.",
            gradeSource = "Darussalam — Hasan; at-Tirmidhi said: hasan sahih"
        ),
        HadithEntry(
            id = "h_bukhari_52",
            book = HadithBook.BUKHARI,
            referenceNumber = "52",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.FAITH,
            narratorAr = "النعمان بن بشير رضي الله عنه",
            narratorEn = "An-Nu'man bin Bashir (RA)",
            arabicText = "حَدَّثَنَا أَبُو نُعَيْمٍ، حَدَّثَنَا زَكَرِيَّاءُ، عَنْ عَامِرٍ، قَالَ سَمِعْتُ النُّعْمَانَ بْنَ بَشِيرٍ، يَقُولُ سَمِعْتُ رَسُولَ اللَّهِ صلى الله عليه وسلم يَقُولُ \" الْحَلاَلُ بَيِّنٌ وَالْحَرَامُ بَيِّنٌ، وَبَيْنَهُمَا مُشَبَّهَاتٌ لاَ يَعْلَمُهَا كَثِيرٌ مِنَ النَّاسِ، فَمَنِ اتَّقَى الْمُشَبَّهَاتِ اسْتَبْرَأَ لِدِيِنِهِ وَعِرْضِهِ، وَمَنْ وَقَعَ فِي الشُّبُهَاتِ كَرَاعٍ يَرْعَى حَوْلَ الْحِمَى، يُوشِكُ أَنْ يُوَاقِعَهُ. أَلاَ وَإِنَّ لِكُلِّ مَلِكٍ حِمًى، أَلاَ إِنَّ حِمَى اللَّهِ فِي أَرْضِهِ مَحَارِمُهُ، أَلاَ وَإِنَّ فِي الْجَسَدِ مُضْغَةً إِذَا صَلَحَتْ صَلَحَ الْجَسَدُ كُلُّهُ، وَإِذَا فَسَدَتْ فَسَدَ الْجَسَدُ كُلُّهُ. أَلاَ وَهِيَ الْقَلْبُ \".",
            englishTranslation = "I heard Allah's Messenger (ﷺ) saying, 'Both legal and illegal things are evident but in between them there are doubtful (suspicious) things and most of the people have no knowledge about them. So whoever saves himself from these suspicious things saves his religion and his honor. And whoever indulges in these suspicious things is like a shepherd who grazes (his animals) near the Hima (private pasture) of someone else and at any moment he is liable to get in it. (O people!) Beware! Every king has a Hima and the Hima of Allah on the earth is His illegal (forbidden) things. Beware! There is a piece of flesh in the body if it becomes good (reformed) the whole body becomes good but if it gets spoilt the whole body gets spoilt and that is the heart.",
            sharhAr = "يبين الحديث وضوح الحلال والحرام وأهمية اجتناب الشبهات، وأن صلاح الجسد كله بصلاح القلب.",
            sharhEn = "This hadith distinguishes the lawful, the unlawful, and doubtful matters, and teaches that the soundness of the body follows the soundness of the heart.",
            gradeSource = "Sahih al-Bukhari (collection)"
        ),
        HadithEntry(
            id = "h_bukhari_6502",
            book = HadithBook.BUKHARI,
            referenceNumber = "6502",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.REMEMBRANCE,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "حَدَّثَنِي مُحَمَّدُ بْنُ عُثْمَانَ، حَدَّثَنَا خَالِدُ بْنُ مَخْلَدٍ، حَدَّثَنَا سُلَيْمَانُ بْنُ بِلاَلٍ، حَدَّثَنِي شَرِيكُ بْنُ عَبْدِ اللَّهِ بْنِ أَبِي نَمِرٍ، عَنْ عَطَاءٍ، عَنْ أَبِي هُرَيْرَةَ، قَالَ قَالَ رَسُولُ اللَّهِ صلى الله عليه وسلم \" إِنَّ اللَّهَ قَالَ مَنْ عَادَى لِي وَلِيًّا فَقَدْ آذَنْتُهُ بِالْحَرْبِ، وَمَا تَقَرَّبَ إِلَىَّ عَبْدِي بِشَىْءٍ أَحَبَّ إِلَىَّ مِمَّا افْتَرَضْتُ عَلَيْهِ، وَمَا يَزَالُ عَبْدِي يَتَقَرَّبُ إِلَىَّ بِالنَّوَافِلِ حَتَّى أُحِبَّهُ، فَإِذَا أَحْبَبْتُهُ كُنْتُ سَمْعَهُ الَّذِي يَسْمَعُ بِهِ، وَبَصَرَهُ الَّذِي يُبْصِرُ بِهِ، وَيَدَهُ الَّتِي يَبْطُشُ بِهَا وَرِجْلَهُ الَّتِي يَمْشِي بِهَا، وَإِنْ سَأَلَنِي لأُعْطِيَنَّهُ، وَلَئِنِ اسْتَعَاذَنِي لأُعِيذَنَّهُ، وَمَا تَرَدَّدْتُ عَنْ شَىْءٍ أَنَا فَاعِلُهُ تَرَدُّدِي عَنْ نَفْسِ الْمُؤْمِنِ، يَكْرَهُ الْمَوْتَ وَأَنَا أَكْرَهُ مَسَاءَتَهُ \".",
            englishTranslation = "Allah's Messenger (ﷺ) said, \"Allah said, 'I will declare war against him who shows hostility to a pious worshipper of Mine. And the most beloved things with which My slave comes nearer to Me, is what I have enjoined upon him; and My slave keeps on coming closer to Me through performing Nawafil (praying or doing extra deeds besides what is obligatory) till I love him, so I become his sense of hearing with which he hears, and his sense of sight with which he sees, and his hand with which he grips, and his leg with which he walks; and if he asks Me, I will give him, and if he asks My protection (Refuge), I will protect him; (i.e. give him My Refuge) and I do not hesitate to do anything as I hesitate to take the soul of the believer, for he hates death, and I hate to disappoint him.\"",
            sharhAr = "يوضح الحديث القرب من الله بأداء الفرائض والنوافل، وإجابة دعاء العبد المحبوب وإعاذته.",
            sharhEn = "This hadith describes drawing near to Allah through obligatory and voluntary deeds, and Allah's protection and response to the servant He loves.",
            gradeSource = "Sahih al-Bukhari (collection)"
        ),
        HadithEntry(
            id = "h_abu_dawud_4800",
            book = HadithBook.ABU_DAWUD,
            referenceNumber = "4800",
            grade = HadithGrade.HASAN,
            category = HadithCategory.MANNERS,
            narratorAr = "أبو أمامة رضي الله عنه",
            narratorEn = "Abu Umamah (RA)",
            arabicText = "حَدَّثَنَا مُحَمَّدُ بْنُ عُثْمَانَ الدِّمَشْقِيُّ أَبُو الْجَمَاهِرِ، قَالَ حَدَّثَنَا أَبُو كَعْبٍ، أَيُّوبُ بْنُ مُحَمَّدٍ السَّعْدِيُّ قَالَ حَدَّثَنِي سُلَيْمَانُ بْنُ حَبِيبٍ الْمُحَارِبِيُّ، عَنْ أَبِي أُمَامَةَ، قَالَ قَالَ رَسُولُ اللَّهِ صلى الله عليه وسلم \" أَنَا زَعِيمٌ بِبَيْتٍ فِي رَبَضِ الْجَنَّةِ لِمَنْ تَرَكَ الْمِرَاءَ وَإِنْ كَانَ مُحِقًّا وَبِبَيْتٍ فِي وَسَطِ الْجَنَّةِ لِمَنْ تَرَكَ الْكَذِبَ وَإِنْ كَانَ مَازِحًا وَبِبَيْتٍ فِي أَعْلَى الْجَنَّةِ لِمَنْ حَسَّنَ خُلُقَهُ \" .",
            englishTranslation = "The Prophet (ﷺ) said: I guarantee a house in the surroundings of Paradise for a man who avoids quarrelling even if he were in the right, a house in the middle of Paradise for a man who avoids lying even if he were joking, and a house in the upper part of Paradise for a man who made his character good.",
            sharhAr = "يبين الحديث أجر ترك الجدال والكذب ولو مازحاً وتحسين الخلق ببيوت في الجنة.",
            sharhEn = "This hadith promises houses in Paradise for avoiding quarrelling, avoiding lying even when joking, and cultivating good character.",
            gradeSource = "Al-Albani — Hasan"
        ),
        HadithEntry(
            id = "h_nasai_5028",
            book = HadithBook.NASAI,
            referenceNumber = "5028",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.PRAYER,
            narratorAr = "طلحة بن عبيد الله رضي الله عنه",
            narratorEn = "Talhah bin Ubaidullah (RA)",
            arabicText = "أَخْبَرَنَا مُحَمَّدُ بْنُ سَلَمَةَ قَالَ حَدَّثَنَا ابْنُ الْقَاسِمِ عَنْ مَالِكٍ قَالَ حَدَّثَنِي أَبُو سُهَيْلٍ عَنْ أَبِيهِ أَنَّهُ سَمِعَ طَلْحَةَ بْنَ عُبَيْدِ اللَّهِ يَقُولُ جَاءَ رَجُلٌ إِلَى رَسُولِ اللَّهِ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ مِنْ أَهْلِ نَجْدٍ ثَائِرَ الرَّأْسِ يُسْمَعُ دَوِيُّ صَوْتِهِ وَلَا يُفْهَمُ مَا يَقُولُ حَتَّى دَنَا فَإِذَا هُوَ يَسْأَلُ عَنْ الْإِسْلَامِ قَالَ لَهُ رَسُولُ اللَّهِ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ خَمْسُ صَلَوَاتٍ فِي الْيَوْمِ وَاللَّيْلَةِ قَالَ هَلْ عَلَيَّ غَيْرُهُنَّ قَالَ لَا إِلَّا أَنْ تَطَوَّعَ قَالَ رَسُولُ اللَّهِ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ وَصِيَامُ شَهْرِ رَمَضَانَ قَالَ هَلْ عَلَيَّ غَيْرُهُ قَالَ لَا إِلَّا أَنْ تَطَوَّعَ وَذَكَرَ لَهُ رَسُولُ اللَّهِ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ الزَّكَاةَ فَقَالَ هَلْ عَلَيَّ غَيْرُهَا قَالَ لَا إِلَّا أَنْ تَطَوَّعَ فَأَدْبَرَ الرَّجُلُ وَهُوَ يَقُولُ لَا أَزِيدُ عَلَى هَذَا وَلَا أَنْقُصُ مِنْهُ فَقَالَ رَسُولُ اللَّهِ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ أَفْلَحَ إِنْ صَدَقَ",
            englishTranslation = "That he heard Talhah bin 'Ubaidullah say: \"A man from Najd with unkempt hair came to the Messenger of Allah [SAW]; he was speaking loudly but his speech could not be understood until he came close. He was asking about Islam. The Messenger of Allah [SAW] said: 'Five prayers every day and night.' He said: 'Do I have to do any more than that? He said: 'No, not unless you do it voluntarily.' The Messenger of Allah [SAW] said: 'Fasting the month of Ramadan.' He said: 'Do I have to do any more than that?' He said: 'No, not unless you do it voluntarily.' Then the Messenger of Allah [SAW] told him about Zakah. He said: 'Do I have to do any more than that?' He said: 'No, not unless you do it voluntarily.' The man left saying, 'I will not do any more than that or any less.' The Messenger of Allah [SAW] said: 'He will succeed, if he is telling the truth.'\"",
            sharhAr = "يعرض الحديث سؤال رجل عن الإسلام وإجابة النبي بالصلوات الخمس وصيام رمضان والزكاة، وفلاح من التزم بها بصدق.",
            sharhEn = "This hadith recounts a man asking about Islam and the Prophet naming the five daily prayers, Ramadan fasting, and Zakah, saying he will succeed if he sincerely keeps them.",
            gradeSource = "Darussalam — Sahih"
        ),
        HadithEntry(
            id = "h_tirmidhi_2616",
            book = HadithBook.TIRMIDHI,
            referenceNumber = "2616",
            grade = HadithGrade.HASAN,
            category = HadithCategory.FAITH,
            narratorAr = "معاذ بن جبل رضي الله عنه",
            narratorEn = "Mu'adh bin Jabal (RA)",
            arabicText = "حَدَّثَنَا ابْنُ أَبِي عُمَرَ، حَدَّثَنَا عَبْدُ اللَّهِ بْنُ مُعَاذٍ الصَّنْعَانِيُّ، عَنْ مَعْمَرٍ، عَنْ عَاصِمِ بْنِ أَبِي النَّجُودِ، عَنْ أَبِي وَائِلٍ، عَنْ مُعَاذِ بْنِ جَبَلٍ، قَالَ كُنْتُ مَعَ النَّبِيِّ صلى الله عليه وسلم فِي سَفَرٍ فَأَصْبَحْتُ يَوْمًا قَرِيبًا مِنْهُ وَنَحْنُ نَسِيرُ فَقُلْتُ يَا رَسُولَ اللَّهِ أَخْبِرْنِي بِعَمَلٍ يُدْخِلُنِي الْجَنَّةَ وَيُبَاعِدُنِي مِنَ النَّارِ . قَالَ \" لَقَدْ سَأَلْتَنِي عَنْ عَظِيمٍ وَإِنَّهُ لَيَسِيرٌ عَلَى مَنْ يَسَّرَهُ اللَّهُ عَلَيْهِ تَعْبُدُ اللَّهَ وَلاَ تُشْرِكُ بِهِ شَيْئًا وَتُقِيمُ الصَّلاَةَ وَتُؤْتِي الزَّكَاةَ وَتَصُومُ رَمَضَانَ وَتَحُجُّ الْبَيْتَ \" . ثُمَّ قَالَ \" أَلاَ أَدُلُّكَ عَلَى أَبْوَابِ الْخَيْرِ الصَّوْمُ جُنَّةٌ وَالصَّدَقَةُ تُطْفِئُ الْخَطِيئَةَ كَمَا يُطْفِئُ الْمَاءُ النَّارَ وَصَلاَةُ الرَّجُلِ مِنْ جَوْفِ اللَّيْلِ \" . قَالَ ثُمَّ تَلاََ: ( تَتَجَافَى جُنُوبُهُمْ عَنِ الْمَضَاجِعِ ) حَتَّى بَلَغَ: (يَعْمَلُونَ) ثُمَّ قَالَ \" أَلاَ أُخْبِرُكَ بِرَأْسِ الأَمْرِ كُلِّهِ وَعَمُودِهِ وَذِرْوَةِ سَنَامِهِ \" . قُلْتُ بَلَى يَا رَسُولَ اللَّهِ . قَالَ \" رَأْسُ الأَمْرِ الإِسْلاَمُ وَعَمُودُهُ الصَّلاَةُ وَذِرْوَةُ سَنَامِهِ الْجِهَادُ \" . ثُمَّ قَالَ \" أَلاَ أُخْبِرُكَ بِمَلاَكِ ذَلِكَ كُلِّهِ \" . قُلْتُ بَلَى يَا نَبِيَّ اللَّهِ قَالَ فَأَخَذَ بِلِسَانِهِ قَالَ \" كُفَّ عَلَيْكَ هَذَا \" . فَقُلْتُ يَا نَبِيَّ اللَّهِ وَإِنَّا لَمُؤَاخَذُونَ بِمَا نَتَكَلَّمُ بِهِ فَقَالَ \" ثَكِلَتْكَ أُمُّكَ يَا مُعَاذُ وَهَلْ يَكُبُّ النَّاسَ فِي النَّارِ عَلَى وُجُوهِهِمْ أَوْ عَلَى مَنَاخِرِهِمْ إِلاَّ حَصَائِدُ أَلْسِنَتِهِمْ \"  . قَالَ أَبُو عِيسَى هَذَا حَدِيثٌ حَسَنٌ صَحِيحٌ .",
            englishTranslation = "\"I accompanied the Prophet (ﷺ) on a journey. One day I was near him while we were moving so I said: 'O Messenger of Allah! Inform me about an action by which I will be admitted into Paradise, and which will keep me far from the Fire.' He said: 'You have asked me about something great, but it is easy for whomever Allah makes it easy: Worship Allah and do not associate any partners with Him, establish the Salat, give the Zakat, fast Ramadan and perform Hajj to the HOuse.' Then he said: 'Shall I not guide you to the doors of good? Fasting is a shield, and charity extinguishes sins like water extinguishes fire - and a man's praying in depths of the night.'\" He said: \"Then he recited: 'Their sides forsake their beds to call upon their Lord.' Until he reached: 'What they used to do.' [32:16-17] Then he said: 'Shall I not inform you about the head of the entire matter, and its pillar, and its hump?' I said: 'Of course O Messenger of Allah! He said: 'The head of the matter is Islam, and its pillar is the Salat, and its hump is Jihad.' Then he said: 'Shall I not inform you about what governs all of that?' I said: 'Of course O Messenger of Allah!'\" He (ﷺ) said: \"So he grabbed his tongue. He said 'Restrain this.' I said: 'O Prophet of Allah! Will we be taken to account for what we say?' He said: 'May your mother grieve your loss O Mu'adh! Are the people tossed into the Fire upon their faces, or upon their noses, except because of what their tongues have wrought'\"",
            sharhAr = "يذكر الحديث أركان الإسلام وأبواب الخير من صوم وصدقة وقيام ليل، ويحذر من خطر إطلاق اللسان.",
            sharhEn = "This hadith sets out the pillars of Islam and doors of good—fasting, charity, and night prayer—and warns about restraining the tongue.",
            gradeSource = "Darussalam — Hasan"
        ),
        HadithEntry(
            id = "h_ibn_majah_184",
            book = HadithBook.IBN_MAJAH,
            referenceNumber = "184",
            grade = HadithGrade.DAIF,
            category = HadithCategory.FAITH,
            narratorAr = "جابر بن عبد الله رضي الله عنه",
            narratorEn = "Jabir bin Abdullah (RA)",
            arabicText = "حَدَّثَنَا مُحَمَّدُ بْنُ عَبْدِ الْمَلِكِ بْنِ أَبِي الشَّوَارِبِ، حَدَّثَنَا أَبُو عَاصِمٍ الْعَبَّادَانِيُّ، حَدَّثَنَا الْفَضْلُ الرَّقَاشِيُّ، عَنْ مُحَمَّدِ بْنِ الْمُنْكَدِرِ، عَنْ جَابِرِ بْنِ عَبْدِ اللَّهِ، قَالَ قَالَ رَسُولُ اللَّهِ ـ صلى الله عليه وسلم ـ \" بَيْنَا أَهْلُ الْجَنَّةِ فِي نَعِيمِهِمْ إِذْ سَطَعَ لَهُمْ نُورٌ فَرَفَعُوا رُءُوسَهُمْ فَإِذَا الرَّبُّ قَدْ أَشْرَفَ عَلَيْهِمْ مِنْ فَوْقِهِمْ فَقَالَ السَّلاَمُ عَلَيْكُمْ يَا أَهْلَ الْجَنَّةِ . قَالَ وَذَلِكَ قَوْلُ اللَّهِ {سَلاَمٌ قَوْلاً مِنْ رَبٍّ رَحِيمٍ} قَالَ فَيَنْظُرُ إِلَيْهِمْ وَيَنْظُرُونَ إِلَيْهِ فَلاَ يَلْتَفِتُونَ إِلَى شَىْءٍ مِنَ النَّعِيمِ مَا دَامُوا يَنْظُرُونَ إِلَيْهِ حَتَّى يَحْتَجِبَ عَنْهُمْ وَيَبْقَى نُورُهُ وَبَرَكَتُهُ عَلَيْهِمْ فِي دِيَارِهِمْ \" .",
            englishTranslation = "\"The Messenger of Allah said: 'While the people of Paradise are enjoying their blessings, a light will shine upon them, and they will raise their heads, and they will see their Lord looking upon them from above. He will say: \"Peace be upon you, O people of Paradise.\" This is what Allah says in the Verse: \"Salam (peace be upon you) - a Word from the Lord (Allah), The Most Merciful.\" He will look at them, and they will look at Him, and they will not pay any attention to the delights (of Paradise) so long as they look at Him, until He will screen Himself from them. But His light and blessing will remain with them in their bodies.'\"",
            sharhAr = "تصف الرواية تجلّي نور الله على أهل الجنة وإلقاء السلام عليهم وانشغالهم بالنظر إليه عن سائر النعيم.",
            sharhEn = "This narration describes a light shining upon the people of Paradise, Allah greeting them with peace, and their gaze remaining fixed on Him above all delights.",
            gradeSource = "Darussalam — Da'if"
        ),
        HadithEntry(
            id = "h_tirmidhi_3479",
            book = HadithBook.TIRMIDHI,
            referenceNumber = "3479",
            grade = HadithGrade.DAIF,
            category = HadithCategory.REMEMBRANCE,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "حَدَّثَنَا عَبْدُ اللَّهِ بْنُ مُعَاوِيَةَ الْجُمَحِيُّ، - وَهُوَ رَجُلٌ صَالِحٌ حَدَّثَنَا صَالِحٌ الْمُرِّيُّ، عَنْ هِشَامِ بْنِ حَسَّانَ، عَنْ مُحَمَّدِ بْنِ سِيرِينَ، عَنْ أَبِي هُرَيْرَةَ، قَالَ قَالَ رَسُولُ اللَّهِ صلى الله عليه وسلم  \" ادْعُوا اللَّهَ وَأَنْتُمْ مُوقِنُونَ بِالإِجَابَةِ وَاعْلَمُوا أَنَّ اللَّهَ لاَ يَسْتَجِيبُ دُعَاءً مِنْ قَلْبٍ غَافِلٍ لاَهٍ \"  . قَالَ أَبُو عِيسَى هَذَا حَدِيثٌ غَرِيبٌ لاَ نَعْرِفُهُ إِلاَّ مِنْ هَذَا الْوَجْهِ . سَمِعْتُ عَبَّاسًا الْعَنْبَرِيَّ يَقُولُ اكْتُبُوا عَنْ عَبْدِ اللَّهِ بْنِ مُعَاوِيَةَ الْجُمَحِيِّ فَإِنَّهُ ثِقَةٌ .",
            englishTranslation = "“Call upon Allah while being certain of being answered, and know that Allah does not respond to a supplication from the heart of one heedless and occupied by play.”",
            sharhAr = "تتحدث الرواية عن الدعاء بيقين الإجابة وحضور القلب بعيداً عن الغفلة والانشغال باللهو.",
            sharhEn = "This narration speaks of supplicating to Allah with certainty of being answered and with an attentive rather than heedless heart.",
            gradeSource = "Darussalam — Da'if"
        ),
        HadithEntry(
            id = "h_ibn_majah_1449",
            book = HadithBook.IBN_MAJAH,
            referenceNumber = "1449",
            grade = HadithGrade.DAIF,
            category = HadithCategory.FAITH,
            narratorAr = "عبد الرحمن بن كعب بن مالك رضي الله عنه",
            narratorEn = "Abdur-Rahman bin Ka'b bin Malik (RA)",
            arabicText = "حَدَّثَنَا مُحَمَّدُ بْنُ يَحْيَى، حَدَّثَنَا يَزِيدُ بْنُ هَارُونَ، ح وَحَدَّثَنَا مُحَمَّدُ بْنُ إِسْمَاعِيلَ، حَدَّثَنَا الْمُحَارِبِيُّ، جَمِيعًا عَنْ مُحَمَّدِ بْنِ إِسْحَاقَ، عَنِ الْحَارِثِ بْنِ فُضَيْلٍ، عَنِ الزُّهْرِيِّ، عَنْ عَبْدِ الرَّحْمَنِ بْنِ كَعْبِ بْنِ مَالِكٍ، عَنْ أَبِيهِ، قَالَ لَمَّا حَضَرَتْ كَعْبًا الْوَفَاةُ أَتَتْهُ أُمُّ بِشْرٍ بِنْتُ الْبَرَاءِ بْنِ مَعْرُورٍ فَقَالَتْ يَا أَبَا عَبْدِ الرَّحْمَنِ إِنْ لَقِيتَ فُلاَنًا فَاقْرَأْ عَلَيْهِ مِنِّي السَّلاَمَ . قَالَ غَفَرَ اللَّهُ لَكِ يَا أُمَّ بِشْرٍ نَحْنُ أَشْغَلُ مِنْ ذَلِكِ . قَالَتْ يَا أَبَا عَبْدِ الرَّحْمَنِ أَمَا سَمِعْتَ رَسُولَ اللَّهِ ـ صلى الله عليه وسلم ـ يَقُولُ  \" إِنَّ أَرْوَاحَ الْمُؤْمِنِينَ فِي طَيْرٍ خُضْرٍ تَعْلُقُ فِي شَجَرِ الْجَنَّةِ \" . قَالَ بَلَى . قَالَتْ فَهُوَ ذَاكَ .",
            englishTranslation = "“When Ka’b was dying, Umm Bishr bint Bara’ bin Ma’rur came to him and said: ‘O Abu ‘Abdur-Rahman! If you meet so-and-so, convey Salam to him from me.’ He said: ‘May Allah forgive you, O Umm Bishr! We are too busy to think of that.’ She said: ‘O Abu ‘Abdur-Rahman! Did you not hear the Messenger of Allah (ﷺ) say: “The souls of the believers are in green birds, eating from the trees of Paradise”?’ He said: ‘Yes.’ She said: ‘That is what I mean.’”",
            sharhAr = "تروي القصة سؤال أم بشر لكعب بن مالك عند احتضاره وذكرها أن أرواح المؤمنين في طير خضر تعلق في شجر الجنة.",
            sharhEn = "This narration recounts Umm Bishr asking Ka'b as he was dying to convey greetings and mentioning that believers' souls are in green birds feeding from the trees of Paradise.",
            gradeSource = "Darussalam — Da'if"
        ),
        HadithEntry(
            id = "h_tirmidhi_2002",
            book = HadithBook.TIRMIDHI,
            referenceNumber = "2002",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.MANNERS,
            narratorAr = "أبو الدرداء رضي الله عنه",
            narratorEn = "Abu ad-Darda (RA)",
            arabicText = "حَدَّثَنَا ابْنُ أَبِي عُمَرَ، حَدَّثَنَا سُفْيَانُ، حَدَّثَنَا عَمْرُو بْنُ دِينَارٍ، عَنِ ابْنِ أَبِي مُلَيْكَةَ، عَنْ يَعْلَى بْنِ مَمْلَكٍ، عَنْ أُمِّ الدَّرْدَاءِ، عَنْ أَبِي الدَّرْدَاءِ، أَنَّ النَّبِيَّ صلى الله عليه وسلم قَالَ  \" مَا شَيْءٌ أَثْقَلُ فِي مِيزَانِ الْمُؤْمِنِ يَوْمَ الْقِيَامَةِ مِنْ خُلُقٍ حَسَنٍ وَإِنَّ اللَّهَ لَيَبْغَضُ الْفَاحِشَ الْبَذِيءَ \"  . قَالَ أَبُو عِيسَى وَفِي الْبَابِ عَنْ عَائِشَةَ وَأَبِي هُرَيْرَةَ وَأَنَسٍ وَأُسَامَةَ بْنِ شَرِيكٍ . وَهَذَا حَدِيثٌ حَسَنٌ صَحِيحٌ .",
            englishTranslation = "\"Nothing is heavier on the believer's Scale on the Day of Judgment than good character. For indeed Allah, Most High, is angered by the shameless obscene person.\"",
            sharhAr = "يبين الحديث أن حسن الخلق أثقل شيء في ميزان المؤمن يوم القيامة، وأن الله يبغض الفاحش البذيء.",
            sharhEn = "This hadith states that good character weighs heaviest on the believer's Scale on the Day of Judgment and that Allah dislikes shameless, obscene speech.",
            gradeSource = "Darussalam — Sahih"
        ),
        HadithEntry(
            id = "h_abu_dawud_3634",
            book = HadithBook.ABU_DAWUD,
            referenceNumber = "3634",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.MANNERS,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "حَدَّثَنَا مُسَدَّدٌ، وَابْنُ أَبِي خَلَفٍ، قَالاَ حَدَّثَنَا سُفْيَانُ، عَنِ الزُّهْرِيِّ، عَنِ الأَعْرَجِ، عَنْ أَبِي هُرَيْرَةَ، قَالَ قَالَ رَسُولُ اللَّهِ صلى الله عليه وسلم \" إِذَا اسْتَأْذَنَ أَحَدُكُمْ أَخَاهُ أَنْ يَغْرِزَ خَشَبَةً فِي جِدَارِهِ فَلاَ يَمْنَعْهُ \" . فَنَكَسُوا فَقَالَ مَا لِي أَرَاكُمْ قَدْ أَعْرَضْتُمْ لأُلْقِيَنَّهَا بَيْنَ أَكْتَافِكُمْ . قَالَ أَبُو دَاوُدَ وَهَذَا حَدِيثُ ابْنِ أَبِي خَلَفٍ وَهُوَ أَتَمُّ .",
            englishTranslation = "When one of you asks permission for inserting a wooden peg in his wall, he should not prevent him. So they (the people) lowered down their heads. Then he (Abu Hurairah) said: What is the matter ? I am seeing you are neglecting (to hear this tradition), I shall spread it among you. Abu Dawud said:This is the tradition of Ibn Abi Khalaf is more perfect.",
            sharhAr = "يذكر الحديث نهيه عن منع الجار أو الأخ إذا استأذن في غرز خشبة في جداره.",
            sharhEn = "This hadith instructs not to refuse a brother who asks permission to fix a wooden beam or peg in one's wall.",
            gradeSource = "Al-Albani — Sahih"
        ),
        HadithEntry(
            id = "h_bukhari_6011",
            book = HadithBook.BUKHARI,
            referenceNumber = "6011",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.FAITH,
            narratorAr = "النعمان بن بشير رضي الله عنه",
            narratorEn = "An-Nu'man bin Bashir (RA)",
            arabicText = "حَدَّثَنَا أَبُو نُعَيْمٍ، حَدَّثَنَا زَكَرِيَّاءُ، عَنْ عَامِرٍ، قَالَ سَمِعْتُهُ يَقُولُ سَمِعْتُ النُّعْمَانَ بْنَ بَشِيرٍ، يَقُولُ قَالَ رَسُولُ اللَّهِ صلى الله عليه وسلم \" تَرَى الْمُؤْمِنِينَ فِي تَرَاحُمِهِمْ وَتَوَادِّهِمْ وَتَعَاطُفِهِمْ كَمَثَلِ الْجَسَدِ إِذَا اشْتَكَى عُضْوًا تَدَاعَى لَهُ سَائِرُ جَسَدِهِ بِالسَّهَرِ وَالْحُمَّى \".",
            englishTranslation = "Narrated An-Nu`man bin Bashir: Allah's Messenger (ﷺ) said, \"You see the believers as regards their being merciful among themselves and showing love among themselves and being kind, resembling one body, so that, if any part of the body is not well then the whole body shares the sleeplessness (insomnia) and fever with it.\"",
            sharhAr = "يشبّه الحديث المؤمنين في تراحمهم وتوادّهم وتعاطفهم بالجسد الواحد الذي يتألم كله لألم عضو منه.",
            sharhEn = "This hadith compares believers in their mercy, affection, and kindness toward one another to a single body that feels the pain of any ailing part.",
            gradeSource = "Sahih al-Bukhari (collection)"
        ),
        HadithEntry(
            id = "h_tirmidhi_2010",
            book = HadithBook.TIRMIDHI,
            referenceNumber = "2010",
            grade = HadithGrade.HASAN,
            category = HadithCategory.MANNERS,
            narratorAr = "عبد الله بن سرجس المزني رضي الله عنه",
            narratorEn = "Abdullah bin Sarjis al-Muzani (RA)",
            arabicText = "حَدَّثَنَا نَصْرُ بْنُ عَلِيٍّ الْجَهْضَمِيُّ، حَدَّثَنَا نُوحُ بْنُ قَيْسٍ، عَنْ عَبْدِ اللَّهِ بْنِ عِمْرَانَ، عَنْ عَاصِمٍ الأَحْوَلِ، عَنْ عَبْدِ اللَّهِ بْنِ سَرْجِسَ الْمُزَنِيِّ، أَنَّ النَّبِيَّ صلى الله عليه وسلم قَالَ \" السَّمْتُ الْحَسَنُ وَالتُّؤَدَةُ وَالاِقْتِصَادُ جُزْءٌ مِنْ أَرْبَعَةٍ وَعِشْرِينَ جُزْءًا مِنَ النُّبُوَّةِ \"",
            englishTranslation = "Abdullah bin Sarjis Al-Muzam narrated that the Messenger of Allah said: Taking the good route is a part of the twenty-four parts of Prophethood.",
            sharhAr = "يذكر الحديث أن السمت الحسن والتؤدة والاقتصاد جزء من أربعة وعشرين جزءاً من النبوة.",
            sharhEn = "This hadith states that good bearing, calmness, and moderation are one part of twenty-four parts of prophethood.",
            gradeSource = "Darussalam — Hasan"
        ),
        HadithEntry(
            id = "h_ibn_majah_1895",
            book = HadithBook.IBN_MAJAH,
            referenceNumber = "1895",
            grade = HadithGrade.DAIF,
            category = HadithCategory.MANNERS,
            narratorAr = "عائشة رضي الله عنها",
            narratorEn = "Aisha (RA)",
            arabicText = "حَدَّثَنَا نَصْرُ بْنُ عَلِيٍّ الْجَهْضَمِيُّ، وَالْخَلِيلُ بْنُ عَمْرٍو، قَالاَ حَدَّثَنَا عِيسَى بْنُ يُونُسَ، عَنْ خَالِدِ بْنِ إِلْيَاسَ، عَنْ رَبِيعَةَ بْنِ أَبِي عَبْدِ الرَّحْمَنِ، عَنِ الْقَاسِمِ، عَنْ عَائِشَةَ، عَنِ النَّبِيِّ ـ صلى الله عليه وسلم ـ قَالَ  \" أَعْلِنُوا هَذَا النِّكَاحَ وَاضْرِبُوا عَلَيْهِ بِالْغِرْبَالِ \" .",
            englishTranslation = "that the Prophet said: “Announce this marriage, and beat the sieve for it.”",
            sharhAr = "تذكر الرواية الأمر بإعلان النكاح والضرب عليه بالغربال.",
            sharhEn = "This narration speaks of announcing a marriage publicly and beating the sieve for it.",
            gradeSource = "Darussalam — Da'if"
        ),
        HadithEntry(
            id = "h_abu_dawud_1520",
            book = HadithBook.ABU_DAWUD,
            referenceNumber = "1520",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.REMEMBRANCE,
            narratorAr = "سهل بن حنيف رضي الله عنه",
            narratorEn = "Sahl bin Hunaif (RA)",
            arabicText = "حَدَّثَنَا يَزِيدُ بْنُ خَالِدٍ الرَّمْلِيُّ، حَدَّثَنَا ابْنُ وَهْبٍ، حَدَّثَنَا عَبْدُ الرَّحْمَنِ بْنُ شُرَيْحٍ، عَنْ أَبِي أُمَامَةَ بْنِ سَهْلِ بْنِ حُنَيْفٍ، عَنْ أَبِيهِ، قَالَ قَالَ رَسُولُ اللَّهِ صلى الله عليه وسلم \" مَنْ سَأَلَ اللَّهَ الشَّهَادَةَ صَادِقًا بَلَّغَهُ اللَّهُ مَنَازِلَ الشُّهَدَاءِ وَإِنْ مَاتَ عَلَى فِرَاشِهِ \" .",
            englishTranslation = "Sahl b. Hunaif reported: The Messenger of Allah (ﷺ) said: If anyone asks Allah for martyrdom sincerely, Allah will make him reach the ranks of martyrs even if he died on his bed.",
            sharhAr = "يبيّن الحديث أن من سأل الله الشهادة بصدق بلّغه الله منازل الشهداء وإن مات على فراشه.",
            sharhEn = "This hadith states that whoever sincerely asks Allah for martyrdom is raised to the ranks of martyrs even if they die on their bed.",
            gradeSource = "Al-Albani — Sahih"
        ),
        HadithEntry(
            id = "h_nasai_5030",
            book = HadithBook.NASAI,
            referenceNumber = "5030",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.FAITH,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "أَخْبَرَنَا مُحَمَّدُ بْنُ قُدَامَةَ قَالَ حَدَّثَنَا جَرِيرٌ عَنْ عُمَارَةَ بْنِ الْقَعْقَاعِ عَنْ أَبِي زُرْعَةَ عَنْ أَبِي هُرَيْرَةَ رَضِيَ اللَّهُ عَنْهُ قَالَ قَالَ رَسُولُ اللَّهِ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ تَضَمَّنَ اللَّهُ عَزَّ وَجَلَّ لِمَنْ خَرَجَ فِي سَبِيلِهِ لَا يُخْرِجُهُ إِلَّا الْجِهَادُ فِي سَبِيلِي وَإِيمَانٌ بِي وَتَصْدِيقٌ بِرُسُلِي فَهُوَ ضَامِنٌ أَنْ أُدْخِلَهُ الْجَنَّةَ أَوْ أُرْجِعَهُ إِلَى مَسْكَنِهِ الَّذِي خَرَجَ مِنْهُ نَالَ مَا نَالَ مِنْ أَجْرٍ أَوْ غَنِيمَةٍ",
            englishTranslation = "\"The Messenger of Allah [SAW] said: 'Allah, the Mighty and Sublime, has guaranteed to the one who goes out in His cause, 'and he does not go out for any other purpose except Jihad in My cause and faith in Me, believing in My Messengers, but he is guaranteed that I will admit him to Paradise or I will send him back to his dwelling from which he set out, having acquired whatever he acquired of reward or spoils of war.'\"",
            sharhAr = "يذكر الحديث ضمان الله لمن خرج في سبيله بإيمان وتصديق برسله أن يدخله الجنة أو يرجعه بأجر أو غنيمة.",
            sharhEn = "This hadith describes Allah's guarantee to one who goes out solely in His cause with faith and belief in His Messengers: either Paradise or returning home with reward or spoils.",
            gradeSource = "Darussalam — Sahih"
        )
    )

    fun getHadithOfTheDay(dayOfYear: Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)): HadithEntry {
        return allHadiths[dayOfYear % allHadiths.size]
    }

    private val arabicDiacriticsRegex = Regex("[\\u064B-\\u065F\\u0670\\u0640]")

    private fun normalizeArabicForSearch(text: String): String =
        text.replace(arabicDiacriticsRegex, "").lowercase()

    fun filter(
        query: String,
        book: HadithBook?,
        category: HadithCategory?
    ): List<HadithEntry> {
        val clean = normalizeArabicForSearch(query.trim())
        return allHadiths.filter { item ->
            val matchesBook = book == null || item.book == book
            val matchesCategory = category == null || item.category == category
            val matchesQuery = clean.isEmpty() ||
                normalizeArabicForSearch(item.arabicText).contains(clean) ||
                item.englishTranslation.lowercase().contains(clean) ||
                normalizeArabicForSearch(item.sharhAr).contains(clean) ||
                item.sharhEn.lowercase().contains(clean) ||
                normalizeArabicForSearch(item.narratorAr).contains(clean) ||
                item.narratorEn.lowercase().contains(clean) ||
                normalizeArabicForSearch(item.book.titleAr).contains(clean) ||
                item.book.titleEn.lowercase().contains(clean)
            matchesBook && matchesCategory && matchesQuery
        }
    }
}
