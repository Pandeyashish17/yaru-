package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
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

    var selectedType by remember {
        mutableStateOf(
            StudyProgressStore.getString(context, "passive_causative_filter_type", "All")
                .takeIf { it in PassiveCausativeGuideLoader.TYPES } ?: "All"
        )
    }
    var guideExpanded by rememberSaveable { mutableStateOf(false) }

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
                                    StudyProgressStore.putString(context, "passive_causative_filter_type", type)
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
                    // Collapsed-by-default Nepali explanation accordion so screen starts super clean
                    item(key = "passive_causative_intro_accordion") {
                        PassiveCausativeIntroAccordion(
                            expanded = guideExpanded,
                            onToggle = { guideExpanded = !guideExpanded }
                        )
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                    }

                    if (resumeItem != null) {
                        item(key = "passive_causative_resume") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                                modifier = Modifier
                                    .fillMaxWidth()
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
                                            text = "Continue · ${resumeItem.type}",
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

@Composable
private fun PassiveCausativeIntroAccordion(
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val ext = LocalExtendedColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clickable(onClick = onToggle)
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .testTag("passive_causative_intro_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "피동 · 사동 भनेको के हो? (Nepali Explanation)",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse explanation" else "Expand explanation",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ext.noteBannerBg)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "१. Passive Verb (피동 — कर्मवाच्य)",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "जब कर्ताले आफैँ काम नगरी, कामको असर ऊमाथि पर्छ वा कुनै कुरा आफैँ हुन्छ, त्यसलाई 피동 भनिन्छ।\n• 문을 열었어요. (मैले ढोका खोलेँ।) → 문이 열렸어요. (ढोका खुल्यो।)",
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MinimalTextSecondary
                )
                Text(
                    text = "प्रत्ययहरू: 이 · 히 · 리 · 기",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                HorizontalDivider(color = ext.noteBannerBorder, thickness = 0.8.dp)

                Text(
                    text = "२. Causative Verb (사동 — प्रेरणार्थक)",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "जब अरू कसैलाई वा कुनै वस्तुलाई केही काम गर्न लगाइन्छ वा त्यस्तो अवस्था बनाइन्छ, त्यसलाई 사동 भनिन्छ।\n• 아이가 밥을 먹어요. (बच्चाले खान्छ।) → 엄마가 아이에게 밥을 먹여요. (आमाले बच्चालाई खुवाउनुहुन्छ।)",
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MinimalTextSecondary
                )
                Text(
                    text = "प्रत्ययहरू: 이 · 히 · 리 · 기 · 우 · 구 · 추",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )

                HorizontalDivider(color = ext.noteBannerBorder, thickness = 0.8.dp)

                Text(
                    text = "३. ध्यान दिनुपर्ने कुरा (-아/어지다, -되다)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "सबै verb मा 이/히/리/기 लाग्दैन। कतिपय शब्दमा -아/어지다 वा -되다 प्रयोग हुन्छ:",
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = MinimalTextSecondary
                )
                PassiveCausativeGuideLoader.EXTRA_CHANGE_OF_STATE_EXAMPLES.forEach { (pair, meaning) ->
                    Text(
                        text = "• $pair — $meaning",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MinimalTextSecondary
                    )
                }
            }
        }
    }
}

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
            .padding(start = 18.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
            .testTag("passive_causative_row_${item.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = item.displayTitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = item.type,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MinimalTextSecondary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            val nepaliLine = if (item.baseNepali.isNotBlank() && item.derivedNepali.isNotBlank()) {
                "${item.baseNepali} → ${item.derivedNepali}"
            } else {
                item.derivedNepali.replace("\n", " · ")
            }
            if (nepaliLine.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = nepaliLine,
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    maxLines = 1,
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
                    color = MinimalTextMuted,
                    maxLines = 1,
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
            CleanProgressHeader(
                currentIndex = safeIndex,
                total = list.size,
                label = currentItem.type
            )

            val scrollState = rememberPersistentScrollState(
                key = "passive_causative_detail_${currentItem.id}",
                isReady = true
            )

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                            ) {
                                Text(
                                    text = currentItem.type,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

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
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        currentItem.examples.forEach { ex ->
                            PassiveCausativeExampleCard(
                                example = ex,
                                onSpeak = {
                                    val s = TenseDataLoader.extractSpeakableKorean(ex.korean)
                                    if (s.isNotEmpty()) viewModel.speakKorean(s)
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            FocusedPagerFooter(
                currentIndex = safeIndex,
                total = list.size,
                onPrevious = { if (safeIndex > 0) currentIndex = safeIndex - 1 },
                onNext = { if (safeIndex < list.lastIndex) currentIndex = safeIndex + 1 },
                prevTag = "passive_causative_prev_btn",
                nextTag = "passive_causative_next_btn"
            )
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
            verticalAlignment = Alignment.CenterVertically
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
