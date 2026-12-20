package com.example.data

internal data class TrilingualText(val ko: String, val en: String, val ne: String)

internal data class ShadowingScenarioBlock(
    val title: String,
    val difficulty: String,
    val korean: String,
    val english: String,
    val nepali: String
)

internal object ShadowingTopicData {
    val introNames = listOf(
        TrilingualText("민수", "Minsu", "मिन्सु"),
        TrilingualText("아룬", "Arun", "अरुण"),
        TrilingualText("수지", "Suji", "सुजी"),
        TrilingualText("라메시", "Ramesh", "रमेश"),
        TrilingualText("하린", "Harin", "हारिन"),
        TrilingualText("비노드", "Binod", "विनोद"),
        TrilingualText("지우", "Jiu", "जिउ"),
        TrilingualText("시타", "Sita", "सीता"),
        TrilingualText("준호", "Junho", "जुन्हो"),
        TrilingualText("디팍", "Dipak", "दिपक"),
        TrilingualText("서연", "Seoyeon", "सियोयोन"),
        TrilingualText("사비나", "Sabina", "सबिन")
    )

    val introRoles = listOf(
        TrilingualText("제조업 현장에서 일하는 신입 직원", "a new worker at a manufacturing plant", "निर्माण कारखानामा काम गर्ने नयाँ कर्मचारी"),
        TrilingualText("물류 센터에서 근무하는 팀원", "a team member at a logistics center", "लजिस्टिक सेन्टरमा कार्यरत सदस्य"),
        TrilingualText("농장에서 열심히 배우는 실습생", "a trainee learning diligently on a farm", "फार्ममा मिहिनेत गरेर सिक्दै गरेको प्रशिक्षार्थी"),
        TrilingualText("대학교에서 컴퓨터를 전공하는 학생", "a university student majoring in computer science", "विश्वविद्यालयमा कम्प्युटर पढिरहेको विद्यार्थी"),
        TrilingualText("작은 카페에서 일하는 바리스타", "a barista working at a small cafe", "सानो क्याफेमा काम गर्ने बरिस्टा"),
        TrilingualText("병원에서 환자를 돌보는 간호 보조원", "a nursing assistant caring for patients", "अस्पतालमा बिरामीको हेरचाह गर्ने सहायक"),
        TrilingualText("호텔 프런트에서 손님을 맞는 직원", "a hotel front-desk staff member", "होटल रिसेप्सनमा अतिथिलाई स्वागत गर्ने कर्मचारी"),
        TrilingualText("디자인을 공부하며 한국어를 익히는 학생", "a design student learning Korean", "डिजाइन पढ्दै कोरियन सिकिरहेको विद्यार्थी"),
        TrilingualText("식당 주방에서 요리를 배우는 요리사", "a cook learning recipes in a restaurant kitchen", "रेस्टुरेन्टको भान्सामा खाना बनाउन सिक्दै गरेको भान्से"),
        TrilingualText("건설 현장에서 안전을 챙기는 작업원", "a safety-minded worker at a construction site", "निर्माण स्थलमा सुरक्षामा ध्यान दिने कामदार")
    )

    val introHobbies = listOf(
        TrilingualText("주말마다 등산을 하고 사진을 찍는 것", "hiking and taking photos on weekends", "सप्ताहान्तमा हाइकिङ गर्ने र फोटो खिच्ने"),
        TrilingualText("한국 드라마를 보면서 대사를 따라 말하는 것", "shadowing lines while watching Korean dramas", "कोरियन ड्रामा हेर्दै संवाद दोहोर्‍याउने"),
        TrilingualText("아침에 조깅을 하고 음악을 듣는 것", "jogging in the morning and listening to music", "बिहान दौडने र संगीत सुन्ने"),
        TrilingualText("친구들에게 고향 음식을 요리해 주는 것", "cooking hometown dishes for friends", "साथीहरूका लागि गाउँको खाना पकाउने"),
        TrilingualText("도서관에서 책을 읽고 일기를 쓰는 것", "reading books and writing a diary at the library", "पुस्तकालयमा किताब पढ्ने र डायरी लेख्ने"),
        TrilingualText("강변에서 자전거를 타며 바람을 쐬는 것", "cycling along the river in the breeze", "नदीकिनारमा साइकल चलाउने")
    )

