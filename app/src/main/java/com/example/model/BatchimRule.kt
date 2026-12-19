package com.example.model

data class BatchimWord(
    val korean: String,
    val english: String,
    val nepali: String,
    val pronounced: String = "",
    val note: String = ""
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
    val koreanBadge: String = "",
    val title: String,
    val nepaliTitle: String = "",
    val summary: String,
    val formula: String = "",
    val fullExplanation: String,
    val englishExplanation: String = "",
    val notes: String = "",
    val soundMappings: List<Pair<String, String>> = emptyList(),
    val consonantGroups: List<BatchimConsonantGroup>,
    val isReady: Boolean = true
) {
    fun toRawText(): String = buildString {
        appendLine("$title${if (koreanBadge.isNotBlank()) " ($koreanBadge)" else ""}${if (nepaliTitle.isNotBlank()) " — $nepaliTitle" else ""}")
        if (formula.isNotBlank()) appendLine("Rule: $formula")
        appendLine()
        appendLine(fullExplanation)
        if (englishExplanation.isNotBlank()) {
            appendLine()
            appendLine(englishExplanation)
        }
        if (notes.isNotBlank()) {
            appendLine()
            appendLine("Note: $notes")
        }
        appendLine()
        consonantGroups.forEach { group ->
            if (consonantGroups.size > 1) {
                appendLine("[${group.consonant}] ${group.nepaliSound}")
            }
            group.words.forEach { w ->
                val form = if (w.pronounced.isNotBlank()) "${w.korean} → [${w.pronounced}]" else w.korean
                appendLine("• $form — ${w.nepali} (${w.english})")
                if (w.note.isNotBlank()) appendLine("  ${w.note}")
            }
            if (consonantGroups.size > 1) appendLine()
        }
    }.trimEnd()
}
