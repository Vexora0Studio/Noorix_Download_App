package com.example.data.repository

import android.icu.util.IslamicCalendar
import android.icu.util.ULocale
import com.example.data.model.PrayerName
import com.example.data.model.PrayerSchedule
import java.util.Calendar

data class HijriSnapshot(
    val day: Int,
    val monthOneBased: Int, // 1=Muharram .. 9=Ramadan .. 12=Dhul-Hijjah
    val year: Int,
    val monthNameAr: String,
    val monthNameEn: String,
    val isRamadan: Boolean,
    val isLastTenNightsRamadan: Boolean,
    val isFirstTenDhulHijjah: Boolean,
    val isWhiteDay: Boolean,
    val isMonOrThuFastingDay: Boolean
)

data class HijriEventCountdown(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val targetHijriLabelAr: String,
    val targetHijriLabelEn: String,
    val daysRemaining: Int,
    val isToday: Boolean,
    val guidanceAr: String,
    val guidanceEn: String
)

data class ZakatCalculationInput(
    val cashAndSavings: Double = 0.0,
    val goldGrams: Double = 0.0,
    val silverGrams: Double = 0.0,
    val investmentsAndGoods: Double = 0.0,
    val shortTermDebts: Double = 0.0,
    val goldPricePerGram: Double = 3900.0,
    val silverPricePerGram: Double = 52.0,
    val useSilverNisabStandard: Boolean = false,
    val hawlCompleted: Boolean = true
)

data class ZakatCalculationResult(
    val grossAssets: Double,
    val netZakatableWealth: Double,
    val goldNisabValue: Double,
    val silverNisabValue: Double,
    val activeNisabThreshold: Double,
    val isNisabMet: Boolean,
    val isZakatDue: Boolean,
    val zakatAmountDue: Double,
    val explanationAr: String,
    val explanationEn: String
)

data class VerifiedCharityOrganization(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val regionAr: String,
    val regionEn: String,
    val focusAr: String,
    val focusEn: String,
    val officialUrl: String
)

data class DailyCharityDeed(
    val id: String,
    val titleAr: String,
    val titleEn: String
)

object IslamicEventsAndZakatCalculator {

    const val GOLD_NISAB_GRAMS = 85.0
    const val SILVER_NISAB_GRAMS = 595.0
    const val ZAKAT_RATE = 0.025

