package com.example.panchang

object VratKathaCatalog {

    val ekadashiNamesByAmantaMonthAndPaksha: Map<Pair<Int, Boolean>, BilingualText> = mapOf(
        // Chaitra (0)
        (0 to true) to BilingualText("Kamada Ekadashi", "कामदा एकादशी"),
        (0 to false) to BilingualText("Papmochani Ekadashi", "पापमोचिनी एकादशी"),
        // Vaishakha (1)
        (1 to true) to BilingualText("Mohini Ekadashi", "मोहिनी एकादशी"),
        (1 to false) to BilingualText("Varuthini Ekadashi", "वरुथिनी एकादशी"),
        // Jyeshtha (2)
        (2 to true) to BilingualText("Nirjala Ekadashi", "निर्जला एकादशी"),
        (2 to false) to BilingualText("Apara Ekadashi", "अचला / अपरा एकादशी"),
        // Ashadha (3)
        (3 to true) to BilingualText("Devshayani Ekadashi", "देवशयनी एकादशी"),
        (3 to false) to BilingualText("Yogini Ekadashi", "योगिनी एकादशी"),
        // Shravana (4)
        (4 to true) to BilingualText("Shravana Putrada Ekadashi", "श्रावण पुत्रदा एकादशी"),
        (4 to false) to BilingualText("Kamika Ekadashi", "कामिका एकादशी"),
        // Bhadrapada (5)
        (5 to true) to BilingualText("Parsva (Parivartini) Ekadashi", "परिवर्तिनी एकादशी"),
        (5 to false) to BilingualText("Aja Ekadashi", "अजा एकादशी"),
        // Ashwin (6)
        (6 to true) to BilingualText("Papankusha Ekadashi", "पापांकुशा एकादशी"),
        (6 to false) to BilingualText("Indira Ekadashi", "इंदिरा एकादशी"),
        // Kartika (7)
        (7 to true) to BilingualText("Devuthani (Prabodhini) Ekadashi", "देवउठनी (प्रबोधिनी) एकादशी"),
        (7 to false) to BilingualText("Rama Ekadashi", "रमा एकादशी"),
        // Margashirsha (8)
        (8 to true) to BilingualText("Mokshada Ekadashi", "मोक्षदा एकादशी"),
        (8 to false) to BilingualText("Utpanna Ekadashi", "उत्पन्ना एकादशी"),
        // Pausha (9)
        (9 to true) to BilingualText("Pausha Putrada Ekadashi", "पौष पुत्रदा एकादशी"),
        (9 to false) to BilingualText("Saphala Ekadashi", "सफला एकादशी"),
        // Magha (10)
        (10 to true) to BilingualText("Jaya Ekadashi", "जया एकादशी"),
        (10 to false) to BilingualText("Shattila Ekadashi", "षट्तिला एकादशी"),
        // Phalguna (11)
        (11 to true) to BilingualText("Amalaki Ekadashi", "आमलकी एकादशी"),
        (11 to false) to BilingualText("Vijaya Ekadashi", "विजया एकादशी")
    )

    fun ekadashiName(amantaMonthIdx: Int, isShukla: Boolean, isAdhik: Boolean): BilingualText {
        if (isAdhik) {
            return if (isShukla) {
                BilingualText("Padmini Ekadashi (Adhik)", "पद्मिनी एकादशी (अधिक मास)")
            } else {
                BilingualText("Parama Ekadashi (Adhik)", "परमा एकादशी (अधिक मास)")
            }
        }
        return ekadashiNamesByAmantaMonthAndPaksha[amantaMonthIdx to isShukla]
            ?: BilingualText("Ekadashi Vrat", "एकादशी व्रत")
    }

    fun ekadashiDetail(name: BilingualText): VratDetail {
        val katha = specificEkadashiKatha(name.en)
        val isNirjala = name.en.contains("Nirjala", ignoreCase = true)
        val rules = if (isNirjala) {
            BilingualText(
                "Nirjala Ekadashi is observed without food or even water from sunrise on Ekadashi until sunrise on Dwadashi (Parana). Those unable for health reasons may take water or fruits as prescribed by tradition.",
                "निर्जला एकादशी पर सूर्योदय से अगले दिन द्वादशी को सूर्योदय के बाद पारण समय तक अन्न और जल का त्याग किया जाता है। अस्वस्थ या वृद्ध जन फल व जल ग्रहण कर सकते हैं।"
            )
        } else {
            BilingualText(
                "Abstain from all grains, rice, beans, and tamasic foods from Dashami evening through Ekadashi. Eat sattvic fruits/milk (Phalahar) if needed, chant Vishnu Sahasranama, stay awake in Harikirtan, and break the fast during Dwadashi Parana window.",
                "दशमी की संध्या से ही सात्विक नियम अपनाएँ। एकादशी के दिन चावल, गेहूँ व समस्त अन्न वर्जित हैं। फलाहार या निर्जल व्रत रखकर भगवान विष्णु की आराधना करें और द्वादशी के शुभ पारण समय में ही व्रत खोलें।"
            )
        }
        val vidhi = BilingualText(
            "1. Wake during Brahma Muhurat, bathe, and take Sankalpa before Lord Vishnu.\n2. Offer yellow flowers, Panchamrit, Tulsi leaves (plucked a day earlier), and sandalwood paste.\n3. Light a ghee diya, recite Vishnu Sahasranama or 'Om Namo Bhagavate Vasudevaya'.\n4. Perform Vishnu Aarti and donate grains/clothes to the needy before Parana.",
            "1. ब्रह्म मुहूर्त में स्नान कर भगवान श्रीहरि विष्णु के समक्ष व्रत का संकल्प लें।\n2. पीले पुष्प, पंचामृत, चंदन और एक दिन पूर्व तोड़े गए तुलसी दल अर्पित करें।\n3. घी का दीपक जलाकर विष्णु सहस्रनाम या 'ॐ नमो भगवते वासुदेवाय' मंत्र का जप करें।\n4. द्वादशी के दिन ब्राह्मण या जरूरतमंद को दान-दक्षिणा देकर शुभ पारण मुहूर्त में व्रत खोलें।"
        )
        return VratDetail(
            id = "ekadashi_${name.en.lowercase().replace(" ", "_")}",
            title = name,
            category = EventCategory.EKADASHI,
            fastingRules = rules,
            pujaVidhi = vidhi,
            vratKatha = katha
        )
    }

