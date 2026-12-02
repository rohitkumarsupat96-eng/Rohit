package com.example.panchang

import kotlin.math.floor

/**
 * Computes genuine auspicious Muhurat dates across all 8 Samskara & life-event categories
 * using classical Vedic Panchang criteria (Shubh Nakshatra, non-Rikta Tithi, Varjya weekday checks,
 * and Kharmas / Adhik Maas exclusions).
 */
object MuhuratEngine {

    // Ashwini=0, Rohini=3, Mrigashira=4, Punarvasu=6, Pushya=7, UttaraPhalguni=11, Hasta=12,
    // Chitra=13, Swati=14, Anuradha=16, Mula=18, UttaraAshadha=20, Shravana=21, Dhanishta=22,
    // Shatabhisha=23, UttaraBhadrapada=25, Revati=26
    private val vivahNakshatras = setOf(3, 4, 10, 11, 12, 14, 16, 18, 20, 25, 26)
    private val grihaPraveshNakshatras = setOf(3, 4, 11, 13, 16, 20, 25, 26)
    private val vehicleNakshatras = setOf(0, 4, 6, 7, 12, 14, 21, 22, 23, 26)
    private val propertyNakshatras = setOf(4, 8, 9, 10, 15, 16, 18, 19, 24, 26)
    private val naamkaranNakshatras = setOf(0, 3, 4, 6, 7, 11, 12, 14, 16, 20, 21, 22, 23, 25, 26)
    private val mundanNakshatras = setOf(0, 4, 6, 7, 12, 13, 14, 17, 21, 22, 23, 26)
    private val annaprashanNakshatras = setOf(0, 3, 4, 6, 7, 11, 12, 13, 14, 16, 20, 21, 22, 25, 26)
    private val businessNakshatras = setOf(0, 3, 4, 6, 7, 11, 12, 13, 14, 16, 21, 22, 26)

    // Rikta Tithis (4, 9, 14, 19, 24, 29), Amavasya (30), Ashtami (8, 23) excluded for auspicious starts
    private val avoidedTithis = setOf(4, 8, 9, 14, 19, 23, 24, 29, 30)

