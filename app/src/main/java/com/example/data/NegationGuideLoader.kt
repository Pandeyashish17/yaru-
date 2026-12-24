package com.example.data

import android.content.Context

object NegationGuideLoader {

    @Volatile
    private var cachedGuide: TenseGuide? = null

    private val PART_HEADER_REGEX = Regex("^#\\s+PART\\s+(\\d+)\\s*[-–—]+\\s*(.+)$")
    private val H2_HEADER_REGEX = Regex("^##\\s+(.+)$")
    private val DASH_RULE_LINE_REGEX = Regex("^\\s{2,}-{3,}(\\s+-{3,})+\\s*$")
    private val MULTILINE_BORDER_REGEX = Regex("^\\s{2,}-{10,}\\s*$")
    private val DASH_GROUP_REGEX = Regex("-{3,}")
    private val NUMBERED_ITEM_REGEX = Regex("^(\\d+)\\.\\s+(.+)$")
    private val BULLET_LINE_REGEX = Regex("^[-*]\\s+(.+)$")
    private val HORIZONTAL_RULE_REGEX = Regex("^-{5,}$")
    private val BOLD_REGEX = Regex("\\*\\*(.+?)\\*\\*")

    fun loadGuide(context: Context): TenseGuide {
        cachedGuide?.let { return it }
        synchronized(this) {
            cachedGuide?.let { return it }
            val text = context.assets.open("grammar/negation_guide.txt")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseGuide(text)
            cachedGuide = parsed
            return parsed
        }
    }

    private fun cleanInline(text: String): String {
        return text
            .replace("\\_", "_")
            .replace(BOLD_REGEX, "$1")
            .replace(" --- ", " — ")
            .replace(" -- ", " — ")
            .removeSuffix("\\")
            .trim()
    }

    internal fun parseGuide(rawText: String): TenseGuide {
        val lines = rawText.lines().map { it.trimEnd() }

        val partBounds = mutableListOf<Triple<Int, String, String>>()
        for (i in lines.indices) {
            val match = PART_HEADER_REGEX.matchEntire(lines[i].trim()) ?: continue
            val partNum = match.groupValues[1]
            val partTitle = cleanInline(match.groupValues[2])
            partBounds.add(Triple(i, "Part $partNum", partTitle))
        }

        val chapters = partBounds.mapIndexed { idx, (startLine, badge, partTitle) ->
            val endLine = if (idx + 1 < partBounds.size) partBounds[idx + 1].first else lines.size
            val bodyLines = lines.subList(startLine + 1, endLine)
            val blocks = parseBlocks(bodyLines)
            val subHeadings = blocks.filterIsInstance<TenseBlock.SubHeading>()
            val preview = blocks.filterIsInstance<TenseBlock.ParagraphBlock>().firstOrNull()?.text
                ?: subHeadings.firstOrNull()?.text
                ?: partTitle
            val rawChapterText = lines.subList(startLine, endLine)
                .joinToString("\n") { it.trimEnd() }
                .trim()

            TenseChapter(
                index = idx,
                badge = badge,
                title = partTitle,
                sectionCount = subHeadings.size.coerceAtLeast(1),
                preview = preview,
                rawText = rawChapterText,
                blocks = blocks
            )
        }

        return TenseGuide(
            title = "Negation & Polite Refusals",
            koreanSubtitle = "안 · 못 · -지 않다 · -지 못하다 · -지 말다 · 아니다 · 없다",
            nepaliSubtitle = "२० भाग · नेपाली र अंग्रेजी व्याख्या, तुलना र अभ्यास",
            chapters = chapters
        )
    }

