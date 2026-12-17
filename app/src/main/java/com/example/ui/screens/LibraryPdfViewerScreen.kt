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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.data.LibraryBook
import com.example.data.LibraryBooksRepository
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

private class PagedPdfSession(
    private val pfd: ParcelFileDescriptor,
    private val renderer: PdfRenderer
) {
    val pageCount: Int = renderer.pageCount
    private val mutex = Mutex()
    private val cache = object : LruCache<Int, Bitmap>(8) {}

    suspend fun renderPage(pageIndex: Int): Bitmap? = mutex.withLock {
        cache.get(pageIndex)?.let { cached ->
            if (!cached.isRecycled) return@withLock cached
        }
        return@withLock try {
            renderer.openPage(pageIndex).use { page ->
                val maxWidth = 1280
                val scaleFactor = (maxWidth.toFloat() / page.width.coerceAtLeast(1)).coerceIn(1f, 2f)
                val targetW = (page.width * scaleFactor).toInt().coerceAtLeast(1)
                val targetH = (page.height * scaleFactor).toInt().coerceAtLeast(1)
                val bmp = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                bmp.eraseColor(android.graphics.Color.WHITE)
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                cache.put(pageIndex, bmp)
                bmp
            }
        } catch (_: Exception) {
            null
        }
    }

    fun close() {
        try {
            cache.evictAll()
        } catch (_: Exception) { }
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

    var isFullScreen by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }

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

    val book by produceState<LibraryBook?>(initialValue = null, bookId) {
        value = withContext(Dispatchers.IO) {
            LibraryBooksRepository.loadBooks(context).firstOrNull { it.id == bookId }
        }
    }

    var session by remember(bookId) { mutableStateOf<PagedPdfSession?>(null) }
    var epubFile by remember(bookId) { mutableStateOf<File?>(null) }
    var pageCount by remember(bookId) { mutableIntStateOf(0) }
    var initialPageIndex by remember(bookId) { mutableIntStateOf(0) }
    var currentPageIndex by remember(bookId) { mutableIntStateOf(0) }
    var deletedOffline by remember(bookId) { mutableStateOf(false) }
    var isLoading by remember(bookId) { mutableStateOf(true) }
    var errorMessage by remember(bookId) { mutableStateOf<String?>(null) }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
        val newScale = (scale * zoomChange).coerceIn(1f, 4f)
        scale = newScale
        if (newScale > 1f) {
            offset += panChange
        } else {
            offset = Offset.Zero
        }
    }

    LaunchedEffect(bookId, book) {
        val opened = withContext(Dispatchers.IO) {
            val file = LibraryBooksRepository.findLocalBookFile(context, bookId, book)
            if (file == null || !file.exists() || file.length() < 256L) {
                return@withContext Result.failure<Triple<PagedPdfSession?, File?, Int>>(
                    IllegalStateException("Book is not downloaded yet.")
                )
            }
            if (LibraryBooksRepository.isFileEpub(file, book)) {
                return@withContext Result.success(Triple(null, file, 0))
            }
            try {
                val savedPage = LibraryBooksRepository.getLastReadPage(context, bookId)
                val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                val renderer = PdfRenderer(pfd)
                Result.success(Triple(PagedPdfSession(pfd, renderer), null, savedPage))
            } catch (e: Exception) {
                Result.failure<Triple<PagedPdfSession?, File?, Int>>(e)
            }
        }
        opened.onSuccess { (pdfSession, detectedEpub, savedPage) ->
            if (detectedEpub != null) {
                session?.close()
                session = null
                epubFile = detectedEpub
                isLoading = false
            } else if (pdfSession != null) {
                val clampedSaved = savedPage.coerceIn(0, (pdfSession.pageCount - 1).coerceAtLeast(0))
                initialPageIndex = clampedSaved
                currentPageIndex = clampedSaved
                epubFile = null
                session = pdfSession
                pageCount = pdfSession.pageCount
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

            errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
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
                val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialPageIndex)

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

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = book?.title ?: "Book Reader",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isLoading) {
                                    "Opening..."
                                } else {
                                    "Page ${currentPageIndex + 1} / $pageCount · ${(scale * 100).toInt()}%"
                                },
                                fontSize = 11.5.sp,
                                color = MinimalTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = {
                                scale = (scale - 0.25f).coerceIn(1f, 4f)
                                if (scale <= 1f) offset = Offset.Zero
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
                            onClick = { scale = (scale + 0.25f).coerceIn(1f, 4f) },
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
                                if (scale > 1f || offset != Offset.Zero) {
                                    DropdownMenuItem(
                                        text = { Text("Reset Zoom") },
                                        leadingIcon = { Icon(Icons.Default.RestartAlt, contentDescription = null) },
                                        onClick = {
                                            scale = 1f
                                            offset = Offset.Zero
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
