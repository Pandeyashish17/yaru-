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
            subtitle = "",
            keyConcepts = emptyList()
        ),
        BasicMeaningCategory(
            id = "numbers",
            orderNumber = 2,
            emoji = "🔢",
            title = "Numbers (숫자)",
            koreanTitle = "숫자 (Numbers)",
            subtitle = "",
            keyConcepts = emptyList()
        ),
        BasicMeaningCategory(
            id = "months",
            orderNumber = 3,
            emoji = "🗓️",
            title = "Month (월)",
            koreanTitle = "월 (Month)",
            subtitle = "",
            keyConcepts = emptyList()
        ),
        BasicMeaningCategory(
            id = "dates",
            orderNumber = 4,
            emoji = "📆",
            title = "Dates (날짜 / 일)",
            koreanTitle = "날짜 / 일 (Dates)",
            subtitle = "",
            keyConcepts = emptyList()
        ),
        BasicMeaningCategory(
            id = "time",
            orderNumber = 5,
            emoji = "⏰",
            title = "How to Tell Time (시간)",
            koreanTitle = "시간 (Time)",
            subtitle = "",
            keyConcepts = emptyList()
        )
    )

    fun getCategoryById(id: String): BasicMeaningCategory? {
        return CATEGORIES.find { it.id.equals(id, ignoreCase = true) }
    }
}
