package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.data.StudyProgressStore
import com.example.data.TenseBlock
import com.example.data.TenseChapter
import com.example.data.TenseDataLoader
import com.example.data.TenseGuide
import com.example.ui.GrammarViewModel
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TenseDetailScreen(
    initialChapterIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    val guide by produceState<TenseGuide?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            TenseDataLoader.loadGuide(context)
        }
    }

    var currentChapterIndex by rememberSaveable(initialChapterIndex) {
        mutableIntStateOf(initialChapterIndex.coerceAtLeast(0))
    }

    val chapters = guide?.chapters.orEmpty()
    val safeIndex = currentChapterIndex.coerceIn(0, (chapters.size - 1).coerceAtLeast(0))
    val currentChapter: TenseChapter? = chapters.getOrNull(safeIndex)

    val listState = rememberPersistentLazyListState(
        key = "tense_detail_ch_$safeIndex",
        isReady = currentChapter != null,
        itemCount = (currentChapter?.blocks?.size ?: 0) + 2
    )
    val chapterStripState = rememberLazyListState()

    LaunchedEffect(safeIndex, guide) {
        if (guide != null && safeIndex in guide!!.chapters.indices) {
            StudyProgressStore.putInt(context, "tense_last_chapter", safeIndex)
            chapterStripState.animateScrollToItem(safeIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Top Bar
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
                            .testTag("tense_detail_back_btn")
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
                            text = currentChapter?.title ?: "Tense (시제)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentChapter?.badge ?: "कोरियन काल",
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
                            .testTag("tense_detail_copy_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy chapter",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onNavigateToSearch,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("tense_detail_search_btn")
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

        // Horizontal Chapter Selector Strip
        if (chapters.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface
            ) {
                LazyRow(
                    state = chapterStripState,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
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
                                .testTag("tense_pill_${ch.index}")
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
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Chapter Title Banner
                    item(key = "chapter_header_${currentChapter.index}") {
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

                    // Parsed Blocks
                    itemsIndexed(
                        items = currentChapter.blocks,
                        key = { idx, _ -> "ch_${currentChapter.index}_blk_$idx" }
                    ) { _, block ->
                        TenseBlockRenderer(
                            block = block,
                            onSpeak = { text -> viewModel.speakKorean(text) }
                        )
                    }

                    // Bottom Chapter Navigation
                    item(key = "chapter_nav_${currentChapter.index}") {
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
                                    onClick = {
                                        currentChapterIndex = safeIndex - 1
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MinimalBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("tense_prev_chapter_btn")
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
                                    onClick = {
                                        currentChapterIndex = safeIndex + 1
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MinimalBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("tense_next_chapter_btn")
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

@Composable
internal fun TenseBlockRenderer(
    block: TenseBlock,
    onSpeak: (String) -> Unit
) {
    when (block) {
        is TenseBlock.SubHeading -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(18.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = block.text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 20.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        is TenseBlock.TableBlock -> {
            TenseTableCard(block = block, onSpeak = onSpeak)
        }

        is TenseBlock.ExampleBlock -> {
            TenseExampleCard(block = block, onSpeak = onSpeak)
        }

        is TenseBlock.BulletGroupBlock -> {
            TenseBulletCard(items = block.items, onSpeak = onSpeak)
        }

        is TenseBlock.NoteBlock -> {
            val ext = LocalExtendedColors.current
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ext.noteBannerBg,
                border = BorderStroke(1.dp, ext.noteBannerBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = ext.noteBannerText,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = block.label,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = ext.noteBannerText
                        )
                        if (block.body.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = block.body,
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp,
                                color = ext.noteBannerText
                            )
                        }
                    }
                }
            }
        }

        is TenseBlock.ParagraphBlock -> {
            val speakable = TenseDataLoader.extractSpeakableKorean(block.text)
            if (speakable.isNotEmpty() && block.text.length <= 80) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MinimalBorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSpeak(speakable) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = block.text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 4.dp)
                        )
                        IconButton(
                            onClick = { onSpeak(speakable) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Speak",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = block.text,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun TenseTableCard(
    block: TenseBlock.TableBlock,
    onSpeak: (String) -> Unit
) {
    val ext = LocalExtendedColors.current
    val colCount = maxOf(
        block.headers.size,
        block.rows.maxOfOrNull { it.size } ?: 0
    ).coerceAtLeast(1)
    val needsHorizontalScroll = colCount >= 3
    val hScroll = rememberScrollState()

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (needsHorizontalScroll) Modifier.horizontalScroll(hScroll) else Modifier)
                .padding(8.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier
                    .then(if (needsHorizontalScroll) Modifier else Modifier.fillMaxWidth())
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (c in 0 until colCount) {
                    val headerText = block.headers.getOrNull(c).orEmpty()
                    Text(
                        text = headerText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = if (needsHorizontalScroll) {
                            Modifier.width(176.dp).padding(end = 8.dp)
                        } else {
                            Modifier.weight(1f).padding(end = 8.dp)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Data Rows
            block.rows.forEachIndexed { rIdx, row ->
                val rowSpeakables = row.map { TenseDataLoader.extractSpeakableKorean(it) }
                val rowSpeakText = rowSpeakables.firstOrNull { it.isNotEmpty() }.orEmpty()

                Row(
                    modifier = Modifier
                        .then(if (needsHorizontalScroll) Modifier else Modifier.fillMaxWidth())
                        .background(
                            if (rIdx % 2 == 1) ext.alternatingRow else MaterialTheme.colorScheme.surface,
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    for (c in 0 until colCount) {
                        val cellText = row.getOrNull(c).orEmpty()
                        val cellSpeak = TenseDataLoader.extractSpeakableKorean(cellText)
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = (if (needsHorizontalScroll) {
                                Modifier.width(176.dp)
                            } else {
                                Modifier.weight(1f)
                            })
                                .padding(end = 6.dp)
                                .then(
                                    if (cellSpeak.isNotEmpty()) {
                                        Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable { onSpeak(cellSpeak) }
                                            .padding(vertical = 2.dp)
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            Text(
                                text = cellText,
                                fontSize = 13.sp,
                                fontWeight = if (cellSpeak.isNotEmpty()) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (cellSpeak.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Speak $cellSpeak",
                                    tint = MinimalTextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    if (rowSpeakText.isEmpty()) {
                        Spacer(modifier = Modifier.width(2.dp))
                    }
                }
                if (rIdx < block.rows.lastIndex) {
                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.5.dp)
                }
            }
        }
    }
}

@Composable
private fun TenseExampleCard(
    block: TenseBlock.ExampleBlock,
    onSpeak: (String) -> Unit
) {
    val speakText = if (block.korean.isNotBlank()) {
        TenseDataLoader.extractSpeakableKorean(block.korean)
    } else {
        ""
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 11.dp)
        ) {
            if (block.korean.isNotBlank() || !block.numberPrefix.isNullOrBlank() || speakText.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 12.dp,
                            end = if (speakText.isNotEmpty()) 2.dp else 12.dp,
                            top = if (speakText.isNotEmpty()) 2.dp else 10.dp
                        ),
                    verticalAlignment = Alignment.Top
                ) {
                    if (!block.numberPrefix.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.padding(top = if (speakText.isNotEmpty()) 11.dp else 1.dp)
                        ) {
                            Text(
                                text = block.numberPrefix,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    if (block.korean.isNotBlank()) {
                        Text(
                            text = block.korean,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 22.sp,
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = if (speakText.isNotEmpty()) 9.dp else 0.dp, end = 4.dp)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    if (speakText.isNotEmpty()) {
                        IconButton(
                            onClick = { onSpeak(speakText) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Speak ${block.korean}",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (!block.nepaliMeaning.isNullOrBlank()) {
                Text(
                    text = block.nepaliMeaning,
                    fontSize = 13.5.sp,
                    color = if (block.korean.isNotBlank()) {
                        MinimalTextSecondary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    lineHeight = 19.sp,
                    modifier = Modifier.padding(
                        start = 12.dp,
                        end = 12.dp,
                        top = if (block.korean.isNotBlank()) 2.dp else 0.dp
                    )
                )
            }

            if (!block.explanation.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "व्याख्या: ${block.explanation}",
                    fontSize = 12.sp,
                    color = MinimalTextMuted,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun TenseBulletCard(
    items: List<String>,
    onSpeak: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEach { item ->
                val speakText = TenseDataLoader.extractSpeakableKorean(item)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (speakText.isNotEmpty()) {
                                Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSpeak(speakText) }
                            } else {
                                Modifier
                            }
                        )
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = if (speakText.isNotEmpty()) 10.dp else 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "•",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = item,
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (speakText.isNotEmpty()) {
                        IconButton(
                            onClick = { onSpeak(speakText) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Speak",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
