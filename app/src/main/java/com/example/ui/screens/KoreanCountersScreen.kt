package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CounterItem
import com.example.data.CountersData
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.SavedBookmarkIconButton
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.rememberNavState
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun KoreanCountersScreen(
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var selectedTab by rememberNavState("counters_selected_tab") { 0 }
    var expandedId by rememberNavState<String?>("counters_expanded_id") { null }

    val sinoCounters = CountersData.sinoKoreanCounters
    val nativeCounters = CountersData.nativeKoreanCounters
    val currentList = when (selectedTab) {
        0 -> sinoCounters
        1 -> nativeCounters
        else -> sinoCounters + nativeCounters
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "단위 명사",
            onBackClick = onBackClick,
            backTestTag = "counters_back_btn"
        ) {
            IconButton(
                onClick = {
                    val text = currentList.joinToString("\n\n") { item ->
                        "${item.unit} (${item.title}) — ${item.ruleDescription}"
                    }
                    clipboardManager.setText(AnnotatedString(text))
                    Toast.makeText(context, "Copied counters!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.size(48.dp).testTag("counters_copy_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy counters",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onNavigateToSearch,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        val tabs = listOf(
            "Sino-Korean (${sinoCounters.size})",
            "Native Korean (${nativeCounters.size})",
            "Quick Rules"
        )

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 16.dp,
            divider = { HorizontalDivider(color = MinimalBorderSubtle) },
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        ) {
            tabs.forEachIndexed { index, tabTitle ->
                Tab(
                    selected = selectedTab == index,
                    onClick = {
                        selectedTab = index
                        expandedId = null
                    },
                    text = {
                        Text(
                            text = tabTitle,
                            fontSize = 13.5.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == index) MaterialTheme.colorScheme.primary else MinimalTextSecondary
                        )
                    }
                )
            }
        }

        if (selectedTab == 2) {
            QuickMapAndRulesSection(
                onSpeak = { viewModel.speakKorean(it) },
                modifier = Modifier.weight(1f)
            )
        } else {
            val quickTip = if (selectedTab == 0) {
                "Use Sino numbers: 일, 이, 삼, 사, 오..."
            } else {
                "Shorten before counter: 하나→한 · 둘→두 · 셋→세 · 넷→네 · 스물→스무"
            }

            val listState = rememberPersistentLazyListState(
                key = "counters_list_$selectedTab",
                isReady = currentList.isNotEmpty(),
                itemCount = 1 + currentList.size
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item(key = "tip_$selectedTab") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "tip_$selectedTab")
                                .background(MaterialTheme.colorScheme.surface)
                        ) {
                            SectionIntroCard(
                                spec = SectionIntroSpec(
                                    summaryNepali = "कोरियामा मान्छे, सामान, जनावर, कप, बोतल वा किताब गन्दा संख्याको पछाडि गन्ने एकाइ (Counter Words — 단위 명사) अनिवार्य राखिन्छ (नेपालीको 'वटा, जना, थान' जस्तै)। मुख्य नियम: कुन वस्तु गन्दैछौँ भन्ने अनुसार Pure Korean संख्या (하나→한, 둘→두, 셋→세, 넷→네) वा Sino-Korean संख्या (일, 이, 삼...) लाग्छ।",
                                    examples = listOf(
                                        SectionIntroExample("사과 두 개 / 커피 세 잔", "स्याउ २ वटा / कफी ३ कप (Native: 개, 잔, 병, 권)।"),
                                        SectionIntroExample("사람 네 명 / 학생 한 분", "मान्छे ४ जना / विद्यार्थी १ जना (नम्र: 분)।"),
                                        SectionIntroExample("자동차 한 대 / 강아지 두 마리", "गाडी १ वटा (मेसिन: 대) / कुकुर २ वटा (जनावर: 마리)।"),
                                        SectionIntroExample("삼 층 / 오 분 / 이만 원", "३ तल्ला / ५ मिनेट / २० हजार वोन (Sino: 층, 분, 원)।")
                                    ),
                                    testTag = "counters_intro_card"
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                            Text(
                                text = quickTip,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }

                    items(currentList, key = { it.id }) { item ->
                        val isExpanded = expandedId == item.id
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, item.id)
                        ) {
                            CleanCounterRow(
                                item = item,
                                isExpanded = isExpanded,
                                onToggle = {
                                    val next = if (isExpanded) null else item.id
                                    expandedId = next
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

@Composable
private fun CleanCounterRow(
    item: CounterItem,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val displayTitle = remember(item.title) {
        item.title.replace(Regex("^\\d+\\.\\s*"), "")
    }
    val onQuickSave = rememberQuickSaveHandler()
    val reduceMotion = LocalReduceMotion.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .subtleScrollSpring(key = "counter_${item.id}")
            .background(MaterialTheme.colorScheme.surface)
            .quickSaveClickable(
                onClick = onToggle,
                onLongClick = {
                    onQuickSave(
                        UniversalSavedItem(
                            id = "counter:${item.id}",
                            sourceLabel = "Counter (${item.unit})",
                            primaryKo = item.unit,
                            meaningEn = displayTitle,
                            meaningNe = item.ruleDescription,
                            speakText = item.unit
                        )
                    )
                }
            )
            .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${item.number}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayTitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.ruleDescription,
                    fontSize = 13.sp,
                    color = MinimalTextSecondary,
                    maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { onSpeak(item.unit) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Speak ${item.unit}",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Icon(
                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = MinimalTextMuted,
                modifier = Modifier.padding(end = 8.dp).size(20.dp)
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = AppMotionSpecs.expandFadeIn(reduceMotion),
            exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HorizontalDivider(color = MinimalBorderSubtle)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Unit · ${item.unit}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MinimalTextMuted
                    )
                    SavedBookmarkIconButton(
                        item = UniversalSavedItem(
                            id = "counter:${item.id}",
                            sourceLabel = "Counter (${item.unit})",
                            primaryKo = item.unit,
                            meaningEn = displayTitle,
                            meaningNe = item.ruleDescription,
                            speakText = item.unit
                        ),
                        testTag = "counter_bookmark_${item.id}"
                    )
                }
                if (item.forms.isNotEmpty()) {
                    item.forms.forEach { form ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable { onSpeak(form.substringBefore("→").trim()) }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = form,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Speak form",
                                tint = MinimalTextMuted,
                                modifier = Modifier.padding(top = 2.dp).size(16.dp)
                            )
                        }
                    }
                }
                if (item.examples.isNotEmpty()) {
                    HorizontalDivider(color = MinimalBorderSubtle)
                    item.examples.forEach { (koreanEx, translation) ->
                        CleanExampleRow(
                            korean = koreanEx,
                            nepali = translation,
                            onSpeak = { onSpeak(koreanEx) }
                        )
                    }
                }
                if (item.specialNote.isNotEmpty()) {
                    Text(
                        text = item.specialNote,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = MinimalTextSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickMapAndRulesSection(
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val rulesListState = rememberPersistentLazyListState(
        key = "counters_quick_rules",
        isReady = true,
        itemCount = 2 + CountersData.quickMapRules.size
    )
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            state = rulesListState,
            modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item(key = "time_rule") {
                Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(rulesListState, "time_rule")) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "समय (Hours & Minutes)",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "घण्टा (시) = Native (한, 두, 세...)  ·  मिनेट (분) = Sino (일, 이, 삼...)",
                            fontSize = 13.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        CleanExampleRow(
                            korean = "세 시 삼십 분 · 세 시 반",
                            nepali = "साढे ३ बजे (3:30)",
                            onSpeak = { onSpeak("세 시 반") }
                        )
                    }
                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                }
            }

            item(key = "age_rule") {
                Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(rulesListState, "age_rule")) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "उमेर (Age: 살 vs 세)",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "दैनिक: Native + 살 (스무 살)  ·  औपचारिक: Sino + 세 (이십 세)",
                            fontSize = 13.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                }
            }

            items(CountersData.quickMapRules, key = { it.first }) { (cat, counter) ->
                Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(rulesListState, cat)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .subtleScrollSpring(key = "counter_rule_$cat")
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = cat,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = counter,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                }
            }
        }
    }
}
