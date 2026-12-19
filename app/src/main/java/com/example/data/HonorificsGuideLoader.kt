package com.example.data

import android.content.Context

object HonorificsGuideLoader {

    @Volatile
    private var cachedGuide: TenseGuide? = null

    private val H2_HEADER_REGEX = Regex("^##\\s+(.+)$")
    private val H3_HEADER_REGEX = Regex("^###\\s+(.+)$")
    private val BOLD_REGEX = Regex("\\*\\*(.+?)\\*\\*")

    private val LABEL_HEADERS = setOf(
        "Normal:",
        "Honorific:",
        "Humble:",
        "Honorific expression:",
        "Formal / Respectful:",
        "Respectful:",
        "Formal:",
        "Respectful / Traditional:"
    )

    fun loadGuide(context: Context): TenseGuide {
        cachedGuide?.let { return it }
        synchronized(this) {
            cachedGuide?.let { return it }
            val text = context.assets.open("grammar/honorifics_guide.txt")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val parsed = parseGuide(text)
            cachedGuide = parsed
            return parsed
        }
    }

    private fun cleanInline(text: String): String = text.replace(BOLD_REGEX, "$1").trim()

    internal fun parseGuide(rawText: String): TenseGuide {
        val lines = rawText.lines().map { it.trimEnd() }

        val h2Bounds = mutableListOf<Pair<Int, String>>()
        for (i in lines.indices) {
            val m = H2_HEADER_REGEX.matchEntire(lines[i].trim()) ?: continue
            h2Bounds.add(i to cleanInline(m.groupValues[1]))
        }

        val chapters = mutableListOf<TenseChapter>()
        h2Bounds.forEachIndexed { idx, (startLine, heading) ->
            val endLine = if (idx + 1 < h2Bounds.size) h2Bounds[idx + 1].first else lines.size
            val bodyLines = lines.subList(startLine + 1, endLine)
            val blocks = parseBlocks(bodyLines)
            val subHeadings = blocks.filterIsInstance<TenseBlock.SubHeading>()

            val badge = when {
                idx == 0 -> "Intro"
                heading.startsWith("1.") -> "Verbs"
                heading.startsWith("2.") -> "Nouns"
                heading.startsWith("3.") -> "Phrases"
                heading.startsWith("Important", ignoreCase = true) -> "Summary"
                else -> "Part $idx"
            }

            val preview = subHeadings.firstOrNull()?.text
                ?: blocks.filterIsInstance<TenseBlock.ParagraphBlock>().firstOrNull()?.text
                ?: heading

            val rawChapterText = lines.subList(startLine, endLine)
                .joinToString("\n") { it.trimEnd() }
                .trim()

            chapters.add(
                TenseChapter(
                    index = chapters.size,
                    badge = badge,
                    title = heading,
                    sectionCount = subHeadings.size.coerceAtLeast(1),
                    preview = preview,
                    rawText = rawChapterText,
                    blocks = blocks
                )
            )
        }

        return TenseGuide(
            title = "Special Honorifics (특수 높임말)",
            koreanSubtitle = "먹다 → 드시다 · 있다 → 계시다 · 이름 → 성함",
            nepaliSubtitle = "४० विशेष आदरसूचक क्रिया, नाम र अभिव्यक्तिहरू",
            chapters = chapters
        )
    }

    private fun parseBlocks(lines: List<String>): List<TenseBlock> {
        val blocks = mutableListOf<TenseBlock>()
        var i = 0

        while (i < lines.size) {
            val trimmed = lines[i].trim()
            if (trimmed.isEmpty() || trimmed == "---") {
                i++
                continue
            }

            // 1. Entry subheading (### 1. 먹다 → 드시다 / 잡수시다)
            val h3Match = H3_HEADER_REGEX.matchEntire(trimmed)
            if (h3Match != null) {
                blocks.add(TenseBlock.SubHeading(cleanInline(h3Match.groupValues[1])))
                i++
                continue
            }

            // 2. Normal:/Honorific:/Humble: followed by "- Korean" and "- Nepali"
            if (trimmed in LABEL_HEADERS) {
                val label = trimmed.removeSuffix(":")
                val pairItems = mutableListOf<String>()
                var j = i + 1
                while (j < lines.size) {
                    val t = lines[j].trim()
                    if (!t.startsWith("- ")) break
                    pairItems.add(cleanInline(t.removePrefix("- ")))
                    j++
                }
                if (pairItems.size >= 2) {
                    blocks.add(
                        TenseBlock.ExampleBlock(
                            numberPrefix = label,
                            korean = pairItems[0],
                            nepaliMeaning = pairItems.drop(1).joinToString("\n")
                        )
                    )
                } else if (pairItems.size == 1) {
                    blocks.add(TenseBlock.ExampleBlock(numberPrefix = label, korean = pairItems[0]))
                } else {
                    blocks.add(TenseBlock.ParagraphBlock(label))
                }
                i = j
                continue
            }

            // 3. Meaning pair (**English:** ... followed by **नेपाली:** ...)
            if (trimmed.startsWith("**English:**")) {
                val eng = cleanInline(trimmed.removePrefix("**English:**"))
                val nextTrim = lines.getOrNull(i + 1)?.trim().orEmpty()
                if (nextTrim.startsWith("**नेपाली:**")) {
                    val nep = cleanInline(nextTrim.removePrefix("**नेपाली:**"))
                    blocks.add(TenseBlock.NoteBlock(label = "अर्थ (Meaning)", body = "$nep  ·  $eng"))
                    i += 2
                    continue
                }
                blocks.add(TenseBlock.NoteBlock(label = "English", body = eng))
                i++
                continue
            }

            // 4. Bullet group
            if (trimmed.startsWith("- ")) {
                val items = mutableListOf<String>()
                while (i < lines.size) {
                    val t = lines[i].trim()
                    if (!t.startsWith("- ")) break
                    items.add(cleanInline(t.removePrefix("- ")))
                    i++
                }
                if (items.isNotEmpty()) {
                    blocks.add(TenseBlock.BulletGroupBlock(items))
                }
                continue
            }

            // 5. Final note callout
            if (trimmed.startsWith("**अन्तिम कुरा:**")) {
                val body = cleanInline(trimmed.removePrefix("**अन्तिम कुरा:**"))
                blocks.add(TenseBlock.NoteBlock(label = "अन्तिम कुरा", body = body))
                i++
                continue
            }

            // 6. Regular bold heading or paragraph
            if (trimmed.startsWith("**") && trimmed.endsWith("**") && trimmed.length <= 72) {
                blocks.add(TenseBlock.SubHeading(cleanInline(trimmed).removeSuffix(":")))
            } else {
                blocks.add(TenseBlock.ParagraphBlock(cleanInline(trimmed)))
            }
            i++
        }

        return blocks
    }
}
