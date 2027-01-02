package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HanjaRootEntry
import com.example.data.KoreanNepaliExample
import com.example.data.OthersContentLoader
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.rememberPersistentScrollState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HanjaRootsScreen(
    onOpenRoot: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val roots by produceState<List<HanjaRootEntry>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadHanjaRoots(context) }
    }
    var searchOpen by remember {
        mutableStateOf(StudyProgressStore.getBoolean(context, "hanja_search_open", false))
    }
    var searchQuery by remember {
        mutableStateOf(StudyProgressStore.getString(context, "hanja_query", ""))
    }

    val filtered = remember(roots, searchQuery) {
        val list = roots.orEmpty()
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) list
        else list.filter { r ->
            r.syllable.lowercase().contains(q) ||
                r.meaningNepali.lowercase().contains(q) ||
                r.meaningEnglish.lowercase().contains(q) ||
                r.words.any { it.korean.lowercase().contains(q) || it.nepali.lowercase().contains(q) }
        }
    }

    val listState = rememberPersistentLazyListState(
        key = "hanja_list",
        isReady = roots != null,
        itemCount = filtered.size + 1
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "한자어",
            onBackClick = onBackClick,
            backTestTag = "hanja_roots_back_btn"
        ) {
            IconButton(
                onClick = {
                    val nextOpen = !searchOpen
                    if (!nextOpen) {
                        searchQuery = ""
                        StudyProgressStore.putString(context, "hanja_query", "")
                    }
                    searchOpen = nextOpen
                    StudyProgressStore.putBoolean(context, "hanja_search_open", nextOpen)
                },
                modifier = Modifier.size(48.dp).testTag("hanja_search_toggle")
            ) {
                Icon(
                    imageVector = if (searchOpen) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = "Search",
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
                    StudyProgressStore.putString(context, "hanja_query", it)
                },
                placeholder = { Text("Search e.g. 학, 실, 학교") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("hanja_search_input")
            )
        }
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (roots == null) {
            CenteredLoader(Modifier.weight(1f))
        } else {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item(key = "hanja_intro") {
                        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "hanja_intro")) {
                            SectionIntroCard(
                                spec = SectionIntroSpec(
                                    summaryNepali = "धेरै कोरियाली शब्दहरू चिनियाँ मूलका अक्षर (Hanja Roots — 한자어) बाट बनेका हुन्छन्। नेपालीमा संस्कृत मूलका शब्द (जस्तै 'विद्या' → विद्यार्थी, विद्यालय) जस्तै, एउटा Hanja Root को अर्थ थाहा पाएपछि त्यसैबाट बनेका १०-२० वटा कोरियाली शब्द अनुमान गरेर सजिलै याद गर्न सकिन्छ।",
                                    examples = listOf(
                                        SectionIntroExample("학 (學 — पढाइ/अध्ययन)", "학교 (स्कूल) · 학생 (विद्यार्थी) · 학원 (कोचिङ/एकेडेमी)।"),
                                        SectionIntroExample("실 (室 — कोठा)", "교실 (कक्षाकोठा) · 화장실 (ट्वाइलेट) · 사무실 (अफिस)।"),
                                        SectionIntroExample("장 (場 — ठाउँ/मैदान)", "시장 (बजार) · 공장 (कारखाना) · 운동장 (खेलमैदान)।"),
                                        SectionIntroExample("원 (院 — संस्था/घर)", "병원 (अस्पताल) · 미용원 (ब्यूटी पार्लर) · 대학원 (स्नातकोत्तर)।")
                                    ),
                                    testTag = "hanja_roots_intro_card"
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }

                    itemsIndexed(filtered, key = { _, it -> it.id }) { index, root ->
                        Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, root.id)) {
                            MinimalListNavigationRow(
                                title = "${root.syllable} (${root.hanja}) — ${root.meaningEnglish}",
                                secondary = "${root.words.size} words · ${root.meaningNepali}",
                                testTag = "hanja_row_${root.id}",
                                colorIndex = index,
                                onClick = { onOpenRoot(root.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HanjaRootDetailScreen(
    rootId: String,
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val roots by produceState<List<HanjaRootEntry>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadHanjaRoots(context) }
    }
    var activeIndex by remember(rootId) {
        mutableIntStateOf(StudyProgressStore.getInt(context, "hanja_active_idx_$rootId", -1))
    }
    val resolvedIndex = remember(roots, rootId, activeIndex) {
        val list = roots.orEmpty()
        if (list.isEmpty()) 0
        else if (activeIndex in list.indices) activeIndex
        else list.indexOfFirst { it.id == rootId }.coerceAtLeast(0)
    }
    val root = roots?.getOrNull(resolvedIndex)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = if (root != null) "${root.syllable} (${root.hanja})" else "Hanja Root",
            onBackClick = onBackClick,
            backTestTag = "hanja_detail_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (roots == null) {
            CenteredLoader(Modifier.weight(1f))
        } else if (root != null) {
            val detailListState = rememberPersistentLazyListState(
                key = "hanja_detail_${root.id}",
                isReady = true,
                itemCount = 1 + root.words.size
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = detailListState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item(key = "hanja_header_${root.id}") {
                        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(detailListState, "hanja_header_${root.id}")) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "${root.syllable}  ${root.hanja}",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${root.meaningNepali} · ${root.meaningEnglish}",
                                    fontSize = 15.5.sp,
                                    color = MinimalTextSecondary
                                )
                            }
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }

                    items(root.words, key = { "${root.id}_${it.korean}" }) { w ->
                        val onQuickSave = rememberQuickSaveHandler()
                        Row(
                            modifier = Modifier
                                .depthScrollEffect(detailListState, "${root.id}_${w.korean}")
                                .fillMaxWidth()
                                .subtleScrollSpring(key = "hanja_w_${root.id}_${w.korean}")
                                .background(MaterialTheme.colorScheme.surface)
                                .quickSaveClickable(
                                    onClick = { viewModel.speakKorean(w.korean) },
                                    onLongClick = {
                                        onQuickSave(
                                            UniversalSavedItem(
                                                id = "hanja_word:${root.id}:${w.korean}",
                                                sourceLabel = "Hanja Root · ${root.syllable}(${root.hanja})",
                                                primaryKo = w.korean,
                                                meaningEn = root.meaningEnglish,
                                                meaningNe = w.nepali,
                                                speakText = w.korean
                                            )
                                        )
                                    }
                                )
                                .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = w.korean,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = w.nepali,
                                    fontSize = 13.5.sp,
                                    color = MinimalTextSecondary
                                )
                            }
                            IconButton(
                                onClick = { viewModel.speakKorean(w.korean) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Speak ${w.korean}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                    }
                }
            }
        }
    }
}