    fun getMuhuratsForYear(
        year: Int,
        category: MuhuratCategory,
        city: CityLocation = IndianCities.defaultCity
    ): List<MuhuratEntry> {
        val totalDays = if (SanatanDate.isLeapYear(year)) 366 else 365
        val jan1 = SanatanDate(year, 1, 1)
        val results = mutableListOf<MuhuratEntry>()

        for (offset in 0 until totalDays) {
            val d = jan1.plusDays(offset)
            val (sunriseH, sunsetH) = DrikAstronomy.sunriseSunsetHours(
                d, city.latitude, city.longitude, city.timeZoneOffsetHours
            )
            val sunriseJd = DrikAstronomy.jdFromDateLocalHours(d, sunriseH, city.timeZoneOffsetHours)

            val sunRashi = DrikAstronomy.sunRashiIndex(sunriseJd)
            val isKharmas = (sunRashi == 8 || sunRashi == 11) // Sun in Dhanu or Meena

            val prevNm = DrikAstronomy.findNewMoonJdNear(sunriseJd, searchForward = false)
            val nextNm = DrikAstronomy.findNewMoonJdNear(sunriseJd, searchForward = true)
            val isAdhikMaas = DrikAstronomy.sunRashiIndex(prevNm) == DrikAstronomy.sunRashiIndex(nextNm)

            val elong = DrikAstronomy.solarMoonElongationDeg(sunriseJd)
            val tithi = floor(elong / 12.0).toInt().coerceIn(0, 29) + 1
            if (tithi in avoidedTithis) continue

            val moonNir = DrikAstronomy.nirayanaMoonDeg(sunriseJd)
            val nakIdx = floor(moonNir / (360.0 / 27.0)).toInt().coerceIn(0, 26)
            val dow = d.dayOfWeek // 0=Sun..6=Sat

            // Chaturmas exclusion for Vivah & Griha Pravesh (Ashadha Shukla 11 to Kartika Shukla 11: Sun in Karka..Tula)
            val amantaMonth = if (isAdhikMaas) (DrikAstronomy.sunRashiIndex(nextNm) + 1) % 12 else DrikAstronomy.sunRashiIndex(nextNm)
            val inChaturmas = (amantaMonth in 4..6) ||
                (amantaMonth == 3 && tithi >= 11) ||
                (amantaMonth == 7 && tithi < 11)

            val matches = when (category) {
                MuhuratCategory.VIVAH -> {
                    !isKharmas && !isAdhikMaas && !inChaturmas &&
                        nakIdx in vivahNakshatras && dow in setOf(0, 1, 3, 4, 5)
                }
                MuhuratCategory.GRIHA_PRAVESH -> {
                    !isKharmas && !isAdhikMaas && !inChaturmas &&
                        nakIdx in grihaPraveshNakshatras && dow in setOf(1, 3, 4, 5, 6) && tithi <= 15
                }
                MuhuratCategory.VEHICLE -> {
                    !isAdhikMaas && nakIdx in vehicleNakshatras && dow in setOf(1, 3, 4, 5)
                }
                MuhuratCategory.PROPERTY -> {
                    !isAdhikMaas && nakIdx in propertyNakshatras && dow in setOf(4, 5)
                }
                MuhuratCategory.NAAMKARAN -> {
                    !isAdhikMaas && nakIdx in naamkaranNakshatras && dow in setOf(1, 3, 4, 5)
                }
                MuhuratCategory.MUNDAN -> {
                    !isKharmas && !isAdhikMaas && !inChaturmas &&
                        nakIdx in mundanNakshatras && dow in setOf(1, 3, 4, 5) && tithi <= 13
                }
                MuhuratCategory.ANNAPRASHAN -> {
                    !isAdhikMaas && nakIdx in annaprashanNakshatras && dow in setOf(1, 3, 4, 5)
                }
                MuhuratCategory.BUSINESS -> {
                    !isAdhikMaas && nakIdx in businessNakshatras && dow in setOf(1, 3, 4, 5) && tithi <= 15
                }
            }

            if (matches) {
                // Find the best morning/midday auspicious Choghadiya window (Amrit / Shubh / Labh)
                val dayLen = sunsetH - sunriseH
                val part8 = dayLen / 8.0
                val cycle = listOf(
                    ChoghadiyaQuality.UDVEG, ChoghadiyaQuality.CHAL, ChoghadiyaQuality.LABH,
                    ChoghadiyaQuality.AMRIT, ChoghadiyaQuality.KAAL, ChoghadiyaQuality.SHUBH, ChoghadiyaQuality.ROG
                )
                val startOffset = intArrayOf(0, 3, 6, 2, 5, 1, 4)[dow]
                val bestSlot = (1..6).firstOrNull { slot ->
                    val q = cycle[(startOffset + slot) % 7]
                    q == ChoghadiyaQuality.AMRIT || q == ChoghadiyaQuality.SHUBH
                } ?: 2
                val winStart = sunriseH + bestSlot * part8
                val winEnd = sunriseH + (bestSlot + 1) * part8
                val windowText = PanchangCalculator.formatRange(winStart, winEnd)

                val nakName = PanchangNames.nakshatras[nakIdx]
                val tithiName = PanchangNames.tithiName(tithi)
                val pakshaShort = if (tithi <= 15) BilingualText("Shukla", "शुक्ल") else BilingualText("Krishna", "कृष्ण")

                results.add(
                    MuhuratEntry(
                        date = d,
                        category = category,
                        nakshatra = nakName,
                        tithi = BilingualText("${pakshaShort.en} ${tithiName.en}", "${pakshaShort.hi} ${tithiName.hi}"),
                        vaar = PanchangNames.vaars[dow],
                        auspiciousWindow = windowText,
                        reason = BilingualText(
                            "${nakName.en} Nakshatra + Shubh Tithi Yoga",
                            "${nakName.hi} नक्षत्र एवं शुभ तिथि संयोग"
                        )
                    )
                )
            }
        }
        return results
    }
}
