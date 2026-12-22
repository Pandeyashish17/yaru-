package com.example.data

internal val koreanHelplinesData: List<KoreanHelplineEntry> = listOf(
    KoreanHelplineEntry(
        id = "HLP-119",
        number = "119",
        category = HelplineCategory.EMERGENCY,
        titleKo = "119 화재 · 구급 · 구조 신고",
        titleEn = "119 Fire, Ambulance & Rescue",
        titleNe = "११९ आगलागी, एम्बुलेन्स र उद्धार",
        hours = "24 Hours (Free)",
        languages = "Korean + 3-way Interpretation (English, Nepali & more)",
        descKo = "불이 났거나 사람이 크게 다쳤을 때, 급한 환자가 있을 때 전국 어디서나 무료로 거는 긴급 번호입니다.",
        descEn = "Korea's free 24/7 emergency number for fires, workplace injuries, severe illness, and ambulance dispatch.",
        descNe = "आगलागी, काममा चोटपटक लाग्दा वा गम्भीर बिरामी पर्दा कोरियाभर नि:शुल्क डायल गर्ने आपतकालीन नम्बर।",
        scripts = listOf(
            HelplineScript(
                situationKo = "사람이 다쳤어요 (구급차 요청)",
                situationEn = "Medical Injury / Request Ambulance",
                situationNe = "कोही घाइते भयो (एम्बुलेन्स बोलाउने)",
                scriptKo = "여보세요, 사람이 크게 다쳤어요. 빨리 구급차 좀 보내주세요. 여기는 [회사/집 주소]입니다.",
                scriptRoman = "Yeoboseyo, sarami keuge dachyeosseoyo. Ppalli gugeupcha jom bonaejuseyo. Yeogineun [juso]imnida.",
                scriptEn = "Hello, someone is seriously injured. Please send an ambulance quickly. The address is [address].",
                scriptNe = "नमस्कार, यहाँ मान्छे गम्भीर घाइते भयो। छिटो एम्बुलेन्स पठाइदिनुहोस्। ठेगाना [ठेगाना] हो।"
            ),
            HelplineScript(
                situationKo = "화재 신고",
                situationEn = "Report a Fire",
                situationNe = "आगलागीको खबर गर्ने",
                scriptKo = "여기에 불이 났어요! 지금 연기가 많이 나고 있어요. 주소는 [주소]입니다.",
                scriptRoman = "Yeogie buri nasseoyo! Jigeum yeongiga mani nago isseoyo. Jusoneun [juso]imnida.",
                scriptEn = "There is a fire here! Heavy smoke is coming out now. The address is [address].",
                scriptNe = "यहाँ आगो लागेको छ! अहिले धेरै धुवाँ आइरहेको छ। ठेगाना [ठेगाना] हो।"
            ),
            HelplineScript(
                situationKo = "통역 요청",
                situationEn = "Ask for Language Interpretation",
                situationNe = "दोभाषे (नेपाली/अंग्रेजी) माग्ने",
                scriptKo = "한국어를 잘 못해요. 네팔어 통역사 연결해 주세요.",
                scriptRoman = "Hangugeoreul jal motaeyo. Nepareo tongyeoksa yeongyeolhae juseyo.",
                scriptEn = "I don't speak Korean well. Please connect a Nepali interpreter.",
                scriptNe = "मलाई कोरियन भाषा राम्रो आउँदैन। कृपया नेपाली दोभाषे (इन्टरप्रेटर) जोडिदिनुहोस्।"
            )
        )
    ),
    KoreanHelplineEntry(
        id = "HLP-112",
        number = "112",
        category = HelplineCategory.EMERGENCY,
        titleKo = "112 경찰 범죄 · 사건 · 분실 신고",
        titleEn = "112 Police Emergency",
        titleNe = "११२ प्रहरी आपतकालीन सेवा",
        hours = "24 Hours (Free)",
        languages = "Korean + English / Interpretation Service",
        descKo = "폭행, 도난, 교통사고, 위협, 사기 등 경찰의 긴급 도움이 필요할 때 신고하는 번호입니다.",
        descEn = "24/7 police hotline for crime, theft, assault, traffic accidents, or urgent threats.",
        descNe = "चोरी, कुटपिट, सवारी दुर्घटना, धम्की वा आपराधिक घटना हुँदा प्रहरी बोलाउने २४ घण्टे नम्बर।",
        scripts = listOf(
            HelplineScript(
                situationKo = "경찰 도움 요청",
                situationEn = "Request Urgent Police Help",
                situationNe = "प्रहरीको तुरुन्त मद्दत माग्ने",
                scriptKo = "경찰관님, 지금 도움이 필요해요. 여기는 [장소/근처 건물] 앞입니다. 빨리 와 주세요.",
                scriptRoman = "Gyeongchalgwannim, jigeum doumi piryohaeyo. Yeogineun [jangso] apimnida. Ppalli wa juseyo.",
                scriptEn = "Officer, I need help right now. I am in front of [landmark/address]. Please come quickly.",
                scriptNe = "प्रहरी ज्यू, मलाई अहिले मद्दत चाहियो। म [ठाउँ/भवन] को अगाडि छु। छिटो आउनुहोस्।"
            ),
            HelplineScript(
                situationKo = "여권·신분증 분실 신고",
                situationEn = "Lost Wallet, Passport, or ARC",
                situationNe = "पर्स, पासपोर्ट वा कार्ड हराएको",
                scriptKo = "지갑하고 외국인등록증을 잃어버렸어요. 분실 신고하고 싶어요.",
                scriptRoman = "Jigapago oegugindeungnokjeungeul ireobeoryeosseoyo. Bunsil singohago sipeoyo.",
                scriptEn = "I lost my wallet and Alien Registration Card. I want to file a lost-item report.",
                scriptNe = "मेरो पर्स र विदेशी दर्ता कार्ड हरायो। हराएको रिपोर्ट दर्ता गर्न चाहन्छु।"
            )
        )
    ),
    KoreanHelplineEntry(
        id = "HLP-1345",
        number = "1345",
        category = HelplineCategory.VISA_LABOR,
        titleKo = "1345 출입국·외국인 종합안내센터",
        titleEn = "1345 Immigration Contact Center",
        titleNe = "१३४५ अध्यागमन तथा विदेशी सहायता केन्द्र",
        hours = "Weekdays 09:00 – 22:00",
        languages = "20 Languages including Nepali (after 18:00 KO/EN/ZH)",
        descKo = "비자 연장, 체류 기간, 사업장 변경 절차, 외국인등록증, 출입국 예약을 안내합니다.",
        descEn = "Official helpline for visas, extensions, Alien Registration Card rules, and immigration questions.",
        descNe = "भिसा थप्ने, बसाइँ अवधि, कम्पनी परिवर्तन नियम र विदेशी दर्ता कार्डबारे जानकारी दिने सरकारी नम्बर।",
        scripts = listOf(
            HelplineScript(
                situationKo = "네팔어 상담 연결 및 비자 문의",
                situationEn = "Connect Nepali Advisor & Ask About Visa",
                situationNe = "नेपाली भाषामा भिसा सम्बन्धी सोध्ने",
                scriptKo = "안녕하세요. 네팔어 상담 연결 부탁드립니다. 비자 연장 서류가 궁금해요.",
                scriptRoman = "Annyeonghaseyo. Nepareo sangdam yeongyeol butakdeurimnida. Bija yeonjang seoryuga gunggeumhaeyo.",
                scriptEn = "Hello. Please connect me to Nepali counseling. I have a question about visa extension documents.",
                scriptNe = "नमस्कार। कृपया नेपाली भाषाको परामर्शदातासँग जोडिदिनुहोस्। भिसा थप्ने कागजातबारे सोध्नुपर्ने थियो।"
            ),
            HelplineScript(
                situationKo = "주소 변경 신고 문의",
                situationEn = "Report Change of Residence Address",
                situationNe = "कोठा/ठेगाना सरेको खबर गर्ने",
                scriptKo = "이번에 이사를 해서 체류지 변경 신고를 하려고 하는데 어떻게 하나요?",
                scriptRoman = "Ibeone isareul haeseo cheryuji byeongyeong singoreul haryeogo haneunde eotteoke hanayo?",
                scriptEn = "I moved to a new house and want to report my address change within 14 days. How do I do it?",
                scriptNe = "म नयाँ कोठामा सरेको छु र १४ दिनभित्र ठेगाना परिवर्तन दर्ता गर्न चाहन्छु, कसरी गर्ने होला?"
            )
        )
    ),
    KoreanHelplineEntry(
        id = "HLP-1350",
        number = "1350",
        category = HelplineCategory.VISA_LABOR,
        titleKo = "1350 고용노동부 고객상담센터",
        titleEn = "1350 Ministry of Employment & Labor",
        titleNe = "१३५० श्रम तथा रोजगार मन्त्रालय",
        hours = "Weekdays 09:00 – 18:00",
        languages = "Korean + Foreign Language Support",
        descKo = "임금 체불, 최저임금, 퇴직금 미지급, 부당 해고, 근로기준법 위반 상담을 도와줍니다.",
        descEn = "Report unpaid wages, unpaid overtime, withheld severance pay (퇴직금), or workplace abuse.",
        descNe = "तलब नपाएमा, ओभरटाइम वा उपदान (थ्वेजिक्गम) नदिएमा वा अन्याय भएमा उजुरी र सल्लाह लिने नम्बर।",
        scripts = listOf(
            HelplineScript(
                situationKo = "월급 · 퇴직금 미지급 상담",
                situationEn = "Unpaid Salary or Severance Pay",
                situationNe = "तलब वा उपदान नपाएको उजुरी",
                scriptKo = "회사에서 월급을 제때 주지 않았어요. 임금 체불 진정 상담을 받고 싶어요.",
                scriptRoman = "Hoesaeseo wolgeubeul jettae juji anasseoyo. Imgeum chebul jinjeong sangdameul batgo sipeoyo.",
                scriptEn = "My company has not paid my wages on time. I want counseling to file an unpaid wage claim.",
                scriptNe = "कम्पनीले मेरो तलब समयमा दिएन। म तलब नपाएको उजुरी र परामर्श लिन चाहन्छु।"
            )
        )
    ),
    KoreanHelplineEntry(
        id = "HLP-1577-0071",
        number = "1577-0071",
        category = HelplineCategory.VISA_LABOR,
        titleKo = "1577-0071 외국인력상담센터 (EPS)",
        titleEn = "1577-0071 Foreign Worker Counseling Center",
        titleNe = "१५७७-००७१ विदेशी श्रमिक सहायता केन्द्र (EPS)",
        hours = "Weekdays 09:00 – 18:00",
        languages = "16+ Languages including Nepali",
        descKo = "E-9 비자 근로자의 사업장 변경, 기숙사 문제, 근로 조건, 통역 상담을 전문으로 지원합니다.",
        descEn = "Dedicated EPS counseling center with Nepali counselors for job transfer rules, dorm issues, and labor disputes.",
        descNe = "नेपाली परामर्शदाता सहित EPS (E-9) श्रमिकहरूको कम्पनी परिवर्तन, होस्टेल समस्या र भाषा अनुवाद सहायता।",
        scripts = listOf(
            HelplineScript(
                situationKo = "사업장 변경 · 공장 문제 상담",
                situationEn = "Workplace Change & Factory Problem",
                situationNe = "कम्पनी परिवर्तन वा कामको समस्या",
                scriptKo = "네팔어 상담사분 부탁드립니다. 사업장 변경 절차 때문에 전화드렸어요.",
                scriptRoman = "Nepareo sangdamsabun butakdeurimnida. Saeopjang byeongyeong jeolcha ttaemune jeonhwadeuryeosseoyo.",
                scriptEn = "May I speak with a Nepali counselor? I am calling regarding workplace change procedures.",
                scriptNe = "कृपया नेपाली परामर्शदातासँग कुरा गराइदिनुहोस्। कम्पनी परिवर्तन प्रक्रियाबारे बुझ्न फोन गरेको हुँ।"
            )
        )
    ),
    KoreanHelplineEntry(
        id = "HLP-1544-0600",
        number = "1588-0075",
        category = HelplineCategory.VISA_LABOR,
        titleKo = "1588-0075 근로복지공단 (산재 보험)",
        titleEn = "1588-0075 Industrial Accident Compensation (COMWEL)",
        titleNe = "१५८८-००७५ औद्योगिक दुर्घटना बिमा (सान्जे)",
        hours = "Weekdays 09:00 – 18:00",
        languages = "Korean + Interpretation Support",
        descKo = "작업 중 다치거나 병이 났을 때 산재 치료비와 휴업급여 신청 방법을 안내합니다.",
        descEn = "Guidance for Industrial Accident Insurance (산재보험) covering hospital treatment and lost wages after a work injury.",
        descNe = "काम गर्दा चोट लागेमा अस्पतालको उपचार खर्च र बिरामी तलब (सान्जे बिमा) आवेदन गर्ने जानकारी केन्द्र।",
        scripts = listOf(
            HelplineScript(
                situationKo = "산재 신청 문의",
                situationEn = "Ask About Workplace Injury Claim",
                situationNe = "काममा चोट लागेर सान्जे दाबी सोध्ने",
                scriptKo = "공장에서 일하다가 다쳤어요. 산재 보험 신청 방법을 알려주세요.",
                scriptRoman = "Gongjangeseo ilhadaga dachyeosseoyo. Sanjae boheom sincheong bangbeobeul allyeojuseyo.",
                scriptEn = "I was injured while working at the factory. Please tell me how to apply for industrial accident insurance.",
                scriptNe = "म कारखानामा काम गर्दा घाइते भएँ। कृपया औद्योगिक दुर्घटना बिमा (सान्जे) कसरी आवेदन गर्ने भनिदिनुहोस्।"
            )
        )
    ),
    KoreanHelplineEntry(
        id = "HLP-1577-1000",
        number = "1577-1000",
        category = HelplineCategory.DAILY_MEDICAL,
        titleKo = "1577-1000 국민건강보험 외국인 상담",
        titleEn = "1577-1000 National Health Insurance (NHIS)",
        titleNe = "१५७७-१००० राष्ट्रिय स्वास्थ्य बिमा कार्यालय",
        hours = "Weekdays 09:00 – 18:00",
        languages = "English, Chinese, Vietnamese, Uzbek (Foreign Desk 033-811-2000)",
        descKo = "건강보험 자격, 보험료 납부, 피부양자, 자동이체, 건강검진 안내를 받을 수 있습니다.",
        descEn = "Check National Health Insurance coverage, monthly bills, auto-pay, and free biennial health checkups.",
        descNe = "स्वास्थ्य बिमा दर्ता, मासिक बिल भुक्तानी र नि:शुल्क स्वास्थ्य जाँचबारे सोधपुछ गर्ने नम्बर।",
        scripts = listOf(
            HelplineScript(
                situationKo = "건강보험료 · 검진 문의",
                situationEn = "Ask About Monthly Insurance Bill or Checkup",
                situationNe = "स्वास्थ्य बिमा बिल वा जाँच सोध्ने",
                scriptKo = "건강보험료 납부 확인하고 무료 건강검진 대상인지 알고 싶어요.",
                scriptRoman = "Geongangboheomnyo napbu hwaginhago muryo geonganggeomjin daesanginji algo sipeoyo.",
                scriptEn = "I want to verify my health insurance payment and check if I am eligible for a free health checkup.",
                scriptNe = "म स्वास्थ्य बिमा तिरेको पुष्टि गर्न र नि:शुल्क स्वास्थ्य जाँच पाउँछु कि जान्न चाहन्छु।"
            )
        )
    ),
    KoreanHelplineEntry(
        id = "HLP-1339",
        number = "1339",
        category = HelplineCategory.DAILY_MEDICAL,
        titleKo = "1339 질병관리청 · 응급 의료 상담",
        titleEn = "1339 Disease Control & Medical Advice",
        titleNe = "१३३९ स्वास्थ्य तथा रोग नियन्त्रण परामर्श",
        hours = "24 Hours",
        languages = "Korean + Foreign Language Support via 1339 / 119",
        descKo = "갑작스러운 발열, 식중독, 감염병 증상이나 야간 문 연 병원·약국 안내를 받을 때 이용합니다.",
        descEn = "24/7 advice for sudden fever, infectious symptoms, or finding open night clinics and pharmacies.",
        descNe = "अचानक ज्वरो आउँदा, संक्रामक लक्षण देखिँदा वा राति खुलेको अस्पताल र फार्मेसी खोज्न फोन गर्ने नम्बर।",
        scripts = listOf(
            HelplineScript(
                situationKo = "야간 병원 · 약국 찾기",
                situationEn = "Find Open Night Clinic or Pharmacy",
                situationNe = "राति खुलेको अस्पताल वा औषधि पसल सोध्ने",
                scriptKo = "열이 많이 나고 목이 아파요. 지금 이 근처에 문 연 병원이나 약국이 있나요?",
                scriptRoman = "Yeori mani nago mogi apayo. Jigeum i geuncheoe mun yeon byeongwonina yakgugi innayo?",
                scriptEn = "I have a high fever and sore throat. Is there a hospital or pharmacy open nearby right now?",
                scriptNe = "मलाई उच्च ज्वरो छ र घाँटी दुखेको छ। अहिले नजिकै कुनै अस्पताल वा फार्मेसी खुलेको छ?"
            )
        )
    ),
    KoreanHelplineEntry(
        id = "HLP-120",
        number = "120",
        category = HelplineCategory.DAILY_MEDICAL,
        titleKo = "120 다산콜센터 (생활 · 교통 · 통역)",
        titleEn = "120 Municipal / Dasan Call Center",
        titleNe = "१२० दासान कल सेन्टर (जीवन र यातायात सहायता)",
        hours = "Daily 09:00 – 18:00 (24h Korean)",
        languages = "English, Chinese, Japanese, Vietnamese, Mongolian (via 02-120)",
        descKo = "대중교통 분실물, 쓰레기 배출 요일, 수도·도로 불편, 지역 민원 등 생활 정보를 안내합니다.",
        descEn = "Local city help for subway/bus lost items, trash rules, water/road issues, and municipal info.",
        descNe = "बस/सबवेमा सामान हराउँदा, फोहोर फाल्ने नियम, पानी वा शहरको दैनिक जानकारी पाउने हेल्पलाइन।",
        scripts = listOf(
            HelplineScript(
                situationKo = "지하철 · 버스 분실물 문의",
                situationEn = "Lost Item on Bus or Subway",
                situationNe = "बस वा रेलमा सामान छुटेको सोध्ने",
                scriptKo = "방금 지하철에 가방을 두고 내렸어요. 분실물 센터 번호 좀 알려주세요.",
                scriptRoman = "Banggeum jihacheore gabangeul dugo naeryeosseoyo. Bunsilmul senteo beonho jom allyeojuseyo.",
                scriptEn = "I just left my bag on the subway. Could you tell me the lost-and-found office number?",
                scriptNe = "मैले भर्खरै मेट्रोमा मेरो झोला छोडेर ओर्लिएँ। कृपया सामान खोज्ने केन्द्रको नम्बर दिनुहोस्।"
            )
        )
    ),
    KoreanHelplineEntry(
        id = "HLP-1330",
        number = "1330",
        category = HelplineCategory.DAILY_MEDICAL,
        titleKo = "1330 한국 관광 통역 안내",
        titleEn = "1330 24h Travel & Interpretation Hotline",
        titleNe = "१३३० २४ घण्टे यात्रा तथा अनुवाद सेवा",
        hours = "24 Hours",
        languages = "Korean, English, Japanese, Chinese, Vietnamese, Thai, Malay/Indonesian, Russian",
        descKo = "기차·버스 시간표, 길 찾기, 식당·택시 기사님과의 간단한 전화 통역이 필요할 때 매우 유용합니다.",
        descEn = "24/7 free hotline for directions, transit help, and quick live 3-way phone translation with taxi drivers or shops.",
        descNe = "बाटो सोध्न, गाडी/रेलको जानकारी लिन वा ट्याक्सी र पसलमा फोनबाट अनुवाद (ट्रान्सलेसन) मद्दत लिन उपयोगी।",
        scripts = listOf(
            HelplineScript(
                situationKo = "기사님 · 직원과 전화 통역 부탁",
                situationEn = "Ask for Quick Live Phone Interpretation",
                situationNe = "पसल वा ट्याक्सीमा फोनमा अनुवाद माग्ने",
                scriptKo = "죄송하지만 지금 택시 기사님하고 잠시 통역 좀 해 주실 수 있나요?",
                scriptRoman = "Joesonghajiman jigeum taeksi gisanimhago jamsi tongyeok jom hae jusil su innayo?",
                scriptEn = "Excuse me, could you briefly translate between me and the taxi driver right now?",
                scriptNe = "माफ गर्नुहोला, के तपाईं अहिले ट्याक्सी ड्राइभर र मेरो बीचमा एकछिन अनुवाद गरिदिन सक्नुहुन्छ?"
            )
        )
    ),
    KoreanHelplineEntry(
        id = "HLP-1366",
        number = "1366",
        category = HelplineCategory.DAILY_MEDICAL,
        titleKo = "1366 여성 긴급전화 (폭력 · 성희롱 상담)",
        titleEn = "1366 Women's Emergency Hotline",
        titleNe = "१३६६ महिला तथा हिंसा आपतकालीन हेल्पलाइन",
        hours = "24 Hours",
        languages = "Korean, English + Foreign Language Counseling",
        descKo = "가정폭력, 직장 내 성희롱·성폭력 피해 시 24시간 비밀 보장 상담과 쉼터 연계를 지원합니다.",
        descEn = "24/7 confidential counseling, emergency shelter, and legal aid for domestic or workplace harassment/abuse.",
        descNe = "घरेलु वा कार्यस्थलको हिंसा र दुर्व्यवहार विरुद्ध २४ घण्टा गोप्य सल्लाह, सुरक्षित आश्रय र कानुनी मद्दत।",
        scripts = listOf(
            HelplineScript(
                situationKo = "긴급 보호 및 상담 요청",
                situationEn = "Confidential Protection & Counseling",
                situationNe = "सुरक्षा र गोप्य सल्लाह माग्ने",
                scriptKo = "직장에서 괴롭힘과 폭력을 당했어요. 안전한 곳에서 상담받고 싶습니다.",
                scriptRoman = "Jikjangeseo goeropimgwa pongnyeogeul danghaesseoyo. Anjeonhan goseseo sangdambatgo sipseumnida.",
                scriptEn = "I experienced harassment or violence. I want confidential counseling in a safe place.",
                scriptNe = "म कार्यस्थलमा दुर्व्यवहार वा हिंसामा परें। सुरक्षित ठाउँमा बसेर सल्लाह लिन चाहन्छु।"
            )
        )
    ),
    KoreanHelplineEntry(
        id = "HLP-110",
        number = "110",
        category = HelplineCategory.DAILY_MEDICAL,
        titleKo = "110 정부민원안내콜센터 (수어·공공 민원)",
        titleEn = "110 Government Civil Complaint Center",
        titleNe = "११० सरकारी प्रशासन तथा जनगुनासो केन्द्र",
        hours = "Weekdays 08:00 – 21:00",
        languages = "Korean + Multi-Agency Transfer",
        descKo = "어느 정부 기관에 전화해야 할지 모를 때 110에 걸면 해당 부서로 바로 연결해 줍니다.",
        descEn = "Not sure which Korean government office to call? Dial 110 and an agent transfers you directly.",
        descNe = "कुन सरकारी कार्यालयमा फोन गर्ने थाहा नभएमा ११० मा कल गर्दा ठीक विभागमा जोडिदिन्छ।",
        scripts = listOf(
            HelplineScript(
                situationKo = "담당 기관 연결 요청",
                situationEn = "Transfer to the Right Office",
                situationNe = "सही सरकारी कार्यालयमा जोड्न माग्ने",
                scriptKo = "[국민연금 / 세금 / 주민센터] 담당 부서로 연결해 주세요.",
                scriptRoman = "[Gungminyeongeum / Segeum / Juminseonteo] damdang buseoro yeongyeolhae juseyo.",
                scriptEn = "Please connect me to the office in charge of [pension / taxes / local district].",
                scriptNe = "कृपया मलाई [पेन्सन / कर / वडा कार्यालय] हेर्ने विभागमा जोडिदिनुहोस्।"
            )
        )
    )
)
