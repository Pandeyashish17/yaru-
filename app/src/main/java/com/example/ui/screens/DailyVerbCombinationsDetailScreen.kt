package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import com.example.data.DailyVerbCatalog
import com.example.data.DailyVerbCombinationsRepository
import com.example.data.VerbCombinationExample
import com.example.data.VerbGrammarCombination
import com.example.model.GrammarItem
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.depthScrollItem
import com.example.ui.components.depthScrollViewport
import com.example.ui.components.rememberDepthScrollViewport
import com.example.ui.components.rememberNavLazyListState
import com.example.ui.components.rememberNavScrollState
import com.example.ui.components.rememberNavState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import com.example.util.KoreanTTS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun DailyVerbCombinationsDetailScreen(
    verbId: String,
    onCombinationClick: (String, Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val tts = remember(context) { KoreanTTS(context) }
    DisposableEffect(tts) { onDispose { tts.shutdown() } }

    val verb = remember(verbId) { DailyVerbCatalog.byId(verbId) }
    var combinations by remember(verbId) { mutableStateOf<List<VerbGrammarCombination>>(emptyList()) }
    var isLoaded by remember(verbId) { mutableStateOf(false) }
    var query by rememberNavState("daily_verb_combo_query_$verbId") { "" }

    LaunchedEffect(verbId) {
        val loaded = withContext(Dispatchers.Default) {
            DailyVerbCombinationsRepository.getCombinationsForVerb(context, verbId)
        }
        combinations = loaded
        isLoaded = true
    }

    val filtered = remember(combinations, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            combinations
        } else {
            combinations.filter { c ->
                c.combinedKo.contains(q) ||
                    c.grammarPattern.lowercase().contains(q) ||
                    c.nepaliMeaning.lowercase().contains(q) ||
                    c.englishMeaning.lowercase().contains(q)
            }
        }
    }

    val listState = rememberNavLazyListState(
        key = "daily_verb_detail_list_$verbId",
        isReady = isLoaded,
        itemCount = filtered.size
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = if (verb != null) "${verb.dictionary} · ${verb.nepaliMeaning}" else "Verb Combinations",
            onBackClick = onBackClick,
            backTestTag = "daily_verb_detail_back_btn",
            trailingContent = {
                if (verb != null) {
                    IconButton(
                        onClick = { tts.speak(verb.dictionary) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("daily_verb_detail_speak_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Listen to ${verb.dictionary}",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (verb == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Verb not found.", color = MinimalTextMuted)
            }
            return@Column
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 900.dp)
            ) {
                // Compact verb summary strip
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MinimalBorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Stem: ${verb.stem}  ·  ${verb.wordClass.labelEn} (${verb.wordClass.labelNe})",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = verb.irregularType.labelKo,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MinimalTextSecondary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${verb.englishMeaning} · ${combinations.size} valid grammar combinations",
                            fontSize = 12.sp,
                            color = MinimalTextMuted
                        )
                        if (verb.irregularNoteNe.isNotBlank()) {
                            Text(
                                text = verb.irregularNoteNe,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = MinimalTextSecondary
                            )
                        }
                    }
                }

                // Filter bar
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            text = "Search combination, pattern, Nepali or English...",
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MinimalTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { query = "" },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear filter",
                                    tint = MinimalTextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MinimalBorderSubtle,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("daily_verb_combo_search")
                )

                // Clean 4-column table header
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TableHeaderCell("Combination", Modifier.weight(1.15f))
                        TableHeaderCell("Pattern", Modifier.weight(1.05f))
                        TableHeaderCell("Nepali", Modifier.weight(1.05f))
                        TableHeaderCell("English", Modifier.weight(0.95f))
                    }
                }
                HorizontalDivider(
                    color = MinimalBorderSubtle,
                    thickness = 1.dp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                if (!isLoaded) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Loading combinations...", color = MinimalTextMuted, fontSize = 13.sp)
                    }
                } else if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No matching combinations found.", color = MinimalTextMuted, fontSize = 13.sp)
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 24.dp
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("daily_verb_combo_table")
                    ) {
                        items(filtered, key = { it.id }) { combo ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, combo.id)
                            ) {
                                CombinationTableRow(
                                    combo = combo,
                                    onClick = { onCombinationClick(verb.id, combo.grammarIndex) }
                                )
                                HorizontalDivider(color = MinimalBorderSubtle.copy(alpha = 0.7f), thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TableHeaderCell(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = MinimalTextSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.padding(end = 4.dp)
    )
}

@Composable
private fun CombinationTableRow(
    combo: VerbGrammarCombination,
    onClick: () -> Unit
) {
    val cleanPattern = remember(combo.grammarPattern) {
        combo.grammarPattern
            .removePrefix("V/A + ")
            .removePrefix("V + ")
            .removePrefix("A + ")
            .trim()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 56.dp)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag("daily_verb_combo_row_${combo.grammarIndex}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = combo.combinedKo,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 17.sp,
            modifier = Modifier
                .weight(1.15f)
                .padding(end = 6.dp)
        )
        Text(
            text = cleanPattern,
            fontSize = 11.5.sp,
            color = MinimalTextMuted,
            lineHeight = 15.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1.05f)
                .padding(end = 6.dp)
        )
        Text(
            text = combo.nepaliMeaning,
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
            lineHeight = 15.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1.05f)
                .padding(end = 6.dp)
        )
        Text(
            text = combo.englishMeaning,
            fontSize = 11.sp,
            color = MinimalTextSecondary,
            lineHeight = 14.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.95f)
        )
    }
}

