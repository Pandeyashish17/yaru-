package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BookChapter
import com.example.model.BookWord
import com.example.ui.GrammarViewModel
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun BookMeaningsScreen(
    viewModel: GrammarViewModel,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val chapters = viewModel.bookChapters
    var searchQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    var isDebouncing by remember { mutableStateOf(false) }
    var allUniqueWords by remember { mutableStateOf<List<BookWord>>(emptyList()) }

    // 3-Second Debounce for search query input
    LaunchedEffect(searchQuery) {
        val trimmed = searchQuery.trim()
        if (trimmed.isEmpty()) {
            debouncedQuery = ""
            isDebouncing = false
        } else if (trimmed == debouncedQuery) {
            isDebouncing = false
        } else {
            isDebouncing = true
            delay(5000L) // 5-second debounce
            debouncedQuery = trimmed
            isDebouncing = false
        }
    }

    // Preload all unique book words from the 60 json files in background
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            allUniqueWords = viewModel.getAllUniqueBookWords()
        }
    }

    val trimmedQuery = debouncedQuery.lowercase()

    // 1. Chapter filtering
    val matchingChapters = remember(chapters, trimmedQuery) {
        if (trimmedQuery.isEmpty()) {
            chapters
        } else {
            chapters.filter { ch ->
                ch.chapterNumber.toString() == trimmedQuery ||
                ch.koreanTitle.lowercase().contains(trimmedQuery) ||
                ch.englishTitle.lowercase().contains(trimmedQuery) ||
                ch.nepaliTitle.lowercase().contains(trimmedQuery) ||
                "chapter ${ch.chapterNumber}".contains(trimmedQuery)
            }
        }
    }

    // 2. Word filtering across ALL 60 json files (deduplicated: 1 word only if it appears in multiple files)
    val matchingWords = remember(allUniqueWords, trimmedQuery) {
        if (trimmedQuery.isEmpty()) {
            emptyList()
        } else {
            allUniqueWords.filter { w ->
                w.korean.lowercase().contains(trimmedQuery) ||
                w.nepali.lowercase().contains(trimmedQuery) ||
                w.english.lowercase().contains(trimmedQuery)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("book_meanings_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Column {
                            Text(
                                text = "Book Meanings (교재 단어)",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "६० वटा पाठका शब्दावली • Tabular Meanings",
                                fontSize = 12.sp,
                                color = MinimalTextSecondary
                            )
                        }
                    }

                    IconButton(
                        onClick = onNavigateToSearch,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search Box (searches both chapters & all words across 60 files)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Search word or chapter (कुनै पनि शब्द वा पाठ खोज्नुहोस्)...",
                            fontSize = 14.sp,
                            color = MinimalTextMuted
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
                        if (isDebouncing) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .size(18.dp)
                                    .padding(end = 2.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { 
                                searchQuery = ""
                                debouncedQuery = ""
                                isDebouncing = false
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = MinimalTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MinimalBorder
                    ),
                    singleLine = true
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (trimmedQuery.isEmpty()) {
            // Default View: All 60 Chapters
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(chapters, key = { it.chapterNumber }) { ch ->
                    ChapterCard(
                        chapter = ch,
                        onClick = { onSelectChapter(ch.chapterNumber) }
                    )
                }
            }
        } else {
            // Search Active View: Show matching Words Table first, followed by matching Chapters
            if (matchingWords.isEmpty() && matchingChapters.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No words or chapters found for \"$searchQuery\"",
                        fontSize = 14.sp,
                        color = MinimalTextSecondary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Matching Words from all 60 JSON files (deduplicated)
                    if (matchingWords.isNotEmpty()) {
                        item(key = "words_results_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "शब्दहरू (${matchingWords.size} unique words found)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "all 60 files",
                                    fontSize = 11.sp,
                                    color = MinimalTextSecondary
                                )
                            }
                        }

                        // Table of matching words with full row and column borders
                        item(key = "words_table_container") {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.5.dp, MinimalBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // Table Header Row
                                    BookSearchTableHeader()

                                    // Table Rows
                                    matchingWords.forEachIndexed { index, item ->
                                        BookSearchTableRow(
                                            item = item,
                                            searchQuery = searchQuery,
                                            isEven = index % 2 == 0,
                                            onSpeak = { viewModel.speakKorean(it) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Matching Chapters if any
                    if (matchingChapters.isNotEmpty()) {
                        item(key = "chapters_results_header") {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "पाठहरू (${matchingChapters.size} Chapters)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }

                        items(matchingChapters, key = { it.chapterNumber }) { ch ->
                            ChapterCard(
                                chapter = ch,
                                onClick = { onSelectChapter(ch.chapterNumber) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookSearchTableHeader() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                // Col 1: Korean
                Box(
                    modifier = Modifier
                        .weight(1.05f)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "शब्द (Korean)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Vertical Column Border
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(MinimalBorder)
                )

                // Col 2: Nepali Meaning
                Box(
                    modifier = Modifier
                        .weight(1.3f)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "नेपाली अर्थ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Vertical Column Border
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(MinimalBorder)
                )

                // Col 3: English Meaning
                Box(
                    modifier = Modifier
                        .weight(1.1f)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "English",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            HorizontalDivider(color = MinimalBorder, thickness = 1.2.dp)
        }
    }
}

@Composable
private fun BookSearchTableRow(
    item: BookWord,
    searchQuery: String,
    isEven: Boolean,
    onSpeak: (String) -> Unit
) {
    val rowBackground = if (isEven) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(rowBackground)
                .height(IntrinsicSize.Min)
        ) {
            // Col 1: Korean Word with Audio Icon
            Row(
                modifier = Modifier
                    .weight(1.05f)
                    .clickable { onSpeak(item.korean) }
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HighlightedText(
                    text = item.korean,
                    query = searchQuery,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    defaultColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(4.dp))

                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Speak",
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                    modifier = Modifier.size(16.dp)
                )
            }

            // Vertical Column Border
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(MinimalBorderSubtle)
            )

            // Col 2: Nepali Meaning
            Box(
                modifier = Modifier
                    .weight(1.3f)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                HighlightedText(
                    text = item.nepali,
                    query = searchQuery,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    defaultColor = MaterialTheme.colorScheme.onSurface
                )
            }

            // Vertical Column Border
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(MinimalBorderSubtle)
            )

            // Col 3: English Meaning
            Box(
                modifier = Modifier
                    .weight(1.1f)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                HighlightedText(
                    text = if (item.english.isNotEmpty()) item.english else "—",
                    query = searchQuery,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    defaultColor = if (item.english.isNotEmpty()) MinimalTextSecondary else MinimalTextMuted
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
    }
}

@Composable
private fun ChapterCard(
    chapter: BookChapter,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("chapter_card_${chapter.chapterNumber}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${chapter.chapterNumber}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Chapter ${chapter.chapterNumber} ${chapter.koreanTitle}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = chapter.nepaliTitle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = chapter.englishTitle,
                        fontSize = 11.sp,
                        color = MinimalTextSecondary
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MinimalTextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun HighlightedText(
    text: String,
    query: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    fontWeight: FontWeight,
    defaultColor: Color,
    modifier: Modifier = Modifier
) {
    val q = query.trim()
    if (q.isEmpty() || !text.contains(q, ignoreCase = true)) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = fontWeight,
            color = defaultColor,
            lineHeight = (fontSize.value * 1.3f).sp,
            modifier = modifier
        )
        return
    }

    val annotated = buildAnnotatedString {
        val lowerText = text.lowercase()
        val lowerQuery = q.lowercase()
        var startIndex = 0

        while (startIndex < text.length) {
            val matchIndex = lowerText.indexOf(lowerQuery, startIndex)
            if (matchIndex == -1) {
                append(text.substring(startIndex))
                break
            } else {
                if (matchIndex > startIndex) {
                    append(text.substring(startIndex, matchIndex))
                }
                withStyle(
                    SpanStyle(
                        background = Color(0xFFFFE082),
                        color = Color(0xFF000000),
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(text.substring(matchIndex, matchIndex + q.length))
                }
                startIndex = matchIndex + q.length
            }
        }
    }

    Text(
        text = annotated,
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = defaultColor,
        lineHeight = (fontSize.value * 1.3f).sp,
        modifier = modifier
    )
}
