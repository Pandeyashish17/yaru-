package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ConversationCollectionEntry
import com.example.data.ConversationCollectionsRepository
import com.example.data.HomeWorkspaceStore
import com.example.data.ReviewRating
import com.example.data.SmartReviewStore
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.KoreanDictationDiffView
import com.example.ui.components.PersonalNoteSection
import com.example.ui.components.isDictationExactMatch
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberNavScrollState
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.KoreanVoiceRuntime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ListeningTtsConversationScreen(
    convId: String,
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val entry by produceState<ConversationCollectionEntry?>(initialValue = null, convId) {
        value = ConversationCollectionsRepository.findById(context, convId)
    }

    var isAutoPlaying by remember(convId) { mutableStateOf(false) }
    var autoPlaySessionId by remember(convId) { mutableLongStateOf(0L) }
    var currentTurnIdx by remember(convId) { mutableIntStateOf(0) }
    var ttsSpeed by remember(convId) {
        mutableFloatStateOf(KoreanVoiceRuntime.uiState.value.speakingSpeed.coerceIn(0.75f, 1.25f))
    }
    var isLooping by remember(convId) { mutableStateOf(false) }
    var isDraggingSlider by remember(convId) { mutableStateOf(false) }
    var sliderDragValue by remember(convId) { mutableFloatStateOf(0f) }

    var revealAll by remember(convId) {
        mutableStateOf(StudyProgressStore.getBoolean(context, "listening_tts_reveal_$convId", false))
    }
    var showEnglish by remember(convId) {
        mutableStateOf(StudyProgressStore.getBoolean(context, "conv_show_en_$convId", true))
    }
    var showNepali by remember(convId) {
        mutableStateOf(StudyProgressStore.getBoolean(context, "conv_show_ne_$convId", true))
    }
    var revealedLines by remember(convId) { mutableStateOf(emptySet<Int>()) }

    var dictationMode by remember(convId) { mutableStateOf(false) }
    var dictationLineIdx by remember(convId) { mutableIntStateOf(0) }
    var dictationInput by remember(convId, dictationLineIdx) { mutableStateOf("") }
    var dictationChecked by remember(convId, dictationLineIdx) { mutableStateOf(false) }

    val activeSpeechTag by KoreanVoiceRuntime.activeSpeechTag.collectAsStateWithLifecycle()

    val stopTtsPlayback: () -> Unit = {
        autoPlaySessionId += 1L
        isAutoPlaying = false
        KoreanVoiceRuntime.stopAudio()
    }

    val handleBack: () -> Unit = {
        stopTtsPlayback()
        onBackClick()
    }

    BackHandler { handleBack() }

    DisposableEffect(Unit) {
        onDispose {
            stopTtsPlayback()
        }
    }

    LaunchedEffect(entry) {
        val e = entry ?: return@LaunchedEffect
        HomeWorkspaceStore.recordActivity(
            context = context,
            id = "tts_conv_${e.id}",
            title = e.titleKorean.take(28),
            subtitle = "${e.speechLevel} · Listening TTS",
            routeKey = "listening_tts_conv:${e.id}"
        )
    }

    fun playTurnSequence(startIndex: Int, sessionId: Long) {
        val e = entry ?: return
        if (e.exchanges.isEmpty()) return
        val safeIdx = startIndex.coerceIn(0, e.exchanges.lastIndex)
        currentTurnIdx = safeIdx
        val ex = e.exchanges[safeIdx]
        val lineTag = "tts_conv_${e.id}_$safeIdx"

        KoreanVoiceRuntime.speakAtSpeed(
            context = context,
            text = ex.korean,
            speedOverride = ttsSpeed,
            highlightTag = lineTag,
            loop = false,
            onComplete = {
                if (!isAutoPlaying || autoPlaySessionId != sessionId) return@speakAtSpeed
                val nextIdx = if (safeIdx < e.exchanges.lastIndex) {
                    safeIdx + 1
                } else if (isLooping) {
                    0
                } else {
                    -1
                }
                if (nextIdx >= 0) {
                    scope.launch {
                        delay(280L)
                        if (isAutoPlaying && autoPlaySessionId == sessionId) {
                            playTurnSequence(nextIdx, sessionId)
                        }
                    }
                } else {
                    isAutoPlaying = false
                }
            }
        )
    }

    fun startSequentialPlayback(fromIndex: Int) {
        val e = entry ?: return
        if (e.exchanges.isEmpty()) return
        val newSession = autoPlaySessionId + 1L
        autoPlaySessionId = newSession
        isAutoPlaying = true
        playTurnSequence(fromIndex.coerceIn(0, e.exchanges.lastIndex), newSession)
    }

    val activeLineIdx = remember(activeSpeechTag, convId) {
        val prefix = "tts_conv_${convId}_"
        if (activeSpeechTag.startsWith(prefix)) {
            activeSpeechTag.removePrefix(prefix).toIntOrNull() ?: -1
        } else {
            -1
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // Top App Bar (mirrors ListeningConversationScreen)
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
                    .testTag("listening_tts_conv_back_btn")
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
                    text = entry?.titleKorean ?: "Conversation",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                entry?.let { e ->
                    Text(
                        text = "${e.situationCategory} · ${e.speechLevel} · Built-in TTS",
                        fontSize = 12.sp,
                        color = MinimalTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val loadedEntry = entry
            if (loadedEntry != null && loadedEntry.exchanges.isNotEmpty()) {
                IconButton(
                    onClick = {
                        stopTtsPlayback()
                        dictationMode = !dictationMode
                        if (dictationMode) {
                            dictationLineIdx = currentTurnIdx.coerceIn(0, loadedEntry.exchanges.lastIndex)
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("listening_tts_conv_dictation_btn")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Listening dictation",
                        tint = if (dictationMode) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(21.dp)
                    )
                }

                IconButton(
                    onClick = {
                        val firstLine = loadedEntry.exchanges.firstOrNull()
                        SmartReviewStore.ensureQueued(
                            context = context,
                            id = "conv:${loadedEntry.id}",
                            type = "conversation",
                            korean = loadedEntry.titleKorean,
                            answer = loadedEntry.titleNepali,
                            secondary = firstLine?.korean ?: loadedEntry.titleEnglish
                        )
                        Toast.makeText(context, "Added to Smart Review", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("listening_tts_conv_review_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkAdd,
                        contentDescription = "Add to Smart Review",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }

        // Translation Visibility Controls Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = {
                    val next = !revealAll
                    revealAll = next
                    StudyProgressStore.putBoolean(context, "listening_tts_reveal_$convId", next)
                },
                shape = RoundedCornerShape(12.dp),
                color = if (revealAll) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("listening_tts_reveal_all_btn")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (revealAll) "Translations: All Shown" else "Tap Line to Reveal",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (revealAll) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                onClick = {
                    val next = !showEnglish
                    showEnglish = next
                    StudyProgressStore.putBoolean(context, "conv_show_en_$convId", next)
                },
                shape = RoundedCornerShape(12.dp),
                color = if (showEnglish) {
                    MaterialTheme.colorScheme.surfaceVariant
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(1.dp, MinimalBorderSubtle),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("listening_tts_toggle_en_btn")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (showEnglish) "EN On" else "EN Off",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                onClick = {
                    val next = !showNepali
                    showNepali = next
                    StudyProgressStore.putBoolean(context, "conv_show_ne_$convId", next)
                },
                shape = RoundedCornerShape(12.dp),
                color = if (showNepali) {
                    MaterialTheme.colorScheme.surfaceVariant
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(1.dp, MinimalBorderSubtle),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("listening_tts_toggle_ne_btn")
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (showNepali) "NE On" else "NE Off",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        // Main Dialogue Body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.TopCenter
        ) {
            val item = entry
            if (item == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
                }
            } else if (item.exchanges.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Conversation lines are not available.",
                        fontSize = 14.sp,
                        color = MinimalTextSecondary
                    )
                }
            } else {
                val scrollState = rememberNavScrollState("listening_tts_conv_scroll_$convId")
                val linePositions = remember(convId) { mutableMapOf<Int, Float>() }
                val onQuickSave = rememberQuickSaveHandler()

                LaunchedEffect(activeLineIdx) {
                    val y = linePositions[activeLineIdx]
                    if (y != null && activeLineIdx >= 0) {
                        scrollState.animateScrollTo((y - 120f).toInt().coerceAtLeast(0))
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    if (dictationMode) {
                        val safeIdx = dictationLineIdx.coerceIn(0, item.exchanges.lastIndex)
                        val targetEx = item.exchanges[safeIdx]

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
                                    text = "Turn ${safeIdx + 1} / ${item.exchanges.size}" +
                                        if (targetEx.speaker.isNotBlank()) " · ${targetEx.speaker}" else "",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MinimalTextSecondary
                                )
                                Surface(
                                    onClick = {
                                        KoreanVoiceRuntime.speakAtSpeed(
                                            context = context,
                                            text = targetEx.korean,
                                            speedOverride = ttsSpeed,
                                            highlightTag = "tts_dict_${item.id}_$safeIdx"
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("listening_tts_dictation_play_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Play line with TTS",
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
                                    .testTag("listening_tts_dictation_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        dictationChecked = true
                                        val ok = isDictationExactMatch(targetEx.korean, dictationInput)
                                        SmartReviewStore.recordResult(
                                            context = context,
                                            id = "tts_dict:${item.id}_$safeIdx",
                                            type = "dictation",
                                            korean = targetEx.korean,
                                            answer = targetEx.english.ifBlank { item.titleEnglish },
                                            rating = if (ok) ReviewRating.GOOD else ReviewRating.AGAIN,
                                            secondary = targetEx.speaker
                                        )
                                    },
                                    enabled = dictationInput.isNotBlank(),
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("listening_tts_dictation_check_btn")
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

                                if (safeIdx < item.exchanges.lastIndex) {
                                    TextButton(
                                        onClick = {
                                            KoreanVoiceRuntime.stopAudio()
                                            dictationLineIdx = safeIdx + 1
                                        },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text("Next")
                                    }
                                }
                                if (safeIdx > 0) {
                                    TextButton(
                                        onClick = {
                                            KoreanVoiceRuntime.stopAudio()
                                            dictationLineIdx = safeIdx - 1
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
                                    expected = targetEx.korean,
                                    typed = dictationInput
                                )
                                Text(
                                    text = targetEx.korean,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (targetEx.nepali.isNotBlank() && showNepali) {
                                    Text(
                                        text = targetEx.nepali,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (targetEx.english.isNotBlank() && showEnglish) {
                                    Text(
                                        text = targetEx.english,
                                        fontSize = 13.sp,
                                        color = MinimalTextSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        // Optional context header
                        if (item.contextNoteNepali.isNotBlank() || item.contextNoteEnglish.isNotBlank()) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (item.contextNoteNepali.isNotBlank() && showNepali) {
                                    Text(
                                        text = item.contextNoteNepali,
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (item.contextNoteEnglish.isNotBlank() && showEnglish) {
                                    Text(
                                        text = item.contextNoteEnglish,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = MinimalTextMuted
                                    )
                                }
                            }
                            HorizontalDivider(color = MinimalBorderSubtle.copy(alpha = 0.6f), thickness = 0.7.dp)
                        }

                        // Unified conversation lines
                        item.exchanges.forEachIndexed { index, ex ->
                            val hasTranslation = (showEnglish && ex.english.isNotBlank()) ||
                                (showNepali && ex.nepali.isNotBlank())
                            val showTranslation = hasTranslation && (revealAll || index in revealedLines)
                            val lineTag = "tts_conv_${item.id}_$index"
                            val isLineActive = activeLineIdx == index || activeSpeechTag == lineTag

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onGloballyPositioned { coords ->
                                        linePositions[index] = coords.positionInParent().y
                                    }
                                    .clip(RoundedCornerShape(10.dp))
                                    .quickSaveClickable(
                                        onClick = {
                                            if (hasTranslation && !revealAll) {
                                                revealedLines = if (index in revealedLines) {
                                                    revealedLines - index
                                                } else {
                                                    revealedLines + index
                                                }
                                            } else {
                                                currentTurnIdx = index
                                                stopTtsPlayback()
                                                KoreanVoiceRuntime.speakAtSpeed(
                                                    context = context,
                                                    text = ex.korean,
                                                    speedOverride = ttsSpeed,
                                                    highlightTag = lineTag
                                                )
                                            }
                                        },
                                        onLongClick = {
                                            onQuickSave(
                                                UniversalSavedItem(
                                                    id = "conv_line:${item.id}:$index",
                                                    sourceLabel = "Conversation · ${item.situationCategory}",
                                                    primaryKo = ex.korean,
                                                    meaningEn = ex.english,
                                                    meaningNe = ex.nepali,
                                                    extraNote = "${ex.speaker} (${ex.speechLevelTag})",
                                                    speakText = ex.korean,
                                                    routeKey = "conversation_detail:${item.id}"
                                                )
                                            )
                                        }
                                    )
                                    .padding(vertical = 6.dp, horizontal = 8.dp)
                                    .testTag("listening_tts_conv_line_$index"),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = if (ex.speaker.isNotBlank()) "${ex.speaker} :" else "",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 24.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .widthIn(min = 62.dp, max = 96.dp)
                                        .padding(end = 8.dp)
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = ex.korean,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 24.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (hasTranslation) {
                                        AnimatedContent(
                                            targetState = showTranslation,
                                            transitionSpec = {
                                                fadeIn(tween(180)) togetherWith fadeOut(tween(130))
                                            },
                                            label = "tts_conv_line_trans_$index"
                                        ) { revealed ->
                                            if (revealed) {
                                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    if (showNepali && ex.nepali.isNotBlank()) {
                                                        Text(
                                                            text = ex.nepali,
                                                            fontSize = 13.5.sp,
                                                            lineHeight = 19.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    if (showEnglish && ex.english.isNotBlank()) {
                                                        Text(
                                                            text = ex.english,
                                                            fontSize = 12.5.sp,
                                                            lineHeight = 18.sp,
                                                            color = MinimalTextSecondary
                                                        )
                                                    }
                                                }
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

                                IconButton(
                                    onClick = {
                                        if (isLineActive) {
                                            stopTtsPlayback()
                                        } else {
                                            currentTurnIdx = index
                                            stopTtsPlayback()
                                            KoreanVoiceRuntime.speakAtSpeed(
                                                context = context,
                                                text = ex.korean,
                                                speedOverride = ttsSpeed,
                                                highlightTag = lineTag
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("listening_tts_speak_line_$index")
                                ) {
                                    Icon(
                                        imageVector = if (isLineActive) {
                                            Icons.Default.Stop
                                        } else {
                                            Icons.AutoMirrored.Filled.VolumeUp
                                        },
                                        contentDescription = if (isLineActive) "Stop line" else "Speak line",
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

                        // Vocabulary notes below script
                        if (item.vocabulary.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                            Text(
                                text = "KEY VOCABULARY (${item.vocabulary.size})",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.6.sp,
                                color = MinimalTextMuted,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            item.vocabulary.forEach { v ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            stopTtsPlayback()
                                            KoreanVoiceRuntime.speakAtSpeed(
                                                context = context,
                                                text = v.korean,
                                                speedOverride = ttsSpeed
                                            )
                                        }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = v.korean,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        val meaningLine = listOfNotNull(
                                            v.nepali.takeIf { showNepali && it.isNotBlank() },
                                            v.english.takeIf { showEnglish && it.isNotBlank() }
                                        ).joinToString(" · ")
                                        if (meaningLine.isNotBlank()) {
                                            Text(
                                                text = meaningLine,
                                                fontSize = 13.sp,
                                                color = MinimalTextSecondary
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            stopTtsPlayback()
                                            KoreanVoiceRuntime.speakAtSpeed(
                                                context = context,
                                                text = v.korean,
                                                speedOverride = ttsSpeed
                                            )
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Speak vocabulary",
                                            tint = MinimalTextMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Grammar notes below vocabulary
                        if (item.grammarNotes.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                            Text(
                                text = "GRAMMAR NOTES (${item.grammarNotes.size})",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.6.sp,
                                color = MinimalTextMuted,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            item.grammarNotes.forEach { g ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = g.pattern,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = listOfNotNull(
                                            g.meaningNepali.takeIf { showNepali && it.isNotBlank() },
                                            g.meaningEnglish.takeIf { showEnglish && it.isNotBlank() }
                                        ).joinToString(" · "),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (showNepali && g.explanationNepali.isNotBlank()) {
                                        Text(
                                            text = g.explanationNepali,
                                            fontSize = 12.5.sp,
                                            lineHeight = 18.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        PersonalNoteSection(noteKey = "conversation:${item.id}")
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        // Pinned Inbuilt TTS Conversation Player Controls (mirrors ListeningConversationScreen)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            val loadedEntry = entry
            val totalTurns = loadedEntry?.exchanges?.size ?: 0
            val activeSpeakingTurn = if (activeLineIdx >= 0) activeLineIdx else currentTurnIdx

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isAutoPlaying || activeLineIdx >= 0) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isAutoPlaying || activeLineIdx >= 0) {
                                Icons.Default.GraphicEq
                            } else {
                                Icons.Default.RecordVoiceOver
                            },
                            contentDescription = null,
                            tint = if (isAutoPlaying || activeLineIdx >= 0) {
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
                            text = loadedEntry?.titleKorean ?: "Built-in Korean TTS",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val speakerHint = loadedEntry?.exchanges?.getOrNull(activeSpeakingTurn)?.speaker
                            ?.takeIf { it.isNotBlank() }
                        Text(
                            text = when {
                                isAutoPlaying && totalTurns > 0 ->
                                    "Playing Turn ${activeSpeakingTurn + 1} / $totalTurns" +
                                        (speakerHint?.let { " · $it" } ?: "")
                                activeLineIdx >= 0 && totalTurns > 0 ->
                                    "Speaking Turn ${activeLineIdx + 1} / $totalTurns"
                                totalTurns > 0 ->
                                    "Inbuilt TTS · $totalTurns turns"
                                else ->
                                    "Loading conversation..."
                            },
                            fontSize = 11.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Speed Controls (0.75x, 1.0x, 1.25x)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "TTS Speed",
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
                                0.75f -> ttsSpeed < 0.9f
                                1.25f -> ttsSpeed > 1.1f
                                else -> ttsSpeed in 0.9f..1.1f
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        ttsSpeed = speedVal
                                        if (isAutoPlaying) {
                                            startSequentialPlayback(currentTurnIdx)
                                        }
                                    }
                                    .testTag("listening_tts_speed_${label.replace(".", "_")}")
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

                val maxTurnIndex = (totalTurns - 1).coerceAtLeast(0)
                val maxTurnFloat = (totalTurns - 1).coerceAtLeast(1).toFloat()
                val displayedTurnIdx = if (isDraggingSlider) {
                    sliderDragValue.roundToInt().coerceIn(0, maxTurnIndex)
                } else {
                    activeSpeakingTurn.coerceIn(0, maxTurnIndex)
                }
                Slider(
                    value = if (isDraggingSlider) {
                        sliderDragValue.coerceIn(0f, maxTurnFloat)
                    } else {
                        activeSpeakingTurn.coerceIn(0, maxTurnIndex).toFloat()
                    },
                    onValueChange = { newVal ->
                        isDraggingSlider = true
                        sliderDragValue = newVal
                    },
                    onValueChangeFinished = {
                        val nextIdx = sliderDragValue.roundToInt().coerceIn(0, maxTurnIndex)
                        isDraggingSlider = false
                        currentTurnIdx = nextIdx
                        if (isAutoPlaying) {
                            startSequentialPlayback(nextIdx)
                        }
                    },
                    valueRange = 0f..maxTurnFloat,
                    enabled = totalTurns > 1,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("listening_tts_turn_slider")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (totalTurns > 0) "Turn ${displayedTurnIdx + 1}" else "Turn 0",
                        fontSize = 11.sp,
                        color = MinimalTextSecondary
                    )
                    Text(
                        text = if (totalTurns > 0) "$totalTurns turns" else "--",
                        fontSize = 11.sp,
                        color = MinimalTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val next = !revealAll
                            revealAll = next
                            StudyProgressStore.putBoolean(context, "listening_tts_reveal_$convId", next)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("listening_tts_quick_translate_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = if (revealAll) "Hide all translations" else "Show all translations",
                            tint = if (revealAll) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            if (totalTurns <= 0) return@IconButton
                            val prevIdx = (currentTurnIdx - 1).coerceAtLeast(0)
                            currentTurnIdx = prevIdx
                            if (isAutoPlaying) {
                                startSequentialPlayback(prevIdx)
                            } else {
                                val line = loadedEntry?.exchanges?.getOrNull(prevIdx) ?: return@IconButton
                                KoreanVoiceRuntime.speakAtSpeed(
                                    context = context,
                                    text = line.korean,
                                    speedOverride = ttsSpeed,
                                    highlightTag = "tts_conv_${convId}_$prevIdx"
                                )
                            }
                        },
                        enabled = totalTurns > 0 && currentTurnIdx > 0,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("listening_tts_prev_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "Previous turn",
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    FilledIconButton(
                        onClick = {
                            if (isAutoPlaying) {
                                stopTtsPlayback()
                            } else if (totalTurns > 0) {
                                startSequentialPlayback(currentTurnIdx)
                            }
                        },
                        enabled = totalTurns > 0,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("listening_tts_play_btn")
                    ) {
                        Icon(
                            imageVector = if (isAutoPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = if (isAutoPlaying) "Stop conversation TTS" else "Play conversation with TTS",
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            if (totalTurns <= 0) return@IconButton
                            val nextIdx = (currentTurnIdx + 1).coerceAtMost(totalTurns - 1)
                            currentTurnIdx = nextIdx
                            if (isAutoPlaying) {
                                startSequentialPlayback(nextIdx)
                            } else {
                                val line = loadedEntry?.exchanges?.getOrNull(nextIdx) ?: return@IconButton
                                KoreanVoiceRuntime.speakAtSpeed(
                                    context = context,
                                    text = line.korean,
                                    speedOverride = ttsSpeed,
                                    highlightTag = "tts_conv_${convId}_$nextIdx"
                                )
                            }
                        },
                        enabled = totalTurns > 0 && currentTurnIdx < totalTurns - 1,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("listening_tts_next_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next turn",
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    IconButton(
                        onClick = { isLooping = !isLooping },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("listening_tts_loop_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = if (isLooping) "Loop on" else "Loop off",
                            tint = if (isLooping) {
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
