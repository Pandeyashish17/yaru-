package com.example.data

data class NumberCatalogItem(
    val num: Int,
    val sino: String,
    val pure: String,
    val pronunciation: String
)

data class LargeNumberBreakdown(
    val title: String,
    val korean: String,
    val pronunciation: String,
    val formula: String
)

data class BasicMeaningEntry(
    val categoryId: String,
    val sectionTitle: String,
    val korean: String,
    val english: String,
    val nepali: String
)

object BasicMeaningsData {

    val days = listOf(
        Triple("일요일", "Sunday", "आइतबार (일 = Sun ☀️ सूर्य)"),
        Triple("월요일", "Monday", "सोमबार (월 = Moon 🌙 चन्द्रमा)"),
        Triple("화요일", "Tuesday", "मंगलबार (화 = Fire 🔥 आगो)"),
        Triple("수요일", "Wednesday", "बुधबार (수 = Water 💧 पानी)"),
        Triple("목요일", "Thursday", "बिहीबार (목 = Wood 🌲 रूख/काठ)"),
        Triple("금요일", "Friday", "शुक्रबार (금 = Gold/Metal 🪙 धातु/सुन)"),
        Triple("토요일", "Saturday", "शनिबार (토 = Earth 흙 माटो)")
    )

    val dayWords = listOf(
        Triple("오늘", "Today", "आज"),
        Triple("어제", "Yesterday", "हिजो"),
        Triple("내일", "Tomorrow", "भोलि"),
        Triple("모레", "Day after tomorrow", "पर्सि"),
        Triple("그저께", "Day before yesterday", "अस्ति"),
        Triple("주말", "Weekend", "सप्ताहन्त (शनिबार र आइतबार)"),
        Triple("평일", "Weekday", "कार्यदिन (सोमबार देखि शुक्रबार)"),
        Triple("매일", "Every day", "हरेक दिन / दैनिक")
    )

    val daySentences = listOf(
        Triple("오늘은 무슨 요일이에요?", "What day is it today?", "आज कुन बार हो?"),
        Triple("오늘은 금요일이에요.", "Today is Friday.", "आज शुक्रबार हो।"),
        Triple("주말에 뭐 해요?", "What do you do on the weekend?", "सप्ताहन्तमा के गर्नुहुन्छ?"),
        Triple("내일 만나요.", "See you tomorrow.", "भोलि भेटौं।")
    )