    private fun specificEkadashiKatha(enName: String): BilingualText = when {
        enName.contains("Nirjala") -> BilingualText(
            "Bhimasena, unable to control his hunger on all 24 Ekadashis, asked Maharishi Vyasa for a single fast equal to all. Vyasa instructed him to observe Jyeshtha Shukla Ekadashi without even a drop of water, earning the merit of all 24 Ekadashis—hence known as Bhimseni or Nirjala Ekadashi.",
            "पांडव पुत्र भीमसेन ने महर्षि वेदव्यास से पूछा कि वे वर्ष भर की सभी २४ एकादशियों का उपवास बिना भोजन के नहीं कर सकते, तब व्यास जी ने ज्येष्ठ शुक्ल एकादशी को बिना जल ग्रहण किए 'निर्जला एकादशी' करने का उपदेश दिया, जिससे वर्ष की सभी एकादशियों का पुण्य प्राप्त होता है।"
        )
        enName.contains("Devshayani") -> BilingualText(
            "Emperor Mandhata faced a severe three-year drought in his kingdom. Sage Angira advised him to observe Ashadha Shukla Ekadashi (Devshayani) with devotion. By its grace, rains returned and prosperity flourished. On this day, Lord Vishnu enters Yogic slumber (Chaturmas begins).",
            "राजा मान्धाता के राज्य में तीन वर्षों तक भयंकर अकाल पड़ा। महर्षि अंगिरा के उपदेश से राजा ने आषाढ़ शुक्ल देवशयनी एकादशी का व्रत किया, जिससे राज्य में सुख-समृद्धि व वर्षा पुनः लौट आई। इसी दिन से भगवान विष्णु चार माह की योगनिद्रा (चातुर्मास) में जाते हैं।"
        )
        enName.contains("Devuthani") -> BilingualText(
            "After four months of Chaturmas, Lord Vishnu awakens on Kartika Shukla Prabodhini (Devuthani) Ekadashi. Scriptures narrate how Goddess Lakshmi and the Devas awaken Shri Hari with Vedic hymns, followed by the sacred Tulsi Vivah, reopening all auspicious ceremonies like marriages.",
            "चातुर्मास की चार माह की योगनिद्रा के पश्चात कार्तिक शुक्ल प्रबोधिनी (देवउठनी) एकादशी को भगवान विष्णु जागते हैं। इस दिन शंख-घंटा ध्वनि से श्रीहरि का जागरण किया जाता है और तुलसी विवाह के साथ समस्त मांगलिक व विवाह कार्य पुनः प्रारंभ हो जाते हैं।"
        )
        enName.contains("Putrada") -> BilingualText(
            "King Suketuman of Bhadravati was childless and worried about ancestral offerings. Guided by sages on the banks of Manasarovar, he and Queen Shaibya observed Putrada Ekadashi with pure devotion, and were blessed with a virtuous son who brought glory to the dynasty.",
            "भद्रावती के राजा सुकेतुमान संतानहीन होने से अत्यंत दुखी थे। ऋषियों के मार्गदर्शन में उन्होंने रानी शैब्या सहित पुत्रदा एकादशी का विधिपूर्वक व्रत किया, जिसके पुण्य प्रभाव से उन्हें तेजस्वी और धर्मपरायण पुत्र रत्न की प्राप्ति हुई।"
        )
        enName.contains("Jaya") -> BilingualText(
            "Malyavan and Pushpavati, cursed in Indra's court to become pisachas in the Himalayas, unwittingly observed fasting and stayed awake through the cold night on Magha Shukla Jaya Ekadashi while chanting Hari's name. Freed from their curse, they regained celestial form.",
            "इंद्रलोक के गंधर्व माल्यवान और पुष्पवती शापवश हिमालय पर पिशाच योनि में कष्ट भोग रहे थे। माघ शुक्ल जया एकादशी के दिन अनजाने में ही उनसे उपवास और रात्रि जागरण हो गया, जिसके प्रभाव से वे शापमुक्त होकर पुनः दिव्य देह को प्राप्त हुए।"
        )
        enName.contains("Vijaya") -> BilingualText(
            "Before crossing the ocean to Lanka, Lord Rama consulted Sage Bakadalbhya, who advised observing Phalguna Krishna Vijaya Ekadashi by establishing a sacred Kalash on seven grains. Lord Rama performed this vrata and attained decisive victory over Ravana.",
            "लंका विजय से पूर्व भगवान श्रीराम ने मुनि बकदाल्भ्य के कहने पर फाल्गुन कृष्ण विजया एकादशी का व्रत सप्तधान्य पर कलश स्थापना कर किया था। इसी व्रत के प्रभाव से श्रीराम ने समुद्र पार कर लंका पर विजय प्राप्त की।"
        )
        enName.contains("Papmochani") -> BilingualText(
            "Sage Medhavi fell into delusion by the beauty of apsara Manjughosha, and both later suffered from a curse of deformity. On the advice of Sage Chyavana, they observed Chaitra Krishna Papmochani Ekadashi, washing away past transgressions and restoring spiritual radiance.",
            "मेधावी ऋषि और अप्सरा मंजुघोषा शाप से पीड़ित होकर च्यवन ऋषि की शरण में गए। च्यवन ऋषि के उपदेशानुसार चैत्र कृष्ण पापमोचिनी एकादशी का व्रत करने से दोनों के सभी पाप नष्ट हुए और वे पुनः अपने दिव्य तेज को प्राप्त हुए।"
        )
        enName.contains("Kamika") -> BilingualText(
            "Narada Muni learned from Lord Brahma the glory of Shravana Krishna Kamika Ekadashi. A repentant Kshatriya who sought atonement for an unintentional sin observed Kamika Ekadashi with a Tulsi leaf offering to Lord Shridhara and attained complete absolution.",
            "नारद जी के पूछने पर ब्रह्मा जी ने श्रावण कृष्ण कामिका एकादशी का माहात्म्य बताया। इस दिन श्रीधर भगवान विष्णु को तुलसी अर्पित करने व रात्रि दीपदान करने से अनजाने में हुए महापाप भी नष्ट हो जाते हैं और अश्वमेध यज्ञ के समान फल मिलता है।"
        )
        else -> BilingualText(
            "Narrated by Lord Krishna to Yudhishthira in the Padma Purana, this Ekadashi destroys obstacles and purifies mind and body. Observing fast with humility, offering Tulsi to Lord Vishnu, and feeding the needy during Dwadashi Parana grants peace, devotion, and spiritual upliftment.",
            "पद्म पुराण में भगवान श्रीकृष्ण ने महाराज युधिष्ठिर को इस एकादशी की महिमा सुनाई है। श्रद्धापूर्वक उपवास रखकर भगवान विष्णु को तुलसी दल अर्पित करने, रात्रि में हरि-भजन करने और द्वादशी को दान देकर पारण करने से समस्त पापों का क्षय होकर सुख-शांति प्राप्त होती है।"
        )
    }

