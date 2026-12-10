package com.example.data.repository

import java.util.UUID

enum class LibraryCategory(val id: String, val titleAr: String, val titleEn: String) {
    SEERAH("seerah", "السيرة النبوية", "Prophetic Seerah"),
    PROPHETS("prophets", "قصص الأنبياء", "Stories of Prophets"),
    COMPANIONS("companions", "سير الصحابة", "Companions (Sahabah)"),
    FIQH("fiqh", "الفقه الميسر", "Simplified Fiqh"),
    AQEEDAH("aqeedah", "العقيدة الصحيحة", "Sound Aqeedah"),
    TAFSIR("tafsir", "تفسير مختار", "Selected Tafsir"),
    QURAN_SCIENCES("quran_sciences", "علوم القرآن", "Quran Sciences"),
    HADITH_SCIENCES("hadith_sciences", "علوم الحديث", "Hadith Sciences"),
    ETHICS("ethics", "الأخلاق والآداب", "Ethics & Manners"),
    FAMILY("family", "الأسرة والتربية", "Family & Upbringing")
}

data class LibraryArticle(
    val id: String,
    val category: LibraryCategory,
    val titleAr: String,
    val titleEn: String,
    val summaryAr: String,
    val summaryEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val sourceNoteAr: String,
    val sourceNoteEn: String,
    val readingMinutes: Int
)

enum class AcademyTrack(val id: String, val titleAr: String, val titleEn: String) {
    TAJWEED("tajweed", "أحكام التجويد", "Tajweed Basics"),
    MAKHARIJ("makharij", "مخارج الحروف", "Makharij al-Huruf"),
    BEGINNER_QURAN("beginner_quran", "قراءة القرآن للمبتدئين", "Beginner Quran Reading"),
    SALAH("salah", "فقه الصلاة", "Salah Foundations"),
    WUDU("wudu", "الوضوء والطهارة", "Wudu & Purification"),
    AQEEDAH("aqeedah", "أساسيات العقيدة", "Aqeedah Essentials"),
    SEERAH("seerah", "محطات السيرة", "Seerah Milestones"),
    FIQH("fiqh", "العبادات والمعاملات", "Essential Fiqh")
}

data class AcademyLessonQuiz(
    val questionAr: String,
    val questionEn: String,
    val optionsAr: List<String>,
    val optionsEn: List<String>,
    val correctIndex: Int
)

data class AcademyLesson(
    val id: String,
    val trackId: String,
    val order: Int,
    val titleAr: String,
    val titleEn: String,
    val contentAr: String,
    val contentEn: String,
    val quiz: AcademyLessonQuiz
)

data class AcademyCourse(
    val id: String,
    val track: AcademyTrack,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val descEn: String,
    val levelLabelAr: String,
    val levelLabelEn: String,
    val lessons: List<AcademyLesson>
)

object IslamicLibraryRepository {

