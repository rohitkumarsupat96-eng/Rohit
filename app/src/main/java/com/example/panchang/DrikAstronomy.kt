package com.example.panchang

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Drik Ganita astronomical calculation core using Jean Meeus solar/lunar series
 * and Lahiri (Chitrapaksha) Ayanamsa.
 */
object DrikAstronomy {

    private const val DEG2RAD = PI / 180.0
    private const val RAD2DEG = 180.0 / PI

    fun norm360(deg: Double): Double {
        val r = deg % 360.0
        return if (r < 0.0) r + 360.0 else r
    }

    fun jdFromDateLocalHours(date: SanatanDate, localHours: Double, tzOffsetHours: Double): Double {
        val utHours = localHours - tzOffsetHours
        return date.toJulianDayNumber() - 0.5 + utHours / 24.0
    }

    /**
     * Lahiri (Chitrapaksha) Ayanamsa in degrees at Julian Day jd.
     * Official IAE value at J2000.0 (JD 2451545.0): 23° 51' 11.7" = 23.85325°
     */
    fun lahiriAyanamsa(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val arcsec = 5028.796195 * t + 1.11113 * t * t
        return 23.85325 + arcsec / 3600.0
    }

    // Approximate Delta-T (TT - UT) in days (~69.2 seconds for 2025-2030)
    private fun toTtJd(utJd: Double): Double = utJd + 69.2 / 86400.0

    data class SolarCoordinates(
        val apparentLongitudeDeg: Double,
        val rightAscensionDeg: Double,
        val declinationDeg: Double,
        val equationOfTimeMinutes: Double
    )

    fun sunCoordinates(jd: Double): SolarCoordinates {
        val jdTt = toTtJd(jd)
        val t = (jdTt - 2451545.0) / 36525.0
        val t2 = t * t
        val l0 = norm360(280.46646 + 36000.76983 * t + 0.0003032 * t2)
        val m = norm360(357.52911 + 35999.05029 * t - 0.0001537 * t2)
        val mRad = m * DEG2RAD

        val c = (1.914602 - 0.004817 * t - 0.000014 * t2) * sin(mRad) +
            (0.019993 - 0.000101 * t) * sin(2.0 * mRad) +
            0.000289 * sin(3.0 * mRad)

        val trueLon = l0 + c
        val omega = (125.04 - 1934.136 * t) * DEG2RAD
        val appLon = norm360(trueLon - 0.00569 - 0.00478 * sin(omega))

        val eps0 = 23.43929111 - (46.8150 * t + 0.00059 * t2) / 3600.0
        val eps = (eps0 + 0.00256 * cos(omega)) * DEG2RAD
        val lamRad = appLon * DEG2RAD

        val raRad = atan2(cos(eps) * sin(lamRad), cos(lamRad))
        val raDeg = norm360(raRad * RAD2DEG)
        val declDeg = asin(sin(eps) * sin(lamRad)) * RAD2DEG

        // Equation of Time (minutes) via Meeus Ch. 28 approximation
        val eot = 4.0 * ((l0 - 0.0057183 - raDeg + (-0.00478 * sin(omega)) * cos(eps))
            .let { diff ->
                var d = diff
                while (d > 180.0) d -= 360.0
                while (d < -180.0) d += 360.0
                d
            })

        return SolarCoordinates(appLon, raDeg, declDeg, eot)
    }

    data class LunarCoordinates(
        val apparentLongitudeDeg: Double,
        val latitudeDeg: Double,
        val rightAscensionDeg: Double,
        val declinationDeg: Double,
        val horizontalParallaxDeg: Double
    )

    // Top periodic terms from Meeus Chapter 47 (Table 47.A & 47.B)
    private data class MoonLonTerm(val d: Int, val m: Int, val mp: Int, val f: Int, val coeffLon: Double)
    private data class MoonLatTerm(val d: Int, val m: Int, val mp: Int, val f: Int, val coeffLat: Double)

