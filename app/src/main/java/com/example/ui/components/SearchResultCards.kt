package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BasicMeaningSearchHit
import com.example.data.BatchimSearchHit
import com.example.data.BookPdfSearchHit
import com.example.data.BookWordSearchHit
import com.example.data.CounterSearchHit
import com.example.data.HangulSearchHit
import com.example.data.IrregularSearchHit
import com.example.data.PhraseSearchHit
import com.example.data.UniversalSavedItem
import com.example.model.AntonymPair
import com.example.model.EverydayWord
import com.example.model.ExtendedVerb
import com.example.model.GrammarItem
import com.example.model.HomonymGroup
import com.example.model.MultiMeaningWord
import com.example.model.SynonymGroup
import com.example.model.VocabularyWord
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

val SearchYellowHighlight: Color
    @Composable
    @androidx.compose.runtime.ReadOnlyComposable
    get() = LocalExtendedColors.current.highlightBg

@Composable
fun SearchSectionHeader(
    title: String,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "$count",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MinimalTextMuted
        )
    }
}

@Composable
fun SearchFilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
fun CleanResultCard(
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val clickMod = if (onLongClick != null) {
        Modifier.quickSaveClickable(onClick = onClick, onLongClick = onLongClick)
    } else {
        Modifier.clickable(onClick = onClick)
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .then(clickMod)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 11.dp, bottom = 12.dp)
        ) {
            content()
        }
    }
}

