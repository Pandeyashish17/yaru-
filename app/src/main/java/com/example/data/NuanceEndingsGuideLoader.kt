package com.example.data

import android.content.Context

object NuanceEndingsGuideLoader {

    @Volatile
    private var cachedGuide: TenseGuide? = null

    private val PART_HEADER_REGEX = Regex("^PART\\s+(\\d+)\\s*:\\s*(.+)$")
    private val FINAL_NOTE_REGEX = Regex("^FINAL\\s+LEARNING\\s+NOTE$")
    private val EQUALS_DIVIDER_REGEX = Regex("^={5,}$")
    private val DASH_DIVIDER_REGEX = Regex("^-{5,}$")
    private val H2_HEADER_REGEX = Regex("^##\\s+(.+)$")
    private val H3_HEADER_REGEX = Regex("^###\\s+(.+)$")
    private val BULLET_LINE_REGEX = Regex("^[-*]\\s+(.+)$")
    private val NUMBERED_LINE_REGEX = Regex("^(\\d+)\\.\\s+(.+)$")

    private val NOTE_PREFIXES = listOf("महत्त्वपूर्ण:", "ध्यान दिनुहोस्:")
    private val TRANSLATION_LABELS = setOf("नेपाली:", "English:", "Situation:")

    fun loadGuide(context: Context): TenseGuide {
        cachedGuide?.let { return it }
        synchronized(this) {
            cachedGuide?.let { return it }
            val text = context.assets.open("grammar/nuance_endings_guide.txt")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseGuide(text)
            cachedGuide = parsed
            return parsed
        }
    }

    internal fun parseGuide(rawText: String): TenseGuide {
        val lines = rawText.lines().map { it.trimEnd() }

        val partBounds = mutableListOf<Triple<Int, String, String>>()
        for (i in lines.indices) {
            val trimmed = lines[i].trim()
            val partMatch = PART_HEADER_REGEX.matchEntire(trimmed)
            if (partMatch != null) {
                val partNum = partMatch.groupValues[1]
                val title = partMatch.groupValues[2].trim()
                partBounds.add(Triple(i, "Part $partNum", title))
                continue
            }
            if (FINAL_NOTE_REGEX.matches(trimmed)) {
                partBounds.add(Triple(i, "Final Note", "Final Learning Note"))
            }
        }

        val chapters = partBounds.mapIndexed { idx, (startLine, badge, title) ->
            val endLine = if (idx + 1 < partBounds.size) partBounds[idx + 1].first else lines.size
            val bodyLines = lines.subList(startLine + 1, endLine)
            val blocks = parseBlocks(bodyLines)
            val subHeadings = blocks.filterIsInstance<TenseBlock.SubHeading>()
            val preview = subHeadings.firstOrNull()?.text
                ?: blocks.filterIsInstance<TenseBlock.ExampleBlock>()
                    .firstOrNull { it.korean.isNotBlank() }
                    ?.korean
                ?: blocks.filterIsInstance<TenseBlock.ParagraphBlock>().firstOrNull()?.text
                ?: title

            val rawChapterText = lines.subList(startLine, endLine)
                .joinToString("\n") { it.trimEnd() }
                .trim()

            TenseChapter(
                index = idx,
                badge = badge,
                title = title,
                sectionCount = subHeadings.size.coerceAtLeast(1),
                preview = preview,
                rawText = rawChapterText,
                blocks = blocks
            )
        }

        return TenseGuide(
            title = "Nuance & Emotion Endings",
            koreanSubtitle = "종결어미 (-네요 · -군요 · -더라고요 · -거든요 · -잖아요 · -는데요)",
            nepaliSubtitle = "११ भाग · नेपाली व्याख्या, तुलना र उदाहरण",
            chapters = chapters
        )
    }

    private fun isHangulLead(text: String): Boolean {
        val t = text.trim()
        val body = if (t.startsWith("A:") || t.startsWith("B:")) t.drop(2).trimStart() else t
        val firstChar = body.firstOrNull { !it.isWhitespace() && it != '"' && it != '(' } ?: return false
        return firstChar in '\uAC00'..'\uD7A3' || firstChar in '\u3131'..'\u318E'
    }

