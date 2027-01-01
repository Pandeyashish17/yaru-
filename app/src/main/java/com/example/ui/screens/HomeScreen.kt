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
import androidx.compose.animation.core.snap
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
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.PushPin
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.example.ui.components.AppSprings
import com.example.ui.components.GlobalSearchBarTrigger
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.SharedMotionKeys
import com.example.ui.components.StudyRemindersDialog
import com.example.ui.components.ThemePickerSheet
import com.example.ui.components.VoiceSpeedTopButton
import com.example.ui.components.appSharedBounds
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.pressScale
import com.example.ui.components.rememberAppHaptics
import com.example.ui.components.rememberNavScrollState
import com.example.ui.components.rememberNavState
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.subtleScrollSpring
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.ThemeAccentDivider
import com.example.ui.theme.appThemeBackground
import com.example.ui.theme.bestReadableOnColor
import com.example.util.StudyReminderScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Wallpaper

private data class StudyModuleItem(
    val number: Int,
    val title: String,
    val subtitle: String,
    val testTag: String,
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
    onNavigateToLogoAndSplash: () -> Unit = {},
    onNavigateToPronounUsage: () -> Unit = {},
    onNavigateToVerbTransformer: () -> Unit = {},
    onNavigateToHomework: () -> Unit = {},
    onNavigateToGrammarCheatSheet: () -> Unit = {},
    onNavigateToDictionary: () -> Unit = {},
    onNavigateToSentenceLibrary: () -> Unit = {},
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
    val recentEntries by HomeWorkspaceStore.recentEntries.collectAsStateWithLifecycle()
    val pinnedCardTags by HomeWorkspaceStore.pinnedCardTags.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val appHaptics = rememberAppHaptics()
    val reduceMotion = LocalReduceMotion.current
    var recentlyPinnedTag by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        HomeWorkspaceStore.ensureLoaded(context)
    }
    var showRemindersDialog by remember { mutableStateOf(false) }
    var showThemeSheet by remember { mutableStateOf(false) }
    var fabMenuExpanded by remember { mutableStateOf(false) }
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

    val listState = rememberPersistentLazyListState("home_main_list", isReady = true)

    val cheatSheetItem = remember(onNavigateToGrammarCheatSheet) {
        StudyModuleItem(
            number = 0,
            title = "Grammar Cheat Sheet (문법 요약)",
            subtitle = "",
            testTag = "home_card_grammar_cheat_sheet",
            onClick = onNavigateToGrammarCheatSheet
        )
    }

    val dictionaryItem = remember(onNavigateToDictionary) {
        StudyModuleItem(
            number = 0,
            title = "Dictionary",
            subtitle = "",
            testTag = "home_card_dictionary",
            onClick = onNavigateToDictionary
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
                    onClick = onNavigateToBatchim
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Basic Meaning (기초 표현)",
                    subtitle = "days · numbers · time · topic vocabulary",
                    testTag = "home_card_basic_meanings",
                    onClick = onNavigateToBasicMeanings
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Korean Phrases",
                    subtitle = "situations · topics · flashcards",
                    testTag = "home_card_phrases",
                    onClick = onNavigateToPhrases
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Everyday Words (दैनिक शब्दहरू)",
                    subtitle = "daily-life Korean vocabulary",
                    testTag = "home_card_everyday_words",
                    onClick = onNavigateToEverydayWords
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Verbs & Adjectives (동사 · 형용사)",
                    subtitle = "alphabetical verbs & adjectives",
                    testTag = "home_card_verbs",
                    onClick = onNavigateToVerbs
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Grammar (문법)",
                    subtitle = "noun particles · verb endings",
                    testTag = "home_card_grammar",
                    onClick = onNavigateToGrammar
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Tense (시제)",
                    subtitle = "present · past · future · 20 chapters",
                    testTag = "home_card_tense",
                    onClick = onNavigateToTense
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Counters (단위 명사)",
                    subtitle = "",
                    testTag = "home_card_counters",
                    onClick = onNavigateToCounters
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Demonstratives & Questions (지시사)",
                    subtitle = "",
                    testTag = "home_card_demonstratives",
                    onClick = onNavigateToDemonstrativesQuestions
                ),
                StudyModuleItem(
                    number = 0,
                    title = "How to Ask Questions",
                    subtitle = "question words · endings · 36 parts",
                    testTag = "home_card_questions",
                    onClick = onNavigateToQuestions
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Connectors (접속사)",
                    subtitle = "그리고, 그래서, 그런데, 근데, 하지만",
                    testTag = "home_card_connectors",
                    onClick = onNavigateToConnectors
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Adverbs (부사)",
                    subtitle = "아주, 빨리, 잘, 아직, 벌써",
                    testTag = "home_card_adverbs",
                    onClick = onNavigateToAdverbs
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Speech Levels (높임말 · 말투)",
                    subtitle = "",
                    testTag = "home_card_speech_levels",
                    onClick = onNavigateToSpeechLevels
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Special Honorifics (특수 높임말)",
                    subtitle = "드시다 · 주무시다 · 계시다 · 40 entries",
                    testTag = "home_card_honorifics",
                    onClick = onNavigateToHonorifics
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Address Terms & Ranks (호칭)",
                    subtitle = "형 · 오빠 · 누나 · 언니 · 님 · 직장 서열",
                    testTag = "home_card_address_terms",
                    onClick = onNavigateToAddressTerms
                )
            ),
            "Textbooks & Resources" to listOf(
                StudyModuleItem(
                    number = 0,
                    title = "Book (교재 PDF & Audio)",
                    subtitle = "60 chapters · PDFs & audio",
                    testTag = "home_card_books",
                    onClick = onNavigateToBooks
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Book Meaning (교재 단어)",
                    subtitle = "60 chapters · word tables",
                    testTag = "home_card_book_meanings",
                    onClick = onNavigateToBookMeanings
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Listening Practice (듣기 연습)",
                    subtitle = "60 lessons · pages 4 & 7 with audio",
                    testTag = "home_card_listening_practice",
                    onClick = onNavigateToListeningPractice
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Books Library (किताब · PDF)",
                    subtitle = "",
                    testTag = "home_card_books_library",
                    onClick = onNavigateToLibraryBooks
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Culture & Information (문화와 정보)",
                    subtitle = "60 chapters · word-by-word breakdown",
                    testTag = "home_card_culture_info",
                    onClick = onNavigateToCultureInfo
                )
            ),
            "Practical Exercises" to listOf(
                StudyModuleItem(
                    number = 0,
                    title = "Verb Practice (동사 활용)",
                    subtitle = "१०० क्रिया · १०,०००+ व्याकरण अभ्यास",
                    testTag = "home_card_verb_transformer",
                    onClick = onNavigateToVerbTransformer
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Sentence Building (문장 만들기)",
                    subtitle = "",
                    testTag = "home_card_sentence_building",
                    onClick = onNavigateToSentenceBuilding
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Dialogues & Passages (대화 · 읽기)",
                    subtitle = "",
                    testTag = "home_card_dialogues_passages",
                    onClick = onNavigateToDialoguesPassages
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Sentence Library",
                    subtitle = "",
                    testTag = "home_card_sentence_library",
                    onClick = onNavigateToSentenceLibrary
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Voice Shadowing Check (쉐도잉 · 말하기)",
                    subtitle = "2,600+ passages · 50 countries · random shadow & record",
                    testTag = "home_card_voice_shadowing",
                    onClick = onNavigateToVoiceShadowing
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Ear Training (받아쓰기)",
                    subtitle = "similar-sounding minimal pairs · dictation",
                    testTag = "home_card_ear_training",
                    onClick = onNavigateToEarTraining
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Korean Speech-to-Text",
                    subtitle = "",
                    testTag = "home_card_speech_to_text",
                    onClick = onNavigateToSpeechToText
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Grammar Quiz (문법 퀴즈)",
                    subtitle = "",
                    testTag = "home_card_grammar_quiz",
                    onClick = onNavigateToGrammarQuiz
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Practice Time (시간 연습)",
                    subtitle = "",
                    testTag = "home_card_practice_time",
                    onClick = onNavigateToPracticeTime
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Practice Price (가격 연습)",
                    subtitle = "",
                    testTag = "home_card_practice_price",
                    onClick = onNavigateToPracticePrice
                )
            ),
            "Intermediate Grammar" to listOf(
                StudyModuleItem(
                    number = 0,
                    title = "Irregular Verbs (불규칙 동사)",
                    subtitle = "7 irregular verb patterns",
                    testTag = "home_card_irregular_verbs",
                    onClick = onNavigateToIrregularVerbs
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Negation & Refusals (부정 표현)",
                    subtitle = "안 · 못 · -지 않다 · -지 말다 · 20 parts",
                    testTag = "home_card_negation",
                    onClick = onNavigateToNegation
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Auxiliary Verbs (보조 용언)",
                    subtitle = "-아/어 보다 · -고 싶다 · -아/어 버리다 · 20 parts",
                    testTag = "home_card_auxiliary_verbs",
                    onClick = onNavigateToAuxiliaryVerbs
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Indirect Speech (간접화법)",
                    subtitle = "-다고 · -(으)라고 · -자고 · -냐고 · 32 parts",
                    testTag = "home_card_indirect_speech",
                    onClick = onNavigateToIndirectSpeech
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Noun-Modifying Forms (관형형)",
                    subtitle = "",
                    testTag = "home_card_noun_modifying",
                    onClick = onNavigateToNounModifying
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Passive & Causative (피동 · 사동)",
                    subtitle = "열리다 · 보이다 · 먹이다 · 68 entries",
                    testTag = "home_card_passive_causative",
                    onClick = onNavigateToPassiveCausative
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Pronouns & Subject Drop (सर्वनाम · कर्ता)",
                    subtitle = "२५ पाठ · ३० उदाहरण · सन्दर्भ नियम",
                    testTag = "home_card_pronoun_usage",
                    onClick = onNavigateToPronounUsage
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Nuance & Emotion Endings (종결어미)",
                    subtitle = "-네요 · -거든요 · -잖아요 · -더라고요 · 11 parts",
                    testTag = "home_card_nuance_endings",
                    onClick = onNavigateToNuanceEndings
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Confusing Grammar (헷갈리는 문법)",
                    subtitle = "noun · verb · future · 면서 vs 다가",
                    testTag = "home_card_confusing_grammar",
                    onClick = onNavigateToConfusingGrammar
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Spacing Rules (띄어쓰기)",
                    subtitle = "",
                    testTag = "home_card_spacing_rules",
                    onClick = onNavigateToSpacingRules
                )
            ),
            "Vocabulary & Expressions" to listOf(
                StudyModuleItem(
                    number = 0,
                    title = "Antonyms (반대말)",
                    subtitle = "opposite word pairs",
                    testTag = "home_card_antonyms",
                    onClick = onNavigateToAntonyms
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Synonyms (비슷한말)",
                    subtitle = "similar meaning word pairs",
                    testTag = "home_card_synonyms",
                    onClick = onNavigateToSynonyms
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Multiple Meanings (다의어)",
                    subtitle = "one word with multiple meanings",
                    testTag = "home_card_multi_meanings",
                    onClick = onNavigateToMultiMeanings
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Homonyms (동음이의어)",
                    subtitle = "same spelling, different meanings",
                    testTag = "home_card_homonyms",
                    onClick = onNavigateToHomonyms
                ),
                StudyModuleItem(
                    number = 0,
                    title = "관계 있는 (Related Words)",
                    subtitle = "694 word associations · study & quiz",
                    testTag = "home_card_related_words",
                    onClick = onNavigateToRelatedWords
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Fillers & Spoken Words (추임새)",
                    subtitle = "fillers · reactions · softeners · endings",
                    testTag = "home_card_spoken_fillers",
                    onClick = onNavigateToSpokenFillers
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Idioms, Mimetic & Proverbs (속담 · 의성어)",
                    subtitle = "mimetic · body idioms · 100 proverbs · 50 idioms",
                    testTag = "home_card_proverbs",
                    onClick = onNavigateToProverbs
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Loanwords & Konglish (외래어)",
                    subtitle = "",
                    testTag = "home_card_loanwords",
                    onClick = onNavigateToLoanwords
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Shortened Words (줄임말)",
                    subtitle = "",
                    testTag = "home_card_shortened_words",
                    onClick = onNavigateToShortenedWords
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Texting Shorthand (카톡 줄임말)",
                    subtitle = "",
                    testTag = "home_card_texting_shorthand",
                    onClick = onNavigateToTextingShorthand
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Hanja Word Roots (한자어)",
                    subtitle = "",
                    testTag = "home_card_hanja_roots",
                    onClick = onNavigateToHanjaRoots
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Real-Life Labels & Slips (약 봉투 · 고지서)",
                    subtitle = "medicine · pay stub · bills · bank · parcel",
                    testTag = "home_card_real_life_labels",
                    onClick = onNavigateToRealLifeLabels
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Safety Signs & Symbols (안전 표지판)",
                    subtitle = "268 symbols · KO · EN · NE",
                    testTag = "home_card_safety_signs",
                    onClick = onNavigateToSafetySigns
                ),
                StudyModuleItem(
                    number = 0,
                    title = "Korean Helplines & Scripts (긴급 연락 · 신고)",
                    subtitle = "119 · 112 · 1345 · 1350 · offline scripts",
                    testTag = "home_card_helplines",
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

    val pinnedTagSet = remember(pinnedCardTags) { pinnedCardTags.toSet() }
    val moduleByTag = remember(allCategorizedModules) {
        allCategorizedModules.associateBy { it.testTag }
    }
    val pinnedModules = remember(pinnedCardTags, moduleByTag) {
        pinnedCardTags.mapNotNull { moduleByTag[it] }
    }

    val latestHaptic by rememberUpdatedState(haptic)
    val latestContext by rememberUpdatedState(context)
    val onTogglePin: (StudyModuleItem) -> Unit = remember(coroutineScope, listState) {
        { item ->
            latestHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            val nowPinned = HomeWorkspaceStore.togglePinCard(latestContext, item.testTag)
            if (nowPinned) {
                recentlyPinnedTag = item.testTag
                coroutineScope.launch {
                    // Smoothly scroll to the top so the newly pinned card is immediately visible below Recent Opens
                    listState.animateScrollToItem(0)
                    delay(1100L)
                    if (recentlyPinnedTag == item.testTag) {
                        recentlyPinnedTag = null
                    }
                }
            } else if (recentlyPinnedTag == item.testTag) {
                recentlyPinnedTag = null
            }
        }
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
                    .padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "한국어",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    letterSpacing = 0.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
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
                        onClick = {
                            appHaptics.tap()
                            viewModel.toggleTheme()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_theme_toggle_btn")
                    ) {
                        AnimatedContent(
                            targetState = isDarkTheme,
                            transitionSpec = {
                                if (reduceMotion) {
                                    fadeIn(snap()) togetherWith fadeOut(snap())
                                } else {
                                    (fadeIn(tween(220)) + scaleIn(tween(260), initialScale = 0.55f))
                                        .togetherWith(fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.55f))
                                }
                            },
                            label = "theme_toggle_icon"
                        ) { dark ->
                            val spin by animateFloatAsState(
                                targetValue = if (dark) 0f else 180f,
                                animationSpec = if (reduceMotion) snap() else AppSprings.subtleBounce,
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

            ThemeAccentDivider(
                height = 1.5.dp,
                fallbackColor = MaterialTheme.colorScheme.outlineVariant
            )

            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (useNavigationRail) {
                    MonochromeNavigationRail(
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
                        item(key = "home_search_bar", contentType = "search") {
                            GlobalSearchBarTrigger(
                                onClick = onNavigateToSearch,
                                placeholder = "Search every word, grammar & PDF...",
                                testTag = "home_search_bar_btn",
                                modifier = Modifier
                                    .depthScrollEffect(
                                        listState = listState,
                                        itemKey = "home_search_bar"
                                    )
                            )
                        }

                        if (recentEntries.isNotEmpty()) {
                            item(key = "home_recent_strip", contentType = "recent") {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.depthScrollEffect(
                                        listState = listState,
                                        itemKey = "home_recent_strip"
                                    )
                                ) {
                                    SectionHeaderTitle("Recent Opens", accentIndex = 2)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberNavScrollState("home_recent_strip_scroll")),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        recentEntries.forEachIndexed { idx, entry ->
                                            val recExt = LocalExtendedColors.current
                                            val pillInteraction = remember { MutableInteractionSource() }
                                            Surface(
                                                onClick = { onOpenRecentRoute(entry.routeKey) },
                                                interactionSource = pillInteraction,
                                                shape = RoundedCornerShape(12.dp),
                                                color = recExt.cardSurfaceFor(idx, MaterialTheme.colorScheme.surfaceVariant),
                                                border = BorderStroke(1.dp, recExt.cardBorderFor(idx, MaterialTheme.colorScheme.outlineVariant)),
                                                modifier = Modifier
                                                    .pressScale(pillInteraction, pressedScale = 0.95f)
                                                    .testTag("home_recent_pill_${entry.id}")
                                            ) {
                                                Text(
                                                    text = formatShortRecentTitle(entry.title),
                                                    fontSize = 13.sp,
                                                    fontWeight = if (recExt.solidColorfulButtons) FontWeight.SemiBold else FontWeight.Medium,
                                                    color = recExt.cardContentFor(idx, MaterialTheme.colorScheme.onSurface),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier
                                                        .widthIn(max = 156.dp)
                                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (pinnedModules.isNotEmpty()) {
                            items(
                                items = pinnedModules,
                                key = { "pinned_${it.testTag}" },
                                contentType = { "module_card" }
                            ) { item ->
                                NumberedStudyCard(
                                    item = item,
                                    isPinned = true,
                                    isJustPinned = recentlyPinnedTag == item.testTag,
                                    onTogglePin = onTogglePin,
                                    modifier = Modifier
                                        .depthScrollEffect(
                                            listState = listState,
                                            itemKey = "pinned_${item.testTag}"
                                        )
                                        .animateItem(
                                            fadeInSpec = if (reduceMotion) snap() else tween(durationMillis = 220),
                                            fadeOutSpec = if (reduceMotion) snap() else tween(durationMillis = 160),
                                            placementSpec = if (reduceMotion) snap() else AppSprings.spatialOffset
                                        )
                                )
                            }
                        }

                        item(key = "home_hero_hangul", contentType = "hero") {
                            FeaturedBannerCard(
                                title = "First Day? Hangul & Sounds",
                                subtitle = "19 consonants · 10 basic · 11 combined vowels",
                                onClick = onNavigateToHangul,
                                testTag = "home_card_hangul",
                                modifier = Modifier
                                    .depthScrollEffect(
                                        listState = listState,
                                        itemKey = "home_hero_hangul"
                                    )
                                    .subtleScrollSpring(key = "home_hero_hangul")
                                    .animateItem(
                                        placementSpec = if (reduceMotion) snap() else AppSprings.spatialOffset
                                    )
                            )
                        }

                        item(key = "home_daily_homework", contentType = "homework") {
                            DailyHomeworkSectionCard(
                                onClick = onNavigateToHomework,
                                modifier = Modifier
                                    .depthScrollEffect(
                                        listState = listState,
                                        itemKey = "home_daily_homework"
                                    )
                                    .subtleScrollSpring(key = "home_daily_homework")
                                    .animateItem(
                                        placementSpec = if (reduceMotion) snap() else AppSprings.spatialOffset
                                    )
                            )
                        }

                        item(key = "home_grammar_cheat_sheet", contentType = "cheat_sheet") {
                            QuickLinkRowButton(
                                title = cheatSheetItem.title,
                                onClick = cheatSheetItem.onClick,
                                testTag = cheatSheetItem.testTag,
                                colorIndex = 4,
                                modifier = Modifier
                                    .depthScrollEffect(
                                        listState = listState,
                                        itemKey = "home_grammar_cheat_sheet"
                                    )
                                    .subtleScrollSpring(key = "home_grammar_cheat_sheet")
                                    .animateItem(
                                        placementSpec = if (reduceMotion) snap() else AppSprings.spatialOffset
                                    )
                            )
                        }

                        item(key = "home_dictionary", contentType = "dictionary") {
                            QuickLinkRowButton(
                                title = dictionaryItem.title,
                                onClick = dictionaryItem.onClick,
                                testTag = dictionaryItem.testTag,
                                colorIndex = 5,
                                modifier = Modifier
                                    .depthScrollEffect(
                                        listState = listState,
                                        itemKey = "home_dictionary"
                                    )
                                    .subtleScrollSpring(key = "home_dictionary")
                                    .animateItem(
                                        placementSpec = if (reduceMotion) snap() else AppSprings.spatialOffset
                                    )
                            )
                        }

                        homeCategories.forEachIndexed { catIdx, (categoryTitle, categoryItems) ->
                            if (categoryItems.isNotEmpty()) {
                                item(key = "hdr_$categoryTitle", contentType = "header") {
                                    SectionHeaderTitle(
                                        categoryTitle,
                                        accentIndex = catIdx,
                                        modifier = Modifier
                                            .depthScrollEffect(
                                                listState = listState,
                                                itemKey = "hdr_$categoryTitle",
                                                minScale = 0.94f,
                                                maxScale = 1.0f,
                                                minAlpha = 0.68f
                                            )
                                            .subtleScrollSpring(key = "hdr_$categoryTitle", translationDp = 16f)
                                            .animateItem(
                                                placementSpec = if (reduceMotion) snap() else AppSprings.spatialOffset
                                            )
                                    )
                                }
                                items(
                                    items = categoryItems,
                                    key = { it.testTag },
                                    contentType = { "module_card" }
                                ) { item ->
                                    NumberedStudyCard(
                                        item = item,
                                        isPinned = item.testTag in pinnedTagSet,
                                        isJustPinned = false,
                                        onTogglePin = onTogglePin,
                                        modifier = Modifier
                                            .depthScrollEffect(
                                                listState = listState,
                                                itemKey = item.testTag
                                            )
                                            .subtleScrollSpring(key = item.testTag)
                                            .animateItem(
                                                fadeInSpec = if (reduceMotion) snap() else tween(durationMillis = 220),
                                                fadeOutSpec = if (reduceMotion) snap() else tween(durationMillis = 160),
                                                placementSpec = if (reduceMotion) snap() else AppSprings.spatialOffset
                                            )
                                    )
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

        HomeQuickMenuFab(
            expanded = fabMenuExpanded,
            onClick = {
                appHaptics.tap()
                fabMenuExpanded = !fabMenuExpanded
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 18.dp, bottom = 18.dp)
        )

        HomeQuickMenuOverlay(
            expanded = fabMenuExpanded,
            onDismiss = { fabMenuExpanded = false },
            totalSaved = totalSaved,
            remindersEnabled = remindersEnabled,
            hasNotificationPermission = hasNotificationPermission,
            onNavigateToLogoAndSplash = onNavigateToLogoAndSplash,
            onShowThemes = { showThemeSheet = true },
            onNavigateToWallpapers = onNavigateToWallpapers,
            onNavigateToSaved = onNavigateToSaved,
            onOpenReminders = {
                hasNotificationPermission = StudyReminderScheduler.hasNotificationPermission(context)
                showRemindersDialog = true
            },
            modifier = Modifier.fillMaxSize()
        )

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
                    label = "Hangul",
                    icon = Icons.Outlined.School,
                    selected = false,
                    accentIndex = 0,
                    onClick = onOpenHangul
                )
                RailDestination(
                    label = "Saved",
                    icon = Icons.Outlined.BookmarkBorder,
                    selected = false,
                    accentIndex = 1,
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
private fun FeaturedBannerCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val shape = remember { RoundedCornerShape(16.dp) }
    val ext = LocalExtendedColors.current
    val bannerBgModifier = if (ext.isMulticolor && ext.disableGradients) {
        Modifier
            .background(ext.accentAt(1), shape)
            .border(1.dp, ext.cardBorderFor(1, MaterialTheme.colorScheme.outline), shape)
    } else if (ext.isMulticolor) {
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
    val cardInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(cardInteraction, pressedScale = 0.945f)
            .clip(shape)
            .then(bannerBgModifier)
            .clickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Bold,
            color = bannerFg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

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
    val cardInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(cardInteraction, pressedScale = 0.945f)
            .clip(cardShape)
            .background(ext.cardSurfaceFor(idx, MaterialTheme.colorScheme.surface), cardShape)
            .border(1.dp, ext.cardBorderFor(idx, MaterialTheme.colorScheme.outline.copy(alpha = 0.9f)), cardShape)
            .clickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("home_card_homework"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Daily Homework",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = ext.cardContentFor(idx, MaterialTheme.colorScheme.onSurface),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Open Daily Homework",
            tint = ext.cardIconFor(idx, MaterialTheme.colorScheme.onSurfaceVariant),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun QuickLinkRowButton(
    title: String,
    onClick: () -> Unit,
    testTag: String,
    colorIndex: Int = 4,
    modifier: Modifier = Modifier
) {
    val shape = remember { RoundedCornerShape(16.dp) }
    val ext = LocalExtendedColors.current
    val idx = colorIndex
    val cardInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(cardInteraction, pressedScale = 0.945f)
            .clip(shape)
            .background(ext.cardSurfaceFor(idx, MaterialTheme.colorScheme.surface), shape)
            .border(1.dp, ext.cardBorderFor(idx, MaterialTheme.colorScheme.outline.copy(alpha = 0.9f)), shape)
            .clickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = ext.cardContentFor(idx, MaterialTheme.colorScheme.onSurface),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Open $title",
            tint = ext.cardIconFor(idx, MaterialTheme.colorScheme.onSurfaceVariant),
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
private fun NumberedStudyCard(
    item: StudyModuleItem,
    isPinned: Boolean,
    isJustPinned: Boolean,
    onTogglePin: (StudyModuleItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = remember { RoundedCornerShape(16.dp) }
    val ext = LocalExtendedColors.current
    val reduceMotion = LocalReduceMotion.current
    val colorIndex = (item.number - 1).coerceAtLeast(0)

    val arrivalScale = remember { Animatable(1f) }
    val arrivalOffsetY = remember { Animatable(0f) }
    LaunchedEffect(isJustPinned, reduceMotion) {
        if (isJustPinned && !reduceMotion) {
            arrivalScale.snapTo(0.94f)
            arrivalOffsetY.snapTo(26f)
            launch {
                arrivalOffsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = AppSprings.spatialPush
                )
            }
            arrivalScale.animateTo(
                targetValue = 1.025f,
                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
            )
            arrivalScale.animateTo(
                targetValue = 1f,
                animationSpec = AppSprings.subtleBounce
            )
        } else {
            arrivalScale.snapTo(1f)
            arrivalOffsetY.snapTo(0f)
        }
    }

    val pinRotation by animateFloatAsState(
        targetValue = if (isPinned) 0f else 42f,
        animationSpec = if (reduceMotion) snap() else AppSprings.subtleBounce,
        label = "pin_rotation"
    )
    val pinIconScale by animateFloatAsState(
        targetValue = if (isJustPinned) 1.24f else if (isPinned) 1.06f else 1f,
        animationSpec = if (reduceMotion) snap() else AppSprings.subtleBounce,
        label = "pin_scale"
    )
    val baseIconTint = ext.cardIconFor(colorIndex, MaterialTheme.colorScheme.onSurfaceVariant)
    val activePinTint = when {
        ext.solidColorfulButtons -> ext.cardContentFor(colorIndex, MaterialTheme.colorScheme.onSurface)
        ext.isMulticolor -> ext.accentAt(colorIndex)
        else -> MaterialTheme.colorScheme.primary
    }
    val pinTint by animateColorAsState(
        targetValue = if (isPinned) activePinTint else baseIconTint.copy(alpha = 0.72f),
        animationSpec = AppSprings.colorDetent(reduceMotion),
        label = "pin_tint"
    )

    val defaultBorderColor = ext.cardBorderFor(colorIndex, MaterialTheme.colorScheme.outline.copy(alpha = 0.9f))
    val highlightBorderColor = when {
        ext.solidColorfulButtons -> ext.cardContentFor(colorIndex, MaterialTheme.colorScheme.onSurface)
        ext.isMulticolor -> ext.accentAt(colorIndex)
        else -> MaterialTheme.colorScheme.primary
    }
    val borderColor by animateColorAsState(
        targetValue = when {
            isJustPinned -> highlightBorderColor
            isPinned -> highlightBorderColor.copy(alpha = if (ext.solidColorfulButtons) 0.9f else 0.75f)
            else -> defaultBorderColor
        },
        animationSpec = AppSprings.colorDetent(reduceMotion),
        label = "card_pin_border_color"
    )
    val borderWidth = if (isJustPinned) 2.dp else if (isPinned) 1.5.dp else 1.dp
    val cardInteraction = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = arrivalScale.value
                scaleY = arrivalScale.value
                translationY = arrivalOffsetY.value
            }
            .pressScale(cardInteraction, pressedScale = 0.945f)
            .clip(cardShape)
            .background(ext.cardSurfaceFor(colorIndex, MaterialTheme.colorScheme.surface), cardShape)
            .border(borderWidth, borderColor, cardShape)
            .clickable(
                interactionSource = cardInteraction,
                indication = LocalIndication.current,
                onClick = item.onClick
            )
            .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp)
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
                color = ext.cardContentFor(colorIndex, MaterialTheme.colorScheme.onSurface),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        IconButton(
            onClick = { onTogglePin(item) },
            modifier = Modifier
                .size(48.dp)
                .testTag("${item.testTag}_pin_btn")
        ) {
            Icon(
                imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                contentDescription = if (isPinned) "Unpin ${item.title}" else "Pin ${item.title} to top",
                tint = pinTint,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        rotationZ = pinRotation
                        scaleX = pinIconScale
                        scaleY = pinIconScale
                    }
            )
        }
    }
}

@Composable
private fun HomeQuickMenuOverlay(
    expanded: Boolean,
    onDismiss: () -> Unit,
    totalSaved: Int,
    remindersEnabled: Boolean,
    hasNotificationPermission: Boolean,
    onNavigateToLogoAndSplash: () -> Unit,
    onShowThemes: () -> Unit,
    onNavigateToWallpapers: () -> Unit,
    onNavigateToSaved: () -> Unit,
    onOpenReminders: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val appHaptics = rememberAppHaptics()
    val overlayScope = rememberCoroutineScope()
    val density = LocalDensity.current

    val dockDragOffsetY = remember { Animatable(0f) }

    LaunchedEffect(expanded) {
        if (expanded) {
            dockDragOffsetY.snapTo(0f)
        }
    }

    BackHandler(enabled = expanded) {
        onDismiss()
    }

    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val dismissDock: () -> Unit = remember(appHaptics) {
        {
            appHaptics.tick()
            currentOnDismiss()
        }
    }
    val dockOptions = remember(
        totalSaved,
        remindersEnabled,
        hasNotificationPermission,
        onNavigateToLogoAndSplash,
        onShowThemes,
        onNavigateToWallpapers,
        onNavigateToSaved,
        onOpenReminders
    ) {
        listOf(
            QuickDockOption(
                label = "Logo & Splash",
                icon = Icons.Outlined.AutoAwesome,
                accentIndex = 2,
                testTag = "home_fab_option_logo_splash",
                onClick = {
                    currentOnDismiss()
                    onNavigateToLogoAndSplash()
                }
            ),
            QuickDockOption(
                label = "Themes",
                icon = Icons.Outlined.Palette,
                accentIndex = 1,
                testTag = "home_fab_option_themes",
                onClick = {
                    currentOnDismiss()
                    onShowThemes()
                }
            ),
            QuickDockOption(
                label = "Wallpapers",
                icon = Icons.Outlined.Wallpaper,
                accentIndex = 4,
                testTag = "home_fab_option_wallpapers",
                onClick = {
                    currentOnDismiss()
                    onNavigateToWallpapers()
                }
            ),
            QuickDockOption(
                label = if (totalSaved > 0) "Saved (${if (totalSaved > 99) "99+" else totalSaved})" else "Saved",
                icon = if (totalSaved > 0) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                accentIndex = 0,
                testTag = "home_fab_option_saved",
                onClick = {
                    currentOnDismiss()
                    onNavigateToSaved()
                }
            ),
            QuickDockOption(
                label = if (remindersEnabled && hasNotificationPermission) "Alerts · On" else "Notifications",
                icon = if (remindersEnabled && hasNotificationPermission) {
                    Icons.Outlined.NotificationsActive
                } else {
                    Icons.Outlined.NotificationsNone
                },
                accentIndex = 3,
                testTag = "home_fab_option_notifications",
                onClick = {
                    currentOnDismiss()
                    onOpenReminders()
                }
            )
        )
    }

    val maxFadeRangePx = with(density) { 260.dp.toPx() }
    val dismissThresholdPx = with(density) { 88.dp.toPx() }
    val maxUpPullPx = with(density) { 18.dp.toPx() }

    Box(modifier = modifier) {
        AnimatedVisibility(
            visible = expanded,
            enter = if (reduceMotion) fadeIn(snap()) else fadeIn(tween(180)),
            exit = if (reduceMotion) fadeOut(snap()) else fadeOut(tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val progress = (dockDragOffsetY.value / maxFadeRangePx).coerceIn(0f, 1f)
                        drawRect(Color.Black.copy(alpha = 0.44f * (1f - progress * 0.85f)))
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = dismissDock
                    )
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = if (reduceMotion) {
                fadeIn(snap())
            } else {
                slideInVertically(
                    initialOffsetY = { (it * 0.36f).toInt() },
                    animationSpec = AppSprings.sheetOffset
                ) + scaleIn(
                    initialScale = 0.48f,
                    transformOrigin = TransformOrigin(0.92f, 0.95f),
                    animationSpec = AppSprings.sheetSettle
                ) + fadeIn(tween(220))
            },
            exit = if (reduceMotion) {
                fadeOut(snap())
            } else {
                slideOutVertically(
                    targetOffsetY = { (it * 0.28f).toInt() },
                    animationSpec = tween(200)
                ) + scaleOut(
                    targetScale = 0.56f,
                    transformOrigin = TransformOrigin(0.92f, 0.95f),
                    animationSpec = tween(200)
                ) + fadeOut(tween(170))
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp)
        ) {
            QuickDockMenu(
                options = dockOptions,
                onDismiss = dismissDock,
                modifier = Modifier
                    .graphicsLayer {
                        val dragY = dockDragOffsetY.value
                        val progress = (dragY / maxFadeRangePx).coerceIn(0f, 1f)
                        translationY = dragY
                        val s = if (reduceMotion) 1f else (1f - progress * 0.04f)
                        scaleX = s
                        scaleY = s
                    }
                    .pointerInput(expanded, reduceMotion) {
                        if (!expanded) return@pointerInput
                        val tracker = VelocityTracker()
                        detectVerticalDragGestures(
                            onDragStart = { tracker.resetTracking() },
                            onDragCancel = {
                                overlayScope.launch {
                                    if (reduceMotion) dockDragOffsetY.snapTo(0f)
                                    else dockDragOffsetY.animateTo(0f, AppSprings.sheetSettle)
                                }
                            },
                            onDragEnd = {
                                val velocityY = tracker.calculateVelocity().y
                                if (dockDragOffsetY.value > dismissThresholdPx || velocityY > 650f) {
                                    dismissDock()
                                } else {
                                    overlayScope.launch {
                                        if (reduceMotion) dockDragOffsetY.snapTo(0f)
                                        else dockDragOffsetY.animateTo(0f, AppSprings.sheetSettle)
                                    }
                                }
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                tracker.addPosition(change.uptimeMillis, change.position)
                                overlayScope.launch {
                                    val delta = if (dragAmount < 0f && dockDragOffsetY.value <= 0f) {
                                        dragAmount * 0.22f
                                    } else {
                                        dragAmount
                                    }
                                    dockDragOffsetY.snapTo((dockDragOffsetY.value + delta).coerceAtLeast(-maxUpPullPx))
                                }
                            }
                        )
                    }
            )
        }
    }
}

private data class QuickDockOption(
    val label: String,
    val icon: ImageVector,
    val accentIndex: Int,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
private fun QuickDockMenu(
    options: List<QuickDockOption>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalExtendedColors.current
    val panelColor = MaterialTheme.colorScheme.surface
    val panelBorder = if (ext.isMulticolor) {
        ext.cardBorderFor(0, MaterialTheme.colorScheme.outlineVariant)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = panelColor,
        border = BorderStroke(1.dp, panelBorder),
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .testTag("home_quick_dock_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Menu",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_fab_close_menu")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close quick menu",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            val topRow = options.take(3)
            val bottomRow = options.drop(3)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                topRow.forEachIndexed { idx, option ->
                    QuickDockActionTile(
                        option = option,
                        index = idx,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (bottomRow.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    bottomRow.forEachIndexed { idx, option ->
                        QuickDockActionTile(
                            option = option,
                            index = topRow.size + idx,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (bottomRow.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeQuickMenuFab(
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val ext = LocalExtendedColors.current
    val interaction = remember { MutableInteractionSource() }
    val bgColor = if (ext.isMulticolor) {
        ext.cardSurfaceFor(0, MaterialTheme.colorScheme.primaryContainer)
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val iconTint = if (ext.isMulticolor) {
        ext.cardContentFor(0, MaterialTheme.colorScheme.onPrimaryContainer)
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }
    val borderColor = if (ext.isMulticolor) {
        ext.cardBorderFor(0, MaterialTheme.colorScheme.outlineVariant)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }
    val iconRotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = if (reduceMotion) snap() else AppSprings.subtleBounce,
        label = "quick_fab_icon_rot"
    )

    AnimatedVisibility(
        visible = !expanded,
        enter = if (reduceMotion) {
            fadeIn(snap())
        } else {
            scaleIn(
                initialScale = 0.56f,
                animationSpec = AppSprings.subtleBounce
            ) + fadeIn(tween(200))
        },
        exit = if (reduceMotion) {
            fadeOut(snap())
        } else {
            scaleOut(
                targetScale = 0.58f,
                animationSpec = tween(170)
            ) + fadeOut(tween(140))
        },
        modifier = modifier
    ) {
        Surface(
            onClick = onClick,
            interactionSource = interaction,
            shape = RoundedCornerShape(18.dp),
            color = bgColor,
            contentColor = iconTint,
            border = BorderStroke(1.dp, borderColor),
            shadowElevation = 6.dp,
            tonalElevation = 3.dp,
            modifier = Modifier
                .size(56.dp)
                .pressScale(interaction, pressedScale = 0.88f)
                .testTag("home_fab_books_library")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (expanded) Icons.Rounded.Close else Icons.Outlined.GridView,
                    contentDescription = if (expanded) "Close quick menu" else "Open quick menu",
                    tint = iconTint,
                    modifier = Modifier
                        .size(23.dp)
                        .graphicsLayer { rotationZ = iconRotation }
                )
            }
        }
    }
}

@Composable
private fun QuickDockActionTile(
    option: QuickDockOption,
    index: Int = 0,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalReduceMotion.current
    val ext = LocalExtendedColors.current
    val interaction = remember { MutableInteractionSource() }
    val popProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            popProgress.snapTo(1f)
        } else {
            if (index > 0) delay(index * 28L)
            popProgress.animateTo(1f, AppSprings.subtleBounce)
        }
    }
    val bgColor = ext.cardSurfaceFor(option.accentIndex, MaterialTheme.colorScheme.surfaceContainerLow)
    val iconColor = ext.cardIconFor(option.accentIndex, MaterialTheme.colorScheme.primary)
    val textColor = ext.cardContentFor(option.accentIndex, MaterialTheme.colorScheme.onSurface)
    val borderColor = ext.cardBorderFor(option.accentIndex, MaterialTheme.colorScheme.outlineVariant)

    Surface(
        onClick = option.onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .heightIn(min = 68.dp)
            .graphicsLayer {
                val p = popProgress.value
                alpha = p.coerceIn(0f, 1f)
                val s = 0.78f + 0.22f * p
                scaleX = s
                scaleY = s
                translationY = (1f - p) * 14f * density
            }
            .pressScale(interaction, pressedScale = 0.91f)
            .testTag(option.testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = option.icon,
                contentDescription = option.label,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = option.label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatShortRecentTitle(raw: String): String {
    val cleaned = raw
        .substringBefore(" (")
        .replace(Regex("\\s+"), " ")
        .trim()
        .trimEnd('.', '!', '?', ',', ';', ':', '—', '-')
    if (cleaned.isEmpty()) return raw.trim().take(12)
    val words = cleaned.split(' ').filter { it.isNotBlank() }
    val shortened = if (words.size > 2) {
        words.take(2).joinToString(" ") + "…"
    } else {
        cleaned
    }
    return if (shortened.length > 18) shortened.take(17).trimEnd() + "…" else shortened
}

