package com.example.ui.components

import android.util.LruCache
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

private sealed class MdBlock {
    data class Heading(val level: Int, val text: AnnotatedString) : MdBlock()
    data class Paragraph(val text: AnnotatedString) : MdBlock()
    data class Bullet(val indent: Int, val text: AnnotatedString) : MdBlock()
    data class Numbered(val number: String, val text: AnnotatedString) : MdBlock()
    data class BlockquoteLine(val isBullet: Boolean, val text: AnnotatedString)
    data class Blockquote(val lines: List<BlockquoteLine>) : MdBlock()
    data class TableCell(
        val text: AnnotatedString,
        val rawPlain: String,
        val isShortSingleLine: Boolean,
        val speakable: String
    )
    data class Table(
        val headers: List<AnnotatedString>,
        val rawHeaders: List<String>,
        val rows: List<List<TableCell>>,
        val rawRows: List<List<String>>,
        val colCount: Int
    ) : MdBlock()
    data object Divider : MdBlock()
}

private data class MdParseCacheKey(
    val markdown: String,
    val baseColor: ULong,
    val codeBg: ULong,
    val codeColor: ULong
)

private val markdownParseCache = LruCache<MdParseCacheKey, List<MdBlock>>(128)

private val NUMBERED_REGEX = Regex("^(\\d+|[०-९]+)[.)]\\s+(.*)$")
private val TABLE_SEP_REGEX = Regex("^\\|?\\s*:?-+:?\\s*(\\|\\s*:?-+:?\\s*)+\\|?$")
private val HANGUL_EXTRACT_REGEX = Regex("[가-힣][가-힣0-9\\s.,?!'\"()~/·+\\-]*")

/**
 * Fast allocation-light check to decide whether a string likely contains Markdown formatting.
 */
fun looksLikeMarkdown(text: String): Boolean {
    if (text.isEmpty()) return false
    return text.contains("##") ||
        text.contains("**") ||
        text.contains('`') ||
        text.contains("|---|") ||
        text.startsWith("# ") ||
        text.startsWith("> ") ||
        text.startsWith("- ") ||
        text.contains("\n#") ||
        text.contains("\n> ") ||
        text.contains("\n- ") ||
        text.contains("\n|")
}

/**
 * Converts a Markdown grammar definition into a clean plain-text preview for compact list cards.
 */
fun stripMarkdownToPlainPreview(text: String, maxChars: Int = 180): String {
    if (text.isEmpty()) return ""
    if (!looksLikeMarkdown(text)) {
        return if (text.length <= maxChars) text else text.take(maxChars - 1).trimEnd() + "…"
    }

    val sb = StringBuilder(minOf(text.length, maxChars + 32))
    val lines = text.lineSequence()
    for (rawLine in lines) {
        val t = rawLine.trim()
        if (t.isEmpty() || t == "---" || t.startsWith("#") || t.startsWith("|")) continue
        var cleaned = t
        if (cleaned.startsWith(">")) cleaned = cleaned.removePrefix(">").trim()
        if (cleaned.startsWith("- ") || cleaned.startsWith("* ") || cleaned.startsWith("• ")) {
            cleaned = cleaned.drop(2).trim()
        }
        cleaned = cleaned
            .replace("**", "")
            .replace("`", "")
            .replace("*", "")
            .trim()
        if (cleaned.isEmpty()) continue
        if (sb.isNotEmpty()) sb.append(' ')
        sb.append(cleaned)
        if (sb.length >= maxChars) break
    }
    val result = sb.toString().trim()
    return when {
        result.isEmpty() -> text.replace("#", "").replace("**", "").replace("`", "").trim().take(maxChars)
        result.length <= maxChars -> result
        else -> result.take(maxChars - 1).trimEnd() + "…"
    }
}

