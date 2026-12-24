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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
