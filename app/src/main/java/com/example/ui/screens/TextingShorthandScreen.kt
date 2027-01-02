package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudyProgressStore
import com.example.data.TextingShorthandEntry
import com.example.data.TextingShorthandRepository
import com.example.data.UniversalSavedItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.AppSprings
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.SavedBookmarkIconButton
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun TextingShorthandScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val entries by produceState<List<TextingShorthandEntry>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            TextingShorthandRepository.loadEntries(context)
        }
    }

    var showSearch by remember {
        mutableStateOf(StudyProgressStore.getBoolean(context, "texting_shorthand_search_open", false))
    }
    var searchQuery by remember {
        mutableStateOf(StudyProgressStore.getString(context, "texting_shorthand_query", ""))
    }
    var expandedId by remember {
        mutableStateOf(StudyProgressStore.getString(context, "texting_shorthand_expanded_id", ""))
    }
    var pendingScrollId by remember {
        mutableStateOf(StudyProgressStore.getString(context, "texting_shorthand_scroll_target_id", ""))
    }

    val allItems = entries.orEmpty()
    val filteredItems = remember(allItems, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            allItems
        } else {
            allItems.filter { item ->
                item.shorthand.contains(q, ignoreCase = true) ||
                    item.fullForm.contains(q, ignoreCase = true) ||
                    item.english.contains(q, ignoreCase = true) ||
                    item.nepali.contains(q, ignoreCase = true) ||
                    item.note.contains(q, ignoreCase = true) ||
                    item.examples.any { ex ->
                        ex.korean.contains(q, ignoreCase = true) ||
                            ex.english.contains(q, ignoreCase = true)
                    }
            }
        }
    }

    val listState = rememberPersistentLazyListState(
        key = "texting_shorthand_list",
        isReady = entries != null,
        itemCount = if (filteredItems.isEmpty()) 2 else filteredItems.size + 1
    )

    LaunchedEffect(filteredItems, pendingScrollId) {
        val target = pendingScrollId
        if (target.isNotEmpty() && filteredItems.isNotEmpty()) {
            val targetIdx = filteredItems.indexOfFirst { it.id == target }
            if (targetIdx >= 0) {
                expandedId = target
                StudyProgressStore.putString(context, "texting_shorthand_expanded_id", target)
                listState.scrollToItem(targetIdx + 1)
            }
            pendingScrollId = ""
            StudyProgressStore.putString(context, "texting_shorthand_scroll_target_id", "")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Texting Shorthand",
            onBackClick = onBackClick,
            backTestTag = "texting_shorthand_back_btn"
        ) {
            IconButton(
                onClick = {
                    val nextOpen = !showSearch
                    if (!nextOpen) {
                        searchQuery = ""
                        StudyProgressStore.putString(context, "texting_shorthand_query", "")
                    }
                    showSearch = nextOpen
                    StudyProgressStore.putBoolean(context, "texting_shorthand_search_open", nextOpen)
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("texting_shorthand_search_toggle_btn")
            ) {
                Icon(
                    imageVector = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                    contentDescription = if (showSearch) "Close filter" else "Filter shorthand",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        val reduceMotion = LocalReduceMotion.current
        AnimatedVisibility(
            visible = showSearch,
            enter = AppMotionSpecs.expandFadeIn(reduceMotion),
            exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    StudyProgressStore.putString(context, "texting_shorthand_query", it)
                },
                placeholder = { Text("Filter e.g. ㅋㅋ, ㅇㅈ, 읽씹, congrats...", fontSize = 13.5.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MinimalBorder
                ),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                searchQuery = ""
                                StudyProgressStore.putString(context, "texting_shorthand_query", "")
                            },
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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("texting_shorthand_search_input")
            )
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (entries == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        } else {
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
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "texting_shorthand_intro") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "texting_shorthand_intro")
                        ) {
                            SectionIntroCard(
                                spec = SectionIntroSpec(
                                    summaryNepali = "कोरियाली मान्छेहरू KakaoTalk, SMS वा Social Media मा च्याट गर्दा पूरै शब्द नलेखी छिटो टाइप गर्न शब्दका सुरुका व्यञ्जन (Consonants — 초성) वा छोटकरी रूप (Texting Shorthand) प्रयोग गर्छन्। साथी वा सहकर्मीले म्यासेज पठाउँदा यस्ता अक्षर आए अर्थ नबुझिने समस्या हटाउन यहाँ सबै मुख्य रूप उदाहरणसहित राखिएका छन्।",
                                    examples = listOf(
                                        SectionIntroExample("ㅋㅋㅋ / ㅎㅎ", "हाहाहा (हाँस्दा — lol / hehe, धेरै हल्का र मैत्रीपूर्ण)।"),
                                        SectionIntroExample("ㅠㅠ / ㅜㅜ", "रुनु / दुःखी हुनु (आँखाबाट आँसु बगेजस्तो चिह्न)।"),
                                        SectionIntroExample("ㄱㅅ (감사) · ㅈㅅ (죄송)", "धन्यवाद (Thanks) · माफ गर्नुहोस् (Sorry)।"),
                                        SectionIntroExample("ㅇㅇ (응) · ㅇㅈ (인정) · ㄴㄴ (노노)", "अँ/हुन्छ (Yeah) · सही हो (Agreed) · होइन/नाइँ (No)।")
                                    ),
                                    testTag = "texting_shorthand_intro_card"
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }

                    if (filteredItems.isEmpty()) {
                        item(key = "texting_shorthand_empty") {
                            Text(
                                text = "No matching shorthand found.",
                                fontSize = 14.5.sp,
                                color = MinimalTextSecondary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, "texting_shorthand_empty")
                                    .padding(24.dp)
                            )
                        }
                    } else {
                        items(filteredItems, key = { it.id }) { item ->
                            val isExpanded = expandedId == item.id
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, item.id)
                            ) {
                                TextingShorthandAccordionItem(
                                    item = item,
                                    isExpanded = isExpanded,
                                    onToggle = {
                                        val nextId = if (isExpanded) "" else item.id
                                        expandedId = nextId
                                        StudyProgressStore.putString(context, "texting_shorthand_expanded_id", nextId)
                                    },
                                    onSpeak = { viewModel.speakKorean(it) }
                                )
                                HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TextingShorthandAccordionItem(
    item: TextingShorthandEntry,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val chevronAngle by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = if (reduceMotion) snap() else AppSprings.snappyDetent,
        label = "texting_shorthand_chevron"
    )
    val onQuickSave = rememberQuickSaveHandler()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .subtleScrollSpring(key = "shorthand_${item.id}")
            .background(
                if (isExpanded) {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .quickSaveClickable(
                    onClick = onToggle,
                    onLongClick = {
                        onQuickSave(
                            UniversalSavedItem(
                                id = "texting:${item.id}",
                                sourceLabel = "Texting Slang",
                                primaryKo = "${item.shorthand} (${item.fullForm})",
                                meaningEn = item.english,
                                meaningNe = item.nepali,
                                extraNote = item.note,
                                speakText = item.speakableText
                            )
                        )
                    }
                )
                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
                .testTag("texting_shorthand_row_${item.id}"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.shorthand,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (item.hasSpeakableKoreanFullForm) {
                        Text(
                            text = item.fullForm,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MinimalTextMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = listOf(item.english, item.nepali)
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    fontSize = 13.5.sp,
                    color = MinimalTextSecondary,
                    lineHeight = 19.sp,
                    maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onSpeak(item.speakableText) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("texting_shorthand_speak_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Speak ${item.shorthand}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .padding(end = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse ${item.shorthand}" else "Expand ${item.shorthand}",
                        tint = MinimalTextMuted,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(chevronAngle)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = AppMotionSpecs.expandFadeIn(reduceMotion),
            exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 14.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HorizontalDivider(
                    color = MinimalBorderSubtle,
                    thickness = 0.8.dp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (item.fullForm.isNotBlank() && !item.fullForm.equals(item.shorthand, ignoreCase = true)) {
                            Text(
                                text = "Full form · ${item.fullForm}",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        } else {
                            Text(
                                text = "Save to Study Deck",
                                fontSize = 12.sp,
                                color = MinimalTextMuted
                            )
                        }
                    }
                    SavedBookmarkIconButton(
                        item = UniversalSavedItem(
                            id = "texting:${item.id}",
                            sourceLabel = "Texting Slang",
                            primaryKo = "${item.shorthand} (${item.fullForm})",
                            meaningEn = item.english,
                            meaningNe = item.nepali,
                            extraNote = item.note,
                            speakText = item.speakableText
                        ),
                        testTag = "texting_shorthand_bookmark_${item.id}"
                    )
                }

                if (item.nepali.isNotBlank()) {
                    Text(
                        text = item.nepali,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                    )
                }

                if (item.note.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorder)
                    ) {
                        Text(
                            text = item.note,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = MinimalTextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                if (item.examples.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Examples",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MinimalTextMuted
                    )

                    item.examples.forEach { ex ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSpeak(ex.korean) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = ex.korean,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 21.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (ex.english.isNotBlank()) {
                                        Text(
                                            text = ex.english,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            color = MinimalTextSecondary
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { onSpeak(ex.korean) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Speak ${ex.korean}",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