    val pradoshDetail = VratDetail(
        id = "pradosh_vrat",
        title = BilingualText("Pradosh Vrat", "प्रदोष व्रत"),
        category = EventCategory.PRADOSH,
        fastingRules = BilingualText(
            "Observe a daytime fast and perform Lord Shiva & Goddess Parvati Puja during Pradosh Kaal (around sunset). Light meals or fruits are taken after evening Shiva Aarti.",
            "दिनभर सात्विक उपवास रखकर सूर्यास्त के समय (प्रदोष काल) में भगवान शिव और माता पार्वती का पूजन करें। संध्या आरती के पश्चात फलाहार ग्रहण किया जाता है।"
        ),
        pujaVidhi = BilingualText(
            "1. Bathe before sunset and prepare Panchamrit, Belpatra, Dhatura, and white flowers.\n2. Offer Abhishekam to Shivling while chanting 'Om Namah Shivaya'.\n3. Recite Shiva Chalisa and Pradosh Vrat Katha, then perform Kapoor Aarti.",
            "1. सूर्यास्त से पूर्व स्नान कर बेलपत्र, धतूरा, शमी पत्र, सफेद पुष्प व पंचामृत तैयार करें।\n2. प्रदोष काल में 'ॐ नमः शिवाय' मंत्र के साथ शिवलिंग का अभिषेक करें।\n3. प्रदोष व्रत कथा व शिव चालीसा का पाठ कर कर्पूर आरती करें।"
        ),
        vratKatha = BilingualText(
            "A devout Brahmin widow and her son faced poverty yet never missed Pradosh Vrat. One day her son found a wounded prince in the forest and sheltered him with kindness. Later, by Lord Shiva's grace through the Pradosh fast, the prince regained his kingdom and honored the widow's family.",
            "एक धर्मपरायण ब्राह्मणी और उसका पुत्र अत्यंत निर्धन होते हुए भी नियमपूर्वक प्रदोष व्रत करते थे। भगवान शिव की कृपा से उनके घर शरण पाए राजकुमार ने अपना खोया राज्य पुनः प्राप्त किया और उस ब्राह्मणी के परिवार का संपूर्ण दारिद्र्य दूर हो गया।"
        )
    )

