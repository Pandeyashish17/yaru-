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
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.GrammarViewModel
import com.example.ui.navigation.Screen
import com.example.ui.screens.AntonymsScreen
import com.example.ui.screens.BasicMeaningsScreen
import com.example.ui.screens.BookMeaningsScreen
import com.example.ui.screens.BooksPdfListScreen
import com.example.ui.screens.CategoryFlashcardScreen
import com.example.ui.screens.ChapterMeaningsScreen
import com.example.ui.screens.ExtendedVerbsScreen
import com.example.ui.screens.GrammarDetailScreen
import com.example.ui.screens.GrammarHubScreen
import com.example.ui.screens.GrammarListScreen
import com.example.ui.screens.HomonymsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MultiMeaningsScreen
import com.example.ui.screens.PdfViewerScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SynonymsScreen
import com.example.ui.screens.WordCategoriesScreen
import com.example.ui.screens.WordListScreen
import com.example.ui.theme.KoreanGrammarTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GrammarViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            KoreanGrammarTheme {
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
        startDestination = Screen.Home.route,
        modifier = Modifier.fillMaxSize(),
        enterTransition = { fadeIn(animationSpec = tween(180)) },
        exitTransition = { fadeOut(animationSpec = tween(180)) },
        popEnterTransition = { fadeIn(animationSpec = tween(180)) },
        popExitTransition = { fadeOut(animationSpec = tween(180)) }
    ) {
        // 1. Home Screen
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToWords = { navController.navigate(Screen.WordCategories.route) },
                onNavigateToGrammar = { navController.navigate(Screen.GrammarHub.route) },
                onNavigateToBookMeanings = { navController.navigate(Screen.BookMeanings.route) },
                onNavigateToBooks = { navController.navigate(Screen.BooksPdfList.route) },
                onNavigateToSaved = { navController.navigate(Screen.Saved.route) },
                onNavigateToSearch = { navController.navigate(Screen.Search.route) }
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

        // 2. Words flow: Basic Meanings (Days, 1-100 table, Months, 25th, 1Lakh-10Crores, Counters, Time)
        composable(Screen.BasicMeanings.route) {
            BasicMeaningsScreen(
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

        // 4. Dedicated Global Search Screen (searches every word, meaning, note & grammar pattern with yellow highlights)
        composable(Screen.Search.route) {
            SearchScreen(
                viewModel = viewModel,
                onNavigateToGrammarDetail = { item ->
                    navController.navigate(Screen.GrammarDetail.route)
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

        // Chapter Meanings Screen: Tabular format with search & highlighting
        composable(
            route = Screen.ChapterMeanings.route,
            arguments = listOf(navArgument("chapterNumber") { type = NavType.IntType })
        ) { backStackEntry ->
            val chapterNumber = backStackEntry.arguments?.getInt("chapterNumber") ?: 1
            ChapterMeaningsScreen(
                chapterNumber = chapterNumber,
                viewModel = viewModel,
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
    }
}
