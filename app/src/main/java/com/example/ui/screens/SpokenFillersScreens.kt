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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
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
import com.example.data.SpokenConversation
import com.example.data.SpokenDialogueLine
import com.example.data.SpokenFillerItem
import com.example.data.SpokenFillersGuideLoader
import com.example.data.StudyProgressStore
import com.example.data.TenseDataLoader
import com.example.ui.GrammarViewModel
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.depthScrollItem
import com.example.ui.components.depthScrollViewport
import com.example.ui.components.rememberDepthScrollViewport
import com.example.ui.components.rememberNavState
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.rememberPersistentScrollState
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun SpokenFillersListScreen(
    viewModel: GrammarViewModel,
    onSelectItem: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val items by produceState<List<SpokenFillerItem>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { SpokenFillersGuideLoader.loadItems(context) }
    }

    var selectedCategory by rememberNavState("spoken_fillers_filter_cat") { "All" }

    val filteredItems = remember(items, selectedCategory) {
        val all = items.orEmpty()
        if (selectedCategory == "All") all else all.filter { it.category == selectedCategory }
    }

    val counts = remember(items) {
        val all = items.orEmpty()
        mapOf(
            "All" to all.size,
            "Fillers" to all.count { it.category == "Fillers" },
            "Reactions" to all.count { it.category == "Reactions" },
            "Softeners" to all.count { it.category == "Softeners" },
            "Endings" to all.count { it.category == "Endings" }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Fillers & Spoken Words",
            onBackClick = onBackClick,
            backTestTag = "spoken_fillers_back_btn"
        ) {
            IconButton(
                onClick = onNavigateToSearch,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("spoken_fillers_search_btn")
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

        if (items == null) {
            CenteredLoader(Modifier.weight(1f))
        } else {
            // Single clean horizontal filter row
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(SpokenFillersGuideLoader.CATEGORIES, key = { it }) { cat ->
                        val selected = selectedCategory == cat
                        val count = counts[cat] ?: 0
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MinimalBorder
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minHeight = 36.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    selectedCategory = cat
                                }
                                .testTag("spoken_fillers_filter_${cat.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "$cat ($count)",
                                    fontSize = 12.5.sp,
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

            val lastIdx = StudyProgressStore.getInt(context, "spoken_fillers_last_idx", -1)
            val resumeItem = items?.getOrNull(lastIdx)
            val listState = rememberPersistentLazyListState(
                key = "spoken_fillers_list_$selectedCategory",
                isReady = filteredItems.isNotEmpty(),
                itemCount = filteredItems.size + 2
            )

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "spoken_fillers_intro") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "spoken_fillers_intro")
                        ) {
                            SectionIntroCard(
                                spec = SectionIntroSpec(
                                    summaryNepali = "कोरियाली मान्छेहरू आपसमा कुराकानी गर्दा सोच्न समय लिँदा, वाक्य सुरु गर्दा वा अगाडिको कुरामा प्रतिक्रिया दिँदा ('उम्...', 'खै त...', 'अँ साँच्ची!', 'त्यसो भए') प्रयोग गर्ने शब्दहरूलाई Spoken Fillers & Reactions (추임새) भनिन्छ। किताबमा नभए पनि वास्तविक कोरियाली बोलीमा यी एकदमै धेरै सुनिन्छन्।",
                                    examples = listOf(
                                        SectionIntroExample("음... / 그...", "उम्... / त्यो... (अर्को शब्द सोच्दै गर्दा समय लिन)।"),
                                        SectionIntroExample("글쎄요...", "खै, भन्न गाह्रो छ (पक्का थाहा नभएको वा अलमलिएको बेला)।"),
                                        SectionIntroExample("아, 맞다!", "अँ, हो त नि! (एक्कासि केही कुरा सम्झिएको बेला)।"),
                                        SectionIntroExample("진짜요? / 대박!", "साँच्चै हो? / गजब / वाउ! (आश्चर्य वा प्रतिक्रिया दिँदा)।")
                                    ),
                                    testTag = "spoken_fillers_intro_card"
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                        }
                    }

                    if (resumeItem != null) {
                        item(key = "spoken_fillers_resume") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, "spoken_fillers_resume")
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectItem(resumeItem.index) }
                                        .testTag("spoken_fillers_resume_btn")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Continue",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = resumeItem.expression,
                                                fontSize = 14.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Continue reading",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(filteredItems, key = { it.id }) { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, item.id)
                        ) {
                            SpokenFillerRow(
                                item = item,
                                onSpeak = {
                                    val speakable = TenseDataLoader.extractSpeakableKorean(item.expression)
                                    if (speakable.isNotEmpty()) viewModel.speakKorean(speakable)
                                },
                                onClick = { onSelectItem(item.index) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpokenFillerRow(
    item: SpokenFillerItem,
    onSpeak: () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
            .testTag("spoken_filler_row_${item.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.expression,
                fontSize = 16.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (item.nepali.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.nepali,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (item.english.isNotBlank()) {
                Text(
                    text = item.english,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MinimalTextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        IconButton(
            onClick = onSpeak,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "Listen to ${item.expression}",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp)
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MinimalTextMuted,
            modifier = Modifier
                .padding(end = 6.dp)
                .size(20.dp)
        )
    }
}

@Composable
fun SpokenFillerDetailScreen(
    initialItemIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val ext = LocalExtendedColors.current

    val items by produceState<List<SpokenFillerItem>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { SpokenFillersGuideLoader.loadItems(context) }
    }

    var currentIndex by rememberSaveable(initialItemIndex) {
        mutableIntStateOf(initialItemIndex.coerceAtLeast(0))
    }

    val list = items.orEmpty()
    val safeIndex = currentIndex.coerceIn(0, (list.size - 1).coerceAtLeast(0))
    val currentItem = list.getOrNull(safeIndex)

    LaunchedEffect(safeIndex, list.size) {
        if (list.isNotEmpty()) {
            StudyProgressStore.putInt(context, "spoken_fillers_last_idx", safeIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = currentItem?.expression ?: "Spoken Expressions",
            onBackClick = onBackClick,
            backTestTag = "spoken_filler_detail_back_btn"
        ) {
            IconButton(
                onClick = {
                    currentItem?.let { item ->
                        clipboardManager.setText(AnnotatedString(item.toRawText()))
                        Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("spoken_filler_copy_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy expression",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(
                onClick = onNavigateToSearch,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("spoken_filler_detail_search_btn")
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

        if (items == null) {
            CenteredLoader(Modifier.weight(1f))
        } else if (currentItem != null) {

            val scrollState = rememberPersistentScrollState(
                key = "spoken_filler_detail_${currentItem.id}",
                isReady = true
            )
            val depthHost = rememberDepthScrollViewport(scrollState)

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .depthScrollViewport(depthHost)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Main Expression Header Card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollItem(depthHost)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = currentItem.expression,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 30.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(top = 4.dp, end = 6.dp)
                                )

                                IconButton(
                                    onClick = {
                                        val speakable = TenseDataLoader.extractSpeakableKorean(currentItem.expression)
                                        if (speakable.isNotEmpty()) viewModel.speakKorean(speakable)
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("spoken_filler_speak_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Speak ${currentItem.expression}",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)

                            if (currentItem.nepali.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Nepali",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MinimalTextMuted
                                    )
                                    Text(
                                        text = currentItem.nepali,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 22.sp
                                    )
                                }
                            }

                            if (currentItem.english.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "English",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MinimalTextMuted
                                    )
                                    Text(
                                        text = currentItem.english,
                                        fontSize = 14.5.sp,
                                        color = MinimalTextSecondary,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }
                    }

                    // Usage / Note Callout
                    if (!currentItem.usageOrNote.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.noteBannerBg,
                            border = BorderStroke(1.dp, ext.noteBannerBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollItem(depthHost)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = ext.noteBannerText,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = currentItem.usageOrNote,
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp,
                                    color = ext.noteBannerText
                                )
                            }
                        }
                    }

                    // Conversations / Examples Cards
                    if (currentItem.conversations.isNotEmpty()) {
                        Text(
                            text = if (currentItem.category == "Endings") {
                                "Examples (${currentItem.conversations.sumOf { it.lines.size }})"
                            } else {
                                "Conversations (${currentItem.conversations.size})"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .depthScrollItem(depthHost)
                        )

                        currentItem.conversations.forEach { conv ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollItem(depthHost)
                            ) {
                                SpokenConversationCard(
                                    conversation = conv,
                                    onSpeak = { text -> viewModel.speakKorean(text) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SpokenConversationCard(
    conversation: SpokenConversation,
    onSpeak: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 10.dp)) {
            Text(
                text = conversation.title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )

            conversation.lines.forEachIndexed { idx, line ->
                SpokenDialogueLineRow(
                    line = line,
                    onSpeak = {
                        val speakable = TenseDataLoader.extractSpeakableKorean(line.korean)
                        if (speakable.isNotEmpty()) onSpeak(speakable)
                    }
                )
                if (idx < conversation.lines.lastIndex) {
                    HorizontalDivider(
                        color = MinimalBorderSubtle,
                        thickness = 0.6.dp,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SpokenDialogueLineRow(
    line: SpokenDialogueLine,
    onSpeak: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSpeak)
            .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        if (!line.speaker.isNullOrBlank()) {
            val isSpeakerA = line.speaker == "A"
            Surface(
                shape = CircleShape,
                color = if (isSpeakerA) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = line.speaker,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSpeakerA) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = line.korean,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!line.meaning.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = line.meaning,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = MinimalTextSecondary
                )
            }
        }

        IconButton(
            onClick = onSpeak,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "Listen",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}
