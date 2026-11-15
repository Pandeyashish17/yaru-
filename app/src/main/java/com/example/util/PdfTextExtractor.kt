package com.example.util

import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.Inflater

data class PdfPageText(
    val pageNumber: Int,
    val text: String
)

/**
 * Pure-Kotlin PDF text extractor for locally downloaded chapter PDFs.
 * Supports uncompressed streams, FlateDecode streams (zlib Inflater),
 * ToUnicode CMaps (beginbfchar / beginbfrange), literal (...) strings, and hex <...> strings.
 */
object PdfTextExtractor {

    private val fileCache = mutableMapOf<String, List<PdfPageText>>()

    fun clearCacheForFile(file: File) {
        synchronized(fileCache) {
            fileCache.remove(file.absolutePath)
        }
    }

    fun extractPages(file: File): List<PdfPageText> {
        if (!file.exists() || file.length() < 64L) return emptyList()
        val cacheKey = "${file.absolutePath}:${file.length()}:${file.lastModified()}"
        synchronized(fileCache) {
            fileCache[cacheKey]?.let { return it }
        }

        val pages = try {
            val rawBytes = file.readBytes()
            parsePdfBytes(rawBytes)
        } catch (_: Throwable) {
            emptyList()
        }

        if (pages.isNotEmpty()) {
            synchronized(fileCache) {
                fileCache[cacheKey] = pages
            }
        }
        return pages
    }

    private fun parsePdfBytes(bytes: ByteArray): List<PdfPageText> {
        val rawLatin = String(bytes, Charsets.ISO_8859_1)
        val decompressedStreams = mutableListOf<String>()

        var searchPos = 0
        while (searchPos < rawLatin.length) {
            val streamIdx = rawLatin.indexOf("stream", searchPos)
            if (streamIdx < 0) break

            // Ensure "stream" is a standalone keyword, not "endstream" or part of an identifier
            val prevOk = streamIdx == 0 || !rawLatin[streamIdx - 1].isLetterOrDigit()
            if (!prevOk) {
                searchPos = streamIdx + 6
                continue
            }

            var dataStart = streamIdx + 6
            if (dataStart < rawLatin.length && rawLatin[dataStart] == '\r') dataStart++
            if (dataStart < rawLatin.length && rawLatin[dataStart] == '\n') {
                dataStart++
            } else {
                searchPos = streamIdx + 6
                continue
            }

            val endStreamIdx = rawLatin.indexOf("endstream", dataStart)
            if (endStreamIdx < 0) break

            var dataEnd = endStreamIdx
            while (dataEnd > dataStart && (rawLatin[dataEnd - 1] == '\n' || rawLatin[dataEnd - 1] == '\r')) {
                dataEnd--
            }

            // Look back for dictionary to check /FlateDecode
            val dictHeaderStart = (streamIdx - 600).coerceAtLeast(0)
            val header = rawLatin.substring(dictHeaderStart, streamIdx)
            val isFlate = header.contains("/FlateDecode") || header.contains("/Fl ")

            val streamBytes = bytes.copyOfRange(dataStart, dataEnd)
            val decodedString = if (isFlate) {
                inflateBytes(streamBytes)?.let { String(it, Charsets.ISO_8859_1) }
            } else {
                String(streamBytes, Charsets.ISO_8859_1)
            }

            if (!decodedString.isNullOrEmpty()) {
                decompressedStreams.add(decodedString)
            }

            searchPos = endStreamIdx + 9
        }

        // Build global ToUnicode CMap lookup across streams in this PDF
        val cmap = mutableMapOf<String, String>()
        for (streamText in decompressedStreams) {
            if (streamText.contains("begincmap") ||
                streamText.contains("beginbfchar") ||
                streamText.contains("beginbfrange")
            ) {
                parseToUnicodeCMap(streamText, cmap)
            }
        }

        // Extract text from content streams containing BT...ET or Tj/TJ operators
        val pageTexts = mutableListOf<PdfPageText>()
        var pageCounter = 0
        for (streamText in decompressedStreams) {
            val looksLikeContent = (streamText.contains("BT") && streamText.contains("ET")) ||
                streamText.contains("Tj") ||
                streamText.contains("TJ")
            if (!looksLikeContent) continue
            if (streamText.contains("begincmap")) continue

            val extracted = extractTextFromContentStream(streamText, cmap).trim()
            if (extracted.isNotBlank()) {
                pageCounter++
                pageTexts.add(PdfPageText(pageNumber = pageCounter, text = extracted))
            }
        }

        // Fallback: if no BT/ET streams decoded, scan raw printable chunks
        if (pageTexts.isEmpty() && rawLatin.isNotEmpty()) {
            val fallback = extractLiteralTextOnly(rawLatin).trim()
            if (fallback.isNotBlank()) {
                pageTexts.add(PdfPageText(pageNumber = 1, text = fallback))
            }
        }

        return pageTexts
    }

