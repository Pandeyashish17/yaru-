package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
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
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ConversationCollectionEntry
import com.example.data.ConversationCollectionsRepository
import com.example.data.ConversationLine
import com.example.data.ListeningConversationRepository
import com.example.data.ListeningPageSpec
import com.example.data.ListeningPracticeRepository
import com.example.model.BookChapter
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.rememberNavState
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import com.example.ui.theme.bestReadableOnColor
import com.example.util.KoreanVoiceRuntime

private enum class LessonRangeFilter(val label: String, val range: IntRange) {
    ALL("All 60", 1..60),
    PART_1("1–20", 1..20),
    PART_2("21–40", 21..40),
    PART_3("41–60", 41..60)
}

@Composable
fun ListeningPracticeScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    onOpenConversation: (chapterNumber: Int, pageNumber: Int) -> Unit,
    onOpenPdfPage: (chapterNumber: Int, pageNumber: Int) -> Unit = { _, _ -> },
    onOpenTtsConversation: (convId: String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val appHaptics = rememberAppHaptics()
    LaunchedEffect(Unit) { viewModel.ensureOfflineBooksStatusLoaded() }

    val allChapters = viewModel.bookChapters
    val audioPlayerState by viewModel.audioPlayerState.collectAsStateWithLifecycle()
    val activeSpeechTag by KoreanVoiceRuntime.activeSpeechTag.collectAsStateWithLifecycle()
    val downloadedAudioTracks by viewModel.downloadedAudioTracks.collectAsStateWithLifecycle()
    val isDownloadingListeningAudio by viewModel.isDownloadingListeningAudio.collectAsStateWithLifecycle()
    val isDownloadingAllAudio by viewModel.isDownloadingAllAudio.collectAsStateWithLifecycle()
    val listeningAudioProgress by viewModel.listeningAudioDownloadProgress.collectAsStateWithLifecycle()
    val listeningAudioStatus by viewModel.listeningAudioDownloadStatus.collectAsStateWithLifecycle()

    val listeningTracks = remember(viewModel) { viewModel.allListeningAudioTracks }
    val savedListeningAudioCount = remember(listeningTracks, downloadedAudioTracks) {
        listeningTracks.count { downloadedAudioTracks.contains(it.trackNumber) }
    }
    val allListeningAudioSaved = listeningTracks.isNotEmpty() && savedListeningAudioCount == listeningTracks.size
    val isAnyBulkAudioDownloading = isDownloadingListeningAudio || isDownloadingAllAudio

    val allTtsConversations by produceState<List<ConversationCollectionEntry>>(
        initialValue = emptyList(),
        context
    ) {
        value = ConversationCollectionsRepository.loadAll(context)
    }

    var query by rememberNavState("listening_practice_query") { "" }
    var selectedRange by rememberNavState("listening_practice_range") { LessonRangeFilter.ALL }
    var selectedSpeechLevel by rememberNavState("listening_practice_speech_level") { "All" }

    val filteredChapters = remember(allChapters, query, selectedRange) {
        val q = query.trim().lowercase()
        allChapters.filter { ch ->
            if (ch.chapterNumber !in selectedRange.range) return@filter false
            if (q.isEmpty()) return@filter true
            ch.chapterNumber.toString() == q ||
                "lesson ${ch.chapterNumber}".contains(q) ||
                "chapter ${ch.chapterNumber}".contains(q) ||
                ch.koreanTitle.lowercase().contains(q) ||
                ch.englishTitle.lowercase().contains(q) ||
                ch.nepaliTitle.lowercase().contains(q)
        }
    }

    val filteredTtsConversations = remember(allTtsConversations, selectedSpeechLevel, query) {
        ConversationCollectionsRepository.filterEntries(
            entries = allTtsConversations,
            speechLevelFilter = selectedSpeechLevel,
            query = query
        )
    }

    val ext = LocalExtendedColors.current
    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("listening_practice_back_btn")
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
                        text = "Listening Practice",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (savedListeningAudioCount > 0 || isAnyBulkAudioDownloading) {
                            "60 lessons · $savedListeningAudioCount/${listeningTracks.size} audio saved"
                        } else {
                            "60 lessons · Conversations 1 & 2 · Real-Life TTS"
                        },
                        fontSize = 12.sp,
                        color = MinimalTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        com.example.ui.theme.ThemeAccentDivider(
            height = 1.5.dp,
            fallbackColor = MinimalBorderSubtle
        )

        // Compact Download All card matching BooksPdfListScreen style
        if (!allListeningAudioSaved || isAnyBulkAudioDownloading) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Listening Audio",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = when {
                                    isAnyBulkAudioDownloading -> listeningAudioStatus.ifBlank { "Downloading audio tracks..." }
                                    savedListeningAudioCount > 0 -> "$savedListeningAudioCount/${listeningTracks.size} tracks saved offline"
                                    else -> "Save audio for offline listening"
                                },
                                fontSize = 12.sp,
                                color = MinimalTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Button(
                            onClick = {
                                if (!isAnyBulkAudioDownloading) {
                                    val remaining = listeningTracks.size - savedListeningAudioCount
                                    Toast.makeText(
                                        context,
                                        "Downloading $remaining listening audio tracks...",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    viewModel.downloadAllListeningAudio()
                                }
                            },
                            enabled = !isAnyBulkAudioDownloading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("listening_download_all_audio_btn")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isAnyBulkAudioDownloading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.FileDownload,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isAnyBulkAudioDownloading) "Downloading..." else "Download All",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    val reduceMotion = LocalReduceMotion.current
                    AnimatedVisibility(
                        visible = isDownloadingListeningAudio,
                        enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                        exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LinearProgressIndicator(
                                progress = { listeningAudioProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            )
                            Text(
                                text = "${(listeningAudioProgress * 100).toInt()}% • $listeningAudioStatus",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
        }



        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWideFilterBar = maxWidth >= 720.dp
            val lessonsPerRow = when {
                maxWidth >= 1060.dp -> 3
                maxWidth >= 680.dp -> 2
                else -> 1
            }
            val convsPerRow = when {
                maxWidth >= 1060.dp -> 3
                else -> 2
            }
            val horizontalPadding = if (lessonsPerRow > 1) 24.dp else 16.dp
            val rowSpacing = if (lessonsPerRow > 1) 24.dp else 20.dp
            val chapterRows = remember(filteredChapters, lessonsPerRow) {
                filteredChapters.chunked(lessonsPerRow)
            }
            val ttsConvRows = remember(filteredTtsConversations, convsPerRow) {
                filteredTtsConversations.chunked(convsPerRow)
            }
            val listState = rememberPersistentLazyListState(
                key = "listening_practice_list_${selectedRange.name}_c$lessonsPerRow",
                isReady = chapterRows.isNotEmpty() || ttsConvRows.isNotEmpty(),
                itemCount = chapterRows.size + ttsConvRows.size + 3
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .testTag("listening_practice_list")
                    .fillMaxSize()
                    .widthIn(max = 1400.dp)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = 12.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(rowSpacing)
            ) {
                item(key = "filter_header", contentType = "filter_header") {
                    val searchField: @Composable (Modifier) -> Unit = { fieldModifier ->
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = {
                                Text(
                                    text = "Filter lesson, topic, or conversation...",
                                    fontSize = 14.sp,
                                    color = MinimalTextSecondary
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
                                if (query.isNotEmpty()) {
                                    IconButton(
                                        onClick = { query = "" },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear filter",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MinimalBorderSubtle,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = fieldModifier.testTag("listening_practice_search_input")
                        )
                    }

                    val rangeChips: @Composable () -> Unit = {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                items = LessonRangeFilter.entries,
                                key = { it.name },
                                contentType = { "range_filter" }
                            ) { filter ->
                                val selected = filter == selectedRange
                                val chipIdx = filter.ordinal
                                val chipBg = if (ext.isMulticolor) ext.accentAt(chipIdx) else MaterialTheme.colorScheme.primary
                                val chipFg = if (ext.isMulticolor) bestReadableOnColor(chipBg) else MaterialTheme.colorScheme.onPrimary
                                val chipInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = {
                                        appHaptics(HapticFeedbackType.TextHandleMove)
                                        selectedRange = filter
                                    },
                                    interactionSource = chipInteraction,
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        selected -> chipBg
                                        ext.solidColorfulButtons && ext.isMulticolor -> ext.listRowTintFor(chipIdx, MaterialTheme.colorScheme.surface)
                                        else -> ext.cardSurfaceFor(chipIdx, MaterialTheme.colorScheme.surface)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) chipBg else ext.cardBorderFor(chipIdx, MinimalBorderSubtle)
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .pressScale(chipInteraction, pressedScale = 0.96f)
                                        .testTag("listening_range_${filter.name.lowercase()}")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = filter.label,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (selected) {
                                                chipFg
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "filter_header")) {
                        if (isWideFilterBar) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                searchField(Modifier.weight(1f))
                                rangeChips()
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                searchField(Modifier.fillMaxWidth())
                                rangeChips()
                            }
                        }
                    }
                }

                if (chapterRows.isEmpty() && ttsConvRows.isEmpty()) {
                    item(key = "empty_state", contentType = "empty_state") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "empty_state")
                                .padding(vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headphones,
                                contentDescription = null,
                                tint = MinimalTextSecondary,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "No matching lessons or conversations found.",
                                fontSize = 14.sp,
                                color = MinimalTextSecondary
                            )
                        }
                    }
                } else {
                    items(
                        items = chapterRows,
                        key = { rowChapters -> "row_${rowChapters.first().chapterNumber}" },
                        contentType = { "lesson_conv_row" }
                    ) { rowChapters ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "row_${rowChapters.first().chapterNumber}"),
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            rowChapters.forEach { chapter ->
                                LessonConversationGridSection(
                                    chapter = chapter,
                                    activeTrackNumber = audioPlayerState.currentTrack?.trackNumber,
                                    isAudioPlaying = audioPlayerState.isPlaying,
                                    alignHeaderHeight = lessonsPerRow > 1,
                                    onOpenConversation = { pageNum ->
                                        onOpenConversation(chapter.chapterNumber, pageNum)
                                    },
                                    onOpenPdfPage = { pageNum ->
                                        onOpenPdfPage(chapter.chapterNumber, pageNum)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(lessonsPerRow - rowChapters.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Bottom Section: Real-Life Conversations (Using Inbuilt TTS Instead of Listening Audio)
                if (allTtsConversations.isNotEmpty()) {
                    item(key = "tts_conversations_header", contentType = "tts_conversations_header") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "tts_conversations_header")
                                .padding(top = 8.dp)
                                .testTag("listening_tts_conversations_section"),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Box(
                                        modifier = Modifier.padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.RecordVoiceOver,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Real-Life Conversations (실전 한국어 대화)",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${filteredTtsConversations.size} situations · Uses built-in Text-to-Speech",
                                        fontSize = 12.sp,
                                        color = MinimalTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("listening_tts_speech_filter_row")
                            ) {
                                items(
                                    items = ConversationCollectionsRepository.speechLevelOptions,
                                    key = { it },
                                    contentType = { "tts_speech_filter" }
                                ) { option ->
                                    val isSelected = selectedSpeechLevel == option
                                    val tagKey = option.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                                    val filterInteraction = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = {
                                            appHaptics(HapticFeedbackType.TextHandleMove)
                                            selectedSpeechLevel = option
                                        },
                                        interactionSource = filterInteraction,
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle
                                        ),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .pressScale(filterInteraction, pressedScale = 0.96f)
                                            .testTag("listening_tts_filter_$tagKey")
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = option,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isSelected) {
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
                    }

                    if (ttsConvRows.isEmpty()) {
                        item(key = "tts_conversations_empty", contentType = "tts_conversations_empty") {
                            Text(
                                text = "No matching conversations for the current filter.",
                                fontSize = 13.sp,
                                color = MinimalTextSecondary,
                                modifier = Modifier
                                    .depthScrollEffect(listState, "tts_conversations_empty")
                                    .padding(vertical = 12.dp)
                            )
                        }
                    } else {
                        items(
                            items = ttsConvRows,
                            key = { rowEntries -> "tts_conv_row_${rowEntries.first().id}" },
                            contentType = { "tts_conv_row" }
                        ) { rowEntries ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, "tts_conv_row_${rowEntries.first().id}"),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                rowEntries.forEach { entry ->
                                    val isSpeakingThis = activeSpeechTag.startsWith("tts_conv_${entry.id}_")
                                    TtsConversationGridCard(
                                        entry = entry,
                                        isSpeakingThis = isSpeakingThis,
                                        onClick = { onOpenTtsConversation(entry.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(convsPerRow - rowEntries.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TtsConversationGridCard(
    entry: ConversationCollectionEntry,
    isSpeakingThis: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    val cardIdx = entry.situationNumber
    val cardInteraction = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .subtleScrollSpring(key = "tts_conv_${entry.id}")
            .pressScale(cardInteraction, pressedScale = 0.95f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag("listening_tts_conv_card_${entry.id}"),
        shape = RoundedCornerShape(16.dp),
        color = ext.cardSurfaceFor(cardIdx, MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (ext.isMulticolor) 1.2.dp else 1.dp,
            color = ext.cardBorderFor(cardIdx, MinimalBorderSubtle)
        ),
        shadowElevation = 0.dp
    ) {
        Column {
            // Miniature script preview matching Lesson Conversation cards
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.84f)
                    .background(
                        if (ext.isMulticolor) {
                            ext.cardSurfaceFor(cardIdx, MaterialTheme.colorScheme.surface)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
                        }
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${entry.situationNumber}. ${entry.speechLevel}",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = ext.textAccentFor(cardIdx, MaterialTheme.colorScheme.primary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                HorizontalDivider(color = ext.cardBorderFor(cardIdx, MinimalBorderSubtle), thickness = 1.dp)

                val primaryColor = MaterialTheme.colorScheme.onSurface
                entry.exchanges.take(4).forEach { ex ->
                    val preview = remember(ex.speaker, ex.korean) {
                        buildAnnotatedString {
                            if (ex.speaker.isNotBlank()) {
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = primaryColor)) {
                                    append("${ex.speaker}: ")
                                }
                            }
                            append(ex.korean)
                        }
                    }
                    Text(
                        text = preview,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = primaryColor.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.titleKorean,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Built-in TTS · ${entry.exchanges.size} turns",
                        fontSize = 11.sp,
                        color = if (isSpeakingThis) MaterialTheme.colorScheme.primary else MinimalTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Icon(
                    imageVector = if (isSpeakingThis) {
                        Icons.Default.GraphicEq
                    } else {
                        Icons.AutoMirrored.Filled.VolumeUp
                    },
                    contentDescription = if (isSpeakingThis) {
                        "Playing ${entry.titleKorean} with TTS"
                    } else {
                        "Open ${entry.titleKorean} with TTS"
                    },
                    tint = if (isSpeakingThis) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun LessonConversationGridSection(
    chapter: BookChapter,
    activeTrackNumber: Int?,
    isAudioPlaying: Boolean,
    alignHeaderHeight: Boolean,
    onOpenConversation: (Int) -> Unit,
    onOpenPdfPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = LocalExtendedColors.current
    val lessonIdx = (chapter.chapterNumber - 1).coerceAtLeast(0)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (alignHeaderHeight) Modifier.heightIn(min = 44.dp) else Modifier),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ext.circleBgFor(lessonIdx, MaterialTheme.colorScheme.surfaceVariant),
                border = if (ext.isMulticolor) BorderStroke(1.dp, ext.circleBorderFor(lessonIdx, MinimalBorderSubtle)) else null
            ) {
                Text(
                    text = chapter.chapterNumber.toString().padStart(2, '0'),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ext.circleTextFor(lessonIdx, MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Lesson ${chapter.chapterNumber} · ${chapter.koreanTitle}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = chapter.englishTitle,
                    fontSize = 12.sp,
                    color = MinimalTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Side-by-side 2-column book-style cards (Conversation 1 & Conversation 2)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ListeningPracticeRepository.pageSpecs.forEach { spec ->
                val track = remember(chapter.chapterNumber, spec.pageNumber) {
                    ListeningPracticeRepository.getTrackForPage(context, chapter.chapterNumber, spec.pageNumber)
                }
                val lines = remember(chapter.chapterNumber, spec.pageNumber) {
                    ListeningConversationRepository.getConversation(context, chapter.chapterNumber, spec.pageNumber)
                }
                val isPlayingThis = track != null &&
                    activeTrackNumber == track.trackNumber &&
                    isAudioPlaying

                ConversationBookGridCard(
                    chapterNumber = chapter.chapterNumber,
                    spec = spec,
                    lines = lines,
                    isPlayingThis = isPlayingThis,
                    onClick = { onOpenConversation(spec.pageNumber) },
                    onOpenPdfPage = { onOpenPdfPage(spec.pageNumber) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ConversationBookGridCard(
    chapterNumber: Int,
    spec: ListeningPageSpec,
    lines: List<ConversationLine>,
    isPlayingThis: Boolean,
    onClick: () -> Unit,
    onOpenPdfPage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val convTitle = if (spec.pageNumber == ListeningPracticeRepository.PAGE_FOUR) {
        "Conversation 1"
    } else {
        "Conversation 2"
    }

    val ext = LocalExtendedColors.current
    val cardIdx = (chapterNumber - 1) * 2 + (if (spec.pageNumber == ListeningPracticeRepository.PAGE_FOUR) 0 else 1)
    val cardInteraction = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .pressScale(cardInteraction, pressedScale = 0.976f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .testTag("listening_card_ch_${chapterNumber}_p_${spec.pageNumber}"),
        shape = RoundedCornerShape(16.dp),
        color = ext.cardSurfaceFor(cardIdx, MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isPlayingThis) 2.dp else if (ext.isMulticolor) 1.2.dp else 1.dp,
            color = if (isPlayingThis) {
                ext.accentAt(cardIdx, MaterialTheme.colorScheme.primary)
            } else {
                ext.cardBorderFor(cardIdx, MinimalBorderSubtle)
            }
        ),
        shadowElevation = 0.dp
    ) {
        Column {
            // Miniature portrait textbook-page script preview
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.84f)
                    .background(
                        if (ext.isMulticolor) {
                            ext.cardSurfaceFor(cardIdx, MaterialTheme.colorScheme.surface)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
                        }
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = spec.koreanLabel,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = ext.textAccentFor(cardIdx, MaterialTheme.colorScheme.primary),
                    maxLines = 1
                )
                HorizontalDivider(color = ext.cardBorderFor(cardIdx, MinimalBorderSubtle), thickness = 1.dp)

                if (lines.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = convTitle,
                            fontSize = 12.sp,
                            color = MinimalTextSecondary
                        )
                    }
                } else {
                    val primaryColor = MaterialTheme.colorScheme.onSurface
                    lines.take(4).forEach { line ->
                        val preview = remember(line.speaker, line.korean) {
                            buildAnnotatedString {
                                if (line.speaker.isNotBlank()) {
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = primaryColor)) {
                                        append("${line.speaker}: ")
                                    }
                                }
                                append(line.korean)
                            }
                        }
                        Text(
                            text = preview,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = primaryColor.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

            // Minimal card footer matching the book-card gallery look
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = convTitle,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Audio ${spec.audioSlotOneBased} · Page ${spec.pageNumber}",
                        fontSize = 11.sp,
                        color = if (isPlayingThis) MaterialTheme.colorScheme.primary else MinimalTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(2.dp))

                IconButton(
                    onClick = onOpenPdfPage,
                    modifier = Modifier.testTag("listening_book_btn_ch_${chapterNumber}_p_${spec.pageNumber}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = "Open textbook page ${spec.pageNumber}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Icon(
                    imageVector = if (isPlayingThis) Icons.Default.GraphicEq else Icons.Default.Headphones,
                    contentDescription = if (isPlayingThis) "Playing Audio ${spec.audioSlotOneBased}" else "Open $convTitle",
                    tint = if (isPlayingThis) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