    private fun parseBlocks(lines: List<String>): List<TenseBlock> {
        val blocks = mutableListOf<TenseBlock>()
        var i = 0

        while (i < lines.size) {
            val raw = lines[i]
            val trimmed = raw.trim()
            // 1. Pandoc multiline bordered table (starts with long dashed line "  -----...")
            // Must run BEFORE HORIZONTAL_RULE_REGEX because raw.trim() also matches ^-{5,}$.
            if (MULTILINE_BORDER_REGEX.matches(raw)) {
                val (table, nextIdx) = parseMultilinePandocTable(lines, i)
                if (table != null) {
                    blocks.add(table)
                    i = nextIdx
                    continue
                }
            }

            if (trimmed.isEmpty() || HORIZONTAL_RULE_REGEX.matches(trimmed)) {
                i++
                continue
            }

            // 2. Pandoc simple table (header row followed immediately by column dash line "  ---- ---- ----")
            if (i + 1 < lines.size && DASH_RULE_LINE_REGEX.matches(lines[i + 1])) {
                val (table, nextIdx) = parseSimplePandocTable(lines, i)
                if (table != null) {
                    blocks.add(table)
                    i = nextIdx
                    continue
                }
            }

            // 3. Subheading (## ...)
            val h2Match = H2_HEADER_REGEX.matchEntire(trimmed)
            if (h2Match != null) {
                blocks.add(TenseBlock.SubHeading(cleanInline(h2Match.groupValues[1])))
                i++
                continue
            }

            // 4. Bullet list (supports wrapped continuation lines)
            if (BULLET_LINE_REGEX.matches(trimmed)) {
                val items = mutableListOf<String>()
                while (i < lines.size) {
                    val curTrim = lines[i].trim()
                    if (curTrim.isEmpty() || HORIZONTAL_RULE_REGEX.matches(curTrim) || H2_HEADER_REGEX.matches(curTrim)) break
                    val bm = BULLET_LINE_REGEX.matchEntire(curTrim)
                    if (bm != null) {
                        items.add(bm.groupValues[1])
                        i++
                    } else if (items.isNotEmpty() && !NUMBERED_ITEM_REGEX.matches(curTrim) && !MULTILINE_BORDER_REGEX.matches(lines[i])) {
                        items[items.lastIndex] = "${items.last()} $curTrim".trim()
                        i++
                    } else {
                        break
                    }
                }
                if (items.isNotEmpty()) {
                    blocks.add(TenseBlock.BulletGroupBlock(items.map { cleanInline(it) }))
                }
                continue
            }

            // 5. Numbered item (with optional indented sub-bullets like Part 17 Common mistakes)
            val numMatch = NUMBERED_ITEM_REGEX.matchEntire(trimmed)
            if (numMatch != null) {
                val numStr = numMatch.groupValues[1]
                val firstContent = cleanInline(numMatch.groupValues[2])
                val subLines = mutableListOf<String>()
                var j = i + 1
                while (j < lines.size) {
                    val subRaw = lines[j]
                    val subTrim = subRaw.trim()
                    if (subTrim.isEmpty() || H2_HEADER_REGEX.matches(subTrim) || HORIZONTAL_RULE_REGEX.matches(subTrim)) break
                    if (subRaw.startsWith("    ") && subTrim.startsWith("- ")) {
                        subLines.add(cleanInline(subTrim.removePrefix("- ")))
                        j++
                    } else if (subRaw.startsWith("    ") && !NUMBERED_ITEM_REGEX.matches(subTrim)) {
                        if (subLines.isNotEmpty()) {
                            subLines[subLines.lastIndex] = "${subLines.last()} ${cleanInline(subTrim)}".trim()
                        } else {
                            subLines.add(cleanInline(subTrim))
                        }
                        j++
                    } else {
                        break
                    }
                }
                val body = if (subLines.isNotEmpty()) subLines.joinToString("\n") else null
                if (TenseDataLoader.containsHangul(firstContent) && body == null && !firstContent.contains(" ")) {
                    blocks.add(TenseBlock.ExampleBlock(numberPrefix = numStr, korean = firstContent))
                } else if (TenseDataLoader.containsHangul(firstContent)) {
                    blocks.add(TenseBlock.ExampleBlock(numberPrefix = numStr, korean = firstContent, nepaliMeaning = body))
                } else {
                    blocks.add(TenseBlock.ExampleBlock(numberPrefix = numStr, korean = "", nepaliMeaning = if (body != null) "$firstContent\n$body" else firstContent))
                }
                i = j
                continue
            }

            // 6. Dialogue lines ("A: ..." / "B: ...") grouped cleanly with Nepali + English lines
            if ((trimmed.startsWith("A: ") || trimmed.startsWith("B: ")) && TenseDataLoader.containsHangul(trimmed)) {
                val diagLines = mutableListOf<String>()
                var k = i
                while (k < lines.size) {
                    val t = lines[k].trim()
                    if (t.isEmpty()) break
                    diagLines.add(cleanInline(t))
                    k++
                }
                val ko = diagLines.firstOrNull().orEmpty()
                val rest = diagLines.drop(1).joinToString("\n").ifBlank { null }
                blocks.add(TenseBlock.ExampleBlock(korean = ko, nepaliMeaning = rest))
                i = k
                continue
            }

            // 7. Regular paragraph (merge wrapped lines cleanly; expand inline " - " bullet lists if present)
            val paraLines = mutableListOf<String>()
            while (i < lines.size) {
                val curRaw = lines[i]
                val curTrim = curRaw.trim()
                if (curTrim.isEmpty() ||
                    HORIZONTAL_RULE_REGEX.matches(curTrim) ||
                    H2_HEADER_REGEX.matches(curTrim) ||
                    MULTILINE_BORDER_REGEX.matches(curRaw) ||
                    BULLET_LINE_REGEX.matches(curTrim) ||
                    NUMBERED_ITEM_REGEX.matches(curTrim) ||
                    (i + 1 < lines.size && DASH_RULE_LINE_REGEX.matches(lines[i + 1]))
                ) {
                    break
                }
                paraLines.add(curTrim)
                i++
            }
            val joined = cleanInline(paraLines.joinToString(" ").replace(Regex("\\s{2,}"), " "))
            if (joined.isNotEmpty()) {
                // Split inline " - " lists like "에: - 안 가요. ... - 못 가요. ..."
                if (joined.contains(": - ")) {
                    val lead = joined.substringBefore(": - ").trim() + ":"
                    val rest = joined.substringAfter(": - ").trim()
                    val bulletItems = rest.split(" - ").map { it.trim() }.filter { it.isNotEmpty() }
                    blocks.add(TenseBlock.ParagraphBlock(lead))
                    if (bulletItems.isNotEmpty()) {
                        blocks.add(TenseBlock.BulletGroupBlock(bulletItems))
                    }
                } else {
                    blocks.add(TenseBlock.ParagraphBlock(joined))
                }
            }
        }

        return blocks
    }

