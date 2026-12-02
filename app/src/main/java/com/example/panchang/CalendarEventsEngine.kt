package com.example.panchang

import kotlin.math.floor

/**
 * Dynamically calculates all Hindu Festivals, Ekadashis, Pradosh, Sankashti/Vinayaki Chaturthi,
 * Purnima, Amavasya, and Vrat days for any Gregorian year, city, calendar system, and tradition
 * using Drik Ganita astronomical Tithi/Sankranti checks.
 */
object CalendarEventsEngine {

    private data class DayAstroSnapshot(
        val date: SanatanDate,
        val sunriseH: Double,
        val sunsetH: Double,
        val moonriseH: Double?,
        val sunriseTithi: Int,
        val madhyahnaTithi: Int,
        val pradoshTithi: Int,
        val nishitaTithi: Int,
        val moonriseTithi: Int?,
        val arunodayaTithi: Int,
        val amantaMonthIdx: Int,
        val purnimantaMonthIdx: Int,
        val isAdhikMaas: Boolean,
        val sunRashiAtSunrise: Int
    )

    private fun buildYearSnapshots(
        year: Int,
        city: CityLocation
    ): List<DayAstroSnapshot> {
        val totalDays = if (SanatanDate.isLeapYear(year)) 366 else 365
        val jan1 = SanatanDate(year, 1, 1)
        return (0 until totalDays).map { offset ->
            val d = jan1.plusDays(offset)
            val (sunriseH, sunsetH) = DrikAstronomy.sunriseSunsetHours(
                d, city.latitude, city.longitude, city.timeZoneOffsetHours
            )
            val (moonriseH, _) = DrikAstronomy.moonriseMoonsetHours(
                d, city.latitude, city.longitude, city.timeZoneOffsetHours
            )
            val sunriseJd = DrikAstronomy.jdFromDateLocalHours(d, sunriseH, city.timeZoneOffsetHours)
            val madhyahnaH = (sunriseH + sunsetH) * 0.5
            val pradoshH = sunsetH + 0.6
            val nishitaH = 24.0 // ~midnight IST

            val sunriseTithi = PanchangCalculator.tithiAtLocalHour(d, sunriseH, city)
            val madhyahnaTithi = PanchangCalculator.tithiAtLocalHour(d, madhyahnaH, city)
            val pradoshTithi = PanchangCalculator.tithiAtLocalHour(d, pradoshH, city)
            val nishitaTithi = PanchangCalculator.tithiAtLocalHour(d, nishitaH, city)
            val arunodayaTithi = PanchangCalculator.tithiAtLocalHour(d, sunriseH - 1.6, city)
            val moonriseTithi = moonriseH?.let { PanchangCalculator.tithiAtLocalHour(d, it, city) }

            val prevNm = DrikAstronomy.findNewMoonJdNear(sunriseJd, searchForward = false)
            val nextNm = DrikAstronomy.findNewMoonJdNear(sunriseJd, searchForward = true)
            val r1 = DrikAstronomy.sunRashiIndex(prevNm)
            val r2 = DrikAstronomy.sunRashiIndex(nextNm)
            val isAdhik = (r1 == r2)
            val amantaMonthIdx = if (isAdhik) (r2 + 1) % 12 else r2
            val isShukla = sunriseTithi <= 15
            val purnimantaMonthIdx = when {
                isAdhik || isShukla -> amantaMonthIdx
                else -> (amantaMonthIdx + 1) % 12
            }
            val sunRashi = DrikAstronomy.sunRashiIndex(sunriseJd)

            DayAstroSnapshot(
                date = d,
                sunriseH = sunriseH,
                sunsetH = sunsetH,
                moonriseH = moonriseH,
                sunriseTithi = sunriseTithi,
                madhyahnaTithi = madhyahnaTithi,
                pradoshTithi = pradoshTithi,
                nishitaTithi = nishitaTithi,
                moonriseTithi = moonriseTithi,
                arunodayaTithi = arunodayaTithi,
                amantaMonthIdx = amantaMonthIdx,
                purnimantaMonthIdx = purnimantaMonthIdx,
                isAdhikMaas = isAdhik,
                sunRashiAtSunrise = sunRashi
            )
        }
    }

