package com.example.data

import android.content.Context

object AuxiliaryVerbsGuideLoader {

    @Volatile
    private var cachedGuide: TenseGuide? = null

    private val PART_HEADER_REGEX = Regex("^PART\\s+(\\d+)\\s*:\\s*(.+)$")
    private val EQUALS_DIVIDER_REGEX = Regex("^={5,}$")
    private val DASH_DIVIDER_REGEX = Regex("^-{5,}$")
    private val END_MARKER_REGEX = Regex("^END\\s+OF\\s+PART\\s+\\d+$", RegexOption.IGNORE_CASE)
    private val H2_HEADER_REGEX = Regex("^##\\s+(.+)$")
    private val H3_HEADER_REGEX = Regex("^###\\s+(.+)$")
    private val LETTER_HEADING_REGEX = Regex("^([A-Z])\\.\\s+(.+)$")
    private val BULLET_LINE_REGEX = Regex("^[-*]\\s+(.+)$")
    private val NEPALI_BULLET_REGEX = Regex("^[१२३४५६७८९०]+\\.\\s+(.+)$")
    private val NUMBERED_LINE_REGEX = Regex("^(\\d+)\\.\\s+(.+)$")

    private val NOTE_PREFIXES = listOf(
        "IMPORTANT GRAMMAR NOTE:",
        "महत्त्वपूर्ण व्याकरणिक कुरा:",
        "महत्त्वपूर्ण:",
        "ध्यान दिनुहोस्:"
    )

    private val EXAMPLE_LABELS = setOf(
        "Nepali:",
        "English:",
        "Explanation:"
    )

