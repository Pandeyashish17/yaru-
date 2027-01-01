package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
import com.example.data.ConversationSearchHit
import com.example.data.CultureInfoSearchHit
import com.example.data.HangulSearchHit
import com.example.data.IrregularSearchHit
import com.example.data.PhraseSearchHit
import com.example.data.SentenceLibrarySearchHit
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
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp,
            color = MinimalTextMuted,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "$count",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = MinimalTextMuted
        )
    }
    HorizontalDivider(
        color = MinimalBorderSubtle.copy(alpha = 0.65f),
        thickness = 0.75.dp,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
fun SearchFilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val appHaptics = rememberAppHaptics()
    val pillInteraction = remember { MutableInteractionSource() }
    val bgColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = AppSprings.colorDetent(reduceMotion),
        label = "search_pill_bg"
    )
    val borderColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle,
        animationSpec = AppSprings.colorDetent(reduceMotion),
        label = "search_pill_border"
    )
    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(
            width = 1.dp,
            color = borderColor
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .pressScale(pillInteraction, pressedScale = 0.94f)
            .clip(RoundedCornerShape(50))
            .clickable(
                interactionSource = pillInteraction,
                indication = LocalIndication.current
            ) {
                appHaptics.tap()
                onClick()
            }
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

/**
 * Minimal, flat, hairline-divided row container for zero-clutter compact search results.
 */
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
        val rowInteraction = remember { MutableInteractionSource() }
        Modifier
            .pressScale(rowInteraction, pressedScale = 0.985f)
            .clickable(
                interactionSource = rowInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(clickMod)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 9.dp, bottom = 9.dp)
        ) {
            content()
        }
        HorizontalDivider(
            color = MinimalBorderSubtle.copy(alpha = 0.45f),
            thickness = 0.5.dp,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp)
        )
    }
}

@Composable
fun MatchedSnippetLine(
    snippet: String,
    query: String,
    maxLines: Int = 2
) {
    Spacer(modifier = Modifier.height(2.dp))
    HighlightedText(
        text = snippet,
        query = query,
        style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 11.5.sp,
            lineHeight = 16.sp
        ),
        color = MinimalTextMuted,
        highlightColor = SearchYellowHighlight,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
internal fun CompactSpeakButton(
    onClick: () -> Unit,
    contentDescription: String = "Listen"
) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = contentDescription,
            tint = MinimalTextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
internal fun CompactChevron(contentDescription: String = "Open") {
    Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = contentDescription,
        tint = MinimalTextMuted.copy(alpha = 0.7f),
        modifier = Modifier
            .padding(end = 10.dp, start = 4.dp)
            .size(18.dp)
    )
}

private fun joinMeanings(a: String, b: String): String = when {
    a.isNotBlank() && b.isNotBlank() -> "$a · $b"
    a.isNotBlank() -> a
    else -> b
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
    val haptic = LocalHapticFeedback.current
    val meaning = remember(word.nepaliMeaning, word.englishMeaning) {
        joinMeanings(word.nepaliMeaning, word.englishMeaning)
    }

    CleanResultCard(
        onClick = { onSpeak(word.koreanRaw) },
        onLongClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onToggleBookmark()
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = word.koreanRaw,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 20.sp
                    ),
                    color = if (word.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (meaning.isNotBlank()) {
                    Spacer(modifier = Modifier.height(1.dp))
                    HighlightedText(
                        text = meaning,
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 17.sp),
                        color = MinimalTextSecondary,
                        highlightColor = SearchYellowHighlight,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = matchSnippet, query = query)
                }
            }
            CompactSpeakButton(
                onClick = { onSpeak(word.koreanRaw) },
                contentDescription = "Listen to Korean word"
            )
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
    val meaning = remember(word.nepali, word.english) { joinMeanings(word.nepali, word.english) }
    CleanResultCard(
        onClick = { onSpeak(word.korean) },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "everyday:${word.id}",
                    sourceLabel = "Everyday",
                    primaryKo = word.korean,
                    meaningEn = word.english,
                    meaningNe = word.nepali
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = word.korean,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (meaning.isNotBlank()) {
                    Spacer(modifier = Modifier.height(1.dp))
                    HighlightedText(
                        text = meaning,
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 17.sp),
                        color = MinimalTextSecondary,
                        highlightColor = SearchYellowHighlight,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            CompactSpeakButton(onClick = { onSpeak(word.korean) })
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
    val meaning = remember(word.nepali, word.english) { joinMeanings(word.nepali, word.english) }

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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HighlightedText(
                        text = word.korean,
                        query = query,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        highlightColor = SearchYellowHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (hit.chapterNumber != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Ch. ${hit.chapterNumber}",
                            fontSize = 11.sp,
                            color = MinimalTextMuted
                        )
                    }
                }
                if (meaning.isNotBlank()) {
                    Spacer(modifier = Modifier.height(1.dp))
                    HighlightedText(
                        text = meaning,
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 17.sp),
                        color = MinimalTextSecondary,
                        highlightColor = SearchYellowHighlight,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!hit.matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = hit.matchSnippet, query = query)
                }
            }
            if (hit.chapterNumber != null) {
                CompactChevron("Open Chapter")
            } else {
                CompactSpeakButton(onClick = { onSpeak(word.korean) })
            }
        }
    }
}

