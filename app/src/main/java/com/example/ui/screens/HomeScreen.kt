package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StudyProgressStore
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppFooter
import com.example.ui.components.GlobalSearchBarTrigger
import com.example.ui.components.VoiceSpeedTopButton
import com.example.ui.components.rememberPersistentScrollState

private enum class HomeSectionTab(val label: String) {
    ALL("All"),
    BASICS("Basics"),
    BOOKS("Books"),
    GRAMMAR("Grammar")
}

private data class StudyModuleItem(
    val number: Int,
    val title: String,
    val subtitle: String,
    val testTag: String,
    val section: HomeSectionTab,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    viewModel: GrammarViewModel,
    onNavigateToWords: () -> Unit,
    onNavigateToGrammar: () -> Unit,
    onNavigateToHangul: () -> Unit,
    onNavigateToBasicMeanings: () -> Unit,
    onNavigateToBatchim: () -> Unit,
    onNavigateToCounters: () -> Unit,
    onNavigateToBookMeanings: () -> Unit,
    onNavigateToBooks: () -> Unit,
    onNavigateToPhrases: () -> Unit,
    onNavigateToIrregularVerbs: () -> Unit,
    onNavigateToIrregularVerbsAndPhrases: () -> Unit = onNavigateToIrregularVerbs,
    onNavigateToSaved: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToVerbs: () -> Unit = {},
    onNavigateToTense: () -> Unit = {},
    onNavigateToQuestions: () -> Unit = {},
    onNavigateToConfusingGrammar: () -> Unit = {},
    onNavigateToNegation: () -> Unit = {},
    onNavigateToHonorifics: () -> Unit = {},
    onNavigateToSpokenFillers: () -> Unit = {},
    onNavigateToMimeticIdioms: () -> Unit = {},
    onNavigateToIndirectSpeech: () -> Unit = {},
    onNavigateToNuanceEndings: () -> Unit = {},
    onNavigateToAuxiliaryVerbs: () -> Unit = {},
    onNavigateToPassiveCausative: () -> Unit = {},
    onNavigateToSurvivalGuides: () -> Unit = {},
    onNavigateToTextingShorthand: () -> Unit = {},
    onNavigateToProverbs: () -> Unit = {},
    onNavigateToAddressTerms: () -> Unit = {},
    onNavigateToAdverbs: () -> Unit = {},
    onNavigateToConnectors: () -> Unit = {},
    onNavigateToLibraryBooks: () -> Unit = {},
    onNavigateToSpacingRules: () -> Unit = {},
    onNavigateToNounModifying: () -> Unit = {},
    onNavigateToDemonstrativesQuestions: () -> Unit = {},
    onNavigateToLoanwords: () -> Unit = {},
    onNavigateToPracticeTime: () -> Unit = {},
    onNavigateToPracticePrice: () -> Unit = {},
    onNavigateToEarTraining: () -> Unit = {},
    onNavigateToSentenceBuilding: () -> Unit = {},
    onNavigateToDialoguesPassages: () -> Unit = {},
    onNavigateToGrammarQuiz: () -> Unit = {},
    onNavigateToSpeechLevels: () -> Unit = {},
    onNavigateToShortenedWords: () -> Unit = {},
    onNavigateToHanjaRoots: () -> Unit = {},
    onNavigateToCollocations: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val words by viewModel.allVocabularyWords.collectAsStateWithLifecycle()
    val grammarItems by viewModel.allItems.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

    val totalSaved = words.count { it.isBookmarked } + grammarItems.count { it.isBookmarked }
    var selectedTab by remember {
        val raw = StudyProgressStore.getString(context, "home_selected_tab", HomeSectionTab.ALL.name)
        mutableStateOf(HomeSectionTab.entries.firstOrNull { it.name == raw } ?: HomeSectionTab.ALL)
    }
    val scrollState = rememberPersistentScrollState("home_tab_${selectedTab.name}", isReady = true)
    val selectHomeTab: (HomeSectionTab) -> Unit = { tab ->
        selectedTab = tab
        StudyProgressStore.putString(context, "home_selected_tab", tab.name)
    }

    val foundationsModules = listOf(
        StudyModuleItem(
            number = 1,
            title = "Batchim Rules (받침 · 발음)",
            subtitle = "7 batchim · double · liaison · nasal · tense · 12 rules",
            testTag = "home_card_batchim",
            section = HomeSectionTab.BASICS,
            onClick = onNavigateToBatchim
        ),
        StudyModuleItem(
            number = 2,
            title = "Basic Meaning (기초 표현)",
            subtitle = "days · numbers · vocabulary · verbs",
            testTag = "home_card_basic_meanings",
            section = HomeSectionTab.BASICS,
            onClick = onNavigateToBasicMeanings
        )
    )

    val booksModules = listOf(
        StudyModuleItem(
            number = 3,
            title = "Book (교재 PDF & Audio)",
            subtitle = "60 chapters · PDFs & audio",
            testTag = "home_card_books",
            section = HomeSectionTab.BOOKS,
            onClick = onNavigateToBooks
        ),
        StudyModuleItem(
            number = 4,
            title = "Book Meaning (교재 단어)",
            subtitle = "60 chapters · word tables",
            testTag = "home_card_book_meanings",
            section = HomeSectionTab.BOOKS,
            onClick = onNavigateToBookMeanings
        )
    )

    val grammarModules = listOf(
        StudyModuleItem(
            number = 5,
            title = "Verbs & Adjectives (동사 · 형용사)",
            subtitle = "alphabetical verbs & adjectives",
            testTag = "home_card_verbs",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToVerbs
        ),
        StudyModuleItem(
            number = 6,
            title = "Tense (시제)",
            subtitle = "present · past · future · 20 chapters",
            testTag = "home_card_tense",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToTense
        ),
        StudyModuleItem(
            number = 7,
            title = "Grammar (문법)",
            subtitle = "noun particles · verb endings",
            testTag = "home_card_grammar",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToGrammar
        ),
        StudyModuleItem(
            number = 8,
            title = "Negation & Refusals (부정 표현)",
            subtitle = "안 · 못 · -지 않다 · -지 말다 · 20 parts",
            testTag = "home_card_negation",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToNegation
        ),
        StudyModuleItem(
            number = 9,
            title = "How to Ask Questions",
            subtitle = "question words · endings · 36 parts",
            testTag = "home_card_questions",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToQuestions
        ),
        StudyModuleItem(
            number = 10,
            title = "Auxiliary Verbs (보조 용언)",
            subtitle = "-아/어 보다 · -고 싶다 · -아/어 버리다 · 20 parts",
            testTag = "home_card_auxiliary_verbs",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToAuxiliaryVerbs
        ),
        StudyModuleItem(
            number = 11,
            title = "Irregular Verbs (불규칙 동사)",
            subtitle = "7 irregular verb patterns",
            testTag = "home_card_irregular_verbs",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToIrregularVerbs
        ),
        StudyModuleItem(
            number = 12,
            title = "Connectors (접속사)",
            subtitle = "그리고, 그래서, 그런데, 근데, 하지만",
            testTag = "home_card_connectors",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToConnectors
        ),
        StudyModuleItem(
            number = 13,
            title = "Adverbs (부사)",
            subtitle = "아주, 빨리, 잘, 아직, 벌써",
            testTag = "home_card_adverbs",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToAdverbs
        ),
        StudyModuleItem(
            number = 14,
            title = "Indirect Speech (간접화법)",
            subtitle = "-다고 · -(으)라고 · -자고 · -냐고 · 32 parts",
            testTag = "home_card_indirect_speech",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToIndirectSpeech
        ),
        StudyModuleItem(
            number = 15,
            title = "Nuance & Emotion Endings (종결어미)",
            subtitle = "-네요 · -거든요 · -잖아요 · -더라고요 · 11 parts",
            testTag = "home_card_nuance_endings",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToNuanceEndings
        ),
        StudyModuleItem(
            number = 16,
            title = "Confusing Grammar (헷갈리는 문법)",
            subtitle = "noun · verb · future · 면서 vs 다가",
            testTag = "home_card_confusing_grammar",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToConfusingGrammar
        )
    )

    val othersModules = listOf(
        StudyModuleItem(
            number = 17,
            title = "Korean Phrases",
            subtitle = "situations · topics · flashcards",
            testTag = "home_card_phrases",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToPhrases
        ),
        StudyModuleItem(
            number = 18,
            title = "Speech Levels (높임말 · 말투)",
            subtitle = "",
            testTag = "home_card_speech_levels",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToSpeechLevels
        ),
        StudyModuleItem(
            number = 19,
            title = "Address Terms & Ranks (호칭)",
            subtitle = "형 · 오빠 · 누나 · 언니 · 님 · 직장 서열",
            testTag = "home_card_address_terms",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToAddressTerms
        ),
        StudyModuleItem(
            number = 20,
            title = "Special Honorifics (특수 높임말)",
            subtitle = "드시다 · 주무시다 · 계시다 · 40 entries",
            testTag = "home_card_honorifics",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToHonorifics
        ),
        StudyModuleItem(
            number = 21,
            title = "Counters (단위 명사)",
            subtitle = "",
            testTag = "home_card_counters",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToCounters
        ),
        StudyModuleItem(
            number = 22,
            title = "Noun-Modifying Forms (관형형)",
            subtitle = "",
            testTag = "home_card_noun_modifying",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToNounModifying
        ),
        StudyModuleItem(
            number = 23,
            title = "Demonstratives & Questions (지시사)",
            subtitle = "",
            testTag = "home_card_demonstratives",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToDemonstrativesQuestions
        ),
        StudyModuleItem(
            number = 24,
            title = "Passive & Causative (피동 · 사동)",
            subtitle = "열리다 · 보이다 · 먹이다 · 68 entries",
            testTag = "home_card_passive_causative",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToPassiveCausative
        ),
        StudyModuleItem(
            number = 25,
            title = "Spacing Rules (띄어쓰기)",
            subtitle = "",
            testTag = "home_card_spacing_rules",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToSpacingRules
        ),
        StudyModuleItem(
            number = 26,
            title = "Verb-Noun Pairs (표현 짝)",
            subtitle = "",
            testTag = "home_card_collocations",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToCollocations
        ),
        StudyModuleItem(
            number = 27,
            title = "Fillers & Spoken Words (추임새)",
            subtitle = "fillers · reactions · softeners · endings",
            testTag = "home_card_spoken_fillers",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToSpokenFillers
        ),
        StudyModuleItem(
            number = 28,
            title = "Texting Shorthand (카톡 줄임말)",
            subtitle = "",
            testTag = "home_card_texting_shorthand",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToTextingShorthand
        ),
        StudyModuleItem(
            number = 29,
            title = "Shortened Words (줄임말)",
            subtitle = "",
            testTag = "home_card_shortened_words",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToShortenedWords
        ),
        StudyModuleItem(
            number = 30,
            title = "Loanwords & Konglish (외래어)",
            subtitle = "",
            testTag = "home_card_loanwords",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToLoanwords
        ),
        StudyModuleItem(
            number = 31,
            title = "Hanja Word Roots (한자어)",
            subtitle = "",
            testTag = "home_card_hanja_roots",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToHanjaRoots
        ),
        StudyModuleItem(
            number = 32,
            title = "Mimetic & Body Idioms (의성어)",
            subtitle = "두근두근 · 반짝반짝 · 눈이 높다 · 45 entries",
            testTag = "home_card_mimetic_idioms",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToMimeticIdioms
        ),
        StudyModuleItem(
            number = 33,
            title = "Proverbs & Idioms (속담 · 관용어)",
            subtitle = "100 proverbs · 50 idioms · meaning & examples",
            testTag = "home_card_proverbs",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToProverbs
        ),
        StudyModuleItem(
            number = 34,
            title = "Practice Time (시간 연습)",
            subtitle = "",
            testTag = "home_card_practice_time",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToPracticeTime
        ),
        StudyModuleItem(
            number = 35,
            title = "Practice Price (가격 연습)",
            subtitle = "",
            testTag = "home_card_practice_price",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToPracticePrice
        ),
        StudyModuleItem(
            number = 36,
            title = "Ear-Training & Dictation (받아쓰기)",
            subtitle = "minimal pairs · sound traps · blind dictation · 1,170 words",
            testTag = "home_card_ear_training",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToEarTraining
        ),
        StudyModuleItem(
            number = 37,
            title = "Sentence Building (문장 만들기)",
            subtitle = "",
            testTag = "home_card_sentence_building",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToSentenceBuilding
        ),
        StudyModuleItem(
            number = 38,
            title = "Dialogues & Passages (대화 · 읽기)",
            subtitle = "",
            testTag = "home_card_dialogues_passages",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToDialoguesPassages
        ),
        StudyModuleItem(
            number = 39,
            title = "Grammar Quiz (문법 퀴즈)",
            subtitle = "",
            testTag = "home_card_grammar_quiz",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToGrammarQuiz
        )
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Minimalist Monochrome Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Yaru",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        letterSpacing = (-0.3).sp
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = "한국어",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onNavigateToSearch,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_search_shortcut_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search all content",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    VoiceSpeedTopButton(testTag = "home_speed_control_btn")

                    IconButton(
                        onClick = onNavigateToSaved,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_saved_button")
                    ) {
                        if (totalSaved > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ) {
                                        Text(
                                            text = if (totalSaved > 99) "99+" else "$totalSaved",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bookmark,
                                    contentDescription = "Saved items",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.BookmarkBorder,
                                contentDescription = "Saved items",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.toggleTheme() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_theme_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDarkTheme) "Switch to light mode" else "Switch to dark mode",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)

            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (useNavigationRail) {
                    MonochromeNavigationRail(
                        selectedTab = selectedTab,
                        onSelectTab = selectHomeTab,
                        onOpenHangul = onNavigateToHangul,
                        onOpenSaved = onNavigateToSaved
                    )
                }

                // Main Study Canvas (centered max width on large tablets)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                            .verticalScroll(scrollState)
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Segmented Pill Tab Selector
                        SegmentedPillBar(
                            selectedTab = selectedTab,
                            onSelectTab = selectHomeTab
                        )

                        // Single Deep-Search Trigger
                        GlobalSearchBarTrigger(
                            onClick = onNavigateToSearch,
                            placeholder = "Search every word, grammar & PDF...",
                            testTag = "home_search_bar_btn"
                        )

                        // Featured High-Contrast Monochrome Hero Card
                        if (selectedTab == HomeSectionTab.ALL || selectedTab == HomeSectionTab.BASICS) {
                            FeaturedBannerCard(
                                title = "First Day? Hangul & Sounds",
                                subtitle = "19 consonants · 10 basic · 11 combined vowels",
                                onClick = onNavigateToHangul,
                                testTag = "home_card_hangul"
                            )
                        }

                        // Section 1: Foundations
                        if (selectedTab == HomeSectionTab.ALL || selectedTab == HomeSectionTab.BASICS) {
                            SectionHeaderTitle("Foundations")
                            foundationsModules.forEach { item ->
                                NumberedStudyCard(item = item)
                            }
                        }

                        // Section 2: Books & Audio
                        if (selectedTab == HomeSectionTab.ALL || selectedTab == HomeSectionTab.BOOKS) {
                            SectionHeaderTitle("Books & Audio")
                            booksModules.forEach { item ->
                                NumberedStudyCard(item = item)
                            }
                        }

                        // Section 3: Grammar & Expression
                        if (selectedTab == HomeSectionTab.ALL || selectedTab == HomeSectionTab.GRAMMAR) {
                            SectionHeaderTitle("Grammar & Expression")
                            grammarModules.forEach { item ->
                                NumberedStudyCard(item = item)
                            }
                        }

                        // Section 4: Others
                        if (selectedTab == HomeSectionTab.ALL || selectedTab == HomeSectionTab.GRAMMAR) {
                            SectionHeaderTitle("Others")
                            othersModules.forEach { item ->
                                NumberedStudyCard(item = item)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        AppFooter()
                        Spacer(modifier = Modifier.height(76.dp))
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onNavigateToLibraryBooks,
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 4.dp,
                pressedElevation = 6.dp
            ),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 20.dp)
                .testTag("home_fab_books_library")
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoStories,
                contentDescription = "Open Books Library",
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun MonochromeNavigationRail(
    selectedTab: HomeSectionTab,
    onSelectTab: (HomeSectionTab) -> Unit,
    onOpenHangul: () -> Unit,
    onOpenSaved: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(76.dp)
            .fillMaxHeight(),
        color = MaterialTheme.colorScheme.background
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 14.dp, horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                RailDestination(
                    label = "Learn",
                    icon = Icons.Outlined.School,
                    selected = selectedTab == HomeSectionTab.ALL,
                    onClick = { onSelectTab(HomeSectionTab.ALL) }
                )
                RailDestination(
                    label = "Hangul",
                    icon = Icons.Default.Translate,
                    selected = selectedTab == HomeSectionTab.BASICS,
                    onClick = {
                        onSelectTab(HomeSectionTab.BASICS)
                    }
                )
                RailDestination(
                    label = "Books",
                    icon = Icons.Outlined.AutoStories,
                    selected = selectedTab == HomeSectionTab.BOOKS,
                    onClick = { onSelectTab(HomeSectionTab.BOOKS) }
                )
                RailDestination(
                    label = "Grammar",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    selected = selectedTab == HomeSectionTab.GRAMMAR,
                    onClick = { onSelectTab(HomeSectionTab.GRAMMAR) }
                )
                RailDestination(
                    label = "Saved",
                    icon = Icons.Outlined.BookmarkBorder,
                    selected = false,
                    onClick = onOpenSaved
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
        }
    }
}

@Composable
private fun RailDestination(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
            modifier = Modifier
                .width(52.dp)
                .height(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) {
                MaterialTheme.colorScheme.onBackground
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SegmentedPillBar(
    selectedTab: HomeSectionTab,
    onSelectTab: (HomeSectionTab) -> Unit
) {
    val tabs = HomeSectionTab.entries
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = tab == selectedTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface
                        )
                        .clickable { onSelectTab(tab) }
                        .testTag("home_tab_${tab.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (index < tabs.lastIndex) {
                    val nextSelected = tabs[index + 1] == selectedTab
                    if (!isSelected && !nextSelected) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(20.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedBannerCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primary
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp)
                )

                    Text(
                        text = title,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open Hangul Guide",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SectionHeaderTitle(title: String) {
    Text(
        text = title,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
    )
}

@Composable
private fun NumberedStudyCard(
    item: StudyModuleItem
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = item.onClick)
            .testTag(item.testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${item.number}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = item.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
