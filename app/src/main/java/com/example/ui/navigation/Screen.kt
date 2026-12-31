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
    object PdfViewer : Screen("pdf_viewer/{chapterNumber}?page={page}") {
        fun createRoute(chapterNumber: Int, pageNumber: Int = -1) = "pdf_viewer/$chapterNumber?page=$pageNumber"
    }
    object ListeningPractice : Screen("listening_practice")
    object ListeningConversation : Screen("listening_conversation/{chapterNumber}/{pageNumber}") {
        fun createRoute(chapterNumber: Int, pageNumber: Int) =
            "listening_conversation/$chapterNumber/$pageNumber"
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
    object ParticlesGuide : Screen("particles_guide")
    object ParticlesGuideDetail : Screen("particles_guide_detail/{chapterIndex}") {
        fun createRoute(chapterIndex: Int) = "particles_guide_detail/$chapterIndex"
    }
    object ConfusingGrammar : Screen("confusing_grammar")
    object ConfusingGrammarDetail : Screen("confusing_grammar_detail/{chapterIndex}") {
        fun createRoute(chapterIndex: Int) = "confusing_grammar_detail/$chapterIndex"
    }
    object NegationGuide : Screen("negation_guide")
    object NegationGuideDetail : Screen("negation_guide_detail/{chapterIndex}") {
        fun createRoute(chapterIndex: Int) = "negation_guide_detail/$chapterIndex"
    }
    object HonorificsGuide : Screen("honorifics_guide")
    object HonorificsGuideDetail : Screen("honorifics_guide_detail/{chapterIndex}") {
        fun createRoute(chapterIndex: Int) = "honorifics_guide_detail/$chapterIndex"
    }
    object SpokenFillersGuide : Screen("spoken_fillers_guide")
    object SpokenFillersGuideDetail : Screen("spoken_fillers_guide_detail/{chapterIndex}") {
        fun createRoute(chapterIndex: Int) = "spoken_fillers_guide_detail/$chapterIndex"
    }
    object MimeticIdiomsGuide : Screen("mimetic_idioms_guide")
    object MimeticIdiomsGuideDetail : Screen("mimetic_idioms_guide_detail/{chapterIndex}") {
        fun createRoute(chapterIndex: Int) = "mimetic_idioms_guide_detail/$chapterIndex"
    }
    object IndirectSpeechGuide : Screen("indirect_speech_guide")
    object IndirectSpeechGuideDetail : Screen("indirect_speech_guide_detail/{chapterIndex}") {
        fun createRoute(chapterIndex: Int) = "indirect_speech_guide_detail/$chapterIndex"
    }
    object NuanceEndingsGuide : Screen("nuance_endings_guide")
    object NuanceEndingsGuideDetail : Screen("nuance_endings_guide_detail/{chapterIndex}") {
        fun createRoute(chapterIndex: Int) = "nuance_endings_guide_detail/$chapterIndex"
    }
    object AuxiliaryVerbsGuide : Screen("auxiliary_verbs_guide")
    object AuxiliaryVerbsGuideDetail : Screen("auxiliary_verbs_guide_detail/{chapterIndex}") {
        fun createRoute(chapterIndex: Int) = "auxiliary_verbs_guide_detail/$chapterIndex"
    }
    object AddressTermsGuide : Screen("address_terms_guide")
    object AddressTermsGuideDetail : Screen("address_terms_guide_detail/{chapterIndex}") {
        fun createRoute(chapterIndex: Int) = "address_terms_guide_detail/$chapterIndex"
    }
    object PassiveCausativeList : Screen("passive_causative_list")
    object PassiveCausativeDetail : Screen("passive_causative_detail/{itemIndex}") {
        fun createRoute(itemIndex: Int) = "passive_causative_detail/$itemIndex"
    }
    object SurvivalGuidesList : Screen("survival_guides_list")
    object SurvivalGuideDetail : Screen("survival_guide_detail/{categoryIndex}") {
        fun createRoute(categoryIndex: Int) = "survival_guide_detail/$categoryIndex"
    }
    object Adverbs : Screen("adverbs")
    object Connectors : Screen("connectors")
    object ConnectorDetail : Screen("connector_detail/{groupId}") {
        fun createRoute(groupId: String) = "connector_detail/$groupId"
    }
    object TextingShorthand : Screen("texting_shorthand")
    object Proverbs : Screen("proverbs")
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
    object EarTraining : Screen("ear_training")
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
    object VoiceShadowing : Screen("voice_shadowing")
    object SafetySigns : Screen("safety_signs")
    object RealLifeLabels : Screen("real_life_labels")
    object Helplines : Screen("helplines")
    object Wallpapers : Screen("wallpapers")
    object LogoAndSplash : Screen("logo_and_splash")
    object PronounUsage : Screen("pronoun_usage")
    object PronounUsageDetail : Screen("pronoun_usage_detail/{chapterIndex}") {
        fun createRoute(chapterIndex: Int) = "pronoun_usage_detail/$chapterIndex"
    }
    object VerbTransformer : Screen("verb_transformer")
    object Homework : Screen("homework")
    object GrammarCheatSheet : Screen("grammar_cheat_sheet")
    object Dictionary : Screen("dictionary?wordId={wordId}") {
        fun createRoute(wordId: Int = -1) = if (wordId > 0) "dictionary?wordId=$wordId" else "dictionary"
    }
    object SentenceLibrary : Screen("sentence_library")
    object SentenceDetail : Screen("sentence_detail/{sentenceId}") {
        fun createRoute(sentenceId: String) = "sentence_detail/$sentenceId"
    }
    object SpeechToText : Screen("speech_to_text")
    object CultureInfoList : Screen("culture_info_list")
    object CultureInfoDetail : Screen("culture_info_detail/{chapterNumber}") {
        fun createRoute(chapterNumber: Int) = "culture_info_detail/$chapterNumber"
    }
    object ConversationCollections : Screen("conversation_collections")
    object ConversationDetail : Screen("conversation_detail/{convId}") {
        fun createRoute(convId: String) = "conversation_detail/$convId"
    }
    object ListeningTtsConversation : Screen("listening_tts_conversation/{convId}") {
        fun createRoute(convId: String) = "listening_tts_conversation/$convId"
    }
    object RelatedWords : Screen("related_words")
    object DailyVerbCombinations : Screen("daily_verb_combinations")
    object DailyVerbCombinationsDetail : Screen("daily_verb_combinations/{verbId}") {
        fun createRoute(verbId: String) = "daily_verb_combinations/$verbId"
    }
    object DailyVerbCombinationExplain : Screen("daily_verb_combination_explain/{verbId}/{grammarIndex}") {
        fun createRoute(verbId: String, grammarIndex: Int) =
            "daily_verb_combination_explain/$verbId/$grammarIndex"
    }
}
