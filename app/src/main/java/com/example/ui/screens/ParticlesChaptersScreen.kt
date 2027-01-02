package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ParticlesGuideLoader
import com.example.data.StudyProgressStore
import com.example.data.TenseChapter
import com.example.data.TenseGuide
import com.example.ui.GrammarViewModel
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.theme.LocalExtendedColors
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class CoreParticleRef(
    val particle: String,
    val labelNepali: String,
    val exampleKorean: String,
    val exampleNepali: String
)

private val CORE_PARTICLES = listOf(
    CoreParticleRef("은 / 는", "विषय (Topic)", "저는 학생이에요.", "म विद्यार्थी हुँ।"),
    CoreParticleRef("이 / 가", "कर्ता (Subject)", "친구가 와요.", "साथी आउँछ।"),
    CoreParticleRef("을 / 를", "कर्म (Object)", "밥을 먹어요.", "खाना खान्छु।"),
    CoreParticleRef("에", "हुनु / गन्तव्य / समय", "학교에 가요.", "विद्यालय जान्छु।"),
    CoreParticleRef("에서", "काम हुने ठाउँ / बाट", "학교에서 공부해요.", "विद्यालयमा पढ्छु।"),
    CoreParticleRef("에게 / 한테 / 께", "व्यक्तिलाई (To)", "친구에게 줘요.", "साथीलाई दिन्छु।"),
    CoreParticleRef("도 / 만", "पनि / मात्र", "저도 가요.", "म पनि जान्छु।"),
    CoreParticleRef("부터 / 까지", "देखि / सम्म", "9시부터 5시까지.", "९ बजेदेखि ५ बजेसम्म।"),
    CoreParticleRef("으로 / 로", "दिशा / माध्यम", "버스로 가요.", "बसमा जान्छु।")
)

@Composable
fun ParticlesChaptersScreen(
    viewModel: GrammarViewModel,
    onSelectChapter: (Int) -> Unit,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val guide by produceState<TenseGuide?>(initialValue = null, context) {
        value = withContext(Dispatchers.IO) {
            ParticlesGuideLoader.loadGuide(context)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 8.dp, end = 8.dp, top = 12.dp, bottom = 10.dp),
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
                            .testTag("particles_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "조사",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${guide?.chapters?.size ?: 41} Parts · नेपाली व्याख्या र उदाहरण",
                            fontSize = 11.5.sp,
                            color = MinimalTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val summaryText = buildString {
                                appendLine("कोरियन मुख्य कणहरू (조사):")
                                CORE_PARTICLES.forEach {
                                    appendLine("• ${it.particle} (${it.labelNepali}) → ${it.exampleKorean} (${it.exampleNepali})")
                                }
                            }.trimEnd()
                            clipboardManager.setText(AnnotatedString(summaryText))
                            Toast.makeText(context, "Copied particles summary!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("particles_copy_summary_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy particles summary",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onNavigateToSearch,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("particles_search_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        val loadedGuide = guide
        if (loadedGuide == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        } else {
            val lastChapterIdx = StudyProgressStore.getInt(context, "particles_last_chapter", -1)
            val resumeChapter = loadedGuide.chapters.getOrNull(lastChapterIdx)
            val listState = rememberPersistentLazyListState(
                key = "particles_chapters",
                isReady = loadedGuide.chapters.isNotEmpty(),
                itemCount = loadedGuide.chapters.size + 4
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (resumeChapter != null) {
                        item(key = "particles_resume") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .depthScrollEffect(listState, "particles_resume")
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectChapter(resumeChapter.index) }
                                    .testTag("particles_resume_btn")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Continue Reading · ${resumeChapter.badge}",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = resumeChapter.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            lineHeight = 19.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Continue reading",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    item(key = "particles_hero") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .depthScrollEffect(listState, "particles_hero"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = loadedGuide.koreanSubtitle,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = loadedGuide.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    lineHeight = 22.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = loadedGuide.nepaliSubtitle,
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }

                    item(key = "particles_quick_ref") {
                        Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "particles_quick_ref")) {
                            QuickParticlesReferenceCard(onSpeak = { viewModel.speakKorean(it) })
                        }
                    }

                    item(key = "particles_parts_label") {
                        Text(
                            text = "Parts (${loadedGuide.chapters.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier
                                .depthScrollEffect(listState, "particles_parts_label")
                                .padding(top = 6.dp, bottom = 2.dp)
                        )
                    }

                    items(loadedGuide.chapters, key = { it.index }) { chapter ->
                        Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, chapter.index)) {
                            ParticlesChapterCard(
                                chapter = chapter,
                                onClick = { onSelectChapter(chapter.index) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickParticlesReferenceCard(onSpeak: (String) -> Unit) {
    val ext = LocalExtendedColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "मुख्य कणहरू (Quick Reference)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))

            CORE_PARTICLES.forEachIndexed { idx, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (idx % 2 == 1) ext.alternatingRow else MaterialTheme.colorScheme.surface,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onSpeak(row.exampleKorean) }
                        .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${row.particle} · ${row.labelNepali}",
                            fontSize = 12.sp,
                            color = MinimalTextSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = row.exampleKorean,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "— ${row.exampleNepali}",
                                fontSize = 12.5.sp,
                                color = MinimalTextSecondary
                            )
                        }
                    }

                    IconButton(
                        onClick = { onSpeak(row.exampleKorean) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Speak ${row.exampleKorean}",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (idx < CORE_PARTICLES.lastIndex) {
                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.5.dp)
                }
            }
        }
    }
}

@Composable
private fun ParticlesChapterCard(
    chapter: TenseChapter,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("particles_chapter_card_${chapter.index}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MinimalBorder),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${chapter.index + 1}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapter.badge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MinimalTextMuted
                    )
                    Text(
                        text = chapter.title,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (chapter.preview.isNotBlank() && chapter.preview != chapter.title) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = chapter.preview,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = MinimalTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open ${chapter.badge}",
                tint = MinimalTextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