    fun getEventsForYear(
        year: Int,
        city: CityLocation = IndianCities.defaultCity,
        tradition: PanchangTradition = PanchangTradition.SMARTA
    ): List<CalendarEvent> {
        val days = buildYearSnapshots(year, city)
        val events = mutableListOf<CalendarEvent>()

        // Track already-added monthly cyclic events to avoid duplicate consecutive-day triggers
        val addedKeys = HashSet<String>()
        fun addOnce(key: String, event: CalendarEvent) {
            if (addedKeys.add(key)) events.add(event)
        }

        // 1. Makar Sankranti (Sun transitions from Dhanu=8 to Makara=9)
        for (i in 1 until days.size) {
            val prev = days[i - 1]
            val curr = days[i]
            if (prev.sunRashiAtSunrise == 8 && curr.sunRashiAtSunrise == 9) {
                addOnce(
                    "makar_sankranti",
                    CalendarEvent(
                        id = "makar_sankranti_$year",
                        date = curr.date,
                        title = BilingualText("Makar Sankranti / Pongal", "मकर संक्रांति / पोंगल"),
                        subtitle = BilingualText("Sun enters Makara (Capricorn) • Uttarayana", "सूर्य का मकर राशि में प्रवेश • उत्तरायण प्रारंभ"),
                        category = EventCategory.FESTIVAL,
                        isVrat = false,
                        isMajorFestival = true
                    )
                )
                addOnce(
                    "lohri",
                    CalendarEvent(
                        id = "lohri_$year",
                        date = prev.date,
                        title = BilingualText("Lohri", "लोहड़ी"),
                        subtitle = BilingualText("Harvest bonfire eve before Makar Sankranti", "मकर संक्रांति की पूर्व संध्या पर्व"),
                        category = EventCategory.FESTIVAL,
                        isVrat = false,
                        isMajorFestival = false
                    )
                )
            }
        }

        // 2. Scan each day for Tithi-based Vrats & Festivals
        for (i in days.indices) {
            val s = days[i]
            val prev = if (i > 0) days[i - 1] else null
            val next = if (i + 1 < days.size) days[i + 1] else null

            // --- EKADASHI (Shukla=11, Krishna=26) ---
            val ekTithi = when {
                s.sunriseTithi == 11 -> 11
                s.sunriseTithi == 26 -> 26
                // Kshyaya / non-sunrise Ekadashi: starts after sunrise today and ends before tomorrow's sunrise
                prev != null && next != null && s.sunriseTithi in listOf(10, 25) &&
                    next.sunriseTithi in listOf(12, 27) -> if (s.sunriseTithi == 10) 11 else 26
                else -> null
            }

            if (ekTithi != null) {
                val isShukla = ekTithi == 11
                val dashamiTithi = if (isShukla) 10 else 25
                val isDashamiViddha = s.arunodayaTithi == dashamiTithi

                // Vaishnava skips Dashami-viddha Ekadashi to next day (Dwadashi day)
                val finalDate = if (tradition == PanchangTradition.VAISHNAVA && isDashamiViddha && next != null) {
                    next.date
                } else {
                    s.date
                }
                val finalSnap = if (finalDate == s.date) s else (next ?: s)
                val name = VratKathaCatalog.ekadashiName(finalSnap.purnimantaMonthIdx, isShukla, finalSnap.isAdhikMaas)
                val parana = PanchangCalculator.computeEkadashiParanaWindow(finalDate, city)
                val monthKey = "${finalSnap.purnimantaMonthIdx}_${isShukla}_${finalSnap.isAdhikMaas}"
                val detail = VratKathaCatalog.ekadashiDetail(name)

                addOnce(
                    "ekadashi_$monthKey",
                    CalendarEvent(
                        id = "ekadashi_${finalDate.formatIso()}",
                        date = finalDate,
                        title = name,
                        subtitle = BilingualText(
                            "${if (isShukla) "Shukla" else "Krishna"} Ekadashi • Parana: ${parana.en}",
                            "${if (isShukla) "शुक्ल" else "कृष्ण"} एकादशी • पारण: ${parana.hi}"
                        ),
                        category = EventCategory.EKADASHI,
                        isVrat = true,
                        isEkadashi = true,
                        paranaTime = parana,
                        vratDetail = detail
                    )
                )

                // Geeta Jayanti on Margashirsha Shukla Ekadashi (amantaMonthIdx == 8, isShukla, !isAdhik)
                if (finalSnap.amantaMonthIdx == 8 && isShukla && !finalSnap.isAdhikMaas) {
                    addOnce(
                        "geeta_jayanti",
                        CalendarEvent(
                            id = "geeta_jayanti_$year",
                            date = finalDate,
                            title = BilingualText("Geeta Jayanti", "गीता जयंती"),
                            subtitle = BilingualText("Advent of Shrimad Bhagavad Gita", "श्रीमद्भगवद्गीता उपदेश दिवस"),
                            category = EventCategory.FESTIVAL,
                            isVrat = false,
                            isMajorFestival = false
                        )
                    )
                }
            }

            // --- PRADOSH VRAT (Trayodashi 13 or 28 at Pradosh Kaal) ---
            if (s.pradoshTithi == 13 || s.pradoshTithi == 28) {
                val isShukla = s.pradoshTithi == 13
                val key = "pradosh_${s.amantaMonthIdx}_${isShukla}_${s.isAdhikMaas}"
                val pradoshRange = PanchangCalculator.formatRange(s.sunsetH - 0.3, s.sunsetH + 1.5)
                val dowPrefix = when (s.date.dayOfWeek) {
                    1 -> BilingualText("Soma Pradosh Vrat", "सोम प्रदोष व्रत")
                    2 -> BilingualText("Bhauma Pradosh Vrat", "भौम प्रदोष व्रत")
                    6 -> BilingualText("Shani Pradosh Vrat", "शनि प्रदोष व्रत")
                    else -> BilingualText("Pradosh Vrat", "प्रदोष व्रत")
                }
                addOnce(
                    key,
                    CalendarEvent(
                        id = "pradosh_${s.date.formatIso()}",
                        date = s.date,
                        title = dowPrefix,
                        subtitle = BilingualText(
                            "Pradosh Puja: $pradoshRange",
                            "प्रदोष पूजा मुहूर्त: $pradoshRange"
                        ),
                        category = EventCategory.PRADOSH,
                        isVrat = true,
                        muhuratTime = BilingualText(pradoshRange, pradoshRange),
                        vratDetail = VratKathaCatalog.pradoshDetail
                    )
                )
            }

            // --- SANKASHTI CHATURTHI (Krishna Chaturthi 19 at Moonrise) ---
            if (s.moonriseTithi == 19 || (s.moonriseTithi == null && s.nishitaTithi == 19)) {
                // Sakat Chauth occurs in Purnimanta Magha Krishna Chaturthi (amanta Pausha = 9)
                val isSakat = s.amantaMonthIdx == 9 && !s.isAdhikMaas
                val key = "sankashti_${s.amantaMonthIdx}_${s.isAdhikMaas}"
                val moonStr = s.moonriseH?.let { PanchangCalculator.formatClockTime(it) } ?: "Night"
                addOnce(
                    key,
                    CalendarEvent(
                        id = "sankashti_${s.date.formatIso()}",
                        date = s.date,
                        title = if (isSakat) {
                            BilingualText("Sakat Chauth (Tilkut Chauth)", "सकट चौथ (तिलकुट चौथ)")
                        } else {
                            BilingualText("Sankashti Chaturthi", "संकष्टी चतुर्थी")
                        },
                        subtitle = BilingualText("Moonrise: $moonStr", "चंद्रोदय: $moonStr"),
                        category = EventCategory.CHATURTHI,
                        isVrat = true,
                        isMajorFestival = isSakat,
                        muhuratTime = BilingualText(moonStr, moonStr),
                        vratDetail = if (isSakat) VratKathaCatalog.sakatChauthDetail else VratKathaCatalog.sankashtiDetail
                    )
                )

                // Karwa Chauth: Purnimanta Kartika Krishna Chaturthi (amanta Ashwin = 6)
                if (s.amantaMonthIdx == 6 && !s.isAdhikMaas) {
                    addOnce(
                        "karwa_chauth",
                        CalendarEvent(
                            id = "karwa_chauth_$year",
                            date = s.date,
                            title = BilingualText("Karwa Chauth", "करवा चौथ"),
                            subtitle = BilingualText("Moonrise Arghya: $moonStr", "चंद्रोदय अर्घ्य: $moonStr"),
                            category = EventCategory.SPECIAL_VRAT,
                            isVrat = true,
                            isMajorFestival = true,
                            muhuratTime = BilingualText(moonStr, moonStr),
                            vratDetail = VratKathaCatalog.specialVratDetails["karwa_chauth"]
                        )
                    )
                }
            }

            // --- VINAYAKI CHATURTHI (Shukla Chaturthi 4 at Madhyahna) ---
            if (s.madhyahnaTithi == 4) {
                val isGaneshChaturthi = s.amantaMonthIdx == 5 && !s.isAdhikMaas
                val key = "vinayaki_${s.amantaMonthIdx}_${s.isAdhikMaas}"
                val madhyahnaRange = PanchangCalculator.formatRange(
                    (s.sunriseH + s.sunsetH) * 0.5 - 1.2,
                    (s.sunriseH + s.sunsetH) * 0.5 + 1.2
                )
                addOnce(
                    key,
                    CalendarEvent(
                        id = "vinayaki_${s.date.formatIso()}",
                        date = s.date,
                        title = if (isGaneshChaturthi) {
                            BilingualText("Ganesh Chaturthi", "गणेश चतुर्थी")
                        } else {
                            BilingualText("Vinayaki Chaturthi", "विनायकी चतुर्थी")
                        },
                        subtitle = BilingualText("Madhyahna Puja: $madhyahnaRange", "मध्याह्न पूजा: $madhyahnaRange"),
                        category = if (isGaneshChaturthi) EventCategory.FESTIVAL else EventCategory.CHATURTHI,
                        isVrat = true,
                        isMajorFestival = isGaneshChaturthi,
                        muhuratTime = BilingualText(madhyahnaRange, madhyahnaRange),
                        vratDetail = VratKathaCatalog.vinayakiDetail
                    )
                )
            }

            // --- PURNIMA VRAT (15 at Sunrise or Pradosh) ---
            if ((s.sunriseTithi == 15 || s.pradoshTithi == 15)) {
                val monthName = PanchangNames.hinduMonths[s.amantaMonthIdx]
                val title = when {
                    s.isAdhikMaas -> BilingualText("Adhik Purnima Vrat", "अधिक पूर्णिमा व्रत")
                    s.amantaMonthIdx == 0 -> BilingualText("Hanuman Jayanti / Chaitra Purnima", "हनुमान जयंती / चैत्र पूर्णिमा")
                    s.amantaMonthIdx == 1 -> BilingualText("Buddha Purnima / Vaishakha Purnima", "बुद्ध पूर्णिमा / वैशाख पूर्णिमा")
                    s.amantaMonthIdx == 3 -> BilingualText("Guru Purnima", "गुरु पूर्णिमा")
                    s.amantaMonthIdx == 4 -> BilingualText("Raksha Bandhan / Shravana Purnima", "रक्षाबंधन / श्रावण पूर्णिमा")
                    s.amantaMonthIdx == 6 -> BilingualText("Sharad Purnima", "शरद पूर्णिमा")
                    s.amantaMonthIdx == 7 -> BilingualText("Kartik Purnima / Dev Diwali", "कार्तिक पूर्णिमा / देव दिवाली")
                    else -> BilingualText("${monthName.en} Purnima Vrat", "${monthName.hi} पूर्णिमा व्रत")
                }
                val isMajor = !s.isAdhikMaas && s.amantaMonthIdx in setOf(0, 1, 3, 4, 6, 7)
                addOnce(
                    "purnima_${s.amantaMonthIdx}_${s.isAdhikMaas}",
                    CalendarEvent(
                        id = "purnima_${s.date.formatIso()}",
                        date = s.date,
                        title = title,
                        subtitle = BilingualText("Purnima Satyanarayan Vrat", "पूर्णिमा सत्यनारायण व्रत"),
                        category = if (isMajor) EventCategory.FESTIVAL else EventCategory.PURNIMA_AMAVASYA,
                        isVrat = true,
                        isMajorFestival = isMajor,
                        vratDetail = VratKathaCatalog.purnimaDetail
                    )
                )

                // Holika Dahan on Phalguna Purnima (amantaMonthIdx == 11) at Pradosh, Holi on next day
                if (!s.isAdhikMaas && s.amantaMonthIdx == 11 && s.pradoshTithi == 15) {
                    val holikaWindow = PanchangCalculator.formatRange(s.sunsetH + 0.1, s.sunsetH + 2.2)
                    addOnce(
                        "holika_dahan",
                        CalendarEvent(
                            id = "holika_dahan_$year",
                            date = s.date,
                            title = BilingualText("Holika Dahan", "होलिका दहन"),
                            subtitle = BilingualText("Pradosh Muhurat: $holikaWindow", "प्रदोष मुहूर्त: $holikaWindow"),
                            category = EventCategory.FESTIVAL,
                            isVrat = false,
                            isMajorFestival = true,
                            muhuratTime = BilingualText(holikaWindow, holikaWindow)
                        )
                    )
                    if (next != null) {
                        addOnce(
                            "holi",
                            CalendarEvent(
                                id = "holi_$year",
                                date = next.date,
                                title = BilingualText("Holi (Rangwali Holi)", "होली (रंगवाली होली)"),
                                subtitle = BilingualText("Festival of Colors • Chaitra Krishna Pratipada", "रंगोत्सव • चैत्र कृष्ण प्रतिपदा"),
                                category = EventCategory.FESTIVAL,
                                isVrat = false,
                                isMajorFestival = true
                            )
                        )
                    }
                }
            }

            // --- AMAVASYA VRAT (30 at Sunrise or Pradosh) ---
            if (s.sunriseTithi == 30 || s.pradoshTithi == 30) {
                val isSomvati = s.date.dayOfWeek == 1
                val isShani = s.date.dayOfWeek == 6
                val amavasyaTitle = when {
                    s.isAdhikMaas -> BilingualText("Adhik Amavasya", "अधिक अमावस्या")
                    s.amantaMonthIdx == 1 -> BilingualText("Vat Savitri Vrat / Jyeshtha Amavasya", "वट सावित्री व्रत / ज्येष्ठ अमावस्या")
                    s.amantaMonthIdx == 5 -> BilingualText("Sarva Pitru Amavasya (Mahalaya)", "सर्वपितृ अमावस्या (महालया)")
                    s.amantaMonthIdx == 9 -> BilingualText("Mauni Amavasya", "मौनी अमावस्या")
                    isSomvati -> BilingualText("Somvati Amavasya", "सोमवती अमावस्या")
                    isShani -> BilingualText("Shani Amavasya", "शनि अमावस्या")
                    else -> {
                        val m = PanchangNames.hinduMonths[s.purnimantaMonthIdx]
                        BilingualText("${m.en} Amavasya", "${m.hi} अमावस्या")
                    }
                }
                val isVatSavitri = !s.isAdhikMaas && s.amantaMonthIdx == 1
                addOnce(
                    "amavasya_${s.amantaMonthIdx}_${s.isAdhikMaas}",
                    CalendarEvent(
                        id = "amavasya_${s.date.formatIso()}",
                        date = s.date,
                        title = amavasyaTitle,
                        subtitle = BilingualText("Pitru Tarpan & Snan-Daan", "पितृ तर्पण एवं स्नान-दान"),
                        category = if (isVatSavitri) EventCategory.SPECIAL_VRAT else EventCategory.PURNIMA_AMAVASYA,
                        isVrat = true,
                        isMajorFestival = isVatSavitri || s.amantaMonthIdx == 5 || s.amantaMonthIdx == 9,
                        vratDetail = if (isVatSavitri) VratKathaCatalog.specialVratDetails["vat_savitri"] else VratKathaCatalog.amavasyaDetail
                    )
                )

                // Diwali (Lakshmi Puja) on Kartika (Purnimanta) / Ashwin (Amanta = 6) Amavasya at Pradosh Kaal
                if (!s.isAdhikMaas && s.amantaMonthIdx == 6 && s.pradoshTithi == 30) {
                    val lakshmiWindow = PanchangCalculator.formatRange(s.sunsetH + 0.3, s.sunsetH + 2.3)
                    addOnce(
                        "diwali",
                        CalendarEvent(
                            id = "diwali_$year",
                            date = s.date,
                            title = BilingualText("Diwali (Lakshmi Puja)", "दीपावली (लक्ष्मी पूजन)"),
                            subtitle = BilingualText("Pradosh Puja Muhurat: $lakshmiWindow", "प्रदोष लक्ष्मी पूजन: $lakshmiWindow"),
                            category = EventCategory.FESTIVAL,
                            isVrat = false,
                            isMajorFestival = true,
                            muhuratTime = BilingualText(lakshmiWindow, lakshmiWindow)
                        )
                    )
                    if (prev != null) {
                        addOnce(
                            "narak_chaturdashi",
                            CalendarEvent(
                                id = "narak_chaturdashi_$year",
                                date = prev.date,
                                title = BilingualText("Narak Chaturdashi (Choti Diwali)", "नरक चतुर्दशी (छोटी दिवाली)"),
                                subtitle = BilingualText("Abhyanga Snan & Yama Deepam", "अभ्यंग स्नान व यम दीपदान"),
                                category = EventCategory.FESTIVAL,
                                isVrat = false,
                                isMajorFestival = true
                            )
                        )
                        val dhanterasDate = prev.date.minusDays(1)
                        if (dhanterasDate.year == year) {
                            addOnce(
                                "dhanteras",
                                CalendarEvent(
                                    id = "dhanteras_$year",
                                    date = dhanterasDate,
                                    title = BilingualText("Dhanteras (Dhanvantari Jayanti)", "धनतेरस (धन्वंतरि जयंती)"),
                                    subtitle = BilingualText("Pradosh Kuber & Dhanvantari Puja", "प्रदोष काल कुबेर व धन्वंतरि पूजन"),
                                    category = EventCategory.FESTIVAL,
                                    isVrat = false,
                                    isMajorFestival = true
                                )
                            )
                        }
                    }
                    if (next != null) {
                        addOnce(
                            "govardhan_puja",
                            CalendarEvent(
                                id = "govardhan_puja_$year",
                                date = next.date,
                                title = BilingualText("Govardhan Puja (Annakut)", "गोवर्धन पूजा (अन्नकूट)"),
                                subtitle = BilingualText("Kartika Shukla Pratipada", "कार्तिक शुक्ल प्रतिपदा"),
                                category = EventCategory.FESTIVAL,
                                isVrat = false,
                                isMajorFestival = true
                            )
                        )
                        val bhaiDoojDate = next.date.plusDays(1)
                        if (bhaiDoojDate.year == year) {
                            addOnce(
                                "bhai_dooj",
                                CalendarEvent(
                                    id = "bhai_dooj_$year",
                                    date = bhaiDoojDate,
                                    title = BilingualText("Bhai Dooj (Yama Dwitiya)", "भाई दूज (यम द्वितीया)"),
                                    subtitle = BilingualText("Sacred celebration of sibling bond", "भाई-बहन के स्नेह का पावन पर्व"),
                                    category = EventCategory.FESTIVAL,
                                    isVrat = false,
                                    isMajorFestival = true
                                )
                            )
                        }
                    }
                }
            }

            // --- SPECIFIC MAJOR FESTIVALS (Non-Adhik) ---
            if (!s.isAdhikMaas) {
                // Basant Panchami: Magha (10) Shukla Panchami (5)
                if (s.amantaMonthIdx == 10 && s.sunriseTithi == 5) {
                    addOnce(
                        "basant_panchami",
                        CalendarEvent(
                            id = "basant_panchami_$year",
                            date = s.date,
                            title = BilingualText("Basant Panchami (Saraswati Puja)", "बसंत पंचमी (सरस्वती पूजा)"),
                            subtitle = BilingualText("Magha Shukla Panchami", "माघ शुक्ल पञ्चमी"),
                            category = EventCategory.FESTIVAL,
                            isVrat = false,
                            isMajorFestival = true
                        )
                    )
                }

                // Maha Shivratri: Phalguna Krishna Chaturdashi (29) at Nishita Kaal (amanta Magha = 10, purnimanta Phalguna = 11)
                if (s.amantaMonthIdx == 10 && s.nishitaTithi == 29) {
                    addOnce(
                        "maha_shivratri",
                        CalendarEvent(
                            id = "maha_shivratri_$year",
                            date = s.date,
                            title = BilingualText("Maha Shivratri", "महाशिवरात्रि"),
                            subtitle = BilingualText("Nishita Kaal Shiva Puja • 11:55 PM – 12:45 AM", "निशीथ काल शिव पूजन • रात्रि महाजागरण"),
                            category = EventCategory.FESTIVAL,
                            isVrat = true,
                            isMajorFestival = true,
                            vratDetail = VratKathaCatalog.pradoshDetail.copy(
                                id = "maha_shivratri",
                                title = BilingualText("Maha Shivratri Vrat", "महाशिवरात्रि व्रत")
                            )
                        )
                    )
                }

                // Chaitra Navratri / Gudi Padwa / Ugadi: Chaitra (0) Shukla Pratipada (1)
                if (s.amantaMonthIdx == 0 && s.sunriseTithi == 1) {
                    addOnce(
                        "chaitra_navratri",
                        CalendarEvent(
                            id = "chaitra_navratri_$year",
                            date = s.date,
                            title = BilingualText("Chaitra Navratri / Gudi Padwa", "चैत्र नवरात्रि / गुड़ी पड़वा"),
                            subtitle = BilingualText("Hindu New Year Vikram Samvat ${year + 57} Begins", "हिन्दू नववर्ष विक्रम संवत ${year + 57} प्रारंभ"),
                            category = EventCategory.FESTIVAL,
                            isVrat = true,
                            isMajorFestival = true
                        )
                    )
                }

                // Ram Navami: Chaitra (0) Shukla Navami (9) at Madhyahna
                if (s.amantaMonthIdx == 0 && s.madhyahnaTithi == 9) {
                    val noonWindow = PanchangCalculator.formatRange(
                        (s.sunriseH + s.sunsetH) * 0.5 - 1.2,
                        (s.sunriseH + s.sunsetH) * 0.5 + 1.2
                    )
                    addOnce(
                        "ram_navami",
                        CalendarEvent(
                            id = "ram_navami_$year",
                            date = s.date,
                            title = BilingualText("Ram Navami", "राम नवमी"),
                            subtitle = BilingualText("Madhyahna Puja: $noonWindow", "मध्याह्न श्रीराम जन्मोत्सव: $noonWindow"),
                            category = EventCategory.FESTIVAL,
                            isVrat = true,
                            isMajorFestival = true,
                            muhuratTime = BilingualText(noonWindow, noonWindow)
                        )
                    )
                }

                // Akshaya Tritiya: Vaishakha (1) Shukla Tritiya (3)
                if (s.amantaMonthIdx == 1 && s.sunriseTithi == 3) {
                    addOnce(
                        "akshaya_tritiya",
                        CalendarEvent(
                            id = "akshaya_tritiya_$year",
                            date = s.date,
                            title = BilingualText("Akshaya Tritiya", "अक्षय तृतीया"),
                            subtitle = BilingualText("Abujh Muhurat • Parashurama Jayanti", "स्वयंसिद्ध अबूझ मुहूर्त • परशुराम जयंती"),
                            category = EventCategory.FESTIVAL,
                            isVrat = false,
                            isMajorFestival = true
                        )
                    )
                }

                // Ganga Dussehra: Jyeshtha (2) Shukla Dashami (10)
                if (s.amantaMonthIdx == 2 && s.sunriseTithi == 10) {
                    addOnce(
                        "ganga_dussehra",
                        CalendarEvent(
                            id = "ganga_dussehra_$year",
                            date = s.date,
                            title = BilingualText("Ganga Dussehra", "गंगा दशहरा"),
                            subtitle = BilingualText("Descent of Goddess Ganga", "माँ गंगा अवतरण दिवस"),
                            category = EventCategory.FESTIVAL,
                            isVrat = false,
                            isMajorFestival = true
                        )
                    )
                }

                // Jagannath Rath Yatra: Ashadha (3) Shukla Dwitiya (2)
                if (s.amantaMonthIdx == 3 && s.sunriseTithi == 2) {
                    addOnce(
                        "rath_yatra",
                        CalendarEvent(
                            id = "rath_yatra_$year",
                            date = s.date,
                            title = BilingualText("Jagannath Rath Yatra", "जगन्नाथ रथ यात्रा"),
                            subtitle = BilingualText("Ashadha Shukla Dwitiya", "आषाढ़ शुक्ल द्वितीया"),
                            category = EventCategory.FESTIVAL,
                            isVrat = false,
                            isMajorFestival = true
                        )
                    )
                }

                // Hariyali Teej: Shravana (4) Shukla Tritiya (3)
                if (s.amantaMonthIdx == 4 && s.sunriseTithi == 3) {
                    addOnce(
                        "hariyali_teej",
                        CalendarEvent(
                            id = "hariyali_teej_$year",
                            date = s.date,
                            title = BilingualText("Hariyali Teej", "हरियाली तीज"),
                            subtitle = BilingualText("Shravana Shukla Tritiya", "श्रावण शुक्ल तृतीया"),
                            category = EventCategory.SPECIAL_VRAT,
                            isVrat = true,
                            isMajorFestival = true
                        )
                    )
                }

                // Nag Panchami: Shravana (4) Shukla Panchami (5)
                if (s.amantaMonthIdx == 4 && s.sunriseTithi == 5) {
                    addOnce(
                        "nag_panchami",
                        CalendarEvent(
                            id = "nag_panchami_$year",
                            date = s.date,
                            title = BilingualText("Nag Panchami", "नाग पंचमी"),
                            subtitle = BilingualText("Shravana Shukla Panchami", "श्रावण शुक्ल पञ्चमी"),
                            category = EventCategory.FESTIVAL,
                            isVrat = false,
                            isMajorFestival = true
                        )
                    )
                }

                // Krishna Janmashtami: Bhadrapada Krishna Ashtami (23) at Nishita (amanta Shravana = 4, purnimanta Bhadrapada = 5)
                if (s.amantaMonthIdx == 4 && s.nishitaTithi == 23) {
                    addOnce(
                        "janmashtami",
                        CalendarEvent(
                            id = "janmashtami_$year",
                            date = s.date,
                            title = BilingualText("Krishna Janmashtami", "श्रीकृष्ण जन्माष्टमी"),
                            subtitle = BilingualText("Nishita Puja • Midnight Birth Celebration", "निशीथ काल श्रीकृष्ण जन्मोत्सव"),
                            category = EventCategory.FESTIVAL,
                            isVrat = true,
                            isMajorFestival = true
                        )
                    )
                }

                // Hartalika Teej: Bhadrapada (5) Shukla Tritiya (3)
                if (s.amantaMonthIdx == 5 && s.sunriseTithi == 3) {
                    addOnce(
                        "hartalika_teej",
                        CalendarEvent(
                            id = "hartalika_teej_$year",
                            date = s.date,
                            title = BilingualText("Hartalika Teej", "हरतालिका तीज"),
                            subtitle = BilingualText("Bhadrapada Shukla Tritiya • Nirjala Vrat", "भाद्रपद शुक्ल तृतीया • निर्जला व्रत"),
                            category = EventCategory.SPECIAL_VRAT,
                            isVrat = true,
                            isMajorFestival = true,
                            vratDetail = VratKathaCatalog.specialVratDetails["hartalika_teej"]
                        )
                    )
                }

                // Anant Chaturdashi: Bhadrapada (5) Shukla Chaturdashi (14)
                if (s.amantaMonthIdx == 5 && s.sunriseTithi == 14) {
                    addOnce(
                        "anant_chaturdashi",
                        CalendarEvent(
                            id = "anant_chaturdashi_$year",
                            date = s.date,
                            title = BilingualText("Anant Chaturdashi", "अनंत चतुर्दशी"),
                            subtitle = BilingualText("Ganesh Visarjan & Anant Puja", "गणेश विसर्जन एवं अनंत भगवान पूजन"),
                            category = EventCategory.FESTIVAL,
                            isVrat = true,
                            isMajorFestival = true
                        )
                    )
                }

                // Jivitputrika Vrat: Ashwin Krishna Ashtami (23) (amanta Bhadrapada = 5, purnimanta Ashwin = 6)
                if (s.amantaMonthIdx == 5 && s.sunriseTithi == 23) {
                    addOnce(
                        "jivitputrika",
                        CalendarEvent(
                            id = "jivitputrika_$year",
                            date = s.date,
                            title = BilingualText("Jivitputrika Vrat (Jitiya)", "जीवित्पुत्रिका व्रत (जितिया)"),
                            subtitle = BilingualText("Ashwin Krishna Ashtami", "आश्विन कृष्ण अष्टमी"),
                            category = EventCategory.SPECIAL_VRAT,
                            isVrat = true,
                            isMajorFestival = false,
                            vratDetail = VratKathaCatalog.specialVratDetails["jivitputrika"]
                        )
                    )
                }

                // Sharad Navratri Begins: Ashwin (6) Shukla Pratipada (1)
                if (s.amantaMonthIdx == 6 && s.sunriseTithi == 1) {
                    addOnce(
                        "sharad_navratri",
                        CalendarEvent(
                            id = "sharad_navratri_$year",
                            date = s.date,
                            title = BilingualText("Sharad Navratri Begins (Ghatasthapana)", "शारदीय नवरात्रि प्रारंभ (घटस्थापना)"),
                            subtitle = BilingualText("Ashwin Shukla Pratipada", "आश्विन शुक्ल प्रतिपदा"),
                            category = EventCategory.FESTIVAL,
                            isVrat = true,
                            isMajorFestival = true
                        )
                    )
                }

                // Durga Ashtami (Maha Ashtami): Ashwin (6) Shukla Ashtami (8)
                if (s.amantaMonthIdx == 6 && s.sunriseTithi == 8) {
                    addOnce(
                        "durga_ashtami",
                        CalendarEvent(
                            id = "durga_ashtami_$year",
                            date = s.date,
                            title = BilingualText("Durga Ashtami (Maha Ashtami)", "दुर्गा अष्टमी (महाष्टमी)"),
                            subtitle = BilingualText("Sandhi Puja & Kanya Pujan", "संधि पूजा व कन्या पूजन"),
                            category = EventCategory.FESTIVAL,
                            isVrat = true,
                            isMajorFestival = true
                        )
                    )
                }

                // Maha Navami: Ashwin (6) Shukla Navami (9)
                if (s.amantaMonthIdx == 6 && s.sunriseTithi == 9) {
                    addOnce(
                        "maha_navami",
                        CalendarEvent(
                            id = "maha_navami_$year",
                            date = s.date,
                            title = BilingualText("Maha Navami (Durga Puja)", "महानवमी (दुर्गा पूजा)"),
                            subtitle = BilingualText("Havan & Navratri Parana", "नवरात्रि हवन व कन्या पूजन"),
                            category = EventCategory.FESTIVAL,
                            isVrat = false,
                            isMajorFestival = true
                        )
                    )
                }

                // Dussehra (Vijayadashami): Ashwin (6) Shukla Dashami (10)
                if (s.amantaMonthIdx == 6 && s.sunriseTithi == 10) {
                    addOnce(
                        "dussehra",
                        CalendarEvent(
                            id = "dussehra_$year",
                            date = s.date,
                            title = BilingualText("Dussehra (Vijayadashami)", "दशहरा (विजयादशमी)"),
                            subtitle = BilingualText("Victory of Dharma • Shami & Aparajita Puja", "असत्य पर सत्य की विजय • शमी पूजन"),
                            category = EventCategory.FESTIVAL,
                            isVrat = false,
                            isMajorFestival = true
                        )
                    )
                }

                // Chhath Puja: Kartika (7) Shukla Shashthi (6)
                if (s.amantaMonthIdx == 7 && s.sunriseTithi == 6) {
                    val sandhyaTime = PanchangCalculator.formatClockTime(s.sunsetH)
                    addOnce(
                        "chhath_puja",
                        CalendarEvent(
                            id = "chhath_puja_$year",
                            date = s.date,
                            title = BilingualText("Chhath Puja (Sandhya Arghya)", "छठ पूजा (संध्या अर्घ्य)"),
                            subtitle = BilingualText("Sunset Arghya: $sandhyaTime", "सूर्यास्त अर्घ्य समय: $sandhyaTime"),
                            category = EventCategory.SPECIAL_VRAT,
                            isVrat = true,
                            isMajorFestival = true,
                            muhuratTime = BilingualText(sandhyaTime, sandhyaTime),
                            vratDetail = VratKathaCatalog.specialVratDetails["chhath_puja"]
                        )
                    )
                }

                // Tulsi Vivah: Kartika (7) Shukla Dwadashi (12)
                if (s.amantaMonthIdx == 7 && s.sunriseTithi == 12) {
                    addOnce(
                        "tulsi_vivah",
                        CalendarEvent(
                            id = "tulsi_vivah_$year",
                            date = s.date,
                            title = BilingualText("Tulsi Vivah", "तुलसी विवाह"),
                            subtitle = BilingualText("Sacred wedding of Tulsi & Shaligram", "माँ तुलसी एवं शालिग्राम विवाह"),
                            category = EventCategory.FESTIVAL,
                            isVrat = false,
                            isMajorFestival = true
                        )
                    )
                }
            }
        }

        return events.sortedWith(compareBy<CalendarEvent> { it.date }.thenByDescending { it.isMajorFestival })
    }
}
