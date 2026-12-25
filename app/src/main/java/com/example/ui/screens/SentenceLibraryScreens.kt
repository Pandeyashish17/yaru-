package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.HomeWorkspaceStore
import com.example.data.SentenceLibraryEntry
import com.example.data.SentenceLibraryRepository
import com.example.data.SentenceLibrarySummary
import com.example.data.SentenceSortMode
import com.example.data.SmartReviewStore
import com.example.data.SmartSortStore
import com.example.ui.components.GrammarMarkdownView
import com.example.ui.components.PersonalNoteSection
import com.example.ui.components.SortMenuButton
import com.example.ui.components.rememberPersistentLazyListState
import com.example.util.KoreanVoiceRuntime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Clean, flat Sentence Library list — no category pills, no grammar tags, no clutter.
 * Shows every sentence directly with search.
 */
@Composable
fun SentenceLibraryScreen(
    onBackClick: () -> Unit,
    onOpenSentence: (sentenceId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler { onBackClick() }

    var rawQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(SmartSortStore.getSentenceSort(context)) }

    LaunchedEffect(Unit) {
        HomeWorkspaceStore.recordActivity(
            context = context,
            id = "mod_sentence_library",
            title = "Sentence Library",
            subtitle = "",
            routeKey = "sentence_library"
        )
    }

    LaunchedEffect(rawQuery) {
        if (rawQuery.isBlank()) {
            debouncedQuery = ""
        } else {
            delay(250L)
            debouncedQuery = rawQuery.trim()
        }
    }

    val allEntries by produceState<List<SentenceLibrarySummary>?>(initialValue = null) {
        value = SentenceLibraryRepository.loadSummaries(context)
    }

    val visibleEntries by produceState<List<SentenceLibrarySummary>?>(
        initialValue = null,
        allEntries,
        debouncedQuery,
        sortMode
    ) {
        val list = allEntries ?: run {
            value = null
            return@produceState
        }
        value = withContext(Dispatchers.Default) {
            val filtered = if (debouncedQuery.isBlank()) {
                list
            } else {
                SentenceLibraryRepository.searchSummaries(list, debouncedQuery)
            }
            SmartSortStore.sortSentences(filtered, sortMode)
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
            SortMenuButton(
                selected = sortMode,
                options = SentenceSortMode.entries,
                labelOf = { it.label },
                onSelect = { mode ->
                    sortMode = mode
                    SmartSortStore.setSentenceSort(context, mode)
                },
                testTagPrefix = "sentence"
            )
        }

        OutlinedTextField(
            value = rawQuery,
            onValueChange = { rawQuery = it },
            singleLine = true,
            placeholder = { Text("Search sentences...") },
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
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("sentence_lib_search_input")
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.8.dp)

        val entries = visibleEntries
        when {
            entries == null -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
                }
            }
            entries.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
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
                val listState = rememberPersistentLazyListState(
                    key = "sentence_lib_${sortMode.name}",
                    isReady = entries.isNotEmpty(),
                    itemCount = entries.size
                )
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    itemsIndexed(
                        items = entries,
                        key = { _, item -> item.id },
                        contentType = { _, _ -> "sentence_item" }
                    ) { idx, item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenSentence(item.id) }
                                .padding(horizontal = 18.dp, vertical = 14.dp)
                                .testTag("sentence_lib_item_${item.id}")
                        ) {
                            Text(
                                text = item.korean,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground,
                                lineHeight = 23.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.nepali,
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 19.sp
                            )
                        }
                        if (idx < entries.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                thickness = 0.7.dp,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Clean, calm sentence lesson view — highlights the whole sentence only while speaking,
 * with zero extra pills or clutter.
 */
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
    val activeSpeechTag by KoreanVoiceRuntime.activeSpeechTag.collectAsStateWithLifecycle()

    LaunchedEffect(entry) {
        val e = entry ?: return@LaunchedEffect
        HomeWorkspaceStore.recordActivity(
            context = context,
            id = "sentence_${e.id}",
            title = e.korean.take(28),
            subtitle = "",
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
                text = "Sentence",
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
                            secondary = e.grammar.ifBlank { e.english }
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
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
            }
        } else {
            val tag = "sent_${item.id}"
            val isSpeakingThis = activeSpeechTag == tag

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSpeakingThis) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    Color.Transparent
                                }
                            )
                            .padding(
                                horizontal = if (isSpeakingThis) 10.dp else 0.dp,
                                vertical = 6.dp
                            ),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = item.korean,
                            fontSize = 22.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSpeakingThis) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onBackground
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            onClick = {
                                if (isSpeakingThis) {
                                    KoreanVoiceRuntime.stopAudio()
                                } else {
                                    KoreanVoiceRuntime.speakAtSpeed(
                                        context = context,
                                        text = item.korean,
                                        highlightTag = tag
                                    )
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sentence_detail_listen_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isSpeakingThis) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = if (isSpeakingThis) "Stop" else "Listen",
                                    tint = if (isSpeakingThis) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.8.dp)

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