    val introGoals = listOf(
        TrilingualText("자연스러운 발음으로 자신 있게 대화하는 것", "speaking confidently with natural pronunciation", "स्वाभाविक उच्चारणमा आत्मविश्वासका साथ बोल्ने"),
        TrilingualText("일터에서 안전하고 정확하게 소통하는 것", "communicating safely and clearly at work", "कार्यस्थलमा सुरक्षित र स्पष्ट संवाद गर्ने"),
        TrilingualText("한국 친구들과 깊이 이야기하며 문화를 이해하는 것", "having deep talks with Korean friends and understanding the culture", "कोरियन साथीहरूसँग गहिरो कुराकानी गर्ने"),
        TrilingualText("토픽 시험에 합격해 더 넓은 기회를 잡는 것", "passing the TOPIK exam to open bigger opportunities", "TOPIK परीक्षा पास गरेर ठूलो अवसर पाउने"),
        TrilingualText("가족이 자랑스러워할 수 있도록 꾸준히 성장하는 것", "growing steadily so my family can be proud", "परिवारले गर्व गर्न सक्ने गरी अघि बढ्ने")
    )

    val workplaces = listOf(
        TrilingualText("자동차 부품 공장", "an auto-parts factory", "गाडीको पार्टपुर्जा कारखाना"),
        TrilingualText("전자제품 조립 라인", "an electronics assembly line", "इलेक्ट्रोनिक सामान जोड्ने लाइन"),
        TrilingualText("신선식품 물류 창고", "a fresh-food warehouse", "ताजा खाद्य गोदाम"),
        TrilingualText("친환경 스마트 농장", "an eco-friendly smart farm", "वातावरणमैत्री स्मार्ट फार्म"),
        TrilingualText("가구 제작 작업장", "a furniture workshop", "फर्निचर कार्यशाला"),
        TrilingualText("의류 포장 센터", "a clothing packaging center", "कपडा प्याकेजिङ सेन्टर"),
        TrilingualText("베이커리 생산 공장", "a bakery production plant", "बेकरी उत्पादन कारखाना"),
        TrilingualText("금속 가공 작업장", "a metal-processing shop", "धातु प्रशोधन कार्यशाला"),
        TrilingualText("호텔 객실 관리팀", "a hotel housekeeping team", "होटल रुम व्यवस्थापन टोली"),
        TrilingualText("항만 화물 터미널", "a port cargo terminal", "बन्दरगाह कार्गो टर्मिनल")
    )

    val workplaceThemes = listOf(
        TrilingualText("아침 안전 점검", "morning safety check", "बिहानी सुरक्षा जाँच"),
        TrilingualText("교대 인수인계", "shift handover", "शिफ्ट हस्तान्तरण"),
        TrilingualText("기계 청소와 정리", "machine cleaning and organization", "मेसिन सरसफाइ र व्यवस्थापन"),
        TrilingualText("품질 확인 절차", "quality inspection steps", "गुणस्तर जाँच प्रक्रिया"),
        TrilingualText("연장 근무 조율", "overtime coordination", "ओभरटाइम समन्वय"),
        TrilingualText("보호 장비 착용", "wearing protective gear", "सुरक्षा सामग्री लगाउने"),
        TrilingualText("재고 수량 파악", "inventory counting", "स्टक गन्ती"),
        TrilingualText("휴게 시간과 팀워크", "break time and teamwork", "ब्रेक समय र टिमवर्क"),
        TrilingualText("새 동료 안내", "welcoming a new coworker", "नयाँ सहकर्मीलाई सहयोग"),
        TrilingualText("월급날 계획", "payday planning", "तलब दिनको योजना"),
        TrilingualText("연차 휴가 신청", "requesting annual leave", "वार्षिक बिदा आवेदन"),
        TrilingualText("비상 대피 훈련", "emergency drill", "आपतकालीन अभ्यास"),
        TrilingualText("창고 적재 규칙", "warehouse stacking rules", "गोदाममा सामान राख्ने नियम"),
        TrilingualText("도구 반납 확인", "returning tools", "औजार फिर्ता जाँच"),
        TrilingualText("점심 구내식당 이야기", "cafeteria lunch chat", "क्यान्टिनको दिउँसो खाना"),
        TrilingualText("기숙사 생활 규칙", "dormitory living rules", "होस्टेल जीवनका नियम"),
        TrilingualText("작업 속도 조절", "pacing work smoothly", "कामको गति मिलाउने"),
        TrilingualText("소음 구역 주의", "noise-zone caution", "होहल्ला क्षेत्रमा सावधानी"),
        TrilingualText("고장 신고 방법", "reporting equipment faults", "खराबी जानकारी दिने तरिका"),
        TrilingualText("퇴근 전 마감 보고", "end-of-shift wrap-up", "छुट्टी अघिको रिपोर्ट")
    )

