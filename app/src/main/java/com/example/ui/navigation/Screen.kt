package com.example.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object WordCategories : Screen("word_categories")
    object BasicMeanings : Screen("basic_meanings")
    object Antonyms : Screen("antonyms")
    object Synonyms : Screen("synonyms")
    object ExtendedVerbs : Screen("extended_verbs")
    object Homonyms : Screen("homonyms")
    object MultiMeanings : Screen("multi_meanings")
    object WordList : Screen("word_list/{categoryId}") {
        fun createRoute(categoryId: String) = "word_list/$categoryId"
    }
    object CategoryFlashcard : Screen("category_flashcard/{categoryId}") {
        fun createRoute(categoryId: String) = "category_flashcard/$categoryId"
    }
    object GrammarHub : Screen("grammar_hub")
    object GrammarList : Screen("grammar_list/{grammarType}") {
        fun createRoute(grammarType: String) = "grammar_list/$grammarType"
    }
    object GrammarDetail : Screen("grammar_detail")
    object Saved : Screen("saved")
    object Search : Screen("search")
}