    private fun isStructuralStart(lines: List<String>, index: Int): Boolean {
        if (index !in lines.indices) return true
        val t = lines[index].trim()
        if (t.isEmpty()) return true
        return EQUALS_DIVIDER_REGEX.matches(t) ||
            DASH_DIVIDER_REGEX.matches(t) ||
            t.startsWith("##") ||
            t.startsWith("###") ||
            BULLET_LINE_REGEX.matches(t) ||
            NUMBERED_LINE_REGEX.matches(t) ||
            NOTE_PREFIXES.any { t.startsWith(it) } ||
            TRANSLATION_LABELS.any { t == it || t.startsWith("$it ") }
    }

    private fun parseBlocks(lines: List<String>): List<TenseBlock> {
        val blocks = mutableListOf<TenseBlock>()
        var i = 0

        fun nextNonBlankIndex(from: Int): Int {
            var j = from
            while (j < lines.size) {
                val t = lines[j].trim()
                if (t.isNotEmpty() && !EQUALS_DIVIDER_REGEX.matches(t)) return j
                j++
            }
            return -1
        }

        // Consumes contiguous translation lines OR blank-separated Nepali:/English:/Situation: blocks
        fun consumeTranslations(startFrom: Int, includeSituation: Boolean = true): Triple<List<String>, String?, Int> {
            val meanings = mutableListOf<String>()
            var situation: String? = null
            var j = startFrom

            while (j < lines.size) {
                val t = lines[j].trim()
                if (t.isEmpty()) {
                    val peekIdx = nextNonBlankIndex(j + 1)
                    val peek = if (peekIdx != -1) lines[peekIdx].trim() else ""
                    val isTaggedLabel = peek.startsWith("नेपाली:") ||
                        peek.startsWith("English:") ||
                        (includeSituation && peek.startsWith("Situation:"))
                    if (isTaggedLabel) {
                        j = peekIdx
                        continue
                    }
                    break
                }

                if (t == "नेपाली:" || t == "English:") {
                    val valIdx = nextNonBlankIndex(j + 1)
                    if (valIdx != -1 && !isStructuralStart(lines, valIdx)) {
                        val valueLines = mutableListOf<String>()
                        var k = valIdx
                        while (k < lines.size) {
                            val vt = lines[k].trim()
                            if (vt.isEmpty() || isStructuralStart(lines, k)) break
                            valueLines.add(vt)
                            k++
                        }
                        if (valueLines.isNotEmpty()) {
                            meanings.add("$t ${valueLines.joinToString(" ")}")
                        }
                        j = k
                        continue
                    }
                    break
                } else if (t.startsWith("नेपाली:") || t.startsWith("English:")) {
                    meanings.add(t)
                    j++
                    continue
                } else if (includeSituation && t == "Situation:") {
                    val valIdx = nextNonBlankIndex(j + 1)
                    if (valIdx != -1 && !isStructuralStart(lines, valIdx)) {
                        val sitLines = mutableListOf<String>()
                        var k = valIdx
                        while (k < lines.size) {
                            val vt = lines[k].trim()
                            if (vt.isEmpty() || isStructuralStart(lines, k)) break
                            sitLines.add(vt)
                            k++
                        }
                        situation = sitLines.joinToString(" ").ifBlank { null }
                        j = k
                        continue
                    }
                    break
                } else if (includeSituation && t.startsWith("Situation:")) {
                    situation = t.removePrefix("Situation:").trim().ifBlank { null }
                    j++
                    continue
                } else if (meanings.isEmpty() && !isStructuralStart(lines, j) && !isHangulLead(t) && !t.contains("→")) {
                    // Untapped contiguous translation lines directly under Korean sentence (e.g. 먹었어요.\nमैले खाएँ।\nI ate.)
                    while (j < lines.size) {
                        val nt = lines[j].trim()
                        if (nt.isEmpty() || isStructuralStart(lines, j) || isHangulLead(nt) || nt.contains("→")) break
                        meanings.add(nt)
                        j++
                    }
                    continue
                } else {
                    break
                }
            }
            return Triple(meanings, situation, j)
        }

        while (i < lines.size) {
            val trimmed = lines[i].trim()
            if (trimmed.isEmpty() || EQUALS_DIVIDER_REGEX.matches(trimmed)) {
                i++
                continue
            }

            // 1. Boxed dashed subheading (----- ... -----)
            if (DASH_DIVIDER_REGEX.matches(trimmed)) {
                var closeIdx = -1
                val limit = (i + 5).coerceAtMost(lines.size - 1)
                for (k in (i + 1)..limit) {
                    if (DASH_DIVIDER_REGEX.matches(lines[k].trim())) {
                        closeIdx = k
                        break
                    }
                }
                if (closeIdx > i + 1) {
                    val title = lines.subList(i + 1, closeIdx)
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .joinToString(" ")
                    if (title.isNotEmpty()) {
                        blocks.add(TenseBlock.SubHeading(title))
                    }
                    i = closeIdx + 1
                } else {
                    i++
                }
                continue
            }

            // 2. Markdown headings (###, ##)
            H3_HEADER_REGEX.matchEntire(trimmed)?.let {
                blocks.add(TenseBlock.SubHeading(it.groupValues[1].trim()))
                i++
                continue
            }
            H2_HEADER_REGEX.matchEntire(trimmed)?.let {
                blocks.add(TenseBlock.SubHeading(it.groupValues[1].trim()))
                i++
                continue
            }

            // 3. Bullet lists (- ...)
            if (BULLET_LINE_REGEX.matches(trimmed)) {
                val items = mutableListOf<String>()
                while (i < lines.size) {
                    val cur = lines[i].trim()
                    val bm = BULLET_LINE_REGEX.matchEntire(cur) ?: break
                    items.add(bm.groupValues[1].trim())
                    i++
                }
                if (items.isNotEmpty()) {
                    blocks.add(TenseBlock.BulletGroupBlock(items))
                }
                continue
            }

            // 4. Note callouts (महत्त्वपूर्ण: / ध्यान दिनुहोस्:)
            val notePrefix = NOTE_PREFIXES.firstOrNull { trimmed.startsWith(it) }
            if (notePrefix != null) {
                val cleanLabel = notePrefix.removeSuffix(":")
                val inlineBody = trimmed.removePrefix(notePrefix).trim()
                if (inlineBody.isNotEmpty()) {
                    blocks.add(TenseBlock.NoteBlock(label = cleanLabel, body = inlineBody))
                    i++
                } else {
                    val nextIdx = nextNonBlankIndex(i + 1)
                    if (nextIdx != -1 && !isStructuralStart(lines, nextIdx)) {
                        val bodyLines = mutableListOf<String>()
                        var k = nextIdx
                        while (k < lines.size) {
                            val t = lines[k].trim()
                            if (t.isEmpty() || isStructuralStart(lines, k)) break
                            bodyLines.add(t)
                            k++
                        }
                        blocks.add(TenseBlock.NoteBlock(label = cleanLabel, body = bodyLines.joinToString("\n")))
                        i = k
                    } else {
                        blocks.add(TenseBlock.SubHeading(cleanLabel))
                        i++
                    }
                }
                continue
            }

            // 5. Numbered examples / points
            val numMatch = NUMBERED_LINE_REGEX.matchEntire(trimmed)
            if (numMatch != null) {
                val num = numMatch.groupValues[1]
                val content = numMatch.groupValues[2].trim()

                // Check for indented multi-line block (e.g. Verb 1..5 comparisons & dialogue #1..4)
                val indentedSubLines = mutableListOf<String>()
                var j = i + 1
                while (j < lines.size) {
                    val rawNext = lines[j]
                    val nt = rawNext.trim()
                    if (nt.isEmpty()) {
                        val peekRaw = lines.getOrNull(j + 1) ?: break
                        val peekTrim = peekRaw.trim()
                        if (peekRaw.startsWith("   ") && peekTrim.isNotEmpty() && !NUMBERED_LINE_REGEX.matches(peekTrim)) {
                            j++
                            continue
                        } else {
                            break
                        }
                    }
                    if (rawNext.startsWith("   ") && !NUMBERED_LINE_REGEX.matches(nt) && !DASH_DIVIDER_REGEX.matches(nt)) {
                        indentedSubLines.add(nt)
                        j++
                    } else {
                        break
                    }
                }

                if (indentedSubLines.isNotEmpty()) {
                    val extra = indentedSubLines.joinToString("\n")
                    if (isHangulLead(content)) {
                        blocks.add(
                            TenseBlock.ExampleBlock(
                                numberPrefix = num,
                                korean = content,
                                nepaliMeaning = extra
                            )
                        )
                    } else {
                        blocks.add(
                            TenseBlock.ExampleBlock(
                                numberPrefix = num,
                                korean = "",
                                nepaliMeaning = "$content\n$extra"
                            )
                        )
                    }
                    i = j
                    continue
                }

                // Check for blank-separated नेपाली:/English:/Situation: lines (Part 1..7 Detailed examples)
                if (isHangulLead(content) && !content.contains("→")) {
                    val (meanings, situation, endIdx) = consumeTranslations(i + 1)
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            numberPrefix = num,
                            korean = content,
                            nepaliMeaning = meanings.joinToString("\n").ifBlank { null },
                            explanation = situation
                        )
                    )
                    i = endIdx
                    continue
                }

                // Arrow/numbered rule line (e.g. "1. 오다 → 오네요" or "1. Surprise")
                if (TenseDataLoader.containsHangul(content) && content.contains("→")) {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            numberPrefix = num,
                            korean = content
                        )
                    )
                } else {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            numberPrefix = num,
                            korean = "",
                            nepaliMeaning = content
                        )
                    )
                }
                i++
                continue
            }

            // 6. Dialogue A: ... / B: ... or Hangul example sentence with translation lines
            if (isHangulLead(trimmed) && !trimmed.contains("→")) {
                val (meanings, situation, endIdx) = consumeTranslations(i + 1)
                if (meanings.isNotEmpty() || situation != null) {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            korean = trimmed,
                            nepaliMeaning = meanings.joinToString("\n").ifBlank { null },
                            explanation = situation
                        )
                    )
                    i = endIdx
                    continue
                }
            }

            // 7. Standalone "मुख्य अर्थ:", "English:", "नेपाली:", "उदाहरण:", "예:" short labels
            if (trimmed in setOf("मुख्य अर्थ:", "English:", "नेपाली:", "उदाहरण:", "예:", "Situation:", "Examples:", "Formation:")) {
                val nextIdx = nextNonBlankIndex(i + 1)
                if ((trimmed == "English:" || trimmed == "नेपाली:") &&
                    nextIdx != -1 &&
                    !isStructuralStart(lines, nextIdx) &&
                    !isHangulLead(lines[nextIdx].trim())
                ) {
                    val valLines = mutableListOf<String>()
                    var k = nextIdx
                    while (k < lines.size) {
                        val vt = lines[k].trim()
                        if (vt.isEmpty() || isStructuralStart(lines, k)) break
                        valLines.add(vt)
                        k++
                    }
                    if (valLines.isNotEmpty()) {
                        blocks.add(TenseBlock.ParagraphBlock("$trimmed ${valLines.joinToString(" ")}"))
                        i = k
                        continue
                    }
                }
                blocks.add(TenseBlock.ParagraphBlock(trimmed))
                i++
                continue
            }

            // 8. Arrow / transformation lines (e.g. "가다 → 가는군요")
            if (trimmed.contains("→")) {
                blocks.add(TenseBlock.ParagraphBlock(trimmed))
                i++
                continue
            }

            // 9. Normal paragraph
            val paraLines = mutableListOf<String>()
            while (i < lines.size) {
                val cur = lines[i].trim()
                if (cur.isEmpty() ||
                    isStructuralStart(lines, i) ||
                    cur.contains("→") ||
                    isHangulLead(cur)
                ) {
                    if (paraLines.isEmpty()) {
                        paraLines.add(cur)
                        i++
                    }
                    break
                }
                paraLines.add(cur)
                i++
                if (cur.endsWith(":") || cur.endsWith("?") || cur.endsWith("!")) {
                    break
                }
            }
            val joined = paraLines.joinToString(" ").replace(Regex("\\s{2,}"), " ").trim()
            if (joined.isNotEmpty()) {
                blocks.add(TenseBlock.ParagraphBlock(joined))
            }
        }

        return blocks
    }
}
