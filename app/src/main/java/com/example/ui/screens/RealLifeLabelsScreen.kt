package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DocumentLine
import com.example.data.RealLifeDocument
import com.example.data.RealLifeLabelCategory
import com.example.data.RealLifeLabelsRepository
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.SavedBookmarkIconButton
import com.example.ui.components.VoiceSpeedTopButton
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberNavLazyListState
import com.example.ui.components.rememberNavState
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun RealLifeLabelsScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    val allDocs = remember { RealLifeLabelsRepository.getAllDocuments() }

    var selectedCategory by rememberNavState("real_life_labels_category") { RealLifeLabelCategory.ALL }
    var searchOpen by rememberNavState("real_life_labels_search_open") { false }
    var localQuery by rememberNavState("real_life_labels_query") { "" }
    var expandedDocId by rememberNavState<String?>("real_life_labels_expanded_id") { allDocs.firstOrNull()?.id }

    val filteredDocs = remember(selectedCategory, localQuery) {
        RealLifeLabelsRepository.searchDocuments(localQuery, selectedCategory)
    }

    val listState = rememberNavLazyListState(
        key = "real_life_labels_list",
        isReady = true,
        itemCount = filteredDocs.size + 1
    )

    // Consume Deep Search jump target if navigated directly to a specific document
    LaunchedEffect(Unit) {
        val targetId = StudyProgressStore.getString(context, "real_life_label_scroll_target_id", "")
        val expId = StudyProgressStore.getString(context, "real_life_label_expanded_id", "")
        if (targetId.isNotBlank()) {
            StudyProgressStore.remove(context, "real_life_label_scroll_target_id")
            StudyProgressStore.remove(context, "real_life_label_expanded_id")
            selectedCategory = RealLifeLabelCategory.ALL
            localQuery = ""
            expandedDocId = expId.ifBlank { targetId }
            val idx = allDocs.indexOfFirst { it.id == targetId }
            if (idx >= 0) {
                listState.scrollToItem(idx + 1)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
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
                    .testTag("real_life_labels_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Real-Life Labels & Slips",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${filteredDocs.size} of ${allDocs.size} guides · 약 봉투 · 급여 · 고지서",
                    fontSize = 12.sp,
                    color = MinimalTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            VoiceSpeedTopButton(testTag = "real_life_labels_speed_btn")
            IconButton(
                onClick = {
                    if (searchOpen) {
                        localQuery = ""
                    }
                    searchOpen = !searchOpen
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("real_life_labels_search_toggle")
            ) {
                Icon(
                    imageVector = if (searchOpen) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = if (searchOpen) "Close search" else "Search labels and slips",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        AnimatedVisibility(
            visible = searchOpen,
            enter = AppMotionSpecs.expandFadeIn(reduceMotion),
            exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
        ) {
            OutlinedTextField(
                value = localQuery,
                onValueChange = { localQuery = it },
                placeholder = {
                    Text(
                        text = "Search 식후 30분, 실수령액, bill, bank, parcel…",
                        fontSize = 14.sp,
                        color = MinimalTextMuted
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedBorderColor = MinimalBorderSubtle,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                trailingIcon = {
                    if (localQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { localQuery = "" },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear filter",
                                tint = MinimalTextMuted
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .testTag("real_life_labels_search_input")
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(RealLifeLabelCategory.entries, key = { it.name }) { category ->
                val isSelected = selectedCategory == category
                val count = RealLifeLabelsRepository.countByCategory(category)
                val chipInteraction = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.onBackground else MinimalBorderSubtle
                    ),
                    modifier = Modifier
                        .pressScale(chipInteraction, pressedScale = 0.93f)
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(
                            interactionSource = chipInteraction,
                            indication = LocalIndication.current
                        ) { selectedCategory = category }
                        .testTag("labels_cat_${category.name.lowercase()}")
                ) {
                    Text(
                        text = "${category.label} ($count)",
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        maxLines = 1
                    )
                }
            }
        }

        if (filteredDocs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No matching labels or slips found.",
                    color = MinimalTextMuted,
                    fontSize = 15.sp
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "real_life_labels_intro") {
                        SectionIntroCard(
                            spec = SectionIntroSpec(
                                summaryNepali = "कोरियामा दैनिक हातमा पर्ने औषधिको खोल (Medicine Bag), तलब पर्चा (Salary Slip), पसलको बिल (Receipt), बैंक कागज र डेलिभरी पार्सलमा लेखिएका मुख्य कोरियाली शब्द र कोडहरू (Real-Life Labels) बुझ्न सिकाउने व्यावहारिक गाइड।",
                                examples = listOf(
                                    SectionIntroExample("식후 30분 / 1일 3회", "खाना खाएको ३० मिनेटपछि / दिनमा ३ पटक (औषधिको खोलमा)।"),
                                    SectionIntroExample("실수령액 / 공제액", "कर कटाएर हातमा आउने खुद तलब / काटिएको रकम (Salary Slip)।"),
                                    SectionIntroExample("유통기한 / 소비기한", "बिक्री म्याद / उपभोग गर्न मिल्ने अन्तिम मिति (खानेकुरामा)।"),
                                    SectionIntroExample("부재 시 문 앞", "मान्छे नभए ढोका बाहिर राख्नुहोस् (डेलिभरी/पार्सल रसिदमा)।")
                                ),
                                testTag = "real_life_labels_intro_card"
                            )
                        )
                    }

                    items(filteredDocs, key = { it.id }) { doc ->
                        RealLifeDocumentCard(
                            doc = doc,
                            isExpanded = expandedDocId == doc.id,
                            onToggleExpand = {
                                expandedDocId = if (expandedDocId == doc.id) null else doc.id
                            },
                            onSpeak = { text -> viewModel.speakKorean(text) },
                            modifier = Modifier
                                .depthScrollEffect(listState, doc.id)
                                .subtleScrollSpring(key = "label_${doc.id}")
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RealLifeDocumentCard(
    doc: RealLifeDocument,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val onQuickSave = rememberQuickSaveHandler()
    val reduceMotion = LocalReduceMotion.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isExpanded) 1.5.dp else 1.dp,
            color = if (isExpanded) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MinimalBorderSubtle
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .quickSaveClickable(
                onClick = { onToggleExpand() },
                onLongClick = {
                    onQuickSave(
                        UniversalSavedItem(
                            id = "label_doc:${doc.id}",
                            sourceLabel = "${doc.category.koreanLabel} · ${doc.category.label}",
                            primaryKo = doc.titleKo,
                            meaningEn = doc.titleEn,
                            meaningNe = doc.titleNe,
                            extraNote = doc.summaryEn,
                            speakText = doc.titleKo
                        )
                    )
                }
            )
            .testTag("label_doc_card_${doc.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = doc.titleKo,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = doc.titleEn,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MinimalTextSecondary
                    )
                    Text(
                        text = doc.titleNe,
                        fontSize = 13.5.sp,
                        color = MinimalTextMuted
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse document" else "Expand document",
                    tint = MinimalTextMuted
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    HorizontalDivider(color = MinimalBorderSubtle)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Sample paper slip banner
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 2.dp, top = 8.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = doc.sampleHeader,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = doc.summaryEn,
                                    fontSize = 12.5.sp,
                                    color = MinimalTextSecondary,
                                    lineHeight = 18.sp
                                )
                                Text(
                                    text = doc.summaryNe,
                                    fontSize = 12.sp,
                                    color = MinimalTextMuted,
                                    lineHeight = 18.sp
                                )
                            }
                            SavedBookmarkIconButton(
                                item = UniversalSavedItem(
                                    id = "label_doc:${doc.id}",
                                    sourceLabel = "${doc.category.koreanLabel} · ${doc.category.label}",
                                    primaryKo = doc.titleKo,
                                    meaningEn = doc.titleEn,
                                    meaningNe = doc.titleNe,
                                    extraNote = doc.summaryEn,
                                    speakText = doc.titleKo
                                ),
                                testTag = "label_doc_bookmark_${doc.id}"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    doc.lines.forEachIndexed { index, line ->
                        DocumentLineRow(
                            line = line,
                            onSpeak = onSpeak
                        )
                        if (index < doc.lines.lastIndex) {
                            HorizontalDivider(
                                color = MinimalBorderSubtle.copy(alpha = 0.7f),
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DocumentLineRow(
    line: DocumentLine,
    onSpeak: (String) -> Unit
) {
    val onQuickSave = rememberQuickSaveHandler()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .quickSaveClickable(
                onClick = { onSpeak(line.korean) },
                onLongClick = {
                    onQuickSave(
                        UniversalSavedItem(
                            id = "label_line:${line.code}:${line.korean}",
                            sourceLabel = "Label Line · ${line.code}",
                            primaryKo = line.korean,
                            meaningEn = line.english,
                            meaningNe = line.nepali,
                            extraNote = listOfNotNull(
                                line.sampleValue.takeIf { it.isNotBlank() },
                                line.noteEn.takeIf { it.isNotBlank() }
                            ).joinToString(" — "),
                            speakText = line.korean
                        )
                    )
                }
            )
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (line.sampleValue.isNotBlank()) {
                Text(
                    text = line.sampleValue,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MinimalTextMuted
                )
                Spacer(modifier = Modifier.height(3.dp))
            }
            Text(
                text = line.korean,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = line.english,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                color = MinimalTextSecondary
            )
            Text(
                text = line.nepali,
                fontSize = 13.sp,
                color = MinimalTextMuted
            )
            if (line.noteEn.isNotBlank() || line.noteNe.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                if (line.noteEn.isNotBlank()) {
                    Text(
                        text = "Tip: ${line.noteEn}",
                        fontSize = 12.sp,
                        color = MinimalTextSecondary,
                        lineHeight = 17.sp
                    )
                }
                if (line.noteNe.isNotBlank()) {
                    Text(
                        text = line.noteNe,
                        fontSize = 11.5.sp,
                        color = MinimalTextMuted,
                        lineHeight = 17.sp
                    )
                }
            }
        }
        IconButton(
            onClick = { onSpeak(line.korean) },
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "Listen to ${line.korean}",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
