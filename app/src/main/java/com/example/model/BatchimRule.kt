package com.example.model

data class BatchimWord(
    val korean: String,
    val english: String,
    val nepali: String
)

data class BatchimConsonantGroup(
    val consonant: String,
    val nepaliSound: String,
    val explanation: String = "",
    val words: List<BatchimWord>
)

data class BatchimRule(
    val id: String,
    val ruleNumber: Int,
    val title: String,
    val summary: String,
    val fullExplanation: String,
    val notes: String = "",
    val soundMappings: List<Pair<String, String>> = emptyList(),
    val consonantGroups: List<BatchimConsonantGroup>,
    val isReady: Boolean = true
)
