package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.R
import com.example.data.LibraryBook
import com.example.data.LibraryBooksRepository
import com.example.data.StudyProgressStore
import com.example.ui.components.PdfGoToPageDialog
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.PdfBitmapCache
import com.example.util.PdfShareUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

private class PagedPdfSession(
    private val cachePrefix: String,
    private val pfd: ParcelFileDescriptor,
    private val renderer: PdfRenderer
) {
    val pageCount: Int = renderer.pageCount
    private val mutex = Mutex()

    suspend fun renderPage(pageIndex: Int): Bitmap? {
        return try {
            PdfBitmapCache.renderPageCached(
                cacheKey = "lib_${cachePrefix}_p$pageIndex",
                renderer = renderer,
                mutex = mutex,
                pageIndex = pageIndex,
                maxWidthPx = 1280
            )
        } catch (_: Exception) {
            null
        }
    }

    fun close() {
        try {
            renderer.close()
        } catch (_: Exception) { }
        try {
            pfd.close()
        } catch (_: Exception) { }
    }
}

@Composable
fun LibraryPdfViewerScreen(
    bookId: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val coroutineScope = rememberCoroutineScope()

    var isFullScreen by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showShareMenu by remember { mutableStateOf(false) }
    var showGoToPageDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (isFullScreen) {
            isFullScreen = false
        } else {
            onBackClick()
        }
    }

    DisposableEffect(isFullScreen, view) {
        val window = context.findViewerActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        if (controller != null) {
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (isFullScreen) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    val bookLookup by produceState<Pair<Boolean, LibraryBook?>>(initialValue = false to null, bookId) {
        val loaded = withContext(Dispatchers.IO) {
            LibraryBooksRepository.loadBooks(context).firstOrNull { it.id == bookId }
        }
        value = true to loaded
    }
    val isBookMetadataLoaded = bookLookup.first
    val book = bookLookup.second

    var session by remember(bookId) { mutableStateOf<PagedPdfSession?>(null) }
    var epubFile by remember(bookId) { mutableStateOf<File?>(null) }
    var pageCount by remember(bookId) { mutableIntStateOf(0) }
    var initialPageIndex by remember(bookId) { mutableIntStateOf(0) }
    var currentPageIndex by remember(bookId) { mutableIntStateOf(0) }
    var deletedOffline by remember(bookId) { mutableStateOf(false) }
    var isLoading by remember(bookId) { mutableStateOf(true) }
    var isBookMissing by remember(bookId) { mutableStateOf(false) }
    var showDownloadPrompt by remember(bookId) { mutableStateOf(false) }
    var isDownloadingBook by remember(bookId) { mutableStateOf(false) }
    var downloadProgress by remember(bookId) { mutableFloatStateOf(-1f) }
    var downloadFailed by remember(bookId) { mutableStateOf(false) }
    var reloadNonce by remember(bookId) { mutableIntStateOf(0) }
    var errorMessage by remember(bookId) { mutableStateOf<String?>(null) }

    val startBookDownload: () -> Unit = {
        val targetBook = book
        if (!isDownloadingBook && targetBook != null) {
            isDownloadingBook = true
            downloadFailed = false
            downloadProgress = -1f
            showDownloadPrompt = true
            coroutineScope.launch {
                val ok = withContext(Dispatchers.IO) {
                    LibraryBooksRepository.downloadBookFile(context, targetBook) { pct ->
                        downloadProgress = pct
                    }
                }
                isDownloadingBook = false
                if (ok) {
                    showDownloadPrompt = false
                    isBookMissing = false
                    isLoading = true
                    reloadNonce += 1
                } else {
                    downloadFailed = true
                }
            }
        }
    }

    var scale by remember(bookId) {
        mutableFloatStateOf(StudyProgressStore.getFloat(context, "lib_pdf_scale_$bookId", 1f).coerceIn(1f, 4f))
    }
    var offset by remember(bookId) {
        mutableStateOf(
            Offset(
                x = StudyProgressStore.getFloat(context, "lib_pdf_ox_$bookId", 0f),
                y = StudyProgressStore.getFloat(context, "lib_pdf_oy_$bookId", 0f)
            )
        )
    }

    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
        val newScale = (scale * zoomChange).coerceIn(1f, 4f)
        scale = newScale
        offset = if (newScale > 1f) offset + panChange else Offset.Zero
        StudyProgressStore.putFloat(context, "lib_pdf_scale_$bookId", scale)
        StudyProgressStore.putFloat(context, "lib_pdf_ox_$bookId", offset.x)
        StudyProgressStore.putFloat(context, "lib_pdf_oy_$bookId", offset.y)
    }

    LaunchedEffect(bookId, isBookMetadataLoaded, book, reloadNonce) {
        if (!isBookMetadataLoaded) return@LaunchedEffect
        isLoading = true
        errorMessage = null
        isBookMissing = false
        val localFile = withContext(Dispatchers.IO) {
            LibraryBooksRepository.findLocalBookFile(context, bookId, book)
        }
        if (localFile == null || !localFile.exists() || localFile.length() < 256L) {
            if (book != null) {
                isBookMissing = true
                showDownloadPrompt = true
            } else {
                errorMessage = "Book is not downloaded yet."
            }
            isLoading = false
            return@LaunchedEffect
        }

        val opened = withContext(Dispatchers.IO) {
            if (LibraryBooksRepository.isFileEpub(localFile, book)) {
                return@withContext Result.success(Triple(null, localFile, 0))
            }
            try {
                val savedPage = LibraryBooksRepository.getLastReadPage(context, bookId)
                val pfd = ParcelFileDescriptor.open(localFile, ParcelFileDescriptor.MODE_READ_ONLY)
                val renderer = PdfRenderer(pfd)
                Result.success(Triple(PagedPdfSession(bookId, pfd, renderer), null, savedPage))
            } catch (e: Exception) {
                Result.failure<Triple<PagedPdfSession?, File?, Int>>(e)
            }
        }
        opened.onSuccess { (pdfSession, detectedEpub, savedPage) ->
            if (detectedEpub != null) {
                session?.close()
                session = null
                epubFile = detectedEpub
                isBookMissing = false
                showDownloadPrompt = false
                isLoading = false
            } else if (pdfSession != null) {
                val clampedSaved = savedPage.coerceIn(0, (pdfSession.pageCount - 1).coerceAtLeast(0))
                val existingScroll = StudyProgressStore.getScrollPosition(context, "lib_pdf_scroll_$bookId")
                if (existingScroll == (0 to 0) && clampedSaved > 0) {
                    StudyProgressStore.saveScrollPosition(context, "lib_pdf_scroll_$bookId", clampedSaved, 0)
                }
                initialPageIndex = clampedSaved
                currentPageIndex = clampedSaved
                epubFile = null
                session = pdfSession
                pageCount = pdfSession.pageCount
                isBookMissing = false
                showDownloadPrompt = false
                isLoading = false
            }
        }.onFailure { err ->
            errorMessage = err.localizedMessage ?: "Failed to open book."
            isLoading = false
        }
    }

    DisposableEffect(bookId) {
        onDispose {
            session?.close()
            session = null
        }
    }

    val activeEpubFile = epubFile
    if (activeEpubFile != null) {
        LibraryEpubViewerContent(
            bookId = bookId,
            bookTitle = book?.title ?: "EPUB Reader",
            bookUrl = book?.url.orEmpty(),
            epubFile = activeEpubFile,
            isFullScreen = isFullScreen,
            onToggleFullScreen = { isFullScreen = !isFullScreen },
            onBackClick = onBackClick,
            modifier = modifier
        )
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            isBookMissing -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val bookTitle = book?.title ?: "Book"
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isDownloadingBook) {
                                stringResource(R.string.library_book_downloading, bookTitle)
                            } else {
                                stringResource(R.string.pdf_status_not_downloaded)
                            },
                            fontSize = 15.sp,
                            color = MinimalTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        if (isDownloadingBook) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        } else {
                            Button(
                                onClick = startBookDownload,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("library_missing_download_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = stringResource(R.string.pdf_download_action))
                            }
                        }
                    }
                }
            }

            errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage ?: "Unable to read PDF",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            else -> {
                val activeSession = session
                val listState = rememberPersistentLazyListState(
                    key = "lib_pdf_scroll_$bookId",
                    isReady = !isLoading && pageCount > 0,
                    itemCount = pageCount
                )

                LaunchedEffect(listState, pageCount, bookId) {
                    if (pageCount <= 0) return@LaunchedEffect
                    snapshotFlow { computeMostVisiblePage(listState) }
                        .distinctUntilChanged()
                        .collect { visiblePage ->
                            val clamped = visiblePage.coerceIn(0, pageCount - 1)
                            currentPageIndex = clamped
                            if (!deletedOffline) {
                                LibraryBooksRepository.saveLastReadPage(context, bookId, clamped)
                            }
                        }
                }

                DisposableEffect(bookId, listState, pageCount) {
                    onDispose {
                        if (!deletedOffline && pageCount > 0) {
                            val finalPage = computeMostVisiblePage(listState).coerceIn(0, pageCount - 1)
                            LibraryBooksRepository.saveLastReadPage(context, bookId, finalPage)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { isFullScreen = !isFullScreen })
                        }
                        .transformable(state = transformableState)
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offset.x
                                translationY = offset.y
                            },
                        contentPadding = if (isFullScreen) {
                            PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        } else {
                            PaddingValues(start = 8.dp, end = 8.dp, top = 88.dp, bottom = 20.dp)
                        },
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(pageCount, key = { it }) { pageIndex ->
                            val pageBitmap by produceState<Bitmap?>(
                                initialValue = null,
                                activeSession,
                                pageIndex
                            ) {
                                value = withContext(Dispatchers.IO) {
                                    activeSession?.renderPage(pageIndex)
                                }
                            }

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                shadowElevation = 2.dp,
                                color = Color.White
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color.LightGray.copy(alpha = 0.25f))
                                            .padding(vertical = 4.dp, horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = "Page ${pageIndex + 1} / $pageCount",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.DarkGray
                                        )
                                    }

                                    val bmp = pageBitmap
                                    if (bmp != null && !bmp.isRecycled) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "Page ${pageIndex + 1}",
                                            modifier = Modifier.fillMaxWidth(),
                                            contentScale = ContentScale.FillWidth
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(0.72f),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(26.dp),
                                                strokeWidth = 2.5.dp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showGoToPageDialog && !isLoading && pageCount > 0) {
                    PdfGoToPageDialog(
                        currentPageOneBased = currentPageIndex + 1,
                        pageCount = pageCount,
                        onConfirmPageIndex = { targetIdx ->
                            showGoToPageDialog = false
                            val clamped = targetIdx.coerceIn(0, pageCount - 1)
                            currentPageIndex = clamped
                            if (!deletedOffline) {
                                LibraryBooksRepository.saveLastReadPage(context, bookId, clamped)
                                StudyProgressStore.saveScrollPosition(context, "lib_pdf_scroll_$bookId", clamped, 0)
                            }
                            coroutineScope.launch {
                                listState.scrollToItem(clamped)
                            }
                        },
                        onDismiss = { showGoToPageDialog = false }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = !isFullScreen,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                shadowElevation = 4.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("library_pdf_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !isLoading && pageCount > 0) {
                                    showGoToPageDialog = true
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("library_pdf_page_jump_btn")
                        ) {
                            Text(
                                text = book?.title ?: "Book Reader",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isLoading) {
                                    "Opening..."
                                } else {
                                    "Page ${currentPageIndex + 1} / $pageCount · ${(scale * 100).toInt()}% ▾"
                                },
                                fontSize = 11.5.sp,
                                color = if (!isLoading && pageCount > 0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MinimalTextSecondary
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = {
                                scale = (scale - 0.25f).coerceIn(1f, 4f)
                                if (scale <= 1f) offset = Offset.Zero
                                StudyProgressStore.putFloat(context, "lib_pdf_scale_$bookId", scale)
                                StudyProgressStore.putFloat(context, "lib_pdf_ox_$bookId", offset.x)
                                StudyProgressStore.putFloat(context, "lib_pdf_oy_$bookId", offset.y)
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ZoomOut,
                                contentDescription = "Zoom Out",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                scale = (scale + 0.25f).coerceIn(1f, 4f)
                                StudyProgressStore.putFloat(context, "lib_pdf_scale_$bookId", scale)
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ZoomIn,
                                contentDescription = "Zoom In",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Box {
                            IconButton(
                                onClick = { showShareMenu = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("library_pdf_share_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share book",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = showShareMenu,
                                onDismissRequest = { showShareMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Share PDF File") },
                                    leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                    onClick = {
                                        showShareMenu = false
                                        book?.let { PdfShareUtils.shareBookFile(context, it) }
                                            ?: run {
                                                val local = LibraryBooksRepository.findLocalBookFile(context, bookId)
                                                if (local != null) {
                                                    PdfShareUtils.shareOfflineBookFile(
                                                        context = context,
                                                        title = "Korean Book",
                                                        url = "",
                                                        file = local,
                                                        isEpub = false
                                                    )
                                                }
                                            }
                                    }
                                )
                                if (!book?.url.isNullOrBlank()) {
                                    DropdownMenuItem(
                                        text = { Text("Share Direct Link") },
                                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                        onClick = {
                                            showShareMenu = false
                                            PdfShareUtils.shareBookLink(
                                                context = context,
                                                title = book?.title ?: "Korean Book",
                                                url = book?.url.orEmpty()
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        Box {
                            IconButton(
                                onClick = { showMoreMenu = true },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More options",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            DropdownMenu(
                                expanded = showMoreMenu,
                                onDismissRequest = { showMoreMenu = false }
                            ) {
                                if (!isLoading && pageCount > 0) {
                                    DropdownMenuItem(
                                        text = { Text("Go to page...") },
                                        onClick = {
                                            showMoreMenu = false
                                            showGoToPageDialog = true
                                        }
                                    )
                                }
                                if (scale > 1f || offset != Offset.Zero) {
                                    DropdownMenuItem(
                                        text = { Text("Reset Zoom") },
                                        leadingIcon = { Icon(Icons.Default.RestartAlt, contentDescription = null) },
                                        onClick = {
                                            scale = 1f
                                            offset = Offset.Zero
                                            StudyProgressStore.putFloat(context, "lib_pdf_scale_$bookId", 1f)
                                            StudyProgressStore.putFloat(context, "lib_pdf_ox_$bookId", 0f)
                                            StudyProgressStore.putFloat(context, "lib_pdf_oy_$bookId", 0f)
                                            showMoreMenu = false
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Remove offline download") },
                                    leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null) },
                                    onClick = {
                                        showMoreMenu = false
                                        deletedOffline = true
                                        session?.close()
                                        session = null
                                        LibraryBooksRepository.deleteBookPdf(context, bookId)
                                        Toast.makeText(context, "Offline file deleted", Toast.LENGTH_SHORT).show()
                                        onBackClick()
                                    }
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                }
            }
        }
    }

    if (showDownloadPrompt && isBookMissing) {
        val bookTitle = book?.title ?: "Book"
        AlertDialog(
            onDismissRequest = {
                if (!isDownloadingBook) {
                    showDownloadPrompt = false
                    onBackClick()
                }
            },
            title = {
                Text(
                    text = stringResource(R.string.library_book_download_title, bookTitle),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val bodyText = when {
                        isDownloadingBook -> stringResource(R.string.library_book_downloading, bookTitle)
                        downloadFailed -> stringResource(R.string.pdf_download_dialog_failed)
                        else -> stringResource(R.string.library_book_download_message)
                    }
                    Text(
                        text = bodyText,
                        fontSize = 14.sp,
                        color = if (downloadFailed) MaterialTheme.colorScheme.error else MinimalTextSecondary
                    )
                    if (isDownloadingBook) {
                        if (downloadProgress in 0f..1f) {
                            LinearProgressIndicator(
                                progress = { downloadProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = startBookDownload,
                    enabled = !isDownloadingBook,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("library_download_confirm_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isDownloadingBook -> stringResource(R.string.pdf_download_downloading_btn)
                            downloadFailed -> stringResource(R.string.pdf_download_retry)
                            else -> stringResource(R.string.pdf_download_action)
                        }
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showDownloadPrompt = false
                        onBackClick()
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("library_download_cancel_btn")
                ) {
                    Text(text = stringResource(R.string.pdf_download_cancel))
                }
            }
        )
    }
}

private fun computeMostVisiblePage(listState: LazyListState): Int {
    val info = listState.layoutInfo
    val visible = info.visibleItemsInfo
    if (visible.isEmpty()) return listState.firstVisibleItemIndex
    val viewportStart = info.viewportStartOffset
    val viewportEnd = info.viewportEndOffset
    val best = visible.maxByOrNull { item ->
        val top = maxOf(item.offset, viewportStart)
        val bottom = minOf(item.offset + item.size, viewportEnd)
        (bottom - top).coerceAtLeast(0)
    }
    return best?.index ?: listState.firstVisibleItemIndex
}

private tailrec fun Context.findViewerActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findViewerActivity()
    else -> null
}
