package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyVerbCatalog
import com.example.data.DailyVerbCombinationsRepository
import com.example.data.DailyVerbEntry
import com.example.data.VerbIrregularType
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.rememberNavLazyGridState
import com.example.ui.components.rememberNavState
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun DailyVerbCombinationsListScreen(
    onVerbClick: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    var query by rememberNavState("daily_verbs_query") { "" }
    var comboCounts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var totalPatterns by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        val (patternsCount, counts) = withContext(Dispatchers.Default) {
            val grammarItems = DailyVerbCombinationsRepository.loadVerbGrammarItems(context)
            val map = DailyVerbCatalog.verbs.associate { verb ->
                verb.id to DailyVerbCombinationsRepository.getCombinationsForVerb(context, verb.id).size
            }
            grammarItems.size to map
        }
        totalPatterns = patternsCount
        comboCounts = counts
    }

    val filteredVerbs = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            DailyVerbCatalog.verbs
        } else {
            DailyVerbCatalog.verbs.filter { verb ->
                verb.dictionary.contains(q) ||
                    verb.nepaliMeaning.lowercase().contains(q) ||
                    verb.englishMeaning.lowercase().contains(q) ||
                    verb.irregularType.labelKo.lowercase().contains(q) ||
                    verb.irregularType.shortBadge.lowercase().contains(q)
            }
        }
    }

    val gridState = rememberNavLazyGridState(
        key = "daily_verbs_grid",
        isReady = true,
        itemCount = filteredVerbs.size
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Verb Combinations",
            onBackClick = onBackClick,
            backTestTag = "daily_verbs_back_btn",
            trailingContent = {
                Text(
                    text = "${DailyVerbCatalog.verbs.size} verbs",
                    fontSize = 12.sp,
                    color = MinimalTextMuted,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }
        )

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            text = "Filter verbs (먹다, खानु, ㅂ irreg., listen...)",
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MinimalTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { query = "" },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear filter",
                                    tint = MinimalTextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MinimalBorderSubtle,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)
                        .testTag("daily_verbs_search_input")
                )

                Text(
                    text = if (totalPatterns > 0) {
                        "Tap any verb to explore all valid combinations from $totalPatterns grammar patterns"
                    } else {
                        "Tap any verb to explore all valid grammar combinations"
                    },
                    fontSize = 12.sp,
                    color = MinimalTextMuted,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                )

                if (filteredVerbs.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No matching verbs found.",
                            fontSize = 14.sp,
                            color = MinimalTextMuted
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        state = gridState,
                        columns = GridCells.Adaptive(minSize = 152.dp),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 6.dp,
                            bottom = 24.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("daily_verbs_grid")
                    ) {
                        itemsIndexed(filteredVerbs, key = { _, verb -> verb.id }) { idx, verb ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(gridState, verb.id)
                            ) {
                                DailyVerbCard(
                                    verb = verb,
                                    combinationCount = comboCounts[verb.id],
                                    colorIndex = idx,
                                    onClick = { onVerbClick(verb.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyVerbCard(
    verb: DailyVerbEntry,
    combinationCount: Int?,
    colorIndex: Int = 0,
    onClick: () -> Unit
) {
    val ext = LocalExtendedColors.current
    val showBadge = verb.irregularType != VerbIrregularType.REGULAR
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ext.cardSurfaceFor(colorIndex, MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            if (ext.isMulticolor) 1.2.dp else 1.dp,
            ext.cardBorderFor(colorIndex, MinimalBorderSubtle)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("daily_verb_card_${verb.id}")
    ) {
        val primaryFg = ext.cardContentFor(colorIndex, MaterialTheme.colorScheme.onSurface)
        val secondaryFg = ext.cardSecondaryContentFor(colorIndex, MinimalTextSecondary)
        val metaFg = if (ext.solidColorfulButtons && ext.isMulticolor) primaryFg.copy(alpha = 0.88f) else ext.textAccentFor(colorIndex, MinimalTextMuted)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = verb.dictionary,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = primaryFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = verb.nepaliMeaning,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = primaryFg.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = verb.englishMeaning,
                fontSize = 12.sp,
                color = secondaryFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (showBadge) {
                    Surface(
                        color = ext.cardPillBgFor(colorIndex, MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = verb.irregularType.shortBadge,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.cardPillTextFor(colorIndex, MinimalTextSecondary),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            maxLines = 1
                        )
                    }
                } else {
                    Text(
                        text = if (verb.isAdjective) "Adj." else "Regular",
                        fontSize = 10.5.sp,
                        color = metaFg
                    )
                }

                if (combinationCount != null) {
                    Text(
                        text = "$combinationCount forms",
                        fontSize = 11.sp,
                        fontWeight = if (ext.isMulticolor) FontWeight.Medium else FontWeight.Normal,
                        color = metaFg,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
