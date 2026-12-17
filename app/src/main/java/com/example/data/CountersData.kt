package com.example.data

data class CounterItem(
    val id: String,
    val number: Int,
    val unit: String,
    val title: String,
    val category: String, // "Sino-Korean" or "Native Korean"
    val ruleDescription: String,
    val forms: List<String>,
    val examples: List<Pair<String, String>>, // Korean to English/Nepali
    val specialNote: String = ""
)

object CountersData {

    val quickMapRules: List<Pair<String, String>> = listOf(
        Pair("General ordinary object", "개 (사과 한 개)"),
        Pair("People (सामान्य मानिस)", "명 / 사람 (학생 두 명 / 두 사람)"),
        Pair("Respectful people (मान्यजन)", "분 (선생님 두 분)"),
        Pair("Animals (जनावर/चरा/माछा)", "마리 (고양이 세 마리)"),
        Pair("Books / volumes (किताब/कापी)", "권 (책 두 권)"),
        Pair("Flat / thin objects (कागज/टिकट/पाना)", "장 (종이 두 장)"),
        Pair("Long / thin handheld (कलम/सलाई/हातहतियार)", "자루 (연필 두 자루 / 톱 세 자루)"),
        Pair("Machines / vehicles (गाडी/मेसिन/उपकरण)", "대 (자동차 두 대 / 컴퓨터 세 대)"),
        Pair("Separate buildings / structural units", "동 (비닐하우스 두 동 / 101동)"),
        Pair("Pairs (जोडा: जुत्ता/मोजा/पन्जा)", "켤레 (신발 한 켤레 / 양말 두 켤레)"),
        Pair("Clothing outfits (कपडाको सेट)", "벌 (옷 한 벌 / 정장 두 벌)"),
        Pair("Flowers (फूलको थुङ्गा)", "송이 (장미 한 송이)"),
        Pair("Trees / plants (रूख/बिरुवा)", "그루 (나무 두 그루)"),
        Pair("Houses / structures (घर)", "채 (집 한 채 / 한옥 세 채)"),
        Pair("Bowls / servings (कचौरा/थाली)", "그릇 (밥 한 그릇 / 라면 두 그릇)"),
        Pair("Pieces / slices (टुक्रा)", "조각 (케이크 두 조각 / 피자 세 조각)"),
        Pair("Bags / packets (झोला/प्याकेट)", "봉지 (과자 두 봉지 / 라면 세 봉지)"),
        Pair("Cartons / packs (कार्टुन/प्याक)", "팩 (우유 한 팩 / 주스 두 팩)"),
        Pair("Cans (क्यान)", "캔 (콜라 한 캔 / 음료수 세 캔)"),
        Pair("Boxes (बाकस/पेटी)", "상자 (사과 한 상자)"),
        Pair("Containers / tubs (ठूलो डिब्बा/ड्रम)", "통 (김치 한 통 / 페인트 세 통)"),
        Pair("Trays / flat units (ट्रे/ब्लक)", "판 (달걀 한 판 / 두부 두 판)"),
        Pair("Months as a period (महिना अवधि)", "달 (한 달 동안)"),
        Pair("Number of times (पटक/चोटी)", "번 (한 번 해 보세요)"),
        Pair("Clock hours (घण्टा बजे)", "시 (세 시에 만나요)"),
        Pair("Age (उमेर वर्ष)", "살 (스무 살)"),
        Pair("Types / kinds (प्रकार/किसिम)", "가지 (두 가지 방법)"),
        Pair("Duration in hours (घण्टा अवधि)", "시간 (두 시간 동안)"),
        Pair("Servings / portions (व्यक्ति भाग)", "인분 (삼겹살 이 인분)"),
        Pair("Kimbap rolls / lines (रोल/लाइन)", "줄 (김밥 두 줄)"),
        Pair("Nights stayed (रात बास)", "박 (이 박 삼 일)"),
        Pair("Pills / berries / eggs (गोली/दाना)", "알 (약 두 알)"),
        Pair("Ships / boats (जहाज/डुङ्गा)", "척 (배 한 척)"),
        Pair("Letters / calls / melons (चिठी/कल)", "통 (전화 한 통 / 수박 한 통)"),
        Pair("Cabbage heads / plants (बन्दा/बिरुवा)", "포기 (배추 세 포기)"),
        Pair("Bouquets / bundles (गुच्छा/मुठा)", "다발 (꽃 한 다발)"),
        Pair("Places / spots (ठाउँहरू)", "군데 (세 군데)"),
        Pair("Boxes / packs (सिगरेट/सलाई बट्टा)", "갑 (담배 한 갑)")
    )

