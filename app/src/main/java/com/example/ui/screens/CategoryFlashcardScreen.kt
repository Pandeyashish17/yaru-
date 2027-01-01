package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StudyProgressStore
import com.example.model.VocabularyWord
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

enum class FlashcardDirection {
    KOREAN_TO_NEPALI, // See Korean, guess Nepali
    NEPALI_TO_KOREAN  // See Nepali, guess Korean
}

@Composable
fun CategoryFlashcardScreen(
    categoryId: String,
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
    val allWords by viewModel.allVocabularyWords.collectAsStateWithLifecycle()
    val category = viewModel.vocabularyCategories.firstOrNull { it.id == categoryId }

    val categoryWords = remember(allWords, categoryId) {
        allWords.filter { it.categoryId == categoryId }
    }

    val keyPrefix = "fc_word_$categoryId"
    var shuffleSeed by remember(categoryId) {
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

    val shuffledDeck = remember(categoryWords, shuffleSeed) {
        if (categoryWords.isEmpty()) emptyList() else categoryWords.shuffled(Random(shuffleSeed))
    }

    var currentIndex by remember(categoryId) {
        mutableIntStateOf(StudyProgressStore.getInt(context, "${keyPrefix}_idx", 0))
    }
    var lastSwipeForward by remember { mutableStateOf(true) }
    var isMeaningRevealed by remember(categoryId) {
        mutableStateOf(StudyProgressStore.getBoolean(context, "${keyPrefix}_revealed", false))
    }
    var direction by remember(categoryId) {
        val savedDir = StudyProgressStore.getString(context, "${keyPrefix}_dir", FlashcardDirection.KOREAN_TO_NEPALI.name)
        mutableStateOf(FlashcardDirection.entries.firstOrNull { it.name == savedDir } ?: FlashcardDirection.KOREAN_TO_NEPALI)
    }

    LaunchedEffect(shuffledDeck.size, categoryId) {
        if (shuffledDeck.isNotEmpty()) {
            val clamped = currentIndex.coerceIn(0, shuffledDeck.lastIndex)
            if (clamped != currentIndex) {
                currentIndex = clamped
                StudyProgressStore.putInt(context, "${keyPrefix}_idx", clamped)
            }
        }
    }

    val safeIndex = currentIndex.coerceIn(0, (shuffledDeck.size - 1).coerceAtLeast(0))
    val currentWord: VocabularyWord? = shuffledDeck.getOrNull(safeIndex)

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
        // Minimal Top Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 18.dp, start = 14.dp, end = 14.dp, bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("flashcard_back_btn")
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
                                text = category?.let { "${it.koreanTitle} Flashcards" } ?: "Flashcards",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${category?.englishTitle ?: ""} • ${shuffledDeck.size} cards",
                                fontSize = 12.sp,
                                color = MinimalTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { shuffleDeck() },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("flashcard_shuffle_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Shuffle",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Direction Toggle Switch: [ Korean ➔ Nepali ] / [ Nepali ➔ Korean ]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                val nextDir = if (direction == FlashcardDirection.KOREAN_TO_NEPALI) {
                                    FlashcardDirection.NEPALI_TO_KOREAN
                                } else {
                                    FlashcardDirection.KOREAN_TO_NEPALI
                                }
                                direction = nextDir
                                isMeaningRevealed = false
                                StudyProgressStore.putString(context, "${keyPrefix}_dir", nextDir.name)
                                StudyProgressStore.putBoolean(context, "${keyPrefix}_revealed", false)
                            }
                            .testTag("flashcard_toggle_direction")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (direction == FlashcardDirection.KOREAN_TO_NEPALI)
                                    "Mode: Korean ➔ Nepali (Tap to switch)"
                                else
                                    "Mode: Nepali ➔ Korean (Tap to switch)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        // Main Flashcard Body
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
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Card Counter
                Text(
                    text = if (shuffledDeck.isNotEmpty()) "Card ${safeIndex + 1} of ${shuffledDeck.size}" else "0 cards",
                    fontSize = 13.sp,
                    color = MinimalTextSecondary,
                    fontWeight = FontWeight.Medium
                )

                // Flashcard Box with finger-tracking horizontal swipe gesture
                if (currentWord != null) {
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
                        label = "category_flashcard_swap",
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 12.dp)
                    ) { (cardIdx, cardDir) ->
                        val activeWord = shuffledDeck.getOrNull(cardIdx) ?: currentWord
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
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                if (cardDir == FlashcardDirection.KOREAN_TO_NEPALI) {
                                    // MODE 1: Show Korean -> Guess Nepali
                                    Text(
                                        text = activeWord.koreanRaw,
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 38.sp
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    IconButton(
                                        onClick = { viewModel.speakKorean(activeWord.koreanRaw) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("flashcard_speak_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VolumeUp,
                                            contentDescription = "Listen",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(20.dp))

                                    AnimatedVisibility(
                                        visible = !isMeaningRevealed,
                                        enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                                        exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                appHaptics.tick()
                                                isMeaningRevealed = true
                                                StudyProgressStore.putBoolean(context, "${keyPrefix}_revealed", true)
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("flashcard_reveal_btn"),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = MaterialTheme.colorScheme.onSurface
                                            ),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Text(
                                                text = "Show Meaning (अर्थ हेर्नुहोस्)",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                    AnimatedVisibility(
                                        visible = isMeaningRevealed,
                                        enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                                        exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = activeWord.nepaliMeaning,
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            Text(
                                                text = activeWord.englishMeaning,
                                                fontSize = 16.sp,
                                                color = MinimalTextSecondary,
                                                textAlign = TextAlign.Center
                                            )

                                            if (activeWord.notes.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                    text = "ℹ️ ${activeWord.notes}",
                                                    fontSize = 12.sp,
                                                    color = MinimalTextMuted,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    // MODE 2: Show Nepali -> Guess Korean
                                    Text(
                                        text = activeWord.nepaliMeaning,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = activeWord.englishMeaning,
                                        fontSize = 15.sp,
                                        color = MinimalTextSecondary,
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(modifier = Modifier.height(24.dp))

                                    AnimatedVisibility(
                                        visible = !isMeaningRevealed,
                                        enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                                        exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                appHaptics.tick()
                                                isMeaningRevealed = true
                                                StudyProgressStore.putBoolean(context, "${keyPrefix}_revealed", true)
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("flashcard_reveal_btn"),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                contentColor = MaterialTheme.colorScheme.onSurface
                                            ),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                        ) {
                                            Text(
                                                text = "Show Korean Word (कोरियन शब्द)",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                    AnimatedVisibility(
                                        visible = isMeaningRevealed,
                                        enter = AppMotionSpecs.expandFadeIn(reduceMotion),
                                        exit = AppMotionSpecs.shrinkFadeOut(reduceMotion)
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = activeWord.koreanRaw,
                                                fontSize = 32.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Center
                                            )

                                            Spacer(modifier = Modifier.height(10.dp))

                                            IconButton(
                                                onClick = { viewModel.speakKorean(activeWord.koreanRaw) },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.VolumeUp,
                                                    contentDescription = "Listen",
                                                    tint = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }

                                            if (activeWord.notes.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "ℹ️ ${activeWord.notes}",
                                                    fontSize = 12.sp,
                                                    color = MinimalTextMuted,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No words in this category", color = MinimalTextSecondary)
                    }
                }

                // Bottom Navigation Buttons: Previous & Next
                val prevInteraction = remember { MutableInteractionSource() }
                val nextInteraction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = { previousCard() },
                        interactionSource = prevInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .pressScale(prevInteraction, pressedScale = 0.96f)
                            .testTag("flashcard_prev_btn"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Text("Previous", fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    Button(
                        onClick = { nextCard() },
                        interactionSource = nextInteraction,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .pressScale(nextInteraction, pressedScale = 0.96f)
                            .testTag("flashcard_next_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Next (अर्को)", fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
