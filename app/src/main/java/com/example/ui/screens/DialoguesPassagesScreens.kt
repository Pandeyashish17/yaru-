package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DialoguePassageEntry
import com.example.data.OthersContentLoader
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.ui.GrammarViewModel
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.depthScrollItem
import com.example.ui.components.depthScrollViewport
import com.example.ui.components.rememberDepthScrollViewport
import com.example.ui.components.pressScale
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.rememberNavState
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.rememberPersistentScrollState
import com.example.ui.theme.MasteredGreen
import com.example.ui.theme.MasteredGreenBg
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DialoguesPassagesListScreen(
    onOpenItem: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val items by produceState<List<DialoguePassageEntry>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadDialoguesPassages(context) }
    }

    val tabs = listOf("all" to "All", "dialogue" to "Dialogues", "passage" to "Passages")
    var selectedType by rememberNavState("dp_filter_type") { "all" }

    val filtered = remember(items, selectedType) {
        val list = items ?: return@remember emptyList()
        if (selectedType == "all") list else list.filter { it.type == selectedType }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Dialogues & Passages",
            onBackClick = onBackClick,
            backTestTag = "dialogues_list_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEach { (key, label) ->
                val isSelected = selectedType == key
                val tabInteraction = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .pressScale(tabInteraction, pressedScale = 0.94f)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(
                            interactionSource = tabInteraction,
                            indication = LocalIndication.current
                        ) {
                            selectedType = key
                        }
                        .testTag("dp_filter_$key")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (items == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            val listState = rememberPersistentLazyListState(
                key = "dp_list_$selectedType",
                isReady = items != null,
                itemCount = filtered.size + 1
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item(key = "dp_intro") {
                        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "dp_intro")) {
                            SectionIntroCard(
                                spec = SectionIntroSpec(
                                    summaryNepali = "वास्तविक जीवनमा कोरियाली मान्छेहरू कसरी कुराकानी गर्छन् (Dialogues — 대화) र EPS-TOPIK परीक्षामा आउने लामा अनुच्छेदहरू (Reading Passages — 지문) कसरी पढेर बुझ्ने भन्ने अभ्यास यहाँ छ। हरेक लाइनमा थिचेर आवाज सुन्न र नेपाली अनुवाद मिलाएर बुझ्न सकिन्छ।",
                                    examples = listOf(
                                        SectionIntroExample("대화 (Dialogue — संवाद)", "पसल, रेस्टुरेन्ट, अस्पताल वा कम्पनीमा दुईजनाबीचको स्वाभाविक कुराकानी।"),
                                        SectionIntroExample("지문 (Reading Passage)", "EPS-TOPIK परीक्षामा जस्तै छोटो र लामो अनुच्छेद पढ्ने अभ्यास।"),
                                        SectionIntroExample("Tap line → अडियो सुन्नुहोस्", "उच्चारण, गति र बोल्ने लय राम्ररी सुन्दै सँगै दोहोर्‍याउनुहोस्।"),
                                        SectionIntroExample("नेपाली अनुवाद हेर्नुहोस्", "अप्ठ्यारा वाक्य र Grammar को पूरा अर्थ नेपालीमा मिलाएर बुझ्नुहोस्।")
                                    ),
                                    testTag = "dialogues_passages_intro_card"
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }

                    itemsIndexed(filtered, key = { _, item -> item.id }) { index, item ->
                        Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, item.id)) {
                            MinimalListNavigationRow(
                                title = "${index + 1}. ${item.title}",
                                secondary = item.titleNepali,
                                testTag = "dp_item_${item.id}",
                                colorIndex = index,
                                onClick = { onOpenItem(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DialogueDetailScreen(
    itemId: String,
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val items by produceState<List<DialoguePassageEntry>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadDialoguesPassages(context) }
    }
    val entry = remember(items, itemId) { items?.firstOrNull { it.id == itemId } }

    var showNepali by remember(itemId) {
        mutableStateOf(StudyProgressStore.getBoolean(context, "dp_show_nepali_$itemId", true))
    }
    val selectedAnswers = remember(itemId) {
        mutableStateMapOf<Int, Int>().apply {
            StudyProgressStore.getIntMap(context, "dp_answers_$itemId").forEach { (k, v) ->
                k.toIntOrNull()?.let { qIdx -> put(qIdx, v) }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = entry?.title ?: "Reading",
            onBackClick = onBackClick,
            backTestTag = "dialogue_detail_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (entry == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            val detailScroll = rememberPersistentScrollState(
                key = "dp_detail_$itemId",
                isReady = entry != null
            )
            val depthHost = rememberDepthScrollViewport(detailScroll)
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .depthScrollViewport(depthHost)
                        .verticalScroll(detailScroll)
                        .padding(bottom = 28.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollItem(depthHost)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val fullKorean = entry.lines.joinToString(" ") { it.korean }
                                viewModel.speakKorean(fullKorean)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("dp_listen_all_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Listen All", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                val next = !showNepali
                                showNepali = next
                                StudyProgressStore.putBoolean(context, "dp_show_nepali_$itemId", next)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("dp_toggle_nepali_btn")
                        ) {
                            Text(if (showNepali) "Hide Nepali" else "Show Nepali")
                        }
                    }
                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

                    val onQuickSave = rememberQuickSaveHandler()
                    entry.lines.forEach { line ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollItem(depthHost)
                                .background(MaterialTheme.colorScheme.surface)
                                .quickSaveClickable(
                                    onClick = { viewModel.speakKorean(line.korean) },
                                    onLongClick = {
                                        onQuickSave(
                                            UniversalSavedItem(
                                                id = "dp_line:$itemId:${line.korean.hashCode()}",
                                                sourceLabel = "Reading · ${entry.title}",
                                                primaryKo = line.korean,
                                                meaningEn = "",
                                                meaningNe = line.nepali,
                                                extraNote = line.speaker,
                                                speakText = line.korean
                                            )
                                        )
                                    }
                                )
                                .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                if (line.speaker.isNotBlank()) {
                                    Text(
                                        text = line.speaker,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MinimalTextMuted
                                    )
                                }
                                Text(
                                    text = line.korean,
                                    fontSize = 16.sp,
                                    lineHeight = 23.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val reduceMotion = LocalReduceMotion.current
                                AnimatedVisibility(
                                    visible = showNepali,
                                    enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                                    exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
                                ) {
                                    Text(
                                        text = line.nepali,
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp,
                                        color = MinimalTextSecondary,
                                        modifier = Modifier.padding(top = 3.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { viewModel.speakKorean(line.korean) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Listen line",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                    }

                    if (entry.keyVocab.isNotEmpty()) {
                        Text(
                            text = "Words",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MinimalTextMuted,
                            modifier = Modifier
                                .depthScrollItem(depthHost)
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        entry.keyVocab.forEach { v ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollItem(depthHost)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .quickSaveClickable(
                                        onClick = { viewModel.speakKorean(v.korean) },
                                        onLongClick = {
                                            onQuickSave(
                                                UniversalSavedItem(
                                                    id = "dp_vocab:${v.korean}",
                                                    sourceLabel = "Reading Vocab · ${entry.title}",
                                                    primaryKo = v.korean,
                                                    meaningEn = "",
                                                    meaningNe = v.nepali,
                                                    speakText = v.korean
                                                )
                                            )
                                        }
                                    )
                                    .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "${v.korean} — ${v.nepali}",
                                    fontSize = 14.5.sp,
                                    lineHeight = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f).padding(top = 10.dp)
                                )
                                IconButton(
                                    onClick = { viewModel.speakKorean(v.korean) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Speak word",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }

                    if (entry.questions.isNotEmpty()) {
                        Text(
                            text = "Questions",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MinimalTextMuted,
                            modifier = Modifier
                                .depthScrollItem(depthHost)
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        entry.questions.forEachIndexed { qIdx, q ->
                            val chosen = selectedAnswers[qIdx]
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollItem(depthHost)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${qIdx + 1}. ${q.questionNepali}",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                q.options.forEachIndexed { optIdx, option ->
                                    val isPicked = chosen == optIdx
                                    val isRight = optIdx == q.correctIndex
                                    val bg = when {
                                        chosen == null -> MaterialTheme.colorScheme.surfaceVariant
                                        isRight -> MasteredGreenBg
                                        isPicked -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                    val borderColor = when {
                                        chosen == null -> MinimalBorderSubtle
                                        isRight -> MasteredGreen
                                        isPicked -> MaterialTheme.colorScheme.error
                                        else -> MinimalBorderSubtle
                                    }
                                    val optInteraction = remember { MutableInteractionSource() }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = bg,
                                        border = BorderStroke(1.dp, borderColor),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .pressScale(optInteraction, pressedScale = 0.955f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable(
                                                interactionSource = optInteraction,
                                                indication = LocalIndication.current
                                            ) {
                                                selectedAnswers[qIdx] = optIdx
                                                StudyProgressStore.putIntMap(
                                                    context,
                                                    "dp_answers_$itemId",
                                                    selectedAnswers.mapKeys { it.key.toString() }
                                                )
                                            }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.CenterStart,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                                        ) {
                                            Text(
                                                text = option,
                                                fontSize = 13.5.sp,
                                                fontWeight = if (isPicked || (chosen != null && isRight)) FontWeight.Bold else FontWeight.Normal,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}
