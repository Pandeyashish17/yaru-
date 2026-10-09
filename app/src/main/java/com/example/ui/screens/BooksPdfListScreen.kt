package com.example.ui.screens

import android.app.AlertDialog
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.BookChapter
import com.example.model.BookWord
import com.example.ui.GrammarViewModel
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun BooksPdfListScreen(
    viewModel: GrammarViewModel,
    onOpenPdf: (Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val chapters = viewModel.bookChapters
    val downloadedPdfs by viewModel.downloadedPdfs.collectAsStateWithLifecycle()
    val isDownloadingAll by viewModel.isDownloadingAllPdfs.collectAsStateWithLifecycle()
    val downloadProgress by viewModel.downloadAllProgress.collectAsStateWithLifecycle()
    val statusMsg by viewModel.downloadStatusMessage.collectAsStateWithLifecycle()

    var showPromptDialog by remember { mutableStateOf(downloadedPdfs.isEmpty()) }
    var downloadingChapterId by remember { mutableStateOf<Int?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var allUniqueWords by remember { mutableStateOf<List<BookWord>>(emptyList()) }

    // Preload words from words/new.json in background
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            allUniqueWords = viewModel.getAllUniqueBookWords()
        }
    }

    val trimmedQuery = searchQuery.trim().lowercase()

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

    // 2. Word filtering across words/new.json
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("books_back_btn")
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
                            text = "Books (교재 PDF)",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${downloadedPdfs.size} / 60 downloaded • In-App PDF Reader",
                            fontSize = 12.sp,
                            color = MinimalTextSecondary
                        )
                    }

                    IconButton(
                        onClick = { viewModel.refreshDownloadedPdfs() },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search Box: filters both chapter PDFs and words from new.json
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Search PDF or word (कुनै पनि शब्द वा पाठ खोज्नुहोस्)...",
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
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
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

        // Action Header Card: Download All / Progress (hidden once all 60 are downloaded, and only when not actively searching words)
        if (trimmedQuery.isEmpty() && (downloadedPdfs.size < 60 || isDownloadingAll)) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PDF Download",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isDownloadingAll) statusMsg else "डाउनलोड गरी अफलाइन पढ्नुहोस्",
                                fontSize = 12.sp,
                                color = MinimalTextSecondary
                            )
                        }

                        Button(
                            onClick = {
                                if (!isDownloadingAll) {
                                    viewModel.downloadAllPdfs()
                                }
                            },
                            enabled = !isDownloadingAll,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("download_all_pdfs_btn")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isDownloadingAll) Icons.Default.Refresh else Icons.Default.FileDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isDownloadingAll) "Downloading..." else "Download All PDFs",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (isDownloadingAll) {
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { downloadProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${(downloadProgress * 100).toInt()}% • $statusMsg",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        // Content: Chapters and Words (from words/new.json)
        if (trimmedQuery.isEmpty()) {
            // Default View: All 60 Chapter PDFs
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(chapters, key = { it.chapterNumber }) { ch ->
                    val isDownloaded = downloadedPdfs.contains(ch.chapterNumber)
                    val isDownloadingThis = downloadingChapterId == ch.chapterNumber

                    PdfChapterCard(
                        chapter = ch,
                        isDownloaded = isDownloaded,
                        isDownloading = isDownloadingThis,
                        onOpen = {
                            if (isDownloaded) {
                                onOpenPdf(ch.chapterNumber)
                            } else {
                                downloadingChapterId = ch.chapterNumber
                                Toast.makeText(context, "Downloading Chapter ${ch.chapterNumber} PDF...", Toast.LENGTH_SHORT).show()
                                viewModel.downloadSinglePdf(ch.chapterNumber) { success ->
                                    downloadingChapterId = null
                                    if (success) {
                                        Toast.makeText(context, "Downloaded! Opening PDF...", Toast.LENGTH_SHORT).show()
                                        onOpenPdf(ch.chapterNumber)
                                    } else {
                                        Toast.makeText(context, "Failed to download PDF. Please check connection.", Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        },
                        onDownload = {
                            downloadingChapterId = ch.chapterNumber
                            viewModel.downloadSinglePdf(ch.chapterNumber) { success ->
                                downloadingChapterId = null
                                if (success) {
                                    Toast.makeText(context, "Chapter ${ch.chapterNumber} downloaded!", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Download failed.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                }
            }
        } else {
            // Search Active View: Show matching Words Table from words/new.json first, followed by matching Chapter PDFs
            if (matchingWords.isEmpty() && matchingChapters.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No PDF chapters or words found for \"$searchQuery\"",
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
                    // 1. Matching Words from words/new.json in Table Format
                    if (matchingWords.isNotEmpty()) {
                        item(key = "pdf_search_words_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "शब्दहरू (${matchingWords.size} words found)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "from vocabulary database",
                                    fontSize = 11.sp,
                                    color = MinimalTextSecondary
                                )
                            }
                        }

                        // Table container with borders
                        item(key = "pdf_search_words_table") {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.5.dp, MinimalBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // Table Header Row
                                    PdfSearchTableHeader()

                                    // Table Rows
                                    matchingWords.forEachIndexed { index, item ->
                                        PdfSearchTableRow(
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

                    // 2. Matching Chapter PDFs
                    if (matchingChapters.isNotEmpty()) {
                        item(key = "pdf_search_chapters_header") {
                            Text(
                                text = "पाठका PDF हरू (${matchingChapters.size} chapters)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                            )
                        }

                        items(matchingChapters, key = { "pdf_ch_${it.chapterNumber}" }) { ch ->
                            val isDownloaded = downloadedPdfs.contains(ch.chapterNumber)
                            val isDownloadingThis = downloadingChapterId == ch.chapterNumber

                            PdfChapterCard(
                                chapter = ch,
                                isDownloaded = isDownloaded,
                                isDownloading = isDownloadingThis,
                                onOpen = {
                                    if (isDownloaded) {
                                        onOpenPdf(ch.chapterNumber)
                                    } else {
                                        downloadingChapterId = ch.chapterNumber
                                        Toast.makeText(context, "Downloading Chapter ${ch.chapterNumber} PDF...", Toast.LENGTH_SHORT).show()
                                        viewModel.downloadSinglePdf(ch.chapterNumber) { success ->
                                            downloadingChapterId = null
                                            if (success) {
                                                Toast.makeText(context, "Downloaded! Opening PDF...", Toast.LENGTH_SHORT).show()
                                                onOpenPdf(ch.chapterNumber)
                                            } else {
                                                Toast.makeText(context, "Failed to download PDF. Please check connection.", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    }
                                },
                                onDownload = {
                                    downloadingChapterId = ch.chapterNumber
                                    viewModel.downloadSinglePdf(ch.chapterNumber) { success ->
                                        downloadingChapterId = null
                                        if (success) {
                                            Toast.makeText(context, "Chapter ${ch.chapterNumber} downloaded!", Toast.LENGTH_SHORT).show()
                                        } else {
                                            Toast.makeText(context, "Download failed.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Prompt Dialog on First Enter if no PDFs downloaded
    if (showPromptDialog && downloadedPdfs.isEmpty()) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showPromptDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "📥", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Download Book PDFs?")
                }
            },
            text = {
                Text(
                    text = "तपाईंसँग अहिले कुनै पनि PDF अफलाइन छैन। के तपाईं सबै ६० वटा च्याप्टरका PDF हरू डाउनलोड गर्न चाहनुहुन्छ? वा तपाईंले आवश्यक परेको च्याप्टर मात्र छुट्टाछुट्टै पनि डाउनलोड गर्न सक्नुहुन्छ।",
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPromptDialog = false
                        viewModel.downloadAllPdfs()
                    }
                ) {
                    Text("Download All (सबै डाउनलोड)")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showPromptDialog = false }
                ) {
                    Text("Later (पछि गर्ने)")
                }
            }
        )
    }
}

@Composable
private fun PdfChapterCard(
    chapter: BookChapter,
    isDownloaded: Boolean,
    isDownloading: Boolean,
    onOpen: () -> Unit,
    onDownload: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onOpen)
            .testTag("pdf_chapter_card_${chapter.chapterNumber}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (isDownloaded) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else MinimalBorderSubtle),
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
                        .background(
                            if (isDownloaded) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDownloaded) Icons.Default.CheckCircle else Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = if (isDownloaded) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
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
                        text = if (isDownloaded) "✅ Downloaded • Read Now" else "Not downloaded yet",
                        fontSize = 11.sp,
                        color = if (isDownloaded) Color(0xFF2E7D32) else MinimalTextSecondary
                    )
                }
            }

            if (isDownloading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.5.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            } else if (isDownloaded) {
                Button(
                    onClick = onOpen,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(text = "Read", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                IconButton(
                    onClick = onDownload,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Download",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PdfSearchTableHeader() {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Col 1: Korean Word
                Box(
                    modifier = Modifier
                        .weight(1.05f)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = "कोरियन शब्द",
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
private fun PdfSearchTableRow(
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


