package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ConversationCollectionEntry
import com.example.data.ConversationCollectionsRepository
import com.example.data.HomeWorkspaceStore
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.ui.GrammarViewModel
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.PersonalNoteSection
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.depthScrollItem
import com.example.ui.components.depthScrollViewport
import com.example.ui.components.pressScale
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberDepthScrollViewport
import com.example.ui.components.rememberNavLazyListState
import com.example.ui.components.rememberNavScrollState
import com.example.ui.components.rememberNavState
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.KoreanVoiceRuntime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun ConversationCollectionsScreen(
    onBackClick: () -> Unit,
    onOpenConversation: (convId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler { onBackClick() }

    var rawQuery by rememberNavState("conv_collections_raw_query") { "" }
    var debouncedQuery by rememberNavState("conv_collections_debounced_query") { "" }
    var selectedLevel by rememberNavState("conv_collections_level") { "All" }

    LaunchedEffect(Unit) {
        HomeWorkspaceStore.recordActivity(
            context = context,
            id = "mod_conversation_collections",
            title = "Conversation Collections",
            subtitle = "",
            routeKey = "conversation_collections"
        )
    }

    LaunchedEffect(rawQuery) {
        if (rawQuery.isBlank()) {
            debouncedQuery = ""
        } else if (rawQuery.trim() != debouncedQuery) {
            delay(200L)
            debouncedQuery = rawQuery.trim()
        }
    }

    val allEntries by produceState<List<ConversationCollectionEntry>?>(initialValue = null, context) {
        value = ConversationCollectionsRepository.loadAll(context)
    }

    val visibleEntries = remember(allEntries, selectedLevel, debouncedQuery) {
        allEntries?.let { list ->
            ConversationCollectionsRepository.filterEntries(list, selectedLevel, debouncedQuery)
        }
    }

    val listState = rememberNavLazyListState(
        key = "conv_collections_list",
        isReady = allEntries != null,
        itemCount = visibleEntries?.size ?: 0
    )
    var lastFilterKey by rememberNavState("conv_collections_last_filter_key") { "$selectedLevel|$debouncedQuery" }
    LaunchedEffect(selectedLevel, debouncedQuery) {
        val currentKey = "$selectedLevel|$debouncedQuery"
        if (lastFilterKey != currentKey) {
            lastFilterKey = currentKey
            listState.scrollToItem(0)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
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
                    .testTag("conv_collections_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Conversation Collections",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "실전 한국어 대화 · 17",
                    fontSize = 11.5.sp,
                    color = MinimalTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        OutlinedTextField(
            value = rawQuery,
            onValueChange = { rawQuery = it },
            singleLine = true,
            placeholder = { Text("Search conversations, situations, or words...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (rawQuery.isNotEmpty()) {
                    IconButton(onClick = { rawQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("conv_collections_search_input")
        )

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("conv_level_filter_row"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = ConversationCollectionsRepository.speechLevelOptions,
                key = { it }
            ) { option ->
                val isSelected = selectedLevel == option
                val tagKey = option.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                val chipInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = {
                        selectedLevel = option
                    },
                    interactionSource = chipInteraction,
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .pressScale(chipInteraction, pressedScale = 0.94f)
                        .testTag("conv_level_filter_$tagKey")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = option,
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)

        val entries = visibleEntries
        when {
            entries == null -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
                }
            }
            entries.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching conversations.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                            .testTag("conv_list"),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        itemsIndexed(
                            items = entries,
                            key = { _, item -> item.id }
                        ) { idx, item ->
                            val rowInteraction = remember { MutableInteractionSource() }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, item.id)
                                    .subtleScrollSpring(key = "conv_${item.id}")
                                    .pressScale(rowInteraction, pressedScale = 0.95f)
                                    .clickable(
                                        interactionSource = rowInteraction,
                                        indication = LocalIndication.current
                                    ) { onOpenConversation(item.id) }
                                    .padding(horizontal = 18.dp, vertical = 14.dp)
                                    .testTag("conv_item_${item.id}")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${item.situationNumber}. ${item.situationCategory}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MinimalTextMuted,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${item.speechLevel} · ${item.level} · ${item.exchanges.size} turns",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.titleKorean,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    lineHeight = 22.sp
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = item.titleNepali,
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 19.sp
                                )
                                if (item.titleEnglish.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.titleEnglish,
                                        fontSize = 12.5.sp,
                                        color = MinimalTextSecondary,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                            if (idx < entries.lastIndex) {
                                HorizontalDivider(
                                    color = MinimalBorderSubtle.copy(alpha = 0.55f),
                                    thickness = 0.7.dp,
                                    modifier = Modifier.padding(horizontal = 18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConversationDetailScreen(
    convId: String,
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    BackHandler {
        KoreanVoiceRuntime.stopAudio()
        onBackClick()
    }

    DisposableEffect(Unit) {
        onDispose { KoreanVoiceRuntime.stopAudio() }
    }

    val entry by produceState<ConversationCollectionEntry?>(initialValue = null, convId) {
        value = ConversationCollectionsRepository.findById(context, convId)
    }
    val activeSpeechTag by KoreanVoiceRuntime.activeSpeechTag.collectAsStateWithLifecycle()

    var showEnglish by remember(convId) {
        mutableStateOf(StudyProgressStore.getBoolean(context, "conv_show_en_$convId", true))
    }
    var showNepali by remember(convId) {
        mutableStateOf(StudyProgressStore.getBoolean(context, "conv_show_ne_$convId", true))
    }
    var slowAudio by remember { mutableStateOf(false) }

    LaunchedEffect(entry) {
        val e = entry ?: return@LaunchedEffect
        HomeWorkspaceStore.recordActivity(
            context = context,
            id = "conv_${e.id}",
            title = e.titleKorean.take(28),
            subtitle = e.speechLevel,
            routeKey = "conversation_detail:${e.id}"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    KoreanVoiceRuntime.stopAudio()
                    onBackClick()
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("conv_detail_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry?.situationCategory ?: "Conversation",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                entry?.let { e ->
                    Text(
                        text = "${e.speechLevel} · ${e.level}",
                        fontSize = 11.5.sp,
                        color = MinimalTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)

        val item = entry
        if (item == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
            }
        } else {
            val allTag = "conv_all_${item.id}"
            val isSpeakingAll = activeSpeechTag == allTag
            val onQuickSave = rememberQuickSaveHandler()

            val detailScrollState = rememberNavScrollState("conv_detail_scroll_${item.id}")
            val detailDepthHost = rememberDepthScrollViewport(detailScrollState)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .depthScrollViewport(detailDepthHost)
                        .verticalScroll(detailScrollState)
                        .padding(bottom = 28.dp)
                ) {
                    // Header overview
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollItem(detailDepthHost)
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.titleKorean,
                            fontSize = 19.sp,
                            lineHeight = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = item.titleNepali,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = item.titleEnglish,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = MinimalTextSecondary
                        )
                        if (item.contextNoteNepali.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.contextNoteNepali,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (item.contextNoteEnglish.isNotBlank()) {
                            Text(
                                text = item.contextNoteEnglish,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = MinimalTextMuted
                            )
                        }
                    }

                    // Audio & translation control bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollItem(detailDepthHost)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (isSpeakingAll) {
                                    KoreanVoiceRuntime.stopAudio()
                                } else {
                                    val fullScript = item.exchanges.joinToString(". ") { it.korean }
                                    KoreanVoiceRuntime.speakAtSpeed(
                                        context = context,
                                        text = fullScript,
                                        speedOverride = if (slowAudio) 0.78f else 1.0f,
                                        highlightTag = allTag
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("conv_listen_all_btn")
                        ) {
                            Icon(
                                imageVector = if (isSpeakingAll) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isSpeakingAll) "Stop" else "Listen All", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { slowAudio = !slowAudio },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("conv_speed_toggle_btn")
                        ) {
                            Text(if (slowAudio) "0.8x" else "1.0x", fontSize = 12.5.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                val next = !showEnglish
                                showEnglish = next
                                StudyProgressStore.putBoolean(context, "conv_show_en_$convId", next)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("conv_toggle_english_btn")
                        ) {
                            Text(if (showEnglish) "EN On" else "EN Off", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                val next = !showNepali
                                showNepali = next
                                StudyProgressStore.putBoolean(context, "conv_show_ne_$convId", next)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("conv_toggle_nepali_btn")
                        ) {
                            Text(if (showNepali) "NE On" else "NE Off", fontSize = 12.sp)
                        }
                    }

                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)

                    // Exchanges section
                    Text(
                        text = "CONVERSATION (${item.exchanges.size} EXCHANGES)",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp,
                        color = MinimalTextMuted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollItem(detailDepthHost)
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    )

                    item.exchanges.forEachIndexed { idx, ex ->
                        val turnTag = "conv_${item.id}_$idx"
                        val isSpeakingTurn = activeSpeechTag == turnTag
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollItem(detailDepthHost)
                                .quickSaveClickable(
                                    onClick = {
                                        KoreanVoiceRuntime.speakAtSpeed(
                                            context = context,
                                            text = ex.korean,
                                            speedOverride = if (slowAudio) 0.78f else 1.0f,
                                            highlightTag = turnTag
                                        )
                                    },
                                    onLongClick = {
                                        onQuickSave(
                                            UniversalSavedItem(
                                                id = "conv_line:${item.id}:$idx",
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
                                .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 12.dp)
                                .testTag("conv_exchange_row_$idx"),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (ex.roleNepali.isNotBlank()) "${ex.speaker} · ${ex.roleNepali}" else ex.speaker,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (ex.speechLevelTag.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                        ) {
                                            Text(
                                                text = ex.speechLevelTag,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = ex.korean,
                                    fontSize = 16.sp,
                                    lineHeight = 23.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val reduceMotion = LocalReduceMotion.current
                                AnimatedVisibility(
                                    visible = showNepali && ex.nepali.isNotBlank(),
                                    enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                                    exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
                                ) {
                                    Text(
                                        text = ex.nepali,
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                AnimatedVisibility(
                                    visible = showEnglish && ex.english.isNotBlank(),
                                    enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                                    exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
                                ) {
                                    Text(
                                        text = ex.english,
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.sp,
                                        color = MinimalTextSecondary,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    if (isSpeakingTurn) {
                                        KoreanVoiceRuntime.stopAudio()
                                    } else {
                                        KoreanVoiceRuntime.speakAtSpeed(
                                            context = context,
                                            text = ex.korean,
                                            speedOverride = if (slowAudio) 0.78f else 1.0f,
                                            highlightTag = turnTag
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("conv_speak_exchange_$idx")
                            ) {
                                Icon(
                                    imageVector = if (isSpeakingTurn) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = if (isSpeakingTurn) "Stop" else "Listen to line",
                                    tint = if (isSpeakingTurn) MaterialTheme.colorScheme.primary else MinimalTextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        HorizontalDivider(
                            color = MinimalBorderSubtle.copy(alpha = 0.45f),
                            thickness = 0.6.dp,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                    }

                    // Important Vocabulary Section
                    if (item.vocabulary.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "IMPORTANT VOCABULARY (${item.vocabulary.size})",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp,
                            color = MinimalTextMuted,
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollItem(detailDepthHost)
                                .padding(horizontal = 18.dp, vertical = 8.dp)
                                .testTag("conv_vocab_section")
                        )
                        item.vocabulary.forEachIndexed { vIdx, v ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollItem(detailDepthHost)
                                    .quickSaveClickable(
                                        onClick = { viewModel.speakKorean(v.korean) },
                                        onLongClick = {
                                            onQuickSave(
                                                UniversalSavedItem(
                                                    id = "conv_vocab:${item.id}:$vIdx",
                                                    sourceLabel = "Conversation Vocab",
                                                    primaryKo = v.korean,
                                                    meaningEn = v.english,
                                                    meaningNe = v.nepali,
                                                    extraNote = v.note,
                                                    routeKey = "conversation_detail:${item.id}"
                                                )
                                            )
                                        }
                                    )
                                    .padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = v.korean,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${v.nepali} · ${v.english}",
                                        fontSize = 13.sp,
                                        color = MinimalTextSecondary,
                                        lineHeight = 18.sp
                                    )
                                    if (v.note.isNotBlank()) {
                                        Text(
                                            text = v.note,
                                            fontSize = 12.sp,
                                            color = MinimalTextMuted,
                                            lineHeight = 17.sp
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { viewModel.speakKorean(v.korean) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Listen to vocabulary",
                                        tint = MinimalTextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            HorizontalDivider(
                                color = MinimalBorderSubtle.copy(alpha = 0.4f),
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                        }
                    }

                    // Grammar & Expression Explanations Section
                    if (item.grammarNotes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "GRAMMAR & EXPRESSIONS (${item.grammarNotes.size})",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp,
                            color = MinimalTextMuted,
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollItem(detailDepthHost)
                                .padding(horizontal = 18.dp, vertical = 8.dp)
                                .testTag("conv_grammar_section")
                        )
                        item.grammarNotes.forEachIndexed { gIdx, g ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollItem(detailDepthHost)
                                    .padding(horizontal = 18.dp, vertical = 10.dp)
                                    .testTag("conv_grammar_item_$gIdx"),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = g.pattern,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (g.speechLevelTag.isNotBlank()) {
                                        Text(
                                            text = g.speechLevelTag,
                                            fontSize = 11.sp,
                                            color = MinimalTextMuted
                                        )
                                    }
                                }
                                Text(
                                    text = "${g.meaningNepali} · ${g.meaningEnglish}",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = g.explanationNepali,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (g.exampleKorean.isNotBlank()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { viewModel.speakKorean(g.exampleKorean) }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "उदाहरण: ${g.exampleKorean}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            if (g.exampleNepali.isNotBlank()) {
                                                Text(
                                                    text = g.exampleNepali,
                                                    fontSize = 12.sp,
                                                    color = MinimalTextMuted
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { viewModel.speakKorean(g.exampleKorean) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "Listen to example",
                                                tint = MinimalTextMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(
                                color = MinimalBorderSubtle.copy(alpha = 0.4f),
                                thickness = 0.5.dp,
                                modifier = Modifier.padding(horizontal = 18.dp)
                            )
                        }
                    }

                    PersonalNoteSection(
                        noteKey = "conversation:${item.id}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollItem(detailDepthHost)
                            .padding(horizontal = 18.dp)
                    )
                }
            }
        }
    }
}
