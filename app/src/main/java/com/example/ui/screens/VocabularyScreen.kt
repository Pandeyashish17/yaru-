package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StudyProgressStore
import com.example.ui.GrammarViewModel
import com.example.ui.components.GlobalSearchBarTrigger
import com.example.ui.components.MinimalWordItem
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun VocabularyScreen(
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val words by viewModel.filteredVocabularyWords.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedVocabCategory.collectAsStateWithLifecycle()

    // Categories: simple 3 sections
    val categoryTabs = listOf(
        Triple("fruits", "과일 (Fruit)", "24"),
        Triple("vegetables", "채소 (Vegetable)", "23"),
        Triple("animals", "동물 (Animal)", "41")
    )

    val currentTabIndex = categoryTabs.indexOfFirst { it.first == selectedCategory }.let {
        if (it == -1) 0 else it
    }
    val activeCat = categoryTabs[currentTabIndex].first

    val context = LocalContext.current
    // Control expanding all meanings or individual items
    var showAllMeanings by remember(activeCat) {
        mutableStateOf(StudyProgressStore.getBoolean(context, "vocab_screen_show_all_$activeCat", false))
    }
    var expandedItemIds by remember(activeCat) {
        mutableStateOf(StudyProgressStore.getStringSet(context, "vocab_screen_expanded_$activeCat"))
    }
    val listState = rememberPersistentLazyListState(
        key = "vocab_screen_list_$activeCat",
        isReady = words.isNotEmpty(),
        itemCount = words.size
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Minimal Top Header (starts flush at status bar, no extra space)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Title and "Show/Hide Meanings" Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "단어 • Words",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${words.size} words",
                            fontSize = 12.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Simple minimal toggle for revealing meanings
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    showAllMeanings = !showAllMeanings
                                    StudyProgressStore.putBoolean(context, "vocab_screen_show_all_$activeCat", showAllMeanings)
                                    val updatedExpanded = if (showAllMeanings) {
                                        words.map { it.id }.toSet()
                                    } else {
                                        emptySet()
                                    }
                                    expandedItemIds = updatedExpanded
                                    StudyProgressStore.putStringSet(context, "vocab_screen_expanded_$activeCat", updatedExpanded)
                                }
                                .testTag("toggle_meanings_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (showAllMeanings) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (showAllMeanings) "Hide Meanings" else "Show Meanings",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Single Search Trigger -> Navigate to Deep Search Page
                GlobalSearchBarTrigger(
                    onClick = onNavigateToSearch,
                    placeholder = "Search everywhere in app...",
                    testTag = "minimal_vocab_search"
                )
            }
        }

        // Minimal Clean Category Tabs: Fruit | Vegetable | Animal
        TabRow(
            selectedTabIndex = currentTabIndex,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            divider = { HorizontalDivider(color = MinimalBorderSubtle) },
            indicator = { tabPositions ->
                if (currentTabIndex < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[currentTabIndex]),
                        color = MaterialTheme.colorScheme.onSurface,
                        height = 2.dp
                    )
                }
            }
        ) {
            categoryTabs.forEachIndexed { index, (id, label, count) ->
                val selected = currentTabIndex == index
                Tab(
                    selected = selected,
                    onClick = {
                        viewModel.setSelectedVocabCategory(id)
                    },
                    text = {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MinimalTextSecondary
                        )
                    },
                    modifier = Modifier.testTag("tab_$id")
                )
            }
        }

        // Simple List of Words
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
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            if (words.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No words found",
                            fontSize = 14.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }
            } else {
                items(words, key = { it.id }) { word ->
                    val isExpanded = showAllMeanings || expandedItemIds.contains(word.id)
                    MinimalWordItem(
                        word = word,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            val updated = if (expandedItemIds.contains(word.id)) {
                                expandedItemIds - word.id
                            } else {
                                expandedItemIds + word.id
                            }
                            expandedItemIds = updated
                            StudyProgressStore.putStringSet(context, "vocab_screen_expanded_$activeCat", updated)
                        },
                        onSpeak = { viewModel.speakKorean(it) },
                        onToggleBookmark = { viewModel.toggleWordBookmark(it) }
                    )
                    HorizontalDivider(
                        color = MinimalBorderSubtle,
                        thickness = 1.dp
                    )
                }
            }
        }
        }
    }
}
