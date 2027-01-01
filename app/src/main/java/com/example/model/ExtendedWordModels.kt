package com.example.model

data class AntonymPair(
    val id: Int,
    val firstWord: String,
    val firstEnglish: String,
    val firstNepali: String,
    val secondWord: String,
    val secondEnglish: String,
    val secondNepali: String
)

data class SynonymGroup(
    val id: Int,
    val synonyms: List<String>,
    val english: String,
    val nepali: String
)

data class HomonymMeaning(
    val korean: String,
    val english: String,
    val nepali: String
)

data class HomonymGroup(
    val word: String,
    val words: List<String> = emptyList(),
    val meanings: List<HomonymMeaning>
)

data class MultiMeaningExample(
    val korean: String,
    val english: String,
    val nepali: String
)

data class MultiMeaningSub(
    val english: String,
    val nepali: String,
    val baseForm: String = "",
    val context: String = "",
    val note: String = "",
    val examples: List<MultiMeaningExample> = emptyList()
)

data class MultiMeaningWord(
    val word: String,
    val meanings: List<MultiMeaningSub>,
    val initialConsonant: String = ""
)

data class ExtendedVerb(
    val korean: String,
    val english: String,
    val nepali: String,
    val initialConsonant: String
)

data class EverydayWord(
    val id: Int,
    val korean: String,
    val english: String,
    val nepali: String
)
