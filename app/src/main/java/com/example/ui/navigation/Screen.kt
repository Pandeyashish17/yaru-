package com.example.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object KoreanAlphabets : Screen("korean_alphabets")
    object WordCategories : Screen("word_categories")
    object BasicMeanings : Screen("basic_meanings")
    object BasicMeaningDetail : Screen("basic_meaning_detail/{categoryId}") {
        fun createRoute(categoryId: String) = "basic_meaning_detail/$categoryId"
    }
    object EverydayWords : Screen("everyday_words")
    object Antonyms : Screen("antonyms")
    object Synonyms : Screen("synonyms")
    object ExtendedVerbs : Screen("extended_verbs")
    object Homonyms : Screen("homonyms")
    object MultiMeanings : Screen("multi_meanings")
    object KoreanCounters : Screen("korean_counters")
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
    object BookMeanings : Screen("book_meanings")
    object ChapterMeanings : Screen("chapter_meanings/{chapterNumber}") {
        fun createRoute(chapterNumber: Int) = "chapter_meanings/$chapterNumber"
    }
    object BooksPdfList : Screen("books_pdf_list")
    object PdfViewer : Screen("pdf_viewer/{chapterNumber}") {
        fun createRoute(chapterNumber: Int) = "pdf_viewer/$chapterNumber"
    }
    object PhrasesCategories : Screen("phrases_categories")
    object PhrasesDetail : Screen("phrases_detail/{filename}") {
        fun createRoute(filename: String) = "phrases_detail/$filename"
    }
    object PhrasesFlashcard : Screen("phrases_flashcard/{filename}") {
        fun createRoute(filename: String) = "phrases_flashcard/$filename"
    }
    object IrregularVerbs : Screen("irregular_verbs")
    object IrregularVerbsAndPhrases : Screen("irregular_verbs_and_phrases")
    object IrregularVerbDetail : Screen("irregular_verb_detail/{typeId}") {
        fun createRoute(typeId: String) = "irregular_verb_detail/$typeId"
    }
    object BatchimRules : Screen("batchim_rules")
    object BatchimRuleDetail : Screen("batchim_rule_detail/{ruleId}") {
        fun createRoute(ruleId: String) = "batchim_rule_detail/$ruleId"
    }
    object VoiceLibrary : Screen("voice_library")
}
