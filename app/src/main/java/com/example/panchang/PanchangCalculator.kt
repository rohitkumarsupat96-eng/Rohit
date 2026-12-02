package com.example.panchang

import kotlin.math.floor
import kotlin.math.roundToInt

enum class ChoghadiyaQuality(val label: BilingualText, val isAuspicious: Boolean) {
    AMRIT(BilingualText("Amrit (Best)", "अमृत (सर्वोत्तम)"), true),
    SHUBH(BilingualText("Shubh (Good)", "शुभ (उत्तम)"), true),
    LABH(BilingualText("Labh (Gain)", "लाभ (शुभ)"), true),
    CHAL(BilingualText("Chal (Neutral)", "चल (सामान्य)"), true),
    UDVEG(BilingualText("Udveg (Avoid)", "उद्वेग (अशुभ)"), false),
    KAAL(BilingualText("Kaal (Avoid)", "काल (अशुभ)"), false),
    ROG(BilingualText("Rog (Avoid)", "रोग (अशुभ)"), false)
}

data class ChoghadiyaSlot(
    val quality: ChoghadiyaQuality,
    val startText: String,
    val endText: String,
    val isDaytime: Boolean
)

data class PanchangElementTiming(
    val index: Int,
    val name: BilingualText,
    val endTimeText: BilingualText
)

data class DailyPanchang(
    val date: SanatanDate,
    val city: CityLocation,
    val calendarSystem: CalendarSystem,
    val vaar: BilingualText,
    val tithiNumber: Int, // 1..30 at sunrise
    val tithi: PanchangElementTiming,
    val paksha: BilingualText,
    val isShuklaPaksha: Boolean,
    val nakshatra: PanchangElementTiming,
    val yoga: PanchangElementTiming,
    val karana: PanchangElementTiming,
    val hinduMonthIndex: Int, // 0..11
    val hinduMonth: BilingualText,
    val isAdhikMaas: Boolean,
    val vikramSamvat: Int,
    val shakaSamvat: Int,
    val sunRashi: BilingualText,
    val moonRashi: BilingualText,
    val sunriseHours: Double,
    val sunsetHours: Double,
    val sunriseText: String,
    val sunsetText: String,
    val moonriseText: BilingualText,
    val moonsetText: BilingualText,
    val rahuKaal: String,
    val gulikaKaal: String,
    val yamaganda: String,
    val abhijitMuhurat: BilingualText,
    val brahmaMuhurat: String,
    val dayChoghadiya: List<ChoghadiyaSlot>,
    val nightChoghadiya: List<ChoghadiyaSlot>
)

object PanchangCalculator {

