package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.GrammarViewModel
import com.example.ui.navigation.Screen
import com.example.ui.screens.AdverbsScreen
import com.example.ui.screens.AntonymsScreen
import com.example.ui.screens.BasicMeaningDetailScreen
import com.example.ui.screens.BasicMeaningsCategoriesScreen
import com.example.ui.screens.BasicMeaningsScreen
import com.example.ui.screens.BatchimRuleDetailScreen
import com.example.ui.screens.BatchimRulesScreen
import com.example.ui.screens.BookMeaningsScreen
import com.example.ui.screens.BooksPdfListScreen
import com.example.ui.screens.CategoryFlashcardScreen
import com.example.ui.screens.ChapterMeaningsScreen
import com.example.ui.screens.CollocationDetailScreen
import com.example.ui.screens.CollocationsScreen
import com.example.ui.screens.ConfusingGrammarDetailScreen
import com.example.ui.screens.ConfusingGrammarScreen
import com.example.ui.screens.ConnectorsScreen
import com.example.ui.screens.DemonstrativesQuestionsScreen
import com.example.ui.screens.DialogueDetailScreen
import com.example.ui.screens.DialoguesPassagesListScreen
import com.example.ui.screens.EverydayWordsScreen
import com.example.ui.screens.ExtendedVerbsScreen
import com.example.ui.screens.GrammarDetailScreen
import com.example.ui.screens.GrammarHubScreen
import com.example.ui.screens.GrammarListScreen
import com.example.ui.screens.GrammarQuizScreen
import com.example.ui.screens.HangulAlphabetsScreen
import com.example.ui.screens.HanjaRootDetailScreen
import com.example.ui.screens.HanjaRootsScreen
import com.example.ui.screens.HomonymsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IrregularVerbDetailScreen
import com.example.ui.screens.IrregularVerbsAndPhrasesScreen
import com.example.ui.screens.IrregularVerbsScreen
import com.example.ui.screens.KoreanCountersScreen
import com.example.ui.screens.LibraryBooksScreen
import com.example.ui.screens.LibraryPdfViewerScreen
import com.example.ui.screens.LoanwordsScreen
import com.example.ui.screens.MultiMeaningsScreen
import com.example.ui.screens.NounModifyingScreen
import com.example.ui.screens.PdfViewerScreen
import com.example.ui.screens.PhrasesCategoriesScreen
import com.example.ui.screens.PhrasesDetailScreen
import com.example.ui.screens.PhrasesFlashcardScreen
import com.example.ui.screens.PracticePriceScreen
import com.example.ui.screens.PracticeTimeScreen
import com.example.ui.screens.QuestionsChaptersScreen
import com.example.ui.screens.QuestionsDetailScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SentenceBuildingScreen
import com.example.ui.screens.ShortenedWordsDetailScreen
import com.example.ui.screens.ShortenedWordsScreen
import com.example.ui.screens.SpacingRulesScreen
import com.example.ui.screens.SpeechLevelDetailScreen
import com.example.ui.screens.SpeechLevelsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SynonymsScreen
import com.example.ui.screens.TenseChaptersScreen
import com.example.ui.screens.TenseDetailScreen
import com.example.ui.screens.WordCategoriesScreen
import com.example.ui.screens.WordListScreen
import com.example.ui.screens.WordStudyDetailScreen
import com.example.ui.theme.KoreanGrammarTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GrammarViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
            KoreanGrammarTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    KoreanGrammarApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun KoreanGrammarApp(viewModel: GrammarViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = Modifier.fillMaxSize(),
        enterTransition = { fadeIn(animationSpec = tween(180)) },
        exitTransition = { fadeOut(animationSpec = tween(180)) },
        popEnterTransition = { fadeIn(animationSpec = tween(180)) },
        popExitTransition = { fadeOut(animationSpec = tween(180)) }
    ) {
        // 0. Splash Screen
        composable(Screen.Splash.route) {
            SplashScreen(
                onFinishSplash = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // 1. Home Screen
        composable(Screen.Home.route) {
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
                onNavigateToPhrases = { navController.navigate(Screen.PhrasesCategories.route) },
                onNavigateToIrregularVerbs = { navController.navigate(Screen.IrregularVerbs.route) },
                onNavigateToIrregularVerbsAndPhrases = { navController.navigate(Screen.IrregularVerbsAndPhrases.route) },
                onNavigateToSaved = { navController.navigate(Screen.Saved.route) },
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onNavigateToVerbs = { navController.navigate(Screen.ExtendedVerbs.route) },
                onNavigateToTense = { navController.navigate(Screen.Tense.route) },
                onNavigateToQuestions = { navController.navigate(Screen.QuestionsGuide.route) },
                onNavigateToConfusingGrammar = { navController.navigate(Screen.ConfusingGrammar.route) },
                onNavigateToAdverbs = { navController.navigate(Screen.Adverbs.route) },
                onNavigateToConnectors = { navController.navigate(Screen.Connectors.route) },
                onNavigateToLibraryBooks = { navController.navigate(Screen.LibraryBooks.route) },
                onNavigateToSpacingRules = { navController.navigate(Screen.SpacingRules.route) },
                onNavigateToNounModifying = { navController.navigate(Screen.NounModifying.route) },
                onNavigateToDemonstrativesQuestions = { navController.navigate(Screen.DemonstrativesQuestions.route) },
                onNavigateToLoanwords = { navController.navigate(Screen.Loanwords.route) },
                onNavigateToPracticeTime = { navController.navigate(Screen.PracticeTime.route) },
                onNavigateToPracticePrice = { navController.navigate(Screen.PracticePrice.route) },
                onNavigateToSentenceBuilding = { navController.navigate(Screen.SentenceBuilding.route) },
                onNavigateToDialoguesPassages = { navController.navigate(Screen.DialoguesPassages.route) },
                onNavigateToGrammarQuiz = { navController.navigate(Screen.GrammarQuiz.route) },
                onNavigateToSpeechLevels = { navController.navigate(Screen.SpeechLevels.route) },
                onNavigateToShortenedWords = { navController.navigate(Screen.ShortenedWords.route) },
                onNavigateToHanjaRoots = { navController.navigate(Screen.HanjaRoots.route) },
                onNavigateToCollocations = { navController.navigate(Screen.Collocations.route) }
            )
        }

        // Korean Alphabets / Hangul Screen
        composable(Screen.KoreanAlphabets.route) {
            HangulAlphabetsScreen(
                viewModel = viewModel,
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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
                onNavigateToCounters = {
                    navController.navigate(Screen.KoreanCounters.route)
                },
                onNavigateToEverydayWords = {
                    navController.navigate(Screen.EverydayWords.route)
                },
                onNavigateToAntonyms = {
                    navController.navigate(Screen.Antonyms.route)
                },
                onNavigateToSynonyms = {
                    navController.navigate(Screen.Synonyms.route)
                },
                onNavigateToVerbs = {
                    navController.navigate(Screen.ExtendedVerbs.route)
                },
                onNavigateToHomonyms = {
                    navController.navigate(Screen.Homonyms.route)
                },
                onNavigateToMultiMeanings = {
                    navController.navigate(Screen.MultiMeanings.route)
                },
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Basic Meanings flow: Hub with Batchim, Days, Numbers, Time, and All Word Subcategories
        composable(Screen.BasicMeanings.route) {
            BasicMeaningsCategoriesScreen(
                viewModel = viewModel,
                onNavigateToBatchim = {
                    navController.navigate(Screen.BatchimRules.route)
                },
                onSelectBasicMeaningCategory = { categoryId ->
                    navController.navigate(Screen.BasicMeaningDetail.createRoute(categoryId))
                },
                onSelectWordCategory = { categoryId ->
                    navController.navigate(Screen.WordList.createRoute(categoryId))
                },
                onNavigateToCounters = {
                    navController.navigate(Screen.KoreanCounters.route)
                },
                onNavigateToEverydayWords = {
                    navController.navigate(Screen.EverydayWords.route)
                },
                onNavigateToAntonyms = {
                    navController.navigate(Screen.Antonyms.route)
                },
                onNavigateToSynonyms = {
                    navController.navigate(Screen.Synonyms.route)
                },
                onNavigateToVerbs = {
                    navController.navigate(Screen.ExtendedVerbs.route)
                },
                onNavigateToHomonyms = {
                    navController.navigate(Screen.Homonyms.route)
                },
                onNavigateToMultiMeanings = {
                    navController.navigate(Screen.MultiMeanings.route)
                },
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Everyday Words (दैनिक शब्दहरू)
        composable(Screen.EverydayWords.route) {
            EverydayWordsScreen(
                viewModel = viewModel,
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Antonyms (반대말)
        composable(Screen.Antonyms.route) {
            AntonymsScreen(
                viewModel = viewModel,
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Synonyms (유의어 / 동의어)
        composable(Screen.Synonyms.route) {
            SynonymsScreen(
                viewModel = viewModel,
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Extended Verbs (동사 Alphabetical)
        composable(Screen.ExtendedVerbs.route) {
            ExtendedVerbsScreen(
                viewModel = viewModel,
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Homonyms (동음이의어)
        composable(Screen.Homonyms.route) {
            HomonymsScreen(
                viewModel = viewModel,
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Multiple Meanings (다의어)
        composable(Screen.MultiMeanings.route) {
            MultiMeaningsScreen(
                viewModel = viewModel,
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 2. Words flow: Korean Counters (काउन्टर / 단위 명사)
        composable(Screen.KoreanCounters.route) {
            KoreanCountersScreen(
                viewModel = viewModel,
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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
                onNavigateToVerbList = {
                    navController.navigate(Screen.GrammarList.createRoute("verb"))
                },
                onNavigateToDetail = {
                    navController.navigate(Screen.GrammarDetail.route)
                },
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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

        // Saved items screen
        composable(Screen.Saved.route) {
            SavedScreen(
                viewModel = viewModel,
                onNavigateToGrammarDetail = {
                    navController.navigate(Screen.GrammarDetail.route)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 4. Dedicated Global Deep-Research Search Screen
        composable(Screen.Search.route) {
            val context = androidx.compose.ui.platform.LocalContext.current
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
                onNavigateToConfusingDetail = { comparisonId ->
                    navController.navigate(Screen.ConfusingGrammarDetail.createRoute(comparisonId))
                },
                onNavigateToTenseDetail = { chapterIndex ->
                    navController.navigate(Screen.TenseDetail.createRoute(chapterIndex))
                },
                onNavigateToQuestionsDetail = { chapterIndex ->
                    navController.navigate(Screen.QuestionsGuideDetail.createRoute(chapterIndex))
                },
                onNavigateToAdverbDetail = { itemId ->
                    navController.navigate(Screen.AdverbDetail.createRoute(itemId))
                },
                onNavigateToConnectorDetail = { itemId ->
                    navController.navigate(Screen.ConnectorDetail.createRoute(itemId))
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
                onNavigateToCollocationDetail = { groupId, itemIdx ->
                    com.example.data.StudyProgressStore.putInt(context, "colloc_idx_$groupId", itemIdx)
                    navController.navigate(Screen.CollocationDetail.createRoute(groupId))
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
                onBackClick = { navController.popBackStack() }
            )
        }

        // 5. Book Meanings Screen: 1 ~ 60 chapters
        composable(Screen.BookMeanings.route) {
            BookMeaningsScreen(
                viewModel = viewModel,
                onSelectChapter = { chapterNumber ->
                    navController.navigate(Screen.ChapterMeanings.createRoute(chapterNumber))
                },
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Native In-App PDF Viewer Screen
        composable(
            route = Screen.PdfViewer.route,
            arguments = listOf(navArgument("chapterNumber") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterNumber = backStackEntry.arguments?.getInt("chapterNumber") ?: 1
            PdfViewerScreen(
                chapterNumber = chapterNumber,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // 7. Phrases Flow: 57 Categories
        composable(Screen.PhrasesCategories.route) {
            PhrasesCategoriesScreen(
                viewModel = viewModel,
                onSelectCategory = { filename ->
                    navController.navigate(Screen.PhrasesDetail.createRoute(filename))
                },
                onStartAllFlashcards = {
                    navController.navigate(Screen.PhrasesFlashcard.createRoute("all"))
                },
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Irregular Verbs Flow: Overview & 7 Categories
        composable(Screen.IrregularVerbs.route) {
            IrregularVerbsScreen(
                onSelectCategory = { typeId ->
                    navController.navigate(Screen.IrregularVerbDetail.createRoute(typeId))
                },
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 9. Batchim Rules Flow: Pronunciation Rules Hub
        composable(Screen.BatchimRules.route) {
            BatchimRulesScreen(
                onSelectRule = { ruleId ->
                    navController.navigate(Screen.BatchimRuleDetail.createRoute(ruleId))
                },
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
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
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Confusing Grammar Comparisons
        composable(Screen.ConfusingGrammar.route) {
            ConfusingGrammarScreen(
                onOpenComparison = { comparisonId ->
                    navController.navigate(Screen.ConfusingGrammarDetail.createRoute(comparisonId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ConfusingGrammarDetail.route,
            arguments = listOf(navArgument("comparisonId") { type = NavType.StringType })
        ) { backStackEntry ->
            val comparisonId = backStackEntry.arguments?.getString("comparisonId") ?: ""
            ConfusingGrammarDetailScreen(
                comparisonId = comparisonId,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Adverbs (separate)
        composable(Screen.Adverbs.route) {
            AdverbsScreen(
                viewModel = viewModel,
                onOpenDetail = { itemId ->
                    navController.navigate(Screen.AdverbDetail.createRoute(itemId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AdverbDetail.route,
            arguments = listOf(navArgument("itemId") { type = NavType.StringType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
            WordStudyDetailScreen(
                studyType = "adverbs",
                itemId = itemId,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        // Sentence Connectors (separate)
        composable(Screen.Connectors.route) {
            ConnectorsScreen(
                viewModel = viewModel,
                onOpenDetail = { itemId ->
                    navController.navigate(Screen.ConnectorDetail.createRoute(itemId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.ConnectorDetail.route,
            arguments = listOf(navArgument("itemId") { type = NavType.StringType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getString("itemId") ?: ""
            WordStudyDetailScreen(
                studyType = "connectors",
                itemId = itemId,
                viewModel = viewModel,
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

        composable(Screen.Collocations.route) {
            CollocationsScreen(
                onOpenGroup = { groupId ->
                    navController.navigate(Screen.CollocationDetail.createRoute(groupId))
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.CollocationDetail.route,
            arguments = listOf(navArgument("groupId") { type = NavType.StringType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getString("groupId") ?: ""
            CollocationDetailScreen(
                groupId = groupId,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
