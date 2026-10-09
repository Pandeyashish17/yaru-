package com.example.model

data class BasicMeaningCategory(
    val id: String,
    val orderNumber: Int,
    val emoji: String,
    val title: String,
    val koreanTitle: String,
    val subtitle: String,
    val keyConcepts: List<String>
)