    private val moonLonTerms = listOf(
        MoonLonTerm(0, 0, 1, 0, 6288774.0),
        MoonLonTerm(2, 0, -1, 0, 1274027.0),
        MoonLonTerm(2, 0, 0, 0, 658314.0),
        MoonLonTerm(0, 0, 2, 0, 213618.0),
        MoonLonTerm(0, 1, 0, 0, -185116.0),
        MoonLonTerm(0, 0, 0, 2, -114332.0),
        MoonLonTerm(2, 0, -2, 0, 58793.0),
        MoonLonTerm(2, -1, -1, 0, 57066.0),
        MoonLonTerm(2, 0, 1, 0, 53322.0),
        MoonLonTerm(2, -1, 0, 0, 45758.0),
        MoonLonTerm(0, 1, -1, 0, -40923.0),
        MoonLonTerm(1, 0, 0, 0, -34720.0),
        MoonLonTerm(0, 1, 1, 0, -30383.0),
        MoonLonTerm(2, 0, 0, -2, 15327.0),
        MoonLonTerm(0, 0, 1, 2, -12528.0),
        MoonLonTerm(0, 0, 1, -2, 10980.0),
        MoonLonTerm(4, 0, -1, 0, 10675.0),
        MoonLonTerm(0, 0, 3, 0, 10034.0),
        MoonLonTerm(4, 0, -2, 0, 8548.0),
        MoonLonTerm(2, 1, -1, 0, -7888.0),
        MoonLonTerm(2, 1, 0, 0, -6766.0),
        MoonLonTerm(1, 0, -1, 0, -5163.0),
        MoonLonTerm(1, 1, 0, 0, 4987.0),
        MoonLonTerm(2, -1, 1, 0, 4036.0),
        MoonLonTerm(2, 0, 2, 0, 3994.0),
        MoonLonTerm(4, 0, 0, 0, 3861.0),
        MoonLonTerm(2, 0, -3, 0, 3665.0),
        MoonLonTerm(0, 1, -2, 0, -2689.0),
        MoonLonTerm(2, 0, -1, 2, -2602.0),
        MoonLonTerm(2, -1, -2, 0, 2390.0),
        MoonLonTerm(1, 0, 1, 0, -2348.0),
        MoonLonTerm(2, -2, 0, 0, 2236.0),
        MoonLonTerm(0, 1, 2, 0, -2120.0),
        MoonLonTerm(0, 2, 0, 0, -2069.0),
        MoonLonTerm(2, -2, -1, 0, 2048.0),
        MoonLonTerm(2, 0, 1, -2, -1773.0),
        MoonLonTerm(2, 0, 0, 2, -1595.0),
        MoonLonTerm(4, -1, -1, 0, 1215.0),
        MoonLonTerm(0, 0, 2, 2, -1110.0),
        MoonLonTerm(3, 0, -1, 0, -892.0)
    )

    private val moonLatTerms = listOf(
        MoonLatTerm(0, 0, 0, 1, 5128122.0),
        MoonLatTerm(0, 0, 1, 1, 280602.0),
        MoonLatTerm(0, 0, 1, -1, 277693.0),
        MoonLatTerm(2, 0, 0, -1, 173237.0),
        MoonLatTerm(2, 0, -1, 1, 55413.0),
        MoonLatTerm(2, 0, -1, -1, 46271.0),
        MoonLatTerm(2, 0, 0, 1, 32573.0),
        MoonLatTerm(0, 0, 2, 1, 17198.0),
        MoonLatTerm(2, 0, 1, -1, 9266.0),
        MoonLatTerm(0, 0, 2, -1, 8822.0),
        MoonLatTerm(2, -1, 0, -1, 8216.0),
        MoonLatTerm(2, 0, -2, -1, 4324.0),
        MoonLatTerm(2, 0, 1, 1, 4200.0),
        MoonLatTerm(2, 1, 0, -1, -3359.0)
    )

