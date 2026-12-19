package com.example.data

import android.content.Context

data class PassiveCausativeExample(
    val korean: String,
    val english: String,
    val nepali: String
)

data class PassiveCausativeItem(
    val id: String,
    val index: Int,
    val number: Int,
    val type: String, // "Passive", "Causative", "Both"
    val baseVerb: String,
    val derivedVerb: String,
    val displayTitle: String,
    val baseNepali: String,
    val baseEnglish: String,
    val derivedNepali: String,
    val derivedEnglish: String,
    val examples: List<PassiveCausativeExample>,
    val sectionTitle: String = ""
) {
    fun toRawText(): String = buildString {
        appendLine("$number. $displayTitle [$type]")
        if (baseVerb.isNotBlank() && (baseNepali.isNotBlank() || baseEnglish.isNotBlank())) {
            appendLine()
            appendLine(baseVerb)
            if (baseNepali.isNotBlank()) appendLine("Nepali: $baseNepali")
            if (baseEnglish.isNotBlank()) appendLine("English: $baseEnglish")
        }
        if (derivedVerb.isNotBlank() && (derivedNepali.isNotBlank() || derivedEnglish.isNotBlank())) {
            appendLine()
            appendLine(derivedVerb)
            if (derivedNepali.isNotBlank()) appendLine("Nepali: $derivedNepali")
            if (derivedEnglish.isNotBlank()) appendLine("English: $derivedEnglish")
        }
        if (examples.isNotEmpty()) {
            appendLine()
            appendLine("Examples:")
            examples.forEach { ex ->
                appendLine("- ${ex.korean}")
                if (ex.nepali.isNotBlank()) appendLine("  Nepali: ${ex.nepali}")
                if (ex.english.isNotBlank()) appendLine("  English: ${ex.english}")
            }
        }
    }.trimEnd()
}

data class PassiveCausativeSuffixPair(
    val suffix: String,
    val example: String,
    val note: String
)

object PassiveCausativeGuideLoader {

    val TYPES = listOf("All", "Passive", "Causative", "Both")

    val PASSIVE_SUFFIXES = listOf(
        PassiveCausativeSuffixPair("이", "보다 → 보이다", "हेर्नु → देखिनु"),
        PassiveCausativeSuffixPair("히", "닫다 → 닫히다", "बन्द गर्नु → बन्द हुनु"),
        PassiveCausativeSuffixPair("리", "열다 → 열리다", "खोल्नु → खुल्नु"),
        PassiveCausativeSuffixPair("기", "읽다 → 읽히다 / 끊다 → 끊기다", "पढ्नु → पढिनु / काट्नु → काटिनु")
    )

    val CAUSATIVE_SUFFIXES = listOf(
        PassiveCausativeSuffixPair("이", "먹다 → 먹이다", "खानु → खुवाउनु"),
        PassiveCausativeSuffixPair("히", "입다 → 입히다", "लगाउनु → लगाइदिनु"),
        PassiveCausativeSuffixPair("리", "울다 → 울리다", "रुनु → रुवाउनु"),
        PassiveCausativeSuffixPair("기", "웃다 → 웃기다", "हाँस्नु → हँसाउनु"),
        PassiveCausativeSuffixPair("우", "자다 → 재우다", "सुत्नु → सुताउनु"),
        PassiveCausativeSuffixPair("구", "돋다 → 돋우다", "उभिनु/बढ्नु → जगाउनु/बढाउनु"),
        PassiveCausativeSuffixPair("추", "낮다 → 낮추다", "होचो हुनु → होचो पार्नु")
    )

    val EXTRA_CHANGE_OF_STATE_EXAMPLES = listOf(
        "만들다 → 만들어지다" to "बनाउनु → बन्नु (To make → To be made)",
        "바꾸다 → 바뀌다" to "फेर्नु → फेरिनु (To change → To be changed)",
        "정하다 → 정해지다" to "तय गर्नु → तय हुनु (To decide → To be decided)",
        "고치다 → 고쳐지다" to "सच्याउनु/मर्मत गर्नु → सच्याइनु (To fix → To be fixed)",
        "이루다 → 이루어지다" to "पूरा गर्नु → पूरा हुनु (To achieve → To be achieved)",
        "끝내다 → 끝나다" to "सकाउनु → सकिनु (To finish → To end)",
        "시작하다 → 시작되다" to "सुरु गर्नु → सुरु हुनु (To start → To be started)"
    )

