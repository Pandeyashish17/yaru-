package com.example.data

enum class HelplineCategory(
    val label: String,
    val koreanLabel: String
) {
    ALL("All", "전체"),
    EMERGENCY("Emergency", "긴급 신고"),
    VISA_LABOR("Visa & Labor", "체류 · 노동"),
    DAILY_MEDICAL("Medical & Life", "의료 · 생활")
}

data class HelplineScript(
    val situationKo: String,
    val situationEn: String,
    val situationNe: String,
    val scriptKo: String,
    val scriptRoman: String,
    val scriptEn: String,
    val scriptNe: String
)

data class KoreanHelplineEntry(
    val id: String,
    val number: String,
    val category: HelplineCategory,
    val titleKo: String,
    val titleEn: String,
    val titleNe: String,
    val hours: String,
    val languages: String,
    val descKo: String,
    val descEn: String,
    val descNe: String,
    val scripts: List<HelplineScript>
)
