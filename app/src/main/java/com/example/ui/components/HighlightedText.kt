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

/**
 * Finds non-overlapping [start, end) character ranges in [lowerText] matching [lowerQuery].
 * Prefers full phrase matches; falls back to matching individual whitespace-separated tokens
 * when the full phrase does not appear literally (e.g. multi-word searches).
 */
private fun findHighlightRanges(lowerText: String, lowerQuery: String): List<Pair<Int, Int>> {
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

    if (!lowerQuery.contains(' ')) return emptyList()
    val tokens = lowerQuery.split(SPLIT_TOKENS_REGEX).filter { it.isNotEmpty() }.distinct()
    if (tokens.size <= 1) return emptyList()

    val raw = ArrayList<Pair<Int, Int>>(tokens.size * 2)
    for (tok in tokens) {
        var pos = lowerText.indexOf(tok)
        val tLen = tok.length
        while (pos >= 0 && pos < lowerText.length) {
            raw.add(pos to (pos + tLen))
            pos = lowerText.indexOf(tok, pos + tLen)
            if (raw.size >= 48) break
        }
    }
    if (raw.isEmpty()) return emptyList()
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