    val articles: List<LibraryArticle> = listOf(
        LibraryArticle(
            id = "lib_seerah_1",
            category = LibraryCategory.SEERAH,
            titleAr = "ملامح من الهجرة النبوية وبناء مجتمع المدينة",
            titleEn = "Highlights of the Prophetic Hijrah & Building Madinah",
            summaryAr = "دروس التخطيط والتوكل والمؤاخاة وثيقة المدينة.",
            summaryEn = "Lessons in careful planning, reliance on Allah, brotherhood, and civic harmony.",
            bodyAr = "جمعت الهجرة النبوية من مكة إلى المدينة المنورة بين الأخذ التام بالأسباب والتوكل الصادق على الله.\n\nبعد الوصول إلى المدينة أرسى النبي ﷺ ركائز المجتمع المتماسك: بناء المسجد النبوي، والمؤاخاة بين المهاجرين والأنصار، وإرساء وثيقة التعايش والعدل.",
            bodyEn = "The Prophetic migration from Makkah to Madinah harmonized thorough strategic preparation with deep trust in Allah.\n\nUpon arrival, the Prophet ﷺ established a cohesive community through the Mosque, brotherhood between Muhajirun and Ansar, and a charter of mutual justice.",
            sourceNoteAr = "مرجع: الرحيق المختوم وسيرة ابن هشام",
            sourceNoteEn = "Source: Ar-Raheeq Al-Makhtum & Sirah Ibn Hisham",
            readingMinutes = 4
        ),
        LibraryArticle(
            id = "lib_prophets_1",
            category = LibraryCategory.PROPHETS,
            titleAr = "دروس الثبات من قصص أولي العزم من الرسل",
            titleEn = "Steadfastness in the Stories of the Five Firm Messengers",
            summaryAr = "نوح وإبراهيم وموسى وعيسى ومحمد عليهم الصلاة والسلام.",
            summaryEn = "Nuh, Ibrahim, Musa, Isa, and Muhammad (peace be upon them all).",
            bodyAr = "ذكر الله في كتابه قصص الأنبياء تثبيتاً لقلوب المؤمنين؛ ففي قصة نوح صبر مئات السنين، وفي قصة إبراهيم صدق الخُلّة، وفي قصة موسى اليقين عند الشدائد، حتى خاتمهم محمد ﷺ رحمةً للعالمين.",
            bodyEn = "Quranic narratives of the Prophets strengthen believers' hearts: centuries of patience in Nuh (AS), devotion in Ibrahim (AS), conviction at the sea in Musa (AS), culminating in Muhammad ﷺ as a mercy to all worlds.",
            sourceNoteAr = "مرجع: القرآن الكريم (الأحقاف: ٣٥، الشورى: ١٣)",
            sourceNoteEn = "Source: Holy Quran (46:35, 42:13)",
            readingMinutes = 4
        ),
        LibraryArticle(
            id = "lib_companions_1",
            category = LibraryCategory.COMPANIONS,
            titleAr = "أبو بكر الصديق وعمر الفاروق: نماذج في الصدق والعدل",
            titleEn = "Abu Bakr & Umar (RA): Models of Truthfulness and Justice",
            summaryAr = "مواقف خالدة في نصرة الحق وخدمة الناس.",
            summaryEn = "Enduring examples of integrity, humility, and public responsibility.",
            bodyAr = "لقّب النبي ﷺ أبا بكر بالصديق لسرعة تصديقه وبذله ماله ونفسه في سبيل الله، وامتاز عمر الفاروق رضي الله عنه بالعدل وتفقد أحوال الرعية والتواضع الشديد.",
            bodyEn = "Abu Bakr earned the title As-Siddiq for unwavering faith and generosity, while Umar al-Faruq (RA) became a timeless model of impartial justice and tireless care for people.",
            sourceNoteAr = "مرجع: سير أعلام النبلاء وصحيح البخاري",
            sourceNoteEn = "Source: Siyar A'lam an-Nubala & Sahih al-Bukhari",
            readingMinutes = 3
        ),
        LibraryArticle(
            id = "lib_fiqh_1",
            category = LibraryCategory.FIQH,
            titleAr = "اليسر ورفع الحرج في فقه العبادات اليومية",
            titleEn = "Ease and Practical Clarity in Daily Worship Fiqh",
            summaryAr = "فهم شروط الطهارة وأركان الصلاة والسنن الراتبة.",
            summaryEn = "Understanding purification conditions, pillars of Salah, and daily Sunnahs.",
            bodyAr = "شريعة الإسلام مبنية على التيسير دون تفريط؛ فالوضوء يطهر الظاهر والقلب، والصلاة لها أركان وواجبات وسنن تزيد الخشوع والطمأنينة.",
            bodyEn = "Islamic jurisprudence balances ease with devotion: Wudu purifies body and mind, while knowing the pillars vs. Sunnahs of Salah gives confidence and serenity.",
            sourceNoteAr = "مرجع: الفقه الميسر على ضوء الكتاب والسنة",
            sourceNoteEn = "Source: Al-Fiqh al-Muyassar",
            readingMinutes = 4
        ),
        LibraryArticle(
            id = "lib_aqeedah_1",
            category = LibraryCategory.AQEEDAH,
            titleAr = "الإيمان بالله وأسمائه الحسنى وأثره في طمأنينة القلب",
            titleEn = "Knowing Allah's Beautiful Names & Inner Peace",
            summaryAr = "التدبر العملي في معاني الرحمن والسميع والبصير واللطيف.",
            summaryEn = "Living by the meanings of Ar-Rahman, As-Sami', Al-Basir, and Al-Latif.",
            bodyAr = "معرفة أسماء الله الحسنى تثمر محبةً ورجاءً وخشية؛ فمن علم أن الله اللطيف الخبير اطمأن لقضائه، ومن علم أنه التواب بادر بالاستغفار والعمل الصالح.",
            bodyEn = "Reflecting on Allah's Names nourishes hope, reverence, and calm. Recognizing Him as Al-Latif brings serenity in hardship, and as At-Tawwab inspires continual renewal.",
            sourceNoteAr = "مرجع: القرآن الكريم (الأعراف: ١٨٠)",
            sourceNoteEn = "Source: Holy Quran (7:180)",
            readingMinutes = 3
        ),
        LibraryArticle(
            id = "lib_tafsir_1",
            category = LibraryCategory.TAFSIR,
            titleAr = "تدبر سورة الفاتحة: أم الكتاب ومفتاح المناجاة",
            titleEn = "Reflecting on Surah Al-Faatiha: The Opening Conversation",
            summaryAr = "تبدأ بالحمد والثناء وتنتهي بسؤال الهداية للثبات.",
            summaryEn = "Moving from praise of Allah to devotion and seeking upright guidance.",
            bodyAr = "سورة الفاتحة حوار يومي متجدد بين العبد وربه في كل ركعة: ثناء بالحمد والربوبية والرحمة، ثم إعلان العبادة والاستعانة، ثم أعظم دعاء: اهدنا الصراط المستقيم.",
            bodyEn = "Al-Faatiha anchors every Rak'ah as an intimate dialogue: praise and gratitude first, exclusive devotion and reliance next, culminating in the supreme prayer for guidance.",
            sourceNoteAr = "مرجع: التفسير الميسر وتفسير ابن كثير",
            sourceNoteEn = "Source: At-Tafsir al-Muyassar & Tafsir Ibn Kathir",
            readingMinutes = 4
        ),
        LibraryArticle(
            id = "lib_quran_sci_1",
            category = LibraryCategory.QURAN_SCIENCES,
            titleAr = "مدخل إلى المكي والمدني وترتيب المصحف",
            titleEn = "Introduction to Meccan/Madinan Surahs & Mushaf Structure",
            summaryAr = "الفروق الموضوعية والأسلوبية وسبب النزول.",
            summaryEn = "Core themes, revelation contexts, and preservation of the 114 Surahs.",
            bodyAr = "يمتاز القرآن المكي بتركيزه على أصول العقيدة والإيمان والآخرة، بينما يفصّل القرآن المدني أحكام التشريع وبناء الأسرة والمجتمع، وتكامل الاثنان في المصحف المحفوظ.",
            bodyEn = "Meccan revelations anchor creed, accountability, and moral conscience, while Madinan Surahs detail law, community ethics, and stewardship—united in a preserved Mushaf.",
            sourceNoteAr = "مرجع: مباحث في علوم القرآن",
            sourceNoteEn = "Source: Studies in Quranic Sciences",
            readingMinutes = 4
        ),
        LibraryArticle(
            id = "lib_hadith_sci_1",
            category = LibraryCategory.HADITH_SCIENCES,
            titleAr = "كيف حفظ علماء الحديث السنة النبوية بالسند المتصل؟",
            titleEn = "How Scholars Preserved Hadith Through the Chain (Isnad)",
            summaryAr = "التعريف بالصحيح والحسن وأشهر المصنفات الستة.",
            summaryEn = "Understanding Sahih/Hasan grading and the Six Canonical Books.",
            bodyAr = "اشترط المحدثون للحديث الصحيح خمسة شروط: اتصال السند، وعدالة الرواة، وضبطهم، وعدم الشذوذ، وعدم العلة، مما أنتج أدق منظومة توثيق تاريخي.",
            bodyEn = "Hadith scholars verified five strict criteria for Sahih narration: an unbroken chain, narrator integrity, precision of memory, absence of contradiction, and absence of hidden flaws.",
            sourceNoteAr = "مرجع: مقدمة ابن الصلاح وتيسير مصطلح الحديث",
            sourceNoteEn = "Source: Muqaddimah Ibn as-Salah",
            readingMinutes = 4
        ),
        LibraryArticle(
            id = "lib_ethics_1",
            category = LibraryCategory.ETHICS,
            titleAr = "الأخلاق النبوية في الصدق والأمانة وحسن الجوار",
            titleEn = "Prophetic Character: Truthfulness, Trust & Kindness",
            summaryAr = "الخلق الحسن أثقل ما يوضع في ميزان العبد.",
            summaryEn = "Good character as the heaviest virtue on the Day of Judgment.",
            bodyAr = "بيّن النبي ﷺ أن أقرب الناس منه مجلساً أحسنهم أخلاقاً، وأن الإحسان يشمل الكلمة الطيبة، وإكرام الجار، والأمانة في العمل، والرفق في المعاملة.",
            bodyEn = "The Prophet ﷺ taught that those closest to him in rank are best in character—expressed through honesty, trustworthy work, gentle speech, and care for neighbors.",
            sourceNoteAr = "مرجع: رياض الصالحين - كتاب الأدب",
            sourceNoteEn = "Source: Riyad as-Salihin",
            readingMinutes = 3
        ),
        LibraryArticle(
            id = "lib_family_1",
            category = LibraryCategory.FAMILY,
            titleAr = "السكن والمودة وبناء الأسرة المسلمة بالرحمة",
            titleEn = "Tranquility & Compassion in the Muslim Family",
            summaryAr = "وصايا القرآن والسنة في بر الوالدين وتربية الأبناء.",
            summaryEn = "Quranic and Prophetic guidance on honoring parents and nurturing children.",
            bodyAr = "جعل الإسلام الأسرة أساس الاستقرار؛ فبدأ ببر الوالدين والإحسان إليهما، وربط بين المودة والرحمة في الزوجية، وأوصى بتربية الأبناء على المحبة والقدوة الحسنة.",
            bodyEn = "Islam roots social wellbeing in family compassion: honoring parents with gratitude, fostering mercy between spouses, and raising children through loving role-modeling.",
            sourceNoteAr = "مرجع: الروم: ٢١، الإسراء: ٢٣",
            sourceNoteEn = "Source: Holy Quran (30:21, 17:23)",
            readingMinutes = 4
        )
    )

