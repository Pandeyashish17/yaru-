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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ContentCopy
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
import com.example.data.PassiveCausativeExample
import com.example.data.PassiveCausativeGuideLoader
import com.example.data.PassiveCausativeItem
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
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PassiveCausativeListScreen(
    viewModel: GrammarViewModel,
    onSelectItem: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val items by produceState<List<PassiveCausativeItem>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { PassiveCausativeGuideLoader.loadItems(context) }
    }

    var selectedType by rememberNavState("passive_causative_filter_type") { "All" }

    val filteredItems = remember(items, selectedType) {
        val all = items.orEmpty()
        if (selectedType == "All") all else all.filter { it.type == selectedType }
    }

    val counts = remember(items) {
        val all = items.orEmpty()
        mapOf(
            "All" to all.size,
            "Passive" to all.count { it.type == "Passive" },
            "Causative" to all.count { it.type == "Causative" },
            "Both" to all.count { it.type == "Both" }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Passive & Causative",
            onBackClick = onBackClick,
            backTestTag = "passive_causative_back_btn"
        ) {
            IconButton(
                onClick = onNavigateToSearch,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("passive_causative_search_btn")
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
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(PassiveCausativeGuideLoader.TYPES, key = { it }) { type ->
                        val selected = selectedType == type
                        val count = counts[type] ?: 0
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
                                    selectedType = type
                                }
                                .testTag("passive_causative_filter_${type.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "$type ($count)",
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

            val lastIdx = StudyProgressStore.getInt(context, "passive_causative_last_idx", -1)
            val resumeItem = items?.getOrNull(lastIdx)
            val listState = rememberPersistentLazyListState(
                key = "passive_causative_list_$selectedType",
                isReady = filteredItems.isNotEmpty(),
                itemCount = filteredItems.size + 3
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
                    item(key = "passive_causative_intro") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "passive_causative_intro")
                        ) {
                            PassiveCausativeIntroCard()
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                        }
                    }

                    if (resumeItem != null) {
                        item(key = "passive_causative_resume") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, "passive_causative_resume")
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectItem(resumeItem.index) }
                                    .testTag("passive_causative_resume_btn")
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
                                            text = resumeItem.displayTitle,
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

                    items(filteredItems, key = { it.id }) { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, item.id)
                        ) {
                            PassiveCausativeRow(
                                item = item,
                                onSpeak = {
                                    val speakable = TenseDataLoader.extractSpeakableKorean(item.derivedVerb)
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

@Composable
private fun PassiveCausativeIntroCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("passive_causative_intro_card"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SectionIntroCard(
            spec = SectionIntroSpec(
                badge = "피동 (Passive) · 사동 (Causative) — के हो?",
                summaryNepali = "कोरियालीमा काम कसले गरिरहेको छ भन्ने आधारमा क्रियाको रूप दुई तरिकाले बदलिन्छ:\n" +
                    "• Passive (피동 — कर्मवाच्य): काम कर्ताले नगरी आफैँ हुनु वा अरूबाट गरिनु ('खुल्नु, देखिनु, थुनिनु')। Verb मा -이/히/리/기 वा -아/어지다 / -되다 जोडिन्छ।\n" +
                    "• Causative (사동 — प्रेरणार्थक): आफैँ नगरी अरूलाई काम गर्न लगाउनु ('खुवाउनु, पढाउनु, देखाउनु')। Verb मा -이/히/리/기/우/구/추 वा -게 하다 जोडिन्छ।",
                examples = listOf(
                    SectionIntroExample("문이 열려요. (Passive)", "ढोका आफैँ खुल्छ (열다 खोल्नु → 열리다 खुल्नु)।"),
                    SectionIntroExample("글씨가 잘 보여요. (Passive)", "अक्षर राम्ररी देखिन्छ (보다 हेर्नु → 보이다 देखिनु)।"),
                    SectionIntroExample("아이에게 밥을 먹여요. (Causative)", "बच्चालाई खाना खुवाउँछु (먹다 खानु → 먹이다 खुवाउनु)।"),
                    SectionIntroExample("학생에게 책을 읽혀요. (Causative)", "विद्यार्थीलाई किताब पढाउँछु (읽다 पढ्नु → 읽히다 पढाउनु)।")
                )
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PassiveCausativeRow(
    item: PassiveCausativeItem,
    onSpeak: () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
            .testTag("passive_causative_row_${item.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.displayTitle,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            val nepaliLine = if (item.baseNepali.isNotBlank() && item.derivedNepali.isNotBlank()) {
                "${item.baseNepali} → ${item.derivedNepali}"
            } else {
                item.derivedNepali.replace("\n", " · ")
            }
            if (nepaliLine.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = nepaliLine,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val engLine = if (item.baseEnglish.isNotBlank() && item.derivedEnglish.isNotBlank()) {
                "${item.baseEnglish} → ${item.derivedEnglish}"
            } else {
                item.derivedEnglish
            }
            if (engLine.isNotBlank()) {
                Text(
                    text = engLine,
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
                contentDescription = "Listen to ${item.derivedVerb}",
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
fun PassiveCausativeDetailScreen(
    initialItemIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val items by produceState<List<PassiveCausativeItem>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { PassiveCausativeGuideLoader.loadItems(context) }
    }

    var currentIndex by rememberSaveable(initialItemIndex) {
        mutableIntStateOf(initialItemIndex.coerceAtLeast(0))
    }

    val list = items.orEmpty()
    val safeIndex = currentIndex.coerceIn(0, (list.size - 1).coerceAtLeast(0))
    val currentItem = list.getOrNull(safeIndex)

    LaunchedEffect(safeIndex, list.size) {
        if (list.isNotEmpty()) {
            StudyProgressStore.putInt(context, "passive_causative_last_idx", safeIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = currentItem?.displayTitle ?: "Passive & Causative",
            onBackClick = onBackClick,
            backTestTag = "passive_causative_detail_back_btn"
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
                    .testTag("passive_causative_copy_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy entry",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(
                onClick = onNavigateToSearch,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("passive_causative_detail_search_btn")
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
                key = "passive_causative_detail_${currentItem.id}",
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
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorder),
                        modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            if (currentItem.baseVerb.isNotBlank() && currentItem.baseNepali.isNotBlank()) {
                                VerbMeaningBlock(
                                    label = "Base Verb (मूल क्रिया)",
                                    verb = currentItem.baseVerb,
                                    nepali = currentItem.baseNepali,
                                    english = currentItem.baseEnglish,
                                    onSpeak = {
                                        val s = TenseDataLoader.extractSpeakableKorean(currentItem.baseVerb)
                                        if (s.isNotEmpty()) viewModel.speakKorean(s)
                                    }
                                )
                                HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                            } else if (currentItem.baseVerb.isNotBlank()) {
                                Text(
                                    text = "Base: ${currentItem.baseVerb}",
                                    fontSize = 13.sp,
                                    color = MinimalTextSecondary
                                )
                            }

                            VerbMeaningBlock(
                                label = if (currentItem.type == "Causative") {
                                    "Causative Verb (사동)"
                                } else if (currentItem.type == "Passive") {
                                    "Passive Verb (피동)"
                                } else {
                                    "Derived Form (피동 · 사동)"
                                },
                                verb = currentItem.derivedVerb,
                                nepali = currentItem.derivedNepali,
                                english = currentItem.derivedEnglish,
                                onSpeak = {
                                    val s = TenseDataLoader.extractSpeakableKorean(currentItem.derivedVerb)
                                    if (s.isNotEmpty()) viewModel.speakKorean(s)
                                }
                            )
                        }
                    }

                    if (currentItem.examples.isNotEmpty()) {
                        Text(
                            text = "Examples (${currentItem.examples.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 4.dp).depthScrollItem(depthHost)
                        )

                        currentItem.examples.forEach { ex ->
                            Box(modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)) {
                                PassiveCausativeExampleCard(
                                    example = ex,
                                    onSpeak = {
                                        val s = TenseDataLoader.extractSpeakableKorean(ex.korean)
                                        if (s.isNotEmpty()) viewModel.speakKorean(s)
                                    }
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
private fun VerbMeaningBlock(
    label: String,
    verb: String,
    nepali: String,
    english: String,
    onSpeak: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSpeak),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MinimalTextMuted
            )
            Text(
                text = verb,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (nepali.isNotBlank()) {
                Text(
                    text = nepali,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 21.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                )
            }
            if (english.isNotBlank()) {
                Text(
                    text = english,
                    fontSize = 13.sp,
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
                contentDescription = "Speak $verb",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun PassiveCausativeExampleCard(
    example: PassiveCausativeExample,
    onSpeak: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSpeak)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = example.korean,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (example.nepali.isNotBlank()) {
                    Text(
                        text = example.nepali,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                }
                if (example.english.isNotBlank()) {
                    Text(
                        text = example.english,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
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
                    contentDescription = "Listen",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
