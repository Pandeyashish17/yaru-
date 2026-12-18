package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CollocationGroup
import com.example.data.HanjaRootEntry
import com.example.data.KoreanNepaliExample
import com.example.data.OthersContentLoader
import com.example.data.StudyProgressStore
import com.example.ui.GrammarViewModel
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.rememberPersistentScrollState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HanjaRootsScreen(
    onOpenRoot: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val roots by produceState<List<HanjaRootEntry>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadHanjaRoots(context) }
    }
    var searchOpen by remember {
        mutableStateOf(StudyProgressStore.getBoolean(context, "hanja_search_open", false))
    }
    var searchQuery by remember {
        mutableStateOf(StudyProgressStore.getString(context, "hanja_query", ""))
    }

    val filtered = remember(roots, searchQuery) {
        val list = roots.orEmpty()
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) list
        else list.filter { r ->
            r.syllable.lowercase().contains(q) ||
                r.meaningNepali.lowercase().contains(q) ||
                r.meaningEnglish.lowercase().contains(q) ||
                r.words.any { it.korean.lowercase().contains(q) || it.nepali.lowercase().contains(q) }
        }
    }

    val listState = rememberPersistentLazyListState(
        key = "hanja_list",
        isReady = roots != null,
        itemCount = filtered.size
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Hanja Word Roots (한자어)",
            onBackClick = onBackClick,
            backTestTag = "hanja_roots_back_btn"
        ) {
            IconButton(
                onClick = {
                    val nextOpen = !searchOpen
                    if (!nextOpen) {
                        searchQuery = ""
                        StudyProgressStore.putString(context, "hanja_query", "")
                    }
                    searchOpen = nextOpen
                    StudyProgressStore.putBoolean(context, "hanja_search_open", nextOpen)
                },
                modifier = Modifier.size(48.dp).testTag("hanja_search_toggle")
            ) {
                Icon(
                    imageVector = if (searchOpen) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        AnimatedVisibility(visible = searchOpen) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    StudyProgressStore.putString(context, "hanja_query", it)
                },
                placeholder = { Text("Search e.g. 학, 실, 학교") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("hanja_search_input")
            )
        }
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (roots == null) {
            CenteredLoader(Modifier.weight(1f))
        } else {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filtered, key = { it.id }) { root ->
                        MinimalListNavigationRow(
                            title = "${root.syllable} (${root.hanja}) — ${root.meaningEnglish}",
                            secondary = "${root.words.size} words · ${root.meaningNepali}",
                            testTag = "hanja_row_${root.id}",
                            onClick = { onOpenRoot(root.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HanjaRootDetailScreen(
    rootId: String,
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val roots by produceState<List<HanjaRootEntry>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadHanjaRoots(context) }
    }
    var activeIndex by remember(rootId) {
        mutableIntStateOf(StudyProgressStore.getInt(context, "hanja_active_idx_$rootId", -1))
    }
    val resolvedIndex = remember(roots, rootId, activeIndex) {
        val list = roots.orEmpty()
        if (list.isEmpty()) 0
        else if (activeIndex in list.indices) activeIndex
        else list.indexOfFirst { it.id == rootId }.coerceAtLeast(0)
    }
    val root = roots?.getOrNull(resolvedIndex)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = if (root != null) "${root.syllable} (${root.hanja})" else "Hanja Root",
            onBackClick = onBackClick,
            backTestTag = "hanja_detail_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (roots == null) {
            CenteredLoader(Modifier.weight(1f))
        } else if (root != null) {
            val detailListState = rememberPersistentLazyListState(
                key = "hanja_detail_${root.id}",
                isReady = true,
                itemCount = 1 + root.words.size
            )
            CleanProgressHeader(
                currentIndex = resolvedIndex,
                total = roots!!.size,
                label = root.meaningEnglish
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = detailListState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item(key = "hanja_header_${root.id}") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 20.dp, vertical = 20.dp)
                        ) {
                            Text(
                                text = "${root.syllable}  ${root.hanja}",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${root.meaningNepali} · ${root.meaningEnglish}",
                                fontSize = 15.5.sp,
                                color = MinimalTextSecondary
                            )
                        }
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                    }

                    items(root.words, key = { "${root.id}_${it.korean}" }) { w ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable { viewModel.speakKorean(w.korean) }
                                .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = w.korean,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = w.nepali,
                                    fontSize = 13.5.sp,
                                    color = MinimalTextSecondary
                                )
                            }
                            IconButton(
                                onClick = { viewModel.speakKorean(w.korean) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Speak ${w.korean}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                    }
                }
            }

            FocusedPagerFooter(
                currentIndex = resolvedIndex,
                total = roots!!.size,
                onPrevious = {
                    if (resolvedIndex > 0) {
                        val next = resolvedIndex - 1
                        activeIndex = next
                        StudyProgressStore.putInt(context, "hanja_active_idx_$rootId", next)
                    }
                },
                onNext = {
                    if (resolvedIndex < roots!!.lastIndex) {
                        val next = resolvedIndex + 1
                        activeIndex = next
                        StudyProgressStore.putInt(context, "hanja_active_idx_$rootId", next)
                    }
                },
                prevTag = "hanja_prev_btn",
                nextTag = "hanja_next_btn"
            )
        }
    }
}

