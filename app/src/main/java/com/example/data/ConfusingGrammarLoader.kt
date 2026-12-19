package com.example.data

import android.content.Context

object ConfusingGrammarLoader {

    @Volatile
    private var cachedGuide: TenseGuide? = null

    private val H2_HEADER_REGEX = Regex("^##\\s+(.+)$")
    private val H3_OR_H4_HEADER_REGEX = Regex("^#{3,4}\\s+(.+)$")
    private val PART_TITLE_REGEX = Regex("^PART\\s+(\\d+)\\s*[-–:]\\s*(.+)$", RegexOption.IGNORE_CASE)
    private val NUMBERED_ITEM_REGEX = Regex("^(\\d+)\\.\\s+(.+)$")
    private val TABLE_SEP_REGEX = Regex("^\\|?[\\s:-]+(\\|[\\s:-]+)+\\|?$")
    private val DEVANAGARI_REGEX = Regex("[\\u0900-\\u097F]")

    private val NOTE_PREFIXES = listOf(
        "ध्यान दिनुहोस्:",
        "याद राख्नुहोस्:",
        "अपवाद:",
        "सम्झनुहोस्:",
        "फरक:",
        "विशेष ध्यान:",
        "मुख्य नियम:",
        "महत्त्वपूर्ण:",
        "बनाउने तरिका:"
    )

    fun loadGuide(context: Context): TenseGuide {
        cachedGuide?.let { return it }
        synchronized(this) {
            cachedGuide?.let { return it }
            val text = context.assets.open("grammar/confusing_grammar_guide.txt")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseGuide(text)
            cachedGuide = parsed
            return parsed
        }
    }

    private fun containsDevanagari(text: String): Boolean = DEVANAGARI_REGEX.containsMatchIn(text)

    private fun nextNonEmptyIndex(lines: List<String>, fromIndex: Int): Int? {
        var idx = fromIndex
        var blanks = 0
        while (idx < lines.size && blanks <= 1) {
            if (lines[idx].trim().isNotEmpty()) return idx
            blanks++
            idx++
        }
        return null
    }

    internal fun parseGuide(rawText: String): TenseGuide {
        val lines = rawText.lines().map { it.trimEnd() }

        val bounds = mutableListOf<Triple<Int, String, String>>()
        var extraIndex = 1
        for (i in lines.indices) {
            val trimmed = lines[i].trim()
            val h2Match = H2_HEADER_REGEX.matchEntire(trimmed) ?: continue
            val headingText = h2Match.groupValues[1].trim()
            val partMatch = PART_TITLE_REGEX.matchEntire(headingText)
            if (partMatch != null) {
                val partNum = partMatch.groupValues[1]
                val partTitle = partMatch.groupValues[2].trim()
                bounds.add(Triple(i, "Part $partNum", partTitle))
            } else {
                val badge = when {
                    headingText.contains("सबैभन्दा महत्त्वपूर्ण") -> "Summary"
                    headingText.contains("अभ्यास प्रश्न") -> "Quiz"
                    else -> "Review $extraIndex".also { extraIndex++ }
                }
                bounds.add(Triple(i, badge, headingText))
            }
        }

        val chapters = bounds.mapIndexed { idx, (startLine, badge, chapterTitle) ->
            val endLine = if (idx + 1 < bounds.size) bounds[idx + 1].first else lines.size
            val bodyLines = lines.subList(startLine + 1, endLine)
            val blocks = parseMarkdownBlocks(bodyLines)
            val subHeadings = blocks.filterIsInstance<TenseBlock.SubHeading>()
            val preview = blocks.filterIsInstance<TenseBlock.ParagraphBlock>().firstOrNull()?.text
                ?: blocks.filterIsInstance<TenseBlock.ExampleBlock>()
                    .firstOrNull { it.korean.isNotBlank() }
                    ?.let { ex ->
                        if (!ex.nepaliMeaning.isNullOrBlank()) "${ex.korean} — ${ex.nepaliMeaning}" else ex.korean
                    }
                ?: subHeadings.firstOrNull()?.text
                ?: chapterTitle

            val rawChapterText = lines.subList(startLine, endLine)
                .joinToString("\n") { it.trimEnd() }
                .trim()

            TenseChapter(
                index = idx,
                badge = badge,
                title = chapterTitle,
                sectionCount = subHeadings.size.coerceAtLeast(1),
                preview = preview,
                rawText = rawChapterText,
                blocks = blocks
            )
        }

        return TenseGuide(
            title = "Confusing Korean Grammar Guide",
            koreanSubtitle = "헷갈리는 한국어 문법 완벽 정리",
            nepaliSubtitle = "३४ तुलनात्मक भागहरू + अन्तिम अभ्यास र प्रश्नोत्तर",
            chapters = chapters
        )
    }

