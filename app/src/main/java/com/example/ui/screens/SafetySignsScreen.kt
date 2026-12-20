package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import com.example.ui.GrammarViewModel
import com.example.ui.components.SafetySignGraphic
import com.example.ui.components.SafetySignPreviewDialog
import com.example.ui.components.VoiceSpeedTopButton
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
    val allSigns = remember { SafetySignsRepository.getAllSigns() }

    var selectedCategory by remember { mutableStateOf(SafetySignCategory.ALL) }
    var searchOpen by remember { mutableStateOf(false) }
    var localQuery by remember { mutableStateOf("") }
    var expandedSignId by remember { mutableStateOf<String?>(null) }
    var previewSign by remember { mutableStateOf<SafetySign?>(null) }

    val listState = rememberLazyListState()

    val filteredSigns = remember(selectedCategory, localQuery) {
        SafetySignsRepository.searchSigns(localQuery, selectedCategory)
    }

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
                listState.scrollToItem(idx)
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
                modifier = Modifier.testTag("safety_signs_back_btn")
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
                    maxLines = 1,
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
                modifier = Modifier.testTag("safety_signs_search_toggle")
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
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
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
                        IconButton(onClick = { localQuery = "" }) {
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
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.onBackground else MinimalBorderSubtle
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable {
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
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredSigns, key = { it.id }) { sign ->
                    SafetySignCard(
                        sign = sign,
                        isExpanded = expandedSignId == sign.id,
                        onToggleExpand = {
                            expandedSignId = if (expandedSignId == sign.id) null else sign.id
                        },
                        onPreviewImage = { previewSign = it },
                        onSpeak = { text -> viewModel.speakKorean(text) }
                    )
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

@Composable
private fun SafetySignCard(
    sign: SafetySign,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onPreviewImage: (SafetySign) -> Unit,
    onSpeak: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isExpanded) 1.5.dp else 1.dp,
            color = if (isExpanded) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MinimalBorderSubtle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onToggleExpand() }
            .testTag("safety_sign_card_${sign.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Compact summary row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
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
                    modifier = Modifier.testTag("safety_sign_speak_${sign.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Listen to ${sign.shortEn}",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse details" else "Expand details",
                    tint = MinimalTextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Expanded tri-lingual explanation panel
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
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
                        verticalAlignment = Alignment.CenterVertically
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
                        Spacer(modifier = Modifier.width(16.dp))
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
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onSpeak("${sign.shortKo}. ${sign.descKo}") }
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
