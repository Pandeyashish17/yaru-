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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BatchimData
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.model.BatchimWord
import com.example.ui.GrammarViewModel
import com.example.ui.components.depthScrollItem
import com.example.ui.components.depthScrollViewport
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberDepthScrollViewport
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.rememberPersistentScrollState
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun BatchimRuleDetailScreen(
    ruleId: String,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val rules = BatchimData.rules
    val initialIndex = rules.indexOfFirst { it.id == ruleId }.coerceAtLeast(0)

    var currentIndex by rememberSaveable(ruleId) {
        mutableIntStateOf(initialIndex)
    }
    val safeIndex = currentIndex.coerceIn(0, (rules.size - 1).coerceAtLeast(0))
    val currentRule = rules[safeIndex]

    LaunchedEffect(currentRule.id) {
        StudyProgressStore.putString(context, "batchim_last_rule_id", currentRule.id)
    }

    val totalExamples = currentRule.consonantGroups.sumOf { it.words.size }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = currentRule.title,
            onBackClick = onBackClick,
            backTestTag = "batchim_detail_back_btn"
        ) {
            IconButton(
                onClick = {
                    clipboardManager.setText(AnnotatedString(currentRule.toRawText()))
                    Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("batchim_copy_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy rule",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(
                onClick = onNavigateToSearch,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("batchim_detail_search_btn")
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

        val scrollState = rememberPersistentScrollState(
            key = "batchim_detail_${currentRule.id}",
            isReady = true
        )
        val depthHost = rememberDepthScrollViewport(scrollState)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp)
                    .depthScrollViewport(depthHost)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Single crisp rule explanation card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MinimalBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .depthScrollItem(depthHost)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                                modifier = Modifier.align(Alignment.CenterVertically)
                            ) {
                                Text(
                                    text = currentRule.koreanBadge.ifBlank { "Rule ${currentRule.ruleNumber}" },
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (currentRule.nepaliTitle.isNotBlank()) {
                                Text(
                                    text = currentRule.nepaliTitle,
                                    fontSize = 13.sp,
                                    color = MinimalTextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                            }
                        }

                        if (currentRule.formula.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = currentRule.formula,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }

                        Text(
                            text = currentRule.fullExplanation,
                            fontSize = 14.5.sp,
                            lineHeight = 21.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (currentRule.englishExplanation.isNotBlank()) {
                            Text(
                                text = currentRule.englishExplanation,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = MinimalTextMuted
                            )
                        }

                        if (currentRule.notes.isNotBlank()) {
                            Text(
                                text = currentRule.notes,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                color = MinimalTextSecondary
                            )
                        }
                    }
                }

                if (currentRule.consonantGroups.size == 1) {
                    Text(
                        text = "Examples ($totalExamples)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .depthScrollItem(depthHost)
                    )
                    currentRule.consonantGroups.first().words.forEach { word ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollItem(depthHost)
                        ) {
                            BatchimExampleCard(
                                word = word,
                                onSpeak = { viewModel.speakKorean(word.korean) }
                            )
                        }
                    }
                } else {
                    currentRule.consonantGroups.forEach { group ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollItem(depthHost)
                                .padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            @OptIn(ExperimentalLayoutApi::class)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "${group.consonant} · ${group.nepaliSound}",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                                Text(
                                    text = "(${group.words.size})",
                                    fontSize = 12.5.sp,
                                    color = MinimalTextMuted,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                            }
                            if (group.explanation.isNotBlank()) {
                                Text(
                                    text = group.explanation,
                                    fontSize = 12.5.sp,
                                    color = MinimalTextSecondary
                                )
                            }
                        }
                        group.words.forEach { word ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollItem(depthHost)
                            ) {
                                BatchimExampleCard(
                                    word = word,
                                    onSpeak = { viewModel.speakKorean(word.korean) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun BatchimExampleCard(
    word: BatchimWord,
    onSpeak: () -> Unit
) {
    val onQuickSave = rememberQuickSaveHandler()
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .quickSaveClickable(
                onClick = onSpeak,
                onLongClick = {
                    val pron = if (word.pronounced.isNotBlank()) " [${word.pronounced}]" else ""
                    onQuickSave(
                        UniversalSavedItem(
                            id = "batchim:${word.korean}",
                            sourceLabel = "Batchim Rule",
                            primaryKo = "${word.korean}$pron",
                            meaningEn = word.english,
                            meaningNe = word.nepali,
                            extraNote = word.note,
                            speakText = word.korean
                        )
                    )
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = word.korean,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    if (word.pronounced.isNotBlank()) {
                        Text(
                            text = "→",
                            fontSize = 15.sp,
                            color = MinimalTextMuted,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        Text(
                            text = "[${word.pronounced}]",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }
                Text(
                    text = "${word.nepali} · ${word.english}",
                    fontSize = 13.sp,
                    color = MinimalTextSecondary
                )
                if (word.note.isNotBlank()) {
                    Text(
                        text = word.note,
                        fontSize = 11.5.sp,
                        color = MinimalTextMuted
                    )
                }
            }
            IconButton(
                onClick = onSpeak,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Listen to ${word.korean}",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