    val sankashtiDetail = VratDetail(
        id = "sankashti_chaturthi",
        title = BilingualText("Sankashti Chaturthi", "संकष्टी चतुर्थी"),
        category = EventCategory.CHATURTHI,
        fastingRules = BilingualText(
            "Observe fast through the day praying to Lord Ganesha (Vighnaharta). The fast is concluded only after Moonrise (Chandrodaya) Arghya and Ganesh Puja.",
            "सारा दिन विघ्नहर्ता श्रीगणेश का स्मरण करते हुए उपवास रखें। रात्रि में चंद्रोदय होने पर चंद्रदेव को अर्घ्य देने और गणेश आरती के पश्चात व्रत का पारण किया जाता है।"
        ),
        pujaVidhi = BilingualText(
            "1. Offer Durva grass, red hibiscus flowers, sindoor, and Modak or til-laddoo to Lord Ganesha.\n2. Recite Sankatnashan Ganesh Stotra and Chaturthi Katha.\n3. Offer water/milk Arghya to the rising Moon before breaking the fast.",
            "1. भगवान गणेश को दूर्वा, लाल पुष्प, सिंदूर और मोदक या तिल के लड्डू अर्पित करें।\n2. संकटनाशन गणेश स्तोत्र व संकष्टी चतुर्थी व्रत कथा का पाठ करें।\n3. चंद्रोदय के समय चंद्रमा को जल से अर्घ्य देकर व्रत खोलें।"
        ),
        vratKatha = BilingualText(
            "During times of great adversity, deities and sages worshipped Lord Ganesha on Krishna Chaturthi until Moonrise. Pleased by their devotion, Ganesha removed all hurdles, establishing Sankashti Chaturthi as the remover of all obstacles.",
            "प्राचीन काल में देवताओं पर भारी संकट आने पर उन्होंने कृष्ण पक्ष की चतुर्थी को श्रीगणेश का व्रत व चंद्र अर्घ्य किया। प्रसन्न होकर श्रीगणेश ने उनके समस्त संकट हर लिए, तभी से यह व्रत संकष्टी चतुर्थी कहलाया।"
        )
    )

    val sakatChauthDetail = VratDetail(
        id = "sakat_chauth",
        title = BilingualText("Sakat Chauth (Tilkut Chauth)", "सकट चौथ (तिलकुट चौथ)"),
        category = EventCategory.CHATURTHI,
        fastingRules = BilingualText(
            "Mothers observe a Nirjala or Phalahar fast on Magha Krishna Chaturthi for the longevity, health, and protection of their children, breaking fast after Moon Arghya.",
            "माताएँ संतान की दीर्घायु, उत्तम स्वास्थ्य और संकटों से रक्षा हेतु माघ कृष्ण चतुर्थी को निर्जला या फलाहारी व्रत रखती हैं और चंद्रमा को अर्घ्य देकर पारण करती हैं।"
        ),
        pujaVidhi = BilingualText(
            "1. Prepare Tilkut (sesame-jaggery prasad) and form a symbolic mountain/bakra of sesame.\n2. Worship Lord Ganesha and Sakat Mata in the evening.\n3. Offer Arghya to the Moon with raw milk and water.",
            "1. काले या सफेद तिल और गुड़ से तिलकुट व तिल का पहाड़ बनाएँ।\n2. संध्या समय श्रीगणेश और सकट माता का पूजन कर कथा सुनें।\n3. चंद्रोदय होने पर दूध मिश्रित जल से चंद्रदेव को अर्घ्य दें।"
        ),
        vratKatha = BilingualText(
            "In a city lived two sisters-in-law; the poorer one faithfully worshipped Sakat Chauth with whatever sesame she earned. When a neighbor's child fell into peril, her sincere Sakat Chauth devotion saved him and transformed her home with prosperity.",
            "एक नगर में देवरानी-जेठानी रहती थीं। निर्धन देवरानी श्रद्धा से तिलकुट चौथ का व्रत करती थी। उसकी सच्ची भक्ति से सकट माता ने न केवल संकटग्रस्त बालक की रक्षा की बल्कि उसके घर में सुख-समृद्धि का वास कर दिया।"
        )
    )

    val vinayakiDetail = VratDetail(
        id = "vinayaki_chaturthi",
        title = BilingualText("Vinayaki Chaturthi", "विनायकी चतुर्थी"),
        category = EventCategory.CHATURTHI,
        fastingRules = BilingualText(
            "Observed on Shukla Paksha Chaturthi with daytime fasting and Madhyahna (noon) Ganesh Puja. Prasad of Modak is shared after Aarti.",
            "शुक्ल पक्ष की चतुर्थी को मध्याह्न काल में भगवान गणेश की पूजा और दिनभर सात्विक उपवास रखा जाता है।"
        ),
        pujaVidhi = BilingualText(
            "1. Bathe in the morning and meditate on Siddhivinayak Ganesha.\n2. At midday, offer 21 Durva blades, yellow/red flowers, and Modaks.\n3. Chant 'Om Gan Ganapataye Namah' 108 times.",
            "1. प्रातः स्नान कर सिद्धिविनायक गणेश जी का ध्यान करें।\n2. मध्याह्न में २१ दूर्वा दल, पुष्प और मोदक का भोग लगाएँ।\n3. 'ॐ गं गणपतये नमः' मंत्र का १०८ बार जप करें।"
        ),
        vratKatha = BilingualText(
            "When Goddess Parvati created Ganesha from turmeric and sandalwood and Lord Shiva granted him supremacy among all Ganas on Shukla Chaturthi, devotees began worshipping Vinayaka on every Shukla Chaturthi for wisdom and success.",
            "शुक्ल पक्ष की चतुर्थी को ही भगवान शिव ने श्रीगणेश को प्रथम पूज्य व गणाध्यक्ष पद प्रदान किया था। इस दिन श्रीगणेश की पूजा करने से बुद्धि, विद्या और कार्यों में सिद्धि प्राप्त होती है।"
        )
    )

