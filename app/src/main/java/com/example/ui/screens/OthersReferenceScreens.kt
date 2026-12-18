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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DemonstrativeQuestionGroup
import com.example.data.NounModifyingPattern
import com.example.data.OthersContentLoader
import com.example.data.SpacingRuleEntry
import com.example.data.StudyProgressStore
import com.example.ui.GrammarViewModel
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.rememberPersistentScrollState
import com.example.ui.theme.MasteredGreen
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun SpacingRulesScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val rules by produceState<List<SpacingRuleEntry>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadSpacingRules(context) }
    }
    var selectedIdx by remember {
        val saved = StudyProgressStore.getInt(context, "spacing_selected_idx", -1)
        mutableStateOf(if (saved >= 0) saved else null)
    }
    var activeTab by remember {
        mutableIntStateOf(StudyProgressStore.getInt(context, "spacing_active_tab", 0).coerceIn(0, 1))
    }

    val updateSelectedIdx: (Int?) -> Unit = { next ->
        selectedIdx = next
        StudyProgressStore.putInt(context, "spacing_selected_idx", next ?: -1)
    }
    val updateActiveTab: (Int) -> Unit = { next ->
        activeTab = next
        StudyProgressStore.putInt(context, "spacing_active_tab", next)
    }

    BackHandler {
        if (selectedIdx != null) updateSelectedIdx(null) else onBackClick()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        val currentRule = selectedIdx?.let { idx -> rules?.getOrNull(idx) }
        MinimalOthersTopBar(
            title = currentRule?.title ?: "Spacing Rules (띄어쓰기)",
            onBackClick = {
                if (selectedIdx != null) updateSelectedIdx(null) else onBackClick()
            },
            backTestTag = "spacing_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (rules == null) {
            CenteredLoader(Modifier.weight(1f))
        } else if (currentRule == null) {
            val listState = rememberPersistentLazyListState(
                key = "spacing_list",
                isReady = true,
                itemCount = rules!!.size
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    itemsIndexed(rules!!, key = { _, r -> r.id }) { idx, rule ->
                        val preview = rule.pairs.firstOrNull()?.right ?: ""
                        MinimalListNavigationRow(
                            title = rule.title,
                            secondary = preview,
                            testTag = "spacing_rule_row_${rule.id}",
                            onClick = {
                                updateActiveTab(0)
                                updateSelectedIdx(idx)
                            }
                        )
                    }
                }
            }
        } else {
            val idx = selectedIdx!!
            val detailScrollState = rememberPersistentScrollState(
                key = "spacing_detail_${idx}_tab_$activeTab",
                isReady = true
            )
            CleanProgressHeader(currentIndex = idx, total = rules!!.size)

            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 700.dp)
                        .verticalScroll(detailScrollState)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = currentRule.ruleNepali,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(18.dp)
                        )
                    }

                    CleanSegmentSwitch(
                        leftLabel = "Wrong vs Right (${currentRule.pairs.size})",
                        rightLabel = "Examples (${currentRule.examples.size})",
                        selectedTab = activeTab,
                        onSelectTab = updateActiveTab
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)) {
                            if (activeTab == 0) {
                                currentRule.pairs.forEachIndexed { pIdx, pair ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { viewModel.speakKorean(pair.right) }
                                            .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "✕ ${pair.wrong}",
                                                    fontSize = 14.5.sp,
                                                    color = MaterialTheme.colorScheme.error,
                                                    textDecoration = TextDecoration.LineThrough
                                                )
                                                Text(
                                                    text = "✓ ${pair.right}",
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MasteredGreen
                                                )
                                            }
                                            Text(
                                                text = pair.nepali,
                                                fontSize = 13.sp,
                                                color = MinimalTextSecondary
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.speakKorean(pair.right) },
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
                                    if (pIdx < currentRule.pairs.lastIndex) {
                                        HorizontalDivider(color = MinimalBorderSubtle, modifier = Modifier.padding(horizontal = 12.dp))
                                    }
                                }
                            } else {
                                currentRule.examples.forEachIndexed { eIdx, ex ->
                                    CleanExampleRow(
                                        korean = ex.korean,
                                        nepali = ex.nepali,
                                        onSpeak = { viewModel.speakKorean(ex.korean) }
                                    )
                                    if (eIdx < currentRule.examples.lastIndex) {
                                        HorizontalDivider(color = MinimalBorderSubtle, modifier = Modifier.padding(horizontal = 12.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FocusedPagerFooter(
                currentIndex = idx,
                total = rules!!.size,
                onPrevious = { if (idx > 0) updateSelectedIdx(idx - 1) },
                onNext = { if (idx < rules!!.lastIndex) updateSelectedIdx(idx + 1) },
                prevTag = "spacing_prev_btn",
                nextTag = "spacing_next_btn"
            )
        }
    }
}

@Composable
fun NounModifyingScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val patterns by produceState<List<NounModifyingPattern>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadNounModifying(context) }
    }
    var selectedIdx by remember {
        val saved = StudyProgressStore.getInt(context, "nounmod_selected_idx", -1)
        mutableStateOf(if (saved >= 0) saved else null)
    }
    var activeTab by remember {
        mutableIntStateOf(StudyProgressStore.getInt(context, "nounmod_active_tab", 0).coerceIn(0, 1))
    }

    val updateSelectedIdx: (Int?) -> Unit = { next ->
        selectedIdx = next
        StudyProgressStore.putInt(context, "nounmod_selected_idx", next ?: -1)
    }
    val updateActiveTab: (Int) -> Unit = { next ->
        activeTab = next
        StudyProgressStore.putInt(context, "nounmod_active_tab", next)
    }

    BackHandler {
        if (selectedIdx != null) updateSelectedIdx(null) else onBackClick()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        val current = selectedIdx?.let { patterns?.getOrNull(it) }
        MinimalOthersTopBar(
            title = current?.title ?: "Noun-Modifying (관형형)",
            onBackClick = {
                if (selectedIdx != null) updateSelectedIdx(null) else onBackClick()
            },
            backTestTag = "noun_modifying_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (patterns == null) {
            CenteredLoader(Modifier.weight(1f))
        } else if (current == null) {
            val listState = rememberPersistentLazyListState(
                key = "nounmod_list",
                isReady = true,
                itemCount = patterns!!.size
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    itemsIndexed(patterns!!, key = { _, p -> p.id }) { idx, pattern ->
                        MinimalListNavigationRow(
                            title = pattern.title,
                            secondary = pattern.subtitle,
                            testTag = "nm_row_${pattern.id}",
                            onClick = {
                                updateActiveTab(0)
                                updateSelectedIdx(idx)
                            }
                        )
                    }
                }
            }
        } else {
            val idx = selectedIdx!!
            val detailScrollState = rememberPersistentScrollState(
                key = "nounmod_detail_${idx}_tab_$activeTab",
                isReady = true
            )
            CleanProgressHeader(currentIndex = idx, total = patterns!!.size)

            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 700.dp)
                        .verticalScroll(detailScrollState)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = current.title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = current.ruleNepali,
                                fontSize = 14.5.sp,
                                lineHeight = 21.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    CleanSegmentSwitch(
                        leftLabel = "Transforms (${current.transforms.size})",
                        rightLabel = "Sentences (${current.examples.size})",
                        selectedTab = activeTab,
                        onSelectTab = updateActiveTab
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)) {
                            if (activeTab == 0) {
                                current.transforms.forEachIndexed { tIdx, tr ->
                                    CleanExampleRow(
                                        korean = "${tr.base}  →  ${tr.modified}",
                                        nepali = tr.nepali,
                                        onSpeak = { viewModel.speakKorean(tr.modified) }
                                    )
                                    if (tIdx < current.transforms.lastIndex) {
                                        HorizontalDivider(color = MinimalBorderSubtle, modifier = Modifier.padding(horizontal = 12.dp))
                                    }
                                }
                            } else {
                                current.examples.forEachIndexed { eIdx, ex ->
                                    CleanExampleRow(
                                        korean = ex.korean,
                                        nepali = ex.nepali,
                                        onSpeak = { viewModel.speakKorean(ex.korean) }
                                    )
                                    if (eIdx < current.examples.lastIndex) {
                                        HorizontalDivider(color = MinimalBorderSubtle, modifier = Modifier.padding(horizontal = 12.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            FocusedPagerFooter(
                currentIndex = idx,
                total = patterns!!.size,
                onPrevious = { if (idx > 0) updateSelectedIdx(idx - 1) },
                onNext = { if (idx < patterns!!.lastIndex) updateSelectedIdx(idx + 1) },
                prevTag = "nm_prev_btn",
                nextTag = "nm_next_btn"
            )
        }
    }
}

@Composable
fun DemonstrativesQuestionsScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val groups by produceState<List<DemonstrativeQuestionGroup>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadDemonstrativesQuestions(context) }
    }
    var selectedIdx by remember {
        val saved = StudyProgressStore.getInt(context, "dem_active_tab", -1)
        mutableStateOf(if (saved >= 0) saved else null)
    }

    val updateSelectedIdx: (Int?) -> Unit = { next ->
        selectedIdx = next
        StudyProgressStore.putInt(context, "dem_active_tab", next ?: -1)
    }

    BackHandler {
        if (selectedIdx != null) updateSelectedIdx(null) else onBackClick()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        val current = selectedIdx?.let { groups?.getOrNull(it) }
        MinimalOthersTopBar(
            title = current?.title ?: "Demonstratives & Questions",
            onBackClick = {
                if (selectedIdx != null) updateSelectedIdx(null) else onBackClick()
            },
            backTestTag = "demonstratives_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (groups == null) {
            CenteredLoader(Modifier.weight(1f))
        } else if (current == null) {
            val listState = rememberPersistentLazyListState(
                key = "dem_list",
                isReady = true,
                itemCount = groups!!.size
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    itemsIndexed(groups!!, key = { _, g -> g.id }) { idx, group ->
                        val preview = group.items.take(3).joinToString(" · ") { it.korean }
                        MinimalListNavigationRow(
                            title = group.title,
                            secondary = preview,
                            testTag = "dq_row_${group.id}",
                            onClick = { updateSelectedIdx(idx) }
                        )
                    }
                }
            }
        } else {
            val idx = selectedIdx!!
            val detailScrollState = rememberPersistentScrollState(
                key = "dem_detail_$idx",
                isReady = true
            )
            CleanProgressHeader(currentIndex = idx, total = groups!!.size)

            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 700.dp)
                        .verticalScroll(detailScrollState)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = current.ruleNepali,
                            fontSize = 14.5.sp,
                            lineHeight = 21.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(18.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)) {
                            current.items.forEachIndexed { itemIdx, item ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { viewModel.speakKorean(item.exampleKorean) }
                                        .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = "${item.korean} — ${item.nepali}",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = item.exampleKorean,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = item.exampleNepali,
                                                fontSize = 13.sp,
                                                color = MinimalTextSecondary
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.speakKorean(item.exampleKorean) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "Speak example",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                                if (itemIdx < current.items.lastIndex) {
                                    HorizontalDivider(color = MinimalBorderSubtle, modifier = Modifier.padding(horizontal = 12.dp))
                                }
                            }
                        }
                    }
                }
            }

            FocusedPagerFooter(
                currentIndex = idx,
                total = groups!!.size,
                onPrevious = { if (idx > 0) updateSelectedIdx(idx - 1) },
                onNext = { if (idx < groups!!.lastIndex) updateSelectedIdx(idx + 1) },
                prevTag = "dq_prev_btn",
                nextTag = "dq_next_btn"
            )
        }
    }
}

@Composable
private fun CleanSegmentSwitch(
    leftLabel: String,
    rightLabel: String,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(leftLabel, rightLabel).forEachIndexed { idx, label ->
            val selected = selectedTab == idx
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectTab(idx) }
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
                    Text(
                        text = label,
                        fontSize = 13.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
