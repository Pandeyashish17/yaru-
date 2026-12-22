package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PronounContentBlock
import com.example.data.PronounLessonChapter
import com.example.data.PronounUsageRepository
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.KoreanTTS

@Composable
fun PronounUsageScreen(
    onBackClick: () -> Unit,
    initialChapterIndex: Int? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tts = remember(context) { KoreanTTS(context) }
    DisposableEffect(tts) {
        onDispose { tts.shutdown() }
    }

    val chapters = PronounUsageRepository.chapters
    var activeChapterIndex by rememberSaveable(initialChapterIndex) {
        mutableStateOf(initialChapterIndex?.coerceIn(0, chapters.lastIndex))
    }

    BackHandler {
        if (activeChapterIndex != null && initialChapterIndex == null) {
            activeChapterIndex = null
        } else {
            onBackClick()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = if (activeChapterIndex != null) {
                chapters[activeChapterIndex!!.coerceIn(0, chapters.lastIndex)].titleNe
            } else {
                "सर्वनाम र कर्ता लोप (대명사 · 생략)"
            },
            onBackClick = {
                if (activeChapterIndex != null && initialChapterIndex == null) {
                    activeChapterIndex = null
                } else {
                    onBackClick()
                }
            },
            backTestTag = "pronoun_usage_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        val idx = activeChapterIndex
        if (idx == null) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                itemsIndexed(
                    items = chapters,
                    key = { _, item -> item.number }
                ) { index, chapter ->
                    MinimalListNavigationRow(
                        title = chapter.titleNe,
                        secondary = chapter.subtitleNe,
                        testTag = "pronoun_chapter_row_${chapter.number}",
                        onClick = { activeChapterIndex = index }
                    )
                }
            }
        } else {
            PronounChapterReaderContent(
                chapters = chapters,
                currentIndex = idx.coerceIn(0, chapters.lastIndex),
                onChangeIndex = { activeChapterIndex = it },
                onSpeak = { tts.speak(it) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun PronounChapterReaderContent(
    chapters: List<PronounLessonChapter>,
    currentIndex: Int,
    onChangeIndex: (Int) -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val chapter = chapters[currentIndex]
    val scrollState = rememberScrollState()

    LaunchedEffect(currentIndex) {
        scrollState.scrollTo(0)
    }

    Column(
        modifier = modifier.widthIn(max = 760.dp)
    ) {
        CleanProgressHeader(
            currentIndex = currentIndex,
            total = chapters.size,
            label = "अध्याय ${chapter.number} / ${chapters.size}"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = chapter.subtitleNe,
                fontSize = 13.5.sp,
                color = MinimalTextMuted,
                fontWeight = FontWeight.SemiBold
            )

            chapter.blocks.forEach { block ->
                when (block) {
                    is PronounContentBlock.Paragraph -> {
                        Text(
                            text = block.text,
                            fontSize = 15.sp,
                            lineHeight = 22.5.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    is PronounContentBlock.SubHeading -> {
                        Text(
                            text = block.text,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    is PronounContentBlock.HighlightNote -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MinimalBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = block.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = block.text,
                                    fontSize = 14.sp,
                                    lineHeight = 20.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    is PronounContentBlock.ExamplePair -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MinimalBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    if (block.label.isNotBlank()) {
                                        Text(
                                            text = block.label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MinimalTextMuted
                                        )
                                    }
                                    Text(
                                        text = block.korean,
                                        fontSize = 16.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 22.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = block.nepali,
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp,
                                        color = MinimalTextSecondary
                                    )
                                }
                                if (block.speakText.isNotBlank()) {
                                    IconButton(
                                        onClick = { onSpeak(block.speakText) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "सुन्नुहोस्",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is PronounContentBlock.DialogueTurn -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MinimalBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = block.speaker,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = block.korean,
                                        fontSize = 16.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = block.nepali,
                                        fontSize = 13.5.sp,
                                        color = MinimalTextSecondary
                                    )
                                }
                                IconButton(
                                    onClick = { onSpeak(block.korean) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "सुन्नुहोस्",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    is PronounContentBlock.TableBlock -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MinimalBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    block.headers.forEach { hdr ->
                                        Text(
                                            text = hdr,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                block.rows.forEach { row ->
                                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                val koWord = row.lastOrNull().orEmpty()
                                                if (koWord.isNotBlank()) onSpeak(koWord)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        row.forEachIndexed { cIdx, cell ->
                                            Text(
                                                text = cell,
                                                fontSize = if (cIdx == row.lastIndex) 15.5.sp else 13.5.sp,
                                                fontWeight = if (cIdx == row.lastIndex) FontWeight.Bold else FontWeight.Normal,
                                                color = if (cIdx == row.lastIndex) MaterialTheme.colorScheme.onSurface else MinimalTextSecondary,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { if (currentIndex > 0) onChangeIndex(currentIndex - 1) },
                enabled = currentIndex > 0,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("pronoun_chapter_prev_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("अघिल्लो", fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = { if (currentIndex < chapters.lastIndex) onChangeIndex(currentIndex + 1) },
                enabled = currentIndex < chapters.lastIndex,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("pronoun_chapter_next_btn")
            ) {
                Text("अर्को पाठ", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