    fun calculateDailyPanchang(
        date: SanatanDate,
        city: CityLocation = IndianCities.defaultCity,
        calendarSystem: CalendarSystem = CalendarSystem.PURNIMANTA
    ): DailyPanchang {
        val (sunriseH, sunsetH) = DrikAstronomy.sunriseSunsetHours(
            date, city.latitude, city.longitude, city.timeZoneOffsetHours
        )
        val (nextSunriseH, _) = DrikAstronomy.sunriseSunsetHours(
            date.plusDays(1), city.latitude, city.longitude, city.timeZoneOffsetHours
        )
        val (moonriseH, moonsetH) = DrikAstronomy.moonriseMoonsetHours(
            date, city.latitude, city.longitude, city.timeZoneOffsetHours
        )

        val sunriseJd = DrikAstronomy.jdFromDateLocalHours(date, sunriseH, city.timeZoneOffsetHours)

        // Tithi at sunrise (1..30)
        val elongAtSunrise = DrikAstronomy.solarMoonElongationDeg(sunriseJd)
        val tithiIdx0 = floor(elongAtSunrise / 12.0).toInt().coerceIn(0, 29)
        val tithiNum = tithiIdx0 + 1
        val tithiEndTarget = ((tithiIdx0 + 1) * 12.0) % 360.0
        val tithiEndJd = DrikAstronomy.findNextCrossingJd(
            sunriseJd, tithiEndTarget, maxSearchDays = 2.0
        ) { DrikAstronomy.solarMoonElongationDeg(it) }

        // Nakshatra at sunrise (0..26)
        val moonNirAtSunrise = DrikAstronomy.nirayanaMoonDeg(sunriseJd)
        val nakSpan = 360.0 / 27.0
        val nakIdx = floor(moonNirAtSunrise / nakSpan).toInt().coerceIn(0, 26)
        val nakEndTarget = ((nakIdx + 1) * nakSpan) % 360.0
        val nakEndJd = DrikAstronomy.findNextCrossingJd(
            sunriseJd, nakEndTarget, maxSearchDays = 2.0
        ) { DrikAstronomy.nirayanaMoonDeg(it) }

        // Yoga at sunrise (0..26)
        val yogaSpan = 360.0 / 27.0
        val yogaValAtSunrise = DrikAstronomy.norm360(
            DrikAstronomy.nirayanaSunDeg(sunriseJd) + moonNirAtSunrise
        )
        val yogaIdx = floor(yogaValAtSunrise / yogaSpan).toInt().coerceIn(0, 26)
        val yogaEndTarget = ((yogaIdx + 1) * yogaSpan) % 360.0
        val yogaEndJd = DrikAstronomy.findNextCrossingJd(
            sunriseJd, yogaEndTarget, maxSearchDays = 2.0
        ) { DrikAstronomy.norm360(DrikAstronomy.nirayanaSunDeg(it) + DrikAstronomy.nirayanaMoonDeg(it)) }

        // Karana at sunrise (0..59)
        val karanaIdx = floor(elongAtSunrise / 6.0).toInt().coerceIn(0, 59)
        val karanaEndTarget = ((karanaIdx + 1) * 6.0) % 360.0
        val karanaEndJd = DrikAstronomy.findNextCrossingJd(
            sunriseJd, karanaEndTarget, maxSearchDays = 1.5
        ) { DrikAstronomy.solarMoonElongationDeg(it) }

        // Rashis
        val sunRashiIdx = DrikAstronomy.sunRashiIndex(sunriseJd)
        val moonRashiIdx = floor(moonNirAtSunrise / 30.0).toInt().coerceIn(0, 11)

        // Lunar Month (Amanta & Purnimanta) with Adhik Maas detection
        val prevNewMoonJd = DrikAstronomy.findNewMoonJdNear(sunriseJd, searchForward = false)
        val nextNewMoonJd = DrikAstronomy.findNewMoonJdNear(sunriseJd, searchForward = true)
        val rashiAtPrevNm = DrikAstronomy.sunRashiIndex(prevNewMoonJd)
        val rashiAtNextNm = DrikAstronomy.sunRashiIndex(nextNewMoonJd)
        val isAdhikMaas = (rashiAtPrevNm == rashiAtNextNm)
        val amantaMonthIdx = if (isAdhikMaas) {
            (rashiAtNextNm + 1) % 12
        } else {
            rashiAtNextNm
        }

        val isShukla = tithiNum <= 15
        val finalMonthIdx = when {
            calendarSystem == CalendarSystem.AMANTA -> amantaMonthIdx
            isAdhikMaas -> amantaMonthIdx
            isShukla -> amantaMonthIdx
            else -> (amantaMonthIdx + 1) % 12
        }

        val monthNameBase = PanchangNames.hinduMonths[finalMonthIdx]
        val finalMonthName = if (isAdhikMaas) {
            BilingualText("Adhik ${monthNameBase.en}", "अधिक ${monthNameBase.hi}")
        } else {
            monthNameBase
        }

        // Vikram Samvat & Shaka Samvat
        // Chaitra Shukla Pratipada starts new Samvat (March/April)
        val isBeforeChaitraNewYear = date.month <= 2 || (date.month == 3 && finalMonthIdx >= 10) ||
            (date.month == 4 && finalMonthIdx == 11)
        val vikramSamvat = if (isBeforeChaitraNewYear) date.year + 56 else date.year + 57
        val shakaSamvat = if (isBeforeChaitraNewYear) date.year - 79 else date.year - 78

        // Muhurats & Kaals from Sunrise/Sunset
        val dayLen = sunsetH - sunriseH
        val part8 = dayLen / 8.0
        val dow = date.dayOfWeek // 0=Sun..6=Sat

        val rahuSlot = intArrayOf(8, 2, 7, 5, 6, 4, 3)[dow] - 1
        val yamaSlot = intArrayOf(5, 4, 3, 2, 1, 7, 6)[dow] - 1
        val gulikaSlot = intArrayOf(7, 6, 5, 4, 3, 2, 1)[dow] - 1

        val rahuStr = formatRange(sunriseH + rahuSlot * part8, sunriseH + (rahuSlot + 1) * part8)
        val yamaStr = formatRange(sunriseH + yamaSlot * part8, sunriseH + (yamaSlot + 1) * part8)
        val gulikaStr = formatRange(sunriseH + gulikaSlot * part8, sunriseH + (gulikaSlot + 1) * part8)

        val muhurtaLen = dayLen / 15.0
        val abhijitRange = formatRange(sunriseH + 7 * muhurtaLen, sunriseH + 8 * muhurtaLen)
        val abhijitText = if (dow == 3) {
            BilingualText("$abhijitRange (Avoid on Wed)", "$abhijitRange (बुधवार को वर्जित)")
        } else {
            BilingualText(abhijitRange, abhijitRange)
        }

        val brahmaRange = formatRange(sunriseH - 1.6, sunriseH - 0.8)

        val dayChoghadiya = buildDayChoghadiya(dow, sunriseH, sunsetH)
        val nightChoghadiya = buildNightChoghadiya(dow, sunsetH, nextSunriseH + 24.0)

        return DailyPanchang(
            date = date,
            city = city,
            calendarSystem = calendarSystem,
            vaar = PanchangNames.vaars[dow],
            tithiNumber = tithiNum,
            tithi = PanchangElementTiming(
                index = tithiNum,
                name = PanchangNames.tithiName(tithiNum),
                endTimeText = formatEndTimeBilingual(date, tithiEndJd, city.timeZoneOffsetHours)
            ),
            paksha = if (isShukla) PanchangNames.shuklaPaksha else PanchangNames.krishnaPaksha,
            isShuklaPaksha = isShukla,
            nakshatra = PanchangElementTiming(
                index = nakIdx,
                name = PanchangNames.nakshatras[nakIdx],
                endTimeText = formatEndTimeBilingual(date, nakEndJd, city.timeZoneOffsetHours)
            ),
            yoga = PanchangElementTiming(
                index = yogaIdx,
                name = PanchangNames.yogas[yogaIdx],
                endTimeText = formatEndTimeBilingual(date, yogaEndJd, city.timeZoneOffsetHours)
            ),
            karana = PanchangElementTiming(
                index = karanaIdx,
                name = PanchangNames.karanaName(karanaIdx),
                endTimeText = formatEndTimeBilingual(date, karanaEndJd, city.timeZoneOffsetHours)
            ),
            hinduMonthIndex = finalMonthIdx,
            hinduMonth = finalMonthName,
            isAdhikMaas = isAdhikMaas,
            vikramSamvat = vikramSamvat,
            shakaSamvat = shakaSamvat,
            sunRashi = PanchangNames.rashis[sunRashiIdx],
            moonRashi = PanchangNames.rashis[moonRashiIdx],
            sunriseHours = sunriseH,
            sunsetHours = sunsetH,
            sunriseText = formatClockTime(sunriseH),
            sunsetText = formatClockTime(sunsetH),
            moonriseText = moonriseH?.let {
                val t = formatClockTime(it)
                BilingualText(t, t)
            } ?: BilingualText("No Moonrise", "चंद्रोदय नहीं"),
            moonsetText = moonsetH?.let {
                val t = formatClockTime(it)
                BilingualText(t, t)
            } ?: BilingualText("No Moonset", "चंद्रास्त नहीं"),
            rahuKaal = rahuStr,
            gulikaKaal = gulikaStr,
            yamaganda = yamaStr,
            abhijitMuhurat = abhijitText,
            brahmaMuhurat = brahmaRange,
            dayChoghadiya = dayChoghadiya,
            nightChoghadiya = nightChoghadiya
        )
    }

