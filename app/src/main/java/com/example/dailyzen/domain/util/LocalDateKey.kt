package com.example.dailyzen.domain.util

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * Pure-Kotlin / API-24-safe ISO-8601 date key (`YYYY-MM-DD`) utilities.
 * Uses Howard Hinnant's civil-from-days / days-from-civil algorithms for deterministic
 * calendar math on JVM and all Android API levels without core library desugaring.
 */
object LocalDateKey {
    private val DATE_REGEX = Regex("""^\d{4}-\d{2}-\d{2}$""")

    fun isValid(dateKey: String): Boolean {
        if (!DATE_REGEX.matches(dateKey)) return false
        val year = dateKey.substring(0, 4).toInt()
        val month = dateKey.substring(5, 7).toInt()
        val day = dateKey.substring(8, 10).toInt()
        if (month !in 1..12) return false
        return day in 1..daysInMonth(year, month)
    }

    fun format(year: Int, month: Int, day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    fun toEpochDay(dateKey: String): Long {
        require(isValid(dateKey)) { "Invalid date key: $dateKey" }
        val y0 = dateKey.substring(0, 4).toInt()
        val m = dateKey.substring(5, 7).toInt()
        val d = dateKey.substring(8, 10).toInt()
        val y = y0 - if (m <= 2) 1 else 0
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val doy = (153 * (m + (if (m > 2) -3 else 9)) + 2) / 5 + d - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097L + doe - 719468L
    }

    fun fromEpochDay(epochDay: Long): String {
        val z = epochDay + 719468L
        val era = (if (z >= 0) z else z - 146096L) / 146097L
        val doe = z - era * 146097L
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val y = yoe + era * 400
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val d = (doy - (153 * mp + 2) / 5 + 1).toInt()
        val m = (mp + (if (mp < 10) 3 else -9)).toInt()
        val year = (y + if (m <= 2) 1 else 0).toInt()
        return format(year, m, d)
    }

    fun plusDays(dateKey: String, days: Long): String =
        fromEpochDay(toEpochDay(dateKey) + days)

    /**
     * Returns ISO-8601 day of week: 1 = Monday .. 7 = Sunday.
     * Note: 1970-01-01 (epochDay 0) was a Thursday (4).
     */
    fun dayOfWeekIso(dateKey: String): Int {
        val epochDay = toEpochDay(dateKey)
        return Math.floorMod(epochDay + 3L, 7).toInt() + 1
    }

    fun fromEpochMillis(
        epochMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = epochMillis
        }
        return format(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun startOfDayMillis(
        dateKey: String,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        require(isValid(dateKey)) { "Invalid date key: $dateKey" }
        val cal = Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, dateKey.substring(0, 4).toInt())
            set(Calendar.MONTH, dateKey.substring(5, 7).toInt() - 1)
            set(Calendar.DAY_OF_MONTH, dateKey.substring(8, 10).toInt())
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun endOfDayMillis(
        dateKey: String,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        require(isValid(dateKey)) { "Invalid date key: $dateKey" }
        val cal = Calendar.getInstance(timeZone).apply {
            set(Calendar.YEAR, dateKey.substring(0, 4).toInt())
            set(Calendar.MONTH, dateKey.substring(5, 7).toInt() - 1)
            set(Calendar.DAY_OF_MONTH, dateKey.substring(8, 10).toInt())
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        return cal.timeInMillis
    }

    private fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    private fun daysInMonth(year: Int, month: Int): Int =
        when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> error("Invalid month: $month")
        }
}
