package com.example.data

import android.content.Context

object AddressTermsGuideLoader {

    @Volatile
    private var cachedGuide: TenseGuide? = null

    private val PART_HEADER_REGEX = Regex("^(PART\\s+(\\d+)|FINAL\\s+NOTE)\\s*:\\s*(.+)$")
    private val EQUALS_DIVIDER_REGEX = Regex("^={5,}$")
    private val DASH_DIVIDER_REGEX = Regex("^-{5,}$")
    private val H2_HEADER_REGEX = Regex("^##\\s+(.+)$")
    private val H3_HEADER_REGEX = Regex("^###\\s+(.+)$")
    private val BULLET_LINE_REGEX = Regex("^[-*]\\s+(.+)$")
    private val NUMBERED_LINE_REGEX = Regex("^(\\d+)\\.\\s+(.+)$")
    private val SUB_LETTER_HEADER_REGEX = Regex("^[A-Z]\\.\\s+.+$")
    private val SITUATION_HEADER_REGEX = Regex("^परिस्थिति\\s+\\d+\\s*:$")
    private val PIPE_SEPARATOR_REGEX = Regex("^\\|?\\s*:?-+:?\\s*(\\|\\s*:?-+:?\\s*)+\\|?$")

    private val NOTE_PREFIXES = listOf("महत्त्वपूर्ण:", "ध्यान दिनुहोस्:")
    private val LABEL_ONLY_PREFIXES = listOf("अर्थ:", "नेपाली:", "English:")

    fun loadGuide(context: Context): TenseGuide {
        cachedGuide?.let { return it }
        synchronized(this) {
            cachedGuide?.let { return it }
            val text = context.assets.open("grammar/address_terms_guide.txt")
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
            val match = PART_HEADER_REGEX.matchEntire(lines[i].trim()) ?: continue
            val prefix = match.groupValues[1]
            val partNum = match.groupValues[2]
            val title = match.groupValues[3].trim()
            val badge = if (prefix.startsWith("PART", ignoreCase = true) && partNum.isNotEmpty()) {
                "Part $partNum"
            } else {
                "Final Note"
            }
            partBounds.add(Triple(i, badge, title))
        }

        val chapters = partBounds.mapIndexed { idx, (startLine, badge, title) ->
            val endLine = if (idx + 1 < partBounds.size) partBounds[idx + 1].first else lines.size
            val bodyLines = lines.subList(startLine + 1, endLine)
            val blocks = parseBlocks(bodyLines)
            val subHeadings = blocks.filterIsInstance<TenseBlock.SubHeading>()
            val preview = subHeadings.firstOrNull()?.text
                ?: blocks.filterIsInstance<TenseBlock.ExampleBlock>()
                    .firstOrNull { it.korean.isNotBlank() }
                    ?.let { if (it.nepaliMeaning.isNullOrBlank()) it.korean else "${it.korean} — ${it.nepaliMeaning}" }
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
            title = "Korean Address Terms & Hierarchy",
            koreanSubtitle = "호칭 (형 · 오빠 · 누나 · 언니 · 님 · 씨 · 직장 서열)",
            nepaliSubtitle = "१७ भाग · नेपाली व्याख्या, उदाहरण र कार्यस्थल पदहरू",
            chapters = chapters
        )
    }

    private fun isHangulLead(text: String): Boolean {
        val firstMeaningful = text.trim().firstOrNull { !it.isWhitespace() && it != '"' && it != '(' } ?: return false
        return firstMeaningful in '\uAC00'..'\uD7A3' || firstMeaningful in '\u3131'..'\u318E'
    }

