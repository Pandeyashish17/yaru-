package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LibraryBook
import com.example.data.LibraryBooksRepository
import com.example.data.QuestionsPracticeLink
import com.example.data.StudyProgressStore
import androidx.compose.foundation.LocalIndication
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.LiquidColorMergeLoader
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.rememberPersistentLazyGridState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.PdfShareUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LibraryBooksScreen(
    onOpenBookPdf: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val books by produceState<List<LibraryBook>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            LibraryBooksRepository.loadBooks(context)
        }
    }

    var downloadedIds by remember { mutableStateOf(emptySet<String>()) }
    val downloadProgressMap = remember { mutableStateMapOf<String, Float>() }
    var promptDownloadBook by remember { mutableStateOf<LibraryBook?>(null) }
    var showSearch by remember { mutableStateOf(StudyProgressStore.getBoolean(context, "lib_show_search", false)) }
    var searchQuery by remember { mutableStateOf(StudyProgressStore.getString(context, "lib_search_query", "")) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                scope.launch {
                    downloadedIds = withContext(Dispatchers.IO) {
                        LibraryBooksRepository.getDownloadedBookIds(context)
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        downloadedIds = withContext(Dispatchers.IO) {
            LibraryBooksRepository.getDownloadedBookIds(context)
        }
    }

    val startDownload: (LibraryBook) -> Unit = { book ->
        if (!downloadProgressMap.containsKey(book.id)) {
            downloadProgressMap[book.id] = 0f
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    LibraryBooksRepository.downloadBookFile(context, book) { progress ->
                        scope.launch(Dispatchers.Main) {
                            if (downloadProgressMap.containsKey(book.id)) {
                                downloadProgressMap[book.id] = progress
                            }
                        }
                    }
                }
                downloadProgressMap.remove(book.id)
                if (ok) {
                    downloadedIds = withContext(Dispatchers.IO) {
                        LibraryBooksRepository.getDownloadedBookIds(context)
                    }
                    Toast.makeText(context, "${book.title} ready offline", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Download failed. Check internet and retry.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val allBooks = books.orEmpty()
    val filteredPracticeLinks = remember(searchQuery) {
        val q = searchQuery.trim()
        val allLinks = LibraryBooksRepository.questionsPracticeLinks
        if (q.isEmpty()) {
            allLinks
        } else if ("Questions Practice".contains(q, ignoreCase = true) ||
            "EPS".contains(q, ignoreCase = true)
        ) {
            allLinks
        } else {
            allLinks.filter { it.title.contains(q, ignoreCase = true) }
        }
    }
    val (downloadedBooks, groupedNotDownloadedBooks) = remember(allBooks, searchQuery, downloadedIds) {
        val q = searchQuery.trim()
        val filtered = if (q.isEmpty()) {
            allBooks
        } else {
            allBooks.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.category.contains(q, ignoreCase = true)
            }
        }
        val (downloaded, notDownloaded) = filtered.partition { downloadedIds.contains(it.id) }
        downloaded to notDownloaded.groupBy { it.category }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                                .testTag("library_books_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Books Library",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = {
                            showSearch = !showSearch
                            StudyProgressStore.putBoolean(context, "lib_show_search", showSearch)
                            if (!showSearch) {
                                searchQuery = ""
                                StudyProgressStore.putString(context, "lib_search_query", "")
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("library_books_search_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = if (showSearch) "Close search" else "Search books",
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
                            StudyProgressStore.putString(context, "lib_search_query", it)
                        },
                        placeholder = { Text("Search book title...", fontSize = 14.sp) },
                        singleLine = true,
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        searchQuery = ""
                                        StudyProgressStore.putString(context, "lib_search_query", "")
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
                            .testTag("library_books_search_input")
                    )
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (books == null) {
            val isDark = LocalExtendedColors.current.isDark
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                LiquidColorMergeLoader(
                    size = 54.dp,
                    isDarkSurface = isDark
                )
            }
        } else {
            BoxWithConstraints(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                val columnCount = when {
                    maxWidth >= 840.dp -> 4
                    maxWidth >= 600.dp -> 3
                    else -> 2
                }

                val extColors = LocalExtendedColors.current
                val practiceItemCount = if (filteredPracticeLinks.isNotEmpty()) 2 else 0
                val downloadedItemCount = if (downloadedBooks.isEmpty()) 0 else 1 + downloadedBooks.size
                val notDownloadedHeaderCount = if (downloadedBooks.isNotEmpty() && groupedNotDownloadedBooks.isNotEmpty()) 1 else 0
                val notDownloadedItemCount = if (groupedNotDownloadedBooks.isEmpty()) 0 else {
                    notDownloadedHeaderCount + groupedNotDownloadedBooks.size + groupedNotDownloadedBooks.values.sumOf { it.size }
                }
                val gridTotalCount = (practiceItemCount + downloadedItemCount + notDownloadedItemCount).coerceAtLeast(1)
                val gridState = rememberPersistentLazyGridState(
                    key = "library_books_grid",
                    isReady = books != null,
                    itemCount = gridTotalCount
                )

                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(columnCount),
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 960.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (filteredPracticeLinks.isNotEmpty()) {
                        item(
                            key = "questions_practice_header",
                            span = { GridItemSpan(maxLineSpan) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(gridState, "questions_practice_header")
                                    .padding(top = 4.dp, bottom = 2.dp, start = 2.dp, end = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Questions Practice",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "EPS · Google Drive",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MinimalTextSecondary
                                )
                            }
                        }

                        item(
                            key = "questions_practice_card",
                            span = { GridItemSpan(maxLineSpan) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(gridState, "questions_practice_card")
                            ) {
                                QuestionsPracticeLinksCard(
                                    links = filteredPracticeLinks,
                                    onLinkClick = { link ->
                                        try {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link.url)).apply {
                                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                            context.startActivity(intent)
                                        } catch (_: Exception) {
                                            Toast.makeText(
                                                context,
                                                "No app available to open link.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                )
                            }
                        }
                    }

                    if (downloadedBooks.isEmpty() && groupedNotDownloadedBooks.isEmpty() && filteredPracticeLinks.isEmpty()) {
                        item(
                            key = "books_empty",
                            span = { GridItemSpan(maxLineSpan) }
                        ) {
                            Text(
                                text = "No matching books found.",
                                fontSize = 15.sp,
                                color = MinimalTextSecondary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        // Downloaded Section (shown at the top whenever any book is downloaded)
                        if (downloadedBooks.isNotEmpty()) {
                            item(
                                key = "downloaded_section_header",
                                span = { GridItemSpan(maxLineSpan) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .depthScrollEffect(gridState, "downloaded_section_header")
                                        .padding(top = 8.dp, bottom = 2.dp, start = 2.dp, end = 2.dp)
                                        .testTag("library_downloaded_section_header"),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = extColors.downloadedGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Downloaded",
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = extColors.downloadedGreenBg,
                                        border = BorderStroke(1.dp, extColors.downloadedGreen.copy(alpha = 0.45f))
                                    ) {
                                        Text(
                                            text = "${downloadedBooks.size} offline",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = extColors.downloadedGreen,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            items(downloadedBooks, key = { it.id }) { book ->
                                val progress = downloadProgressMap[book.id]
                                LibraryBookGridCard(
                                    book = book,
                                    isDownloaded = true,
                                    downloadProgress = progress,
                                    onCardClick = {
                                        if (progress == null) onOpenBookPdf(book.id)
                                    },
                                    onDownloadClick = { startDownload(book) },
                                    modifier = Modifier
                                        .animateItem()
                                        .depthScrollEffect(gridState, book.id)
                                )
                            }
                        }

                        // Not Downloaded Section (kept organized by original category order)
                        if (groupedNotDownloadedBooks.isNotEmpty()) {
                            if (downloadedBooks.isNotEmpty()) {
                                item(
                                    key = "not_downloaded_section_header",
                                    span = { GridItemSpan(maxLineSpan) }
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .depthScrollEffect(gridState, "not_downloaded_section_header")
                                            .padding(top = 10.dp)
                                            .testTag("library_not_downloaded_section_header")
                                    ) {
                                        HorizontalDivider(
                                            color = MinimalBorderSubtle,
                                            thickness = 1.dp,
                                            modifier = Modifier.padding(bottom = 12.dp)
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 2.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Not Downloaded",
                                                fontSize = 14.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "${groupedNotDownloadedBooks.values.sumOf { it.size }} books",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MinimalTextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            groupedNotDownloadedBooks.forEach { (category, categoryBooks) ->
                                item(
                                    key = "cat_$category",
                                    span = { GridItemSpan(maxLineSpan) }
                                ) {
                                    Text(
                                        text = category,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (downloadedBooks.isNotEmpty()) {
                                            MinimalTextSecondary
                                        } else {
                                            MaterialTheme.colorScheme.onBackground
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .depthScrollEffect(gridState, "cat_$category")
                                            .padding(top = 8.dp, bottom = 2.dp, start = 2.dp, end = 2.dp)
                                    )
                                }

                                items(categoryBooks, key = { it.id }) { book ->
                                    val progress = downloadProgressMap[book.id]
                                    LibraryBookGridCard(
                                        book = book,
                                        isDownloaded = false,
                                        downloadProgress = progress,
                                        onCardClick = {
                                            if (progress == null) promptDownloadBook = book
                                        },
                                        onDownloadClick = { startDownload(book) },
                                        modifier = Modifier
                                            .animateItem()
                                            .depthScrollEffect(gridState, book.id)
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

    promptDownloadBook?.let { target ->
        AlertDialog(
            onDismissRequest = { promptDownloadBook = null },
            title = {
                Text(
                    text = target.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                val kind = if (target.isEpub()) "EPUB book" else "book"
                Text(
                    text = "Download this $kind (${target.sizeLabel}) to read offline?",
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        promptDownloadBook = null
                        startDownload(target)
                    },
                    modifier = Modifier.testTag("confirm_download_book_btn")
                ) {
                    Text("Download (${target.sizeLabel})")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { promptDownloadBook = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun QuestionsPracticeLinksCard(
    links: List<QuestionsPracticeLink>,
    onLinkClick: (QuestionsPracticeLink) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("questions_practice_section"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            links.forEachIndexed { index, link ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable(onClick = { onLinkClick(link) })
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("questions_practice_link_${link.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = link.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open ${link.title}",
                        tint = MinimalTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (index < links.lastIndex) {
                    HorizontalDivider(
                        color = MinimalBorderSubtle,
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryBookGridCard(
    book: LibraryBook,
    isDownloaded: Boolean,
    downloadProgress: Float?,
    onCardClick: () -> Unit,
    onDownloadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val extColors = LocalExtendedColors.current
    var showShareMenu by remember { mutableStateOf(false) }

    val coverBitmap by produceState<Bitmap?>(initialValue = null, book.coverAsset) {
        value = withContext(Dispatchers.IO) {
            LibraryBooksRepository.loadCoverBitmap(context, book.coverAsset)
        }
    }
    val coverAlpha by animateFloatAsState(
        targetValue = if (coverBitmap != null && !coverBitmap!!.isRecycled) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "book_cover_fade"
    )

    val bookIdx = remember(book.id) { book.id.hashCode() }
    val cardInteraction = remember { MutableInteractionSource() }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .subtleScrollSpring(key = "lib_book_${book.id}")
            .pressScale(cardInteraction, pressedScale = 0.945f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current,
                onClick = onCardClick
            )
            .testTag("library_book_card_${book.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = extColors.cardSurfaceFor(bookIdx, MaterialTheme.colorScheme.surface)
        ),
        border = BorderStroke(
            if (extColors.isMulticolor) 1.2.dp else 1.dp,
            extColors.cardBorderFor(bookIdx, MinimalBorder)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Big Cover Page Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.72f)
                    .background(Color.White)
            ) {
                val bmp = coverBitmap
                if (bmp != null && !bmp.isRecycled) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = book.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = coverAlpha }
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(extColors.cardSurfaceFor(bookIdx, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)))
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = extColors.cardPillBgFor(bookIdx, MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        ) {
                            Text(
                                text = if (book.isEpub()) "EPUB" else "PDF",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = extColors.cardPillTextFor(bookIdx, MaterialTheme.colorScheme.primary),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = book.title,
                            tint = extColors.cardIconFor(bookIdx, MinimalTextSecondary),
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = book.title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 16.sp,
                            color = extColors.cardContentFor(bookIdx, MaterialTheme.colorScheme.onSurfaceVariant),
                            textAlign = TextAlign.Center,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (isDownloaded) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        border = BorderStroke(1.dp, extColors.downloadedGreen),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Offline ready",
                            tint = extColors.downloadedGreen,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(18.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

            // Title + Size / Progress + Action
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 6.dp)
            ) {
                Text(
                    text = book.title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 18.sp,
                    color = extColors.cardContentFor(bookIdx, MaterialTheme.colorScheme.onSurface),
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 6.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))

                if (downloadProgress != null) {
                    val pctText = if (downloadProgress >= 0f) {
                        "${(downloadProgress * 100).toInt().coerceIn(0, 100)}% · ${book.sizeLabel}"
                    } else {
                        "Downloading · ${book.sizeLabel}"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 6.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = pctText,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = extColors.cardContentFor(bookIdx, MaterialTheme.colorScheme.primary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (downloadProgress >= 0f) {
                        LinearProgressIndicator(
                            progress = { downloadProgress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 6.dp, bottom = 6.dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = extColors.cardContentFor(bookIdx, MaterialTheme.colorScheme.primary),
                            trackColor = if (extColors.solidColorfulButtons) {
                                extColors.cardContentFor(bookIdx, Color.White).copy(alpha = 0.25f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 6.dp, bottom = 6.dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = extColors.cardContentFor(bookIdx, MaterialTheme.colorScheme.primary),
                            trackColor = if (extColors.solidColorfulButtons) {
                                extColors.cardContentFor(bookIdx, Color.White).copy(alpha = 0.25f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val formatSuffix = if (book.isEpub()) " · EPUB" else ""
                        Text(
                            text = if (isDownloaded) {
                                "${book.sizeLabel}$formatSuffix · Offline"
                            } else {
                                "${book.sizeLabel}$formatSuffix"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = if (isDownloaded) FontWeight.Medium else FontWeight.Normal,
                            color = if (extColors.solidColorfulButtons) {
                                extColors.cardSecondaryContentFor(bookIdx, MinimalTextSecondary)
                            } else if (isDownloaded) {
                                extColors.downloadedGreen
                            } else {
                                MinimalTextSecondary
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Box {
                            IconButton(
                                onClick = {
                                    if (isDownloaded) {
                                        showShareMenu = true
                                    } else {
                                        PdfShareUtils.shareBookLink(context, book.title, book.url)
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("share_book_btn_${book.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share ${book.title}",
                                    tint = extColors.cardIconFor(bookIdx, MinimalTextSecondary),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            if (isDownloaded) {
                                val isEpubFile by androidx.compose.runtime.produceState(
                                    initialValue = book.isEpub(),
                                    key1 = book.id,
                                    key2 = showShareMenu
                                ) {
                                    if (showShareMenu) {
                                        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                            val local = LibraryBooksRepository.findLocalBookFile(context, book.id, book)
                                            local != null && LibraryBooksRepository.isFileEpub(local, book)
                                        }
                                    }
                                }
                                DropdownMenu(
                                    expanded = showShareMenu,
                                    onDismissRequest = { showShareMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Share Direct Link") },
                                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                        onClick = {
                                            showShareMenu = false
                                            PdfShareUtils.shareBookLink(context, book.title, book.url)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Share ${if (isEpubFile) "EPUB" else "PDF"} File") },
                                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                        onClick = {
                                            showShareMenu = false
                                            PdfShareUtils.shareBookFile(context, book)
                                        }
                                    )
                                }
                            }
                        }

                        if (isDownloaded) {
                            IconButton(
                                onClick = onCardClick,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("read_book_btn_${book.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = "Read ${book.title}",
                                    tint = if (extColors.solidColorfulButtons) {
                                        extColors.cardContentFor(bookIdx, extColors.downloadedGreen)
                                    } else {
                                        extColors.downloadedGreen
                                    },
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else {
                            IconButton(
                                onClick = onDownloadClick,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("download_book_btn_${book.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = "Download ${book.title}",
                                    tint = extColors.cardContentFor(bookIdx, MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
