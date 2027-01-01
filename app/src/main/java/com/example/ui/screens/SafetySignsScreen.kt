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
import com.example.data.SafetySign
import com.example.data.SafetySignCategory
import com.example.data.SafetySignsRepository
import com.example.data.StudyProgressStore
import com.example.data.UniversalSavedItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.SafetySignGraphic
import com.example.ui.components.SafetySignPreviewDialog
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
fun SafetySignsScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    val allSigns = remember { SafetySignsRepository.getAllSigns() }

    var selectedCategory by rememberNavState("safety_signs_category") { SafetySignCategory.ALL }
    var searchOpen by rememberNavState("safety_signs_search_open") { false }
    var localQuery by rememberNavState("safety_signs_query") { "" }
    var expandedSignId by rememberNavState<String?>("safety_signs_expanded_id") { null }
    var previewSign by remember { mutableStateOf<SafetySign?>(null) }

    val filteredSigns = remember(selectedCategory, localQuery) {
        SafetySignsRepository.searchSigns(localQuery, selectedCategory)
    }

    val listState = rememberNavLazyListState(
        key = "safety_signs_list",
        isReady = true,
        itemCount = filteredSigns.size + 1
    )

    // Consume Deep Search jump target if navigated directly to a specific sign
    LaunchedEffect(Unit) {
        val targetId = StudyProgressStore.getString(context, "safety_sign_scroll_target_id", "")
        val expId = StudyProgressStore.getString(context, "safety_sign_expanded_id", "")
        if (targetId.isNotBlank()) {
            StudyProgressStore.remove(context, "safety_sign_scroll_target_id")
            StudyProgressStore.remove(context, "safety_sign_expanded_id")
            selectedCategory = SafetySignCategory.ALL
            localQuery = ""
            expandedSignId = expId.ifBlank { targetId }
            val idx = allSigns.indexOfFirst { it.id == targetId }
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
        // Calm monochrome top bar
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
                    .testTag("safety_signs_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Safety Signs & Symbols",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${filteredSigns.size} of ${allSigns.size} symbols · KO · EN · NE",
                    fontSize = 12.sp,
                    color = MinimalTextMuted,
                    maxLines = 1
                )
            }
            VoiceSpeedTopButton(testTag = "safety_signs_speed_btn")
            IconButton(
                onClick = {
                    if (searchOpen) {
                        localQuery = ""
                    }
                    searchOpen = !searchOpen
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("safety_signs_search_toggle")
            ) {
                Icon(
                    imageVector = if (searchOpen) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = if (searchOpen) "Close search" else "Search signs",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Optional simple inline filter box (never persisted)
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
                        text = "Search sign in Korean, English, or Nepali…",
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
                    .testTag("safety_signs_search_input")
            )
        }

        // Clean single-row category chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SafetySignCategory.entries, key = { it.name }) { category ->
                val isSelected = selectedCategory == category
                val count = SafetySignsRepository.countByCategory(category)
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
                        ) {
                            selectedCategory = category
                        }
                        .testTag("safety_cat_${category.name.lowercase()}")
                ) {
                    Text(
                        text = "${category.label} ($count)",
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        maxLines = 1
                    )
                }
            }
        }

        if (filteredSigns.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No matching signs found.",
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "safety_signs_intro") {
                        SectionIntroCard(
                            spec = SectionIntroSpec(
                                summaryNepali = "कोरियाको फ्याक्ट्री, निर्माण स्थल (Construction Site), गोदाम र सार्वजनिक ठाउँमा देखिने सबै मुख्य सुरक्षा चिह्नहरू (Safety Signs — 안전표지) यहाँ छन्। EPS-TOPIK परीक्षामा चित्र देखाएर अर्थ सोध्ने प्रश्न र कामको सुरक्षाका लागि निषेध (Prohibition), चेतावनी (Warning), अनिवार्य (Mandatory) र आपत्कालीन (Emergency) चिह्नहरू चिन्न अत्यावश्यक हुन्छ।",
                                examples = listOf(
                                    SectionIntroExample("출입금지 (Prohibition — निषेध)", "प्रवेश निषेध (रातो गोलो घेरा र छड्के धर्का)।"),
                                    SectionIntroExample("감전 주의 (Warning — चेतावनी)", "करेन्ट लाग्ने खतरा (पहेंलो त्रिकोण चिह्न)।"),
                                    SectionIntroExample("안전모 착용 (Mandatory — अनिवार्य)", "सेफ्टी हेलमेट लगाउनु अनिवार्य (नीलो गोलो चिह्न)।"),
                                    SectionIntroExample("비상구 (Emergency — आकस्मिक)", "आपत्कालीन बाहिर निस्कने ढोका (हरियो चिह्न)।")
                                ),
                                testTag = "safety_signs_intro_card"
                            )
                        )
                    }

                    items(filteredSigns, key = { it.id }) { sign ->
                        SafetySignCard(
                            sign = sign,
                            isExpanded = expandedSignId == sign.id,
                            onToggleExpand = {
                                expandedSignId = if (expandedSignId == sign.id) null else sign.id
                            },
                            onPreviewImage = { previewSign = it },
                            onSpeak = { text -> viewModel.speakKorean(text) },
                            modifier = Modifier
                                .depthScrollEffect(listState, sign.id)
                                .subtleScrollSpring(key = "sign_${sign.id}")
                        )
                    }
                }
            }
        }
    }

    previewSign?.let { sign ->
        SafetySignPreviewDialog(
            sign = sign,
            onSpeak = { text -> viewModel.speakKorean(text) },
            onDismiss = { previewSign = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SafetySignCard(
    sign: SafetySign,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onPreviewImage: (SafetySign) -> Unit,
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
                            id = "sign:${sign.id}",
                            sourceLabel = "Safety Sign · ${sign.category.label}",
                            primaryKo = sign.shortKo,
                            meaningEn = sign.shortEn,
                            meaningNe = sign.shortNe,
                            extraNote = listOf(sign.badgeText, sign.descEn).filter { it.isNotBlank() }.joinToString(" · "),
                            speakText = sign.shortKo
                        )
                    )
                }
            )
            .testTag("safety_sign_card_${sign.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Compact summary row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onPreviewImage(sign) }
                        .testTag("safety_sign_image_${sign.id}")
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SafetySignGraphic(
                        sign = sign,
                        size = 56.dp
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = sign.shortKo,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = sign.shortEn,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MinimalTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = sign.shortNe,
                        fontSize = 13.sp,
                        color = MinimalTextMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { onSpeak(sign.shortKo) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("safety_sign_speak_${sign.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Listen to ${sign.shortEn}",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse details" else "Expand details",
                        tint = MinimalTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Expanded tri-lingual explanation panel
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
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onPreviewImage(sign) }
                                .testTag("safety_sign_expanded_image_${sign.id}")
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            SafetySignGraphic(
                                sign = sign,
                                size = 88.dp
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${sign.id} · ${sign.category.label}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MinimalTextMuted
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${sign.category.koreanLabel} · ${sign.category.nepaliLabel}",
                                fontSize = 12.5.sp,
                                color = MinimalTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val listenInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f),
                                    modifier = Modifier
                                        .align(Alignment.CenterVertically)
                                        .pressScale(listenInteraction, pressedScale = 0.93f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(50))
                                        .clickable(
                                            interactionSource = listenInteraction,
                                            indication = LocalIndication.current
                                        ) { onSpeak("${sign.shortKo}. ${sign.descKo}") }
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = "Read Korean explanation",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Listen explanation",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Box(modifier = Modifier.align(Alignment.CenterVertically)) {
                                    SavedBookmarkIconButton(
                                        item = UniversalSavedItem(
                                            id = "sign:${sign.id}",
                                            sourceLabel = "Safety Sign · ${sign.category.label}",
                                            primaryKo = sign.shortKo,
                                            meaningEn = sign.shortEn,
                                            meaningNe = sign.shortNe,
                                            extraNote = listOf(sign.badgeText, sign.descEn).filter { it.isNotBlank() }.joinToString(" · "),
                                            speakText = sign.shortKo
                                        ),
                                        testTag = "safety_sign_bookmark_${sign.id}"
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    ExplanationBlock(language = "한국어 (Korean)", body = sign.descKo)
                    Spacer(modifier = Modifier.height(10.dp))
                    ExplanationBlock(language = "English", body = sign.descEn)
                    Spacer(modifier = Modifier.height(10.dp))
                    ExplanationBlock(language = "नेपाली (Nepali)", body = sign.descNe)
                }
            }
        }
    }
}

@Composable
private fun ExplanationBlock(
    language: String,
    body: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = language,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MinimalTextMuted
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = body,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
