package com.example.data

import android.content.Context

sealed interface TenseBlock {
    data class SubHeading(val text: String) : TenseBlock
    data class TableBlock(
        val headers: List<String>,
        val rows: List<List<String>>
    ) : TenseBlock
    data class ExampleBlock(
        val numberPrefix: String? = null,
        val korean: String = "",
        val nepaliMeaning: String? = null,
        val explanation: String? = null
    ) : TenseBlock
    data class BulletGroupBlock(val items: List<String>) : TenseBlock
    data class NoteBlock(val label: String, val body: String) : TenseBlock
    data class ParagraphBlock(val text: String) : TenseBlock
}

data class TenseChapter(
    val index: Int,
    val badge: String,
    val title: String,
    val sectionCount: Int,
    val preview: String,
    val rawText: String,
    val blocks: List<TenseBlock>
)

data class TenseGuide(
    val title: String,
    val koreanSubtitle: String,
    val nepaliSubtitle: String,
    val chapters: List<TenseChapter>
)

object TenseDataLoader {

    @Volatile
    private var cachedGuide: TenseGuide? = null

    private val CHAPTER_HEADER_REGEX = Regex("^(अध्याय\\s+[०-९]+)\\s*:\\s*(.+)$")
    private val SUMMARY_HEADER_REGEX = Regex("^(अन्तिम सारांश)\\s*:\\s*(.+)$")
    private val SUBHEADING_NUM_REGEX = Regex("^[०-९]+\\.[०-९]+\\s+.+$")
    private val SUBHEADING_PAREN_REGEX = Regex("^[०-९]+\\)\\s+.+$")
    private val SUBHEADING_KEYWORD_REGEX = Regex("^(नियम\\s+[०-९]+|विशेष नियम|गल्ती\\s+[०-९]+|अभ्यास\\s+[A-Z])\\s*:\\s*.+$")
    private val NUMBERED_LINE_REGEX = Regex("^([०-९]+)\\.\\s+(.+)$")

    private val STANDALONE_SUBHEADINGS = setOf(
        "उदाहरण वाक्यहरू",
        "औपचारिक वर्तमान कालका उदाहरणहरू",
        "औपचारिक भूतकालका उदाहरणहरू",
        "औपचारिक भविष्यत् कालका उदाहरणहरू",
        "औपचारिक प्रश्नहरू",
        "थप उदाहरणहरू",
        "थप उदाहरण",
        "उदाहरणहरू",
        "विद्यार्थीले सम्झनुपर्ने मुख्य कुरा",
        "-겠- का मुख्य ४ प्रयोगहरू",
        "해요체:",
        "합니다체:",
        "वर्तमान:",
        "भूतकाल:",
        "भविष्यत् काल:"
    )

    private val NOTE_PREFIXES = listOf(
        "ध्यान दिनुपर्ने कुरा:",
        "महत्त्वपूर्ण:",
        "ध्यान दिनुहोस्:",
        "याद गर्नुहोस्:",
        "गलत बुझाइ:",
        "सही बुझाइ:",
        "गलत:",
        "सही:",
        "व्याख्या:"
    )

    private val HANGUL_REGEX = Regex("[\\uAC00-\\uD7A3\\u3131-\\u318E]")
    private val DEVANAGARI_REGEX = Regex("[\\u0900-\\u097F]+")

    fun loadGuide(context: Context): TenseGuide {
        cachedGuide?.let { return it }
        synchronized(this) {
            cachedGuide?.let { return it }
            val text = context.assets.open("grammar/tense_guide.txt")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseGuide(text)
            cachedGuide = parsed
            return parsed
        }
    }

    fun containsHangul(text: String): Boolean = HANGUL_REGEX.containsMatchIn(text)

