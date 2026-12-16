package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.VoiceSourceMode
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppFooter
import com.example.ui.components.GlobalSearchBarTrigger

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
    onNavigateToVoiceLibrary: () -> Unit = {},
    onNavigateToVerbs: () -> Unit = {},
    onNavigateToTense: () -> Unit = {},
    onNavigateToConfusingGrammar: () -> Unit = {},
    onNavigateToAdverbs: () -> Unit = {},
    onNavigateToConnectors: () -> Unit = {},
    onNavigateToLibraryBooks: () -> Unit = {},
    onNavigateToSpacingRules: () -> Unit = {},
    onNavigateToNounModifying: () -> Unit = {},
    onNavigateToDemonstrativesQuestions: () -> Unit = {},
    onNavigateToLoanwords: () -> Unit = {},
    onNavigateToPracticeTime: () -> Unit = {},
    onNavigateToPracticePrice: () -> Unit = {},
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
    val voiceState by viewModel.voiceSettingsState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refreshVoiceSettings()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        viewModel.startVoiceDownload()
    }

    val startVoiceDownloadWithPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.startVoiceDownload()
        }
    }

    val totalSaved = words.count { it.isBookmarked } + grammarItems.count { it.isBookmarked }
    var selectedTab by rememberSaveable { mutableStateOf(HomeSectionTab.ALL) }
    val scrollState = rememberScrollState()

    val foundationsModules = listOf(
        StudyModuleItem(
            number = 1,
            title = "Batchim Rules (받침 발음)",
            subtitle = "7 final consonant rules · examples · audio",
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
            title = "Confusing Grammar (헷갈리는 문법)",
            subtitle = "noun · verb · future · 면서 vs 다가",
            testTag = "home_card_confusing_grammar",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToConfusingGrammar
        ),
        StudyModuleItem(
            number = 9,
            title = "Adverbs (부사)",
            subtitle = "아주, 빨리, 잘, 아직, 벌써",
            testTag = "home_card_adverbs",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToAdverbs
        ),
        StudyModuleItem(
            number = 10,
            title = "Connectors (접속사)",
            subtitle = "그리고, 그래서, 그런데, 근데, 하지만",
            testTag = "home_card_connectors",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToConnectors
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
            title = "Phrases (वाक्यांशहरू)",
            subtitle = "everyday conversation phrases",
            testTag = "home_card_phrases",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToPhrases
        )
    )

    val othersModules = listOf(
        StudyModuleItem(
            number = 13,
            title = "Counters (단위 명사)",
            subtitle = "",
            testTag = "home_card_counters",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToCounters
        ),
        StudyModuleItem(
            number = 14,
            title = "Spacing Rules (띄어쓰기)",
            subtitle = "",
            testTag = "home_card_spacing_rules",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToSpacingRules
        ),
        StudyModuleItem(
            number = 15,
            title = "Speech Levels (높임말 · 말투)",
            subtitle = "",
            testTag = "home_card_speech_levels",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToSpeechLevels
        ),
        StudyModuleItem(
            number = 16,
            title = "Shortened Words (줄임말)",
            subtitle = "",
            testTag = "home_card_shortened_words",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToShortenedWords
        ),
        StudyModuleItem(
            number = 17,
            title = "Hanja Word Roots (한자어)",
            subtitle = "",
            testTag = "home_card_hanja_roots",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToHanjaRoots
        ),
        StudyModuleItem(
            number = 18,
            title = "Verb-Noun Pairs (표현 짝)",
            subtitle = "",
            testTag = "home_card_collocations",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToCollocations
        ),
        StudyModuleItem(
            number = 19,
            title = "Noun-Modifying Forms (관형형)",
            subtitle = "",
            testTag = "home_card_noun_modifying",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToNounModifying
        ),
        StudyModuleItem(
            number = 20,
            title = "Demonstratives & Questions (지시사)",
            subtitle = "",
            testTag = "home_card_demonstratives",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToDemonstrativesQuestions
        ),
        StudyModuleItem(
            number = 21,
            title = "Loanwords & Konglish (외래어)",
            subtitle = "",
            testTag = "home_card_loanwords",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToLoanwords
        ),
        StudyModuleItem(
            number = 22,
            title = "Practice Time (시간 연습)",
            subtitle = "",
            testTag = "home_card_practice_time",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToPracticeTime
        ),
        StudyModuleItem(
            number = 23,
            title = "Practice Price (가격 연습)",
            subtitle = "",
            testTag = "home_card_practice_price",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToPracticePrice
        ),
        StudyModuleItem(
            number = 24,
            title = "Sentence Building (문장 만들기)",
            subtitle = "",
            testTag = "home_card_sentence_building",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToSentenceBuilding
        ),
        StudyModuleItem(
            number = 25,
            title = "Dialogues & Passages (대화 · 읽기)",
            subtitle = "",
            testTag = "home_card_dialogues_passages",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToDialoguesPassages
        ),
        StudyModuleItem(
            number = 26,
            title = "Grammar Quiz (문법 퀴즈)",
            subtitle = "",
            testTag = "home_card_grammar_quiz",
            section = HomeSectionTab.GRAMMAR,
            onClick = onNavigateToGrammarQuiz
        )
    )

    val libraryBooksModule = StudyModuleItem(
        number = 27,
        title = "Books Library (도서 · PDF)",
        subtitle = "",
        testTag = "home_card_library_books",
        section = HomeSectionTab.BOOKS,
        onClick = onNavigateToLibraryBooks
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

                    IconButton(
                        onClick = onNavigateToVoiceLibrary,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_voice_library_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = stringResource(R.string.voice_library_open_cd),
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(21.dp)
                        )
                    }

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
                        onSelectTab = { selectedTab = it },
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
                            onSelectTab = { selectedTab = it }
                        )

                        // Single Deep-Search Trigger
                        GlobalSearchBarTrigger(
                            onClick = onNavigateToSearch,
                            placeholder = "Search every word, grammar & PDF...",
                            testTag = "home_search_bar_btn"
                        )

                        // Startup Voice Download Prompt or Background Progress
                        if (voiceState.isDownloading) {
                            val pct = (voiceState.downloadProgress * 100f).toInt().coerceIn(0, 100)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_voice_downloading_card")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Downloading Korean voice · $pct%",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        TextButton(
                                            onClick = { viewModel.cancelVoiceDownload() },
                                            modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                                        ) {
                                            Text("Cancel", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { voiceState.downloadProgress.coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp)),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        } else if (voiceState.showStartupPrompt) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_voice_prompt_card")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Download Korean Voice (~53 MB)",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Natural offline female voice, or use phone voice",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.dismissStartupVoicePrompt() },
                                            modifier = Modifier
                                                .size(40.dp)
                                                .testTag("home_voice_prompt_dismiss")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Dismiss",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = startVoiceDownloadWithPermission,
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 44.dp)
                                                .testTag("home_voice_prompt_download")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Download,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Download", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                        }

                                        OutlinedButton(
                                            onClick = { viewModel.selectVoiceSource(VoiceSourceMode.PHONE_DEFAULT) },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 44.dp)
                                                .testTag("home_voice_prompt_phone")
                                        ) {
                                            Text("Phone Voice", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }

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

                        // Section 4: Others (right above Books Library)
                        if (selectedTab == HomeSectionTab.ALL || selectedTab == HomeSectionTab.GRAMMAR) {
                            SectionHeaderTitle("Others")
                            othersModules.forEach { item ->
                                NumberedStudyCard(item = item)
                            }
                        }

                        // Section 5: Books Library
                        if (selectedTab == HomeSectionTab.ALL || selectedTab == HomeSectionTab.BOOKS) {
                            SectionHeaderTitle("Books Library")
                            NumberedStudyCard(item = libraryBooksModule)
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        AppFooter()
                    }
                }
            }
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