    val dailyTimes = listOf(
        TrilingualText("월요일 이른 아침", "early Monday morning", "सोमबार बिहान सबेरै"),
        TrilingualText("비 오는 수요일 오후", "a rainy Wednesday afternoon", "पानी परेको बुधबार दिउँसो"),
        TrilingualText("금요일 퇴근길", "Friday evening commute", "शुक्रबार साँझ घर फर्किंदा"),
        TrilingualText("여유로운 토요일 오전", "a calm Saturday morning", "फुर्सदिलो शनिबार बिहान"),
        TrilingualText("고요한 일요일 밤", "a quiet Sunday night", "शान्त आइतबार रात"),
        TrilingualText("햇살 좋은 점심시간", "a sunny lunch break", "घाम लागेको खाजा समय"),
        TrilingualText("공휴일 오후", "a holiday afternoon", "बिदाको दिन दिउँसो"),
        TrilingualText("새벽 운동 전", "before a dawn workout", "बिहानी व्यायाम अघि")
    )

    val dailyActivities = listOf(
        TrilingualText("지하철을 갈아타며 출근 준비를 했어요", "transferred subways while getting ready for work", "सबवे फेर्दै काममा जाने तयारी गरें"),
        TrilingualText("밀린 빨래를 돌리고 방을 깨끗이 청소했어요", "did laundry and cleaned my room neatly", "लुगा धोएँ र कोठा सफा गरें"),
        TrilingualText("집 앞 편의점에서 따뜻한 우유와 빵을 샀어요", "bought warm milk and bread at the convenience store", "पसलबाट तातो दूध र पाउरोटी किनें"),
        TrilingualText("분리수거 날짜에 맞춰 종이와 플라스틱을 정리했어요", "sorted paper and plastic for recycling day", "रिसाइक्लिङको लागि कागज र प्लास्टिक छुट्टयाएँ"),
        TrilingualText("책상 앞에 앉아 오늘 배운 한국어 문장을 소리 내어 읽었어요", "sat at my desk and read today's Korean sentences aloud", "टेबलमा बसेर आज सिकेको कोरियन वाक्य ठूलो स्वरमा पढें"),
        TrilingualText("오래만에 부모님께 영상 통화를 걸어 안부를 전했어요", "video-called my parents after a while to check in", "धेरै पछि आमाबुबालाई भिडियो कल गरें"),
        TrilingualText("저녁에 먹을 재료를 손질하며 내일 일정을 정리했어요", "prepped dinner ingredients and planned tomorrow", "बेलुकाको खाना तयार गर्दै भोलिको योजना बनाएँ"),
        TrilingualText("동네 공원을 천천히 걸으며 머리를 식혔어요", "walked slowly through the local park to clear my mind", "मन शान्त पार्न पार्कमा बिस्तारै हिँडें"),
        TrilingualText("휴대폰 메모장에 감사한 일 세 가지를 적어 보았어요", "wrote three things I am grateful for in my notes", "मोबाइल नोटमा तीन धन्यवादका कुरा लेखें"),
        TrilingualText("창문을 활짝 열어 환기를 하고 차를 우려 마셨어요", "opened the windows for fresh air and brewed tea", "झ्याल खोलेर ताजा हावा लिएँ र चिया पिएँ")
    )