@Composable
fun CollocationsScreen(
    onOpenGroup: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val groups by produceState<List<CollocationGroup>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadCollocations(context) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Verb-Noun Pairs (표현 짝)",
            onBackClick = onBackClick,
            backTestTag = "collocations_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (groups == null) {
            CenteredLoader(Modifier.weight(1f))
        } else {
            val listState = rememberPersistentLazyListState(
                key = "colloc_list",
                isReady = true,
                itemCount = groups!!.size
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(groups!!, key = { it.id }) { grp ->
                        MinimalListNavigationRow(
                            title = grp.verb,
                            secondary = "${grp.items.size} pairs · ${grp.nepaliTitle}",
                            testTag = "collocation_row_${grp.id}",
                            onClick = { onOpenGroup(grp.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CollocationDetailScreen(
    groupId: String,
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val groups by produceState<List<CollocationGroup>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadCollocations(context) }
    }
    val group = remember(groups, groupId) { groups?.firstOrNull { it.id == groupId } }

    var cardMode by remember(groupId) {
        mutableStateOf(StudyProgressStore.getBoolean(context, "colloc_mode_$groupId", true))
    }
    var currentIndex by remember(groupId) {
        mutableIntStateOf(StudyProgressStore.getInt(context, "colloc_idx_$groupId", 0))
    }

    val updateCardMode: (Boolean) -> Unit = { next ->
        cardMode = next
        StudyProgressStore.putBoolean(context, "colloc_mode_$groupId", next)
    }
    val updateIndex: (Int) -> Unit = { next ->
        currentIndex = next
        StudyProgressStore.putInt(context, "colloc_idx_$groupId", next)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = group?.verb ?: "Verb-Noun Pairs",
            onBackClick = onBackClick,
            backTestTag = "collocation_detail_back_btn"
        ) {
            if (group != null && group.items.isNotEmpty()) {
                IconButton(
                    onClick = { updateCardMode(!cardMode) },
                    modifier = Modifier.size(48.dp).testTag("collocation_mode_toggle")
                ) {
                    Icon(
                        imageVector = if (cardMode) Icons.AutoMirrored.Filled.FormatListBulleted else Icons.Default.Style,
                        contentDescription = if (cardMode) "List view" else "Card view",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (groups == null) {
            CenteredLoader(Modifier.weight(1f))
        } else if (group != null && group.items.isNotEmpty()) {
            val safeIndex = currentIndex.coerceIn(0, group.items.lastIndex)
            if (cardMode) {
                val item = group.items[safeIndex]
                val allExamples = remember(item) {
                    buildList {
                        if (item.exampleKorean.isNotBlank()) {
                            add(KoreanNepaliExample(item.exampleKorean, item.exampleNepali))
                        }
                        addAll(item.examples)
                    }
                }

                CleanProgressHeader(
                    currentIndex = safeIndex,
                    total = group.items.size,
                    label = item.english
                )

                val cardScrollState = rememberPersistentScrollState(
                    key = "colloc_card_${groupId}_$safeIndex",
                    isReady = true
                )

                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 700.dp)
                            .verticalScroll(cardScrollState)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MinimalBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.phrase,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { viewModel.speakKorean(item.phrase) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Listen phrase",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Text(
                                    text = item.nepali,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (allExamples.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MinimalBorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)) {
                                    allExamples.forEachIndexed { idx, ex ->
                                        CleanExampleRow(
                                            korean = ex.korean,
                                            nepali = ex.nepali,
                                            onSpeak = { viewModel.speakKorean(ex.korean) }
                                        )
                                        if (idx < allExamples.lastIndex) {
                                            HorizontalDivider(
                                                color = MinimalBorderSubtle,
                                                thickness = 1.dp,
                                                modifier = Modifier.padding(horizontal = 12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                FocusedPagerFooter(
                    currentIndex = safeIndex,
                    total = group.items.size,
                    onPrevious = { if (safeIndex > 0) updateIndex(safeIndex - 1) },
                    onNext = { if (safeIndex < group.items.lastIndex) updateIndex(safeIndex + 1) },
                    prevTag = "collocation_prev_btn",
                    nextTag = "collocation_next_btn"
                )
            } else {
                val listState = rememberPersistentLazyListState(
                    key = "colloc_list_$groupId",
                    isReady = true,
                    itemCount = group.items.size
                )
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        itemsIndexed(group.items, key = { idx, it -> "${idx}_${it.phrase}" }) { idx, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable {
                                        updateIndex(idx)
                                        updateCardMode(true)
                                    }
                                    .padding(start = 20.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = item.phrase,
                                        fontSize = 16.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${item.nepali} (${item.english})",
                                        fontSize = 13.5.sp,
                                        color = MinimalTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.speakKorean(item.exampleKorean) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Speak",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}