    @Volatile
    private var cachedItems: List<PassiveCausativeItem>? = null

    private val ENTRY_PAIR_REGEX = Regex("^(\\d+)\\.\\s+(.+?)\\s*→\\s*(.+?)\\s*\\[(.+?)]\\s*$")
    private val ENTRY_SINGLE_REGEX = Regex("^(\\d+)\\.\\s+([^\\[]+?)\\s*\\[(.+?)]\\s*$")
    private val ENTRY_NOTE_REGEX = Regex("^(\\d+)\\.\\s+(.+)$")
    private val SECTION_HEADER_REGEX = Regex("^([1-4])\\.\\s+(.+)$")
    private val SEPARATOR_REGEX = Regex("^[-=]{10,}$")

    fun loadItems(context: Context): List<PassiveCausativeItem> {
        cachedItems?.let { return it }
        synchronized(this) {
            cachedItems?.let { return it }
            val text = context.assets.open("grammar/passive_causative_guide.txt")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseItems(text)
            cachedItems = parsed
            return parsed
        }
    }

    internal fun parseItems(rawText: String): List<PassiveCausativeItem> {
        val lines = rawText.lines().map { it.trimEnd() }
        val result = mutableListOf<PassiveCausativeItem>()

        var currentSection = ""
        var inSummaryOrNote = false

        var i = 0
        while (i < lines.size) {
            val trimmed = lines[i].trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                i++
                continue
            }

            // Detect section banners delimited by ====
            if (trimmed.startsWith("====")) {
                val nextLine = lines.getOrNull(i + 1)?.trim().orEmpty()
                if (nextLine.startsWith("5. QUICK SUMMARY") || nextLine.startsWith("IMPORTANT GRAMMAR NOTE")) {
                    inSummaryOrNote = true
                    break
                }
                val secMatch = SECTION_HEADER_REGEX.matchEntire(nextLine)
                if (secMatch != null) {
                    currentSection = secMatch.groupValues[2].trim()
                    i += 3
                    continue
                }
                i++
                continue
            }
            if (inSummaryOrNote) break

            val pairMatch = ENTRY_PAIR_REGEX.matchEntire(trimmed)
            val singleMatch = if (pairMatch == null) ENTRY_SINGLE_REGEX.matchEntire(trimmed) else null
            val noteMatch = if (pairMatch == null && singleMatch == null) {
                ENTRY_NOTE_REGEX.matchEntire(trimmed)
            } else null

            if (pairMatch != null || singleMatch != null || noteMatch != null) {
                val entryNum = (pairMatch ?: singleMatch ?: noteMatch)!!.groupValues[1].toInt()
                val startBody = i + 1
                var endBody = startBody
                while (endBody < lines.size) {
                    val lt = lines[endBody].trim()
                    if (SEPARATOR_REGEX.matches(lt)) break
                    if (ENTRY_PAIR_REGEX.matches(lt) || ENTRY_SINGLE_REGEX.matches(lt)) break
                    endBody++
                }
                val bodyLines = lines.subList(startBody, endBody)

                val item = when {
                    pairMatch != null -> {
                        val baseVerb = pairMatch.groupValues[2].trim()
                        val derivedVerb = pairMatch.groupValues[3].trim()
                        val rawType = pairMatch.groupValues[4].trim().uppercase()
                        val type = mapType(rawType)
                        parsePairEntry(
                            index = result.size,
                            number = entryNum,
                            type = type,
                            baseVerb = baseVerb,
                            derivedVerb = derivedVerb,
                            sectionTitle = currentSection,
                            bodyLines = bodyLines
                        )
                    }
                    singleMatch != null -> {
                        val verb = singleMatch.groupValues[2].trim()
                        val type = mapType(singleMatch.groupValues[3].trim().uppercase())
                        parseSingleEntry(
                            index = result.size,
                            number = entryNum,
                            type = type,
                            verb = verb,
                            sectionTitle = currentSection,
                            bodyLines = bodyLines
                        )
                    }
                    else -> {
                        val title = noteMatch!!.groupValues[2].trim()
                        parseComparisonEntry(
                            index = result.size,
                            number = entryNum,
                            title = title,
                            sectionTitle = currentSection,
                            bodyLines = bodyLines
                        )
                    }
                }
                result.add(item)
                val stopLine = lines.getOrNull(endBody)?.trim().orEmpty()
                i = if (stopLine.startsWith("====")) endBody else endBody + 1
                continue
            }

            i++
        }

