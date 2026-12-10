package com.example.fajralarm

import com.example.data.model.PrayerName
import com.example.data.model.UserPreferences
import com.example.data.repository.OfflinePrayerCalculator
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Resolves exact astronomical Fajr Adhan times and calculates the next valid alarm trigger
 * timestamp across timezones, DST offsets, solar shifts, snoozes, and recurring weekdays.
 */
object FajrAlarmCalculator {

    private const val ONE_MINUTE_MS = 60_000L

    fun resolveNextTrigger(
        alarm: FajrAlarmProfile,
        preferences: UserPreferences,
        nowMillis: Long = System.currentTimeMillis(),
        baseCalendar: Calendar = Calendar.getInstance()
    ): ResolvedFajrTrigger? {
        val todayCal = (baseCalendar.clone() as Calendar).apply { timeInMillis = nowMillis }
        val todaySchedule = OfflinePrayerCalculator.calculateSchedule(
            latitude = preferences.latitude,
            longitude = preferences.longitude,
            locationLabel = preferences.customLocationLabel,
            methodId = preferences.calculationMethodId,
            asrSchoolId = preferences.asrSchoolId,
            calendar = todayCal,
            dstOffsetHours = preferences.dstOffsetHours
        )
        val todayFajr = todaySchedule.entries.firstOrNull { it.prayer == PrayerName.FAJR } ?: return null

        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = todayCal.timeZone }
        val timeFmtEn = SimpleDateFormat("h:mm a", Locale.ENGLISH).apply { timeZone = todayCal.timeZone }
        val dateArFmt = SimpleDateFormat("EEEE، d MMM", Locale("ar")).apply { timeZone = todayCal.timeZone }
        val dateEnFmt = SimpleDateFormat("EEE, dd MMM", Locale.ENGLISH).apply { timeZone = todayCal.timeZone }

        // If user has an active future Snooze pending, prioritize reporting snooze countdown cleanly
        if (alarm.lastSnoozeUntilMillis > nowMillis) {
            val snoozeCal = (todayCal.clone() as Calendar).apply { timeInMillis = alarm.lastSnoozeUntilMillis }
            val snoozeDayKey = dayFmt.format(snoozeCal.time)
            return ResolvedFajrTrigger(
                alarmId = alarm.id,
                todayFajrTimeFormatted = todayFajr.timeFormatted,
                todayFajrTime24 = todayFajr.time24,
                todayFajrEpochMillis = todayFajr.epochMillisToday,
                targetEpochMillis = alarm.lastSnoozeUntilMillis,
                targetDayKey = snoozeDayKey,
                targetTimeFormatted = timeFmtEn.format(snoozeCal.time),
                targetDateLabelAr = dateArFmt.format(snoozeCal.time),
                targetDateLabelEn = dateEnFmt.format(snoozeCal.time),
                triggerKey = "${snoozeDayKey}#${alarm.id}#snooze#${alarm.lastSnoozeUntilMillis}",
                isSnoozed = true,
                remainingMillis = (alarm.lastSnoozeUntilMillis - nowMillis).coerceAtLeast(0L)
            )
        }

        // Look ahead up to 8 days so weekly patterns like FRIDAY_ONLY always resolve next date
        for (dayOffset in 0..7) {
            val dayCal = (todayCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, dayOffset)
            }
            val dayOfWeek = dayCal.get(Calendar.DAY_OF_WEEK)
            if (!alarm.repeatPattern.matchesDayOfWeek(dayOfWeek, alarm.customDays)) {
                continue
            }

            val dayKey = dayFmt.format(dayCal.time)
            // Prevent same-day re-trigger after user explicitly stopped/dismissed this alarm today
            if (alarm.dismissedDateKey == dayKey) {
                continue
            }

            val daySchedule = if (dayOffset == 0) {
                todaySchedule
            } else {
                OfflinePrayerCalculator.calculateSchedule(
                    latitude = preferences.latitude,
                    longitude = preferences.longitude,
                    locationLabel = preferences.customLocationLabel,
                    methodId = preferences.calculationMethodId,
                    asrSchoolId = preferences.asrSchoolId,
                    calendar = dayCal,
                    dstOffsetHours = preferences.dstOffsetHours
                )
            }
            val dayFajrEntry = daySchedule.entries.firstOrNull { it.prayer == PrayerName.FAJR } ?: continue

            val candidateEpochMillis = when (alarm.offsetOption) {
                FajrOffsetOption.MANUAL_TIME -> {
                    (dayCal.clone() as Calendar).apply {
                        set(Calendar.HOUR_OF_DAY, alarm.manualHour.coerceIn(0, 23))
                        set(Calendar.MINUTE, alarm.manualMinute.coerceIn(0, 59))
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                }
                else -> {
                    val minsBefore = alarm.offsetOption.minutesBefore ?: 0
                    dayFajrEntry.epochMillisToday - minsBefore * ONE_MINUTE_MS
                }
            }

            if (candidateEpochMillis <= nowMillis) {
                continue
            }

            val targetDate = Date(candidateEpochMillis)
            val triggerKey = "${dayKey}#${alarm.id}#${candidateEpochMillis}"
            return ResolvedFajrTrigger(
                alarmId = alarm.id,
                todayFajrTimeFormatted = todayFajr.timeFormatted,
                todayFajrTime24 = todayFajr.time24,
                todayFajrEpochMillis = todayFajr.epochMillisToday,
                targetEpochMillis = candidateEpochMillis,
                targetDayKey = dayKey,
                targetTimeFormatted = timeFmtEn.format(targetDate),
                targetDateLabelAr = dateArFmt.format(targetDate),
                targetDateLabelEn = dateEnFmt.format(targetDate),
                triggerKey = triggerKey,
                isSnoozed = false,
                remainingMillis = (candidateEpochMillis - nowMillis).coerceAtLeast(0L)
            )
        }
        return null
    }

    fun formatCountdown(remainingMillis: Long, isArabic: Boolean): String {
        val totalMinutes = (remainingMillis.coerceAtLeast(0L) + 59_999L) / 60_000L
        val days = totalMinutes / (24 * 60)
        val hours = (totalMinutes % (24 * 60)) / 60
        val minutes = totalMinutes % 60
        return if (isArabic) {
            when {
                days > 0 -> "بعد $days يوم و $hours س"
                hours > 0 && minutes > 0 -> "بعد $hours ساعة و $minutes دقيقة"
                hours > 0 -> "بعد $hours ساعة"
                minutes > 1 -> "بعد $minutes دقيقة"
                else -> "خلال أقل من دقيقة"
            }
        } else {
            when {
                days > 0 -> "In ${days}d ${hours}h"
                hours > 0 && minutes > 0 -> "In ${hours}h ${minutes}m"
                hours > 0 -> "In ${hours}h"
                minutes > 1 -> "In ${minutes}m"
                else -> "In less than 1 min"
            }
        }
    }

    fun formatDayKey(epochMillis: Long, calendar: Calendar = Calendar.getInstance()): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = calendar.timeZone }
        return fmt.format(Date(epochMillis))
    }

    fun formatManualTime(hour: Int, minute: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
        }
        return SimpleDateFormat("h:mm a", Locale.ENGLISH).format(cal.time)
    }
}
