package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudyProgressStore
import com.example.data.SurvivalGuidesRepository
import com.example.model.PhraseItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.AppMotionSpecs
import com.example.ui.components.AppSprings
import com.example.ui.components.LocalReduceMotion
import com.example.ui.components.pressScale
import com.example.ui.components.rememberAppHaptics
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

enum class PhraseFlashcardDirection {
    KOREAN_TO_ENGLISH, // Front: Korean, Back: English
    ENGLISH_TO_KOREAN  // Front: English, Back: Korean
}

@Composable
fun PhrasesFlashcardScreen(
    filename: String, // "all" or specific filename
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val appHaptics = rememberAppHaptics()
    val reduceMotion = LocalReduceMotion.current
    val isAllMode = filename.equals("all", ignoreCase = true)
    val isSurvivalAllMode = filename.equals("survival_all", ignoreCase = true)
    val survivalCategoryIdx = if (filename.startsWith("survival_") && !isSurvivalAllMode) {
        filename.removePrefix("survival_").toIntOrNull()
    } else null

    val phrasesList: List<PhraseItem> = remember(filename) {
        when {
            isSurvivalAllMode -> {
                var counter = 1
                SurvivalGuidesRepository.loadCategories(context).flatMap { cat ->
                    cat.scenarios.flatMap { scen ->
                        scen.items.map { p ->
                            PhraseItem(
                                id = counter++,
                                korean = p.korean,
                                english = p.english,
                                nepali = p.nepali
                            )
                        }
                    }
                }
            }
            survivalCategoryIdx != null -> {
                val cat = SurvivalGuidesRepository.loadCategories(context).getOrNull(survivalCategoryIdx)
                var counter = 1
                cat?.scenarios?.flatMap { scen ->
                    scen.items.map { p ->
                        PhraseItem(
                            id = counter++,
                            korean = p.korean,
                            english = p.english,
                            nepali = p.nepali
                        )
                    }
                } ?: emptyList()
            }
            isAllMode -> viewModel.getAllPhrases(includeBadWords = false)
            else -> viewModel.getPhrasesForCategory(filename)
        }
    }

    val categoryTitle = remember(filename) {
        when {
            isSurvivalAllMode -> "All Situations"
            survivalCategoryIdx != null -> {
                SurvivalGuidesRepository.loadCategories(context).getOrNull(survivalCategoryIdx)?.title
                    ?: "Situation"
            }
            isAllMode -> "All Topics"
            else -> viewModel.getPhraseCategories().firstOrNull { it.filename == filename }?.title
                ?: filename.removeSuffix(".json").replace("_", " ")
        }
    }

    val keyPrefix = "fc_phrase_$filename"
    var shuffleSeed by remember(filename) {
        val savedSeed = StudyProgressStore.getLong(context, "${keyPrefix}_seed", 0L)
        val effective = if (savedSeed != 0L) {
            savedSeed
        } else {
            val generated = System.currentTimeMillis()
            StudyProgressStore.putLong(context, "${keyPrefix}_seed", generated)
            generated
        }
        mutableLongStateOf(effective)
    }

    val shuffledDeck = remember(phrasesList, shuffleSeed) {
        if (phrasesList.isEmpty()) emptyList() else phrasesList.shuffled(Random(shuffleSeed))
    }

    var currentIndex by remember(filename) {
        mutableIntStateOf(StudyProgressStore.getInt(context, "${keyPrefix}_idx", 0))
    }
    var lastSwipeForward by remember { mutableStateOf(true) }
    var isMeaningRevealed by remember(filename) {
        mutableStateOf(StudyProgressStore.getBoolean(context, "${keyPrefix}_revealed", false))
    }
    var direction by remember(filename) {
        val savedDir = StudyProgressStore.getString(context, "${keyPrefix}_dir", PhraseFlashcardDirection.KOREAN_TO_ENGLISH.name)
        mutableStateOf(PhraseFlashcardDirection.entries.firstOrNull { it.name == savedDir } ?: PhraseFlashcardDirection.KOREAN_TO_ENGLISH)
    }

    LaunchedEffect(shuffledDeck.size, filename) {
        if (shuffledDeck.isNotEmpty()) {
            val clamped = currentIndex.coerceIn(0, shuffledDeck.lastIndex)
            if (clamped != currentIndex) {
                currentIndex = clamped
                StudyProgressStore.putInt(context, "${keyPrefix}_idx", clamped)
            }
        }
    }

    val safeIndex = currentIndex.coerceIn(0, (shuffledDeck.size - 1).coerceAtLeast(0))
    val currentPhrase: PhraseItem? = shuffledDeck.getOrNull(safeIndex)

    fun nextCard() {
        if (shuffledDeck.isNotEmpty()) {
            appHaptics.tap()
            lastSwipeForward = true
            val next = (safeIndex + 1) % shuffledDeck.size
            currentIndex = next
            isMeaningRevealed = false
            StudyProgressStore.putInt(context, "${keyPrefix}_idx", next)
            StudyProgressStore.putBoolean(context, "${keyPrefix}_revealed", false)
        }
    }

    fun previousCard() {
        if (shuffledDeck.isNotEmpty()) {
            appHaptics.tap()
            lastSwipeForward = false
            val prev = if (safeIndex - 1 < 0) shuffledDeck.size - 1 else safeIndex - 1
            currentIndex = prev
            isMeaningRevealed = false
            StudyProgressStore.putInt(context, "${keyPrefix}_idx", prev)
            StudyProgressStore.putBoolean(context, "${keyPrefix}_revealed", false)
        }
    }

    fun shuffleDeck() {
        appHaptics.tick()
        lastSwipeForward = true
        val newSeed = System.currentTimeMillis() + 1L
        shuffleSeed = newSeed
        currentIndex = 0
        isMeaningRevealed = false
        StudyProgressStore.putLong(context, "${keyPrefix}_seed", newSeed)
        StudyProgressStore.putInt(context, "${keyPrefix}_idx", 0)
        StudyProgressStore.putBoolean(context, "${keyPrefix}_revealed", false)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // Top App Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("phrase_flashcard_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Flashcard: $categoryTitle",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (shuffledDeck.isNotEmpty()) "${safeIndex + 1} of ${shuffledDeck.size} cards" else "Empty deck",
                        fontSize = 12.sp,
                        color = MinimalTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Switch Direction Button
                IconButton(
                    onClick = {
                        val nextDir = if (direction == PhraseFlashcardDirection.KOREAN_TO_ENGLISH) {
                            PhraseFlashcardDirection.ENGLISH_TO_KOREAN
                        } else {
                            PhraseFlashcardDirection.KOREAN_TO_ENGLISH
                        }
                        direction = nextDir
                        isMeaningRevealed = false
                        StudyProgressStore.putString(context, "${keyPrefix}_dir", nextDir.name)
                        StudyProgressStore.putBoolean(context, "${keyPrefix}_revealed", false)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("phrase_flashcard_switch_direction_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "Switch Language Direction",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                // Shuffle button
                IconButton(
                    onClick = { shuffleDeck() },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("phrase_flashcard_shuffle_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Shuffle",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        if (shuffledDeck.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No phrases available in this flashcard deck.",
                    fontSize = 15.sp,
                    color = MinimalTextSecondary
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 580.dp)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Direction Badge
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .padding(bottom = 10.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                val nextDir = if (direction == PhraseFlashcardDirection.KOREAN_TO_ENGLISH) {
                                    PhraseFlashcardDirection.ENGLISH_TO_KOREAN
                                } else {
                                    PhraseFlashcardDirection.KOREAN_TO_ENGLISH
                                }
                                direction = nextDir
                                isMeaningRevealed = false
                                StudyProgressStore.putString(context, "${keyPrefix}_dir", nextDir.name)
                                StudyProgressStore.putBoolean(context, "${keyPrefix}_revealed", false)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (direction == PhraseFlashcardDirection.KOREAN_TO_ENGLISH) {
                                    "🇰🇷 Korean  ➔  🇬🇧 English (Click to flip mode)"
                                } else {
                                    "🇬🇧 English  ➔  🇰🇷 Korean (Click to flip mode)"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 2,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Interactive Flashcard Card with finger-tracking horizontal swipe
                    val flashcardInteraction = remember { MutableInteractionSource() }
                    val cardDragX = remember(safeIndex, direction) { Animatable(0f) }
                    val swipeThresholdPx = with(density) { 88.dp.toPx() }
                    val tiltRangePx = with(density) { 320.dp.toPx() }

                    AnimatedContent(
                        targetState = Pair(safeIndex, direction),
                        transitionSpec = {
                            AppMotionSpecs.cardSwapTransform(
                                forward = lastSwipeForward,
                                reduceMotion = reduceMotion
                            )
                        },
                        label = "phrase_flashcard_swap",
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) { (cardIdx, cardDir) ->
                        val activePhrase = shuffledDeck.getOrNull(cardIdx) ?: currentPhrase
                        Card(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    translationX = cardDragX.value
                                    if (!reduceMotion) {
                                        val progress = (cardDragX.value / tiltRangePx).coerceIn(-1f, 1f)
                                        rotationZ = progress * 5.5f
                                        val scale = 1f - abs(progress) * 0.03f
                                        scaleX = scale
                                        scaleY = scale
                                    }
                                }
                                .pointerInput(cardIdx, cardDir, shuffledDeck.size, reduceMotion) {
                                    if (shuffledDeck.size <= 1) return@pointerInput
                                    val tracker = VelocityTracker()
                                    detectHorizontalDragGestures(
                                        onDragStart = { tracker.resetTracking() },
                                        onDragCancel = {
                                            scope.launch {
                                                if (reduceMotion) cardDragX.snapTo(0f)
                                                else cardDragX.animateTo(0f, AppSprings.cardDragRelease)
                                            }
                                        },
                                        onDragEnd = {
                                            val vx = tracker.calculateVelocity().x
                                            val offset = cardDragX.value
                                            when {
                                                offset < -swipeThresholdPx || vx < -650f -> nextCard()
                                                offset > swipeThresholdPx || vx > 650f -> previousCard()
                                                else -> scope.launch {
                                                    if (reduceMotion) cardDragX.snapTo(0f)
                                                    else cardDragX.animateTo(0f, AppSprings.cardDragRelease)
                                                }
                                            }
                                        },
                                        onHorizontalDrag = { change, dragAmount ->
                                            change.consume()
                                            tracker.addPosition(change.uptimeMillis, change.position)
                                            scope.launch {
                                                cardDragX.snapTo(cardDragX.value + dragAmount)
                                            }
                                        }
                                    )
                                }
                                .pressScale(flashcardInteraction, pressedScale = 0.985f)
                                .clip(RoundedCornerShape(24.dp))
                                .clickable(
                                    interactionSource = flashcardInteraction,
                                    indication = LocalIndication.current
                                ) {
                                    appHaptics.tick()
                                    val nextRev = !isMeaningRevealed
                                    isMeaningRevealed = nextRev
                                    StudyProgressStore.putBoolean(context, "${keyPrefix}_revealed", nextRev)
                                }
                                .testTag("phrase_flashcard_main_card"),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Top row inside card: Category & Audio
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Card #${cardIdx + 1}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MinimalTextMuted
                                    )

                                    activePhrase?.let { p ->
                                        IconButton(
                                            onClick = { viewModel.speakKorean(p.korean) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.VolumeUp,
                                                contentDescription = "Speak Korean",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }

                                // Middle: Prompt (Front)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                ) {
                                    Text(
                                        text = if (cardDir == PhraseFlashcardDirection.KOREAN_TO_ENGLISH) {
                                            activePhrase?.korean ?: ""
                                        } else {
                                            activePhrase?.english ?: ""
                                        },
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        color = if (cardDir == PhraseFlashcardDirection.KOREAN_TO_ENGLISH) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 34.sp
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (cardDir == PhraseFlashcardDirection.KOREAN_TO_ENGLISH) "Korean Phrase" else "English Meaning",
                                        fontSize = 12.sp,
                                        color = MinimalTextSecondary
                                    )
                                }

                                // Revealed Answer Section (Back)
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)
                                    Spacer(modifier = Modifier.height(14.dp))

                                    AnimatedVisibility(
                                        visible = isMeaningRevealed,
                                        enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                                        exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = if (cardDir == PhraseFlashcardDirection.KOREAN_TO_ENGLISH) {
                                                    activePhrase?.english ?: ""
                                                } else {
                                                    activePhrase?.korean ?: ""
                                                },
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                color = if (cardDir == PhraseFlashcardDirection.KOREAN_TO_ENGLISH) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
                                                lineHeight = 28.sp
                                            )
                                            val nepaliMeaning = activePhrase?.nepali.orEmpty()
                                            if (nepaliMeaning.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = nepaliMeaning,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    textAlign = TextAlign.Center,
                                                    color = MinimalTextSecondary,
                                                    lineHeight = 21.sp
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = if (cardDir == PhraseFlashcardDirection.KOREAN_TO_ENGLISH) {
                                                    if (nepaliMeaning.isNotBlank()) "English & Nepali Meaning" else "English Meaning"
                                                } else "Korean Sentence",
                                                fontSize = 11.sp,
                                                color = MinimalTextSecondary
                                            )
                                        }
                                    }

                                    AnimatedVisibility(
                                        visible = !isMeaningRevealed,
                                        enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                                        exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
                                    ) {
                                        Text(
                                            text = "👆 कार्ड थिचेर अर्थ हेर्नुहोस् (Tap to flip)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Bottom Controls: Prev, Flip, Next
                    val prevInteraction = remember { MutableInteractionSource() }
                    val flipInteraction = remember { MutableInteractionSource() }
                    val nextInteraction = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { previousCard() },
                            interactionSource = prevInteraction,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .pressScale(prevInteraction, pressedScale = 0.96f)
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Prev", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        Button(
                            onClick = {
                                val nextRev = !isMeaningRevealed
                                isMeaningRevealed = nextRev
                                StudyProgressStore.putBoolean(context, "${keyPrefix}_revealed", nextRev)
                            },
                            interactionSource = flipInteraction,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .defaultMinSize(minHeight = 48.dp)
                                .pressScale(flipInteraction, pressedScale = 0.96f)
                        ) {
                            Text(if (isMeaningRevealed) "Hide" else "Reveal", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        Button(
                            onClick = { nextCard() },
                            interactionSource = nextInteraction,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .pressScale(nextInteraction, pressedScale = 0.96f)
                        ) {
                            Text("Next", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