    /**
     * Tithi (1..30) at an exact local hour on the given date.
     */
    fun tithiAtLocalHour(date: SanatanDate, localHours: Double, city: CityLocation): Int {
        val jd = DrikAstronomy.jdFromDateLocalHours(date, localHours, city.timeZoneOffsetHours)
        val elong = DrikAstronomy.solarMoonElongationDeg(jd)
        return floor(elong / 12.0).toInt().coerceIn(0, 29) + 1
    }

    fun nakshatraAtLocalHour(date: SanatanDate, localHours: Double, city: CityLocation): Int {
        val jd = DrikAstronomy.jdFromDateLocalHours(date, localHours, city.timeZoneOffsetHours)
        val moon = DrikAstronomy.nirayanaMoonDeg(jd)
        return floor(moon / (360.0 / 27.0)).toInt().coerceIn(0, 26)
    }

    /**
     * Computes Parana (fast breaking) time window on the day AFTER Ekadashi (Dwadashi).
     */
    fun computeEkadashiParanaWindow(
        ekadashiDate: SanatanDate,
        city: CityLocation
    ): BilingualText {
        val paranaDate = ekadashiDate.plusDays(1)
        val (sunriseH, sunsetH) = DrikAstronomy.sunriseSunsetHours(
            paranaDate, city.latitude, city.longitude, city.timeZoneOffsetHours
        )
        val sunriseJd = DrikAstronomy.jdFromDateLocalHours(paranaDate, sunriseH, city.timeZoneOffsetHours)
        val elongAtSunrise = DrikAstronomy.solarMoonElongationDeg(sunriseJd)
        val tithiAtSunrise = floor(elongAtSunrise / 12.0).toInt().coerceIn(0, 29) + 1

        // Hari Vasara is first 1/4 of Dwadashi (3 degrees of elongation).
        val dwadashiStartDeg = if (tithiAtSunrise == 12 || tithiAtSunrise == 27) {
            (tithiAtSunrise - 1) * 12.0
        } else {
            return BilingualText(
                "${formatClockTime(sunriseH)} – ${formatClockTime(sunriseH + (sunsetH - sunriseH) / 5.0)}",
                "${formatClockTime(sunriseH)} – ${formatClockTime(sunriseH + (sunsetH - sunriseH) / 5.0)}"
            )
        }
        val hariVasaraEndDeg = (dwadashiStartDeg + 3.0) % 360.0
        val dwadashiEndDeg = (dwadashiStartDeg + 12.0) % 360.0

        val hariVasaraEndJd = if (elongAtSunrise < hariVasaraEndDeg && (hariVasaraEndDeg - elongAtSunrise) < 12.0) {
            DrikAstronomy.findNextCrossingJd(sunriseJd, hariVasaraEndDeg, 1.0) {
                DrikAstronomy.solarMoonElongationDeg(it)
            }
        } else sunriseJd

        val dwadashiEndJd = DrikAstronomy.findNextCrossingJd(sunriseJd, dwadashiEndDeg, 1.5) {
            DrikAstronomy.solarMoonElongationDeg(it)
        }

        val paranaStartH = maxOf(sunriseH, localHoursOnDate(paranaDate, hariVasaraEndJd, city.timeZoneOffsetHours))
        val pratahEndH = sunriseH + (sunsetH - sunriseH) / 5.0
        val dwadashiEndH = localHoursOnDate(paranaDate, dwadashiEndJd, city.timeZoneOffsetHours)
        val paranaEndH = minOf(dwadashiEndH, maxOf(paranaStartH + 0.5, pratahEndH))

        val range = formatRange(paranaStartH, paranaEndH.coerceAtLeast(paranaStartH + 0.5))
        return BilingualText(range, range)
    }

