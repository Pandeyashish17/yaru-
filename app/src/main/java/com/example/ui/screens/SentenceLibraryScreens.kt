package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.HomeWorkspaceStore
import com.example.data.ReviewRating
import com.example.data.SentenceBatchInfo
import com.example.data.SentenceLibraryEntry
import com.example.data.SentenceLibraryRepository
import com.example.data.SmartReviewStore
import com.example.ui.components.GrammarMarkdownView
import com.example.ui.components.HighlightedKoreanText
import com.example.ui.components.KoreanDictationDiffView
import com.example.ui.components.PersonalNoteSection
import com.example.ui.components.isDictationExactMatch
import com.example.util.KoreanVoiceRuntime
import kotlinx.coroutines.delay

@Composable
fun SentenceLibraryScreen(
    onBackClick: () -> Unit,
    onOpenSentence: (sentenceId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler { onBackClick() }

    val batches = remember { SentenceLibraryRepository.getBatches(context) }
    var selectedBatch by remember { mutableStateOf<SentenceBatchInfo?>(batches.firstOrNull()) }
    var rawQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        HomeWorkspaceStore.recordActivity(
            context = context,
            id = "mod_sentence_library",
            title = "Sentence Library",
            subtitle = "${SentenceLibraryRepository.getTotalCount(context)} sentences",
            routeKey = "sentence_library"
        )
    }

    LaunchedEffect(rawQuery) {
        delay(250L)
        debouncedQuery = rawQuery.trim()
    }

    val loadedEntries by produceState<List<SentenceLibraryEntry>?>(
        initialValue = null,
        selectedBatch,
        debouncedQuery
    ) {
        value = if (debouncedQuery.isNotBlank()) {
            // Search across ALL batches when user types a query
            val all = SentenceLibraryRepository.loadAll(context)
            SentenceLibraryRepository.searchInList(all, debouncedQuery)
        } else {
            val batch = selectedBatch
            if (batch != null) {
                SentenceLibraryRepository.loadBatch(context, batch.file)
            } else {
                emptyList()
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
                    .testTag("sentence_lib_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Sentence Library",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = rawQuery,
            onValueChange = { rawQuery = it },
            singleLine = true,
            placeholder = { Text("Search Korean, Nepali, or grammar...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (rawQuery.isNotEmpty()) {
                    IconButton(onClick = { rawQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("sentence_lib_search_input")
        )

        if (debouncedQuery.isBlank() && batches.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                batches.forEach { batch ->
                    val active = selectedBatch?.id == batch.id
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(36.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { selectedBatch = batch }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Text(
                                text = batch.title,
                                fontSize = 12.5.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.height(6.dp))
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.8.dp)

        val entries = loadedEntries
        when {
            entries == null -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
                }
            }
            entries.isEmpty() -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching sentences.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    itemsIndexed(
                        items = entries,
                        key = { _, item -> item.id }
                    ) { idx, item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenSentence(item.id) }
                                .padding(horizontal = 16.dp, vertical = 13.dp)
                                .testTag("sentence_lib_item_${item.id}")
                        ) {
                            Text(
                                text = item.korean,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground,
                                lineHeight = 22.sp
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = item.nepali,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 18.sp
                            )
                            if (item.grammar.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.grammar,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (idx < entries.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                thickness = 0.7.dp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SentenceDetailScreen(
    sentenceId: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler {
        KoreanVoiceRuntime.stopAudio()
        onBackClick()
    }

    DisposableEffect(Unit) {
        onDispose { KoreanVoiceRuntime.stopAudio() }
    }

    val entry by produceState<SentenceLibraryEntry?>(initialValue = null, sentenceId) {
        value = SentenceLibraryRepository.findById(context, sentenceId)
    }
    val wordHighlight by KoreanVoiceRuntime.wordHighlight.collectAsStateWithLifecycle()
    var loopEnabled by remember { mutableStateOf(false) }
    var dictationOpen by remember(sentenceId) { mutableStateOf(false) }
    var dictationInput by remember(sentenceId) { mutableStateOf("") }
    var dictationChecked by remember(sentenceId) { mutableStateOf(false) }

    LaunchedEffect(entry) {
        val e = entry ?: return@LaunchedEffect
        HomeWorkspaceStore.recordActivity(
            context = context,
            id = "sentence_${e.id}",
            title = e.korean.take(28),
            subtitle = e.category,
            routeKey = "sentence_detail:${e.id}"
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
                onClick = {
                    KoreanVoiceRuntime.stopAudio()
                    onBackClick()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("sentence_detail_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = entry?.category ?: "Sentence",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            entry?.let { e ->
                IconButton(
                    onClick = {
                        SmartReviewStore.ensureQueued(
                            context = context,
                            id = "sentence:${e.id}",
                            type = "sentence",
                            korean = e.korean,
                            answer = e.nepali,
                            secondary = e.grammar
                        )
                        Toast.makeText(context, "Added to Smart Review", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sentence_detail_review_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkAdd,
                        contentDescription = "Add to Smart Review",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.8.dp)

        val item = entry
        if (item == null) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
            }
        } else {
            val tag = "sent_${item.id}"
            val isSpeakingThis = wordHighlight.isSpeaking && wordHighlight.activeTag == tag

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    HighlightedKoreanText(
                        text = item.korean,
                        tag = tag,
                        highlight = wordHighlight,
                        fontSize = 22.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    // Compact action row: Listen | Loop | Dictation
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = {
                                if (isSpeakingThis) {
                                    KoreanVoiceRuntime.stopAudio()
                                } else {
                                    KoreanVoiceRuntime.speakAtSpeed(
                                        context = context,
                                        text = item.korean,
                                        highlightTag = tag,
                                        loop = loopEnabled
                                    )
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSpeakingThis) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("sentence_detail_listen_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSpeakingThis) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Listen",
                                    tint = if (isSpeakingThis) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isSpeakingThis) "Stop" else "Listen",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSpeakingThis) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                val next = !loopEnabled
                                loopEnabled = next
                                KoreanVoiceRuntime.setLooping(next)
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (loopEnabled) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("sentence_detail_loop_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Repeat,
                                    contentDescription = "Loop",
                                    tint = if (loopEnabled) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "Loop",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (loopEnabled) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            onClick = { dictationOpen = !dictationOpen },
                            shape = RoundedCornerShape(10.dp),
                            color = if (dictationOpen) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("sentence_detail_dictation_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Dictation",
                                    tint = if (dictationOpen) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = "Dictation",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (dictationOpen) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (dictationOpen) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = dictationInput,
                                onValueChange = {
                                    dictationInput = it
                                    if (dictationChecked) dictationChecked = false
                                },
                                placeholder = { Text("Type the Korean sentence...") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Surface(
                                onClick = {
                                    dictationChecked = true
                                    val ok = isDictationExactMatch(item.korean, dictationInput)
                                    SmartReviewStore.recordResult(
                                        context = context,
                                        id = "sentence:${item.id}",
                                        type = "dictation",
                                        korean = item.korean,
                                        answer = item.nepali,
                                        rating = if (ok) ReviewRating.GOOD else ReviewRating.AGAIN,
                                        secondary = item.grammar
                                    )
                                },
                                enabled = dictationInput.isNotBlank(),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                                ) {
                                    Text(
                                        text = "Check",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                            if (dictationChecked) {
                                KoreanDictationDiffView(expected = item.korean, typed = dictationInput)
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.8.dp)

                    // Pre-written Markdown explanation in simple Nepali (rendered cleanly with GrammarMarkdownView)
                    GrammarMarkdownView(
                        markdown = item.markdown,
                        onSpeakKorean = { text -> KoreanVoiceRuntime.speak(context, text) }
                    )

                    PersonalNoteSection(noteKey = "sentence:${item.id}")
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
