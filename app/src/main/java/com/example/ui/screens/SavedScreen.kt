package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.data.UniversalSavedStore
import com.example.model.GrammarItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.MinimalWordItem
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.launch
import kotlin.random.Random

private enum class StudyDeckFilter(val label: String) {
    ALL("All"),
    WORDS("Words"),
    GRAMMAR("Grammar"),
    OTHER("Other")
}

private data class StudyDeckCard(
    val id: String,
    val group: StudyDeckFilter,
    val sourceLabel: String,
    val frontKo: String,
    val meaningEn: String,
    val meaningNe: String,
    val extraNote: String,
    val speakText: String
)

@Composable
fun SavedScreen(
    viewModel: GrammarViewModel,
    onNavigateToGrammarDetail: (GrammarItem) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensureGrammarLoaded() }

    val context = LocalContext.current
    val allWords by viewModel.allVocabularyWords.collectAsStateWithLifecycle()
    val allGrammar by viewModel.allItems.collectAsStateWithLifecycle()
    val universalSaved by viewModel.universalSavedItems.collectAsStateWithLifecycle()

    val savedWords = remember(allWords) { allWords.filter { it.isBookmarked } }
    val savedGrammar = remember(allGrammar) { allGrammar.filter { it.isBookmarked } }

    var selectedTab by remember {
        mutableIntStateOf(StudyProgressStore.getInt(context, "saved_tab", 0).coerceIn(0, 3))
    }
    var showAllMeanings by remember { mutableStateOf(StudyProgressStore.getBoolean(context, "saved_show_all", false)) }
    var expandedWordIds by remember { mutableStateOf(StudyProgressStore.getStringSet(context, "saved_expanded_words")) }
    var expandedGrammarId by remember { mutableStateOf(StudyProgressStore.getStringOrNull(context, "saved_expanded_grammar")) }
    var showAddCustomDialog by remember { mutableStateOf(false) }

    val totalSavedCount = savedWords.size + savedGrammar.size + universalSaved.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Minimal Top Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 14.dp, start = 12.dp, end = 12.dp, bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("saved_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Saved (보관함)",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$totalSavedCount saved · Press & hold anywhere to save",
                                fontSize = 11.5.sp,
                                color = MinimalTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (selectedTab == 1 && savedWords.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        val nextShow = !showAllMeanings
                                        showAllMeanings = nextShow
                                        StudyProgressStore.putBoolean(context, "saved_show_all", nextShow)
                                        val nextExpanded = if (nextShow) savedWords.map { it.id }.toSet() else emptySet()
                                        expandedWordIds = nextExpanded
                                        StudyProgressStore.putStringSet(context, "saved_expanded_words", nextExpanded)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (showAllMeanings) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (showAllMeanings) "Hide" else "Meanings",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { showAddCustomDialog = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("saved_add_custom_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add custom saved item",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Four quiet tabs: Deck, Words, Grammar, Other
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            divider = { HorizontalDivider(color = MinimalBorderSubtle) },
            indicator = { tabPositions ->
                if (selectedTab < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = MaterialTheme.colorScheme.onSurface,
                        height = 2.dp
                    )
                }
            }
        ) {
            val tabLabels = listOf(
                "Deck ($totalSavedCount)" to "saved_tab_deck",
                "Words (${savedWords.size})" to "saved_tab_words",
                "Grammar (${savedGrammar.size})" to "saved_tab_grammar",
                "Other (${universalSaved.size})" to "saved_tab_other"
            )
            tabLabels.forEachIndexed { index, (label, tag) ->
                Tab(
                    selected = selectedTab == index,
                    onClick = {
                        selectedTab = index
                        StudyProgressStore.putInt(context, "saved_tab", index)
                    },
                    text = {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == index) MaterialTheme.colorScheme.onSurface else MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag(tag)
                )
            }
        }

        when (selectedTab) {
            0 -> {
                val deckCards = remember(savedWords, savedGrammar, universalSaved) {
                    buildList {
                        savedWords.forEach { w ->
                            add(
                                StudyDeckCard(
                                    id = "word:${w.id}",
                                    group = StudyDeckFilter.WORDS,
                                    sourceLabel = "Word",
                                    frontKo = w.koreanRaw,
                                    meaningEn = w.englishMeaning,
                                    meaningNe = w.nepaliMeaning,
                                    extraNote = w.notes,
                                    speakText = w.koreanRaw
                                )
                            )
                        }
                        savedGrammar.forEach { g ->
                            val firstExample = g.examples.firstOrNull()?.let { "${it.korean} — ${it.nepali}" } ?: ""
                            add(
                                StudyDeckCard(
                                    id = "grammar:${g.id}",
                                    group = StudyDeckFilter.GRAMMAR,
                                    sourceLabel = "Grammar · ${g.category}",
                                    frontKo = g.koreanWord,
                                    meaningEn = g.primaryEnglishMeaning.ifBlank {
                                        com.example.ui.components.stripMarkdownToPlainPreview(g.explanation, 140)
                                    },
                                    meaningNe = g.primaryNepaliMeaning,
                                    extraNote = firstExample.ifBlank {
                                        com.example.ui.components.stripMarkdownToPlainPreview(g.explanation, 160)
                                    },
                                    speakText = g.koreanWord
                                )
                            )
                        }
                        universalSaved.forEach { u ->
                            add(
                                StudyDeckCard(
                                    id = "uni:${u.id}",
                                    group = StudyDeckFilter.OTHER,
                                    sourceLabel = u.sourceLabel,
                                    frontKo = u.primaryKo,
                                    meaningEn = u.meaningEn,
                                    meaningNe = u.meaningNe,
                                    extraNote = u.extraNote,
                                    speakText = u.speakText
                                )
                            )
                        }
                    }
                }
                SavedStudyDeckContent(
                    allCards = deckCards,
                    onSpeak = { viewModel.speakKorean(it) },
                    onAddCustom = { showAddCustomDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }

            1 -> {
                val listState = rememberPersistentLazyListState(
                    key = "saved_list_words",
                    isReady = true,
                    itemCount = savedWords.size
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        if (savedWords.isEmpty()) {
                            item {
                                SavedEmptyNotice(
                                    message = "No saved words yet.\nTap the bookmark icon or press & hold any word across the app."
                                )
                            }
                        } else {
                            items(savedWords, key = { it.id }) { word ->
                                val isExpanded = showAllMeanings || expandedWordIds.contains(word.id)
                                MinimalWordItem(
                                    word = word,
                                    isExpanded = isExpanded,
                                    onToggleExpand = {
                                        val next = if (expandedWordIds.contains(word.id)) {
                                            expandedWordIds - word.id
                                        } else {
                                            expandedWordIds + word.id
                                        }
                                        expandedWordIds = next
                                        StudyProgressStore.putStringSet(context, "saved_expanded_words", next)
                                    },
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onToggleBookmark = { viewModel.toggleWordBookmark(it) }
                                )
                                HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                            }
                        }
                    }
                }
            }

            2 -> {
                val listState = rememberPersistentLazyListState(
                    key = "saved_list_grammar",
                    isReady = true,
                    itemCount = savedGrammar.size
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        if (savedGrammar.isEmpty()) {
                            item {
                                SavedEmptyNotice(
                                    message = "No saved grammar patterns yet.\nTap the bookmark icon or press & hold grammar items to save them."
                                )
                            }
                        } else {
                            items(savedGrammar, key = { it.id }) { item ->
                                val isExpanded = expandedGrammarId == item.id
                                MinimalGrammarItem(
                                    item = item,
                                    isExpanded = isExpanded,
                                    onToggleExpand = {
                                        val next = if (isExpanded) null else item.id
                                        expandedGrammarId = next
                                        if (next != null) {
                                            StudyProgressStore.putString(context, "saved_expanded_grammar", next)
                                        } else {
                                            StudyProgressStore.remove(context, "saved_expanded_grammar")
                                        }
                                    },
                                    onNavigateToDetail = {
                                        viewModel.selectItemForDetail(item)
                                        onNavigateToGrammarDetail(item)
                                    },
                                    onToggleBookmark = { viewModel.toggleBookmark(item) }
                                )
                                HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                            }
                        }
                    }
                }
            }

            else -> {
                val listState = rememberPersistentLazyListState(
                    key = "saved_list_other",
                    isReady = true,
                    itemCount = universalSaved.size
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        if (universalSaved.isEmpty()) {
                            item {
                                SavedEmptyNotice(
                                    message = "Nothing saved here yet.\nPress & hold any book word, phrase, proverb, safety sign, bill, helpline, or sign anywhere in the app to save it — or tap + to add your own."
                                )
                            }
                        } else {
                            items(universalSaved, key = { it.id }) { item ->
                                UniversalSavedRow(
                                    item = item,
                                    onSpeak = { viewModel.speakKorean(it) },
                                    onRemove = { UniversalSavedStore.removeById(context, item.id) }
                                )
                                HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddCustomDialog) {
        AddCustomSavedDialog(
            onDismiss = { showAddCustomDialog = false },
            onSave = { ko, en, ne, note ->
                UniversalSavedStore.saveCustom(
                    context = context,
                    primaryKo = ko,
                    meaningEn = en,
                    meaningNe = ne,
                    extraNote = note
                )
                showAddCustomDialog = false
            }
        )
    }
}

@Composable
private fun SavedStudyDeckContent(
    allCards: List<StudyDeckCard>,
    onSpeak: (String) -> Unit,
    onAddCustom: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeFilter by remember { mutableStateOf(StudyDeckFilter.ALL) }
    var shuffleSeed by remember { mutableLongStateOf(0L) }
    var meaningFirst by remember { mutableStateOf(false) }

    val filteredCards = remember(allCards, activeFilter, shuffleSeed) {
        val base = if (activeFilter == StudyDeckFilter.ALL) {
            allCards
        } else {
            allCards.filter { it.group == activeFilter }
        }
        if (shuffleSeed == 0L) base else base.shuffled(Random(shuffleSeed))
    }

    if (allCards.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 360.dp)
            ) {
                Text(
                    text = "Your Study Deck is quiet and empty.",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Press & hold any word, phrase, proverb, bill, helpline, or sign anywhere in the app to add it here — or tap + to create your own card.",
                    fontSize = 13.5.sp,
                    color = MinimalTextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { onAddCustom() }
                ) {
                    Text(
                        text = "+ Add Custom Card",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                    )
                }
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { filteredCards.size.coerceAtLeast(1) })
    val scope = rememberCoroutineScope()

    LaunchedEffect(filteredCards.size, activeFilter, shuffleSeed) {
        if (pagerState.currentPage >= filteredCards.size && filteredCards.isNotEmpty()) {
            pagerState.scrollToPage(0)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Filter strip + shuffle / direction controls (no timers, no scores)
        val presentGroups = remember(allCards) {
            listOf(StudyDeckFilter.ALL) + StudyDeckFilter.entries.filter { f ->
                f != StudyDeckFilter.ALL && allCards.any { it.group == f }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                if (presentGroups.size > 2) {
                    items(presentGroups, key = { it.name }) { filter ->
                        val count = if (filter == StudyDeckFilter.ALL) {
                            allCards.size
                        } else {
                            allCards.count { it.group == filter }
                        }
                        val selected = activeFilter == filter
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.onBackground else MinimalBorderSubtle
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { activeFilter = filter }
                                .testTag("deck_filter_${filter.name.lowercase()}")
                        ) {
                            Text(
                                text = "${filter.label} ($count)",
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = { meaningFirst = !meaningFirst },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("deck_direction_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = if (meaningFirst) "Switch to Korean front" else "Switch to Meaning front",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = {
                    shuffleSeed = if (shuffleSeed == 0L) System.currentTimeMillis() else System.currentTimeMillis() + 1L
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("deck_shuffle_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle deck",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (filteredCards.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No cards in this filter.",
                    fontSize = 14.sp,
                    color = MinimalTextMuted
                )
            }
        } else {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                pageSpacing = 14.dp,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("study_deck_pager")
            ) { page ->
                val card = filteredCards[page]
                QuietFlipCard(
                    card = card,
                    meaningFirst = meaningFirst,
                    isCurrentPage = pagerState.currentPage == page,
                    onSpeak = onSpeak
                )
            }

            // Minimal footer navigation without scores or timers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                        scope.launch { pagerState.animateScrollToPage(prev) }
                    },
                    enabled = pagerState.currentPage > 0,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("deck_prev_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Previous card",
                        tint = if (pagerState.currentPage > 0) MaterialTheme.colorScheme.onSurface else MinimalTextMuted
                    )
                }

                Text(
                    text = "${pagerState.currentPage + 1} / ${filteredCards.size}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MinimalTextSecondary,
                    modifier = Modifier.testTag("deck_counter_label")
                )

                IconButton(
                    onClick = {
                        val next = (pagerState.currentPage + 1).coerceAtMost(filteredCards.lastIndex)
                        scope.launch { pagerState.animateScrollToPage(next) }
                    },
                    enabled = pagerState.currentPage < filteredCards.lastIndex,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("deck_next_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Next card",
                        tint = if (pagerState.currentPage < filteredCards.lastIndex) MaterialTheme.colorScheme.onSurface else MinimalTextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun QuietFlipCard(
    card: StudyDeckCard,
    meaningFirst: Boolean,
    isCurrentPage: Boolean,
    onSpeak: (String) -> Unit
) {
    var flipped by remember(card.id, isCurrentPage) { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "deck_flip_rotation"
    )
    val showingBack = rotation >= 90f

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.2.dp, MinimalBorderSubtle),
            tonalElevation = 1.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .heightIn(min = 280.dp, max = 460.dp)
                .graphicsLayer {
                    rotationY = rotation
                    cameraDistance = 14f * density
                }
                .clip(RoundedCornerShape(24.dp))
                .clickable { flipped = !flipped }
                .testTag("study_deck_card_${card.id}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (showingBack) {
                            rotationY = 180f
                        }
                    }
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val showKoreanFace = if (meaningFirst) showingBack else !showingBack

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick = { onSpeak(card.speakText) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("deck_speak_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Listen",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Scrollable middle face so long examples/notes never clip or overlap header/footer
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (showKoreanFace) {
                        Text(
                            text = card.frontKo,
                            fontSize = if (card.frontKo.length > 24) 20.sp else 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            lineHeight = 32.sp
                        )
                        if (showingBack && card.extraNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = card.extraNote,
                                fontSize = 13.5.sp,
                                color = MinimalTextSecondary,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            )
                        }
                    } else {
                        if (showingBack) {
                            Text(
                                text = card.frontKo,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MinimalTextMuted,
                                textAlign = TextAlign.Center,
                                lineHeight = 21.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                        if (card.meaningEn.isNotBlank()) {
                            Text(
                                text = card.meaningEn,
                                fontSize = if (card.meaningEn.length > 48) 16.sp else 19.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                lineHeight = 25.sp
                            )
                        }
                        if (card.meaningNe.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = card.meaningNe,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MinimalTextSecondary,
                                textAlign = TextAlign.Center,
                                lineHeight = 23.sp
                            )
                        }
                        if (card.extraNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = card.extraNote,
                                fontSize = 13.sp,
                                color = MinimalTextMuted,
                                textAlign = TextAlign.Center,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }

                // Bottom quiet hint
                Text(
                    text = if (flipped) "Tap to flip back · Swipe for next" else "Tap card to reveal · Swipe for next",
                    fontSize = 11.5.sp,
                    color = MinimalTextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun UniversalSavedRow(
    item: UniversalSavedItem,
    onSpeak: (String) -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp)
            .testTag("universal_saved_row_${item.id}"),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.primaryKo,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 23.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (item.meaningEn.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.meaningEn,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = MinimalTextSecondary
                )
            }
            if (item.meaningNe.isNotBlank()) {
                Text(
                    text = item.meaningNe,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MinimalTextMuted
                )
            }
            if (item.extraNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.extraNote,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = MinimalTextMuted,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        IconButton(
            onClick = { onSpeak(item.speakText) },
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "Listen",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }

        IconButton(
            onClick = onRemove,
            modifier = Modifier
                .size(48.dp)
                .testTag("remove_universal_${item.id}")
        ) {
            Icon(
                imageVector = Icons.Default.Bookmark,
                contentDescription = "Remove from saved",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun SavedEmptyNotice(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(36.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            fontSize = 14.sp,
            color = MinimalTextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
    }
}

@Composable
private fun AddCustomSavedDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var korean by remember { mutableStateOf("") }
    var english by remember { mutableStateOf("") }
    var nepali by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Save Custom Card",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = korean,
                    onValueChange = { korean = it },
                    label = { Text("Korean word / phrase") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = english,
                    onValueChange = { english = it },
                    label = { Text("English meaning") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nepali,
                    onValueChange = { nepali = it },
                    label = { Text("Nepali meaning (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note / example (optional)") },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (korean.isNotBlank()) {
                        onSave(korean, english, nepali, note)
                    }
                },
                enabled = korean.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