@Composable
fun MatchedSnippetLine(
    snippet: String,
    query: String,
    maxLines: Int = 3
) {
    Spacer(modifier = Modifier.height(3.dp))
    HighlightedText(
        text = snippet,
        query = query,
        style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 12.sp,
            lineHeight = 17.sp
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        highlightColor = SearchYellowHighlight,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun SearchWordCard(
    word: VocabularyWord,
    query: String,
    categoryName: String,
    matchSnippet: String? = null,
    onSpeak: (String) -> Unit,
    onToggleBookmark: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    CleanResultCard(
        onClick = {
            onSpeak(word.koreanRaw)
            isExpanded = !isExpanded
        },
        onLongClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onToggleBookmark()
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = word.koreanRaw,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(modifier = Modifier.height(3.dp))
                HighlightedText(
                    text = "नेपाली: ${word.nepaliMeaning}",
                    query = query,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(modifier = Modifier.height(2.dp))
                HighlightedText(
                    text = "English: ${word.englishMeaning}",
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight
                )
                if (!matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = matchSnippet, query = query)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onSpeak(word.koreanRaw) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Listen to Korean word",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (word.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Save word",
                        tint = if (word.isBookmarked) MaterialTheme.colorScheme.primary else MinimalTextSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                if (word.notes.isNotEmpty() || word.romanization.isNotEmpty()) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = MinimalTextMuted,
                        modifier = Modifier.padding(end = 10.dp).size(18.dp)
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = isExpanded && (word.notes.isNotEmpty() || word.romanization.isNotEmpty()),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.padding(top = 8.dp, end = 10.dp)) {
                if (word.romanization.isNotEmpty()) {
                    HighlightedText(
                        text = "Romanization: ${word.romanization}",
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = MinimalTextSecondary,
                        highlightColor = SearchYellowHighlight
                    )
                }
                if (word.notes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    HighlightedText(
                        text = "Note: ${word.notes}",
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = MinimalTextSecondary,
                        highlightColor = SearchYellowHighlight
                    )
                }
            }
        }
    }
}

@Composable
fun SearchEverydayWordCard(
    word: EverydayWord,
    query: String,
    onSpeak: (String) -> Unit
) {
    val onQuickSave = rememberQuickSaveHandler()
    CleanResultCard(
        onClick = { onSpeak(word.korean) },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "everyday:${word.id}",
                    sourceLabel = "Everyday Word",
                    primaryKo = word.korean,
                    meaningEn = word.english,
                    meaningNe = word.nepali
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = word.korean,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(modifier = Modifier.height(3.dp))
                HighlightedText(
                    text = "नेपाली: ${word.nepali}",
                    query = query,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(modifier = Modifier.height(2.dp))
                HighlightedText(
                    text = "English: ${word.english}",
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight
                )
            }
            IconButton(
                onClick = { onSpeak(word.korean) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Listen",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
fun SearchBookWordCard(
    hit: BookWordSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpenChapter: (Int) -> Unit
) {
    val word = hit.word
    val onQuickSave = rememberQuickSaveHandler()

    CleanResultCard(
        onClick = {
            if (hit.chapterNumber != null) onOpenChapter(hit.chapterNumber) else onSpeak(word.korean)
        },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "bookword:${word.korean.trim()}",
                    sourceLabel = hit.chapterTitle,
                    primaryKo = word.korean,
                    meaningEn = word.english,
                    meaningNe = word.nepali
                )
            )
        },
        modifier = Modifier.testTag("search_book_word_card_${word.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = word.korean,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(modifier = Modifier.height(3.dp))
                HighlightedText(
                    text = "नेपाली: ${word.nepali}",
                    query = query,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(modifier = Modifier.height(2.dp))
                HighlightedText(
                    text = "English: ${word.english}",
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight
                )
                if (!hit.matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = hit.matchSnippet, query = query)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onSpeak(word.korean) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Listen",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(19.dp)
                    )
                }
                if (hit.chapterNumber != null) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open Chapter",
                        tint = MinimalTextMuted,
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SearchBookPdfCard(
    hit: BookPdfSearchHit,
    query: String,
    onOpenPdf: (Int) -> Unit,
    onOpenChapterMeanings: (Int) -> Unit
) {
    val ch = hit.chapter
    val extended = LocalExtendedColors.current
    val onQuickSave = rememberQuickSaveHandler()

    CleanResultCard(
        onClick = {
            if (hit.isDownloaded) onOpenPdf(ch.chapterNumber) else onOpenChapterMeanings(ch.chapterNumber)
        },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "bookpdf:${ch.chapterNumber}",
                    sourceLabel = "Book Ch.${ch.chapterNumber}",
                    primaryKo = ch.koreanTitle,
                    meaningEn = ch.englishTitle,
                    meaningNe = ch.nepaliTitle,
                    extraNote = hit.snippet
                )
            )
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = "${ch.chapterNumber}. ${ch.koreanTitle} (${ch.englishTitle})",
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(modifier = Modifier.height(4.dp))
                HighlightedText(
                    text = hit.snippet,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 4
                )
            }
            Icon(
                imageVector = Icons.Rounded.PictureAsPdf,
                contentDescription = "Open PDF",
                tint = if (hit.isDownloaded) extended.downloadedGreen else MinimalTextMuted,
                modifier = Modifier.padding(start = 8.dp).size(19.dp)
            )
        }
    }
}

