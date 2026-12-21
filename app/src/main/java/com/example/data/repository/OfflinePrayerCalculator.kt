package com.example.data.repository

import android.icu.util.IslamicCalendar
import android.icu.util.ULocale
import com.example.data.model.PrayerName
import com.example.data.model.PrayerSchedule
import com.example.data.model.PrayerTimeEntry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Pure local astronomical prayer time calculator based on standard solar position equations
 * (Jean Meeus / PrayTimes). Works 100% offline with zero network calls and never fabricates times.
 */
object OfflinePrayerCalculator {

    private data class MethodParams(
        val fajrAngle: Double,
        val ishaAngle: Double? = null,
        val ishaMinutesAfterMaghrib: Double? = null
    )

    private fun paramsForMethod(methodId: Int): MethodParams {
        return when (methodId) {
            4 -> MethodParams(fajrAngle = 18.5, ishaMinutesAfterMaghrib = 90.0) // Umm Al-Qura
            5 -> MethodParams(fajrAngle = 19.5, ishaAngle = 17.5) // Egyptian General Authority
            3 -> MethodParams(fajrAngle = 18.0, ishaAngle = 17.0) // Muslim World League
            2 -> MethodParams(fajrAngle = 15.0, ishaAngle = 15.0) // ISNA
            1 -> MethodParams(fajrAngle = 18.0, ishaAngle = 18.0) // Karachi
            13 -> MethodParams(fajrAngle = 18.0, ishaAngle = 17.0) // Diyanet Turkey
            8 -> MethodParams(fajrAngle = 19.5, ishaMinutesAfterMaghrib = 90.0) // Gulf Region
            12 -> MethodParams(fajrAngle = 12.0, ishaAngle = 12.0) // UOIF France
            else -> MethodParams(fajrAngle = 18.0, ishaAngle = 17.0)
        }
    }

    fun resolveTimeZone(timezoneId: String): TimeZone {
        val trimmed = timezoneId.trim()
        if (trimmed.isEmpty()) return TimeZone.getDefault()
        val tz = TimeZone.getTimeZone(trimmed)
        return if (tz.id.equals("GMT", ignoreCase = true) &&
            !trimmed.equals("GMT", ignoreCase = true) &&
            !trimmed.equals("UTC", ignoreCase = true) &&
            !trimmed.equals("Etc/UTC", ignoreCase = true) &&
            !trimmed.equals("Etc/GMT", ignoreCase = true)
        ) {
            TimeZone.getDefault()
        } else {
            tz
        }
    }

    fun calculateSchedule(
        latitude: Double,
        longitude: Double,
        locationLabel: String,
        methodId: Int,
        asrSchoolId: Int,
        calendar: Calendar = Calendar.getInstance(),
        dstOffsetHours: Int = 0,
        timezone: String = ""
    ): PrayerSchedule {
        val resolvedTimeZone = if (timezone.isNotBlank()) {
            resolveTimeZone(timezone)
        } else {
            calendar.timeZone
        }
        val workingCal = Calendar.getInstance(resolvedTimeZone).apply {
            timeInMillis = calendar.timeInMillis
        }
        val year = workingCal.get(Calendar.YEAR)
        val month = workingCal.get(Calendar.MONTH) + 1
        val day = workingCal.get(Calendar.DAY_OF_MONTH)

        val timeZoneOffsetHours =
            resolvedTimeZone.getOffset(workingCal.timeInMillis) / 3_600_000.0

        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)
        val params = paramsForMethod(methodId)

        val dhuhr = computeMidDay(jd, 12.0, timeZoneOffsetHours, longitude)
        val sunrise = computeSunAngleTime(jd, 0.833, 5.0 / 24.0, true, latitude, longitude, timeZoneOffsetHours)
        val sunset = computeSunAngleTime(jd, 0.833, 18.0 / 24.0, false, latitude, longitude, timeZoneOffsetHours)
        val fajr = computeSunAngleTime(jd, params.fajrAngle, 5.0 / 24.0, true, latitude, longitude, timeZoneOffsetHours)

