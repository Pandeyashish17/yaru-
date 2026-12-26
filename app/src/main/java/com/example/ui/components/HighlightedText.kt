package com.example.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle

@Composable
fun HighlightedText(
    text: String,
    query: String,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    highlightColor: Color = com.example.ui.theme.LocalExtendedColors.current.highlightBg,
    highlightTextColor: Color = com.example.ui.theme.LocalExtendedColors.current.highlightText,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    modifier: Modifier = Modifier
) {
    val q = query.trim()
    val annotatedString: AnnotatedString? = remember(text, q, highlightColor, highlightTextColor) {
        if (q.isEmpty() || text.isEmpty()) {
            null
        } else {
            val lowerText = text.lowercase()
            val lowerQuery = q.lowercase()
            val ranges = findHighlightRanges(lowerText, lowerQuery)
            if (ranges.isEmpty()) {
                null
            } else {
                buildAnnotatedString {
                    var cursor = 0
                    for (r in ranges) {
                        val s = r.first.coerceIn(0, text.length)
                        val e = r.second.coerceIn(s, text.length)
                        if (s > cursor) {
                            append(text.substring(cursor, s))
                        }
                        withStyle(
                            style = SpanStyle(
                                background = highlightColor,
                                color = highlightTextColor,
                                fontWeight = FontWeight.Bold
                            )
                        ) {
                            append(text.substring(s, e))
                        }
                        cursor = e
                    }
                    if (cursor < text.length) {
                        append(text.substring(cursor))
                    }
                }
            }
        }
    }

    if (annotatedString == null) {
        Text(
            text = text,
            style = style,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
            modifier = modifier
        )
    } else {
        Text(
            text = annotatedString,
            style = style,
            color = color,
            maxLines = maxLines,
            overflow = overflow,
            modifier = modifier
        )
    }
}

private val SPLIT_TOKENS_REGEX = Regex("\\s+")
private val WORD_SPAN_REGEX = Regex("[\\p{L}\\p{M}\\p{N}]+")

/** Returns true when [text] contains at least one visible highlight range for [query]. */
fun hasVisibleHighlight(text: String, query: String): Boolean {
    val q = query.trim()
    if (q.isEmpty() || text.isEmpty()) return false
    return findHighlightRanges(text.lowercase(), q.lowercase()).isNotEmpty()
}

private fun isWordChar(ch: Char): Boolean =
    ch.isLetterOrDigit() || ch.code in 0x0900..0x097F && ch != '।' && ch != '॥'

private fun addBoundedTokenRanges(
    lowerText: String,
    tok: String,
    out: MutableList<Pair<Int, Int>>,
    requireBoundary: Boolean,
    maxMatches: Int = 48
) {
    val tLen = tok.length
    if (tLen == 0) return
    var pos = lowerText.indexOf(tok)
    while (pos >= 0 && pos < lowerText.length) {
        val end = pos + tLen
        val boundaryOk = if (!requireBoundary) {
            true
        } else {
            val leftOk = pos == 0 || !isWordChar(lowerText[pos - 1])
            val rightOk = end >= lowerText.length || !isWordChar(lowerText[end])
            leftOk && rightOk
        }
        if (boundaryOk) {
            out.add(pos to end)
            if (out.size >= maxMatches) break
        }
        pos = lowerText.indexOf(tok, pos + tLen)
    }
}

