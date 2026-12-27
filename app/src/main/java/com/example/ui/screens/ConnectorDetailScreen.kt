package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConnectorGroup
import com.example.data.StudyWordEntry
import com.example.data.UniversalSavedItem
import com.example.data.WordStudyLoader
import com.example.ui.GrammarViewModel
import com.example.ui.components.SavedBookmarkIconButton
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberNavScrollState
import com.example.ui.components.rememberNavState
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ConnectorDetailScreen(
    groupId: String,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val groups by produceState<List<ConnectorGroup>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            WordStudyLoader.loadConnectorGroups(context)
        }
    }

    val groupList = groups.orEmpty()
    val initialIndex = remember(groupList, groupId) {
        val idx = groupList.indexOfFirst { grp ->
            grp.id == groupId || grp.items.any { it.id == groupId }
        }
        if (idx >= 0) idx else 0
    }
    var currentIndex by remember(groupList.size, groupId) {
        mutableIntStateOf(initialIndex)
    }

    val safeIndex = if (groupList.isEmpty()) 0 else currentIndex.coerceIn(0, groupList.lastIndex)
    val currentGroup = groupList.getOrNull(safeIndex)
    val scrollState = rememberNavScrollState("connector_detail_scroll")
    var lastSafeIndex by rememberNavState("connector_detail_last_index") { safeIndex }

    LaunchedEffect(safeIndex) {
        if (lastSafeIndex != safeIndex) {
            lastSafeIndex = safeIndex
            scrollState.scrollTo(0)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Connectors (접속사)",
            onBackClick = onBackClick,
            backTestTag = "connector_detail_back_btn"
        ) {
            IconButton(
                onClick = onNavigateToSearch,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("connector_detail_search_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (groups == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else if (currentGroup == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "कुनै शब्द भेटिएन।",
                    fontSize = 15.sp,
                    color = MinimalTextSecondary
                )
            }
        } else {
            CleanProgressHeader(
                currentIndex = safeIndex,
                total = groupList.size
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
                        .widthIn(max = 760.dp)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = currentGroup.sharedNepaliMeaning,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 26.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (currentGroup.items.size > 1) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "तल प्रत्येक शब्दको फरक र प्रयोग अलग-अलग दिइएको छ:",
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = MinimalTextSecondary
                            )
                        }
                    }

                    currentGroup.items.forEach { entry ->
                        ConnectorEntryDetailCard(
                            entry = entry,
                            onSpeak = { viewModel.speakKorean(it) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            FocusedPagerFooter(
                currentIndex = safeIndex,
                total = groupList.size,
                onPrevious = {
                    if (safeIndex > 0) currentIndex = safeIndex - 1
                },
                onNext = {
                    if (safeIndex < groupList.lastIndex) currentIndex = safeIndex + 1
                },
                prevTag = "connector_detail_prev_btn",
                nextTag = "connector_detail_next_btn"
            )
        }
    }
}

@Composable
private fun ConnectorEntryDetailCard(
    entry: StudyWordEntry,
    onSpeak: (String) -> Unit
) {
    val onQuickSave = rememberQuickSaveHandler()
    val savedItem = UniversalSavedItem(
        id = "study:connectors:${entry.id}",
        sourceLabel = "Connector (접속사)",
        primaryKo = entry.korean,
        meaningEn = "",
        meaningNe = entry.nepaliMeaning,
        extraNote = entry.explanationNepali,
        speakText = entry.korean
    )

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .quickSaveClickable(
                onClick = { onSpeak(entry.korean) },
                onLongClick = { onQuickSave(savedItem) }
            )
            .testTag("connector_detail_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 4.dp, end = 6.dp)
                ) {
                    Text(
                        text = entry.korean,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (entry.nepaliMeaning.isNotBlank()) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = entry.nepaliMeaning,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onSpeak(entry.korean) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("connector_detail_speak_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Speak ${entry.korean}",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    SavedBookmarkIconButton(
                        item = savedItem,
                        testTag = "connector_detail_bookmark_${entry.id}"
                    )
                }
            }

            if (entry.explanationNepali.isNotBlank()) {
                HorizontalDivider(
                    color = MinimalBorderSubtle,
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(top = 10.dp, bottom = 10.dp, end = 4.dp)
                )
                Text(
                    text = entry.explanationNepali,
                    fontSize = 14.5.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                    modifier = Modifier.padding(end = 4.dp)
                )
            }

            if (entry.examples.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "उदाहरणहरू",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MinimalTextMuted,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    entry.examples.forEach { ex ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSpeak(ex.korean) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ex.korean,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 21.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (ex.nepali.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = ex.nepali,
                                            fontSize = 13.5.sp,
                                            lineHeight = 19.sp,
                                            color = MinimalTextSecondary
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { onSpeak(ex.korean) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Speak ${ex.korean}",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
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