        val asrFactor = if (asrSchoolId == 1) 2.0 else 1.0
        val asr = computeAsrTime(jd, asrFactor, 13.0 / 24.0, latitude, longitude, timeZoneOffsetHours)
        val maghrib = sunset
        val isha = if (params.ishaMinutesAfterMaghrib != null) {
            maghrib + params.ishaMinutesAfterMaghrib / 60.0
        } else {
            computeSunAngleTime(
                jd,
                params.ishaAngle ?: 17.0,
                18.0 / 24.0,
                false,
                latitude,
                longitude,
                timeZoneOffsetHours
            )
        }

        val clampedDst = dstOffsetHours.coerceIn(-1, 1)
        val hoursMap = listOf(
            PrayerName.FAJR to fajr,
            PrayerName.SUNRISE to sunrise,
            PrayerName.DHUHR to dhuhr,
            PrayerName.ASR to asr,
            PrayerName.MAGHRIB to maghrib,
            PrayerName.ISHA to isha
        )

        val timeFmt = SimpleDateFormat("h:mm a", Locale.ENGLISH).apply {
            timeZone = resolvedTimeZone
        }
        val entries = hoursMap.map { (prayer, fractionalHour) ->
            val shiftedHour = fixHour(fractionalHour + clampedDst)
            val (h, m) = toHourMinute(shiftedHour)
            val time24 = String.format(Locale.US, "%02d:%02d", h, m)
            val entryCal = (workingCal.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, h)
                set(Calendar.MINUTE, m)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            PrayerTimeEntry(
                prayer = prayer,
                time24 = time24,
                timeFormatted = timeFmt.format(entryCal.time),
                epochMillisToday = entryCal.timeInMillis
            )
        }