    val foods = listOf(
        TrilingualText("김치찌개", "kimchi stew", "किम्ची चिगे"),
        TrilingualText("돌솥비빔밥", "hot-stone bibimbap", "तातो भाँडो बिबिम्बाप"),
        TrilingualText("삼겹살 구이", "grilled pork belly", "ग्रिल्ड सामग्यपसाल"),
        TrilingualText("따끈한 칼국수", "warm knife-cut noodles", "तातो खाल्गुकसु"),
        TrilingualText("바삭한 해물파전", "crispy seafood pancake", "कुरकुरे समुद्री पाजन"),
        TrilingualText("부드러운 순두부찌개", "soft tofu stew", "नरम सुन्दुबु चिगे"),
        TrilingualText("간장 불고기", "soy-marinated bulgogi", "सोया बुल्गोगी"),
        TrilingualText("매콤한 떡볶이", "spicy rice cakes", "पिरो त्तोकबोक्की"),
        TrilingualText("김밥과 어묵탕", "gimbap and fish-cake soup", "किम्बाप र अमोक सुप"),
        TrilingualText("달콤한 팥빙수", "sweet shaved ice", "मीठो फात्बिङ्सु")
    )

    val foodPlaces = listOf(
        TrilingualText("시장 골목의 작은 식당", "a cozy diner in the market alley", "बजार गल्लीको सानो रेस्टुरेन्ट"),
        TrilingualText("회사 근처 단골 밥집", "a regular eatery near work", "कार्यालय नजिकको चिनजानको भोजनालय"),
        TrilingualText("역 앞 24시간 분식점", "a 24-hour snack shop by the station", "स्टेसन अगाडिको २४ घण्टा खुल्ने पसल"),
        TrilingualText("바다가 보이는 테라스 식당", "a terrace restaurant overlooking the sea", "समुद्र देखिने टेरेस रेस्टुरेन्ट"),
        TrilingualText("친구 집 따뜻한 부엌", "a friend's warm kitchen", "साथीको न्यानो भान्सा"),
        TrilingualText("조용한 골목 수제 베이커리", "a quiet alley artisan bakery", "शान्त गल्लीको बेकरी"),
        TrilingualText("야시장 푸드트럭 거리", "a night-market food-truck street", "रात्रि बजारको फुड ट्रक गल्ली"),
        TrilingualText("기차역 안 간편 식당", "a quick eatery inside the train station", "रेल स्टेसनभित्रको रेस्टुरेन्ट")
    )

    val travelPlaces = listOf(
        TrilingualText("부산 해운대 해변", "Haeundae Beach in Busan", "बुसानको हेउन्दे समुद्रतट"),
        TrilingualText("제주도 성산일출봉", "Seongsan Ilchulbong in Jeju", "जेजुको सङ्सान इल्चुलबोङ"),
        TrilingualText("경주 불국사", "Bulguksa Temple in Gyeongju", "ग्योङ्जुको बुल्गुक्सा मन्दिर"),
        TrilingualText("강릉 안목 커피거리", "Anmok Coffee Street in Gangneung", "गाङ्नङको कफी गल्ली"),
        TrilingualText("전주 한옥마을", "Jeonju Hanok Village", "जोनजु हानोक गाउँ"),
        TrilingualText("속초 설악산", "Seoraksan Mountain in Sokcho", "सोक्चोको सोराक्सान हिमाल"),
        TrilingualText("여수 밤바다 공원", "Yeosu night-sea park", "योसु रात्रि समुद्र पार्क"),
        TrilingualText("서울 남산타워", "Namsan Tower in Seoul", "सियोलको नाम्सान टावर"),
        TrilingualText("인천 차이나타운", "Incheon Chinatown", "इन्चोन चाइनाटाउन"),
        TrilingualText("춘천 남이섬", "Nami Island in Chuncheon", "चुनचोनको नामी टापु")
    )

    val travelModes = listOf(
        TrilingualText("KTX 고속열차", "the KTX high-speed train", "KTX द्रुत रेल"),
        TrilingualText("시외 우등버스", "an express intercity bus", "एक्सप्रेस बस"),
        TrilingualText("해안 순환 열차", "a coastal scenic train", "तटीय रेल"),
        TrilingualText("지하철과 마을버스", "the subway and local bus", "सबवे र लोकल बस"),
        TrilingualText("아침 첫 비행기", "the first morning flight", "बिहानको पहिलो उडान"),
        TrilingualText("자전거와 도보", "biking and walking", "साइकल र पैदल"),
        TrilingualText("공항 리무진 버스", "the airport limousine bus", "एयरपोर्ट बस"),
        TrilingualText("바다를 건너는 페리", "a ferry across the sea", "समुद्र पार गर्ने फेरी")
    )