    private fun buildDayChoghadiya(dow: Int, sunriseH: Double, sunsetH: Double): List<ChoghadiyaSlot> {
        val cycle = listOf(
            ChoghadiyaQuality.UDVEG,
            ChoghadiyaQuality.CHAL,
            ChoghadiyaQuality.LABH,
            ChoghadiyaQuality.AMRIT,
            ChoghadiyaQuality.KAAL,
            ChoghadiyaQuality.SHUBH,
            ChoghadiyaQuality.ROG
        )
        // Starting index per weekday (Sun=0..Sat=6): Sun->Udveg(0), Mon->Amrit(3), Tue->Rog(6), Wed->Labh(2), Thu->Shubh(5), Fri->Chal(1), Sat->Kaal(4)
        val startOffset = intArrayOf(0, 3, 6, 2, 5, 1, 4)[dow]
        val part = (sunsetH - sunriseH) / 8.0
        return (0 until 8).map { i ->
            val q = cycle[(startOffset + i) % 7]
            ChoghadiyaSlot(
                quality = q,
                startText = formatClockTime(sunriseH + i * part),
                endText = formatClockTime(sunriseH + (i + 1) * part),
                isDaytime = true
            )
        }
    }

    private fun buildNightChoghadiya(dow: Int, sunsetH: Double, nextSunriseH24: Double): List<ChoghadiyaSlot> {
        val cycle = listOf(
            ChoghadiyaQuality.SHUBH,
            ChoghadiyaQuality.AMRIT,
            ChoghadiyaQuality.CHAL,
            ChoghadiyaQuality.ROG,
            ChoghadiyaQuality.KAAL,
            ChoghadiyaQuality.LABH,
            ChoghadiyaQuality.UDVEG
        )
        // Sun->Shubh(0), Mon->Chal(2), Tue->Kaal(4), Wed->Udveg(6), Thu->Amrit(1), Fri->Rog(3), Sat->Labh(5)
        val startOffset = intArrayOf(0, 2, 4, 6, 1, 3, 5)[dow]
        val part = (nextSunriseH24 - sunsetH) / 8.0
        return (0 until 8).map { i ->
            val q = cycle[(startOffset + i) % 7]
            ChoghadiyaSlot(
                quality = q,
                startText = formatClockTime(sunsetH + i * part),
                endText = formatClockTime(sunsetH + (i + 1) * part),
                isDaytime = false
            )
        }
    }