    private fun isStructuralStart(lines: List<String>, index: Int): Boolean {
        if (index !in lines.indices) return true
        val t = lines[index].trim()
        if (t.isEmpty()) return true
        return EQUALS_DIVIDER_REGEX.matches(t) ||
            DASH_DIVIDER_REGEX.matches(t) ||
            t.startsWith("##") ||
            t.startsWith("###") ||
            t.startsWith("|") ||
            BULLET_LINE_REGEX.matches(t) ||
            NUMBERED_LINE_REGEX.matches(t) ||
            NOTE_PREFIXES.any { t.startsWith(it) } ||
            LABEL_ONLY_PREFIXES.any { t.startsWith(it) } ||
            SUB_LETTER_HEADER_REGEX.matches(t) ||
            SITUATION_HEADER_REGEX.matches(t)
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

        while (i < lines.size) {
            val trimmed = lines[i].trim()
            if (trimmed.isEmpty() || EQUALS_DIVIDER_REGEX.matches(trimmed)) {
                i++
                continue
            }

            // 1. Boxed dashed subheading (---- ... ----)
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

            // 2. Pipe tables (with or without |---| separator row)
            if (trimmed.startsWith("|")) {
                val rawRows = mutableListOf<List<String>>()
                var j = i
                while (j < lines.size) {
                    val rt = lines[j].trim()
                    if (!rt.startsWith("|")) break
                    if (!PIPE_SEPARATOR_REGEX.matches(rt)) {
                        val cells = splitPipeRow(rt)
                        if (cells.any { it.isNotBlank() }) {
                            rawRows.add(cells)
                        }
                    }
                    j++
                }
                if (rawRows.isNotEmpty()) {
                    val headers = rawRows.first()
                    val body = if (rawRows.size > 1) rawRows.drop(1) else emptyList()
                    blocks.add(TenseBlock.TableBlock(headers = headers, rows = body))
                }
                i = j
                continue
            }

            // 3. Markdown subheadings (###, ##, or A. / परिस्थिति X:)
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
            if (SUB_LETTER_HEADER_REGEX.matches(trimmed) || SITUATION_HEADER_REGEX.matches(trimmed)) {
                blocks.add(TenseBlock.SubHeading(trimmed.removeSuffix(":")))
                i++
                continue
            }

            // 4. Bullet lists (- ...)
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

            // 5. Note callouts (महत्त्वपूर्ण: / ध्यान दिनुहोस्:)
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
                        blocks.add(
                            TenseBlock.NoteBlock(
                                label = cleanLabel,
                                body = bodyLines.joinToString("\n")
                            )
                        )
                        i = k
                    } else {
                        blocks.add(TenseBlock.SubHeading(cleanLabel))
                        i++
                    }
                }
                continue
            }

            // 6. Numbered entries (Part 12 terms 46..60, Part 1/8/11/14/16 numbered points)
            val numMatch = NUMBERED_LINE_REGEX.matchEntire(trimmed)
            if (numMatch != null) {
                val num = numMatch.groupValues[1]
                val content = numMatch.groupValues[2].trim()

                // Collect immediate continuation lines (e.g., Part 12 "अर्थ:/English:", or indented Part 11/16 lines)
                val subLines = mutableListOf<String>()
                var j = i + 1
                var capturedMeaningBlock = false
                while (j < lines.size) {
                    val rawNext = lines[j]
                    val nt = rawNext.trim()
                    if (nt.isEmpty()) break
                    if (nt.startsWith("अर्थ:") || nt.startsWith("नेपाली:") || nt.startsWith("English:")) {
                        subLines.add(nt)
                        capturedMeaningBlock = true
                        j++
                    } else if (rawNext.startsWith("   ") && !NUMBERED_LINE_REGEX.matches(nt) && !EQUALS_DIVIDER_REGEX.matches(nt)) {
                        subLines.add(nt)
                        j++
                    } else {
                        break
                    }
                }

                // Inline "Korean = meaning"
                if (content.contains(" = ")) {
                    val parts = content.split(" = ", limit = 2)
                    val left = parts[0].trim()
                    val right = parts[1].trim()
                    if (TenseDataLoader.containsHangul(left)) {
                        blocks.add(
                            TenseBlock.ExampleBlock(
                                numberPrefix = num,
                                korean = left,
                                nepaliMeaning = if (subLines.isEmpty()) right else "$right\n${subLines.joinToString("\n")}"
                            )
                        )
                        i = j
                        continue
                    }
                }

                val extraMeaning = subLines.joinToString("\n").ifBlank { null }
                if (isHangulLead(content) || (capturedMeaningBlock && TenseDataLoader.containsHangul(content))) {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            numberPrefix = num,
                            korean = content,
                            nepaliMeaning = extraMeaning
                        )
                    )
                } else {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            numberPrefix = num,
                            korean = "",
                            nepaliMeaning = if (extraMeaning != null) "$content\n$extraMeaning" else content
                        )
                    )
                }
                i = j
                continue
            }

            // 7. Meaning blocks starting with "अर्थ:", "नेपाली:", or "English:" (standalone glosses)
            if (trimmed == "अर्थ:" || trimmed.startsWith("अर्थ:") ||
                trimmed == "नेपाली:" || trimmed.startsWith("नेपाली:") ||
                trimmed == "English:" || trimmed.startsWith("English:")
            ) {
                val glossLines = mutableListOf<String>()
                var j = i
                var blanksAllowed = if (trimmed == "अर्थ:" || trimmed == "नेपाली:" || trimmed == "English:") 1 else 0
                while (j < lines.size) {
                    val cur = lines[j].trim()
                    if (cur.isEmpty()) {
                        val nextNon = nextNonBlankIndex(j + 1)
                        val peek = if (nextNon != -1) lines[nextNon].trim() else ""
                        val prevWasLabelOnly = glossLines.lastOrNull()?.let { it in LABEL_ONLY_PREFIXES } == true
                        if (prevWasLabelOnly && nextNon != -1 && !isStructuralStart(lines, nextNon)) {
                            j++
                            continue
                        } else if (blanksAllowed > 0 && (peek.startsWith("नेपाली:") || peek.startsWith("English:"))) {
                            blanksAllowed--
                            j++
                            continue
                        } else {
                            break
                        }
                    }

                    if (cur in LABEL_ONLY_PREFIXES) {
                        val nextNon = nextNonBlankIndex(j + 1)
                        if (nextNon != -1 && !isStructuralStart(lines, nextNon) && !EQUALS_DIVIDER_REGEX.matches(lines[nextNon].trim())) {
                            val valueLine = lines[nextNon].trim()
                            if (cur != "अर्थ:") {
                                glossLines.add("$cur $valueLine")
                            } else {
                                glossLines.add(if (valueLine.startsWith("नेपाली:") || valueLine.startsWith("English:")) valueLine else "अर्थ: $valueLine")
                            }
                            j = nextNon + 1
                            continue
                        }
                        glossLines.add(cur)
                        j++
                        continue
                    }

                    if (cur.startsWith("अर्थ:") || cur.startsWith("नेपाली:") || cur.startsWith("English:")) {
                        glossLines.add(cur)
                        j++
                        continue
                    }
                    break
                }

                val joinedGloss = glossLines.joinToString("\n").trim()
                if (joinedGloss.isNotEmpty()) {
                    blocks.add(TenseBlock.ParagraphBlock(joinedGloss))
                }
                i = j
                continue
            }

            // 8. Korean expression/sentence followed by नेपाली: / English: / = translation
            if (isHangulLead(trimmed) && !trimmed.contains("→")) {
                // Inline "Korean = meaning"
                if (trimmed.contains(" = ")) {
                    val parts = trimmed.split(" = ", limit = 2)
                    val left = parts[0].trim()
                    val right = parts[1].trim()
                    if (TenseDataLoader.containsHangul(left)) {
                        blocks.add(
                            TenseBlock.ExampleBlock(
                                korean = left,
                                nepaliMeaning = right
                            )
                        )
                        i++
                        continue
                    }
                }

                // Check immediately adjacent translation lines (or blank line before standalone "नेपाली:" / "English:" block)
                val meaningLines = mutableListOf<String>()
                var j = i + 1
                // Case A: next line starts directly with "=", "नेपाली:", or "English:"
                while (j < lines.size) {
                    val nt = lines[j].trim()
                    if (nt.isEmpty()) {
                        // Look across 1 blank line for standalone "नेपाली:" or "English:" label block (like Part 13 "여기요!")
                        val peekIdx = nextNonBlankIndex(j + 1)
                        val peek = if (peekIdx != -1) lines[peekIdx].trim() else ""
                        if (peek == "नेपाली:" || peek == "English:" || peek.startsWith("नेपाली:") || peek.startsWith("English:")) {
                            j++
                            continue
                        }
                        break
                    }
                    if (nt == "नेपाली:" || nt == "English:") {
                        val valIdx = nextNonBlankIndex(j + 1)
                        if (valIdx != -1 && !isStructuralStart(lines, valIdx)) {
                            meaningLines.add("$nt ${lines[valIdx].trim()}")
                            j = valIdx + 1
                            continue
                        }
                        break
                    } else if (nt.startsWith("नेपाली:") || nt.startsWith("English:")) {
                        meaningLines.add(nt)
                        j++
                    } else if (nt.startsWith("= ")) {
                        meaningLines.add(nt.removePrefix("= ").trim())
                        j++
                    } else {
                        break
                    }
                }

                if (meaningLines.isNotEmpty()) {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            korean = trimmed,
                            nepaliMeaning = meaningLines.joinToString("\n")
                        )
                    )
                    i = j
                    continue
                }
            }

            // 9. Arrow mapping line (e.g., 민수 → 민수야) or formula line (사장 + 님 = 사장님)
            if (trimmed.contains("→") || (trimmed.contains("=") && TenseDataLoader.containsHangul(trimmed))) {
                blocks.add(TenseBlock.ParagraphBlock(trimmed))
                i++
                continue
            }

            // 10. Regular paragraph (unwrap wrapped prose lines smoothly)
            val paraLines = mutableListOf<String>()
            while (i < lines.size) {
                val cur = lines[i].trim()
                if (cur.isEmpty() ||
                    isStructuralStart(lines, i) ||
                    cur.contains("→") ||
                    cur.contains(" = ") ||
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

    private fun splitPipeRow(line: String): List<String> {
        return line.trim()
            .removePrefix("|")
            .removeSuffix("|")
            .split("|")
            .map { it.trim() }
    }
}