@Composable
fun SearchBookPdfCard(
    hit: BookPdfSearchHit,
    query: String,
    onOpenPdf: (Int) -> Unit,
    onOpenChapterMeanings: (Int) -> Unit,
    onOpenPdfPage: ((Int, Int?) -> Unit)? = null
) {
    val ch = hit.chapter
    val extended = LocalExtendedColors.current
    val onQuickSave = rememberQuickSaveHandler()
    val pageTag = remember(ch.chapterNumber, hit.printedPageNumber) {
        if (hit.printedPageNumber != null) {
            "Ch. ${ch.chapterNumber} · p. ${hit.printedPageNumber}"
        } else {
            "Ch. ${ch.chapterNumber}"
        }
    }

    CleanResultCard(
        onClick = {
            if (onOpenPdfPage != null) {
                onOpenPdfPage(ch.chapterNumber, hit.pageNumber)
            } else {
                onOpenPdf(ch.chapterNumber)
            }
        },
        onLongClick = {
            val pageNote = hit.printedPageNumber?.let { "p. $it · " }.orEmpty()
            onQuickSave(
                UniversalSavedItem(
                    id = "bookpdf:${ch.chapterNumber}:${hit.pageNumber ?: 0}:${hit.paragraphIndex}",
                    sourceLabel = pageTag,
                    primaryKo = ch.koreanTitle,
                    meaningEn = ch.englishTitle,
                    meaningNe = ch.nepaliTitle,
                    extraNote = pageNote + hit.snippet
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HighlightedText(
                        text = ch.koreanTitle,
                        query = query,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        highlightColor = SearchYellowHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = pageTag,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (hit.isDownloaded) extended.downloadedGreen else MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                HighlightedText(
                    text = hit.snippet,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.5.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val chapterMeaningTitle = remember(ch.nepaliTitle, ch.englishTitle) {
                    joinMeanings(ch.nepaliTitle, ch.englishTitle)
                }
                if (chapterMeaningTitle.isNotBlank() &&
                    !hasVisibleHighlight(ch.koreanTitle, query) &&
                    !hasVisibleHighlight(hit.snippet, query)
                ) {
                    MatchedSnippetLine(snippet = chapterMeaningTitle, query = query, maxLines = 1)
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                contentDescription = "Open page",
                tint = if (hit.isDownloaded) extended.downloadedGreen else MinimalTextMuted.copy(alpha = 0.7f),
                modifier = Modifier
                    .padding(start = 10.dp, end = 10.dp)
                    .size(16.dp)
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = phrase.korean,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
                HighlightedText(
                    text = phrase.english,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 17.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!hit.matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = hit.matchSnippet, query = query)
                }
            }
            CompactSpeakButton(onClick = { onSpeak(phrase.korean) })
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
    val title = when {
        hit.verb != null -> "${hit.verb.base} → ${hit.verb.informal}"
        hit.exception != null -> "${hit.exception.base} → ${hit.exception.informal}"
        else -> "${cat.koreanTitle} · ${cat.shortExample}"
    }
    val subtitle = when {
        hit.verb != null -> "${hit.verb.meaning} · ${hit.verb.formal}"
        hit.exception != null -> "${hit.exception.meaning} · ${hit.exception.note}"
        else -> hit.ruleNoteMatch?.takeIf { it.isNotBlank() } ?: cat.fullRuleNepali
    }

    CleanResultCard(
        onClick = { onOpenDetail(cat.id) },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "irregular:${cat.id}:${hit.verb?.base ?: hit.exception?.base ?: "rule"}",
                    sourceLabel = "Irregular",
                    primaryKo = title,
                    meaningEn = "",
                    meaningNe = subtitle,
                    speakText = speakTarget
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = title,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
                HighlightedText(
                    text = subtitle,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 17.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CompactChevron("Open Irregular Rule")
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
    val title = hit.item?.let { "${it.unit} — ${it.title}" }
        ?: hit.quickMapPair?.let { "${it.first} → ${it.second}" }
        ?: "Counter"
    val subtitle = hit.item?.ruleDescription.orEmpty()

    CleanResultCard(
        onClick = onOpenCounters,
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "counter:$title",
                    sourceLabel = "Counter",
                    primaryKo = hit.item?.unit ?: title,
                    meaningEn = hit.item?.title.orEmpty(),
                    extraNote = subtitle
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = title,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(1.dp))
                    HighlightedText(
                        text = subtitle,
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 17.sp),
                        color = MinimalTextSecondary,
                        highlightColor = SearchYellowHighlight,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!hit.matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = hit.matchSnippet, query = query)
                }
            }
            CompactChevron("Open Counters")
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
    val heading = if (word != null) {
        if (word.pronounced.isNotBlank()) "${word.korean} [${word.pronounced}]" else word.korean
    } else {
        if (hit.rule.koreanBadge.isNotBlank()) "${hit.rule.title} (${hit.rule.koreanBadge})" else hit.rule.title
    }
    val subtitle = if (word != null) {
        joinMeanings(word.nepali, word.english)
    } else {
        hit.ruleSnippet ?: hit.rule.summary
    }

    CleanResultCard(
        onClick = { onOpenRule(hit.rule.id) },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "batchim:${hit.rule.id}:${word?.korean ?: "rule"}",
                    sourceLabel = "Batchim",
                    primaryKo = heading,
                    meaningEn = word?.english ?: hit.rule.summary,
                    meaningNe = word?.nepali.orEmpty(),
                    speakText = word?.korean ?: hit.rule.title
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = heading,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(1.dp))
                    HighlightedText(
                        text = subtitle,
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 17.sp),
                        color = MinimalTextSecondary,
                        highlightColor = SearchYellowHighlight,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!hit.matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = hit.matchSnippet, query = query)
                }
            }
            CompactChevron("Open Batchim Rule")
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
    val haptic = LocalHapticFeedback.current
    val meaning = remember(item.primaryNepaliMeaning, item.primaryEnglishMeaning) {
        joinMeanings(item.primaryNepaliMeaning, item.primaryEnglishMeaning)
    }

    CleanResultCard(
        onClick = onNavigateToDetail,
        onLongClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onToggleBookmark()
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = item.koreanWord,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold),
                    color = if (item.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (meaning.isNotBlank()) {
                    Spacer(modifier = Modifier.height(1.dp))
                    HighlightedText(
                        text = meaning,
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 17.sp),
                        color = MinimalTextSecondary,
                        highlightColor = SearchYellowHighlight,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = matchSnippet, query = query)
                }
            }
            CompactChevron("Open Grammar")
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = "${pair.firstWord} ↔ ${pair.secondWord}",
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(1.dp))
                HighlightedText(
                    text = "${pair.firstNepali} ↔ ${pair.secondNepali} · ${pair.firstEnglish} / ${pair.secondEnglish}",
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CompactSpeakButton(onClick = { onSpeak("${pair.firstWord}, ${pair.secondWord}") })
        }
    }
}

