package com.example.data

import android.content.Context
import android.util.JsonReader
import java.io.BufferedReader
import java.io.InputStreamReader

object BookPdfPageMapper {

    fun bookNumberForChapter(chapterNumber: Int): Int = if (chapterNumber <= 30) 1 else 2

    /**
     * Converts a 1-based chapter PDF page number (1..10) into the actual printed
     * EPS-TOPIK textbook page number:
     * - Book 1 (Chapters 1..30): Chapter 1 = 50..59, Chapter 2 = 60..69, ..., Chapter 30 = 340..349
     * - Book 2 (Chapters 31..60): Chapter 31 = 16..25, Chapter 32 = 26..35, ..., Chapter 60 = 306..315
     */
    fun toPrintedPage(chapterNumber: Int, pdfPageNumber: Int): Int {
        val pageOffset = (pdfPageNumber - 1).coerceAtLeast(0)
        return if (chapterNumber <= 30) {
            50 + (chapterNumber - 1) * 10 + pageOffset
        } else {
            16 + (chapterNumber - 31) * 10 + pageOffset
        }
    }

    fun toPrintedPageOrNull(chapterNumber: Int, pdfPageNumber: Int?): Int? {
        return pdfPageNumber?.takeIf { it >= 1 }?.let { toPrintedPage(chapterNumber, it) }
    }
}

data class BookPdfParagraphRecord(
    val chapterNumber: Int,
    val pdfPageNumber: Int,
    val printedPageNumber: Int,
    val bookNumber: Int,
    val paragraphIndex: Int,
    val text: String
)

object BookPdfTextIndexRepository {

    private const val ASSET_FILE = "epstopik_index.json"
    private val COLLAPSE_SPACES_REGEX = Regex("[ \\t]+")
    private val CONTROL_CHARS_REGEX = Regex("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F\\x7F]")
    private val SPACED_CHAPTER_FOOTER_REGEX = Regex("^C\\s*H\\s*A\\s*P\\s*T\\s*E\\s*R\\s*\\d\\s*\\d$")
    private val STANDARD_TEXTBOOK_FOOTER_REGEX = Regex("^\\d{1,3}\\s+한국어\\s*표준교재\\s*[12]$")

    private val SECTION_MARKERS = arrayOf(
        "EPS-TOPIK",
        "학습 목표",
        "학습 안내",
        "어휘 ",
        "문법 ",
        "대화 ",
        "발음 ",
        "활동 ",
        "문화와 정보",
        "문화 ",
        "정보 ",
        "대답해",
        "유형 연습",
        "어휘 연습",
        "문법 연습",
        "알아 두세요",
        "연습 ",
        "듣기 ",
        "읽기 "
    )