    val numbers1To100 = listOf(
        NumberCatalogItem(1, "일 (il)", "하나 (hana)", "इल / हाना"),
        NumberCatalogItem(2, "이 (i)", "둘 (dul)", "इ / दुल"),
        NumberCatalogItem(3, "삼 (sam)", "셋 (set)", "साम / सेत"),
        NumberCatalogItem(4, "사 (sa)", "넷 (net)", "सा / नेत"),
        NumberCatalogItem(5, "오 (o)", "다섯 (daseot)", "ओ / दासत"),
        NumberCatalogItem(6, "육 (yuk)", "여섯 (yeoseot)", "युक / योसत"),
        NumberCatalogItem(7, "칠 (chil)", "일곱 (ilgop)", "छिल / इल्गोप"),
        NumberCatalogItem(8, "팔 (pal)", "여덟 (yeodeol)", "फाल / योदल"),
        NumberCatalogItem(9, "구 (gu)", "아홉 (ahop)", "गु / आहोप"),
        NumberCatalogItem(10, "십 (sip)", "열 (yeol)", "सिप / योल"),
        NumberCatalogItem(11, "십일 (sip-il)", "열하나 (yeol-hana)", "सिप-इल / योल-हाना"),
        NumberCatalogItem(12, "십이 (sip-i)", "열둘 (yeol-dul)", "सिप-इ / योल-दुल"),
        NumberCatalogItem(13, "십삼 (sip-sam)", "열셋 (yeol-set)", "सिप-साम / योल-सेत"),
        NumberCatalogItem(14, "십사 (sip-sa)", "열넷 (yeol-net)", "सिप-सा / योल-नेत"),
        NumberCatalogItem(15, "십오 (sip-o)", "열다섯 (yeol-daseot)", "सिप-ओ / योल-दासत"),
        NumberCatalogItem(16, "십육 [심뉵]", "열여섯 (yeol-yeoseot)", "सिम-न्युक / योल-योसत"),
        NumberCatalogItem(17, "십칠 (sip-chil)", "열일곱 (yeol-ilgop)", "सिप-छिल / योल-इल्गोप"),
        NumberCatalogItem(18, "십팔 (sip-pal)", "열여덟 (yeol-yeodeol)", "सिप-फाल / योल-योदल"),
        NumberCatalogItem(19, "십구 (sip-gu)", "열아홉 (yeol-ahop)", "सिप-गु / योल-आहोप"),
        NumberCatalogItem(20, "이십 (i-sip)", "스물 (seumul)", "इ-सिप / सुमूल"),
        NumberCatalogItem(21, "이십일", "스물하나", "इ-सिप-इल / सुमूल-हाना"),
        NumberCatalogItem(22, "이십이", "스물둘", "इ-सिप-इ / सुमूल-दुल"),
        NumberCatalogItem(23, "이십삼", "스물셋", "इ-सिप-साम / सुमूल-सेत"),
        NumberCatalogItem(24, "이십사", "스물넷", "इ-सिप-सा / सुमूल-नेत"),
        NumberCatalogItem(25, "이십오 ⭐", "스물다섯 ⭐", "इ-सिप-ओ / सुमूल-दासत (२५ गते)"),
        NumberCatalogItem(30, "삼십 (sam-sip)", "서른 (seoreun)", "साम-सिप / सोरुन"),
        NumberCatalogItem(35, "삼십오", "서른다섯", "साम-सिप-ओ / सोरुन-दासत"),
        NumberCatalogItem(40, "사십 (sa-sip)", "마흔 (maheun)", "सा-सिप / माहुन"),
        NumberCatalogItem(45, "사십오", "마흔다섯", "सा-सिप-ओ / माहुन-दासत"),
        NumberCatalogItem(50, "오십 (o-sip)", "쉰 (swin)", "ओ-सिप / सुइन"),
        NumberCatalogItem(60, "육십 (yuk-sip)", "예순 (yesun)", "युक-सिप / येसुन"),
        NumberCatalogItem(70, "칠십 (chil-sip)", "일흔 (ilheun)", "छिल-सिप / इलहुन"),
        NumberCatalogItem(80, "팔십 (pal-sip)", "여든 (yeodeun)", "फाल-सिप / योदुन"),
        NumberCatalogItem(90, "구십 (gu-sip)", "아흔 (aheun)", "गु-सिप / आहुन"),
        NumberCatalogItem(99, "구십구", "아흔아홉", "गु-सिप-गु / आहुन-आहोप"),
        NumberCatalogItem(100, "백 (baek)", "온 / 백 (baek)", "ब्याक (दुवैमा 백 प्रयोग)")
    )