    private val hijriMonthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )
    private val hijriMonthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    fun currentHijriSnapshot(nowMillis: Long = System.currentTimeMillis()): HijriSnapshot {
        val isl = IslamicCalendar(ULocale("en@calendar=islamic-umalqura")).apply {
            timeInMillis = nowMillis
        }
        val monthOneBased = (isl.get(IslamicCalendar.MONTH) + 1).coerceIn(1, 12)
        val day = isl.get(IslamicCalendar.DAY_OF_MONTH).coerceIn(1, 30)
        val year = isl.get(IslamicCalendar.YEAR)
        val greg = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val dow = greg.get(Calendar.DAY_OF_WEEK)
        return HijriSnapshot(
            day = day,
            monthOneBased = monthOneBased,
            year = year,
            monthNameAr = hijriMonthsAr[monthOneBased - 1],
            monthNameEn = hijriMonthsEn[monthOneBased - 1],
            isRamadan = monthOneBased == 9,
            isLastTenNightsRamadan = monthOneBased == 9 && day in 21..30,
            isFirstTenDhulHijjah = monthOneBased == 12 && day in 1..10,
            isWhiteDay = day in 13..15,
            isMonOrThuFastingDay = dow == Calendar.MONDAY || dow == Calendar.THURSDAY
        )
    }

    fun buildUpcomingEvents(nowMillis: Long = System.currentTimeMillis()): List<HijriEventCountdown> {
        val snap = currentHijriSnapshot(nowMillis)
        val curAbsDays = approximateHijriDays(snap.year, snap.monthOneBased, snap.day)

        fun daysUntilHijri(targetMonth: Int, targetDay: Int): Int {
            val thisYear = approximateHijriDays(snap.year, targetMonth, targetDay)
            return if (thisYear >= curAbsDays) {
                thisYear - curAbsDays
            } else {
                approximateHijriDays(snap.year + 1, targetMonth, targetDay) - curAbsDays
            }
        }

        val ramadanDays = if (snap.isRamadan) 0 else daysUntilHijri(9, 1)
        val laylatulQadrDays = if (snap.monthOneBased == 9 && snap.day <= 27) {
            27 - snap.day
        } else {
            daysUntilHijri(9, 27)
        }
        val eidFitrDays = daysUntilHijri(10, 1)
        val tenDhulHijjahDays = if (snap.isFirstTenDhulHijjah) 0 else daysUntilHijri(12, 1)
        val arafahDays = daysUntilHijri(12, 9)
        val eidAdhaDays = daysUntilHijri(12, 10)
        val ashuraDays = daysUntilHijri(1, 10)
        val nextWhiteDay = when {
            snap.day < 13 -> 13 - snap.day
            snap.day in 13..15 -> 0
            else -> (30 - snap.day) + 13
        }

        return listOf(
            HijriEventCountdown(
                id = "ev_ramadan",
                titleAr = "شهر رمضان المبارك",
                titleEn = "Blessed Month of Ramadan",
                targetHijriLabelAr = "١ رمضان",
                targetHijriLabelEn = "1 Ramadan",
                daysRemaining = ramadanDays,
                isToday = snap.isRamadan,
                guidanceAr = "الصيام وتلاوة القرآن والسحور عند الفجر والإفطار عند المغرب.",
                guidanceEn = "Fasting, daily Quran recitation, Suhoor before Fajr, and Iftar at Maghrib."
            ),
            HijriEventCountdown(
                id = "ev_qadr",
                titleAr = "العشر الأواخر وليلة القدر",
                titleEn = "Last 10 Nights & Laylat al-Qadr",
                targetHijriLabelAr = "٢١–٢٩ رمضان",
                targetHijriLabelEn = "21–29 Ramadan",
                daysRemaining = laylatulQadrDays,
                isToday = snap.isLastTenNightsRamadan,
                guidanceAr = "تحرَّ ليلة القدر في الليالي الوترية بالدعاء: اللهم إنك عفو تحب العفو فاعف عني.",
                guidanceEn = "Seek Laylat al-Qadr in the odd nights with prayer, Quran, and sincere Dua."
            ),
            HijriEventCountdown(
                id = "ev_eid_fitr",
                titleAr = "عيد الفطر المبارك",
                titleEn = "Eid al-Fitr",
                targetHijriLabelAr = "١ شوال",
                targetHijriLabelEn = "1 Shawwal",
                daysRemaining = eidFitrDays,
                isToday = eidFitrDays == 0,
                guidanceAr = "زكاة الفطر قبل صلاة العيد، والتكبير، وصلة الأرحام.",
                guidanceEn = "Pay Zakat al-Fitr before Eid prayer, recite Takbir, and share joy with family."
            ),
            HijriEventCountdown(
                id = "ev_dhul_hijjah_10",
                titleAr = "عشر ذي الحجة",
                titleEn = "First 10 Days of Dhul-Hijjah",
                targetHijriLabelAr = "١ ذو الحجة",
                targetHijriLabelEn = "1 Dhul-Hijjah",
                daysRemaining = tenDhulHijjahDays,
                isToday = snap.isFirstTenDhulHijjah,
                guidanceAr = "أعظم أيام العام للعمل الصالح والذكر والتكبير والصيام.",
                guidanceEn = "The greatest days of the year for righteous deeds, Dhikr, charity, and fasting."
            ),
            HijriEventCountdown(
                id = "ev_arafah",
                titleAr = "يوم عرفة",
                titleEn = "Day of Arafah",
                targetHijriLabelAr = "٩ ذو الحجة",
                targetHijriLabelEn = "9 Dhul-Hijjah",
                daysRemaining = arafahDays,
                isToday = arafahDays == 0,
                guidanceAr = "صيامه يكفر السنة الماضية والباقية لغير الحاج، والإكثار من الدعاء والتهليل.",
                guidanceEn = "Fasting on Arafah expiates two years of sins for non-pilgrims; multiply Dua and Dhikr."
            ),
            HijriEventCountdown(
                id = "ev_eid_adha",
                titleAr = "عيد الأضحى المبارك",
                titleEn = "Eid al-Adha",
                targetHijriLabelAr = "١٠ ذو الحجة",
                targetHijriLabelEn = "10 Dhul-Hijjah",
                daysRemaining = eidAdhaDays,
                isToday = eidAdhaDays == 0,
                guidanceAr = "صلاة العيد والتكبير المقيد والمطلق والأضحية وتفقد المحتاجين.",
                guidanceEn = "Eid prayer, Takbirat, Qurbani/Udhiyah sharing, and generosity toward neighbors."
            ),
            HijriEventCountdown(
                id = "ev_ashura",
                titleAr = "يوم عاشوراء",
                titleEn = "Day of Ashura",
                targetHijriLabelAr = "١٠ محرم",
                targetHijriLabelEn = "10 Muharram",
                daysRemaining = ashuraDays,
                isToday = ashuraDays == 0,
                guidanceAr = "صيام عاشوراء مع يوم قبله أو بعده سنةً نبويةً مباركة.",
                guidanceEn = "Fasting the 10th of Muharram (along with the 9th or 11th) is an authentic Sunnah."
            ),
            HijriEventCountdown(
                id = "ev_white_days",
                titleAr = "الأيام البيض (١٣، ١٤، ١٥)",
                titleEn = "The White Days (13, 14, 15)",
                targetHijriLabelAr = "١٣–١٥ من كل شهر هجري",
                targetHijriLabelEn = "13–15 Every Hijri Month",
                daysRemaining = nextWhiteDay,
                isToday = snap.isWhiteDay,
                guidanceAr = "صيام ثلاثة أيام من كل شهر يعدل صيام الدهر كله.",
                guidanceEn = "Fasting the 13th, 14th, and 15th of each Hijri month carries tremendous reward."
            )
        )
    }

    fun getSuhoorAndIftarTimes(schedule: PrayerSchedule?): Pair<String, String> {
        val fajr = schedule?.entries?.firstOrNull { it.prayer == PrayerName.FAJR }?.timeFormatted ?: "--:--"
        val maghrib = schedule?.entries?.firstOrNull { it.prayer == PrayerName.MAGHRIB }?.timeFormatted ?: "--:--"
        return fajr to maghrib
    }

    fun calculateZakat(input: ZakatCalculationInput): ZakatCalculationResult {
        val safeGoldPrice = input.goldPricePerGram.coerceAtLeast(0.0)
        val safeSilverPrice = input.silverPricePerGram.coerceAtLeast(0.0)
        val goldValue = input.goldGrams.coerceAtLeast(0.0) * safeGoldPrice
        val silverValue = input.silverGrams.coerceAtLeast(0.0) * safeSilverPrice
        val gross = input.cashAndSavings.coerceAtLeast(0.0) +
            goldValue +
            silverValue +
            input.investmentsAndGoods.coerceAtLeast(0.0)
        val netWealth = (gross - input.shortTermDebts.coerceAtLeast(0.0)).coerceAtLeast(0.0)

        val goldNisab = GOLD_NISAB_GRAMS * safeGoldPrice
        val silverNisab = SILVER_NISAB_GRAMS * safeSilverPrice
        val activeNisab = if (input.useSilverNisabStandard) silverNisab else goldNisab

        val nisabMet = activeNisab > 0.0 && netWealth >= activeNisab
        val zakatDue = nisabMet && input.hawlCompleted
        val amountDue = if (zakatDue) netWealth * ZAKAT_RATE else 0.0

        val explanationAr = when {
            activeNisab <= 0.0 -> "أدخل سعر جرام الذهب أو الفضة اليوم لحساب النصاب بدقة."
            !nisabMet -> "صافي المال المدخر أقل من النصاب المحدد؛ لا تجب زكاة المال حالياً."
            !input.hawlCompleted -> "المال بلغ النصاب، وتجب الزكاة عند تمام الحول الهجري الكامل على النصاب."
            else -> "تجب الزكاة بنسبة ٢.٥٪ لبلوغ النصاب وتمام الحول. (يرجى مراجعة الأسعار السوقية المحدثة)."
        }
        val explanationEn = when {
            activeNisab <= 0.0 -> "Enter today's local gold or silver price per gram to compute the Nisab threshold."
            !nisabMet -> "Net zakatable wealth is below the active Nisab threshold; Zakat is not obligatory right now."
            !input.hawlCompleted -> "Nisab is reached; Zakat becomes due once one full Hijri year (Hawl) passes."
            else -> "Nisab & Hawl are both met — Zakat due at 2.5%. Verify current market metal prices."
        }

        return ZakatCalculationResult(
            grossAssets = gross,
            netZakatableWealth = netWealth,
            goldNisabValue = goldNisab,
            silverNisabValue = silverNisab,
            activeNisabThreshold = activeNisab,
            isNisabMet = nisabMet,
            isZakatDue = zakatDue,
            zakatAmountDue = amountDue,
            explanationAr = explanationAr,
            explanationEn = explanationEn
        )
    }

    val verifiedCharityDirectory: List<VerifiedCharityOrganization> = listOf(
        VerifiedCharityOrganization(
            id = "ch_egyptian_food_bank",
            nameAr = "بنك الطعام المصري (مصر)",
            nameEn = "Egyptian Food Bank (Egypt)",
            regionAr = "جمهورية مصر العربية",
            regionEn = "Egypt",
            focusAr = "إطعام الأسر المستحقة والأمن الغذائي",
            focusEn = "Food security and family support",
            officialUrl = "https://www.efb.eg"
        ),
        VerifiedCharityOrganization(
            id = "ch_ehsan",
            nameAr = "منصة إحسان الوطنية للعمل الخيري",
            nameEn = "Ehsan National Charity Platform",
            regionAr = "المملكة العربية السعودية",
            regionEn = "Saudi Arabia",
            focusAr = "الزكاة والصدقات والكفالات عبر القنوات الرسمية",
            focusEn = "Official regulated Zakat and Sadaqah programs",
            officialUrl = "https://ehsan.sa"
        ),
        VerifiedCharityOrganization(
            id = "ch_zakat_house",
            nameAr = "بيت الزكاة والصدقات المصري",
            nameEn = "Bait Al-Zakat Wal-Sadaqat (Al-Azhar)",
            regionAr = "الأزهر الشريف • مصر",
            regionEn = "Egypt",
            focusAr = "مصارف الزكاة الشرعية والرعاية الصحية والاجتماعية",
            focusEn = "Shariah-compliant Zakat distribution and healthcare",
            officialUrl = "https://baitzakat.org.eg"
        ),
        VerifiedCharityOrganization(
            id = "ch_islamic_relief",
            nameAr = "الإغاثة الإسلامية العالمية",
            nameEn = "Islamic Relief Worldwide",
            regionAr = "دولي",
            regionEn = "International",
            focusAr = "الإغاثة الإنسانية والمياه النظيفة وكفالة الأيتام",
            focusEn = "Global humanitarian relief, clean water, and orphan care",
            officialUrl = "https://www.islamic-relief.org"
        )
    )

    val dailyCharityDeeds: List<DailyCharityDeed> = listOf(
        DailyCharityDeed("cd1", "ابتسامة صادقة وكلمة طيبة لأسرتك أو زملائك", "Offer a warm smile and a kind word to family or colleagues"),
        DailyCharityDeed("cd2", "إماطة الأذى عن الطريق أو ترك مكانك أنظف", "Remove a hazard from a walkway or leave shared spaces cleaner"),
        DailyCharityDeed("cd3", "التصدق بمبلغ يسير أو سقيا ماء لمن يعمل في الخارج", "Give a small Sadaqah or offer cool water to an outdoor worker"),
        DailyCharityDeed("cd4", "صلة رحم بمكالمة أو رسالة اطمئنان لوالديك أو أقاربك", "Check on your parents or relatives with a caring call or message"),
        DailyCharityDeed("cd5", "تعليم فائدة قرآنية أو دعاء صحيح لمن تحب", "Share a beneficial Quranic reflection or authentic Dua")
    )

    private fun approximateHijriDays(year: Int, month: Int, day: Int): Int {
        return year * 354 + (month - 1) * 30 + day
    }
}
