package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MimeticIdiomItem
import com.example.data.MimeticIdiomsGuideLoader
import com.example.data.ProverbCategory
import com.example.data.ProverbEntry
import com.example.data.ProverbsRepository
import com.example.data.StudyProgressStore
import com.example.data.TenseDataLoader
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.LongPressSaveTip
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.rememberAppHaptics
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class ExpressionHubTab(val label: String, val testTagSuffix: String) {
    ALL("All", "all"),
    MIMETIC("Mimetic", "mimetic"),
    BODY_IDIOMS("Body Idioms", "body_idioms"),
    PROVERBS("Proverbs", "proverbs"),
    FOUR_CHAR_IDIOMS("4-Char Idioms", "four_char")
}

private data class ExpressionsBundle(
    val mimeticAndBody: List<MimeticIdiomItem>,
    val proverbsAndIdioms: List<ProverbEntry>
)

@Composable
fun ExpressionsHubScreen(
    viewModel: GrammarViewModel,
    onSelectMimeticItem: (Int) -> Unit,
    onBackClick: () -> Unit,
    initialTab: ExpressionHubTab = ExpressionHubTab.ALL,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    val appHaptics = rememberAppHaptics()
    val bundle by produceState<ExpressionsBundle?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            ExpressionsBundle(
                mimeticAndBody = MimeticIdiomsGuideLoader.loadItems(context),
                proverbsAndIdioms = ProverbsRepository.loadEntries(context)
            )
        }
    }

    var selectedTab by rememberSaveable(initialTab) { mutableStateOf(initialTab) }
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var expandedProverbId by remember {
        mutableStateOf(StudyProgressStore.getString(context, "proverbs_expanded_id", ""))
    }
    var pendingScrollId by remember {
        mutableStateOf(StudyProgressStore.getString(context, "proverbs_scroll_target_id", ""))
    }

    val listState = rememberLazyListState()
    val query = searchQuery.trim()

    val filteredMimetic = remember(bundle, query) {
        val src = bundle?.mimeticAndBody.orEmpty().filter { it.category.equals("Mimetic", ignoreCase = true) }
        if (query.isEmpty()) src else src.filter { it.matchesQuery(query) }
    }
    val filteredBodyIdioms = remember(bundle, query) {
        val src = bundle?.mimeticAndBody.orEmpty().filter { !it.category.equals("Mimetic", ignoreCase = true) }
        if (query.isEmpty()) src else src.filter { it.matchesQuery(query) }
    }
    val filteredProverbs = remember(bundle, query) {
        val src = bundle?.proverbsAndIdioms.orEmpty().filter { it.category == ProverbCategory.PROVERB }
        if (query.isEmpty()) src else src.filter { it.matchesQuery(query) }
    }
    val filteredFourChar = remember(bundle, query) {
        val src = bundle?.proverbsAndIdioms.orEmpty().filter { it.category == ProverbCategory.IDIOM }
        if (query.isEmpty()) src else src.filter { it.matchesQuery(query) }
    }

    val totalCount = filteredMimetic.size + filteredBodyIdioms.size + filteredProverbs.size + filteredFourChar.size

    // Scroll & expand when launched from a saved proverb/4-char idiom bookmark.
    LaunchedEffect(bundle, pendingScrollId) {
        val loaded = bundle ?: return@LaunchedEffect
        val target = pendingScrollId
        if (target.isEmpty()) return@LaunchedEffect
        val match = loaded.proverbsAndIdioms.firstOrNull { it.id == target }
        if (match != null) {
            val neededTab = when {
                selectedTab == ExpressionHubTab.ALL -> ExpressionHubTab.ALL
                match.category == ProverbCategory.IDIOM -> ExpressionHubTab.FOUR_CHAR_IDIOMS
                else -> ExpressionHubTab.PROVERBS
            }
            if (selectedTab != neededTab) selectedTab = neededTab
            expandedProverbId = target
            StudyProgressStore.putString(context, "proverbs_expanded_id", target)
            val scrollIndex = when (neededTab) {
                ExpressionHubTab.PROVERBS -> filteredProverbs.indexOfFirst { it.id == target }
                ExpressionHubTab.FOUR_CHAR_IDIOMS -> filteredFourChar.indexOfFirst { it.id == target }
                else -> {
                    val before = 1 +
                        (if (filteredMimetic.isNotEmpty()) 1 + filteredMimetic.size else 0) +
                        (if (filteredBodyIdioms.isNotEmpty()) 1 + filteredBodyIdioms.size else 0)
                    if (match.category == ProverbCategory.PROVERB) {
                        val idx = filteredProverbs.indexOfFirst { it.id == target }
                        if (idx >= 0) before + 1 + idx else -1
                    } else {
                        val provBlock = if (filteredProverbs.isNotEmpty()) 1 + filteredProverbs.size else 0
                        val idx = filteredFourChar.indexOfFirst { it.id == target }
                        if (idx >= 0) before + provBlock + 1 + idx else -1
                    }
                }
            }
            if (scrollIndex >= 0) {
                listState.scrollToItem(scrollIndex)
            }
        }
        pendingScrollId = ""
        StudyProgressStore.putString(context, "proverbs_scroll_target_id", "")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "속담 · 관용어 · 의성어",
            onBackClick = onBackClick,
            backTestTag = "expressions_back_btn"
        ) {
            IconButton(
                onClick = {
                    val next = !showSearch
                    showSearch = next
                    if (!next && searchQuery.isNotEmpty()) searchQuery = ""
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("expressions_search_toggle_btn")
            ) {
                Icon(
                    imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = if (showSearch) "Close search" else "Search expressions",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = showSearch,
            enter = AppMotionSpecs.expandFadeIn(reduceMotion),
            exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Search Korean, Nepali, or English...",
                            color = MinimalTextMuted,
                            fontSize = 14.sp
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MinimalTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("expressions_search_clear_btn")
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
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MinimalBorder,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .testTag("expressions_search_input")
                )
            }
        }

        // Scrollable filter tabs with dynamic counts
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(
                    items = ExpressionHubTab.entries,
                    key = { it.name },
                    contentType = { "expression_tab" }
                ) { tab ->
                    val count = when (tab) {
                        ExpressionHubTab.ALL -> totalCount
                        ExpressionHubTab.MIMETIC -> filteredMimetic.size
                        ExpressionHubTab.BODY_IDIOMS -> filteredBodyIdioms.size
                        ExpressionHubTab.PROVERBS -> filteredProverbs.size
                        ExpressionHubTab.FOUR_CHAR_IDIOMS -> filteredFourChar.size
                    }
                    val isSelected = selectedTab == tab
                    val tabInteraction = remember { MutableInteractionSource() }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MinimalBorder
                            }
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minHeight = 40.dp)
                            .pressScale(tabInteraction, pressedScale = 0.95f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(
                                interactionSource = tabInteraction,
                                indication = LocalIndication.current
                            ) {
                                appHaptics.tap()
                                selectedTab = tab
                            }
                            .testTag("expressions_tab_${tab.testTagSuffix}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "${tab.label} ($count)",
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (bundle == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.5.dp
                )
            }
        } else {
            val activeCount = when (selectedTab) {
                ExpressionHubTab.ALL -> totalCount
                ExpressionHubTab.MIMETIC -> filteredMimetic.size
                ExpressionHubTab.BODY_IDIOMS -> filteredBodyIdioms.size
                ExpressionHubTab.PROVERBS -> filteredProverbs.size
                ExpressionHubTab.FOUR_CHAR_IDIOMS -> filteredFourChar.size
            }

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
                        .widthIn(max = 760.dp)
                        .testTag("expressions_hub_list"),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    if (selectedTab == ExpressionHubTab.ALL ||
                        selectedTab == ExpressionHubTab.PROVERBS ||
                        selectedTab == ExpressionHubTab.FOUR_CHAR_IDIOMS
                    ) {
                        item(key = "expressions_tip", contentType = "tip") {
                            LongPressSaveTip(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (activeCount == 0) {
                        item(key = "expressions_empty", contentType = "empty") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 48.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "No matching expressions",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Try a different Korean, Nepali, or English keyword.",
                                    fontSize = 13.5.sp,
                                    color = MinimalTextMuted
                                )
                            }
                        }
                    } else {
                        val showHeaders = selectedTab == ExpressionHubTab.ALL

                        if ((selectedTab == ExpressionHubTab.ALL || selectedTab == ExpressionHubTab.MIMETIC) &&
                            filteredMimetic.isNotEmpty()
                        ) {
                            if (showHeaders) {
                                expressionSectionHeader(listState, "header_mimetic", "Mimetic · 의성어 · 의태어", filteredMimetic.size)
                            }
                            mimeticItemsBlock(
                                listState = listState,
                                items = filteredMimetic,
                                viewModel = viewModel,
                                onSelectMimeticItem = onSelectMimeticItem
                            )
                        }

                        if ((selectedTab == ExpressionHubTab.ALL || selectedTab == ExpressionHubTab.BODY_IDIOMS) &&
                            filteredBodyIdioms.isNotEmpty()
                        ) {
                            if (showHeaders) {
                                expressionSectionHeader(listState, "header_body_idioms", "Body Idioms · 신체 관용어", filteredBodyIdioms.size)
                            }
                            mimeticItemsBlock(
                                listState = listState,
                                items = filteredBodyIdioms,
                                viewModel = viewModel,
                                onSelectMimeticItem = onSelectMimeticItem
                            )
                        }

                        if ((selectedTab == ExpressionHubTab.ALL || selectedTab == ExpressionHubTab.PROVERBS) &&
                            filteredProverbs.isNotEmpty()
                        ) {
                            if (showHeaders) {
                                expressionSectionHeader(listState, "header_proverbs", "Proverbs · 속담", filteredProverbs.size)
                            }
                            proverbItemsBlock(
                                listState = listState,
                                items = filteredProverbs,
                                expandedId = expandedProverbId,
                                onToggle = { id ->
                                    val nextId = if (expandedProverbId == id) "" else id
                                    expandedProverbId = nextId
                                    StudyProgressStore.putString(context, "proverbs_expanded_id", nextId)
                                },
                                onSpeak = { viewModel.speakKorean(it) }
                            )
                        }

                        if ((selectedTab == ExpressionHubTab.ALL || selectedTab == ExpressionHubTab.FOUR_CHAR_IDIOMS) &&
                            filteredFourChar.isNotEmpty()
                        ) {
                            if (showHeaders) {
                                expressionSectionHeader(listState, "header_four_char", "4-Char Idioms · 사자성어", filteredFourChar.size)
                            }
                            proverbItemsBlock(
                                listState = listState,
                                items = filteredFourChar,
                                expandedId = expandedProverbId,
                                onToggle = { id ->
                                    val nextId = if (expandedProverbId == id) "" else id
                                    expandedProverbId = nextId
                                    StudyProgressStore.putString(context, "proverbs_expanded_id", nextId)
                                },
                                onSpeak = { viewModel.speakKorean(it) }
                            )
                        }
                    }

                    item(key = "expressions_bottom_space") {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

private fun LazyListScope.expressionSectionHeader(
    listState: androidx.compose.foundation.lazy.LazyListState,
    key: String,
    title: String,
    count: Int
) {
    item(key = key) {
        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, key)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "$count",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MinimalTextMuted
                )
            }
            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
        }
    }
}

