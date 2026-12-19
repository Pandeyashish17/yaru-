package com.example.data

import android.content.Context

object ParticlesGuideLoader {

    @Volatile
    private var cachedGuide: TenseGuide? = null

    private val TOP_SECTION_REGEX = Regex("^(\\d+)\\.\\s+(.+)$")
    private val SUBHEADING_LETTER_REGEX = Regex("^[A-Z]\\.\\s+.+$")
    private val EXAMPLE_NUM_HEADER_REGEX = Regex("^उदाहरण\\s+\\d+\\s*:.*$")
    private val NUMBERED_ITEM_REGEX = Regex("^(\\d+)\\.\\s+(.+)$")
    private val DEVANAGARI_REGEX = Regex("[\\u0900-\\u097F]")

    private val NOTE_PREFIXES = listOf(
        "महत्त्वपूर्ण कुरा:",
        "महत्त्वपूर्ण नियम:",
        "महत्त्वपूर्ण:",
        "ध्यान दिनुहोस्:",
        "सुरक्षित नियम:",
        "अन्तिम नियम:",
        "अर्थ:",
        "विशेष कुरा:"
    )

    private val STANDALONE_SUBHEADINGS = setOf(
        "मुख्य अर्थ",
        "उदाहरण",
        "उदाहरणहरू",
        "उदाहरणका लागि",
        "Answers",
        "अर्को उदाहरण",
        "यहाँ",
        "कुन अवस्थामा कुन प्रयोग गर्ने?",
        "은 / 는 को अर्को महत्त्वपूर्ण प्रयोग",
        "은 / 는 कहिले प्रयोग गर्ने?",
        "Particle Practice"
    )

    fun loadGuide(context: Context): TenseGuide {
        cachedGuide?.let { return it }
        synchronized(this) {
            cachedGuide?.let { return it }
            val text = context.assets.open("grammar/particles_guide.txt")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseGuide(text)
            cachedGuide = parsed
            return parsed
        }
    }

    private fun containsDevanagari(text: String): Boolean = DEVANAGARI_REGEX.containsMatchIn(text)

    private fun isSubHeadingLine(line: String): Boolean {
        val noColon = line.removeSuffix(":").trim()
        return SUBHEADING_LETTER_REGEX.matches(line) ||
            EXAMPLE_NUM_HEADER_REGEX.matches(line) ||
            noColon in STANDALONE_SUBHEADINGS ||
            (line.endsWith(":") && line.length <= 68 && !TenseDataLoader.containsHangul(line))
    }

    private fun nextNonEmptyIndex(lines: List<String>, fromIndex: Int): Int? {
        var idx = fromIndex
        var blanks = 0
        while (idx < lines.size && blanks <= 1) {
            val t = lines[idx].trim()
            if (t.isNotEmpty()) return idx
            blanks++
            idx++
        }
        return null
    }