@Composable
fun SearchPhraseCard(
    hit: PhraseSearchHit,
    query: String,
    onSpeak: (String) -> Unit
) {
    val phrase = hit.phrase
    val onQuickSave = rememberQuickSaveHandler()
    CleanResultCard(
        onClick = { onSpeak(phrase.korean) },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "phrase:${hit.categoryFilename}:${phrase.id}",
                    sourceLabel = hit.categoryTitle,
                    primaryKo = phrase.korean,
                    meaningEn = phrase.english
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = phrase.korean,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(modifier = Modifier.height(3.dp))
                HighlightedText(
                    text = phrase.english,
                    query = query,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight
                )
                if (!hit.matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = hit.matchSnippet, query = query)
                }
            }
            IconButton(
                onClick = { onSpeak(phrase.korean) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Listen",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
fun SearchIrregularCard(
    hit: IrregularSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpenDetail: (String) -> Unit
) {
    val cat = hit.category
    val speakTarget = hit.verb?.base ?: hit.exception?.base ?: cat.koreanTitle
    val onQuickSave = rememberQuickSaveHandler()

    CleanResultCard(
        onClick = { onOpenDetail(cat.id) },
        onLongClick = {
            val ko = hit.verb?.let { "${it.base} → ${it.informal}" }
                ?: hit.exception?.let { "${it.base} → ${it.informal}" }
                ?: cat.koreanTitle
            val enOrNe = hit.verb?.meaning ?: hit.exception?.meaning ?: cat.fullRuleNepali
            onQuickSave(
                UniversalSavedItem(
                    id = "irregular:${cat.id}:${hit.verb?.base ?: hit.exception?.base ?: "rule"}",
                    sourceLabel = "Irregular Verb",
                    primaryKo = ko,
                    meaningEn = "",
                    meaningNe = enOrNe,
                    speakText = speakTarget
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                when {
                    hit.verb != null -> {
                        val v = hit.verb
                        HighlightedText(
                            text = "${v.base} ➔ 해요: ${v.informal} / ㅂ니다: ${v.formal}",
                            query = query,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            highlightColor = SearchYellowHighlight
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        HighlightedText(
                            text = "अर्थ: ${v.meaning} • कारण: ${v.cause} • भूतकाल: ${v.past} • भविष्य: ${v.future}",
                            query = query,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            highlightColor = SearchYellowHighlight
                        )
                    }
                    hit.exception != null -> {
                        val ex = hit.exception
                        HighlightedText(
                            text = "Exception: ${ex.base} ➔ ${ex.informal}",
                            query = query,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            highlightColor = SearchYellowHighlight
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        HighlightedText(
                            text = "अर्थ: ${ex.meaning} • ${ex.note}",
                            query = query,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            highlightColor = SearchYellowHighlight
                        )
                    }
                    else -> {
                        HighlightedText(
                            text = "${cat.koreanTitle} • ${cat.shortExample}",
                            query = query,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            highlightColor = SearchYellowHighlight
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        HighlightedText(
                            text = hit.ruleNoteMatch?.takeIf { it.isNotBlank() } ?: cat.fullRuleNepali,
                            query = query,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                            color = MinimalTextSecondary,
                            highlightColor = SearchYellowHighlight,
                            maxLines = 3
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onSpeak(speakTarget) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Listen",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Open Irregular Rule",
                    tint = MinimalTextMuted,
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(16.dp)
                )
            }
        }
    }
}

@Composable
fun SearchCounterCard(
    hit: CounterSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpenCounters: () -> Unit
) {
    val onQuickSave = rememberQuickSaveHandler()
    CleanResultCard(
        onClick = onOpenCounters,
        onLongClick = {
            val ko = hit.item?.unit ?: hit.quickMapPair?.first ?: "Counter"
            val en = hit.item?.title ?: hit.quickMapPair?.second ?: ""
            val note = hit.item?.ruleDescription ?: ""
            onQuickSave(
                UniversalSavedItem(
                    id = "counter:$ko",
                    sourceLabel = "Counter",
                    primaryKo = ko,
                    meaningEn = en,
                    extraNote = note
                )
            )
        }
    ) {
        if (hit.item != null) {
            val c = hit.item
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    HighlightedText(
                        text = "${c.unit} — ${c.title}",
                        query = query,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        highlightColor = SearchYellowHighlight
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    HighlightedText(
                        text = c.ruleDescription,
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        highlightColor = SearchYellowHighlight
                    )
                    if (c.forms.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        HighlightedText(
                            text = c.forms.take(3).joinToString(" • "),
                            query = query,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = MinimalTextSecondary,
                            highlightColor = SearchYellowHighlight
                        )
                    }
                    if (!hit.matchSnippet.isNullOrBlank()) {
                        MatchedSnippetLine(snippet = hit.matchSnippet, query = query)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onSpeak(c.unit) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Listen",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open Counters",
                        tint = MinimalTextMuted,
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .size(16.dp)
                    )
                }
            }
        } else if (hit.quickMapPair != null) {
            val pair = hit.quickMapPair
            HighlightedText(
                text = "${pair.first} ➔ ${pair.second}",
                query = query,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                highlightColor = SearchYellowHighlight,
                modifier = Modifier.padding(end = 10.dp)
            )
        }
    }
}

@Composable
fun SearchBatchimCard(
    hit: BatchimSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpenRule: (String) -> Unit
) {
    val word = hit.word
    val onQuickSave = rememberQuickSaveHandler()

    CleanResultCard(
        onClick = { onOpenRule(hit.rule.id) },
        onLongClick = {
            val ko = word?.let { "${it.korean} [${it.pronounced}]" } ?: hit.rule.title
            val en = word?.english ?: hit.rule.summary
            val ne = word?.nepali ?: ""
            onQuickSave(
                UniversalSavedItem(
                    id = "batchim:${hit.rule.id}:${word?.korean ?: "rule"}",
                    sourceLabel = "Batchim Rule",
                    primaryKo = ko,
                    meaningEn = en,
                    meaningNe = ne,
                    speakText = word?.korean ?: hit.rule.title
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (word != null) {
                    val heading = if (word.pronounced.isNotBlank()) {
                        "${word.korean} → [${word.pronounced}]"
                    } else {
                        word.korean
                    }
                    HighlightedText(
                        text = heading,
                        query = query,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        highlightColor = SearchYellowHighlight
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    HighlightedText(
                        text = "नेपाली: ${word.nepali} • English: ${word.english}",
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = MinimalTextSecondary,
                        highlightColor = SearchYellowHighlight
                    )
                    if (!hit.matchSnippet.isNullOrBlank()) {
                        MatchedSnippetLine(snippet = hit.matchSnippet, query = query)
                    }
                } else {
                    val heading = if (hit.rule.koreanBadge.isNotBlank()) {
                        "${hit.rule.title} (${hit.rule.koreanBadge})"
                    } else {
                        hit.rule.title
                    }
                    HighlightedText(
                        text = heading,
                        query = query,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        highlightColor = SearchYellowHighlight
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    HighlightedText(
                        text = hit.ruleSnippet ?: hit.rule.summary,
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = MinimalTextSecondary,
                        highlightColor = SearchYellowHighlight
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (word != null) {
                    IconButton(
                        onClick = { onSpeak(word.korean) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Listen",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Open Batchim Rule",
                    tint = MinimalTextMuted,
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(16.dp)
                )
            }
        }
    }
}

@Composable
fun SearchGrammarCard(
    item: GrammarItem,
    query: String,
    matchSnippet: String? = null,
    onSpeak: (String) -> Unit,
    onNavigateToDetail: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    CleanResultCard(
        onClick = onNavigateToDetail,
        onLongClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onToggleBookmark()
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = item.koreanWord,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.5.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(modifier = Modifier.height(3.dp))
                HighlightedText(
                    text = item.primaryNepaliMeaning,
                    query = query,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    highlightColor = SearchYellowHighlight
                )
                if (item.primaryEnglishMeaning.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    HighlightedText(
                        text = item.primaryEnglishMeaning,
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = MinimalTextSecondary,
                        highlightColor = SearchYellowHighlight
                    )
                }
                if (!matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = matchSnippet, query = query)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onSpeak(item.koreanWord) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Listen",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (item.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (item.isBookmarked) MaterialTheme.colorScheme.primary else MinimalTextSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = { isExpanded = !isExpanded },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = MinimalTextMuted,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Open Detail",
                    tint = MinimalTextMuted,
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(16.dp)
                )
            }
        }
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp, end = 10.dp)) {
                if (item.explanation.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Explanation", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MinimalTextSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            if (looksLikeMarkdown(item.explanation)) {
                                GrammarMarkdownView(
                                    markdown = item.explanation,
                                    compact = true,
                                    onSpeakKorean = onSpeak
                                )
                            } else {
                                HighlightedText(
                                    text = item.explanation,
                                    query = query,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    highlightColor = SearchYellowHighlight
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (item.examples.isNotEmpty()) {
                    Text("Examples", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MinimalTextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        item.examples.forEach { ex ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 2.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        HighlightedText(
                                            text = ex.korean,
                                            query = query,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            highlightColor = SearchYellowHighlight
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        HighlightedText(
                                            text = ex.nepali,
                                            query = query,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                            color = MinimalTextSecondary,
                                            highlightColor = SearchYellowHighlight
                                        )
                                    }
                                    IconButton(
                                        onClick = { onSpeak(ex.korean) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Listen to example",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchAntonymCard(pair: AntonymPair, query: String, onSpeak: (String) -> Unit) {
    val onQuickSave = rememberQuickSaveHandler()
    CleanResultCard(
        onClick = { onSpeak("${pair.firstWord}, ${pair.secondWord}") },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "antonym:${pair.id}",
                    sourceLabel = "Antonym",
                    primaryKo = "${pair.firstWord} ↔ ${pair.secondWord}",
                    meaningEn = "${pair.firstEnglish} ↔ ${pair.secondEnglish}",
                    meaningNe = "${pair.firstNepali} ↔ ${pair.secondNepali}",
                    speakText = "${pair.firstWord}, ${pair.secondWord}"
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = "${pair.firstWord}  ↔  ${pair.secondWord}",
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(Modifier.height(3.dp))
                HighlightedText(
                    text = "${pair.firstNepali} (${pair.firstEnglish}) ↔ ${pair.secondNepali} (${pair.secondEnglish})",
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight
                )
            }
            IconButton(
                onClick = { onSpeak("${pair.firstWord}, ${pair.secondWord}") },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
fun SearchSynonymCard(group: SynonymGroup, query: String, onSpeak: (String) -> Unit) {
    val joined = group.synonyms.joinToString(" • ")
    val onQuickSave = rememberQuickSaveHandler()
    CleanResultCard(
        onClick = { onSpeak(group.synonyms.firstOrNull().orEmpty()) },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "synonym:${group.id}",
                    sourceLabel = "Synonym",
                    primaryKo = joined,
                    meaningEn = group.english,
                    meaningNe = group.nepali,
                    speakText = group.synonyms.firstOrNull().orEmpty()
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = joined,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(Modifier.height(3.dp))
                HighlightedText(
                    text = "नेपाली: ${group.nepali} • English: ${group.english}",
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight
                )
            }
            IconButton(
                onClick = { onSpeak(group.synonyms.joinToString(", ")) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
fun SearchHomonymCard(group: HomonymGroup, query: String, onSpeak: (String) -> Unit) {
    val onQuickSave = rememberQuickSaveHandler()
    CleanResultCard(
        onClick = { onSpeak(group.words.firstOrNull() ?: group.word) },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "homonym:${group.word}",
                    sourceLabel = "Homonym",
                    primaryKo = group.word,
                    meaningEn = group.meanings.joinToString(" · ") { "${it.korean}: ${it.english}" },
                    meaningNe = group.meanings.joinToString(" · ") { "${it.korean}: ${it.nepali}" },
                    speakText = group.words.firstOrNull() ?: group.word
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = group.word,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(Modifier.height(4.dp))
                group.meanings.forEach { m ->
                    HighlightedText(
                        text = "• ${m.korean}: ${m.nepali} (${m.english})",
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = MinimalTextSecondary,
                        highlightColor = SearchYellowHighlight
                    )
                }
            }
            IconButton(
                onClick = { onSpeak(group.words.firstOrNull() ?: group.word) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
fun SearchMultiMeaningCard(item: MultiMeaningWord, query: String, onSpeak: (String) -> Unit) {
    val onQuickSave = rememberQuickSaveHandler()
    CleanResultCard(
        onClick = { onSpeak(item.word) },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "multi:${item.word}",
                    sourceLabel = "Multi-Meaning",
                    primaryKo = item.word,
                    meaningEn = item.meanings.joinToString(" · ") { it.english },
                    meaningNe = item.meanings.joinToString(" · ") { it.nepali }
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = item.word,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(Modifier.height(4.dp))
                item.meanings.forEachIndexed { idx, m ->
                    HighlightedText(
                        text = "${idx + 1}. ${m.nepali} (${m.english})",
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = MinimalTextSecondary,
                        highlightColor = SearchYellowHighlight
                    )
                }
            }
            IconButton(
                onClick = { onSpeak(item.word) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
fun SearchExtendedVerbCard(
    verb: ExtendedVerb,
    query: String,
    matchSnippet: String? = null,
    onSpeak: (String) -> Unit
) {
    val onQuickSave = rememberQuickSaveHandler()
    CleanResultCard(
        onClick = { onSpeak(verb.korean) },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "verb:${verb.korean}:${verb.english}",
                    sourceLabel = "Verb / Adj",
                    primaryKo = verb.korean,
                    meaningEn = verb.english,
                    meaningNe = verb.nepali
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = verb.korean,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(Modifier.height(3.dp))
                HighlightedText(
                    text = "नेपाली: ${verb.nepali} • English: ${verb.english}",
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight
                )
                if (!matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = matchSnippet, query = query)
                }
            }
            IconButton(
                onClick = { onSpeak(verb.korean) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(19.dp))
            }
        }
    }
}

@Composable
fun SearchBasicMeaningCard(
    hit: BasicMeaningSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpenDetail: (String) -> Unit
) {
    val e = hit.entry
    val onQuickSave = rememberQuickSaveHandler()
    CleanResultCard(
        onClick = { onOpenDetail(e.categoryId) },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "basic:${e.categoryId}:${e.korean}",
                    sourceLabel = "Basic Meaning",
                    primaryKo = e.korean,
                    meaningEn = e.english,
                    meaningNe = e.nepali
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = e.korean,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(Modifier.height(3.dp))
                HighlightedText(
                    text = "${e.nepali} • ${e.english}",
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight
                )
                if (!hit.matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = hit.matchSnippet, query = query)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onSpeak(e.korean) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(19.dp))
                }
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Open Section",
                    tint = MinimalTextMuted,
                    modifier = Modifier.padding(end = 10.dp).size(16.dp)
                )
            }
        }
    }
}

@Composable
fun SearchHangulCard(hit: HangulSearchHit, query: String, onSpeak: (String) -> Unit) {
    val speakText = hit.consonant?.pronunciationSyllable
        ?: hit.vowel?.char
        ?: hit.combination?.syllable
        ?: ""
    val onQuickSave = rememberQuickSaveHandler()

    CleanResultCard(
        onClick = { if (speakText.isNotEmpty()) onSpeak(speakText) },
        onLongClick = {
            val ko = hit.consonant?.char ?: hit.vowel?.char ?: hit.combination?.syllable ?: return@CleanResultCard
            val en = hit.consonant?.soundEnglish ?: hit.vowel?.soundEnglish ?: hit.combination?.englishPronunciation ?: ""
            val ne = hit.consonant?.soundNepali ?: hit.vowel?.soundNepali ?: hit.combination?.nepaliPronunciation ?: ""
            onQuickSave(
                UniversalSavedItem(
                    id = "hangul:$ko",
                    sourceLabel = "Hangul",
                    primaryKo = ko,
                    meaningEn = en,
                    meaningNe = ne,
                    speakText = speakText.ifBlank { ko }
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                when {
                    hit.consonant != null -> {
                        val c = hit.consonant
                        HighlightedText(
                            text = "${c.char}  (${c.soundNepali} / ${c.soundEnglish})",
                            query = query,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            highlightColor = SearchYellowHighlight
                        )
                    }
                    hit.vowel != null -> {
                        val v = hit.vowel
                        HighlightedText(
                            text = "${v.char}  (${v.soundNepali} / ${v.soundEnglish}) — ${v.formation}",
                            query = query,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            highlightColor = SearchYellowHighlight
                        )
                    }
                    hit.combination != null -> {
                        val combo = hit.combination
                        HighlightedText(
                            text = "${combo.syllable}  (${combo.nepaliPronunciation} / ${combo.englishPronunciation}) [${combo.formation}]",
                            query = query,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            highlightColor = SearchYellowHighlight
                        )
                    }
                }
            }
            IconButton(
                onClick = { if (speakText.isNotEmpty()) onSpeak(speakText) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(19.dp))
            }
        }
    }
}