    private fun inflateBytes(input: ByteArray): ByteArray? {
        if (input.isEmpty()) return null
        val inflater = Inflater()
        return try {
            inflater.setInput(input)
            val out = ByteArrayOutputStream(input.size * 2)
            val buf = ByteArray(4096)
            while (!inflater.finished()) {
                val count = inflater.inflate(buf)
                if (count == 0) {
                    if (inflater.needsInput() || inflater.needsDictionary()) break
                } else {
                    out.write(buf, 0, count)
                }
            }
            out.toByteArray()
        } catch (_: Exception) {
            // Retry with raw deflate (nowrap = true)
            try {
                val rawInflater = Inflater(true)
                rawInflater.setInput(input)
                val out = ByteArrayOutputStream(input.size * 2)
                val buf = ByteArray(4096)
                while (!rawInflater.finished()) {
                    val count = rawInflater.inflate(buf)
                    if (count == 0) {
                        if (rawInflater.needsInput() || rawInflater.needsDictionary()) break
                    } else {
                        out.write(buf, 0, count)
                    }
                }
                rawInflater.end()
                out.toByteArray()
            } catch (_: Exception) {
                null
            }
        } finally {
            inflater.end()
        }
    }

    private fun parseToUnicodeCMap(cmapText: String, outMap: MutableMap<String, String>) {
        // Parse beginbfchar ... endbfchar: <srcHex> <dstHex>
        val bfCharRegex = Regex("<([0-9A-Fa-f]+)>\\s+<([0-9A-Fa-f]+)>")
        var idx = 0
        while (idx < cmapText.length) {
            val start = cmapText.indexOf("beginbfchar", idx)
            if (start < 0) break
            val end = cmapText.indexOf("endbfchar", start)
            if (end < 0) break
            val block = cmapText.substring(start, end)
            bfCharRegex.findAll(block).forEach { m ->
                val src = m.groupValues[1].uppercase()
                val dst = decodeUtf16BeHex(m.groupValues[2])
                if (src.isNotEmpty() && dst.isNotEmpty()) {
                    outMap[src] = dst
                }
            }
            idx = end + 9
        }

        // Parse beginbfrange ... endbfrange: <startHex> <endHex> <dstStartHex>
        val bfRangeRegex = Regex("<([0-9A-Fa-f]+)>\\s+<([0-9A-Fa-f]+)>\\s+<([0-9A-Fa-f]+)>")
        idx = 0
        while (idx < cmapText.length) {
            val start = cmapText.indexOf("beginbfrange", idx)
            if (start < 0) break
            val end = cmapText.indexOf("endbfrange", start)
            if (end < 0) break
            val block = cmapText.substring(start, end)
            bfRangeRegex.findAll(block).forEach { m ->
                val srcStartHex = m.groupValues[1].uppercase()
                val srcEndHex = m.groupValues[2].uppercase()
                val dstStartHex = m.groupValues[3].uppercase()
                val s = srcStartHex.toLongOrNull(16) ?: return@forEach
                val e = srcEndHex.toLongOrNull(16) ?: return@forEach
                val d = dstStartHex.toLongOrNull(16) ?: return@forEach
                val count = (e - s).coerceAtMost(512L)
                for (offset in 0L..count) {
                    val key = (s + offset).toString(16).uppercase().padStart(srcStartHex.length, '0')
                    val dstVal = ((d + offset).toInt()).toChar().toString()
                    outMap[key] = dstVal
                }
            }
            idx = end + 10
        }
    }

