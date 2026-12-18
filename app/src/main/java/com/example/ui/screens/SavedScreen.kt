package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.platform.LocalContext
import com.example.data.StudyProgressStore
import com.example.model.GrammarItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.MinimalWordItem
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun SavedScreen(
    viewModel: GrammarViewModel,
    onNavigateToGrammarDetail: (GrammarItem) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val allWords by viewModel.allVocabularyWords.collectAsStateWithLifecycle()
    val allGrammar by viewModel.allItems.collectAsStateWithLifecycle()

    val savedWords = remember(allWords) { allWords.filter { it.isBookmarked } }
    val savedGrammar = remember(allGrammar) { allGrammar.filter { it.isBookmarked } }

    var selectedTab by remember { mutableIntStateOf(StudyProgressStore.getInt(context, "saved_tab", 0).coerceIn(0, 1)) }
    var showAllMeanings by remember { mutableStateOf(StudyProgressStore.getBoolean(context, "saved_show_all", false)) }
    var expandedWordIds by remember { mutableStateOf(StudyProgressStore.getStringSet(context, "saved_expanded_words")) }
    var expandedGrammarId by remember { mutableStateOf(StudyProgressStore.getStringOrNull(context, "saved_expanded_grammar")) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
                    .padding(top = 18.dp, start = 16.dp, end = 16.dp, bottom = 12.dp)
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
                            modifier = Modifier.testTag("saved_back_btn")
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
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${savedWords.size + savedGrammar.size} total saved",
                                fontSize = 12.sp,
                                color = MinimalTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (selectedTab == 0 && savedWords.isNotEmpty()) {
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
                                        text = if (showAllMeanings) "Hide" else "Show Meanings",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Two tabs: Words & Grammar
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
            Tab(
                selected = selectedTab == 0,
                onClick = {
                    selectedTab = 0
                    StudyProgressStore.putInt(context, "saved_tab", 0)
                },
                text = {
                    Text(
                        text = "Words (${savedWords.size})",
                        fontSize = 13.sp,
                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTab == 0) MaterialTheme.colorScheme.onSurface else MinimalTextSecondary
                    )
                },
                modifier = Modifier.testTag("saved_tab_words")
            )

            Tab(
                selected = selectedTab == 1,
                onClick = {
                    selectedTab = 1
                    StudyProgressStore.putInt(context, "saved_tab", 1)
                },
                text = {
                    Text(
                        text = "Grammar (${savedGrammar.size})",
                        fontSize = 13.sp,
                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedTab == 1) MaterialTheme.colorScheme.onSurface else MinimalTextSecondary
                    )
                },
                modifier = Modifier.testTag("saved_tab_grammar")
            )
        }

        val listState = rememberPersistentLazyListState(
            key = "saved_list_$selectedTab",
            isReady = true,
            itemCount = if (selectedTab == 0) savedWords.size else savedGrammar.size
        )

        // List Content
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (selectedTab == 0) {
                if (savedWords.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No saved words yet. Tap the bookmark icon to save words.",
                                fontSize = 14.sp,
                                color = MinimalTextSecondary
                            )
                        }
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
            } else {
                if (savedGrammar.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No saved grammar patterns yet. Tap the bookmark icon to save patterns.",
                                fontSize = 14.sp,
                                color = MinimalTextSecondary
                            )
                        }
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
}
