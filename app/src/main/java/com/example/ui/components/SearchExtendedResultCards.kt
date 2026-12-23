package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.example.data.AddressTermsSearchHit
import com.example.data.AuxiliaryVerbsSearchHit
import com.example.data.CollocationSearchHit
import com.example.data.ConfusingGrammarSearchHit
import com.example.data.DemonstrativeSearchHit
import com.example.data.DialogueSearchHit
import com.example.data.EarTrainingSearchHit
import com.example.data.GrammarQuizSearchHit
import com.example.data.HanjaRootSearchHit
import com.example.data.HelplineSearchHit
import com.example.data.HonorificChapterSearchHit
import com.example.data.IndirectSpeechSearchHit
import com.example.data.ListeningConversationSearchHit
import com.example.data.LoanwordSearchHit
import com.example.data.MimeticIdiomsChapterSearchHit
import com.example.data.NegationChapterSearchHit
import com.example.data.NounModifyingSearchHit
import com.example.data.NuanceEndingsSearchHit
import com.example.data.ParticleChapterSearchHit
import com.example.data.PassiveCausativeSearchHit
import com.example.data.PronounUsageSearchHit
import com.example.data.ProverbSearchHit
import com.example.data.QuestionChapterSearchHit
import com.example.data.RealLifeLabelSearchHit
import com.example.data.SafetySignSearchHit
import com.example.data.SentenceBuildingSearchHit
import com.example.data.ShortenedWordSearchHit
import com.example.data.SpacingRuleSearchHit
import com.example.data.SpeechLevelSearchHit
import com.example.data.SpokenFillersSearchHit
import com.example.data.StudyWordSearchHit
import com.example.data.SurvivalGuideSearchHit
import com.example.data.TenseChapterSearchHit
import com.example.data.TextingShorthandSearchHit
import com.example.data.VerbTransformerSearchHit
import com.example.data.VoiceShadowingSearchHit
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

import com.example.data.UniversalSavedItem