    val shopItems = listOf(
        TrilingualText("겨울용 두꺼운 패딩 점퍼", "a warm winter puffer jacket", "जाडोको न्यानो ज्याकेट"),
        TrilingualText("발이 편한 운동화", "comfortable running shoes", "सजिलो स्पोर्ट्स जुत्ता"),
        TrilingualText("가벼운 여행용 백팩", "a lightweight travel backpack", "हल्का यात्रा ब्याग"),
        TrilingualText("집에 보낼 홍삼 선물 세트", "a red-ginseng gift set for home", "घर पठाउने उपहार सेट"),
        TrilingualText("매일 쓸 텀블러와 머그컵", "a daily tumbler and mug", "दैनिक प्रयोगको टम्बलर र मग"),
        TrilingualText("한국어 회화 교재와 공책", "a Korean textbook and notebook", "कोरियन पुस्तक र कापी"),
        TrilingualText("신선한 제철 과일 상자", "a box of fresh seasonal fruit", "ताजा मौसमी फलफूलको बाकस"),
        TrilingualText("실용적인 무선 이어폰", "practical wireless earbuds", "उपयोगी वायरलेस इयरबड"),
        TrilingualText("따뜻한 기모 양말 묶음", "a pack of warm socks", "न्यानो मोजाको प्याक"),
        TrilingualText("비 오는 날 쓸 튼튼한 우산", "a sturdy umbrella for rainy days", "वर्षाका लागि बलियो छाता")
    )

    val shopSituations = listOf(
        TrilingualText("사이즈를 바꿔야 하는 상황", "exchanging for another size", "साइज साट्नुपर्ने अवस्था"),
        TrilingualText("영수증으로 환불을 문의하는 상황", "asking for a refund with a receipt", "रसिदसहित फिर्ता सोध्ने अवस्था"),
        TrilingualText("할인 행사와 포인트를 묻는 상황", "checking discounts and reward points", "छुट र पोइन्ट सोध्ने अवस्था"),
        TrilingualText("현금과 카드로 나눠 결제하는 상황", "splitting payment with cash and card", "नगद र कार्डले तिर्ने अवस्था"),
        TrilingualText("택배 배송 날짜를 확인하는 상황", "confirming parcel delivery date", "डेलिभरी मिति बुझ्ने अवस्था"),
        TrilingualText("선물 포장을 부탁하는 상황", "asking for gift wrapping", "उपहार र्‍यापिङ माग्ने अवस्था")
    )

    val healthTopics = listOf(
        TrilingualText("목이 칼칼하고 초기 감기 기운이 있을 때", "when my throat feels scratchy with an early cold", "घाँटी खसखस भई रुघाको लक्षण हुँदा"),
        TrilingualText("오래 서서 일해 허리와 어깨가 뻐근할 때", "when my back and shoulders ache after standing all day", "दिनभरि उभिएर काम गर्दा कम्मर र काँध दुख्दा"),
        TrilingualText("밤에 잠이 잘 오지 않아 피곤이 쌓일 때", "when poor sleep leaves me tired", "राति निद्रा नपरेर थकान बढ्दा"),
        TrilingualText("컴퓨터 화면을 오래 봐서 눈이 피로할 때", "when my eyes feel strained from screens", "धेरै स्क्रिन हेरेर आँखा थाक्दा"),
        TrilingualText("갑자기 소화가 잘 안 되고 속이 불편할 때", "when my stomach feels upset from indigestion", "अचानक अपच भई पेट असजिलो हुँदा"),
        TrilingualText("운동 전후에 스트레칭을 챙길 때", "when stretching before and after exercise", "व्यायामअघि र पछि स्ट्रेचिङ गर्दा"),
        TrilingualText("정기 건강검진을 받으러 병원에 갈 때", "when visiting the clinic for a routine checkup", "नियमित स्वास्थ्य जाँचका लागि क्लिनिक जाँदा"),
        TrilingualText("약국에서 복용 시간을 자세히 물어볼 때", "when asking dosage times at the pharmacy", "फार्मेसीमा औषधि खाने समय सोध्दा"),
        TrilingualText("치과에서 스케일링 예약을 잡을 때", "when booking a dental cleaning", "दन्त क्लिनिकमा सफाइको समय लिँदा"),
        TrilingualText("여름철 수분 섭취를 신경 쓸 때", "when staying hydrated in summer", "गर्मीमा पर्याप्त पानी पिउँदा")
    )