@Composable
fun SearchSynonymCard(group: SynonymGroup, query: String, onSpeak: (String) -> Unit) {
    val joined = remember(group.synonyms) { group.synonyms.joinToString(" · ") }
    val meaning = remember(group.nepali, group.english) { joinMeanings(group.nepali, group.english) }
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = joined,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(1.dp))
                HighlightedText(
                    text = meaning,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CompactSpeakButton(onClick = { onSpeak(group.synonyms.joinToString(", ")) })
        }
    }
}

@Composable
fun SearchHomonymCard(group: HomonymGroup, query: String, onSpeak: (String) -> Unit) {
    val onQuickSave = rememberQuickSaveHandler()
    val summary = remember(group.meanings) {
        group.meanings.joinToString(" · ") { "${it.nepali} (${it.english})" }
    }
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = group.word,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(Modifier.height(1.dp))
                HighlightedText(
                    text = summary,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.5.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CompactSpeakButton(onClick = { onSpeak(group.words.firstOrNull() ?: group.word) })
        }
    }
}

@Composable
fun SearchMultiMeaningCard(item: MultiMeaningWord, query: String, onSpeak: (String) -> Unit) {
    val onQuickSave = rememberQuickSaveHandler()
    val summary = remember(item.meanings) {
        item.meanings.joinToString(" · ") { sub ->
            val en = if (sub.context.isNotBlank()) "${sub.english} (${sub.context})" else sub.english
            if (en.isNotBlank()) "${sub.nepali} ($en)" else sub.nepali
        }
    }
    CleanResultCard(
        onClick = { onSpeak(item.word) },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "multi:${item.word}",
                    sourceLabel = "Multi-Meaning",
                    primaryKo = item.word,
                    meaningEn = item.meanings.joinToString(" · ") {
                        if (it.context.isNotBlank()) "${it.english} (${it.context})" else it.english
                    },
                    meaningNe = item.meanings.joinToString(" · ") { it.nepali }
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HighlightedText(
                        text = item.word,
                        query = query,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        highlightColor = SearchYellowHighlight
                    )
                    if (item.meanings.size > 1) {
                        Text(
                            text = "${item.meanings.size} meanings",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MinimalTextMuted
                        )
                    }
                }
                Spacer(Modifier.height(1.dp))
                HighlightedText(
                    text = summary,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.5.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            CompactSpeakButton(onClick = { onSpeak(item.word) })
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
    val meaning = remember(verb.nepali, verb.english) { joinMeanings(verb.nepali, verb.english) }
    CleanResultCard(
        onClick = { onSpeak(verb.korean) },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "verb:${verb.korean}:${verb.english}",
                    sourceLabel = "Verb",
                    primaryKo = verb.korean,
                    meaningEn = verb.english,
                    meaningNe = verb.nepali
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = verb.korean,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(1.dp))
                HighlightedText(
                    text = meaning,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = matchSnippet, query = query)
                }
            }
            CompactSpeakButton(onClick = { onSpeak(verb.korean) })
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
    val meaning = remember(e.nepali, e.english) { joinMeanings(e.nepali, e.english) }
    CleanResultCard(
        onClick = { onOpenDetail(e.categoryId) },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "basic:${e.categoryId}:${e.korean}",
                    sourceLabel = "Basic",
                    primaryKo = e.korean,
                    meaningEn = e.english,
                    meaningNe = e.nepali
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = e.korean,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(1.dp))
                HighlightedText(
                    text = meaning,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!hit.matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = hit.matchSnippet, query = query)
                }
            }
            CompactChevron("Open Section")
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
    val heading = when {
        hit.consonant != null -> "${hit.consonant.char}  ${hit.consonant.soundNepali} / ${hit.consonant.soundEnglish}"
        hit.vowel != null -> "${hit.vowel.char}  ${hit.vowel.soundNepali} / ${hit.vowel.soundEnglish}"
        hit.combination != null -> "${hit.combination.syllable}  ${hit.combination.nepaliPronunciation} / ${hit.combination.englishPronunciation}"
        else -> ""
    }
    val sub = when {
        hit.vowel != null -> hit.vowel.formation
        hit.combination != null -> hit.combination.formation
        else -> ""
    }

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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = heading,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (sub.isNotBlank()) {
                    Spacer(Modifier.height(1.dp))
                    HighlightedText(
                        text = sub,
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = MinimalTextMuted,
                        highlightColor = SearchYellowHighlight
                    )
                }
            }
            CompactSpeakButton(onClick = { if (speakText.isNotEmpty()) onSpeak(speakText) })
        }
    }
}

