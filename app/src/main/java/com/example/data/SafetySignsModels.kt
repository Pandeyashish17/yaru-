package com.example.data

enum class SafetySignCategory(
    val label: String,
    val koreanLabel: String,
    val nepaliLabel: String
) {
    ALL("All", "전체", "सबै"),
    PROHIBITION("Prohibition", "금지 표지", "निषेध"),
    WARNING("Warning", "경고 · 위험", "चेतावनी"),
    MANDATORY("Mandatory", "지시 · 보호구", "अनिवार्य"),
    EMERGENCY("Emergency", "비상 · 구호", "आपतकालीन"),
    FIRE("Fire Safety", "소방 · 소화", "अग्नि सुरक्षा"),
    TRAFFIC("Traffic", "교통 표지", "ट्राफिक"),
    PUBLIC("Public", "공공 · 시설", "सार्वजनिक"),
    CARE("Care & Pack", "포장 · 세탁", "प्याकिङ · धुलाइ")
}

enum class SafetySignShape {
    PROHIBITION_CIRCLE,
    WARNING_TRIANGLE,
    GHS_DIAMOND,
    MANDATORY_CIRCLE,
    EMERGENCY_SQUARE,
    FIRE_SQUARE,
    STOP_OCTAGON,
    YIELD_TRIANGLE,
    SPEED_CIRCLE,
    TRAFFIC_REG_CIRCLE,
    INFO_SQUARE,
    CARE_SQUARE
}

data class SafetySign(
    val id: String,
    val number: Int,
    val category: SafetySignCategory,
    val shape: SafetySignShape,
    val iconKey: String,
    val badgeText: String = "",
    val shortKo: String,
    val shortEn: String,
    val shortNe: String,
    val descKo: String,
    val descEn: String,
    val descNe: String
)