    fun extractSpeakableKorean(raw: String): String {
        val primary = if (raw.contains(" — ")) {
            val left = raw.substringBefore(" — ").trim()
            if (containsHangul(left)) left else raw
        } else {
            raw
        }

        val cleaned = primary
            .replace(DEVANAGARI_REGEX, " ")
            .replace("→", ", ")
            .replace("+", " ")
            .replace("|", ", ")
            .replace("—", " ")
            .replace("–", " ")
            .replace("·", " ")
            .replace("(", "")
            .replace(")", "")
            .replace("[", "")
            .replace("]", "")
            .replace(Regex("(?<=\\s|^)-|-(?=\\s|$)"), "")
            .replace(Regex("[०-९]+\\.?"), " ")
            .replace(Regex("[_=~]+"), " ")
            .replace(Regex("[a-zA-Z:/'\"]+"), " ")
            .replace(Regex("\\s*,\\s*"), ", ")
            .replace(Regex("^[,\\s.]+|[,\\s]+$"), "")
            .replace(Regex("\\s+"), " ")
            .trim()

        return if (containsHangul(cleaned)) cleaned else ""
    }

    internal fun parseGuide(rawText: String): TenseGuide {
        val lines = rawText.lines().map { it.trimEnd() }

        var title = "कोरियन भाषाको काल (Korean Tense) सम्बन्धी सम्पूर्ण व्याकरण"
        var koreanSubtitle = "한국어 시제 완벽 학습 가이드"
        var nepaliSubtitle = "नेपाली भाषामा विस्तृत व्याख्या तथा कोरियन भाषामा प्रशस्त उदाहरणहरू"

        val chapterBounds = mutableListOf<Triple<Int, String, String>>()
        for (i in lines.indices) {
            val trimmed = lines[i].trim()
            val chMatch = CHAPTER_HEADER_REGEX.matchEntire(trimmed)
            if (chMatch != null) {
                val partNum = chapterBounds.size + 1
                chapterBounds.add(Triple(i, "Part $partNum", chMatch.groupValues[2]))
                continue
            }
            val sumMatch = SUMMARY_HEADER_REGEX.matchEntire(trimmed)
            if (sumMatch != null) {
                val partNum = chapterBounds.size + 1
                chapterBounds.add(Triple(i, "Part $partNum", "${sumMatch.groupValues[1]}: ${sumMatch.groupValues[2]}"))
            }
        }

        if (chapterBounds.isNotEmpty()) {
            val introLines = lines.subList(0, chapterBounds.first().first)
                .map { it.trim() }
                .filter { it.isNotEmpty() && it != "---" }
            if (introLines.isNotEmpty()) title = introLines[0]
            if (introLines.size > 1) koreanSubtitle = introLines[1]
            if (introLines.size > 2) nepaliSubtitle = introLines[2]
        }

        val chapters = chapterBounds.mapIndexed { idx, (startLine, badge, chapterTitle) ->
            val endLine = if (idx + 1 < chapterBounds.size) {
                chapterBounds[idx + 1].first
            } else {
                lines.size
            }
            val chapterLines = lines.subList(startLine + 1, endLine)
            val blocks = parseChapterBlocks(chapterLines)
            val subHeadings = blocks.filterIsInstance<TenseBlock.SubHeading>()
            val preview = subHeadings.firstOrNull()?.text
                ?: blocks.filterIsInstance<TenseBlock.ParagraphBlock>().firstOrNull()?.text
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
            title = title,
            koreanSubtitle = koreanSubtitle,
            nepaliSubtitle = nepaliSubtitle,
            chapters = chapters
        )
    }