        val gregorianDate = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).apply {
            timeZone = resolvedTimeZone
        }.format(workingCal.time)
        val (hijriEn, hijriAr) = formatHijriDate(workingCal)

        return PrayerSchedule(
            locationLabel = locationLabel,
            latitude = latitude,
            longitude = longitude,
            calculationMethodId = methodId,
            gregorianDate = gregorianDate,
            hijriDateEn = hijriEn,
            hijriDateAr = hijriAr,
            entries = entries,
            isFromCache = false,
            isCalculatedOffline = true,
            timezone = if (timezone.isNotBlank()) resolvedTimeZone.id else ""
        )
    }

    fun calculateTomorrowSchedule(
        latitude: Double,
        longitude: Double,
        locationLabel: String,
        methodId: Int,
        asrSchoolId: Int,
        dstOffsetHours: Int = 0,
        baseCalendar: Calendar = Calendar.getInstance(),
        timezone: String = ""
    ): PrayerSchedule {
        val resolvedTimeZone = if (timezone.isNotBlank()) {
            resolveTimeZone(timezone)
        } else {
            baseCalendar.timeZone
        }
        val tomorrow = Calendar.getInstance(resolvedTimeZone).apply {
            timeInMillis = baseCalendar.timeInMillis
            add(Calendar.DAY_OF_YEAR, 1)
        }
        return calculateSchedule(
            latitude = latitude,
            longitude = longitude,
            locationLabel = locationLabel,
            methodId = methodId,
            asrSchoolId = asrSchoolId,
            calendar = tomorrow,
            dstOffsetHours = dstOffsetHours,
            timezone = timezone
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = darctan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = darcsin(dsin(e) * dsin(l))
        return decl to eqt
    }

    private fun computeMidDay(
        jd: Double,
        portion: Double,
        tzOffset: Double,
        longitude: Double
    ): Double {
        val (_, eqt) = sunPosition(jd + portion / 24.0)
        return fixHour(12.0 - eqt + tzOffset - longitude / 15.0)
    }

    private fun computeSunAngleTime(
        jd: Double,
        angle: Double,
        timePortion: Double,
        ccw: Boolean,
        latitude: Double,
        longitude: Double,
        tzOffset: Double
    ): Double {
        val (decl, eqt) = sunPosition(jd + timePortion)
        val noon = fixHour(12.0 - eqt + tzOffset - longitude / 15.0)
        val cosVal = ((-dsin(angle) - dsin(decl) * dsin(latitude)) /
            (dcos(decl) * dcos(latitude))).coerceIn(-1.0, 1.0)
        val t = darccos(cosVal) / 15.0
        return fixHour(noon + if (ccw) -t else t)
    }

    private fun computeAsrTime(
        jd: Double,
        factor: Double,
        timePortion: Double,
        latitude: Double,
        longitude: Double,
        tzOffset: Double
    ): Double {
        val (decl, eqt) = sunPosition(jd + timePortion)
        val noon = fixHour(12.0 - eqt + tzOffset - longitude / 15.0)
        val angle = -darccot(factor + dtan(kotlin.math.abs(latitude - decl)))
        val cosVal = ((-dsin(angle) - dsin(decl) * dsin(latitude)) /
            (dcos(decl) * dcos(latitude))).coerceIn(-1.0, 1.0)
        val t = darccos(cosVal) / 15.0
        return fixHour(noon + t)
    }

    private fun toHourMinute(fractionalHour: Double): Pair<Int, Int> {
        val normalized = fixHour(fractionalHour + 0.5 / 60.0)
        val hour = floor(normalized).toInt().coerceIn(0, 23)
        val minute = floor((normalized - hour) * 60.0).toInt().coerceIn(0, 59)
        return hour to minute
    }

    private fun formatHijriDate(gregorianCal: Calendar): Pair<String, String> {
        return try {
            val islamicCal = IslamicCalendar(ULocale("en@calendar=islamic-umalqura"))
            islamicCal.timeInMillis = gregorianCal.timeInMillis
            val day = islamicCal.get(IslamicCalendar.DAY_OF_MONTH)
            val monthIndex = islamicCal.get(IslamicCalendar.MONTH).coerceIn(0, 11)
            val year = islamicCal.get(IslamicCalendar.YEAR)

            val monthsEn = listOf(
                "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
                "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
                "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
            )
            val monthsAr = listOf(
                "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
                "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
                "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
            )
            val weekdayEn = SimpleDateFormat("EEEE", Locale.ENGLISH).format(gregorianCal.time)
            val weekdayAr = SimpleDateFormat("EEEE", Locale("ar")).format(gregorianCal.time)

            val en = "$weekdayEn, $day ${monthsEn[monthIndex]} $year AH"
            val ar = "$weekdayAr، $day ${monthsAr[monthIndex]} $year هـ"
            en to ar
        } catch (_: Exception) {
            val en = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.ENGLISH).format(gregorianCal.time)
            val ar = SimpleDateFormat("EEEE، dd MMM yyyy", Locale("ar")).format(gregorianCal.time)
            en to ar
        }
    }

    private fun dsin(d: Double) = sin(Math.toRadians(d))
    private fun dcos(d: Double) = cos(Math.toRadians(d))
    private fun dtan(d: Double) = tan(Math.toRadians(d))
    private fun darcsin(x: Double) = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
    private fun darccos(x: Double) = Math.toDegrees(acos(x.coerceIn(-1.0, 1.0)))
    private fun darctan2(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
    private fun darccot(x: Double) = Math.toDegrees(atan(1.0 / x))

    private fun fixAngle(a: Double): Double {
        val r = a - 360.0 * floor(a / 360.0)
        return if (r < 0) r + 360.0 else r
    }

    private fun fixHour(h: Double): Double {
        val r = h - 24.0 * floor(h / 24.0)
        return if (r < 0) r + 24.0 else r
    }
}
