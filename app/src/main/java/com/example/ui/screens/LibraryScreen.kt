package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.GrammarItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.GlobalSearchBarTrigger
import com.example.ui.components.pressScale
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun LibraryScreen(
    viewModel: GrammarViewModel,
    onNavigateToDetail: (GrammarItem) -> Unit,
    onNavigateToSearch: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensureGrammarLoaded() }
    val items by viewModel.filteredItems.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()

    var expandedItemId by remember { mutableStateOf<String?>(null) }

    val categories = listOf(
        "All" to "All",
        "Noun (नामसँग जोडिने)" to "Noun (नाम)",
        "Verb / Adjective (क्रियासँग जोडिने)" to "Verb (क्रिया)"
    )

    val currentTabIndex = categories.indexOfFirst { it.first == selectedCategory }.let {
        if (it == -1) 0 else it
    }
    val listState = rememberPersistentLazyListState(
        key = "library_grammar_list_$selectedCategory",
        isReady = items.isNotEmpty(),
        itemCount = items.size
    )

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
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "문법",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${items.size} patterns",
                            fontSize = 12.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Single Search Trigger -> Navigate to Deep Search Page
                GlobalSearchBarTrigger(
                    onClick = onNavigateToSearch,
                    placeholder = "Search grammar (은/는, 이/가, नियम)...",
                    testTag = "minimal_grammar_search"
                )
            }
        }

        // Minimal Category Tabs: All | Noun | Verb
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
            categories.forEachIndexed { index, (fullCat, shortLabel) ->
                val selected = currentTabIndex == index
                Tab(
                    selected = selected,
                    onClick = {
                        viewModel.setSelectedCategory(fullCat)
                    },
                    text = {
                        Text(
                            text = shortLabel,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MinimalTextSecondary,
                            maxLines = 2,
                            textAlign = TextAlign.Center,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("grammar_tab_$index")
                )
            }
        }

        // Minimalist List of Grammar Items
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
                    .background(MaterialTheme.colorScheme.background)
            ) {
                if (items.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No grammar found",
                                fontSize = 14.sp,
                                color = MinimalTextSecondary
                            )
                        }
                    }
                } else {
                    items(items, key = { it.id }) { item ->
                        val isExpanded = expandedItemId == item.id
                        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, item.id)) {
                            MinimalGrammarItem(
                                item = item,
                                isExpanded = false,
                                onToggleExpand = {
                                    viewModel.selectItemForDetail(item)
                                    onNavigateToDetail(item)
                                },
                                onNavigateToDetail = {
                                    viewModel.selectItemForDetail(item)
                                    onNavigateToDetail(item)
                                },
                                onToggleBookmark = { viewModel.toggleBookmark(item) }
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
}

@Composable
fun MinimalGrammarItem(
    item: GrammarItem,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onNavigateToDetail: () -> Unit,
    onToggleBookmark: () -> Unit,
    colorIndex: Int = 0
) {
    val ext = com.example.ui.theme.LocalExtendedColors.current
    val isSolid = ext.solidColorfulButtons && ext.isMulticolor
    val titleColor = if (isSolid) ext.cardContentFor(colorIndex, MaterialTheme.colorScheme.onSurface) else MaterialTheme.colorScheme.onSurface
    val subtitleColor = if (isSolid) ext.cardSecondaryContentFor(colorIndex, MinimalTextSecondary) else MinimalTextSecondary
    val iconColor = if (isSolid) ext.cardIconFor(colorIndex, MinimalTextMuted) else ext.iconAccentFor(colorIndex, MinimalTextMuted)
    val rowBg = if (isSolid) ext.cardSurfaceFor(colorIndex, MaterialTheme.colorScheme.surface) else ext.listRowTintFor(colorIndex, MaterialTheme.colorScheme.surface)
    val rowInteraction = remember { MutableInteractionSource() }
    val reduceMotion = com.example.ui.components.LocalReduceMotion.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .subtleScrollSpring(key = item.id)
            .pressScale(rowInteraction, pressedScale = 0.95f)
            .then(
                if (isSolid) {
                    Modifier
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(rowBg, RoundedCornerShape(14.dp))
                        .border(1.dp, ext.cardBorderFor(colorIndex, MinimalBorderSubtle), RoundedCornerShape(14.dp))
                } else {
                    Modifier.background(rowBg)
                }
            )
            .clickable(
                interactionSource = rowInteraction,
                indication = LocalIndication.current,
                onClick = onNavigateToDetail
            )
            .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp)
            .testTag("grammar_item_${item.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.koreanWord,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.primaryNepaliMeaning,
                    fontSize = 13.5.sp,
                    color = subtitleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                val bookmarkScale = remember { Animatable(1f) }
                var wasBookmarked by remember(item.id) { mutableStateOf(item.isBookmarked) }
                LaunchedEffect(item.isBookmarked) {
                    if (item.isBookmarked != wasBookmarked) {
                        wasBookmarked = item.isBookmarked
                        bookmarkScale.snapTo(if (item.isBookmarked) 0.72f else 0.86f)
                        bookmarkScale.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )
                    }
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (item.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (item.isBookmarked) {
                            if (isSolid) titleColor else ext.iconAccentFor(colorIndex, MaterialTheme.colorScheme.secondary)
                        } else {
                            if (isSolid) iconColor.copy(alpha = 0.78f) else MinimalTextMuted
                        },
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer {
                                val s = bookmarkScale.value
                                scaleX = s
                                scaleY = s
                            }
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = AppMotionSpecs.expandFadeIn(reduceMotion),
            exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            ) {
                Text(
                    text = item.primaryNepaliMeaning,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (item.explanation.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    if (com.example.ui.components.looksLikeMarkdown(item.explanation)) {
                        com.example.ui.components.GrammarMarkdownView(
                            markdown = item.explanation,
                            compact = true
                        )
                    } else {
                        Text(
                            text = item.explanation,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }

                if (item.examples.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        item.examples.forEach { ex ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "उदाहरण: ${ex.korean}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = ex.nepali,
                                        fontSize = 12.sp,
                                        color = MinimalTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onNavigateToDetail,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Text("पूरा विवरण (Full details)", fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
