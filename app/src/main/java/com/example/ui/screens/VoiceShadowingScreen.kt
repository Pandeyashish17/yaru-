package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.HomeWorkspaceStore
import com.example.data.ShadowingCategory
import com.example.data.ShadowingPassage
import com.example.data.ShadowingPassagesRepository
import com.example.ui.components.depthScrollItem
import com.example.ui.components.depthScrollViewport
import com.example.ui.components.pressScale
import com.example.ui.components.rememberDepthScrollViewport
import com.example.ui.components.rememberNavScrollState
import com.example.ui.components.rememberNavState
import com.example.util.KoreanVoiceRuntime
import com.example.util.VoiceShadowingRecorder

@Composable
fun VoiceShadowingScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val voiceState by KoreanVoiceRuntime.uiState.collectAsStateWithLifecycle()
    val activeSpeechTag by KoreanVoiceRuntime.activeSpeechTag.collectAsStateWithLifecycle()
    val recorder = remember { VoiceShadowingRecorder(context) }
    val recorderState by recorder.state.collectAsStateWithLifecycle()

    var selectedCategory by remember { mutableStateOf(ShadowingCategory.ALL) }
    var currentPassage by remember {
        val lastId = ShadowingPassagesRepository.getLastPassageId(context)
        val initial = lastId?.let { ShadowingPassagesRepository.getPassageById(it) }
            ?: ShadowingPassagesRepository.getRandomPassage(ShadowingCategory.ALL)
        mutableStateOf(initial)
    }
    var practicedIds by remember {
        mutableStateOf(ShadowingPassagesRepository.getPracticedIds(context))
    }

    val speedOptions = remember { listOf(0.7f, 0.85f, 1.0f, 1.2f) }
    var selectedSpeed by remember {
        val current = voiceState.speakingSpeed
        val closest = speedOptions.minByOrNull { kotlin.math.abs(it - current) } ?: 1.0f
        mutableFloatStateOf(closest)
    }
    var loopEnabled by remember { mutableStateOf(false) }
    var showBrowseSheet by remember { mutableStateOf(false) }
    var showTranslationDialog by remember { mutableStateOf(false) }
    var micPermissionDenied by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        HomeWorkspaceStore.recordActivity(
            context = context,
            id = "mod_shadowing",
            title = "Voice Shadowing",
            subtitle = currentPassage.title,
            routeKey = "voice_shadowing"
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            micPermissionDenied = false
            recorder.startRecording()
            practicedIds = ShadowingPassagesRepository.markPracticed(context, currentPassage.id)
        } else {
            micPermissionDenied = true
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            recorder.release()
            KoreanVoiceRuntime.stopAudio()
        }
    }

    var hasMovedPassage by remember { mutableStateOf(false) }
    val loadPassage: (ShadowingPassage) -> Unit = { next ->
        recorder.stopPlayback()
        if (recorderState.isRecording) recorder.stopRecording()
        KoreanVoiceRuntime.stopAudio()
        recorder.clearError()
        showTranslationDialog = false
        currentPassage = next
        hasMovedPassage = true
        ShadowingPassagesRepository.saveLastPassageId(context, next.id)
    }

    val nextRandom: (Boolean) -> Unit = { markDone ->
        if (markDone) {
            practicedIds = ShadowingPassagesRepository.markPracticed(context, currentPassage.id)
        }
        loadPassage(
            ShadowingPassagesRepository.getRandomPassage(
                category = selectedCategory,
                excludeId = currentPassage.id
            )
        )
    }

    val cycleSpeed: () -> Unit = {
        val idx = speedOptions.indexOfFirst { kotlin.math.abs(it - selectedSpeed) < 0.03f }
        val next = speedOptions[(idx + 1) % speedOptions.size]
        selectedSpeed = next
        KoreanVoiceRuntime.setSpeakingSpeed(context, next)
    }

    val toggleModel: () -> Unit = {
        if (voiceState.isSpeaking) {
            KoreanVoiceRuntime.stopAudio()
        } else {
            recorder.stopPlayback()
            if (recorderState.isRecording) recorder.stopRecording()
            KoreanVoiceRuntime.speakAtSpeed(
                context = context,
                text = currentPassage.korean,
                speedOverride = selectedSpeed,
                highlightTag = "shadow_${currentPassage.id}",
                loop = loopEnabled
            )
        }
    }

    val toggleRecord: () -> Unit = {
        if (recorderState.isRecording) {
            recorder.stopRecording()
        } else {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                micPermissionDenied = false
                recorder.startRecording()
                practicedIds = ShadowingPassagesRepository.markPracticed(context, currentPassage.id)
            } else {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val reduceMotion = com.example.ui.components.LocalReduceMotion.current
    val micPulse = if (recorderState.isRecording && !reduceMotion) {
        val pulseTransition = rememberInfiniteTransition(label = "mic_pulse")
        pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mic_pulse_scale"
        ).value
    } else {
        1f
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Minimal Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("voice_shadowing_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }

            Text(
                text = "Voice Shadowing",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = {
                    val nextLoop = !loopEnabled
                    loopEnabled = nextLoop
                    KoreanVoiceRuntime.setLooping(nextLoop)
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("voice_shadowing_loop_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Repeat,
                    contentDescription = if (loopEnabled) "Loop on" else "Loop off",
                    tint = if (loopEnabled) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            IconButton(
                onClick = { showBrowseSheet = true },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("voice_shadowing_search_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search passages",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }

            IconButton(
                onClick = { nextRandom(false) },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("voice_shadowing_random_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = "Random passage",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Clean Category Row (no noisy counts)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShadowingCategory.entries.forEach { category ->
                val selected = category == selectedCategory
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            selectedCategory = category
                            if (category != ShadowingCategory.ALL && currentPassage.category != category) {
                                loadPassage(ShadowingPassagesRepository.getRandomPassage(category))
                            }
                        }
                        .testTag("shadow_cat_${category.name.lowercase()}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Text(
                            text = category.label,
                            fontSize = 12.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.8.dp)

        // Calm, Open Passage Area
        val passageScrollState = rememberNavScrollState("voice_shadowing_scroll_${currentPassage.id}")
        var lastPassageId by rememberNavState("voice_shadowing_last_passage_id") { currentPassage.id }
        val activeShadowTag = "shadow_${currentPassage.id}"
        LaunchedEffect(currentPassage.id) {
            if (lastPassageId != currentPassage.id) {
                lastPassageId = currentPassage.id
                passageScrollState.scrollTo(0)
            }
        }

        val passageDepthHost = rememberDepthScrollViewport(passageScrollState)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp)
                    .depthScrollViewport(passageDepthHost)
                    .verticalScroll(passageScrollState)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                if (!hasMovedPassage) {
                    SectionIntroCard(
                        spec = SectionIntroSpec(
                            summaryNepali = "कोरियाली आवाज सुन्दै सँगसँगै दोहोर्‍याएर बोल्ने अभ्यास हो। पहिले सुन्नुहोस्, त्यसपछि प्ले गरेर सँगै बोल्नुहोस् र आफ्नो आवाज रेकर्ड गरी तुलना गर्नुहोस्।",
                            testTag = "voice_shadowing_intro_card"
                        ),
                        modifier = Modifier.depthScrollItem(passageDepthHost)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                AnimatedContent(
                    targetState = currentPassage,
                    transitionSpec = {
                        fadeIn(tween(220)) togetherWith fadeOut(tween(140))
                    },
                    label = "shadow_passage_fade"
                ) { passage ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollItem(passageDepthHost),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = buildString {
                                    append("#${passage.number}")
                                    append("  ·  ")
                                    append(passage.countryTag ?: passage.category.label)
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedButton(
                                onClick = { showTranslationDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("voice_shadowing_translation_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Translate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Translation",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        Text(
                            text = passage.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            lineHeight = 25.sp,
                            modifier = Modifier.depthScrollItem(passageDepthHost)
                        )

                        Text(
                            text = passage.korean,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onBackground,
                            lineHeight = 34.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollItem(passageDepthHost)
                                .padding(vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Ultra-Clean Bottom Bar
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 0.8.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val isActiveAudio = recorderState.isRecording || recorderState.isPlaying || voiceState.isSpeaking
            val durationMs = when {
                recorderState.isRecording -> recorderState.recordingDurationMs
                recorderState.isPlaying -> recorderState.playbackPositionMs
                recorderState.hasRecording -> recorderState.playbackDurationMs
                else -> 0L
            }
            val playProgress = if (recorderState.playbackDurationMs > 0L) {
                (recorderState.playbackPositionMs.toFloat() / recorderState.playbackDurationMs.toFloat())
                    .coerceIn(0f, 1f)
            } else 0f

            if (isActiveAudio || recorderState.hasRecording) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiveShadowWaveform(
                        isRecording = recorderState.isRecording,
                        isPlayingVoice = recorderState.isPlaying,
                        isSpeakingModel = voiceState.isSpeaking,
                        amplitudeLevel = recorderState.amplitudeLevel,
                        playbackProgress = playProgress,
                        modifier = Modifier
                            .weight(1f)
                            .height(22.dp)
                    )
                    if (durationMs > 0L) {
                        Text(
                            text = formatShadowDuration(durationMs),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (recorderState.hasRecording && !recorderState.isRecording) {
                        IconButton(
                            onClick = { recorder.deleteRecording() },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("voice_shadowing_delete_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear recording",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            val errorText = when {
                micPermissionDenied -> "Allow microphone access to record."
                recorderState.errorMessage != null -> recorderState.errorMessage
                else -> null
            }
            if (errorText != null) {
                Text(
                    text = errorText,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // Simple 3-Control Studio Row: Model | Record | My Voice
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Model Listen + tiny speed label underneath (tap speed text to cycle)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = if (voiceState.isSpeaking) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.background
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .clickable(onClick = toggleModel)
                            .testTag("voice_shadowing_listen_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (voiceState.isSpeaking) {
                                    Icons.Default.Stop
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                },
                                contentDescription = if (voiceState.isSpeaking) "Stop" else "Listen",
                                tint = if (voiceState.isSpeaking) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onBackground
                                },
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = cycleSpeed)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (selectedSpeed == 1.0f) "1×" else "${selectedSpeed}×",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Center Big Mic / Stop
                val recordInteraction = remember { MutableInteractionSource() }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(64.dp)
                            .graphicsLayer {
                                val s = if (recorderState.isRecording) micPulse else 1f
                                scaleX = s
                                scaleY = s
                            }
                            .pressScale(recordInteraction, pressedScale = 0.92f)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = recordInteraction,
                                indication = null,
                                onClick = toggleRecord
                            )
                            .testTag("voice_shadowing_record_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (recorderState.isRecording) Icons.Default.Stop else Icons.Default.Mic,
                                contentDescription = if (recorderState.isRecording) "Stop recording" else "Record",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (recorderState.isRecording) "Stop" else "Record",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Play My Voice
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = if (recorderState.isPlaying) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.background
                        },
                        border = BorderStroke(
                            1.dp,
                            if (recorderState.hasRecording) {
                                MaterialTheme.colorScheme.outline
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .clickable(enabled = recorderState.hasRecording) {
                                recorder.togglePlayback()
                            }
                            .testTag("voice_shadowing_play_my_voice_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (recorderState.isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = if (recorderState.isPlaying) "Stop playback" else "Play my voice",
                                tint = when {
                                    recorderState.isPlaying -> MaterialTheme.colorScheme.onPrimary
                                    recorderState.hasRecording -> MaterialTheme.colorScheme.onBackground
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                },
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Mine",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Quiet Next Random Button
            OutlinedButton(
                onClick = {
                    IntroAutoHideBus.dismissPermanently(context, "voice_shadowing_intro_card")
                    IntroAutoHideBus.notifyNextClicked()
                    nextRandom(true)
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .height(48.dp)
                    .testTag("voice_shadowing_next_random_btn")
            ) {
                Text(
                    text = "Next Passage",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }

    if (showTranslationDialog) {
        AlertDialog(
            onDismissRequest = { showTranslationDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface,
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Translation",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = currentPassage.title,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            text = {
                val transScroll = rememberScrollState()
                val transDepthHost = rememberDepthScrollViewport(transScroll)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .depthScrollViewport(transDepthHost)
                        .verticalScroll(transScroll),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.depthScrollItem(transDepthHost),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "ENGLISH",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = currentPassage.english,
                            fontSize = 15.sp,
                            lineHeight = 23.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("voice_shadowing_translation_english_text")
                        )
                    }
                    if (currentPassage.nepali.isNotBlank()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Column(
                            modifier = Modifier.depthScrollItem(transDepthHost),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "नेपाली (NEPALI)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = currentPassage.nepali,
                                fontSize = 14.5.sp,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("voice_shadowing_translation_nepali_text")
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showTranslationDialog = false },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("voice_shadowing_translation_close_btn")
                ) {
                    Text("Close")
                }
            },
            modifier = Modifier.testTag("voice_shadowing_translation_dialog")
        )
    }

    if (showBrowseSheet) {
        ShadowingBrowseSheet(
            selectedCategory = selectedCategory,
            practicedIds = practicedIds,
            onSelectPassage = { picked ->
                loadPassage(picked)
                showBrowseSheet = false
            },
            onDismiss = { showBrowseSheet = false }
        )
    }
}
