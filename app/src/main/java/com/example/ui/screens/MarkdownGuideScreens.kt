package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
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
import com.example.data.AddressTermsGuideLoader
import com.example.data.AuxiliaryVerbsGuideLoader
import com.example.data.HonorificsGuideLoader
import com.example.data.IndirectSpeechGuideLoader
import com.example.data.NegationGuideLoader
import com.example.data.NuanceEndingsGuideLoader
import com.example.data.StudyProgressStore
import com.example.data.TenseChapter
import com.example.data.TenseGuide
import com.example.ui.GrammarViewModel
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun NegationChaptersScreen(
    viewModel: GrammarViewModel,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideChaptersScreen(
        title = "Negation & Refusals",
        subtitleFallback = "20 Parts · नेपाली व्याख्या र उदाहरण",
        progressKey = "negation_last_chapter",
        testTagPrefix = "negation",
        loadGuide = { ctx -> NegationGuideLoader.loadGuide(ctx) },
        onSelectChapter = onSelectChapter,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun NegationDetailScreen(
    initialChapterIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideDetailScreen(
        titleFallback = "Negation & Refusals",
        progressKey = "negation_last_chapter",
        testTagPrefix = "negation",
        initialChapterIndex = initialChapterIndex,
        loadGuide = { ctx -> NegationGuideLoader.loadGuide(ctx) },
        viewModel = viewModel,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun HonorificsChaptersScreen(
    viewModel: GrammarViewModel,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideChaptersScreen(
        title = "Special Honorifics",
        subtitleFallback = "5 Parts · ४० विशेष आदरसूचक शब्द",
        progressKey = "honorifics_last_chapter",
        testTagPrefix = "honorifics",
        loadGuide = { ctx -> HonorificsGuideLoader.loadGuide(ctx) },
        onSelectChapter = onSelectChapter,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun HonorificsDetailScreen(
    initialChapterIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideDetailScreen(
        titleFallback = "Special Honorifics",
        progressKey = "honorifics_last_chapter",
        testTagPrefix = "honorifics",
        initialChapterIndex = initialChapterIndex,
        loadGuide = { ctx -> HonorificsGuideLoader.loadGuide(ctx) },
        viewModel = viewModel,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun IndirectSpeechChaptersScreen(
    viewModel: GrammarViewModel,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideChaptersScreen(
        title = "Indirect / Reported Speech",
        subtitleFallback = "32 Parts · -다고 · -라고 · -자고 · -냐고",
        progressKey = "indirect_speech_last_chapter",
        testTagPrefix = "indirect_speech",
        loadGuide = { ctx -> IndirectSpeechGuideLoader.loadGuide(ctx) },
        onSelectChapter = onSelectChapter,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun IndirectSpeechDetailScreen(
    initialChapterIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideDetailScreen(
        titleFallback = "Indirect / Reported Speech",
        progressKey = "indirect_speech_last_chapter",
        testTagPrefix = "indirect_speech",
        initialChapterIndex = initialChapterIndex,
        loadGuide = { ctx -> IndirectSpeechGuideLoader.loadGuide(ctx) },
        viewModel = viewModel,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun AddressTermsChaptersScreen(
    viewModel: GrammarViewModel,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideChaptersScreen(
        title = "Address Terms & Ranks",
        subtitleFallback = "17 Parts · 호칭 · नेपाली व्याख्या र उदाहरण",
        progressKey = "address_terms_last_chapter",
        testTagPrefix = "address_terms",
        loadGuide = { ctx -> AddressTermsGuideLoader.loadGuide(ctx) },
        onSelectChapter = onSelectChapter,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun AddressTermsDetailScreen(
    initialChapterIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideDetailScreen(
        titleFallback = "Address Terms & Ranks",
        progressKey = "address_terms_last_chapter",
        testTagPrefix = "address_terms",
        initialChapterIndex = initialChapterIndex,
        loadGuide = { ctx -> AddressTermsGuideLoader.loadGuide(ctx) },
        viewModel = viewModel,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun NuanceEndingsChaptersScreen(
    viewModel: GrammarViewModel,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideChaptersScreen(
        title = "Nuance & Emotion Endings",
        subtitleFallback = "11 Parts · -네요 · -거든요 · -잖아요 · -더라고요",
        progressKey = "nuance_endings_last_chapter",
        testTagPrefix = "nuance_endings",
        loadGuide = { ctx -> NuanceEndingsGuideLoader.loadGuide(ctx) },
        onSelectChapter = onSelectChapter,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun NuanceEndingsDetailScreen(
    initialChapterIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideDetailScreen(
        titleFallback = "Nuance & Emotion Endings",
        progressKey = "nuance_endings_last_chapter",
        testTagPrefix = "nuance_endings",
        initialChapterIndex = initialChapterIndex,
        loadGuide = { ctx -> NuanceEndingsGuideLoader.loadGuide(ctx) },
        viewModel = viewModel,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun AuxiliaryVerbsChaptersScreen(
    viewModel: GrammarViewModel,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideChaptersScreen(
        title = "Auxiliary Verbs (보조 용언)",
        subtitleFallback = "20 Parts · -아/어 보다 · -고 싶다 · -아/어 버리다 · -고 있다",
        progressKey = "auxiliary_verbs_last_chapter",
        testTagPrefix = "auxiliary_verbs",
        loadGuide = { ctx -> AuxiliaryVerbsGuideLoader.loadGuide(ctx) },
        onSelectChapter = onSelectChapter,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun AuxiliaryVerbsDetailScreen(
    initialChapterIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideDetailScreen(
        titleFallback = "Auxiliary Verbs (보조 용언)",
        progressKey = "auxiliary_verbs_last_chapter",
        testTagPrefix = "auxiliary_verbs",
        initialChapterIndex = initialChapterIndex,
        loadGuide = { ctx -> AuxiliaryVerbsGuideLoader.loadGuide(ctx) },
        viewModel = viewModel,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
private fun MarkdownGuideChaptersScreen(
    title: String,
    subtitleFallback: String,
    progressKey: String,
    testTagPrefix: String,
    loadGuide: (android.content.Context) -> TenseGuide,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current

    val guide by produceState<TenseGuide?>(initialValue = null, context, testTagPrefix) {
        value = withContext(Dispatchers.IO) { loadGuide(context) }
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
                            .testTag("${testTagPrefix}_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    Column {
                        Text(
                            text = title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = guide?.let { "${it.chapters.size} Parts · नेपाली व्याख्या र उदाहरण" } ?: subtitleFallback,
                            fontSize = 11.5.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onNavigateToSearch,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${testTagPrefix}_search_btn")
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

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        val loadedGuide = guide
        if (loadedGuide == null) {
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
            val lastChapterIdx = StudyProgressStore.getInt(context, progressKey, -1)
            val resumeChapter = loadedGuide.chapters.getOrNull(lastChapterIdx)
            val listState = rememberPersistentLazyListState(
                key = "${testTagPrefix}_chapters",
                isReady = loadedGuide.chapters.isNotEmpty(),
                itemCount = loadedGuide.chapters.size + 4
            )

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
                    if (resumeChapter != null) {
                        item(key = "${testTagPrefix}_resume") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectChapter(resumeChapter.index) }
                                    .testTag("${testTagPrefix}_resume_btn")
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

                    item(key = "${testTagPrefix}_parts_label") {
                        Text(
                            text = "Parts (${loadedGuide.chapters.size})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MinimalTextSecondary,
                            modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                        )
                    }

                    items(loadedGuide.chapters, key = { it.index }) { chapter ->
                        GuideChapterCard(
                            chapter = chapter,
                            testTag = "${testTagPrefix}_chapter_card_${chapter.index}",
                            onClick = { onSelectChapter(chapter.index) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideChapterCard(
    chapter: TenseChapter,
    testTag: String,
    onClick: () -> Unit
) {
    val shortBadge = if (chapter.badge.startsWith("Part ")) {
        chapter.badge.removePrefix("Part ")
    } else {
        "★"
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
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
                            maxLines = 1,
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
private fun MarkdownGuideDetailScreen(
    titleFallback: String,
    progressKey: String,
    testTagPrefix: String,
    initialChapterIndex: Int,
    loadGuide: (android.content.Context) -> TenseGuide,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val guide by produceState<TenseGuide?>(initialValue = null, context, testTagPrefix) {
        value = withContext(Dispatchers.IO) { loadGuide(context) }
    }

    var currentChapterIndex by rememberSaveable(initialChapterIndex, testTagPrefix) {
        mutableIntStateOf(initialChapterIndex.coerceAtLeast(0))
    }

    val chapters = guide?.chapters.orEmpty()
    val safeIndex = currentChapterIndex.coerceIn(0, (chapters.size - 1).coerceAtLeast(0))
    val currentChapter: TenseChapter? = chapters.getOrNull(safeIndex)

    val listState = rememberPersistentLazyListState(
        key = "${testTagPrefix}_detail_ch_$safeIndex",
        isReady = currentChapter != null,
        itemCount = (currentChapter?.blocks?.size ?: 0) + 2
    )
    val chapterStripState = rememberLazyListState()

    LaunchedEffect(safeIndex, guide) {
        if (guide != null && safeIndex in guide!!.chapters.indices) {
            StudyProgressStore.putInt(context, progressKey, safeIndex)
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
                            .testTag("${testTagPrefix}_detail_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    Column {
                        Text(
                            text = currentChapter?.title ?: titleFallback,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentChapter?.badge ?: titleFallback,
                            fontSize = 11.5.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1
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
                            .testTag("${testTagPrefix}_detail_copy_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy part",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onNavigateToSearch,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("${testTagPrefix}_detail_search_btn")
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
                                .clickable { currentChapterIndex = idx }
                                .testTag("${testTagPrefix}_pill_${ch.index}")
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
                    item(key = "${testTagPrefix}_header_${currentChapter.index}") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MinimalBorder),
                            modifier = Modifier.fillMaxWidth()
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
                        key = { idx, _ -> "${testTagPrefix}_ch_${currentChapter.index}_blk_$idx" }
                    ) { _, block ->
                        TenseBlockRenderer(
                            block = block,
                            onSpeak = { text -> viewModel.speakKorean(text) }
                        )
                    }

                    item(key = "${testTagPrefix}_nav_${currentChapter.index}") {
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = MinimalBorderSubtle)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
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
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("${testTagPrefix}_prev_chapter_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(prev.badge, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            } else {
                                Spacer(modifier = Modifier.width(8.dp))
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
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("${testTagPrefix}_next_chapter_btn")
                                ) {
                                    Text(next.badge, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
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
