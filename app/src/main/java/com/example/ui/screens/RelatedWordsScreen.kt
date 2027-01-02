package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HomeWorkspaceStore
import com.example.data.RelatedWordEntry
import com.example.data.RelatedWordFilter
import com.example.data.RelatedWordsRepository
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.ui.components.SavedBookmarkIconButton
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.depthScrollItem
import com.example.ui.components.depthScrollViewport
import com.example.ui.components.rememberDepthScrollViewport
import com.example.ui.components.rememberNavLazyListState
import com.example.ui.components.rememberNavState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.KoreanVoiceRuntime
import kotlinx.coroutines.delay
import kotlin.random.Random

private enum class RelatedWordsTab(val label: String) {
    STUDY("Study"),
    QUIZ("Quiz")
}

private fun RelatedWordFilter.compactLabel(): String = when (this) {
    RelatedWordFilter.ALL -> "All"
    RelatedWordFilter.COLLOCATIONS -> "Phrases"
    RelatedWordFilter.CATEGORIES -> "Groups"
}

@Composable
fun RelatedWordsScreen(
    initialEntryNumber: Int = -1,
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

    LaunchedEffect(Unit) {
        HomeWorkspaceStore.recordActivity(
            context = context,
            id = "mod_related_words",
            title = "관계 있는 (Related Words)",
            subtitle = "694 word associations",
            routeKey = "related_words"
        )
    }

    var activeTab by rememberNavState("related_words_tab") { RelatedWordsTab.STUDY }
    var rawQuery by rememberNavState("related_words_raw_query") { "" }
    var debouncedQuery by rememberNavState("related_words_debounced_query") { "" }
    var selectedFilter by rememberNavState("related_words_filter") { RelatedWordFilter.ALL }
    var blindAnswerMode by rememberNavState("related_words_blind_mode") { false }
    var revealedInBlindMode by rememberNavState("related_words_revealed_blind") { emptySet<Int>() }
    var expandedNumber by rememberNavState<Int?>("related_words_expanded_number") {
        if (initialEntryNumber > 0) initialEntryNumber else null
    }

    LaunchedEffect(rawQuery) {
        if (rawQuery.isBlank()) {
            debouncedQuery = ""
        } else if (rawQuery.trim() != debouncedQuery) {
            delay(180L)
            debouncedQuery = rawQuery.trim()
        }
    }

    val allEntries by produceState<List<RelatedWordEntry>?>(initialValue = null, context) {
        value = RelatedWordsRepository.loadAll(context)
    }

    val filteredEntries = remember(allEntries, selectedFilter, debouncedQuery) {
        allEntries?.let { list ->
            RelatedWordsRepository.filterEntries(list, selectedFilter, debouncedQuery)
        }
    }

    val listState = rememberNavLazyListState(
        key = "related_words_list",
        isReady = allEntries != null,
        itemCount = filteredEntries?.size ?: 0
    )
    var scrolledToInitial by rememberNavState("related_words_scrolled_initial") { false }
    LaunchedEffect(filteredEntries, initialEntryNumber) {
        val list = filteredEntries ?: return@LaunchedEffect
        if (initialEntryNumber > 0 && !scrolledToInitial) {
            val idx = list.indexOfFirst { it.number == initialEntryNumber }
            if (idx >= 0) {
                scrolledToInitial = true
                listState.scrollToItem(idx)
            }
        }
    }
    var lastFilterKey by rememberNavState("related_words_last_filter_key") { "$selectedFilter|$debouncedQuery" }
    LaunchedEffect(selectedFilter, debouncedQuery) {
        val currentKey = "$selectedFilter|$debouncedQuery"
        if (lastFilterKey != currentKey) {
            lastFilterKey = currentKey
            if (initialEntryNumber <= 0 || scrolledToInitial) {
                listState.scrollToItem(0)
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
        // Minimal Monochrome Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    KoreanVoiceRuntime.stopAudio()
                    onBackClick()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("related_words_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "관계 있는",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = when {
                    allEntries == null -> "Loading..."
                    activeTab == RelatedWordsTab.STUDY && filteredEntries != null ->
                        "${filteredEntries.size} sets"
                    else -> "${allEntries?.size ?: 0} sets"
                }
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MinimalTextMuted,
                    maxLines = 1
                )
            }

            // Quiet underline mode toggle right in the header row for zero vertical bloat
            Row(verticalAlignment = Alignment.CenterVertically) {
                RelatedWordsTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { activeTab = tab }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("related_words_tab_${tab.name.lowercase()}")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = tab.label,
                                fontSize = 13.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onBackground
                                } else {
                                    MinimalTextMuted
                                }
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .width(if (selected) 20.dp else 0.dp)
                                    .height(2.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.onBackground
                                        else Color.Transparent
                                    )
                            )
                        }
                    }
                }

                if (activeTab == RelatedWordsTab.STUDY) {
                    IconButton(
                        onClick = {
                            blindAnswerMode = !blindAnswerMode
                            revealedInBlindMode = emptySet()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("related_words_blind_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (blindAnswerMode) {
                                Icons.Outlined.VisibilityOff
                            } else {
                                Icons.Outlined.Visibility
                            },
                            contentDescription = if (blindAnswerMode) "Show all answers" else "Hide answers for self-test",
                            tint = if (blindAnswerMode) {
                                MaterialTheme.colorScheme.onBackground
                            } else {
                                MinimalTextMuted
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Compact Search + Minimal Filter Row (Study mode only; Quiz gets maximum breathing room)
        if (activeTab == RelatedWordsTab.STUDY) {
            OutlinedTextField(
                value = rawQuery,
                onValueChange = { rawQuery = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Search Korean, meaning, or #number",
                        fontSize = 14.sp,
                        color = MinimalTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MinimalTextMuted,
                        modifier = Modifier.size(19.dp)
                    )
                },
                trailingIcon = {
                    if (rawQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { rawQuery = "" },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = MinimalTextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MinimalBorderSubtle,
                    focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 2.dp, bottom = 6.dp)
                    .testTag("related_words_search_input")
            )
        }

        // Sleek low-profile filter pills (48dp touch target, ~34dp visual pill height)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("related_words_filter_row"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(
                items = RelatedWordFilter.entries,
                key = { it.name }
            ) { filter ->
                val isSelected = selectedFilter == filter
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            selectedFilter = filter
                        }
                        .testTag("related_filter_${filter.name.lowercase()}")
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onBackground
                        } else {
                            Color.Transparent
                        },
                        border = if (isSelected) {
                            null
                        } else {
                            BorderStroke(1.dp, MinimalBorderSubtle)
                        }
                    ) {
                        Text(
                            text = filter.compactLabel(),
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.background
                            } else {
                                MinimalTextSecondary
                            },
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(color = MinimalBorderSubtle.copy(alpha = 0.6f), thickness = 0.7.dp)

        val entries = filteredEntries
        when {
            allEntries == null || entries == null -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(26.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
            entries.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching words found.",
                        fontSize = 14.sp,
                        color = MinimalTextMuted
                    )
                }
            }
            activeTab == RelatedWordsTab.STUDY -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp)
                            .testTag("related_words_list"),
                        contentPadding = PaddingValues(bottom = 32.dp)
                    ) {
                        itemsIndexed(
                            items = entries,
                            key = { idx, entry -> "${idx}_${entry.number}" }
                        ) { idx, entry ->
                            val isExpanded = expandedNumber == entry.number
                            val isAnswerVisible = !blindAnswerMode || entry.number in revealedInBlindMode
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, "${idx}_${entry.number}")
                            ) {
                                RelatedWordStudyRow(
                                    entry = entry,
                                    isExpanded = isExpanded,
                                    isAnswerVisible = isAnswerVisible,
                                    onRowClick = {
                                        if (blindAnswerMode && entry.number !in revealedInBlindMode) {
                                            revealedInBlindMode = revealedInBlindMode + entry.number
                                        } else {
                                            expandedNumber = if (isExpanded) null else entry.number
                                        }
                                    },
                                    onSpeak = { text -> KoreanVoiceRuntime.speak(context, text) }
                                )
                                if (idx < entries.lastIndex) {
                                    HorizontalDivider(
                                        color = MinimalBorderSubtle.copy(alpha = 0.5f),
                                        thickness = 0.6.dp,
                                        modifier = Modifier.padding(horizontal = 20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                val allList = allEntries.orEmpty()
                val quizEntries = remember(allList, selectedFilter) {
                    RelatedWordsRepository.filterEntries(allList, selectedFilter, "")
                }
                RelatedWordsQuizPane(
                    entries = quizEntries,
                    allEntries = allList,
                    onSpeak = { text -> KoreanVoiceRuntime.speak(context, text) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun RelatedWordStudyRow(
    entry: RelatedWordEntry,
    isExpanded: Boolean,
    isAnswerVisible: Boolean,
    onRowClick: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val clueSummary = remember(entry) {
        entry.words.joinToString("  ·  ") { it.korean }
    }
    val answerMeaning = remember(entry) {
        listOf(entry.correctAnswer.nepali, entry.correctAnswer.english)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
    }
    val savedItem = remember(entry) {
        UniversalSavedItem(
            id = "gwange:${entry.number}",
            sourceLabel = "관계 있는",
            primaryKo = entry.correctAnswer.korean,
            meaningEn = entry.correctAnswer.english,
            meaningNe = entry.correctAnswer.nepali,
            extraNote = entry.words.joinToString(" · ") { it.korean },
            speakText = entry.correctAnswer.korean,
            routeKey = "related_words"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRowClick)
            .padding(start = 20.dp, end = 6.dp, top = 14.dp, bottom = 14.dp)
            .testTag("related_words_item_${entry.number}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Plain, box-free clue words line with quiet index
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "#${entry.number}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MinimalTextMuted
                    )
                    Text(
                        text = clueSummary,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp
                    )
                }

                // Connecting answer — bold and clean
                if (isAnswerVisible) {
                    Text(
                        text = entry.correctAnswer.korean,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        lineHeight = 24.sp
                    )
                    if (answerMeaning.isNotBlank()) {
                        Text(
                            text = answerMeaning,
                            fontSize = 13.sp,
                            color = MinimalTextSecondary,
                            lineHeight = 18.sp,
                            maxLines = if (isExpanded) 4 else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = "Tap to reveal connecting word & meanings",
                        fontSize = 13.sp,
                        fontStyle = FontStyle.Italic,
                        color = MinimalTextMuted,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Quiet right-side icons keeping full 48dp touch targets
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onSpeak(entry.correctAnswer.korean) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("related_words_speak_ans_${entry.number}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Speak ${entry.correctAnswer.korean}",
                        tint = MinimalTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
                SavedBookmarkIconButton(
                    item = savedItem,
                    testTag = "related_words_save_${entry.number}"
                )
            }
        }

        // Smooth expandable word-by-word meanings & example phrases — completely flat and uncluttered
        AnimatedVisibility(
            visible = isExpanded && isAnswerVisible,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                HorizontalDivider(
                    color = MinimalBorderSubtle.copy(alpha = 0.45f),
                    thickness = 0.6.dp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                entry.words.forEach { clue ->
                    val meaning = listOf(clue.nepali, clue.english)
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSpeak(clue.phrase?.korean ?: clue.korean) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = clue.korean,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (meaning.isNotBlank()) {
                                Text(
                                    text = meaning,
                                    fontSize = 12.5.sp,
                                    color = MinimalTextSecondary,
                                    lineHeight = 17.sp
                                )
                            }
                            clue.phrase?.let { p ->
                                Text(
                                    text = p.korean,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                                val phraseMeaning = listOf(p.nepali, p.english)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · ")
                                if (phraseMeaning.isNotBlank()) {
                                    Text(
                                        text = phraseMeaning,
                                        fontSize = 12.sp,
                                        color = MinimalTextMuted,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = { onSpeak(clue.phrase?.korean ?: clue.korean) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Speak ${clue.korean}",
                                tint = MinimalTextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RelatedWordsQuizPane(
    entries: List<RelatedWordEntry>,
    allEntries: List<RelatedWordEntry>,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    if (entries.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "No quiz sets for this filter.",
                fontSize = 14.sp,
                color = MinimalTextMuted
            )
        }
        return
    }

    var shuffleSeed by remember(entries.size) { mutableLongStateOf(1L) }
    val deck = remember(entries, shuffleSeed) {
        if (shuffleSeed == 1L) entries else entries.shuffled(Random(shuffleSeed))
    }

    var questionIdx by remember(deck) { mutableIntStateOf(0) }
    var selectedAnswerKo by remember(questionIdx, deck) { mutableStateOf<String?>(null) }
    var showHints by remember { mutableStateOf(false) }
    var answeredCount by remember(shuffleSeed) { mutableIntStateOf(0) }
    var correctCount by remember(shuffleSeed) { mutableIntStateOf(0) }

    val currentEntry = deck[questionIdx.coerceIn(0, deck.lastIndex)]
    val options = remember(currentEntry.number, shuffleSeed) {
        RelatedWordsRepository.generateQuizOptions(
            target = currentEntry,
            allEntries = allEntries,
            seed = currentEntry.number.toLong() * 31L + shuffleSeed
        )
    }

    val quizScrollState = rememberScrollState()
    val depthHost = rememberDepthScrollViewport(quizScrollState)

    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .depthScrollViewport(depthHost)
                .verticalScroll(quizScrollState)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // One quiet status row
            Row(
                modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${questionIdx + 1} / ${deck.size}  ·  Score $correctCount/$answeredCount",
                    fontSize = 12.5.sp,
                    color = MinimalTextMuted
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = { showHints = !showHints },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("related_quiz_hints_btn")
                    ) {
                        Text(
                            text = if (showHints) "Hide hints" else "Hints",
                            fontSize = 12.5.sp,
                            color = if (showHints) {
                                MaterialTheme.colorScheme.onBackground
                            } else {
                                MinimalTextMuted
                            }
                        )
                    }
                    IconButton(
                        onClick = { shuffleSeed += 1L },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("related_quiz_shuffle_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shuffle,
                            contentDescription = "Shuffle questions",
                            tint = MinimalTextMuted,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Open, box-free prompt area with calm whitespace
            Text(
                text = "다음 단어와 관계 있는 것은?",
                fontSize = 13.5.sp,
                color = MinimalTextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                currentEntry.words.forEachIndexed { idx, clue ->
                    if (idx > 0) {
                        Text(
                            text = "·",
                            fontSize = 22.sp,
                            color = MinimalTextMuted,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSpeak(clue.korean) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = clue.korean,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            val isAnswered = selectedAnswerKo != null
            if (showHints || isAnswered) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    currentEntry.words.forEach { clue ->
                        val meaning = listOf(clue.nepali, clue.english)
                            .filter { it.isNotBlank() }
                            .joinToString(" · ")
                        val line = buildString {
                            append(clue.korean)
                            if (meaning.isNotBlank()) append(" — ").append(meaning)
                            if (isAnswered && clue.phrase != null) {
                                append("  (${clue.phrase.korean})")
                            }
                        }
                        Text(
                            text = line,
                            fontSize = 12.5.sp,
                            color = MinimalTextSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // 4 clean, flat answer rows
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                options.forEachIndexed { oIdx, option ->
                    val isThisSelected = selectedAnswerKo == option.korean
                    val isThisCorrect = option.korean == currentEntry.correctAnswer.korean

                    val borderColor = when {
                        !isAnswered -> MinimalBorderSubtle
                        isThisCorrect -> MaterialTheme.colorScheme.onBackground
                        isThisSelected -> MaterialTheme.colorScheme.error
                        else -> MinimalBorderSubtle.copy(alpha = 0.45f)
                    }
                    val containerColor = when {
                        !isAnswered -> Color.Transparent
                        isThisCorrect -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        isThisSelected -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                        else -> Color.Transparent
                    }

                    Surface(
                        onClick = {
                            if (!isAnswered) {
                                selectedAnswerKo = option.korean
                                answeredCount += 1
                                if (isThisCorrect) correctCount += 1
                            } else {
                                onSpeak(option.korean)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = containerColor,
                        border = BorderStroke(if (isAnswered && (isThisCorrect || isThisSelected)) 1.5.dp else 1.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollItem(depthHost)
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("related_quiz_option_$oIdx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isAnswered && isThisCorrect) {
                                            MaterialTheme.colorScheme.onBackground
                                        } else {
                                            Color.Transparent
                                        }
                                    )
                            ) {
                                if (isAnswered && isThisCorrect) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Correct answer",
                                        tint = MaterialTheme.colorScheme.background,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else if (isAnswered && isThisSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Selected incorrect answer",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${oIdx + 1}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MinimalTextMuted
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.korean,
                                    fontSize = 16.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isAnswered && !isThisCorrect && !isThisSelected) {
                                        MinimalTextMuted
                                    } else {
                                        MaterialTheme.colorScheme.onBackground
                                    }
                                )
                                if (isAnswered) {
                                    val optMeaning = listOf(option.nepali, option.english)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" · ")
                                    if (optMeaning.isNotBlank()) {
                                        Text(
                                            text = optMeaning,
                                            fontSize = 12.5.sp,
                                            color = MinimalTextSecondary,
                                            lineHeight = 17.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isAnswered) {
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = {
                        questionIdx = if (questionIdx < deck.lastIndex) questionIdx + 1 else 0
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onBackground,
                        contentColor = MaterialTheme.colorScheme.background
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .depthScrollItem(depthHost)
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("related_quiz_next_btn")
                ) {
                    Text(
                        text = if (questionIdx < deck.lastIndex) "Next" else "Restart",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
