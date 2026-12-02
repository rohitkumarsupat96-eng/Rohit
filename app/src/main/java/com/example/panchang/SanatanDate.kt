package com.example.panchang

import java.util.Calendar
import java.util.TimeZone

/**
 * Lightweight, API-24-compatible Gregorian calendar date with exact Julian Day Number math.
 */
data class SanatanDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<SanatanDate> {

    /**
     * Proleptic Gregorian Julian Day Number (integer at 12:00 UT).
     */
    fun toJulianDayNumber(): Int {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    /**
     * Day of week: 0 = Sunday (Ravivar), 1 = Monday (Somvar), ..., 6 = Saturday (Shanivar).
     */
    val dayOfWeek: Int
        get() = ((toJulianDayNumber() + 1) % 7 + 7) % 7

    fun plusDays(days: Int): SanatanDate = fromJulianDayNumber(toJulianDayNumber() + days)

    fun minusDays(days: Int): SanatanDate = plusDays(-days)

    fun daysUntil(other: SanatanDate): Int = other.toJulianDayNumber() - toJulianDayNumber()

    fun toEpochDay(): Long = (toJulianDayNumber() - 2440588).toLong()

    override fun compareTo(other: SanatanDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    fun formatIso(): String = "%04d-%02d-%02d".format(year, month, day)

    companion object {
        fun fromJulianDayNumber(jdn: Int): SanatanDate {
            val a = jdn + 32044
            val b = (4 * a + 3) / 146097
            val c = a - (146097 * b) / 4
            val d = (4 * c + 3) / 1461
            val e = c - (1461 * d) / 4
            val m = (5 * e + 2) / 153
            val day = e - (153 * m + 2) / 5 + 1
            val month = m + 3 - 12 * (m / 10)
            val year = 100 * b + d - 4800 + (m / 10)
            return SanatanDate(year, month, day)
        }

        fun fromEpochDay(epochDay: Long): SanatanDate =
            fromJulianDayNumber((epochDay + 2440588L).toInt())

        fun today(timeZoneId: String = "Asia/Kolkata"): SanatanDate {
            val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId))
            return SanatanDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun isLeapYear(year: Int): Boolean =
            (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

        fun daysInMonth(year: Int, month: Int): Int = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> 30
        }
    }
}
