package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppNavTransitions
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.DailyLessonDetailDialog
import com.example.ui.components.LocalAnimatedVisibilityScope
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.LocalSharedTransitionScope
import com.example.ui.components.NavSessionState
import com.example.util.AppUpdateChecker
import com.example.util.AppUpdateDialogState
import com.example.util.DailyLessonDetail
import com.example.util.DailyStudyContentPicker
import com.example.util.StudyReminderScheduler
import com.example.data.DictionaryIndexScheduler
import com.example.data.SearchPreparationCoordinator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.ui.navigation.Screen
import com.example.ui.screens.AddressTermsChaptersScreen
import com.example.ui.screens.AddressTermsDetailScreen
import com.example.ui.screens.AdverbsScreen
import com.example.ui.screens.AntonymsScreen
import com.example.ui.screens.AuxiliaryVerbsChaptersScreen
import com.example.ui.screens.AuxiliaryVerbsDetailScreen
import com.example.ui.screens.BasicMeaningDetailScreen
import com.example.ui.screens.BasicMeaningsCategoriesScreen
import com.example.ui.screens.BasicMeaningsScreen
import com.example.ui.screens.BatchimRuleDetailScreen
import com.example.ui.screens.BatchimRulesScreen
import com.example.ui.screens.BookMeaningsScreen
import com.example.ui.screens.BooksPdfListScreen
import com.example.ui.screens.CategoryFlashcardScreen
import com.example.ui.screens.ChapterMeaningsScreen
import com.example.ui.screens.ConfusingGrammarDetailScreen
import com.example.ui.screens.ConfusingGrammarScreen
import com.example.ui.screens.ConnectorDetailScreen
import com.example.ui.screens.ConnectorsScreen
import com.example.ui.screens.ConversationCollectionsScreen
import com.example.ui.screens.ConversationDetailScreen
import com.example.ui.screens.DemonstrativesQuestionsScreen
import com.example.ui.screens.DialogueDetailScreen
import com.example.ui.screens.DialoguesPassagesListScreen
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.EarTrainingScreen
import com.example.ui.screens.EverydayWordsScreen
import com.example.ui.screens.ExtendedVerbsScreen
import com.example.ui.screens.GrammarCheatSheetScreen
import com.example.ui.screens.GrammarDetailScreen
import com.example.ui.screens.DailyVerbCombinationExplainScreen
import com.example.ui.screens.DailyVerbCombinationsDetailScreen
import com.example.ui.screens.DailyVerbCombinationsListScreen
import com.example.ui.screens.ExpressionHubTab
import com.example.ui.screens.ExpressionsHubScreen
import com.example.ui.screens.GrammarHubScreen
import com.example.ui.screens.GrammarListScreen
import com.example.ui.screens.GrammarQuizScreen
import com.example.ui.screens.HangulAlphabetsScreen
import com.example.ui.screens.HanjaRootDetailScreen
import com.example.ui.screens.HanjaRootsScreen
import com.example.ui.screens.HelplinesScreen
import com.example.ui.screens.HomonymsScreen
import com.example.ui.screens.HonorificsChaptersScreen
import com.example.ui.screens.HonorificsDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HomeworkScreen
import com.example.ui.screens.IndirectSpeechChaptersScreen
import com.example.ui.screens.IndirectSpeechDetailScreen
import com.example.ui.screens.IrregularVerbDetailScreen
import com.example.ui.screens.IrregularVerbsAndPhrasesScreen
import com.example.ui.screens.IrregularVerbsScreen
import com.example.ui.screens.KoreanCountersScreen
import com.example.ui.screens.LibraryBooksScreen
import com.example.ui.screens.LibraryPdfViewerScreen
import com.example.ui.screens.ListeningConversationScreen
import com.example.ui.screens.ListeningPracticeScreen
import com.example.ui.screens.ListeningTtsConversationScreen
import com.example.ui.screens.WallpapersScreen
import com.example.ui.screens.LoanwordsScreen
import com.example.ui.screens.LogoAndSplashScreen
import com.example.ui.screens.MimeticIdiomDetailScreen
import com.example.ui.screens.MultiMeaningsScreen
import com.example.ui.screens.NegationChaptersScreen
import com.example.ui.screens.NegationDetailScreen
import com.example.ui.screens.NounModifyingScreen
import com.example.ui.screens.NuanceEndingsChaptersScreen
import com.example.ui.screens.NuanceEndingsDetailScreen
import com.example.ui.screens.ParticlesChaptersScreen
import com.example.ui.screens.ParticlesDetailScreen
import com.example.ui.screens.PassiveCausativeDetailScreen
import com.example.ui.screens.PassiveCausativeListScreen
import com.example.ui.screens.PdfViewerScreen
import com.example.ui.screens.PhrasesCategoriesScreen
import com.example.ui.screens.PhrasesDetailScreen
import com.example.ui.screens.PhrasesFlashcardScreen
import com.example.ui.screens.PracticePriceScreen
import com.example.ui.screens.PracticeTimeScreen
import com.example.ui.screens.QuestionsChaptersScreen
import com.example.ui.screens.QuestionsDetailScreen
import com.example.ui.screens.RealLifeLabelsScreen
import com.example.ui.screens.RelatedWordsScreen
import com.example.ui.screens.SafetySignsScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.KoreanSpeechToTextScreen
import com.example.ui.screens.SentenceBuildingScreen
import com.example.ui.screens.SentenceDetailScreen
import com.example.ui.screens.SentenceLibraryScreen
import com.example.ui.screens.CultureInfoListScreen
import com.example.ui.screens.CultureInfoDetailScreen
import com.example.ui.screens.ShortenedWordsDetailScreen
import com.example.ui.screens.ShortenedWordsScreen
import com.example.ui.screens.SpacingRulesScreen
import com.example.ui.screens.SpeechLevelDetailScreen
import com.example.ui.screens.SpeechLevelsScreen
import com.example.ui.screens.SpokenFillerDetailScreen
import com.example.ui.screens.SpokenFillersListScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SurvivalGuideDetailScreen
import com.example.ui.screens.SynonymsScreen
import com.example.ui.screens.TenseChaptersScreen
import com.example.ui.screens.TenseDetailScreen
import com.example.ui.screens.PronounUsageScreen
import com.example.ui.screens.TextingShorthandScreen
import com.example.ui.screens.VerbTransformerScreen
import com.example.ui.screens.VoiceShadowingScreen
import com.example.ui.screens.WordCategoriesScreen
import com.example.ui.screens.WordListScreen
import com.example.ui.theme.KoreanGrammarTheme
import com.example.ui.theme.appThemeBackground

data class DailyLessonLaunchRequest(
    val lessonType: String,
    val lessonKey: String,
    val requestNonce: Long
)

class MainActivity : ComponentActivity() {