    val purnimaDetail = VratDetail(
        id = "purnima_vrat",
        title = BilingualText("Satyanarayan Purnima Vrat", "सत्यनारायण पूर्णिमा व्रत"),
        category = EventCategory.PURNIMA_AMAVASYA,
        fastingRules = BilingualText(
            "Full Moon day is dedicated to Lord Satyanarayan (Vishnu), Goddess Lakshmi, and Chandra Dev. Fast until evening Satyanarayan Katha and Moon Arghya.",
            "पूर्णिमा तिथि भगवान सत्यनारायण, माता लक्ष्मी और चंद्रदेव को समर्पित है। सायंकाल सत्यनारायण कथा व चंद्रदर्शन के बाद प्रसाद ग्रहण करें।"
        ),
        pujaVidhi = BilingualText(
            "1. Bathe in sacred rivers or add Gangajal to bath water.\n2. Perform Satyanarayan Puja with Panchamrit and Atta/Suji Panjiri.\n3. Give charity (Daan) of grains, clothes, or sweets.",
            "1. प्रातः स्नान जल में गंगाजल मिलाकर स्नान करें।\n2. भगवान सत्यनारायण की कथा सुनें तथा पंचामृत व चूरमा/पंजीरी का भोग लगाएँ।\n3. पूर्णिमा पर अन्न, वस्त्र व दक्षिणा का दान अत्यंत पुण्यदायी होता है।"
        ),
        vratKatha = BilingualText(
            "Sage Suta narrated to Rishis in Naimisharanya how a poor Brahmin Shatananda, a woodcutter, and King Ulkamukha overcame hardship by observing Satyanarayan Vrat with truthfulness and sharing Panchamrit Prasad.",
            "नैमिषारण्य में सूत जी ने ऋषियों को बताया कि निर्धन ब्राह्मण शतानंद, लकड़हारे और राजा उल्कामुख ने सत्यनारायण व्रत व कथा के प्रभाव से सभी कष्टों से मुक्त होकर सुख व सद्गति प्राप्त की।"
        )
    )

    val amavasyaDetail = VratDetail(
        id = "amavasya_vrat",
        title = BilingualText("Amavasya Vrat & Pitru Tarpan", "अमावस्या व्रत एवं पितृ तर्पण"),
        category = EventCategory.PURNIMA_AMAVASYA,
        fastingRules = BilingualText(
            "New Moon day is sacred for remembering ancestors (Pitru Tarpan), taking holy dips, charity, and lighting a diya near a Peepal tree.",
            "अमावस्या तिथि पितरों के तर्पण, पवित्र स्नान, दान और पीपल वृक्ष के नीचे दीपदान के लिए अत्यंत शुभ मानी जाती है।"
        ),
        pujaVidhi = BilingualText(
            "1. Offer water with black sesame seeds (Til Tarpan) facing South for ancestors.\n2. Water a Peepal tree and light a mustard/sesame oil lamp at dusk.\n3. Feed cows, birds, or needy persons.",
            "1. दक्षिण दिशा की ओर मुख कर काले तिल व जल से पितरों का तर्पण करें।\n2. पीपल वृक्ष को जल अर्पित कर संध्या समय दीप जलाएँ।\n3. गौ, पक्षियों और जरूरतमंदों को अन्न दान करें।"
        ),
        vratKatha = BilingualText(
            "According to Garuda and Padma Puranas, on Amavasya the rays of the Moon reside in the Pitru Loka. Simple heartfelt Tarpan and charitable meals offered on Amavasya bring ancestral blessings and peace to the household.",
            "गरुड़ और पद्म पुराण के अनुसार अमावस्या के दिन चंद्रमा की किरणें पितृ लोक में वास करती हैं। इस दिन श्रद्धापूर्वक किया गया तर्पण व दान पितरों को तृप्त कर परिवार में सुख-शांति लाता है।"
        )
    )