@Composable
fun SearchCultureInfoCard(
    hit: CultureInfoSearchHit,
    query: String,
    onOpen: (Int) -> Unit
) {
    val sub = remember(hit.titleNepali, hit.titleEnglish) {
        joinMeanings(hit.titleNepali, hit.titleEnglish)
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onOpen(hit.chapterNumber) }
            .testTag("search_culture_${hit.chapterNumber}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            HighlightedText(
                text = "Chapter ${hit.chapterNumber} · ${hit.title}",
                query = query,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                highlightColor = SearchYellowHighlight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (sub.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                HighlightedText(
                    text = sub,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MaterialTheme.colorScheme.primary,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (hit.snippet.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                HighlightedText(
                    text = hit.snippet,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SearchSentenceLibraryCard(
    hit: SentenceLibrarySearchHit,
    query: String,
    onOpen: (String) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onOpen(hit.id) }
            .testTag("search_sentence_${hit.id}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            HighlightedText(
                text = hit.korean,
                query = query,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurface,
                highlightColor = SearchYellowHighlight,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (hit.nepali.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                HighlightedText(
                    text = hit.nepali,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (hit.english.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                HighlightedText(
                    text = hit.english,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!hit.matchSnippet.isNullOrBlank()) {
                MatchedSnippetLine(snippet = hit.matchSnippet, query = query, maxLines = 2)
            }
        }
    }
}

@Composable
fun SearchConversationCard(
    hit: ConversationSearchHit,
    query: String,
    onOpen: (String) -> Unit
) {
    val sub = remember(hit.titleNepali, hit.titleEnglish) {
        joinMeanings(hit.titleNepali, hit.titleEnglish)
    }
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onOpen(hit.id) }
            .testTag("search_conversation_${hit.id}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            HighlightedText(
                text = hit.titleKorean,
                query = query,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                highlightColor = SearchYellowHighlight,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (sub.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                HighlightedText(
                    text = sub,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            HighlightedText(
                text = "${hit.situationCategory} · ${hit.speechLevel} · ${hit.exchangeCount} turns",
                query = query,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = MinimalTextSecondary,
                highlightColor = SearchYellowHighlight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!hit.matchSnippet.isNullOrBlank()) {
                MatchedSnippetLine(snippet = hit.matchSnippet, query = query, maxLines = 2)
            }
        }
    }
}