    fun moonCoordinates(jd: Double): LunarCoordinates {
        val jdTt = toTtJd(jd)
        val t = (jdTt - 2451545.0) / 36525.0
        val t2 = t * t
        val t3 = t2 * t
        val t4 = t3 * t

        val lPrime = norm360(
            218.3164477 + 481267.88123421 * t - 0.0015786 * t2 + t3 / 538841.0 - t4 / 65194000.0
        )
        val d = norm360(
            297.8501921 + 445267.1114034 * t - 0.0018819 * t2 + t3 / 545868.0 - t4 / 113065000.0
        )
        val m = norm360(357.5291092 + 35999.0502909 * t - 0.0001536 * t2 + t3 / 24490000.0)
        val mPrime = norm360(
            134.9633964 + 477198.8675055 * t + 0.0087414 * t2 + t3 / 69699.0 - t4 / 14712000.0
        )
        val f = norm360(
            93.2720950 + 483202.0175233 * t - 0.0036539 * t2 - t3 / 3526000.0 + t4 / 863310000.0
        )

        val e = 1.0 - 0.002516 * t - 0.0000074 * t2
        val e2 = e * e

        val a1 = (119.75 + 131.849 * t) * DEG2RAD
        val a2 = (53.09 + 479264.290 * t) * DEG2RAD
        val a3 = (313.45 + 481266.484 * t) * DEG2RAD

        var sumL = 0.0
        for (term in moonLonTerms) {
            val arg = (term.d * d + term.m * m + term.mp * mPrime + term.f * f) * DEG2RAD
            val factor = when (abs(term.m)) {
                1 -> e
                2 -> e2
                else -> 1.0
            }
            sumL += term.coeffLon * factor * sin(arg)
        }
        sumL += 3958.0 * sin(a1) + 1962.0 * sin((lPrime - f) * DEG2RAD) + 318.0 * sin(a2)

        var sumB = 0.0
        for (term in moonLatTerms) {
            val arg = (term.d * d + term.m * m + term.mp * mPrime + term.f * f) * DEG2RAD
            val factor = when (abs(term.m)) {
                1 -> e
                2 -> e2
                else -> 1.0
            }
            sumB += term.coeffLat * factor * sin(arg)
        }
        sumB += -2235.0 * sin(lPrime * DEG2RAD) + 382.0 * sin(a3) +
            175.0 * sin(a1 - f * DEG2RAD) + 175.0 * sin(a1 + f * DEG2RAD)

        // Nutation in longitude (Meeus Ch. 22)
        val omega = (125.04452 - 1934.136261 * t) * DEG2RAD
        val lSun = (280.4665 + 36000.7698 * t) * DEG2RAD
        val deltaPsiArcsec = -17.20 * sin(omega) - 1.32 * sin(2.0 * lSun) - 0.23 * sin(2.0 * lPrime * DEG2RAD)
        val nutationLonDeg = deltaPsiArcsec / 3600.0

        val appLon = norm360(lPrime + sumL / 1_000_000.0 + nutationLonDeg)
        val latDeg = sumB / 1_000_000.0

        val eps0 = 23.43929111 - (46.8150 * t + 0.00059 * t2) / 3600.0
        val eps = (eps0 + 0.00256 * cos(omega)) * DEG2RAD

        val lamRad = appLon * DEG2RAD
        val betRad = latDeg * DEG2RAD

        val raRad = atan2(
            sin(lamRad) * cos(eps) - tan(betRad) * sin(eps),
            cos(lamRad)
        )
        val raDeg = norm360(raRad * RAD2DEG)
        val declDeg = asin(
            sin(betRad) * cos(eps) + cos(betRad) * sin(eps) * sin(lamRad)
        ) * RAD2DEG

        // Horizontal parallax ~ 0.9507 deg + main terms
        val parallax = 0.9507 + 0.0518 * cos(mPrime * DEG2RAD) + 0.0095 * cos((2 * d - mPrime) * DEG2RAD)

        return LunarCoordinates(appLon, latDeg, raDeg, declDeg, parallax)
    }

