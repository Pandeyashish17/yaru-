package com.example.data

import android.content.Context

enum class ProverbCategory(val label: String) {
    PROVERB("Proverb"),
    IDIOM("Idiom")
}

data class ProverbExample(
    val korean: String,
    val english: String,
    val nepali: String = ""
)

data class ProverbEntry(
    val id: String,
    val number: Int,
    val category: ProverbCategory = ProverbCategory.PROVERB,
    val korean: String,
    val literalMeaning: String,
    val nepaliMeaning: String,
    val nepaliMessage: String = "",
    val englishMeaning: String,
    val examples: List<ProverbExample> = emptyList()
)

object ProverbsRepository {

    private const val PROVERBS_ASSET_PATH = "grammar/korean_proverbs.txt"
    private const val IDIOMS_ASSET_PATH = "grammar/korean_idioms.txt"

    @Volatile
    private var cached: List<ProverbEntry>? = null

    private val ENTRY_HEADER_REGEX = Regex("^##\\s+(\\d+)\\.\\s+(.+)$")
    private val IDIOM_HEADER_REGEX = Regex("^(\\d+)\\.\\s+(.+)$")
    private val EXAMPLE_NUM_REGEX = Regex("^(\\d+)\\.\\s+(.+)$")
    private val EXAMPLE_TRANS_REGEX = Regex("^[-*]\\s+(.+)$")
    private val EQUALS_DIVIDER_REGEX = Regex("^={5,}$")
    private val CIRCLED_EXAMPLE_REGEX = Regex("^[①②③④⑤⑥⑦⑧⑨⑩]\\s*(.+)$")

