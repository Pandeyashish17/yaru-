package com.example.model

data class PhraseItem(
    val id: Int,
    val korean: String,
    val english: String
)

data class PhraseCategory(
    val filename: String,
    val title: String,
    val itemCount: Int,
    val isBadWords: Boolean = false
)