    /**
     * Computes Sunrise and Sunset in local decimal hours (e.g., 6.5 = 06:30 AM)
     * using NOAA / Meeus solar refraction formula (-0.833 deg altitude).
     */
    fun sunriseSunsetHours(
        date: SanatanDate,
        latitude: Double,
        longitude: Double,
        tzOffsetHours: Double
    ): Pair<Double, Double> {
        // Two-pass refinement for solar declination & EoT at ~06:00 and ~18:00 local time
        fun computeEvent(isSunrise: Boolean): Double {
            var estimate = if (isSunrise) 6.0 else 18.0
            repeat(2) {
                val jd = jdFromDateLocalHours(date, estimate, tzOffsetHours)
                val sun = sunCoordinates(jd)
                val latRad = latitude * DEG2RAD
                val declRad = sun.declinationDeg * DEG2RAD
                val zenithRad = 90.833 * DEG2RAD
                val cosHa = (cos(zenithRad) / (cos(latRad) * cos(declRad))) - tan(latRad) * tan(declRad)
                val clamped = cosHa.coerceIn(-0.9999, 0.9999)
                val haDeg = acos(clamped) * RAD2DEG
                val solarNoonMinutes = 720.0 - 4.0 * longitude - sun.equationOfTimeMinutes + tzOffsetHours * 60.0
                val eventMinutes = if (isSunrise) {
                    solarNoonMinutes - haDeg * 4.0
                } else {
                    solarNoonMinutes + haDeg * 4.0
                }
                estimate = eventMinutes / 60.0
            }
            return estimate
        }
        return computeEvent(true) to computeEvent(false)
    }

    /**
     * Moon altitude in degrees at Julian Day jd for observer (lat, lon).
     */
    private fun moonApparentAltitude(jd: Double, latitude: Double, longitude: Double): Double {
        val moon = moonCoordinates(jd)
        val t = (jd - 2451545.0) / 36525.0
        val gmst = norm360(
            280.46061837 + 360.98564736629 * (jd - 2451545.0) + 0.000387933 * t * t
        )
        val lmst = norm360(gmst + longitude)
        val haRad = (lmst - moon.rightAscensionDeg) * DEG2RAD
        val latRad = latitude * DEG2RAD
        val declRad = moon.declinationDeg * DEG2RAD
        val sinAlt = sin(latRad) * sin(declRad) + cos(latRad) * cos(declRad) * cos(haRad)
        val trueAltDeg = asin(sinAlt.coerceIn(-1.0, 1.0)) * RAD2DEG
        // Apparent upper-limb altitude accounting for parallax (~0.95°), semi-diameter (~0.26°), and refraction (-0.57°)
        // Standard moonrise/set occurs when true center altitude = -(0.5667° + 0.2725° - parallax) ≈ +0.125°
        return trueAltDeg - (0.8392 - moon.horizontalParallaxDeg)
    }

    /**
     * Finds Moonrise and Moonset local decimal hours on the given local calendar date (0.0..24.0),
     * or null if the event does not occur on that calendar date.
     */
    fun moonriseMoonsetHours(
        date: SanatanDate,
        latitude: Double,
        longitude: Double,
        tzOffsetHours: Double
    ): Pair<Double?, Double?> {
        var rise: Double? = null
        var set: Double? = null
        val stepHours = 0.25 // 15-minute scan
        var prevH = 0.0
        var prevAlt = moonApparentAltitude(jdFromDateLocalHours(date, 0.0, tzOffsetHours), latitude, longitude)

        var h = stepHours
        while (h <= 24.0001) {
            val currAlt = moonApparentAltitude(jdFromDateLocalHours(date, h, tzOffsetHours), latitude, longitude)
            if (prevAlt < 0.0 && currAlt >= 0.0 && rise == null) {
                rise = bisectMoonEvent(date, prevH, h, tzOffsetHours, latitude, longitude, isRise = true)
            } else if (prevAlt >= 0.0 && currAlt < 0.0 && set == null) {
                set = bisectMoonEvent(date, prevH, h, tzOffsetHours, latitude, longitude, isRise = false)
            }
            prevH = h
            prevAlt = currAlt
            h += stepHours
        }
        return rise to set
    }