    private val viewModel: GrammarViewModel by viewModels()
    private var pendingLessonLaunch by mutableStateOf<DailyLessonLaunchRequest?>(null)
    private var lessonRequestCounter = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleDailyLessonIntent(intent)

        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
            val selectedThemeId by viewModel.selectedThemeId.collectAsStateWithLifecycle()
            KoreanGrammarTheme(themeId = selectedThemeId) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .appThemeBackground(),
                    color = androidx.compose.ui.graphics.Color.Transparent
                ) {
                    KoreanGrammarApp(
                        viewModel = viewModel,
                        isDarkTheme = isDarkTheme,
                        pendingLessonLaunch = pendingLessonLaunch,
                        onDismissDailyLesson = { pendingLessonLaunch = null }
                    )
                }
            }
        }
        // Kick off lightweight single-flight persistent search index warm-up without delaying first frame.
        SearchPreparationCoordinator.startBackgroundWarmUp(applicationContext)
        // Automatically start unified app-wide indexing (Deep Search + Dictionary) via WorkManager (skips if cached).
        com.example.data.AppIndexScheduler.enqueueIfNeeded(applicationContext)
    }

    override fun onResume() {
        super.onResume()
        SearchPreparationCoordinator.startBackgroundWarmUp(applicationContext)
        com.example.data.AppIndexScheduler.enqueueIfNeeded(applicationContext)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDailyLessonIntent(intent)
    }

    private fun handleDailyLessonIntent(incomingIntent: Intent?) {
        val lessonType = incomingIntent?.getStringExtra(StudyReminderScheduler.EXTRA_DAILY_LESSON_TYPE)
            ?.trim()
            .orEmpty()
        if (lessonType == StudyReminderScheduler.LESSON_TYPE_WORD ||
            lessonType == StudyReminderScheduler.LESSON_TYPE_GRAMMAR
        ) {
            val lessonKey = incomingIntent?.getStringExtra(StudyReminderScheduler.EXTRA_DAILY_LESSON_KEY).orEmpty()
            incomingIntent?.removeExtra(StudyReminderScheduler.EXTRA_DAILY_LESSON_TYPE)
            incomingIntent?.removeExtra(StudyReminderScheduler.EXTRA_DAILY_LESSON_KEY)
            lessonRequestCounter += 1L
            pendingLessonLaunch = DailyLessonLaunchRequest(
                lessonType = lessonType,
                lessonKey = lessonKey,
                requestNonce = lessonRequestCounter
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun KoreanGrammarApp(
    viewModel: GrammarViewModel,
    isDarkTheme: Boolean = true,
    pendingLessonLaunch: DailyLessonLaunchRequest? = null,
    onDismissDailyLesson: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val updateScope = rememberCoroutineScope()
    val navController = rememberNavController()

    var updateDialogState by remember { mutableStateOf<AppUpdateDialogState?>(null) }
    var dailyLessonDetail by remember { mutableStateOf<DailyLessonDetail?>(null) }
    var dailyLessonLoading by remember { mutableStateOf(false) }
    var isSplash by remember { mutableStateOf(true) }

    LaunchedEffect(pendingLessonLaunch?.requestNonce) {
        if (pendingLessonLaunch != null) {
            dailyLessonLoading = true
            dailyLessonDetail = null
            dailyLessonDetail = withContext(Dispatchers.IO) {
                DailyStudyContentPicker.loadLessonDetail(
                    context = context,
                    lessonType = pendingLessonLaunch.lessonType,
                    lessonKey = pendingLessonLaunch.lessonKey
                )
            }
            dailyLessonLoading = false
        } else {
            dailyLessonDetail = null
            dailyLessonLoading = false
        }
    }

    // Silent offline-first automatic update check once per app open (after launch settles)
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1800L)
        val available = AppUpdateChecker.checkForUpdate(context)
        if (available != null) {
            updateDialogState = AppUpdateDialogState.Available(available)
        }
    }

    // Auto-launch installer if user returned from Unknown Apps permission settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val current = updateDialogState
                if (current is AppUpdateDialogState.ReadyToInstall &&
                    current.needsInstallPermission &&
                    AppUpdateChecker.canRequestPackageInstalls(context)
                ) {
                    val launched = AppUpdateChecker.launchApkInstaller(context, current.apkFile)
                    updateDialogState = if (launched) {
                        null
                    } else {
                        current.copy(needsInstallPermission = false)
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(navController) {
        navController.currentBackStack.collect { entries ->
            NavSessionState.retainOnlyScopes(entries.mapTo(HashSet()) { it.id })
        }
    }

    val reduceMotion = LocalReduceMotion.current

    SharedTransitionLayout(
        modifier = Modifier.fillMaxSize()
    ) {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.fillMaxSize(),
            enterTransition = { AppNavTransitions.forwardEnter(reduceMotion) },
            exitTransition = { AppNavTransitions.forwardExit(reduceMotion) },
            popEnterTransition = { AppNavTransitions.popEnter(reduceMotion) },
            popExitTransition = { AppNavTransitions.popExit(reduceMotion) }
        ) {
        // 0. Splash Screen
        composable(
            route = Screen.Splash.route,
            exitTransition = { AppNavTransitions.splashExit(reduceMotion) }
        ) {
            SplashScreen(
                onFinishSplash = {
                    isSplash = false
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // 1. Home Screen
        composable(
            route = Screen.Home.route,
            enterTransition = {
                if (initialState.destination.route == Screen.Splash.route) {
                    AppNavTransitions.homeEnterFromSplash(reduceMotion)
                } else {
                    AppNavTransitions.forwardEnter(reduceMotion)
                }
            }
        ) {
            CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToWords = { navController.navigate(Screen.WordCategories.route) },
                onNavigateToGrammar = { navController.navigate(Screen.GrammarHub.route) },
                onNavigateToHangul = { navController.navigate(Screen.KoreanAlphabets.route) },
                onNavigateToBasicMeanings = { navController.navigate(Screen.BasicMeanings.route) },
                onNavigateToBatchim = { navController.navigate(Screen.BatchimRules.route) },
                onNavigateToCounters = { navController.navigate(Screen.KoreanCounters.route) },
                onNavigateToBookMeanings = { navController.navigate(Screen.BookMeanings.route) },
                onNavigateToBooks = { navController.navigate(Screen.BooksPdfList.route) },
                onNavigateToListeningPractice = { navController.navigate(Screen.ListeningPractice.route) },
                onNavigateToPhrases = { navController.navigate(Screen.PhrasesCategories.route) },
                onNavigateToIrregularVerbs = { navController.navigate(Screen.IrregularVerbs.route) },
                onNavigateToIrregularVerbsAndPhrases = { navController.navigate(Screen.IrregularVerbsAndPhrases.route) },
                onNavigateToSaved = { navController.navigate(Screen.Saved.route) },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onNavigateToVerbs = { navController.navigate(Screen.ExtendedVerbs.route) },
                onNavigateToTense = { navController.navigate(Screen.Tense.route) },
                onNavigateToQuestions = { navController.navigate(Screen.QuestionsGuide.route) },
                onNavigateToConfusingGrammar = { navController.navigate(Screen.ConfusingGrammar.route) },
                onNavigateToNegation = { navController.navigate(Screen.NegationGuide.route) },
                onNavigateToHonorifics = { navController.navigate(Screen.HonorificsGuide.route) },
                onNavigateToSpokenFillers = { navController.navigate(Screen.SpokenFillersGuide.route) },
                onNavigateToMimeticIdioms = { navController.navigate(Screen.MimeticIdiomsGuide.route) },
                onNavigateToIndirectSpeech = { navController.navigate(Screen.IndirectSpeechGuide.route) },
                onNavigateToNuanceEndings = { navController.navigate(Screen.NuanceEndingsGuide.route) },
                onNavigateToAuxiliaryVerbs = { navController.navigate(Screen.AuxiliaryVerbsGuide.route) },
                onNavigateToPassiveCausative = { navController.navigate(Screen.PassiveCausativeList.route) },
                onNavigateToSurvivalGuides = { navController.navigate(Screen.PhrasesCategories.route) },
                onNavigateToTextingShorthand = { navController.navigate(Screen.TextingShorthand.route) },
                onNavigateToProverbs = { navController.navigate(Screen.Proverbs.route) },
                onNavigateToAddressTerms = { navController.navigate(Screen.AddressTermsGuide.route) },
                onNavigateToAdverbs = { navController.navigate(Screen.Adverbs.route) },
                onNavigateToConnectors = { navController.navigate(Screen.Connectors.route) },
                onNavigateToLibraryBooks = { navController.navigate(Screen.LibraryBooks.route) },
                onNavigateToSpacingRules = { navController.navigate(Screen.SpacingRules.route) },
                onNavigateToNounModifying = { navController.navigate(Screen.NounModifying.route) },
                onNavigateToDemonstrativesQuestions = { navController.navigate(Screen.DemonstrativesQuestions.route) },
                onNavigateToLoanwords = { navController.navigate(Screen.Loanwords.route) },
                onNavigateToPracticeTime = { navController.navigate(Screen.PracticeTime.route) },
                onNavigateToPracticePrice = { navController.navigate(Screen.PracticePrice.route) },
                onNavigateToEarTraining = { navController.navigate(Screen.EarTraining.route) },
                onNavigateToSentenceBuilding = { navController.navigate(Screen.SentenceBuilding.route) },
                onNavigateToDialoguesPassages = { navController.navigate(Screen.DialoguesPassages.route) },
                onNavigateToGrammarQuiz = { navController.navigate(Screen.GrammarQuiz.route) },
                onNavigateToSpeechLevels = { navController.navigate(Screen.SpeechLevels.route) },
                onNavigateToShortenedWords = { navController.navigate(Screen.ShortenedWords.route) },
                onNavigateToHanjaRoots = { navController.navigate(Screen.HanjaRoots.route) },
                onNavigateToVoiceShadowing = { navController.navigate(Screen.VoiceShadowing.route) },
                onNavigateToSafetySigns = { navController.navigate(Screen.SafetySigns.route) },
                onNavigateToRealLifeLabels = { navController.navigate(Screen.RealLifeLabels.route) },
                onNavigateToHelplines = { navController.navigate(Screen.Helplines.route) },
                onNavigateToWallpapers = { navController.navigate(Screen.Wallpapers.route) },
                onNavigateToLogoAndSplash = { navController.navigate(Screen.LogoAndSplash.route) },
                onNavigateToPronounUsage = { navController.navigate(Screen.PronounUsage.route) },
                onNavigateToVerbTransformer = { navController.navigate(Screen.VerbTransformer.route) },
                onNavigateToHomework = { navController.navigate(Screen.Homework.route) },
                onNavigateToGrammarCheatSheet = { navController.navigate(Screen.GrammarCheatSheet.route) },
                onNavigateToDictionary = { navController.navigate(Screen.Dictionary.createRoute()) },
                onNavigateToSentenceLibrary = { navController.navigate(Screen.SentenceLibrary.route) },
                onNavigateToSpeechToText = { navController.navigate(Screen.SpeechToText.route) },
                onNavigateToCultureInfo = { navController.navigate(Screen.CultureInfoList.route) },
                onNavigateToConversationCollections = { navController.navigate(Screen.ConversationCollections.route) },
                onNavigateToRelatedWords = { navController.navigate(Screen.RelatedWords.route) },
                onNavigateToEverydayWords = { navController.navigate(Screen.EverydayWords.route) },
                onNavigateToAntonyms = { navController.navigate(Screen.Antonyms.route) },
                onNavigateToSynonyms = { navController.navigate(Screen.Synonyms.route) },
                onNavigateToHomonyms = { navController.navigate(Screen.Homonyms.route) },
                onNavigateToMultiMeanings = { navController.navigate(Screen.MultiMeanings.route) },
                onOpenRecentRoute = { routeKey ->
                    when {
                        routeKey == "voice_shadowing" -> navController.navigate(Screen.VoiceShadowing.route)
                        routeKey == "speech_to_text" -> navController.navigate(Screen.SpeechToText.route)
                        routeKey == "sentence_library" -> navController.navigate(Screen.SentenceLibrary.route)
                        routeKey == "culture_info_list" -> navController.navigate(Screen.CultureInfoList.route)
                        routeKey == "conversation_collections" -> navController.navigate(Screen.ConversationCollections.route)
                        routeKey == "dictionary" -> navController.navigate(Screen.Dictionary.createRoute())
                        routeKey == "related_words" -> navController.navigate(Screen.RelatedWords.route)
                        routeKey.startsWith("listening_tts_conv:") -> {
                            val cid = routeKey.removePrefix("listening_tts_conv:")
                            if (cid.isNotBlank()) navController.navigate(Screen.ListeningTtsConversation.createRoute(cid))
                        }
                        routeKey.startsWith("conversation_detail:") -> {
                            val cid = routeKey.removePrefix("conversation_detail:")
                            if (cid.isNotBlank()) navController.navigate(Screen.ConversationDetail.createRoute(cid))
                        }
                        routeKey.startsWith("culture_info_detail:") -> {
                            val ch = routeKey.removePrefix("culture_info_detail:").toIntOrNull()
                            if (ch != null) navController.navigate(Screen.CultureInfoDetail.createRoute(ch))
                        }
                        routeKey.startsWith("sentence_detail:") -> {
                            val id = routeKey.removePrefix("sentence_detail:")
                            if (id.isNotBlank()) navController.navigate(Screen.SentenceDetail.createRoute(id))
                        }
                        routeKey.startsWith("pdf:") -> {
                            val parts = routeKey.removePrefix("pdf:").split(":")
                            val ch = parts.getOrNull(0)?.toIntOrNull()
                            val pg = parts.getOrNull(1)?.toIntOrNull() ?: -1
                            if (ch != null) navController.navigate(Screen.PdfViewer.createRoute(ch, pg))
                        }
                        routeKey.startsWith("listening_conv:") -> {
                            val parts = routeKey.removePrefix("listening_conv:").split(":")
                            val ch = parts.getOrNull(0)?.toIntOrNull()
                            val pg = parts.getOrNull(1)?.toIntOrNull() ?: 4
                            if (ch != null) navController.navigate(Screen.ListeningConversation.createRoute(ch, pg))
                        }
                    }
                }
            )
            }
        }

        // Korean Alphabets / Hangul Screen
        composable(Screen.KoreanAlphabets.route) {
            HangulAlphabetsScreen(
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Category selection
        composable(Screen.WordCategories.route) {
            WordCategoriesScreen(
                viewModel = viewModel,
                onSelectCategory = { categoryId ->
                    navController.navigate(Screen.WordList.createRoute(categoryId))
                },
                onNavigateToBasicMeanings = {
                    navController.navigate(Screen.BasicMeanings.route)
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Basic Meanings flow: Hub with Days, Numbers, Time, and Topic Vocabulary
        composable(Screen.BasicMeanings.route) {
            BasicMeaningsCategoriesScreen(
                viewModel = viewModel,
                onSelectBasicMeaningCategory = { categoryId ->
                    navController.navigate(Screen.BasicMeaningDetail.createRoute(categoryId))
                },
                onSelectWordCategory = { categoryId ->
                    navController.navigate(Screen.WordList.createRoute(categoryId))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Basic Meaning Detail: Selected Category with tables & examples
        composable(
            route = Screen.BasicMeaningDetail.route,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: "days"
            BasicMeaningDetailScreen(
                initialCategoryId = categoryId,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Everyday Words (दैनिक शब्दहरू)
        composable(Screen.EverydayWords.route) {
            EverydayWordsScreen(
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Antonyms (반대말)
        composable(Screen.Antonyms.route) {
            AntonymsScreen(
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Synonyms (유의어 / 동의어)
        composable(Screen.Synonyms.route) {
            SynonymsScreen(
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Extended Verbs (동사 Alphabetical)
        composable(Screen.ExtendedVerbs.route) {
            ExtendedVerbsScreen(
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Homonyms (동음이의어)
        composable(Screen.Homonyms.route) {
            HomonymsScreen(
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Multiple Meanings (다의어)
        composable(Screen.MultiMeanings.route) {
            MultiMeaningsScreen(
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Korean Counters (काउन्टर / 단위 명사)
        composable(Screen.KoreanCounters.route) {
            KoreanCountersScreen(
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Word list for that category
        composable(
            route = Screen.WordList.route,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: "fruits"
            WordListScreen(
                categoryId = categoryId,
                viewModel = viewModel,
                onNavigateToFlashcards = { catId ->
                    navController.navigate(Screen.CategoryFlashcard.createRoute(catId))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Flashcard mode for that category
        composable(
            route = Screen.CategoryFlashcard.route,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: "fruits"
            CategoryFlashcardScreen(
                categoryId = categoryId,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // 3. Grammar flow: Hub with Search & 2 big cards (Noun & Verb)
        composable(Screen.GrammarHub.route) {
            GrammarHubScreen(
                viewModel = viewModel,
                onNavigateToNounList = {
                    navController.navigate(Screen.GrammarList.createRoute("noun"))
                },
                onNavigateToParticles = {
                    navController.navigate(Screen.ParticlesGuide.route)
                },
                onNavigateToVerbList = {
                    navController.navigate(Screen.GrammarList.createRoute("verb"))
                },
                onNavigateToDailyVerbCombinations = {
                    navController.navigate(Screen.DailyVerbCombinations.route)
                },
                onNavigateToDetail = {
                    navController.navigate(Screen.GrammarDetail.route)
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Verb Combinations: 100 verb cards -> verb table -> detailed explanation
        composable(Screen.DailyVerbCombinations.route) {
            DailyVerbCombinationsListScreen(
                onVerbClick = { verbId ->
                    navController.navigate(Screen.DailyVerbCombinationsDetail.createRoute(verbId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.DailyVerbCombinationsDetail.route,
            arguments = listOf(navArgument("verbId") { type = NavType.StringType })
        ) { backStackEntry ->
            val verbId = backStackEntry.arguments?.getString("verbId") ?: ""
            DailyVerbCombinationsDetailScreen(
                verbId = verbId,
                onCombinationClick = { selectedVerbId, grammarIndex ->
                    navController.navigate(
                        Screen.DailyVerbCombinationExplain.createRoute(selectedVerbId, grammarIndex)
                    )
                },
                onBackClick = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.DailyVerbCombinationExplain.route,
            arguments = listOf(
                navArgument("verbId") { type = NavType.StringType },
                navArgument("grammarIndex") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val verbId = backStackEntry.arguments?.getString("verbId") ?: ""
            val grammarIndex = backStackEntry.arguments?.getInt("grammarIndex") ?: 0
            DailyVerbCombinationExplainScreen(
                verbId = verbId,
                grammarIndex = grammarIndex,
                onOpenSourceGrammar = { sourceItem ->
                    viewModel.openGrammarById(sourceItem.id)
                    navController.navigate(Screen.GrammarDetail.route)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 3. Grammar flow: Pattern list for Noun or Verb
        composable(
            route = Screen.GrammarList.route,
            arguments = listOf(navArgument("grammarType") { type = NavType.StringType })
        ) { backStackEntry ->
            val grammarType = backStackEntry.arguments?.getString("grammarType") ?: "noun"
            GrammarListScreen(
                grammarType = grammarType,
                viewModel = viewModel,
                onNavigateToDetail = {
                    navController.navigate(Screen.GrammarDetail.route)
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Grammar Detail screen
        composable(Screen.GrammarDetail.route) {
            GrammarDetailScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Grammar Cheat Sheet (compact Noun / Grammar 2-column table)
        composable(Screen.GrammarCheatSheet.route) {
            GrammarCheatSheetScreen(
                viewModel = viewModel,
                onNavigateToDetail = {
                    navController.navigate(Screen.GrammarDetail.route)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Offline Korean Dictionary (random word, Korean/English search, word detail sheet)
        composable(
            route = Screen.Dictionary.route,
            arguments = listOf(
                navArgument("wordId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val wordId = backStackEntry.arguments?.getInt("wordId") ?: -1
            CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
            DictionaryScreen(
                viewModel = viewModel,
                initialWordId = wordId,
                onNavigateToSearch = {
                    viewModel.clearSearchSession()
                    navController.navigate(Screen.Search.route)
                },
                onNavigateToSearchWithQuery = { term ->
                    val clean = term.trim()
                    viewModel.clearSearchSession()
                    if (clean.isNotEmpty()) {
                        viewModel.updateSearchQuery(clean)
                        viewModel.commitSearchQuery(clean)
                        viewModel.recordSearchQuery(clean)
                    }
                    navController.navigate(Screen.Search.route)
                },
                onBackClick = { navController.popBackStack() }
            )
            }
        }

        // Saved items screen (clean list with exact original location navigation)
        composable(Screen.Saved.route) {
            val savedCtx = androidx.compose.ui.platform.LocalContext.current
            SavedScreen(
                viewModel = viewModel,
                onNavigateToGrammarDetail = {
                    navController.navigate(Screen.GrammarDetail.route)
                },
                onNavigateToWordCategory = { categoryId ->
                    if (categoryId.isNotBlank()) {
                        navController.navigate(Screen.WordList.createRoute(categoryId))
                    } else {
                        navController.navigate(Screen.WordCategories.route)
                    }
                },
                onOpenUniversalSaved = { savedItem ->
                    com.example.ui.navigation.SavedItemNavigator.openSavedItem(
                        context = savedCtx,
                        navController = navController,
                        item = savedItem
                    )
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 4. Dedicated Global Deep-Research Search Screen
        composable(Screen.Search.route) {
            val context = androidx.compose.ui.platform.LocalContext.current
            CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
            SearchScreen(
                viewModel = viewModel,
                onNavigateToGrammarDetail = {
                    navController.navigate(Screen.GrammarDetail.route)
                },
                onNavigateToChapterMeanings = { chapterNumber ->
                    navController.navigate(Screen.ChapterMeanings.createRoute(chapterNumber))
                },
                onNavigateToPdfViewer = { chapterNumber ->
                    navController.navigate(Screen.PdfViewer.createRoute(chapterNumber))
                },
                onNavigateToPdfViewerPage = { chapterNumber, pageNumber ->
                    navController.navigate(Screen.PdfViewer.createRoute(chapterNumber, pageNumber ?: -1))
                },
                onNavigateToIrregularDetail = { typeId ->
                    navController.navigate(Screen.IrregularVerbDetail.createRoute(typeId))
                },
                onNavigateToBatchimDetail = { ruleId ->
                    navController.navigate(Screen.BatchimRuleDetail.createRoute(ruleId))
                },
                onNavigateToBasicMeaningDetail = { categoryId ->
                    navController.navigate(Screen.BasicMeaningDetail.createRoute(categoryId))
                },
                onNavigateToCounters = {
                    navController.navigate(Screen.KoreanCounters.route)
                },
                onNavigateToConfusingDetail = { chapterIndex ->
                    navController.navigate(Screen.ConfusingGrammarDetail.createRoute(chapterIndex))
                },
                onNavigateToTenseDetail = { chapterIndex ->
                    navController.navigate(Screen.TenseDetail.createRoute(chapterIndex))
                },
                onNavigateToQuestionsDetail = { chapterIndex ->
                    navController.navigate(Screen.QuestionsGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToParticlesDetail = { chapterIndex ->
                    navController.navigate(Screen.ParticlesGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToNegationDetail = { chapterIndex ->
                    navController.navigate(Screen.NegationGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToHonorificsDetail = { chapterIndex ->
                    navController.navigate(Screen.HonorificsGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToSpokenFillersDetail = { chapterIndex ->
                    navController.navigate(Screen.SpokenFillersGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToMimeticIdiomsDetail = { itemIndex ->
                    navController.navigate(Screen.MimeticIdiomsGuideDetail.createRoute(itemIndex))
                },
                onNavigateToIndirectSpeechDetail = { chapterIndex ->
                    navController.navigate(Screen.IndirectSpeechGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToNuanceEndingsDetail = { chapterIndex ->
                    navController.navigate(Screen.NuanceEndingsGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToAuxiliaryVerbsDetail = { chapterIndex ->
                    navController.navigate(Screen.AuxiliaryVerbsGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToAddressTermsDetail = { chapterIndex ->
                    navController.navigate(Screen.AddressTermsGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToPassiveCausativeDetail = { itemIndex ->
                    navController.navigate(Screen.PassiveCausativeDetail.createRoute(itemIndex))
                },
                onNavigateToSurvivalGuideDetail = { categoryIndex ->
                    navController.navigate(Screen.SurvivalGuideDetail.createRoute(categoryIndex))
                },
                onNavigateToTextingShorthand = { itemId ->
                    com.example.data.StudyProgressStore.putString(context, "texting_shorthand_scroll_target_id", itemId)
                    com.example.data.StudyProgressStore.putString(context, "texting_shorthand_expanded_id", itemId)
                    navController.navigate(Screen.TextingShorthand.route)
                },
                onNavigateToProverb = { itemId ->
                    com.example.data.StudyProgressStore.putString(context, "proverbs_scroll_target_id", itemId)
                    com.example.data.StudyProgressStore.putString(context, "proverbs_expanded_id", itemId)
                    navController.navigate(Screen.Proverbs.route)
                },
                onNavigateToAdverbDetail = { itemId ->
                    com.example.data.StudyProgressStore.putString(context, "adverbs_scroll_target_id", itemId)
                    com.example.data.StudyProgressStore.putString(context, "adverbs_expanded_id", itemId)
                    navController.navigate(Screen.Adverbs.route)
                },
                onNavigateToConnectorDetail = { itemId ->
                    val groupId = com.example.data.WordStudyLoader.findConnectorGroupIdForEntry(context, itemId)
                    navController.navigate(Screen.ConnectorDetail.createRoute(groupId))
                },
                onNavigateToSpeechLevelDetail = { sectionId, itemIdx ->
                    com.example.data.StudyProgressStore.putInt(context, "speech_idx_$sectionId", itemIdx)
                    navController.navigate(Screen.SpeechLevelDetail.createRoute(sectionId))
                },
                onNavigateToShortenedDetail = { categoryId, itemIdx ->
                    com.example.data.StudyProgressStore.putInt(context, "shortened_idx_$categoryId", itemIdx)
                    navController.navigate(Screen.ShortenedWordsDetail.createRoute(categoryId))
                },
                onNavigateToHanjaDetail = { rootId ->
                    navController.navigate(Screen.HanjaRootDetail.createRoute(rootId))
                },
                onNavigateToSpacingRule = { ruleIndex ->
                    com.example.data.StudyProgressStore.putInt(context, "spacing_selected_idx", ruleIndex)
                    navController.navigate(Screen.SpacingRules.route)
                },
                onNavigateToNounModifying = { patternIndex ->
                    com.example.data.StudyProgressStore.putInt(context, "nounmod_selected_idx", patternIndex)
                    navController.navigate(Screen.NounModifying.route)
                },
                onNavigateToDemonstratives = { groupIndex ->
                    com.example.data.StudyProgressStore.putInt(context, "dem_active_tab", groupIndex)
                    navController.navigate(Screen.DemonstrativesQuestions.route)
                },
                onNavigateToLoanwords = { categoryId ->
                    com.example.data.StudyProgressStore.putString(context, "loan_selected_cat", categoryId)
                    navController.navigate(Screen.Loanwords.route)
                },
                onNavigateToSentenceBuilding = { indexAll ->
                    com.example.data.StudyProgressStore.putString(context, "sb_level", "All")
                    com.example.data.StudyProgressStore.putInt(context, "sb_idx_all", indexAll)
                    navController.navigate(Screen.SentenceBuilding.route)
                },
                onNavigateToDialogueDetail = { itemId ->
                    navController.navigate(Screen.DialogueDetail.createRoute(itemId))
                },
                onNavigateToGrammarQuiz = { questionIndex ->
                    com.example.data.GrammarQuizRepository.saveLastQuestionIndex(context, questionIndex)
                    navController.navigate(Screen.GrammarQuiz.route)
                },
                onNavigateToEarTraining = { groupId ->
                    com.example.data.StudyProgressStore.putString(context, "ear_training_scroll_target_id", groupId)
                    com.example.data.StudyProgressStore.putString(context, "ear_training_expanded_id", groupId)
                    navController.navigate(Screen.EarTraining.route)
                },
                onNavigateToSafetySign = { signId ->
                    com.example.data.StudyProgressStore.putString(context, "safety_sign_scroll_target_id", signId)
                    com.example.data.StudyProgressStore.putString(context, "safety_sign_expanded_id", signId)
                    navController.navigate(Screen.SafetySigns.route)
                },
                onNavigateToRealLifeLabel = { docId ->
                    com.example.data.StudyProgressStore.putString(context, "real_life_label_scroll_target_id", docId)
                    com.example.data.StudyProgressStore.putString(context, "real_life_label_expanded_id", docId)
                    navController.navigate(Screen.RealLifeLabels.route)
                },
                onNavigateToHelpline = { helplineId ->
                    com.example.data.StudyProgressStore.putString(context, "helpline_scroll_target_id", helplineId)
                    com.example.data.StudyProgressStore.putString(context, "helpline_expanded_id", helplineId)
                    navController.navigate(Screen.Helplines.route)
                },
                onNavigateToVerbTransformer = { verbIndex, endingName ->
                    com.example.data.StudyProgressStore.putInt(context, "verb_transformer_target_idx", verbIndex)
                    com.example.data.StudyProgressStore.putString(context, "verb_transformer_target_ending", endingName)
                    navController.navigate(Screen.VerbTransformer.route)
                },
                onNavigateToPronounUsageDetail = { chapterIndex ->
                    navController.navigate(Screen.PronounUsageDetail.createRoute(chapterIndex))
                },
                onNavigateToListeningConversation = { chapterNumber, pageNumber ->
                    navController.navigate(
                        Screen.ListeningConversation.createRoute(chapterNumber, pageNumber)
                    )
                },
                onNavigateToVoiceShadowing = { passageId ->
                    com.example.data.ShadowingPassagesRepository.saveLastPassageId(context, passageId)
                    navController.navigate(Screen.VoiceShadowing.route)
                },
                onNavigateToCultureChapter = { chNum ->
                    navController.navigate(Screen.CultureInfoDetail.createRoute(chNum))
                },
                onNavigateToSentenceDetail = { sentId ->
                    navController.navigate(Screen.SentenceDetail.createRoute(sentId))
                },
                onNavigateToConversationDetail = { convId ->
                    navController.navigate(Screen.ConversationDetail.createRoute(convId))
                },
                onNavigateToVerbCombination = { verbId, grammarIndex ->
                    navController.navigate(
                        Screen.DailyVerbCombinationExplain.createRoute(verbId, grammarIndex)
                    )
                },
                onNavigateToRelatedWords = { entryNumber ->
                    com.example.data.StudyProgressStore.putInt(context, "related_words_target_number", entryNumber)
                    navController.navigate(Screen.RelatedWords.route)
                },
                onNavigateToDictionaryEntry = { wordId ->
                    navController.navigate(Screen.Dictionary.createRoute(wordId))
                },
                onOpenAppRoute = { route ->
                    navController.navigate(route)
                },
                onBackClick = { navController.popBackStack() }
            )
            }
        }

        // 5. Book Meanings Screen: 1 ~ 60 chapters
        composable(Screen.BookMeanings.route) {
            BookMeaningsScreen(
                viewModel = viewModel,
                onSelectChapter = { chapterNumber ->
                    navController.navigate(Screen.ChapterMeanings.createRoute(chapterNumber))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Chapter Meanings Screen: Tabular format
        composable(
            route = Screen.ChapterMeanings.route,
            arguments = listOf(navArgument("chapterNumber") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterNumber = backStackEntry.arguments?.getInt("chapterNumber") ?: 1
            ChapterMeaningsScreen(
                chapterNumber = chapterNumber,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 6. Books PDF List Screen: Download All & per-chapter PDF management
        composable(Screen.BooksPdfList.route) {
            BooksPdfListScreen(
                viewModel = viewModel,
                onOpenPdf = { chapterNumber ->
                    navController.navigate(Screen.PdfViewer.createRoute(chapterNumber))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Native In-App PDF Viewer Screen
        composable(
            route = Screen.PdfViewer.route,
            arguments = listOf(
                navArgument("chapterNumber") { type = NavType.IntType },
                navArgument("page") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val chapterNumber = backStackEntry.arguments?.getInt("chapterNumber") ?: 1
            val targetPage = backStackEntry.arguments?.getInt("page") ?: -1
            PdfViewerScreen(
                chapterNumber = chapterNumber,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
                initialTargetPageOneBased = targetPage
            )
        }

        // Listening Practice Screen (60 lessons x Conversation 1 & 2 + Real-Life TTS Conversations)
        composable(Screen.ListeningPractice.route) {
            ListeningPracticeScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
                onOpenConversation = { chapterNumber, pageNumber ->
                    navController.navigate(
                        Screen.ListeningConversation.createRoute(chapterNumber, pageNumber)
                    )
                },
                onOpenPdfPage = { chapterNumber, pageNumber ->
                    navController.navigate(
                        Screen.PdfViewer.createRoute(chapterNumber, pageNumber)
                    )
                },
                onOpenTtsConversation = { convId ->
                    navController.navigate(
                        Screen.ListeningTtsConversation.createRoute(convId)
                    )
                }
            )
        }

        // Dedicated full-screen Listening Conversation & Audio Player page
        composable(
            route = Screen.ListeningConversation.route,
            arguments = listOf(
                navArgument("chapterNumber") { type = NavType.IntType },
                navArgument("pageNumber") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val chapterNumber = backStackEntry.arguments?.getInt("chapterNumber") ?: 1
            val pageNumber = backStackEntry.arguments?.getInt("pageNumber") ?: 4
            ListeningConversationScreen(
                chapterNumber = chapterNumber,
                initialPageNumber = pageNumber,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
                onOpenPdfPage = { ch, page ->
                    navController.navigate(Screen.PdfViewer.createRoute(ch, page))
                }
            )
        }

        // Real-Life Conversation Player powered by inbuilt Korean TTS
        composable(
            route = Screen.ListeningTtsConversation.route,
            arguments = listOf(navArgument("convId") { type = NavType.StringType })
        ) { backStackEntry ->
            val convId = backStackEntry.arguments?.getString("convId").orEmpty()
            ListeningTtsConversationScreen(
                convId = convId,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // 7. Korean Phrases Hub: 14 Real-Life Situations + 57 Classic Topics
        composable(Screen.PhrasesCategories.route) {
            PhrasesCategoriesScreen(
                viewModel = viewModel,
                onSelectCategory = { filename ->
                    navController.navigate(Screen.PhrasesDetail.createRoute(filename))
                },
                onSelectSurvivalCategory = { categoryIndex ->
                    navController.navigate(Screen.SurvivalGuideDetail.createRoute(categoryIndex))
                },
                onStartAllFlashcards = {
                    navController.navigate(Screen.PhrasesFlashcard.createRoute("all"))
                },
                onStartSurvivalFlashcards = {
                    navController.navigate(Screen.PhrasesFlashcard.createRoute("survival_all"))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Phrases Detail: Sentences view
        composable(
            route = Screen.PhrasesDetail.route,
            arguments = listOf(navArgument("filename") { type = NavType.StringType })
        ) { backStackEntry ->
            val filename = backStackEntry.arguments?.getString("filename") ?: ""
            PhrasesDetailScreen(
                filename = filename,
                viewModel = viewModel,
                onNavigateToFlashcard = { catFilename ->
                    navController.navigate(Screen.PhrasesFlashcard.createRoute(catFilename))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Phrases Flashcard Screen: All or category-specific with language flip
        composable(
            route = Screen.PhrasesFlashcard.route,
            arguments = listOf(navArgument("filename") { type = NavType.StringType })
        ) { backStackEntry ->
            val filename = backStackEntry.arguments?.getString("filename") ?: "all"
            PhrasesFlashcardScreen(
                filename = filename,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // 8. Irregular Verbs and Phrases Flow: Unified Hub
        composable(Screen.IrregularVerbsAndPhrases.route) {
            IrregularVerbsAndPhrasesScreen(
                viewModel = viewModel,
                onSelectIrregularCategory = { typeId ->
                    navController.navigate(Screen.IrregularVerbDetail.createRoute(typeId))
                },
                onSelectPhraseCategory = { filename ->
                    navController.navigate(Screen.PhrasesDetail.createRoute(filename))
                },
                onStartAllPhrasesFlashcards = {
                    navController.navigate(Screen.PhrasesFlashcard.createRoute("all"))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Irregular Verbs Flow: Overview & 7 Categories
        composable(Screen.IrregularVerbs.route) {
            IrregularVerbsScreen(
                onSelectCategory = { typeId ->
                    navController.navigate(Screen.IrregularVerbDetail.createRoute(typeId))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Irregular Verb Detail: Specific rule & conjugated verbs
        composable(
            route = Screen.IrregularVerbDetail.route,
            arguments = listOf(navArgument("typeId") { type = NavType.StringType })
        ) { backStackEntry ->
            val typeId = backStackEntry.arguments?.getString("typeId") ?: "eu"
            IrregularVerbDetailScreen(
                typeId = typeId,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 9. Batchim Rules Flow: Pronunciation Rules Hub
        composable(Screen.BatchimRules.route) {
            BatchimRulesScreen(
                onSelectRule = { ruleId ->
                    navController.navigate(Screen.BatchimRuleDetail.createRoute(ruleId))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Batchim Rule Detail: Specific pronunciation rule with explanations & examples
        composable(
            route = Screen.BatchimRuleDetail.route,
            arguments = listOf(navArgument("ruleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val ruleId = backStackEntry.arguments?.getString("ruleId") ?: "rule_1"
            BatchimRuleDetailScreen(
                ruleId = ruleId,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Tense Section: Chapters Overview & Reader
        composable(Screen.Tense.route) {
            TenseChaptersScreen(
                viewModel = viewModel,
                onSelectChapter = { chapterIndex ->
                    navController.navigate(Screen.TenseDetail.createRoute(chapterIndex))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.TenseDetail.route,
            arguments = listOf(navArgument("chapterIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterIndex = backStackEntry.arguments?.getInt("chapterIndex") ?: 0
            TenseDetailScreen(
                initialChapterIndex = chapterIndex,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // How to Ask Questions Section: Overview & Reader
        composable(Screen.QuestionsGuide.route) {
            QuestionsChaptersScreen(
                viewModel = viewModel,
                onSelectChapter = { chapterIndex ->
                    navController.navigate(Screen.QuestionsGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.QuestionsGuideDetail.route,
            arguments = listOf(navArgument("chapterIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterIndex = backStackEntry.arguments?.getInt("chapterIndex") ?: 0
            QuestionsDetailScreen(
                initialChapterIndex = chapterIndex,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Particles Guide (inside Grammar Hub after Noun)
        composable(Screen.ParticlesGuide.route) {
            ParticlesChaptersScreen(
                viewModel = viewModel,
                onSelectChapter = { chapterIndex ->
                    navController.navigate(Screen.ParticlesGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ParticlesGuideDetail.route,
            arguments = listOf(navArgument("chapterIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterIndex = backStackEntry.arguments?.getInt("chapterIndex") ?: 0
            ParticlesDetailScreen(
                initialChapterIndex = chapterIndex,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Confusing Grammar Markdown Guide (34 parts + 3 closing sections)
        composable(Screen.ConfusingGrammar.route) {
            ConfusingGrammarScreen(
                onOpenChapter = { chapterIndex ->
                    navController.navigate(Screen.ConfusingGrammarDetail.createRoute(chapterIndex))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ConfusingGrammarDetail.route,
            arguments = listOf(navArgument("chapterIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterIndex = backStackEntry.arguments?.getInt("chapterIndex") ?: 0
            ConfusingGrammarDetailScreen(
                initialChapterIndex = chapterIndex,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Negation & Polite Refusals Markdown Guide (20 parts)
        composable(Screen.NegationGuide.route) {
            NegationChaptersScreen(
                viewModel = viewModel,
                onSelectChapter = { chapterIndex ->
                    navController.navigate(Screen.NegationGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.NegationGuideDetail.route,
            arguments = listOf(navArgument("chapterIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterIndex = backStackEntry.arguments?.getInt("chapterIndex") ?: 0
            NegationDetailScreen(
                initialChapterIndex = chapterIndex,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Korean Special Honorific Vocabulary Guide (40 entries)
        composable(Screen.HonorificsGuide.route) {
            HonorificsChaptersScreen(
                viewModel = viewModel,
                onSelectChapter = { chapterIndex ->
                    navController.navigate(Screen.HonorificsGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.HonorificsGuideDetail.route,
            arguments = listOf(navArgument("chapterIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterIndex = backStackEntry.arguments?.getInt("chapterIndex") ?: 0
            HonorificsDetailScreen(
                initialChapterIndex = chapterIndex,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Korean Spoken Expressions (Fillers, Reactions, Softeners, Endings) — browsable list + detail page
        composable(Screen.SpokenFillersGuide.route) {
            SpokenFillersListScreen(
                viewModel = viewModel,
                onSelectItem = { itemIndex ->
                    navController.navigate(Screen.SpokenFillersGuideDetail.createRoute(itemIndex))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.SpokenFillersGuideDetail.route,
            arguments = listOf(navArgument("chapterIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val itemIndex = backStackEntry.arguments?.getInt("chapterIndex") ?: 0
            SpokenFillerDetailScreen(
                initialItemIndex = itemIndex,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Combined Expressions Hub — Mimetic, Body Idioms, Proverbs & 4-Char Idioms
        composable(Screen.MimeticIdiomsGuide.route) {
            ExpressionsHubScreen(
                viewModel = viewModel,
                initialTab = ExpressionHubTab.MIMETIC,
                onSelectMimeticItem = { itemIndex ->
                    navController.navigate(Screen.MimeticIdiomsGuideDetail.createRoute(itemIndex))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.MimeticIdiomsGuideDetail.route,
            arguments = listOf(navArgument("chapterIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val itemIndex = backStackEntry.arguments?.getInt("chapterIndex") ?: 0
            MimeticIdiomDetailScreen(
                initialItemIndex = itemIndex,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Indirect / Reported Speech (32 parts)
        composable(Screen.IndirectSpeechGuide.route) {
            IndirectSpeechChaptersScreen(
                viewModel = viewModel,
                onSelectChapter = { chapterIndex ->
                    navController.navigate(Screen.IndirectSpeechGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.IndirectSpeechGuideDetail.route,
            arguments = listOf(navArgument("chapterIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterIndex = backStackEntry.arguments?.getInt("chapterIndex") ?: 0
            IndirectSpeechDetailScreen(
                initialChapterIndex = chapterIndex,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Nuance & Emotion Sentence Endings (11 parts)
        composable(Screen.NuanceEndingsGuide.route) {
            NuanceEndingsChaptersScreen(
                viewModel = viewModel,
                onSelectChapter = { chapterIndex ->
                    navController.navigate(Screen.NuanceEndingsGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.NuanceEndingsGuideDetail.route,
            arguments = listOf(navArgument("chapterIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterIndex = backStackEntry.arguments?.getInt("chapterIndex") ?: 0
            NuanceEndingsDetailScreen(
                initialChapterIndex = chapterIndex,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Auxiliary Verbs (보조 용언) — 20 parts
        composable(Screen.AuxiliaryVerbsGuide.route) {
            AuxiliaryVerbsChaptersScreen(
                viewModel = viewModel,
                onSelectChapter = { chapterIndex ->
                    navController.navigate(Screen.AuxiliaryVerbsGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AuxiliaryVerbsGuideDetail.route,
            arguments = listOf(navArgument("chapterIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterIndex = backStackEntry.arguments?.getInt("chapterIndex") ?: 0
            AuxiliaryVerbsDetailScreen(
                initialChapterIndex = chapterIndex,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Address Terms & Workplace Hierarchy (17 parts)
        composable(Screen.AddressTermsGuide.route) {
            AddressTermsChaptersScreen(
                viewModel = viewModel,
                onSelectChapter = { chapterIndex ->
                    navController.navigate(Screen.AddressTermsGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AddressTermsGuideDetail.route,
            arguments = listOf(navArgument("chapterIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterIndex = backStackEntry.arguments?.getInt("chapterIndex") ?: 0
            AddressTermsDetailScreen(
                initialChapterIndex = chapterIndex,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Passive & Causative Verbs — browsable list + detail page (68 entries)
        composable(Screen.PassiveCausativeList.route) {
            PassiveCausativeListScreen(
                viewModel = viewModel,
                onSelectItem = { itemIndex ->
                    navController.navigate(Screen.PassiveCausativeDetail.createRoute(itemIndex))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.PassiveCausativeDetail.route,
            arguments = listOf(navArgument("itemIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val itemIndex = backStackEntry.arguments?.getInt("itemIndex") ?: 0
            PassiveCausativeDetailScreen(
                initialItemIndex = itemIndex,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Redirect legacy Survival Guides list route to unified Korean Phrases hub
        composable(Screen.SurvivalGuidesList.route) {
            PhrasesCategoriesScreen(
                viewModel = viewModel,
                onSelectCategory = { filename ->
                    navController.navigate(Screen.PhrasesDetail.createRoute(filename))
                },
                onSelectSurvivalCategory = { categoryIndex ->
                    navController.navigate(Screen.SurvivalGuideDetail.createRoute(categoryIndex))
                },
                onStartAllFlashcards = {
                    navController.navigate(Screen.PhrasesFlashcard.createRoute("all"))
                },
                onStartSurvivalFlashcards = {
                    navController.navigate(Screen.PhrasesFlashcard.createRoute("survival_all"))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.SurvivalGuideDetail.route,
            arguments = listOf(navArgument("categoryIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val categoryIndex = backStackEntry.arguments?.getInt("categoryIndex") ?: 0
            SurvivalGuideDetailScreen(
                initialCategoryIndex = categoryIndex,
                viewModel = viewModel,
                onOpenFlashcard = { catIdx ->
                    navController.navigate(Screen.PhrasesFlashcard.createRoute("survival_$catIdx"))
                },
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Adverbs (inline accordion)
        composable(Screen.Adverbs.route) {
            AdverbsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Sentence Connectors (grouped by meaning -> separate detail page)
        composable(Screen.Connectors.route) {
            ConnectorsScreen(
                onOpenGroup = { groupId ->
                    navController.navigate(Screen.ConnectorDetail.createRoute(groupId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ConnectorDetail.route,
            arguments = listOf(navArgument("groupId") { type = NavType.StringType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getString("groupId") ?: ""
            ConnectorDetailScreen(
                groupId = groupId,
                viewModel = viewModel,
                onNavigateToSearch = { viewModel.clearSearchSession(); navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Korean Texting Shorthand (inline accordion)
        composable(Screen.TextingShorthand.route) {
            TextingShorthandScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Combined Expressions Hub — Mimetic, Body Idioms, Proverbs & 4-Char Idioms
        composable(Screen.Proverbs.route) {
            ExpressionsHubScreen(
                viewModel = viewModel,
                initialTab = ExpressionHubTab.ALL,
                onSelectMimeticItem = { itemIndex ->
                    navController.navigate(Screen.MimeticIdiomsGuideDetail.createRoute(itemIndex))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Books Library (49 downloadable books with page-1 covers & offline PDF viewer)
        composable(Screen.LibraryBooks.route) {
            LibraryBooksScreen(
                onOpenBookPdf = { bookId ->
                    navController.navigate(Screen.LibraryPdfViewer.createRoute(bookId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.LibraryPdfViewer.route,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
            LibraryPdfViewerScreen(
                bookId = bookId,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Others Section Screens
        composable(Screen.SpacingRules.route) {
            SpacingRulesScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.NounModifying.route) {
            NounModifyingScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.DemonstrativesQuestions.route) {
            DemonstrativesQuestionsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.Loanwords.route) {
            LoanwordsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.PracticeTime.route) {
            PracticeTimeScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.PracticePrice.route) {
            PracticePriceScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.EarTraining.route) {
            EarTrainingScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.SentenceBuilding.route) {
            SentenceBuildingScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.DialoguesPassages.route) {
            DialoguesPassagesListScreen(
                onOpenItem = { itemId ->
                    navController.navigate(Screen.DialogueDetail.createRoute(itemId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.DialogueDetail.route,
            arguments = listOf(navArgument("itemId") { type = NavType.StringType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
            DialogueDetailScreen(
                itemId = itemId,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.GrammarQuiz.route) {
            GrammarQuizScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.SpeechLevels.route) {
            SpeechLevelsScreen(
                onOpenSection = { sectionId ->
                    navController.navigate(Screen.SpeechLevelDetail.createRoute(sectionId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.SpeechLevelDetail.route,
            arguments = listOf(navArgument("sectionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val sectionId = backStackEntry.arguments?.getString("sectionId") ?: ""
            SpeechLevelDetailScreen(
                sectionId = sectionId,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.ShortenedWords.route) {
            ShortenedWordsScreen(
                onOpenCategory = { categoryId ->
                    navController.navigate(Screen.ShortenedWordsDetail.createRoute(categoryId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ShortenedWordsDetail.route,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
            ShortenedWordsDetailScreen(
                categoryId = categoryId,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.HanjaRoots.route) {
            HanjaRootsScreen(
                onOpenRoot = { rootId ->
                    navController.navigate(Screen.HanjaRootDetail.createRoute(rootId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.HanjaRootDetail.route,
            arguments = listOf(navArgument("rootId") { type = NavType.StringType })
        ) { backStackEntry ->
            val rootId = backStackEntry.arguments?.getString("rootId") ?: ""
            HanjaRootDetailScreen(
                rootId = rootId,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Voice Shadowing Check (2,600+ passages, TTS & mic compare)
        composable(Screen.VoiceShadowing.route) {
            VoiceShadowingScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.SentenceLibrary.route) {
            SentenceLibraryScreen(
                onBackClick = { navController.popBackStack() },
                onOpenSentence = { sentenceId ->
                    navController.navigate(Screen.SentenceDetail.createRoute(sentenceId))
                }
            )
        }

        composable(
            route = Screen.SentenceDetail.route,
            arguments = listOf(navArgument("sentenceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val sentenceId = backStackEntry.arguments?.getString("sentenceId").orEmpty()
            SentenceDetailScreen(
                sentenceId = sentenceId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.ConversationCollections.route) {
            ConversationCollectionsScreen(
                onBackClick = { navController.popBackStack() },
                onOpenConversation = { convId ->
                    navController.navigate(Screen.ConversationDetail.createRoute(convId))
                }
            )
        }

        composable(
            route = Screen.ConversationDetail.route,
            arguments = listOf(navArgument("convId") { type = NavType.StringType })
        ) { backStackEntry ->
            val convId = backStackEntry.arguments?.getString("convId").orEmpty()
            ConversationDetailScreen(
                convId = convId,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.RelatedWords.route) {
            val initialNumber = remember {
                val target = com.example.data.StudyProgressStore.getInt(context, "related_words_target_number", -1)
                if (target > 0) {
                    com.example.data.StudyProgressStore.putInt(context, "related_words_target_number", -1)
                }
                target
            }
            RelatedWordsScreen(
                initialEntryNumber = initialNumber,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.SpeechToText.route) {
            KoreanSpeechToTextScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.CultureInfoList.route) {
            CultureInfoListScreen(
                onBackClick = { navController.popBackStack() },
                onSelectChapter = { chapterNumber ->
                    navController.navigate(Screen.CultureInfoDetail.createRoute(chapterNumber))
                }
            )
        }

        composable(
            route = Screen.CultureInfoDetail.route,
            arguments = listOf(navArgument("chapterNumber") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterNumber = backStackEntry.arguments?.getInt("chapterNumber") ?: 1
            CultureInfoDetailScreen(
                chapterNumber = chapterNumber,
                onBackClick = { navController.popBackStack() },
                onOpenPdfPage = { ch ->
                    navController.navigate(Screen.PdfViewer.createRoute(ch, 8))
                },
                onOpenGrammarDetail = { grammarId ->
                    viewModel.openGrammarById(grammarId)
                    navController.navigate(Screen.GrammarDetail.route)
                }
            )
        }

        // Safety Signs & Symbols (268 ISO/KOSHA/Traffic/Public/Care symbols)
        composable(Screen.SafetySigns.route) {
            SafetySignsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Real-Life Korean Labels & Slips (medicine, pay stubs, bills, bank, parcel)
        composable(Screen.RealLifeLabels.route) {
            RealLifeLabelsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Korean Helplines & Emergency Scripts (offline numbers & spoken scripts)
        composable(Screen.Helplines.route) {
            HelplinesScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Offline aesthetic Korean word wallpapers studio
        composable(Screen.Wallpapers.route) {
            WallpapersScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // Single-page App Logo (18 launcher icons) & Splash Screen customizer
        composable(Screen.LogoAndSplash.route) {
            LogoAndSplashScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // Nepali 25-chapter guide on why Korean drops pronouns & subjects
        composable(Screen.PronounUsage.route) {
            PronounUsageScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.PronounUsageDetail.route,
            arguments = listOf(navArgument("chapterIndex") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterIndex = backStackEntry.arguments?.getInt("chapterIndex") ?: 0
            PronounUsageScreen(
                initialChapterIndex = chapterIndex,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Interactive Verb Transformer & Conjugation Drills
        composable(Screen.VerbTransformer.route) {
            VerbTransformerScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        // Daily 20-Item Homework Study & Memory Test
        composable(Screen.Homework.route) {
            HomeworkScreen(
                onBackClick = { navController.popBackStack() },
                onOpenGrammarDetail = { grammarId ->
                    viewModel.openGrammarById(grammarId)
                    navController.navigate(Screen.GrammarDetail.route)
                }
            )
        }
    }
        }

    val activeUpdateState = updateDialogState
    if (!isSplash && activeUpdateState != null) {
        AppUpdateDialog(
            state = activeUpdateState,
            onDownloadClick = {
                val info = when (activeUpdateState) {
                    is AppUpdateDialogState.Available -> activeUpdateState.info
                    is AppUpdateDialogState.DownloadFailed -> activeUpdateState.info
                    else -> return@AppUpdateDialog
                }
                updateDialogState = AppUpdateDialogState.Downloading(
                    info = info,
                    progress = 0f,
                    downloadedBytes = 0L,
                    totalBytes = -1L
                )
                updateScope.launch {
                    val result = AppUpdateChecker.downloadApk(
                        context = context,
                        info = info,
                        onProgress = { downloaded, total ->
                            val pct = if (total > 0L) downloaded.toFloat() / total.toFloat() else null
                            updateScope.launch(Dispatchers.Main.immediate) {
                                if (updateDialogState is AppUpdateDialogState.Downloading) {
                                    updateDialogState = AppUpdateDialogState.Downloading(
                                        info = info,
                                        progress = pct,
                                        downloadedBytes = downloaded,
                                        totalBytes = total
                                    )
                                }
                            }
                        }
                    )
                    result.onSuccess { apkFile ->
                        if (AppUpdateChecker.canRequestPackageInstalls(context)) {
                            val launched = AppUpdateChecker.launchApkInstaller(context, apkFile)
                            updateDialogState = if (launched) {
                                null
                            } else {
                                AppUpdateDialogState.ReadyToInstall(info, apkFile, needsInstallPermission = false)
                            }
                        } else {
                            updateDialogState = AppUpdateDialogState.ReadyToInstall(
                                info = info,
                                apkFile = apkFile,
                                needsInstallPermission = true
                            )
                        }
                    }.onFailure {
                        updateDialogState = AppUpdateDialogState.DownloadFailed(
                            info = info,
                            reason = "Could not download the update right now. Check your connection and try again."
                        )
                    }
                }
            },
            onInstallClick = {
                if (activeUpdateState is AppUpdateDialogState.ReadyToInstall) {
                    if (activeUpdateState.needsInstallPermission &&
                        !AppUpdateChecker.canRequestPackageInstalls(context)
                    ) {
                        AppUpdateChecker.openInstallUnknownAppsSettings(context)
                    } else {
                        val launched = AppUpdateChecker.launchApkInstaller(context, activeUpdateState.apkFile)
                        if (launched) {
                            updateDialogState = null
                        }
                    }
                }
            },
            onLaterClick = {
                updateDialogState = null
            }
        )
    }

    if (!isSplash && pendingLessonLaunch != null) {
        DailyLessonDetailDialog(
            detail = dailyLessonDetail,
            isLoading = dailyLessonLoading,
            onDismiss = onDismissDailyLesson,
            onOpenGrammarDetail = { grammarId ->
                onDismissDailyLesson()
                viewModel.openGrammarById(grammarId)
                navController.navigate(Screen.GrammarDetail.route)
            }
        )
    }
    }
}