@Composable
private fun ExtendedCardShell(
    title: String,
    subtitle: String,
    extraLine: String? = null,
    matchSnippet: String? = null,
    query: String,
    speakText: String? = null,
    saveItem: UniversalSavedItem? = null,
    onSpeak: (String) -> Unit,
    onOpen: () -> Unit
) {
    val onQuickSave = rememberQuickSaveHandler()
    val effectiveSave = saveItem ?: UniversalSavedItem(
        id = "ext:${title.hashCode()}:${subtitle.hashCode()}",
        sourceLabel = "Study Note",
        primaryKo = title,
        meaningEn = subtitle,
        meaningNe = extraLine.orEmpty(),
        speakText = speakText ?: title
    )
    CleanResultCard(
        onClick = onOpen,
        onLongClick = { onQuickSave(effectiveSave) }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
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
                        maxLines = 3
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
                        maxLines = 3
                    )
                }
                if (!matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = matchSnippet, query = query)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!speakText.isNullOrBlank()) {
                    IconButton(
                        onClick = { onSpeak(speakText) },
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
fun SearchParticleChapterCard(
    hit: ParticleChapterSearchHit,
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
fun SearchNegationChapterCard(
    hit: NegationChapterSearchHit,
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
fun SearchHonorificChapterCard(
    hit: HonorificChapterSearchHit,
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
fun SearchSpokenFillersChapterCard(
    hit: SpokenFillersSearchHit,
    query: String,
    onSpeak: (String) -> Unit = {},
    onOpen: (Int) -> Unit
) {
    val item = hit.item
    ExtendedCardShell(
        title = item.expression,
        subtitle = item.nepali,
        extraLine = item.english.takeIf { it.isNotBlank() },
        matchSnippet = hit.matchSnippet,
        query = query,
        speakText = item.expression,
        onSpeak = onSpeak,
        onOpen = { onOpen(item.index) }
    )
}

@Composable
fun SearchMimeticIdiomsChapterCard(
    hit: MimeticIdiomsChapterSearchHit,
    query: String,
    onSpeak: (String) -> Unit = {},
    onOpen: (Int) -> Unit
) {
    val item = hit.item
    ExtendedCardShell(
        title = item.expression,
        subtitle = item.nepali,
        extraLine = item.english.takeIf { it.isNotBlank() },
        matchSnippet = hit.matchSnippet,
        query = query,
        speakText = item.expression,
        onSpeak = onSpeak,
        onOpen = { onOpen(item.index) }
    )
}

@Composable
fun SearchIndirectSpeechChapterCard(
    hit: IndirectSpeechSearchHit,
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
fun SearchNuanceEndingsChapterCard(
    hit: NuanceEndingsSearchHit,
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
fun SearchAuxiliaryVerbsChapterCard(
    hit: AuxiliaryVerbsSearchHit,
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
fun SearchAddressTermsChapterCard(
    hit: AddressTermsSearchHit,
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
fun SearchPassiveCausativeCard(
    hit: PassiveCausativeSearchHit,
    query: String,
    onSpeak: (String) -> Unit = {},
    onOpen: (Int) -> Unit
) {
    val item = hit.item
    val subtitle = if (item.baseNepali.isNotBlank() && item.derivedNepali.isNotBlank()) {
        "${item.baseNepali} → ${item.derivedNepali}"
    } else {
        item.derivedNepali
    }
    ExtendedCardShell(
        title = item.displayTitle,
        subtitle = subtitle,
        extraLine = item.derivedEnglish.takeIf { it.isNotBlank() },
        matchSnippet = hit.matchSnippet,
        query = query,
        speakText = item.derivedVerb,
        onSpeak = onSpeak,
        onOpen = { onOpen(item.index) }
    )
}

@Composable
fun SearchSurvivalGuideCard(
    hit: SurvivalGuideSearchHit,
    query: String,
    onSpeak: (String) -> Unit = {},
    onOpen: (Int) -> Unit
) {
    val p = hit.phrase
    ExtendedCardShell(
        title = p.korean,
        subtitle = p.nepali,
        extraLine = "${p.english} · ${hit.category.badge} (${hit.scenarioTitle})",
        matchSnippet = hit.matchSnippet,
        query = query,
        speakText = p.korean,
        onSpeak = onSpeak,
        onOpen = { onOpen(hit.category.index) }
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
        matchSnippet = hit.matchSnippet,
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
        matchSnippet = hit.matchSnippet,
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
        matchSnippet = hit.matchSnippet,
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
        matchSnippet = hit.matchSnippet,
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
        matchSnippet = hit.matchSnippet,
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
        matchSnippet = hit.matchSnippet,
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
        matchSnippet = hit.matchSnippet,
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
        matchSnippet = hit.matchSnippet,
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
        matchSnippet = hit.matchSnippet,
        query = query,
        speakText = q.questionKorean.replace("___", ""),
        onSpeak = onSpeak,
        onOpen = { onOpen(hit.questionIndex) }
    )
}

@Composable
fun SearchTextingShorthandCard(
    hit: TextingShorthandSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (String) -> Unit
) {
    val item = hit.entry
    val header = if (item.hasSpeakableKoreanFullForm) {
        "${item.shorthand} (${item.fullForm})"
    } else {
        item.shorthand
    }
    ExtendedCardShell(
        title = header,
        subtitle = item.english,
        extraLine = item.nepali.takeIf { it.isNotBlank() },
        matchSnippet = hit.matchSnippet,
        query = query,
        speakText = item.speakableText,
        onSpeak = onSpeak,
        onOpen = { onOpen(item.id) }
    )
}

@Composable
fun SearchProverbCard(
    hit: ProverbSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (String) -> Unit
) {
    val item = hit.entry
    ExtendedCardShell(
        title = "${item.number}. ${item.korean}",
        subtitle = item.englishMeaning.ifBlank { item.nepaliMeaning },
        extraLine = item.nepaliMeaning.takeIf { it.isNotBlank() && item.englishMeaning.isNotBlank() },
        matchSnippet = hit.matchSnippet,
        query = query,
        speakText = item.korean,
        onSpeak = onSpeak,
        onOpen = { onOpen(item.id) }
    )
}

@Composable
fun SearchEarTrainingCard(
    hit: EarTrainingSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (String) -> Unit
) {
    val item = hit.matchedItem
    ExtendedCardShell(
        title = "${item.korean} ${item.spoken} · (${hit.group.title})",
        subtitle = "${item.english} — ${item.nepali}",
        extraLine = item.exampleKo.takeIf { it.isNotBlank() }?.let { "$it (${item.exampleEn})" },
        matchSnippet = hit.matchSnippet,
        query = query,
        speakText = item.korean,
        onSpeak = onSpeak,
        onOpen = { onOpen(hit.group.id) }
    )
}

@Composable
fun SearchSafetySignCard(
    hit: SafetySignSearchHit,
    query: String,
    onSpeak: (String) -> Unit,
    onOpen: (String) -> Unit
) {
    val sign = hit.sign
    val onQuickSave = rememberQuickSaveHandler()
    CleanResultCard(
        onClick = { onOpen(sign.id) },
        onLongClick = {
            onQuickSave(
                UniversalSavedItem(
                    id = "sign:${sign.id}",
                    sourceLabel = "Safety Sign",
                    primaryKo = sign.shortKo,
                    meaningEn = sign.shortEn,
                    meaningNe = sign.shortNe,
                    extraNote = sign.descEn,
                    speakText = sign.shortKo
                )
            )
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            SafetySignGraphic(
                sign = sign,
                size = 52.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                HighlightedText(
                    text = "${sign.shortKo} · ${sign.shortEn}",
                    query = query,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(Modifier.height(2.dp))
                HighlightedText(
                    text = sign.shortNe,
                    query = query,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = MinimalTextSecondary,
                    highlightColor = SearchYellowHighlight
                )
                Spacer(Modifier.height(2.dp))
                HighlightedText(
                    text = sign.descEn,
                    query = query,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MinimalTextMuted,
                    highlightColor = SearchYellowHighlight
                )
                if (!hit.matchSnippet.isNullOrBlank()) {
                    MatchedSnippetLine(snippet = hit.matchSnippet, query = query)
                }
            }
            IconButton(
                onClick = { onSpeak(sign.shortKo) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Listen to ${sign.shortEn}",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SearchRealLifeLabelCard(
    hit: RealLifeLabelSearchHit,
    query: String,
    onSpeak: (String) -> Unit = {},
    onOpen: (String) -> Unit
) {
    val doc = hit.document
    val line = hit.matchedLine
    val subtitle = if (line != null) {
        "${line.korean} — ${line.english}"
    } else {
        doc.titleEn
    }
    val extra = if (line != null) {
        "${line.nepali} · ${doc.titleEn}"
    } else {
        doc.titleNe
    }
    ExtendedCardShell(
        title = doc.titleKo,
        subtitle = subtitle,
        extraLine = extra,
        matchSnippet = hit.matchSnippet,
        query = query,
        speakText = line?.korean ?: doc.titleKo,
        onSpeak = onSpeak,
        onOpen = { onOpen(doc.id) }
    )
}

@Composable
fun SearchHelplineCard(
    hit: HelplineSearchHit,
    query: String,
    onSpeak: (String) -> Unit = {},
    onOpen: (String) -> Unit
) {
    val entry = hit.entry
    val script = hit.matchedScript
    val subtitle = if (script != null) {
        "${script.situationEn}: ${script.scriptKo}"
    } else {
        entry.descEn
    }
    val extra = if (script != null) {
        "${script.scriptNe} · ${entry.hours}"
    } else {
        "${entry.titleNe} · ${entry.hours}"
    }
    ExtendedCardShell(
        title = "${entry.number} · ${entry.titleKo} (${entry.titleEn})",
        subtitle = subtitle,
        extraLine = extra,
        matchSnippet = hit.matchSnippet,
        query = query,
        speakText = script?.scriptKo ?: entry.titleKo,
        onSpeak = onSpeak,
        onOpen = { onOpen(entry.id) }
    )
}

@Composable
fun SearchVerbTransformerCard(
    hit: VerbTransformerSearchHit,
    query: String,
    onSpeak: (String) -> Unit = {},
    onOpen: (Int, String) -> Unit
) {
    val form = hit.matchedForm
    ExtendedCardShell(
        title = "${hit.verb.dictionary} (${hit.verb.baseMeaningNe}) → ${form.fullForm}",
        subtitle = "${hit.matchedEnding.shortLabelNe} (${hit.matchedEnding.pattern}): ${form.nepali}",
        extraLine = "${form.exampleKo} — ${form.exampleNe}",
        matchSnippet = hit.matchSnippet,
        query = query,
        speakText = form.fullForm,
        onSpeak = onSpeak,
        onOpen = { onOpen(hit.verbIndex, hit.matchedEnding.name) }
    )
}

@Composable
fun SearchPronounUsageCard(
    hit: PronounUsageSearchHit,
    query: String,
    onOpen: (Int) -> Unit
) {
    ExtendedCardShell(
        title = hit.chapter.titleNe,
        subtitle = hit.chapter.subtitleNe,
        extraLine = hit.snippet,
        query = query,
        speakText = null,
        onSpeak = {},
        onOpen = { onOpen(hit.chapterIndex) }
    )
}

@Composable
fun SearchListeningConversationCard(
    hit: ListeningConversationSearchHit,
    query: String,
    onSpeak: (String) -> Unit = {},
    onOpen: (Int, Int) -> Unit
) {
    val line = hit.matchedLine
    val subtitle = if (line != null) {
        val spk = if (line.speaker.isNotBlank()) "${line.speaker}: " else ""
        "$spk${line.korean}"
    } else {
        "${hit.pageLabel} · ${hit.totalLines} lines"
    }
    val extra = line?.english?.takeIf { it.isNotBlank() }
        ?: "Page ${hit.pageNumber} (${hit.pageLabel}) · ${hit.totalLines} lines"
    ExtendedCardShell(
        title = "${hit.lessonTitle} · ${hit.pageLabel}",
        subtitle = subtitle,
        extraLine = extra,
        matchSnippet = hit.matchSnippet,
        query = query,
        speakText = line?.korean,
        onSpeak = onSpeak,
        onOpen = { onOpen(hit.chapterNumber, hit.pageNumber) }
    )
}

@Composable
fun SearchVoiceShadowingCard(
    hit: VoiceShadowingSearchHit,
    query: String,
    onSpeak: (String) -> Unit = {},
    onOpen: (String) -> Unit
) {
    val p = hit.passage
    val badge = listOfNotNull(p.category.label, p.countryTag).joinToString(" · ")
    ExtendedCardShell(
        title = "#${p.number} · ${p.title}",
        subtitle = hit.snippet,
        extraLine = "$badge · ${p.difficulty}",
        query = query,
        speakText = p.sentences.firstOrNull() ?: p.korean,
        onSpeak = onSpeak,
        onOpen = { onOpen(p.id) }
    )
}
