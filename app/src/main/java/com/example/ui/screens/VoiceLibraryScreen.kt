package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.KoreanVoiceProfile
import com.example.model.VoiceDownloadState
import com.example.model.VoiceDownloadStatus
import com.example.model.VoiceGender
import com.example.model.VoiceLibraryUiState
import com.example.model.VoiceQualityMode
import com.example.ui.GrammarViewModel
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.KoreanTextNormalizer
import kotlin.math.abs

private enum class VoiceFilterTab(val label: String) {
    ALL("All"),
    FEMALE("Female"),
    MALE("Male"),
    DOWNLOADED("Offline")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceLibraryScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    LaunchedEffect(Unit) {
        viewModel.refreshVoiceLibrary()
    }

    val state by viewModel.voiceLibraryState.collectAsStateWithLifecycle()
    var selectedFilter by rememberSaveable { mutableStateOf(VoiceFilterTab.ALL) }
    var voicePendingDelete by remember { mutableStateOf<KoreanVoiceProfile?>(null) }
    var showDeleteAllDialog by remember { mutableStateOf(false) }

    val filteredVoices = remember(state.voices, state.downloadedVoiceIds, selectedFilter) {
        when (selectedFilter) {
            VoiceFilterTab.ALL -> state.voices
            VoiceFilterTab.FEMALE -> state.voices.filter { it.gender == VoiceGender.FEMALE }
            VoiceFilterTab.MALE -> state.voices.filter { it.gender == VoiceGender.MALE }
            VoiceFilterTab.DOWNLOADED -> state.voices.filter { state.downloadedVoiceIds.contains(it.id) }
        }
    }

