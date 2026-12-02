package com.example.panchang

enum class EventCategory(val label: BilingualText) {
    FESTIVAL(BilingualText("Major Festival", "प्रमुख पर्व")),
    EKADASHI(BilingualText("Ekadashi Vrat", "एकादशी व्रत")),
    PRADOSH(BilingualText("Pradosh Vrat", "प्रदोष व्रत")),
    CHATURTHI(BilingualText("Chaturthi Vrat", "चतुर्थी व्रत")),
    PURNIMA_AMAVASYA(BilingualText("Purnima / Amavasya", "पूर्णिमा / अमावस्या")),
    SPECIAL_VRAT(BilingualText("Special Vrat", "विशेष व्रत"))
}

data class VratDetail(
    val id: String,
    val title: BilingualText,
    val category: EventCategory,
    val fastingRules: BilingualText,
    val pujaVidhi: BilingualText,
    val vratKatha: BilingualText
)

data class CalendarEvent(
    val id: String,
    val date: SanatanDate,
    val title: BilingualText,
    val subtitle: BilingualText,
    val category: EventCategory,
    val isVrat: Boolean,
    val isEkadashi: Boolean = false,
    val isMajorFestival: Boolean = false,
    val paranaTime: BilingualText? = null,
    val muhuratTime: BilingualText? = null,
    val vratDetail: VratDetail? = null
)

enum class MuhuratCategory(
    val title: BilingualText,
    val subtitle: BilingualText
) {
    VIVAH(
        BilingualText("Vivah Muhurat", "विवाह मुहूर्त"),
        BilingualText("Auspicious Marriage Dates", "शुभ विवाह तिथियाँ")
    ),
    GRIHA_PRAVESH(
        BilingualText("Griha Pravesh", "गृह प्रवेश मुहूर्त"),
        BilingualText("Housewarming Ceremony", "नवगृह प्रवेश शुभ तिथियाँ")
    ),
    VEHICLE(
        BilingualText("Vehicle Purchase", "वाहन क्रय मुहूर्त"),
        BilingualText("Car / Two-Wheeler Delivery", "नया वाहन खरीदने के शुभ योग")
    ),
    PROPERTY(
        BilingualText("Property Purchase", "संपत्ति / भूमि क्रय"),
        BilingualText("Land, Home & Registration", "भूमि व भवन रजिस्ट्री मुहूर्त")
    ),
    NAAMKARAN(
        BilingualText("Naamkaran", "नामकरण संस्कार"),
        BilingualText("Baby Naming Ceremony", "शिशु नामकरण शुभ तिथियाँ")
    ),
    MUNDAN(
        BilingualText("Mundan Sanskar", "मुंडन संस्कार"),
        BilingualText("First Haircut Ceremony", "चूड़ाकर्म / मुंडन मुहूर्त")
    ),
    ANNAPRASHAN(
        BilingualText("Annaprashan", "अन्नप्राशन संस्कार"),
        BilingualText("Baby's First Solid Meal", "शिशु को प्रथम अन्न ग्रहण मुहूर्त")
    ),
    BUSINESS(
        BilingualText("Business Opening", "व्यापार / दुकान शुभारंभ"),
        BilingualText("Shop, Office & Startup Launch", "नए प्रतिष्ठान शुभारंभ मुहूर्त")
    )
}

data class MuhuratEntry(
    val date: SanatanDate,
    val category: MuhuratCategory,
    val nakshatra: BilingualText,
    val tithi: BilingualText,
    val vaar: BilingualText,
    val auspiciousWindow: String,
    val reason: BilingualText
)