    val weeklyVrats: List<VratDetail> = listOf(
        VratDetail(
            id = "somvar_vrat",
            title = BilingualText("Somvar Vrat (Monday)", "सोमवार व्रत (भगवान शिव)"),
            category = EventCategory.SPECIAL_VRAT,
            fastingRules = BilingualText(
                "Dedicated to Lord Shiva. Observe a single-meal or fruit/milk fast, wearing clean white or light attire, and avoid salt if following traditional Solah Somvar.",
                "भगवान शिव को समर्पित। दिनभर फलाहार या एक समय सात्विक भोजन (सोलह सोमवार में बिना नमक) कर शिव आराधना करें।"
            ),
            pujaVidhi = BilingualText(
                "Offer raw milk, Gangajal, Belpatra, and white flowers to Shivling. Recite Shiva Chalisa and Somvar Vrat Katha.",
                "शिवलिंग पर कच्चा दूध, गंगाजल, बेलपत्र व सफेद पुष्प चढ़ाएँ तथा शिव चालीसा व सोमवार व्रत कथा का पाठ करें।"
            ),
            vratKatha = BilingualText(
                "A wealthy merchant without an heir worshipped Lord Shiva every Monday. Moved by his devotion, Shiva and Parvati blessed him with a son, and through the son's unwavering Somvar devotion his trials turned into lasting fortune.",
                "एक धनी साहूकार ने संतान प्राप्ति हेतु प्रत्येक सोमवार का व्रत किया। शिव-पार्वती की कृपा से उसे तेजस्वी पुत्र प्राप्त हुआ और सोमवार व्रत के पुण्य से उसके जीवन के समस्त संकट दूर हुए।"
            )
        ),
        VratDetail(
            id = "mangalvar_vrat",
            title = BilingualText("Mangalvar Vrat (Tuesday)", "मंगलवार व्रत (श्री हनुमान)"),
            category = EventCategory.SPECIAL_VRAT,
            fastingRules = BilingualText(
                "Dedicated to Lord Hanuman and Mangala. Eat one unsalted sweet meal (like wheat churma/jaggery) in the evening; avoid anger and harsh speech.",
                "श्री हनुमान जी और मंगल देव को समर्पित। संध्या समय बिना नमक का मीठा भोजन (गुड़-चूरमा) ग्रहण करें व ब्रह्मचर्य-संयम का पालन करें।"
            ),
            pujaVidhi = BilingualText(
                "Offer jasmine oil with sindoor (Chola), red flowers, and Boondi/Besan laddoo to Hanumanji. Recite Hanuman Chalisa and Sundarkand.",
                "हनुमान जी को सिंदूर-चमेली का तेल, लाल पुष्प और बूंदी/बेसन के लड्डू अर्पित करें तथा हनुमान चालीसा व सुंदरकांड का पाठ करें।"
            ),
            vratKatha = BilingualText(
                "An elderly pious woman observed Tuesday fasts with complete faith in Hanumanji, who appeared in disguise to test and bless her household with fearlessness, courage, and prosperity.",
                "एक वृद्धा माता प्रत्येक मंगलवार हनुमान जी का निस्वार्थ व्रत करती थी। उसकी निष्ठा से प्रसन्न होकर स्वयं हनुमान जी ने उसके घर पधारकर उसे निर्भयता व सुख-समृद्धि का वरदान दिया।"
            )
        ),
        VratDetail(
            id = "shukravar_vrat",
            title = BilingualText("Shukravar Vrat (Friday)", "शुक्रवार व्रत (संतोषी माता / लक्ष्मी)"),
            category = EventCategory.SPECIAL_VRAT,
            fastingRules = BilingualText(
                "Dedicated to Goddess Mahalakshmi / Santoshi Mata. Observe daytime fast; in Santoshi Mata Vrat, sour foods are strictly avoided.",
                "माँ महालक्ष्मी व संतोषी माता को समर्पित। दिनभर व्रत रखकर संध्या पूजा के बाद सात्विक भोजन करें; संतोषी माता व्रत में खट्टी वस्तुएँ वर्जित हैं।"
            ),
            pujaVidhi = BilingualText(
                "Offer lotus or pink flowers, kheer/gur-chana prasad, and light a ghee lamp before Goddess Lakshmi / Santoshi Mata. Recite Shri Suktam.",
                "माता लक्ष्मी या संतोषी माता के समक्ष घी का दीपक जलाकर गुड़-चना या खीर का भोग लगाएँ तथा श्री सूक्त का पाठ करें।"
            ),
            vratKatha = BilingualText(
                "A devoted wife steadfastly observed 16 Fridays for Santoshi Mata while her husband sought livelihood afar. Through her pure faith, her husband returned prosperous and all family discord vanished.",
                "एक पतिव्रता स्त्री ने ससुराल के कष्टों के बीच पूर्ण निष्ठा से १६ शुक्रवार संतोषी माता का व्रत किया, जिसके प्रभाव से उसका परदेश गया पति धन-संपत्ति सहित लौटा और घर में सुख-शांति आ गई।"
            )
        ),
        VratDetail(
            id = "shanivar_vrat",
            title = BilingualText("Shanivar Vrat (Saturday)", "शनिवार व्रत (श्री शनि देव)"),
            category = EventCategory.SPECIAL_VRAT,
            fastingRules = BilingualText(
                "Dedicated to Shani Dev and Lord Hanuman. Eat simple evening meal of urad dal khichdi after lighting a sesame/mustard oil diya under a Peepal tree.",
                "भगवान शनिदेव को समर्पित। संध्या समय पीपल वृक्ष के नीचे सरसों/तिल के तेल का दीपक जलाकर काली उड़द की खिचड़ी का सेवन करें।"
            ),
            pujaVidhi = BilingualText(
                "Offer mustard oil, black sesame seeds, and blue flowers to Shani Dev; recite Dasharatha Shani Stotra and Hanuman Chalisa.",
                "शनिदेव को सरसों का तेल, काले तिल व नीले पुष्प अर्पित करें तथा दशरथ कृत शनि स्तोत्र व हनुमान चालीसा का पाठ करें।"
            ),
            vratKatha = BilingualText(
                "King Vikramaditya endured the trials of Shani's Sade Sati with patience and righteousness. Pleased by his humility, Shani Dev restored his kingdom and blessed all who practice justice and charity on Saturdays.",
                "महाराजा विक्रमादित्य ने शनि की साढ़ेसाती के कठिन समय को धैर्य और धर्म से सहन किया। उनके सत्यनिष्ठ आचरण से प्रसन्न होकर शनिदेव ने उन्हें पुनः राज्य व अखंड कीर्ति प्रदान की।"
            )
        )
    )

