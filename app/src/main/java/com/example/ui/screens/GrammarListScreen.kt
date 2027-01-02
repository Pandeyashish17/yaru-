package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GrammarSortMode
import com.example.data.SearchUsageStore
import com.example.data.SmartSortStore
import com.example.data.StudyProgressStore
import com.example.model.GrammarItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.SortMenuButton
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun GrammarListScreen(
    grammarType: String, // "noun" or "verb"
    viewModel: GrammarViewModel,
    onNavigateToDetail: (GrammarItem) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensureGrammarLoaded() }

    val allGrammar by viewModel.allItems.collectAsStateWithLifecycle()
    val isGrammarLoaded by viewModel.isGrammarLoaded.collectAsStateWithLifecycle()
    val isNoun = grammarType.equals("noun", ignoreCase = true)
    val title = if (isNoun) "Noun" else "Verb"

    val context = LocalContext.current
    var sortMode by remember { mutableStateOf(SmartSortStore.getGrammarSort(context)) }

    val rawCategoryPatterns = remember(allGrammar, isNoun) {
        if (isNoun) {
            allGrammar.filter { it.category.contains("Noun") }
        } else {
            allGrammar.filter { !it.category.contains("Noun") }
        }
    }

    LaunchedEffect(grammarType) {
        StudyProgressStore.saveLastVisitedSection(context, "grammar_list", grammarType)
    }

    val categoryPatterns by produceState(initialValue = rawCategoryPatterns, rawCategoryPatterns, sortMode) {
        value = withContext(Dispatchers.Default) {
            SmartSortStore.sortGrammar(rawCategoryPatterns, sortMode)
        }
    }

    val ext = LocalExtendedColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        // Single, Clean Top Bar (White background, black text, no second row)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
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
                            .testTag("grammar_list_back_btn")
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
                        Text(
                            text = "${categoryPatterns.size} patterns",
                            fontSize = 12.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    SortMenuButton(
                        selected = sortMode,
                        options = GrammarSortMode.entries,
                        labelOf = { it.label },
                        onSelect = { mode ->
                            sortMode = mode
                            SmartSortStore.setGrammarSort(context, mode)
                        },
                        testTagPrefix = "grammar"
                    )
                    // Search Icon Button -> opens dedicated search page
                    IconButton(
                        onClick = onNavigateToSearch,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("grammar_list_search_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        com.example.ui.theme.ThemeAccentDivider(
            height = 1.5.dp,
            fallbackColor = MinimalBorderSubtle
        )

        val listState = rememberPersistentLazyListState(
            key = "grammar_list_${grammarType.lowercase()}",
            isReady = categoryPatterns.isNotEmpty(),
            itemCount = categoryPatterns.size + 1
        )

        // Pattern list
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
                    .widthIn(max = 760.dp)
            ) {
            if (categoryPatterns.isEmpty()) {
                item(key = "grammar_list_empty", contentType = "empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!isGrammarLoaded) {
                            androidx.compose.material3.CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text(
                                text = "No patterns found",
                                fontSize = 14.sp,
                                color = MinimalTextSecondary
                            )
                        }
                    }
                }
            } else {
                item(
                    key = "grammar_list_intro_${grammarType.lowercase()}",
                    contentType = "intro_header"
                ) {
                    val isNoun = grammarType.equals("Noun", ignoreCase = true)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollEffect(listState, "grammar_list_intro_${grammarType.lowercase()}")
                    ) {
                        SectionIntroCard(
                            spec = if (isNoun) {
                                SectionIntroSpec(
                                    summaryNepali = "नाम (Noun — व्यक्ति, ठाउँ, समय वा वस्तु) को तुरुन्तै पछाडि जोडिएर 'मा, बाट, लाई, को, र, मात्र, पनि' जस्ता अर्थ दिने व्याकरण (Noun Grammar / Particles) यहाँ छन्। कोरियाली वाक्यमा कुन नामको काम के हो भन्ने यही कणले छुट्याउँछ।",
                                    examples = listOf(
                                        SectionIntroExample("집 + 에서 공부해요.", "घरमा पढ्छु ('에서' = काम गर्ने ठाउँ)।"),
                                        SectionIntroExample("물 + 만 마셔요.", "पानी मात्र पिउँछु ('만' = मात्र)।"),
                                        SectionIntroExample("친구 + 하고 밥을 먹어요.", "साथीसँग भात खान्छु ('하고' = सँग/र)।"),
                                        SectionIntroExample("저 + 도 한국어를 배워요.", "म पनि कोरियाली सिक्छु ('도' = पनि)।")
                                    ),
                                    testTag = "grammar_list_intro_card"
                                )
                            } else {
                                SectionIntroSpec(
                                    summaryNepali = "क्रिया (Verb) वा विशेषण (Adjective) को अन्त्यको '다' हटाएर वाक्यको भाव बदल्ने र दुईवटा वाक्यलाई जोड्ने व्याकरण (Verb Endings) यहाँ छन्। कारण, इच्छा, भविष्य, अनुरोध, अनुमति र तुलना व्यक्त गर्न यी Pattern हरू अनिवार्य चाहिन्छन्।",
                                    examples = listOf(
                                        SectionIntroExample("먹 + 기 때문에", "खाएको हुनाले ('-기 때문에' = कारण)।"),
                                        SectionIntroExample("자 + 고 싶어요.", "सुत्न चाहन्छु ('-고 싶다' = इच्छा)।"),
                                        SectionIntroExample("보 + ㄹ 수 있어요.", "हेर्न सक्छु ('-(으)ㄹ 수 있다' = क्षमता)।"),
                                        SectionIntroExample("오 + 면 전화하세요.", "आउनुभयो भने फोन गर्नुहोस् ('-(으)면' = यदि/भने)।")
                                    ),
                                    testTag = "grammar_list_intro_card"
                                )
                            },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                    }
                }

                itemsIndexed(
                    items = categoryPatterns,
                    key = { _, item -> item.id },
                    contentType = { _, _ -> "grammar_item" }
                ) { index, item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollEffect(listState, item.id)
                    ) {
                        MinimalGrammarItem(
                            item = item,
                            isExpanded = false,
                            onToggleExpand = {
                                viewModel.selectItemForDetail(item)
                                onNavigateToDetail(item)
                            },
                            onNavigateToDetail = {
                                viewModel.selectItemForDetail(item)
                                onNavigateToDetail(item)
                            },
                            onToggleBookmark = { viewModel.toggleBookmark(item) },
                            colorIndex = index
                        )
                        if (!(ext.solidColorfulButtons && ext.isMulticolor)) {
                            HorizontalDivider(
                                color = ext.cardBorderFor(index, MinimalBorderSubtle),
                                thickness = 1.dp
                            )
                        }
                    }
                }
            }
        }
        }
    }
}