@Composable
fun GrammarMarkdownView(
    markdown: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onSpeakKorean: ((String) -> Unit)? = null,
    speakKoreanBlocks: Boolean = false
) {
    val primaryColor = MaterialTheme.colorScheme.onSurface
    val codeBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
    val codeColor = MaterialTheme.colorScheme.onSurface

    // Pre-parse Markdown blocks AND inline AnnotatedStrings once per unique input/theme color,
    // backed by an LRU cache so scrolling cards in and out doesn't re-parse strings.
    val blocks = remember(markdown, primaryColor, codeBg, codeColor) {
        val cacheKey = MdParseCacheKey(markdown, primaryColor.value, codeBg.value, codeColor.value)
        markdownParseCache.get(cacheKey) ?: parseGrammarMarkdown(
            markdown = markdown,
            baseColor = primaryColor,
            codeBg = codeBg,
            codeColor = codeColor
        ).also { parsed ->
            markdownParseCache.put(cacheKey, parsed)
        }
    }

    val blockSpacing = if (compact) 5.dp else 8.dp
    val h1Size = if (compact) 15.5.sp else 19.sp
    val h2Size = if (compact) 14.sp else 16.5.sp
    val h3Size = if (compact) 13.sp else 14.5.sp
    val bodySize = if (compact) 13.sp else 15.sp
    val bodyLineHeight = if (compact) 19.sp else 24.sp
    val listSize = if (compact) 12.8.sp else 14.5.sp
    val listLineHeight = if (compact) 18.5.sp else 23.sp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(blockSpacing)
    ) {
        blocks.forEachIndexed { idx, block ->
            when (block) {
                is MdBlock.Heading -> {
                    val topSpace = when {
                        idx == 0 -> 0.dp
                        compact -> 4.dp
                        block.level <= 2 -> 10.dp
                        else -> 6.dp
                    }
                    if (topSpace > 0.dp) Spacer(modifier = Modifier.height(topSpace))

                    when (block.level) {
                        1 -> Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = block.text,
                                fontSize = h1Size,
                                fontWeight = FontWeight.Bold,
                                lineHeight = h1Size * 1.35f,
                                color = primaryColor
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                        2 -> Text(
                            text = block.text,
                            fontSize = h2Size,
                            fontWeight = FontWeight.Bold,
                            lineHeight = h2Size * 1.35f,
                            color = primaryColor
                        )
                        else -> Text(
                            text = block.text,
                            fontSize = h3Size,
                            fontWeight = FontWeight.Bold,
                            lineHeight = h3Size * 1.35f,
                            color = primaryColor.copy(alpha = 0.92f)
                        )
                    }
                }

                is MdBlock.Paragraph -> {
                    val speakable = if (speakKoreanBlocks && onSpeakKorean != null) {
                        extractSpeakableBlockKorean(block.text.text)
                    } else {
                        null
                    }
                    if (speakable != null && onSpeakKorean != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MinimalBorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSpeakKorean(speakable) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = block.text,
                                    fontSize = bodySize,
                                    lineHeight = bodyLineHeight,
                                    color = primaryColor.copy(alpha = 0.94f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 4.dp)
                                )
                                IconButton(
                                    onClick = { onSpeakKorean(speakable) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Speak Korean",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = block.text,
                            fontSize = bodySize,
                            lineHeight = bodyLineHeight,
                            color = primaryColor.copy(alpha = 0.92f)
                        )
                    }
                }

                is MdBlock.Bullet -> {
                    val speakable = if (speakKoreanBlocks && onSpeakKorean != null) {
                        extractSpeakableBlockKorean(block.text.text)
                    } else {
                        null
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = (block.indent * 12).dp)
                            .then(
                                if (speakable != null && onSpeakKorean != null) {
                                    Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onSpeakKorean(speakable) }
                                } else {
                                    Modifier
                                }
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (block.indent > 0) "◦" else "•",
                            fontSize = listSize,
                            fontWeight = FontWeight.Bold,
                            lineHeight = listLineHeight,
                            color = MinimalTextSecondary,
                            modifier = Modifier
                                .width(15.dp)
                                .align(Alignment.Top)
                                .padding(top = if (speakable != null) 11.dp else 0.dp)
                        )
                        Text(
                            text = block.text,
                            fontSize = listSize,
                            lineHeight = listLineHeight,
                            color = primaryColor.copy(alpha = 0.92f),
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = if (speakable != null) 8.dp else 0.dp)
                        )
                        if (speakable != null && onSpeakKorean != null) {
                            IconButton(
                                onClick = { onSpeakKorean(speakable) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Speak Korean",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                is MdBlock.Numbered -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${block.number}.",
                            fontSize = listSize,
                            fontWeight = FontWeight.Bold,
                            lineHeight = listLineHeight,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(22.dp)
                        )
                        Text(
                            text = block.text,
                            fontSize = listSize,
                            lineHeight = listLineHeight,
                            color = primaryColor.copy(alpha = 0.92f),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                is MdBlock.Blockquote -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(
                                    horizontal = if (compact) 10.dp else 12.dp,
                                    vertical = if (compact) 7.dp else 10.dp
                                ),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            block.lines.forEach { qLine ->
                                if (qLine.isBullet) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(
                                            text = "•",
                                            fontSize = if (compact) 12.5.sp else 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = if (compact) 18.sp else 22.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.width(13.dp)
                                        )
                                        Text(
                                            text = qLine.text,
                                            fontSize = if (compact) 12.5.sp else 14.sp,
                                            lineHeight = if (compact) 18.sp else 22.sp,
                                            color = primaryColor.copy(alpha = 0.9f),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = qLine.text,
                                        fontSize = if (compact) 12.5.sp else 14.sp,
                                        lineHeight = if (compact) 18.sp else 22.sp,
                                        color = primaryColor.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    }
                }

                is MdBlock.Table -> {
                    MarkdownTableBlock(
                        table = block,
                        compact = compact,
                        onSpeakKorean = onSpeakKorean
                    )
                }

                is MdBlock.Divider -> {
                    HorizontalDivider(
                        color = MinimalBorderSubtle,
                        thickness = 1.dp,
                        modifier = Modifier.padding(vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MarkdownTableBlock(
    table: MdBlock.Table,
    compact: Boolean,
    onSpeakKorean: ((String) -> Unit)?
) {
    val ext = LocalExtendedColors.current
    val primaryColor = MaterialTheme.colorScheme.onSurface
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    val colWidths = remember(table, fontScale, compact) {
        computeMarkdownColumnWidths(table.rawHeaders, table.rawRows, table.colCount, fontScale, compact)
    }
    val hScroll = rememberScrollState()
    val cellHPad = if (compact) 9.dp else 12.dp
    val cellVPad = if (compact) 7.dp else 9.dp
    val headerFontSize = if (compact) 11.5.sp else 12.5.sp
    val cellFontSize = if (compact) 12.sp else 13.sp
    val cellLineHeight = if (compact) 17.sp else 19.sp

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorderSubtle)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val totalMinWidth = colWidths.fold(0.dp) { acc, w -> acc + w } + (table.colCount - 1).dp
                val needsScroll = totalMinWidth > maxWidth

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (needsScroll) Modifier.horizontalScroll(hScroll) else Modifier)
                ) {
                    Column(
                        modifier = if (needsScroll) Modifier.width(totalMinWidth) else Modifier.fillMaxWidth()
                    ) {
                        // Header row
                        Row(
                            modifier = (if (needsScroll) Modifier.width(totalMinWidth) else Modifier.fillMaxWidth())
                                .height(IntrinsicSize.Min)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (c in 0 until table.colCount) {
                                val headerText = table.headers.getOrNull(c) ?: AnnotatedString("")
                                val cellModifier = if (needsScroll) {
                                    Modifier.width(colWidths[c])
                                } else {
                                    Modifier.weight(colWidths[c].value.coerceAtLeast(1f))
                                }
                                Box(
                                    modifier = cellModifier
                                        .padding(horizontal = cellHPad, vertical = cellVPad),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = headerText,
                                        fontSize = headerFontSize,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = headerFontSize * 1.4f,
                                        color = primaryColor,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (c < table.colCount - 1) {
                                    VerticalDivider(
                                        color = MinimalBorderSubtle,
                                        thickness = 1.dp,
                                        modifier = Modifier.fillMaxHeight()
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

                        // Data rows
                        table.rows.forEachIndexed { rIdx, row ->
                            val rowBg = if (rIdx % 2 == 1) {
                                ext.alternatingRow
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                            Row(
                                modifier = (if (needsScroll) Modifier.width(totalMinWidth) else Modifier.fillMaxWidth())
                                    .height(IntrinsicSize.Min)
                                    .background(rowBg),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (c in 0 until table.colCount) {
                                    val cell = row.getOrNull(c)
                                    val cellModifier = if (needsScroll) {
                                        Modifier.width(colWidths[c])
                                    } else {
                                        Modifier.weight(colWidths[c].value.coerceAtLeast(1f))
                                    }
                                    Box(
                                        modifier = cellModifier
                                            .fillMaxHeight()
                                            .then(
                                                if (cell != null && cell.speakable.isNotEmpty() && onSpeakKorean != null) {
                                                    Modifier.clickable { onSpeakKorean(cell.speakable) }
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .padding(horizontal = cellHPad, vertical = cellVPad),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Text(
                                            text = cell?.text ?: AnnotatedString(""),
                                            fontSize = cellFontSize,
                                            lineHeight = cellLineHeight,
                                            color = primaryColor.copy(alpha = 0.94f),
                                            softWrap = !(cell?.isShortSingleLine ?: false)
                                        )
                                    }
                                    if (c < table.colCount - 1) {
                                        VerticalDivider(
                                            color = MinimalBorderSubtle.copy(alpha = 0.7f),
                                            thickness = 1.dp,
                                            modifier = Modifier.fillMaxHeight()
                                        )
                                    }
                                }
                            }
                            if (rIdx < table.rows.lastIndex) {
                                HorizontalDivider(
                                    color = MinimalBorderSubtle.copy(alpha = 0.7f),
                                    thickness = 1.dp
                                )
                            }
                        }
                    }
                }
            }

            // Isolated GPU-translated scroll bar so horizontal drags trigger ZERO table recompositions
            HorizontalTableScrollBar(scrollState = hScroll)
        }
    }
}

@Composable
private fun HorizontalTableScrollBar(scrollState: ScrollState) {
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

private fun isShortSingleLineCell(raw: String, plain: String, maxColWidth: Float = 270f): Boolean =
    plain.length <= 24 &&
        !plain.contains(" — ") &&
        (estimateTextWidthDp(raw, isHeader = false, compact = false) + 34f) <= maxColWidth

private fun estimateTextWidthDp(raw: String, isHeader: Boolean = false, compact: Boolean = false): Float {
    val codeSpanCount = raw.count { it == '`' } / 2
    val plain = raw.replace("`", "").replace("**", "").replace("*", "").trim()
    val scale = if (compact) 0.92f else 1f
    var width = 0f
    for (ch in plain) {
        width += when {
            ch in '\uAC00'..'\uD7A3' || ch in '\u3130'..'\u318F' || ch in '\u1100'..'\u11FF' -> 13.8f
            ch in '\u0900'..'\u097F' -> 8.2f
            ch == '→' || ch == '←' || ch == '↔' || ch == '❌' || ch == '✅' -> 14.5f
            ch == ' ' -> 4.2f
            ch in 'A'..'Z' -> 9.0f
            else -> 7.6f
        }
    }
    if (isHeader) width *= 1.05f
    width += codeSpanCount * 8f
    return width * scale
}

private fun computeMarkdownColumnWidths(
    headers: List<String>,
    rows: List<List<String>>,
    colCount: Int,
    fontScale: Float = 1f,
    compact: Boolean = false
): List<Dp> {
    return List(colCount) { c ->
        var maxEst = estimateTextWidthDp(headers.getOrNull(c).orEmpty(), isHeader = true, compact = compact)
        for (r in rows) {
            val est = estimateTextWidthDp(r.getOrNull(c).orEmpty(), isHeader = false, compact = compact)
            if (est > maxEst) maxEst = est
        }
        val minW = if (colCount == 2) 128f else 104f
        val maxW = if (colCount == 2) 290f else 270f
        val pad = if (compact) 24f else 34f
        ((maxEst * fontScale) + pad).coerceIn(minW, maxW * fontScale).dp
    }
}

private fun extractKoreanPhrase(raw: String): String {
    val cleaned = raw.replace("**", "").replace("`", "").replace("*", "").trim()
    val match = HANGUL_EXTRACT_REGEX.find(cleaned) ?: return ""
    return match.value.trim().takeIf { it.any { ch -> ch in '\uAC00'..'\uD7A3' } }.orEmpty()
}

private val LEADING_ITEM_NUM_REGEX = Regex("^[०-९0-9]+[.)]\\s*")

private fun extractSpeakableBlockKorean(plainText: String): String? {
    val firstLine = plainText.lineSequence().firstOrNull()?.trim().orEmpty()
    if (firstLine.isEmpty() || firstLine.contains("______")) return null
    val body = LEADING_ITEM_NUM_REGEX.replaceFirst(firstLine, "").trim()
    if (body.isEmpty()) return null
    val firstChar = body.first()
    val isHangulLead = firstChar in '\uAC00'..'\uD7A3' || firstChar in '\u3130'..'\u318F'
    if (isHangulLead) {
        val candidate = if (body.contains(" → ")) body.substringAfter(" → ").trim() else body
        return extractKoreanPhrase(candidate).takeIf { it.isNotEmpty() }
    }
    if (body.contains(" = ")) {
        val rhs = body.substringAfter(" = ").trim()
        val rhsFirst = rhs.firstOrNull()
        if (rhsFirst != null && (rhsFirst in '\uAC00'..'\uD7A3' || rhsFirst in '\u3130'..'\u318F')) {
            return extractKoreanPhrase(rhs).takeIf { it.isNotEmpty() }
        }
    }
    return null
}

private fun parseGrammarMarkdown(
    markdown: String,
    baseColor: Color,
    codeBg: Color,
    codeColor: Color
): List<MdBlock> {
    val lines = markdown.replace("\r\n", "\n").split("\n")
    val blocks = ArrayList<MdBlock>(lines.size.coerceAtLeast(4))
    var i = 0

    while (i < lines.size) {
        val raw = lines[i]
        val trimmed = raw.trim()

        if (trimmed.isEmpty()) {
            i++
            continue
        }

        if (trimmed == "---" || trimmed == "***" || trimmed == "___") {
            blocks += MdBlock.Divider
            i++
            continue
        }

        if (trimmed.startsWith("#")) {
            val level = trimmed.takeWhile { it == '#' }.length.coerceIn(1, 3)
            val text = trimmed.drop(level).trim()
            if (text.isNotEmpty()) {
                blocks += MdBlock.Heading(level, renderInlineMarkdown(text, baseColor, codeBg, codeColor))
            }
            i++
            continue
        }

        if (trimmed.contains("|") && i + 1 < lines.size && TABLE_SEP_REGEX.matches(lines[i + 1].trim())) {
            val rawHeaders = splitTableRow(trimmed)
            val headers = rawHeaders.map { renderInlineMarkdown(it, baseColor, codeBg, codeColor) }
            i += 2
            val rawRows = mutableListOf<List<String>>()
            val tableRows = mutableListOf<List<MdBlock.TableCell>>()
            val headerColCount = rawHeaders.size.coerceAtLeast(1)
            val estMaxColW = if (headerColCount == 2) 290f else 270f
            while (i < lines.size && lines[i].trim().contains("|") && lines[i].trim().isNotEmpty()) {
                val rRaw = splitTableRow(lines[i].trim())
                rawRows += rRaw
                tableRows += rRaw.map { cellStr ->
                    val plain = cellStr.replace("`", "").replace("**", "").replace("*", "").trim()
                    MdBlock.TableCell(
                        text = renderInlineMarkdown(cellStr, baseColor, codeBg, codeColor),
                        rawPlain = plain,
                        isShortSingleLine = isShortSingleLineCell(cellStr, plain, estMaxColW),
                        speakable = extractKoreanPhrase(cellStr)
                    )
                }
                i++
            }
            val colCount = maxOf(rawHeaders.size, rawRows.maxOfOrNull { it.size } ?: 0).coerceAtLeast(1)
            blocks += MdBlock.Table(
                headers = headers,
                rawHeaders = rawHeaders,
                rows = tableRows,
                rawRows = rawRows,
                colCount = colCount
            )
            continue
        }

        if (trimmed.startsWith(">")) {
            val quoteLines = mutableListOf<MdBlock.BlockquoteLine>()
            while (i < lines.size && lines[i].trim().startsWith(">")) {
                val qText = lines[i].trim().removePrefix(">").trim()
                if (qText.isNotEmpty()) {
                    val isBullet = qText.startsWith("- ") || qText.startsWith("* ")
                    val inner = if (isBullet) qText.drop(2).trim() else qText
                    quoteLines += MdBlock.BlockquoteLine(
                        isBullet = isBullet,
                        text = renderInlineMarkdown(inner, baseColor, codeBg, codeColor)
                    )
                }
                i++
            }
            if (quoteLines.isNotEmpty()) {
                blocks += MdBlock.Blockquote(quoteLines)
            }
            continue
        }

        val leadingSpaces = raw.takeWhile { it == ' ' || it == '\t' }.length
        if (trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("• ")) {
            val indent = if (leadingSpaces >= 2) 1 else 0
            val text = trimmed.drop(2).trim()
            if (text.isNotEmpty()) {
                blocks += MdBlock.Bullet(indent, renderInlineMarkdown(text, baseColor, codeBg, codeColor))
            }
            i++
            continue
        }

        val numMatch = NUMBERED_REGEX.matchEntire(trimmed)
        if (numMatch != null) {
            blocks += MdBlock.Numbered(
                numMatch.groupValues[1],
                renderInlineMarkdown(numMatch.groupValues[2].trim(), baseColor, codeBg, codeColor)
            )
            i++
            continue
        }

        val paraParts = mutableListOf<String>()
        while (i < lines.size) {
            val cur = lines[i].trim()
            if (cur.isEmpty() ||
                cur.startsWith("#") ||
                cur.startsWith(">") ||
                cur.startsWith("- ") ||
                cur.startsWith("* ") ||
                cur.startsWith("• ") ||
                cur == "---" ||
                NUMBERED_REGEX.matches(cur) ||
                (cur.contains("|") && i + 1 < lines.size && TABLE_SEP_REGEX.matches(lines[i + 1].trim()))
            ) {
                break
            }
            paraParts += cur
            i++
        }
        if (paraParts.isNotEmpty()) {
            blocks += MdBlock.Paragraph(
                renderInlineMarkdown(paraParts.joinToString("\n"), baseColor, codeBg, codeColor)
            )
        }
    }

    return blocks
}

private fun splitTableRow(line: String): List<String> {
    var s = line.trim()
    if (s.startsWith("|")) s = s.substring(1)
    if (s.endsWith("|")) s = s.substring(0, s.length - 1)
    return s.split("|").map { it.trim() }
}

private fun renderInlineMarkdown(
    text: String,
    baseColor: Color,
    codeBg: Color,
    codeColor: Color
): AnnotatedString {
    if (!text.contains('*') && !text.contains('`')) {
        return AnnotatedString(text)
    }
    return buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            when {
                text.startsWith("**", i) -> {
                    val end = text.indexOf("**", i + 2)
                    if (end > i + 2) {
                        val content = text.substring(i + 2, end)
                        val startIdx = length
                        append(renderInlineMarkdown(content, baseColor, codeBg, codeColor))
                        addStyle(SpanStyle(fontWeight = FontWeight.Bold, color = baseColor), startIdx, length)
                        i = end + 2
                    } else {
                        append(text[i])
                        i++
                    }
                }
                text[i] == '`' -> {
                    val end = text.indexOf('`', i + 1)
                    if (end > i + 1) {
                        val content = text.substring(i + 1, end)
                        val startIdx = length
                        val safeContent = if (content.length <= 14) {
                            content.replace(" ", "\u00A0")
                        } else {
                            content
                        }
                        append("\u202F$safeContent\u202F")
                        addStyle(
                            SpanStyle(
                                fontWeight = FontWeight.SemiBold,
                                background = codeBg,
                                color = codeColor
                            ),
                            startIdx,
                            length
                        )
                        i = end + 1
                    } else {
                        append(text[i])
                        i++
                    }
                }
                text[i] == '*' && !text.startsWith("* ", i) -> {
                    val end = text.indexOf('*', i + 1)
                    if (end > i + 1) {
                        val content = text.substring(i + 1, end)
                        val startIdx = length
                        append(content)
                        addStyle(SpanStyle(fontStyle = FontStyle.Italic), startIdx, length)
                        i = end + 1
                    } else {
                        append(text[i])
                        i++
                    }
                }
                else -> {
                    append(text[i])
                    i++
                }
            }
        }
    }
}
