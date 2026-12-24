package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.BookMeaningsDataLoader
import com.example.data.HomeWorkspaceStore
import com.example.data.LibraryBooksRepository
import com.example.data.StudyProgressStore
import com.example.ui.GrammarViewModel
import com.example.ui.components.ChapterAudioBottomSheet
import com.example.ui.components.PdfGoToPageDialog
import com.example.ui.components.StickyAudioPlayerBar
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.PdfBitmapCache
import com.example.util.PdfShareUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext

@Composable
fun PdfViewerScreen(
    chapterNumber: Int,
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    initialTargetPageOneBased: Int = -1,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val coroutineScope = rememberCoroutineScope()

    var isFullScreen by remember { mutableStateOf(false) }
    var showAudioDrawer by remember { mutableStateOf(false) }
    var drawerChapterNumber by remember(chapterNumber) { mutableIntStateOf(chapterNumber) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showGoToPageDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (isFullScreen) {
            isFullScreen = false
        } else {
            onBackClick()
        }
    }

    // Hide system bars cleanly in full-screen reading mode and always restore on exit
    DisposableEffect(isFullScreen, view) {
        val window = context.findActivity()?.window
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

    // Stop book audio automatically when exiting the PDF viewer (keep playing on screen rotation)
    DisposableEffect(Unit) {
        onDispose {
            val isRotating = context.findActivity()?.isChangingConfigurations == true
            if (!isRotating) {
                viewModel.dismissAudioPlayer()
            }
        }
    }

    val chapter = remember(chapterNumber) {
        viewModel.bookChapters.firstOrNull { it.chapterNumber == chapterNumber }
    }
    val chapterAudioTracks = remember(chapterNumber) {
        viewModel.getAudioTracksForChapter(chapterNumber)
    }

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensureOfflineBooksStatusLoaded() }

    val downloadedAudioTracks by viewModel.downloadedAudioTracks.collectAsStateWithLifecycle()
    val downloadingAudioTracks by viewModel.downloadingAudioTracks.collectAsStateWithLifecycle()
    val audioPlayerState by viewModel.audioPlayerState.collectAsStateWithLifecycle()

    val progressKey = "textbook_ch_$chapterNumber"
    var pageCount by remember(chapterNumber) { mutableIntStateOf(0) }
    var initialPageIndex by remember(chapterNumber) { mutableIntStateOf(0) }
    var currentPageIndex by remember(chapterNumber) { mutableIntStateOf(0) }
    var pdfHandle by remember(chapterNumber) { mutableStateOf<Pair<ParcelFileDescriptor, PdfRenderer>?>(null) }
    val renderMutex = remember(chapterNumber) { Mutex() }
    var isLoading by remember(chapterNumber) { mutableStateOf(true) }
    var isPdfMissing by remember(chapterNumber) { mutableStateOf(false) }
    var showDownloadPrompt by remember(chapterNumber) { mutableStateOf(false) }
    var isDownloadingPdf by remember(chapterNumber) { mutableStateOf(false) }
    var downloadFailed by remember(chapterNumber) { mutableStateOf(false) }
    var reloadNonce by remember(chapterNumber) { mutableIntStateOf(0) }
    var errorMessage by remember(chapterNumber) { mutableStateOf<String?>(null) }

    val startPdfDownload: () -> Unit = {
        if (!isDownloadingPdf) {
            isDownloadingPdf = true
            downloadFailed = false
            showDownloadPrompt = true
            viewModel.downloadSinglePdf(chapterNumber) { success ->
                isDownloadingPdf = false
                if (success) {
                    showDownloadPrompt = false
                    isPdfMissing = false
                    isLoading = true
                    reloadNonce += 1
                } else {
                    downloadFailed = true
                }
            }
        }
    }

    // Pinch-to-zoom & pan gestures state
    var scale by remember(chapterNumber) {
        mutableFloatStateOf(StudyProgressStore.getFloat(context, "tb_pdf_scale_$chapterNumber", 1f).coerceIn(1f, 4f))
    }
    var offset by remember(chapterNumber) {
        mutableStateOf(
            Offset(
                x = StudyProgressStore.getFloat(context, "tb_pdf_ox_$chapterNumber", 0f),
                y = StudyProgressStore.getFloat(context, "tb_pdf_oy_$chapterNumber", 0f)
            )
        )
    }

    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
        val newScale = (scale * zoomChange).coerceIn(1f, 4f)
        scale = newScale
        offset = if (newScale > 1f) offset + panChange else Offset.Zero
        StudyProgressStore.putFloat(context, "tb_pdf_scale_$chapterNumber", scale)
        StudyProgressStore.putFloat(context, "tb_pdf_ox_$chapterNumber", offset.x)
        StudyProgressStore.putFloat(context, "tb_pdf_oy_$chapterNumber", offset.y)
    }

    LaunchedEffect(chapterNumber, initialTargetPageOneBased, reloadNonce) {
        isLoading = true
        errorMessage = null
        isPdfMissing = false
        withContext(Dispatchers.IO) {
            val file = BookMeaningsDataLoader.getLocalPdfFile(context, chapterNumber)
            if (!file.exists() || file.length() < 100) {
                isPdfMissing = true
                showDownloadPrompt = true
                isLoading = false
                return@withContext
            }

            try {
                val savedPage = LibraryBooksRepository.getLastReadPage(context, progressKey)
                val fileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                val pdfRenderer = PdfRenderer(fileDescriptor)
                val count = pdfRenderer.pageCount
                pageCount = count

                val targetIndex = if (initialTargetPageOneBased > 0) {
                    (initialTargetPageOneBased - 1).coerceIn(0, (count - 1).coerceAtLeast(0))
                } else {
                    val clampedSaved = savedPage.coerceIn(0, (count - 1).coerceAtLeast(0))
                    val existingScroll = StudyProgressStore.getScrollPosition(context, "tb_pdf_scroll_$chapterNumber")
                    if (existingScroll == (0 to 0) && clampedSaved > 0) {
                        StudyProgressStore.saveScrollPosition(context, "tb_pdf_scroll_$chapterNumber", clampedSaved, 0)
                    }
                    clampedSaved
                }
                if (initialTargetPageOneBased > 0) {
                    StudyProgressStore.saveScrollPosition(context, "tb_pdf_scroll_$chapterNumber", targetIndex, 0)
                }
                HomeWorkspaceStore.recordActivity(
                    context = context,
                    id = "pdf_ch_$chapterNumber",
                    title = chapter?.let { "Ch. ${it.chapterNumber} · ${it.koreanTitle}" } ?: "Chapter $chapterNumber",
                    subtitle = "Page ${targetIndex + 1}",
                    routeKey = "pdf:$chapterNumber:${targetIndex + 1}"
                )
                initialPageIndex = targetIndex
                currentPageIndex = targetIndex
                pdfHandle = fileDescriptor to pdfRenderer
                isPdfMissing = false
                showDownloadPrompt = false
                isLoading = false
            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage = "Error reading PDF: ${e.localizedMessage}"
                isLoading = false
            }
        }
    }

    DisposableEffect(pdfHandle) {
        val currentHandle = pdfHandle
        onDispose {
            try {
                currentHandle?.second?.close()
            } catch (_: Exception) {
            }
            try {
                currentHandle?.first?.close()
            } catch (_: Exception) {
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Main PDF Reading Canvas (tap anywhere to toggle distraction-free full-screen)
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { isFullScreen = !isFullScreen })
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.padding(8.dp))
                        Text(
                            text = "Rendering PDF pages in high quality...",
                            fontSize = 13.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }
            }

            isPdfMissing -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (isDownloadingPdf) {
                                stringResource(R.string.pdf_download_dialog_downloading, chapterNumber)
                            } else {
                                stringResource(R.string.pdf_status_not_downloaded)
                            },
                            fontSize = 15.sp,
                            color = MinimalTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        if (isDownloadingPdf) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        } else {
                            Button(
                                onClick = startPdfDownload,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("pdf_missing_download_btn")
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
                        .padding(16.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { isFullScreen = !isFullScreen })
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage ?: "Unknown error",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            else -> {
                val listState = rememberPersistentLazyListState(
                    key = "tb_pdf_scroll_$chapterNumber",
                    isReady = !isLoading && pageCount > 0,
                    itemCount = pageCount
                )

                LaunchedEffect(chapterNumber, initialTargetPageOneBased, pageCount) {
                    if (initialTargetPageOneBased > 0 && pageCount > 0) {
                        val targetIndex = (initialTargetPageOneBased - 1).coerceIn(0, pageCount - 1)
                        currentPageIndex = targetIndex
                        listState.scrollToItem(targetIndex)
                    }
                }

                LaunchedEffect(listState, pageCount, progressKey) {
                    if (pageCount <= 0) return@LaunchedEffect
                    snapshotFlow { computeTextbookVisiblePage(listState) }
                        .distinctUntilChanged()
                        .collect { visiblePage ->
                            val clamped = visiblePage.coerceIn(0, pageCount - 1)
                            currentPageIndex = clamped
                            LibraryBooksRepository.saveLastReadPage(context, progressKey, clamped)
                        }
                }

                DisposableEffect(progressKey, listState, pageCount) {
                    onDispose {
                        if (pageCount > 0) {
                            val finalPage = computeTextbookVisiblePage(listState).coerceIn(0, pageCount - 1)
                            LibraryBooksRepository.saveLastReadPage(context, progressKey, finalPage)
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
                    val activeRenderer = pdfHandle?.second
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
                            PaddingValues(
                                start = 8.dp,
                                end = 8.dp,
                                top = 96.dp,
                                bottom = if (audioPlayerState.currentTrack != null) 180.dp else 20.dp
                            )
                        },
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(pageCount, key = { "tb_pdf_page_${chapterNumber}_$it" }) { pageIndex ->
                            val cacheKey = "tb_${chapterNumber}_p$pageIndex"
                            val cachedBitmap = remember(cacheKey) { PdfBitmapCache.get(cacheKey) }
                            var pageBitmap by remember(cacheKey) { mutableStateOf(cachedBitmap) }
                            LaunchedEffect(cacheKey, activeRenderer) {
                                if (pageBitmap == null && activeRenderer != null) {
                                    pageBitmap = withContext(Dispatchers.IO) {
                                        PdfBitmapCache.renderPageCached(
                                            cacheKey = cacheKey,
                                            renderer = activeRenderer,
                                            mutex = renderMutex,
                                            pageIndex = pageIndex,
                                            maxWidthPx = 1440
                                        )
                                    }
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
                                                .heightIn(min = 420.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(24.dp),
                                                strokeWidth = 2.dp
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
                            LibraryBooksRepository.saveLastReadPage(context, progressKey, clamped)
                            StudyProgressStore.saveScrollPosition(context, "tb_pdf_scroll_$chapterNumber", clamped, 0)
                            coroutineScope.launch {
                                listState.scrollToItem(clamped)
                            }
                        },
                        onDismiss = { showGoToPageDialog = false }
                    )
                }
            }
        }

        // Top Overlay Bar (hidden in Full-Screen mode)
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
                            .padding(start = 6.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("pdf_viewer_back_btn")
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
                                .testTag("pdf_viewer_page_jump_btn")
                        ) {
                            Text(
                                text = "Ch $chapterNumber ${chapter?.koreanTitle ?: ""}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when {
                                    isDownloadingPdf -> stringResource(R.string.pdf_download_downloading_btn)
                                    isPdfMissing -> stringResource(R.string.pdf_status_not_downloaded)
                                    isLoading || pageCount <= 0 -> "Loading pages..."
                                    else -> "Page ${currentPageIndex + 1} / $pageCount • ${(scale * 100).toInt()}% ▾"
                                },
                                fontSize = 11.sp,
                                color = if (!isLoading && !isPdfMissing && pageCount > 0) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MinimalTextSecondary
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Chapter Audio Button
                        if (chapterAudioTracks.isNotEmpty()) {
                            FilledTonalButton(
                                onClick = {
                                    drawerChapterNumber = chapterNumber
                                    showAudioDrawer = true
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("pdf_audio_drawer_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Headphones,
                                    contentDescription = "Open Chapter Audio",
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Audio",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                scale = (scale - 0.25f).coerceIn(1f, 4f)
                                if (scale <= 1f) offset = Offset.Zero
                                StudyProgressStore.putFloat(context, "tb_pdf_scale_$chapterNumber", scale)
                                StudyProgressStore.putFloat(context, "tb_pdf_ox_$chapterNumber", offset.x)
                                StudyProgressStore.putFloat(context, "tb_pdf_oy_$chapterNumber", offset.y)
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
                                StudyProgressStore.putFloat(context, "tb_pdf_scale_$chapterNumber", scale)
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
                                onClick = { showMoreMenu = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("pdf_viewer_more_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More PDF options",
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
                                        leadingIcon = {
                                            Icon(Icons.Default.RestartAlt, contentDescription = null)
                                        },
                                        onClick = {
                                            scale = 1f
                                            offset = Offset.Zero
                                            StudyProgressStore.putFloat(context, "tb_pdf_scale_$chapterNumber", 1f)
                                            StudyProgressStore.putFloat(context, "tb_pdf_ox_$chapterNumber", 0f)
                                            StudyProgressStore.putFloat(context, "tb_pdf_oy_$chapterNumber", 0f)
                                            showMoreMenu = false
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Share PDF File") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Share, contentDescription = null)
                                    },
                                    onClick = {
                                        showMoreMenu = false
                                        PdfShareUtils.sharePdf(
                                            context = context,
                                            chapterNumber = chapterNumber,
                                            chapterTitle = chapter?.koreanTitle ?: "Chapter $chapterNumber"
                                        )
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Share PDF Link") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Share, contentDescription = null)
                                    },
                                    onClick = {
                                        showMoreMenu = false
                                        PdfShareUtils.shareChapterPdfLink(
                                            context = context,
                                            chapterNumber = chapterNumber,
                                            chapterTitle = chapter?.koreanTitle ?: "Chapter $chapterNumber"
                                        )
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Open in Google Drive") },
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_cloud_drive),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    },
                                    onClick = {
                                        showMoreMenu = false
                                        PdfShareUtils.openInGoogleDrive(
                                            context = context,
                                            chapterNumber = chapterNumber,
                                            chapterTitle = chapter?.koreanTitle ?: "Chapter $chapterNumber"
                                        )
                                    }
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                }
            }
        }

        // Sticky Bottom Audio Player (hidden in Full-Screen mode)
        AnimatedVisibility(
            visible = !isFullScreen && audioPlayerState.currentTrack != null,
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            StickyAudioPlayerBar(
                playerState = audioPlayerState,
                onTogglePlayPause = { viewModel.toggleAudioPlayPause() },
                onPrevious = { viewModel.playPreviousAudioTrack() },
                onNext = { viewModel.playNextAudioTrack() },
                onSeekTo = { viewModel.seekAudioTo(it) },
                onSkipBy = { viewModel.skipAudioBy(it) },
                onCycleSpeed = { viewModel.cycleAudioSpeed() },
                onOpenTrackList = {
                    drawerChapterNumber = audioPlayerState.currentTrack?.chapterNumber ?: chapterNumber
                    showAudioDrawer = true
                },
                onDismiss = { viewModel.dismissAudioPlayer() }
            )
        }
    }

    // Chapter Audio Links Drawer (ModalBottomSheet)
    if (showAudioDrawer) {
        val drawerChapter = viewModel.bookChapters.firstOrNull { it.chapterNumber == drawerChapterNumber }
        val drawerTracks = viewModel.getAudioTracksForChapter(drawerChapterNumber)
        ChapterAudioBottomSheet(
            chapterNumber = drawerChapterNumber,
            chapterTitle = drawerChapter?.koreanTitle ?: "",
            tracks = drawerTracks,
            downloadedTrackNumbers = downloadedAudioTracks,
            downloadingTrackNumbers = downloadingAudioTracks,
            playerState = audioPlayerState,
            onPlayTrack = { track ->
                viewModel.playBookAudioTrack(track)
                showAudioDrawer = false
            },
            onDownloadTrack = { track ->
                viewModel.downloadSingleAudioTrack(track) { ok ->
                    Toast.makeText(
                        context,
                        if (ok) "${track.title} downloaded offline!" else "Failed to download ${track.title}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onDeleteTrack = { track -> viewModel.deleteAudioTrack(track) },
            onDownloadAllChapter = {
                viewModel.downloadChapterAudio(drawerChapterNumber) { saved, total ->
                    Toast.makeText(
                        context,
                        "Saved $saved / $total tracks for Chapter $drawerChapterNumber",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onDismiss = { showAudioDrawer = false }
        )
    }

    if (showDownloadPrompt && isPdfMissing) {
        AlertDialog(
            onDismissRequest = {
                if (!isDownloadingPdf) {
                    showDownloadPrompt = false
                    onBackClick()
                }
            },
            title = {
                Text(
                    text = stringResource(R.string.pdf_download_dialog_title, chapterNumber),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val bodyText = when {
                        isDownloadingPdf -> stringResource(R.string.pdf_download_dialog_downloading, chapterNumber)
                        downloadFailed -> stringResource(R.string.pdf_download_dialog_failed)
                        initialTargetPageOneBased > 0 -> stringResource(
                            R.string.pdf_download_dialog_message_page,
                            initialTargetPageOneBased
                        )
                        else -> stringResource(R.string.pdf_download_dialog_message_chapter)
                    }
                    Text(
                        text = bodyText,
                        fontSize = 14.sp,
                        color = if (downloadFailed) MaterialTheme.colorScheme.error else MinimalTextSecondary
                    )
                    if (isDownloadingPdf) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = startPdfDownload,
                    enabled = !isDownloadingPdf,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("pdf_download_confirm_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isDownloadingPdf -> stringResource(R.string.pdf_download_downloading_btn)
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
                        .testTag("pdf_download_cancel_btn")
                ) {
                    Text(text = stringResource(R.string.pdf_download_cancel))
                }
            }
        )
    }
}

private fun computeTextbookVisiblePage(listState: LazyListState): Int {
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

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
