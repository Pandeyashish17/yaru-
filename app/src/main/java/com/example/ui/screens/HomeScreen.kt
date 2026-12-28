package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.HomeWorkspaceStore
import com.example.data.RecentActivityEntry
import com.example.data.StudyProgressStore
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppFooter
import com.example.ui.components.GlobalSearchBarTrigger
import com.example.ui.components.StudyRemindersDialog
import com.example.ui.components.ThemePickerSheet
import com.example.ui.components.VoiceSpeedTopButton
import com.example.ui.components.pressScale
import com.example.ui.components.rememberNavScrollState
import com.example.ui.components.rememberNavState
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.appThemeBackground
import com.example.ui.theme.bestReadableOnColor
import com.example.util.StudyReminderScheduler

import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Wallpaper

private enum class HomeSectionTab(val label: String) {
    ALL("All"),
    BASICS("Basics"),
    BOOKS("Books"),
    GRAMMAR("Grammar"),
    OTHER("Other")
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
    onNavigateToListeningPractice: () -> Unit = {},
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
    onNavigateToVoiceShadowing: () -> Unit = {},
    onNavigateToSafetySigns: () -> Unit = {},
    onNavigateToRealLifeLabels: () -> Unit = {},
    onNavigateToHelplines: () -> Unit = {},
    onNavigateToWallpapers: () -> Unit = {},
    onNavigateToPronounUsage: () -> Unit = {},
    onNavigateToVerbTransformer: () -> Unit = {},
    onNavigateToHomework: () -> Unit = {},
    onNavigateToGrammarCheatSheet: () -> Unit = {},
    onNavigateToSentenceLibrary: () -> Unit = {},
    onNavigateToSmartReview: () -> Unit = {},
    onNavigateToSpeechToText: () -> Unit = {},
    onNavigateToCultureInfo: () -> Unit = {},
    onNavigateToConversationCollections: () -> Unit = {},
    onNavigateToRelatedWords: () -> Unit = {},
    onNavigateToEverydayWords: () -> Unit = {},
    onNavigateToAntonyms: () -> Unit = {},
    onNavigateToSynonyms: () -> Unit = {},
    onNavigateToHomonyms: () -> Unit = {},
    onNavigateToMultiMeanings: () -> Unit = {},
    onOpenRecentRoute: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val totalSaved by viewModel.savedBadgeCount.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val selectedThemeId by viewModel.selectedThemeId.collectAsStateWithLifecycle()
    val pinnedIds by HomeWorkspaceStore.pinnedIds.collectAsStateWithLifecycle()
    val recentEntries by HomeWorkspaceStore.recentEntries.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        HomeWorkspaceStore.ensureLoaded(context)
    }
    var showRemindersDialog by remember { mutableStateOf(false) }
    var showThemeSheet by remember { mutableStateOf(false) }
    var remindersEnabled by remember { mutableStateOf(StudyReminderScheduler.isEnabled(context)) }
    var dailyLessonsEnabled by remember { mutableStateOf(StudyReminderScheduler.isDailyLessonsEnabled(context)) }
    var remindersPerDay by remember { mutableStateOf(StudyReminderScheduler.getRemindersPerDay(context)) }
    var hasNotificationPermission by remember {
        mutableStateOf(StudyReminderScheduler.hasNotificationPermission(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
        if (granted) {
            remindersEnabled = true
            StudyReminderScheduler.setEnabled(context, true)
            dailyLessonsEnabled = true
            StudyReminderScheduler.setDailyLessonsEnabled(context, true)
        }
    }

    LaunchedEffect(Unit) {
        hasNotificationPermission = StudyReminderScheduler.hasNotificationPermission(context)
        if (hasNotificationPermission) {
            if (remindersEnabled || dailyLessonsEnabled) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    StudyReminderScheduler.scheduleAll(context)
                }
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !StudyReminderScheduler.hasPromptedPermission(context)
        ) {
            StudyReminderScheduler.markPermissionPrompted(context)
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    var selectedTab by rememberNavState("home_selected_tab") { HomeSectionTab.ALL }
    val listState = rememberPersistentLazyListState("home_tab_list_${selectedTab.name}", isReady = true)
    val selectHomeTab: (HomeSectionTab) -> Unit = remember {
        { tab -> selectedTab = tab }
    }

    val cheatSheetItem = remember(onNavigateToGrammarCheatSheet) {
        StudyModuleItem(
            number = 0,
            title = "Grammar Cheat Sheet (문법 요약)",
            subtitle = "",
            testTag = "home_card_grammar_cheat_sheet",
            section = HomeSectionTab.BASICS,
            onClick = onNavigateToGrammarCheatSheet
        )
    }

    val homeCategories = remember(
        onNavigateToBatchim,
        onNavigateToBasicMeanings,
        onNavigateToPhrases,
        onNavigateToEverydayWords,
        onNavigateToVerbs,
        onNavigateToGrammar,
        onNavigateToTense,
        onNavigateToCounters,
        onNavigateToDemonstrativesQuestions,
        onNavigateToQuestions,
        onNavigateToConnectors,
        onNavigateToAdverbs,
        onNavigateToSpeechLevels,
        onNavigateToHonorifics,
        onNavigateToAddressTerms,
        onNavigateToBooks,
        onNavigateToBookMeanings,
        onNavigateToListeningPractice,
        onNavigateToLibraryBooks,
        onNavigateToCultureInfo,
        onNavigateToVerbTransformer,
        onNavigateToSentenceBuilding,
        onNavigateToDialoguesPassages,
        onNavigateToSentenceLibrary,
        onNavigateToVoiceShadowing,
        onNavigateToEarTraining,
        onNavigateToSpeechToText,
        onNavigateToGrammarQuiz,
        onNavigateToPracticeTime,
        onNavigateToPracticePrice,
        onNavigateToIrregularVerbs,
        onNavigateToNegation,
        onNavigateToAuxiliaryVerbs,
        onNavigateToIndirectSpeech,
        onNavigateToNounModifying,
        onNavigateToPassiveCausative,
        onNavigateToPronounUsage,
        onNavigateToNuanceEndings,
        onNavigateToConfusingGrammar,
        onNavigateToSpacingRules,
        onNavigateToAntonyms,
        onNavigateToSynonyms,
        onNavigateToMultiMeanings,
        onNavigateToHomonyms,
        onNavigateToRelatedWords,
        onNavigateToSpokenFillers,
        onNavigateToMimeticIdioms,
        onNavigateToProverbs,
        onNavigateToLoanwords,
        onNavigateToShortenedWords,
        onNavigateToTextingShorthand,
        onNavigateToHanjaRoots,
        onNavigateToRealLifeLabels,
        onNavigateToSafetySigns,
        onNavigateToHelplines
    ) {
        val rawGroups = listOf(
            "Essential Foundations" to listOf(
                StudyModuleItem(
                    number = 0,
                    title = "Batchim Rules (받침 · 발음)",
                    subtitle = "7 batchim · double · liaison · nasal · tense · 12 rules",
                    testTag = "home_card_batchim",
                    section = HomeSectionTab.BASICS,
                    onClick = onNavigateToBatchim
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Basic Meaning (기초 표현)",
                    subtitle = "days · numbers · time · topic vocabulary",
                    testTag = "home_card_basic_meanings",
                    section = HomeSectionTab.BASICS,
                    onClick = onNavigateToBasicMeanings
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Korean Phrases",
                    subtitle = "situations · topics · flashcards",
                    testTag = "home_card_phrases",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToPhrases
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Everyday Words (दैनिक शब्दहरू)",
                    subtitle = "daily-life Korean vocabulary",
                    testTag = "home_card_everyday_words",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToEverydayWords
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Verbs & Adjectives (동사 · 형용사)",
                    subtitle = "alphabetical verbs & adjectives",
                    testTag = "home_card_verbs",
                    section = HomeSectionTab.GRAMMAR,
                    onClick = onNavigateToVerbs
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Grammar (문법)",
                    subtitle = "noun particles · verb endings",
                    testTag = "home_card_grammar",
                    section = HomeSectionTab.GRAMMAR,
                    onClick = onNavigateToGrammar
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Tense (시제)",
                    subtitle = "present · past · future · 20 chapters",
                    testTag = "home_card_tense",
                    section = HomeSectionTab.GRAMMAR,
                    onClick = onNavigateToTense
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Counters (단위 명사)",
                    subtitle = "",
                    testTag = "home_card_counters",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToCounters
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Demonstratives & Questions (지시사)",
                    subtitle = "",
                    testTag = "home_card_demonstratives",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToDemonstrativesQuestions
                ),
                StudyModuleItem(
                    number = 0,
                    title = "How to Ask Questions",
                    subtitle = "question words · endings · 36 parts",
                    testTag = "home_card_questions",
                    section = HomeSectionTab.GRAMMAR,
                    onClick = onNavigateToQuestions
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Connectors (접속사)",
                    subtitle = "그리고, 그래서, 그런데, 근데, 하지만",
                    testTag = "home_card_connectors",
                    section = HomeSectionTab.GRAMMAR,
                    onClick = onNavigateToConnectors
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Adverbs (부사)",
                    subtitle = "아주, 빨리, 잘, 아직, 벌써",
                    testTag = "home_card_adverbs",
                    section = HomeSectionTab.GRAMMAR,
                    onClick = onNavigateToAdverbs
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Speech Levels (높임말 · 말투)",
                    subtitle = "",
                    testTag = "home_card_speech_levels",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToSpeechLevels
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Special Honorifics (특수 높임말)",
                    subtitle = "드시다 · 주무시다 · 계시다 · 40 entries",
                    testTag = "home_card_honorifics",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToHonorifics
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Address Terms & Ranks (호칭)",
                    subtitle = "형 · 오빠 · 누나 · 언니 · 님 · 직장 서열",
                    testTag = "home_card_address_terms",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToAddressTerms
                )
            ),
            "Textbooks & Resources" to listOf(
                StudyModuleItem(
                    number = 0,
                    title = "Book (교재 PDF & Audio)",
                    subtitle = "60 chapters · PDFs & audio",
                    testTag = "home_card_books",
                    section = HomeSectionTab.BOOKS,
                    onClick = onNavigateToBooks
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Book Meaning (교재 단어)",
                    subtitle = "60 chapters · word tables",
                    testTag = "home_card_book_meanings",
                    section = HomeSectionTab.BOOKS,
                    onClick = onNavigateToBookMeanings
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Listening Practice (듣기 연습)",
                    subtitle = "60 lessons · pages 4 & 7 with audio",
                    testTag = "home_card_listening_practice",
                    section = HomeSectionTab.BOOKS,
                    onClick = onNavigateToListeningPractice
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Books Library (किताब · PDF)",
                    subtitle = "",
                    testTag = "home_card_books_library",
                    section = HomeSectionTab.BOOKS,
                    onClick = onNavigateToLibraryBooks
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Culture & Information (문화와 정보)",
                    subtitle = "60 chapters · word-by-word breakdown",
                    testTag = "home_card_culture_info",
                    section = HomeSectionTab.BOOKS,
                    onClick = onNavigateToCultureInfo
                )
            ),
            "Practical Exercises" to listOf(
                StudyModuleItem(
                    number = 0,
                    title = "Verb Practice (동사 활용)",
                    subtitle = "१०० क्रिया · १०,०००+ व्याकरण अभ्यास",
                    testTag = "home_card_verb_transformer",
                    section = HomeSectionTab.GRAMMAR,
                    onClick = onNavigateToVerbTransformer
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Sentence Building (문장 만들기)",
                    subtitle = "",
                    testTag = "home_card_sentence_building",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToSentenceBuilding
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Dialogues & Passages (대화 · 읽기)",
                    subtitle = "",
                    testTag = "home_card_dialogues_passages",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToDialoguesPassages
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Sentence Library",
                    subtitle = "",
                    testTag = "home_card_sentence_library",
                    section = HomeSectionTab.BASICS,
                    onClick = onNavigateToSentenceLibrary
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Voice Shadowing Check (쉐도잉 · 말하기)",
                    subtitle = "2,600+ passages · 50 countries · random shadow & record",
                    testTag = "home_card_voice_shadowing",
                    section = HomeSectionTab.BASICS,
                    onClick = onNavigateToVoiceShadowing
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Ear Training (받아쓰기)",
                    subtitle = "similar-sounding minimal pairs · dictation",
                    testTag = "home_card_ear_training",
                    section = HomeSectionTab.BASICS,
                    onClick = onNavigateToEarTraining
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Korean Speech-to-Text",
                    subtitle = "",
                    testTag = "home_card_speech_to_text",
                    section = HomeSectionTab.BASICS,
                    onClick = onNavigateToSpeechToText
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Grammar Quiz (문법 퀴즈)",
                    subtitle = "",
                    testTag = "home_card_grammar_quiz",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToGrammarQuiz
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Practice Time (시간 연습)",
                    subtitle = "",
                    testTag = "home_card_practice_time",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToPracticeTime
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Practice Price (가격 연습)",
                    subtitle = "",
                    testTag = "home_card_practice_price",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToPracticePrice
                )
            ),
            "Intermediate Grammar" to listOf(
                StudyModuleItem(
                    number = 0,
                    title = "Irregular Verbs (불규칙 동사)",
                    subtitle = "7 irregular verb patterns",
                    testTag = "home_card_irregular_verbs",
                    section = HomeSectionTab.GRAMMAR,
                    onClick = onNavigateToIrregularVerbs
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Negation & Refusals (부정 표현)",
                    subtitle = "안 · 못 · -지 않다 · -지 말다 · 20 parts",
                    testTag = "home_card_negation",
                    section = HomeSectionTab.GRAMMAR,
                    onClick = onNavigateToNegation
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Auxiliary Verbs (보조 용언)",
                    subtitle = "-아/어 보다 · -고 싶다 · -아/어 버리다 · 20 parts",
                    testTag = "home_card_auxiliary_verbs",
                    section = HomeSectionTab.GRAMMAR,
                    onClick = onNavigateToAuxiliaryVerbs
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Indirect Speech (간접화법)",
                    subtitle = "-다고 · -(으)라고 · -자고 · -냐고 · 32 parts",
                    testTag = "home_card_indirect_speech",
                    section = HomeSectionTab.GRAMMAR,
                    onClick = onNavigateToIndirectSpeech
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Noun-Modifying Forms (관형형)",
                    subtitle = "",
                    testTag = "home_card_noun_modifying",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToNounModifying
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Passive & Causative (피동 · 사동)",
                    subtitle = "열리다 · 보이다 · 먹이다 · 68 entries",
                    testTag = "home_card_passive_causative",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToPassiveCausative
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Pronouns & Subject Drop (सर्वनाम · कर्ता)",
                    subtitle = "२५ पाठ · ३० उदाहरण · सन्दर्भ नियम",
                    testTag = "home_card_pronoun_usage",
                    section = HomeSectionTab.GRAMMAR,
                    onClick = onNavigateToPronounUsage
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Nuance & Emotion Endings (종결어미)",
                    subtitle = "-네요 · -거든요 · -잖아요 · -더라고요 · 11 parts",
                    testTag = "home_card_nuance_endings",
                    section = HomeSectionTab.GRAMMAR,
                    onClick = onNavigateToNuanceEndings
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Confusing Grammar (헷갈리는 문법)",
                    subtitle = "noun · verb · future · 면서 vs 다가",
                    testTag = "home_card_confusing_grammar",
                    section = HomeSectionTab.GRAMMAR,
                    onClick = onNavigateToConfusingGrammar
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Spacing Rules (띄어쓰기)",
                    subtitle = "",
                    testTag = "home_card_spacing_rules",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToSpacingRules
                )
            ),
            "Vocabulary & Expressions" to listOf(
                StudyModuleItem(
                    number = 0,
                    title = "Antonyms (반대말)",
                    subtitle = "opposite word pairs",
                    testTag = "home_card_antonyms",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToAntonyms
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Synonyms (비슷한말)",
                    subtitle = "similar meaning word pairs",
                    testTag = "home_card_synonyms",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToSynonyms
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Multiple Meanings (다의어)",
                    subtitle = "one word with multiple meanings",
                    testTag = "home_card_multi_meanings",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToMultiMeanings
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Homonyms (동음이의어)",
                    subtitle = "same spelling, different meanings",
                    testTag = "home_card_homonyms",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToHomonyms
                ),
                StudyModuleItem(
                    number = 0,
                    title = "관계 있는 (Related Words)",
                    subtitle = "694 word associations · study & quiz",
                    testTag = "home_card_related_words",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToRelatedWords
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Fillers & Spoken Words (추임새)",
                    subtitle = "fillers · reactions · softeners · endings",
                    testTag = "home_card_spoken_fillers",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToSpokenFillers
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Mimetic & Body Idioms (의성어)",
                    subtitle = "두근두근 · 반짝반짝 · 눈이 높다 · 45 entries",
                    testTag = "home_card_mimetic_idioms",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToMimeticIdioms
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Proverbs & Idioms (속담 · 관용어)",
                    subtitle = "100 proverbs · 50 idioms · meaning & examples",
                    testTag = "home_card_proverbs",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToProverbs
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Loanwords & Konglish (외래어)",
                    subtitle = "",
                    testTag = "home_card_loanwords",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToLoanwords
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Shortened Words (줄임말)",
                    subtitle = "",
                    testTag = "home_card_shortened_words",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToShortenedWords
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Texting Shorthand (카톡 줄임말)",
                    subtitle = "",
                    testTag = "home_card_texting_shorthand",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToTextingShorthand
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Hanja Word Roots (한자어)",
                    subtitle = "",
                    testTag = "home_card_hanja_roots",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToHanjaRoots
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Real-Life Labels & Slips (약 봉투 · 고지서)",
                    subtitle = "medicine · pay stub · bills · bank · parcel",
                    testTag = "home_card_real_life_labels",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToRealLifeLabels
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Safety Signs & Symbols (안전 표지판)",
                    subtitle = "268 symbols · KO · EN · NE",
                    testTag = "home_card_safety_signs",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToSafetySigns
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Korean Helplines & Scripts (긴급 연락 · 신고)",
                    subtitle = "119 · 112 · 1345 · 1350 · offline scripts",
                    testTag = "home_card_helplines",
                    section = HomeSectionTab.OTHER,
                    onClick = onNavigateToHelplines
                )
            )
        )
        var counter = 1
        rawGroups.map { (title, items) ->
            title to items.map { item -> item.copy(number = counter++) }
        }
    }

    val allCategorizedModules = remember(homeCategories) {
        homeCategories.flatMap { it.second }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .appThemeBackground()
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val homeExt = LocalExtendedColors.current
            // Top Bar (stays crisp monochrome in Obsidian, coordinates theme accents in multicolor themes)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "한국어",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    letterSpacing = 0.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onNavigateToSearch,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_top_search_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = homeExt.iconAccentFor(2, MaterialTheme.colorScheme.onBackground),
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
                                        containerColor = if (homeExt.isMulticolor) homeExt.accentAt(5) else MaterialTheme.colorScheme.primary,
                                        contentColor = if (homeExt.isMulticolor) bestReadableOnColor(homeExt.accentAt(5)) else MaterialTheme.colorScheme.onPrimary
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
                                    tint = homeExt.iconAccentFor(0, MaterialTheme.colorScheme.onBackground),
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Default.BookmarkBorder,
                                contentDescription = "Saved items",
                                tint = homeExt.iconAccentFor(0, MaterialTheme.colorScheme.onBackground),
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
                        AnimatedContent(
                            targetState = isDarkTheme,
                            transitionSpec = {
                                (fadeIn(tween(220)) + scaleIn(tween(260), initialScale = 0.55f))
                                    .togetherWith(fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.55f))
                            },
                            label = "theme_toggle_icon"
                        ) { dark ->
                            val spin by animateFloatAsState(
                                targetValue = if (dark) 0f else 180f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                ),
                                label = "theme_icon_spin"
                            )
                            Icon(
                                imageVector = if (dark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = if (dark) "Switch to light mode" else "Switch to dark mode",
                                tint = homeExt.iconAccentFor(3, MaterialTheme.colorScheme.onBackground),
                                modifier = Modifier
                                    .size(21.dp)
                                    .graphicsLayer { rotationZ = spin }
                            )
                        }
                    }
                }
            }

            if (homeExt.isMulticolor) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                homeExt.gradientStops(0, 6)
                            )
                        )
                )
            } else {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)
            }

            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (useNavigationRail) {
                    MonochromeNavigationRail(
                        selectedTab = selectedTab,
                        onSelectTab = selectHomeTab,
                        onOpenHangul = onNavigateToHangul,
                        onOpenSaved = onNavigateToSaved
                    )
                }

                // Main Study Canvas (virtualized LazyColumn so only visible cards compose)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                            .testTag("home_study_list"),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(key = "home_tab_bar", contentType = "tabs") {
                            SegmentedPillBar(
                                selectedTab = selectedTab,
                                onSelectTab = selectHomeTab
                            )
                        }

                        item(key = "home_search_bar", contentType = "search") {
                            GlobalSearchBarTrigger(
                                onClick = onNavigateToSearch,
                                placeholder = "Search every word, grammar & PDF...",
                                testTag = "home_search_bar_btn"
                            )
                        }

                        val allModulesForPin = listOf(cheatSheetItem) + allCategorizedModules
                        val pinnedModules = pinnedIds.mapNotNull { pid -> allModulesForPin.firstOrNull { it.testTag == pid } }
                        if (selectedTab == HomeSectionTab.ALL && pinnedModules.isNotEmpty()) {
                            item(key = "home_pinned_strip", contentType = "pinned") {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SectionHeaderTitle("Pinned")
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberNavScrollState("home_pinned_strip_scroll")),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pinnedModules.forEachIndexed { idx, mod ->
                                            val pinExt = LocalExtendedColors.current
                                            Surface(
                                                onClick = mod.onClick,
                                                shape = RoundedCornerShape(12.dp),
                                                color = pinExt.cardSurfaceFor(idx, MaterialTheme.colorScheme.surfaceVariant),
                                                border = BorderStroke(1.dp, pinExt.cardBorderFor(idx, MaterialTheme.colorScheme.outlineVariant))
                                            ) {
                                                Text(
                                                    text = mod.title.substringBefore(" ("),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (selectedTab == HomeSectionTab.ALL && recentEntries.isNotEmpty()) {
                            val continueEntry = recentEntries.first()
                            item(key = "home_continue_recent", contentType = "recent") {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SectionHeaderTitle("Continue", accentIndex = 1)
                                    MinimalActivityRow(
                                        entry = continueEntry,
                                        colorIndex = 1,
                                        onClick = { onOpenRecentRoute(continueEntry.routeKey) }
                                    )
                                    val moreRecent = recentEntries.drop(1).take(2)
                                    if (moreRecent.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        SectionHeaderTitle("Recent", accentIndex = 2)
                                        moreRecent.forEachIndexed { idx, entry ->
                                            MinimalActivityRow(
                                                entry = entry,
                                                colorIndex = idx + 2,
                                                onClick = { onOpenRecentRoute(entry.routeKey) }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "home_hero_hangul", contentType = "hero") {
                            FeaturedBannerCard(
                                title = "First Day? Hangul & Sounds",
                                subtitle = "19 consonants · 10 basic · 11 combined vowels",
                                onClick = onNavigateToHangul,
                                testTag = "home_card_hangul"
                            )
                        }

                        item(key = "home_daily_homework", contentType = "homework") {
                            DailyHomeworkSectionCard(
                                onClick = onNavigateToHomework
                            )
                        }

                        item(key = "home_grammar_cheat_sheet", contentType = "cheat_sheet") {
                            QuickLinkRowButton(
                                title = cheatSheetItem.title,
                                onClick = cheatSheetItem.onClick,
                                testTag = cheatSheetItem.testTag
                            )
                        }

                        val onTogglePin: (StudyModuleItem) -> Unit = { mod ->
                            val wasPinned = mod.testTag in pinnedIds
                            HomeWorkspaceStore.togglePin(context, mod.testTag)
                            Toast.makeText(
                                context,
                                if (wasPinned) "Unpinned" else "Pinned to Home",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        homeCategories.forEachIndexed { catIdx, (categoryTitle, categoryItems) ->
                            val visibleItems = if (selectedTab == HomeSectionTab.ALL) {
                                categoryItems
                            } else {
                                categoryItems.filter { it.section == selectedTab }
                            }
                            if (visibleItems.isNotEmpty()) {
                                item(key = "hdr_$categoryTitle", contentType = "header") {
                                    SectionHeaderTitle(categoryTitle, accentIndex = catIdx)
                                }
                                items(
                                    items = visibleItems,
                                    key = { it.testTag },
                                    contentType = { "module_card" }
                                ) { item ->
                                    NumberedStudyCard(item = item, onLongClick = { onTogglePin(item) })
                                }
                            }
                        }

                        item(key = "home_footer", contentType = "footer") {
                            Column {
                                Spacer(modifier = Modifier.height(6.dp))
                                AppFooter()
                            }
                        }
                    }
                }
            }
        }

        val fabInteraction = remember { MutableInteractionSource() }
        var fabMenuExpanded by remember { mutableStateOf(false) }
        val fabScale = remember { Animatable(1f) }
        BackHandler(enabled = fabMenuExpanded) {
            fabMenuExpanded = false
        }

        AnimatedVisibility(
            visible = fabMenuExpanded,
            enter = fadeIn(tween(160)),
            exit = fadeOut(tween(140)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.28f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { fabMenuExpanded = false }
                    )
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 20.dp)
        ) {
            AnimatedVisibility(
                visible = fabMenuExpanded,
                enter = fadeIn(tween(150)) + slideInVertically(tween(180)) { it / 3 },
                exit = fadeOut(tween(110)) + slideOutVertically(tween(120)) { it / 3 }
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FabMenuPill(
                        label = if (remindersEnabled && hasNotificationPermission) {
                            "Notifications · On"
                        } else {
                            "Notifications"
                        },
                        icon = if (remindersEnabled && hasNotificationPermission) {
                            Icons.Outlined.NotificationsActive
                        } else {
                            Icons.Outlined.NotificationsNone
                        },
                        accentIndex = 3,
                        testTag = "home_fab_option_notifications",
                        onClick = {
                            fabMenuExpanded = false
                            hasNotificationPermission = StudyReminderScheduler.hasNotificationPermission(context)
                            showRemindersDialog = true
                        }
                    )
                    FabMenuPill(
                        label = if (totalSaved > 0) {
                            "Saved (${if (totalSaved > 99) "99+" else totalSaved})"
                        } else {
                            "Saved"
                        },
                        icon = if (totalSaved > 0) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        accentIndex = 0,
                        testTag = "home_fab_option_saved",
                        onClick = {
                            fabMenuExpanded = false
                            onNavigateToSaved()
                        }
                    )
                    FabMenuPill(
                        label = "Themes",
                        icon = Icons.Outlined.Palette,
                        accentIndex = 1,
                        testTag = "home_fab_option_themes",
                        onClick = {
                            fabMenuExpanded = false
                            showThemeSheet = true
                        }
                    )
                    FabMenuPill(
                        label = "Wallpapers",
                        icon = Icons.Outlined.Wallpaper,
                        accentIndex = 4,
                        testTag = "home_fab_option_wallpapers",
                        onClick = {
                            fabMenuExpanded = false
                            onNavigateToWallpapers()
                        }
                    )
                }
            }

            val fabExt = LocalExtendedColors.current
            FloatingActionButton(
                onClick = { fabMenuExpanded = !fabMenuExpanded },
                interactionSource = fabInteraction,
                shape = CircleShape,
                containerColor = if (fabExt.isMulticolor) Color.Transparent else MaterialTheme.colorScheme.primary,
                contentColor = if (fabExt.isMulticolor) bestReadableOnColor(fabExt.accentAt(0)) else MaterialTheme.colorScheme.onPrimary,
                elevation = if (fabExt.isMulticolor) {
                    FloatingActionButtonDefaults.elevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp,
                        focusedElevation = 0.dp,
                        hoveredElevation = 0.dp
                    )
                } else {
                    FloatingActionButtonDefaults.elevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 6.dp
                    )
                },
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = fabScale.value
                        scaleY = fabScale.value
                    }
                    .pressScale(fabInteraction, pressedScale = 0.90f)
                    .then(
                        if (fabExt.isMulticolor) {
                            Modifier
                                .shadow(
                                    elevation = 6.dp,
                                    shape = CircleShape,
                                    clip = false
                                )
                                .background(
                                    brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                        fabExt.gradientStops(0, 3)
                                    ),
                                    shape = CircleShape
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (fabExt.isDark) {
                                        Color.White.copy(alpha = 0.24f)
                                    } else {
                                        Color.White.copy(alpha = 0.55f)
                                    },
                                    shape = CircleShape
                                )
                                .clip(CircleShape)
                        } else {
                            Modifier
                        }
                    )
                    .testTag("home_fab_books_library")
            ) {
                AnimatedContent(
                    targetState = fabMenuExpanded,
                    transitionSpec = {
                        (fadeIn(tween(150)) + scaleIn(tween(180), initialScale = 0.6f))
                            .togetherWith(fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.6f))
                    },
                    label = "fab_menu_icon"
                ) { expanded ->
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.Close else Icons.Outlined.GridView,
                        contentDescription = if (expanded) "Close quick menu" else "Open Themes, Notifications, Wallpapers or Saved",
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }

        if (showRemindersDialog) {
            StudyRemindersDialog(
                enabled = remindersEnabled,
                perDay = remindersPerDay,
                hasPermission = hasNotificationPermission,
                dailyLessonsEnabled = dailyLessonsEnabled,
                onToggleEnabled = { next ->
                    remindersEnabled = next
                    StudyReminderScheduler.setEnabled(context, next)
                },
                onToggleDailyLessons = { next ->
                    dailyLessonsEnabled = next
                    StudyReminderScheduler.setDailyLessonsEnabled(context, next)
                },
                onRequestPermission = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        StudyReminderScheduler.markPermissionPrompted(context)
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        hasNotificationPermission = StudyReminderScheduler.hasNotificationPermission(context)
                    }
                },
                onDismiss = { showRemindersDialog = false }
            )
        }

        if (showThemeSheet) {
            ThemePickerSheet(
                selectedThemeId = selectedThemeId,
                onSelectTheme = { themeId -> viewModel.selectTheme(themeId) },
                onDismiss = { showThemeSheet = false }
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
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.62f)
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
                    accentIndex = 0,
                    onClick = { onSelectTab(HomeSectionTab.ALL) }
                )
                RailDestination(
                    label = "Hangul",
                    icon = Icons.Default.Translate,
                    selected = selectedTab == HomeSectionTab.BASICS,
                    accentIndex = 1,
                    onClick = {
                        onSelectTab(HomeSectionTab.BASICS)
                    }
                )
                RailDestination(
                    label = "Books",
                    icon = Icons.Outlined.AutoStories,
                    selected = selectedTab == HomeSectionTab.BOOKS,
                    accentIndex = 2,
                    onClick = { onSelectTab(HomeSectionTab.BOOKS) }
                )
                RailDestination(
                    label = "Grammar",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    selected = selectedTab == HomeSectionTab.GRAMMAR,
                    accentIndex = 3,
                    onClick = { onSelectTab(HomeSectionTab.GRAMMAR) }
                )
                RailDestination(
                    label = "Other",
                    icon = Icons.Outlined.GridView,
                    selected = selectedTab == HomeSectionTab.OTHER,
                    accentIndex = 4,
                    onClick = { onSelectTab(HomeSectionTab.OTHER) }
                )
                RailDestination(
                    label = "Saved",
                    icon = Icons.Outlined.BookmarkBorder,
                    selected = false,
                    accentIndex = 5,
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
    accentIndex: Int,
    onClick: () -> Unit
) {
    val ext = LocalExtendedColors.current
    val pillColor = if (ext.isMulticolor) ext.accentAt(accentIndex) else MaterialTheme.colorScheme.primary
    val selectedIconTint = if (ext.isMulticolor) bestReadableOnColor(pillColor) else MaterialTheme.colorScheme.onPrimary
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (selected) pillColor else Color.Transparent,
            modifier = Modifier
                .width(52.dp)
                .height(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) {
                        selectedIconTint
                    } else {
                        ext.iconAccentFor(accentIndex, MaterialTheme.colorScheme.onSurfaceVariant)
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
                ext.textAccentFor(accentIndex, MaterialTheme.colorScheme.onBackground)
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
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.9f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp)
        ) {
            val tabWidth = maxWidth / tabs.size
            val tabWidthPx = with(LocalDensity.current) { tabWidth.toPx() }
            val indicatorOffsetPx by animateFloatAsState(
                targetValue = tabWidthPx * selectedIndex,
                animationSpec = spring(
                    dampingRatio = 0.80f,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "pill_indicator_offset"
            )

            val ext = LocalExtendedColors.current
            // Sliding pill capsule (GPU-translated for zero relayout cost)
            Box(
                modifier = Modifier
                    .graphicsLayer { translationX = indicatorOffsetPx }
                    .width(tabWidth)
                    .height(48.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .then(
                        if (ext.isMulticolor) {
                            Modifier.background(
                                androidx.compose.ui.graphics.Brush.horizontalGradient(
                                    ext.gradientStops(selectedIndex, 2)
                                )
                            )
                        } else {
                            Modifier.background(MaterialTheme.colorScheme.primary)
                        }
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = tab == selectedTab
                    val selectedTextColor = if (ext.isMulticolor) {
                        bestReadableOnColor(ext.accentAt(selectedIndex))
                    } else {
                        MaterialTheme.colorScheme.onPrimary
                    }
                    val labelColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            selectedTextColor
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(durationMillis = 200),
                        label = "tab_label_color"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onSelectTab(tab) }
                            .testTag("home_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = labelColor,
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
                                    .height(18.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                        }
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
    testTag: String,
    modifier: Modifier = Modifier
) {
    val shape = remember { RoundedCornerShape(16.dp) }
    val ext = LocalExtendedColors.current
    val bannerBgModifier = if (ext.isMulticolor) {
        Modifier.background(
            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                colors = ext.gradientStops(0, 3)
            ),
            shape = shape
        )
    } else if (ext.bgGradientStart != null && ext.bgGradientEnd != null) {
        Modifier.background(
            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                colors = listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
            ),
            shape = shape
        )
    } else {
        Modifier.background(MaterialTheme.colorScheme.primary, shape)
    }
    val bannerFg = if (ext.isMulticolor) {
        bestReadableOnColor(ext.accentAt(1))
    } else {
        MaterialTheme.colorScheme.onPrimary
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(bannerBgModifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                contentDescription = null,
                tint = bannerFg,
                modifier = Modifier.size(22.dp)
            )

            Text(
                text = title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = bannerFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Open Hangul Guide",
            tint = bannerFg,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun DailyHomeworkSectionCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = remember { RoundedCornerShape(16.dp) }
    val ext = LocalExtendedColors.current
    val idx = 3
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(ext.cardSurfaceFor(idx, MaterialTheme.colorScheme.surface), cardShape)
            .border(1.dp, ext.cardBorderFor(idx, MaterialTheme.colorScheme.outline.copy(alpha = 0.9f)), cardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("home_card_homework"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .background(ext.circleBgFor(idx, MaterialTheme.colorScheme.surfaceVariant), CircleShape)
                    .border(1.dp, ext.circleBorderFor(idx, MaterialTheme.colorScheme.outline), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AssignmentTurnedIn,
                    contentDescription = null,
                    tint = ext.circleTextFor(idx, MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.size(19.dp)
                )
            }

            Text(
                text = "Daily Homework",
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
            contentDescription = "Open Daily Homework",
            tint = ext.iconAccentFor(idx, MaterialTheme.colorScheme.onSurfaceVariant),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun QuickLinkRowButton(
    title: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val shape = remember { RoundedCornerShape(16.dp) }
    val ext = LocalExtendedColors.current
    val idx = 4
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ext.cardSurfaceFor(idx, MaterialTheme.colorScheme.surface), shape)
            .border(1.dp, ext.cardBorderFor(idx, MaterialTheme.colorScheme.outline.copy(alpha = 0.9f)), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Open $title",
            tint = ext.iconAccentFor(idx, MaterialTheme.colorScheme.onSurfaceVariant),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SectionHeaderTitle(
    title: String,
    accentIndex: Int = 0,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    Row(
        modifier = modifier.padding(top = 4.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (ext.isMulticolor) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(ext.accentAt(accentIndex))
            )
        }
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = ext.textAccentFor(accentIndex, MaterialTheme.colorScheme.onBackground)
        )
    }
}

@Composable
private fun MinimalActivityRow(
    entry: RecentActivityEntry,
    colorIndex: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = remember { RoundedCornerShape(12.dp) }
    val ext = LocalExtendedColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(ext.cardSurfaceFor(colorIndex, MaterialTheme.colorScheme.surface), shape)
            .border(1.dp, ext.cardBorderFor(colorIndex, MaterialTheme.colorScheme.outlineVariant), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = entry.title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = ext.iconAccentFor(colorIndex, MaterialTheme.colorScheme.onSurfaceVariant),
            modifier = Modifier.size(16.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NumberedStudyCard(
    item: StudyModuleItem,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val cardShape = remember { RoundedCornerShape(16.dp) }
    val ext = LocalExtendedColors.current
    val colorIndex = (item.number - 1).coerceAtLeast(0)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(ext.cardSurfaceFor(colorIndex, MaterialTheme.colorScheme.surface), cardShape)
            .border(1.dp, ext.cardBorderFor(colorIndex, MaterialTheme.colorScheme.outline.copy(alpha = 0.9f)), cardShape)
            .then(
                if (onLongClick != null) {
                    Modifier.combinedClickable(onClick = item.onClick, onLongClick = onLongClick)
                } else {
                    Modifier.clickable(onClick = item.onClick)
                }
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(item.testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .background(ext.circleBgFor(colorIndex, MaterialTheme.colorScheme.surfaceVariant), CircleShape)
                    .border(1.dp, ext.circleBorderFor(colorIndex, MaterialTheme.colorScheme.outline), CircleShape)
            ) {
                Text(
                    text = "${item.number}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ext.circleTextFor(colorIndex, MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant)
                )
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
            tint = ext.iconAccentFor(colorIndex, MaterialTheme.colorScheme.onSurfaceVariant),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun FabMenuPill(
    label: String,
    icon: ImageVector,
    accentIndex: Int = 0,
    testTag: String,
    onClick: () -> Unit
) {
    val ext = LocalExtendedColors.current
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = ext.cardSurfaceFor(accentIndex, MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, ext.cardBorderFor(accentIndex, MaterialTheme.colorScheme.outline.copy(alpha = 0.9f))),
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ext.iconAccentFor(accentIndex, MaterialTheme.colorScheme.onSurface),
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