    val sinoKoreanCounters: List<CounterItem> by lazy {
        listOf(
            CounterItem(
                id = "sino_1",
                number = 1,
                unit = "분",
                title = "1. Minutes — 분 (मिनेट)",
                category = "Sino-Korean",
                ruleDescription = "Minutes use Sino-Korean numbers.",
                forms = listOf("1분 → 일 분", "10분 → 십 분"),
                examples = listOf(
                    "10분 걸려요." to "It takes 10 minutes (१० मिनेट लाग्छ)",
                    "5분만 기다려 주세요." to "Please wait just 5 minutes (कृपया ५ मिनेट पर्खनुहोस्)"
                )
            ),
            CounterItem(
                id = "sino_2",
                number = 2,
                unit = "초",
                title = "2. Seconds — 초 (सेकेन्ड)",
                category = "Sino-Korean",
                ruleDescription = "Seconds use Sino-Korean numbers.",
                forms = listOf("1초 → 일 초", "30초 → 삼십 초"),
                examples = listOf(
                    "10초만 기다려 주세요." to "Please wait 10 seconds (१० सेकेन्ड पर्खनुहोस्)",
                    "5초 후에 시작해요." to "We start in 5 seconds (५ सेकेन्डपछि सुरु हुन्छ)"
                )
            ),
            CounterItem(
                id = "sino_3",
                number = 3,
                unit = "개월",
                title = "3. Months as a duration — 개월 (महिनाको अवधि)",
                category = "Sino-Korean",
                ruleDescription = "When talking about a period/duration of months, use Sino-Korean numbers.",
                forms = listOf("1개월 → 일 개월", "6개월 → 육 개월"),
                examples = listOf(
                    "6개월 동안 공부했어요." to "I studied for 6 months (मैले ६ महिना अध्ययन गरेँ)",
                    "3개월 후에 만나요." to "Let's meet after 3 months (३ महिनापछि भेटौँ)"
                )
            ),
            CounterItem(
                id = "sino_4",
                number = 4,
                unit = "일",
                title = "4. Dates — 일 (गते / मिति / दिन)",
                category = "Sino-Korean",
                ruleDescription = "Dates use Sino-Korean numbers.",
                forms = listOf("1일 → 일일", "5일 → 오일", "15일 → 십오일", "25일 → 이십오일"),
                examples = listOf(
                    "5월 10일" to "May 10 (मे १०)",
                    "10월 7일" to "October 7 (अक्टोबर ७)"
                )
            ),
            CounterItem(
                id = "sino_5",
                number = 5,
                unit = "월",
                title = "5. Months — 월 (क्यालेन्डर महिना)",
                category = "Sino-Korean",
                ruleDescription = "Calendar months use Sino-Korean numbers (6월 = 유월, 10월 = 시월).",
                forms = listOf("1월 → 일월 (January)", "3월 → 삼월 (March)", "10월 → 시월 (October)", "12월 → 십이월 (December)"),
                examples = listOf(
                    "3월에 시작해요." to "It starts in March (मार्चमा सुरु हुन्छ)",
                    "12월에 한국에 가요." to "I go to Korea in December (डिसेम्बरमा कोरिया जान्छु)"
                )
            ),
            CounterItem(
                id = "sino_6",
                number = 6,
                unit = "년",
                title = "6. Years — 년 (वर्ष / साल)",
                category = "Sino-Korean",
                ruleDescription = "Years use Sino-Korean numbers.",
                forms = listOf("2026년 → 이천이십육 년", "2027년 → 이천이십칠 년"),
                examples = listOf(
                    "2026년에 졸업했어요." to "I graduated in 2026 (सन् २०२६ मा स्नातक गरेँ)",
                    "2027년에 한국에 갈 거예요." to "I will go to Korea in 2027 (सन् २०२७ मा कोरिया जानेछु)"
                )
            ),
            CounterItem(
                id = "sino_7",
                number = 7,
                unit = "세",
                title = "7. Age (Formal/Official) — 세 (वर्ष उमेर)",
                category = "Sino-Korean",
                ruleDescription = "Formal, official, or written age uses Sino-Korean numbers.",
                forms = listOf("20세 → 이십 세", "25세 → 이십오 세"),
                examples = listOf(
                    "18세 이상" to "18 years old or older (१८ वर्ष वा सोभन्दा माथि)",
                    "20세 미만" to "Under 20 years old (२० वर्ष मुनि)"
                ),
                specialNote = "⚠️ Everyday conversation uses Native Korean + 살 (20살 → 스무 살, 22살 → 스물두 살, 25살 → 스물다섯 살). Formal/official uses 20세 → 이십 세."
            ),
            CounterItem(
                id = "sino_8",
                number = 8,
                unit = "층",
                title = "8. Floors — 층 (तल्ला)",
                category = "Sino-Korean",
                ruleDescription = "Building floors use Sino-Korean numbers.",
                forms = listOf("1층 → 일 층", "5층 → 오 층", "10층 → 십 층"),
                examples = listOf(
                    "3층에 있어요." to "It's on the 3rd floor (तेस्रो तल्लामा छ)",
                    "5층으로 올라가세요." to "Go up to the 5th floor (पाँचौँ तल्लामा उक्लिनुहोस्)"
                )
            ),
            CounterItem(
                id = "sino_9",
                number = 9,
                unit = "호",
                title = "9. Room numbers — 호 (कोठा नम्बर)",
                category = "Sino-Korean",
                ruleDescription = "Room numbers use Sino-Korean numbers.",
                forms = listOf("101호 → 백일 호", "203호 → 이백삼 호", "502호 → 오백이 호"),
                examples = listOf(
                    "203호에 살아요." to "I live in room 203 (२०३ नम्बर कोठामा बस्छु)",
                    "501호로 가세요." to "Go to room 501 (५०१ नम्बर कोठामा जानुहोस्)"
                )
            ),
            CounterItem(
                id = "sino_10",
                number = 10,
                unit = "번",
                title = "10. Bus numbers — 번 (बस नम्बर)",
                category = "Sino-Korean",
                ruleDescription = "Bus numbers use Sino-Korean numbers.",
                forms = listOf("1번 버스 → 일 번 버스", "100번 버스 → 백 번 버스", "700번 버스 → 칠백 번 버스"),
                examples = listOf(
                    "10번 버스를 타세요." to "Take bus number 10 (१० नम्बर बस चढ्नुहोस्)",
                    "5번 버스가 와요." to "Bus number 5 is coming (५ नम्बर बस आउँदैछ)"
                )
            ),
            CounterItem(
                id = "sino_11",
                number = 11,
                unit = "호선",
                title = "11. Subway lines — 호선 (सबवे लाइन)",
                category = "Sino-Korean",
                ruleDescription = "Subway lines use Sino-Korean numbers.",
                forms = listOf("1호선 → 일 호선", "2호선 → 이 호선", "9호선 → 구 호선"),
                examples = listOf(
                    "2호선을 타세요." to "Take Line 2 (२ नम्बर सबवे लाइन चढ्नुहोस्)",
                    "1호선으로 갈아타세요." to "Transfer to Line 1 (१ नम्बर लाइनमा ट्रान्सफर गर्नुहोस्)"
                )
            ),
            CounterItem(
                id = "sino_12",
                number = 12,
                unit = "번",
                title = "12. Train numbers — 번 (रेल नम्बर)",
                category = "Sino-Korean",
                ruleDescription = "Train numbers use Sino-Korean numbers.",
                forms = listOf("101번 → 백일 번", "500번 → 오백 번"),
                examples = listOf(
                    "101번 열차를 타세요." to "Take train number 101 (१०१ नम्बर रेल चढ्नुहोस्)",
                    "500번 열차가 출발해요." to "Train number 500 is departing (५०० नम्बर रेल छुट्दैछ)"
                )
            ),
            CounterItem(
                id = "sino_13",
                number = 13,
                unit = "번호",
                title = "13. Phone numbers — 번호 (फोन नम्बर)",
                category = "Sino-Korean",
                ruleDescription = "Phone numbers are read digit by digit using Sino-Korean numbers.",
                forms = listOf("010 → 공일공", "1234 → 일이삼사"),
                examples = listOf(
                    "전화번호가 뭐예요?" to "What is your phone number? (फोन नम्बर के हो?)",
                    "제 전화번호는 010-1234-5678이에요." to "My phone number is 010-1234-5678"
                )
            ),
            CounterItem(
                id = "sino_14",
                number = 14,
                unit = "킬로미터",
                title = "14. Kilometers — 킬로미터 (किमी)",
                category = "Sino-Korean",
                ruleDescription = "Distances use Sino-Korean numbers.",
                forms = listOf("1킬로미터 → 일 킬로미터", "10킬로미터 → 십 킬로미터"),
                examples = listOf(
                    "5킬로미터 걸었어요." to "I walked 5 km (५ किमी हिँडेँ)",
                    "여기서 10킬로미터예요." to "It's 10 km from here (यहाँबाट १० किमी छ)"
                )
            ),
            CounterItem(
                id = "sino_15",
                number = 15,
                unit = "미터",
                title = "15. Meters — 미터 (मिटर)",
                category = "Sino-Korean",
                ruleDescription = "Meters use Sino-Korean numbers.",
                forms = listOf("1미터 → 일 미터", "10미터 → 십 미터", "100미터 → 백 미터"),
                examples = listOf(
                    "10미터 앞에 있어요." to "It's 10 meters ahead (१० मिटर अगाडि छ)",
                    "100미터 정도예요." to "It's about 100 meters (करिब १०० मिटर हो)"
                )
            ),
            CounterItem(
                id = "sino_16",
                number = 16,
                unit = "킬로그램",
                title = "16. Kilograms — 킬로그램 (किलोग्राम / केजी)",
                category = "Sino-Korean",
                ruleDescription = "Weight in kilograms uses Sino-Korean numbers.",
                forms = listOf("1킬로그램 → 일 킬로그램", "5킬로그램 → 오 킬로그램", "10킬로그램 → 십 킬로그램"),
                examples = listOf(
                    "5킬로그램이에요." to "It's 5 kg (५ केजी हो)",
                    "10킬로그램을 보냈어요." to "I sent 10 kg (१० केजी पठाएँ)"
                )
            ),
            CounterItem(
                id = "sino_17",
                number = 17,
                unit = "그램",
                title = "17. Grams — 그램 (ग्राम)",
                category = "Sino-Korean",
                ruleDescription = "Weight in grams uses Sino-Korean numbers.",
                forms = listOf("100그램 → 백 그램", "500그램 → 오백 그램"),
                examples = listOf(
                    "500그램 주세요." to "Please give me 500 grams (५०० ग्राम दिनुहोस्)",
                    "100그램만 필요해요." to "I only need 100 grams (१०० ग्राम मात्र चाहिन्छ)"
                )
            ),
            CounterItem(
                id = "sino_18",
                number = 18,
                unit = "도",
                title = "18. Temperature — 도 (तापक्रम / डिग्री)",
                category = "Sino-Korean",
                ruleDescription = "Temperature uses Sino-Korean numbers.",
                forms = listOf("1도 → 일 도", "10도 → 십 도", "30도 → 삼십 도"),
                examples = listOf(
                    "오늘 30도예요." to "It's 30°C today (आज ३० डिग्री छ)",
                    "영하 5도예요." to "It's -5°C (माइनस ५ डिग्री छ)"
                )
            ),
            CounterItem(
                id = "sino_19",
                number = 19,
                unit = "퍼센트 / %",
                title = "19. Percent — 퍼센트 / % (प्रतिशत)",
                category = "Sino-Korean",
                ruleDescription = "Percentages use Sino-Korean numbers.",
                forms = listOf("10% → 십 퍼센트", "50% → 오십 퍼센트", "100% → 백 퍼센트"),
                examples = listOf(
                    "할인율이 20%예요." to "The discount rate is 20% (छुट २०% छ)",
                    "50% 할인입니다." to "It's 50% off (५०% छुट हो)"
                )
            ),
            CounterItem(
                id = "sino_20",
                number = 20,
                unit = "원",
                title = "20. Money / prices — 원 (पैसा / मूल्य / वन)",
                category = "Sino-Korean",
                ruleDescription = "Money amounts and prices use Sino-Korean numbers (만, 십만, 백만, 천만, 억, 조).",
                forms = listOf("1,000원 → 천 원", "5,000원 → 오천 원", "10,000원 → 만 원", "50,000원 → 오만 원", "1,000,000원 → 백만 원"),
                examples = listOf(
                    "만 원이에요." to "It's 10,000 won (१०,००० वन हो)",
                    "오천 원 주세요." to "Please give me 5,000 won (५,००० वन दिनुहोस्)"
                )
            ),
            CounterItem(
                id = "sino_21",
                number = 21,
                unit = "더하기 / 곱하기",
                title = "21. Mathematical numbers — गणितीय गणना",
                category = "Sino-Korean",
                ruleDescription = "Mathematical calculations use Sino-Korean numbers.",
                forms = listOf("1 + 1 = 2 → 일 더하기 일은 이", "10 × 2 = 20 → 십 곱하기 이는 이십"),
                examples = listOf(
                    "일 더하기 이는 삼이에요." to "1 + 2 = 3 (१ जोड २ बराबर ३)",
                    "십에서 오를 빼면 오예요." to "10 minus 5 is 5 (१० बाट ५ घटाउँदा ५)"
                )
            ),
            CounterItem(
                id = "sino_22",
                number = 22,
                unit = "번",
                title = "22. Numbering — 번 (नम्बरिङ)",
                category = "Sino-Korean",
                ruleDescription = "When something is numbered, 번 commonly uses Sino-Korean numbers.",
                forms = listOf("1번 → 일 번", "2번 → 이 번", "10번 → 십 번"),
                examples = listOf(
                    "제가 1번이에요." to "I'm number 1 (म १ नम्बर हुँ)",
                    "10번을 선택하세요." to "Choose number 10 (१० नम्बर छनोट गर्नुहोस्)"
                )
            ),
            CounterItem(
                id = "sino_23",
                number = 23,
                unit = "위",
                title = "23. Rankings — 위 (स्थान / र्‍याङ्क)",
                category = "Sino-Korean",
                ruleDescription = "Rankings use Sino-Korean numbers.",
                forms = listOf("1위 → 일 위 (1st place)", "2위 → 이 위 (2nd place)", "3위 → 삼 위 (3rd place)"),
                examples = listOf(
                    "1위를 했어요." to "I came in 1st place (मैले पहिलो स्थान हासिल गरेँ)",
                    "2위를 했어요." to "I came in 2nd place (दोस्रो स्थान हासिल गरेँ)"
                )
            ),
            CounterItem(
                id = "sino_24",
                number = 24,
                unit = "인분",
                title = "24. Portions / Servings — 인분 (भाग / जनाको खाना)",
                category = "Sino-Korean",
                ruleDescription = "Restaurant portions per person use Sino-Korean numbers.",
                forms = listOf("1인분 → 일 인분", "2인분 → 이 인분", "3인분 → 삼 인분"),
                examples = listOf(
                    "삼겹살 이 인분 주세요." to "Two servings of pork belly, please (२ भाग साम्ग्योप्साल दिनुहोस्)",
                    "불고기 삼 인분 주문했어요." to "I ordered three servings of bulgogi (३ भाग बुल्गोगी अर्डर गरेँ)"
                )
            ),
            CounterItem(
                id = "sino_25",
                number = 25,
                unit = "주 / 주일",
                title = "25. Weeks — 주 / 주일 (हप्ता)",
                category = "Sino-Korean",
                ruleDescription = "Number of weeks uses Sino-Korean numbers.",
                forms = listOf("1주일 → 일 주일", "2주 → 이 주", "4주 → 사 주"),
                examples = listOf(
                    "이 주일 동안 휴가예요." to "It is a 2-week vacation (२ हप्ताको बिदा हो)",
                    "삼 주 후에 다시 올게요." to "I will come back in 3 weeks (३ हप्तापछि फेरि आउँछु)"
                )
            ),
            CounterItem(
                id = "sino_26",
                number = 26,
                unit = "박",
                title = "26. Nights (Travel / Stay) — 박 (रात बास)",
                category = "Sino-Korean",
                ruleDescription = "Hotel stays and trips count nights with Sino-Korean numbers + 박.",
                forms = listOf("1박 2일 → 일박 이일", "2박 3일 → 이박 삼일", "3박 4일 → 삼박 사일"),
                examples = listOf(
                    "부산으로 2박 3일 여행을 가요." to "Going to Busan for 2 nights 3 days (बुसान २ रात ३ दिनको यात्रा जाँदै छु)",
                    "호텔에서 일박을 묵었어요." to "I stayed one night at the hotel (होटलमा १ रात बसेँ)"
                )
            ),
            CounterItem(
                id = "sino_27",
                number = 27,
                unit = "회",
                title = "27. Rounds / Episodes / Times — 회 (पटक / भाग)",
                category = "Sino-Korean",
                ruleDescription = "Formal times, episodes, or rounds use Sino-Korean numbers.",
                forms = listOf("1회 → 일 회", "3회 → 삼 회", "10회 → 십 회"),
                examples = listOf(
                    "하루 삼 회 식후에 드세요." to "Take three times a day after meals (दिनको ३ पटक खानापछि खानुहोस्)",
                    "이번이 세 번째가 아니라 사 회째예요." to "This is the 4th time (यो चौथो पटक हो)"
                )
            ),
            CounterItem(
                id = "sino_28",
                number = 28,
                unit = "쪽 / 페이지",
                title = "28. Book Pages — 쪽 / 페이지 (पृष्ठ)",
                category = "Sino-Korean",
                ruleDescription = "Book page numbers use Sino-Korean numbers.",
                forms = listOf("10쪽 → 십 쪽", "25페이지 → 이십오 페이지"),
                examples = listOf(
                    "책 20쪽을 펴세요." to "Open page 20 of the book (किताबको २० पृष्ठ खोल्नुहोस्)",
                    "오십 페이지까지 읽었어요." to "I read up to page 50 (५० पृष्ठसम्म पढेँ)"
                )
            ),
            CounterItem(
                id = "sino_29",
                number = 29,
                unit = "과",
                title = "29. Chapters / Lessons — 과 (पाठ / अध्याय)",
                category = "Sino-Korean",
                ruleDescription = "Textbook lessons and chapters use Sino-Korean numbers.",
                forms = listOf("1과 → 일 과", "5과 → 오 과", "12과 → 십이 과"),
                examples = listOf(
                    "오늘은 5과를 공부할 거예요." to "Today we will study Lesson 5 (आज पाठ ५ पढ्नेछौँ)",
                    "10과 문법이 조금 어려워요." to "Lesson 10 grammar is a bit hard (पाठ १० को व्याकरण अलि गाह्रो छ)"
                )
            ),
            CounterItem(
                id = "sino_30",
                number = 30,
                unit = "학년",
                title = "30. School Grade — 학년 (कक्षा / वर्ष)",
                category = "Sino-Korean",
                ruleDescription = "School or university grade years use Sino-Korean numbers.",
                forms = listOf("1학년 → 일 학년", "3학년 → 삼 학년", "4학년 → 사 학년"),
                examples = listOf(
                    "제 동생은 중학교 이 학년이에요." to "My sibling is in middle school 2nd year (मेरो भाइ कक्षा ८ मा छ)",
                    "대학교 사 학년 때 졸업해요." to "You graduate in 4th year of college (विश्वविद्यालयको चौथो वर्षमा स्नातक हुन्छ)"
                )
            ),
            CounterItem(
                id = "sino_31",
                number = 31,
                unit = "평",
                title = "31. Floor Area — 평 (क्षेत्रफल एकाइ)",
                category = "Sino-Korean",
                ruleDescription = "Korean room/apartment size uses Sino-Korean numbers + 평 (~3.3 sq meters).",
                forms = listOf("10평 → 십 평", "24평 → 이십사 평", "32평 → 삼십이 평"),
                examples = listOf(
                    "이 원룸은 팔 평 정도예요." to "This studio room is about 8 pyeong (यो कोठा करिब ८ प्योङ छ)",
                    "새 아파트는 30평이에요." to "The new apartment is 30 pyeong (नयाँ अपार्टमेन्ट ३० प्योङ छ)"
                )
            ),
            CounterItem(
                id = "sino_32",
                number = 32,
                unit = "점",
                title = "32. Points / Score — 점 (अङ्क / स्कोर)",
                category = "Sino-Korean",
                ruleDescription = "Test scores and game points use Sino-Korean numbers.",
                forms = listOf("80점 → 팔십 점", "95점 → 구십오 점", "100점 → 백 점"),
                examples = listOf(
                    "시험에서 구십 점을 받았어요." to "I got 90 points on the exam (परीक्षामा ९० अङ्क पाएँ)",
                    "백 점 만점에 팔십오 점이에요." to "It's 85 out of 100 points (१०० मा ८५ अङ्क हो)"
                )
            ),
            CounterItem(
                id = "sino_33",
                number = 33,
                unit = "리터",
                title = "33. Liters — 리터 (लिटर)",
                category = "Sino-Korean",
                ruleDescription = "Liquid volume in liters uses Sino-Korean numbers.",
                forms = listOf("1리터 → 일 리터", "2리터 → 이 리터", "10리터 → 십 리터"),
                examples = listOf(
                    "생수 2리터짜리 두 병 샀어요." to "Bought two 2-liter bottles of water (२ लिटरको २ बोतल पानी किनेँ)",
                    "쓰레기봉투 20리터 주세요." to "Please give me 20-liter trash bags (२० लिटरको फोहोर झोला दिनुहोस्)"
                )
            ),
            CounterItem(
                id = "sino_34",
                number = 34,
                unit = "명 / 번 출구",
                title = "34. Subway Exits & Gates — 번 출구 (गेट / निकास)",
                category = "Sino-Korean",
                ruleDescription = "Subway exit numbers and boarding gates use Sino-Korean numbers.",
                forms = listOf("1번 출구 → 일 번 출구", "4번 출구 → 사 번 출구", "10번 게이트 → 십 번 게이트"),
                examples = listOf(
                    "강남역 3번 출구 앞에서 만나요." to "Let's meet in front of Exit 3 (निकास ३ अगाडि भेटौँ)",
                    "2번 출구로 나가면 약국이 있어요." to "Go out Exit 2 and there is a pharmacy (निकास २ बाट निस्कँदा औषधि पसल छ)"
                )
            ),
            CounterItem(
                id = "sino_35",
                number = 35,
                unit = "년 차",
                title = "35. Years of Experience — 년 차 (वर्ष अनुभव)",
                category = "Sino-Korean",
                ruleDescription = "Work or career tenure in years uses Sino-Korean numbers.",
                forms = listOf("1년 차 → 일 년 차", "3년 차 → 삼 년 차", "5년 차 → 오 년 차"),
                examples = listOf(
                    "저는 한국 생활 3년 차예요." to "I'm in my 3rd year living in Korea (म कोरिया बसेको तेस्रो वर्ष हो)",
                    "오 년 차 기술자라서 일을 잘해요." to "He has 5 years experience so he works well (५ वर्षको अनुभव भएकोले काम राम्रो गर्छ)"
                )
            )
        )
    }

