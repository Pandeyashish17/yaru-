package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.SpeechWordHighlight

data class DictationWordResult(
    val word: String,
    val status: Status
) {
    enum class Status { CORRECT, WRONG, MISSING, EXTRA }
}

private val DICTATION_PUNCT_REGEX = Regex("[.,!?;:\"'`()\\[\\]{}~…·—–\\-“”‘’]")
private val WHITESPACE_SPLIT = Regex("\\s+")

private fun normalizeDictationToken(raw: String): String =
    DICTATION_PUNCT_REGEX.replace(raw.trim(), "").lowercase()

/**
 * Compares typed Korean dictation text against the expected Korean sentence word-by-word
 * using longest common subsequence alignment so inserted or omitted words stay aligned.
 */
fun computeDictationDiff(expected: String, typed: String): List<DictationWordResult> {
    val expTokens = expected.trim().split(WHITESPACE_SPLIT).filter { it.isNotBlank() }
    val typTokens = typed.trim().split(WHITESPACE_SPLIT).filter { it.isNotBlank() }
    if (expTokens.isEmpty() && typTokens.isEmpty()) return emptyList()

    val expNorm = expTokens.map(::normalizeDictationToken)
    val typNorm = typTokens.map(::normalizeDictationToken)
    val n = expTokens.size
    val m = typTokens.size

    val dp = Array(n + 1) { IntArray(m + 1) }
    for (i in n - 1 downTo 0) {
        for (j in m - 1 downTo 0) {
            dp[i][j] = if (expNorm[i].isNotEmpty() && expNorm[i] == typNorm[j]) {
                dp[i + 1][j + 1] + 1
            } else {
                maxOf(dp[i + 1][j], dp[i][j + 1])
            }
        }
    }

    val results = mutableListOf<DictationWordResult>()
    var i = 0
    var j = 0
    while (i < n && j < m) {
        if (expNorm[i].isNotEmpty() && expNorm[i] == typNorm[j]) {
            results.add(DictationWordResult(expTokens[i], DictationWordResult.Status.CORRECT))
            i++
            j++
        } else if (dp[i + 1][j] >= dp[i][j + 1]) {
            // Check single-word substitution vs missing
            if (dp[i + 1][j] == dp[i][j + 1] && dp[i + 1][j + 1] == dp[i][j]) {
                results.add(DictationWordResult("${typTokens[j]} → ${expTokens[i]}", DictationWordResult.Status.WRONG))
                i++
                j++
            } else {
                results.add(DictationWordResult(expTokens[i], DictationWordResult.Status.MISSING))
                i++
            }
        } else {
            results.add(DictationWordResult(typTokens[j], DictationWordResult.Status.EXTRA))
            j++
        }
    }
    while (i < n) {
        results.add(DictationWordResult(expTokens[i], DictationWordResult.Status.MISSING))
        i++
    }
    while (j < m) {
        results.add(DictationWordResult(typTokens[j], DictationWordResult.Status.EXTRA))
        j++
    }
    return results
}

fun isDictationExactMatch(expected: String, typed: String): Boolean {
    val exp = expected.trim().split(WHITESPACE_SPLIT).map(::normalizeDictationToken).filter { it.isNotEmpty() }
    val typ = typed.trim().split(WHITESPACE_SPLIT).map(::normalizeDictationToken).filter { it.isNotEmpty() }
    return exp.isNotEmpty() && exp == typ
}

/**
 * Renders Korean text with live word-by-word highlight tied to [KoreanVoiceRuntime.wordHighlight].
 * Falls back cleanly to matching the active token or word index when TTS normalization changes offsets.
 */