    val specialVratDetails: Map<String, VratDetail> = mapOf(
        "karwa_chauth" to VratDetail(
            id = "karwa_chauth",
            title = BilingualText("Karwa Chauth Vrat", "करवा चौथ व्रत"),
            category = EventCategory.SPECIAL_VRAT,
            fastingRules = BilingualText(
                "Married women observe a strict Nirjala fast from sunrise (after Sargi) until Moonrise. The fast is broken after viewing the Moon through a sieve and receiving water from one's spouse.",
                "सुहागिन स्त्रियाँ सूर्योदय से पूर्व सरगी ग्रहण कर दिनभर निर्जला व्रत रखती हैं। रात्रि में चंद्रमा को छलनी से देखकर अर्घ्य देने के बाद पति के हाथों जल पीकर व्रत खोलती हैं।"
            ),
            pujaVidhi = BilingualText(
                "1. Perform evening Karwa Mata (Gauri-Ganesh) Puja with decorated clay/brass Karwas.\n2. Pass the Puja thali seven times while listening to Karwa Chauth Katha.\n3. Offer Moon Arghya and seek elders' blessings.",
                "1. संध्या समय शिव-पार्वती, गणेश व कार्तिकेय के साथ करवे की पूजा करें।\n2. करवा चौथ की कथा सुनते हुए थाली घुमाएँ।\n3. चंद्रोदय पर चंद्रदेव को अर्घ्य देकर पति व बड़ों का आशीर्वाद लें।"
            ),
            vratKatha = BilingualText(
                "Queen Veeravati fainted during her first Karwa Chauth; tricked by her caring brothers with a false moon in a mirror, she broke her fast early, causing misfortune to her husband. Guided by Goddess Indrani, she observed Karwa Chauth faithfully again and restored her husband's life.",
                "वीरावती ने भाइयों के छल से नकली चंद्रमा देखकर व्रत खोल लिया जिससे उसके पति पर संकट आ गया। इंद्राणी माता के मार्गदर्शन में उसने पुनः विधिपूर्वक करवा चौथ का व्रत किया और अपने पति को पुनः जीवित प्राप्त किया।"
            )
        ),
        "vat_savitri" to VratDetail(
            id = "vat_savitri",
            title = BilingualText("Vat Savitri Vrat", "वट सावित्री व्रत"),
            category = EventCategory.SPECIAL_VRAT,
            fastingRules = BilingualText(
                "Observed on Jyeshtha Amavasya (or Purnima in some regions) by married women praying for their husband's longevity and family harmony.",
                "ज्येष्ठ अमावस्या को सुहागिन महिलाएँ अखंड सौभाग्य और पति की दीर्घायु के लिए वट वृक्ष की पूजा कर उपवास रखती हैं।"
            ),
            pujaVidhi = BilingualText(
                "1. Bathe and dress in traditional festive attire; carry soaked black gram, seasonal fruits, and raw cotton thread.\n2. Worship the Banyan (Vat) tree symbolizing Brahma, Vishnu, and Mahesh.\n3. Tie raw thread around the trunk 7 times while circumambulating and recite Savitri-Satyavan Katha.",
                "1. भीगे चने, मौसमी फल, रोली व कच्चा सूत लेकर वट वृक्ष के नीचे जाएँ।\n2. ब्रह्मा-विष्णु-महेश के प्रतीक वट वृक्ष की पूजा कर ७ परिक्रमा करते हुए सूत लपेटें।\n3. सावित्री-सत्यवान की कथा सुनकर दान-पुण्य करें।"
            ),
            vratKatha = BilingualText(
                "Princess Savitri married Satyavan knowing he had only one year to live. Through her unwavering Vat Savitri penance and wisdom in dialogue with Yamaraja, Lord of Death, she won back Satyavan's life, his father's lost eyesight, and their kingdom.",
                "राजकुमारी सावित्री ने अल्पायु सत्यवान से विवाह किया और तीन दिन के कठोर वट सावित्री व्रत व अपने पातिव्रत धर्म के बल पर यमराज से अपने पति के प्राण, ससुर की नेत्र ज्योति और खोया राज्य वापस प्राप्त किया।"
            )
        ),
        "hartalika_teej" to VratDetail(
            id = "hartalika_teej",
            title = BilingualText("Hartalika Teej Vrat", "हरतालिका तीज व्रत"),
            category = EventCategory.SPECIAL_VRAT,
            fastingRules = BilingualText(
                "Observed on Bhadrapada Shukla Tritiya as a strict Nirjala fast without food or water until next morning Parana after Shiv-Parvati Puja.",
                "भाद्रपद शुक्ल तृतीया को महिलाएँ दिन-रात का निर्जला व्रत रखती हैं और अगले दिन प्रातः पूजा के पश्चात पारण करती हैं।"
            ),
            pujaVidhi = BilingualText(
                "1. Craft clay idols of Lord Shiva, Goddess Parvati, and Ganesha.\n2. Offer Belpatra, Dhatura, Shami leaves, and Shringar items to Goddess Parvati.\n3. Stay awake at night singing devotional bhajans and reciting Hartalika Katha.",
                "1. काली मिट्टी से शिव, पार्वती और गणेश की प्रतिमाएँ बनाएँ।\n2. माता पार्वती को सुहाग सामग्री व शिव जी को बेलपत्र-शमी अर्पित करें।\n3. रात्रि जागरण कर भजन-कीर्तन व हरतालिका कथा सुनें।"
            ),
            vratKatha = BilingualText(
                "To avoid an unwanted marriage arranged by her father, Goddess Parvati was hidden in a forest by her friends ('Harat-Alika'), where she crafted a sand Shivling and fasted strictly on Bhadrapada Shukla Tritiya. Moved by her penance, Lord Shiva accepted her as his consort.",
                "माता पार्वती को उनकी सखियाँ पिता के घर से हरण कर वन में ले गईं (हरत-आलिका)। वहाँ उन्होंने बालू का शिवलिंग बनाकर निराहार तप किया, जिससे प्रसन्न होकर भगवान शिव ने उन्हें अर्धांगिनी के रूप में स्वीकार किया।"
            )
        ),
        "jivitputrika" to VratDetail(
            id = "jivitputrika",
            title = BilingualText("Jivitputrika Vrat (Jitiya)", "जीवित्पुत्रिका व्रत (जितिया)"),
            category = EventCategory.SPECIAL_VRAT,
            fastingRules = BilingualText(
                "Three-day observance (Nahay-Khay on Saptami, strict Nirjala fast on Ashwin Krishna Ashtami, Parana on Navami) by mothers for children's wellbeing.",
                "आश्विन कृष्ण अष्टमी को माताएँ संतान की रक्षा व दीर्घायु के लिए कठोर निर्जला उपवास रखती हैं (सप्तमी को नहाय-खाय तथा नवमी को पारण)।"
            ),
            pujaVidhi = BilingualText(
                "1. Worship Jimutavahana, the benevolent Gandharva king, and Goddess Kushmanda/Chil-Siyarin.\n2. Offer fresh fruits, flowers, and red-yellow sacred thread (Jitiya).\n3. Break the fast on Navami morning after Puja.",
                "1. जीमूतवाहन देव और चील-सियारिन का पूजन करें।\n2. फल, पुष्प व पवित्र जितिया धागा अर्पित करें।\n3. नवमी के प्रातः सूर्योदय के बाद पूजा कर पारण करें।"
            ),
            vratKatha = BilingualText(
                "King Jimutavahana selflessly offered himself to Garuda to save an old woman's only serpent son. Touched by his compassion, Garuda spared all snakes and revived those already fallen—celebrated as Jivitputrika.",
                "दयालु राजा जीमूतवाहन ने एक वृद्धा के इकलौते पुत्र की रक्षा हेतु स्वयं को गरुड़ के समक्ष समर्पित कर दिया। उनकी करुणा से प्रसन्न होकर गरुड़ ने सभी नागों को जीवनदान दिया, तभी से जितिया व्रत प्रचलित हुआ।"
            )
        ),
        "chhath_puja" to VratDetail(
            id = "chhath_puja",
            title = BilingualText("Chhath Puja (Surya Shashthi)", "छठ महापर्व (सूर्य षष्ठी)"),
            category = EventCategory.SPECIAL_VRAT,
            fastingRules = BilingualText(
                "Four-day festival of purity: Nahay-Khay (Chaturthi), Kharna (Panchami evening kheer-roti followed by 36-hour Nirjala fast), Sandhya Arghya (Shashthi sunset), and Usha Arghya (Saptami sunrise).",
                "चार दिवसीय महापर्व: नहाय-खाय, खरना, संध्या अर्घ्य (षष्ठी सूर्यास्त) और उषा अर्घ्य (सप्तमी सूर्योदय) के पश्चात ३६ घंटे के निर्जला व्रत का पारण होता है।"
            ),
            pujaVidhi = BilingualText(
                "1. Prepare bamboo Supa with Thekua, sugarcane, coconut, ginger, and seasonal fruits.\n2. Stand in sacred water at sunset and sunrise facing Lord Surya and Chhathi Maiya.\n3. Offer milk and water Arghya with devotional Chhath folk hymns.",
                "1. बांस के सूप में ठेकुआ, गन्ना, नारियल व मौसमी फल सजाएँ।\n2. पवित्र नदी या सरोवर में खड़े होकर अस्त होते व उगते सूर्यदेव को अर्घ्य दें।\n3. छठी मैया के गीत गाते हुए परिवार की सुख-समृद्धि की प्रार्थना करें।"
            ),
            vratKatha = BilingualText(
                "King Priyavrata and Queen Malini observed Surya Shashthi on the advice of Sage Kashyapa and were blessed with a radiant child revived by Chhathi Maiya (Devi Devasena). Since Vedic times, Chhath honors Surya Dev and Chhathi Maiya for life, health, and vitality.",
                "राजा प्रियव्रत और रानी मालिनी ने महर्षि कश्यप के उपदेश से सूर्य षष्ठी व्रत किया, तब छठी मैया (माँ षष्ठी) ने प्रकट होकर उनके मृत शिशु को पुनर्जीवित किया। तभी से संतान सुख व आरोग्य के लिए छठ महापर्व मनाया जाता है।"
            )
        )
    )
}
