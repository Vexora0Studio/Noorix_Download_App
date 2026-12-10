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
    HASAN("حسن", "Hasan (Sound)")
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
    val sharhEn: String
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
            sharhEn = "A foundational principle of Islam establishing that acceptance of deeds depends on sincere intention."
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
            sharhEn = "Highlights the high rank of dedicating oneself to learning, living by, and teaching the Quran."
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
            sharhEn = "Part of true faith is guarding one's speech and choosing words that bring benefit."
        ),
        HadithEntry(
            id = "h_bukhari_7563",
            book = HadithBook.BUKHARI,
            referenceNumber = "7563",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.REMEMBRANCE,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَنِ: سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ.",
            englishTranslation = "Two phrases are light on the tongue, heavy on the Scale, and beloved to the Most Merciful: SubhanAllahi wa bihamdihi, SubhanAllahil-'Azim.",
            sharhAr = "حديث ختم به الإمام البخاري صحيحه، ويدل على عظم ثواب الذكر مع يسر النطق به.",
            sharhEn = "Imam al-Bukhari concluded his Sahih with this Hadith emphasizing the immense reward of easy, consistent Dhikr."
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
            sharhEn = "Sincerity and goodwill toward Allah, His Book, His Messenger, and all people."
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
            sharhEn = "True worth before Allah is measured by purity of heart and righteousness of action."
        ),
        HadithEntry(
            id = "h_muslim_2699",
            book = HadithBook.MUSLIM,
            referenceNumber = "2699",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.QURAN,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا، سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ.",
            englishTranslation = "Whoever treads a path seeking knowledge, Allah makes easy for them a path to Paradise.",
            sharhAr = "بشارة عظيمة لطلبة العلم النافع وتفريج الكربات والاجتماع على تلاوة القرآن.",
            sharhEn = "A great encouragement for seekers of beneficial knowledge and Quranic study."
        ),
        HadithEntry(
            id = "h_muslim_2588",
            book = HadithBook.MUSLIM,
            referenceNumber = "2588",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.CHARITY,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ، وَمَا زَادَ اللَّهُ عَبْدًا بِعَفْوٍ إِلَّا عِزًّا.",
            englishTranslation = "Charity does not decrease wealth, and Allah only increases a servant in honor through forgiveness.",
            sharhAr = "الإنفاق والعفو والتواضع أسباب للبركة والرفعة في الدنيا والآخرة.",
            sharhEn = "Giving in charity, pardoning others, and humility bring blessing and dignity."
        ),
        HadithEntry(
            id = "h_abudawud_1464",
            book = HadithBook.ABU_DAWUD,
            referenceNumber = "1464",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.QURAN,
            narratorAr = "عبد الله بن عمرو رضي الله عنهما",
            narratorEn = "Abdullah ibn Amr (RA)",
            arabicText = "يُقَالُ لِصَاحِبِ الْقُرْآنِ: اقْرَأْ وَارْتَقِ وَرَتِّلْ كَمَا كُنْتَ تُرَتِّلُ فِي الدُّنْيَا، فَإِنَّ مَنْزِلَتَكَ عِنْدَ آخِرِ آيَةٍ تَقْرَؤُهَا.",
            englishTranslation = "It will be said to the companion of the Quran: Recite, ascend, and recite with measured beauty as you used to in the world, for your station is at the last verse you recite.",
            sharhAr = "حثٌّ على ملازمة القرآن وحفظه وتدبره والعمل به.",
            sharhEn = "Encourages lifelong companionship with the Quran through memorization, reflection, and action."
        ),
        HadithEntry(
            id = "h_abudawud_4941",
            book = HadithBook.ABU_DAWUD,
            referenceNumber = "4941",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.MANNERS,
            narratorAr = "عبد الله بن عمرو رضي الله عنهما",
            narratorEn = "Abdullah ibn Amr (RA)",
            arabicText = "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ، ارْحَمُوا مَنْ فِي الأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ.",
            englishTranslation = "Those who show mercy will be shown mercy by the Most Merciful. Be merciful to those on earth, and the One above the heavens will have mercy upon you.",
            sharhAr = "من أجمع أحاديث الرحمة والرفق بالخلق جميعاً.",
            sharhEn = "Teaches universal compassion and kindness toward all creation."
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
            sharhEn = "Comprehensive Prophetic counsel uniting mindfulness of Allah, repentance, and noble character."
        ),
        HadithEntry(
            id = "h_tirmidhi_2516",
            book = HadithBook.TIRMIDHI,
            referenceNumber = "2516",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.FAITH,
            narratorAr = "عبد الله بن عباس رضي الله عنهما",
            narratorEn = "Abdullah ibn Abbas (RA)",
            arabicText = "احْفَظِ اللَّهَ يَحْفَظْكَ، احْفَظِ اللَّهَ تَجِدْهُ تُجَاهَكَ، إِذَا سَأَلْتَ فَاسْأَلِ اللَّهَ، وَإِذَا اسْتَعَنْتَ فَاسْتَعِنْ بِاللَّهِ.",
            englishTranslation = "Be mindful of Allah, and He will protect you. Be mindful of Allah, and you will find Him before you. When you ask, ask Allah; when you seek help, seek help from Allah.",
            sharhAr = "يربي القلب على التوكل واليقين وحفظ حدود الله.",
            sharhEn = "Instills deep reliance on Allah and steadfastness in upholding His guidance."
        ),
        HadithEntry(
            id = "h_tirmidhi_2317",
            book = HadithBook.TIRMIDHI,
            referenceNumber = "2317",
            grade = HadithGrade.HASAN,
            category = HadithCategory.MANNERS,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "مِنْ حُسْنِ إِسْلَامِ الْمَرْءِ تَرْكُهُ مَا لَا يَعْنِيهِ.",
            englishTranslation = "Part of the excellence of a person's Islam is leaving alone that which does not concern them.",
            sharhAr = "قاعدة في حفظ الوقت والطاقة والابتعاد عن الفضول وما لا نفع فيه.",
            sharhEn = "Wisdom on focus, preserving time, and avoiding fruitless distractions."
        ),
        HadithEntry(
            id = "h_nasai_1299",
            book = HadithBook.NASAI,
            referenceNumber = "1299",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.PRAYER,
            narratorAr = "أنس بن مالك رضي الله عنه",
            narratorEn = "Anas ibn Malik (RA)",
            arabicText = "وَجُعِلَتْ قُرَّةُ عَيْنِي فِي الصَّلَاةِ.",
            englishTranslation = "And the comfort of my eyes has been placed in Prayer.",
            sharhAr = "بيان لمكانة الصلاة كمصدر للسكينة والقرب من الله.",
            sharhEn = "Expresses how Salah was the deepest source of peace and joy for the Prophet ﷺ."
        ),
        HadithEntry(
            id = "h_nasai_2526",
            book = HadithBook.NASAI,
            referenceNumber = "2526",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.CHARITY,
            narratorAr = "سلمان بن عامر رضي الله عنه",
            narratorEn = "Salman ibn Amir (RA)",
            arabicText = "الصَّدَقَةُ عَلَى الْمِسْكِينِ صَدَقَةٌ، وَعَلَى ذِي الرَّحِمِ ثِنْتَانِ: صَدَقَةٌ وَصِلَةٌ.",
            englishTranslation = "Charity given to a poor person is one charity, while given to a relative is two: charity and maintaining family ties.",
            sharhAr = "فضل الجمع بين الصدقة وصلة الرحم ومضاعفة الأجر.",
            sharhEn = "Shows the double reward of supporting needy relatives: both charity and kinship."
        ),
        HadithEntry(
            id = "h_ibnmajah_224",
            book = HadithBook.IBN_MAJAH,
            referenceNumber = "224",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.QURAN,
            narratorAr = "أنس بن مالك رضي الله عنه",
            narratorEn = "Anas ibn Malik (RA)",
            arabicText = "طَلَبُ الْعِلْمِ فَرِيضَةٌ عَلَى كُلِّ مُسْلِمٍ.",
            englishTranslation = "Seeking beneficial knowledge is a duty upon every Muslim.",
            sharhAr = "تأكيد على أن تعلم ما يقوم به الدين والحياة مسؤولية كل مسلم ومسلمة.",
            sharhEn = "Emphasizes that learning essential faith and beneficial knowledge is a duty for every Muslim."
        ),
        HadithEntry(
            id = "h_ibnmajah_4102",
            book = HadithBook.IBN_MAJAH,
            referenceNumber = "4102",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.FAITH,
            narratorAr = "سهل بن سعد رضي الله عنه",
            narratorEn = "Sahl ibn Sa'd (RA)",
            arabicText = "ازْهَدْ فِي الدُّنْيَا يُحِبَّكَ اللَّهُ، وَازْهَدْ فِيمَا عِنْدَ النَّاسِ يُحِبَّكَ النَّاسُ.",
            englishTranslation = "Detach your heart from the excess of this world and Allah will love you; refrain from coveting what people have and people will love you.",
            sharhAr = "دعوة إلى القناعة وعفة النفس وصفاء العلاقات مع الناس.",
            sharhEn = "Teaches contentment, dignity, and freedom from envy."
        ),
        HadithEntry(
            id = "h_bukhari_1307_fasting",
            book = HadithBook.BUKHARI,
            referenceNumber = "1904",
            grade = HadithGrade.SAHIH,
            category = HadithCategory.CHARITY,
            narratorAr = "أبو هريرة رضي الله عنه",
            narratorEn = "Abu Hurayrah (RA)",
            arabicText = "مَنْ صَامَ رَمَضَانَ إِيمَانًا وَاحْتِسَابًا غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ.",
            englishTranslation = "Whoever fasts Ramadan out of sincere faith and hoping for reward from Allah will have their past sins forgiven.",
            sharhAr = "فضل صيام رمضان حين يُؤدى بإيمان صادق واحتساب للأجر عند الله.",
            sharhEn = "Highlights the immense mercy of fasting Ramadan with sincere faith and devotion."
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