    fun loadGuide(context: Context): TenseGuide {
        cachedGuide?.let { return it }
        synchronized(this) {
            cachedGuide?.let { return it }
            val text = context.assets.open("grammar/auxiliary_verbs_guide.txt")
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
        val headerSubtitleLines = mutableSetOf<Int>()

        for (i in lines.indices) {
            val trimmed = lines[i].trim()
            val partMatch = PART_HEADER_REGEX.matchEntire(trimmed)
            if (partMatch != null) {
                val partNum = partMatch.groupValues[1]
                val mainTitle = partMatch.groupValues[2].trim()

                // Check if there is an English subtitle line directly before closing ====
                val nextLineIdx = i + 1
                var fullTitle = mainTitle
                if (nextLineIdx < lines.size) {
                    val nextTrim = lines[nextLineIdx].trim()
                    if (nextTrim.isNotEmpty() &&
                        !EQUALS_DIVIDER_REGEX.matches(nextTrim) &&
                        !nextTrim.startsWith("#")
                    ) {
                        val prettySub = nextTrim.lowercase()
                            .split(" ")
                            .joinToString(" ") { word ->
                                word.replaceFirstChar { ch -> ch.uppercase() }
                            }
                        fullTitle = "$mainTitle · $prettySub"
                        headerSubtitleLines.add(nextLineIdx)
                    }
                }
                partBounds.add(Triple(i, "Part $partNum", fullTitle))
            }
        }

        val chapters = partBounds.mapIndexed { idx, (startLine, badge, title) ->
            val endLine = if (idx + 1 < partBounds.size) partBounds[idx + 1].first else lines.size
            val bodyStart = if (headerSubtitleLines.contains(startLine + 1)) startLine + 2 else startLine + 1
            val bodyLines = if (bodyStart < endLine) lines.subList(bodyStart, endLine) else emptyList()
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
            title = "Auxiliary Verbs",
            koreanSubtitle = "보조 용언 (-아/어 보다 · -아/어 버리다 · -아/어 놓다/두다 · -고 있다 · -아/어 주다)",
            nepaliSubtitle = "२० भाग · नेपाली व्याख्या, तुलना र उदाहरण",
            chapters = chapters
        )
    }

    private fun containsHangul(text: String): Boolean =
        text.any { it in '\uAC00'..'\uD7A3' || it in '\u3131'..'\u318E' }

    private fun containsDevanagari(text: String): Boolean =
        text.any { it in '\u0900'..'\u097F' }

    private fun isHangulSentenceLead(text: String): Boolean {
        val t = text.trim()
        val firstChar = t.firstOrNull { !it.isWhitespace() && it != '"' && it != '(' } ?: return false
        return firstChar in '\uAC00'..'\uD7A3' || firstChar in '\u3131'..'\u318E'
    }

    private fun isAsciiEnglishLine(text: String): Boolean {
        val t = text.trim()
        if (t.isEmpty() || containsHangul(t) || containsDevanagari(t)) return false
        return t.any { it in 'A'..'Z' || it in 'a'..'z' }
    }

    private fun isStructuralStart(lines: List<String>, index: Int): Boolean {
        if (index !in lines.indices) return true
        val t = lines[index].trim()
        if (t.isEmpty()) return true
        return EQUALS_DIVIDER_REGEX.matches(t) ||
            DASH_DIVIDER_REGEX.matches(t) ||
            END_MARKER_REGEX.matches(t) ||
            t.startsWith("##") ||
            t.startsWith("###") ||
            BULLET_LINE_REGEX.matches(t) ||
            NEPALI_BULLET_REGEX.matches(t) ||
            NUMBERED_LINE_REGEX.matches(t) ||
            NOTE_PREFIXES.any { t.startsWith(it) } ||
            EXAMPLE_LABELS.any { t == it || t.startsWith("$it ") } ||
            (LETTER_HEADING_REGEX.matchEntire(t)?.let { it.groupValues[2].length <= 48 } == true)
    }

    private fun parseBlocks(lines: List<String>): List<TenseBlock> {
        val blocks = mutableListOf<TenseBlock>()
        var i = 0

        fun nextNonBlankIndex(from: Int): Int {
            var j = from
            while (j < lines.size) {
                val t = lines[j].trim()
                if (t.isNotEmpty() && !EQUALS_DIVIDER_REGEX.matches(t) && !END_MARKER_REGEX.matches(t)) {
                    return j
                }
                j++
            }
            return -1
        }

        fun consumeLabelParagraph(startFrom: Int): Pair<String, Int> {
            val out = mutableListOf<String>()
            var k = startFrom
            while (k < lines.size) {
                val t = lines[k].trim()
                if (t.isEmpty() || isStructuralStart(lines, k) || isHangulSentenceLead(t)) break
                out.add(t)
                k++
            }
            return out.joinToString(" ").trim() to k
        }

        fun consumeLabeledMeaningAndExplanation(startFrom: Int): Triple<List<String>, String?, Int> {
            val meanings = mutableListOf<String>()
            var explanation: String? = null
            var j = startFrom

            while (j < lines.size) {
                val idx = nextNonBlankIndex(j)
                if (idx == -1) {
                    j = lines.size
                    break
                }
                val t = lines[idx].trim()
                when {
                    t == "Nepali:" || t == "English:" -> {
                        val valIdx = nextNonBlankIndex(idx + 1)
                        if (valIdx != -1 && !isStructuralStart(lines, valIdx)) {
                            val (body, endK) = consumeLabelParagraph(valIdx)
                            if (body.isNotEmpty()) {
                                meanings.add("$t $body")
                            }
                            j = endK
                        } else {
                            j = idx + 1
                            break
                        }
                    }
                    t.startsWith("Nepali:") || t.startsWith("English:") -> {
                        meanings.add(t)
                        j = idx + 1
                    }
                    t == "Explanation:" -> {
                        val valIdx = nextNonBlankIndex(idx + 1)
                        if (valIdx != -1 && !isStructuralStart(lines, valIdx)) {
                            val (body, endK) = consumeLabelParagraph(valIdx)
                            explanation = body.ifBlank { null }
                            j = endK
                        } else {
                            j = idx + 1
                        }
                        break
                    }
                    t.startsWith("Explanation:") -> {
                        explanation = t.removePrefix("Explanation:").trim().ifBlank { null }
                        j = idx + 1
                        break
                    }
                    else -> break
                }
            }
            return Triple(meanings, explanation, j)
        }

        while (i < lines.size) {
            val trimmed = lines[i].trim()
            if (trimmed.isEmpty() ||
                EQUALS_DIVIDER_REGEX.matches(trimmed) ||
                DASH_DIVIDER_REGEX.matches(trimmed) ||
                END_MARKER_REGEX.matches(trimmed)
            ) {
                i++
                continue
            }

            // 1. Markdown headings (###, ##)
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

            // 2. Lettered comparison headings (e.g. "A. -아/어 보다", "A. Negative feeling:")
            val letterMatch = LETTER_HEADING_REGEX.matchEntire(trimmed)
            if (letterMatch != null && letterMatch.groupValues[2].length <= 48) {
                blocks.add(TenseBlock.SubHeading(trimmed))
                i++
                continue
            }

            // 3. Bullet lists (- ... or १. ...)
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
            if (NEPALI_BULLET_REGEX.matches(trimmed)) {
                val items = mutableListOf<String>()
                while (i < lines.size) {
                    val cur = lines[i].trim()
                    if (cur.isEmpty()) {
                        val nextIdx = nextNonBlankIndex(i + 1)
                        if (nextIdx != -1 && NEPALI_BULLET_REGEX.matches(lines[nextIdx].trim())) {
                            i = nextIdx
                            continue
                        }
                        break
                    }
                    if (!NEPALI_BULLET_REGEX.matches(cur)) break
                    items.add(cur)
                    i++
                }
                if (items.isNotEmpty()) {
                    blocks.add(TenseBlock.BulletGroupBlock(items))
                }
                continue
            }

            // 4. Note callouts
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
                            if (t.isEmpty()) {
                                val peekIdx = nextNonBlankIndex(k + 1)
                                if (peekIdx != -1 &&
                                    !isStructuralStart(lines, peekIdx) &&
                                    !isHangulSentenceLead(lines[peekIdx]) &&
                                    !lines[peekIdx].trim().startsWith("A.") &&
                                    !lines[peekIdx].trim().startsWith("B.")
                                ) {
                                    // Include contiguous non-heading explanation paragraphs for IMPORTANT GRAMMAR NOTE
                                    if (cleanLabel.contains("IMPORTANT", ignoreCase = true) ||
                                        cleanLabel.contains("व्याकरणिक")
                                    ) {
                                        bodyLines.add("")
                                        k = peekIdx
                                        continue
                                    }
                                }
                                break
                            }
                            if (isStructuralStart(lines, k)) break
                            bodyLines.add(t)
                            k++
                        }
                        val joined = bodyLines.joinToString("\n").replace(Regex("\n{2,}"), "\n\n").trim()
                        blocks.add(TenseBlock.NoteBlock(label = cleanLabel, body = joined))
                        i = k
                    } else {
                        blocks.add(TenseBlock.SubHeading(cleanLabel))
                        i++
                    }
                }
                continue
            }

            // 5. Numbered examples ("1. 한국 음식을 먹어 봤어요.")
            val numMatch = NUMBERED_LINE_REGEX.matchEntire(trimmed)
            if (numMatch != null) {
                val num = numMatch.groupValues[1]
                val content = numMatch.groupValues[2].trim()
                if (isHangulSentenceLead(content) && !content.contains("→")) {
                    val (meanings, explanation, endIdx) = consumeLabeledMeaningAndExplanation(i + 1)
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            numberPrefix = num,
                            korean = content,
                            nepaliMeaning = meanings.joinToString("\n").ifBlank { null },
                            explanation = explanation
                        )
                    )
                    i = endIdx
                } else {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            numberPrefix = num,
                            korean = if (containsHangul(content)) content else "",
                            nepaliMeaning = if (containsHangul(content)) null else content
                        )
                    )
                    i++
                }
                continue
            }

            // 6. Unnumbered Hangul example sentence followed by Nepali:/English: OR Nepali + English pair
            if (isHangulSentenceLead(trimmed) && !trimmed.contains("→") && !trimmed.contains("=")) {
                val nextIdx = nextNonBlankIndex(i + 1)
                val nextTrim = if (nextIdx != -1) lines[nextIdx].trim() else ""

                if (nextTrim.startsWith("Nepali:") || nextTrim.startsWith("English:")) {
                    val (meanings, explanation, endIdx) = consumeLabeledMeaningAndExplanation(i + 1)
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            korean = trimmed,
                            nepaliMeaning = meanings.joinToString("\n").ifBlank { null },
                            explanation = explanation
                        )
                    )
                    i = endIdx
                    continue
                }

                // Pattern: Hangul sentence -> Nepali translation -> English translation
                if (nextIdx != -1 && containsDevanagari(nextTrim) && !containsHangul(nextTrim) &&
                    !isStructuralStart(lines, nextIdx)
                ) {
                    val thirdIdx = nextNonBlankIndex(nextIdx + 1)
                    val thirdTrim = if (thirdIdx != -1) lines[thirdIdx].trim() else ""
                    if (thirdIdx != -1 && isAsciiEnglishLine(thirdTrim) && !isStructuralStart(lines, thirdIdx)) {
                        blocks.add(
                            TenseBlock.ExampleBlock(
                                korean = trimmed,
                                nepaliMeaning = "$nextTrim\n$thirdTrim"
                            )
                        )
                        i = thirdIdx + 1
                        continue
                    }
                }
            }

            // 7. Standalone section micro-labels ("नेपाली अर्थ:", "English meaning:", "उदाहरण:", etc.)
            if (trimmed in setOf(
                    "नेपाली अर्थ:",
                    "English meaning:",
                    "मुख्य अर्थ:",
                    "उदाहरण:",
                    "उदाहरणका लागि:",
                    "याद राख्ने सजिलो तरिका:",
                    "मुख्य फरक:",
                    "ध्यान दिनुहोस्:",
                    "-아/어 놓다:",
                    "-아/어 두다:",
                    "-고 있다:",
                    "-아/어 있다:",
                    "-아/어 가다:",
                    "-아/어 오다:",
                    "-아/어 드리다:",
                    "-아/어 주시다:"
                )
            ) {
                blocks.add(TenseBlock.ParagraphBlock(trimmed))
                i++
                continue
            }

            // 8. Arrow or equation mapping line (먹다 → 먹어 보다, 보다 = प्रयास / अनुभव)
            if (trimmed.contains("→") || (trimmed.contains("=") && containsHangul(trimmed))) {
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
                    (cur.contains("=") && containsHangul(cur)) ||
                    isHangulSentenceLead(cur)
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