private fun LazyListScope.mimeticItemsBlock(
    listState: androidx.compose.foundation.lazy.LazyListState,
    items: List<MimeticIdiomItem>,
    viewModel: GrammarViewModel,
    onSelectMimeticItem: (Int) -> Unit
) {
    items(items = items, key = { "mimetic_${it.id}" }) { item ->
        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "mimetic_${item.id}")) {
            MimeticIdiomRow(
                item = item,
                onSpeak = {
                    val speakable = TenseDataLoader.extractSpeakableKorean(item.expression)
                    if (speakable.isNotEmpty()) viewModel.speakKorean(speakable)
                },
                onClick = { onSelectMimeticItem(item.index) }
            )
            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
        }
    }
}

private fun LazyListScope.proverbItemsBlock(
    listState: androidx.compose.foundation.lazy.LazyListState,
    items: List<ProverbEntry>,
    expandedId: String,
    onToggle: (String) -> Unit,
    onSpeak: (String) -> Unit
) {
    items(items = items, key = { "proverb_${it.id}" }) { item ->
        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "proverb_${item.id}")) {
            ProverbAccordionItem(
                item = item,
                isExpanded = expandedId == item.id,
                onToggle = { onToggle(item.id) },
                onSpeak = onSpeak
            )
            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
        }
    }
}

private fun MimeticIdiomItem.matchesQuery(q: String): Boolean =
    expression.contains(q, ignoreCase = true) ||
        english.contains(q, ignoreCase = true) ||
        nepali.contains(q, ignoreCase = true) ||
        situation.contains(q, ignoreCase = true) ||
        examples.any { ex ->
            ex.korean.contains(q, ignoreCase = true) ||
                ex.english.contains(q, ignoreCase = true) ||
                ex.nepali.contains(q, ignoreCase = true)
        }

private fun ProverbEntry.matchesQuery(q: String): Boolean =
    korean.contains(q, ignoreCase = true) ||
        literalMeaning.contains(q, ignoreCase = true) ||
        nepaliMeaning.contains(q, ignoreCase = true) ||
        nepaliMessage.contains(q, ignoreCase = true) ||
        englishMeaning.contains(q, ignoreCase = true) ||
        examples.any { ex ->
            ex.korean.contains(q, ignoreCase = true) ||
                ex.english.contains(q, ignoreCase = true) ||
                ex.nepali.contains(q, ignoreCase = true)
        }