    val activeDownloadState = remember(state.activeDownloadVoiceId, state.downloadStates) {
        state.activeDownloadVoiceId?.let { state.downloadStates[it] }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Minimalist Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("voice_library_back_button")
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
                            text = stringResource(R.string.voice_library_title),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.voice_library_subtitle),
                            fontSize = 12.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }

                if (state.isSpeaking) {
                    IconButton(
                        onClick = { viewModel.stopVoicePlayback() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("voice_stop_playback_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = "Stop playback",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Status / Error Feedback Banner
                if (!state.errorMessage.isNullOrBlank() || !state.statusMessage.isNullOrBlank()) {
                    item(key = "voice_feedback_banner") {
                        val isError = !state.errorMessage.isNullOrBlank()
                        val msg = state.errorMessage ?: state.statusMessage.orEmpty()
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isError) {
                                MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isError) MaterialTheme.colorScheme.error.copy(alpha = 0.45f) else MinimalBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("voice_feedback_banner")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = msg,
                                    fontSize = 12.5.sp,
                                    color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { viewModel.clearVoiceMessages() },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Dismiss message",
                                        tint = MinimalTextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Active Offline Voice & Speed / Quality Controls Card
                item(key = "active_voice_card") {
                    ActiveVoiceHeaderCard(
                        state = state,
                        onTestActiveVoice = {
                            state.activeVoice?.let { viewModel.previewVoice(it) }
                        },
                        onSelectSpeed = { viewModel.setVoiceSpeed(it) },
                        onSelectQuality = { viewModel.setVoiceQualityMode(it) }
                    )
                }

                // Live Download Progress Card (only while a download is active)
                if (activeDownloadState != null &&
                    activeDownloadState.status == VoiceDownloadStatus.DOWNLOADING
                ) {
                    item(key = "active_download_progress") {
                        val downloadingVoice = state.voices.firstOrNull { it.id == activeDownloadState.voiceId }
                        VoiceDownloadProgressCard(
                            voiceName = downloadingVoice?.displayName ?: "Korean Voice",
                            downloadState = activeDownloadState,
                            onCancel = { viewModel.cancelVoiceDownload() }
                        )
                    }
                }

                // Gender & Offline Filter Pills
                item(key = "voice_filters") {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val femaleCount = state.voices.count { it.gender == VoiceGender.FEMALE }
                        val maleCount = state.voices.count { it.gender == VoiceGender.MALE }
                        val offlineCount = state.downloadedVoiceIds.size

                        VoiceFilterTab.entries.forEach { tab ->
                            val count = when (tab) {
                                VoiceFilterTab.ALL -> state.voices.size
                                VoiceFilterTab.FEMALE -> femaleCount
                                VoiceFilterTab.MALE -> maleCount
                                VoiceFilterTab.DOWNLOADED -> offlineCount
                            }
                            val selected = selectedFilter == tab
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MinimalBorder
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { selectedFilter = tab }
                                    .testTag("voice_filter_${tab.name.lowercase()}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "${tab.label} ($count)",
                                        fontSize = 12.5.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Voice Cards
                if (filteredVoices.isEmpty()) {
                    item(key = "voices_empty_filter") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MinimalBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No offline voices downloaded yet. Switch to All and download any voice to use offline.",
                                fontSize = 13.sp,
                                color = MinimalTextSecondary,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(filteredVoices, key = { it.id }) { voice ->
                        val isDownloaded = state.downloadedVoiceIds.contains(voice.id)
                        val isSelected = state.activeVoice?.id == voice.id
                        val dlState = state.downloadStates[voice.id]
                        val isPreviewing = state.activePreviewVoiceId == voice.id && (state.isSpeaking || state.isPreparingPreview)
                        val isPreparingThisPreview = state.activePreviewVoiceId == voice.id && state.isPreparingPreview
                        val anyOtherDownloading = state.activeDownloadVoiceId != null && state.activeDownloadVoiceId != voice.id

                        VoiceProfileCard(
                            voice = voice,
                            isDownloaded = isDownloaded,
                            isSelected = isSelected,
                            isPreviewing = isPreviewing,
                            isPreparingPreview = isPreparingThisPreview,
                            downloadState = dlState,
                            disableNewDownload = anyOtherDownloading,
                            onPreviewClick = { viewModel.previewVoice(voice) },
                            onDownloadClick = { viewModel.downloadVoice(voice) },
                            onSelectClick = { viewModel.selectVoice(voice.id) },
                            onDeleteClick = { voicePendingDelete = voice },
                            onCancelDownload = { viewModel.cancelVoiceDownload() }
                        )
                    }
                }

                // Offline Storage & Voice Management Card
                item(key = "voice_storage_management") {
                    VoiceStorageManagementCard(
                        state = state,
                        onClearPreviewCache = { viewModel.clearVoicePreviewCache() },
                        onRequestDeleteAll = { showDeleteAllDialog = true }
                    )
                }

                item(key = "voice_bottom_spacer") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }

    // Confirm Delete Single Voice
    val targetDelete = voicePendingDelete
    if (targetDelete != null) {
        AlertDialog(
            onDismissRequest = { voicePendingDelete = null },
            title = {
                Text(
                    text = "Remove ${targetDelete.displayName}?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "This removes ${targetDelete.displayName} (${targetDelete.koreanName}) from offline app storage. You can re-download it anytime.",
                    color = MinimalTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteVoice(targetDelete.id)
                        voicePendingDelete = null
                    }
                ) {
                    Text("Remove", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { voicePendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Confirm Delete All Offline Voices & Engine
    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = {
                Text(
                    text = "Delete all offline voices?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "All downloaded voices and the in-app Korean neural voice engine (${KoreanTextNormalizer.formatBytesReadable(state.storageInfo.totalBytes)}) will be removed from app storage.",
                    color = MinimalTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteAllOfflineVoices()
                        showDeleteAllDialog = false
                    }
                ) {
                    Text("Delete All", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveVoiceHeaderCard(
    state: VoiceLibraryUiState,
    onTestActiveVoice: () -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onSelectQuality: (VoiceQualityMode) -> Unit
) {
    val extended = LocalExtendedColors.current
    val activeVoice = state.activeVoice

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_voice_summary_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (activeVoice != null) {
                                "${activeVoice.displayName} · ${activeVoice.koreanName}"
                            } else {
                                "No offline voice selected"
                            },
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (activeVoice != null) {
                                "${activeVoice.gender.label} · ${activeVoice.toneTag} · ${activeVoice.speakingStyle}"
                            } else {
                                "Download any voice below to speak completely offline"
                            },
                            fontSize = 12.sp,
                            color = MinimalTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (activeVoice != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = extended.downloadedGreenBg
                    ) {
                        Text(
                            text = "Offline",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = extended.downloadedGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Speed & Quality Row
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Speaking Speed",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MinimalTextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val speeds = listOf(0.80f to "0.8× Slow", 0.95f to "0.95× Natural", 1.10f to "1.1× Fast")
                    speeds.forEach { (speedVal, label) ->
                        val selected = abs(state.speakingSpeed - speedVal) < 0.04f
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MinimalBorder),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectSpeed(speedVal) }
                                .testTag("voice_speed_${(speedVal * 100).toInt()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    VoiceQualityMode.entries.forEach { mode ->
                        val selected = state.qualityMode == mode
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MinimalBorder),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectQuality(mode) }
                                .testTag("voice_quality_${mode.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = mode.label,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            if (activeVoice != null) {
                OutlinedButton(
                    onClick = onTestActiveVoice,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MinimalBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("test_active_voice_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Test Active Voice (${activeVoice.displayName})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceDownloadProgressCard(
    voiceName: String,
    downloadState: VoiceDownloadState,
    onCancel: () -> Unit
) {
    val pct = (downloadState.progress * 100f).toInt().coerceIn(0, 100)
    val bytesText = if (downloadState.totalBytes > 0L) {
        "${KoreanTextNormalizer.formatBytesReadable(downloadState.downloadedBytes)} / ${KoreanTextNormalizer.formatBytesReadable(downloadState.totalBytes)}"
    } else {
        KoreanTextNormalizer.formatBytesReadable(downloadState.downloadedBytes)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("voice_download_progress_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Downloading $voiceName ($pct%)",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${downloadState.currentStage} · $bytesText",
                        fontSize = 11.5.sp,
                        color = MinimalTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("cancel_voice_download_button")
                ) {
                    Text("Cancel", fontWeight = FontWeight.SemiBold)
                }
            }
            LinearProgressIndicator(
                progress = { downloadState.progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VoiceProfileCard(
    voice: KoreanVoiceProfile,
    isDownloaded: Boolean,
    isSelected: Boolean,
    isPreviewing: Boolean,
    isPreparingPreview: Boolean,
    downloadState: VoiceDownloadState?,
    disableNewDownload: Boolean,
    onPreviewClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onSelectClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onCancelDownload: () -> Unit
) {
    val extended = LocalExtendedColors.current
    val isDownloading = downloadState?.status == VoiceDownloadStatus.DOWNLOADING

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .then(
                if (isDownloaded && !isSelected) {
                    Modifier.clickable(onClick = onSelectClick)
                } else {
                    Modifier
                }
            )
            .testTag("voice_card_${voice.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MinimalBorder),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = voice.badgeCode,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${voice.displayName} · ${voice.koreanName}",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Active voice",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        VoiceMetaPill(voice.gender.label)
                        VoiceMetaPill(voice.toneTag)
                        VoiceMetaPill(voice.speakingStyle)
                        if (isDownloaded) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = extended.downloadedGreenBg
                            ) {
                                Text(
                                    text = "Saved Offline",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = extended.downloadedGreen,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                if (isDownloaded) {
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("delete_voice_${voice.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Remove ${voice.displayName}",
                            tint = MinimalTextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Text(
                text = voice.description,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                color = MinimalTextSecondary
            )

            // Sample Korean Line Preview
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    Text(
                        text = "\"${voice.samplePhraseKorean}\"",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = voice.samplePhraseEnglish,
                        fontSize = 11.sp,
                        color = MinimalTextMuted
                    )
                }
            }

            // Individual Progress Bar if this card is downloading
            if (isDownloading) {
                val pct = ((downloadState?.progress ?: 0f) * 100f).toInt().coerceIn(0, 100)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = { (downloadState?.progress ?: 0f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${downloadState?.currentStage ?: "Downloading…"} ($pct%)",
                        fontSize = 11.sp,
                        color = MinimalTextSecondary
                    )
                }
            }

            // Action Buttons Row (48.dp touch targets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPreviewClick,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MinimalBorder),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("preview_voice_${voice.id}")
                ) {
                    if (isPreparingPreview) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Loading…", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    } else {
                        Icon(
                            imageVector = if (isPreviewing) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPreviewing) "Stop" else "Preview",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                when {
                    isDownloading -> {
                        OutlinedButton(
                            onClick = onCancelDownload,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MinimalBorder),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("cancel_voice_${voice.id}")
                        ) {
                            Text("Cancel", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    isDownloaded -> {
                        Button(
                            onClick = onSelectClick,
                            enabled = !isSelected,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                disabledContentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("select_voice_${voice.id}")
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Active", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Text("Use Voice", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    else -> {
                        Button(
                            onClick = onDownloadClick,
                            enabled = !disableNewDownload,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("download_voice_${voice.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Download", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceMetaPill(text: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Text(
            text = text,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun VoiceStorageManagementCard(
    state: VoiceLibraryUiState,
    onClearPreviewCache: () -> Unit,
    onRequestDeleteAll: () -> Unit
) {
    val storage = state.storageInfo

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("voice_storage_management_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Voice Management & Offline Storage",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = if (storage.isEngineDownloaded) {
                    "${storage.downloadedVoiceCount} offline voice(s) saved inside the app · ${KoreanTextNormalizer.formatBytesReadable(storage.totalBytes)} used (Engine ${KoreanTextNormalizer.formatBytesReadable(storage.engineBytes)} + Styles ${KoreanTextNormalizer.formatBytesReadable(storage.voicesBytes)})"
                } else {
                    "Preview any voice anytime without downloading. Downloading a voice saves the shared offline Korean engine (~185 MB once, ~35 KB per additional voice) inside the app."
                },
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MinimalTextSecondary
            )

            if (storage.totalBytes > 0L) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onClearPreviewCache,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MinimalBorder),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("clear_voice_preview_cache_button")
                    ) {
                        Text("Clear Cache", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = onRequestDeleteAll,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("delete_all_offline_voices_button")
                    ) {
                        Text("Delete All", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
