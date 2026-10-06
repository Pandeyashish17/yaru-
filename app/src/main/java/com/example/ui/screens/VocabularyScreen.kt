package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.GrammarViewModel
import com.example.ui.components.MinimalWordItem
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun VocabularyScreen(
    viewModel: GrammarViewModel,
    modifier: Modifier = Modifier
) {
    val words by viewModel.filteredVocabularyWords.collectAsStateWithLifecycle()
    val searchQuery by viewModel.vocabSearchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedVocabCategory.collectAsStateWithLifecycle()

    // Control expanding all meanings or individual items
    var showAllMeanings by remember { mutableStateOf(false) }
    var expandedItemIds by remember { mutableStateOf(setOf<String>()) }

    // Categories: simple 3 sections
    val categoryTabs = listOf(
        Triple("fruits", "과일 (Fruit)", "24"),
        Triple("vegetables", "채소 (Vegetable)", "23"),
        Triple("animals", "동물 (Animal)", "41")
    )

    val currentTabIndex = categoryTabs.indexOfFirst { it.first == selectedCategory }.let {
        if (it == -1) 0 else it
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                // Title and "Show/Hide Meanings" Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "단어 • Words",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${words.size} words",
                            fontSize = 12.sp,
                            color = MinimalTextSecondary
                        )
                    }

                    // Simple minimal toggle for revealing meanings
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                showAllMeanings = !showAllMeanings
                                if (showAllMeanings) {
                                    expandedItemIds = words.map { it.id }.toSet()
                                } else {
                                    expandedItemIds = emptySet()
                                }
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

                Spacer(modifier = Modifier.height(10.dp))

                // Simple Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.vocabSearchQuery.value = it },
                    placeholder = {
                        Text(
                            text = "Search (खोज्नुहोस्)...",
                            fontSize = 13.sp,
                            color = MinimalTextMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MinimalTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.vocabSearchQuery.value = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = MinimalTextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("minimal_vocab_search"),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedBorderColor = MinimalBorder
                    ),
                    singleLine = true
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
                        viewModel.selectedVocabCategory.value = id
                        expandedItemIds = emptySet()
                        showAllMeanings = false
                    },
                    text = {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MinimalTextSecondary
                        )
                    },
                    modifier = Modifier.testTag("tab_$id")
                )
            }
        }

        // Simple List of Words
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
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
                            text = if (searchQuery.isNotEmpty()) "No words match \"$searchQuery\"" else "No words found",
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
                            expandedItemIds = if (expandedItemIds.contains(word.id)) {
                                expandedItemIds - word.id
                            } else {
                                expandedItemIds + word.id
                            }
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
