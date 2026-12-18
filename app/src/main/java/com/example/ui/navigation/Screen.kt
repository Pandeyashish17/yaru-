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
    object Tense : Screen("tense")
    object TenseDetail : Screen("tense_detail/{chapterIndex}") {
        fun createRoute(chapterIndex: Int) = "tense_detail/$chapterIndex"
    }
    object QuestionsGuide : Screen("questions_guide")
    object QuestionsGuideDetail : Screen("questions_guide_detail/{chapterIndex}") {
        fun createRoute(chapterIndex: Int) = "questions_guide_detail/$chapterIndex"
    }
    object ConfusingGrammar : Screen("confusing_grammar")
    object ConfusingGrammarDetail : Screen("confusing_grammar_detail/{comparisonId}") {
        fun createRoute(comparisonId: String) = "confusing_grammar_detail/$comparisonId"
    }
    object Adverbs : Screen("adverbs")
    object AdverbDetail : Screen("adverb_detail/{itemId}") {
        fun createRoute(itemId: String) = "adverb_detail/$itemId"
    }
    object Connectors : Screen("connectors")
    object ConnectorDetail : Screen("connector_detail/{itemId}") {
        fun createRoute(itemId: String) = "connector_detail/$itemId"
    }
    object LibraryBooks : Screen("library_books")
    object LibraryPdfViewer : Screen("library_pdf_viewer/{bookId}") {
        fun createRoute(bookId: String) = "library_pdf_viewer/$bookId"
    }
    object SpacingRules : Screen("spacing_rules")
    object NounModifying : Screen("noun_modifying")
    object DemonstrativesQuestions : Screen("demonstratives_questions")
    object Loanwords : Screen("loanwords")
    object PracticeTime : Screen("practice_time")
    object PracticePrice : Screen("practice_price")
    object SentenceBuilding : Screen("sentence_building")
    object DialoguesPassages : Screen("dialogues_passages")
    object DialogueDetail : Screen("dialogue_detail/{itemId}") {
        fun createRoute(itemId: String) = "dialogue_detail/$itemId"
    }
    object GrammarQuiz : Screen("grammar_quiz")
    object SpeechLevels : Screen("speech_levels")
    object SpeechLevelDetail : Screen("speech_level_detail/{sectionId}") {
        fun createRoute(sectionId: String) = "speech_level_detail/$sectionId"
    }
    object ShortenedWords : Screen("shortened_words")
    object ShortenedWordsDetail : Screen("shortened_words_detail/{categoryId}") {
        fun createRoute(categoryId: String) = "shortened_words_detail/$categoryId"
    }
    object HanjaRoots : Screen("hanja_roots")
    object HanjaRootDetail : Screen("hanja_root_detail/{rootId}") {
        fun createRoute(rootId: String) = "hanja_root_detail/$rootId"
    }
    object Collocations : Screen("collocations")
    object CollocationDetail : Screen("collocation_detail/{groupId}") {
        fun createRoute(groupId: String) = "collocation_detail/$groupId"
    }
}