    internal fun parseGuide(rawText: String): TenseGuide {
        val lines = rawText.lines().map { it.trimEnd() }

        var title = "Korean Grammar: 조사 (Particles)"
        var koreanSubtitle = "Complete Guide to Korean Particles (조사)"
        val nepaliSubtitle = "नेपाली व्याख्या, तुलना र उदाहरणहरू (४१ भाग)"

        // Collect strictly monotonically increasing top-level sections 1..41
        val sectionBounds = mutableListOf<Triple<Int, Int, String>>()
        var expectedTopNum = 1
        for (i in lines.indices) {
            val rawLine = lines[i]
            if (rawLine.startsWith(" ") || rawLine.startsWith("\t")) continue
            val trimmed = rawLine.trim()
            val match = TOP_SECTION_REGEX.matchEntire(trimmed) ?: continue
            val num = match.groupValues[1].toIntOrNull() ?: continue
            val secTitle = match.groupValues[2].trim()
            if (num == expectedTopNum) {
                // Verify it is separated from previous section or is section 1
                val prevNonEmpty = if (i == 0) "" else {
                    var p = i - 1
                    while (p >= 0 && lines[p].trim().isEmpty()) p--
                    if (p >= 0) lines[p].trim() else ""
                }
                if (num == 1 || prevNonEmpty == "---" || i > 0 && lines[i - 1].trim().isEmpty()) {
                    // Guard against numbered exercise lists inside section 40/41 (which have no "---" before 1..12)
                    sectionBounds.add(Triple(i, num, secTitle))
                    expectedTopNum++
                }
            }
        }

        val firstStart = sectionBounds.firstOrNull()?.first ?: 0
        val headerLines = lines.subList(0, firstStart)
            .map { it.trim() }
            .filter { it.isNotEmpty() && it != "---" }
        if (headerLines.isNotEmpty()) title = headerLines[0]
        if (headerLines.size > 1) koreanSubtitle = headerLines[1]

        val chapters = sectionBounds.mapIndexed { idx, (startLine, secNum, secTitle) ->
            val endLine = if (idx + 1 < sectionBounds.size) {
                sectionBounds[idx + 1].first
            } else {
                lines.size
            }
            val bodyLines = lines.subList(startLine + 1, endLine)
            val blocks = parseChapterBlocks(bodyLines)
            val subHeadings = blocks.filterIsInstance<TenseBlock.SubHeading>()
            val preview = blocks.filterIsInstance<TenseBlock.ParagraphBlock>().firstOrNull()?.text
                ?: blocks.filterIsInstance<TenseBlock.ExampleBlock>()
                    .firstOrNull { it.korean.isNotBlank() }
                    ?.let { ex ->
                        if (!ex.nepaliMeaning.isNullOrBlank()) "${ex.korean} — ${ex.nepaliMeaning}" else ex.korean
                    }
                ?: subHeadings.firstOrNull()?.text
                ?: secTitle

            val rawChapterText = lines.subList(startLine, endLine)
                .joinToString("\n") { it.trimEnd() }
                .trim()

            TenseChapter(
                index = idx,
                badge = "Part $secNum",
                title = secTitle,
                sectionCount = subHeadings.size.coerceAtLeast(1),
                preview = preview,
                rawText = rawChapterText,
                blocks = blocks
            )
        }

        return TenseGuide(
            title = title,
            koreanSubtitle = koreanSubtitle,
            nepaliSubtitle = nepaliSubtitle,
            chapters = chapters
        )
    }

