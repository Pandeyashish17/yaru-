package com.example.data

enum class RealLifeLabelCategory(
    val label: String,
    val koreanLabel: String
) {
    ALL("All", "전체"),
    MEDICINE("Medicine", "약 봉투"),
    PAYSTUB("Pay Stub", "급여명세서"),
    UTILITY("Bills", "고지서"),
    BANK_ATM("Bank & ATM", "은행·송금"),
    PARCEL_NOTICE("Parcel & Notice", "택배·안내")
}

data class DocumentLine(
    val code: String,
    val korean: String,
    val sampleValue: String,
    val english: String,
    val nepali: String,
    val noteEn: String = "",
    val noteNe: String = ""
)

data class RealLifeDocument(
    val id: String,
    val category: RealLifeLabelCategory,
    val titleKo: String,
    val titleEn: String,
    val titleNe: String,
    val summaryKo: String,
    val summaryEn: String,
    val summaryNe: String,
    val sampleHeader: String,
    val lines: List<DocumentLine>
)