@Composable
fun HighlightedKoreanText(
    text: String,
    tag: String,
    highlight: SpeechWordHighlight,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 16.sp,
    lineHeight: TextUnit = 24.5.sp,
    fontWeight: FontWeight = FontWeight.Medium,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null
) {
    val highlightBg = MaterialTheme.colorScheme.primaryContainer
    val highlightFg = MaterialTheme.colorScheme.onPrimaryContainer

    val annotated = remember(text, tag, highlight, highlightBg, highlightFg) {
        val isActive = highlight.isSpeaking &&
            highlight.activeTag == tag &&
            highlight.startIndex >= 0 &&
            highlight.endIndex > highlight.startIndex

        if (!isActive || text.isEmpty()) {
            buildAnnotatedString { append(text) }
        } else {
            val range = resolveHighlightRange(text, highlight)
            buildAnnotatedString {
                append(text)
                if (range != null && range.first in 0 until text.length && range.last >= range.first) {
                    addStyle(
                        style = SpanStyle(
                            background = highlightBg,
                            color = highlightFg,
                            fontWeight = FontWeight.Bold
                        ),
                        start = range.first,
                        end = (range.last + 1).coerceAtMost(text.length)
                    )
                }
            }
        }
    }

    Text(
        text = annotated,
        fontSize = fontSize,
        lineHeight = lineHeight,
        fontWeight = fontWeight,
        color = color,
        onTextLayout = onTextLayout ?: {},
        modifier = modifier
    )
}

private val NON_SPACE_REGEX = Regex("\\S+")

private fun resolveHighlightRange(displayText: String, highlight: SpeechWordHighlight): IntRange? {
    val hText = highlight.text
    if (hText == displayText && highlight.startIndex in 0 until displayText.length) {
        val endInclusive = (highlight.endIndex - 1).coerceIn(highlight.startIndex, displayText.lastIndex)
        return highlight.startIndex..endInclusive
    }
    if (hText.isEmpty() || highlight.startIndex !in 0 until hText.length) return null
    val hWords = NON_SPACE_REGEX.findAll(hText).toList()
    val dWords = NON_SPACE_REGEX.findAll(displayText).toList()
    if (hWords.isEmpty() || dWords.isEmpty()) return null
    val hIdx = hWords.indexOfFirst { highlight.startIndex in it.range || it.range.first >= highlight.startIndex }
        .takeIf { it >= 0 } ?: hWords.lastIndex
    // Map proportionally if token count shifted slightly after TTS normalization
    val mappedIdx = if (hWords.size == dWords.size) {
        hIdx
    } else {
        ((hIdx.toFloat() / hWords.lastIndex.coerceAtLeast(1)) * dWords.lastIndex)
            .toInt()
            .coerceIn(0, dWords.lastIndex)
    }
    return dWords[mappedIdx].range
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KoreanDictationDiffView(
    expected: String,
    typed: String,
    modifier: Modifier = Modifier
) {
    val diff = remember(expected, typed) { computeDictationDiff(expected, typed) }
    val allCorrect = remember(expected, typed) { isDictationExactMatch(expected, typed) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (allCorrect) "Correct" else "Check mistakes",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (allCorrect) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.error
            }
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            diff.forEach { token ->
                val (bg, fg, deco) = when (token.status) {
                    DictationWordResult.Status.CORRECT -> Triple(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.onSurface,
                        TextDecoration.None
                    )
                    DictationWordResult.Status.WRONG -> Triple(
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                        MaterialTheme.colorScheme.onErrorContainer,
                        TextDecoration.None
                    )
                    DictationWordResult.Status.MISSING -> Triple(
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                        MaterialTheme.colorScheme.onSecondaryContainer,
                        TextDecoration.None
                    )
                    DictationWordResult.Status.EXTRA -> Triple(
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.onErrorContainer,
                        TextDecoration.LineThrough
                    )
                }
                Text(
                    text = token.word,
                    fontSize = 14.sp,
                    fontWeight = if (token.status == DictationWordResult.Status.CORRECT) FontWeight.Normal else FontWeight.SemiBold,
                    color = fg,
                    textDecoration = deco,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(bg)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