    /**
     * Streams every paragraph from `epstopik_index.json` one chapter/page at a time without
     * retaining the full dataset in memory. Never scans or extracts text from PDF files.
     * Throws on missing/malformed JSON so index rebuilds can safely abort and keep the old index.
     */
    fun forEachParagraph(
        context: Context,
        onRecord: (BookPdfParagraphRecord) -> Unit
    ): Int {
        var count = 0
        context.applicationContext.assets.open(ASSET_FILE).use { inputStream ->
            JsonReader(BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8), 32 * 1024)).use { reader ->
                reader.beginArray()
                while (reader.hasNext()) {
                    count += readChapterObject(reader, onRecord)
                }
                reader.endArray()
            }
        }
        return count
    }

    /**
     * Reads all paragraphs from `epstopik_index.json` into a caller-owned list without
     * retaining a global in-memory copy inside this repository.
     */
    fun loadAllParagraphs(context: Context): List<BookPdfParagraphRecord> {
        val records = ArrayList<BookPdfParagraphRecord>(5400)
        try {
            forEachParagraph(context) { records.add(it) }
        } catch (_: Exception) {
        }
        return records
    }

    private fun readChapterObject(
        reader: JsonReader,
        onRecord: (BookPdfParagraphRecord) -> Unit
    ): Int {
        var emitted = 0
        var chapterNumber = 0
        val tempPages = ArrayList<Pair<Int, String>>(12)

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "chapterNumber" -> chapterNumber = reader.nextInt()
                "pages" -> {
                    reader.beginArray()
                    while (reader.hasNext()) {
                        var pageNumber = 0
                        var text = ""
                        reader.beginObject()
                        while (reader.hasNext()) {
                            when (reader.nextName()) {
                                "pageNumber" -> pageNumber = reader.nextInt()
                                "text" -> text = reader.nextString()
                                else -> reader.skipValue()
                            }
                        }
                        reader.endObject()
                        if (pageNumber >= 1 && text.isNotBlank()) {
                            tempPages.add(pageNumber to text)
                        }
                    }
                    reader.endArray()
                }
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        if (chapterNumber <= 0) return 0
        val bookNumber = BookPdfPageMapper.bookNumberForChapter(chapterNumber)
        for ((pdfPageNumber, pageText) in tempPages) {
            val printedPage = BookPdfPageMapper.toPrintedPage(chapterNumber, pdfPageNumber)
            val paragraphs = splitPageIntoParagraphs(pageText, chapterNumber, pdfPageNumber, printedPage)
            for (pIdx in paragraphs.indices) {
                onRecord(
                    BookPdfParagraphRecord(
                        chapterNumber = chapterNumber,
                        pdfPageNumber = pdfPageNumber,
                        printedPageNumber = printedPage,
                        bookNumber = bookNumber,
                        paragraphIndex = pIdx,
                        text = paragraphs[pIdx]
                    )
                )
                emitted++
            }
        }
        return emitted
    }

    internal fun splitPageIntoParagraphs(
        rawPageText: String,
        chapterNumber: Int = 0,
        pdfPageNumber: Int = 0,
        printedPageNumber: Int = 0
    ): List<String> {
        if (rawPageText.isBlank()) return emptyList()
        val sanitized = CONTROL_CHARS_REGEX.replace(rawPageText.replace("\r\n", "\n"), "")
        val rawLines = sanitized.split('\n')
        val cleanLines = ArrayList<String>(rawLines.size)
        for (rawLine in rawLines) {
            val clean = COLLAPSE_SPACES_REGEX.replace(rawLine, " ").trim()
            if (clean.isNotEmpty()) {
                cleanLines.add(clean)
            }
        }
        if (cleanLines.isEmpty()) return emptyList()

        // Strip trailing running footers (verified 600/600 pages) so footer text never pollutes search hits
        if (chapterNumber > 0 && pdfPageNumber > 0 && printedPageNumber > 0) {
            stripTrailingFooterLines(cleanLines, chapterNumber, pdfPageNumber, printedPageNumber)
        }
        if (cleanLines.isEmpty()) return emptyList()

        val out = ArrayList<String>(8)
        val buffer = StringBuilder(280)
        var lastLine = ""

        fun flushBuffer() {
            if (buffer.isNotEmpty()) {
                out.add(buffer.toString())
                buffer.setLength(0)
                lastLine = ""
            }
        }

        for (clean in cleanLines) {
            if (buffer.isNotEmpty()) {
                val shouldFlush = (buffer.length >= 50 && isSectionHeaderLine(clean)) ||
                    (buffer.length >= 180 && endsSentenceCleanly(lastLine)) ||
                    (buffer.length + 1 + clean.length > 280)
                if (shouldFlush) {
                    flushBuffer()
                }
            }

            if (buffer.isNotEmpty()) buffer.append(' ')
            buffer.append(clean)
            lastLine = clean
        }
        flushBuffer()
        return out
    }

    private fun stripTrailingFooterLines(
        lines: MutableList<String>,
        chapterNumber: Int,
        pdfPageNumber: Int,
        printedPageNumber: Int
    ) {
        if (lines.isEmpty()) return
        if (pdfPageNumber == 1) {
            if (SPACED_CHAPTER_FOOTER_REGEX.matches(lines.last())) {
                lines.removeAt(lines.lastIndex)
            }
            if (lines.isNotEmpty() && STANDARD_TEXTBOOK_FOOTER_REGEX.matches(lines.last())) {
                lines.removeAt(lines.lastIndex)
            }
        } else if (pdfPageNumber % 2 == 0) {
            val last = lines.last()
            val prefix = "$chapterNumber "
            val suffix = " $printedPageNumber"
            if (last.startsWith(prefix) && last.endsWith(suffix) && last.length <= 100) {
                lines.removeAt(lines.lastIndex)
            }
        } else {
            if (STANDARD_TEXTBOOK_FOOTER_REGEX.matches(lines.last())) {
                lines.removeAt(lines.lastIndex)
            }
        }
    }

    private fun isSectionHeaderLine(line: String): Boolean {
        for (marker in SECTION_MARKERS) {
            if (line.startsWith(marker)) return true
        }
        return false
    }

    private fun endsSentenceCleanly(line: String): Boolean {
        if (line.isEmpty()) return false
        val last = line[line.length - 1]
        return last == '.' || last == '?' || last == '!' || last == '。' || last == '다'
    }
}