@Composable
fun DailyVerbCombinationExplainScreen(
    verbId: String,
    grammarIndex: Int,
    onOpenSourceGrammar: (GrammarItem) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val tts = remember(context) { KoreanTTS(context) }
    DisposableEffect(tts) { onDispose { tts.shutdown() } }

    var combo by remember(verbId, grammarIndex) { mutableStateOf<VerbGrammarCombination?>(null) }
    var sourceItem by remember(verbId, grammarIndex) { mutableStateOf<GrammarItem?>(null) }
    var isLoaded by remember(verbId, grammarIndex) { mutableStateOf(false) }

    LaunchedEffect(verbId, grammarIndex) {
        val (loadedCombo, loadedSource) = withContext(Dispatchers.Default) {
            val c = DailyVerbCombinationsRepository.getCombination(context, verbId, grammarIndex)
            val s = c?.let { DailyVerbCombinationsRepository.getSourceGrammarItem(context, it.grammarItemId) }
            c to s
        }
        combo = loadedCombo
        sourceItem = loadedSource
        isLoaded = true
    }

    val scrollState = rememberNavScrollState("daily_verb_explain_${verbId}_$grammarIndex")
    val depthHost = rememberDepthScrollViewport(scrollState)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = combo?.let { "${it.verb.dictionary} → ${it.combinedKo}" } ?: "Explanation",
            onBackClick = onBackClick,
            backTestTag = "daily_verb_explain_back_btn"
        )

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        val current = combo
        if (!isLoaded) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading explanation...", color = MinimalTextMuted, fontSize = 14.sp)
            }
            return@Column
        }
        if (current == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Combination not found.", color = MinimalTextMuted, fontSize = 14.sp)
            }
            return@Column
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .depthScrollViewport(depthHost)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero card
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MinimalBorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .depthScrollItem(depthHost)
                        .testTag("daily_verb_explain_hero")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${current.verb.dictionary}  ·  ${current.verb.nepaliMeaning}",
                                    fontSize = 13.5.sp,
                                    color = MinimalTextSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = current.combinedKo,
                                    fontSize = 28.sp,
                                    lineHeight = 35.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            IconButton(
                                onClick = { tts.speak(current.combinedKo) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("daily_verb_explain_speak_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Listen to ${current.combinedKo}",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            MetaFact(label = "Stem", value = current.verb.stem, modifier = Modifier.weight(1f))
                            MetaFact(label = "Grammar Pattern", value = current.grammarPattern, modifier = Modifier.weight(2f))
                        }

                        if (current.isIrregularChange) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "Irregular change: ${current.verb.irregularType.labelKo} (${current.verb.irregularType.labelNe})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Meaning card
                Box(modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)) {
                    ExplainSectionCard(title = "Meaning (अर्थ)") {
                        Text(
                            text = current.nepaliMeaning,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = current.englishMeaning,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MinimalTextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = current.detailedExplanationNe,
                            fontSize = 13.5.sp,
                            lineHeight = 21.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                        )
                    }
                }

                // Step-by-step transformation card
                Box(modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)) {
                    ExplainSectionCard(title = "How It Changes (रूपान्तरण चरण)") {
                        current.transformationSteps.forEachIndexed { idx, step ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${idx + 1}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Text(
                                    text = step,
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Why this form is used
                Box(modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)) {
                    ExplainSectionCard(title = "Why This Form? (यो रूप किन प्रयोग हुन्छ?)") {
                        Text(
                            text = current.whyRuleNe,
                            fontSize = 13.5.sp,
                            lineHeight = 21.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                        )
                    }
                }

                // Natural example sentences
                if (current.examples.isNotEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)) {
                        ExplainSectionCard(title = "Examples (उदाहरणहरू)") {
                            current.examples.forEachIndexed { idx, ex ->
                                if (idx > 0) {
                                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                                }
                                ExampleSentenceBlock(
                                    example = ex,
                                    onSpeak = { tts.speak(ex.korean) }
                                )
                            }
                        }
                    }
                }

                // Link to source grammar pattern in the existing 156 list
                val source = sourceItem
                if (source != null) {
                    OutlinedButton(
                        onClick = { onOpenSourceGrammar(source) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .depthScrollItem(depthHost)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("daily_verb_open_source_grammar_btn")
                    ) {
                        Text(
                            text = "Open Grammar Pattern: ${source.koreanWord}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun MetaFact(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = MinimalTextMuted
        )
        Text(
            text = value,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ExplainSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MinimalTextMuted
            )
            content()
        }
    }
}

@Composable
private fun ExampleSentenceBlock(
    example: VerbCombinationExample,
    onSpeak: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = example.korean,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp
            )
            Text(
                text = example.nepali,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                lineHeight = 19.sp
            )
            Text(
                text = example.english,
                fontSize = 12.sp,
                color = MinimalTextMuted,
                lineHeight = 17.sp
            )
        }
        IconButton(
            onClick = onSpeak,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "Listen to example sentence",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
