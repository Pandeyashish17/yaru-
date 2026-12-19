package com.example.data

import android.content.Context

data class MimeticExample(
    val korean: String,
    val english: String,
    val nepali: String
)

data class MimeticIdiomItem(
    val id: String,
    val index: Int,
    val number: Int,
    val category: String, // "Mimetic" or "Idioms"
    val expression: String,
    val english: String,
    val nepali: String,
    val situation: String,
    val examples: List<MimeticExample>
) {
    fun toRawText(): String = buildString {
        appendLine("$number. $expression [$category]")
        if (nepali.isNotBlank()) appendLine("Nepali: $nepali")
        if (english.isNotBlank()) appendLine("English: $english")
        if (situation.isNotBlank()) appendLine("Situation: $situation")
        if (examples.isNotEmpty()) {
            appendLine()
            appendLine("Examples:")
            examples.forEachIndexed { idx, ex ->
                appendLine("${idx + 1}. ${ex.korean}")
                if (ex.nepali.isNotBlank()) appendLine("   Nepali: ${ex.nepali}")
                if (ex.english.isNotBlank()) appendLine("   English: ${ex.english}")
            }
        }
    }.trimEnd()
}

object MimeticIdiomsGuideLoader {

    val CATEGORIES = listOf("All", "Mimetic", "Idioms")

    @Volatile
    private var cachedItems: List<MimeticIdiomItem>? = null

    private val PART_HEADER_REGEX = Regex("^#\\s+PART\\s+(\\d+):\\s+(.+)$")
    private val H3_HEADER_REGEX = Regex("^###\\s+(\\d+)\\.\\s+(.+)$")
    private val NUMBERED_EXAMPLE_REGEX = Regex("^(\\d+)\\.\\s+(.+)$")
    private val BOLD_REGEX = Regex("\\*\\*(.+?)\\*\\*")

    fun loadItems(context: Context): List<MimeticIdiomItem> {
        cachedItems?.let { return it }
        synchronized(this) {
            cachedItems?.let { return it }
            val text = context.assets.open("grammar/mimetic_idioms_guide.txt")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseItems(text)
            cachedItems = parsed
            return parsed
        }
    }

    private fun cleanInline(text: String): String = text.replace(BOLD_REGEX, "$1").trim()

    internal fun parseItems(rawText: String): List<MimeticIdiomItem> {
        val lines = rawText.lines().map { it.trimEnd() }
        val result = mutableListOf<MimeticIdiomItem>()

        var currentCategory = "Mimetic"
        var i = 0
        while (i < lines.size) {
            val trimmed = lines[i].trim()

            val partMatch = PART_HEADER_REGEX.matchEntire(trimmed)
            if (partMatch != null) {
                currentCategory = when (partMatch.groupValues[1]) {
                    "1" -> "Mimetic"
                    "2" -> "Idioms"
                    else -> "Mimetic"
                }
                i++
                continue
            }

            val h3Match = H3_HEADER_REGEX.matchEntire(trimmed)
            if (h3Match != null) {
                val entryNumber = h3Match.groupValues[1].toIntOrNull() ?: (result.size + 1)
                val expression = cleanInline(h3Match.groupValues[2])

                var endIdx = i + 1
                while (endIdx < lines.size) {
                    val nt = lines[endIdx].trim()
                    if (H3_HEADER_REGEX.matches(nt) || PART_HEADER_REGEX.matches(nt)) break
                    endIdx++
                }

                var english = ""
                var nepali = ""
                var situation = ""
                val examples = mutableListOf<MimeticExample>()
                var inExamples = false

                var j = i + 1
                while (j < endIdx) {
                    val lt = lines[j].trim()
                    if (lt.isEmpty() || lt == "---") {
                        j++
                        continue
                    }

                    when {
                        lt.equals("Examples:", ignoreCase = true) -> {
                            inExamples = true
                            j++
                        }
                        !inExamples && lt.startsWith("- English:") -> {
                            english = cleanInline(lt.removePrefix("- English:"))
                            j++
                        }
                        !inExamples && lt.startsWith("- Nepali:") -> {
                            nepali = cleanInline(lt.removePrefix("- Nepali:"))
                            j++
                        }
                        !inExamples && lt.startsWith("- Situation:") -> {
                            situation = cleanInline(lt.removePrefix("- Situation:"))
                            j++
                        }
                        inExamples -> {
                            val exMatch = NUMBERED_EXAMPLE_REGEX.matchEntire(lt)
                            if (exMatch != null) {
                                val ko = cleanInline(exMatch.groupValues[2])
                                var exEng = ""
                                var exNep = ""
                                var k = j + 1
                                while (k < endIdx) {
                                    val et = lines[k].trim()
                                    when {
                                        et.startsWith("- English:") -> {
                                            exEng = cleanInline(et.removePrefix("- English:"))
                                            k++
                                        }
                                        et.startsWith("- Nepali:") -> {
                                            exNep = cleanInline(et.removePrefix("- Nepali:"))
                                            k++
                                        }
                                        et.isEmpty() -> {
                                            val peek = lines.getOrNull(k + 1)?.trim().orEmpty()
                                            if (peek.startsWith("- English:") || peek.startsWith("- Nepali:")) {
                                                k++
                                            } else {
                                                break
                                            }
                                        }
                                        else -> break
                                    }
                                }
                                examples.add(MimeticExample(korean = ko, english = exEng, nepali = exNep))
                                j = k
                            } else {
                                j++
                            }
                        }
                        else -> j++
                    }
                }

                result.add(
                    MimeticIdiomItem(
                        id = "mi_${result.size}",
                        index = result.size,
                        number = entryNumber,
                        category = currentCategory,
                        expression = expression,
                        english = english,
                        nepali = nepali,
                        situation = situation,
                        examples = examples
                    )
                )
                i = endIdx
                continue
            }

            i++
        }

        return result
    }
}