    val largeNumbersList = listOf(
        Triple("10,000 [일만 / 만]", "10 Thousand", "१० हजार (४ वटा शून्य = 만) ⭐"),
        Triple("35,000 [삼만 오천]", "35 Thousand", "३५ हजार (३ मान ५ हजार)"),
        Triple("40,000 [사만]", "40 Thousand", "४० हजार (४ मान)"),
        Triple("100,000 [십만]", "1 Lakh (100,000)", "१ लाख (१० वटा '만' = 십만) ⭐"),
        Triple("200,000 [이십만]", "2 Lakh (200,000)", "२ लाख (२० वटा '만' = 이십만)"),
        Triple("350,000 [삼십오만]", "3.5 Lakh (350,000)", "३ लाख ५० हजार (कोठा भाडा उदाहरण)"),
        Triple("500,000 [오십만]", "5 Lakh (500,000)", "५ लाख (५० वटा '만' = 오십만)"),
        Triple("1,000,000 [백만]", "10 Lakh / 1 Million", "१० लाख (१०० वटा '만' = 백만) ⭐"),
        Triple("2,000,000 [이백만]", "20 Lakh / 2 Million", "२० लाख (२०० वटा '만' = 이백만)"),
        Triple("2,500,000 [이백오십만]", "25 Lakh / 2.5 Million", "२५ लाख (कोरियामा मासिक तलब उदाहरण) ⭐"),
        Triple("5,000,000 [오백만]", "50 Lakh / 5 Million", "५० लाख (५०० वटा '만' = 오백만)"),
        Triple("10,000,000 [천만]", "1 Crore / 10 Million", "१ करोड (१००० वटा '만' = 천만) ⭐"),
        Triple("20,000,000 [이천만]", "2 Crore / 20 Million", "२ करोड (इ-छन-मान)"),
        Triple("50,000,000 [오천만]", "5 Crore / 50 Million", "५ करोड (ओ-छन-मान)"),
        Triple("100,000,000 [일억 / 억]", "10 Crores / 100 Million", "१० करोड (८ वटा शून्य = 1억 / 일억) ⭐"),
        Triple("1,000,000,000 [십억]", "100 Crores / 1 Billion", "१०० करोड (१ अर्ब = 십억)")
    )

    val largeNumberBreakdowns = listOf(
        LargeNumberBreakdown(
            title = "३५,००० (35,000): ३५ हजार",
            korean = "삼만 오천",
            pronunciation = "[साम-मान ओ-छन]",
            formula = "[3] 만 + [5,000] -> ३ वटा मान + ५ हजार = 삼만 오천"
        ),
        LargeNumberBreakdown(
            title = "४०,००० (40,000): ४० हजार",
            korean = "사만",
            pronunciation = "[सा-मान]",
            formula = "[4] 만 -> ४ वटा मान = 사만"
        ),
        LargeNumberBreakdown(
            title = "३५०,००० (350,000): ३ लाख ५० हजार (कोठा भाडा)",
            korean = "삼십오만",
            pronunciation = "[साम-सिप-ओ-मान]",
            formula = "[35] 만 -> ३५ वटा मान = 삼십오만"
        ),
        LargeNumberBreakdown(
            title = "२,५००,००० (2,500,000): २५ लाख वन (कोरियाली मासिक तलब)",
            korean = "이백오십만",
            pronunciation = "[इ-ब्याक-ओ-सिप-मान]",
            formula = "[250] 만 -> २५० वटा मान = 이백오십만"
        ),
        LargeNumberBreakdown(
            title = "१०,०००,००० (10,000,000): १ करोड वन (धरौटी)",
            korean = "천만",
            pronunciation = "[छन-मान]",
            formula = "[1,000] 만 -> १ हजार वटा मान = 천만"
        ),
        LargeNumberBreakdown(
            title = "१२०,०००,००० (120,000,000): १२ करोड वन",
            korean = "일억 이천만",
            pronunciation = "[इर-अक इ-छन-मान]",
            formula = "[1] 억 (१० करोड) + [2,000] 만 (२ करोड) = 일억 이천만"
        )
    )

    val months = listOf(
        Triple("1월 [일월]", "January", "जनवरी"),
        Triple("2월 [이월]", "February", "फेब्रुअरी"),
        Triple("3월 [삼월]", "March", "मार्च"),
        Triple("4월 [사월]", "April", "अप्रिल"),
        Triple("5월 [오월]", "May", "मे"),
        Triple("6월 [유월] ⚠️", "June", "जुन (विशेष उच्चारण: 육월 होइन, 유월 भनिन्छ!)"),
        Triple("7월 [칠월]", "July", "जुलाई"),
        Triple("8월 [팔월]", "August", "अगस्ट"),
        Triple("9월 [구월]", "September", "सेप्टेम्बर"),
        Triple("10월 [시월] ⚠️", "October", "अक्टोबर (विशेष उच्चारण: 십월 होइन, 시월 भनिन्छ!)"),
        Triple("11월 [십일월]", "November", "नोभेम्बर"),
        Triple("12월 [십이월]", "December", "डिसेम्बर")
    )

