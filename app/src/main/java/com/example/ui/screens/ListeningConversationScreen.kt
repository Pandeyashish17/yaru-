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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Forward5
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay5
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.data.ListeningConversationRepository
import com.example.data.ListeningPracticeRepository
import com.example.ui.GrammarViewModel
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import java.util.Locale

@Composable
fun ListeningConversationScreen(
    chapterNumber: Int,
    initialPageNumber: Int,
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val extColors = LocalExtendedColors.current

    val chapter = remember(chapterNumber, viewModel.bookChapters) {
        viewModel.bookChapters.firstOrNull { it.chapterNumber == chapterNumber }
    }

    val handleBack: () -> Unit = {
        viewModel.dismissAudioPlayer()
        onBackClick()
    }

    BackHandler { handleBack() }

    DisposableEffect(Unit) {
        onDispose {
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

    // By default hide translations so users read and listen in Korean first, then tap to reveal
    var hideTranslations by remember { mutableStateOf(true) }
    var revealedLines by remember(chapterNumber, selectedPageNumber) {
        mutableStateOf(emptySet<Int>())
    }

    val audioPlayerState by viewModel.audioPlayerState.collectAsStateWithLifecycle()
    val downloadedAudioTracks by viewModel.downloadedAudioTracks.collectAsStateWithLifecycle()
    val downloadingAudioTracks by viewModel.downloadingAudioTracks.collectAsStateWithLifecycle()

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

        // Hide Translations toggle row (default ON)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable {
                    val next = !hideTranslations
                    hideTranslations = next
                    if (next) revealedLines = emptySet()
                }
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .testTag("listening_conv_hide_translations_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (hideTranslations) {
                        Icons.Outlined.VisibilityOff
                    } else {
                        Icons.Outlined.Visibility
                    },
                    contentDescription = null,
                    tint = if (hideTranslations) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MinimalTextSecondary
                    },
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Hide Translations",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (hideTranslations) {
                            "Tap any dialogue line to reveal"
                        } else {
                            "All English translations shown"
                        },
                        fontSize = 11.sp,
                        color = MinimalTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Switch(
                checked = hideTranslations,
                onCheckedChange = { checked ->
                    hideTranslations = checked
                    if (checked) revealedLines = emptySet()
                },
                modifier = Modifier.testTag("listening_conv_hide_translations_switch")
            )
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
                LaunchedEffect(selectedPageNumber) {
                    scrollState.scrollTo(0)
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
                    conversationLines.forEachIndexed { index, line ->
                        val hasTranslation = line.english.isNotBlank()
                        val showTranslation = hasTranslation && (!hideTranslations || index in revealedLines)
                        val canTapLine = hasTranslation && hideTranslations

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (canTapLine) {
                                        Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                revealedLines = if (index in revealedLines) {
                                                    revealedLines - index
                                                } else {
                                                    revealedLines + index
                                                }
                                            }
                                            .padding(vertical = 2.dp)
                                    } else {
                                        Modifier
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
                                        .widthIn(min = 66.dp, max = 96.dp)
                                        .padding(end = 10.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (line.korean.isNotBlank()) {
                                    Text(
                                        text = line.korean,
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

                        Spacer(modifier = Modifier.size(48.dp))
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
