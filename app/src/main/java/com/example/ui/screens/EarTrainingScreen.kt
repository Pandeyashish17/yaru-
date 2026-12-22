package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import com.example.data.EarPairGroup
import com.example.data.EarTrainingCategory
import com.example.data.EarTrainingRepository
import com.example.data.StudyProgressStore
import com.example.ui.GrammarViewModel
import com.example.ui.components.VoiceSpeedTopButton
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorderSubtle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class EarScreenMode(val label: String) {
    DRILL("Drill"),
    LIBRARY("Pairs")
}

@Composable
fun EarTrainingScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val loadedGroups by produceState<List<EarPairGroup>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            EarTrainingRepository.loadGroups(context)
        }
    }

    var pendingScrollId by remember {
        mutableStateOf(StudyProgressStore.getString(context, "ear_training_scroll_target_id", ""))
    }
    var selectedMode by remember {
        val raw = StudyProgressStore.getString(context, "ear_training_mode", EarScreenMode.DRILL.name)
        val initial = if (pendingScrollId.isNotEmpty()) {
            EarScreenMode.LIBRARY
        } else {
            EarScreenMode.entries.firstOrNull { it.name == raw } ?: EarScreenMode.DRILL
        }
        mutableStateOf(initial)
    }

    var selectedCategory by remember {
        val raw = StudyProgressStore.getString(context, "ear_library_category", "")
        mutableStateOf(if (raw.isBlank()) null else EarTrainingCategory.fromId(raw))
    }
    var showSearch by remember {
        mutableStateOf(StudyProgressStore.getBoolean(context, "ear_library_search_open", false))
    }
    var searchQuery by remember {
        mutableStateOf(StudyProgressStore.getString(context, "ear_library_query", ""))
    }
    var expandedId by remember {
        mutableStateOf(StudyProgressStore.getString(context, "ear_training_expanded_id", ""))
    }

    val allGroups = loadedGroups.orEmpty()
    val filteredGroups = remember(allGroups, selectedCategory, searchQuery) {
        val catFiltered = if (selectedCategory == null) {
            allGroups
        } else {
            allGroups.filter { it.category == selectedCategory }
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            catFiltered
        } else {
            catFiltered.filter { g ->
                g.title.contains(q, ignoreCase = true) ||
                    g.contrastLabel.contains(q, ignoreCase = true) ||
                    g.tipEnglish.contains(q, ignoreCase = true) ||
                    g.tipNepali.contains(q, ignoreCase = true) ||
                    g.items.any { item ->
                        item.korean.contains(q, ignoreCase = true) ||
                            item.spoken.contains(q, ignoreCase = true) ||
                            item.roman.contains(q, ignoreCase = true) ||
                            item.english.contains(q, ignoreCase = true) ||
                            item.nepali.contains(q, ignoreCase = true) ||
                            item.exampleKo.contains(q, ignoreCase = true) ||
                            item.exampleEn.contains(q, ignoreCase = true) ||
                            item.exampleNe.contains(q, ignoreCase = true)
                    }
            }
        }
    }

    val libraryListState = rememberPersistentLazyListState(
        key = "ear_library_${selectedCategory?.id ?: "all"}",
        isReady = loadedGroups != null,
        itemCount = if (filteredGroups.isEmpty()) 2 else filteredGroups.size + 1
    )

    LaunchedEffect(allGroups, pendingScrollId) {
        val target = pendingScrollId
        if (target.isNotEmpty() && allGroups.isNotEmpty()) {
            val matched = allGroups.firstOrNull { it.id == target }
            if (matched != null) {
                selectedMode = EarScreenMode.LIBRARY
                StudyProgressStore.putString(context, "ear_training_mode", EarScreenMode.LIBRARY.name)
                if (selectedCategory != null && selectedCategory != matched.category) {
                    selectedCategory = null
                    StudyProgressStore.putString(context, "ear_library_category", "")
                }
                if (searchQuery.isNotEmpty()) {
                    searchQuery = ""
                    StudyProgressStore.putString(context, "ear_library_query", "")
                }
                val idx = allGroups.indexOfFirst { it.id == target }
                if (idx >= 0) {
                    expandedId = target
                    StudyProgressStore.putString(context, "ear_training_expanded_id", target)
                    libraryListState.scrollToItem(idx + 1)
                }
            }
            pendingScrollId = ""
            StudyProgressStore.putString(context, "ear_training_scroll_target_id", "")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Ear Training",
            onBackClick = onBackClick,
            backTestTag = "ear_training_back_btn"
        ) {
            VoiceSpeedTopButton(testTag = "ear_speed_top_btn")
            if (selectedMode == EarScreenMode.LIBRARY) {
                IconButton(
                    onClick = {
                        val nextOpen = !showSearch
                        if (!nextOpen) {
                            searchQuery = ""
                            StudyProgressStore.putString(context, "ear_library_query", "")
                        }
                        showSearch = nextOpen
                        StudyProgressStore.putBoolean(context, "ear_library_search_open", nextOpen)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ear_search_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = if (showSearch) "Close filter" else "Filter sound pairs",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Clean 2-Mode Toggle Pill Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EarScreenMode.entries.forEach { mode ->
                        val active = mode == selectedMode
                        val labelText = mode.label
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minHeight = 40.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.background
                                )
                                .clickable {
                                    selectedMode = mode
                                    StudyProgressStore.putString(context, "ear_training_mode", mode.name)
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("ear_mode_${mode.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = labelText,
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (loadedGroups == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        } else {
            when (selectedMode) {
                EarScreenMode.DRILL -> {
                    EarTrainingDrillTab(
                        viewModel = viewModel,
                        modifier = Modifier.weight(1f)
                    )
                }

                EarScreenMode.LIBRARY -> {
                    EarTrainingLibraryTab(
                        allGroups = allGroups,
                        filteredGroups = filteredGroups,
                        selectedCategory = selectedCategory,
                        onSelectCategory = { cat ->
                            selectedCategory = cat
                            StudyProgressStore.putString(context, "ear_library_category", cat?.id ?: "")
                        },
                        showSearch = showSearch,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { q ->
                            searchQuery = q
                            StudyProgressStore.putString(context, "ear_library_query", q)
                        },
                        expandedId = expandedId,
                        onToggleExpand = { gid ->
                            val next = if (expandedId == gid) "" else gid
                            expandedId = next
                            StudyProgressStore.putString(context, "ear_training_expanded_id", next)
                        },
                        listState = libraryListState,
                        onSpeakWord = { viewModel.speakKorean(it) },
                        onSpeakSlow = { viewModel.speakKoreanAtSpeed(it, 0.85f) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