private fun findNormalizedPunctRanges(lowerText: String, lowerQuery: String): List<Pair<Int, Int>> {
    val qNorm = com.example.data.SearchTextMatcher.normalizeGeneral(lowerQuery)
    if (qNorm.isEmpty()) return emptyList()
    // Build a length-preserving mapping from lowerText indices to normalized chars
    val normBuf = StringBuilder(lowerText.length)
    val origStart = IntArray(lowerText.length)
    var prevSpace = true
    for (i in lowerText.indices) {
        val ch = lowerText[i]
        val isSep = ch.isWhitespace() || com.example.data.SearchTextMatcher.isSearchPunctChar(ch)
        if (isSep) {
            if (!prevSpace && normBuf.isNotEmpty()) {
                origStart[normBuf.length] = i
                normBuf.append(' ')
                prevSpace = true
            }
        } else {
            origStart[normBuf.length] = i
            normBuf.append(ch)
            prevSpace = false
        }
    }
    while (normBuf.isNotEmpty() && normBuf[normBuf.length - 1] == ' ') {
        normBuf.setLength(normBuf.length - 1)
    }
    val tNorm = normBuf.toString()
    if (tNorm.isEmpty()) return emptyList()

    val out = ArrayList<Pair<Int, Int>>(4)
    var pos = tNorm.indexOf(qNorm)
    while (pos >= 0 && pos + qNorm.length <= tNorm.length) {
        val startOrig = origStart[pos]
        val endNormIdx = pos + qNorm.length - 1
        val endOrig = origStart[endNormIdx] + 1
        out.add(startOrig to endOrig)
        if (out.size >= 24) break
        pos = tNorm.indexOf(qNorm, pos + qNorm.length)
    }
    return out
}

private fun findChoseongRanges(lowerText: String, lowerQuery: String): List<Pair<Int, Int>> {
    val qCho = lowerQuery.trim()
    if (qCho.isEmpty() || !com.example.data.SearchIntelligence.isPureChoseongQuery(qCho)) {
        return emptyList()
    }
    val out = ArrayList<Pair<Int, Int>>(4)
    val qLen = qCho.length
    var i = 0
    while (i + qLen <= lowerText.length) {
        var matched = true
        for (j in 0 until qLen) {
            val ch = lowerText[i + j]
            if (ch.code !in 0xAC00..0xD7A3) {
                matched = false
                break
            }
            val cho = com.example.data.SearchIntelligence.extractChoseong(ch.toString())
            if (cho.length != 1 || cho[0] != qCho[j]) {
                matched = false
                break
            }
        }
        if (matched) {
            out.add(i to (i + qLen))
            if (out.size >= 24) break
            i += qLen
        } else {
            i++
        }
    }
    return out
}

/**
 * Finds non-overlapping [start, end) character ranges in [lowerText] matching [lowerQuery].
 * Prefers exact phrase matches; falls back cleanly to punctuation-normalized phrases,
 * Hangul choseong initials, multi-word tokens, Nepali orthographic equivalents
 * (e.g. पानि -> पानी), incomplete Hangul Jamo prefixes (e.g. 감ㅅ -> 감사),
 * and fuzzy typo word matches (e.g. aple -> Apple, 감서 -> 감사).
 */
