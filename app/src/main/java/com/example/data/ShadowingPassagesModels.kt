package com.example.data

enum class ShadowingCategory(val label: String, val koreanLabel: String) {
    ALL("All", "전체"),
    COUNTRIES("Countries", "세계 나라"),
    INTRODUCTIONS("Introductions", "자기소개"),
    WORKPLACE("Workplace", "직장·EPS"),
    DAILY_LIFE("Daily Life", "일상"),
    FOOD("Food", "음식"),
    TRAVEL("Travel", "여행"),
    SHOPPING("Shopping", "쇼핑"),
    HEALTH("Health", "건강·병원"),
    WEATHER("Weather", "날씨·계절"),
    CULTURE("Culture", "문화·예절"),
    HOBBIES("Hobbies", "취미"),
    GOALS("Goals", "목표·꿈")
}

data class ShadowingPassage(
    val id: String,
    val number: Int,
    val category: ShadowingCategory,
    val title: String,
    val countryTag: String? = null,
    val difficulty: String,
    val korean: String,
    val english: String,
    val nepali: String
) {
    val sentences: List<String>
        get() = korean
            .split(Regex("(?<=[.?!])\\s+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
}

data class CountryProfile(
    val code: String,
    val ko: String,
    val en: String,
    val ne: String,
    val capitalKo: String,
    val capitalEn: String,
    val capitalNe: String,
    val landmarkKo: String,
    val landmarkEn: String,
    val landmarkNe: String,
    val foodKo: String,
    val foodEn: String,
    val foodNe: String,
    val climateKo: String,
    val climateEn: String,
    val climateNe: String,
    val cultureKo: String,
    val cultureEn: String,
    val cultureNe: String
)

/**
 * Korean postpositional particle helpers based on Hangul final consonant (batchim).
 */
internal object KoreanParticles {
    fun hasBatchim(word: String): Boolean {
        val last = word.trim().lastOrNull { it in '\uAC00'..'\uD7A3' } ?: return false
        return (last - '\uAC00') % 28 != 0
    }

    fun hasRieulBatchim(word: String): Boolean {
        val last = word.trim().lastOrNull { it in '\uAC00'..'\uD7A3' } ?: return false
        return (last - '\uAC00') % 28 == 8
    }

    fun eunNeun(word: String): String = "$word${if (hasBatchim(word)) "은" else "는"}"
    fun iGa(word: String): String = "$word${if (hasBatchim(word)) "이" else "가"}"
    fun eulReul(word: String): String = "$word${if (hasBatchim(word)) "을" else "를"}"
    fun waGwa(word: String): String = "$word${if (hasBatchim(word)) "과" else "와"}"
    fun euro(word: String): String = "$word${if (!hasBatchim(word) || hasRieulBatchim(word)) "로" else "으로"}"
    fun iran(word: String): String = "$word${if (hasBatchim(word)) "이라는" else "라는"}"
    fun ieyo(word: String): String = "$word${if (hasBatchim(word)) "이에요" else "예요"}"
    fun imnida(word: String): String = "${word}입니다"
}

internal object ShadowingCountriesData {
    val countries: List<CountryProfile> = listOf(
        CountryProfile("KR", "한국", "South Korea", "दक्षिण कोरिया", "서울", "Seoul", "सियोल", "경복궁", "Gyeongbokgung Palace", "ग्योङबोकगुङ दरबार", "김치찌개", "kimchi jjigae", "किम्ची चिगे", "사계절이 뚜렷한 날씨", "four distinct seasons", "चार स्पष्ट ऋतुहरू", "정과 예절을 소중히 여기는 문화", "culture that values warmth and etiquette", "आत्मीयता र शिष्टाचारलाई महत्व दिने संस्कृति"),
        CountryProfile("NP", "네팔", "Nepal", "नेपाल", "카트만두", "Kathmandu", "काठमाडौं", "에베레스트산", "Mount Everest", "सगरमाथा", "달밧", "dal bhat", "दाल भात", "맑은 히말라야 산바람", "crisp Himalayan mountain air", "सफा हिमाली हावा", "손님을 따뜻하게 맞이하는 나마스테 문화", "warm Namaste hospitality", "अतिथिलाई न्यानो स्वागत गर्ने नमस्ते संस्कृति"),
        CountryProfile("JP", "일본", "Japan", "जापान", "도쿄", "Tokyo", "टोकियो", "후지산", "Mount Fuji", "माउन्ट फुजी", "초밥", "sushi", "सुशी", "봄에 벚꽃이 아름다운 온화한 기후", "mild climate with spring cherry blossoms", "वसन्तमा चेरी फुल्ने समशीतोष्ण हावापानी", "질서와 배려를 지키는 생활 문화", "culture of order and consideration", "अनुशासन र सम्मानको संस्कृति"),
        CountryProfile("US", "미국", "United States", "अमेरिका", "워싱턴 D.C.", "Washington, D.C.", "वाशिङ्टन डी.सी.", "자유의 여신상", "the Statue of Liberty", "स्ट्याच्यु अफ लिबर्टी", "햄버거", "hamburgers", "ह्यामबर्गर", "지역마다 매우 다양한 기후", "widely varied regional climates", "क्षेत्रअनुसार फरक हावापानी", "자유롭고 다양한 사람들이 어우러진 문화", "diverse and open culture", "विविधतापूर्ण र खुला संस्कृति"),
        CountryProfile("VN", "베트남", "Vietnam", "भियतनाम", "하노이", "Hanoi", "हनोई", "하롱베이", "Ha Long Bay", "हा लोङ बे", "쌀국수", "pho", "फो नुडल्स", "따뜻하고 활기찬 열대 기후", "warm, vibrant tropical climate", "न्यानो र उष्णकटिबंधीय हावापानी", "길거리 카페에서 이야기를 나누는 문화", "lively street-cafe culture", "सडकछेउको क्याफेमा गफिने संस्कृति"),
        CountryProfile("PH", "필리핀", "Philippines", "फिलिपिन्स", "마닐라", "Manila", "मनिला", "보라카이 해변", "Boracay Beach", "बोराकाई समुद्रतट", "아도보", "adobo", "अडोबो", "일 년 내내 따뜻한 바다 날씨", "warm coastal weather year-round", "वर्षभरि न्यानो तटीय मौसम", "노래와 가족 모임을 사랑하는 문화", "culture that loves music and family gatherings", "संगीत र पारिवारिक जमघट मन पराउने संस्कृति"),
        CountryProfile("ID", "인도네시아", "Indonesia", "इन्डोनेसिया", "자카르타", "Jakarta", "जकार्ता", "발리섬", "Bali Island", "बाली टापु", "나시고렝", "nasi goreng", "नासी गोरेङ", "푸른 숲이 우거진 열대 날씨", "lush tropical weather", "हरियालीयुक्त उष्णकटिबंधीय मौसम", "수많은 섬의 전통을 함께 지키는 문화", "culture uniting thousands of islands", "हजारौं टापुहरूको परम्परा जोड्ने संस्कृति"),
        CountryProfile("TH", "태국", "Thailand", "थाइल्यान्ड", "방콕", "Bangkok", "बैंकक", "왕궁 사원", "the Grand Palace", "ग्र्यान्ड प्यालेस", "팟타이", "pad thai", "पाड थाई", "햇빛이 강한 더운 날씨", "bright, warm tropical weather", "घामिलो र तातो मौसम", "미소로 인사하는 친절한 문화", "friendly culture known as the Land of Smiles", "मुस्कानले स्वागत गर्ने मिलनसार संस्कृति"),
        CountryProfile("IN", "인도", "India", "भारत", "뉴델리", "New Delhi", "नयाँ दिल्ली", "타지마할", "the Taj Mahal", "ताजमहल", "카레와 난", "curry and naan", "करी र नान", "계절마다 몬순과 햇빛이 바뀌는 기후", "climate shifting between monsoon and sunshine", "मनसुन र घाम बदलिने हावापानी", "화려한 축제와 깊은 가족 유대 문화", "culture of colorful festivals and strong family ties", "रङ्गीन चाडपर्व र बलियो पारिवारिक संस्कृति"),
        CountryProfile("KH", "캄보디아", "Cambodia", "कम्बोडिया", "프놈펜", "Phnom Penh", "नोम पेन्ह", "앙코르와트", "Angkor Wat", "अङ्कोर वाट", "아목", "amok", "अमोक", "따뜻하고 평화로운 열대 기후", "warm and peaceful tropical climate", "न्यानो र शान्त मौसम", "오랜 역사와 미소를 간직한 문화", "heritage-rich and smiling culture", "प्राचीन इतिहास र मुस्कानको संस्कृति"),
        CountryProfile("MM", "미얀마", "Myanmar", "म्यानमार", "네피도", "Naypyidaw", "नेपिडो", "슈웨다곤 파고다", "Shwedagon Pagoda", "श्वेडागोन पगोडा", "모힝가", "mohinga", "मोहिङ्गा", "부드러운 바람이 부는 열대 기후", "gentle tropical climate", "हल्का हावा चल्ने मौसम", "불교 전통과 나눔을 중시하는 문화", "culture rooted in generosity and tradition", "दान र बौद्ध परम्परामा आधारित संस्कृति"),
        CountryProfile("UZ", "우즈베키스탄", "Uzbekistan", "उज्बेकिस्तान", "타슈켄트", "Tashkent", "तास्केन्त", "레기스탄 광장", "Registan Square", "रेगिस्तान चोक", "플로브", "plov", "प्लोभ", "건조하고 맑은 대륙성 기후", "dry and sunny continental climate", "सुक्खा र सफा महादेशीय हावापानी", "실크로드의 후손다운 후한 손님 대접 문화", "generous Silk Road hospitality", "सिल्क रोडको न्यानो आतिथ्य संस्कृति"),
        CountryProfile("LK", "스리랑카", "Sri Lanka", "श्रीलंका", "콜롬보", "Colombo", "कोलम्बो", "시기리야 바위 요새", "Sigiriya Rock Fortress", "सिगिरिया चट्टान किल्ला", "라이스 앤 커리", "rice and curry", "भात र करी", "푸른 차밭과 시원한 해풍", "lush tea hills and fresh ocean breeze", "हरियाली चियाबारी र समुद्री हावा", "홍차를 나누며 쉬는 여유로운 문화", "relaxed culture centered around tea", "चिया बाँड्दै रमाउने शान्त संस्कृति"),
        CountryProfile("BD", "방글라데시", "Bangladesh", "बंगलादेश", "다카", "Dhaka", "ढाका", "순다르반스 맹그로브 숲", "the Sundarbans mangrove forest", "सुन्दरवन", "비리야니", "biryani", "बिरयानी", "강과 초록빛 들판이 어우러진 날씨", "river-filled green monsoon climate", "नदी र हरियो फाँटको मौसम", "시와 음악을 아끼는 따뜻한 공동체 문화", "community culture that cherishes poetry and song", "कविता र संगीत मन पराउने संस्कृति"),
        CountryProfile("MN", "몽골", "Mongolia", "मंगोलिया", "울란바토르", "Ulaanbaatar", "उलानबटोर", "테를지 국립공원", "Terelj National Park", "तेरेल्ज राष्ट्रिय निकुञ्ज", "허르헉", "khorkhog", "खोर्खोग", "넓은 초원과 시원한 밤하늘", "vast steppes and crisp starry skies", "फराकिलो घाँसेमैदान र चिसो आकाश", "자연과 함께 사는 유목 전통 문화", "nomadic culture living close to nature", "प्रकृतिसँग नजिकको फिरन्ते संस्कृति"),
        CountryProfile("PK", "파키스탄", "Pakistan", "पाकिस्तान", "이슬라마바드", "Islamabad", "इस्लामाबाद", "훈자 계곡", "Hunza Valley", "हुन्जा उपत्यका", "니하리", "nihari", "निहारी", "높은 산맥과 맑은 계곡 바람", "high peaks and clear valley winds", "उच्च हिमाल र सफा उपत्यकाको हावा", "가족과 이웃을 돕는 따뜻한 환대 문화", "warm hospitality toward family and neighbors", "परिवार र छिमेकीलाई सहयोग गर्ने संस्कृति"),
        CountryProfile("CN", "중국", "China", "चीन", "베이징", "Beijing", "बेइजिङ", "만리장성", "the Great Wall", "ग्रेट वाल", "딤섬", "dim sum", "डिम सम", "넓은 땅만큼 다양한 계절 변화", "varied seasons across a vast land", "विशाल भूभागअनुसार विविध मौसम", "오랜 역사와 차 문화가 이어진 사회", "long history and deep tea culture", "लामो इतिहास र चिया संस्कृति"),
        CountryProfile("FR", "프랑스", "France", "फ्रान्स", "파리", "Paris", "पेरिस", "에펠탑", "the Eiffel Tower", "एफिल टावर", "크루아상", "croissants", "क्र्वासाँ", "온화하고 낭만적인 유럽의 날씨", "mild and romantic European weather", "न्यानो र मनोरम युरोपेली मौसम", "예술과 카페 대화를 즐기는 문화", "culture of art and cafe conversation", "कला र क्याफे संवादको संस्कृति"),
        CountryProfile("DE", "독일", "Germany", "जर्मनी", "베를린", "Berlin", "बर्लिन", "브란덴부르크 문", "the Brandenburg Gate", "ब्रान्डेनबर्ग गेट", "소시지와 프레첼", "sausages and pretzels", "ससेज र प्रेटजेल", "숲이 깊고 선선한 계절", "cool seasons with deep forests", "गहिरो जंगल र शीतल मौसम", "시간 약속과 실용성을 중시하는 문화", "culture valuing punctuality and practicality", "समयपालन र व्यावहारिकताको संस्कृति"),
        CountryProfile("GB", "영국", "United Kingdom", "बेलायत", "런던", "London", "लन्डन", "빅벤", "Big Ben", "बिग बेन", "피시 앤 칩스", "fish and chips", "फिस एन्ड चिप्स", "자주 흐리지만 초록빛이 짙은 날씨", "misty weather with deep green parks", "बादल लाग्ने र हरियाली मौसम", "오후 홍차와 공원 산책을 즐기는 문화", "culture of afternoon tea and park walks", "दिउँसोको चिया र पार्क घुम्ने संस्कृति"),
        CountryProfile("IT", "이탈리아", "Italy", "इटाली", "로마", "Rome", "रोम", "콜로세움", "the Colosseum", "कोलोसियम", "화덕 피자와 파스타", "wood-fired pizza and pasta", "पिज्जा र पास्ता", "따뜻한 지중해 햇살", "warm Mediterranean sunshine", "न्यानो भूमध्यसागरीय घाम", "가족 식사와 대화를 아끼는 문화", "culture that treasures long family meals", "परिवारसँग लामो भोजन र गफ गर्ने संस्कृति"),
        CountryProfile("ES", "스페인", "Spain", "स्पेन", "마드리드", "Madrid", "म्याड्रिड", "사그라다 파밀리아 성당", "Sagrada Familia", "साग्रादा फामिलिया", "파에야", "paella", "पाएया", "밝은 태양과 쾌적한 해안 바람", "bright sun and pleasant coastal breezes", "चम्किलो घाम र समुद्री हावा", "늦은 저녁까지 활기찬 광장 문화", "lively plaza culture late into the evening", "अबेर साँझसम्म रमाइलो चोक संस्कृति"),
        CountryProfile("AU", "호주", "Australia", "अष्ट्रेलिया", "캔버라", "Canberra", "क्यानबेरा", "시드니 오페라 하우스", "the Sydney Opera House", "सिड्नी ओपेरा हाउस", "미트 파이", "meat pies", "मिट पाई", "맑고 넓은 하늘과 바다 날씨", "wide sunny skies and coastal breeze", "खुला आकाश र समुद्री मौसम", "주말마다 야외 바비큐를 즐기는 문화", "relaxed outdoor barbecue culture", "सप्ताहान्तमा बाहिर बार्बेक्यु गर्ने संस्कृति"),
        CountryProfile("CA", "캐나다", "Canada", "क्यानडा", "오타와", "Ottawa", "ओटावा", "나이아가라 폭포", "Niagara Falls", "नियाग्रा झरना", "푸틴", "poutine", "पुटिन", "가을 단풍과 하얀 눈이 아름다운 기후", "autumn maple leaves and snowy winters", "शरदका पात र हिउँ पर्ने जाडो", "다문화와 친절함을 존중하는 사회", "polite and multicultural society", "बहुसांस्कृतिक र विनम्र समाज"),
        CountryProfile("BR", "브라질", "Brazil", "ब्राजिल", "브라질리아", "Brasilia", "ब्रासिलिया", "예수상", "Christ the Redeemer", "क्राइस्ट द रिडिमर", "슈하스코", "churrasco", "चुरास्को", "열정적이고 따뜻한 남미의 날씨", "warm and vibrant South American climate", "न्यानो र ऊर्जावान दक्षिण अमेरिकी मौसम", "축구와 삼바 축제가 살아 있는 문화", "culture alive with soccer and samba", "फुटबल र साम्बा नृत्यको संस्कृति"),
        CountryProfile("MX", "멕시코", "Mexico", "मेक्सिको", "멕시코시티", "Mexico City", "मेक्सिको सिटी", "치첸이트사", "Chichen Itza", "चिचेन इट्जा", "타코", "tacos", "टाको", "따뜻한 햇살과 고산 지역의 선선함", "sunny warmth with cool highlands", "न्यानो घाम र पहाडी शीतलता", "알록달록한 음악과 가족 사랑 문화", "colorful music and deep family love", "रङ्गीन संगीत र पारिवारिक प्रेमको संस्कृति"),
        CountryProfile("EG", "이집트", "Egypt", "इजिप्ट", "카이로", "Cairo", "कायरो", "피라미드", "the Pyramids", "पिरामिड", "코샤리", "koshari", "कोशारी", "맑고 건조한 사막과 나일강 바람", "sunny dry desert and Nile breezes", "सुक्खा मरुभूमि र नील नदीको हावा", "인류 고대 문명의 이야기를 품은 문화", "culture carrying ancient civilization", "प्राचीन सभ्यता बोकेको संस्कृति"),
        CountryProfile("TR", "튀르키예", "Turkiye", "टर्की", "앙카라", "Ankara", "अंकारा", "카파도키아", "Cappadocia", "कप्पाडोसिया", "케밥", "kebab", "कबाब", "푸른 바다와 따뜻한 계절", "blue coasts and warm seasons", "नीलो समुद्र र न्यानो मौसम", "유럽과 아시아를 잇는 따뜻한 차 문화", "tea culture bridging Europe and Asia", "युरोप र एसिया जोड्ने चिया संस्कृति"),
        CountryProfile("RU", "러시아", "Russia", "रूस", "모스크바", "Moscow", "मस्को", "붉은 광장", "Red Square", "रेड स्क्वायर", "보르시", "borscht", "बोर्श्ट", "길고 하얀 겨울과 시원한 여름", "long snowy winters and cool summers", "लामो हिउँदे जाडो र शीतल गर्मी", "문학과 클래식 음악을 사랑하는 문화", "culture honoring literature and classical music", "साहित्य र शास्त्रीय संगीतको संस्कृति"),
        CountryProfile("CH", "스위스", "Switzerland", "स्विजरल्यान्ड", "베른", "Bern", "बर्न", "알프스 산맥", "the Swiss Alps", "स्विस आल्प्स", "치즈 퐁듀", "cheese fondue", "चिज फन्ड्यु", "깨끗한 호수와 눈 덮인 산바람", "clean lakes and crisp alpine air", "सफा ताल र हिमाली हावा", "자연 보호와 정교한 장인 정신 문화", "culture of nature care and craftsmanship", "प्रकृति संरक्षण र सूक्ष्म कलाको संस्कृति"),
        CountryProfile("NL", "네덜란드", "Netherlands", "नेदरल्यान्ड्स", "암스테르담", "Amsterdam", "एम्सटर्डम", "풍차 마을", "the windmill villages", "विन्डमिल गाउँ", "스트룹와플", "stroopwafels", "स्ट्रुपवाफल", "시원한 바닷바람과 튤립이 피는 봄", "breezy weather and tulip springs", "समुद्री हावा र ट्युलिपको वसन्त", "자전거로 출퇴근하는 친환경 문화", "eco-friendly cycling culture", "साइकल चलाउने वातावरणमैत्री संस्कृति"),
        CountryProfile("SE", "스웨덴", "Sweden", "स्विडेन", "스톡홀름", "Stockholm", "स्टकहोम", "감라스탄 구시가지", "Gamla Stan", "गाम्ला स्टान", "미트볼", "meatballs", "मिटबल", "백야가 있는 여름과 고요한 겨울", "bright summer nights and quiet winters", "उज्यालो गर्मी रात र शान्त जाडो", "커피와 케이크로 쉬는 피카 문화", "cozy fika coffee-break culture", "कफी र केकसँग आराम गर्ने फिका संस्कृति"),
        CountryProfile("NO", "노르웨이", "Norway", "नर्वे", "오슬로", "Oslo", "ओस्लो", "피오르드 해안", "the fjords", "फ्योर्ड तट", "연어 요리", "salmon dishes", "सालमन परिकार", "오로라가 춤추는 청정한 북유럽 날씨", "pure Nordic skies with northern lights", "सफा आकाश र अरोराको दृश्य", "자연을 아끼고 하이킹을 즐기는 문화", "culture of outdoor hiking and calm living", "प्रकृति र हाइकिङ मन पराउने संस्कृति"),
        CountryProfile("FI", "핀란드", "Finland", "फिनल्यान्ड", "헬싱키", "Helsinki", "हेल्सिन्की", "산타클로스 마을", "Santa Claus Village", "सान्ता क्लज गाउँ", "시나몬 롤", "cinnamon rolls", "दालचिनी रोल", "눈과 호수가 어우러진 맑은 날씨", "clear skies over snow and lakes", "हिउँ र तालमाथिको सफा मौसम", "사우나에서 마음을 푸는 소박한 문화", "simple, peaceful sauna culture", "साउनामा आराम गर्ने सरल संस्कृति"),
        CountryProfile("SG", "싱가포르", "Singapore", "सिंगापुर", "싱가포르", "Singapore", "सिंगापुर", "마리나 베이 샌즈", "Marina Bay Sands", "मारिना बे स्यान्ड्स", "치킨 라이스", "chicken rice", "चिकेन राइस", "푸른 정원이 가득한 열대 도시 날씨", "tropical garden-city weather", "हरियाली बगैंचा सहरको मौसम", "여러 민족의 음식과 언어 존중 문화", "harmonious multicultural food and language", "बहुजातीय खाना र भाषा सम्मानको संस्कृति"),
        CountryProfile("MY", "말레이시아", "Malaysia", "मलेसिया", "쿠알라룸푸르", "Kuala Lumpur", "क्वालालम्पुर", "페트로나스 트윈 타워", "the Petronas Twin Towers", "पेट्रोनास ट्विन टावर", "나시르막", "nasi lemak", "नासी लेमाक", "따뜻하고 푸르른 열대 기후", "warm and lush tropical climate", "न्यानो र हरियाली मौसम", "다양한 축제를 함께 축하하는 문화", "culture celebrating diverse festivals together", "विविध चाडपर्व सँगै मनाउने संस्कृति"),
        CountryProfile("AE", "아랍에미리트", "United Arab Emirates", "संयुक्त अरब इमिरेट्स", "아부다비", "Abu Dhabi", "अबुधाबी", "부르즈 할리파", "Burj Khalifa", "बुर्ज खलिफा", "샤와르마", "shawarma", "शवर्मा", "맑은 하늘과 따뜻한 겨울 해변", "clear skies and warm winter beaches", "सफा आकाश र न्यानो हिउँद", "전통과 미래 도시가 만나는 환대 문화", "blend of tradition and futuristic hospitality", "परम्परा र आधुनिकताको संगम संस्कृति"),
        CountryProfile("SA", "사우디아라비아", "Saudi Arabia", "साउदी अरब", "리야드", "Riyadh", "रियाद", "알울라 사막", "AlUla desert", "अलउला मरुभूमि", "캅사", "kabsa", "कब्सा", "탁 트인 사막의 별빛과 따뜻한 공기", "open desert stars and warm air", "खुला मरुभूमि र न्यानो हावा", "아랍 커피와 대추야자로 반기는 문화", "hospitality with Arabic coffee and dates", "कफी र खजूरले स्वागत गर्ने संस्कृति"),
        CountryProfile("NZ", "뉴질랜드", "New Zealand", "न्युजिल्यान्ड", "웰링턴", "Wellington", "वेलिङ्टन", "밀포드 사운드", "Milford Sound", "मिलफोर्ड साउन्ड", "피시 앤 칩스", "seafood and pies", "समुद्री खाना र पाई", "깨끗한 바람과 푸른 초원의 기후", "pure winds and green meadow climate", "सफा हावा र हरियाली मैदानको मौसम", "마오리 전통과 자연 보호를 소중히 여기는 문화", "Maori heritage and deep nature respect", "माओरी परम्परा र प्रकृति सम्मानको संस्कृति"),
        CountryProfile("ZA", "남아프리카 공화국", "South Africa", "दक्षिण अफ्रिका", "프리토리아", "Pretoria", "प्रिटोरिया", "테이블 마운틴", "Table Mountain", "टेबल माउन्टेन", "브라이 바비큐", "braai barbecue", "ब्राई बार्बेक्यु", "해변과 산이 만나는 쾌적한 날씨", "pleasant climate between coast and hills", "समुद्र र पहाडबीचको रमाइलो मौसम", "무지개 나라라는 이름처럼 다양한 문화", "rainbow-nation diversity and warmth", "विविधता र आत्मीयताको संस्कृति"),
        CountryProfile("AR", "아르헨티나", "Argentina", "अर्जेन्टिना", "부에노스아이레스", "Buenos Aires", "ब्युनस आयर्स", "이과수 폭포", "Iguazu Falls", "इगुआजु झरना", "아사도", "asado", "असाडो", "넓은 평야와 사계절의 변화", "broad plains with four seasons", "फराकिलो मैदान र चार ऋतु", "탱고와 마테차를 나누는 정겨운 문화", "tango music and sharing mate tea", "ट्याङ्गो र माटे चिया बाँड्ने संस्कृति"),
        CountryProfile("PE", "페루", "Peru", "पेरु", "리마", "Lima", "लिमा", "마추픽추", "Machu Picchu", "माचु पिचु", "세비체", "ceviche", "सेभिचे", "안데스 고산과 해안이 공존하는 기후", "Andean highlands and breezy coast", "एन्डिज पहाड र समुद्री मौसम", "잉카 유산과 수공예가 빛나는 문화", "Inca heritage and colorful craft culture", "इन्का सम्पदा र हस्तकलाको संस्कृति"),
        CountryProfile("GR", "그리스", "Greece", "ग्रिस", "아테네", "Athens", "एथेन्स", "아크로폴리스", "the Acropolis", "एक्रोपोलिस", "수블라키", "souvlaki", "सुभलाकी", "푸른 에게해와 눈부신 햇빛", "deep blue Aegean sea and bright sun", "नीलो एजियन समुद्र र चम्किलो घाम", "신화와 바다 마을의 여유로운 문화", "mythology and relaxed seaside life", "पौराणिक कथा र शान्त समुद्री जीवनको संस्कृति"),
        CountryProfile("PT", "포르투갈", "Portugal", "पोर्चुगल", "리스본", "Lisbon", "लिस्बन", "벨렘 탑", "Belem Tower", "बेलेम टावर", "에그 타르트", "egg tarts", "एग टार्ट", "부드러운 대서양 바람과 따뜻한 햇살", "gentle Atlantic breeze and warm sun", "एटलान्टिक हावा र न्यानो घाम", "잔잔한 파두 음악이 흐르는 문화", "culture filled with soulful fado music", "मधुर फादो संगीतको संस्कृति"),
        CountryProfile("PL", "폴란드", "Poland", "पोल्यान्ड", "바르샤바", "Warsaw", "वार्सा", "크라쿠프 구시가지", "Krakow Old Town", "क्राको पुरानो सहर", "피에로기", "pierogi", "पिएरोगी", "차분한 가을과 아늑한 겨울", "calm autumns and cozy winters", "शान्त शरद र न्यानो जाडो", "역사를 지키며 정을 나누는 문화", "culture valuing heritage and warm gatherings", "इतिहास र आत्मीय भेटघाटको संस्कृति"),
        CountryProfile("CZ", "체코", "Czech Republic", "चेक गणतन्त्र", "프라하", "Prague", "प्राग", "카를교", "Charles Bridge", "चार्ल्स पुल", "굴라시", "goulash", "गुलाश", "동화처럼 아름다운 사계절 날씨", "storybook European four seasons", "कथाजस्तै सुन्दर चार ऋतु", "고풍스러운 광장과 음악을 아끼는 문화", "culture of historic squares and music", "ऐतिहासिक चोक र संगीतको संस्कृति"),
        CountryProfile("AT", "오스트리아", "Austria", "अस्ट्रिया", "빈", "Vienna", "भियना", "쇤브룬 궁전", "Schonbrunn Palace", "शोनब्रुन दरबार", "슈니첼", "schnitzel", "स्निटजेल", "맑은 산공기와 사계절의 매력", "fresh mountain air across four seasons", "सफा पहाडी हावा र चार ऋतु", "전통 카페와 클래식 공연 문화", "traditional coffeehouse and classical music", "परम्परागत क्याफे र शास्त्रीय संगीत संस्कृति"),
        CountryProfile("DK", "덴마크", "Denmark", "डेनमार्क", "코펜하겐", "Copenhagen", "कोपेनहेगन", "뉘하운 운하", "Nyhavn Canal", "नीहाउन नहर", "오픈 샌드위치", "open sandwiches", "ओपन स्यान्डविच", "산뜻한 바닷바람과 아늑한 계절", "fresh sea air and cozy seasons", "ताजा समुद्री हावा र न्यानो मौसम", "작은 일상의 행복을 찾는 휘게 문화", "hygge culture of cozy everyday joy", "दैनिक साना खुशीको हुगे संस्कृति"),
        CountryProfile("IE", "아일랜드", "Ireland", "आयरल्यान्ड", "더블린", "Dublin", "डब्लिन", "모허 절벽", "the Cliffs of Moher", "क्लिफ्स अफ मोहर", "아이리시 스튜", "Irish stew", "आइरिश स्ट्यु", "비 온 뒤 더욱 푸른 초원 날씨", "emerald meadows after gentle rain", "वर्षापछि झन् हरियो मैदान", "이야기와 민속 음악으로 이어진 정 문화", "warm storytelling and folk music culture", "कथा र लोकसंगीतको आत्मीय संस्कृति"),
        CountryProfile("MA", "모로코", "Morocco", "मोरक्को", "라바트", "Rabat", "रबात", "마라케시 시장", "Marrakesh Market", "माराकेश बजार", "타진", "tagine", "ताजिन", "따뜻한 낮과 선선한 사막의 밤", "warm days and cool desert evenings", "न्यानो दिन र शीतल मरुभूमि साँझ", "민트 차를 따르며 반기는 색채로운 문화", "colorful culture welcoming guests with mint tea", "पुदिना चियाले स्वागत गर्ने रङ्गीन संस्कृति")
    )
}
