package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.GrammarItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.ExampleSentenceCard
import com.example.ui.components.InteractiveChipGroup

private val TextPrimary = Color(0xFF111111)
private val TextSecondary = Color(0xFF555555)
private val CardBorderColor = Color(0xFFE5E5E5)
private val PillBackground = Color(0xFFF5F5F5)
private val PillBorderColor = Color(0xFFE0E0E0)
private val ChipBackground = Color(0xFFF3F3F3)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarDetailScreen(
    viewModel: GrammarViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentItemState by viewModel.selectedDetailItem.collectAsStateWithLifecycle()
    val item = currentItemState ?: return

    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val handleBack = {
        if (!viewModel.navigateBackInDetailHistory()) {
            onBackClick()
        }
    }
    BackHandler { handleBack() }

    val onChipClicked: (String) -> Unit = { chipText ->
        val opened = viewModel.openLinkedGrammar(chipText, item)
        if (!opened) {
            Toast.makeText(context, "'$chipText' को छुट्टै व्याकरण पृष्ठ उपलब्ध छैन", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "व्याकरण विवरण",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = handleBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleBookmark(item) }) {
                        Icon(
                            imageVector = if (item.isBookmarked) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Bookmark",
                            tint = if (item.isBookmarked) TextPrimary else Color(0xFF888888)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.White)
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorderColor),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    val badgeLabel = if (item.topic.isNotBlank() && item.topic != item.category) {
                        "${item.category} • ${item.topic}"
                    } else {
                        item.category
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(PillBackground)
                            .border(1.dp, PillBorderColor, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = item.koreanWord,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp
                        ),
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = item.primaryNepaliMeaning,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 28.sp
                        ),
                        color = TextPrimary
                    )

                    if (item.primaryEnglishMeaning.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "English: ${item.primaryEnglishMeaning}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Nepali Definition & Breakdown Section
            if (item.primaryNepaliDefinition.isNotEmpty()) {
                Text(
                    text = "नेपाली अर्थ र नियम",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CardBorderColor),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Text(
                        text = item.primaryNepaliDefinition,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 15.sp,
                            lineHeight = 24.sp
                        ),
                        color = TextPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Full Explanation Paragraph
            if (item.explanation.isNotEmpty()) {
                Text(
                    text = "विस्तृत विवरण (Explanation)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CardBorderColor),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Text(
                        text = item.explanation,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 15.sp,
                            lineHeight = 24.sp
                        ),
                        color = TextPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Interactive Synonyms & Antonyms Chips
            if (item.synonyms.isNotEmpty() || item.antonyms.isNotEmpty() || item.allRelatedWords.isNotEmpty()) {
                Text(
                    text = "सम्बन्धित र पर्यायवाची शब्दहरू",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CardBorderColor),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (item.synonyms.isNotEmpty()) {
                            Text(
                                text = "पर्यायवाची (Synonyms):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            InteractiveChipGroup(
                                title = "Synonyms",
                                chips = item.synonyms,
                                onChipClick = onChipClicked,
                                isLinked = { word -> viewModel.isGrammarLinkAvailable(word, item.id) },
                                chipColor = ChipBackground,
                                contentColor = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        if (item.antonyms.isNotEmpty()) {
                            Text(
                                text = "विपरीतार्थी (Antonyms):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            InteractiveChipGroup(
                                title = "Antonyms",
                                chips = item.antonyms,
                                onChipClick = onChipClicked,
                                isLinked = { word -> viewModel.isGrammarLinkAvailable(word, item.id) },
                                chipColor = ChipBackground,
                                contentColor = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        if (item.allRelatedWords.isNotEmpty()) {
                            Text(
                                text = "सम्बन्धित शब्दहरू (Related Words):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            InteractiveChipGroup(
                                title = "Related Words",
                                chips = item.allRelatedWords,
                                onChipClick = onChipClicked,
                                isLinked = { word -> viewModel.isGrammarLinkAvailable(word, item.id) },
                                chipColor = ChipBackground,
                                contentColor = TextPrimary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // Example Sentences Section
            if (item.examples.isNotEmpty()) {
                Text(
                    text = "उदाहरणात्मक वाक्यहरू (Example Sentences)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                item.examples.forEachIndexed { idx, ex ->
                    ExampleSentenceCard(
                        example = ex,
                        index = idx + 1
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}