    private fun bisectMoonEvent(
        date: SanatanDate,
        startH: Double,
        endH: Double,
        tzOffsetHours: Double,
        latitude: Double,
        longitude: Double,
        isRise: Boolean
    ): Double {
        var lo = startH
        var hi = endH
        repeat(18) {
            val mid = (lo + hi) * 0.5
            val alt = moonApparentAltitude(jdFromDateLocalHours(date, mid, tzOffsetHours), latitude, longitude)
            if (isRise) {
                if (alt < 0.0) lo = mid else hi = mid
            } else {
                if (alt >= 0.0) lo = mid else hi = mid
            }
        }
        return (lo + hi) * 0.5
    }

    fun solarMoonElongationDeg(jd: Double): Double {
        val sun = sunCoordinates(jd).apparentLongitudeDeg
        val moon = moonCoordinates(jd).apparentLongitudeDeg
        return norm360(moon - sun)
    }

    fun nirayanaSunDeg(jd: Double): Double {
        return norm360(sunCoordinates(jd).apparentLongitudeDeg - lahiriAyanamsa(jd))
    }

    fun nirayanaMoonDeg(jd: Double): Double {
        return norm360(moonCoordinates(jd).apparentLongitudeDeg - lahiriAyanamsa(jd))
    }

    /**
     * Finds the Julian Day after `startJd` when `angleFn(jd)` crosses `targetDeg` (0..360)
     * in the forward direction, using coarse hourly scan + 24-iteration bisection.
     */
    fun findNextCrossingJd(
        startJd: Double,
        targetDeg: Double,
        maxSearchDays: Double = 3.0,
        angleFn: (Double) -> Double
    ): Double {
        val stepDays = 1.0 / 24.0
        var prevJd = startJd
        var prevDiff = signedAngularDiff(angleFn(prevJd), targetDeg)
        var elapsed = stepDays
        while (elapsed <= maxSearchDays) {
            val currJd = startJd + elapsed
            val currDiff = signedAngularDiff(angleFn(currJd), targetDeg)
            if (prevDiff < 0.0 && currDiff >= 0.0 && abs(currDiff - prevDiff) < 90.0) {
                var lo = prevJd
                var hi = currJd
                repeat(24) {
                    val mid = (lo + hi) * 0.5
                    if (signedAngularDiff(angleFn(mid), targetDeg) < 0.0) lo = mid else hi = mid
                }
                return (lo + hi) * 0.5
            }
            prevJd = currJd
            prevDiff = currDiff
            elapsed += stepDays
        }
        return startJd + 1.0
    }

    fun signedAngularDiff(angleDeg: Double, targetDeg: Double): Double {
        var d = norm360(angleDeg) - norm360(targetDeg)
        while (d > 180.0) d -= 360.0
        while (d < -180.0) d += 360.0
        return d
    }

    /**
     * Finds the exact Julian Day of the New Moon (Amavasya end, elongation = 0°)
     * near `approxJd`, searching backward or forward.
     */
    fun findNewMoonJdNear(approxJd: Double, searchForward: Boolean): Double {
        val dir = if (searchForward) 1.0 else -1.0
        val step = 0.25 * dir // 6 hours
        var prevJd = approxJd
        var prevDiff = signedAngularDiff(solarMoonElongationDeg(prevJd), 0.0)
        for (i in 1..140) { // up to 35 days
            val currJd = approxJd + i * step
            val currDiff = signedAngularDiff(solarMoonElongationDeg(currJd), 0.0)
            val crossed = if (searchForward) {
                prevDiff < 0.0 && currDiff >= 0.0 && abs(currDiff - prevDiff) < 90.0
            } else {
                prevDiff >= 0.0 && currDiff < 0.0 && abs(currDiff - prevDiff) < 90.0
            }
            if (crossed) {
                var lo = if (searchForward) prevJd else currJd
                var hi = if (searchForward) currJd else prevJd
                repeat(26) {
                    val mid = (lo + hi) * 0.5
                    if (signedAngularDiff(solarMoonElongationDeg(mid), 0.0) < 0.0) lo = mid else hi = mid
                }
                return (lo + hi) * 0.5
            }
            prevJd = currJd
            prevDiff = currDiff
        }
        return approxJd
    }

    fun sunRashiIndex(jd: Double): Int = floor(nirayanaSunDeg(jd) / 30.0).toInt().coerceIn(0, 11)
}
