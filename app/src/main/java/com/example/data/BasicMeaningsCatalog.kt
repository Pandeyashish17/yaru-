package com.example.data

import com.example.model.BasicMeaningCategory

object BasicMeaningsCatalog {

    val CATEGORIES: List<BasicMeaningCategory> = listOf(
        BasicMeaningCategory(
            id = "days",
            orderNumber = 1,
            emoji = "📅",
            title = "Days (요일)",
            koreanTitle = "요일 (Days)",
            subtitle = "दिन / बारहरू (आइतबारदेखि शनिबारसम्म र समय शब्दहरू)",
            keyConcepts = listOf("일요일 (आइतबार)", "월요일 (सोमबार)", "오늘 (आज)", "내일 (भोलि)")
        ),
        BasicMeaningCategory(
            id = "numbers",
            orderNumber = 2,
            emoji = "🔢",
            title = "Numbers (숫자)",
            koreanTitle = "숫자 (Numbers)",
            subtitle = "१-१०० सिनो-कोरियन तथा मौलिक कोरियन संख्या र ठूला संख्याहरू",
            keyConcepts = listOf("일, 이, 삼 (Sino)", "하나, 둘, 셋 (Pure)", "만, 억 (Large Numbers)")
        ),
        BasicMeaningCategory(
            id = "months",
            orderNumber = 3,
            emoji = "🗓️",
            title = "Month (월)",
            koreanTitle = "월 (Month)",
            subtitle = "१ देखि १२ महिनाका नामहरू (일월 देखि 십이월 सम्म)",
            keyConcepts = listOf("1월 (जनवरी)", "6월 유월 (जुन)", "10월 시월 (अक्टोबर)")
        ),
        BasicMeaningCategory(
            id = "dates",
            orderNumber = 4,
            emoji = "📆",
            title = "Dates (날짜 / 일)",
            koreanTitle = "날짜 / 일 (Dates)",
            subtitle = "मिति, गते र दिन गन्ने तरिकाहरू (१ गते देखि ३१ गते सम्म)",
            keyConcepts = listOf("1일 (१ गते)", "15일 (१५ गते)", "31일 (३१ गते)")
        ),
        BasicMeaningCategory(
            id = "time",
            orderNumber = 5,
            emoji = "⏰",
            title = "How to Tell Time (시간)",
            koreanTitle = "시간 (Time)",
            subtitle = "घण्टा (Pure) + मिनेट (Sino) समय बताउने नियमहरू",
            keyConcepts = listOf("한 시 (१ बजे)", "삼십 분 (३० मिनेट)", "오전 / 오후")
        )
    )

    fun getCategoryById(id: String): BasicMeaningCategory? {
        return CATEGORIES.find { it.id.equals(id, ignoreCase = true) }
    }
}
