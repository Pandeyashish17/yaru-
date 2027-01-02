package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MimeticExample
import com.example.data.MimeticIdiomItem
import com.example.data.MimeticIdiomsGuideLoader
import com.example.data.StudyProgressStore
import com.example.data.TenseDataLoader
import com.example.ui.GrammarViewModel
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.depthScrollItem
import com.example.ui.components.depthScrollViewport
import com.example.ui.components.rememberDepthScrollViewport
import com.example.ui.components.rememberNavState
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.rememberPersistentScrollState
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MimeticIdiomsListScreen(
    viewModel: GrammarViewModel,
    onSelectItem: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val items by produceState<List<MimeticIdiomItem>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { MimeticIdiomsGuideLoader.loadItems(context) }
    }

    var selectedCategory by rememberNavState("mimetic_idioms_filter_cat") { "All" }

    val filteredItems = remember(items, selectedCategory) {
        val all = items.orEmpty()
        if (selectedCategory == "All") all else all.filter { it.category == selectedCategory }
    }

    val counts = remember(items) {
        val all = items.orEmpty()
        mapOf(
            "All" to all.size,
            "Mimetic" to all.count { it.category == "Mimetic" },
            "Idioms" to all.count { it.category == "Idioms" }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "Mimetic & Body Idioms",
            onBackClick = onBackClick,
            backTestTag = "mimetic_idioms_back_btn"
        ) {
            IconButton(
                onClick = onNavigateToSearch,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("mimetic_idioms_search_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (items == null) {
            CenteredLoader(Modifier.weight(1f))
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(MimeticIdiomsGuideLoader.CATEGORIES, key = { it }) { cat ->
                        val selected = selectedCategory == cat
                        val count = counts[cat] ?: 0
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MinimalBorder
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minHeight = 36.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    selectedCategory = cat
                                }
                                .testTag("mimetic_idioms_filter_${cat.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "$cat ($count)",
                                    fontSize = 12.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

            val lastIdx = StudyProgressStore.getInt(context, "mimetic_idioms_last_idx", -1)
            val resumeItem = items?.getOrNull(lastIdx)
            val listState = rememberPersistentLazyListState(
                key = "mimetic_idioms_list_$selectedCategory",
                isReady = filteredItems.isNotEmpty(),
                itemCount = filteredItems.size + 2
            )

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 28.dp)
                ) {
                    item(key = "mimetic_idioms_intro") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "mimetic_idioms_intro")
                        ) {
                            SectionIntroCard(
                                spec = SectionIntroSpec(
                                    summaryNepali = "कोरियाली बोलीलाई रसिलो र स्वाभाविक बनाउन दोहोरिएर आउने आवाज/चाल/भावना जनाउने शब्द (Mimetic Words — 의성어/의태어, नेपालीको 'ढुकढुक, टिलिक्क, झिलिमिली' जस्तै) र शरीरका अङ्ग प्रयोग गरेर अलग भाव दिने मुहावराहरू (Body Idioms — 관용어) यहाँ उदाहरणसहित राखिएका छन्।",
                                    examples = listOf(
                                        SectionIntroExample("두근두근", "ढुकढुक (मुटु छिटो धड्किनु — डर वा उत्साह हुँदा)।"),
                                        SectionIntroExample("반짝반짝", "झिलिमिली / टिलिक्क (तारा वा बत्ती चम्किनु)।"),
                                        SectionIntroExample("발이 넓다", "चिनजान धेरै हुनु (अक्षरशः 'खुट्टा फराकिलो हुनु' — Body Idiom)।"),
                                        SectionIntroExample("눈이 높다", "छनोट एकदम उच्च/महँगो हुनु (अक्षरशः 'आँखा अग्लो हुनु')।")
                                    ),
                                    testTag = "mimetic_idioms_intro_card"
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                        }
                    }

                    if (resumeItem != null) {
                        item(key = "mimetic_idioms_resume") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, "mimetic_idioms_resume")
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectItem(resumeItem.index) }
                                    .testTag("mimetic_idioms_resume_btn")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Continue",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = resumeItem.expression,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Continue reading",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    items(filteredItems, key = { it.id }) { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, item.id)
                        ) {
                            MimeticIdiomRow(
                                item = item,
                                onSpeak = {
                                    val speakable = TenseDataLoader.extractSpeakableKorean(item.expression)
                                    if (speakable.isNotEmpty()) viewModel.speakKorean(speakable)
                                },
                                onClick = { onSelectItem(item.index) }
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MimeticIdiomRow(
    item: MimeticIdiomItem,
    onSpeak: () -> Unit,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)
            .testTag("mimetic_idiom_row_${item.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.expression,
                fontSize = 16.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (item.nepali.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = item.nepali,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (item.english.isNotBlank()) {
                Text(
                    text = item.english,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MinimalTextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        IconButton(
            onClick = onSpeak,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "Listen to ${item.expression}",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(19.dp)
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MinimalTextMuted,
            modifier = Modifier
                .padding(end = 6.dp)
                .size(20.dp)
        )
    }
}

@Composable
fun MimeticIdiomDetailScreen(
    initialItemIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val ext = LocalExtendedColors.current

    val items by produceState<List<MimeticIdiomItem>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { MimeticIdiomsGuideLoader.loadItems(context) }
    }

    var currentIndex by rememberSaveable(initialItemIndex) {
        mutableIntStateOf(initialItemIndex.coerceAtLeast(0))
    }

    val list = items.orEmpty()
    val safeIndex = currentIndex.coerceIn(0, (list.size - 1).coerceAtLeast(0))
    val currentItem = list.getOrNull(safeIndex)

    LaunchedEffect(safeIndex, list.size) {
        if (list.isNotEmpty()) {
            StudyProgressStore.putInt(context, "mimetic_idioms_last_idx", safeIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = currentItem?.expression ?: "Mimetic & Body Idioms",
            onBackClick = onBackClick,
            backTestTag = "mimetic_idiom_detail_back_btn"
        ) {
            IconButton(
                onClick = {
                    currentItem?.let { item ->
                        clipboardManager.setText(AnnotatedString(item.toRawText()))
                        Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("mimetic_idiom_copy_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "Copy expression",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(
                onClick = onNavigateToSearch,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("mimetic_idiom_detail_search_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (items == null) {
            CenteredLoader(Modifier.weight(1f))
        } else if (currentItem != null) {

            val scrollState = rememberPersistentScrollState(
                key = "mimetic_idiom_detail_${currentItem.id}",
                isReady = true
            )
            val depthHost = rememberDepthScrollViewport(scrollState)

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .depthScrollViewport(depthHost)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorder),
                        modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = currentItem.expression,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 30.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(top = 4.dp, end = 6.dp)
                                )

                                IconButton(
                                    onClick = {
                                        val speakable = TenseDataLoader.extractSpeakableKorean(currentItem.expression)
                                        if (speakable.isNotEmpty()) viewModel.speakKorean(speakable)
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("mimetic_idiom_speak_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Speak ${currentItem.expression}",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)

                            if (currentItem.nepali.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Nepali",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MinimalTextMuted
                                    )
                                    Text(
                                        text = currentItem.nepali,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 22.sp
                                    )
                                }
                            }

                            if (currentItem.english.isNotBlank()) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "English",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MinimalTextMuted
                                    )
                                    Text(
                                        text = currentItem.english,
                                        fontSize = 14.5.sp,
                                        color = MinimalTextSecondary,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                        }
                    }

                    if (currentItem.situation.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.noteBannerBg,
                            border = BorderStroke(1.dp, ext.noteBannerBorder),
                            modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = ext.noteBannerText,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Situation: ${currentItem.situation}",
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp,
                                    color = ext.noteBannerText
                                )
                            }
                        }
                    }

                    if (currentItem.examples.isNotEmpty()) {
                        Text(
                            text = "Examples (${currentItem.examples.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 4.dp).depthScrollItem(depthHost)
                        )

                        currentItem.examples.forEachIndexed { idx, ex ->
                            Box(modifier = Modifier.fillMaxWidth().depthScrollItem(depthHost)) {
                                MimeticExampleCard(
                                    number = idx + 1,
                                    example = ex,
                                    onSpeak = {
                                        val speakable = TenseDataLoader.extractSpeakableKorean(ex.korean)
                                        if (speakable.isNotEmpty()) viewModel.speakKorean(speakable)
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun MimeticExampleCard(
    number: Int,
    example: MimeticExample,
    onSpeak: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MinimalBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSpeak)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "$number. ${example.korean}",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (example.nepali.isNotBlank()) {
                    Text(
                        text = example.nepali,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                    )
                }
                if (example.english.isNotBlank()) {
                    Text(
                        text = example.english,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = MinimalTextMuted
                    )
                }
            }
            IconButton(
                onClick = onSpeak,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Listen",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
