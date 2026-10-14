package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import android.widget.Toast
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GrammarViewModel
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

data class CounterItem(
    val id: String,
    val number: Int,
    val unit: String,
    val title: String,
    val category: String, // "Sino-Korean" or "Native Korean"
    val ruleDescription: String,
    val forms: List<String>,
    val examples: List<Pair<String, String>>, // Korean to English/Nepali
    val specialNote: String = ""
)

@Composable
fun KoreanCountersScreen(
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Sino-Korean, 1: Native Korean, 2: Quick Map & Rules
    var searchQuery by remember { mutableStateOf("") }

    val sinoCounters = remember { getSinoKoreanCounters() }
    val nativeCounters = remember { getNativeKoreanCounters() }

    val currentList = when (selectedTab) {
        0 -> sinoCounters
        1 -> nativeCounters
        else -> sinoCounters + nativeCounters
    }

    val filteredList = remember(currentList, searchQuery, selectedTab) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            currentList
        } else {
            currentList.filter { item ->
                item.unit.lowercase().contains(q) ||
                item.title.lowercase().contains(q) ||
                item.ruleDescription.lowercase().contains(q) ||
                item.specialNote.lowercase().contains(q) ||
                item.forms.any { it.lowercase().contains(q) } ||
                item.examples.any { ex ->
                    ex.first.lowercase().contains(q) || ex.second.lowercase().contains(q)
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 10.dp)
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
                            modifier = Modifier.testTag("counters_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Column {
                            Text(
                                text = "काउन्टर (Counters / 단위 명사)",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Sino-Korean (한자어) & Native Korean (고유어)",
                                fontSize = 12.sp,
                                color = MinimalTextSecondary
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val context = LocalContext.current
                        val clipboardManager = LocalClipboardManager.current
                        IconButton(
                            onClick = {
                                val text = currentList.joinToString("\n\n") { item ->
                                    "${item.unit} (${item.title})\nनियम: ${item.ruleDescription}\nरुपहरू: ${item.forms.joinToString(", ")}\nउदाहरणहरू:\n" +
                                            item.examples.joinToString("\n") { "• ${it.first} : ${it.second}" }
                                }
                                clipboardManager.setText(AnnotatedString(text))
                                Toast.makeText(context, "Copied counters!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(38.dp).testTag("counters_copy_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy counters",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = onNavigateToSearch,
                            modifier = Modifier.size(38.dp)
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

                Spacer(modifier = Modifier.height(10.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Search counter (분, 초, 개, 명, 자루, 대...)",
                            fontSize = 14.sp,
                            color = MinimalTextMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MinimalTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = MinimalTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MinimalBorder
                    ),
                    singleLine = true
                )
            }
        }

        // Tabs
        val tabs = listOf(
            "1. Sino-Korean (한자어 수 - 23)",
            "2. Native Korean (고유어 수 - 30)",
            "3. Quick Map & Rules (नियमहरू)"
        )

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 16.dp,
            divider = { HorizontalDivider(color = MinimalBorderSubtle) },
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        ) {
            tabs.forEachIndexed { index, tabTitle ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = tabTitle,
                            fontSize = 13.sp,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == index) MaterialTheme.colorScheme.primary else MinimalTextSecondary
                        )
                    }
                )
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        // Tab Content
        if (selectedTab == 2) {
            QuickMapAndRulesSection(onSpeak = { viewModel.speakKorean(it) })
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header Banner for Category
                item(key = "category_info_banner") {
                    if (selectedTab == 0) {
                        SinoHeaderBanner()
                    } else {
                        NativeHeaderBanner()
                    }
                }

                if (filteredList.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "कुनै पनि काउन्टर भेटिएन",
                                fontSize = 14.sp,
                                color = MinimalTextSecondary
                            )
                        }
                    }
                } else {
                    items(filteredList, key = { it.id }) { item ->
                        CounterCard(
                            item = item,
                            searchQuery = searchQuery,
                            onSpeak = { viewModel.speakKorean(it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SinoHeaderBanner() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "📌 Sino-Korean Numbers (한자어 수: 일, 이, 삼, 사...)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "सामान्यतया मिनेट, सेकेन्ड, महिनाको अवधि, मिति/गते, साल, तल्ला, कोठा नं, बस/ट्रेन नं, फोन नम्बर, तौल (kg/g), लम्बाइ (m/km), तापक्रम (°C), प्रतिशत (%), पैसा (원), गणित तथा नम्बरिङमा प्रयोग गरिन्छ।",
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun NativeHeaderBanner() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "📌 Native Korean Numbers (고유어 수: 하나, 둘, 셋, 넷...)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "⚠️ काउन्टरको अगाडि आउँदा रूपान्तरण नियम:\n• 하나 → 한   • 둘 → 두   • 셋 → 세   • 넷 → 네   • 스물 → 스무\nदैनिक वस्तु, मानिस, जनावर, कप, बोतल, किताब, पाना, मेसिन, जोडा, कपडा, फूल, रूख, घर, कचौरा, टुक्रा, झोला, डिब्बा, घण्टा (시), उमेर (살) गन्न प्रयोग हुन्छ।",
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CounterCard(
    item: CounterItem,
    searchQuery: String,
    onSpeak: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, MinimalBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Number + Unit Title + Speaker Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${item.number}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        val displayTitle = remember(item.title) {
                            item.title.replace(Regex("^\\d+\\.\\s*"), "")
                        }
                        HighlightedText(
                            text = displayTitle,
                            query = searchQuery,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            defaultColor = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.ruleDescription,
                            fontSize = 12.sp,
                            color = MinimalTextSecondary
                        )
                    }
                }

                IconButton(
                    onClick = { onSpeak(item.unit) },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Speak unit",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(8.dp))

            // Counting Forms Pill Box
            if (item.forms.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MinimalBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(
                            text = "गन्ने तरिका (Counting Pattern):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        item.forms.forEach { form ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val clean = form.substringBefore("→").trim()
                                        onSpeak(clean)
                                    }
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                HighlightedText(
                                    text = form,
                                    query = searchQuery,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    defaultColor = MaterialTheme.colorScheme.onSurface
                                )
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Pronounce",
                                    tint = MinimalTextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Examples Section
            if (item.examples.isNotEmpty()) {
                Text(
                    text = "उदाहरणहरू (Examples):",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MinimalTextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                item.examples.forEach { (koreanEx, translation) ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MinimalBorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clickable { onSpeak(koreanEx) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                HighlightedText(
                                    text = koreanEx,
                                    query = searchQuery,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    defaultColor = MaterialTheme.colorScheme.onSurface
                                )
                                HighlightedText(
                                    text = "→ $translation",
                                    query = searchQuery,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Normal,
                                    defaultColor = MinimalTextSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Pronounce",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Special Note (like age 20세 vs 20살, or hours vs minutes)
            if (item.specialNote.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFFF9C4).copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, Color(0xFFFFD54F)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.specialNote,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        color = Color(0xFF5D4037),
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickMapAndRulesSection(onSpeak: (String) -> Unit) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // Golden Rule Card: Hours vs Minutes
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "⭐ सुनौलो नियम: समय (Hours & Minutes)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• घण्टा (Hours) = Native Korean (고유어) + 시\n• मिनेट (Minutes) = Sino-Korean (한자어) + 분\n• सेकेन्ड (Seconds) = Sino-Korean (한자어) + 초",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "उदाहरण:\n• 1시 10분 = 한 시 십 분 (१ बजेर १० मिनेट)\n• 3시 30분 = 세 시 삼십 분 (वा 세 시 반 - साढे ३ बजे)",
                        fontSize = 12.sp,
                        color = MinimalTextSecondary
                    )
                }
            }
        }

        item {
            // Age Rule: 세 vs 살
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MinimalBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "👥 उमेर (Age Rule): 세 vs 살",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "• सामान्य कुराकानी (Everyday): Native Korean + 살\n  - 20살 → 스무 살\n  - 25살 → 스물다섯 살\n• औपचारिक / लिखित (Official/Formal): Sino-Korean + 세\n  - 20세 → 이십 세\n  - 18세 이상 → 18 years or older",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item {
            // Quick Map Summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MinimalBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "📋 QUICK SHAPE / TYPE MAP (द्रुत रूपरेखा)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val quickMap = listOf(
                        Pair("General ordinary object", "개 (사과 한 개)"),
                        Pair("People (सामान्य मानिस)", "명 / 사람 (학생 두 명 / 두 사람)"),
                        Pair("Respectful people (मान्यजन)", "분 (선생님 두 분)"),
                        Pair("Animals (जनावर/चरा/माछा)", "마리 (고양이 세 마리)"),
                        Pair("Books / volumes (किताब/कापी)", "권 (책 두 권)"),
                        Pair("Flat / thin objects (कागज/टिकट/पाना)", "장 (종이 두 장)"),
                        Pair("Long / thin handheld (कलम/सलाई/हातहतियार)", "자루 (연필 두 자루 / 톱 세 자루)"),
                        Pair("Machines / vehicles (गाडी/मेसिन/उपकरण)", "대 (자동차 두 대 / 컴퓨터 세 대)"),
                        Pair("Separate buildings / structural units", "동 (비닐하우스 두 동 / 101동)"),
                        Pair("Pairs (जोडा: जुत्ता/मोजा/पन्जा)", "켤레 (신발 한 켤레 / 양말 두 켤레)"),
                        Pair("Clothing outfits (कपडाको सेट)", "벌 (옷 한 벌 / 정장 두 벌)"),
                        Pair("Flowers (फूलको थुङ्गा)", "송이 (장미 한 송이)"),
                        Pair("Trees / plants (रूख/बिरुवा)", "그루 (나무 두 그루)"),
                        Pair("Houses / structures (घर)", "채 (집 한 채 / 한옥 세 채)"),
                        Pair("Bowls / servings (कचौरा/थाली)", "그릇 (밥 한 그릇 / 라면 두 그릇)"),
                        Pair("Pieces / slices (टुक्रा)", "조각 (케이크 두 조각 / 피자 세 조각)"),
                        Pair("Bags / packets (झोला/प्याकेट)", "봉지 (과자 두 봉지 / 라면 세 봉지)"),
                        Pair("Cartons / packs (कार्टुन/प्याक)", "팩 (우유 한 팩 / 주스 두 팩)"),
                        Pair("Cans (क्यान)", "캔 (콜라 한 캔 / 음료수 세 캔)"),
                        Pair("Boxes (बाकस/पेटी)", "상자 (사과 한 상자)"),
                        Pair("Containers / tubs (ठूलो डिब्बा/ड्रम)", "통 (김치 한 통 / 페인트 세 통)"),
                        Pair("Trays / flat units (ट्रे/ब्लक)", "판 (달걀 한 판 / 두부 두 판)"),
                        Pair("Months as a period (महिना अवधि)", "달 (한 달 동안)"),
                        Pair("Number of times (पटक/चोटी)", "번 (한 번 해 보세요)"),
                        Pair("Clock hours (घण्टा बजे)", "시 (세 시에 만나요)"),
                        Pair("Age (उमेर वर्ष)", "살 (스무 살)"),
                        Pair("Types / kinds (प्रकार/किसिम)", "가지 (두 가지 방법)")
                    )

                    quickMap.forEach { (cat, counter) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = cat, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1.2f))
                            Text(text = counter, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1.1f))
                        }
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.5.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun HighlightedText(
    text: String,
    query: String,
    fontSize: androidx.compose.ui.unit.TextUnit,
    fontWeight: FontWeight,
    defaultColor: Color,
    modifier: Modifier = Modifier
) {
    val q = query.trim()
    if (q.isEmpty() || !text.contains(q, ignoreCase = true)) {
        Text(
            text = text,
            fontSize = fontSize,
            fontWeight = fontWeight,
            color = defaultColor,
            lineHeight = (fontSize.value * 1.3f).sp,
            modifier = modifier
        )
        return
    }

    val annotated = buildAnnotatedString {
        val lowerText = text.lowercase()
        val lowerQuery = q.lowercase()
        var startIndex = 0

        while (startIndex < text.length) {
            val matchIndex = lowerText.indexOf(lowerQuery, startIndex)
            if (matchIndex == -1) {
                append(text.substring(startIndex))
                break
            } else {
                if (matchIndex > startIndex) {
                    append(text.substring(startIndex, matchIndex))
                }
                withStyle(
                    SpanStyle(
                        background = Color(0xFFFFE082),
                        color = Color(0xFF000000),
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(text.substring(matchIndex, matchIndex + q.length))
                }
                startIndex = matchIndex + q.length
            }
        }
    }

    Text(
        text = annotated,
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = defaultColor,
        lineHeight = (fontSize.value * 1.3f).sp,
        modifier = modifier
    )
}

// ==========================================
// DATA DEFINITIONS: 23 Sino-Korean Counters
// ==========================================
private fun getSinoKoreanCounters(): List<CounterItem> {
    return listOf(
        CounterItem(
            id = "sino_1",
            number = 1,
            unit = "분",
            title = "1. Minutes — 분 (मिनेट)",
            category = "Sino-Korean",
            ruleDescription = "Minutes use Sino-Korean numbers.",
            forms = listOf("1분 → 일 분", "10분 → 십 분"),
            examples = listOf(
                "10분 걸려요." to "It takes 10 minutes (१० मिनेट लाग्छ)",
                "5분만 기다려 주세요." to "Please wait just 5 minutes (कृपया ५ मिनेट पर्खनुहोस्)"
            )
        ),
        CounterItem(
            id = "sino_2",
            number = 2,
            unit = "초",
            title = "2. Seconds — 초 (सेकेन्ड)",
            category = "Sino-Korean",
            ruleDescription = "Seconds use Sino-Korean numbers.",
            forms = listOf("1초 → 일 초", "30초 → 삼십 초"),
            examples = listOf(
                "10초만 기다려 주세요." to "Please wait 10 seconds (१० सेकेन्ड पर्खनुहोस्)",
                "5초 후에 시작해요." to "We start in 5 seconds (५ सेकेन्डपछि सुरु हुन्छ)"
            )
        ),
        CounterItem(
            id = "sino_3",
            number = 3,
            unit = "개월",
            title = "3. Months as a duration — 개월 (महिनाको अवधि)",
            category = "Sino-Korean",
            ruleDescription = "When talking about a period/duration of months, use Sino-Korean numbers.",
            forms = listOf("1개월 → 일 개월", "6개월 → 육 개월"),
            examples = listOf(
                "6개월 동안 공부했어요." to "I studied for 6 months (मैले ६ महिना अध्ययन गरेँ)",
                "3개월 후에 만나요." to "Let's meet after 3 months (३ महिनापछि भेटौँ)"
            )
        ),
        CounterItem(
            id = "sino_4",
            number = 4,
            unit = "일",
            title = "4. Dates — 일 (गते / मिति / दिन)",
            category = "Sino-Korean",
            ruleDescription = "Dates use Sino-Korean numbers.",
            forms = listOf("1일 → 일일", "5일 → 오일", "15일 → 십오일", "25일 → 이십오일"),
            examples = listOf(
                "5월 10일" to "May 10 (मे १०)",
                "10월 7일" to "October 7 (अक्टोबर ७)"
            )
        ),
        CounterItem(
            id = "sino_5",
            number = 5,
            unit = "월",
            title = "5. Months — 월 (क्यालेन्डर महिना)",
            category = "Sino-Korean",
            ruleDescription = "Calendar months use Sino-Korean numbers (6월 = 유월, 10월 = 시월).",
            forms = listOf("1월 → 일월 (January)", "3월 → 삼월 (March)", "10월 → 시월 (October)", "12월 → 십이월 (December)"),
            examples = listOf(
                "3월에 시작해요." to "It starts in March (मार्चमा सुरु हुन्छ)",
                "12월에 한국에 가요." to "I go to Korea in December (डिसेम्बरमा कोरिया जान्छु)"
            )
        ),
        CounterItem(
            id = "sino_6",
            number = 6,
            unit = "년",
            title = "6. Years — 년 (वर्ष / साल)",
            category = "Sino-Korean",
            ruleDescription = "Years use Sino-Korean numbers.",
            forms = listOf("2026년 → 이천이십육 년", "2027년 → 이천이십칠 년"),
            examples = listOf(
                "2026년에 졸업했어요." to "I graduated in 2026 (सन् २०२६ मा स्नातक गरेँ)",
                "2027년에 한국에 갈 거예요." to "I will go to Korea in 2027 (सन् २०२७ मा कोरिया जानेछु)"
            )
        ),
        CounterItem(
            id = "sino_7",
            number = 7,
            unit = "세",
            title = "7. Age (Formal/Official) — 세 (वर्ष उमेर)",
            category = "Sino-Korean",
            ruleDescription = "Formal, official, or written age uses Sino-Korean numbers.",
            forms = listOf("20세 → 이십 세", "25세 → 이십오 세"),
            examples = listOf(
                "18세 이상" to "18 years old or older (१८ वर्ष वा सोभन्दा माथि)",
                "20세 미만" to "Under 20 years old (२० वर्ष मुनि)"
            ),
            specialNote = "⚠️ Everyday conversation uses Native Korean + 살 (20살 → 스무 살, 22살 → 스물두 살, 25살 → 스물다섯 살). Formal/official uses 20세 → 이십 세."
        ),
        CounterItem(
            id = "sino_8",
            number = 8,
            unit = "층",
            title = "8. Floors — 층 (तल्ला)",
            category = "Sino-Korean",
            ruleDescription = "Building floors use Sino-Korean numbers.",
            forms = listOf("1층 → 일 층", "5층 → 오 층", "10층 → 십 층"),
            examples = listOf(
                "3층에 있어요." to "It's on the 3rd floor (तेस्रो तल्लामा छ)",
                "5층으로 올라가세요." to "Go up to the 5th floor (पाँचौँ तल्लामा उक्लिनुहोस्)"
            )
        ),
        CounterItem(
            id = "sino_9",
            number = 9,
            unit = "호",
            title = "9. Room numbers — 호 (कोठा नम्बर)",
            category = "Sino-Korean",
            ruleDescription = "Room numbers use Sino-Korean numbers.",
            forms = listOf("101호 → 백일 호", "203호 → 이백삼 호", "502호 → 오백이 호"),
            examples = listOf(
                "203호에 살아요." to "I live in room 203 (२०३ नम्बर कोठामा बस्छु)",
                "501호로 가세요." to "Go to room 501 (५०१ नम्बर कोठामा जानुहोस्)"
            )
        ),
        CounterItem(
            id = "sino_10",
            number = 10,
            unit = "번",
            title = "10. Bus numbers — 번 (बस नम्बर)",
            category = "Sino-Korean",
            ruleDescription = "Bus numbers use Sino-Korean numbers.",
            forms = listOf("1번 버스 → 일 번 버스", "100번 버스 → 백 번 버스", "700번 버스 → 칠백 번 버스"),
            examples = listOf(
                "10번 버스를 타세요." to "Take bus number 10 (१० नम्बर बस चढ्नुहोस्)",
                "5번 버스가 와요." to "Bus number 5 is coming (५ नम्बर बस आउँदैछ)"
            )
        ),
        CounterItem(
            id = "sino_11",
            number = 11,
            unit = "호선",
            title = "11. Subway lines — 호선 (सबवे लाइन)",
            category = "Sino-Korean",
            ruleDescription = "Subway lines use Sino-Korean numbers.",
            forms = listOf("1호선 → 일 호선", "2호선 → 이 호선", "9호선 → 구 호선"),
            examples = listOf(
                "2호선을 타세요." to "Take Line 2 (२ नम्बर सबवे लाइन चढ्नुहोस्)",
                "1호선으로 갈아타세요." to "Transfer to Line 1 (१ नम्बर लाइनमा ट्रान्सफर गर्नुहोस्)"
            )
        ),
        CounterItem(
            id = "sino_12",
            number = 12,
            unit = "번",
            title = "12. Train numbers — 번 (रेल नम्बर)",
            category = "Sino-Korean",
            ruleDescription = "Train numbers use Sino-Korean numbers.",
            forms = listOf("101번 → 백일 번", "500번 → 오백 번"),
            examples = listOf(
                "101번 열차를 타세요." to "Take train number 101 (१०१ नम्बर रेल चढ्नुहोस्)",
                "500번 열차가 출발해요." to "Train number 500 is departing (५०० नम्बर रेल छुट्दैछ)"
            )
        ),
        CounterItem(
            id = "sino_13",
            number = 13,
            unit = "번호",
            title = "13. Phone numbers — 번호 (फोन नम्बर)",
            category = "Sino-Korean",
            ruleDescription = "Phone numbers are read digit by digit using Sino-Korean numbers.",
            forms = listOf("010 → 공일공", "1234 → 일이삼사"),
            examples = listOf(
                "전화번호가 뭐예요?" to "What is your phone number? (फोन नम्बर के हो?)",
                "제 전화번호는 010-1234-5678이에요." to "My phone number is 010-1234-5678"
            )
        ),
        CounterItem(
            id = "sino_14",
            number = 14,
            unit = "킬로미터",
            title = "14. Kilometers — 킬로미터 (किमी)",
            category = "Sino-Korean",
            ruleDescription = "Distances use Sino-Korean numbers.",
            forms = listOf("1킬로미터 → 일 킬로미터", "10킬로미터 → 십 킬로미터"),
            examples = listOf(
                "5킬로미터 걸었어요." to "I walked 5 km (५ किमी हिँडेँ)",
                "여기서 10킬로미터예요." to "It's 10 km from here (यहाँबाट १० किमी छ)"
            )
        ),
        CounterItem(
            id = "sino_15",
            number = 15,
            unit = "미터",
            title = "15. Meters — 미터 (मिटर)",
            category = "Sino-Korean",
            ruleDescription = "Meters use Sino-Korean numbers.",
            forms = listOf("1미터 → 일 미터", "10미터 → 십 미터", "100미터 → 백 미터"),
            examples = listOf(
                "10미터 앞에 있어요." to "It's 10 meters ahead (१० मिटर अगाडि छ)",
                "100미터 정도예요." to "It's about 100 meters (करिब १०० मिटर हो)"
            )
        ),
        CounterItem(
            id = "sino_16",
            number = 16,
            unit = "킬로그램",
            title = "16. Kilograms — 킬로그램 (किलोग्राम / केजी)",
            category = "Sino-Korean",
            ruleDescription = "Weight in kilograms uses Sino-Korean numbers.",
            forms = listOf("1킬로그램 → 일 킬로그램", "5킬로그램 → 오 킬로그램", "10킬로그램 → 십 킬로그램"),
            examples = listOf(
                "5킬로그램이에요." to "It's 5 kg (५ केजी हो)",
                "10킬로그램을 보냈어요." to "I sent 10 kg (१० केजी पठाएँ)"
            )
        ),
        CounterItem(
            id = "sino_17",
            number = 17,
            unit = "그램",
            title = "17. Grams — 그램 (ग्राम)",
            category = "Sino-Korean",
            ruleDescription = "Weight in grams uses Sino-Korean numbers.",
            forms = listOf("100그램 → 백 그램", "500그램 → 오백 그램"),
            examples = listOf(
                "500그램 주세요." to "Please give me 500 grams (५०० ग्राम दिनुहोस्)",
                "100그램만 필요해요." to "I only need 100 grams (१०० ग्राम मात्र चाहिन्छ)"
            )
        ),
        CounterItem(
            id = "sino_18",
            number = 18,
            unit = "도",
            title = "18. Temperature — 도 (तापक्रम / डिग्री)",
            category = "Sino-Korean",
            ruleDescription = "Temperature uses Sino-Korean numbers.",
            forms = listOf("1도 → 일 도", "10도 → 십 도", "30도 → 삼십 도"),
            examples = listOf(
                "오늘 30도예요." to "It's 30°C today (आज ३० डिग्री छ)",
                "영하 5도예요." to "It's -5°C (माइनस ५ डिग्री छ)"
            )
        ),
        CounterItem(
            id = "sino_19",
            number = 19,
            unit = "퍼센트 / %",
            title = "19. Percent — 퍼센트 / % (प्रतिशत)",
            category = "Sino-Korean",
            ruleDescription = "Percentages use Sino-Korean numbers.",
            forms = listOf("10% → 십 퍼센트", "50% → 오십 퍼센트", "100% → 백 퍼센트"),
            examples = listOf(
                "할인율이 20%예요." to "The discount rate is 20% (छुट २०% छ)",
                "50% 할인입니다." to "It's 50% off (५०% छुट हो)"
            )
        ),
        CounterItem(
            id = "sino_20",
            number = 20,
            unit = "원",
            title = "20. Money / prices — 원 (पैसा / मूल्य / वन)",
            category = "Sino-Korean",
            ruleDescription = "Money amounts and prices use Sino-Korean numbers (만, 십만, 백만, 천만, 억, 조).",
            forms = listOf("1,000원 → 천 원", "5,000원 → 오천 원", "10,000원 → 만 원", "50,000원 → 오만 원", "1,000,000원 → 백만 원"),
            examples = listOf(
                "만 원이에요." to "It's 10,000 won (१०,००० वन हो)",
                "오천 원 주세요." to "Please give me 5,000 won (५,००० वन दिनुहोस्)"
            )
        ),
        CounterItem(
            id = "sino_21",
            number = 21,
            unit = "더하기 / 곱하기",
            title = "21. Mathematical numbers — गणितीय गणना",
            category = "Sino-Korean",
            ruleDescription = "Mathematical calculations use Sino-Korean numbers.",
            forms = listOf("1 + 1 = 2 → 일 더하기 일은 이", "10 × 2 = 20 → 십 곱하기 이는 이십"),
            examples = listOf(
                "일 더하기 이는 삼이에요." to "1 + 2 = 3 (१ जोड २ बराबर ३)",
                "십에서 오를 빼면 오예요." to "10 minus 5 is 5 (१० बाट ५ घटाउँदा ५)"
            )
        ),
        CounterItem(
            id = "sino_22",
            number = 22,
            unit = "번",
            title = "22. Numbering — 번 (नम्बरिङ)",
            category = "Sino-Korean",
            ruleDescription = "When something is numbered, 번 commonly uses Sino-Korean numbers.",
            forms = listOf("1번 → 일 번", "2번 → 이 번", "10번 → 십 번"),
            examples = listOf(
                "제가 1번이에요." to "I'm number 1 (म १ नम्बर हुँ)",
                "10번을 선택하세요." to "Choose number 10 (१० नम्बर छनोट गर्नुहोस्)"
            )
        ),
        CounterItem(
            id = "sino_23",
            number = 23,
            unit = "위",
            title = "23. Rankings — 위 (स्थान / र्‍याङ्क)",
            category = "Sino-Korean",
            ruleDescription = "Rankings use Sino-Korean numbers.",
            forms = listOf("1위 → 일 위 (1st place)", "2위 → 이 위 (2nd place)", "3위 → 삼 위 (3rd place)"),
            examples = listOf(
                "1위를 했어요." to "I came in 1st place (मैले पहिलो स्थान हासिल गरेँ)",
                "2위를 했어요." to "I came in 2nd place (दोस्रो स्थान हासिल गरेँ)"
            )
        )
    )
}

// ==========================================
// DATA DEFINITIONS: 30 Native Korean Counters
// ==========================================
private fun getNativeKoreanCounters(): List<CounterItem> {
    return listOf(
        CounterItem(
            id = "native_1",
            number = 1,
            unit = "개",
            title = "1. 개 — General Objects (सामान्य वस्तुहरू)",
            category = "Native Korean",
            ruleDescription = "Used for ordinary individual objects.",
            forms = listOf("사과 한 개 (1 apple)", "공 두 개 (2 balls)", "가방 세 개 (3 bags)", "의자 두 개 (2 chairs)", "휴대폰 한 개 (1 phone)"),
            examples = listOf(
                "사과 두 개 주세요." to "Please give me two apples (२ वटा स्याउ दिनुहोस्)",
                "가방이 세 개 있어요." to "There are three bags (३ वटा झोला छन्)"
            )
        ),
        CounterItem(
            id = "native_2",
            number = 2,
            unit = "명",
            title = "2. 명 — People (मानिस / जना)",
            category = "Native Korean",
            ruleDescription = "Used to count people.",
            forms = listOf("학생 두 명 (2 students)", "친구 세 명 (3 friends)", "직원 네 명 (4 employees)", "손님 다섯 명 (5 customers)", "노동자 두 명 (2 workers)"),
            examples = listOf(
                "학생 세 명이 왔어요." to "Three students came (३ जना विद्यार्थी आए)",
                "친구 두 명을 만났어요." to "I met two friends (२ जना साथीलाई भेटेँ)"
            )
        ),
        CounterItem(
            id = "native_3",
            number = 3,
            unit = "분",
            title = "3. 분 — People Respectful (मान्यजन / आदरार्थी जना)",
            category = "Native Korean",
            ruleDescription = "Used for people respectfully.",
            forms = listOf("선생님 두 분 (2 teachers)", "손님 세 분 (3 guests)", "어르신 네 분 (4 elders)", "사장님 두 분 (2 bosses)"),
            examples = listOf(
                "손님 두 분이 오셨어요." to "Two guests came (२ जना पाहुना आउनुभयो)",
                "선생님 세 분이 계세요." to "There are three teachers (३ जना शिक्षक हुनुहुन्छ)"
            )
        ),
        CounterItem(
            id = "native_4",
            number = 4,
            unit = "사람",
            title = "4. 사람 — People (मानिस / साधारण बोलिचाली)",
            category = "Native Korean",
            ruleDescription = "Used to count people in ordinary expressions.",
            forms = listOf("한 사람 (1 person)", "두 사람 (2 people)", "세 사람 (3 people)"),
            examples = listOf(
                "두 사람이 왔어요." to "Two people came (२ जना मानिस आए)",
                "한 사람만 필요해요." to "I only need one person (१ जना मानिस मात्र चाहिन्छ)"
            )
        ),
        CounterItem(
            id = "native_5",
            number = 5,
            unit = "마리",
            title = "5. 마리 — Animals (जनावर / पशुपक्षी / माछा)",
            category = "Native Korean",
            ruleDescription = "Used for animals, birds, fish, and insects.",
            forms = listOf("개 두 마리 (2 dogs)", "고양이 세 마리 (3 cats)", "새 네 마리 (4 birds)", "물고기 다섯 마리 (5 fish)", "소 두 마리 (2 cows)", "돼지 세 마리 (3 pigs)"),
            examples = listOf(
                "강아지 두 마리가 있어요." to "There are two puppies (२ वटा छाउरा छन्)",
                "고양이 세 마리를 키워요." to "I raise three cats (३ वटा बिरालो पालेको छु)"
            )
        ),
        CounterItem(
            id = "native_6",
            number = 6,
            unit = "잔",
            title = "6. 잔 — Cups / Glasses (कप / ग्लास)",
            category = "Native Korean",
            ruleDescription = "Used for drinks served in cups or glasses.",
            forms = listOf("커피 한 잔 (1 cup of coffee)", "물 두 잔 (2 glasses of water)", "차 세 잔 (3 cups of tea)", "주스 두 잔 (2 glasses of juice)"),
            examples = listOf(
                "커피 두 잔 주세요." to "Two coffees, please (२ कप कफी दिनुहोस्)",
                "물 한 잔 마셨어요." to "I drank a glass of water (१ ग्लास पानी पिएँ)"
            )
        ),
        CounterItem(
            id = "native_7",
            number = 7,
            unit = "병",
            title = "7. 병 — Bottles (बोतल)",
            category = "Native Korean",
            ruleDescription = "Used for things contained in bottles.",
            forms = listOf("물 두 병 (2 bottles of water)", "주스 세 병 (3 bottles of juice)", "소스 한 병 (1 bottle of sauce)"),
            examples = listOf(
                "물 두 병 주세요." to "Please give me two bottles of water (२ बोतल पानी दिनुहोस्)",
                "주스 세 병을 샀어요." to "I bought three bottles of juice (३ बोतल जुस किनेँ)"
            )
        ),
        CounterItem(
            id = "native_8",
            number = 8,
            unit = "권",
            title = "8. 권 — Books / Bound Volumes (किताब / कापी)",
            category = "Native Korean",
            ruleDescription = "Used for books and bound volumes.",
            forms = listOf("책 두 권 (2 books)", "소설 세 권 (3 novels)", "만화책 네 권 (4 comic books)", "사전 한 권 (1 dictionary)"),
            examples = listOf(
                "책 दो 권을 샀어요." to "I bought two books (२ वटा किताब किनेँ)",
                "소설 세 권이 있어요." to "I have three novels (३ वटा उपन्यास छन्)"
            )
        ),
        CounterItem(
            id = "native_9",
            number = 9,
            unit = "장",
            title = "9. 장 — Flat / Thin Objects (पाना / प्रति / टिकट)",
            category = "Native Korean",
            ruleDescription = "FLAT + THIN objects (कागज, फोटो, टिकट, कार्ड, तन्ना).",
            forms = listOf("종이 두 장 (2 sheets of paper)", "사진 세 장 (3 photos)", "표 두 장 (2 tickets)", "카드 세 장 (3 cards)", "이불 두 장 (2 blankets)"),
            examples = listOf(
                "종이 두 장 주세요." to "Please give me two sheets of paper (२ पाना कागज दिनुहोस्)",
                "사진 세 장을 찍었어요." to "I took three photos (३ वटा फोटो खिचेँ)"
            )
        ),
        CounterItem(
            id = "native_10",
            number = 10,
            unit = "자루",
            title = "10. 자루 — Long / Thin Handheld Objects (लामो/पातलो हाते औजार)",
            category = "Native Korean",
            ruleDescription = "LONG + THIN + HANDHELD (कलम, सिसाकलम, ब्रस, कुचो, मैनबत्ती, चक्कु, बेल्चा, हथौडा, आरा).",
            forms = listOf("연필 두 자루 (2 pencils)", "펜 세 자루 (3 pens)", "칫솔 두 자루 (2 toothbrushes)", "칼 두 자루 (2 knives)", "삽 세 자루 (3 shovels)", "톱 세 자루 (3 saws)"),
            examples = listOf(
                "연필 두 자루 주세요." to "Please give me two pencils (२ वटा पेन्सिल दिनुहोस्)",
                "톱 세 자루가 있어요." to "There are three saws (३ वटा आरा छन्)"
            )
        ),
        CounterItem(
            id = "native_11",
            number = 11,
            unit = "대",
            title = "11. 대 — Machines / Vehicles / Equipment (गाडी / मेसिन / उपकरण)",
            category = "Native Korean",
            ruleDescription = "Used for vehicles, machines, and many electronic devices.",
            forms = listOf("자동차 두 대 (2 cars)", "버스 세 대 (3 buses)", "트럭 두 대 (2 trucks)", "컴퓨터 세 대 (3 computers)", "냉장고 두 대 (2 fridges)", "기계 네 대 (4 machines)"),
            examples = listOf(
                "자동차 두 대가 있어요." to "There are two cars (२ वटा गाडी छन्)",
                "컴퓨터 세 대를 샀어요." to "I bought three computers (३ वटा कम्प्युटर किनेँ)"
            )
        ),
        CounterItem(
            id = "native_12",
            number = 12,
            unit = "동",
            title = "12. 동 — Buildings / Separate Structures (भवन / टनेल / गोठ)",
            category = "Native Korean",
            ruleDescription = "One separate building/structural unit (अपार्टमेन्ट, कारखाना, ग्रिनहाउस, गोठ).",
            forms = listOf("아파트 101동 (Apt Building 101)", "공장 2동 (Factory Bldg 2)", "비닐하우스 한 동 (1 greenhouse)", "비닐하우스 두 동 (2 greenhouses)", "축사 세 동 (3 livestock bldgs)"),
            examples = listOf(
                "101동에 살아요." to "I live in Building 101 (१०१ नम्बर भवनमा बस्छु)",
                "비닐하우스 두 동이 있어요." to "There are two greenhouses (२ वटा टनेल छन्)"
            )
        ),
        CounterItem(
            id = "native_13",
            number = 13,
            unit = "켤레",
            title = "13. 켤레 — Pairs (जोडा: जुत्ता/मोजा/पन्जा)",
            category = "Native Korean",
            ruleDescription = "Used for things that naturally come as pairs.",
            forms = listOf("신발 한 켤레 (1 pair of shoes)", "양말 두 켤레 (2 pairs of socks)", "장갑 세 켤레 (3 pairs of gloves)", "스타킹 두 켤레 (2 pairs of stockings)"),
            examples = listOf(
                "신발 한 켤레 샀어요." to "I bought one pair of shoes (१ जोडा जुत्ता किनेँ)",
                "양말 두 켤레 주세요." to "Please give me two pairs of socks (२ जोडा मोजा दिनुहोस्)"
            )
        ),
        CounterItem(
            id = "native_14",
            number = 14,
            unit = "벌",
            title = "14. 벌 — Sets / Outfits of Clothing (कपडाको सेट)",
            category = "Native Korean",
            ruleDescription = "Used for a set or outfit of clothing.",
            forms = listOf("옷 한 벌 (1 set of clothes)", "정장 두 벌 (2 suits)", "한복 한 벌 (1 hanbok)", "작업복 두 벌 (2 work outfits)"),
            examples = listOf(
                "옷 한 벌 샀어요." to "I bought one outfit (१ सेट कपडा किनेँ)",
                "정장 두 벌이 있어요." to "I have two suits (२ वटा सुट छन्)"
            )
        ),
        CounterItem(
            id = "native_15",
            number = 15,
            unit = "송이",
            title = "15. 송이 — Flowers (फूलको थुङ्गा / झुप्पा)",
            category = "Native Korean",
            ruleDescription = "Used for individual flowers or flower clusters.",
            forms = listOf("장미 한 송이 (1 rose)", "꽃 두 송이 (2 flowers)", "튤립 세 송이 (3 tulips)", "국화 네 송이 (4 chrysanthemums)"),
            examples = listOf(
                "장미 한 송이 주세요." to "Please give me one rose (१ थुङ्गा गुलाब दिनुहोस्)",
                "꽃 세 송이를 샀어요." to "I bought three flowers (३ थुङ्गा फूल किनेँ)"
            )
        ),
        CounterItem(
            id = "native_16",
            number = 16,
            unit = "그루",
            title = "16. 그루 — Trees / Plants (रूख / बोटबिरुवा)",
            category = "Native Korean",
            ruleDescription = "Used mainly for trees and certain plants.",
            forms = listOf("나무 두 그루 (2 trees)", "소나무 세 그루 (3 pine trees)", "사과나무 두 그루 (2 apple trees)", "과일나무 네 그루 (4 fruit trees)"),
            examples = listOf(
                "나무 두 그루가 있어요." to "There are two trees (२ वटा रूख छन्)",
                "사과나무 세 그루를 심었어요." to "I planted three apple trees (३ वटा स्याउको रूख रोपेँ)"
            )
        ),
        CounterItem(
            id = "native_17",
            number = 17,
            unit = "채",
            title = "17. 채 — Houses / Structures (घर / भवन)",
            category = "Native Korean",
            ruleDescription = "Used mainly for houses and similar structures.",
            forms = listOf("집 한 채 (1 house)", "집 두 채 (2 houses)", "한옥 세 채 (3 traditional houses)", "별장 두 채 (2 villas)"),
            examples = listOf(
                "집 한 채를 샀어요." to "I bought a house (१ वटा घर किनेँ)",
                "한옥 두 채가 있어요." to "There are two traditional houses (२ वटा परम्परागत घर छन्)"
            )
        ),
        CounterItem(
            id = "native_18",
            number = 18,
            unit = "그릇",
            title = "18. 그릇 — Bowls / Servings (कचौरा / खानाको प्लेट)",
            category = "Native Korean",
            ruleDescription = "Used for bowls or food served in bowls.",
            forms = listOf("밥 한 그릇 (1 bowl of rice)", "국 두 그릇 (2 bowls of soup)", "라면 세 그릇 (3 bowls of ramen)", "찌개 한 그릇 (1 bowl of stew)"),
            examples = listOf(
                "밥 한 그릇 주세요." to "One bowl of rice, please (१ कचौरा भात दिनुहोस्)",
                "라면 두 그릇 먹었어요." to "I ate two bowls of ramen (२ कचौरा चाउचाउ खाएँ)"
            )
        ),
        CounterItem(
            id = "native_19",
            number = 19,
            unit = "조각",
            title = "19. 조각 — Pieces / Slices (टुक्रा / स्लाइस)",
            category = "Native Korean",
            ruleDescription = "Used for pieces or slices.",
            forms = listOf("케이크 두 조각 (2 pieces of cake)", "피자 세 조각 (3 slices of pizza)", "빵 두 조각 (2 pieces of bread)", "과일 두 조각 (2 pieces of fruit)"),
            examples = listOf(
                "케이크 두 조각 주세요." to "Please give me two pieces of cake (२ टुक्रा केक दिनुहोस्)",
                "피자 세 조각 먹었어요." to "I ate three slices of pizza (३ टुक्रा पिज्जा खाएँ)"
            )
        ),
        CounterItem(
            id = "native_20",
            number = 20,
            unit = "봉지",
            title = "20. 봉지 — Bags / Packets (प्लास्टिक झोला / प्याकेट)",
            category = "Native Korean",
            ruleDescription = "Used for things contained in bags or packets.",
            forms = listOf("과자 두 봉지 (2 bags of snacks)", "라면 세 봉지 (3 packets of ramen)", "설탕 두 봉지 (2 bags of sugar)", "쌀 한 봉지 (1 bag of rice)"),
            examples = listOf(
                "과자 두 봉지 샀어요." to "I bought two bags of snacks (२ प्याकेट स्न्याक्स किनेँ)",
                "라면 세 봉지 주세요." to "Please give me three packets of ramen (३ प्याकेट चाउचाउ दिनुहोस्)"
            )
        ),
        CounterItem(
            id = "native_21",
            number = 21,
            unit = "팩",
            title = "21. 팩 — Packs / Cartons (प्याक / कार्टुन)",
            category = "Native Korean",
            ruleDescription = "Used for packaged products, cartons, and packs.",
            forms = listOf("우유 한 팩 (1 carton of milk)", "주스 두 팩 (2 packs of juice)", "두부 세 팩 (3 packs of tofu)", "음료 두 팩 (2 packs of drinks)"),
            examples = listOf(
                "우유 한 팩 주세요." to "Please give me one carton of milk (१ प्याक दूध दिनुहोस्)",
                "주스 두 팩을 샀어요." to "I bought two packs of juice (२ प्याक जुस किनेँ)"
            )
        ),
        CounterItem(
            id = "native_22",
            number = 22,
            unit = "캔",
            title = "22. 캔 — Cans (क्यान)",
            category = "Native Korean",
            ruleDescription = "Used for things in metal cans.",
            forms = listOf("콜라 두 캔 (2 cans of cola)", "음료수 세 캔 (3 cans of drinks)", "참치 두 캔 (2 cans of tuna)"),
            examples = listOf(
                "콜라 한 캔 주세요." to "One can of cola, please (१ क्यान कोक दिनुहोस्)",
                "음료수 두 캔 샀어요." to "I bought two cans of drinks (२ क्यान पेय किनेँ)"
            )
        ),
        CounterItem(
            id = "native_23",
            number = 23,
            unit = "상자",
            title = "23. 상자 — Boxes (बाकस / पेटी)",
            category = "Native Korean",
            ruleDescription = "Used for boxes or boxfuls.",
            forms = listOf("사과 한 상자 (1 box of apples)", "선물 두 상자 (2 boxes of gifts)", "과자 세 상자 (3 boxes of snacks)"),
            examples = listOf(
                "사과 한 상자를 샀어요." to "I bought one box of apples (१ पेटी स्याउ किनेँ)",
                "선물 두 상자가 있어요." to "There are two gift boxes (२ वटा उपहार बाकस छन्)"
            )
        ),
        CounterItem(
            id = "native_24",
            number = 24,
            unit = "통",
            title = "24. 통 — Containers / Tubs (ठूलो भाँडो / बाल्टी / ड्रम)",
            category = "Native Korean",
            ruleDescription = "Used for larger containers, tubs, and buckets.",
            forms = listOf("김치 한 통 (1 container of kimchi)", "아이스크림 두 통 (2 tubs of ice cream)", "페인트 세 통 (3 cans of paint)", "세제 두 통 (2 containers of detergent)"),
            examples = listOf(
                "김치 한 통 주세요." to "Please give me one container of kimchi (१ डिब्बा किम्छी दिनुहोस्)",
                "페인트 두 통이 필요해요." to "I need two cans of paint (२ डिब्बा पेन्ट चाहिन्छ)"
            )
        ),
        CounterItem(
            id = "native_25",
            number = 25,
            unit = "판",
            title = "25. 판 — Trays / Flat Units (ट्रे / फ्ल्याट ब्लक)",
            category = "Native Korean",
            ruleDescription = "Used for items sold as a tray/block (अण्डाको क्रेट, टोफुको ब्लक).",
            forms = listOf("달걀 한 판 (1 tray of eggs / ३० वटा अण्डा)", "두부 두 판 (2 blocks of tofu)"),
            examples = listOf(
                "달걀 한 판 주세요." to "Please give me one tray of eggs (१ क्रेट अण्डा दिनुहोस्)",
                "달걀 두 판을 샀어요." to "I bought two trays of eggs (२ क्रेट अण्डा किनेँ)"
            )
        ),
        CounterItem(
            id = "native_26",
            number = 26,
            unit = "달",
            title = "26. 달 — Months as a Period (महिनाको अवधि / बोलिचाली)",
            category = "Native Korean",
            ruleDescription = "Everyday spoken Korean commonly uses Native Korean numbers + 달 (한 달, 두 달, 세 달).",
            forms = listOf("한 달 (1 month)", "두 달 (2 months)", "세 달 (3 months)", "여섯 달 (6 months)"),
            examples = listOf(
                "한 달 동안 공부했어요." to "I studied for one month (१ महिना अध्ययन गरेँ)",
                "세 달 후에 만나요." to "Let's meet after three months (३ महिनापछि भेटौँ)"
            ),
            specialNote = "Everyday spoken: 세 달 (natural). Formal/written: 3개월."
        ),
        CounterItem(
            id = "native_27",
            number = 27,
            unit = "번",
            title = "27. 번 — Number of Times (पटक / चोटी)",
            category = "Native Korean",
            ruleDescription = "When 번 means 'times' (frequency), it uses Native Korean numbers.",
            forms = listOf("한 번 (once)", "두 번 (twice)", "세 번 (three times)", "네 번 (four times)", "다섯 번 (five times)"),
            examples = listOf(
                "한 번 해 보세요." to "Try it once (एक पटक गरी हेर्नुहोस्)",
                "세 번 만났어요." to "I met them three times (तीन पटक भेटेँ)"
            ),
            specialNote = "⚠️ But numbered things use Sino-Korean: 3번 버스 → 삼 번 버스 (Bus 3), 5번 → 오 번 (Number 5)."
        ),
        CounterItem(
            id = "native_28",
            number = 28,
            unit = "시",
            title = "28. 시 — Hours on the Clock (घण्टा / बजे)",
            category = "Native Korean",
            ruleDescription = "When telling the time, 시 uses Native Korean numbers (1시 = 한 시, 2시 = 두 시...).",
            forms = listOf("1시 → 한 시", "2시 → 두 시", "3시 → 세 시", "4시 → 네 시", "10시 → 열 시"),
            examples = listOf(
                "세 시에 만나요." to "Let's meet at 3 o'clock (३ बजे भेटौँ)",
                "열 시에 시작해요." to "It starts at 10 o'clock (१० बजे सुरु हुन्छ)"
            ),
            specialNote = "Minutes are Sino-Korean: 3시 20분 = 세 시 이십 분. Rule: 시 → Native, 분 → Sino-Korean."
        ),
        CounterItem(
            id = "native_29",
            number = 29,
            unit = "살",
            title = "29. 살 — Age (उमेर / वर्ष)",
            category = "Native Korean",
            ruleDescription = "Everyday spoken age uses Native Korean numbers.",
            forms = listOf("한 살 (1 yr)", "두 살 (2 yrs)", "세 살 (3 yrs)", "스무 살 (20 yrs)", "스물두 살 (22 yrs)"),
            examples = listOf(
                "몇 살이에요?" to "How old are you? (तपाईं कति वर्षको हुनुभयो?)",
                "저는 스물두 살이에요." to "I'm 22 years old (म २२ वर्षको भएँ)"
            ),
            specialNote = "Formal/official uses Sino-Korean: 20세 → 이십 세, 22세 → 이십이 세."
        ),
        CounterItem(
            id = "native_30",
            number = 30,
            unit = "가지",
            title = "30. 가지 — Types / Kinds (प्रकार / किसिम)",
            category = "Native Korean",
            ruleDescription = "Used to count types, kinds, methods, or varieties.",
            forms = listOf("한 가지 (1 kind)", "두 가지 (2 kinds)", "세 가지 (3 kinds)", "네 가지 (4 kinds)"),
            examples = listOf(
                "두 가지 방법이 있어요." to "There are two methods (२ प्रकारका उपायहरू छन्)",
                "세 가지 종류가 있어요." to "There are three types (३ प्रकारका किसिम छन्)"
            )
        )
    )
}
