package com.example.panchang

object PanchangNames {

    val vaars: List<BilingualText> = listOf(
        BilingualText("Sunday (Ravivar)", "रविवार"),
        BilingualText("Monday (Somvar)", "सोमवार"),
        BilingualText("Tuesday (Mangalvar)", "मंगलवार"),
        BilingualText("Wednesday (Budhvar)", "बुधवार"),
        BilingualText("Thursday (Guruvar)", "गुरुवार"),
        BilingualText("Friday (Shukravar)", "शुक्रवार"),
        BilingualText("Saturday (Shanivar)", "शनिवार")
    )

    val vaarsShort: List<BilingualText> = listOf(
        BilingualText("Sun", "रवि"),
        BilingualText("Mon", "सोम"),
        BilingualText("Tue", "मंगल"),
        BilingualText("Wed", "बुध"),
        BilingualText("Thu", "गुरु"),
        BilingualText("Fri", "शुक्र"),
        BilingualText("Sat", "शनि")
    )

    val gregorianMonths: List<BilingualText> = listOf(
        BilingualText("January", "जनवरी"),
        BilingualText("February", "फ़रवरी"),
        BilingualText("March", "मार्च"),
        BilingualText("April", "अप्रैल"),
        BilingualText("May", "मई"),
        BilingualText("June", "जून"),
        BilingualText("July", "जुलाई"),
        BilingualText("August", "अगस्त"),
        BilingualText("September", "सितम्बर"),
        BilingualText("October", "अक्टूबर"),
        BilingualText("November", "नवम्बर"),
        BilingualText("December", "दिसम्बर")
    )

    val hinduMonths: List<BilingualText> = listOf(
        BilingualText("Chaitra", "चैत्र"),
        BilingualText("Vaishakha", "वैशाख"),
        BilingualText("Jyeshtha", "ज्येष्ठ"),
        BilingualText("Ashadha", "आषाढ़"),
        BilingualText("Shravana", "श्रावण"),
        BilingualText("Bhadrapada", "भाद्रपद"),
        BilingualText("Ashwin", "अश्विन"),
        BilingualText("Kartika", "कार्तिक"),
        BilingualText("Margashirsha", "मार्गशीर्ष"),
        BilingualText("Pausha", "पौष"),
        BilingualText("Magha", "माघ"),
        BilingualText("Phalguna", "फाल्गुन")
    )

    // 1..15 Shukla, 16..29 Krishna, 30 Amavasya
    private val tithiBaseNames: List<BilingualText> = listOf(
        BilingualText("Pratipada", "प्रतिपदा"),
        BilingualText("Dwitiya", "द्वितीया"),
        BilingualText("Tritiya", "तृतीया"),
        BilingualText("Chaturthi", "चतुर्थी"),
        BilingualText("Panchami", "पञ्चमी"),
        BilingualText("Shashthi", "षष्ठी"),
        BilingualText("Saptami", "सप्तमी"),
        BilingualText("Ashtami", "अष्टमी"),
        BilingualText("Navami", "नवमी"),
        BilingualText("Dashami", "दशमी"),
        BilingualText("Ekadashi", "एकादशी"),
        BilingualText("Dwadashi", "द्वादशी"),
        BilingualText("Trayodashi", "त्रयोदशी"),
        BilingualText("Chaturdashi", "चतुर्दशी")
    )

    fun tithiName(tithiNumber1To30: Int): BilingualText = when (tithiNumber1To30) {
        15 -> BilingualText("Purnima", "पूर्णिमा")
        30 -> BilingualText("Amavasya", "अमावस्या")
        in 1..14 -> tithiBaseNames[tithiNumber1To30 - 1]
        in 16..29 -> tithiBaseNames[tithiNumber1To30 - 16]
        else -> BilingualText("Pratipada", "प्रतिपदा")
    }

    val shuklaPaksha = BilingualText("Shukla Paksha", "शुक्ल पक्ष")
    val krishnaPaksha = BilingualText("Krishna Paksha", "कृष्ण पक्ष")

