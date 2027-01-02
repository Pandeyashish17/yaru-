package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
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
import com.example.data.AddressTermsGuideLoader
import com.example.data.AuxiliaryVerbsGuideLoader
import com.example.data.HonorificsGuideLoader
import com.example.data.IndirectSpeechGuideLoader
import com.example.data.NegationGuideLoader
import com.example.data.NuanceEndingsGuideLoader
import com.example.data.StudyProgressStore
import com.example.data.TenseChapter
import com.example.data.TenseGuide
import com.example.ui.GrammarViewModel
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun NegationChaptersScreen(
    viewModel: GrammarViewModel,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideChaptersScreen(
        title = "Negation & Refusals",
        subtitleFallback = "20 Parts · नेपाली व्याख्या र उदाहरण",
        progressKey = "negation_last_chapter",
        testTagPrefix = "negation",
        intro = SectionIntroSpec(
            summaryNepali = "कोरियाली भाषामा 'नाइँ', 'नगर्नु' वा 'गर्न नसक्नु' भन्ने सबै तरिका (Negation & Refusals) यहाँ २० भागमा सरल नेपालीमा सिकाइएको छ। मुख्य भिन्नता: आफ्नै इच्छाले नगर्नु भन्न '안 / -지 않다' र बाध्यता वा क्षमता नभएर गर्न नसक्नु भन्न '못 / -지 못하다' प्रयोग हुन्छ। नम्र भएर प्रस्ताव अस्वीकार गर्ने तरिका पनि यहाँ छन्।",
            examples = listOf(
                SectionIntroExample("오늘 안 가요.", "आज जाँदिनँ (आफ्नै निर्णयले नगर्नु — I'm not going)।"),
                SectionIntroExample("바빠서 못 가요.", "व्यस्त भएर जान सक्दिनँ (बाध्यता — Can't go)।"),
                SectionIntroExample("김치를 먹지 않아요.", "किम्ची खाँदिनँ ('-지 않다' औपचारिक/लिखित रूप)।"),
                SectionIntroExample("여기서는 담배를 피우지 마세요.", "यहाँ चुरोट नपिउनुहोस् ('-지 마세요' निषेध)।")
            )
        ),
        loadGuide = { ctx -> NegationGuideLoader.loadGuide(ctx) },
        onSelectChapter = onSelectChapter,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun NegationDetailScreen(
    initialChapterIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideDetailScreen(
        titleFallback = "Negation & Refusals",
        progressKey = "negation_last_chapter",
        testTagPrefix = "negation",
        initialChapterIndex = initialChapterIndex,
        loadGuide = { ctx -> NegationGuideLoader.loadGuide(ctx) },
        viewModel = viewModel,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun HonorificsChaptersScreen(
    viewModel: GrammarViewModel,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SpecialHonorificsListScreen(
        viewModel = viewModel,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun HonorificsDetailScreen(
    initialChapterIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideDetailScreen(
        titleFallback = "Special Honorifics",
        progressKey = "honorifics_last_chapter",
        testTagPrefix = "honorifics",
        initialChapterIndex = initialChapterIndex,
        loadGuide = { ctx -> HonorificsGuideLoader.loadGuide(ctx) },
        viewModel = viewModel,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun IndirectSpeechChaptersScreen(
    viewModel: GrammarViewModel,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideChaptersScreen(
        title = "Indirect / Reported Speech",
        subtitleFallback = "32 Parts · -다고 · -라고 · -자고 · -냐고",
        progressKey = "indirect_speech_last_chapter",
        testTagPrefix = "indirect_speech",
        intro = SectionIntroSpec(
            summaryNepali = "अरू कसैले भनेको, सोधेको, अराएको वा प्रस्ताव गरेको कुरालाई तेस्रो व्यक्तिलाई सुनाउन Indirect / Reported Speech (간접 화법) प्रयोग गरिन्छ। वाक्यको प्रकारअनुसार ४ वटा मुख्य रूप हुन्छन्: कथन ('-다고'), प्रश्न ('-냐고'), आदेश ('-(으)라고'), र प्रस्ताव ('-자고')। बोलचालमा यी छोटिएर '-대요, -냬요, -래요, -재요' पनि बन्छन्।",
            examples = listOf(
                SectionIntroExample("내일 온다고 했어요.", "भोलि आउँछु भन्नुभयो (कथन / Statement: '-다고')।"),
                SectionIntroExample("어디 가냐고 물었어요.", "कहाँ जाने भनेर सोध्यो (प्रश्न / Question: '-냐고')।"),
                SectionIntroExample("조용히 하라고 했어요.", "चुप लाग भन्नुभयो (आदेश / Command: '-(으)라고')।"),
                SectionIntroExample("같이 먹자고 했어요.", "सँगै खाऊँ भन्यो (प्रस्ताव / Suggestion: '-자고')।")
            )
        ),
        loadGuide = { ctx -> IndirectSpeechGuideLoader.loadGuide(ctx) },
        onSelectChapter = onSelectChapter,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun IndirectSpeechDetailScreen(
    initialChapterIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideDetailScreen(
        titleFallback = "Indirect / Reported Speech",
        progressKey = "indirect_speech_last_chapter",
        testTagPrefix = "indirect_speech",
        initialChapterIndex = initialChapterIndex,
        loadGuide = { ctx -> IndirectSpeechGuideLoader.loadGuide(ctx) },
        viewModel = viewModel,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun AddressTermsChaptersScreen(
    viewModel: GrammarViewModel,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideChaptersScreen(
        title = "Address Terms & Ranks",
        subtitleFallback = "17 Parts · 호칭 · नेपाली व्याख्या र उदाहरण",
        progressKey = "address_terms_last_chapter",
        testTagPrefix = "address_terms",
        intro = SectionIntroSpec(
            summaryNepali = "कोरियामा आफूभन्दा ठूला मान्छेलाई वा अफिसमा सहकर्मीलाई सिधै नामले मात्र बोलाइँदैन; उमेर, लिङ्ग, सम्बन्ध र अफिसको पद (Office Rank / 호칭) अनुसार बोलाइन्छ। कसलाई '형, 오빠, 씨, 님, 과장님' भन्ने र कस्तो अवस्थामा बोलाउँदा सम्मानजनक हुन्छ भन्ने पूरा नियम यहाँ छ।",
            examples = listOf(
                SectionIntroExample("형 / 누나 (पुरुषले भन्ने)", "दाइ / दिदी (केटा मान्छेले आफूभन्दा ठूलालाई बोलाउँदा)।"),
                SectionIntroExample("오빠 / 언니 (महिलाले भन्ने)", "दाइ / दिदी (केटी मान्छेले आफूभन्दा ठूलालाई बोलाउँदा)।"),
                SectionIntroExample("민수 씨 / 수지 씨", "मिन्सु जी / सुजी जी (सहकर्मी वा परिचितलाई नम्र बोलाइ)।"),
                SectionIntroExample("사장님 / 팀장님 / 과장님", "साहुजी / टिम लिडर / म्यानेजरज्यू (कम्पनीका पद)।")
            )
        ),
        loadGuide = { ctx -> AddressTermsGuideLoader.loadGuide(ctx) },
        onSelectChapter = onSelectChapter,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun AddressTermsDetailScreen(
    initialChapterIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideDetailScreen(
        titleFallback = "Address Terms & Ranks",
        progressKey = "address_terms_last_chapter",
        testTagPrefix = "address_terms",
        initialChapterIndex = initialChapterIndex,
        loadGuide = { ctx -> AddressTermsGuideLoader.loadGuide(ctx) },
        viewModel = viewModel,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun NuanceEndingsChaptersScreen(
    viewModel: GrammarViewModel,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideChaptersScreen(
        title = "Nuance & Emotion Endings",
        subtitleFallback = "11 Parts · -네요 · -거든요 · -잖아요 · -더라고요",
        progressKey = "nuance_endings_last_chapter",
        testTagPrefix = "nuance_endings",
        intro = SectionIntroSpec(
            summaryNepali = "साधारण '-아요/어요' मात्र बोल्दा वाक्य एकदमै सरल सुनिन्छ। कोरियाली मान्छेजस्तै स्वाभाविक रूपमा आश्चर्य, कारण, सम्झना, निश्चितता वा मनको भावना (Emotion & Nuance) झल्काउन वाक्यको अन्त्यमा '-네요, -거든요, -잖아요, -더라고요' जस्ता endings जोडिन्छन्।",
            examples = listOf(
                SectionIntroExample("날씨가 정말 좋네요!", "मौसम कति राम्रो रहेछ नि! (आश्चर्य/प्रशंसा — '-네요')।"),
                SectionIntroExample("지금 바쁘거든요.", "अहिले व्यस्त छु नि त (कारण/खुलासा — '-거든요')।"),
                SectionIntroExample("아까 말했잖아요!", "अघि नै भनिसकेँ नि! (सुन्नेलाई थाहा भएको कुरा — '-잖아요')।"),
                SectionIntroExample("어제 거기 춥더라고요.", "हिजो त्यहाँ जाडो रहेछ (आफूले भोगेको सम्झना — '-더라고요')।")
            )
        ),
        loadGuide = { ctx -> NuanceEndingsGuideLoader.loadGuide(ctx) },
        onSelectChapter = onSelectChapter,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun NuanceEndingsDetailScreen(
    initialChapterIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideDetailScreen(
        titleFallback = "Nuance & Emotion Endings",
        progressKey = "nuance_endings_last_chapter",
        testTagPrefix = "nuance_endings",
        initialChapterIndex = initialChapterIndex,
        loadGuide = { ctx -> NuanceEndingsGuideLoader.loadGuide(ctx) },
        viewModel = viewModel,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun AuxiliaryVerbsChaptersScreen(
    viewModel: GrammarViewModel,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideChaptersScreen(
        title = "Auxiliary Verbs (보조 용언)",
        subtitleFallback = "20 Parts · -아/어 보다 · -고 싶다 · -아/어 버리다 · -고 있다",
        progressKey = "auxiliary_verbs_last_chapter",
        testTagPrefix = "auxiliary_verbs",
        intro = SectionIntroSpec(
            summaryNepali = "मुख्य क्रिया (Main Verb) को पछाडि अर्को सहयोगी क्रिया (Auxiliary Verb — 보조 용언) जोडेर काम गर्ने तरिका, चाहना (want), प्रयास (try), निरन्तरता (currently doing) वा काम पूरै सकिएको भाव (completion/regret) जनाइन्छ। कोरियाली बोली बुझ्न र बनाउन यी २० pattern अनिवार्य चाहिन्छन्।",
            examples = listOf(
                SectionIntroExample("먹어 보다", "चाखेर हेर्नु / प्रयास गर्नु ('-아/어 보다' = Try doing)।"),
                SectionIntroExample("한국에 가고 싶어요.", "कोरिया जान चाहन्छु ('-고 싶다' = Want to)।"),
                SectionIntroExample("지금 공부하고 있어요.", "अहिले पढिरहेको छु ('-고 있다' = Progressive)।"),
                SectionIntroExample("우산을 잃어버렸어요.", "छाता हराइहालेँ ('-아/어 버리다' = पछुतो/पूर्ण समाप्ति)।")
            )
        ),
        loadGuide = { ctx -> AuxiliaryVerbsGuideLoader.loadGuide(ctx) },
        onSelectChapter = onSelectChapter,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
fun AuxiliaryVerbsDetailScreen(
    initialChapterIndex: Int,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MarkdownGuideDetailScreen(
        titleFallback = "Auxiliary Verbs (보조 용언)",
        progressKey = "auxiliary_verbs_last_chapter",
        testTagPrefix = "auxiliary_verbs",
        initialChapterIndex = initialChapterIndex,
        loadGuide = { ctx -> AuxiliaryVerbsGuideLoader.loadGuide(ctx) },
        viewModel = viewModel,
        onNavigateToSearch = onNavigateToSearch,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@Composable
private fun MarkdownGuideChaptersScreen(
    title: String,
    subtitleFallback: String,
    progressKey: String,
    testTagPrefix: String,
    intro: SectionIntroSpec,
    loadGuide: (android.content.Context) -> TenseGuide,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current

    val guide by produceState<TenseGuide?>(initialValue = null, context, testTagPrefix) {
        value = withContext(Dispatchers.IO) { loadGuide(context) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("${testTagPrefix}_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 21.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = guide?.let { "${it.chapters.size} Parts · नेपाली व्याख्या र उदाहरण" } ?: subtitleFallback,
                            fontSize = 11.5.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onNavigateToSearch,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${testTagPrefix}_search_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        val loadedGuide = guide
        if (loadedGuide == null) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        } else {
            val lastChapterIdx = StudyProgressStore.getInt(context, progressKey, -1)
            val resumeChapter = loadedGuide.chapters.getOrNull(lastChapterIdx)
            val listState = rememberPersistentLazyListState(
                key = "${testTagPrefix}_chapters",
                isReady = loadedGuide.chapters.isNotEmpty(),
                itemCount = loadedGuide.chapters.size + 5
            )

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "${testTagPrefix}_intro") {
                        Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "${testTagPrefix}_intro")) {
                            SectionIntroCard(
                                spec = intro.copy(testTag = "${testTagPrefix}_intro_card")
                            )
                        }
                    }

                    if (resumeChapter != null) {
                        item(key = "${testTagPrefix}_resume") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, "${testTagPrefix}_resume")
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectChapter(resumeChapter.index) }
                                    .testTag("${testTagPrefix}_resume_btn")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Continue Reading · ${resumeChapter.badge}",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = resumeChapter.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            lineHeight = 19.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            maxLines = 2,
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

                    item(key = "${testTagPrefix}_parts_label") {
                        Text(
                            text = "Parts (${loadedGuide.chapters.size})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MinimalTextSecondary,
                            modifier = Modifier
                                .depthScrollEffect(listState, "${testTagPrefix}_parts_label")
                                .padding(top = 2.dp, bottom = 2.dp)
                        )
                    }

                    items(loadedGuide.chapters, key = { it.index }) { chapter ->
                        Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, chapter.index)) {
                            GuideChapterCard(
                                chapter = chapter,
                                testTag = "${testTagPrefix}_chapter_card_${chapter.index}",
                                onClick = { onSelectChapter(chapter.index) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideChapterCard(
    chapter: TenseChapter,
    testTag: String,
    onClick: () -> Unit
) {
    val shortBadge = if (chapter.badge.startsWith("Part ")) {
        chapter.badge.removePrefix("Part ")
    } else {
        "★"
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MinimalBorder),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = shortBadge,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapter.badge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MinimalTextMuted
                    )
                    Text(
                        text = chapter.title,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (chapter.preview.isNotBlank() && chapter.preview != chapter.title) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = chapter.preview,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = MinimalTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open ${chapter.badge}",
                tint = MinimalTextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun MarkdownGuideDetailScreen(
    titleFallback: String,
    progressKey: String,
    testTagPrefix: String,
    initialChapterIndex: Int,
    loadGuide: (android.content.Context) -> TenseGuide,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val guide by produceState<TenseGuide?>(initialValue = null, context, testTagPrefix) {
        value = withContext(Dispatchers.IO) { loadGuide(context) }
    }

    var currentChapterIndex by rememberSaveable(initialChapterIndex, testTagPrefix) {
        mutableIntStateOf(initialChapterIndex.coerceAtLeast(0))
    }

    val chapters = guide?.chapters.orEmpty()
    val safeIndex = currentChapterIndex.coerceIn(0, (chapters.size - 1).coerceAtLeast(0))
    val currentChapter: TenseChapter? = chapters.getOrNull(safeIndex)

    val listState = rememberPersistentLazyListState(
        key = "${testTagPrefix}_detail_ch_$safeIndex",
        isReady = currentChapter != null,
        itemCount = (currentChapter?.blocks?.size ?: 0) + 2
    )
    val chapterStripState = rememberLazyListState()

    LaunchedEffect(safeIndex, guide) {
        if (guide != null && safeIndex in guide!!.chapters.indices) {
            StudyProgressStore.putInt(context, progressKey, safeIndex)
            chapterStripState.animateScrollToItem(safeIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("${testTagPrefix}_detail_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = currentChapter?.title ?: titleFallback,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentChapter?.badge ?: titleFallback,
                            fontSize = 11.5.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            currentChapter?.let { ch ->
                                clipboardManager.setText(AnnotatedString(ch.rawText))
                                Toast.makeText(context, "Copied ${ch.badge}!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("${testTagPrefix}_detail_copy_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy part",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onNavigateToSearch,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("${testTagPrefix}_detail_search_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (chapters.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface
            ) {
                LazyRow(
                    state = chapterStripState,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(chapters, key = { _, ch -> ch.index }) { idx, ch ->
                        val selected = idx == safeIndex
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
                                .clickable { currentChapterIndex = idx }
                                .testTag("${testTagPrefix}_pill_${ch.index}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = ch.badge,
                                    fontSize = 12.sp,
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
        }

        if (currentChapter == null) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "${testTagPrefix}_header_${currentChapter.index}") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MinimalBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "${testTagPrefix}_header_${currentChapter.index}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = currentChapter.badge,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MinimalTextSecondary
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = currentChapter.title,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 23.sp
                                )
                            }
                        }
                    }

                    itemsIndexed(
                        items = currentChapter.blocks,
                        key = { idx, _ -> "${testTagPrefix}_ch_${currentChapter.index}_blk_$idx" }
                    ) { idx, block ->
                        Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "${testTagPrefix}_ch_${currentChapter.index}_blk_$idx")) {
                            TenseBlockRenderer(
                                block = block,
                                onSpeak = { text -> viewModel.speakKorean(text) }
                            )
                        }
                    }

                    item(key = "${testTagPrefix}_nav_${currentChapter.index}") {
                        Column(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "${testTagPrefix}_nav_${currentChapter.index}")) {
                        Spacer(modifier = Modifier.height(6.dp))
                        HorizontalDivider(color = MinimalBorderSubtle)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (safeIndex > 0) {
                                val prev = chapters[safeIndex - 1]
                                OutlinedButton(
                                    onClick = { currentChapterIndex = safeIndex - 1 },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MinimalBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("${testTagPrefix}_prev_chapter_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = prev.badge,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            if (safeIndex + 1 < chapters.size) {
                                val next = chapters[safeIndex + 1]
                                OutlinedButton(
                                    onClick = { currentChapterIndex = safeIndex + 1 },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MinimalBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("${testTagPrefix}_next_chapter_btn")
                                ) {
                                    Text(
                                        text = next.badge,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                        }
                    }
                }
            }
        }
    }
}
