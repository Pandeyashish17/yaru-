package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted

/**
 * Clean, bordered, proportionally-sized study table shared across grammar guides.
 *
 * - Sizes each column to its actual widest header/cell (never equal blind widths).
 * - Fills the viewport width when all columns fit; scrolls horizontally with a visible
 *   GPU-translated scroll indicator only when the table genuinely overflows.
 * - Uses crisp vertical and horizontal hairline dividers and even IntrinsicSize.Min rows
 *   so cells never appear disconnected or misaligned.
 */
@Composable
fun CleanStudyTable(
    headers: List<String>,
    rows: List<List<String>>,
    modifier: Modifier = Modifier,
    cellSpeakText: (String) -> String = { "" },
    onSpeak: ((String) -> Unit)? = null,
    onRowClick: ((Int) -> Unit)? = null
) {
    val ext = LocalExtendedColors.current
    val primaryColor = MaterialTheme.colorScheme.onSurface
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val colCount = maxOf(
        headers.size,
        rows.maxOfOrNull { it.size } ?: 0
    ).coerceAtLeast(1)

    val colWidths = remember(headers, rows, colCount, fontScale) {
        computeStudyTableColumnWidths(headers, rows, colCount, fontScale)
    }
    val hScroll = rememberScrollState()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorderSubtle)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val dividerWidth = (colCount - 1).coerceAtLeast(0).dp
                val totalMinWidth = colWidths.fold(0.dp) { acc, w -> acc + w } + dividerWidth
                val needsScroll = totalMinWidth > maxWidth

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (needsScroll) Modifier.horizontalScroll(hScroll) else Modifier)
                ) {
                    Column(
                        modifier = if (needsScroll) Modifier.width(totalMinWidth) else Modifier.fillMaxWidth()
                    ) {
                        // Header Row
                        Row(
                            modifier = (if (needsScroll) Modifier.width(totalMinWidth) else Modifier.fillMaxWidth())
                                .height(IntrinsicSize.Min)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (c in 0 until colCount) {
                                val headerText = headers.getOrNull(c).orEmpty()
                                val cellMod = if (needsScroll) {
                                    Modifier.width(colWidths[c])
                                } else {
                                    Modifier.weight(colWidths[c].value.coerceAtLeast(1f))
                                }
                                Box(
                                    modifier = cellMod
                                        .fillMaxHeight()
                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = headerText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 16.sp,
                                        color = primaryColor,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (c < colCount - 1) {
                                    VerticalDivider(
                                        color = MinimalBorderSubtle,
                                        thickness = 1.dp,
                                        modifier = Modifier.fillMaxHeight()
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

                        // Data Rows
                        rows.forEachIndexed { rIdx, row ->
                            val rowBg = if (rIdx % 2 == 1) {
                                ext.alternatingRow
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                            Row(
                                modifier = (if (needsScroll) Modifier.width(totalMinWidth) else Modifier.fillMaxWidth())
                                    .height(IntrinsicSize.Min)
                                    .background(rowBg)
                                    .then(
                                        if (onRowClick != null) {
                                            Modifier.clickable { onRowClick(rIdx) }
                                        } else {
                                            Modifier
                                        }
                                    ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (c in 0 until colCount) {
                                    val cellText = row.getOrNull(c).orEmpty()
                                    val speakable = if (onSpeak != null) cellSpeakText(cellText) else ""
                                    val cellMod = if (needsScroll) {
                                        Modifier.width(colWidths[c])
                                    } else {
                                        Modifier.weight(colWidths[c].value.coerceAtLeast(1f))
                                    }
                                    Row(
                                        modifier = cellMod
                                            .fillMaxHeight()
                                            .then(
                                                if (speakable.isNotEmpty() && onSpeak != null) {
                                                    Modifier.clickable { onSpeak(speakable) }
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .padding(horizontal = 10.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = cellText,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            fontWeight = if (speakable.isNotEmpty()) FontWeight.SemiBold else FontWeight.Normal,
                                            color = primaryColor.copy(alpha = 0.94f),
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (speakable.isNotEmpty()) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "Speak $speakable",
                                                tint = MinimalTextMuted,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                    if (c < colCount - 1) {
                                        VerticalDivider(
                                            color = MinimalBorderSubtle.copy(alpha = 0.7f),
                                            thickness = 1.dp,
                                            modifier = Modifier.fillMaxHeight()
                                        )
                                    }
                                }
                            }
                            if (rIdx < rows.lastIndex) {
                                HorizontalDivider(
                                    color = MinimalBorderSubtle.copy(alpha = 0.7f),
                                    thickness = 1.dp
                                )
                            }
                        }
                    }
                }
            }

            StudyTableScrollBar(scrollState = hScroll)
        }
    }
}

@Composable
fun StudyTableScrollBar(scrollState: ScrollState) {
    if (scrollState.maxValue <= 0) return
    val density = LocalDensity.current
    HorizontalDivider(color = MinimalBorderSubtle.copy(alpha = 0.6f), thickness = 1.dp)
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        val trackWidthDp = maxWidth
        val totalContent = (scrollState.viewportSize + scrollState.maxValue).coerceAtLeast(1)
        val thumbFraction = (scrollState.viewportSize.toFloat() / totalContent.toFloat())
            .coerceIn(0.2f, 1f)
        val thumbWidthDp = trackWidthDp * thumbFraction
        val maxOffsetPx = with(density) { (trackWidthDp - thumbWidthDp).coerceAtLeast(0.dp).toPx() }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        val frac = if (scrollState.maxValue > 0) {
                            (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        translationX = maxOffsetPx * frac
                    }
                    .width(thumbWidthDp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(MinimalTextMuted)
            )
        }
    }
}

private fun estimateStudyCellWidthDp(text: String, isHeader: Boolean): Float {
    var width = 0f
    for (ch in text.trim()) {
        width += when {
            ch in '\uAC00'..'\uD7A3' || ch in '\u3130'..'\u318F' || ch in '\u1100'..'\u11FF' -> 13.8f
            ch in '\u0900'..'\u097F' -> 8.2f
            ch == '→' || ch == '←' || ch == '↔' || ch == '❌' || ch == '✅' -> 14.5f
            ch == ' ' -> 4.2f
            ch in 'A'..'Z' -> 9.0f
            else -> 7.6f
        }
    }
    if (isHeader) width *= 1.06f
    return width
}

private fun computeStudyTableColumnWidths(
    headers: List<String>,
    rows: List<List<String>>,
    colCount: Int,
    fontScale: Float
): List<Dp> {
    return List(colCount) { c ->
        var maxEst = estimateStudyCellWidthDp(headers.getOrNull(c).orEmpty(), isHeader = true)
        var hasHangul = false
        for (r in rows) {
            val cell = r.getOrNull(c).orEmpty()
            val est = estimateStudyCellWidthDp(cell, isHeader = false)
            if (est > maxEst) maxEst = est
            if (!hasHangul && cell.any { it in '\uAC00'..'\uD7A3' }) {
                hasHangul = true
            }
        }
        val minW = if (colCount == 2) 116f else 88f
        val maxW = if (colCount == 2) 260f else 220f
        val speakerPad = if (hasHangul) 20f else 0f
        val pad = 26f + speakerPad
        ((maxEst * fontScale) + pad).coerceIn(minW, maxW * fontScale).dp
    }
}
