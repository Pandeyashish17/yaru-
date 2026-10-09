package com.example.model

data class IrregularVerbConjugation(
    val base: String,
    val meaning: String,
    val formal: String,      // ㅂ/습니다
    val informal: String,    // 아/어요
    val cause: String,       // 아/어서
    val past: String,        // 았/었어요
    val future: String       // (으)ㄹ 거예요
)

data class IrregularException(
    val base: String,
    val meaning: String,
    val informal: String,
    val note: String
)

data class IrregularVerbCategory(
    val id: String,
    val orderNumber: Int,
    val koreanTitle: String,
    val nepaliTitle: String,
    val summaryRule: String,
    val shortExample: String,
    val fullRuleNepali: String,
    val whenChanges: List<String>,
    val whenNotChanges: List<String>,
    val steps: List<String>,
    val examplesExplained: List<String>,
    val notes: List<String>,
    val verbs: List<IrregularVerbConjugation>,
    val exceptions: List<IrregularException>
)
