package com.example.data

import android.content.Context

object IndirectSpeechGuideLoader {

    @Volatile
    private var cachedGuide: TenseGuide? = null

    private val PART_HEADER_REGEX = Regex("^#\\s+PART\\s+(\\d+)\\.\\s+(.+)$")
    private val H1_NON_PART_REGEX = Regex("^#\\s+(.+)$")
    private val H2_HEADER_REGEX = Regex("^##\\s+(.+)$")
    private val H3_HEADER_REGEX = Regex("^###\\s+(.+)$")
    private val BULLET_LINE_REGEX = Regex("^[-*]\\s+(.+)$")
    private val NUMBERED_LINE_REGEX = Regex("^(\\d+)\\.\\s+(.+)$")
    private val PIPE_SEPARATOR_REGEX = Regex("^\\|?\\s*:?-+:?\\s*(\\|\\s*:?-+:?\\s*)+\\|?$")
    private val BOLD_REGEX = Regex("\\*\\*(.+?)\\*\\*")
    private val HR_REGEX = Regex("^-{3,}$")

    fun loadGuide(context: Context): TenseGuide {
        cachedGuide?.let { return it }
        synchronized(this) {
            cachedGuide?.let { return it }
            val text = context.assets.open("grammar/indirect_speech_guide.txt")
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
            .removeSuffix("\\")
            .trim()
    }

    internal fun parseGuide(rawText: String): TenseGuide {
        val lines = rawText.lines().map { it.trimEnd() }

        val partBounds = mutableListOf<Triple<Int, String, String>>()
        for (i in lines.indices) {
            val match = PART_HEADER_REGEX.matchEntire(lines[i].trim()) ?: continue
            val partNum = match.groupValues[1]
            val title = cleanInline(match.groupValues[2])
            partBounds.add(Triple(i, "Part $partNum", title))
        }

        val chapters = partBounds.mapIndexed { idx, (startLine, badge, title) ->
            val endLine = if (idx + 1 < partBounds.size) partBounds[idx + 1].first else lines.size
            val bodyLines = lines.subList(startLine + 1, endLine)
            val blocks = parseBlocks(bodyLines)
            val subHeadings = blocks.filterIsInstance<TenseBlock.SubHeading>()
            val preview = subHeadings.firstOrNull()?.text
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
            title = "Indirect / Reported Speech",
            koreanSubtitle = "-다고 · -(으)라고 · -자고 · -냐고 · -대요 / -래요 / -재요 / -냬요",
            nepaliSubtitle = "३२ भाग · नेपाली व्याख्या, उदाहरण र अभ्यास",
            chapters = chapters
        )
    }

    private fun parseBlocks(lines: List<String>): List<TenseBlock> {
        val blocks = mutableListOf<TenseBlock>()
        var i = 0

        while (i < lines.size) {
            val trimmed = lines[i].trim()
            if (trimmed.isEmpty() || HR_REGEX.matches(trimmed)) {
                i++
                continue
            }

            // 1. Markdown pipe table
            if (trimmed.startsWith("|") && i + 1 < lines.size && PIPE_SEPARATOR_REGEX.matches(lines[i + 1].trim())) {
                val headers = splitPipeRow(trimmed).map { cleanInline(it) }
                val rows = mutableListOf<List<String>>()
                var j = i + 2
                while (j < lines.size) {
                    val rt = lines[j].trim()
                    if (!rt.startsWith("|")) break
                    val cells = splitPipeRow(rt).map { cleanInline(it) }
                    if (cells.any { it.isNotBlank() }) {
                        rows.add(cells)
                    }
                    j++
                }
                blocks.add(TenseBlock.TableBlock(headers = headers, rows = rows))
                i = j
                continue
            }

            // 2. Headings (###, ##, or non-PART #)
            val h3 = H3_HEADER_REGEX.matchEntire(trimmed)
            if (h3 != null) {
                blocks.add(TenseBlock.SubHeading(cleanInline(h3.groupValues[1])))
                i++
                continue
            }
            val h2 = H2_HEADER_REGEX.matchEntire(trimmed)
            if (h2 != null) {
                blocks.add(TenseBlock.SubHeading(cleanInline(h2.groupValues[1])))
                i++
                continue
            }
            val h1 = H1_NON_PART_REGEX.matchEntire(trimmed)
            if (h1 != null && !PART_HEADER_REGEX.matches(trimmed)) {
                blocks.add(TenseBlock.SubHeading(cleanInline(h1.groupValues[1])))
                i++
                continue
            }

            // 3. Bullet list
            if (BULLET_LINE_REGEX.matches(trimmed)) {
                val items = mutableListOf<String>()
                while (i < lines.size) {
                    val cur = lines[i].trim()
                    val bm = BULLET_LINE_REGEX.matchEntire(cur)
                    if (bm != null) {
                        items.add(bm.groupValues[1])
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

            // 4. Numbered example with optional indented Nepali/English meaning lines
            val nm = NUMBERED_LINE_REGEX.matchEntire(trimmed)
            if (nm != null) {
                val numStr = nm.groupValues[1]
                val firstText = nm.groupValues[2]
                val subLines = mutableListOf<String>()
                var j = i + 1
                // Consume indented lines OR immediately following Nepali/English lines separated by at most 1 blank line
                while (j < lines.size) {
                    val rawNext = lines[j]
                    val nt = rawNext.trim()
                    if (nt.isEmpty()) {
                        val peekRaw = lines.getOrNull(j + 1) ?: break
                        val peekTrim = peekRaw.trim()
                        if (peekRaw.startsWith("   ") && peekTrim.isNotEmpty() && !NUMBERED_LINE_REGEX.matches(peekTrim) && !peekTrim.startsWith("#")) {
                            j++
                            continue
                        } else {
                            break
                        }
                    }
                    if (rawNext.startsWith("   ") && !NUMBERED_LINE_REGEX.matches(nt) && !nt.startsWith("#") && !HR_REGEX.matches(nt)) {
                        subLines.add(cleanInline(nt))
                        j++
                    } else {
                        break
                    }
                }

                val cleanedFirst = cleanInline(firstText)
                val meaning = subLines.joinToString("\n").ifBlank { null }
                if (TenseDataLoader.containsHangul(cleanedFirst)) {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            numberPrefix = numStr,
                            korean = cleanedFirst,
                            nepaliMeaning = meaning
                        )
                    )
                } else {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            numberPrefix = numStr,
                            korean = "",
                            nepaliMeaning = if (meaning != null) "$cleanedFirst\n$meaning" else cleanedFirst
                        )
                    )
                }
                i = j
                continue
            }

            // 5. Dialogue/line with Hangul + optional meaning lines right below
            if (TenseDataLoader.containsHangul(trimmed) && (trimmed.startsWith("A:") || trimmed.startsWith("B:") || trimmed.startsWith("\""))) {
                val group = mutableListOf<String>()
                var k = i
                while (k < lines.size) {
                    val t = lines[k].trim()
                    if (t.isEmpty() || t.startsWith("#") || HR_REGEX.matches(t)) break
                    group.add(cleanInline(t))
                    k++
                }
                val ko = group.firstOrNull().orEmpty()
                val rest = group.drop(1).joinToString("\n").ifBlank { null }
                blocks.add(TenseBlock.ExampleBlock(korean = ko, nepaliMeaning = rest))
                i = k
                continue
            }

            // 6. Regular paragraph (join wrapped lines, cleanInline after joining)
            val paraLines = mutableListOf<String>()
            while (i < lines.size) {
                val cur = lines[i].trim()
                if (cur.isEmpty() ||
                    HR_REGEX.matches(cur) ||
                    cur.startsWith("#") ||
                    BULLET_LINE_REGEX.matches(cur) ||
                    NUMBERED_LINE_REGEX.matches(cur) ||
                    (cur.startsWith("|") && i + 1 < lines.size && PIPE_SEPARATOR_REGEX.matches(lines[i + 1].trim()))
                ) {
                    break
                }
                paraLines.add(cur)
                i++
                // If line contains Hangul sentence ending or arrow mapping, keep it as its own clean line
                if (cur.contains("→") || cur.contains("=") || TenseDataLoader.containsHangul(cur)) {
                    break
                }
            }
            val joined = cleanInline(paraLines.joinToString(" ").replace(Regex("\\s{2,}"), " "))
            if (joined.isNotEmpty()) {
                if (TenseDataLoader.containsHangul(joined) && (joined.endsWith(".") || joined.endsWith("?") || joined.endsWith("!"))) {
                    blocks.add(TenseBlock.ExampleBlock(korean = joined))
                } else {
                    blocks.add(TenseBlock.ParagraphBlock(joined))
                }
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
