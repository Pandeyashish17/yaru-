package com.example.model

data class GrammarItem(
    val id: String,
    val koreanWord: String,
    val category: String, // e.g. "Noun (नामसँग जोडिने)", "Verb / Adjective (क्रियासँग जोडिने)"
    val topic: String,    // Derived topic tag
    val explanation: String,
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val examples: List<Example> = emptyList(),
    val meanings: List<Meaning> = emptyList(),
    val isKnown: Boolean = false,
    val isLearning: Boolean = false,
    val isBookmarked: Boolean = false,
    val timesReviewed: Int = 0,
    val lastReviewedAt: Long = 0L
) {
    val primaryNepaliMeaning: String
        get() = meanings.firstOrNull()?.nepaliMeaning ?: ""

    val primaryEnglishMeaning: String
        get() = meanings.firstOrNull()?.englishMeaning ?: ""

    val primaryNepaliDefinition: String
        get() = meanings.firstOrNull()?.nepaliDefinition ?: explanation

    val allRelatedWords: List<String>
        get() = meanings.flatMap { it.relatedWords }.distinct()
}

data class Meaning(
    val englishMeaning: String = "",
    val nepaliMeaning: String = "",
    val nepaliDefinition: String = "",
    val relatedWords: List<String> = emptyList()
)

data class Example(
    val korean: String = "",
    val nepali: String = ""
)

enum class FilterStatus {
    ALL, KNOWN, LEARNING, UNREVIEWED, BOOKMARKED
}

enum class QuizType {
    KOREAN_TO_MEANING,
    MEANING_TO_KOREAN,
    FILL_IN_BLANK
}

data class QuizQuestion(
    val id: String,
    val type: QuizType,
    val targetItem: GrammarItem,
    val promptText: String,
    val subPromptText: String? = null,
    val options: List<String>,
    val correctAnswerIndex: Int,
    var userSelectedIndex: Int? = null
) {
    val isCorrect: Boolean
        get() = userSelectedIndex != null && userSelectedIndex == correctAnswerIndex
}

data class QuizSummary(
    val totalQuestions: Int,
    val correctCount: Int,
    val questions: List<QuizQuestion>,
    val timestamp: Long = System.currentTimeMillis()
)