    val monthQuestions = listOf(
        Triple("몇 월이에요?", "Which month is it?", "अहिले कुन महिना हो?"),
        Triple("지금은 10월이에요.", "Now it is October.", "अहिले अक्टोबर (시월) महिना हो।"),
        Triple("생일이 몇 월이에요?", "Which month is your birthday?", "तपाईंको जन्मदिन कुन महिनामा हो?"),
        Triple("제 생일은 5월이에요.", "My birthday is in May.", "मेरो जन्मदिन मे (오월) महिनामा हो।")
    )

    val daysOfMonth = listOf(
        Triple("1일 [일일]", "1st", "१ गते / १ तारिख"),
        Triple("2일 [이일]", "2nd", "२ गते"),
        Triple("3일 [삼일]", "3rd", "३ गते"),
        Triple("5일 [오일]", "5th", "५ गते"),
        Triple("10일 [십일]", "10th", "१० गते"),
        Triple("15일 [십오일]", "15th", "१५ गते"),
        Triple("20일 [이십일]", "20th", "२० गते"),
        Triple("25일 [이십오일] ⭐", "25th", "२५ गते (२५ तारिख - 이십오일)"),
        Triple("30일 [삼십일]", "30th", "३० गते"),
        Triple("31일 [삼십일일]", "31st", "३१ गते")
    )

    val nativeDays = listOf(
        Triple("하루", "1 day", "एक दिन (१ दिनको अवधि)"),
        Triple("이틀", "2 days", "दुई दिन"),
        Triple("사흘", "3 days", "तीन दिन"),
        Triple("나흘", "4 days", "चार दिन"),
        Triple("닷새", "5 days", "पाँच दिन"),
        Triple("엿새", "6 days", "छ दिन"),
        Triple("이레", "7 days", "सात दिन"),
        Triple("여드레", "8 days", "आठ दिन"),
        Triple("아흐레", "9 days", "नौ दिन"),
        Triple("열흘", "10 days", "दश दिन"),
        Triple("보름", "15 days", "पन्ध्र दिन (पूर्णिमा)"),
        Triple("그믐", "Last day of month", "महिनाको अन्तिम दिन (औंसी)")
    )

    val dateSentences = listOf(
        Triple("오늘은 몇 월 며칠이에요?", "What is the date today?", "आज कुन महिनाको कति गते हो?"),
        Triple("오늘은 10월 25일이에요.", "Today is October 25th.", "आज अक्टोबर २५ तारिख (시월 이십오일) हो। ⭐"),
        Triple("며칠 동안 여행해요?", "How many days will you travel?", "कति दिनको लागि भ्रमण गर्नुहुन्छ?"),
        Triple("사흘 동안 여행해요.", "I'll travel for three days.", "तीन दिन (사흘) भ्रमण गर्छु।")
    )

    val hours = listOf(
        "1시 = 한 시 (१ बजे)", "2시 = 두 시 (२ बजे)", "3시 = 세 시 (३ बजे)",
        "4시 = 네 시 (४ बजे)", "5시 = 다섯 시 (५ बजे)", "6시 = 여섯 시 (६ बजे)",
        "7시 = 일곱 시 (७ बजे)", "8시 = 여덟 시 (८ बजे)", "9시 = 아홉 시 (९ बजे)",
        "10시 = 열 시 (१० बजे)", "11시 = 열한 시 (११ बजे)", "12시 = 열두 시 (१२ बजे)"
    )

