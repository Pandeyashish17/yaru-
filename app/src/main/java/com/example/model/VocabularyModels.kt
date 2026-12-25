package com.example.model

data class VocabularyCategory(
    val id: String, // "fruits", "vegetables", "animals"
    val koreanTitle: String,
    val englishTitle: String,
    val nepaliTitle: String,
    val emoji: String,
    val description: String = ""
)

data class WordBreakdown(
    val korean: String,
    val romanization: String,
    val englishMeaning: String,
    val nepaliMeaning: String
)

data class VocabularyWord(
    val id: String,
    val categoryId: String, // "fruits", "vegetables", "animals"
    val koreanRaw: String, // e.g. "개 / 강아지" or "사과"
    val koreanWords: List<String>, // ["개", "강아지"]
    val englishMeaning: String, // "Dog / Puppy"
    val englishMeanings: List<String>, // ["Dog", "Puppy"]
    val nepaliMeaning: String, // "कुकुर / कुकुरको बच्चा"
    val nepaliMeanings: List<String>, // ["कुकुर", "कुकुरको बच्चा"]
    val romanization: String, // "[gae / gang-a-ji]"
    val emoji: String,
    val notes: String = "",
    val breakdowns: List<WordBreakdown> = emptyList(),
    val isBookmarked: Boolean = false,
    val addedAt: Long? = null,
    val importanceRank: Int? = null
) {
    val hasMultipleKoreanWords: Boolean
        get() = koreanWords.size > 1

    val primaryKoreanWord: String
        get() = koreanWords.firstOrNull() ?: koreanRaw
}