    private fun parseChapterBlocks(lines: List<String>): List<TenseBlock> {
        val blocks = mutableListOf<TenseBlock>()
        var i = 0

        while (i < lines.size) {
            val rawLine = lines[i]
            val line = rawLine.trim()
            if (line.isEmpty() || line == "---") {
                i++
                continue
            }

            // 1. Pipe-delimited table (with or without outer '|')
            if (line.contains("|")) {
                val tableRows = mutableListOf<List<String>>()
                while (i < lines.size) {
                    val t = lines[i].trim()
                    if (!t.contains("|")) break
                    val cleaned = t.removePrefix("|").removeSuffix("|")
                    if (!cleaned.matches(Regex("^[\\s:|\\-]+$"))) {
                        tableRows.add(cleaned.split("|").map { it.trim() })
                    }
                    i++
                }
                if (tableRows.isNotEmpty()) {
                    val headers = tableRows.first()
                    val bodyRows = if (tableRows.size > 1) tableRows.drop(1) else emptyList()
                    blocks.add(TenseBlock.TableBlock(headers = headers, rows = bodyRows))
                }
                continue
            }

            // 2. Numbered example/exercise item with optional indented sub-bullets
            val numMatch = NUMBERED_ITEM_REGEX.matchEntire(line)
            if (numMatch != null) {
                val numStr = numMatch.groupValues[1]
                val content = numMatch.groupValues[2].trim()
                val subNotes = mutableListOf<String>()
                var j = i + 1
                while (j < lines.size) {
                    val subRaw = lines[j]
                    val subTrim = subRaw.trim()
                    if ((subRaw.startsWith("  ") || subRaw.startsWith("\t")) && subTrim.startsWith("- ")) {
                        subNotes.add(subTrim.removePrefix("- ").trim())
                        j++
                    } else {
                        break
                    }
                }
                val combinedNepali = if (subNotes.isNotEmpty()) subNotes.joinToString("\n") else null
                if (TenseDataLoader.containsHangul(content)) {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            numberPrefix = numStr,
                            korean = content,
                            nepaliMeaning = combinedNepali
                        )
                    )
                } else {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            numberPrefix = numStr,
                            korean = "",
                            nepaliMeaning = if (combinedNepali != null) "$content\n$combinedNepali" else content
                        )
                    )
                }
                i = j
                continue
            }

            // 3. Bullet list block (keeps indented sub-bullets with their parent item)
            if (line.startsWith("- ")) {
                val items = mutableListOf<String>()
                while (i < lines.size) {
                    val curRaw = lines[i]
                    val cur = curRaw.trim()
                    if (!cur.startsWith("- ")) break
                    val itemText = cur.removePrefix("- ").trim()
                    val isIndented = curRaw.startsWith("  ") || curRaw.startsWith("\t")
                    if (isIndented && items.isNotEmpty()) {
                        items[items.lastIndex] = "${items.last()} — $itemText"
                    } else {
                        items.add(itemText)
                    }
                    i++
                }
                if (items.isNotEmpty()) {
                    blocks.add(TenseBlock.BulletGroupBlock(items))
                }
                continue
            }

            // 4. Note / callout lines
            val matchedNotePrefix = NOTE_PREFIXES.firstOrNull { line.startsWith(it) }
            if (matchedNotePrefix != null) {
                val afterColon = line.removePrefix(matchedNotePrefix).trim()
                val cleanLabel = matchedNotePrefix.removeSuffix(":")
                if (afterColon.isNotEmpty()) {
                    blocks.add(TenseBlock.NoteBlock(label = cleanLabel, body = afterColon))
                } else {
                    blocks.add(TenseBlock.SubHeading(cleanLabel))
                }
                i++
                continue
            }

            // 5. Subheadings
            if (isSubHeadingLine(line)) {
                blocks.add(TenseBlock.SubHeading(line.removeSuffix(":")))
                i++
                continue
            }

            // 6. Dialogue lines ("A: ...", "B: ...") paired with following Nepali translation
            if ((line.startsWith("A: ") || line.startsWith("B: ")) && TenseDataLoader.containsHangul(line)) {
                val nextIdx = nextNonEmptyIndex(lines, i + 1)
                val nextLine = nextIdx?.let { lines[it].trim() }.orEmpty()
                if (nextIdx != null &&
                    nextLine != "---" &&
                    !nextLine.startsWith("- ") &&
                    !nextLine.contains("|") &&
                    containsDevanagari(nextLine) &&
                    !TenseDataLoader.containsHangul(nextLine)
                ) {
                    blocks.add(TenseBlock.ExampleBlock(korean = line, nepaliMeaning = nextLine))
                    i = nextIdx + 1
                    continue
                }
            }

            // 7. Korean line paired with Nepali line (allowing up to 1 blank line between them)
            val hasHangul = TenseDataLoader.containsHangul(line)
            val hasDevanagari = containsDevanagari(line)
            if (hasHangul && !hasDevanagari) {
                val nextIdx = nextNonEmptyIndex(lines, i + 1)
                val nextLine = nextIdx?.let { lines[it].trim() }.orEmpty()
                if (nextIdx != null &&
                    nextLine != "---" &&
                    !nextLine.startsWith("- ") &&
                    !nextLine.contains("|") &&
                    !TenseDataLoader.containsHangul(nextLine) &&
                    containsDevanagari(nextLine) &&
                    NOTE_PREFIXES.none { nextLine.startsWith(it) } &&
                    !NUMBERED_ITEM_REGEX.matches(nextLine) &&
                    !isSubHeadingLine(nextLine)
                ) {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            korean = line,
                            nepaliMeaning = nextLine
                        )
                    )
                    i = nextIdx + 1
                    continue
                }

                // Inline comparison header like "은 / 는 vs 이 / 가"
                if (line.contains(" vs ")) {
                    blocks.add(TenseBlock.SubHeading(line))
                } else {
                    blocks.add(TenseBlock.ExampleBlock(korean = line))
                }
                i++
                continue
            }

            // 8. Regular prose paragraph
            blocks.add(TenseBlock.ParagraphBlock(line))
            i++
        }

        return blocks
    }
}