internal fun findHighlightRanges(lowerText: String, lowerQuery: String): List<Pair<Int, Int>> {
    val directIdx = lowerText.indexOf(lowerQuery)
    if (directIdx >= 0) {
        val out = ArrayList<Pair<Int, Int>>(4)
        var pos = directIdx
        val qLen = lowerQuery.length
        while (pos >= 0 && pos < lowerText.length) {
            out.add(pos to (pos + qLen))
            pos = lowerText.indexOf(lowerQuery, pos + qLen)
        }
        return out
    }

    // Fallback 0: punctuation-normalized phrase (e.g. "은 는" <-> "은/는", "traditional-culture" <-> "traditional culture", "culture," <-> "culture", "संस्कृति।" <-> "संस्कृति")
    val punctRanges = findNormalizedPunctRanges(lowerText, lowerQuery)
    if (punctRanges.isNotEmpty()) {
        return punctRanges
    }

    // Fallback 0b: pure Hangul choseong initials (e.g. "ㄱㅅ" -> "감사")
    val choRanges = findChoseongRanges(lowerText, lowerQuery)
    if (choRanges.isNotEmpty()) {
        return choRanges
    }

    val normalizedQuery = com.example.data.SearchTextMatcher.normalizeGeneral(lowerQuery)
    val tokens = if (normalizedQuery.contains(' ')) {
        normalizedQuery.split(SPLIT_TOKENS_REGEX).filter { it.isNotEmpty() }.distinct()
    } else if (normalizedQuery.isNotEmpty()) {
        listOf(normalizedQuery)
    } else {
        listOf(lowerQuery)
    }

    // Fallback 1: literal multi-word tokens (with word-boundary guard for 1-char tokens)
    val raw = ArrayList<Pair<Int, Int>>(8)
    if (tokens.size > 1) {
        for (tok in tokens) {
            addBoundedTokenRanges(
                lowerText = lowerText,
                tok = tok,
                out = raw,
                requireBoundary = tok.length == 1
            )
        }
    }

    // Fallback 2: 1-to-1 Nepali orthographic equivalence
    if (raw.isEmpty() && com.example.data.FuzzyTextMatcher.hasDevanagari(lowerQuery)) {
        val normText = com.example.data.FuzzyTextMatcher.normalizeNepaliPreservingLength(lowerText)
        if (normText.isNotEmpty()) {
            val normQ = com.example.data.FuzzyTextMatcher.normalizeNepaliPreservingLength(normalizedQuery.ifEmpty { lowerQuery })
            if (normQ.isNotEmpty()) {
                var pos = normText.indexOf(normQ)
                while (pos >= 0 && pos < normText.length) {
                    raw.add(pos to (pos + normQ.length))
                    pos = normText.indexOf(normQ, pos + normQ.length)
                    if (raw.size >= 24) break
                }
            }
            if (raw.isEmpty() && tokens.size > 1) {
                for (tok in tokens) {
                    val normTok = com.example.data.FuzzyTextMatcher.normalizeNepaliPreservingLength(tok)
                    if (normTok.isNotEmpty()) {
                        var pos = normText.indexOf(normTok)
                        while (pos >= 0 && pos < normText.length) {
                            raw.add(pos to (pos + normTok.length))
                            pos = normText.indexOf(normTok, pos + normTok.length)
                            if (raw.size >= 36) break
                        }
                    }
                }
            }
        }
    }

    // Fallback 3: Incomplete Hangul Jamo & fuzzy word matching (preserving Devanagari marks!)
    if (raw.isEmpty()) {
        for (m in WORD_SPAN_REGEX.findAll(lowerText)) {
            val word = m.value
            val start = m.range.first
            val end = m.range.last + 1
            var matched = false
            for (tok in tokens) {
                if (tok.length >= 2 && word.contains(tok)) {
                    val subIdx = word.indexOf(tok)
                    raw.add((start + subIdx) to (start + subIdx + tok.length))
                    matched = true
                    break
                } else if (tok.length == 1 && word == tok) {
                    raw.add(start to end)
                    matched = true
                    break
                }
                if (com.example.data.FuzzyTextMatcher.hasHangulOrJamo(tok) && tok.any { com.example.data.FuzzyTextMatcher.isStandaloneJamo(it) }) {
                    val tokJ = com.example.data.FuzzyTextMatcher.decomposeHangulToJamo(tok)
                    if (tokJ.length >= 2 && com.example.data.FuzzyTextMatcher.matchesIncompleteHangulJamo(word, tokJ)) {
                        raw.add(start to end)
                        matched = true
                        break
                    }
                }
                if (tok.length >= 2 && com.example.data.FuzzyTextMatcher.fuzzyTokenQuality(tok, word) > 0) {
                    raw.add(start to end)
                    matched = true
                    break
                }
            }
            if (matched && raw.size >= 24) break
        }
    }

    if (raw.isEmpty()) return emptyList()
    if (raw.size == 1) return raw
    raw.sortWith(compareBy<Pair<Int, Int>> { it.first }.thenByDescending { it.second })

    // Merge overlapping/adjacent ranges so spans never collide
    val merged = ArrayList<Pair<Int, Int>>(raw.size)
    var curStart = raw[0].first
    var curEnd = raw[0].second
    for (i in 1 until raw.size) {
        val next = raw[i]
        if (next.first <= curEnd) {
            if (next.second > curEnd) curEnd = next.second
        } else {
            merged.add(curStart to curEnd)
            curStart = next.first
            curEnd = next.second
        }
    }
    merged.add(curStart to curEnd)
    return merged
}
