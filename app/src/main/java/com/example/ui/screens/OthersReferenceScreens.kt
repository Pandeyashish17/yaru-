package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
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
import com.example.data.UniversalSavedItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.GrammarMarkdownView
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.depthScrollItem
import com.example.ui.components.depthScrollViewport
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberDepthScrollViewport
import com.example.ui.components.rememberNavState
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.rememberPersistentScrollState
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.theme.MasteredGreen
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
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
    var selectedIdx by rememberNavState<Int?>("spacing_selected_idx") { null }

    val updateSelectedIdx: (Int?) -> Unit = { next ->
        selectedIdx = next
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
            title = currentRule?.title?.let { stripEnglishFromDualTitle(it) } ?: "띄어쓰기",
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
                itemCount = rules!!.size + 1
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item(key = "spacing_intro") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "spacing_intro")
                        ) {
                            SectionIntroCard(
                                spec = SectionIntroSpec(
                                    summaryNepali = "कोरियाली लेख्दा शब्दहरूबीच कहाँ खाली ठाउँ (Space — 띄어쓰기) छोड्ने र कहाँ जोडेर लेख्ने भन्ने नियम यहाँ तुलना गरेर देखाइएको छ। नेपाली र अंग्रेजीमा जस्तै सही ठाउँमा space नछोडेमा वाक्य पढ्न गाह्रो हुन्छ वा अर्थ नै बदलिन्छ। सामान्यतया कणहरू (Particles) नामसँग जोडिन्छन् तर '안/못' र सहायक नाम (수, 것, 때) अगाडि space छोडिन्छ।",
                                    examples = listOf(
                                        SectionIntroExample("학교에 가요 (O) · 학교 에 가요 (X)", "कण (Particles) सधैँ अगाडिको नामसँग जोडेर लेखिन्छ।"),
                                        SectionIntroExample("안 가요 (O) · 안가요 (X)", "नकारात्मक '안' र '못' पछि space छोड्नुपर्छ।"),
                                        SectionIntroExample("할 수 있어요 (O) · 할수있어요 (X)", "'-(으)ㄹ 수 있다' मा बीचमा space राखिन्छ।"),
                                        SectionIntroExample("밥을 먹은 것 같아요", "सहायक नाम '것', '때', '중' को अगाडि space छोडिन्छ।")
                                    ),
                                    testTag = "spacing_intro_card"
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }

                    itemsIndexed(rules!!, key = { _, r -> r.id }) { idx, rule ->
                        val preview = rule.pairs.firstOrNull()?.right ?: ""
                        Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, rule.id)) {
                            MinimalListNavigationRow(
                                title = rule.title,
                                secondary = preview,
                                testTag = "spacing_rule_row_${rule.id}",
                                colorIndex = idx,
                                onClick = {
                                    updateSelectedIdx(idx)
                                }
                            )
                        }
                    }
                }
            }
        } else {
            val idx = selectedIdx!!
            val detailScrollState = rememberPersistentScrollState(
                key = "spacing_detail_$idx",
                isReady = true
            )
            val depthHost = rememberDepthScrollViewport(detailScrollState)

            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 700.dp)
                        .depthScrollViewport(depthHost)
                        .verticalScroll(detailScrollState)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = currentRule.ruleNepali,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.depthScrollItem(depthHost)
                    )

                    if (currentRule.pairs.isNotEmpty()) {
                        Text(
                            text = "Wrong vs Right (${currentRule.pairs.size})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.depthScrollItem(depthHost)
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MinimalBorderSubtle),
                            modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)
                        ) {
                            Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)) {
                                val onQuickSave = rememberQuickSaveHandler()
                                currentRule.pairs.forEachIndexed { pIdx, pair ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .quickSaveClickable(
                                                onClick = { viewModel.speakKorean(pair.right) },
                                                onLongClick = {
                                                    onQuickSave(
                                                        UniversalSavedItem(
                                                            id = "spacing:${pair.right}",
                                                            sourceLabel = "Spacing Rule",
                                                            primaryKo = pair.right,
                                                            meaningEn = "Avoid: ${pair.wrong}",
                                                            meaningNe = pair.nepali,
                                                            speakText = pair.right
                                                        )
                                                    )
                                                }
                                            )
                                            .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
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
                            }
                        }
                    }

                    if (currentRule.examples.isNotEmpty()) {
                        Text(
                            text = "Examples (${currentRule.examples.size})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.depthScrollItem(depthHost)
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MinimalBorderSubtle),
                            modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)
                        ) {
                            Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 8.dp)) {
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
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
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
    val clipboardManager = LocalClipboardManager.current
    val patterns by produceState<List<NounModifyingPattern>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadNounModifying(context) }
    }
    var selectedIdx by rememberNavState<Int?>("nounmod_selected_idx") { null }

    val updateSelectedIdx: (Int?) -> Unit = { next ->
        selectedIdx = next
    }

    BackHandler {
        if (selectedIdx != null) updateSelectedIdx(null) else onBackClick()
    }

    val safePatterns = patterns.orEmpty()
    val current = selectedIdx?.takeIf { it in safePatterns.indices }?.let { safePatterns[it] }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = current?.title ?: "Noun Modifying Forms (관형사형)",
            subtitle = if (current != null) {
                "-(으)ㄴ, -는, -(으)ㄹ · ${current.badge.ifBlank { "भाग" }}"
            } else {
                "-(으)ㄴ, -는, -(으)ㄹ"
            },
            onBackClick = {
                if (selectedIdx != null) updateSelectedIdx(null) else onBackClick()
            },
            backTestTag = "noun_modifying_back_btn",
            trailingContent = {
                if (current != null && current.markdown.isNotBlank()) {
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(current.markdown))
                            Toast.makeText(
                                context,
                                "Copied ${current.badge.ifBlank { current.title }}!",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("noun_modifying_copy_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy part",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (patterns == null) {
            CenteredLoader(Modifier.weight(1f))
        } else if (current == null) {
            val listState = rememberPersistentLazyListState(
                key = "nounmod_list",
                isReady = true,
                itemCount = safePatterns.size + 1
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item(key = "nounmod_header") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "nounmod_header")
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MinimalBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .testTag("noun_modifying_header_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "🇰🇷 कोरियन भाषामा Noun Modifying Forms (관형사형)",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 22.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "-(으)ㄴ, -는, -(으)ㄹ",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }

                    itemsIndexed(safePatterns, key = { _, p -> p.id }) { idx, pattern ->
                        Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, pattern.id)) {
                            MinimalListNavigationRow(
                                title = pattern.title,
                                secondary = pattern.subtitle,
                                testTag = "nm_row_${pattern.id}",
                                colorIndex = idx,
                                onClick = {
                                    updateSelectedIdx(idx)
                                }
                            )
                        }
                    }
                }
            }
        } else {
            val idx = selectedIdx!!.coerceIn(safePatterns.indices)
            val partStripState = rememberLazyListState()
            val sectionChunks = remember(current.markdown) {
                splitNounModifyingMarkdownSections(current.markdown)
            }
            val detailListState = rememberPersistentLazyListState(
                key = "nounmod_detail_$idx",
                isReady = true,
                itemCount = sectionChunks.size + 2
            )

            LaunchedEffect(idx, safePatterns.size) {
                if (idx in safePatterns.indices) {
                    partStripState.animateScrollToItem(idx)
                }
            }

            if (safePatterns.size > 1) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    LazyRow(
                        state = partStripState,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(safePatterns, key = { _, p -> p.id }) { pIdx, part ->
                            val selected = pIdx == idx
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MinimalBorder
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .defaultMinSize(minHeight = 36.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { updateSelectedIdx(pIdx) }
                                    .testTag("nm_pill_${part.id}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = part.badge.ifBlank { "भाग ${pIdx + 1}" },
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = detailListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "nm_hdr_$idx") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MinimalBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(detailListState, "nm_hdr_$idx")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                if (current.badge.isNotBlank()) {
                                    Text(
                                        text = current.badge,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MinimalTextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                }
                                Text(
                                    text = current.title.substringAfter(": ").ifBlank { current.title },
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 23.sp
                                )
                            }
                        }
                    }

                    itemsIndexed(
                        items = sectionChunks,
                        key = { sIdx, _ -> "nm_sec_${idx}_$sIdx" }
                    ) { sIdx, chunk ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(detailListState, "nm_sec_${idx}_$sIdx")
                        ) {
                            if (sIdx > 0) {
                                HorizontalDivider(
                                    color = MinimalBorderSubtle,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                            }
                            GrammarMarkdownView(
                                markdown = chunk,
                                onSpeakKorean = { text -> viewModel.speakKorean(text) },
                                speakKoreanBlocks = true
                            )
                        }
                    }

                    item(key = "nm_nav_$idx") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(detailListState, "nm_nav_$idx")
                        ) {
                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = MinimalBorderSubtle)
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (idx > 0) {
                                    val prev = safePatterns[idx - 1]
                                    OutlinedButton(
                                        onClick = { updateSelectedIdx(idx - 1) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, MinimalBorder),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = MaterialTheme.colorScheme.onSurface
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("nm_prev_part_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = prev.badge.ifBlank { prev.title },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }

                                if (idx + 1 < safePatterns.size) {
                                    val next = safePatterns[idx + 1]
                                    OutlinedButton(
                                        onClick = { updateSelectedIdx(idx + 1) },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, MinimalBorder),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = MaterialTheme.colorScheme.onSurface
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("nm_next_part_btn")
                                    ) {
                                        Text(
                                            text = next.badge.ifBlank { next.title },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun splitNounModifyingMarkdownSections(markdown: String): List<String> {
    if (markdown.isBlank()) return emptyList()
    val rawLines = markdown.replace("\r\n", "\n").lines()
    val bodyLines = if (rawLines.firstOrNull()?.trimStart()?.startsWith("# ") == true) {
        rawLines.drop(1)
    } else {
        rawLines
    }
    val sections = mutableListOf<String>()
    val current = mutableListOf<String>()
    for (line in bodyLines) {
        if (line.trimStart().startsWith("## ") && current.any { it.isNotBlank() }) {
            sections += current.joinToString("\n").trim()
            current.clear()
        }
        current += line
    }
    if (current.any { it.isNotBlank() }) {
        sections += current.joinToString("\n").trim()
    }
    return sections.filter { it.isNotBlank() }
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
                itemCount = groups!!.size + 1
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item(key = "dem_intro") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "dem_intro")
                        ) {
                            SectionIntroCard(
                                spec = SectionIntroSpec(
                                    summaryNepali = "कुनै वस्तु वा ठाउँ देखाएर 'यो, त्यो, ऊ परको' (This / That — 이, 그, 저) र 'यहाँ, त्यहाँ, ऊ पर, कहाँ' जस्ता संकेत तथा प्रश्नवाचक शब्दहरू (Demonstratives & Question Words) कसरी ठीक ठाउँमा प्रयोग गर्ने भन्ने पूरा नियम यहाँ छ। बोल्ने मान्छेको नजिक भए '이', सुन्नेको नजिक भए '그', र दुवैबाट टाढा भए '저' लाग्छ।",
                                    examples = listOf(
                                        SectionIntroExample("이것 · 그것 · 저것", "यो चिज (मेरो नजिक) · त्यो चिज (तपाईंको नजिक) · ऊ परको चिज (टाढा)।"),
                                        SectionIntroExample("여기 · 거기 · 저기 · 어디", "यहाँ · त्यहाँ · ऊ पर · कहाँ।"),
                                        SectionIntroExample("이 사람 · 그분 · 저 사람", "यो मान्छे · त्यो व्यक्ति (नम्र) · ऊ परको मान्छे।"),
                                        SectionIntroExample("언제 · 누구 · 무엇 · 왜", "कहिले · को · के · किन (मुख्य प्रश्नवाचक शब्दहरू)।")
                                    ),
                                    testTag = "demonstratives_intro_card"
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }

                    itemsIndexed(groups!!, key = { _, g -> g.id }) { idx, group ->
                        val preview = group.items.take(3).joinToString(" · ") { it.korean }
                        Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, group.id)) {
                            MinimalListNavigationRow(
                                title = group.title,
                                secondary = preview,
                                testTag = "dq_row_${group.id}",
                                colorIndex = idx,
                                onClick = { updateSelectedIdx(idx) }
                            )
                        }
                    }
                }
            }
        } else {
            val idx = selectedIdx!!
            val detailScrollState = rememberPersistentScrollState(
                key = "dem_detail_$idx",
                isReady = true
            )
            val depthHost = rememberDepthScrollViewport(detailScrollState)

            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 700.dp)
                        .depthScrollViewport(depthHost)
                        .verticalScroll(detailScrollState)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = current.ruleNepali,
                        fontSize = 14.5.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.depthScrollItem(depthHost)
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)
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
                                        verticalAlignment = Alignment.Top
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
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}