    private fun localHoursOnDate(baseDate: SanatanDate, jd: Double, tzOffsetHours: Double): Double {
        val baseMidJd = DrikAstronomy.jdFromDateLocalHours(baseDate, 0.0, tzOffsetHours)
        return (jd - baseMidJd) * 24.0
    }

    private fun formatEndTimeBilingual(
        baseDate: SanatanDate,
        endJd: Double,
        tzOffsetHours: Double
    ): BilingualText {
        val hours = localHoursOnDate(baseDate, endJd, tzOffsetHours)
        return if (hours >= 24.0) {
            val time = formatClockTime(hours - 24.0)
            BilingualText("$time (Next Day)", "$time (अगला दिन)")
        } else {
            val time = formatClockTime(hours)
            BilingualText(time, time)
        }
    }

    fun formatRange(startHours: Double, endHours: Double): String =
        "${formatClockTime(startHours)} – ${formatClockTime(endHours)}"

    fun formatClockTime(decimalHours: Double): String {
        val wrapped = ((decimalHours % 24.0) + 24.0) % 24.0
        val totalMinutes = (wrapped * 60.0).roundToInt() % (24 * 60)
        val h24 = totalMinutes / 60
        val m = totalMinutes % 60
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return "%02d:%02d %s".format(h12, m, amPm)
    }
}
