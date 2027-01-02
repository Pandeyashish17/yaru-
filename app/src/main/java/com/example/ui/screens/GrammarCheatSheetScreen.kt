package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.GrammarItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.rememberNavLazyListState
import com.example.ui.components.rememberNavState
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import com.example.ui.theme.bestReadableOnColor

private enum class CheatSheetTab(val label: String) {
    NOUN("Noun"),
    VERB("Verb")
}

@Composable
fun GrammarCheatSheetScreen(
    viewModel: GrammarViewModel,
    onNavigateToDetail: (GrammarItem) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    LaunchedEffect(Unit) { viewModel.ensureGrammarLoaded() }

    val allGrammar by viewModel.allItems.collectAsStateWithLifecycle()
    val isGrammarLoaded by viewModel.isGrammarLoaded.collectAsStateWithLifecycle()
    val ext = LocalExtendedColors.current

    var selectedTab by rememberNavState("grammar_cheat_sheet_tab") { CheatSheetTab.NOUN }
    var filterQuery by rememberNavState("grammar_cheat_sheet_query") { "" }

    val nounItems = remember(allGrammar) {
        allGrammar.filter { it.category.contains("Noun") }
    }
    val verbItems = remember(allGrammar) {
        allGrammar.filter { !it.category.contains("Noun") }
    }
    val isSearching = filterQuery.trim().isNotEmpty()

    val activeItems = remember(selectedTab, nounItems, verbItems, allGrammar, filterQuery) {
        val q = filterQuery.trim().lowercase()
        if (q.isEmpty()) {
            if (selectedTab == CheatSheetTab.NOUN) nounItems else verbItems
        } else {
            allGrammar.filter { item ->
                item.koreanWord.lowercase().contains(q) ||
                    item.primaryNepaliMeaning.lowercase().contains(q) ||
                    item.primaryEnglishMeaning.lowercase().contains(q) ||
                    item.meanings.any {
                        it.nepaliMeaning.lowercase().contains(q) ||
                            it.englishMeaning.lowercase().contains(q)
                    }
            }
        }
    }

    val listState = rememberNavLazyListState(
        key = "grammar_cheat_sheet_list",
        isReady = isGrammarLoaded,
        itemCount = activeItems.size
    )
    var lastTab by rememberNavState("grammar_cheat_sheet_last_tab") { selectedTab }
    LaunchedEffect(selectedTab) {
        if (lastTab != selectedTab) {
            lastTab = selectedTab
            listState.scrollToItem(0)
        }
    }
    LaunchedEffect(filterQuery) {
        listState.scrollToItem(0)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Minimal Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("grammar_cheatsheet_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = "Grammar Cheat Sheet",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        com.example.ui.theme.ThemeAccentDivider(
            height = 1.5.dp,
            fallbackColor = MinimalBorderSubtle
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 780.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Two clean tab buttons: Noun | Verb
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CheatSheetTab.entries.forEach { tab ->
                    val isSelected = !isSearching && tab == selectedTab
                    val count = if (tab == CheatSheetTab.NOUN) nounItems.size else verbItems.size
                    val tabAccentIdx = if (tab == CheatSheetTab.NOUN) 0 else 2
                    val selectedBg = if (ext.isMulticolor) ext.accentAt(tabAccentIdx) else MaterialTheme.colorScheme.primary
                    val selectedFg = if (ext.isMulticolor) bestReadableOnColor(selectedBg) else MaterialTheme.colorScheme.onPrimary
                    Surface(
                        onClick = {
                            selectedTab = tab
                            if (isSearching) filterQuery = ""
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isSelected -> selectedBg
                            ext.solidColorfulButtons && ext.isMulticolor -> ext.listRowTintFor(tabAccentIdx, MaterialTheme.colorScheme.surface)
                            else -> ext.cardSurfaceFor(tabAccentIdx, MaterialTheme.colorScheme.surface)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) selectedBg else ext.cardBorderFor(tabAccentIdx, MinimalBorderSubtle)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("cheatsheet_tab_${tab.name.lowercase()}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isGrammarLoaded) "${tab.label} ($count)" else tab.label,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) {
                                    selectedFg
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Compact filter input (searches both Noun & Verb)
            OutlinedTextField(
                value = filterQuery,
                onValueChange = { filterQuery = it },
                placeholder = {
                    Text(
                        text = "Search Noun & Verb or Nepali meaning...",
                        fontSize = 13.5.sp,
                        color = MinimalTextMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MinimalTextSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                },
                trailingIcon = {
                    if (filterQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { filterQuery = "" },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear filter",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MinimalBorderSubtle,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cheatsheet_filter_input")
            )

            if (isSearching && isGrammarLoaded) {
                Text(
                    text = "${activeItems.size} results across Noun & Verb",
                    fontSize = 12.sp,
                    color = MinimalTextSecondary,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }

            // Simple compact 2-column table: Title | Nepali Meaning
            if (!isGrammarLoaded && allGrammar.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            } else if (activeItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching items.",
                        fontSize = 13.5.sp,
                        color = MinimalTextSecondary
                    )
                }
            } else {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MinimalBorderSubtle)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .background(
                                    if (ext.isMulticolor) {
                                        ext.pillBgFor(if (selectedTab == CheatSheetTab.NOUN) 0 else 2, MaterialTheme.colorScheme.surfaceVariant)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                    }
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Title",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .weight(0.42f)
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                            VerticalDivider(
                                color = MinimalBorderSubtle,
                                thickness = 1.dp,
                                modifier = Modifier.fillMaxHeight()
                            )
                            Text(
                                text = "Nepali Meaning",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .weight(0.58f)
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }

                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

                        // Scrollable compact rows
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(bottom = 8.dp)
                        ) {
                            itemsIndexed(
                                items = activeItems,
                                key = { _, item -> item.id }
                            ) { idx, item ->
                                val meaningText = remember(item) {
                                    item.primaryNepaliMeaning
                                        .ifBlank { item.primaryEnglishMeaning }
                                        .ifBlank {
                                            com.example.ui.components.stripMarkdownToPlainPreview(item.explanation, 80)
                                        }
                                }
                                val rowBg = if (ext.isMulticolor) {
                                    ext.listRowTintFor(idx % 6, MaterialTheme.colorScheme.surface)
                                } else if (idx % 2 == 1) {
                                    ext.alternatingRow
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .depthScrollEffect(listState, item.id)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 44.dp)
                                            .height(IntrinsicSize.Min)
                                            .background(rowBg)
                                            .clickable {
                                                viewModel.selectItemForDetail(item)
                                                onNavigateToDetail(item)
                                            }
                                            .testTag("cheatsheet_row_${item.id}"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.koreanWord,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            lineHeight = 17.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .weight(0.42f)
                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                        VerticalDivider(
                                            color = MinimalBorderSubtle.copy(alpha = 0.7f),
                                            thickness = 1.dp,
                                            modifier = Modifier.fillMaxHeight()
                                        )
                                        Text(
                                            text = meaningText,
                                            fontSize = 12.5.sp,
                                            lineHeight = 17.sp,
                                            color = MinimalTextSecondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .weight(0.58f)
                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }

                                    if (idx < activeItems.lastIndex) {
                                        HorizontalDivider(
                                            color = MinimalBorderSubtle.copy(alpha = 0.7f),
                                            thickness = 1.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
