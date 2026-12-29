package com.example.data

import com.example.ui.navigation.Screen
import com.example.ui.theme.AppThemes

sealed class AppSearchAction {
    data class NavigateRoute(val route: String) : AppSearchAction()
    data object OpenThemePicker : AppSearchAction()
    data class SelectThemeFamily(val familyId: String) : AppSearchAction()
    data class SetThemeMode(val isDark: Boolean) : AppSearchAction()
    data object OpenReminders : AppSearchAction()
}

data class AppSectionSearchEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val keywords: List<String>,
    val colorIndex: Int,
    val action: AppSearchAction
)

object AppSectionSearchCatalog {

    private val coreEntries: List<AppSectionSearchEntry> = listOf(
        // === Quick Menu / Buttons / App Tools ===
        AppSectionSearchEntry(
            id = "action_themes",
            title = "Themes & Colors",
            subtitle = "Choose from 10 Light & Dark themes (Obsidian, Candy Pop, Aurora, Sunset...)",
            badge = "Button",
            keywords = listOf(
                "theme", "themes", "color", "colors", "colour", "colours", "palette",
                "appearance", "style", "skin", "look", "background", "multicolor",
                "switch theme", "change theme", "theme button", "theme picker", "setting", "settings"
            ),
            colorIndex = 1,
            action = AppSearchAction.OpenThemePicker
        ),
        AppSectionSearchEntry(
            id = "action_dark_mode",
            title = "Dark Mode",
            subtitle = "Switch current theme to its Dark variant",
            badge = "Button",
            keywords = listOf("dark", "dark mode", "night", "night mode", "moon", "black", "theme", "toggle theme"),
            colorIndex = 0,
            action = AppSearchAction.SetThemeMode(isDark = true)
        ),
        AppSectionSearchEntry(
            id = "action_light_mode",
            title = "Light Mode",
            subtitle = "Switch current theme to its Light variant",
            badge = "Button",
            keywords = listOf("light", "light mode", "day", "day mode", "sun", "bright", "white", "theme", "toggle theme"),
            colorIndex = 4,
            action = AppSearchAction.SetThemeMode(isDark = false)
        ),
        AppSectionSearchEntry(
            id = "action_wallpapers",
            title = "Wallpapers",
            subtitle = "Korean study wallpapers & backgrounds",
            badge = "Button",
            keywords = listOf("wallpaper", "wallpapers", "background", "photo", "image", "lockscreen", "home screen", "theme"),
            colorIndex = 5,
            action = AppSearchAction.NavigateRoute(Screen.Wallpapers.route)
        ),
        AppSectionSearchEntry(
            id = "action_saved",
            title = "Saved & Bookmarks",
            subtitle = "Your bookmarked words, grammar, sentences & notes",
            badge = "Button",
            keywords = listOf("saved", "save", "bookmark", "bookmarks", "favorite", "favourites", "notes", "custom note", "list"),
            colorIndex = 2,
            action = AppSearchAction.NavigateRoute(Screen.Saved.route)
        ),
        AppSectionSearchEntry(
            id = "action_notifications",
            title = "Notifications & Reminders",
            subtitle = "Daily Korean study reminders & lesson alerts",
            badge = "Button",
            keywords = listOf(
                "notification", "notifications", "reminder", "reminders", "alert", "alerts",
                "alarm", "daily reminder", "study reminder", "schedule", "bell", "settings"
            ),
            colorIndex = 3,
            action = AppSearchAction.OpenReminders
        ),

        // === Featured Top Home Actions ===
        AppSectionSearchEntry(
            id = "hangul",
            title = "First Day? Hangul & Sounds",
            subtitle = "Korean alphabet · consonants · vowels · syllables",
            badge = "Basics",
            keywords = listOf("hangul", "hangeul", "alphabet", "alphabets", "consonant", "vowel", "korean letters", "한글", "자음", "모음", "first day", "sounds", "start", "beginner"),
            colorIndex = 0,
            action = AppSearchAction.NavigateRoute(Screen.KoreanAlphabets.route)
        ),
        AppSectionSearchEntry(
            id = "daily_homework",
            title = "Daily Homework",
            subtitle = "Your daily Korean study tasks & goals",
            badge = "Practice",
            keywords = listOf("homework", "daily homework", "task", "tasks", "daily", "study plan", "goal", "assignment", "숙제"),
            colorIndex = 3,
            action = AppSearchAction.NavigateRoute(Screen.Homework.route)
        ),
        AppSectionSearchEntry(
            id = "grammar_cheat_sheet",
            title = "Grammar Cheat Sheet (문법 요약)",
            subtitle = "Quick reference table for all Noun & Verb grammar",
            badge = "Grammar",
            keywords = listOf("cheat sheet", "grammar cheat sheet", "cheatsheet", "summary", "table", "quick reference", "문법 요약", "noun", "verb", "grammar"),
            colorIndex = 4,
            action = AppSearchAction.NavigateRoute(Screen.GrammarCheatSheet.route)
        ),
        AppSectionSearchEntry(
            id = "dictionary",
            title = "Dictionary",
            subtitle = "Offline Korean-English dictionary · 49,849 words",
            badge = "Dictionary",
            keywords = listOf("dictionary", "dict", "사전", "korean dictionary", "english dictionary", "lookup", "word meaning", "random word", "offline dictionary"),
            colorIndex = 5,
            action = AppSearchAction.NavigateRoute(Screen.Dictionary.createRoute())
        ),

        // === Essential Foundations (1–15) ===
        AppSectionSearchEntry(
            id = "batchim",
            title = "Batchim Rules (받침 · 발음)",
            subtitle = "7 batchim · double · liaison · nasal · tense · 12 rules",
            badge = "Basics",
            keywords = listOf("batchim", "pronunciation", "sound change", "받침", "발음", "liaison", "nasal", "tense", "double batchim", "final consonant", "rules"),
            colorIndex = 0,
            action = AppSearchAction.NavigateRoute(Screen.BatchimRules.route)
        ),
        AppSectionSearchEntry(
            id = "basic_meanings",
            title = "Basic Meaning (기초 표현)",
            subtitle = "days · numbers · time · topic vocabulary",
            badge = "Basics",
            keywords = listOf("basic", "basic meaning", "basic meanings", "foundation", "days", "numbers", "time", "month", "기초 표현", "기초"),
            colorIndex = 1,
            action = AppSearchAction.NavigateRoute(Screen.BasicMeanings.route)
        ),
        AppSectionSearchEntry(
            id = "phrases",
            title = "Korean Phrases",
            subtitle = "situations · topics · flashcards",
            badge = "Vocabulary",
            keywords = listOf("phrase", "phrases", "korean phrases", "expressions", "flashcard", "flashcards", "situation", "survival", "표현"),
            colorIndex = 2,
            action = AppSearchAction.NavigateRoute(Screen.PhrasesCategories.route)
        ),
        AppSectionSearchEntry(
            id = "everyday_words",
            title = "Everyday Words (दैनिक शब्दहरू)",
            subtitle = "daily-life Korean vocabulary",
            badge = "Vocabulary",
            keywords = listOf("everyday", "everyday words", "daily words", "vocabulary", "vocab", "दैनिक शब्दहरू", "단어"),
            colorIndex = 3,
            action = AppSearchAction.NavigateRoute(Screen.EverydayWords.route)
        ),
        AppSectionSearchEntry(
            id = "verbs_adjectives",
            title = "Verbs & Adjectives (동사 · 형용사)",
            subtitle = "alphabetical verbs & adjectives list",
            badge = "Grammar",
            keywords = listOf("verb", "verbs", "adjective", "adjectives", "verbs and adjectives", "verbs & adjectives", "동사", "형용사", "extended verbs"),
            colorIndex = 4,
            action = AppSearchAction.NavigateRoute(Screen.ExtendedVerbs.route)
        ),
        AppSectionSearchEntry(
            id = "grammar_hub",
            title = "Grammar (문법)",
            subtitle = "Noun · Particles · Verb · Verb Combinations",
            badge = "Grammar",
            keywords = listOf("grammar", "grammars", "문법", "pattern", "patterns", "noun grammar", "verb grammar", "hub"),
            colorIndex = 5,
            action = AppSearchAction.NavigateRoute(Screen.GrammarHub.route)
        ),
        AppSectionSearchEntry(
            id = "grammar_noun",
            title = "Noun Grammar (नाम)",
            subtitle = "Noun + particles (이/가, 은/는, 을/를...)",
            badge = "Grammar",
            keywords = listOf("noun", "nouns", "noun grammar", "이름", "명사", "नाम", "grammar"),
            colorIndex = 0,
            action = AppSearchAction.NavigateRoute(Screen.GrammarList.createRoute("noun"))
        ),
        AppSectionSearchEntry(
            id = "particles",
            title = "Particles (조사)",
            subtitle = "Complete particle guide · 41 parts",
            badge = "Grammar",
            keywords = listOf("particle", "particles", "조사", "은/는", "이/가", "을/를", "에", "에서", "marker", "postposition", "कण"),
            colorIndex = 1,
            action = AppSearchAction.NavigateRoute(Screen.ParticlesGuide.route)
        ),
        AppSectionSearchEntry(
            id = "grammar_verb",
            title = "Verb Grammar (क्रिया)",
            subtitle = "Verb endings (아/어/여요, 기 때문에...)",
            badge = "Grammar",
            keywords = listOf("verb grammar", "verb endings", "ending", "endings", "क्रिया", "어미", "grammar"),
            colorIndex = 2,
            action = AppSearchAction.NavigateRoute(Screen.GrammarList.createRoute("verb"))
        ),
        AppSectionSearchEntry(
            id = "verb_combinations",
            title = "Verb Combinations",
            subtitle = "100 daily verbs × all matching grammar patterns",
            badge = "Grammar",
            keywords = listOf("verb combination", "verb combinations", "daily verb combinations", "verb combo", "verb combos", "100 verbs", "conjugation", "활용", "조합"),
            colorIndex = 3,
            action = AppSearchAction.NavigateRoute(Screen.DailyVerbCombinations.route)
        ),
        AppSectionSearchEntry(
            id = "tense",
            title = "Tense (시제)",
            subtitle = "present · past · future · 20 chapters",
            badge = "Grammar",
            keywords = listOf("tense", "tenses", "present", "past", "future", "시제", "현재", "과거", "미래", "काल"),
            colorIndex = 0,
            action = AppSearchAction.NavigateRoute(Screen.Tense.route)
        ),
        AppSectionSearchEntry(
            id = "counters",
            title = "Counters (단위 명사)",
            subtitle = "Korean counting units (명, 개, 마리, 잔...)",
            badge = "Vocabulary",
            keywords = listOf("counter", "counters", "unit", "units", "counting", "단위", "단위 명사", "개", "명", "마리", "병", "잔"),
            colorIndex = 1,
            action = AppSearchAction.NavigateRoute(Screen.KoreanCounters.route)
        ),
        AppSectionSearchEntry(
            id = "demonstratives",
            title = "Demonstratives & Questions (지시사)",
            subtitle = "이/그/저, 여기/거기/저기, 뭐/어디/언제",
            badge = "Grammar",
            keywords = listOf("demonstrative", "demonstratives", "this that", "지시사", "이것", "그것", "저것", "여기", "거기", "저기"),
            colorIndex = 2,
            action = AppSearchAction.NavigateRoute(Screen.DemonstrativesQuestions.route)
        ),
        AppSectionSearchEntry(
            id = "questions",
            title = "How to Ask Questions",
            subtitle = "question words · endings · 36 parts",
            badge = "Grammar",
            keywords = listOf("question", "questions", "ask", "how to ask questions", "who", "what", "when", "where", "why", "how", "질문", "의문사"),
            colorIndex = 3,
            action = AppSearchAction.NavigateRoute(Screen.QuestionsGuide.route)
        ),
        AppSectionSearchEntry(
            id = "connectors",
            title = "Connectors (접속사)",
            subtitle = "그리고, 그래서, 그런데, 근데, 하지만",
            badge = "Grammar",
            keywords = listOf("connector", "connectors", "conjunction", "conjunctions", "linking words", "접속사", "그리고", "그래서", "하지만", "그런데", "and", "but", "so"),
            colorIndex = 4,
            action = AppSearchAction.NavigateRoute(Screen.Connectors.route)
        ),
        AppSectionSearchEntry(
            id = "adverbs",
            title = "Adverbs (부사)",
            subtitle = "아주, 빨리, 잘, 아직, 벌써",
            badge = "Grammar",
            keywords = listOf("adverb", "adverbs", "부사", "아주", "빨리", "잘", "아직", "벌써", "क्रियाविशेषण", "very", "fast", "well"),
            colorIndex = 5,
            action = AppSearchAction.NavigateRoute(Screen.Adverbs.route)
        ),
        AppSectionSearchEntry(
            id = "speech_levels",
            title = "Speech Levels (높임말 · 말투)",
            subtitle = "Formal, polite, casual & tone endings",
            badge = "Grammar",
            keywords = listOf("speech level", "speech levels", "politeness", "formal", "informal", "casual", "banmal", "jondaetmal", "높임말", "말투", "반말", "존댓말"),
            colorIndex = 0,
            action = AppSearchAction.NavigateRoute(Screen.SpeechLevels.route)
        ),
        AppSectionSearchEntry(
            id = "honorifics",
            title = "Special Honorifics (특수 높임말)",
            subtitle = "드시다 · 주무시다 · 계시다 · 40 entries",
            badge = "Grammar",
            keywords = listOf("honorific", "honorifics", "special honorifics", "polite verbs", "특수 높임말", "높임말", "드시다", "주무시다", "계시다"),
            colorIndex = 1,
            action = AppSearchAction.NavigateRoute(Screen.HonorificsGuide.route)
        ),
        AppSectionSearchEntry(
            id = "address_terms",
            title = "Address Terms & Ranks (호칭)",
            subtitle = "형 · 오빠 · 누나 · 언니 · 님 · 직장 서열",
            badge = "Vocabulary",
            keywords = listOf("address", "address terms", "ranks", "titles", "calling", "호칭", "형", "오빠", "누나", "언니", "님", "사장님", "선배", "후배"),
            colorIndex = 2,
            action = AppSearchAction.NavigateRoute(Screen.AddressTermsGuide.route)
        ),

        // === Textbooks & Resources (16–20) ===
        AppSectionSearchEntry(
            id = "books_pdf",
            title = "Book (교재 PDF & Audio)",
            subtitle = "60 chapters · PDFs & audio tracks",
            badge = "Books",
            keywords = listOf("book", "books", "pdf", "textbook", "eps", "eps topik", "교재", "audio", "chapters", "60"),
            colorIndex = 3,
            action = AppSearchAction.NavigateRoute(Screen.BooksPdfList.route)
        ),
        AppSectionSearchEntry(
            id = "book_meanings",
            title = "Book Meaning (교재 단어)",
            subtitle = "60 chapters · word tables",
            badge = "Books",
            keywords = listOf("book meaning", "book meanings", "chapter words", "교재 단어", "textbook vocabulary", "word table", "60"),
            colorIndex = 4,
            action = AppSearchAction.NavigateRoute(Screen.BookMeanings.route)
        ),
        AppSectionSearchEntry(
            id = "listening_practice",
            title = "Listening Practice (듣기 연습)",
            subtitle = "60 lessons · Conversations 1 & 2 with audio",
            badge = "Books",
            keywords = listOf("listening", "listening practice", "audio", "conversation", "듣기", "듣기 연습", "download audio", "tts"),
            colorIndex = 5,
            action = AppSearchAction.NavigateRoute(Screen.ListeningPractice.route)
        ),
        AppSectionSearchEntry(
            id = "books_library",
            title = "Books Library (किताब · PDF)",
            subtitle = "Extra Korean PDF & EPUB books library",
            badge = "Books",
            keywords = listOf("books library", "library", "ebook", "epub", "pdf library", "किताब", "books", "download books"),
            colorIndex = 0,
            action = AppSearchAction.NavigateRoute(Screen.LibraryBooks.route)
        ),
        AppSectionSearchEntry(
            id = "culture_info",
            title = "Culture & Information (문화와 정보)",
            subtitle = "60 chapters · word-by-word breakdown",
            badge = "Books",
            keywords = listOf("culture", "information", "culture and information", "문화", "문화와 정보", "korea", "customs", "etiquette"),
            colorIndex = 1,
            action = AppSearchAction.NavigateRoute(Screen.CultureInfoList.route)
        ),
        AppSectionSearchEntry(
            id = "word_categories",
            title = "Word Categories (단어)",
            subtitle = "Categorized Korean vocabulary lists & flashcards",
            badge = "Vocabulary",
            keywords = listOf("words", "word", "word categories", "vocabulary", "vocab", "category", "categories", "단어", "flashcards"),
            colorIndex = 2,
            action = AppSearchAction.NavigateRoute(Screen.WordCategories.route)
        ),

        // === Practical Exercises (21–30) ===
        AppSectionSearchEntry(
            id = "verb_practice",
            title = "Verb Practice (동사 활용)",
            subtitle = "100 verbs · 10,000+ grammar drills",
            badge = "Practice",
            keywords = listOf("verb practice", "verb transformer", "conjugation", "conjugate", "drill", "drills", "동사 활용", "practice"),
            colorIndex = 3,
            action = AppSearchAction.NavigateRoute(Screen.VerbTransformer.route)
        ),
        AppSectionSearchEntry(
            id = "sentence_building",
            title = "Sentence Building (문장 만들기)",
            subtitle = "Practice building Korean sentences word by word",
            badge = "Practice",
            keywords = listOf("sentence building", "build sentence", "make sentences", "문장 만들기", "sentence", "practice"),
            colorIndex = 4,
            action = AppSearchAction.NavigateRoute(Screen.SentenceBuilding.route)
        ),
        AppSectionSearchEntry(
            id = "dialogues_passages",
            title = "Dialogues & Passages (대화 · 읽기)",
            subtitle = "Reading passages and dialogues",
            badge = "Practice",
            keywords = listOf("dialogue", "dialogues", "passage", "passages", "reading", "대화", "읽기", "story", "stories"),
            colorIndex = 5,
            action = AppSearchAction.NavigateRoute(Screen.DialoguesPassages.route)
        ),
        AppSectionSearchEntry(
            id = "sentence_library",
            title = "Sentence Library",
            subtitle = "Browsable library of Korean example sentences",
            badge = "Practice",
            keywords = listOf("sentence library", "sentences", "example sentences", "문장", "library"),
            colorIndex = 0,
            action = AppSearchAction.NavigateRoute(Screen.SentenceLibrary.route)
        ),
        AppSectionSearchEntry(
            id = "voice_shadowing",
            title = "Voice Shadowing Check (쉐도잉 · 말하기)",
            subtitle = "2,600+ passages · shadow & record your voice",
            badge = "Practice",
            keywords = listOf("voice", "shadowing", "voice shadowing", "speaking", "record", "microphone", "mic", "쉐도잉", "말하기", "pronunciation practice"),
            colorIndex = 1,
            action = AppSearchAction.NavigateRoute(Screen.VoiceShadowing.route)
        ),
        AppSectionSearchEntry(
            id = "ear_training",
            title = "Ear Training (받아쓰기)",
            subtitle = "similar-sounding minimal pairs · dictation",
            badge = "Practice",
            keywords = listOf("ear training", "ear", "dictation", "minimal pairs", "받아쓰기", "listen", "sound quiz"),
            colorIndex = 2,
            action = AppSearchAction.NavigateRoute(Screen.EarTraining.route)
        ),
        AppSectionSearchEntry(
            id = "speech_to_text",
            title = "Korean Speech-to-Text",
            subtitle = "Speak Korean and convert voice to Hangul text",
            badge = "Tool",
            keywords = listOf("speech to text", "stt", "voice to text", "dictate", "microphone", "speak", "korean speech"),
            colorIndex = 3,
            action = AppSearchAction.NavigateRoute(Screen.SpeechToText.route)
        ),
        AppSectionSearchEntry(
            id = "grammar_quiz",
            title = "Grammar Quiz (문법 퀴즈)",
            subtitle = "Interactive Korean grammar quiz",
            badge = "Practice",
            keywords = listOf("quiz", "grammar quiz", "test", "exam", "mcq", "문법 퀴즈", "퀴즈", "practice"),
            colorIndex = 4,
            action = AppSearchAction.NavigateRoute(Screen.GrammarQuiz.route)
        ),
        AppSectionSearchEntry(
            id = "practice_time",
            title = "Practice Time (시간 연습)",
            subtitle = "Learn and drill telling time in Korean",
            badge = "Practice",
            keywords = listOf("time", "practice time", "clock", "hour", "minute", "시간", "시간 연습", "telling time"),
            colorIndex = 5,
            action = AppSearchAction.NavigateRoute(Screen.PracticeTime.route)
        ),
        AppSectionSearchEntry(
            id = "practice_price",
            title = "Practice Price (가격 연습)",
            subtitle = "Learn and drill Korean prices & won numbers",
            badge = "Practice",
            keywords = listOf("price", "practice price", "money", "won", "cost", "가격", "가격 연습", "얼마예요"),
            colorIndex = 0,
            action = AppSearchAction.NavigateRoute(Screen.PracticePrice.route)
        ),
        AppSectionSearchEntry(
            id = "conversation_collections",
            title = "Real-Life Conversations",
            subtitle = "Situational Korean dialogues with TTS",
            badge = "Practice",
            keywords = listOf("conversation", "conversations", "real life conversations", "dialogues", "speaking", "대화"),
            colorIndex = 1,
            action = AppSearchAction.NavigateRoute(Screen.ConversationCollections.route)
        ),

        // === Intermediate Grammar (31–40) ===
        AppSectionSearchEntry(
            id = "irregular_verbs",
            title = "Irregular Verbs (불규칙 동사)",
            subtitle = "7 irregular verb patterns (ㅂ, ㄷ, ㅅ, 르, ㅡ, ㄹ, ㅎ)",
            badge = "Grammar",
            keywords = listOf("irregular", "irregular verb", "irregular verbs", "불규칙", "불규칙 동사", "ㅂ", "ㄷ", "ㅅ", "르", "ㅡ", "ㄹ", "ㅎ", "grammar", "verbs"),
            colorIndex = 3,
            action = AppSearchAction.NavigateRoute(Screen.IrregularVerbs.route)
        ),
        AppSectionSearchEntry(
            id = "irregular_verbs_phrases",
            title = "Irregular Verbs & Phrases",
            subtitle = "Irregular verb examples with phrases",
            badge = "Grammar",
            keywords = listOf("irregular verbs and phrases", "irregular phrases", "불규칙 표현"),
            colorIndex = 4,
            action = AppSearchAction.NavigateRoute(Screen.IrregularVerbsAndPhrases.route)
        ),
        AppSectionSearchEntry(
            id = "negation",
            title = "Negation & Refusals (부정 표현)",
            subtitle = "안 · 못 · -지 않다 · -지 말다 · 20 parts",
            badge = "Grammar",
            keywords = listOf("negation", "negative", "refusal", "refusals", "don't", "can't", "not", "안", "못", "부정", "부정 표현", "지 않다", "지 말다"),
            colorIndex = 5,
            action = AppSearchAction.NavigateRoute(Screen.NegationGuide.route)
        ),
        AppSectionSearchEntry(
            id = "auxiliary_verbs",
            title = "Auxiliary Verbs (보조 용언)",
            subtitle = "-아/어 보다 · -고 싶다 · -아/어 버리다 · 20 parts",
            badge = "Grammar",
            keywords = listOf("auxiliary", "auxiliary verb", "auxiliary verbs", "보조 용언", "helping verb", "보다", "싶다", "버리다"),
            colorIndex = 0,
            action = AppSearchAction.NavigateRoute(Screen.AuxiliaryVerbsGuide.route)
        ),
        AppSectionSearchEntry(
            id = "indirect_speech",
            title = "Indirect Speech (간접화법)",
            subtitle = "-다고 · -(으)라고 · -자고 · -냐고 · 32 parts",
            badge = "Grammar",
            keywords = listOf("indirect", "indirect speech", "reported speech", "quoting", "quote", "간접화법", "다고", "라고", "자고", "냐고"),
            colorIndex = 1,
            action = AppSearchAction.NavigateRoute(Screen.IndirectSpeechGuide.route)
        ),
        AppSectionSearchEntry(
            id = "noun_modifying",
            title = "Noun-Modifying Forms (관형형)",
            subtitle = "-는 · -(으)ㄴ · -(으)ㄹ modifiers",
            badge = "Grammar",
            keywords = listOf("noun modifying", "modifier", "modifiers", "관형형", "관형사형", "relative clause"),
            colorIndex = 2,
            action = AppSearchAction.NavigateRoute(Screen.NounModifying.route)
        ),
        AppSectionSearchEntry(
            id = "passive_causative",
            title = "Passive & Causative (피동 · 사동)",
            subtitle = "열리다 · 보이다 · 먹이다 · 68 entries",
            badge = "Grammar",
            keywords = listOf("passive", "causative", "passive and causative", "피동", "사동", "열리다", "보이다", "먹이다"),
            colorIndex = 3,
            action = AppSearchAction.NavigateRoute(Screen.PassiveCausativeList.route)
        ),
        AppSectionSearchEntry(
            id = "pronoun_usage",
            title = "Pronouns & Subject Drop (सर्वनाम · कर्ता)",
            subtitle = "25 lessons · 30 examples · context rules",
            badge = "Grammar",
            keywords = listOf("pronoun", "pronouns", "subject drop", "you", "i", "me", "we", "सर्वनाम", "कर्ता", "대명사"),
            colorIndex = 4,
            action = AppSearchAction.NavigateRoute(Screen.PronounUsage.route)
        ),
        AppSectionSearchEntry(
            id = "nuance_endings",
            title = "Nuance & Emotion Endings (종결어미)",
            subtitle = "-네요 · -거든요 · -잖아요 · -더라고요 · 11 parts",
            badge = "Grammar",
            keywords = listOf("nuance", "emotion", "ending", "endings", "sentence endings", "종결어미", "네요", "거든요", "잖아요", "더라고요"),
            colorIndex = 5,
            action = AppSearchAction.NavigateRoute(Screen.NuanceEndingsGuide.route)
        ),
        AppSectionSearchEntry(
            id = "confusing_grammar",
            title = "Confusing Grammar (헷갈리는 문법)",
            subtitle = "noun · verb · future · 면서 vs 다가",
            badge = "Grammar",
            keywords = listOf("confusing", "confusing grammar", "difference", "vs", "compare", "comparison", "헷갈리는 문법", "헷갈리는"),
            colorIndex = 0,
            action = AppSearchAction.NavigateRoute(Screen.ConfusingGrammar.route)
        ),
        AppSectionSearchEntry(
            id = "spacing_rules",
            title = "Spacing Rules (띄어쓰기)",
            subtitle = "Korean word spacing guide",
            badge = "Grammar",
            keywords = listOf("spacing", "spacing rules", "space", "띄어쓰기", "writing"),
            colorIndex = 1,
            action = AppSearchAction.NavigateRoute(Screen.SpacingRules.route)
        ),

        // === Vocabulary & Expressions (41–55) ===
        AppSectionSearchEntry(
            id = "antonyms",
            title = "Antonyms (반대말)",
            subtitle = "opposite word pairs",
            badge = "Vocabulary",
            keywords = listOf("antonym", "antonyms", "opposite", "opposites", "반대말", "반의어", "विलोम"),
            colorIndex = 2,
            action = AppSearchAction.NavigateRoute(Screen.Antonyms.route)
        ),
        AppSectionSearchEntry(
            id = "synonyms",
            title = "Synonyms (비슷한말)",
            subtitle = "similar meaning word pairs",
            badge = "Vocabulary",
            keywords = listOf("synonym", "synonyms", "similar", "same meaning", "비슷한말", "유의어", "동의어", "पर्यायवाची"),
            colorIndex = 3,
            action = AppSearchAction.NavigateRoute(Screen.Synonyms.route)
        ),
        AppSectionSearchEntry(
            id = "multi_meanings",
            title = "Multiple Meanings (다의어)",
            subtitle = "one word with multiple meanings",
            badge = "Vocabulary",
            keywords = listOf("multiple", "multiple meanings", "multi meaning", "polysemy", "다의어"),
            colorIndex = 4,
            action = AppSearchAction.NavigateRoute(Screen.MultiMeanings.route)
        ),
        AppSectionSearchEntry(
            id = "homonyms",
            title = "Homonyms (동음이의어)",
            subtitle = "same spelling, different meanings",
            badge = "Vocabulary",
            keywords = listOf("homonym", "homonyms", "same sound", "same spelling", "동음이의어"),
            colorIndex = 5,
            action = AppSearchAction.NavigateRoute(Screen.Homonyms.route)
        ),
        AppSectionSearchEntry(
            id = "related_words",
            title = "관계 있는 (Related Words)",
            subtitle = "694 word associations · study & quiz",
            badge = "Vocabulary",
            keywords = listOf("related", "related words", "association", "관계", "관계 있는", "관계있는", "topik", "eps"),
            colorIndex = 0,
            action = AppSearchAction.NavigateRoute(Screen.RelatedWords.route)
        ),
        AppSectionSearchEntry(
            id = "spoken_fillers",
            title = "Fillers & Spoken Words (추임새)",
            subtitle = "fillers · reactions · softeners · endings",
            badge = "Vocabulary",
            keywords = listOf("filler", "fillers", "spoken words", "reaction", "reactions", "추임새", "slang", "speaking"),
            colorIndex = 1,
            action = AppSearchAction.NavigateRoute(Screen.SpokenFillersGuide.route)
        ),
        AppSectionSearchEntry(
            id = "mimetic_idioms",
            title = "Mimetic & Body Idioms (의성어)",
            subtitle = "두근두근 · 반짝반짝 · 눈이 높다 · 45 entries",
            badge = "Vocabulary",
            keywords = listOf("mimetic", "onomatopoeia", "body idioms", "의성어", "의태어", "두근두근", "반짝반짝", "idioms"),
            colorIndex = 2,
            action = AppSearchAction.NavigateRoute(Screen.MimeticIdiomsGuide.route)
        ),
        AppSectionSearchEntry(
            id = "proverbs",
            title = "Proverbs & Idioms (속담 · 관용어)",
            subtitle = "100 proverbs · 50 idioms · meaning & examples",
            badge = "Vocabulary",
            keywords = listOf("proverb", "proverbs", "idiom", "idioms", "saying", "속담", "관용어", "उखान"),
            colorIndex = 3,
            action = AppSearchAction.NavigateRoute(Screen.Proverbs.route)
        ),
        AppSectionSearchEntry(
            id = "loanwords",
            title = "Loanwords & Konglish (외래어)",
            subtitle = "English-origin words in Korean",
            badge = "Vocabulary",
            keywords = listOf("loanword", "loanwords", "konglish", "foreign words", "english", "외래어"),
            colorIndex = 4,
            action = AppSearchAction.NavigateRoute(Screen.Loanwords.route)
        ),
        AppSectionSearchEntry(
            id = "shortened_words",
            title = "Shortened Words (줄임말)",
            subtitle = "Common Korean contractions & abbreviations",
            badge = "Vocabulary",
            keywords = listOf("shortened", "shortened words", "abbreviation", "contraction", "줄임말"),
            colorIndex = 5,
            action = AppSearchAction.NavigateRoute(Screen.ShortenedWords.route)
        ),
        AppSectionSearchEntry(
            id = "texting_shorthand",
            title = "Texting Shorthand (카톡 줄임말)",
            subtitle = "KakaoTalk chat slang & abbreviations",
            badge = "Vocabulary",
            keywords = listOf("texting", "shorthand", "chat", "kakao", "kakaotalk", "slang", "카톡", "카톡 줄임말", "sms", "ㅋㅋ", "ㅎㅎ"),
            colorIndex = 0,
            action = AppSearchAction.NavigateRoute(Screen.TextingShorthand.route)
        ),
        AppSectionSearchEntry(
            id = "hanja_roots",
            title = "Hanja Word Roots (한자어)",
            subtitle = "Chinese character roots powering Korean vocabulary",
            badge = "Vocabulary",
            keywords = listOf("hanja", "hanja roots", "word roots", "chinese characters", "한자", "한자어", "root"),
            colorIndex = 1,
            action = AppSearchAction.NavigateRoute(Screen.HanjaRoots.route)
        ),
        AppSectionSearchEntry(
            id = "real_life_labels",
            title = "Real-Life Labels & Slips (약 봉투 · 고지서)",
            subtitle = "medicine · pay stub · bills · bank · parcel",
            badge = "Life",
            keywords = listOf("label", "labels", "slips", "medicine", "pay stub", "salary", "bill", "bills", "bank", "parcel", "약 봉투", "고지서", "real life"),
            colorIndex = 2,
            action = AppSearchAction.NavigateRoute(Screen.RealLifeLabels.route)
        ),
        AppSectionSearchEntry(
            id = "safety_signs",
            title = "Safety Signs & Symbols (안전 표지판)",
            subtitle = "268 symbols · KO · EN · NE",
            badge = "Life",
            keywords = listOf("safety", "sign", "signs", "symbol", "symbols", "warning", "danger", "안전", "안전 표지판", "표지판", "workplace"),
            colorIndex = 3,
            action = AppSearchAction.NavigateRoute(Screen.SafetySigns.route)
        ),
        AppSectionSearchEntry(
            id = "helplines",
            title = "Korean Helplines & Scripts (긴급 연락 · 신고)",
            subtitle = "119 · 112 · 1345 · 1350 · offline scripts",
            badge = "Life",
            keywords = listOf("helpline", "helplines", "emergency", "phone", "police", "ambulance", "119", "112", "1345", "1350", "긴급", "신고", "help"),
            colorIndex = 4,
            action = AppSearchAction.NavigateRoute(Screen.Helplines.route)
        )
    )

