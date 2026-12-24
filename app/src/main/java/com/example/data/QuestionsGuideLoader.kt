package com.example.data

import android.content.Context

object QuestionsGuideLoader {

    @Volatile
    private var cachedGuide: TenseGuide? = null

    private val PART_HEADER_REGEX = Regex("^PART\\s+(\\d+)\\s*:\\s*(.+)$")
    private val SUBHEADING_NUM_REGEX = Regex("^\\d+\\.\\d+\\s+.+$")
    private val FORMULA_OR_EXERCISE_REGEX = Regex("^(Formula\\s+\\d+|Exercise\\s+\\d+)(\\s*:.*|\\s*)$")
    private val EXAMPLE_NUM_HEADER_REGEX = Regex("^उदाहरण\\s+\\d+\\s*:.*$")
    private val NUMBERED_LINE_REGEX = Regex("^(\\d+)\\.\\s+(.+)$")
    private val DEVANAGARI_REGEX = Regex("[\\u0900-\\u097F]")

    private val NOTE_PREFIXES = listOf(
        "महत्त्वपूर्ण नियम:",
        "महत्त्वपूर्ण भिन्नता:",
        "महत्त्वपूर्ण:",
        "ध्यान दिनुहोस्:",
        "अर्थ:"
    )

    private val STANDALONE_SUBHEADINGS = setOf(
        "उदाहरण",
        "उत्तर",
        "अर्को उदाहरण",
        "कारण बताउँदा",
        "दिशा सोध्ने",
        "सामानबारे सोध्ने",
        "Formal form",
        "Informal",
        "Formal",
        "Honorific",
        "먹다",
        "सबैभन्दा महत्त्वपूर्ण कुरा",
        "हप्ताका सात बार",
        "समय सोध्दा प्रयोग हुने संख्या",
        "예문",
        "예",
        "누구 र 누가 बीचको फरक",
        "어디에 र 어디에서 को फरक",
        "몇 र 얼마 बीचको फरक",
        "어떤 र 무슨 बीचको फरक",
        "무슨, 어떤 र 어느",
        "어떻게 र 어때요 बीचको फरक",
        "फरक बुझ्नुहोस्",
        "제일 / 가장 — सबैभन्दा",
        "-거나",
        "-죠? / -지요?",
        "-(으)ㄴ/는지",
        "अपरिचित व्यक्तिसँग",
        "यहाँ एउटा महत्त्वपूर्ण कुरा बुझ्नुहोस्",
        "यसको संरचना",
        "यसको मुख्य प्रश्न ending",
        "कारण बुझ्न थप प्रश्न"
    )

