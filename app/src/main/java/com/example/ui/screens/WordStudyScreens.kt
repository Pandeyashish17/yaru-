package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConnectorGroup
import com.example.data.StudyProgressStore
import com.example.data.StudyWordEntry
import com.example.data.UniversalSavedItem
import com.example.data.WordStudyLoader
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
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AdverbsScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    WordStudyAccordionScreen(
        studyType = "adverbs",
        title = "Adverbs",
        searchPlaceholder = "Search e.g. 아주, 빨리, 아직",
        intro = SectionIntroSpec(
            summaryNepali = "कुनै काम कति बेला, कति पटक, कति मात्रामा वा कसरी भयो (जस्तै धेरै, छिटो, अझै, सधैँ, एकदमै) भनेर क्रिया वा विशेषणको तरिका खुलाउने शब्दलाई Adverbs (부사 — क्रियाविशेषण) भनिन्छ। यी शब्दले वाक्यलाई स्पष्ट र स्वाभाविक बनाउँछन्।",
            examples = listOf(
                SectionIntroExample("아주 / 너무 / 정말", "धेरै / अति / साँच्चै (Very / Too much / Really)।"),
                SectionIntroExample("빨리 / 천천히", "छिटो / बिस्तारै (Quickly / Slowly)।"),
                SectionIntroExample("항상 / 자주 / 가끔", "सधैँ / प्रायः / कहिलेकाहीँ (Frequency)।"),
                SectionIntroExample("아직 / 이미 / 벌써", "अझै / पहिले नै / अहिले नै भइसक्यो (Time)।")
            )
        ),
        viewModel = viewModel,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun ConnectorsScreen(
    onOpenGroup: (String) -> Unit,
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

    var showSearch by remember {
        mutableStateOf(StudyProgressStore.getBoolean(context, "connectors_search_open", false))
    }
    var searchQuery by remember {
        mutableStateOf(StudyProgressStore.getString(context, "connectors_query", ""))
    }

    val allGroups = groups.orEmpty()
    val filteredGroups = remember(allGroups, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            allGroups
        } else {
            allGroups.filter { grp ->
                grp.sharedNepaliMeaning.contains(q, ignoreCase = true) ||
                    grp.items.any { item ->
                        item.korean.contains(q, ignoreCase = true) ||
                            item.nepaliMeaning.contains(q, ignoreCase = true) ||
                            item.explanationNepali.contains(q, ignoreCase = true) ||
                            item.examples.any { ex ->
                                ex.korean.contains(q, ignoreCase = true) ||
                                    ex.nepali.contains(q, ignoreCase = true)
                            }
                    }
            }
        }
    }

    val listState = rememberPersistentLazyListState(
        key = "connectors_grouped_list",
        isReady = groups != null,
        itemCount = if (filteredGroups.isEmpty()) 2 else filteredGroups.size + 1
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("connectors_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Connectors",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (allGroups.isNotEmpty()) {
                                Text(
                                    text = "${filteredGroups.size} meanings",
                                    fontSize = 11.5.sp,
                                    color = MinimalTextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            val nextOpen = !showSearch
                            if (!nextOpen) {
                                searchQuery = ""
                                StudyProgressStore.putString(context, "connectors_query", "")
                            }
                            showSearch = nextOpen
                            StudyProgressStore.putBoolean(context, "connectors_search_open", nextOpen)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("connectors_search_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = if (showSearch) "Close search" else "Search",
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
                            StudyProgressStore.putString(context, "connectors_query", it)
                        },
                        placeholder = { Text("Search e.g. 그리고, 그래서, 근데, 하지만", fontSize = 14.sp) },
                        singleLine = true,
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        searchQuery = ""
                                        StudyProgressStore.putString(context, "connectors_query", "")
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                            .testTag("connectors_search_input")
                    )
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (groups == null) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        } else {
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
                    item(key = "connectors_intro") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "connectors_intro")
                        ) {
                            SectionIntroCard(
                                spec = SectionIntroSpec(
                                    summaryNepali = "दुईवटा वाक्य वा विचारलाई जोड्न ('र', 'त्यसैले', 'तर', 'त्यो भए पनि', 'अथवा') वाक्यको सुरुमा आउने शब्दहरूलाई Connectors (접속사 — संयोजक शब्द) भनिन्छ। एउटै नेपाली अर्थ दिने कोरियाली संयोजकहरू एकै लाइनमा राखिएका छन्; कुनै लाइनमा थिचेर अलग पेजमा सबैको सूक्ष्म फरक, नेपाली व्याख्या र उदाहरण पढ्नुहोस्।",
                                    examples = listOf(
                                        SectionIntroExample("그리고 · 그래서", "अनि / र (थप कुरा जोड्दा) · त्यसैले (परिणाम बताउँदा)।"),
                                        SectionIntroExample("근데 · 그런데 · 하지만", "तर / अनि नि (विपरीत कुरा वा विषय बदल्दा)।"),
                                        SectionIntroExample("그래도 · 그렇지만", "त्यो भए पनि / तैपनि (Even so / Nevertheless)।"),
                                        SectionIntroExample("그러면 · 그럼 · 그러니까", "त्यसो भए / त्यसो हुनाले (Then / So)।")
                                    ),
                                    testTag = "connectors_intro_card"
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }

                    if (filteredGroups.isEmpty()) {
                        item(key = "connectors_empty") {
                            Text(
                                text = "कुनै शब्द भेटिएन।",
                                fontSize = 15.sp,
                                color = MinimalTextSecondary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, "connectors_empty")
                                    .padding(24.dp)
                            )
                        }
                    } else {
                        items(filteredGroups, key = { it.id }) { group ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, group.id)
                            ) {
                                ConnectorGroupRow(
                                    group = group,
                                    onClick = { onOpenGroup(group.id) }
                                )
                                HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectorGroupRow(
    group: ConnectorGroup,
    onClick: () -> Unit
) {
    val rowInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .subtleScrollSpring(key = "conn_${group.id}")
            .pressScale(rowInteraction, pressedScale = 0.95f)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(
                interactionSource = rowInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("connectors_group_${group.id}"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = group.items.joinToString("  ·  ") { it.korean },
                fontSize = 17.5.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 25.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = group.sharedNepaliMeaning,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = MinimalTextSecondary
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Open ${group.sharedNepaliMeaning}",
            tint = MinimalTextMuted,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun WordStudyAccordionScreen(
    studyType: String,
    title: String,
    searchPlaceholder: String,
    intro: SectionIntroSpec,
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val entries by produceState<List<StudyWordEntry>?>(initialValue = null, context, studyType) {
        value = withContext(Dispatchers.IO) {
            if (studyType == "connectors") {
                WordStudyLoader.loadConnectors(context)
            } else {
                WordStudyLoader.loadAdverbs(context)
            }
        }
    }

    var showSearch by remember(studyType) {
        mutableStateOf(StudyProgressStore.getBoolean(context, "${studyType}_search_open", false))
    }
    var searchQuery by remember(studyType) {
        mutableStateOf(StudyProgressStore.getString(context, "${studyType}_query", ""))
    }
    var expandedId by remember(studyType) {
        mutableStateOf(StudyProgressStore.getString(context, "${studyType}_expanded_id", ""))
    }
    var pendingScrollId by remember(studyType) {
        mutableStateOf(StudyProgressStore.getString(context, "${studyType}_scroll_target_id", ""))
    }

    val allItems = entries.orEmpty()
    val filteredItems = remember(allItems, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            allItems
        } else {
            allItems.filter { item ->
                item.korean.contains(q, ignoreCase = true) ||
                    item.nepaliMeaning.contains(q, ignoreCase = true) ||
                    item.explanationNepali.contains(q, ignoreCase = true) ||
                    item.examples.any { ex ->
                        ex.korean.contains(q, ignoreCase = true) ||
                            ex.nepali.contains(q, ignoreCase = true)
                    }
            }
        }
    }

    val listState = rememberPersistentLazyListState(
        key = "${studyType}_list",
        isReady = entries != null,
        itemCount = if (filteredItems.isEmpty()) 2 else filteredItems.size + 1
    )

    // When arriving from Search with a specific target word, expand and scroll to it once loaded
    LaunchedEffect(filteredItems, pendingScrollId) {
        val target = pendingScrollId
        if (target.isNotEmpty() && filteredItems.isNotEmpty()) {
            val targetIdx = filteredItems.indexOfFirst { it.id == target }
            if (targetIdx >= 0) {
                expandedId = target
                StudyProgressStore.putString(context, "${studyType}_expanded_id", target)
                listState.scrollToItem(targetIdx + 1)
            }
            pendingScrollId = ""
            StudyProgressStore.putString(context, "${studyType}_scroll_target_id", "")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("${studyType}_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (allItems.isNotEmpty()) {
                                Text(
                                    text = "${filteredItems.size} words · Tap to expand",
                                    fontSize = 11.5.sp,
                                    color = MinimalTextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            val nextOpen = !showSearch
                            if (!nextOpen) {
                                searchQuery = ""
                                StudyProgressStore.putString(context, "${studyType}_query", "")
                            }
                            showSearch = nextOpen
                            StudyProgressStore.putBoolean(context, "${studyType}_search_open", nextOpen)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("${studyType}_search_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = if (showSearch) "Close search" else "Search",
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
                            StudyProgressStore.putString(context, "${studyType}_query", it)
                        },
                        placeholder = { Text(searchPlaceholder, fontSize = 14.sp) },
                        singleLine = true,
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        searchQuery = ""
                                        StudyProgressStore.putString(context, "${studyType}_query", "")
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                            .testTag("${studyType}_search_input")
                    )
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (entries == null) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        } else {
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
                    item(key = "${studyType}_intro") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "${studyType}_intro")
                        ) {
                            SectionIntroCard(
                                spec = intro.copy(testTag = "${studyType}_intro_card"),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }

                    if (filteredItems.isEmpty()) {
                        item(key = "${studyType}_empty") {
                            Text(
                                text = "कुनै शब्द भेटिएन।",
                                fontSize = 15.sp,
                                color = MinimalTextSecondary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, "${studyType}_empty")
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
                                WordStudyAccordionItem(
                                    studyType = studyType,
                                    item = item,
                                    isExpanded = isExpanded,
                                    onToggle = {
                                        val nextId = if (isExpanded) "" else item.id
                                        expandedId = nextId
                                        StudyProgressStore.putString(context, "${studyType}_expanded_id", nextId)
                                    },
                                    onSpeak = { viewModel.speakKorean(it) }
                                )
                                HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WordStudyAccordionItem(
    studyType: String,
    item: StudyWordEntry,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val chevronAngle by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = if (reduceMotion) snap() else AppSprings.snappyDetent,
        label = "accordion_chevron"
    )
    val onQuickSave = rememberQuickSaveHandler()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .subtleScrollSpring(key = "ws_${studyType}_${item.id}")
            .background(
                if (isExpanded) {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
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
                                id = "study:$studyType:${item.id}",
                                sourceLabel = if (studyType == "adverbs") "Adverb (부사)" else "Connector (접속사)",
                                primaryKo = item.korean,
                                meaningEn = "",
                                meaningNe = item.nepaliMeaning,
                                extraNote = item.explanationNepali,
                                speakText = item.korean
                            )
                        )
                    }
                )
                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
                .testTag("${studyType}_row_${item.id}"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.korean,
                    fontSize = 18.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.nepaliMeaning,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    color = MinimalTextSecondary,
                    maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onSpeak(item.korean) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${studyType}_speak_${item.id}")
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
                    .padding(start = 16.dp, end = 12.dp, bottom = 14.dp)
            ) {
                HorizontalDivider(
                    color = MinimalBorderSubtle,
                    thickness = 0.8.dp,
                    modifier = Modifier.padding(end = 8.dp, bottom = 10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (item.explanationNepali.isNotBlank()) {
                            Text(
                                text = item.explanationNepali,
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                                modifier = Modifier.padding(end = 4.dp, bottom = if (item.examples.isNotEmpty()) 10.dp else 0.dp)
                            )
                        }
                    }
                    SavedBookmarkIconButton(
                        item = UniversalSavedItem(
                            id = "study:$studyType:${item.id}",
                            sourceLabel = if (studyType == "adverbs") "Adverb (부사)" else "Connector (접속사)",
                            primaryKo = item.korean,
                            meaningEn = "",
                            meaningNe = item.nepaliMeaning,
                            extraNote = item.explanationNepali,
                            speakText = item.korean
                        ),
                        testTag = "${studyType}_bookmark_${item.id}"
                    )
                }

                if (item.examples.isNotEmpty()) {
                    Text(
                        text = "उदाहरणहरू",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MinimalTextMuted,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    item.examples.forEachIndexed { idx, ex ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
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
                                            fontSize = 13.sp,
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
                        if (idx == item.examples.lastIndex) {
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                    }
                }
            }
        }
    }
}
