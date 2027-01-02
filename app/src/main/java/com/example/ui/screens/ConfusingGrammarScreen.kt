package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.ConfusingGrammarLoader
import com.example.data.StudyProgressStore
import com.example.data.TenseChapter
import com.example.data.TenseGuide
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.PersonalNoteSection
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ConfusingGrammarScreen(
    onOpenChapter: (Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val guide by produceState<TenseGuide?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            ConfusingGrammarLoader.loadGuide(context)
        }
    }

    var showSearch by remember {
        mutableStateOf(StudyProgressStore.getBoolean(context, "cg_search_open", false))
    }
    var searchQuery by remember {
        mutableStateOf(StudyProgressStore.getString(context, "cg_query", ""))
    }

    val allChapters = guide?.chapters.orEmpty()
    val filteredChapters = remember(allChapters, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            allChapters
        } else {
            allChapters.filter { ch ->
                ch.title.contains(q, ignoreCase = true) ||
                    ch.badge.contains(q, ignoreCase = true) ||
                    ch.preview.contains(q, ignoreCase = true) ||
                    ch.rawText.contains(q, ignoreCase = true)
            }
        }
    }

    val listState = rememberPersistentLazyListState(
        key = "cg_list",
        isReady = guide != null,
        itemCount = (if (filteredChapters.isEmpty()) 1 else filteredChapters.size) + 3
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
                                .testTag("confusing_grammar_back_btn")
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
                                text = "Confusing Grammar",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${allChapters.size.takeIf { it > 0 } ?: 37} Parts · नेपाली व्याख्या र उदाहरण",
                                fontSize = 11.5.sp,
                                color = MinimalTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            val nextOpen = !showSearch
                            if (!nextOpen) {
                                searchQuery = ""
                                StudyProgressStore.putString(context, "cg_query", "")
                            }
                            showSearch = nextOpen
                            StudyProgressStore.putBoolean(context, "cg_search_open", nextOpen)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("confusing_grammar_search_toggle_btn")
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
                            StudyProgressStore.putString(context, "cg_query", it)
                        },
                        placeholder = { Text("Search e.g. 에 vs 에서, 지만, 겠어요", fontSize = 14.sp) },
                        singleLine = true,
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        searchQuery = ""
                                        StudyProgressStore.putString(context, "cg_query", "")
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
                            .testTag("confusing_grammar_search_input")
                    )
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (guide == null) {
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
            val lastChapterIdx = StudyProgressStore.getInt(context, "cg_last_chapter", -1)
            val resumeChapter = allChapters.getOrNull(lastChapterIdx)

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "cg_intro") {
                        SectionIntroCard(
                            spec = SectionIntroSpec(
                                summaryNepali = "कोरियाली सिक्दा धेरै विद्यार्थीलाई झुक्याउने र उस्तै-उस्तै लाग्ने Grammar Patterns र Particles बीचको ठीक भिन्नता यहाँ आमने-सामने राखेर सरल नेपालीमा छुट्याइएको छ। परीक्षामा गलत विकल्प छान्ने र बोल्दा गल्ती गर्ने बानी हटाउन यी तुलनाहरू उदाहरणसहित पढ्नुहोस्।",
                                examples = listOf(
                                    SectionIntroExample("에 vs 에서", "'에' = ठाउँमा हुनु वा जानु (집에 있어요) · '에서' = काम गर्ने ठाउँ (집에서 자요)।"),
                                    SectionIntroExample("안 vs 못", "'안' = नगर्नु (आफ्नै इच्छाले) · '못' = गर्न नसक्नु (बाध्यता वा क्षमता नहुँदा)।"),
                                    SectionIntroExample("은/는 vs 이/가", "'은/는' = विषय वा तुलना · '이/가' = कर्ता वा नयाँ जानकारीमा जोड।"),
                                    SectionIntroExample("-(으)니까 vs -아서/어서", "दुवैको अर्थ 'त्यसैले/कारणले', तर आदेश वा प्रस्ताव गर्दा '-(으)니까' मात्र लाग्छ।")
                                ),
                                testTag = "confusing_grammar_intro_card"
                            )
                        )
                    }

                    if (resumeChapter != null && searchQuery.isBlank()) {
                        item(key = "cg_resume") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenChapter(resumeChapter.index) }
                                    .testTag("confusing_grammar_resume_btn")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Continue Reading · ${resumeChapter.badge}",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = resumeChapter.title,
                                            fontSize = 14.sp,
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

                    if (filteredChapters.isEmpty()) {
                        item(key = "cg_empty") {
                            Text(
                                text = "कुनै विषय भेटिएन।",
                                fontSize = 15.sp,
                                color = MinimalTextSecondary,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    } else {
                        items(filteredChapters, key = { it.index }) { chapter ->
                            ConfusingChapterCard(
                                chapter = chapter,
                                listState = listState,
                                onClick = { onOpenChapter(chapter.index) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfusingChapterCard(
    chapter: TenseChapter,
    listState: LazyListState,
    onClick: () -> Unit
) {
    val shortBadge = if (chapter.badge.startsWith("Part ")) {
        chapter.badge.removePrefix("Part ")
    } else {
        "★"
    }
    val cardInteraction = remember { MutableInteractionSource() }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .depthScrollEffect(listState = listState, itemKey = chapter.index)
            .subtleScrollSpring(key = "cg_${chapter.index}")
            .pressScale(cardInteraction, pressedScale = 0.945f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag("confusing_grammar_row_${chapter.index}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MinimalBorder),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = shortBadge,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapter.badge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MinimalTextMuted
                    )
                    Text(
                        text = chapter.title,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (chapter.preview.isNotBlank() && chapter.preview != chapter.title) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = chapter.preview,
                            fontSize = 12.sp,
                            color = MinimalTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open ${chapter.badge}",
                tint = MinimalTextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun ConfusingGrammarDetailScreen(
    initialChapterIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val guide by produceState<TenseGuide?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            ConfusingGrammarLoader.loadGuide(context)
        }
    }

    var currentChapterIndex by rememberSaveable(initialChapterIndex) {
        mutableIntStateOf(initialChapterIndex.coerceAtLeast(0))
    }

    val chapters = guide?.chapters.orEmpty()
    val safeIndex = currentChapterIndex.coerceIn(0, (chapters.size - 1).coerceAtLeast(0))
    val currentChapter: TenseChapter? = chapters.getOrNull(safeIndex)

    val listState = rememberPersistentLazyListState(
        key = "cg_detail_ch_$safeIndex",
        isReady = currentChapter != null,
        itemCount = (currentChapter?.blocks?.size ?: 0) + 2
    )
    val chapterStripState = rememberLazyListState()

    LaunchedEffect(safeIndex, guide) {
        if (guide != null && safeIndex in guide!!.chapters.indices) {
            StudyProgressStore.putInt(context, "cg_last_chapter", safeIndex)
            chapterStripState.animateScrollToItem(safeIndex)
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 10.dp),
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
                            .testTag("confusing_detail_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentChapter?.title ?: "Confusing Grammar",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentChapter?.badge ?: "व्याकरण तुलना",
                            fontSize = 11.5.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            currentChapter?.let { ch ->
                                clipboardManager.setText(AnnotatedString(ch.rawText))
                                Toast.makeText(context, "Copied ${ch.badge}!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("confusing_detail_copy_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy markdown",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onNavigateToSearch,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("confusing_detail_search_btn")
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

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (chapters.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface
            ) {
                LazyRow(
                    state = chapterStripState,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(chapters, key = { _, ch -> ch.index }) { idx, ch ->
                        val selected = idx == safeIndex
                        val pillInteraction = remember { MutableInteractionSource() }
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
                                .pressScale(pillInteraction, pressedScale = 0.93f)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(
                                    interactionSource = pillInteraction,
                                    indication = LocalIndication.current
                                ) { currentChapterIndex = idx }
                                .testTag("confusing_pill_${ch.index}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = ch.badge,
                                    fontSize = 12.sp,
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
        }

        if (currentChapter == null) {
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
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "cg_header_${currentChapter.index}") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MinimalBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "cg_header_${currentChapter.index}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = currentChapter.badge,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MinimalTextSecondary
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = currentChapter.title,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 23.sp
                                )
                            }
                        }
                    }

                    itemsIndexed(
                        items = currentChapter.blocks,
                        key = { idx, _ -> "cgch_${currentChapter.index}_blk_$idx" }
                    ) { idx, block ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "cgch_${currentChapter.index}_blk_$idx")
                        ) {
                            TenseBlockRenderer(
                                block = block,
                                onSpeak = { text -> viewModel.speakKorean(text) }
                            )
                        }
                    }

                    item(key = "cg_note_${currentChapter.index}") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "cg_note_${currentChapter.index}")
                        ) {
                            PersonalNoteSection(noteKey = "confusing:${currentChapter.index}")
                        }
                    }

                    item(key = "cg_nav_${currentChapter.index}") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "cg_nav_${currentChapter.index}")
                        ) {
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = MinimalBorderSubtle)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (safeIndex > 0) {
                                val prev = chapters[safeIndex - 1]
                                OutlinedButton(
                                    onClick = { currentChapterIndex = safeIndex - 1 },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MinimalBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("confusing_prev_chapter_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = prev.badge,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            if (safeIndex + 1 < chapters.size) {
                                val next = chapters[safeIndex + 1]
                                OutlinedButton(
                                    onClick = { currentChapterIndex = safeIndex + 1 },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MinimalBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("confusing_next_chapter_btn")
                                ) {
                                    Text(
                                        text = next.badge,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        }
                    }
                }
            }
        }
    }
}
