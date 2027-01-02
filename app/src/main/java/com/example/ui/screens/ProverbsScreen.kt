package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProverbCategory
import com.example.data.ProverbEntry
import com.example.data.ProverbsRepository
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.AppSprings
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.SavedBookmarkIconButton
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class ProverbFilterTab(val label: String) {
    ALL("All"),
    PROVERBS("Proverbs · 속담"),
    IDIOMS("Idioms · 관용어")
}

@Composable
fun ProverbsScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val entries by produceState<List<ProverbEntry>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            ProverbsRepository.loadEntries(context)
        }
    }

    var selectedTab by remember {
        val raw = StudyProgressStore.getString(context, "proverbs_filter_tab", ProverbFilterTab.ALL.name)
        mutableStateOf(ProverbFilterTab.entries.firstOrNull { it.name == raw } ?: ProverbFilterTab.ALL)
    }
    var showSearch by remember {
        mutableStateOf(StudyProgressStore.getBoolean(context, "proverbs_search_open", false))
    }
    var searchQuery by remember {
        mutableStateOf(StudyProgressStore.getString(context, "proverbs_query", ""))
    }
    var expandedId by remember {
        mutableStateOf(StudyProgressStore.getString(context, "proverbs_expanded_id", ""))
    }
    var pendingScrollId by remember {
        mutableStateOf(StudyProgressStore.getString(context, "proverbs_scroll_target_id", ""))
    }

    val allItems = entries.orEmpty()
    val proverbsCount = remember(allItems) { allItems.count { it.category == ProverbCategory.PROVERB } }
    val idiomsCount = remember(allItems) { allItems.count { it.category == ProverbCategory.IDIOM } }

    val filteredItems = remember(allItems, selectedTab, searchQuery) {
        val tabItems = when (selectedTab) {
            ProverbFilterTab.ALL -> allItems
            ProverbFilterTab.PROVERBS -> allItems.filter { it.category == ProverbCategory.PROVERB }
            ProverbFilterTab.IDIOMS -> allItems.filter { it.category == ProverbCategory.IDIOM }
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            tabItems
        } else {
            tabItems.filter { item ->
                item.korean.contains(q, ignoreCase = true) ||
                    item.literalMeaning.contains(q, ignoreCase = true) ||
                    item.nepaliMeaning.contains(q, ignoreCase = true) ||
                    item.nepaliMessage.contains(q, ignoreCase = true) ||
                    item.englishMeaning.contains(q, ignoreCase = true) ||
                    item.examples.any { ex ->
                        ex.korean.contains(q, ignoreCase = true) ||
                            ex.english.contains(q, ignoreCase = true) ||
                            ex.nepali.contains(q, ignoreCase = true)
                    }
            }
        }
    }

    val listState = rememberPersistentLazyListState(
        key = "proverbs_list_${selectedTab.name}",
        isReady = entries != null,
        itemCount = if (filteredItems.isEmpty()) 2 else filteredItems.size + 1
    )

    LaunchedEffect(allItems, pendingScrollId) {
        val target = pendingScrollId
        if (target.isNotEmpty() && allItems.isNotEmpty()) {
            val matched = allItems.firstOrNull { it.id == target }
            if (matched != null) {
                val neededTab = when {
                    selectedTab == ProverbFilterTab.ALL -> ProverbFilterTab.ALL
                    matched.category == ProverbCategory.IDIOM && selectedTab != ProverbFilterTab.IDIOMS ->
                        ProverbFilterTab.IDIOMS
                    matched.category == ProverbCategory.PROVERB && selectedTab != ProverbFilterTab.PROVERBS ->
                        ProverbFilterTab.PROVERBS
                    else -> selectedTab
                }
                if (neededTab != selectedTab) {
                    selectedTab = neededTab
                    StudyProgressStore.putString(context, "proverbs_filter_tab", neededTab.name)
                }
                val targetList = when (neededTab) {
                    ProverbFilterTab.ALL -> allItems
                    ProverbFilterTab.PROVERBS -> allItems.filter { it.category == ProverbCategory.PROVERB }
                    ProverbFilterTab.IDIOMS -> allItems.filter { it.category == ProverbCategory.IDIOM }
                }
                val targetIdx = targetList.indexOfFirst { it.id == target }
                if (targetIdx >= 0) {
                    expandedId = target
                    StudyProgressStore.putString(context, "proverbs_expanded_id", target)
                    listState.scrollToItem(targetIdx + 1)
                }
            }
            pendingScrollId = ""
            StudyProgressStore.putString(context, "proverbs_scroll_target_id", "")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "속담 · 관용어",
            onBackClick = onBackClick,
            backTestTag = "proverbs_back_btn"
        ) {
            IconButton(
                onClick = {
                    val nextOpen = !showSearch
                    if (!nextOpen) {
                        searchQuery = ""
                        StudyProgressStore.putString(context, "proverbs_query", "")
                    }
                    showSearch = nextOpen
                    StudyProgressStore.putBoolean(context, "proverbs_search_open", nextOpen)
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("proverbs_search_toggle_btn")
            ) {
                Icon(
                    imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = if (showSearch) "Close filter" else "Filter proverbs and idioms",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        val reduceMotion = LocalReduceMotion.current
        AnimatedVisibility(
            visible = showSearch,
            enter = AppMotionSpecs.expandFadeIn(reduceMotion),
            exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    StudyProgressStore.putString(context, "proverbs_query", it)
                },
                placeholder = { Text("Filter in Korean, Nepali, or English...", fontSize = 13.5.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MinimalBorder
                ),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                searchQuery = ""
                                StudyProgressStore.putString(context, "proverbs_query", "")
                            },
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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("proverbs_search_input")
            )
        }

        if (entries != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProverbFilterTab.entries.forEach { tab ->
                    val count = when (tab) {
                        ProverbFilterTab.ALL -> allItems.size
                        ProverbFilterTab.PROVERBS -> proverbsCount
                        ProverbFilterTab.IDIOMS -> idiomsCount
                    }
                    val selected = tab == selectedTab
                    val tabInteraction = remember { MutableInteractionSource() }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MinimalBorder
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .defaultMinSize(minHeight = 36.dp)
                            .pressScale(tabInteraction, pressedScale = 0.94f)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(
                                interactionSource = tabInteraction,
                                indication = LocalIndication.current
                            ) {
                                selectedTab = tab
                                StudyProgressStore.putString(context, "proverbs_filter_tab", tab.name)
                            }
                            .testTag("proverbs_tab_${tab.name.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${tab.label} ($count)",
                                fontSize = 12.sp,
                                maxLines = 1,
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

        if (entries == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        } else {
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
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "proverbs_intro") {
                        Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "proverbs_intro")) {
                            SectionIntroCard(
                                spec = SectionIntroSpec(
                                    summaryNepali = "कोरियाली समाजमा पुर्खौँदेखि बोलिने उखान-टुक्का (Proverbs — 속담) र परम्परागत मुहावरा (Idioms — 관용어) नेपालीमा वास्तविक अर्थ र उदाहरण वाक्यसहित यहाँ राखिएका छन्। यस्ता भनाइको शब्दशः अर्थ भन्दा भित्री भाव अलग हुन्छ; यी जान्नाले कोरियाली संस्कृति र बोलचाल अझ गहिराइमा बुझिन्छ।",
                                    examples = listOf(
                                        SectionIntroExample("가는 말이 고와야 오는 말이 곱다", "राम्रो बोले मात्र राम्रो जवाफ पाइन्छ (जस्तो व्यवहार, त्यस्तै फल)।"),
                                        SectionIntroExample("식은 죽 먹기", "धेरै सजिलो काम (अक्षरशः 'चिसो जाउलो खानु')।"),
                                        SectionIntroExample("티끌 모아 태산", "थोरै-थोरै जम्मा गरे ठूलो पहाड बन्छ (थोपा-थोपाले समुद्र)।"),
                                        SectionIntroExample("백지장도 맞들면 낫다", "साधारण कागज पनि मिलेर उठाए हल्का हुन्छ (मिलेर काम गर्दा सजिलो)।")
                                    ),
                                    testTag = "proverbs_intro_card"
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }

                    if (filteredItems.isEmpty()) {
                        item(key = "proverbs_empty") {
                            Text(
                                text = "No matching proverbs or idioms found.",
                                fontSize = 14.5.sp,
                                color = MinimalTextSecondary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, "proverbs_empty")
                                    .padding(24.dp)
                            )
                        }
                    } else {
                        items(filteredItems, key = { it.id }) { item ->
                            val isExpanded = expandedId == item.id
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, item.id)
                            ) {
                                ProverbAccordionItem(
                                    item = item,
                                    isExpanded = isExpanded,
                                    onToggle = {
                                        val nextId = if (isExpanded) "" else item.id
                                        expandedId = nextId
                                        StudyProgressStore.putString(context, "proverbs_expanded_id", nextId)
                                    },
                                    onSpeak = { viewModel.speakKorean(it) }
                                )
                                HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ProverbAccordionItem(
    item: ProverbEntry,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val chevronAngle by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = if (reduceMotion) snap() else AppSprings.snappyDetent,
        label = "proverb_chevron"
    )
    val onQuickSave = rememberQuickSaveHandler()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .subtleScrollSpring(key = "prov_${item.id}")
            .background(
                if (isExpanded) {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .quickSaveClickable(
                    onClick = onToggle,
                    onLongClick = {
                        onQuickSave(
                            UniversalSavedItem(
                                id = "proverb:${item.id}",
                                sourceLabel = if (item.category == ProverbCategory.IDIOM) "Idiom (관용어)" else "Proverb (속담)",
                                primaryKo = item.korean,
                                meaningEn = item.englishMeaning,
                                meaningNe = item.nepaliMeaning,
                                extraNote = item.nepaliMessage.ifBlank { item.literalMeaning },
                                speakText = item.korean
                            )
                        )
                    }
                )
                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
                .testTag("proverb_row_${item.id}"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.number}. ${item.korean}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = item.englishMeaning.ifBlank { item.nepaliMeaning },
                    fontSize = 13.sp,
                    color = MinimalTextSecondary,
                    lineHeight = 18.sp,
                    maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onSpeak(item.korean) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("proverb_speak_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Speak ${item.korean}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .padding(end = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse ${item.korean}" else "Expand ${item.korean}",
                        tint = MinimalTextMuted,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(chevronAngle)
                    )
                }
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
                    .padding(start = 16.dp, end = 14.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HorizontalDivider(
                    color = MinimalBorderSubtle,
                    thickness = 0.8.dp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (item.literalMeaning.isNotBlank()) {
                            ProverbDetailBlock(
                                label = "직역 · Literal",
                                body = item.literalMeaning
                            )
                        } else if (item.nepaliMeaning.isNotBlank()) {
                            Text(
                                text = if (item.category == ProverbCategory.IDIOM) "नेपाली अर्थ" else "नेपालीमा वास्तविक अर्थ",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MinimalTextMuted
                            )
                        }
                    }
                    SavedBookmarkIconButton(
                        item = UniversalSavedItem(
                            id = "proverb:${item.id}",
                            sourceLabel = if (item.category == ProverbCategory.IDIOM) "Idiom (관용어)" else "Proverb (속담)",
                            primaryKo = item.korean,
                            meaningEn = item.englishMeaning,
                            meaningNe = item.nepaliMeaning,
                            extraNote = item.nepaliMessage.ifBlank { item.literalMeaning },
                            speakText = item.korean
                        ),
                        testTag = "proverb_bookmark_${item.id}"
                    )
                }

                if (item.nepaliMeaning.isNotBlank()) {
                    ProverbDetailBlock(
                        label = if (item.category == ProverbCategory.IDIOM) "नेपाली अर्थ" else "नेपालीमा वास्तविक अर्थ",
                        body = item.nepaliMeaning
                    )
                }

                if (item.nepaliMessage.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "यसले दिन खोजेको सन्देश",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = item.nepaliMessage,
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (item.englishMeaning.isNotBlank()) {
                    ProverbDetailBlock(
                        label = "English Meaning",
                        body = item.englishMeaning
                    )
                }

                if (item.examples.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Examples",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MinimalTextMuted
                    )

                    item.examples.forEach { ex ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSpeak(ex.korean) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = ex.korean,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 21.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (ex.nepali.isNotBlank()) {
                                        Text(
                                            text = ex.nepali,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                                        )
                                    }
                                    if (ex.english.isNotBlank()) {
                                        Text(
                                            text = ex.english,
                                            fontSize = 12.5.sp,
                                            lineHeight = 18.sp,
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

@Composable
private fun ProverbDetailBlock(
    label: String,
    body: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MinimalTextMuted
        )
        Text(
            text = body,
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
