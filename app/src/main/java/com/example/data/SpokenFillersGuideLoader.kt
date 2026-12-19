package com.example.data

import android.content.Context

data class SpokenDialogueLine(
    val speaker: String?,
    val korean: String,
    val meaning: String?
)

data class SpokenConversation(
    val title: String,
    val lines: List<SpokenDialogueLine>
)

data class SpokenFillerItem(
    val id: String,
    val index: Int,
    val number: Int,
    val category: String,
    val expression: String,
    val english: String,
    val nepali: String,
    val usageOrNote: String?,
    val conversations: List<SpokenConversation>
) {
    val searchableText: String
        get() = buildString {
            append(expression).append(' ')
            append(category).append(' ')
            append(english).append(' ')
            append(nepali).append(' ')
            if (!usageOrNote.isNullOrBlank()) append(usageOrNote).append(' ')
            conversations.forEach { conv ->
                append(conv.title).append(' ')
                conv.lines.forEach { line ->
                    append(line.korean).append(' ')
                    if (!line.meaning.isNullOrBlank()) append(line.meaning).append(' ')
                }
            }
        }

    fun toRawText(): String = buildString {
        appendLine("$expression ($category)")
        if (nepali.isNotBlank()) appendLine("Nepali: $nepali")
        if (english.isNotBlank()) appendLine("English: $english")
        if (!usageOrNote.isNullOrBlank()) appendLine(usageOrNote)
        conversations.forEach { conv ->
            appendLine()
            appendLine(conv.title)
            conv.lines.forEach { line ->
                val prefix = if (!line.speaker.isNullOrBlank()) "${line.speaker}: " else "• "
                val meaningPart = if (!line.meaning.isNullOrBlank()) " (${line.meaning})" else ""
                appendLine("$prefix${line.korean}$meaningPart")
            }
        }
    }.trim()
}

object SpokenFillersGuideLoader {

    val CATEGORIES = listOf("All", "Fillers", "Reactions", "Softeners", "Endings")

    @Volatile
    private var cachedItems: List<SpokenFillerItem>? = null

    private val PART_HEADER_REGEX = Regex("^#\\s+PART\\s+(\\d+)\\.\\s+(.+)$")
    private val H2_ENTRY_REGEX = Regex("^##\\s+(\\d+)\\.\\s+(.+)$")
    private val SPEAKER_LINE_REGEX = Regex("^([AB]):\\s+(.+)$")
    private val TRAILING_PAREN_REGEX = Regex("^(.+?)\\s*\\(([^()]+)\\)\\s*$")
    private val BOLD_REGEX = Regex("\\*\\*(.+?)\\*\\*")
    private val INLINE_AB_REGEX = Regex("^A:\\s+(.+?)\\s*\\(([^()]+)\\)\\s+B:\\s+(.+?)\\s*\\(([^()]+)\\)\\s*$")

    fun loadItems(context: Context): List<SpokenFillerItem> {
        cachedItems?.let { return it }
        synchronized(this) {
            cachedItems?.let { return it }
            val text = context.assets.open("grammar/spoken_fillers_guide.txt")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseItems(text)
            cachedItems = parsed
            return parsed
        }
    }

    private fun cleanInline(text: String): String = text.replace(BOLD_REGEX, "$1").trim()

    internal fun parseItems(rawText: String): List<SpokenFillerItem> {
        val lines = rawText.lines().map { it.trimEnd() }
        val result = mutableListOf<SpokenFillerItem>()

        var currentCategory = "Fillers"
        var i = 0
        while (i < lines.size) {
            val trimmed = lines[i].trim()
            val partMatch = PART_HEADER_REGEX.matchEntire(trimmed)
            if (partMatch != null) {
                currentCategory = when (partMatch.groupValues[1]) {
                    "1" -> "Fillers"
                    "2" -> "Reactions"
                    "3" -> "Softeners"
                    "4" -> "Endings"
                    else -> "Fillers"
                }
                i++
                continue
            }

            val entryMatch = H2_ENTRY_REGEX.matchEntire(trimmed)
            if (entryMatch != null) {
                val number = entryMatch.groupValues[1].toIntOrNull() ?: (result.size + 1)
                val expression = cleanInline(entryMatch.groupValues[2])

                var j = i + 1
                while (j < lines.size) {
                    val nt = lines[j].trim()
                    if (PART_HEADER_REGEX.matches(nt) || H2_ENTRY_REGEX.matches(nt)) break
                    j++
                }

                val entryLines = lines.subList(i + 1, j)
                result.add(
                    parseEntry(
                        globalIndex = result.size,
                        number = number,
                        category = currentCategory,
                        expression = expression,
                        bodyLines = entryLines
                    )
                )
                i = j
                continue
            }

            i++
        }

        return result
    }

