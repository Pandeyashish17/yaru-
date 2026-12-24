package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BookMeaningsDataLoader
import com.example.data.ConversationLine
import com.example.data.ListeningConversationRepository
import com.example.data.ListeningPageSpec
import com.example.data.ListeningPracticeRepository
import com.example.model.BookChapter
import com.example.ui.GrammarViewModel
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary

private enum class LessonRangeFilter(val label: String, val range: IntRange) {
    ALL("All 60", 1..60),
    PART_1("1–20", 1..20),
    PART_2("21–40", 21..40),
    PART_3("41–60", 41..60)
}

@Composable
fun ListeningPracticeScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    onOpenConversation: (chapterNumber: Int, pageNumber: Int) -> Unit,
    onOpenPdfPage: (chapterNumber: Int, pageNumber: Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val allChapters = viewModel.bookChapters
    val audioPlayerState by viewModel.audioPlayerState.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    var selectedRange by remember { mutableStateOf(LessonRangeFilter.ALL) }

    val filteredChapters = remember(allChapters, query, selectedRange) {
        val q = query.trim().lowercase()
        allChapters.filter { ch ->
            if (ch.chapterNumber !in selectedRange.range) return@filter false
            if (q.isEmpty()) return@filter true
            ch.chapterNumber.toString() == q ||
                "lesson ${ch.chapterNumber}".contains(q) ||
                "chapter ${ch.chapterNumber}".contains(q) ||
                ch.koreanTitle.lowercase().contains(q) ||
                ch.englishTitle.lowercase().contains(q) ||
                ch.nepaliTitle.lowercase().contains(q)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("listening_practice_back_btn")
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
                        text = "Listening Practice",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "60 lessons · Conversations 1 & 2 · 듣기 연습",
                        fontSize = 12.sp,
                        color = MinimalTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWideFilterBar = maxWidth >= 720.dp
            val lessonsPerRow = when {
                maxWidth >= 1060.dp -> 3
                maxWidth >= 680.dp -> 2
                else -> 1
            }
            val horizontalPadding = if (lessonsPerRow > 1) 24.dp else 16.dp
            val rowSpacing = if (lessonsPerRow > 1) 24.dp else 20.dp
            val chapterRows = remember(filteredChapters, lessonsPerRow) {
                filteredChapters.chunked(lessonsPerRow)
            }
            val listState = rememberPersistentLazyListState(
                key = "listening_practice_list_${selectedRange.name}_c$lessonsPerRow",
                isReady = chapterRows.isNotEmpty(),
                itemCount = chapterRows.size + 1
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1400.dp)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = 12.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(rowSpacing)
            ) {
                item(key = "filter_header") {
                    val searchField: @Composable (Modifier) -> Unit = { fieldModifier ->
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = {
                                Text(
                                    text = "Filter lesson number or topic...",
                                    fontSize = 14.sp,
                                    color = MinimalTextSecondary
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MinimalTextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingIcon = {
                                if (query.isNotEmpty()) {
                                    IconButton(
                                        onClick = { query = "" },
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
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MinimalBorderSubtle,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = fieldModifier.testTag("listening_practice_search_input")
                        )
                    }

                    val rangeChips: @Composable () -> Unit = {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(LessonRangeFilter.entries) { filter ->
                                val selected = filter == selectedRange
                                Surface(
                                    onClick = { selectedRange = filter },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("listening_range_${filter.name.lowercase()}")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = filter.label,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (isWideFilterBar) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            searchField(Modifier.weight(1f))
                            rangeChips()
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            searchField(Modifier.fillMaxWidth())
                            rangeChips()
                        }
                    }
                }

                if (chapterRows.isEmpty()) {
                    item(key = "empty_state") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = null,
                                tint = MinimalTextSecondary,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "No matching lessons found.",
                                fontSize = 14.sp,
                                color = MinimalTextSecondary
                            )
                        }
                    }
                } else {
                    items(
                        items = chapterRows,
                        key = { rowChapters -> "row_${rowChapters.first().chapterNumber}" }
                    ) { rowChapters ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            rowChapters.forEach { chapter ->
                                LessonConversationGridSection(
                                    chapter = chapter,
                                    activeTrackNumber = audioPlayerState.currentTrack?.trackNumber,
                                    isAudioPlaying = audioPlayerState.isPlaying,
                                    alignHeaderHeight = lessonsPerRow > 1,
                                    onOpenConversation = { pageNum ->
                                        onOpenConversation(chapter.chapterNumber, pageNum)
                                    },
                                    onOpenPdfPage = { pageNum ->
                                        onOpenPdfPage(chapter.chapterNumber, pageNum)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(lessonsPerRow - rowChapters.size) {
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
private fun LessonConversationGridSection(
    chapter: BookChapter,
    activeTrackNumber: Int?,
    isAudioPlaying: Boolean,
    alignHeaderHeight: Boolean,
    onOpenConversation: (Int) -> Unit,
    onOpenPdfPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (alignHeaderHeight) Modifier.heightIn(min = 44.dp) else Modifier),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = chapter.chapterNumber.toString().padStart(2, '0'),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Lesson ${chapter.chapterNumber} · ${chapter.koreanTitle}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = chapter.englishTitle,
                    fontSize = 12.sp,
                    color = MinimalTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Side-by-side 2-column book-style cards (Conversation 1 & Conversation 2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ListeningPracticeRepository.pageSpecs.forEach { spec ->
                val track = remember(chapter.chapterNumber, spec.pageNumber) {
                    ListeningPracticeRepository.getTrackForPage(context, chapter.chapterNumber, spec.pageNumber)
                }
                val lines = remember(chapter.chapterNumber, spec.pageNumber) {
                    ListeningConversationRepository.getConversation(context, chapter.chapterNumber, spec.pageNumber)
                }
                val isPlayingThis = track != null &&
                    activeTrackNumber == track.trackNumber &&
                    isAudioPlaying

                ConversationBookGridCard(
                    chapterNumber = chapter.chapterNumber,
                    spec = spec,
                    lines = lines,
                    isPlayingThis = isPlayingThis,
                    onClick = { onOpenConversation(spec.pageNumber) },
                    onOpenPdfPage = {
                        if (BookMeaningsDataLoader.isPdfDownloaded(context, chapter.chapterNumber)) {
                            onOpenPdfPage(spec.pageNumber)
                        } else {
                            Toast.makeText(
                                context,
                                "Download Chapter ${chapter.chapterNumber} PDF first from Books",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ConversationBookGridCard(
    chapterNumber: Int,
    spec: ListeningPageSpec,
    lines: List<ConversationLine>,
    isPlayingThis: Boolean,
    onClick: () -> Unit,
    onOpenPdfPage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val convTitle = if (spec.pageNumber == ListeningPracticeRepository.PAGE_FOUR) {
        "Conversation 1"
    } else {
        "Conversation 2"
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("listening_card_ch_${chapterNumber}_p_${spec.pageNumber}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isPlayingThis) 2.dp else 1.dp,
            color = if (isPlayingThis) MaterialTheme.colorScheme.primary else MinimalBorderSubtle
        ),
        shadowElevation = 0.dp
    ) {
        Column {
            // Miniature portrait textbook-page script preview
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.84f)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f))
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = spec.koreanLabel,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
                HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

                if (lines.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = convTitle,
                            fontSize = 12.sp,
                            color = MinimalTextSecondary
                        )
                    }
                } else {
                    val primaryColor = MaterialTheme.colorScheme.onSurface
                    lines.take(4).forEach { line ->
                        val preview = remember(line.speaker, line.korean) {
                            buildAnnotatedString {
                                if (line.speaker.isNotBlank()) {
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = primaryColor)) {
                                        append("${line.speaker}: ")
                                    }
                                }
                                append(line.korean)
                            }
                        }
                        Text(
                            text = preview,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = primaryColor.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

            // Minimal card footer matching the book-card gallery look
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = convTitle,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Audio ${spec.audioSlotOneBased} · Page ${spec.pageNumber}",
                        fontSize = 11.sp,
                        color = if (isPlayingThis) MaterialTheme.colorScheme.primary else MinimalTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(2.dp))

                IconButton(
                    onClick = onOpenPdfPage,
                    modifier = Modifier.testTag("listening_book_btn_ch_${chapterNumber}_p_${spec.pageNumber}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = "Open textbook page ${spec.pageNumber}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Icon(
                    imageVector = if (isPlayingThis) Icons.Default.GraphicEq else Icons.Default.Headphones,
                    contentDescription = if (isPlayingThis) "Playing Audio ${spec.audioSlotOneBased}" else "Open $convTitle",
                    tint = if (isPlayingThis) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
