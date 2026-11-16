package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.model.AntonymPair
import com.example.model.EverydayWord
import com.example.model.ExtendedVerb
import com.example.model.GrammarItem
import com.example.model.HomonymGroup
import com.example.model.MultiMeaningWord
import com.example.model.SynonymGroup
import com.example.model.VocabularyWord
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

val SearchYellowHighlight: Color
    @androidx.compose.runtime.Composable
    @androidx.compose.runtime.ReadOnlyComposable
    get() = com.example.ui.theme.LocalExtendedColors.current.highlightBg

@Composable
fun SearchSectionHeader(
    title: String,
    count: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
    ) {
        HorizontalDivider(color = MinimalBorderSubtle)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            ) {
                Text(
                    text = "$count",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        HorizontalDivider(color = MinimalBorderSubtle)
    }
}

@Composable
fun SearchFilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle),
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun MetaBadge(
    label: String,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MinimalTextSecondary
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = containerColor
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun SearchWordCard(
    word: VocabularyWord,
    query: String,
    categoryName: String,
    onSpeak: (String) -> Unit,
    onToggleBookmark: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable {
                onSpeak(word.koreanRaw)
                isExpanded = !isExpanded
            }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MetaBadge(label = categoryName)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onSpeak(word.koreanRaw) }, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Listen to Korean word",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onToggleBookmark, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = if (word.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Save word",
                        tint = if (word.isBookmarked) MaterialTheme.colorScheme.primary else MinimalTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = MinimalTextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        HighlightedText(
            text = word.koreanRaw,
            query = query,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            highlightColor = SearchYellowHighlight
        )
        Spacer(modifier = Modifier.height(4.dp))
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
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = MinimalTextSecondary,
            highlightColor = SearchYellowHighlight
        )
        AnimatedVisibility(
            visible = isExpanded && (word.notes.isNotEmpty() || word.romanization.isNotEmpty()),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onSpeak(word.korean) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MetaBadge(label = "Everyday Words (दैनिक शब्द)")
            IconButton(onClick = { onSpeak(word.korean) }, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Listen",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        HighlightedText(
            text = word.korean,
            query = query,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            highlightColor = SearchYellowHighlight
        )
        Spacer(modifier = Modifier.height(4.dp))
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
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = MinimalTextSecondary,
            highlightColor = SearchYellowHighlight
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchBookWordCard(
    hit: BookWordSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpenChapter: (Int) -> Unit
) {
    val word = hit.word
    val chapters = hit.foundInChapters.ifEmpty {
        listOf(com.example.data.BookChapterRef(hit.chapterNumber, hit.chapterTitle))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable {
                if (hit.chapterNumber != null) onOpenChapter(hit.chapterNumber) else onSpeak(word.korean)
            }
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag("search_book_word_card_${word.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (chapters.size > 1) {
                        "📖 Found in ${chapters.size} chapters:"
                    } else {
                        "📖 Found in:"
                    },
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MinimalTextSecondary
                )
                Spacer(modifier = Modifier.height(5.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    chapters.forEachIndexed { index, chRef ->
                        val isPrimary = index == 0
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isPrimary) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .let { mod ->
                                    if (chRef.chapterNumber != null) {
                                        mod.clickable { onOpenChapter(chRef.chapterNumber) }
                                    } else {
                                        mod
                                    }
                                }
                        ) {
                            Text(
                                text = chRef.chapterTitle,
                                fontSize = 10.5.sp,
                                fontWeight = if (isPrimary) FontWeight.Bold else FontWeight.Medium,
                                color = if (isPrimary) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onSpeak(word.korean) }, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Listen",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (hit.chapterNumber != null) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Chapter",
                        tint = MinimalTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        HighlightedText(
            text = word.korean,
            query = query,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            highlightColor = SearchYellowHighlight
        )
        Spacer(modifier = Modifier.height(4.dp))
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
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = MinimalTextSecondary,
            highlightColor = SearchYellowHighlight
        )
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable {
                if (hit.isDownloaded) onOpenPdf(ch.chapterNumber) else onOpenChapterMeanings(ch.chapterNumber)
            }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val badgeText = when {
                hit.pageNumber != null -> "📄 PDF Ch. ${ch.chapterNumber} • Stream p.${hit.pageNumber}"
                hit.isDownloaded -> "📄 Downloaded PDF • Ch. ${ch.chapterNumber}"
                else -> "📚 Book Chapter ${ch.chapterNumber} (PDF not downloaded)"
            }
            MetaBadge(
                label = badgeText,
                containerColor = if (hit.isDownloaded) com.example.ui.theme.LocalExtendedColors.current.downloadedGreenBg else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (hit.isDownloaded) com.example.ui.theme.LocalExtendedColors.current.downloadedGreen else MinimalTextSecondary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = "Open PDF",
                    tint = if (hit.isDownloaded) com.example.ui.theme.LocalExtendedColors.current.downloadedGreen else MinimalTextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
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
}

@Composable
fun SearchPhraseCard(
    hit: PhraseSearchHit,
    query: String,
    onSpeak: (String) -> Unit
) {
    val phrase = hit.phrase
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onSpeak(phrase.korean) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MetaBadge(
                label = "💬 ${hit.categoryTitle} (#${phrase.id})",
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
            IconButton(onClick = { onSpeak(phrase.korean) }, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Listen",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        HighlightedText(
            text = phrase.korean,
            query = query,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onOpenDetail(cat.id) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MetaBadge(
                label = "⚡ ${cat.koreanTitle} (${cat.nepaliTitle})",
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onSpeak(speakTarget) }, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Listen",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open Irregular Rule",
                    tint = MinimalTextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        when {
            hit.verb != null -> {
                val v = hit.verb
                HighlightedText(
                    text = "${v.base} ➔ 해요: ${v.informal} / ㅂ니다: ${v.formal}",
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, fontWeight = FontWeight.SemiBold),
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
                    text = "अपवाद (Exception): ${ex.base} ➔ ${ex.informal}",
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, fontWeight = FontWeight.SemiBold),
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
                    text = cat.fullRuleNepali,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight,
                    maxLines = 3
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onOpenCounters)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        if (hit.item != null) {
            val c = hit.item
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MetaBadge(label = "🔢 Counter (${c.category}) • ${c.unit}")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onSpeak(c.unit) }, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Listen",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open Counters",
                        tint = MinimalTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            HighlightedText(
                text = c.title,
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
        } else if (hit.quickMapPair != null) {
            val pair = hit.quickMapPair
            MetaBadge(label = "🔢 Quick Counter Map")
            Spacer(modifier = Modifier.height(4.dp))
            HighlightedText(
                text = "${pair.first} ➔ ${pair.second}",
                query = query,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                highlightColor = SearchYellowHighlight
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onOpenRule(hit.rule.id) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val badge = if (hit.groupConsonant != null) {
                "🔤 Batchim Rule ${hit.rule.ruleNumber} • ${hit.groupConsonant}"
            } else {
                "🔤 Batchim Rule ${hit.rule.ruleNumber}"
            }
            MetaBadge(label = badge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (word != null) {
                    IconButton(onClick = { onSpeak(word.korean) }, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = "Listen",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open Batchim Rule",
                    tint = MinimalTextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        if (word != null) {
            HighlightedText(
                text = word.korean,
                query = query,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.5.sp, fontWeight = FontWeight.Bold),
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
        } else {
            HighlightedText(
                text = hit.rule.title,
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
}

@Composable
fun SearchGrammarCard(
    item: GrammarItem,
    query: String,
    onSpeak: (String) -> Unit,
    onNavigateToDetail: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onNavigateToDetail() }
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MetaBadge(label = "${item.category} • ${item.topic}")
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onSpeak(item.koreanWord) }, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Listen",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(17.dp)
                    )
                }
                IconButton(onClick = onToggleBookmark, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (item.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (item.isBookmarked) MaterialTheme.colorScheme.primary else MinimalTextSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                }
                IconButton(onClick = { isExpanded = !isExpanded }, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse" else "Expand",
                        tint = MinimalTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open Detail",
                    tint = MinimalTextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        HighlightedText(
            text = item.koreanWord,
            query = query,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            highlightColor = SearchYellowHighlight
        )
        Spacer(modifier = Modifier.height(4.dp))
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
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MinimalTextSecondary,
                highlightColor = SearchYellowHighlight
            )
        }
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                if (item.explanation.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("विवरण (Explanation):", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MinimalTextSecondary)
                            Spacer(modifier = Modifier.height(2.dp))
                            HighlightedText(
                                text = item.explanation,
                                query = query,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                                color = MaterialTheme.colorScheme.onSurface,
                                highlightColor = SearchYellowHighlight
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                if (item.examples.isNotEmpty()) {
                    Text("उदाहरणहरू (Examples):", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MinimalTextSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        item.examples.forEach { ex ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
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
                                    IconButton(onClick = { onSpeak(ex.korean) }, modifier = Modifier.size(30.dp)) {
                                        Icon(
                                            imageVector = Icons.Default.VolumeUp,
                                            contentDescription = "Listen to example",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (!isExpanded) {
            val matchingExamples = item.examples.filter { ex ->
                ex.korean.contains(query, ignoreCase = true) || ex.nepali.contains(query, ignoreCase = true)
            }
            if (matchingExamples.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("Found in Example:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MinimalTextSecondary)
                        matchingExamples.take(1).forEach { ex ->
                            HighlightedText(
                                text = ex.korean,
                                query = query,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                highlightColor = SearchYellowHighlight
                            )
                            HighlightedText(
                                text = ex.nepali,
                                query = query,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MinimalTextSecondary,
                                highlightColor = SearchYellowHighlight
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchAntonymCard(pair: AntonymPair, query: String, onSpeak: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onSpeak("${pair.firstWord}, ${pair.secondWord}") }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            MetaBadge(label = "↔ Antonyms (반대말)")
            IconButton(onClick = { onSpeak("${pair.firstWord}, ${pair.secondWord}") }, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        HighlightedText(
            text = "${pair.firstWord}  ↔  ${pair.secondWord}",
            query = query,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            highlightColor = SearchYellowHighlight
        )
        Spacer(Modifier.height(4.dp))
        HighlightedText(
            text = "${pair.firstNepali} (${pair.firstEnglish}) ↔ ${pair.secondNepali} (${pair.secondEnglish})",
            query = query,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
            color = MinimalTextSecondary,
            highlightColor = SearchYellowHighlight
        )
    }
}

@Composable
fun SearchSynonymCard(group: SynonymGroup, query: String, onSpeak: (String) -> Unit) {
    val joined = group.synonyms.joinToString(" • ")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onSpeak(group.synonyms.firstOrNull().orEmpty()) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            MetaBadge(label = "≈ Synonyms (동의어)")
            IconButton(onClick = { onSpeak(group.synonyms.joinToString(", ")) }, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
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
}

@Composable
fun SearchHomonymCard(group: HomonymGroup, query: String, onSpeak: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onSpeak(group.words.firstOrNull() ?: group.word) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            MetaBadge(label = "🔊 Homonyms (동음이의어)")
            IconButton(onClick = { onSpeak(group.words.firstOrNull() ?: group.word) }, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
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
}

@Composable
fun SearchMultiMeaningCard(item: MultiMeaningWord, query: String, onSpeak: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onSpeak(item.word) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            MetaBadge(label = "🎯 Multi-Meaning Word (다의어)")
            IconButton(onClick = { onSpeak(item.word) }, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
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
}

@Composable
fun SearchExtendedVerbCard(verb: ExtendedVerb, query: String, onSpeak: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onSpeak(verb.korean) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            MetaBadge(label = "🏃 Verb (${verb.initialConsonant})")
            IconButton(onClick = { onSpeak(verb.korean) }, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        HighlightedText(
            text = verb.korean,
            query = query,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.5.sp, fontWeight = FontWeight.Bold),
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { onOpenDetail(e.categoryId) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            MetaBadge(label = "📅 ${e.sectionTitle}")
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onSpeak(e.korean) }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(18.dp))
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open Section", tint = MinimalTextMuted, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        HighlightedText(
            text = e.korean,
            query = query,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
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
    }
}

@Composable
fun SearchHangulCard(hit: HangulSearchHit, query: String, onSpeak: (String) -> Unit) {
    val speakText = hit.consonant?.pronunciationSyllable
        ?: hit.vowel?.char
        ?: hit.combination?.syllable
        ?: ""
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable { if (speakText.isNotEmpty()) onSpeak(speakText) }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            val tag = when {
                hit.consonant != null -> "🔤 Hangul Consonant"
                hit.vowel != null -> "🔤 Hangul Vowel"
                else -> "🔤 Hangul Syllable (${hit.combination?.formation ?: ""})"
            }
            MetaBadge(label = tag)
            IconButton(onClick = { if (speakText.isNotEmpty()) onSpeak(speakText) }, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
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
}
