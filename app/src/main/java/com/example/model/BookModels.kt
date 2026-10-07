package com.example.model

data class BookWord(
    val id: Int,
    val korean: String,
    val english: String,
    val nepali: String
)

data class BookChapter(
    val chapterNumber: Int,
    val koreanTitle: String,
    val englishTitle: String,
    val nepaliTitle: String,
    val pdfFileName: String,
    val pdfRawUrl: String
) {
    val displayTitle: String
        get() = "Chapter $chapterNumber $koreanTitle"

    val displaySubtitle: String
        get() = "$nepaliTitle • $englishTitle"
}