    val timeSentences = listOf(
        Triple("지금 몇 시예요?", "What time is it now?", "अहिले कति बज्यो?"),
        Triple("오후 2시 30분이에요.", "It's 2:30 PM", "दिउँसो २:३० बज्यो। (오후 두 시 삼십 분이에요)"),
        Triple("오후 두 시 반이에요.", "It's 2:30 PM (half past two)", "दिउँसो साढे २ बज्यो। (반 = आधा/साढे) ⭐"),
        Triple("오전 7시 15분이에요.", "It's 7:15 AM", "बिहान ७:१५ बज्यो।"),
        Triple("밤 10시 정각이에요.", "It's exactly 10:00 PM", "राति ठ्याक्कै १० बज्यो। (정각 = ठ्याक्कै)"),
        Triple("3시에 만나요.", "Let's meet at 3:00.", "३ बजे भेटौं। (세 시에 만나요)")
    )

    val timeTerms = listOf(
        Triple("오전", "AM / Morning", "बिहानी (AM)"),
        Triple("오후", "PM / Afternoon", "दिउँसो (PM)"),
        Triple("새벽", "Dawn", "बिहान झिसमिसे"),
        Triple("아침", "Morning", "बिहान"),
        Triple("점심", "Noon / Lunchtime", "दिउँसो"),
        Triple("저녁", "Evening", "साँझ"),
        Triple("밤", "Night", "रात"),
        Triple("5분 = 오 분", "5 minutes", "५ मिनेट"),
        Triple("10분 = 십 분", "10 minutes", "१० मिनेट"),
        Triple("15분 = 십오 분", "15 minutes", "१५ मिनेट"),
        Triple("30분 / 반 = 삼십 분 वा 반", "30 minutes / Half past", "३० मिनेट / साढे"),
        Triple("45분 = 사십오 분", "45 minutes", "४५ मिनेट")
    )

    val allSearchEntries: List<BasicMeaningEntry> by lazy {
        val list = mutableListOf<BasicMeaningEntry>()
        days.forEach { (kr, en, np) -> list.add(BasicMeaningEntry("days", "Days of the Week (요일)", kr, en, np)) }
        dayWords.forEach { (kr, en, np) -> list.add(BasicMeaningEntry("days", "Day Words (दिन शब्द)", kr, en, np)) }
        daySentences.forEach { (kr, en, np) -> list.add(BasicMeaningEntry("days", "Day Examples", kr, en, np)) }
        numbers1To100.forEach { n ->
            list.add(
                BasicMeaningEntry(
                    categoryId = "numbers",
                    sectionTitle = "Numbers 1-100 (#${n.num})",
                    korean = "${n.sino} / ${n.pure}",
                    english = "Number ${n.num}",
                    nepali = n.pronunciation
                )
            )
        }
        largeNumbersList.forEach { (kr, en, np) -> list.add(BasicMeaningEntry("numbers", "Large Numbers (ठूला संख्या)", kr, en, np)) }
        largeNumberBreakdowns.forEach { b ->
            list.add(BasicMeaningEntry("numbers", "Large Number Breakdown", "${b.korean} (${b.pronunciation})", b.title, b.formula))
        }
        months.forEach { (kr, en, np) -> list.add(BasicMeaningEntry("months", "Months (월)", kr, en, np)) }
        monthQuestions.forEach { (kr, en, np) -> list.add(BasicMeaningEntry("months", "Month Examples", kr, en, np)) }
        daysOfMonth.forEach { (kr, en, np) -> list.add(BasicMeaningEntry("dates", "Dates (날짜 / 일)", kr, en, np)) }
        nativeDays.forEach { (kr, en, np) -> list.add(BasicMeaningEntry("dates", "Native Day Durations", kr, en, np)) }
        dateSentences.forEach { (kr, en, np) -> list.add(BasicMeaningEntry("dates", "Date Examples", kr, en, np)) }
        hours.forEach { h ->
            val krPart = h.substringBefore(" (")
            val npPart = h.substringAfter("(", "").substringBefore(")")
            list.add(BasicMeaningEntry("time", "Clock Hours (시)", krPart, "Hour", npPart))
        }
        timeTerms.forEach { (kr, en, np) -> list.add(BasicMeaningEntry("time", "Time Expressions (시간)", kr, en, np)) }
        timeSentences.forEach { (kr, en, np) -> list.add(BasicMeaningEntry("time", "Time Examples", kr, en, np)) }
        list
    }
}