    fun loadEntries(context: Context): List<ProverbEntry> {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val proverbsRaw = context.assets.open(PROVERBS_ASSET_PATH)
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val idiomsRaw = runCatching {
                context.assets.open(IDIOMS_ASSET_PATH)
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
            }.getOrDefault("")
            val parsed = parseEntries(proverbsRaw) + parseIdioms(idiomsRaw)
            cached = parsed
            return parsed
        }
    }

    internal fun parseEntries(rawText: String): List<ProverbEntry> {
        val lines = rawText.lines().map { it.trimEnd() }
        val entries = mutableListOf<ProverbEntry>()

        var i = 0
        while (i < lines.size) {
            val headerMatch = ENTRY_HEADER_REGEX.matchEntire(lines[i].trim())
            if (headerMatch == null) {
                i++
                continue
            }

            val number = headerMatch.groupValues[1].toIntOrNull() ?: (entries.size + 1)
            val korean = headerMatch.groupValues[2].trim()

            var literalMeaning = ""
            var nepaliMeaning = ""
            var nepaliMessage = ""
            var englishMeaning = ""
            val examples = mutableListOf<ProverbExample>()

            var j = i + 1
            var activeField = ""

            while (j < lines.size) {
                val trimmed = lines[j].trim()
                if (ENTRY_HEADER_REGEX.matches(trimmed)) break

                if (trimmed.isEmpty()) {
                    j++
                    continue
                }

                when {
                    trimmed.startsWith("**직역") -> {
                        activeField = "literal"
                        val inline = trimmed.substringAfter(":**", "").trim()
                        if (inline.isNotEmpty()) literalMeaning = inline
                    }
                    trimmed.startsWith("**नेपालीमा वास्तविक अर्थ") -> {
                        activeField = "nepali"
                        val inline = trimmed.substringAfter(":**", "").trim()
                        if (inline.isNotEmpty()) nepaliMeaning = inline
                    }
                    trimmed.startsWith("**यसले दिन खोजेको सन्देश") -> {
                        activeField = "message"
                        val inline = trimmed.substringAfter(":**", "").trim()
                        if (inline.isNotEmpty()) nepaliMessage = inline
                    }
                    trimmed.startsWith("**English meaning") -> {
                        activeField = "english"
                        val inline = trimmed.substringAfter(":**", "").trim()
                        if (inline.isNotEmpty()) englishMeaning = inline
                    }
                    trimmed.equals("Examples:", ignoreCase = true) -> {
                        activeField = "examples"
                    }
                    activeField == "examples" -> {
                        val exNumMatch = EXAMPLE_NUM_REGEX.matchEntire(trimmed)
                        if (exNumMatch != null) {
                            val exKorean = exNumMatch.groupValues[2].trim()
                            var exEnglish = ""
                            if (j + 1 < lines.size) {
                                val nextTrim = lines[j + 1].trim()
                                val transMatch = EXAMPLE_TRANS_REGEX.matchEntire(nextTrim)
                                if (transMatch != null) {
                                    exEnglish = transMatch.groupValues[1].trim()
                                    j++
                                }
                            }
                            if (exKorean.isNotEmpty()) {
                                examples.add(ProverbExample(korean = exKorean, english = exEnglish))
                            }
                        } else {
                            val transMatch = EXAMPLE_TRANS_REGEX.matchEntire(trimmed)
                            if (transMatch != null && examples.isNotEmpty() && examples.last().english.isEmpty()) {
                                val prev = examples.removeAt(examples.lastIndex)
                                examples.add(prev.copy(english = transMatch.groupValues[1].trim()))
                            }
                        }
                    }
                    activeField == "literal" -> {
                        literalMeaning = if (literalMeaning.isEmpty()) trimmed else "$literalMeaning $trimmed"
                    }
                    activeField == "nepali" -> {
                        nepaliMeaning = if (nepaliMeaning.isEmpty()) trimmed else "$nepaliMeaning $trimmed"
                    }
                    activeField == "message" -> {
                        nepaliMessage = if (nepaliMessage.isEmpty()) trimmed else "$nepaliMessage $trimmed"
                    }
                    activeField == "english" -> {
                        englishMeaning = if (englishMeaning.isEmpty()) trimmed else "$englishMeaning $trimmed"
                    }
                }
                j++
            }

            entries.add(
                ProverbEntry(
                    id = "proverb_$number",
                    number = number,
                    category = ProverbCategory.PROVERB,
                    korean = korean,
                    literalMeaning = literalMeaning.replace("**", "").trim(),
                    nepaliMeaning = nepaliMeaning.replace("**", "").trim(),
                    nepaliMessage = nepaliMessage.replace("**", "").trim(),
                    englishMeaning = englishMeaning.replace("**", "").trim(),
                    examples = examples
                )
            )
            i = j
        }

        return entries
    }

    internal fun parseIdioms(rawText: String): List<ProverbEntry> {
        if (rawText.isBlank()) return emptyList()
        val lines = rawText.lines().map { it.trimEnd() }
        val entries = mutableListOf<ProverbEntry>()

        var i = 0
        while (i < lines.size) {
            val trimmed = lines[i].trim()
            val headerMatch = IDIOM_HEADER_REGEX.matchEntire(trimmed)
            if (headerMatch == null) {
                i++
                continue
            }

            val number = headerMatch.groupValues[1].toIntOrNull() ?: (entries.size + 1)
            val korean = headerMatch.groupValues[2].trim()

            var literalMeaning = ""
            var englishMeaning = ""
            var nepaliMeaning = ""
            val examples = mutableListOf<ProverbExample>()

            var j = i + 1
            var activeField = ""
            var curExKorean = ""
            var curExEnglish = ""
            var curExNepali = ""
            var exSubField = ""

            fun flushCurrentExample() {
                if (curExKorean.isNotBlank()) {
                    examples.add(
                        ProverbExample(
                            korean = curExKorean.trim(),
                            english = curExEnglish.trim(),
                            nepali = curExNepali.trim()
                        )
                    )
                }
                curExKorean = ""
                curExEnglish = ""
                curExNepali = ""
                exSubField = ""
            }

            while (j < lines.size) {
                val cur = lines[j].trim()
                if (IDIOM_HEADER_REGEX.matches(cur)) break

                if (cur.isEmpty() || EQUALS_DIVIDER_REGEX.matches(cur)) {
                    j++
                    continue
                }

                when {
                    cur.startsWith("Literal meaning:", ignoreCase = true) -> {
                        activeField = "literal"
                        val inline = cur.substringAfter(":", "").trim()
                        if (inline.isNotEmpty()) literalMeaning = inline
                    }
                    cur.startsWith("Actual English meaning:", ignoreCase = true) -> {
                        activeField = "english"
                        val inline = cur.substringAfter(":", "").trim()
                        if (inline.isNotEmpty()) englishMeaning = inline
                    }
                    cur.startsWith("नेपाली अर्थ:") -> {
                        activeField = "nepali"
                        val inline = cur.substringAfter(":", "").trim()
                        if (inline.isNotEmpty()) nepaliMeaning = inline
                    }
                    cur.equals("Examples:", ignoreCase = true) -> {
                        activeField = "examples"
                    }
                    activeField == "examples" -> {
                        val circledMatch = CIRCLED_EXAMPLE_REGEX.matchEntire(cur)
                        when {
                            circledMatch != null -> {
                                flushCurrentExample()
                                curExKorean = circledMatch.groupValues[1].trim()
                                exSubField = "korean"
                            }
                            cur.startsWith("English:") -> {
                                exSubField = "english"
                                curExEnglish = cur.removePrefix("English:").trim()
                            }
                            cur.startsWith("Nepali:") -> {
                                exSubField = "nepali"
                                curExNepali = cur.removePrefix("Nepali:").trim()
                            }
                            exSubField == "korean" -> {
                                curExKorean = if (curExKorean.isEmpty()) cur else "$curExKorean $cur"
                            }
                            exSubField == "english" -> {
                                curExEnglish = if (curExEnglish.isEmpty()) cur else "$curExEnglish $cur"
                            }
                            exSubField == "nepali" -> {
                                curExNepali = if (curExNepali.isEmpty()) cur else "$curExNepali $cur"
                            }
                        }
                    }
                    activeField == "literal" -> {
                        literalMeaning = if (literalMeaning.isEmpty()) cur else "$literalMeaning $cur"
                    }
                    activeField == "english" -> {
                        englishMeaning = if (englishMeaning.isEmpty()) cur else "$englishMeaning $cur"
                    }
                    activeField == "nepali" -> {
                        nepaliMeaning = if (nepaliMeaning.isEmpty()) cur else "$nepaliMeaning $cur"
                    }
                }
                j++
            }
            flushCurrentExample()

            entries.add(
                ProverbEntry(
                    id = "idiom_$number",
                    number = number,
                    category = ProverbCategory.IDIOM,
                    korean = korean,
                    literalMeaning = literalMeaning.replace("**", "").trim(),
                    nepaliMeaning = nepaliMeaning.replace("**", "").trim(),
                    nepaliMessage = "",
                    englishMeaning = englishMeaning.replace("**", "").trim(),
                    examples = examples
                )
            )
            i = j
        }

        return entries
    }
}