    val weatherSeasons = listOf(
        TrilingualText("벚꽃이 흩날리는 따뜻한 봄날", "a warm spring day with drifting cherry blossoms", "चेरी फूल झर्ने न्यानो वसन्तको दिन"),
        TrilingualText("초록이 짙어지는 시원한 오월 아침", "a crisp May morning full of deep green", "हरियाली छाएको शीतल मे महिनाको बिहान"),
        TrilingualText("장맛비가 조용히 내리는 여름 오후", "a summer afternoon of gentle monsoon rain", "मनसुनी वर्षा परेको गर्मी दिउँसो"),
        TrilingualText("햇살이 눈부신 한여름 해변", "a blazing midsummer seaside", "चम्किलो घाम लागेको मध्यगर्मीको किनार"),
        TrilingualText("단풍이 곱게 물드는 가을 산길", "an autumn mountain trail painted in maple leaves", "राता-पहेँला पातले सजिएको शरद पहाडी बाटो"),
        TrilingualText("바람이 선선하고 하늘이 높은 시월", "October with cool breezes and high skies", "शीतल हावा र अग्लो आकाशको अक्टोबर"),
        TrilingualText("첫눈이 포근하게 내린 겨울 아침", "a winter morning blanketed by the first snow", "पहिलो हिउँ परेको जाडोको बिहान"),
        TrilingualText("미세먼지가 걷혀 맑아진 하늘", "a bright sky cleared after fine dust", "धुलो हटेपछिको सफा आकाश")
    )

    val cultureTopics = listOf(
        TrilingualText("추석에 가족이 모여 송편을 빚는 전통", "the Chuseok tradition of making songpyeon together", "चुसकमा परिवार मिलेर सोङ्प्योन बनाउने परम्परा"),
        TrilingualText("설날에 어른께 세배를 드리고 떡국을 먹는 풍습", "bowing on Seollal and eating rice-cake soup", "सोलालमा ठूलाबडालाई ढोग्ने र त्तोकगुक खाने चलन"),
        TrilingualText("두 손으로 물건을 주고받는 존중의 예절", "using two hands when passing items out of respect", "सम्मानपूर्वक दुई हातले सामान दिने-लिने शिष्टाचार"),
        TrilingualText("집에 들어갈 때 신발을 벗고 정리하는 문화", "taking off and lining up shoes indoors", "घरभित्र पस्दा जुत्ता फुकालेर राख्ने संस्कृति"),
        TrilingualText("어르신이 먼저 수저를 드신 뒤 식사를 시작하는 예절", "waiting for elders to lift their spoon before eating", "ज्येष्ठ सदस्यले सुरु गरेपछि मात्र खाना थाल्ने चलन"),
        TrilingualText("집들이에 휴지나 세제를 선물하며 응원하는 풍습", "bringing tissue or detergent as housewarming gifts", "नयाँ घरमा टिस्यु वा डिटर्जेन्ट उपहार दिने चलन"),
        TrilingualText("상대 나이와 직책에 맞춰 존댓말을 쓰는 대화법", "adjusting polite speech for age and role", "उमेर र पदअनुसार आदरार्थी भाषा बोल्ने तरिका"),
        TrilingualText("고궁에서 한복을 입고 사진을 남기는 체험", "wearing hanbok and taking photos at old palaces", "दरबारमा हानबोक लगाएर फोटो खिच्ने अनुभव"),
        TrilingualText("회식과 모임에서 서로의 잔을 챙겨 주는 배려", "caring for each other's glasses at team dinners", "सहभोजमा एकअर्काको गिलासको ख्याल राख्ने संस्कृति"),
        TrilingualText("늦은 밤에도 조용히 이웃을 배려하는 생활 습관", "keeping quiet at night out of respect for neighbors", "राति छिमेकीलाई असर नपरोस् भनी शान्त रहने बानी")
    )