    private fun parseMarkdownBlocks(lines: List<String>): List<TenseBlock> {
        val blocks = mutableListOf<TenseBlock>()
        var i = 0

        while (i < lines.size) {
            val line = lines[i].trim()
            if (line.isEmpty() || line == "---") {
                i++
                continue
            }

            // 1. Markdown headings (### / ####)
            val subMatch = H3_OR_H4_HEADER_REGEX.matchEntire(line)
            if (subMatch != null) {
                blocks.add(TenseBlock.SubHeading(subMatch.groupValues[1].trim()))
                i++
                continue
            }

            // 2. Markdown table block (skipping |---|---| separator rows)
            if (line.contains("|")) {
                val tableRows = mutableListOf<List<String>>()
                while (i < lines.size) {
                    val t = lines[i].trim()
                    if (!t.contains("|")) break
                    if (!TABLE_SEP_REGEX.matches(t)) {
                        val cleaned = t.removePrefix("|").removeSuffix("|")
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

            // 3. Numbered list item
            val numMatch = NUMBERED_ITEM_REGEX.matchEntire(line)
            if (numMatch != null) {
                val numStr = numMatch.groupValues[1]
                val content = numMatch.groupValues[2].trim()
                if (TenseDataLoader.containsHangul(content)) {
                    blocks.add(TenseBlock.ExampleBlock(numberPrefix = numStr, korean = content))
                } else {
                    blocks.add(TenseBlock.ExampleBlock(numberPrefix = numStr, korean = "", nepaliMeaning = content))
                }
                i++
                continue
            }

            // 4. Bullet list block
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

            // 5. Note / callout lines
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

            // 6. Korean example followed by optional blank line + "- नेपाली: ..." or 1-2 Nepali bullets
            val hasHangul = TenseDataLoader.containsHangul(line)
            val hasDevanagari = containsDevanagari(line)
            if (hasHangul && !hasDevanagari) {
                val nextIdx = nextNonEmptyIndex(lines, i + 1)
                val nextLine = nextIdx?.let { lines[it].trim() }.orEmpty()
                if (nextIdx != null && nextLine.startsWith("- ")) {
                    val bullets = mutableListOf<String>()
                    var k = nextIdx
                    while (k < lines.size) {
                        val b = lines[k].trim()
                        if (!b.startsWith("- ")) break
                        val cleaned = b.removePrefix("- ")
                            .removePrefix("नेपाली:")
                            .removePrefix("अर्थ:")
                            .trim()
                        bullets.add(cleaned)
                        k++
                    }
                    // Combine as ExampleBlock only when bullets are short Nepali translations/explanations (not Hangul mistake lists)
                    if (bullets.isNotEmpty() && bullets.size <= 3 && bullets.none { it.startsWith("✗") || it.startsWith("✓") }) {
                        blocks.add(
                            TenseBlock.ExampleBlock(
                                korean = line,
                                nepaliMeaning = bullets.joinToString("\n")
                            )
                        )
                        i = k
                        continue
                    }
                }

                // Single Korean line followed directly by non-bullet Nepali line
                if (nextIdx != null &&
                    nextLine != "---" &&
                    !nextLine.startsWith("#") &&
                    !nextLine.startsWith("- ") &&
                    !nextLine.contains("|") &&
                    containsDevanagari(nextLine) &&
                    !TenseDataLoader.containsHangul(nextLine) &&
                    NOTE_PREFIXES.none { nextLine.startsWith(it) } &&
                    !NUMBERED_ITEM_REGEX.matches(nextLine)
                ) {
                    blocks.add(TenseBlock.ExampleBlock(korean = line, nepaliMeaning = nextLine))
                    i = nextIdx + 1
                    continue
                }

                blocks.add(TenseBlock.ExampleBlock(korean = line))
                i++
                continue
            }

            // 7. Regular prose paragraph
            blocks.add(TenseBlock.ParagraphBlock(line))
            i++
        }

        return blocks
    }
}