    private fun parseEntry(
        globalIndex: Int,
        number: Int,
        category: String,
        expression: String,
        bodyLines: List<String>
    ): SpokenFillerItem {
        var english = ""
        var nepali = ""
        val notes = mutableListOf<String>()
        val conversations = mutableListOf<SpokenConversation>()

        var currentConvTitle: String? = null
        var currentConvLines = mutableListOf<SpokenDialogueLine>()

        fun flushConversation() {
            if (currentConvTitle != null && currentConvLines.isNotEmpty()) {
                conversations.add(SpokenConversation(title = currentConvTitle!!, lines = currentConvLines.toList()))
            }
            currentConvTitle = null
            currentConvLines = mutableListOf()
        }

        for (rawLine in bodyLines) {
            val t = rawLine.trim()
            if (t.isEmpty() || t == "---") continue

            when {
                t.startsWith("**English:**") -> {
                    english = cleanInline(t.removePrefix("**English:**"))
                }
                t.startsWith("**Nepali:**") -> {
                    nepali = cleanInline(t.removePrefix("**Nepali:**"))
                }
                t.startsWith("**Usage:**") -> {
                    notes.add(cleanInline(t.removePrefix("**Usage:**")))
                }
                t.startsWith("**Note:**") -> {
                    notes.add("Note: ${cleanInline(t.removePrefix("**Note:**"))}")
                }
                t.startsWith("**Conversation") && t.endsWith("**") -> {
                    flushConversation()
                    currentConvTitle = cleanInline(t)
                }
                t.equals("**Examples:**", ignoreCase = true) -> {
                    flushConversation()
                    currentConvTitle = "Examples"
                }
                t.startsWith("- ") -> {
                    if (currentConvTitle == null) {
                        currentConvTitle = "Examples"
                    }
                    val content = cleanInline(t.removePrefix("- "))
                    val inlineAb = INLINE_AB_REGEX.matchEntire(content)
                    if (inlineAb != null) {
                        currentConvLines.add(
                            SpokenDialogueLine(
                                speaker = "A",
                                korean = inlineAb.groupValues[1].trim(),
                                meaning = inlineAb.groupValues[2].trim()
                            )
                        )
                        currentConvLines.add(
                            SpokenDialogueLine(
                                speaker = "B",
                                korean = inlineAb.groupValues[3].trim(),
                                meaning = inlineAb.groupValues[4].trim()
                            )
                        )
                    } else {
                        val spkMatch = SPEAKER_LINE_REGEX.matchEntire(content)
                        if (spkMatch != null) {
                            val speaker = spkMatch.groupValues[1]
                            val (ko, meaning) = splitKoreanAndTrailingMeaning(spkMatch.groupValues[2].trim())
                            currentConvLines.add(SpokenDialogueLine(speaker = speaker, korean = ko, meaning = meaning))
                        } else {
                            val (ko, meaning) = splitKoreanAndTrailingMeaning(content)
                            currentConvLines.add(SpokenDialogueLine(speaker = null, korean = ko, meaning = meaning))
                        }
                    }
                }
            }
        }
        flushConversation()

        return SpokenFillerItem(
            id = "${category.lowercase()}_$number",
            index = globalIndex,
            number = number,
            category = category,
            expression = expression,
            english = english,
            nepali = nepali,
            usageOrNote = notes.joinToString("\n").ifBlank { null },
            conversations = conversations
        )
    }

    private fun splitKoreanAndTrailingMeaning(text: String): Pair<String, String?> {
        val match = TRAILING_PAREN_REGEX.matchEntire(text)
        return if (match != null) {
            match.groupValues[1].trim() to match.groupValues[2].trim()
        } else {
            text to null
        }
    }
}
