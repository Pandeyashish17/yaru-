package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.EpubBookParser
import com.example.data.EpubChapter
import com.example.data.EpubSession
import com.example.data.LibraryBooksRepository
import com.example.data.StudyProgressStore
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.PdfShareUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.File

private const val EPUB_VIRTUAL_HOST = "epub.local"
private const val EPUB_VIRTUAL_ORIGIN = "https://$EPUB_VIRTUAL_HOST"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryEpubViewerContent(
    bookId: String,
    bookTitle: String,
    epubFile: File,
    isFullScreen: Boolean,
    onToggleFullScreen: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    bookUrl: String = ""
) {
    val context = LocalContext.current

    var session by remember(bookId, epubFile) { mutableStateOf<EpubSession?>(null) }
    var isLoading by remember(bookId, epubFile) { mutableStateOf(true) }
    var errorMessage by remember(bookId, epubFile) { mutableStateOf<String?>(null) }
    var currentChapterIndex by remember(bookId) { mutableIntStateOf(0) }
    var fontScalePercent by remember(bookId) {
        mutableIntStateOf(StudyProgressStore.getInt(context, "epub_font_$bookId", 100).coerceIn(75, 200))
    }
    var showTocSheet by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showShareMenu by remember { mutableStateOf(false) }
    var deletedOffline by remember(bookId) { mutableStateOf(false) }

    val bgColor = MaterialTheme.colorScheme.background
    val fgColor = MaterialTheme.colorScheme.onBackground
    val accentColor = MaterialTheme.colorScheme.primary
    val isDark = bgColor.luminance() < 0.5f

    LaunchedEffect(bookId, epubFile) {
        isLoading = true
        errorMessage = null
        val opened = withContext(Dispatchers.IO) {
            runCatching {
                val parsed = EpubBookParser.openSession(epubFile)
                val savedChapter = LibraryBooksRepository.getLastReadPage(context, bookId)
                parsed to savedChapter
            }
        }
        opened.onSuccess { (epubSession, savedChapter) ->
            session = epubSession
            val maxIdx = (epubSession.document.chapters.size - 1).coerceAtLeast(0)
            currentChapterIndex = savedChapter.coerceIn(0, maxIdx)
            isLoading = false
        }.onFailure { err ->
            errorMessage = err.localizedMessage ?: "Failed to open EPUB book."
            isLoading = false
        }
    }

    DisposableEffect(bookId, epubFile) {
        onDispose {
            session?.close()
            session = null
        }
    }

    LaunchedEffect(currentChapterIndex, session, deletedOffline) {
        val active = session ?: return@LaunchedEffect
        if (!deletedOffline && active.document.chapters.isNotEmpty()) {
            LibraryBooksRepository.saveLastReadPage(
                context,
                bookId,
                currentChapterIndex.coerceIn(0, active.document.chapters.lastIndex)
            )
        }
    }

    val chapters = session?.document?.chapters.orEmpty()
    val currentChapter = chapters.getOrNull(currentChapterIndex)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        AnimatedVisibility(
            visible = !isFullScreen,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it }
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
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
                                .testTag("library_epub_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bookTitle,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when {
                                    isLoading -> "Opening EPUB..."
                                    chapters.isNotEmpty() -> "Ch ${currentChapterIndex + 1} / ${chapters.size} · $fontScalePercent%"
                                    else -> "EPUB Reader"
                                },
                                fontSize = 11.5.sp,
                                color = MinimalTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (chapters.isNotEmpty()) {
                            IconButton(
                                onClick = { showTocSheet = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("library_epub_toc_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
                                    contentDescription = "Chapters",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                val nextScale = (fontScalePercent - 15).coerceIn(75, 200)
                                fontScalePercent = nextScale
                                StudyProgressStore.putInt(context, "epub_font_$bookId", nextScale)
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("library_epub_text_smaller_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.TextDecrease,
                                contentDescription = "Decrease text size",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                val nextScale = (fontScalePercent + 15).coerceIn(75, 200)
                                fontScalePercent = nextScale
                                StudyProgressStore.putInt(context, "epub_font_$bookId", nextScale)
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("library_epub_text_larger_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.TextIncrease,
                                contentDescription = "Increase text size",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Box {
                            IconButton(
                                onClick = { showShareMenu = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("library_epub_share_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share EPUB",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = showShareMenu,
                                onDismissRequest = { showShareMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Share EPUB File") },
                                    leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                    onClick = {
                                        showShareMenu = false
                                        PdfShareUtils.shareOfflineBookFile(
                                            context = context,
                                            title = bookTitle,
                                            url = bookUrl,
                                            file = epubFile,
                                            isEpub = true
                                        )
                                    }
                                )
                                if (bookUrl.isNotBlank()) {
                                    DropdownMenuItem(
                                        text = { Text("Share Direct Link") },
                                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                        onClick = {
                                            showShareMenu = false
                                            PdfShareUtils.shareBookLink(
                                                context = context,
                                                title = bookTitle,
                                                url = bookUrl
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
                                if (fontScalePercent != 100) {
                                    DropdownMenuItem(
                                        text = { Text("Reset text size") },
                                        leadingIcon = { Icon(Icons.Default.RestartAlt, contentDescription = null) },
                                        onClick = {
                                            fontScalePercent = 100
                                            StudyProgressStore.putInt(context, "epub_font_$bookId", 100)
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
                                        LibraryBooksRepository.deleteBookFile(context, bookId)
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

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(bgColor)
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
                            text = errorMessage ?: "Unable to read EPUB",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                session != null && currentChapter != null -> {
                    EpubChapterWebView(
                        bookId = bookId,
                        session = session!!,
                        chapter = currentChapter,
                        fontScalePercent = fontScalePercent,
                        bgHex = colorToCssHex(bgColor),
                        fgHex = colorToCssHex(fgColor),
                        accentHex = colorToCssHex(accentColor),
                        isDark = isDark,
                        onNavigateChapter = { targetIdx ->
                            currentChapterIndex = targetIdx.coerceIn(0, chapters.lastIndex)
                        },
                        onToggleFullScreen = onToggleFullScreen,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = !isFullScreen && !isLoading && chapters.isNotEmpty(),
            enter = fadeIn() + slideInVertically { it },
            exit = fadeOut() + slideOutVertically { it }
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = {
                                if (currentChapterIndex > 0) {
                                    currentChapterIndex -= 1
                                }
                            },
                            enabled = currentChapterIndex > 0,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("library_epub_prev_chapter_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.NavigateBefore,
                                contentDescription = "Previous chapter"
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showTocSheet = true }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentChapter?.title ?: "Chapter ${currentChapterIndex + 1}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = {
                                if (currentChapterIndex < chapters.lastIndex) {
                                    currentChapterIndex += 1
                                }
                            },
                            enabled = currentChapterIndex < chapters.lastIndex,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("library_epub_next_chapter_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                                contentDescription = "Next chapter"
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTocSheet && chapters.isNotEmpty()) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showTocSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp)
            ) {
                Text(
                    text = "Contents (${chapters.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
                HorizontalDivider(color = MinimalBorderSubtle)
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(chapters, key = { it.index }) { ch ->
                        val isCurrent = ch.index == currentChapterIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clickable {
                                    currentChapterIndex = ch.index
                                    showTocSheet = false
                                }
                                .background(
                                    if (isCurrent) {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${ch.index + 1}.",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isCurrent) MaterialTheme.colorScheme.primary else MinimalTextSecondary,
                                modifier = Modifier.width(36.dp)
                            )
                            Text(
                                text = ch.title,
                                fontSize = 14.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.5.dp)
                    }
                }
            }
        }
    }
}

private class EpubScrollSyncState(
    var chapterIndex: Int,
    var restored: Boolean = false
)

@SuppressLint("ClickableViewAccessibility", "SetJavaScriptEnabled")
@Composable
private fun EpubChapterWebView(
    bookId: String,
    session: EpubSession,
    chapter: EpubChapter,
    fontScalePercent: Int,
    bgHex: String,
    fgHex: String,
    accentHex: String,
    isDark: Boolean,
    onNavigateChapter: (Int) -> Unit,
    onToggleFullScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var lastLoadedKey by remember { mutableStateOf("") }
    val scrollSync = remember(bookId) { EpubScrollSyncState(chapterIndex = chapter.index) }

    val chapterHtml = remember(session, chapter.zipEntryPath, fontScalePercent, bgHex, fgHex, accentHex, isDark) {
        val rawBytes = session.readBytes(chapter.zipEntryPath)
        val rawHtml = rawBytes?.toString(Charsets.UTF_8).orEmpty()
        injectReaderStyling(
            rawHtml = rawHtml,
            fontScalePercent = fontScalePercent,
            bgHex = bgHex,
            fgHex = fgHex,
            accentHex = accentHex,
            isDark = isDark
        )
    }

    DisposableEffect(bookId, chapter.index) {
        onDispose {
            val wv = webViewRef
            if (wv != null && scrollSync.restored) {
                StudyProgressStore.saveScrollValue(
                    context,
                    "epub_scroll_${bookId}_${chapter.index}",
                    wv.scrollY.coerceAtLeast(0)
                )
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                destroy()
            }
            webViewRef = null
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(android.graphics.Color.parseColor(bgHex))
                settings.apply {
                    javaScriptEnabled = false
                    allowFileAccess = false
                    allowContentAccess = false
                    builtInZoomControls = true
                    displayZoomControls = false
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    defaultTextEncodingName = "UTF-8"
                }

                setOnScrollChangeListener { v, _, scrollY, _, _ ->
                    if (scrollSync.restored && v != null) {
                        StudyProgressStore.saveScrollValue(
                            ctx,
                            "epub_scroll_${bookId}_${scrollSync.chapterIndex}",
                            scrollY.coerceAtLeast(0)
                        )
                    }
                }

                val tapDetector = GestureDetector(
                    ctx,
                    object : GestureDetector.SimpleOnGestureListener() {
                        override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                            val hitType = hitTestResult.type
                            if (hitType != WebView.HitTestResult.SRC_ANCHOR_TYPE &&
                                hitType != WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE
                            ) {
                                onToggleFullScreen()
                            }
                            return false
                        }
                    }
                )
                setOnTouchListener { _, event ->
                    tapDetector.onTouchEvent(event)
                    false
                }

                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        val targetIdx = scrollSync.chapterIndex
                        val savedY = StudyProgressStore.getScrollValue(
                            ctx,
                            "epub_scroll_${bookId}_$targetIdx"
                        )
                        view?.post {
                            if (savedY > 0) {
                                view.scrollTo(0, savedY)
                            }
                            scrollSync.restored = true
                        }
                    }

                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): WebResourceResponse? {
                        val url = request?.url ?: return null
                        if (url.host != EPUB_VIRTUAL_HOST) {
                            return WebResourceResponse(
                                "text/plain",
                                "UTF-8",
                                ByteArrayInputStream(ByteArray(0))
                            )
                        }
                        val zipPath = url.path?.trimStart('/')?.takeIf { it.isNotBlank() } ?: return null
                        val bytes = session.readBytes(zipPath) ?: return null
                        val mime = session.mimeTypeFor(zipPath)
                        val encoding = if (mime.startsWith("text/") || mime.contains("xml") || mime.contains("svg")) {
                            "UTF-8"
                        } else {
                            null
                        }
                        return WebResourceResponse(mime, encoding, ByteArrayInputStream(bytes))
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val url = request?.url ?: return false
                        if (url.host == EPUB_VIRTUAL_HOST) {
                            val targetPath = EpubBookParser.decodeZipPath(url.path.orEmpty())
                            val targetChapter = session.document.chapters.firstOrNull {
                                it.zipEntryPath.equals(targetPath, ignoreCase = true)
                            }
                            if (targetChapter != null) {
                                onNavigateChapter(targetChapter.index)
                                return true
                            }
                            return false
                        }
                        val scheme = url.scheme?.lowercase().orEmpty()
                        if (scheme == "http" || scheme == "https") {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url.toString())))
                            }
                        }
                        return true
                    }
                }
                webViewRef = this
            }
        },
        update = { webView ->
            webView.setBackgroundColor(android.graphics.Color.parseColor(bgHex))
            val key = "${chapter.zipEntryPath}|$fontScalePercent|$bgHex|$fgHex"
            if (lastLoadedKey != key) {
                if (scrollSync.restored) {
                    StudyProgressStore.saveScrollValue(
                        context,
                        "epub_scroll_${bookId}_${scrollSync.chapterIndex}",
                        webView.scrollY.coerceAtLeast(0)
                    )
                }
                scrollSync.chapterIndex = chapter.index
                scrollSync.restored = false
                lastLoadedKey = key
                val baseUrl = "$EPUB_VIRTUAL_ORIGIN/${chapter.zipEntryPath}"
                webView.loadDataWithBaseURL(
                    baseUrl,
                    chapterHtml,
                    "text/html",
                    "UTF-8",
                    null
                )
            }
        }
    )
}

internal fun injectReaderStyling(
    rawHtml: String,
    fontScalePercent: Int,
    bgHex: String,
    fgHex: String,
    accentHex: String,
    isDark: Boolean
): String {
    val darkImageRule = if (isDark) {
        "img, svg { background-color: transparent; }"
    } else {
        ""
    }
    val headExtras = """
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=4.0" />
        <style id="yaru-epub-reader-style">
          html, body {
            max-width: 100% !important;
            overflow-x: hidden !important;
            margin: 0 !important;
            padding: 16px 18px 28px 18px !important;
            box-sizing: border-box !important;
            background-color: $bgHex !important;
            color: $fgHex !important;
            font-size: $fontScalePercent% !important;
            line-height: 1.65 !important;
            word-wrap: break-word !important;
          }
          body, p, div, span, li, td, th, dt, dd, h1, h2, h3, h4, h5, h6, blockquote {
            color: $fgHex !important;
          }
          a { color: $accentHex !important; }
          img, svg, image {
            max-width: 100% !important;
            height: auto !important;
          }
          svg {
            width: 100% !important;
            max-height: 85vh !important;
          }
          table {
            max-width: 100% !important;
            display: block !important;
            overflow-x: auto !important;
          }
          pre, code {
            white-space: pre-wrap !important;
            word-break: break-word !important;
          }
          $darkImageRule
        </style>
    """.trimIndent()

    val cleaned = rawHtml
        .replace(Regex("<\\?xml[^>]*\\?>", RegexOption.IGNORE_CASE), "")
        .trim()

    return when {
        cleaned.contains("</head>", ignoreCase = true) -> {
            cleaned.replaceFirst(Regex("</head>", RegexOption.IGNORE_CASE), "$headExtras</head>")
        }
        cleaned.contains("<body", ignoreCase = true) -> {
            cleaned.replaceFirst(Regex("(<body[^>]*>)", RegexOption.IGNORE_CASE), "<head>$headExtras</head>$1")
        }
        else -> {
            "<!DOCTYPE html><html><head><meta charset=\"utf-8\"/>$headExtras</head><body>$cleaned</body></html>"
        }
    }
}

private fun colorToCssHex(color: Color): String {
    val rgb = color.toArgb() and 0xFFFFFF
    return String.format("#%06X", rgb)
}