    val hobbyTopics = listOf(
        TrilingualText("주말마다 북한산 둘레길을 걷는 등산", "hiking the Bukhansan trail every weekend", "हरेक सप्ताहान्तमा बुखानसान ट्रेलमा हाइकिङ"),
        TrilingualText("해 질 녘 한강 변을 달리는 자전거 타기", "cycling along the Han River at sunset", "सूर्यास्तमा हान नदीकिनारमा साइकल चलाउने"),
        TrilingualText("필름 카메라로 동네 골목을 담는 사진", "street photography with a film camera", "फिल्म क्यामेराले गल्लीका फोटो खिच्ने"),
        TrilingualText("저녁에 조용히 기타 코드를 연습하는 시간", "practicing guitar chords quietly at night", "साँझमा शान्तसँग गिटार अभ्यास गर्ने"),
        TrilingualText("새로운 빵과 쿠키를 구워 보는 홈베이킹", "home baking new breads and cookies", "घरमा नयाँ पाउरोटी र कुकी बनाउने"),
        TrilingualText("친구들과 땀 흘리며 뛰는 주말 풋살", "playing weekend futsal with friends", "साथीहरूसँग सप्ताहान्तमा फुटसल खेल्ने"),
        TrilingualText("도서관에서 한국어 동화책을 소리 내어 읽기", "reading Korean storybooks aloud at the library", "पुस्तकालयमा कोरियन कथा पुस्तक पढ्ने"),
        TrilingualText("마음에 드는 노래 가사를 공책에 옮겨 적기", "copying favorite song lyrics into a notebook", "मनपरेका गीतका हरफ कापीमा लेख्ने"),
        TrilingualText("아침마다 스케치북에 풍경을 그리는 습관", "sketching morning scenes in a sketchbook", "बिहान स्केचबुकमा दृश्य कोर्ने"),
        TrilingualText("주방 한쪽에서 허브 화분을 정성껏 키우기", "growing small herb pots in the kitchen", "भान्सामा साना जडीबुटीका बोट रोप्ने")
    )

    val goalTopics = listOf(
        TrilingualText("EPS-TOPIK 시험에서 높은 점수를 받는 목표", "scoring high on the EPS-TOPIK exam", "EPS-TOPIK परीक्षामा उच्च अंक ल्याउने लक्ष्य"),
        TrilingualText("TOPIK 4급에 합격해 한국어 통역에 도전하는 꿈", "passing TOPIK Level 4 and trying interpretation", "TOPIK तह ४ पास गरी दोभासे बन्ने सपना"),
        TrilingualText("고향에 작은 한국식 카페를 여는 계획", "opening a small Korean-style cafe back home", "गाउँमा सानो कोरियन शैलीको क्याफे खोल्ने योजना"),
        TrilingualText("열심히 모은 돈으로 부모님 집을 수리하는 약속", "renovating my parents' house with my savings", "बचतले आमाबुबाको घर मर्मत गर्ने वाचा"),
        TrilingualText("매일 20분씩 쉐도잉해서 원어민처럼 말하기", "shadowing 20 minutes daily to sound natural", "दैनिक २० मिनेट स्याडोइङ गरी स्वाभाविक बोल्ने"),
        TrilingualText("일터에서 후배들을 돕는 믿음직한 팀장이 되기", "becoming a reliable leader who helps juniors", "कार्यस्थलमा जुनियरलाई सघाउने भरपर्दो लिडर बन्ने"),
        TrilingualText("세계 여러 나라 친구들과 한국어로 소통하기", "connecting with global friends in Korean", "विश्वभरका साथीहरूसँग कोरियनमा संवाद गर्ने"),
        TrilingualText("자신만의 기술 자격증을 따서 전문가로 성장하기", "earning a technical certificate to grow as a pro", "सीप प्रमाणपत्र लिएर दक्ष बन्ने"),
        TrilingualText("건강한 몸과 마음을 지키며 오래 행복하게 살기", "staying healthy in body and mind for the long run", "शरीर र मन स्वस्थ राखेर खुशी रहने"),
        TrilingualText("배운 지식과 경험을 유튜브나 블로그로 나누기", "sharing study notes and experience online", "सिकेको ज्ञान र अनुभव अनलाइन बाँड्ने")
    )
}
