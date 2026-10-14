package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import android.widget.Toast
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import kotlinx.coroutines.delay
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
import com.example.model.BookWord
import com.example.ui.GrammarViewModel
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun ChapterMeaningsScreen(
    chapterNumber: Int,
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val chapter = remember(chapterNumber) {
        viewModel.bookChapters.firstOrNull { it.chapterNumber == chapterNumber }
    }

    var allWords by remember { mutableStateOf<List<BookWord>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }
    var isDebouncing by remember { mutableStateOf(false) }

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

    LaunchedEffect(chapterNumber) {
        allWords = viewModel.getChapterWords(chapterNumber)
    }

    val filteredWords = remember(allWords, debouncedQuery) {
        val q = debouncedQuery.lowercase()
        if (q.isEmpty()) {
            allWords
        } else {
            allWords.filter { w ->
                w.korean.lowercase().contains(q) ||
                w.nepali.lowercase().contains(q) ||
                w.english.lowercase().contains(q)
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("chapter_meanings_back_btn")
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
                            text = "Chapter $chapterNumber ${chapter?.koreanTitle ?: ""}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${chapter?.nepaliTitle ?: ""} • ${allWords.size} words",
                            fontSize = 12.sp,
                            color = MinimalTextSecondary
                        )
                    }

                    val context = LocalContext.current
                    val clipboardManager = LocalClipboardManager.current
                    IconButton(
                        onClick = {
                            if (allWords.isNotEmpty()) {
                                val text = allWords.joinToString("\n") { w ->
                                    "${w.korean} - English: ${w.english}, Nepali: ${w.nepali}"
                                }
                                clipboardManager.setText(AnnotatedString(text))
                                Toast.makeText(context, "Copied ${allWords.size} words!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.size(38.dp).testTag("chapter_meanings_copy_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy all words in chapter",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search Bar with Highlighting
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Search in chapter (शब्द खोज्नुहोस्)...",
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

        if (filteredWords.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (searchQuery.isEmpty()) "Loading words..." else "No matching words found",
                    fontSize = 14.sp,
                    color = MinimalTextSecondary
                )
            }
        } else {
            // Table Container with outer border
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, MinimalBorder),
                    modifier = Modifier.fillMaxSize()
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Table Header Row with column borders
                        item(key = "table_header") {
                            TableRowHeader()
                        }

                        // Data rows with row and column borders
                        itemsIndexed(filteredWords, key = { _, item -> item.id }) { index, item ->
                            TableDataRow(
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
    }
}

/**
 * Compact Table Header Row with distinct column borders
 */
@Composable
private fun TableRowHeader() {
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
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "शब्द (Korean)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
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
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "नेपाली अर्थ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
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
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "English",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Bottom Border of header row
            HorizontalDivider(color = MinimalBorder, thickness = 1.5.dp)
        }
    }
}

/**
 * Compact Table Data Row with row and column borders, auto text-wrap, and audio tap
 */
@Composable
private fun TableDataRow(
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
            // Col 1: Korean Word + Audio icon button (tap word or speaker)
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

        // Horizontal Row Border
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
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
