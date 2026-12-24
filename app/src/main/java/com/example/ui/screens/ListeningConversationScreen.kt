package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Forward5
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Replay5
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import com.example.data.BookMeaningsDataLoader
import com.example.data.HomeWorkspaceStore
import com.example.data.ListeningConversationRepository
import com.example.data.ListeningPracticeRepository
import com.example.data.ReviewRating
import com.example.data.SmartReviewStore
import com.example.ui.GrammarViewModel
import com.example.ui.components.HighlightedKoreanText
import com.example.ui.components.KoreanDictationDiffView
import com.example.ui.components.isDictationExactMatch
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.KoreanVoiceRuntime
import java.util.Locale

@Composable
fun ListeningConversationScreen(
    chapterNumber: Int,
    initialPageNumber: Int,
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    onOpenPdfPage: (chapterNumber: Int, pageNumber: Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val extColors = LocalExtendedColors.current

    val chapter = remember(chapterNumber, viewModel.bookChapters) {
        viewModel.bookChapters.firstOrNull { it.chapterNumber == chapterNumber }
    }

    val handleBack: () -> Unit = {
        KoreanVoiceRuntime.stopAudio()
        viewModel.dismissAudioPlayer()
        onBackClick()
    }

    BackHandler { handleBack() }

    DisposableEffect(Unit) {
        onDispose {
            KoreanVoiceRuntime.stopAudio()
            viewModel.dismissAudioPlayer()
        }
    }

    var selectedPageNumber by remember(chapterNumber, initialPageNumber) {
        mutableIntStateOf(
            if (initialPageNumber == ListeningPracticeRepository.PAGE_SEVEN) {
                ListeningPracticeRepository.PAGE_SEVEN
            } else {
                ListeningPracticeRepository.PAGE_FOUR
            }
        )
    }

    // Translations stay hidden by default; tap any dialogue line to reveal or hide (English only)
    var revealedLines by remember(chapterNumber, selectedPageNumber) {
        mutableStateOf(emptySet<Int>())
    }
    var isSyncedPlaying by remember(chapterNumber, selectedPageNumber) {
        mutableStateOf(false)
    }
    var activeLineIdx by remember(chapterNumber, selectedPageNumber) {
        mutableIntStateOf(-1)
    }
    var loopEnabled by remember { mutableStateOf(false) }
    var dictationMode by remember(chapterNumber, selectedPageNumber) {
        mutableStateOf(false)
    }
    var dictationLineIdx by remember(chapterNumber, selectedPageNumber) {
        mutableIntStateOf(0)
    }
    var dictationInput by remember(chapterNumber, selectedPageNumber, dictationLineIdx) {
        mutableStateOf("")
    }
    var dictationChecked by remember(chapterNumber, selectedPageNumber, dictationLineIdx) {
        mutableStateOf(false)
    }

    val wordHighlight by KoreanVoiceRuntime.wordHighlight.collectAsStateWithLifecycle()
    val audioPlayerState by viewModel.audioPlayerState.collectAsStateWithLifecycle()
    val downloadedAudioTracks by viewModel.downloadedAudioTracks.collectAsStateWithLifecycle()
    val downloadingAudioTracks by viewModel.downloadingAudioTracks.collectAsStateWithLifecycle()

    LaunchedEffect(chapterNumber, selectedPageNumber) {
        HomeWorkspaceStore.recordActivity(
            context = context,
            id = "conv_${chapterNumber}_$selectedPageNumber",
            title = "Lesson $chapterNumber · ${if (selectedPageNumber == ListeningPracticeRepository.PAGE_FOUR) "Conv 1" else "Conv 2"}",
            subtitle = chapter?.koreanTitle.orEmpty(),
            routeKey = "listening_conv:$chapterNumber:$selectedPageNumber"
        )
    }

    val pageSpec = remember(selectedPageNumber) {
        ListeningPracticeRepository.specForPage(selectedPageNumber)
    }
    val conversationLines = remember(chapterNumber, selectedPageNumber) {
        ListeningConversationRepository.getConversation(context, chapterNumber, selectedPageNumber)
    }
    val mappedTrack = remember(chapterNumber, selectedPageNumber) {
        ListeningPracticeRepository.getTrackForPage(context, chapterNumber, selectedPageNumber)
    }
    val isThisTrackActive = mappedTrack != null &&
        audioPlayerState.currentTrack?.trackNumber == mappedTrack.trackNumber
    val isTrackOffline = mappedTrack != null &&
        downloadedAudioTracks.contains(mappedTrack.trackNumber)
    val isTrackDownloading = mappedTrack != null &&
        downloadingAudioTracks.contains(mappedTrack.trackNumber)

    val convTitle = if (selectedPageNumber == ListeningPracticeRepository.PAGE_FOUR) {
        "Conversation 1"
    } else {
        "Conversation 2"
    }

    fun playSyncedFrom(startIndex: Int) {
        val idx = (startIndex until conversationLines.size).firstOrNull {
            conversationLines[it].korean.isNotBlank()
        } ?: run {
            if (loopEnabled && conversationLines.any { it.korean.isNotBlank() }) {
                val first = conversationLines.indexOfFirst { it.korean.isNotBlank() }
                if (first >= 0) {
                    playSyncedFrom(first)
                }
                return
            }
            isSyncedPlaying = false
            activeLineIdx = -1
            return
        }
        isSyncedPlaying = true
        activeLineIdx = idx
        val tag = "conv_${chapterNumber}_${selectedPageNumber}_$idx"
        KoreanVoiceRuntime.speakAtSpeed(
            context = context,
            text = conversationLines[idx].korean,
            highlightTag = tag,
            loop = false,
            onComplete = {
                if (isSyncedPlaying) {
                    playSyncedFrom(idx + 1)
                }
            }
        )
    }

    val stopSynced: () -> Unit = {
        isSyncedPlaying = false
        activeLineIdx = -1
        KoreanVoiceRuntime.stopAudio()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = handleBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("listening_conv_back_btn")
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
                    text = if (chapter != null) {
                        "Lesson $chapterNumber · ${chapter.koreanTitle}"
                    } else {
                        "Lesson $chapterNumber"
                    },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$convTitle · Audio ${pageSpec.audioSlotOneBased} (${pageSpec.koreanLabel})",
                    fontSize = 12.sp,
                    color = MinimalTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = {
                    if (BookMeaningsDataLoader.isPdfDownloaded(context, chapterNumber)) {
                        viewModel.dismissAudioPlayer()
                        onOpenPdfPage(chapterNumber, selectedPageNumber)
                    } else {
                        Toast.makeText(
                            context,
                            "Download Chapter $chapterNumber PDF first from Books",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                modifier = Modifier.testTag("listening_conv_open_book_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = "Open textbook page $selectedPageNumber",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Conversation 1 / Conversation 2 Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ListeningPracticeRepository.pageSpecs.forEach { spec ->
                val selected = spec.pageNumber == selectedPageNumber
                val tabLabel = if (spec.pageNumber == ListeningPracticeRepository.PAGE_FOUR) {
                    "Conversation 1 · Audio ${spec.audioSlotOneBased}"
                } else {
                    "Conversation 2 · Audio ${spec.audioSlotOneBased}"
                }
                Surface(
                    onClick = { selectedPageNumber = spec.pageNumber },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("listening_conv_tab_p${spec.pageNumber}")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tabLabel,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Minimal mode bar: Synced Listen | Loop | Dictation
        if (conversationLines.any { it.korean.isNotBlank() }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        if (isSyncedPlaying) stopSynced() else playSyncedFrom(0)
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSyncedPlaying) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("listening_conv_sync_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isSyncedPlaying) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Synced word-by-word listen",
                            tint = if (isSyncedPlaying) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isSyncedPlaying) "Stop" else "Sync Listen",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSyncedPlaying) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    onClick = {
                        val next = !loopEnabled
                        loopEnabled = next
                        KoreanVoiceRuntime.setLooping(next)
                        if (audioPlayerState.isLooping != next) {
                            viewModel.toggleAudioLoop()
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = if (loopEnabled) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("listening_conv_loop_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = if (loopEnabled) "Loop on" else "Loop off",
                            tint = if (loopEnabled) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Loop",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (loopEnabled) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    onClick = {
                        stopSynced()
                        dictationMode = !dictationMode
                        if (dictationMode) {
                            val first = conversationLines.indexOfFirst { it.korean.isNotBlank() }
                            if (first >= 0) dictationLineIdx = first
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    color = if (dictationMode) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("listening_conv_dictation_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Listening dictation",
                            tint = if (dictationMode) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Dictation",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (dictationMode) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        // Single unified background conversation script (NO separate cards per line)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.TopCenter
        ) {
            if (conversationLines.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Conversation text is not available for this lesson.",
                        fontSize = 14.sp,
                        color = MinimalTextSecondary
                    )
                }
            } else {
                val scrollState = rememberScrollState()
                val linePositions = remember(chapterNumber, selectedPageNumber) {
                    mutableMapOf<Int, Float>()
                }
                LaunchedEffect(selectedPageNumber) {
                    scrollState.scrollTo(0)
                }
                LaunchedEffect(activeLineIdx) {
                    val y = linePositions[activeLineIdx]
                    if (y != null && activeLineIdx >= 0) {
                        scrollState.animateScrollTo((y - 120f).toInt().coerceAtLeast(0))
                    }
                }

                // Compute clean speaker column width based on longest speaker name
                val hasSpeakers = remember(conversationLines) {
                    conversationLines.any { it.speaker.isNotBlank() }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    if (dictationMode) {
                        val validIndices = conversationLines.indices.filter { conversationLines[it].korean.isNotBlank() }
                        val currentPos = validIndices.indexOf(dictationLineIdx).coerceAtLeast(0)
                        val targetIdx = validIndices.getOrNull(currentPos) ?: 0
                        val targetLine = conversationLines[targetIdx]

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Line ${currentPos + 1} / ${validIndices.size}" +
                                        if (targetLine.speaker.isNotBlank()) " · ${targetLine.speaker}" else "",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MinimalTextSecondary
                                )
                                Surface(
                                    onClick = {
                                        KoreanVoiceRuntime.speakAtSpeed(
                                            context = context,
                                            text = targetLine.korean,
                                            highlightTag = "dict_${chapterNumber}_$targetIdx",
                                            loop = loopEnabled
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("dictation_play_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Play line",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Play",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = dictationInput,
                                onValueChange = {
                                    dictationInput = it
                                    if (dictationChecked) dictationChecked = false
                                },
                                placeholder = { Text("Type what you hear in Korean...") },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dictation_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        dictationChecked = true
                                        val ok = isDictationExactMatch(targetLine.korean, dictationInput)
                                        SmartReviewStore.recordResult(
                                            context = context,
                                            id = "dict:${chapterNumber}_${selectedPageNumber}_$targetIdx",
                                            type = "dictation",
                                            korean = targetLine.korean,
                                            answer = targetLine.english.ifBlank { "Lesson $chapterNumber dictation" },
                                            rating = if (ok) ReviewRating.GOOD else ReviewRating.AGAIN,
                                            secondary = targetLine.speaker
                                        )
                                    },
                                    enabled = dictationInput.isNotBlank(),
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("dictation_check_btn")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                                    ) {
                                        Text(
                                            text = "Check",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }

                                if (currentPos < validIndices.lastIndex) {
                                    TextButton(
                                        onClick = {
                                            KoreanVoiceRuntime.stopAudio()
                                            dictationLineIdx = validIndices[currentPos + 1]
                                        },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text("Next")
                                    }
                                }
                                if (currentPos > 0) {
                                    TextButton(
                                        onClick = {
                                            KoreanVoiceRuntime.stopAudio()
                                            dictationLineIdx = validIndices[currentPos - 1]
                                        },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text("Prev")
                                    }
                                }
                            }

                            if (dictationChecked) {
                                HorizontalDivider(color = MinimalBorderSubtle)
                                KoreanDictationDiffView(
                                    expected = targetLine.korean,
                                    typed = dictationInput
                                )
                                Text(
                                    text = targetLine.korean,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (targetLine.english.isNotBlank()) {
                                    Text(
                                        text = targetLine.english,
                                        fontSize = 13.sp,
                                        color = MinimalTextSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        conversationLines.forEachIndexed { index, line ->
                            val hasTranslation = line.english.isNotBlank()
                            val showTranslation = hasTranslation && index in revealedLines
                            val canTapLine = hasTranslation
                            val lineTag = "conv_${chapterNumber}_${selectedPageNumber}_$index"
                            val isLineActive = activeLineIdx == index ||
                                (wordHighlight.isSpeaking && wordHighlight.activeTag == lineTag)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned { coords ->
                                        linePositions[index] = coords.positionInParent().y
                                    }
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isLineActive) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                                        } else {
                                            androidx.compose.ui.graphics.Color.Transparent
                                        }
                                    )
                                    .then(
                                        if (canTapLine) {
                                            Modifier
                                                .defaultMinSize(minHeight = 48.dp)
                                                .clickable {
                                                    revealedLines = if (index in revealedLines) {
                                                        revealedLines - index
                                                    } else {
                                                        revealedLines + index
                                                    }
                                                }
                                                .padding(vertical = 4.dp, horizontal = 4.dp)
                                        } else {
                                            Modifier.padding(vertical = 4.dp, horizontal = 4.dp)
                                        }
                                    )
                                    .testTag("listening_conv_line_$index"),
                                verticalAlignment = Alignment.Top
                            ) {
                                if (hasSpeakers) {
                                    Text(
                                        text = if (line.speaker.isNotBlank()) "${line.speaker} :" else "",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 24.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .widthIn(min = 62.dp, max = 92.dp)
                                            .padding(end = 8.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (line.korean.isNotBlank()) {
                                        HighlightedKoreanText(
                                            text = line.korean,
                                            tag = lineTag,
                                            highlight = wordHighlight,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            lineHeight = 24.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    if (hasTranslation) {
                                        AnimatedContent(
                                            targetState = showTranslation,
                                            transitionSpec = {
                                                fadeIn(tween(180)) togetherWith fadeOut(tween(130))
                                            },
                                            label = "conv_line_translation_$index"
                                        ) { revealed ->
                                            if (revealed) {
                                                Text(
                                                    text = line.english,
                                                    fontSize = 13.5.sp,
                                                    lineHeight = 19.5.sp,
                                                    color = MinimalTextSecondary
                                                )
                                            } else {
                                                Text(
                                                    text = "Tap to reveal translation",
                                                    fontSize = 12.sp,
                                                    fontStyle = FontStyle.Italic,
                                                    lineHeight = 18.sp,
                                                    color = MinimalTextSecondary.copy(alpha = 0.65f)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (line.korean.isNotBlank()) {
                                    IconButton(
                                        onClick = {
                                            if (isLineActive && wordHighlight.isSpeaking) {
                                                stopSynced()
                                            } else {
                                                isSyncedPlaying = false
                                                activeLineIdx = index
                                                KoreanVoiceRuntime.speakAtSpeed(
                                                    context = context,
                                                    text = line.korean,
                                                    highlightTag = lineTag,
                                                    loop = loopEnabled
                                                )
                                            }
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isLineActive && wordHighlight.isSpeaking) {
                                                Icons.Default.Stop
                                            } else {
                                                Icons.AutoMirrored.Filled.VolumeUp
                                            },
                                            contentDescription = "Speak line",
                                            tint = if (isLineActive) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                            },
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        // Pinned Audio Player Controls
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                if (mappedTrack == null) {
                    Text(
                        text = "No matching audio track found for Lesson $chapterNumber $convTitle.",
                        fontSize = 13.sp,
                        color = MinimalTextSecondary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    var isScrubbing by remember(mappedTrack.trackNumber) { mutableStateOf(false) }
                    var scrubPosMs by remember(mappedTrack.trackNumber) { mutableFloatStateOf(0f) }

                    LaunchedEffect(audioPlayerState.currentPositionMs, isScrubbing, isThisTrackActive) {
                        if (isThisTrackActive && !isScrubbing) {
                            scrubPosMs = audioPlayerState.currentPositionMs.toFloat()
                        }
                    }

                    val durationMs = if (isThisTrackActive) audioPlayerState.durationMs else 0L
                    val durationFloat = durationMs.coerceAtLeast(1L).toFloat()
                    val sliderVal = when {
                        !isThisTrackActive -> 0f
                        isScrubbing -> scrubPosMs.coerceIn(0f, durationFloat)
                        else -> audioPlayerState.currentPositionMs.toFloat().coerceIn(0f, durationFloat)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isThisTrackActive && audioPlayerState.isPlaying) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isThisTrackActive && audioPlayerState.isPlaying) {
                                    Icons.Default.GraphicEq
                                } else {
                                    Icons.Default.Headphones
                                },
                                contentDescription = null,
                                tint = if (isThisTrackActive && audioPlayerState.isPlaying) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Lesson $chapterNumber · Audio ${pageSpec.audioSlotOneBased} (${mappedTrack.title})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = when {
                                    isThisTrackActive && audioPlayerState.errorMessage != null ->
                                        audioPlayerState.errorMessage ?: "Playback error"
                                    isThisTrackActive && audioPlayerState.isBuffering ->
                                        "Loading audio..."
                                    isTrackOffline ->
                                        "Ready offline · $convTitle"
                                    else ->
                                        "Tap play to listen · $convTitle"
                                },
                                fontSize = 11.sp,
                                color = if (isThisTrackActive && audioPlayerState.errorMessage != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MinimalTextSecondary
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Audio Speed Controls (0.75x, 1.0x, 1.25x)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Speed",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MinimalTextSecondary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val speedOptions = remember {
                                listOf(
                                    0.75f to "0.75x",
                                    1.0f to "1.0x",
                                    1.25f to "1.25x"
                                )
                            }
                            speedOptions.forEach { (speedVal, label) ->
                                val isSelected = when (speedVal) {
                                    0.75f -> audioPlayerState.playbackSpeed < 0.9f
                                    1.25f -> audioPlayerState.playbackSpeed > 1.1f
                                    else -> audioPlayerState.playbackSpeed in 0.9f..1.1f
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { viewModel.setAudioSpeed(speedVal) }
                                        .testTag("listening_conv_speed_${label.replace(".", "_")}")
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                                        }
                                    ) {
                                        Text(
                                            text = label,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Slider(
                        value = sliderVal,
                        onValueChange = { newVal ->
                            isScrubbing = true
                            scrubPosMs = newVal
                        },
                        onValueChangeFinished = {
                            if (isThisTrackActive) {
                                viewModel.seekAudioTo(scrubPosMs.toLong())
                            }
                            isScrubbing = false
                        },
                        valueRange = 0f..durationFloat,
                        enabled = isThisTrackActive && durationMs > 0L && !audioPlayerState.isBuffering,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .testTag("listening_conv_seek_slider")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatConvTime(sliderVal.toLong()),
                            fontSize = 11.sp,
                            color = MinimalTextSecondary
                        )
                        Text(
                            text = if (durationMs > 0L) formatConvTime(durationMs) else "--:--",
                            fontSize = 11.sp,
                            color = MinimalTextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                isTrackDownloading -> CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                                isTrackOffline -> Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Audio saved offline",
                                    tint = extColors.downloadedGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                                else -> IconButton(
                                    onClick = {
                                        viewModel.downloadSingleAudioTrack(mappedTrack) { ok ->
                                            Toast.makeText(
                                                context,
                                                if (ok) "Audio ${pageSpec.audioSlotOneBased} saved offline" else "Download failed",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("listening_conv_download_audio_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "Save audio offline",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { viewModel.skipAudioBy(-5_000L) },
                            enabled = isThisTrackActive && durationMs > 0L && !audioPlayerState.isBuffering,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("listening_conv_replay_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Replay5,
                                contentDescription = "Back 5 seconds",
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        FilledIconButton(
                            onClick = {
                                viewModel.playBookAudioTrack(mappedTrack, singleTrackOnly = true)
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .size(56.dp)
                                .testTag("listening_conv_play_btn")
                        ) {
                            when {
                                isThisTrackActive && audioPlayerState.isBuffering -> {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        strokeWidth = 2.5.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                                isThisTrackActive && audioPlayerState.isPlaying -> {
                                    Icon(
                                        imageVector = Icons.Default.Pause,
                                        contentDescription = "Pause",
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                                else -> {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Play Audio ${pageSpec.audioSlotOneBased}",
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { viewModel.skipAudioBy(5_000L) },
                            enabled = isThisTrackActive && durationMs > 0L && !audioPlayerState.isBuffering,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("listening_conv_forward_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Forward5,
                                contentDescription = "Forward 5 seconds",
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        IconButton(
                            onClick = { viewModel.toggleAudioLoop() },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("listening_conv_mp3_loop_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Repeat,
                                contentDescription = if (audioPlayerState.isLooping) "Loop on" else "Loop off",
                                tint = if (audioPlayerState.isLooping) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatConvTime(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSeconds = ms / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