    val nativeKoreanCounters: List<CounterItem> by lazy {
        listOf(
            CounterItem(
                id = "native_1",
                number = 1,
                unit = "개",
                title = "1. 개 — General Objects (सामान्य वस्तुहरू)",
                category = "Native Korean",
                ruleDescription = "Used for ordinary individual objects.",
                forms = listOf("사과 한 개 (1 apple)", "공 두 개 (2 balls)", "가방 세 개 (3 bags)", "의자 두 개 (2 chairs)", "휴대폰 한 개 (1 phone)"),
                examples = listOf(
                    "사과 두 개 주세요." to "Please give me two apples (२ वटा स्याउ दिनुहोस्)",
                    "가방이 세 개 있어요." to "There are three bags (३ वटा झोला छन्)"
                )
            ),
            CounterItem(
                id = "native_2",
                number = 2,
                unit = "명",
                title = "2. 명 — People (मानिस / जना)",
                category = "Native Korean",
                ruleDescription = "Used to count people.",
                forms = listOf("학생 두 명 (2 students)", "친구 세 명 (3 friends)", "직원 네 명 (4 employees)", "손님 다섯 명 (5 customers)", "노동자 두 명 (2 workers)"),
                examples = listOf(
                    "학생 세 명이 왔어요." to "Three students came (३ जना विद्यार्थी आए)",
                    "친구 두 명을 만났어요." to "I met two friends (२ जना साथीलाई भेटेँ)"
                )
            ),
            CounterItem(
                id = "native_3",
                number = 3,
                unit = "분",
                title = "3. 분 — People Respectful (मान्यजन / आदरार्थी जना)",
                category = "Native Korean",
                ruleDescription = "Used for people respectfully.",
                forms = listOf("선생님 두 분 (2 teachers)", "손님 세 분 (3 guests)", "어르신 네 분 (4 elders)", "사장님 두 분 (2 bosses)"),
                examples = listOf(
                    "손님 두 분이 오셨어요." to "Two guests came (२ जना पाहुना आउनुभयो)",
                    "선생님 세 분이 계세요." to "There are three teachers (३ जना शिक्षक हुनुहुन्छ)"
                )
            ),
            CounterItem(
                id = "native_4",
                number = 4,
                unit = "사람",
                title = "4. 사람 — People (मानिस / साधारण बोलिचाली)",
                category = "Native Korean",
                ruleDescription = "Used to count people in ordinary expressions.",
                forms = listOf("한 사람 (1 person)", "두 사람 (2 people)", "세 사람 (3 people)"),
                examples = listOf(
                    "두 사람이 왔어요." to "Two people came (२ जना मानिस आए)",
                    "한 사람만 필요해요." to "I only need one person (१ जना मानिस मात्र चाहिन्छ)"
                )
            ),
            CounterItem(
                id = "native_5",
                number = 5,
                unit = "마리",
                title = "5. 마리 — Animals (जनावर / पशुपक्षी / माछा)",
                category = "Native Korean",
                ruleDescription = "Used for animals, birds, fish, and insects.",
                forms = listOf("개 두 마리 (2 dogs)", "고양이 세 마리 (3 cats)", "새 네 마리 (4 birds)", "물고기 다섯 마리 (5 fish)", "소 두 마리 (2 cows)", "돼지 세 마리 (3 pigs)"),
                examples = listOf(
                    "강아지 두 마리가 있어요." to "There are two puppies (२ वटा छाउरा छन्)",
                    "고양이 세 마리를 키워요." to "I raise three cats (३ वटा बिरालो पालेको छु)"
                )
            ),
            CounterItem(
                id = "native_6",
                number = 6,
                unit = "잔",
                title = "6. 잔 — Cups / Glasses (कप / ग्लास)",
                category = "Native Korean",
                ruleDescription = "Used for drinks served in cups or glasses.",
                forms = listOf("커피 한 잔 (1 cup of coffee)", "물 두 잔 (2 glasses of water)", "차 세 잔 (3 cups of tea)", "주스 두 잔 (2 glasses of juice)"),
                examples = listOf(
                    "커피 두 잔 주세요." to "Two coffees, please (२ कप कफी दिनुहोस्)",
                    "물 한 잔 마셨어요." to "I drank a glass of water (१ ग्लास पानी पिएँ)"
                )
            ),
            CounterItem(
                id = "native_7",
                number = 7,
                unit = "병",
                title = "7. 병 — Bottles (बोतल)",
                category = "Native Korean",
                ruleDescription = "Used for things contained in bottles.",
                forms = listOf("물 두 병 (2 bottles of water)", "주스 세 병 (3 bottles of juice)", "소스 한 병 (1 bottle of sauce)"),
                examples = listOf(
                    "물 두 병 주세요." to "Please give me two bottles of water (२ बोतल पानी दिनुहोस्)",
                    "주스 세 병을 샀어요." to "I bought three bottles of juice (३ बोतल जुस किनेँ)"
                )
            ),
            CounterItem(
                id = "native_8",
                number = 8,
                unit = "권",
                title = "8. 권 — Books / Bound Volumes (किताब / कापी)",
                category = "Native Korean",
                ruleDescription = "Used for books and bound volumes.",
                forms = listOf("책 두 권 (2 books)", "소설 세 권 (3 novels)", "만화책 네 권 (4 comic books)", "사전 한 권 (1 dictionary)"),
                examples = listOf(
                    "책 두 권을 샀어요." to "I bought two books (२ वटा किताब किनेँ)",
                    "소설 세 권이 있어요." to "I have three novels (३ वटा उपन्यास छन्)"
                )
            ),
            CounterItem(
                id = "native_9",
                number = 9,
                unit = "장",
                title = "9. 장 — Flat / Thin Objects (पाना / प्रति / टिकट)",
                category = "Native Korean",
                ruleDescription = "FLAT + THIN objects (कागज, फोटो, टिकट, कार्ड, तन्ना).",
                forms = listOf("종이 두 장 (2 sheets of paper)", "사진 세 장 (3 photos)", "표 두 장 (2 tickets)", "카드 세 장 (3 cards)", "이불 두 장 (2 blankets)"),
                examples = listOf(
                    "종이 두 장 주세요." to "Please give me two sheets of paper (२ पाना कागज दिनुहोस्)",
                    "사진 세 장을 찍었어요." to "I took three photos (३ वटा फोटो खिचेँ)"
                )
            ),
            CounterItem(
                id = "native_10",
                number = 10,
                unit = "자루",
                title = "10. 자루 — Long / Thin Handheld Objects (लामो/पातलो हाते औजार)",
                category = "Native Korean",
                ruleDescription = "LONG + THIN + HANDHELD (कलम, सिसाकलम, ब्रस, कुचो, मैनबत्ती, चक्कु, बेल्चा, हथौडा, आरा).",
                forms = listOf("연필 두 자루 (2 pencils)", "펜 세 자루 (3 pens)", "칫솔 두 자루 (2 toothbrushes)", "칼 두 자루 (2 knives)", "삽 세 자루 (3 shovels)", "톱 세 자루 (3 saws)"),
                examples = listOf(
                    "연필 두 자루 주세요." to "Please give me two pencils (२ वटा पेन्सिल दिनुहोस्)",
                    "톱 세 자루가 있어요." to "There are three saws (३ वटा आरा छन्)"
                )
            ),
            CounterItem(
                id = "native_11",
                number = 11,
                unit = "대",
                title = "11. 대 — Machines / Vehicles / Equipment (गाडी / मेसिन / उपकरण)",
                category = "Native Korean",
                ruleDescription = "Used for vehicles, machines, and many electronic devices.",
                forms = listOf("자동차 두 대 (2 cars)", "버스 세 대 (3 buses)", "트럭 두 대 (2 trucks)", "컴퓨터 세 대 (3 computers)", "냉장고 두 대 (2 fridges)", "기계 네 대 (4 machines)"),
                examples = listOf(
                    "자동차 두 대가 있어요." to "There are two cars (२ वटा गाडी छन्)",
                    "컴퓨터 세 대를 샀어요." to "I bought three computers (३ वटा कम्प्युटर किनेँ)"
                )
            ),
            CounterItem(
                id = "native_12",
                number = 12,
                unit = "동",
                title = "12. 동 — Buildings / Separate Structures (भवन / टनेल / गोठ)",
                category = "Native Korean",
                ruleDescription = "One separate building/structural unit (अपार्टमेन्ट, कारखाना, ग्रिनहाउस, गोठ).",
                forms = listOf("아파트 101동 (Apt Building 101)", "공장 2동 (Factory Bldg 2)", "비닐하우스 한 동 (1 greenhouse)", "비닐하우스 두 동 (2 greenhouses)", "축사 세 동 (3 livestock bldgs)"),
                examples = listOf(
                    "101동에 살아요." to "I live in Building 101 (१०१ नम्बर भवनमा बस्छु)",
                    "비닐하우스 두 동이 있어요." to "There are two greenhouses (२ वटा टनेल छन्)"
                )
            ),
            CounterItem(
                id = "native_13",
                number = 13,
                unit = "켤레",
                title = "13. 켤레 — Pairs (जोडा: जुत्ता/मोजा/पन्जा)",
                category = "Native Korean",
                ruleDescription = "Used for things that naturally come as pairs.",
                forms = listOf("신발 한 켤레 (1 pair of shoes)", "양말 두 켤레 (2 pairs of socks)", "장갑 세 켤레 (3 pairs of gloves)", "스타킹 두 켤레 (2 pairs of stockings)"),
                examples = listOf(
                    "신발 한 켤레 샀어요." to "I bought one pair of shoes (१ जोडा जुत्ता किनेँ)",
                    "양말 두 켤레 주세요." to "Please give me two pairs of socks (२ जोडा मोजा दिनुहोस्)"
                )
            ),
            CounterItem(
                id = "native_14",
                number = 14,
                unit = "벌",
                title = "14. 벌 — Sets / Outfits of Clothing (कपडाको सेट)",
                category = "Native Korean",
                ruleDescription = "Used for a set or outfit of clothing.",
                forms = listOf("옷 한 벌 (1 set of clothes)", "정장 두 벌 (2 suits)", "한복 한 벌 (1 hanbok)", "작업복 두 벌 (2 work outfits)"),
                examples = listOf(
                    "옷 한 벌 샀어요." to "I bought one outfit (१ सेट कपडा किनेँ)",
                    "정장 두 벌이 있어요." to "I have two suits (२ वटा सुट छन्)"
                )
            ),
            CounterItem(
                id = "native_15",
                number = 15,
                unit = "송이",
                title = "15. 송이 — Flowers (फूलको थुङ्गा / झुप्पा)",
                category = "Native Korean",
                ruleDescription = "Used for individual flowers or flower clusters.",
                forms = listOf("장미 한 송이 (1 rose)", "꽃 두 송이 (2 flowers)", "튤립 세 송이 (3 tulips)", "국화 네 송이 (4 chrysanthemums)"),
                examples = listOf(
                    "장미 한 송이 주세요." to "Please give me one rose (१ थुङ्गा गुलाब दिनुहोस्)",
                    "꽃 세 송이를 샀어요." to "I bought three flowers (३ थुङ्गा फूल किनेँ)"
                )
            ),
            CounterItem(
                id = "native_16",
                number = 16,
                unit = "그루",
                title = "16. 그루 — Trees / Plants (रूख / बोटबिरुवा)",
                category = "Native Korean",
                ruleDescription = "Used mainly for trees and certain plants.",
                forms = listOf("나무 두 그루 (2 trees)", "소나무 세 그루 (3 pine trees)", "사과나무 두 그루 (2 apple trees)", "과일나무 네 그루 (4 fruit trees)"),
                examples = listOf(
                    "나무 두 그루가 있어요." to "There are two trees (२ वटा रूख छन्)",
                    "사과나무 세 그루를 심었어요." to "I planted three apple trees (३ वटा स्याउको रूख रोपेँ)"
                )
            ),
            CounterItem(
                id = "native_17",
                number = 17,
                unit = "채",
                title = "17. 채 — Houses / Structures (घर / भवन)",
                category = "Native Korean",
                ruleDescription = "Used mainly for houses and similar structures.",
                forms = listOf("집 한 채 (1 house)", "집 두 채 (2 houses)", "한옥 세 채 (3 traditional houses)", "별장 두 채 (2 villas)"),
                examples = listOf(
                    "집 한 채를 샀어요." to "I bought a house (१ वटा घर किनेँ)",
                    "한옥 두 채가 있어요." to "There are two traditional houses (२ वटा परम्परागत घर छन्)"
                )
            ),
            CounterItem(
                id = "native_18",
                number = 18,
                unit = "그릇",
                title = "18. 그릇 — Bowls / Servings (कचौरा / खानाको प्लेट)",
                category = "Native Korean",
                ruleDescription = "Used for bowls or food served in bowls.",
                forms = listOf("밥 한 그릇 (1 bowl of rice)", "국 두 그릇 (2 bowls of soup)", "라면 세 그릇 (3 bowls of ramen)", "찌개 한 그릇 (1 bowl of stew)"),
                examples = listOf(
                    "밥 한 그릇 주세요." to "One bowl of rice, please (१ कचौरा भात दिनुहोस्)",
                    "라면 두 그릇 먹었어요." to "I ate two bowls of ramen (२ कचौरा चाउचाउ खाएँ)"
                )
            ),
            CounterItem(
                id = "native_19",
                number = 19,
                unit = "조각",
                title = "19. 조각 — Pieces / Slices (टुक्रा / स्लाइस)",
                category = "Native Korean",
                ruleDescription = "Used for pieces or slices.",
                forms = listOf("케이크 두 조각 (2 pieces of cake)", "피자 세 조각 (3 slices of pizza)", "빵 두 조각 (2 pieces of bread)", "과일 두 조각 (2 pieces of fruit)"),
                examples = listOf(
                    "케이크 두 조각 주세요." to "Please give me two pieces of cake (२ टुक्रा केक दिनुहोस्)",
                    "피자 세 조각 먹었어요." to "I ate three slices of pizza (३ टुक्रा पिज्जा खाएँ)"
                )
            ),
            CounterItem(
                id = "native_20",
                number = 20,
                unit = "봉지",
                title = "20. 봉지 — Bags / Packets (प्लास्टिक झोला / प्याकेट)",
                category = "Native Korean",
                ruleDescription = "Used for things contained in bags or packets.",
                forms = listOf("과자 두 봉지 (2 bags of snacks)", "라면 세 봉지 (3 packets of ramen)", "설탕 두 봉지 (2 bags of sugar)", "쌀 한 봉지 (1 bag of rice)"),
                examples = listOf(
                    "과자 두 봉지 샀어요." to "I bought two bags of snacks (२ प्याकेट स्न्याक्स किनेँ)",
                    "라면 세 봉지 주세요." to "Please give me three packets of ramen (३ प्याकेट चाउचाउ दिनुहोस्)"
                )
            ),
            CounterItem(
                id = "native_21",
                number = 21,
                unit = "팩",
                title = "21. 팩 — Packs / Cartons (प्याक / कार्टुन)",
                category = "Native Korean",
                ruleDescription = "Used for packaged products, cartons, and packs.",
                forms = listOf("우유 한 팩 (1 carton of milk)", "주스 두 팩 (2 packs of juice)", "두부 세 팩 (3 packs of tofu)", "음료 두 팩 (2 packs of drinks)"),
                examples = listOf(
                    "우유 한 팩 주세요." to "Please give me one carton of milk (१ प्याक दूध दिनुहोस्)",
                    "주스 두 팩을 샀어요." to "I bought two packs of juice (२ प्याक जुस किनेँ)"
                )
            ),
            CounterItem(
                id = "native_22",
                number = 22,
                unit = "캔",
                title = "22. 캔 — Cans (क्यान)",
                category = "Native Korean",
                ruleDescription = "Used for things in metal cans.",
                forms = listOf("콜라 두 캔 (2 cans of cola)", "음료수 세 캔 (3 cans of drinks)", "참치 두 캔 (2 cans of tuna)"),
                examples = listOf(
                    "콜라 한 캔 주세요." to "One can of cola, please (१ क्यान कोक दिनुहोस्)",
                    "음료수 두 캔 샀어요." to "I bought two cans of drinks (२ क्यान पेय किनेँ)"
                )
            ),
            CounterItem(
                id = "native_23",
                number = 23,
                unit = "상자",
                title = "23. 상자 — Boxes (बाकस / पेटी)",
                category = "Native Korean",
                ruleDescription = "Used for boxes or boxfuls.",
                forms = listOf("사과 한 상자 (1 box of apples)", "선물 두 상자 (2 boxes of gifts)", "과자 세 상자 (3 boxes of snacks)"),
                examples = listOf(
                    "사과 한 상자를 샀어요." to "I bought one box of apples (१ पेटी स्याउ किनेँ)",
                    "선물 두 상자가 있어요." to "There are two gift boxes (२ वटा उपहार बाकस छन्)"
                )
            ),
            CounterItem(
                id = "native_24",
                number = 24,
                unit = "통",
                title = "24. 통 — Containers / Tubs (ठूलो भाँडो / बाल्टी / ड्रम)",
                category = "Native Korean",
                ruleDescription = "Used for larger containers, tubs, and buckets.",
                forms = listOf("김치 한 통 (1 container of kimchi)", "아이스크림 두 통 (2 tubs of ice cream)", "페인트 세 통 (3 cans of paint)", "세제 두 통 (2 containers of detergent)"),
                examples = listOf(
                    "김치 한 통 주세요." to "Please give me one container of kimchi (१ डिब्बा किम्छी दिनुहोस्)",
                    "페인트 두 통이 필요해요." to "I need two cans of paint (२ डिब्बा पेन्ट चाहिन्छ)"
                )
            ),
            CounterItem(
                id = "native_25",
                number = 25,
                unit = "판",
                title = "25. 판 — Trays / Flat Units (ट्रे / फ्ल्याट ब्लक)",
                category = "Native Korean",
                ruleDescription = "Used for items sold as a tray/block (अण्डाको क्रेट, टोफुको ब्लक).",
                forms = listOf("달걀 한 판 (1 tray of eggs / ३० वटा अण्डा)", "두부 두 판 (2 blocks of tofu)"),
                examples = listOf(
                    "달걀 한 판 주세요." to "Please give me one tray of eggs (१ क्रेट अण्डा दिनुहोस्)",
                    "달걀 두 판을 샀어요." to "I bought two trays of eggs (२ क्रेट अण्डा किनेँ)"
                )
            ),
            CounterItem(
                id = "native_26",
                number = 26,
                unit = "달",
                title = "26. 달 — Months as a Period (महिनाको अवधि / बोलिचाली)",
                category = "Native Korean",
                ruleDescription = "Everyday spoken Korean commonly uses Native Korean numbers + 달 (한 달, 두 달, 세 달).",
                forms = listOf("한 달 (1 month)", "두 달 (2 months)", "세 달 (3 months)", "여섯 달 (6 months)"),
                examples = listOf(
                    "한 달 동안 공부했어요." to "I studied for one month (१ महिना अध्ययन गरेँ)",
                    "세 달 후에 만나요." to "Let's meet after three months (३ महिनापछि भेटौँ)"
                ),
                specialNote = "Everyday spoken: 세 달 (natural). Formal/written: 3개월."
            ),
            CounterItem(
                id = "native_27",
                number = 27,
                unit = "번",
                title = "27. 번 — Number of Times (पटक / चोटी)",
                category = "Native Korean",
                ruleDescription = "When 번 means 'times' (frequency), it uses Native Korean numbers.",
                forms = listOf("한 번 (once)", "두 번 (twice)", "세 번 (three times)", "네 번 (four times)", "다섯 번 (five times)"),
                examples = listOf(
                    "한 번 해 보세요." to "Try it once (एक पटक गरी हेर्नुहोस्)",
                    "세 번 만났어요." to "I met them three times (तीन पटक भेटेँ)"
                ),
                specialNote = "⚠️ But numbered things use Sino-Korean: 3번 버스 → 삼 번 버스 (Bus 3), 5번 → 오 번 (Number 5)."
            ),
            CounterItem(
                id = "native_28",
                number = 28,
                unit = "시",
                title = "28. 시 — Hours on the Clock (घण्टा / बजे)",
                category = "Native Korean",
                ruleDescription = "When telling the time, 시 uses Native Korean numbers (1시 = 한 시, 2시 = 두 시...).",
                forms = listOf("1시 → 한 시", "2시 → 두 시", "3시 → 세 시", "4시 → 네 시", "10시 → 열 시"),
                examples = listOf(
                    "세 시에 만나요." to "Let's meet at 3 o'clock (३ बजे भेटौँ)",
                    "열 시에 시작해요." to "It starts at 10 o'clock (१० बजे सुरु हुन्छ)"
                ),
                specialNote = "Minutes are Sino-Korean: 3시 20분 = 세 시 이십 분. Rule: 시 → Native, 분 → Sino-Korean."
            ),
            CounterItem(
                id = "native_29",
                number = 29,
                unit = "살",
                title = "29. 살 — Age (उमेर / वर्ष)",
                category = "Native Korean",
                ruleDescription = "Everyday spoken age uses Native Korean numbers.",
                forms = listOf("한 살 (1 yr)", "두 살 (2 yrs)", "세 살 (3 yrs)", "스무 살 (20 yrs)", "스물두 살 (22 yrs)"),
                examples = listOf(
                    "몇 살이에요?" to "How old are you? (तपाईं कति वर्षको हुनुभयो?)",
                    "저는 스물두 살이에요." to "I'm 22 years old (म २२ वर्षको भएँ)"
                ),
                specialNote = "Formal/official uses Sino-Korean: 20세 → 이십 세, 22세 → 이십이 세."
            ),
            CounterItem(
                id = "native_30",
                number = 30,
                unit = "가지",
                title = "30. 가지 — Types / Kinds (प्रकार / किसिम)",
                category = "Native Korean",
                ruleDescription = "Used to count types, kinds, methods, or varieties.",
                forms = listOf("한 가지 (1 kind)", "두 가지 (2 kinds)", "세 가지 (3 kinds)", "네 가지 (4 kinds)"),
                examples = listOf(
                    "두 가지 방법이 있어요." to "There are two methods (२ प्रकारका उपायहरू छन्)",
                    "세 가지 종류가 있어요." to "There are three types (३ प्रकारका किसिम छन्)"
                )
            ),
            CounterItem(
                id = "native_31",
                number = 31,
                unit = "시간",
                title = "31. 시간 — Duration in Hours (घण्टा अवधि)",
                category = "Native Korean",
                ruleDescription = "Length of time in hours uses Native Korean numbers (unlike 분 minutes which use Sino-Korean).",
                forms = listOf("한 시간 (1 hr)", "두 시간 (2 hrs)", "세 시간 반 (3.5 hrs)"),
                examples = listOf(
                    "한국어를 두 시간 동안 공부했어요." to "I studied Korean for 2 hours (२ घण्टा कोरियाली पढेँ)",
                    "기차로 세 시간 걸려요." to "It takes 3 hours by train (रेलमा ३ घण्टा लाग्छ)"
                ),
                specialNote = "시 = clock o'clock (세 시 = 3:00), 시간 = duration (세 시간 = 3 hours)."
            ),
            CounterItem(
                id = "native_32",
                number = 32,
                unit = "통",
                title = "32. 통 — Phone Calls, Letters, Watermelons (कल/चिठी/खरबुजा)",
                category = "Native Korean",
                ruleDescription = "Used for phone calls, emails, letters, and large round melons like watermelons.",
                forms = listOf("전화 한 통 (1 call)", "편지 두 통 (2 letters)", "수박 한 통 (1 watermelon)"),
                examples = listOf(
                    "아침에 친구한테 전화 한 통이 왔어요." to "Got a phone call from a friend this morning (बिहान साथीको १ कल आयो)",
                    "시장에서 수박 한 통 샀어요." to "I bought a watermelon at the market (बजारमा १ वटा खरबुजा किनेँ)"
                )
            ),
            CounterItem(
                id = "native_33",
                number = 33,
                unit = "줄",
                title = "33. 줄 — Kimbap Rolls, Rows, Lines (रोल / लाइन)",
                category = "Native Korean",
                ruleDescription = "Used for kimbap rolls, lines of text, or queues of items.",
                forms = listOf("김밥 한 줄 (1 roll)", "김밥 두 줄 (2 rolls)", "세 줄 (3 lines)"),
                examples = listOf(
                    "김밥 두 줄하고 라면 하나 주세요." to "Two rolls of kimbap and one ramen, please (२ रोल किम्बाप र १ रामेन दिनुहोस्)",
                    "일기를 다섯 줄 썼어요." to "I wrote five lines in my diary (डायरीमा ५ लाइन लेखेँ)"
                )
            ),
            CounterItem(
                id = "native_34",
                number = 34,
                unit = "알",
                title = "34. 알 — Pills, Eggs, Grapes, Small Round Things (गोली/दाना)",
                category = "Native Korean",
                ruleDescription = "Used for small round items like pills, single eggs, grapes, or candies.",
                forms = listOf("약 두 알 (2 pills)", "사탕 세 알 (3 candies)", "달걀 한 알 (1 egg)"),
                examples = listOf(
                    "감기약을 두 알 먹었어요." to "I took two cold pills (रुघाको औषधि २ चक्की खाएँ)",
                    "포도 한 알 먹어 보세요." to "Try eating one grape (एक दाना अंगुर खाएर हेर्नुहोस्)"
                )
            ),
            CounterItem(
                id = "native_35",
                number = 35,
                unit = "포기",
                title = "35. 포기 — Napa Cabbage / Rooted Plants (बन्दा/बिरुवा)",
                category = "Native Korean",
                ruleDescription = "Used for whole cabbages (for kimchi) or rooted leafy plants.",
                forms = listOf("배추 한 포기 (1 cabbage)", "배추 다섯 포기 (5 cabbages)"),
                examples = listOf(
                    "김치 담그려고 배추 세 포기를 샀어요." to "Bought 3 heads of cabbage to make kimchi (किम्ची बनाउन ३ वटा बन्दा किनेँ)",
                    "화분에 풀 한 포기가 자랐어요." to "A tuft of grass grew in the pot (गमलामा एउटा बिरुवा उम्रियो)"
                )
            ),
            CounterItem(
                id = "native_36",
                number = 36,
                unit = "척",
                title = "36. 척 — Ships / Boats (जहाज / डुङ्गा)",
                category = "Native Korean",
                ruleDescription = "Used for counting ships, vessels, and boats.",
                forms = listOf("배 한 척 (1 ship)", "배 두 척 (2 ships)", "어선 세 척 (3 fishing boats)"),
                examples = listOf(
                    "바다에 큰 배 한 척이 떠 있어요." to "A big ship is floating on the sea (समुद्रमा एउटा ठूलो जहाज तैरिरहेको छ)",
                    "조선소에서 배 두 척을 만들고 있어요." to "Building two ships at the shipyard (सिपयार्डमा २ वटा जहाज बन्दै छन्)"
                )
            ),
            CounterItem(
                id = "native_37",
                number = 37,
                unit = "다발",
                title = "37. 다발 — Bouquets / Bundles (गुच्छा / मुठा)",
                category = "Native Korean",
                ruleDescription = "Used for tied bundles of flowers or vegetables like green onions.",
                forms = listOf("꽃 한 다발 (1 bouquet)", "장미 두 다발 (2 bouquets)", "파 한 다발 (1 bunch of green onion)"),
                examples = listOf(
                    "졸업식에 꽃 한 다발을 가져갔어요." to "I brought a bouquet of flowers to graduation (दीक्षान्तमा १ गुच्छा फूल लिएर गएँ)",
                    "시장에서 시금치 한 다발 샀어요." to "Bought one bunch of spinach at the market (बजारमा १ मुठा साग किनेँ)"
                )
            ),
            CounterItem(
                id = "native_38",
                number = 38,
                unit = "군데",
                title = "38. 군데 — Places / Spots (ठाउँहरू)",
                category = "Native Korean",
                ruleDescription = "Used to count distinct locations or spots.",
                forms = listOf("한 군데 (1 place)", "두 군데 (2 places)", "여러 군데 (several places)"),
                examples = listOf(
                    "오늘 병원을 두 군데나 갔어요." to "I went to two different clinics today (आज २ वटा अस्पताल गएँ)",
                    "벽에 페인트가 벗겨진 곳이 세 군데 있어요." to "There are three spots where paint peeled (भित्तामा ३ ठाउँमा पेन्ट उप्किएको छ)"
                )
            ),
            CounterItem(
                id = "native_39",
                number = 39,
                unit = "갑",
                title = "39. 갑 — Small Boxes / Packs (बट्टा)",
                category = "Native Korean",
                ruleDescription = "Used for small cardboard packs like cigarettes or matches.",
                forms = listOf("담배 한 갑 (1 pack)", "성냥 두 갑 (2 matchboxes)"),
                examples = listOf(
                    "손님이 담배 두 갑을 샀어요." to "The customer bought two packs of cigarettes (ग्राहकले २ बट्टा चुरोट किन्नुभयो)",
                    "서랍에 성냥 한 갑이 있어요." to "There is a box of matches in the drawer (घर्रामा १ बट्टा सलाई छ)"
                )
            ),
            CounterItem(
                id = "native_40",
                number = 40,
                unit = "쌍",
                title = "40. 쌍 — Couples / Matched Pairs (जोडी)",
                category = "Native Korean",
                ruleDescription = "Used for couples, twins, or matched pairs like earrings and chopsticks.",
                forms = listOf("한 쌍 (1 pair/couple)", "두 쌍 (2 pairs)", "부부 한 쌍 (1 married couple)"),
                examples = listOf(
                    "예쁜 귀걸이 한 쌍을 선물 받았어요." to "Received a pair of pretty earrings as a gift (१ जोडी झुम्का उपहार पाएँ)",
                    "오늘 세 쌍의 커플이 결혼했어요." to "Three couples got married today (आज ३ जोडीको बिहे भयो)"
                )
            ),
            CounterItem(
                id = "native_41",
                number = 41,
                unit = "모",
                title = "41. 모 — Blocks of Tofu / Jelly (ब्लक)",
                category = "Native Korean",
                ruleDescription = "Traditional counter specifically for blocks of tofu or acorn jelly.",
                forms = listOf("두부 한 모 (1 block of tofu)", "두부 두 모 (2 blocks of tofu)"),
                examples = listOf(
                    "된장찌개 끓이게 두부 한 모 사 와 주세요." to "Buy a block of tofu for soybean stew (तोफु १ ब्लक किनेर ल्याउनुहोस्)",
                    "두부 두 모를 반찬으로 샀어요." to "Bought two blocks of tofu for side dishes (२ ब्लक तोफु किनेँ)"
                )
            ),
            CounterItem(
                id = "native_42",
                number = 42,
                unit = "톨",
                title = "42. 톨 — Chestnuts / Grains of Rice (गेडा / दाना)",
                category = "Native Korean",
                ruleDescription = "Used for individual grains of rice or chestnuts.",
                forms = listOf("밤 한 톨 (1 chestnut)", "쌀 한 톨 (1 grain of rice)"),
                examples = listOf(
                    "밥 한 톨도 남기지 말고 다 드세요." to "Don't leave even a single grain of rice (भातको एक सिता पनि नछोडी खानुहोस्)",
                    "가을에 밤 열 톨을 주웠어요." to "Picked up ten chestnuts in autumn (शरदमा १० दाना कटुस टिपेँ)"
                )
            ),
            CounterItem(
                id = "native_43",
                number = 43,
                unit = "방울",
                title = "43. 방울 — Drops of Liquid / Bells (थोपा)",
                category = "Native Korean",
                ruleDescription = "Used for droplets of water, rain, tears, or medicine drops.",
                forms = listOf("물 한 방울 (1 drop of water)", "빗방울 두 방울 (2 raindrops)"),
                examples = listOf(
                    "눈에 안약을 두 방울 넣으세요." to "Put two drops of eye medicine in your eyes (आँखामा २ थोपा औषधि हाल्नुहोस्)",
                    "비가 한두 방울씩 떨어지기 시작해요." to "A drop or two of rain is starting to fall (पानी १-२ थोपा पर्न थाल्यो)"
                )
            ),
            CounterItem(
                id = "native_44",
                number = 44,
                unit = "덩어리",
                title = "44. 덩어리 — Lumps / Chunks / Loaves (डल्लो / टुक्रा)",
                category = "Native Korean",
                ruleDescription = "Used for chunks of meat, dough, ice, or clay.",
                forms = listOf("고기 한 덩어리 (1 chunk of meat)", "얼음 두 덩어리 (2 lumps of ice)"),
                examples = listOf(
                    "반죽을 세 덩어리로 나누세요." to "Divide the dough into three lumps (मुछेको पिठोलाई ३ डल्ला बनाउनुहोस्)",
                    "고기를 큰 한 덩어리로 샀어요." to "Bought the meat as one big chunk (मासु ठूलो १ डल्लो किनेँ)"
                )
            ),
            CounterItem(
                id = "native_45",
                number = 45,
                unit = "마디",
                title = "45. 마디 — Words / Phrases / Knuckles (वचन / गाँठो)",
                category = "Native Korean",
                ruleDescription = "Used for short remarks, sentences, or finger/bamboo joints.",
                forms = listOf("말 한 마디 (one word/remark)", "두 마디 (two phrases)"),
                examples = listOf(
                    "따뜻한 말 한 마디가 큰 힘이 돼요." to "One kind word gives great strength (मीठो एक वचनले ठूलो शक्ति दिन्छ)",
                    "바빠서 인사 한 마디도 못 했어요." to "Too busy to even say one word of greeting (व्यस्त भएर एक शब्द अभिवादन गर्न पाइनँ)"
                )
            )
        )
    }

    val allCounters: List<CounterItem> by lazy {
        sinoKoreanCounters + nativeKoreanCounters
    }
}
