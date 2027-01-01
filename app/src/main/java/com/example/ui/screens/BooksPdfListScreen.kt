package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.BookChapter
import com.example.ui.GrammarViewModel
import com.example.ui.components.ChapterAudioBottomSheet
import com.example.ui.components.GlobalSearchBarTrigger
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.StickyAudioPlayerBar
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.PdfShareUtils

@Composable
fun BooksPdfListScreen(
    viewModel: GrammarViewModel,
    onOpenPdf: (Int) -> Unit,
    onNavigateToSearch: () -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.ensureOfflineBooksStatusLoaded() }

    val context = LocalContext.current
    val chapters = viewModel.bookChapters
    val downloadedPdfs by viewModel.downloadedPdfs.collectAsStateWithLifecycle()
    val isOfflineBooksStatusLoaded by viewModel.isOfflineBooksStatusLoaded.collectAsStateWithLifecycle()
    val isDownloadingAll by viewModel.isDownloadingAllPdfs.collectAsStateWithLifecycle()
    val downloadProgress by viewModel.downloadAllProgress.collectAsStateWithLifecycle()
    val statusMsg by viewModel.downloadStatusMessage.collectAsStateWithLifecycle()

    val totalAudioCount = remember { viewModel.allAudioTracks.size }
    val downloadedAudioTracks by viewModel.downloadedAudioTracks.collectAsStateWithLifecycle()
    val downloadingAudioTracks by viewModel.downloadingAudioTracks.collectAsStateWithLifecycle()
    val isDownloadingAllAudio by viewModel.isDownloadingAllAudio.collectAsStateWithLifecycle()
    val audioDownloadProgress by viewModel.audioDownloadProgress.collectAsStateWithLifecycle()
    val audioDownloadStatus by viewModel.audioDownloadStatus.collectAsStateWithLifecycle()
    val audioPlayerState by viewModel.audioPlayerState.collectAsStateWithLifecycle()

    var showPromptDialog by remember { mutableStateOf(true) }
    var downloadingChapterId by remember { mutableStateOf<Int?>(null) }
    var selectedAudioChapterNumber by remember { mutableStateOf<Int?>(null) }
    var chapterOptionsTarget by remember { mutableStateOf<BookChapter?>(null) }

    val listState = rememberPersistentLazyListState(
        key = "books_pdf_list",
        isReady = chapters.isNotEmpty(),
        itemCount = chapters.size + 1
    )

    val ext = LocalExtendedColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // Top Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("books_back_btn")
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
                            text = "교재 PDF",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (downloadedPdfs.isNotEmpty() || downloadedAudioTracks.isNotEmpty()) {
                                "${downloadedPdfs.size} PDFs · ${downloadedAudioTracks.size} Audio offline"
                            } else {
                                "60 chapters · PDF & Audio"
                            },
                            fontSize = 12.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = {
                            viewModel.refreshDownloadedPdfs()
                            viewModel.refreshDownloadedAudio()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            com.example.ui.theme.ThemeAccentDivider(
                height = 1.5.dp,
                fallbackColor = MinimalBorderSubtle
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                GlobalSearchBarTrigger(
                    onClick = onNavigateToSearch,
                    placeholder = "Deep search inside downloaded PDFs & chapters...",
                    testTag = "books_pdf_search_trigger"
                )
            }
            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

            val showPdfBulkRow = downloadedPdfs.size < 60 || isDownloadingAll
            val showAudioBulkRow = downloadedAudioTracks.size < totalAudioCount || isDownloadingAllAudio

            // Action Header Panel: Download All PDFs & Save All Audio
            if (showPdfBulkRow || showAudioBulkRow) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (showPdfBulkRow) {
                            Column {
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

                                    Spacer(modifier = Modifier.width(10.dp))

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
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("download_all_pdfs_btn")
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (isDownloadingAll) Icons.Default.Refresh else Icons.Default.FileDownload,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isDownloadingAll) "Downloading..." else "Download All",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                if (isDownloadingAll) {
                                    Spacer(modifier = Modifier.height(8.dp))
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

                        if (showPdfBulkRow && showAudioBulkRow) {
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }

                        if (showAudioBulkRow) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Book Audio Tracks",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = when {
                                                isDownloadingAllAudio -> audioDownloadStatus
                                                downloadedAudioTracks.isNotEmpty() -> "${downloadedAudioTracks.size} tracks saved offline"
                                                else -> "Save audio for offline listening"
                                            },
                                            fontSize = 12.sp,
                                            color = MinimalTextSecondary
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Button(
                                        onClick = {
                                            if (!isDownloadingAllAudio) {
                                                viewModel.downloadAllBookAudio()
                                            }
                                        },
                                        enabled = !isDownloadingAllAudio,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.secondary
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("download_all_audio_btn")
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (isDownloadingAllAudio) Icons.Default.Refresh else Icons.Default.LibraryMusic,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isDownloadingAllAudio) "Saving..." else "Save All Audio",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                if (isDownloadingAllAudio) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { audioDownloadProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = MaterialTheme.colorScheme.secondary,
                                        trackColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${(audioDownloadProgress * 100).toInt()}% • $audioDownloadStatus",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
            }

            // All 60 Chapter PDFs & Audio Drawer Triggers
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(
                        top = 10.dp,
                        bottom = if (audioPlayerState.currentTrack != null) 172.dp else 18.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = chapters,
                        key = { it.chapterNumber },
                        contentType = { "pdf_chapter" }
                    ) { ch ->
                        val isDownloaded = downloadedPdfs.contains(ch.chapterNumber)
                        val isDownloadingThis = downloadingChapterId == ch.chapterNumber

                        PdfChapterCard(
                            chapter = ch,
                            isDownloaded = isDownloaded,
                            isDownloading = isDownloadingThis,
                            onOpen = {
                                if (!isDownloadingThis) {
                                    chapterOptionsTarget = ch
                                }
                            },
                            onDownload = {
                                downloadingChapterId = ch.chapterNumber
                                viewModel.downloadSinglePdf(ch.chapterNumber) { success ->
                                    downloadingChapterId = null
                                    if (success) {
                                        Toast.makeText(
                                            context,
                                            "Chapter ${ch.chapterNumber} downloaded!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                } else {
                                    Toast.makeText(context, "Download failed.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier
                            .depthScrollEffect(listState, ch.chapterNumber)
                            .subtleScrollSpring(key = "pdf_ch_${ch.chapterNumber}")
                    )
                }
            }
            }
        }

        // Sticky Bottom Audio Player
        val reduceMotion = LocalReduceMotion.current
        AnimatedVisibility(
            visible = audioPlayerState.currentTrack != null,
            enter = if (reduceMotion) fadeIn(androidx.compose.animation.core.snap()) else fadeIn() + slideInVertically(animationSpec = com.example.ui.components.AppSprings.sheetOffset) { it },
            exit = if (reduceMotion) fadeOut(androidx.compose.animation.core.snap()) else fadeOut() + slideOutVertically { it },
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
                    selectedAudioChapterNumber = audioPlayerState.currentTrack?.chapterNumber ?: 1
                },
                onDismiss = { viewModel.dismissAudioPlayer() }
            )
        }
    }

    // Chapter Audio Links Bottom Sheet Drawer
    selectedAudioChapterNumber?.let { chNum ->
        val chapterObj = chapters.firstOrNull { it.chapterNumber == chNum }
        val tracks = viewModel.getAudioTracksForChapter(chNum)
        ChapterAudioBottomSheet(
            chapterNumber = chNum,
            chapterTitle = chapterObj?.koreanTitle ?: "",
            tracks = tracks,
            downloadedTrackNumbers = downloadedAudioTracks,
            downloadingTrackNumbers = downloadingAudioTracks,
            playerState = audioPlayerState,
            onPlayTrack = { track ->
                viewModel.playBookAudioTrack(track)
                selectedAudioChapterNumber = null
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
                viewModel.downloadChapterAudio(chNum) { saved, total ->
                    Toast.makeText(
                        context,
                        "Saved $saved / $total tracks for Chapter $chNum",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onDismiss = { selectedAudioChapterNumber = null }
        )
    }

    // Two-Option Chapter Open Dialog: Open in App or Open in Google Drive
    chapterOptionsTarget?.let { targetChapter ->
        val isDownloaded = downloadedPdfs.contains(targetChapter.chapterNumber)
        AlertDialog(
            onDismissRequest = { chapterOptionsTarget = null },
            title = {
                Text(
                    text = "Chapter ${targetChapter.chapterNumber} ${targetChapter.koreanTitle}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isDownloaded) {
                        "Choose how to open this chapter:"
                    } else {
                        "Open in app (downloads PDF first to view PDF & chapter audio) or open online in Google Drive."
                    },
                    fontSize = 13.sp,
                    color = MinimalTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        chapterOptionsTarget = null
                        if (isDownloaded) {
                            onOpenPdf(targetChapter.chapterNumber)
                        } else {
                            downloadingChapterId = targetChapter.chapterNumber
                            Toast.makeText(
                                context,
                                "Downloading Chapter ${targetChapter.chapterNumber} PDF...",
                                Toast.LENGTH_SHORT
                            ).show()
                            viewModel.downloadSinglePdf(targetChapter.chapterNumber) { success ->
                                downloadingChapterId = null
                                if (success) {
                                    onOpenPdf(targetChapter.chapterNumber)
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Failed to download PDF. Please check connection.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier.testTag("open_chapter_in_app_btn")
                ) {
                    Text("Open in App")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        chapterOptionsTarget = null
                        PdfShareUtils.openInGoogleDrive(
                            context = context,
                            chapterNumber = targetChapter.chapterNumber,
                            chapterTitle = targetChapter.koreanTitle
                        )
                    },
                    modifier = Modifier.testTag("open_chapter_in_drive_btn")
                ) {
                    Text("Open in Google Drive")
                }
            }
        )
    }

    // Prompt Dialog on First Enter if no PDFs downloaded (after lazy disk scan finishes)
    if (isOfflineBooksStatusLoaded && showPromptDialog && downloadedPdfs.isEmpty()) {
        AlertDialog(
            onDismissRequest = { showPromptDialog = false },
            title = {
                Text(text = "Download Book PDFs?")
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
    onDownload: () -> Unit,
    modifier: Modifier = Modifier
) {
        val extColors = LocalExtendedColors.current
        val haptics = rememberAppHaptics()
        val interaction = remember { MutableInteractionSource() }
        val colorIdx = (chapter.chapterNumber - 1).coerceAtLeast(0)
        Card(
            modifier = modifier
                .fillMaxWidth()
                .pressScale(interaction, pressedScale = 0.945f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(
                    interactionSource = interaction,
                    indication = androidx.compose.foundation.LocalIndication.current
                ) {
                    haptics.tap()
                    onOpen()
                }
                .testTag("pdf_chapter_card_${chapter.chapterNumber}"),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = extColors.cardSurfaceFor(colorIdx, MaterialTheme.colorScheme.surface)
            ),
            border = BorderStroke(
                if (extColors.isMulticolor) 1.2.dp else 1.dp,
                if (isDownloaded) {
                    extColors.downloadedGreen.copy(alpha = 0.55f)
                } else {
                    extColors.cardBorderFor(colorIdx, MinimalBorderSubtle)
                }
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    isDownloaded -> extColors.downloadedGreenBg
                                    extColors.isMulticolor -> extColors.circleBgFor(colorIdx, MaterialTheme.colorScheme.surfaceVariant)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            tint = when {
                                isDownloaded -> extColors.downloadedGreen
                                extColors.isMulticolor -> extColors.circleTextFor(colorIdx, MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Chapter ${chapter.chapterNumber} ${chapter.koreanTitle}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = extColors.cardContentFor(colorIdx, MaterialTheme.colorScheme.onSurface),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = chapter.nepaliTitle,
                        fontSize = 12.sp,
                        color = extColors.cardSecondaryContentFor(colorIdx, MinimalTextSecondary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            when {
                isDownloading -> {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                isDownloaded -> {
                    IconButton(
                        onClick = onOpen,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("downloaded_chapter_icon_${chapter.chapterNumber}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Downloaded",
                            tint = extColors.downloadedGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                else -> {
                    IconButton(
                        onClick = onDownload,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("download_chapter_btn_${chapter.chapterNumber}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download Chapter ${chapter.chapterNumber}",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}