    fun loadGuide(context: Context): TenseGuide {
        cachedGuide?.let { return it }
        synchronized(this) {
            cachedGuide?.let { return it }
            val text = context.assets.open("grammar/questions_guide.txt")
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
        return SUBHEADING_NUM_REGEX.matches(line) ||
            FORMULA_OR_EXERCISE_REGEX.matches(line) ||
            EXAMPLE_NUM_HEADER_REGEX.matches(line) ||
            noColon in STANDALONE_SUBHEADINGS ||
            (line.endsWith(":") && line.length <= 65 && !TenseDataLoader.containsHangul(line))
    }

    internal fun parseGuide(rawText: String): TenseGuide {
        val lines = rawText.lines().map { it.trimEnd() }

        var title = "कोरियन भाषामा प्रश्न कसरी बनाउने?"
        var koreanSubtitle = "한국어 질문 만드는 방법 (How to Make Questions in Korean)"
        val nepaliSubtitle = "नेपाली व्याख्या र प्रशस्त कोरियन प्रश्न उदाहरणहरू (३६ भाग)"

        val partBounds = mutableListOf<Triple<Int, String, String>>()
        for (i in lines.indices) {
            val trimmed = lines[i].trim()
            val match = PART_HEADER_REGEX.matchEntire(trimmed) ?: continue
            val partNum = match.groupValues[1]
            val partTitle = match.groupValues[2].trim()
            partBounds.add(Triple(i, "Part $partNum", partTitle))
        }

        val firstSectionStart = lines.indexOfFirst { it.trim() == "1. प्रश्न भनेको के हो?" }
            .let { if (it >= 0) it else (partBounds.firstOrNull()?.first ?: lines.size) }

        val headerLines = lines.subList(0, firstSectionStart)
            .map { it.trim() }
            .filter { it.isNotEmpty() && it != "---" }
        if (headerLines.isNotEmpty()) title = headerLines[0]
        if (headerLines.size > 1) koreanSubtitle = headerLines[1]

        val chapters = mutableListOf<TenseChapter>()
        var expectedSectionNum = 2

        // Chapter 0: Introduction (from "1. प्रश्न भनेको के हो?" to before PART 1)
        val introEnd = partBounds.firstOrNull()?.first ?: lines.size
        if (firstSectionStart < introEnd) {
            val introLines = lines.subList(firstSectionStart, introEnd)
            val (introBlocks, _) = parseChapterBlocks(
                lines = introLines,
                isIntroChapter = true,
                startingSectionNum = expectedSectionNum
            )
            val subHeadings = introBlocks.filterIsInstance<TenseBlock.SubHeading>()
            val rawIntroText = introLines.joinToString("\n") { it.trimEnd() }.trim()
            chapters.add(
                TenseChapter(
                    index = 0,
                    badge = "Intro",
                    title = "प्रश्न भनेको के हो? (Introduction)",
                    sectionCount = subHeadings.size.coerceAtLeast(1),
                    preview = subHeadings.firstOrNull()?.text ?: "प्रश्न बनाउने मुख्य ३ कुरा",
                    rawText = rawIntroText,
                    blocks = introBlocks
                )
            )
        }

        // Chapters 1..36: PART 1 .. PART 36
        partBounds.forEachIndexed { idx, (startLine, badge, partTitle) ->
            val endLine = if (idx + 1 < partBounds.size) {
                partBounds[idx + 1].first
            } else {
                lines.size
            }
            val chapterLines = lines.subList(startLine + 1, endLine)
            val (blocks, nextExpected) = parseChapterBlocks(
                lines = chapterLines,
                isIntroChapter = false,
                startingSectionNum = expectedSectionNum
            )
            expectedSectionNum = nextExpected

            val subHeadings = blocks.filterIsInstance<TenseBlock.SubHeading>()
            val preview = subHeadings.firstOrNull()?.text
                ?: blocks.filterIsInstance<TenseBlock.ExampleBlock>()
                    .firstOrNull { it.korean.isNotBlank() }
                    ?.let { ex ->
                        if (!ex.nepaliMeaning.isNullOrBlank()) "${ex.korean} — ${ex.nepaliMeaning}" else ex.korean
                    }
                ?: blocks.filterIsInstance<TenseBlock.ParagraphBlock>().firstOrNull()?.text
                ?: partTitle

            val rawChapterText = lines.subList(startLine, endLine)
                .joinToString("\n") { it.trimEnd() }
                .trim()

            chapters.add(
                TenseChapter(
                    index = chapters.size,
                    badge = badge,
                    title = partTitle,
                    sectionCount = subHeadings.size.coerceAtLeast(1),
                    preview = preview,
                    rawText = rawChapterText,
                    blocks = blocks
                )
            )
        }

        return TenseGuide(
            title = title,
            koreanSubtitle = koreanSubtitle,
            nepaliSubtitle = nepaliSubtitle,
            chapters = chapters
        )
    }

    private fun parseChapterBlocks(
        lines: List<String>,
        isIntroChapter: Boolean,
        startingSectionNum: Int
    ): Pair<List<TenseBlock>, Int> {
        val blocks = mutableListOf<TenseBlock>()
        var expectedSectionNum = startingSectionNum
        var introPrimaryHeadingSeen = false
        var i = 0

        while (i < lines.size) {
            val line = lines[i].trim()
            if (line.isEmpty() || line == "---") {
                i++
                continue
            }

            // 1. Table block (pipe-delimited lines)
            if (line.contains("|")) {
                val tableRows = mutableListOf<List<String>>()
                while (i < lines.size) {
                    val t = lines[i].trim()
                    if (!t.contains("|")) break
                    val cleaned = t.removePrefix("|").removeSuffix("|")
                    if (!cleaned.matches(Regex("^[\\s:|=-]+$"))) {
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

            // 2. Numbered lines (either sequential major Section Heading "N. Title" or numbered list item)
            val numMatch = NUMBERED_LINE_REGEX.matchEntire(line)
            if (numMatch != null) {
                val numStr = numMatch.groupValues[1]
                val numVal = numStr.toIntOrNull()
                val content = numMatch.groupValues[2].trim()

                if (isIntroChapter && numVal == 1 && !introPrimaryHeadingSeen) {
                    introPrimaryHeadingSeen = true
                    blocks.add(TenseBlock.SubHeading(line))
                    i++
                    continue
                }

                if (!isIntroChapter && numVal == expectedSectionNum) {
                    expectedSectionNum++
                    blocks.add(TenseBlock.SubHeading(line))
                    i++
                    continue
                }

                // Regular numbered list/exercise item
                if (TenseDataLoader.containsHangul(content)) {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            numberPrefix = numStr,
                            korean = content
                        )
                    )
                } else {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            numberPrefix = numStr,
                            korean = "",
                            nepaliMeaning = content
                        )
                    )
                }
                i++
                continue
            }

            // 3. Bullet list block
            if (line.startsWith("- ")) {
                val items = mutableListOf<String>()
                while (i < lines.size) {
                    val t = lines[i].trim()
                    if (!t.startsWith("- ")) break
                    items.add(t.removePrefix("- ").trim())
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
                    i++
                } else {
                    blocks.add(TenseBlock.SubHeading(cleanLabel))
                    i++
                }
                continue
            }

            // 5. Subheadings (N.N ..., Formula N: ..., Exercise N: ..., standalone section labels)
            if (isSubHeadingLine(line)) {
                blocks.add(TenseBlock.SubHeading(line.removeSuffix(":")))
                i++
                continue
            }

            // 6. Inline "KOREAN = NEPALI" glossary pair (only when left is purely Hangul/symbols and right is Nepali)
            if (line.contains(" = ")) {
                val parts = line.split(" = ", limit = 2)
                val left = parts[0].trim()
                val right = parts.getOrNull(1)?.trim().orEmpty()
                if (TenseDataLoader.containsHangul(left) &&
                    !containsDevanagari(left) &&
                    containsDevanagari(right) &&
                    !TenseDataLoader.containsHangul(right)
                ) {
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

            // 7. Two-line Korean + Nepali example pair (adjacent lines without blank line)
            val hasHangul = TenseDataLoader.containsHangul(line)
            val hasDevanagari = containsDevanagari(line)
            if (hasHangul && !hasDevanagari) {
                val nextLine = lines.getOrNull(i + 1)?.trim().orEmpty()
                if (nextLine.isNotEmpty() &&
                    nextLine != "---" &&
                    !nextLine.startsWith("- ") &&
                    !nextLine.contains("|") &&
                    !TenseDataLoader.containsHangul(nextLine) &&
                    NOTE_PREFIXES.none { nextLine.startsWith(it) } &&
                    !NUMBERED_LINE_REGEX.matches(nextLine) &&
                    !isSubHeadingLine(nextLine)
                ) {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            korean = line,
                            nepaliMeaning = nextLine
                        )
                    )
                    i += 2
                    continue
                }

                // Single-line Hangul example/pattern
                blocks.add(TenseBlock.ExampleBlock(korean = line))
                i++
                continue
            }

            // 8. Regular prose paragraph
            blocks.add(TenseBlock.ParagraphBlock(line))
            i++
        }

        return blocks to expectedSectionNum
    }
}