    private fun extractTextFromContentStream(stream: String, cmap: Map<String, String>): String {
        val sb = StringBuilder()
        var i = 0
        val n = stream.length
        while (i < n) {
            val ch = stream[i]
            when (ch) {
                '(' -> {
                    val lit = StringBuilder()
                    i++
                    var depth = 1
                    while (i < n && depth > 0) {
                        val c = stream[i]
                        if (c == '\\' && i + 1 < n) {
                            val next = stream[i + 1]
                            when (next) {
                                'n' -> { lit.append('\n'); i += 2 }
                                'r' -> { lit.append(' '); i += 2 }
                                't' -> { lit.append(' '); i += 2 }
                                '(', ')', '\\' -> { lit.append(next); i += 2 }
                                in '0'..'7' -> {
                                    val endOct = (i + 4).coerceAtMost(n)
                                    val octStr = stream.substring(i + 1, endOct).takeWhile { it in '0'..'7' }
                                    val code = octStr.toIntOrNull(8) ?: 32
                                    lit.append(code.toChar())
                                    i += 1 + octStr.length
                                }
                                else -> { lit.append(next); i += 2 }
                            }
                        } else if (c == '(') {
                            depth++
                            lit.append(c)
                            i++
                        } else if (c == ')') {
                            depth--
                            if (depth > 0) lit.append(c)
                            i++
                        } else {
                            lit.append(c)
                            i++
                        }
                    }
                    val decoded = lit.toString()
                    if (decoded.isNotEmpty()) {
                        sb.append(decoded)
                        if (!decoded.endsWith(" ")) sb.append(' ')
                    }
                }
                '<' -> {
                    if (i + 1 < n && stream[i + 1] == '<') {
                        i += 2
                    } else {
                        val endHex = stream.indexOf('>', i + 1)
                        if (endHex > i) {
                            val hexContent = stream.substring(i + 1, endHex).replace(Regex("\\s+"), "").uppercase()
                            if (hexContent.isNotEmpty() && hexContent.all { it in "0123456789ABCDEF" }) {
                                val mapped = decodeHexToken(hexContent, cmap)
                                if (mapped.isNotEmpty()) {
                                    sb.append(mapped)
                                }
                            }
                            i = endHex + 1
                        } else {
                            i++
                        }
                    }
                }
                'T' -> {
                    if (i + 1 < n && (stream[i + 1] == '*' || stream[i + 1] == 'D' || stream[i + 1] == 'd')) {
                        if (sb.isNotEmpty() && !sb.endsWith("\n")) sb.append('\n')
                    }
                    i++
                }
                else -> i++
            }
        }
        return sb.toString()
            .replace(Regex("[ \\t]+"), " ")
            .replace(Regex("\\n{3,}"), "\n\n")
    }

    private fun decodeHexToken(hex: String, cmap: Map<String, String>): String {
        if (cmap.isNotEmpty()) {
            // Try 4-hex-char chunks first (CID / 2-byte glyph codes)
            if (hex.length % 4 == 0) {
                val sb = StringBuilder()
                var matchedAny = false
                for (pos in hex.indices step 4) {
                    val key = hex.substring(pos, pos + 4)
                    val m = cmap[key]
                    if (m != null) {
                        sb.append(m)
                        matchedAny = true
                    } else {
                        val code = key.toIntOrNull(16) ?: 0
                        if (code in 32..126 || code in 0xAC00..0xD7A3) {
                            sb.append(code.toChar())
                            matchedAny = true
                        }
                    }
                }
                if (matchedAny) return sb.toString()
            }
            // Try 2-hex-char chunks
            if (hex.length % 2 == 0) {
                val sb = StringBuilder()
                var matchedAny = false
                for (pos in hex.indices step 2) {
                    val key = hex.substring(pos, pos + 2)
                    val m = cmap[key]
                    if (m != null) {
                        sb.append(m)
                        matchedAny = true
                    }
                }
                if (matchedAny) return sb.toString()
            }
        }

        // UTF-16BE with BOM FEFF
        if (hex.startsWith("FEFF") && hex.length > 4) {
            return decodeUtf16BeHex(hex.substring(4))
        }

        // Check if 4-hex chunks fall into Hangul/Devanagari/ASCII printable Unicode range
        if (hex.length >= 4 && hex.length % 4 == 0) {
            val maybeUnicode = decodeUtf16BeHex(hex)
            if (maybeUnicode.any { it.code in 0xAC00..0xD7A3 || it.code in 0x0900..0x097F }) {
                return maybeUnicode
            }
        }

        return ""
    }

    private fun decodeUtf16BeHex(hex: String): String {
        val clean = hex.replace(Regex("\\s+"), "")
        if (clean.length < 2) return ""
        val padded = if (clean.length % 4 != 0 && clean.length == 2) "00$clean" else clean
        val sb = StringBuilder()
        var idx = 0
        while (idx + 3 < padded.length) {
            val code = padded.substring(idx, idx + 4).toIntOrNull(16) ?: 0
            if (code >= 0x20) sb.append(code.toChar())
            idx += 4
        }
        return sb.toString()
    }

    private fun extractLiteralTextOnly(raw: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i < raw.length) {
            if (raw[i] == '(') {
                val start = i + 1
                val end = raw.indexOf(')', start)
                if (end > start && end - start < 200) {
                    val sub = raw.substring(start, end)
                    if (sub.any { it.isLetterOrDigit() }) {
                        sb.append(sub).append(' ')
                    }
                    i = end + 1
                    continue
                }
            }
            i++
        }
        return sb.toString()
    }
}
