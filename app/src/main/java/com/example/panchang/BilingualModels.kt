package com.example.panchang

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    HINDI("hi")
}

enum class CalendarSystem {
    PURNIMANTA, // North Indian (month ends on Purnima)
    AMANTA      // South & West Indian (month ends on Amavasya)
}

enum class PanchangTradition {
    SMARTA,    // Standard Sunrise-Tithi rule
    VAISHNAVA  // Strict Dashami-viddha avoidance for Ekadashi
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class BilingualText(
    val en: String,
    val hi: String
) {
    fun get(language: AppLanguage): String = if (language == AppLanguage.HINDI) hi else en
}

data class CityLocation(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val stateEn: String,
    val stateHi: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneOffsetHours: Double = 5.5,
    val timeZoneId: String = "Asia/Kolkata"
) {
    fun displayName(language: AppLanguage): String =
        if (language == AppLanguage.HINDI) "$nameHi ($stateHi)" else "$nameEn, $stateEn"

    fun shortName(language: AppLanguage): String =
        if (language == AppLanguage.HINDI) nameHi else nameEn
}

object IndianCities {
    val defaultCity = CityLocation(
        id = "delhi",
        nameEn = "New Delhi",
        nameHi = "नई दिल्ली",
        stateEn = "Delhi",
        stateHi = "दिल्ली",
        latitude = 28.6139,
        longitude = 77.2090
    )

    val all: List<CityLocation> = listOf(
        defaultCity,
        CityLocation("varanasi", "Varanasi (Kashi)", "वाराणसी (काशी)", "Uttar Pradesh", "उत्तर प्रदेश", 25.3176, 82.9739),
        CityLocation("ayodhya", "Ayodhya", "अयोध्या", "Uttar Pradesh", "उत्तर प्रदेश", 26.7922, 82.1998),
        CityLocation("ujjain", "Ujjain", "उज्जैन", "Madhya Pradesh", "मध्य प्रदेश", 23.1765, 75.7885),
        CityLocation("prayagraj", "Prayagraj", "प्रयागराज", "Uttar Pradesh", "उत्तर प्रदेश", 25.4358, 81.8463),
        CityLocation("haridwar", "Haridwar", "हरिद्वार", "Uttarakhand", "उत्तराखंड", 29.9457, 78.1642),
        CityLocation("mathura", "Mathura", "मथुरा", "Uttar Pradesh", "उत्तर प्रदेश", 27.4924, 77.6737),
        CityLocation("mumbai", "Mumbai", "मुंबई", "Maharashtra", "महाराष्ट्र", 19.0760, 72.8777),
        CityLocation("jaipur", "Jaipur", "जयपुर", "Rajasthan", "राजस्थान", 26.9124, 75.7873),
        CityLocation("lucknow", "Lucknow", "लखनऊ", "Uttar Pradesh", "उत्तर प्रदेश", 26.8467, 80.9462),
        CityLocation("patna", "Patna", "पटना", "Bihar", "बिहार", 25.5941, 85.1376),
        CityLocation("kolkata", "Kolkata", "कोलकाता", "West Bengal", "पश्चिम बंगाल", 22.5726, 88.3639),
        CityLocation("bengaluru", "Bengaluru", "बेंगलुरु", "Karnataka", "कर्नाटक", 12.9716, 77.5946),
        CityLocation("chennai", "Chennai", "चेन्नई", "Tamil Nadu", "तमिलनाडु", 13.0827, 80.2707),
        CityLocation("hyderabad", "Hyderabad", "हैदराबाद", "Telangana", "तेलंगाना", 17.3850, 78.4867),
        CityLocation("tirupati", "Tirupati", "तिरुपति", "Andhra Pradesh", "आंध्र प्रदेश", 13.6288, 79.4192),
        CityLocation("ahmedabad", "Ahmedabad", "अहमदाबाद", "Gujarat", "गुजरात", 23.0225, 72.5714),
        CityLocation("pune", "Pune", "पुणे", "Maharashtra", "महाराष्ट्र", 18.5204, 73.8567),
        CityLocation("bhopal", "Bhopal", "भोपाल", "Madhya Pradesh", "मध्य प्रदेश", 23.2599, 77.4126),
        CityLocation("indore", "Indore", "इंदौर", "Madhya Pradesh", "मध्य प्रदेश", 22.7196, 75.8577),
        CityLocation("puri", "Puri", "पुरी", "Odisha", "ओडिशा", 19.8135, 85.8312),
        CityLocation("bhubaneswar", "Bhubaneswar", "भुवनेश्वर", "Odisha", "ओडिशा", 20.2961, 85.8245),
        CityLocation("amritsar", "Amritsar", "अमृतसर", "Punjab", "पंजाब", 31.6340, 74.8723),
        CityLocation("chandigarh", "Chandigarh", "चंडीगढ़", "Chandigarh", "चंडीगढ़", 30.7333, 76.7794),
        CityLocation("guwahati", "Guwahati", "गुवाहाटी", "Assam", "असम", 26.1445, 91.7362),
        CityLocation("nagpur", "Nagpur", "नागपुर", "Maharashtra", "महाराष्ट्र", 21.1458, 79.0882),
        CityLocation("ranchi", "Ranchi", "रांची", "Jharkhand", "झारखंड", 23.3441, 85.3096),
        CityLocation("raipur", "Raipur", "रायपुर", "Chhattisgarh", "छत्तीसगढ़", 21.2514, 81.6296),
        CityLocation("dehradun", "Dehradun", "देहरादून", "Uttarakhand", "उत्तराखंड", 30.3165, 78.0322),
        CityLocation("jammu", "Jammu", "जम्मू", "Jammu & Kashmir", "जम्मू और कश्मीर", 32.7266, 74.8570),
        CityLocation("thiruvananthapuram", "Thiruvananthapuram", "तिरुवनंतपुरम", "Kerala", "केरल", 8.5241, 76.9366),
        CityLocation("surat", "Surat", "सूरत", "Gujarat", "गुजरात", 21.1702, 72.8311)
    )

    fun findById(id: String): CityLocation = all.find { it.id == id } ?: defaultCity
}
