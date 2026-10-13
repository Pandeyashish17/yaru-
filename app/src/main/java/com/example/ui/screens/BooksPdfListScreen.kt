package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.util.PdfShareUtils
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.BookChapter
import com.example.ui.GrammarViewModel
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Bar (Clean, instant, no laggy search overhead)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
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
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        // Action Header Card: Download All / Progress (shown if not all downloaded or downloading)
        if (downloadedPdfs.size < 60 || isDownloadingAll) {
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
            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
        }

        // Fast & Direct: All 60 Chapter PDFs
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
                    },
                    onShare = {
                        PdfShareUtils.sharePdf(
                            context = context,
                            chapterNumber = ch.chapterNumber,
                            chapterTitle = ch.koreanTitle
                        )
                    },
                    onOpenInDrive = {
                        PdfShareUtils.openInGoogleDrive(
                            context = context,
                            chapterNumber = ch.chapterNumber,
                            chapterTitle = ch.koreanTitle
                        )
                    }
                )
            }
        }
    }

    // Prompt Dialog on First Enter if no PDFs downloaded
    if (showPromptDialog && downloadedPdfs.isEmpty()) {
        AlertDialog(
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
    onDownload: () -> Unit,
    onShare: () -> Unit,
    onOpenInDrive: () -> Unit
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

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isDownloading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.5.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else if (isDownloaded) {
                    // Share Icon button
                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Chapter PDF",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Open in Drive Icon button
                    IconButton(
                        onClick = onOpenInDrive,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_cloud_drive),
                            contentDescription = "Open in Drive",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Button(
                        onClick = onOpen,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(text = "Read", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    // Open in Drive (Online fallback)
                    IconButton(
                        onClick = onOpenInDrive,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_cloud_drive),
                            contentDescription = "Open online in Drive",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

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
}