    // Dynamically include all 10 theme families so searching any theme name switches right to it
    val allEntries: List<AppSectionSearchEntry> by lazy {
        val themeEntries = AppThemes.families.mapIndexed { idx, family ->
            AppSectionSearchEntry(
                id = "theme_${family.id}",
                title = "${family.name} Theme",
                subtitle = family.subtitle,
                badge = "Theme",
                keywords = buildList {
                    add("theme")
                    add("themes")
                    add("color")
                    add("palette")
                    add(family.name.lowercase())
                    add(family.id.replace("_", " "))
                    addAll(family.subtitle.lowercase().split(Regex("[^a-z0-9]+")).filter { it.length >= 3 })
                    if (family.id == "obsidian") {
                        add("default")
                        add("monochrome")
                        add("minimal")
                        add("porcelain")
                        add("black")
                        add("white")
                    }
                },
                colorIndex = idx % 6,
                action = AppSearchAction.SelectThemeFamily(family.id)
            )
        }
        coreEntries + themeEntries
    }

    private val whitespaceRegex = Regex("\\s+")

    fun search(rawQuery: String, limit: Int = 12): List<AppSectionSearchEntry> {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val tokens = q.split(whitespaceRegex).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return emptyList()

        // Match singular/plural seamlessly (e.g. "adverb" <-> "adverbs", "theme" <-> "themes")
        fun tokenMatches(haystack: String, token: String): Boolean {
            if (haystack.contains(token)) return true
            if (token.length >= 4 && token.endsWith("s") && haystack.contains(token.dropLast(1))) return true
            if (token.length >= 3 && !token.endsWith("s") && haystack.contains("${token}s")) return true
            return false
        }

        val scored = mutableListOf<Pair<Int, AppSectionSearchEntry>>()
        for (entry in allEntries) {
            val titleLower = entry.title.lowercase()
            val subLower = entry.subtitle.lowercase()
            val kwJoined = entry.keywords.joinToString(" ")
            val fullHaystack = "$titleLower $subLower $kwJoined"

            val allMatch = tokens.all { tok -> tokenMatches(fullHaystack, tok) }
            if (!allMatch) continue

            val score = when {
                titleLower == q || entry.keywords.any { it == q } -> 1000
                titleLower.startsWith(q) -> 820
                entry.keywords.any { it.startsWith(q) } -> 720
                tokenMatches(titleLower, q) -> 600
                tokens.all { tokenMatches(titleLower, it) } -> 520
                tokens.any { tokenMatches(titleLower, it) } -> 380
                else -> 250
            } + (if (entry.badge == "Button" && (q.contains("theme") || q.contains("dark") || q.contains("light") || q.contains("notif") || q.contains("remind") || q.contains("save") || q.contains("wall"))) 120 else 0) +
                (if (entry.action is AppSearchAction.OpenThemePicker) 80 else 0)

            scored.add(score to entry)
        }

        return scored
            .sortedWith(compareByDescending<Pair<Int, AppSectionSearchEntry>> { it.first }.thenBy { it.second.title })
            .take(limit)
            .map { it.second }
    }
}
