package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CollocationSearchHit
import com.example.data.ConfusingGrammarSearchHit
import com.example.data.DemonstrativeSearchHit
import com.example.data.DialogueSearchHit
import com.example.data.GrammarQuizSearchHit
import com.example.data.HanjaRootSearchHit
import com.example.data.LoanwordSearchHit
import com.example.data.NounModifyingSearchHit
import com.example.data.QuestionChapterSearchHit
import com.example.data.SentenceBuildingSearchHit
import com.example.data.ShortenedWordSearchHit
import com.example.data.SpacingRuleSearchHit
import com.example.data.SpeechLevelSearchHit
import com.example.data.StudyWordSearchHit
import com.example.data.TenseChapterSearchHit
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
private fun ExtendedCardShell(
    title: String,
    subtitle: String,
    extraLine: String? = null,
    query: String,
    speakText: String? = null,
    onSpeak: (String) -> Unit,
    onOpen: () -> Unit
) {
    CleanResultCard(onClick = onOpen) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = title,
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    HighlightedText(
                        text = subtitle,
                        query = query,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        highlightColor = SearchYellowHighlight,
                        maxLines = 2
                    )
                }
                if (!extraLine.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    HighlightedText(
                        text = extraLine,
                        query = query,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = MinimalTextSecondary,
                        highlightColor = SearchYellowHighlight,
                        maxLines = 2
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!speakText.isNullOrBlank()) {
                    IconButton(onClick = { onSpeak(speakText) }) {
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
                    contentDescription = "Open item",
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
fun SearchConfusingGrammarCard(
    hit: ConfusingGrammarSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (String) -> Unit
) {
    val comp = hit.comparison
    ExtendedCardShell(
        title = comp.title,
        subtitle = hit.matchedSubtitle,
        extraLine = comp.summaryRule,
        query = query,
        speakText = comp.items.firstOrNull()?.examples?.firstOrNull()?.korean,
        onSpeak = onSpeak,
        onOpen = { onOpen(comp.id) }
    )
}

@Composable
fun SearchTenseChapterCard(
    hit: TenseChapterSearchHit,
    query: String,
    onOpen: (Int) -> Unit
) {
    ExtendedCardShell(
        title = "${hit.chapter.badge}: ${hit.chapter.title}",
        subtitle = hit.snippet,
        query = query,
        speakText = null,
        onSpeak = {},
        onOpen = { onOpen(hit.chapter.index) }
    )
}

@Composable
fun SearchQuestionChapterCard(
    hit: QuestionChapterSearchHit,
    query: String,
    onOpen: (Int) -> Unit
) {
    ExtendedCardShell(
        title = "${hit.chapter.badge}: ${hit.chapter.title}",
        subtitle = hit.snippet,
        query = query,
        speakText = null,
        onSpeak = {},
        onOpen = { onOpen(hit.chapter.index) }
    )
}

@Composable
fun SearchStudyWordCard(
    hit: StudyWordSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (String) -> Unit
) {
    val e = hit.entry
    ExtendedCardShell(
        title = e.korean,
        subtitle = e.nepaliMeaning,
        extraLine = e.examples.firstOrNull()?.let { "${it.korean} — ${it.nepali}" } ?: e.explanationNepali,
        query = query,
        speakText = e.korean,
        onSpeak = onSpeak,
        onOpen = { onOpen(e.id) }
    )
}

@Composable
fun SearchSpeechLevelCard(
    hit: SpeechLevelSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (String, Int) -> Unit
) {
    val item = hit.item
    val title = if (item != null) "${item.label} (${item.form})" else hit.section.title
    val subtitle = if (item != null) "${item.nepali} • ${item.situation}" else hit.section.nepaliTitle
    val example = item?.exampleKorean?.takeIf { it.isNotBlank() }?.let { "$it — ${item.exampleNepali}" }
    ExtendedCardShell(
        title = title,
        subtitle = subtitle,
        extraLine = example,
        query = query,
        speakText = item?.exampleKorean?.ifBlank { item.form },
        onSpeak = onSpeak,
        onOpen = { onOpen(hit.section.id, hit.itemIndex) }
    )
}

@Composable
fun SearchShortenedWordCard(
    hit: ShortenedWordSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (String, Int) -> Unit
) {
    val item = hit.item
    val title = if (item != null) "${item.fullForm} ➔ ${item.shortForm}" else hit.category.title
    val subtitle = item?.nepali ?: hit.category.nepaliTitle
    val example = item?.exampleKorean?.takeIf { it.isNotBlank() }?.let { "$it — ${item.exampleNepali}" }
    ExtendedCardShell(
        title = title,
        subtitle = subtitle,
        extraLine = example,
        query = query,
        speakText = item?.shortForm?.ifBlank { item.fullForm },
        onSpeak = onSpeak,
        onOpen = { onOpen(hit.category.id, hit.itemIndex) }
    )
}

@Composable
fun SearchHanjaRootCard(
    hit: HanjaRootSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (String) -> Unit
) {
    val root = hit.root
    val dw = hit.matchedWord
    val title = if (dw != null) {
        "${dw.korean} (${root.syllable} / ${root.hanja})"
    } else {
        "${root.syllable} (${root.hanja}) — ${root.meaningEnglish}"
    }
    val subtitle = dw?.nepali ?: root.meaningNepali
    val speak = dw?.korean ?: root.words.firstOrNull()?.korean ?: root.syllable
    ExtendedCardShell(
        title = title,
        subtitle = subtitle,
        query = query,
        speakText = speak,
        onSpeak = onSpeak,
        onOpen = { onOpen(root.id) }
    )
}

@Composable
fun SearchCollocationCard(
    hit: CollocationSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (String, Int) -> Unit
) {
    val item = hit.item
    val title = item?.phrase ?: hit.group.verb
    val subtitle = item?.let { "${it.nepali} • ${it.english}" } ?: hit.group.nepaliTitle
    val example = item?.exampleKorean?.takeIf { it.isNotBlank() }
    ExtendedCardShell(
        title = title,
        subtitle = subtitle,
        extraLine = example,
        query = query,
        speakText = item?.phrase ?: hit.group.verb,
        onSpeak = onSpeak,
        onOpen = { onOpen(hit.group.id, hit.itemIndex) }
    )
}

@Composable
fun SearchSpacingRuleCard(
    hit: SpacingRuleSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (Int) -> Unit
) {
    val firstEx = hit.rule.examples.firstOrNull()?.korean ?: hit.rule.pairs.firstOrNull()?.right
    ExtendedCardShell(
        title = hit.rule.title,
        subtitle = hit.snippet,
        extraLine = hit.rule.ruleNepali,
        query = query,
        speakText = firstEx,
        onSpeak = onSpeak,
        onOpen = { onOpen(hit.ruleIndex) }
    )
}

@Composable
fun SearchNounModifyingCard(
    hit: NounModifyingSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (Int) -> Unit
) {
    val firstEx = hit.pattern.examples.firstOrNull()?.korean ?: hit.pattern.transforms.firstOrNull()?.modified
    ExtendedCardShell(
        title = "${hit.pattern.title} (${hit.pattern.subtitle})",
        subtitle = hit.snippet,
        query = query,
        speakText = firstEx,
        onSpeak = onSpeak,
        onOpen = { onOpen(hit.patternIndex) }
    )
}

@Composable
fun SearchDemonstrativeCard(
    hit: DemonstrativeSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (Int) -> Unit
) {
    val item = hit.item
    ExtendedCardShell(
        title = item?.korean ?: hit.group.title,
        subtitle = item?.nepali ?: hit.group.ruleNepali,
        extraLine = item?.exampleKorean?.takeIf { it.isNotBlank() }?.let { "$it — ${item.exampleNepali}" },
        query = query,
        speakText = item?.korean,
        onSpeak = onSpeak,
        onOpen = { onOpen(hit.groupIndex) }
    )
}

@Composable
fun SearchLoanwordCard(
    hit: LoanwordSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (String) -> Unit
) {
    val item = hit.item
    ExtendedCardShell(
        title = "${item.korean} (${item.origin})",
        subtitle = item.nepali,
        extraLine = item.exampleKorean.takeIf { it.isNotBlank() }?.let { "$it — ${item.exampleNepali}" },
        query = query,
        speakText = item.korean,
        onSpeak = onSpeak,
        onOpen = { onOpen(hit.category.id) }
    )
}

@Composable
fun SearchSentenceBuildingCard(
    hit: SentenceBuildingSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (Int) -> Unit
) {
    val ex = hit.exercise
    ExtendedCardShell(
        title = ex.answer,
        subtitle = ex.nepaliPrompt,
        extraLine = ex.hint.takeIf { it.isNotBlank() },
        query = query,
        speakText = ex.answer,
        onSpeak = onSpeak,
        onOpen = { onOpen(hit.indexAll) }
    )
}

@Composable
fun SearchDialogueCard(
    hit: DialogueSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (String) -> Unit
) {
    val entry = hit.entry
    ExtendedCardShell(
        title = entry.title,
        subtitle = entry.titleNepali,
        extraLine = hit.snippet,
        query = query,
        speakText = entry.lines.firstOrNull()?.korean,
        onSpeak = onSpeak,
        onOpen = { onOpen(entry.id) }
    )
}

@Composable
fun SearchGrammarQuizCard(
    hit: GrammarQuizSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (Int) -> Unit
) {
    val q = hit.question
    ExtendedCardShell(
        title = "${q.pattern} — ${q.questionKorean}",
        subtitle = q.questionNepali,
        extraLine = q.explanationNepali.takeIf { it.isNotBlank() },
        query = query,
        speakText = q.questionKorean.replace("___", ""),
        onSpeak = onSpeak,
        onOpen = { onOpen(hit.questionIndex) }
    )
}