        return result
    }

    private fun mapType(raw: String): String = when {
        raw.contains("PASSIVE") && raw.contains("CAUSATIVE") -> "Both"
        raw.contains("CAUSATIVE") -> "Causative"
        else -> "Passive"
    }

    private fun parsePairEntry(
        index: Int,
        number: Int,
        type: String,
        baseVerb: String,
        derivedVerb: String,
        sectionTitle: String,
        bodyLines: List<String>
    ): PassiveCausativeItem {
        var baseNepali = ""
        var baseEnglish = ""
        var derivedNepali = ""
        var derivedEnglish = ""
        var mode = "" // "base", "derived", "examples"
        val examples = mutableListOf<PassiveCausativeExample>()

        var j = 0
        while (j < bodyLines.size) {
            val t = bodyLines[j].trim()
            if (t.isEmpty()) {
                j++
                continue
            }
            when {
                t.equals("Example:", ignoreCase = true) || t.equals("Examples:", ignoreCase = true) -> {
                    mode = "examples"
                    j++
                }
                t == baseVerb && mode != "examples" -> {
                    mode = "base"
                    j++
                }
                t == derivedVerb && mode != "examples" -> {
                    mode = "derived"
                    j++
                }
                mode == "base" && t.startsWith("- Nepali:") -> {
                    baseNepali = t.removePrefix("- Nepali:").trim()
                    j++
                }
                mode == "base" && t.startsWith("- English:") -> {
                    baseEnglish = t.removePrefix("- English:").trim()
                    j++
                }
                mode == "derived" && t.startsWith("- Nepali:") -> {
                    derivedNepali = t.removePrefix("- Nepali:").trim()
                    j++
                }
                mode == "derived" && t.startsWith("- English:") -> {
                    derivedEnglish = t.removePrefix("- English:").trim()
                    j++
                }
                mode == "examples" && t.startsWith("- ") -> {
                    val ko = t.removePrefix("- ").trim()
                    var eng = ""
                    var nep = ""
                    var k = j + 1
                    while (k < bodyLines.size) {
                        val nt = bodyLines[k].trim()
                        when {
                            nt.startsWith("English:") -> {
                                eng = nt.removePrefix("English:").trim()
                                k++
                            }
                            nt.startsWith("Nepali:") -> {
                                nep = nt.removePrefix("Nepali:").trim()
                                k++
                            }
                            nt.isEmpty() -> {
                                val peek = bodyLines.getOrNull(k + 1)?.trim().orEmpty()
                                if (peek.startsWith("English:") || peek.startsWith("Nepali:")) k++ else break
                            }
                            else -> break
                        }
                    }
                    examples.add(PassiveCausativeExample(korean = ko, english = eng, nepali = nep))
                    j = k
                }
                else -> j++
            }
        }

        return PassiveCausativeItem(
            id = "pc_$number",
            index = index,
            number = number,
            type = type,
            baseVerb = baseVerb,
            derivedVerb = derivedVerb,
            displayTitle = "$baseVerb → $derivedVerb",
            baseNepali = baseNepali,
            baseEnglish = baseEnglish,
            derivedNepali = derivedNepali,
            derivedEnglish = derivedEnglish,
            examples = examples,
            sectionTitle = sectionTitle
        )
    }

    private fun parseSingleEntry(
        index: Int,
        number: Int,
        type: String,
        verb: String,
        sectionTitle: String,
        bodyLines: List<String>
    ): PassiveCausativeItem {
        var baseVerb = ""
        var derivedNepali = ""
        var derivedEnglish = ""
        var inExamples = false
        val examples = mutableListOf<PassiveCausativeExample>()

        var j = 0
        while (j < bodyLines.size) {
            val t = bodyLines[j].trim()
            if (t.isEmpty()) {
                j++
                continue
            }
            when {
                t.equals("Example:", ignoreCase = true) || t.equals("Examples:", ignoreCase = true) -> {
                    inExamples = true
                    j++
                }
                !inExamples && t.startsWith("Base:") -> {
                    baseVerb = t.removePrefix("Base:").trim()
                    j++
                }
                !inExamples && t.startsWith("Nepali:") -> {
                    derivedNepali = t.removePrefix("Nepali:").trim()
                    j++
                }
                !inExamples && t.startsWith("English:") -> {
                    derivedEnglish = t.removePrefix("English:").trim()
                    j++
                }
                inExamples && t.startsWith("- ") -> {
                    val ko = t.removePrefix("- ").trim()
                    var eng = ""
                    var nep = ""
                    var k = j + 1
                    while (k < bodyLines.size) {
                        val nt = bodyLines[k].trim()
                        when {
                            nt.startsWith("English:") -> {
                                eng = nt.removePrefix("English:").trim()
                                k++
                            }
                            nt.startsWith("Nepali:") -> {
                                nep = nt.removePrefix("Nepali:").trim()
                                k++
                            }
                            nt.isEmpty() -> {
                                val peek = bodyLines.getOrNull(k + 1)?.trim().orEmpty()
                                if (peek.startsWith("English:") || peek.startsWith("Nepali:")) k++ else break
                            }
                            else -> break
                        }
                    }
                    examples.add(PassiveCausativeExample(korean = ko, english = eng, nepali = nep))
                    j = k
                }
                else -> j++
            }
        }

        val displayTitle = if (baseVerb.isNotBlank()) "$baseVerb → $verb" else verb
        return PassiveCausativeItem(
            id = "pc_$number",
            index = index,
            number = number,
            type = type,
            baseVerb = baseVerb,
            derivedVerb = verb,
            displayTitle = displayTitle,
            baseNepali = "",
            baseEnglish = "",
            derivedNepali = derivedNepali,
            derivedEnglish = derivedEnglish,
            examples = examples,
            sectionTitle = sectionTitle
        )
    }

    private fun parseComparisonEntry(
        index: Int,
        number: Int,
        title: String,
        sectionTitle: String,
        bodyLines: List<String>
    ): PassiveCausativeItem {
        val descLines = mutableListOf<String>()
        val examples = mutableListOf<PassiveCausativeExample>()
        var inExamples = false

        var j = 0
        while (j < bodyLines.size) {
            val t = bodyLines[j].trim()
            if (t.isEmpty()) {
                j++
                continue
            }
            when {
                t.equals("Example:", ignoreCase = true) || t.equals("Examples:", ignoreCase = true) -> {
                    inExamples = true
                    j++
                }
                !inExamples -> {
                    descLines.add(t)
                    j++
                }
                inExamples && t.startsWith("- ") -> {
                    val ko = t.removePrefix("- ").trim()
                    var eng = ""
                    var nep = ""
                    var k = j + 1
                    while (k < bodyLines.size) {
                        val nt = bodyLines[k].trim()
                        when {
                            nt.startsWith("English:") -> {
                                eng = nt.removePrefix("English:").trim()
                                k++
                            }
                            nt.startsWith("Nepali:") -> {
                                nep = nt.removePrefix("Nepali:").trim()
                                k++
                            }
                            else -> break
                        }
                    }
                    examples.add(PassiveCausativeExample(korean = ko, english = eng, nepali = nep))
                    j = k
                }
                else -> j++
            }
        }

        val derivedNepali = descLines.joinToString("\n")
        return PassiveCausativeItem(
            id = "pc_$number",
            index = index,
            number = number,
            type = "Both",
            baseVerb = "보이다 vs 들리다",
            derivedVerb = "보이다 · 들리다",
            displayTitle = title,
            baseNepali = "",
            baseEnglish = "",
            derivedNepali = derivedNepali,
            derivedEnglish = "Comparison between visual and auditory passive verbs",
            examples = examples,
            sectionTitle = sectionTitle
        )
    }
}
