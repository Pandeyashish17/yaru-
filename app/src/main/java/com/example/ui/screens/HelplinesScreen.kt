package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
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
import com.example.data.HelplineCategory
import com.example.data.HelplineScript
import com.example.data.HelplinesRepository
import com.example.data.KoreanHelplineEntry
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
fun HelplinesScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val reduceMotion = LocalReduceMotion.current
    val allEntries = remember { HelplinesRepository.getAllEntries() }

    var selectedCategory by rememberNavState("helplines_category") { HelplineCategory.ALL }
    var searchOpen by rememberNavState("helplines_search_open") { false }
    var localQuery by rememberNavState("helplines_query") { "" }
    var expandedEntryId by rememberNavState<String?>("helplines_expanded_id") { allEntries.firstOrNull()?.id }

    val filteredEntries = remember(selectedCategory, localQuery) {
        HelplinesRepository.searchEntries(localQuery, selectedCategory)
    }

    val listState = rememberNavLazyListState(
        key = "helplines_list",
        isReady = true,
        itemCount = filteredEntries.size + 1
    )

    // Consume Deep Search jump target if navigated directly to a specific helpline
    LaunchedEffect(Unit) {
        val targetId = StudyProgressStore.getString(context, "helpline_scroll_target_id", "")
        val expId = StudyProgressStore.getString(context, "helpline_expanded_id", "")
        if (targetId.isNotBlank()) {
            StudyProgressStore.remove(context, "helpline_scroll_target_id")
            StudyProgressStore.remove(context, "helpline_expanded_id")
            selectedCategory = HelplineCategory.ALL
            localQuery = ""
            expandedEntryId = expId.ifBlank { targetId }
            val idx = allEntries.indexOfFirst { it.id == targetId }
            if (idx >= 0) {
                listState.scrollToItem(idx + 1)
            }
        }
    }

    fun openDialer(number: String) {
        val clean = number.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Dialer unavailable. Number: $number", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "Copied: $text", Toast.LENGTH_SHORT).show()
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
                    .testTag("helplines_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Helplines & Scripts",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${filteredEntries.size} numbers · Offline scripts · KO · EN · NE",
                    fontSize = 12.sp,
                    color = MinimalTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            VoiceSpeedTopButton(testTag = "helplines_speed_btn")
            IconButton(
                onClick = {
                    if (searchOpen) {
                        localQuery = ""
                    }
                    searchOpen = !searchOpen
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("helplines_search_toggle")
            ) {
                Icon(
                    imageVector = if (searchOpen) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = if (searchOpen) "Close search" else "Search helplines",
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
                        text = "Search 119, 1345, 1350, salary, visa, hospital…",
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
                    .testTag("helplines_search_input")
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(HelplineCategory.entries, key = { it.name }) { category ->
                val isSelected = selectedCategory == category
                val count = HelplinesRepository.countByCategory(category)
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
                        .testTag("helpline_cat_${category.name.lowercase()}")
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

        if (filteredEntries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No matching helplines found.",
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
                    item(key = "helplines_intro") {
                        SectionIntroCard(
                            spec = SectionIntroSpec(
                                summaryNepali = "कोरियामा बस्दा वा काम गर्दा आपत्कालीन अवस्था (बिरामी, दुर्घटना, आगलागी, चोरी) वा भिसा, तलब र कामको समस्या परेमा तुरुन्त फोन गर्ने सरकारी हेल्पलाइन नम्बरहरू र फोन उठाएपछि के बोल्ने भन्ने तयार कोरियाली वाक्य (Call Scripts) यहाँ राखिएका छन्।",
                                examples = listOf(
                                    SectionIntroExample("119 (Fire / Ambulance)", "आगलागी, चोटपटक वा एम्बुलेन्स बोलाउन (निःशुल्क)।"),
                                    SectionIntroExample("112 (Police)", "चोरी, झगडा, हराएको सामान वा प्रहरी सहयोगको लागि।"),
                                    SectionIntroExample("1345 (Immigration)", "भिसा, Alien Registration Card (ARC) र बसाइँसम्बन्धी जानकारी।"),
                                    SectionIntroExample("1350 (Labor Office)", "तलब नपाए, कम्पनी सर्नुपरे वा श्रम सम्बन्धी समस्या पर्दा।")
                                ),
                                testTag = "helplines_intro_card"
                            )
                        )
                    }

                    items(filteredEntries, key = { it.id }) { entry ->
                        HelplineEntryCard(
                            entry = entry,
                            isExpanded = expandedEntryId == entry.id,
                            onToggleExpand = {
                                expandedEntryId = if (expandedEntryId == entry.id) null else entry.id
                            },
                            onDial = { openDialer(entry.number) },
                            onCopyNumber = { copyToClipboard(entry.titleEn, entry.number) },
                            onCopyScript = { script -> copyToClipboard("Korean Script", script) },
                            onSpeak = { text -> viewModel.speakKorean(text) },
                            modifier = Modifier
                                .depthScrollEffect(listState, entry.id)
                                .subtleScrollSpring(key = "help_${entry.id}")
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HelplineEntryCard(
    entry: KoreanHelplineEntry,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onDial: () -> Unit,
    onCopyNumber: () -> Unit,
    onCopyScript: (String) -> Unit,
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
                            id = "helpline:${entry.id}",
                            sourceLabel = "Helpline · ${entry.number}",
                            primaryKo = "${entry.number} · ${entry.titleKo}",
                            meaningEn = entry.titleEn,
                            meaningNe = entry.titleNe,
                            extraNote = "${entry.hours} · ${entry.languages}",
                            speakText = entry.titleKo
                        )
                    )
                }
            )
            .testTag("helpline_card_${entry.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.onBackground
                    ) {
                        Text(
                            text = entry.number,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.background,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.titleKo,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = entry.titleEn,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MinimalTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (isExpanded) "Hide scripts" else "Show scripts",
                        tint = MinimalTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = entry.titleNe,
                    fontSize = 13.sp,
                    color = MinimalTextMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${entry.hours} · ${entry.languages}",
                    fontSize = 12.sp,
                    color = MinimalTextSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val dialInteraction = remember { MutableInteractionSource() }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .pressScale(dialInteraction, pressedScale = 0.93f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(
                                interactionSource = dialInteraction,
                                indication = LocalIndication.current
                            ) { onDial() }
                            .testTag("helpline_dial_${entry.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = "Dial ${entry.number}",
                                tint = MaterialTheme.colorScheme.background,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "Dial ${entry.number}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.background
                            )
                        }
                    }

                    IconButton(
                        onClick = onCopyNumber,
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .size(48.dp)
                            .testTag("helpline_copy_${entry.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy ${entry.number}",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Box(modifier = Modifier.align(Alignment.CenterVertically)) {
                        SavedBookmarkIconButton(
                            item = UniversalSavedItem(
                                id = "helpline:${entry.id}",
                                sourceLabel = "Helpline · ${entry.number}",
                                primaryKo = "${entry.number} · ${entry.titleKo}",
                                meaningEn = entry.titleEn,
                                meaningNe = entry.titleNe,
                                extraNote = "${entry.hours} · ${entry.languages}",
                                speakText = entry.titleKo
                            ),
                            testTag = "helpline_bookmark_${entry.id}"
                        )
                    }

                    Text(
                        text = "${entry.scripts.size} scripts",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MinimalTextMuted,
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .padding(start = 4.dp)
                    )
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
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    HorizontalDivider(color = MinimalBorderSubtle)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = entry.descEn,
                        fontSize = 13.sp,
                        color = MinimalTextSecondary,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = entry.descNe,
                        fontSize = 12.5.sp,
                        color = MinimalTextMuted,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    entry.scripts.forEachIndexed { idx, script ->
                        HelplineScriptCard(
                            script = script,
                            onSpeak = onSpeak,
                            onCopy = onCopyScript
                        )
                        if (idx < entry.scripts.lastIndex) {
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HelplineScriptCard(
    script: HelplineScript,
    onSpeak: (String) -> Unit,
    onCopy: (String) -> Unit
) {
    val onQuickSave = rememberQuickSaveHandler()
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .quickSaveClickable(
                onClick = { onSpeak(script.scriptKo) },
                onLongClick = {
                    onQuickSave(
                        UniversalSavedItem(
                            id = "helpline_script:${script.scriptKo}",
                            sourceLabel = "Call Script · ${script.situationEn}",
                            primaryKo = script.scriptKo,
                            meaningEn = script.scriptEn,
                            meaningNe = script.scriptNe,
                            extraNote = script.scriptRoman,
                            speakText = script.scriptKo
                        )
                    )
                }
            )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "${script.situationKo} · ${script.situationEn}",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = script.situationNe,
                fontSize = 12.sp,
                color = MinimalTextMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "“${script.scriptKo}”",
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = script.scriptRoman,
                fontSize = 12.5.sp,
                color = MinimalTextSecondary,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = script.scriptEn,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                lineHeight = 18.sp
            )
            Text(
                text = script.scriptNe,
                fontSize = 12.5.sp,
                color = MinimalTextMuted,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = { onSpeak(script.scriptKo) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Listen to script",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = { onCopy(script.scriptKo) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy script",
                        tint = MinimalTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