    private fun parseSimplePandocTable(lines: List<String>, startIdx: Int): Pair<TenseBlock.TableBlock?, Int> {
        val headerLine = lines[startIdx]
        val ruleLine = lines[startIdx + 1]
        val spans = computeColumnSpans(ruleLine)
        if (spans.isEmpty()) return null to startIdx + 1

        val headers = sliceBySpans(headerLine, spans).map { cleanInline(it) }
        val rows = mutableListOf<List<String>>()
        var i = startIdx + 2
        while (i < lines.size) {
            val rowLine = lines[i]
            if (rowLine.trim().isEmpty() || HORIZONTAL_RULE_REGEX.matches(rowLine.trim()) || H2_HEADER_REGEX.matches(rowLine.trim())) {
                break
            }
            val cells = sliceBySpans(rowLine, spans).map { cleanInline(it) }
            if (cells.any { it.isNotBlank() }) {
                rows.add(cells)
            }
            i++
        }
        return TenseBlock.TableBlock(headers = headers, rows = rows) to i
    }

    private fun parseMultilinePandocTable(lines: List<String>, startIdx: Int): Pair<TenseBlock.TableBlock?, Int> {
        // Find matching closing border line
        var endIdx = -1
        for (k in (startIdx + 1) until lines.size) {
            if (MULTILINE_BORDER_REGEX.matches(lines[k])) {
                endIdx = k
                break
            }
        }
        if (endIdx <= startIdx + 2) return null to startIdx + 1

        val innerLines = lines.subList(startIdx + 1, endIdx)
        val sepIdx = innerLines.indexOfFirst { DASH_RULE_LINE_REGEX.matches(it) }
        if (sepIdx <= 0) return null to endIdx + 1

        val spans = computeColumnSpans(innerLines[sepIdx])
        if (spans.isEmpty()) return null to endIdx + 1

        val headers = mergeRowGroup(innerLines.subList(0, sepIdx), spans)
        val rows = mutableListOf<List<String>>()
        val currentGroup = mutableListOf<String>()
        for (k in (sepIdx + 1) until innerLines.size) {
            val l = innerLines[k]
            if (l.trim().isEmpty()) {
                if (currentGroup.isNotEmpty()) {
                    rows.add(mergeRowGroup(currentGroup, spans))
                    currentGroup.clear()
                }
            } else {
                currentGroup.add(l)
            }
        }
        if (currentGroup.isNotEmpty()) {
            rows.add(mergeRowGroup(currentGroup, spans))
        }

        return TenseBlock.TableBlock(headers = headers, rows = rows) to (endIdx + 1)
    }