    private fun parseChapterBlocks(lines: List<String>): List<TenseBlock> {
        val blocks = mutableListOf<TenseBlock>()
        var i = 0

        fun nextNonBlankIndex(from: Int): Int {
            var j = from
            while (j < lines.size) {
                val t = lines[j].trim()
                if (t.isNotEmpty() && t != "---") return j
                j++
            }
            return -1
        }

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
                        val cells = cleaned.split("|").map { it.trim() }
                        tableRows.add(cells)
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

            // 2. Subheadings
            if (SUBHEADING_NUM_REGEX.matches(line) ||
                SUBHEADING_PAREN_REGEX.matches(line) ||
                SUBHEADING_KEYWORD_REGEX.matches(line) ||
                line in STANDALONE_SUBHEADINGS
            ) {
                blocks.add(TenseBlock.SubHeading(line.removeSuffix(":")))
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
                    // Check if next non-blank line is a single paragraph explaining this note
                    val nextIdx = nextNonBlankIndex(i + 1)
                    if (nextIdx != -1) {
                        val nextLine = lines[nextIdx].trim()
                        if (!nextLine.startsWith("- ") &&
                            !nextLine.contains("|") &&
                            !SUBHEADING_NUM_REGEX.matches(nextLine) &&
                            !SUBHEADING_KEYWORD_REGEX.matches(nextLine) &&
                            !NUMBERED_LINE_REGEX.matches(nextLine) &&
                            NOTE_PREFIXES.none { nextLine.startsWith(it) }
                        ) {
                            blocks.add(TenseBlock.NoteBlock(label = cleanLabel, body = nextLine))
                            i = nextIdx + 1
                            continue
                        }
                    }
                    blocks.add(TenseBlock.SubHeading(cleanLabel))
                    i++
                }
                continue
            }

            // 5. Numbered lines (Examples or Numbered points)
            val numMatch = NUMBERED_LINE_REGEX.matchEntire(line)
            if (numMatch != null) {
                val num = numMatch.groupValues[1]
                val content = numMatch.groupValues[2].trim()

                // Inline Korean — Nepali format
                if (content.contains(" — ")) {
                    val parts = content.split(" — ", limit = 2)
                    val left = parts[0].trim()
                    val right = parts.getOrNull(1)?.trim().orEmpty()
                    if (containsHangul(left)) {
                        blocks.add(
                            TenseBlock.ExampleBlock(
                                numberPrefix = num,
                                korean = left,
                                nepaliMeaning = right
                            )
                        )
                        i++
                        continue
                    }
                }

                // Multi-line example: Korean line followed by अर्थ: ... (and optional व्याख्या: ...)
                val nextIdx = nextNonBlankIndex(i + 1)
                if (nextIdx != -1 && lines[nextIdx].trim().startsWith("अर्थ:")) {
                    val meaning = lines[nextIdx].trim().removePrefix("अर्थ:").trim()
                    var explanation: String? = null
                    var consumeTo = nextIdx + 1
                    val expIdx = nextNonBlankIndex(consumeTo)
                    if (expIdx != -1 && lines[expIdx].trim().startsWith("व्याख्या:")) {
                        explanation = lines[expIdx].trim().removePrefix("व्याख्या:").trim()
                        consumeTo = expIdx + 1
                    }
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            numberPrefix = num,
                            korean = content,
                            nepaliMeaning = meaning,
                            explanation = explanation
                        )
                    )
                    i = consumeTo
                    continue
                }

                // Standalone numbered Korean or Nepali sentence
                if (containsHangul(content)) {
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

            // 6. Standalone "अर्थ:" attached to preceding Hangul paragraph
            if (line.startsWith("अर्थ:")) {
                val meaning = line.removePrefix("अर्थ:").trim()
                val prev = blocks.lastOrNull()
                if (prev is TenseBlock.ParagraphBlock && containsHangul(prev.text)) {
                    blocks[blocks.lastIndex] = TenseBlock.ExampleBlock(
                        korean = prev.text,
                        nepaliMeaning = meaning
                    )
                } else {
                    blocks.add(TenseBlock.NoteBlock(label = "अर्थ", body = meaning))
                }
                i++
                continue
            }

            // 7. Regular paragraph (or heading-like short label ending with ':')
            if (line.endsWith(":") && line.length <= 60 && !containsHangul(line)) {
                blocks.add(TenseBlock.SubHeading(line.removeSuffix(":")))
            } else {
                blocks.add(TenseBlock.ParagraphBlock(line))
            }
            i++
        }

        return blocks
    }
}
