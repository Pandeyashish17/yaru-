package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CultureChapterSummary
import com.example.data.CultureInfoChapter
import com.example.data.CultureInfoRepository
import com.example.data.CultureSentence
import com.example.data.CultureSortMode
import com.example.data.CultureWordBreakdown
import com.example.data.HomeWorkspaceStore
import com.example.data.SmartSortStore
import com.example.ui.components.GrammarMarkdownView
import com.example.ui.components.SortMenuButton
import com.example.util.KoreanVoiceRuntime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private sealed interface CultureListEntry {
    data class SentenceHeader(val sentence: CultureSentence) : CultureListEntry
    data class WordItem(val wordIndex: Int, val entry: CultureWordBreakdown) : CultureListEntry
}

private sealed interface CultureChapterRow {
    data class CategoryHeader(val key: String, val title: String) : CultureChapterRow
    data class Chapter(val summary: CultureChapterSummary) : CultureChapterRow
}

@Composable
fun CultureInfoListScreen(
    onBackClick: () -> Unit,
    onSelectChapter: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler { onBackClick() }

    LaunchedEffect(Unit) {
        HomeWorkspaceStore.recordActivity(
            context = context,
            id = "mod_culture_info",
            title = "Culture & Information",
            subtitle = "60 chapters",
            routeKey = "culture_info_list"
        )
    }

    var sortMode by remember { mutableStateOf(SmartSortStore.getCultureSort(context)) }

    val chapters by produceState<List<CultureChapterSummary>?>(initialValue = null) {
        value = CultureInfoRepository.loadIndex(context)
    }

    val chapterRows by produceState<List<CultureChapterRow>?>(
        initialValue = null,
        chapters,
        sortMode
    ) {
        val loaded = chapters ?: run {
            value = null
            return@produceState
        }
        value = withContext(Dispatchers.Default) {
            val sorted = SmartSortStore.sortCultureChapters(loaded, sortMode)
            if (sortMode == CultureSortMode.BY_CATEGORY) {
                buildList<CultureChapterRow>(sorted.size + 6) {
                    var lastCat: com.example.data.CultureCategory? = null
                    for (ch in sorted) {
                        val cat = SmartSortStore.categoryForCultureChapter(ch.chapterNumber)
                        if (cat != lastCat) {
                            lastCat = cat
                            add(CultureChapterRow.CategoryHeader("cat_${cat.name}", cat.title))
                        }
                        add(CultureChapterRow.Chapter(ch))
                    }
                }
            } else {
                sorted.map { CultureChapterRow.Chapter(it) }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("culture_info_list_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Culture & Information",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            SortMenuButton(
                selected = sortMode,
                options = CultureSortMode.entries,
                labelOf = { it.label },
                onSelect = { mode ->
                    sortMode = mode
                    SmartSortStore.setCultureSort(context, mode)
                },
                testTagPrefix = "culture"
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.8.dp)

        when {
            chapterRows == null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(32.dp))
                }
            }
            chapterRows!!.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No Culture & Information chapters found.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                val rows = chapterRows!!
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(
                        items = rows,
                        key = { row ->
                            when (row) {
                                is CultureChapterRow.CategoryHeader -> row.key
                                is CultureChapterRow.Chapter -> "ch_${row.summary.chapterNumber}"
                            }
                        },
                        contentType = { row ->
                            when (row) {
                                is CultureChapterRow.CategoryHeader -> "culture_cat_header"
                                is CultureChapterRow.Chapter -> "culture_chapter_row"
                            }
                        }
                    ) { row ->
                        when (row) {
                            is CultureChapterRow.CategoryHeader -> {
                                Text(
                                    text = row.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)
                                )
                            }
                            is CultureChapterRow.Chapter -> {
                                val chapter = row.summary
                                val subtitle = buildString {
                                    if (chapter.title.isNotBlank()) append(chapter.title)
                                    if (chapter.titleNepali.isNotBlank()) {
                                        if (isNotEmpty()) append(" · ")
                                        append(chapter.titleNepali)
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = 720.dp)
                                        .clickable { onSelectChapter(chapter.chapterNumber) }
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                        .testTag("culture_info_chapter_${chapter.chapterNumber}")
                                ) {
                                    Text(
                                        text = "Chapter ${chapter.chapterNumber}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (subtitle.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = subtitle,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                    thickness = 0.6.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CultureInfoDetailScreen(
    chapterNumber: Int,
    onBackClick: () -> Unit,
    onOpenPdfPage: (Int) -> Unit = {},
    onOpenGrammarDetail: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeSpeechTag by KoreanVoiceRuntime.activeSpeechTag.collectAsStateWithLifecycle()

    BackHandler { onBackClick() }

    DisposableEffect(Unit) {
        onDispose { KoreanVoiceRuntime.stopAudio() }
    }

    val chapter by produceState<CultureInfoChapter?>(initialValue = null, key1 = chapterNumber) {
        value = CultureInfoRepository.findChapter(context, chapterNumber)
    }

    LaunchedEffect(chapter?.chapterNumber) {
        val loaded = chapter ?: return@LaunchedEffect
        HomeWorkspaceStore.recordActivity(
            context = context,
            id = "culture_ch_${loaded.chapterNumber}",
            title = "Culture · Chapter ${loaded.chapterNumber}",
            subtitle = loaded.title,
            routeKey = "culture_info_detail:${loaded.chapterNumber}"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("culture_info_detail_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Chapter $chapterNumber",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val loadedTitle = chapter?.title.orEmpty()
                if (loadedTitle.isNotBlank()) {
                    val sub = buildString {
                        append(loadedTitle)
                        val nep = chapter?.titleNepali.orEmpty()
                        if (nep.isNotBlank()) append(" ($nep)")
                    }
                    Text(
                        text = sub,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = { onOpenPdfPage(chapterNumber) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("culture_info_open_pdf_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = "Open textbook page",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.8.dp)

        val item = chapter
        if (item == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(32.dp))
            }
        } else {
            val passageSpeechTag = "culture_passage_${item.chapterNumber}"
            val isSpeaking = activeSpeechTag == passageSpeechTag

            val breakdownEntries = remember(item) {
                buildList {
                    if (item.sentences.isNotEmpty()) {
                        val sentenceMap = item.sentences.associateBy { it.index }
                        var lastSent = -1
                        item.words.forEachIndexed { idx, w ->
                            if (w.sentenceIndex > 0 && w.sentenceIndex != lastSent) {
                                lastSent = w.sentenceIndex
                                sentenceMap[w.sentenceIndex]?.let { add(CultureListEntry.SentenceHeader(it)) }
                            }
                            add(CultureListEntry.WordItem(idx + 1, w))
                        }
                    } else {
                        item.words.forEachIndexed { idx, w ->
                            add(CultureListEntry.WordItem(idx + 1, w))
                        }
                    }
                }
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Full Korean Passage card (with TTS play/stop)
                    item(key = "passage_header") {
                        Surface(
                            color = if (isSpeaking) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("culture_info_passage_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Korean Passage",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            if (isSpeaking) {
                                                KoreanVoiceRuntime.stopAudio()
                                            } else {
                                                KoreanVoiceRuntime.speakAtSpeed(
                                                    context = context,
                                                    text = item.koreanPassage,
                                                    highlightTag = passageSpeechTag
                                                )
                                            }
                                        },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("culture_info_speak_btn")
                                    ) {
                                        Icon(
                                            imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = if (isSpeaking) "Stop audio" else "Listen to passage",
                                            tint = if (isSpeaking) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.koreanPassage,
                                    fontSize = 16.5.sp,
                                    lineHeight = 27.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // 2. Word-by-word Nepali overview
                    if (item.wordByWordNepali.isNotBlank()) {
                        item(key = "wbw_nepali") {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("culture_info_wbw_card")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "शब्द-शब्द नेपाली",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = item.wordByWordNepali,
                                        fontSize = 13.5.sp,
                                        lineHeight = 21.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // 3. Heading for sentence-by-sentence breakdown
                    item(key = "breakdown_heading") {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "शब्द विश्लेषण · Word-by-Word Breakdown",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(
                        items = breakdownEntries,
                        key = { entry ->
                            when (entry) {
                                is CultureListEntry.SentenceHeader -> "sent_${entry.sentence.index}"
                                is CultureListEntry.WordItem -> "word_${entry.wordIndex}_${entry.entry.word}"
                            }
                        },
                        contentType = { entry ->
                            when (entry) {
                                is CultureListEntry.SentenceHeader -> "culture_sentence_hdr"
                                is CultureListEntry.WordItem -> "culture_word_item"
                            }
                        }
                    ) { entry ->
                        when (entry) {
                            is CultureListEntry.SentenceHeader -> {
                                val sentTag = "culture_sent_${item.chapterNumber}_${entry.sentence.index}"
                                CultureSentenceHeaderCard(
                                    sentence = entry.sentence,
                                    isSpeaking = activeSpeechTag == sentTag,
                                    onToggleSpeak = {
                                        if (activeSpeechTag == sentTag) {
                                            KoreanVoiceRuntime.stopAudio()
                                        } else {
                                            KoreanVoiceRuntime.speakAtSpeed(
                                                context = context,
                                                text = entry.sentence.korean,
                                                highlightTag = sentTag
                                            )
                                        }
                                    }
                                )
                            }
                            is CultureListEntry.WordItem -> {
                                CultureWordBreakdownCard(
                                    index = entry.wordIndex,
                                    entry = entry.entry,
                                    onOpenGrammarDetail = onOpenGrammarDetail
                                )
                            }
                        }
                    }

                    // 4. End: Full Final Nepali Translation (+ English translation when available)
                    item(key = "nepali_translation") {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("culture_info_translation_card")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Nepali Translation",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                GrammarMarkdownView(
                                    markdown = item.nepaliTranslation
                                )
                                if (item.englishTranslation.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                        thickness = 0.8.dp
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "English Translation",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = item.englishTranslation,
                                        fontSize = 14.sp,
                                        lineHeight = 22.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CultureSentenceHeaderCard(
    sentence: CultureSentence,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit
) {
    Surface(
        color = if (isSpeaking) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .testTag("culture_sentence_header_${sentence.index}")
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "वाक्य ${sentence.index}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onToggleSpeak,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("culture_sentence_speak_${sentence.index}")
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (isSpeaking) "Stop sentence" else "Listen to sentence ${sentence.index}",
                        tint = if (isSpeaking) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = sentence.korean,
                fontSize = 15.5.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (sentence.nepali.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                GrammarMarkdownView(
                    markdown = "**नेपाली:** ${sentence.nepali}",
                    compact = true
                )
            }
            if (sentence.english.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                GrammarMarkdownView(
                    markdown = "**English:** ${sentence.english}",
                    compact = true
                )
            }
        }
    }
}

@Composable
private fun CultureWordBreakdownCard(
    index: Int,
    entry: CultureWordBreakdown,
    onOpenGrammarDetail: (String) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            val meaningPart = entry.nepali.ifBlank { "सन्दर्भ अनुसार अर्थ" }
            val englishSuffix = if (entry.english.isNotBlank()) " *(${entry.english})*" else ""
            GrammarMarkdownView(
                markdown = "**$index. `${entry.word}`** = $meaningPart$englishSuffix",
                compact = true
            )

            // Base dictionary form (मूल रूप) line matching Ch 1-18 markdown style
            if (entry.base.isNotBlank() && (entry.baseNepali.isNotBlank() || entry.base != entry.word)) {
                Spacer(modifier = Modifier.height(5.dp))
                val baseMeaning = buildString {
                    append(entry.baseNepali.ifBlank { meaningPart })
                    if (entry.baseEnglish.isNotBlank()) append(" (${entry.baseEnglish})")
                }
                GrammarMarkdownView(
                    markdown = "- **मूल रूप:** `${entry.base}` = $baseMeaning",
                    compact = true
                )
            }

            if (entry.morphemes.isNotEmpty()) {
                val linkedIdsShown = HashSet<String>()
                entry.morphemes.forEach { m ->
                    Spacer(modifier = Modifier.height(4.dp))
                    val line = buildString {
                        append("- **`${m.token}`**")
                        if (m.meaning.isNotBlank()) append(" = ${m.meaning}")
                        if (m.explanation.isNotBlank()) append(": ${m.explanation}")
                    }
                    GrammarMarkdownView(markdown = line, compact = true)
                    if (m.grammarId.isNotBlank() && linkedIdsShown.add(m.grammarId)) {
                        val tag = if (m.isParticle) {
                            "culture_particle_link_${index}"
                        } else {
                            "culture_grammar_link_${index}"
                        }
                        CultureGrammarGuideLink(
                            label = "Open guide: ${m.grammarTitle.ifBlank { m.token }} →",
                            testTag = tag,
                            onClick = { onOpenGrammarDetail(m.grammarId) }
                        )
                    }
                }
            } else {
                if (entry.particle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    GrammarMarkdownView(
                        markdown = "- **Particle `${entry.particle}`**: ${entry.particleNote}",
                        compact = true
                    )
                    if (entry.particleGrammarId.isNotBlank()) {
                        CultureGrammarGuideLink(
                            label = "Open guide: ${entry.particleGrammarTitle.ifBlank { entry.particle }} →",
                            testTag = "culture_particle_link_${index}",
                            onClick = { onOpenGrammarDetail(entry.particleGrammarId) }
                        )
                    }
                }

                if (entry.grammar.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    GrammarMarkdownView(
                        markdown = "- **Grammar `${entry.grammar}`**: ${entry.grammarNote}",
                        compact = true
                    )
                    if (entry.grammarId.isNotBlank()) {
                        CultureGrammarGuideLink(
                            label = "Open guide: ${entry.grammarTitle.ifBlank { entry.grammar }} →",
                            testTag = "culture_grammar_link_${index}",
                            onClick = { onOpenGrammarDetail(entry.grammarId) }
                        )
                    }
                }
            }

            if (entry.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                GrammarMarkdownView(
                    markdown = "- **नोट:** ${entry.note}",
                    compact = true
                )
            }
        }
    }
}

@Composable
private fun CultureGrammarGuideLink(
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
