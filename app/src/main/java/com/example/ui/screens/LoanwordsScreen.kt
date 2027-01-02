package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.example.data.LoanwordCategory
import com.example.data.OthersContentLoader
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.SavedBookmarkIconButton
import com.example.ui.components.pressScale
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private fun cleanSpeakableKorean(raw: String): String {
    return raw.substringBefore("/").substringBefore("(").trim()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoanwordsScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val categories by produceState<List<LoanwordCategory>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadLoanwords(context) }
    }
    var searchOpen by remember {
        mutableStateOf(StudyProgressStore.getBoolean(context, "loan_search_open", false))
    }
    var searchQuery by remember {
        mutableStateOf(StudyProgressStore.getString(context, "loan_query", ""))
    }
    var selectedCatId by remember {
        mutableStateOf(StudyProgressStore.getString(context, "loan_selected_cat", "all").ifBlank { "all" })
    }
    var expandedKey by remember {
        val saved = StudyProgressStore.getStringOrNull(context, "loan_expanded")
        mutableStateOf(saved?.takeIf { it.isNotEmpty() })
    }

    val filterTabs = remember {
        listOf(
            "all" to "All",
            "lk_food" to "Food",
            "lk_transport_places" to "Places",
            "lk_tech_home" to "Tech",
            "lk_tricky_konglish" to "Konglish",
            "lk_clothes_daily" to "Daily",
            "lk_work_office" to "Work",
            "lk_health_sports" to "Sports"
        )
    }

    val displayedItems = remember(categories, selectedCatId, searchQuery) {
        val list = categories ?: return@remember emptyList()
        val catFiltered = if (selectedCatId == "all") list else list.filter { it.id == selectedCatId }
        val q = searchQuery.trim().lowercase()
        catFiltered.flatMap { cat ->
            cat.items.filter {
                q.isEmpty() ||
                    it.korean.lowercase().contains(q) ||
                    it.origin.lowercase().contains(q) ||
                    it.nepali.lowercase().contains(q)
            }.map { cat.id to it }
        }
    }

    val listState = rememberPersistentLazyListState(
        key = "loan_list_$selectedCatId",
        isReady = categories != null,
        itemCount = displayedItems.size + 1
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "외래어",
            onBackClick = onBackClick,
            backTestTag = "loanwords_back_btn"
        ) {
            IconButton(
                onClick = {
                    val nextOpen = !searchOpen
                    if (!nextOpen) {
                        searchQuery = ""
                        StudyProgressStore.putString(context, "loan_query", "")
                    }
                    searchOpen = nextOpen
                    StudyProgressStore.putBoolean(context, "loan_search_open", nextOpen)
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("loanwords_search_toggle")
            ) {
                Icon(
                    imageVector = if (searchOpen) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = "Search loanwords",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        val reduceMotion = LocalReduceMotion.current
        AnimatedVisibility(
            visible = searchOpen,
            enter = AppMotionSpecs.expandFadeIn(reduceMotion),
            exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    StudyProgressStore.putString(context, "loan_query", it)
                },
                placeholder = { Text("Search e.g. 커피, 노트북, 원룸") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("loanwords_search_input")
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filterTabs.forEach { (id, label) ->
                val isSelected = selectedCatId == id
                val chipInteraction = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .pressScale(chipInteraction, pressedScale = 0.94f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(
                            interactionSource = chipInteraction,
                            indication = LocalIndication.current
                        ) {
                            selectedCatId = id
                            StudyProgressStore.putString(context, "loan_selected_cat", id)
                        }
                        .testTag("loanword_filter_$id")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (categories == null) {
            CenteredLoader(Modifier.weight(1f))
        } else {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item(key = "loanwords_intro") {
                        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "loanwords_intro")) {
                            SectionIntroCard(
                                spec = SectionIntroSpec(
                                    summaryNepali = "अंग्रेजी वा अन्य विदेशी भाषाबाट कोरियाली उच्चारणमा भित्रिएका शब्दहरूलाई Loanwords (외래어) भनिन्छ। कतिपय शब्द अंग्रेजी जस्तै सुनिन्छन्, तर कतिपय शब्द कोरियालीमै अलग अर्थमा प्रयोग हुन्छन् — त्यसलाई Konglish (कोरियाली अंग्रेजी) भनिन्छ। यी चिन्नाले कोरियामा पसल, अफिस र रेस्टुरेन्टमा एकदमै छिटो बुझ्न सकिन्छ।",
                                    examples = listOf(
                                        SectionIntroExample("커피 · 버스 · 택시", "कफी (Coffee) · बस (Bus) · ट्याक्सी (Taxi)।"),
                                        SectionIntroExample("노트북 (Notebook)", "कपि होइन! कोरियामा 'ल्यापटप (Laptop)' लाई 노트북 भनिन्छ।"),
                                        SectionIntroExample("아르바이트 / 알바", "जर्मन शब्दबाट आएको: पार्ट-टाइम काम (Part-time job)।"),
                                        SectionIntroExample("에어컨 · 핸드폰 · 와이파이", "एसी (AC) · मोबाइल फोन (Mobile) · वाइफाइ (Wi-Fi)।")
                                    ),
                                    testTag = "loanwords_intro_card"
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }

                    items(displayedItems, key = { (catId, item) -> "${catId}_${item.korean}" }) { (catId, item) ->
                        val rowKey = "${catId}_${item.korean}"
                        val isExpanded = expandedKey == rowKey
                        val onQuickSave = rememberQuickSaveHandler()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, rowKey)
                                .subtleScrollSpring(key = "loan_$rowKey")
                                .background(MaterialTheme.colorScheme.surface)
                                .quickSaveClickable(
                                    onClick = {
                                        val nextExpanded = if (isExpanded) null else rowKey
                                        expandedKey = nextExpanded
                                        StudyProgressStore.putString(context, "loan_expanded", nextExpanded ?: "")
                                    },
                                    onLongClick = {
                                        onQuickSave(
                                            UniversalSavedItem(
                                                id = "loanword:$rowKey",
                                                sourceLabel = "Loanword · ${item.origin}",
                                                primaryKo = item.korean,
                                                meaningEn = item.origin,
                                                meaningNe = item.nepali,
                                                extraNote = item.exampleKorean,
                                                speakText = cleanSpeakableKorean(item.korean)
                                            )
                                        )
                                    }
                                )
                                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = item.korean,
                                            fontSize = 16.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (item.origin.isNotBlank()) {
                                            Text(
                                                text = item.origin,
                                                fontSize = 13.5.sp,
                                                color = MinimalTextSecondary,
                                                modifier = Modifier.align(Alignment.CenterVertically)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = item.nepali,
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp,
                                        color = MinimalTextSecondary
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.speakKorean(cleanSpeakableKorean(item.korean)) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Speak word",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                                exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
                            ) {
                                Column(modifier = Modifier.padding(top = 10.dp)) {
                                    HorizontalDivider(color = MinimalBorderSubtle)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Example",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MinimalTextSecondary
                                        )
                                        SavedBookmarkIconButton(
                                            item = UniversalSavedItem(
                                                id = "loanword:$rowKey",
                                                sourceLabel = "Loanword · ${item.origin}",
                                                primaryKo = item.korean,
                                                meaningEn = item.origin,
                                                meaningNe = item.nepali,
                                                extraNote = item.exampleKorean,
                                                speakText = cleanSpeakableKorean(item.korean)
                                            ),
                                            testTag = "loanword_bookmark_$rowKey"
                                        )
                                    }
                                    CleanExampleRow(
                                        korean = item.exampleKorean,
                                        nepali = item.exampleNepali,
                                        onSpeak = { viewModel.speakKorean(item.exampleKorean) }
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                    }
                }
            }
        }
    }
}