    private fun computeColumnSpans(ruleLine: String): List<IntRange> {
        return DASH_GROUP_REGEX.findAll(ruleLine).map { it.range }.toList()
    }

    private fun sliceBySpans(line: String, spans: List<IntRange>): List<String> {
        // Pandoc simple/multiline tables align columns by monospace display width,
        // where combining marks (Mn/Me/Cf) take 0 columns and Hangul/CJK/fullwidth take 2.
        val colPositions = IntArray(line.length)
        var visualCol = 0
        var i = 0
        while (i < line.length) {
            val cp = line.codePointAt(i)
            val charCount = Character.charCount(cp)
            colPositions[i] = visualCol
            if (charCount == 2 && i + 1 < line.length) {
                colPositions[i + 1] = visualCol
            }
            visualCol += charDisplayWidth(cp)
            i += charCount
        }

        return spans.mapIndexed { idx, range ->
            val startCol = range.first
            val endCol = if (idx == spans.lastIndex) Int.MAX_VALUE else spans[idx + 1].first
            val sb = StringBuilder()
            var j = 0
            while (j < line.length) {
                val cp = line.codePointAt(j)
                val charCount = Character.charCount(cp)
                val col = colPositions[j]
                if (col in startCol until endCol) {
                    sb.appendCodePoint(cp)
                }
                j += charCount
            }
            sb.toString().trim()
        }
    }

    private fun charDisplayWidth(codePoint: Int): Int {
        val type = Character.getType(codePoint)
        if (type == Character.NON_SPACING_MARK.toInt() ||
            type == Character.ENCLOSING_MARK.toInt() ||
            type == Character.FORMAT.toInt()
        ) {
            return 0
        }
        return when (codePoint) {
            in 0x1100..0x115F,
            in 0x2E80..0x303E,
            in 0x3041..0x33FF,
            in 0x3400..0x4DBF,
            in 0x4E00..0x9FFF,
            in 0xAC00..0xD7A3,
            in 0xF900..0xFAFF,
            in 0xFE10..0xFE19,
            in 0xFE30..0xFE6F,
            in 0xFF01..0xFF60,
            in 0xFFE0..0xFFE6 -> 2
            else -> 1
        }
    }

    private fun mergeRowGroup(groupLines: List<String>, spans: List<IntRange>): List<String> {
        val merged = MutableList(spans.size) { StringBuilder() }
        for (gl in groupLines) {
            val parts = sliceBySpans(gl, spans)
            parts.forEachIndexed { idx, text ->
                if (text.isNotEmpty()) {
                    if (merged[idx].isNotEmpty()) merged[idx].append(" ")
                    merged[idx].append(text)
                }
            }
        }
        return merged.map { cleanInline(it.toString()) }
    }
}
