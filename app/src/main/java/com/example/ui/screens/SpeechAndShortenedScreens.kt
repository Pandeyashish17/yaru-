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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KoreanNepaliExample
import com.example.data.OthersContentLoader
import com.example.data.ShortenedWordCategory
import com.example.data.SpeechLevelSection
import com.example.data.StudyProgressStore
import com.example.ui.GrammarViewModel
import com.example.ui.components.GrammarMarkdownView
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.looksLikeMarkdown
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.rememberPersistentScrollState
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun SpeechLevelsScreen(
    onOpenSection: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val sections by produceState<List<SpeechLevelSection>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadSpeechLevels(context) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "높임말 · 말투",
            onBackClick = onBackClick,
            backTestTag = "speech_levels_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (sections == null) {
            CenteredLoader(Modifier.weight(1f))
        } else {
            val listState = rememberPersistentLazyListState(
                key = "speech_list",
                isReady = true,
                itemCount = sections!!.size + 1
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item(key = "speech_levels_intro") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "speech_levels_intro")
                        ) {
                            SectionIntroCard(
                                spec = SectionIntroSpec(
                                    summaryNepali = "कोरियन भाषामा हामीले कसलाई बोलिरहेका छौँ, सम्बन्ध कस्तो छ र कस्तो अवस्थामा छौँ भन्ने कुराले बोल्ने शैली परिवर्तन हुन्छ। यस पाठमा चारवटा मुख्य समूह — 해요체, 하십시오체, 해체 / 반말 र 높임말 — नियम, तुलना, संवाद र अभ्याससहित छन्।",
                                    examples = listOf(
                                        SectionIntroExample("해요체 (Haeyo-che)", "सामान्य आदरपूर्ण शैली — दैनिक बोलचालमा सबभन्दा धेरै प्रयोग हुने।"),
                                        SectionIntroExample("하십시오체 (Hasipsio-che)", "औपचारिक आदरपूर्ण शैली — भाषण, समाचार, कार्यालय र घोषणामा।"),
                                        SectionIntroExample("해체 / 반말 (Hae-che / Banmal)", "अनौपचारिक शैली — नजिकको साथी वा आफूभन्दा सानो व्यक्तिसँग।"),
                                        SectionIntroExample("높임말 (Nopimmal)", "आदर देखाउने भाषा — -시- र विशेष आदरपूर्ण शब्दहरू।")
                                    ),
                                    testTag = "speech_levels_intro_card"
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }

                    itemsIndexed(sections!!, key = { _, sec -> sec.id }) { index, sec ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, sec.id)
                        ) {
                            MinimalListNavigationRow(
                                title = sec.title,
                                secondary = sec.nepaliTitle,
                                testTag = "speech_level_row_${sec.id}",
                                colorIndex = index,
                                onClick = { onOpenSection(sec.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpeechLevelDetailScreen(
    sectionId: String,
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val sections by produceState<List<SpeechLevelSection>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadSpeechLevels(context) }
    }
    val section = remember(sections, sectionId) { sections?.firstOrNull { it.id == sectionId } }

    val sectionIndex = remember(sections, sectionId) {
        (sections?.indexOfFirst { it.id == sectionId } ?: 0).coerceAtLeast(0)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = section?.title ?: "Speech Levels",
            onBackClick = onBackClick,
            backTestTag = "speech_level_detail_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (sections == null) {
            CenteredLoader(Modifier.weight(1f))
        } else if (section != null && section.items.isNotEmpty()) {
            val listState = rememberPersistentLazyListState(
                key = "speech_full_$sectionId",
                isReady = true,
                itemCount = section.items.size + 1
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (section.nepaliTitle.isNotBlank() || section.ruleNepali.isNotBlank()) {
                        item(key = "speech_section_intro") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, "speech_section_intro")
                                    .padding(bottom = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (section.nepaliTitle.isNotBlank()) {
                                    Text(
                                        text = section.nepaliTitle,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (section.ruleNepali.isNotBlank()) {
                                    Text(
                                        text = section.ruleNepali,
                                        fontSize = 14.5.sp,
                                        lineHeight = 22.sp,
                                        color = MinimalTextSecondary
                                    )
                                }
                                HorizontalDivider(
                                    color = MinimalBorderSubtle,
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }

                    itemsIndexed(section.items, key = { idx, it -> "${idx}_${it.label}" }) { idx, item ->
                        val allExamples = remember(item) {
                            buildList {
                                if (item.exampleKorean.isNotBlank() && !item.nepali.contains(item.exampleKorean)) {
                                    add(KoreanNepaliExample(item.exampleKorean, item.exampleNepali))
                                }
                                addAll(item.examples)
                            }
                        }
                        val subNumber = "${sectionIndex + 1}.${idx + 1}"

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "${idx}_${item.label}"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                                ) {
                                    Text(
                                        text = subNumber,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = item.label,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (item.situation.isNotBlank()) {
                                Text(
                                    text = item.situation,
                                    fontSize = 13.sp,
                                    color = MinimalTextSecondary
                                )
                            }

                            if (item.form.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                ) {
                                    Text(
                                        text = item.form,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }

                            if (looksLikeMarkdown(item.nepali)) {
                                GrammarMarkdownView(
                                    markdown = item.nepali,
                                    onSpeakKorean = { viewModel.speakKorean(it) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Text(
                                    text = item.nepali,
                                    fontSize = 14.5.sp,
                                    lineHeight = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (allExamples.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MinimalBorderSubtle),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(vertical = 4.dp, horizontal = 6.dp)) {
                                        allExamples.forEachIndexed { exIdx, ex ->
                                            CleanExampleRow(
                                                korean = ex.korean,
                                                nepali = ex.nepali,
                                                onSpeak = { viewModel.speakKorean(ex.korean) }
                                            )
                                            if (exIdx < allExamples.lastIndex) {
                                                HorizontalDivider(
                                                    color = MinimalBorderSubtle,
                                                    thickness = 1.dp,
                                                    modifier = Modifier.padding(horizontal = 10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (idx < section.items.lastIndex) {
                                HorizontalDivider(
                                    color = MinimalBorderSubtle,
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(top = 8.dp)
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
fun ShortenedWordsScreen(
    onOpenCategory: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val categories by produceState<List<ShortenedWordCategory>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadShortenedWords(context) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = "줄임말",
            onBackClick = onBackClick,
            backTestTag = "shortened_words_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (categories == null) {
            CenteredLoader(Modifier.weight(1f))
        } else {
            val listState = rememberPersistentLazyListState(
                key = "shortened_list",
                isReady = true,
                itemCount = categories!!.size + 1
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item(key = "shortened_words_intro") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "shortened_words_intro")
                        ) {
                            SectionIntroCard(
                                spec = SectionIntroSpec(
                                    summaryNepali = "कोरियाली मान्छेहरू बोल्दा छिटो र सहज बनाउन लामा शब्द वा नाम + कणलाई जोडेर छोटो बनाउँछन् — यसलाई Shortened Words / Contractions (줄임말) भनिन्छ। किताबमा पूरा रूप देखिए पनि वास्तविक बोलचाल, नाटक र टिभीमा यही छोटो रूप धेरै सुनिन्छ।",
                                    examples = listOf(
                                        SectionIntroExample("이것을 → 이걸", "यो कुरालाई ('이것은 → 이건', '그것을 → 그걸')।"),
                                        SectionIntroExample("나는 → 난 · 너는 → 넌", "म त / तिमी त (दैनिक बोलचालको छोटो रूप)।"),
                                        SectionIntroExample("무엇 → 뭐 · 어떻게 → 어떡해", "के / अब के गर्ने (बोल्दा सधैँ छोटो प्रयोग हुन्छ)।"),
                                        SectionIntroExample("아르바이트 → 알바 · 편의점 → 편돌이", "पार्ट-टाइम काम / कन्भिनियन्स स्टोरसँग जोडिएका छोटकरी शब्द।")
                                    ),
                                    testTag = "shortened_words_intro_card"
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                            HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                        }
                    }

                    itemsIndexed(categories!!, key = { _, cat -> cat.id }) { index, cat ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, cat.id)
                        ) {
                            MinimalListNavigationRow(
                                title = cat.title,
                                secondary = "${cat.items.size} contractions · ${cat.nepaliTitle}",
                                testTag = "shortened_cat_${cat.id}",
                                colorIndex = index,
                                onClick = { onOpenCategory(cat.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShortenedWordsDetailScreen(
    categoryId: String,
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }
    val context = LocalContext.current
    val categories by produceState<List<ShortenedWordCategory>?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) { OthersContentLoader.loadShortenedWords(context) }
    }
    val category = remember(categories, categoryId) { categories?.firstOrNull { it.id == categoryId } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        MinimalOthersTopBar(
            title = category?.title ?: "Shortened Words",
            onBackClick = onBackClick,
            backTestTag = "shortened_detail_back_btn"
        )
        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (categories == null) {
            CenteredLoader(Modifier.weight(1f))
        } else if (category != null && category.items.isNotEmpty()) {
            val listState = rememberPersistentLazyListState(
                key = "shortened_full_$categoryId",
                isReady = true,
                itemCount = category.items.size
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    itemsIndexed(category.items, key = { idx, it -> "${idx}_${it.shortForm}" }) { idx, item ->
                        val allExamples = remember(item) {
                            buildList {
                                if (item.exampleKorean.isNotBlank()) {
                                    add(KoreanNepaliExample(item.exampleKorean, item.exampleNepali))
                                }
                                addAll(item.examples)
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "${idx}_${item.shortForm}"),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${idx + 1}.  ${item.fullForm}  →  ${item.shortForm}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = item.nepali,
                                        fontSize = 14.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.speakKorean(item.exampleKorean.ifBlank { item.shortForm }) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Listen",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            if (allExamples.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MinimalBorderSubtle),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(vertical = 4.dp, horizontal = 6.dp)) {
                                        allExamples.forEachIndexed { exIdx, ex ->
                                            CleanExampleRow(
                                                korean = ex.korean,
                                                nepali = ex.nepali,
                                                onSpeak = { viewModel.speakKorean(ex.korean) }
                                            )
                                            if (exIdx < allExamples.lastIndex) {
                                                HorizontalDivider(
                                                    color = MinimalBorderSubtle,
                                                    thickness = 1.dp,
                                                    modifier = Modifier.padding(horizontal = 10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (idx < category.items.lastIndex) {
                                HorizontalDivider(
                                    color = MinimalBorderSubtle,
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