    val nakshatras: List<BilingualText> = listOf(
        BilingualText("Ashwini", "अश्विनी"),
        BilingualText("Bharani", "भरणी"),
        BilingualText("Krittika", "कृत्तिका"),
        BilingualText("Rohini", "रोहिणी"),
        BilingualText("Mrigashira", "मृगशिरा"),
        BilingualText("Ardra", "आर्द्रा"),
        BilingualText("Punarvasu", "पुनर्वसु"),
        BilingualText("Pushya", "पुष्य"),
        BilingualText("Ashlesha", "आश्लेषा"),
        BilingualText("Magha", "मघा"),
        BilingualText("Purva Phalguni", "पूर्वा फाल्गुनी"),
        BilingualText("Uttara Phalguni", "उत्तरा फाल्गुनी"),
        BilingualText("Hasta", "हस्त"),
        BilingualText("Chitra", "चित्रा"),
        BilingualText("Swati", "स्वाति"),
        BilingualText("Vishakha", "विशाखा"),
        BilingualText("Anuradha", "अनुराधा"),
        BilingualText("Jyeshtha", "ज्येष्ठा"),
        BilingualText("Mula", "मूल"),
        BilingualText("Purva Ashadha", "पूर्वाषाढ़ा"),
        BilingualText("Uttara Ashadha", "उत्तराषाढ़ा"),
        BilingualText("Shravana", "श्रवण"),
        BilingualText("Dhanishta", "धनिष्ठा"),
        BilingualText("Shatabhisha", "शतभिषा"),
        BilingualText("Purva Bhadrapada", "पूर्व भाद्रपद"),
        BilingualText("Uttara Bhadrapada", "उत्तर भाद्रपद"),
        BilingualText("Revati", "रेवती")
    )

    val yogas: List<BilingualText> = listOf(
        BilingualText("Vishkambha", "विष्कम्भ"),
        BilingualText("Priti", "प्रीति"),
        BilingualText("Ayushman", "आयुष्मान"),
        BilingualText("Saubhagya", "सौभाग्य"),
        BilingualText("Shobhana", "शोभन"),
        BilingualText("Atiganda", "अतिगण्ड"),
        BilingualText("Sukarma", "सुकर्मा"),
        BilingualText("Dhriti", "धृति"),
        BilingualText("Shula", "शूल"),
        BilingualText("Ganda", "गण्ड"),
        BilingualText("Vriddhi", "वृद्धि"),
        BilingualText("Dhruva", "ध्रुव"),
        BilingualText("Vyaghata", "व्याघात"),
        BilingualText("Harshana", "हर्षण"),
        BilingualText("Vajra", "वज्र"),
        BilingualText("Siddhi", "सिद्धि"),
        BilingualText("Vyatipata", "व्यतीपात"),
        BilingualText("Variyan", "वरीयान्"),
        BilingualText("Parigha", "परिघ"),
        BilingualText("Shiva", "शिव"),
        BilingualText("Siddha", "सिद्ध"),
        BilingualText("Sadhya", "साध्य"),
        BilingualText("Shubha", "शुभ"),
        BilingualText("Shukla", "शुक्ल"),
        BilingualText("Brahma", "ब्रह्म"),
        BilingualText("Indra", "इन्द्र"),
        BilingualText("Vaidhriti", "वैधृति")
    )

    // 60 half-tithis (0..59) -> 11 Karana names
    private val movableKaranas = listOf(
        BilingualText("Bava", "बव"),
        BilingualText("Balava", "बालव"),
        BilingualText("Kaulava", "कौलव"),
        BilingualText("Taitila", "तैतिल"),
        BilingualText("Garaja", "गर"),
        BilingualText("Vanija", "वणिज"),
        BilingualText("Vishti (Bhadra)", "विष्टि (भद्रा)")
    )

    fun karanaName(halfTithiIndex0To59: Int): BilingualText = when (halfTithiIndex0To59) {
        0 -> BilingualText("Kimstughna", "किंस्तुघ्न")
        57 -> BilingualText("Shakuni", "शकुनि")
        58 -> BilingualText("Chatushpada", "चतुष्पाद")
        59 -> BilingualText("Naga", "नाग")
        else -> movableKaranas[(halfTithiIndex0To59 - 1) % 7]
    }

    val rashis: List<BilingualText> = listOf(
        BilingualText("Mesha (Aries)", "मेष"),
        BilingualText("Vrishabha (Taurus)", "वृषभ"),
        BilingualText("Mithuna (Gemini)", "मिथुन"),
        BilingualText("Karka (Cancer)", "कर्क"),
        BilingualText("Simha (Leo)", "सिंह"),
        BilingualText("Kanya (Virgo)", "कन्या"),
        BilingualText("Tula (Libra)", "तुला"),
        BilingualText("Vrishchika (Scorpio)", "वृश्चिक"),
        BilingualText("Dhanu (Sagittarius)", "धनु"),
        BilingualText("Makara (Capricorn)", "मकर"),
        BilingualText("Kumbha (Aquarius)", "कुम्भ"),
        BilingualText("Meena (Pisces)", "मीन")
    )
}