    val academyCourses: List<AcademyCourse> = listOf(
        AcademyCourse(
            id = "course_tajweed",
            track = AcademyTrack.TAJWEED,
            titleAr = "دورة أساسيات التجويد",
            titleEn = "Tajweed Foundations",
            descAr = "تعلم النون الساكنة والتنوين والمدود بأمثلة قرآنية واضحة.",
            descEn = "Learn Noon Sakinah, Tanween, and Madd rules with clear examples.",
            levelLabelAr = "المستوى التأسيسي",
            levelLabelEn = "Foundational",
            lessons = listOf(
                AcademyLesson(
                    id = "tj_1",
                    trackId = "course_tajweed",
                    order = 1,
                    titleAr = "أحكام النون الساكنة والتنوين (الإظهار والإدغام)",
                    titleEn = "Noon Sakinah: Izhar & Idgham",
                    contentAr = "أحكام النون الساكنة والتنوين أربعة: الإظهار الحلقي عند حروف (ء هـ ع ح غ خ)، والإدغام في (يرملون)، والإقلاب عند الباء، والإخفاء الحقيقي عند باقي الحروف.",
                    contentEn = "Noon Sakinah & Tanween have 4 rules: Izhar (clear reading before throat letters), Idgham (merging into Ya-Ra-Meem-Lam-Waw-Noon), Iqlab (changing to Meem before Ba), and Ikhfa.",
                    quiz = AcademyLessonQuiz(
                        questionAr = "ما عدد حروف الإظهار الحلقي للنون الساكنة والتنوين؟",
                        questionEn = "How many throat letters trigger Izhar Halqi?",
                        optionsAr = listOf("٤ أحرف", "٦ أحرف", "٨ أحرف", "١٠ أحرف"),
                        optionsEn = listOf("4 letters", "6 letters", "8 letters", "10 letters"),
                        correctIndex = 1
                    )
                ),
                AcademyLesson(
                    id = "tj_2",
                    trackId = "course_tajweed",
                    order = 2,
                    titleAr = "أحكام المد الطبيعي والمد الفرعي",
                    titleEn = "Natural Madd & Secondary Madd",
                    contentAr = "المد الطبيعي يُمد بمقدار حركتين فقط ولا يتوقف على همز أو سكون، أما المد المتصل والمنفصل فيُمدان أربع أو خمس حركات.",
                    contentEn = "Natural Madd (Madd Tabi'i) is elongated for 2 counts when no Hamza or Sukoon follows, whereas Connected/Separated Madd extends 4-5 counts.",
                    quiz = AcademyLessonQuiz(
                        questionAr = "ما مقدار مد المد الطبيعي في القراءة؟",
                        questionEn = "How many counts is Natural Madd (Madd Tabi'i) held?",
                        optionsAr = listOf("حركتان", "٤ حركات", "٦ حركات", "حركة واحدة"),
                        optionsEn = listOf("2 counts", "4 counts", "6 counts", "1 count"),
                        correctIndex = 0
                    )
                )
            )
        ),
        AcademyCourse(
            id = "course_makharij",
            track = AcademyTrack.MAKHARIJ,
            titleAr = "دورة مخارج الحروف الصحيحة",
            titleEn = "Makharij al-Huruf",
            descAr = "مخارج الحروف الخمسة الرئيسة لنطق عربي قرآني سليم.",
            descEn = "Master the five primary articulation regions for clear Quranic pronunciation.",
            levelLabelAr = "متوسط",
            levelLabelEn = "Intermediate",
            lessons = listOf(
                AcademyLesson(
                    id = "mk_1",
                    trackId = "course_makharij",
                    order = 1,
                    titleAr = "المخارج العامة الخمسة للحروف",
                    titleEn = "The 5 Major Articulation Areas",
                    contentAr = "تتوزع مخارج الحروف على خمسة مخارج عامة: الجوف (حروف المد الثلاثة)، الحلق، اللسان، الشفتان، والخيشوم (للغنة).",
                    contentEn = "All Arabic letters originate from 5 main areas: Al-Jawf (empty cavity for vowels), Al-Halq (throat), Al-Lisan (tongue), Ash-Shafatan (lips), and Al-Khayshum (nasal passage for Ghunnah).",
                    quiz = AcademyLessonQuiz(
                        questionAr = "ما هو المخرج الخاص بصوت الغنة المصاحبة للنون والميم؟",
                        questionEn = "Which articulation area produces the nasal Ghunnah sound?",
                        optionsAr = listOf("الشفتان", "الخيشوم", "الجوف", "أقصى اللسان"),
                        optionsEn = listOf("Lips", "Al-Khayshum (Nasal cavity)", "Jawf", "Back of tongue"),
                        correctIndex = 1
                    )
                )
            )
        ),
        AcademyCourse(
            id = "course_salah_wudu",
            track = AcademyTrack.SALAH,
            titleAr = "أكاديمية الطهارة والصلاة الصحيحة",
            titleEn = "Wudu & Salah Mastery",
            descAr = "شروط وفروض وسنن الوضوء والصلاة خطوة بخطوة.",
            descEn = "Obligatory pillars and Prophetic Sunnahs of Wudu and Salah.",
            levelLabelAr = "أساسي للجميع",
            levelLabelEn = "Essential",
            lessons = listOf(
                AcademyLesson(
                    id = "sw_1",
                    trackId = "course_salah_wudu",
                    order = 1,
                    titleAr = "فروض الوضوء الستة ومبطلاته",
                    titleEn = "Pillars & Nullifiers of Wudu",
                    contentAr = "فروض الوضوء: النية، غسل الوجه، غسل اليدين إلى المرفقين، مسح الرأس، غسل الرجلين إلى الكعبين، والترتيب والموالاة.",
                    contentEn = "Wudu pillars: intention, washing face, washing arms to elbows, wiping head, washing feet to ankles, and performing them in sequence.",
                    quiz = AcademyLessonQuiz(
                        questionAr = "إلى أين يُغسل الذراعان في الوضوء؟",
                        questionEn = "Up to where must the arms be washed in Wudu?",
                        optionsAr = listOf("إلى الرسغين فقط", "إلى المرفقين مع إدخالهما", "إلى نصف الساعد", "الأصابع فقط"),
                        optionsEn = listOf("Wrists only", "Up to and including elbows", "Mid-forearm", "Fingers only"),
                        correctIndex = 1
                    )
                ),
                AcademyLesson(
                    id = "sw_2",
                    trackId = "course_salah_wudu",
                    order = 2,
                    titleAr = "الطمأنينة والخشوع في أركان الصلاة",
                    titleEn = "Tranquility (Tuma'ninah) in Salah",
                    contentAr = "الطمأنينة في كل ركن (الركوع، الاعتدال، السجود، والجلوس بين السجدتين) ركن أساسي لا تصح الصلاة بدونه وتبعث السكينة في القلب.",
                    contentEn = "Settling calmly (Tuma'ninah) in bowing, rising, prostrating, and sitting is an obligatory pillar that brings deep spiritual focus.",
                    quiz = AcademyLessonQuiz(
                        questionAr = "ما حكم الطمأنينة في الركوع والسجود أثناء الصلاة؟",
                        questionEn = "What is the ruling of calm stillness (Tuma'ninah) in Ruku and Sujud?",
                        optionsAr = listOf("مستحبة فقط", "ركن أساسي في الصلاة", "مباحة", "خاصة بالنوافل"),
                        optionsEn = listOf("Optional only", "An obligatory pillar of Salah", "Extra only", "For Sunnah prayers only"),
                        correctIndex = 1
                    )
                )
            )
        ),
        AcademyCourse(
            id = "course_aqeedah_seerah",
            track = AcademyTrack.AQEEDAH,
            titleAr = "مبادئ العقيدة والسيرة والقراءة الميسرة",
            titleEn = "Aqeedah, Seerah & Beginner Reading",
            descAr = "خلاصة أركان الإيمان ومحطات السيرة النبوية وآداب قراءة القرآن.",
            descEn = "Pillars of Iman, Seerah milestones, and beginner Quran reading etiquette.",
            levelLabelAr = "مبتدئ",
            levelLabelEn = "Beginner",
            lessons = listOf(
                AcademyLesson(
                    id = "as_1",
                    trackId = "course_aqeedah_seerah",
                    order = 1,
                    titleAr = "أركان الإيمان الستة وآداب تلاوة القرآن",
                    titleEn = "The 6 Pillars of Iman & Quran Etiquette",
                    contentAr = "أركان الإيمان ستة كما في حديث جبريل: الإيمان بالله، وملائكته، وكتبه، ورسله، واليوم الآخر، والقدر خيره وشره. ومن آداب التلاوة الاستعاذة والبسملة والخشوع.",
                    contentEn = "The 6 Pillars of Faith: Allah, His angels, His books, His messengers, the Last Day, and Divine Decree. Quran etiquette includes seeking refuge from Shaytan, saying Bismillah, and reading attentively.",
                    quiz = AcademyLessonQuiz(
                        questionAr = "ما الذي يُسن قوله قبل البدء في قراءة القرآن الكريم؟",
                        questionEn = "What is recommended before beginning Quran recitation?",
                        optionsAr = listOf("الاستعاذة بالله من الشيطان ثم البسملة", "التكبير ثلاثاً", "الدعاء بعد القراءة فقط", "الصمت دقيقتين"),
                        optionsEn = listOf("Seeking refuge (Isti'adhah) then Bismillah", "Three Takbirs", "Closing Dua only", "Two minutes silence"),
                        correctIndex = 0
                    )
                )
            )
        )
    )

    fun createUnofficialCertificate(
        course: AcademyCourse,
        learnerName: String,
        scorePct: Int,
        issuedDateKey: String
    ): AcademyCertificate {
        return AcademyCertificate(
            id = "cert_${course.id}_${UUID.randomUUID().toString().take(8)}",
            courseId = course.id,
            courseTitleAr = course.titleAr,
            courseTitleEn = course.titleEn,
            learnerName = learnerName.trim().ifBlank { "طالب علم / Noorix Learner" },
            scorePct = scorePct.coerceIn(0, 100),
            issuedDateKey = issuedDateKey,
            issuedTimestampMillis = System.currentTimeMillis()
        )
    }
}
