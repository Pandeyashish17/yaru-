package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import android.widget.Toast
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.clip
import com.example.data.BasicMeaningsCatalog
import com.example.data.UniversalSavedItem
import com.example.ui.GrammarViewModel
import com.example.ui.components.quickSaveClickable
import com.example.ui.components.rememberQuickSaveHandler
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.rememberPersistentScrollState
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

@Composable
fun BasicMeaningDetailScreen(
    initialCategoryId: String,
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val categories = BasicMeaningsCatalog.CATEGORIES
    // If incoming id was "large_numbers", map to "numbers"
    val safeInitialId = if (initialCategoryId == "large_numbers" || initialCategoryId == "time_expressions") "numbers" else initialCategoryId
    var currentCategoryId by remember { mutableStateOf(safeInitialId) }
    val currentCategory = remember(currentCategoryId) {
        BasicMeaningsCatalog.getCategoryById(currentCategoryId) ?: categories.first()
    }
    val selectedTabIndex = categories.indexOfFirst { it.id == currentCategory.id }.coerceAtLeast(0)

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val listState = rememberPersistentLazyListState(
        key = "basic_detail_${currentCategory.id}",
        isReady = true,
        itemCount = 1
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        // 1. Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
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
                            .testTag("basic_meaning_detail_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = currentCategory.koreanTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val text = getCopyTextForBasicCategory(currentCategory.id)
                            clipboardManager.setText(AnnotatedString(text))
                            Toast.makeText(
                                context,
                                "Copied ${currentCategory.title}!",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("basic_meaning_copy_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy all words in this category",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onNavigateToSearch,
                        modifier = Modifier.size(48.dp)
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

        // 3. Category Content View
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
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (currentCategory.id) {
                    "days" -> {
                        item(key = "bmd_days") { Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "bmd_days")) { DaysCategoryContent(onSpeak = { viewModel.speakKorean(it) }) } }
                    }
                    "numbers" -> {
                        item(key = "bmd_numbers") { Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "bmd_numbers")) { NumbersCategoryContent(onSpeak = { viewModel.speakKorean(it) }) } }
                    }
                    "months" -> {
                        item(key = "bmd_months") { Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "bmd_months")) { MonthsCategoryContent(onSpeak = { viewModel.speakKorean(it) }) } }
                    }
                    "dates" -> {
                        item(key = "bmd_dates") { Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "bmd_dates")) { DatesCategoryContent(onSpeak = { viewModel.speakKorean(it) }) } }
                    }
                    "time" -> {
                        item(key = "bmd_time") { Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "bmd_time")) { TimeCategoryContent(onSpeak = { viewModel.speakKorean(it) }) } }
                    }
                }
            }
        }
    }
}

// ==========================================
// 1. DAYS CONTENT
// ==========================================
@Composable
private fun DaysCategoryContent(onSpeak: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        DetailSectionHeader(
            title = "요일 · बारहरू",
            description = "कोरियाली भाषामा ७ दिनका नामहरू: [मूल शब्द] + 요일 (बार)"
        )

        val days = listOf(
            Triple("일요일", "Sunday", "आइतबार (일 = Sun ☀️ सूर्य)"),
            Triple("월요일", "Monday", "सोमबार (월 = Moon 🌙 चन्द्रमा)"),
            Triple("화요일", "Tuesday", "मंगलबार (화 = Fire 🔥 आगो)"),
            Triple("수요일", "Wednesday", "बुधबार (수 = Water 💧 पानी)"),
            Triple("목요일", "Thursday", "बिहीबार (목 = Wood 🌲 रूख/काठ)"),
            Triple("금요일", "Friday", "शुक्रबार (금 = Gold/Metal 🪙 धातु/सुन)"),
            Triple("토요일", "Saturday", "शनिबार (토 = Earth 흙 माटो)")
        )

        days.forEach { (kr, eng, nep) ->
            DetailItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }

        Spacer(modifier = Modifier.height(6.dp))

        DetailSectionHeader(
            title = "दिन सम्बन्धी शब्दहरू",
            description = "आज, हिजो, भोलि, सप्ताहन्त र कार्यदिन"
        )

        val dayWords = listOf(
            Triple("오늘", "Today", "आज"),
            Triple("어제", "Yesterday", "हिजो"),
            Triple("내일", "Tomorrow", "भोलि"),
            Triple("모레", "Day after tomorrow", "पर्सि"),
            Triple("그저께", "Day before yesterday", "अस्ति"),
            Triple("주말", "Weekend", "सप्ताहन्त (शनिबार र आइतबार)"),
            Triple("평일", "Weekday", "कार्यदिन (सोमबार देखि शुक्रबार)"),
            Triple("매일", "Every day", "हरेक दिन / दैनिक")
        )

        dayWords.forEach { (kr, eng, nep) ->
            DetailItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }

        Spacer(modifier = Modifier.height(6.dp))

        DetailSectionHeader(
            title = "दिन सम्बन्धी कुराकानीका उदाहरणहरू",
            description = "वास्तविक बोलीचाली:"
        )

        val daySentences = listOf(
            Triple("오늘은 무슨 요일이에요?", "What day is it today?", "आज कुन बार हो?"),
            Triple("오늘은 금요일이에요.", "Today is Friday.", "आज शुक्रबार हो।"),
            Triple("주말에 뭐 해요?", "What do you do on the weekend?", "सप्ताहन्तमा के गर्नुहुन्छ?"),
            Triple("내일 만나요.", "See you tomorrow.", "भोलि भेटौं।")
        )

        daySentences.forEach { (kr, eng, nep) ->
            DetailItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }
    }
}

// ==========================================
// 2. NUMBERS CONTENT: 1-100 TABLE FIRST, DIRECTLY FOLLOWED BY LARGE NUMBERS AFTER 100!
// ==========================================
@Composable
private fun NumbersCategoryContent(onSpeak: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1) First of all, the 1-100 Table of Sino-Korean and Pure Korean numbers!
        DetailSectionHeader(
            title = "१ देखि १०० सम्म संख्या तालिका (Numbers 1-100 Table)",
            description = "Sino-Korean (한자어) र Pure Korean (고유어) संख्या तालिका:"
        )

        val hScrollState = rememberPersistentScrollState("basic_numbers_hscroll")
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MinimalBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(hScrollState)
                    .padding(12.dp)
            ) {
                // Table Header Row
                Row(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("#", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(36.dp))
                    Text("Sino-Korean (한자어)", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(130.dp))
                    Text("Pure Korean (고유어)", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(130.dp))
                    Text("उच्चारण / Pronunciation", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(150.dp))
                    Text("सुन्नुहोस्", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(50.dp))
                }

                Spacer(modifier = Modifier.height(4.dp))

                val numberList = rememberNumbersCatalogList()

                numberList.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${item.num}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.width(36.dp), color = MaterialTheme.colorScheme.primary)
                        Text(item.sino, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.width(130.dp), color = MaterialTheme.colorScheme.onSurface)
                        Text(item.pure, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.width(130.dp), color = MaterialTheme.colorScheme.onSurface)
                        Text(item.pronunciation, fontSize = 11.sp, modifier = Modifier.width(150.dp), color = MinimalTextSecondary)
                        IconButton(
                            onClick = { onSpeak("${item.sino}, ${item.pure}") },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Listen", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                        }
                    }
                    if (idx < numberList.size - 1) {
                        HorizontalDivider(color = MinimalBorderSubtle, thickness = 0.5.dp)
                    }
                }
            }
        }

        // 2) RIGHT AFTER 100, THE LARGE NUMBERS!
        DetailSectionHeader(
            title = "ठूला संख्याहरू (Large Numbers: 10,000 ~ 1,000,000,000)",
            description = "१०० पछि १० हजार (만) देखि १० करोड (억) सम्मको संख्या प्रणाली:"
        )

        // Large Numbers Standard Units
        val largeNumbersList = listOf(
            Triple("10,000 [일만 / 만]", "10 Thousand", "१० हजार (४ वटा शून्य = 만) ⭐"),
            Triple("35,000 [삼만 오천]", "35 Thousand", "३५ हजार (३ मान ५ हजार)"),
            Triple("40,000 [사만]", "40 Thousand", "४० हजार (४ मान)"),
            Triple("100,000 [십만]", "1 Lakh (100,000)", "१ लाख (१० वटा '만' = 십만) ⭐"),
            Triple("200,000 [이십만]", "2 Lakh (200,000)", "२ लाख (२० वटा '만' = 이십만)"),
            Triple("350,000 [삼십오만]", "3.5 Lakh (350,000)", "३ लाख ५० हजार (कोठा भाडा उदाहरण)"),
            Triple("500,000 [오십만]", "5 Lakh (500,000)", "५ लाख (५० वटा '만' = 오십만)"),
            Triple("1,000,000 [백만]", "10 Lakh / 1 Million", "१० लाख (१०० वटा '만' = 백만) ⭐"),
            Triple("2,000,000 [이백만]", "20 Lakh / 2 Million", "२० लाख (२०० वटा '만' = 이백만)"),
            Triple("2,500,000 [이백오십만]", "25 Lakh / 2.5 Million", "२५ लाख (कोरियामा मासिक तलब उदाहरण) ⭐"),
            Triple("5,000,000 [오백만]", "50 Lakh / 5 Million", "५० लाख (५०० वटा '만' = 오백만)"),
            Triple("10,000,000 [천만]", "1 Crore / 10 Million", "१ करोड (१००० वटा '만' = 천만) ⭐"),
            Triple("20,000,000 [이천만]", "2 Crore / 20 Million", "२ करोड (इ-छन-मान)"),
            Triple("50,000,000 [오천만]", "5 Crore / 50 Million", "५ करोड (ओ-छन-मान)"),
            Triple("100,000,000 [일억 / 억]", "10 Crores / 100 Million", "१० करोड (८ वटा शून्य = 1억 / 일억) ⭐"),
            Triple("1,000,000,000 [십억]", "100 Crores / 1 Billion", "१०० करोड (१ अर्ब = 십억)")
        )

        largeNumbersList.forEach { (kr, eng, nep) ->
            DetailItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }

        Spacer(modifier = Modifier.height(4.dp))

        DetailSectionHeader(
            title = "ठूला संख्या गणनाका चरणबद्ध उदाहरणहरू",
            description = "दायाँबाट ४ वटा शून्य (만) का आधारमा गणना:"
        )

        val breakdowns = listOf(
            LargeNumberBreakdown(
                title = "३५,००० (35,000): ३५ हजार",
                korean = "삼만 오천",
                pronunciation = "[साम-मान ओ-छन]",
                formula = "[3] 만 + [5,000] -> ३ वटा मान + ५ हजार = 삼만 오천"
            ),
            LargeNumberBreakdown(
                title = "४०,००० (40,000): ४० हजार",
                korean = "사만",
                pronunciation = "[सा-मान]",
                formula = "[4] 만 -> ४ वटा मान = 사만"
            ),
            LargeNumberBreakdown(
                title = "३५०,००० (350,000): ३ लाख ५० हजार (कोठा भाडा)",
                korean = "삼십오만",
                pronunciation = "[साम-सिप-ओ-मान]",
                formula = "[35] 만 -> ३५ वटा मान = 삼십오만"
            ),
            LargeNumberBreakdown(
                title = "२,५००,००० (2,500,000): २५ लाख वन (कोरियाली मासिक तलब)",
                korean = "이백오십만",
                pronunciation = "[इ-ब्याक-ओ-सिप-मान]",
                formula = "[250] 만 -> २५० वटा मान = 이백오십만"
            ),
            LargeNumberBreakdown(
                title = "१०,०००,००० (10,000,000): १ करोड वन (धरौटी)",
                korean = "천만",
                pronunciation = "[छन-मान]",
                formula = "[1,000] 만 -> १ हजार वटा मान = 천만"
            ),
            LargeNumberBreakdown(
                title = "१२०,०००,००० (120,000,000): १२ करोड वन",
                korean = "일억 이천만",
                pronunciation = "[इर-अक इ-छन-मान]",
                formula = "[1] 억 (१० करोड) + [2,000] 만 (२ करोड) = 일억 이천만"
            )
        )

        breakdowns.forEach { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MinimalBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = item.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = { onSpeak(item.korean) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Listen", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = item.korean, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(text = item.pronunciation, fontSize = 11.5.sp, color = MinimalTextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "➔ ${item.formula}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// ==========================================
// 3. MONTHS CONTENT
// ==========================================
@Composable
private fun MonthsCategoryContent(onSpeak: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        DetailSectionHeader(
            title = "월 (Months of the Year / महिनाहरू)",
            description = "Sino-Korean संख्या + 월 (Month)। विशेष उच्चारण: ६ महिना (유월) र १० महिना (시월) मा 'ㄱ' र 'ㅂ' हट्छ!"
        )

        val months = listOf(
            Triple("1월 [일월]", "January", "जनवरी"),
            Triple("2월 [이월]", "February", "फेब्रुअरी"),
            Triple("3월 [삼월]", "March", "मार्च"),
            Triple("4월 [사월]", "April", "अप्रिल"),
            Triple("5월 [오월]", "May", "मे"),
            Triple("6월 [유월] ⚠️", "June", "जुन (विशेष उच्चारण: 육월 होइन, 유월 भनिन्छ!)"),
            Triple("7월 [칠월]", "July", "जुलाई"),
            Triple("8월 [팔월]", "August", "अगस्ट"),
            Triple("9월 [구월]", "September", "सेप्टेम्बर"),
            Triple("10월 [시월] ⚠️", "October", "अक्टोबर (विशेष उच्चारण: 십월 होइन, 시월 भनिन्छ!)"),
            Triple("11월 [십일월]", "November", "नोभेम्बर"),
            Triple("12월 [십이월]", "December", "डिसेम्बर")
        )

        months.forEach { (kr, eng, nep) ->
            DetailItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }

        Spacer(modifier = Modifier.height(4.dp))

        DetailSectionHeader(
            title = "महिना सम्बन्धी कुराकानीका उदाहरणहरू",
            description = "महत्वपूर्ण प्रश्न र उत्तरहरू:"
        )

        val monthQuestions = listOf(
            Triple("몇 월이에요?", "Which month is it?", "अहिले कुन महिना हो?"),
            Triple("지금은 10월이에요.", "Now it is October.", "अहिले अक्टोबर (시월) महिना हो।"),
            Triple("생일이 몇 월이에요?", "Which month is your birthday?", "तपाईंको जन्मदिन कुन महिनामा हो?"),
            Triple("제 생일은 5월이에요.", "My birthday is in May.", "मेरो जन्मदिन मे (오월) महिनामा हो।")
        )

        monthQuestions.forEach { (kr, eng, nep) ->
            DetailItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }
    }
}

// ==========================================
// 4. DATES CONTENT
// ==========================================
@Composable
private fun DatesCategoryContent(onSpeak: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        DetailSectionHeader(
            title = "일 / 날짜 (Dates / गते तथा तारिख)",
            description = "Sino-Korean संख्या + 일 (गते/तारिख)। जस्तै २५ गते: 25일 [이십오일]"
        )

        val daysOfMonth = listOf(
            Triple("1일 [일일]", "1st", "१ गते / १ तारिख"),
            Triple("2일 [이일]", "2nd", "२ गते"),
            Triple("3일 [삼일]", "3rd", "३ गते"),
            Triple("5일 [오일]", "5th", "५ गते"),
            Triple("10일 [십일]", "10th", "१० गते"),
            Triple("15일 [십오일]", "15th", "१५ गते"),
            Triple("20일 [이십일]", "20th", "२० गते"),
            Triple("25일 [이십오일] ⭐", "25th", "२५ गते (२५ तारिख - 이십오일)"),
            Triple("30일 [삼십일]", "30th", "३० गते"),
            Triple("31일 [삼십일일]", "31st", "३१ गते")
        )

        daysOfMonth.forEach { (kr, eng, nep) ->
            DetailItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }

        Spacer(modifier = Modifier.height(6.dp))

        DetailSectionHeader(
            title = "दिन गणना गर्ने परम्परागत शब्दहरू (Duration)",
            description = "कति दिनको अवधि हो भनेर बताउँदा:"
        )

        val nativeDays = listOf(
            Triple("하루", "1 day", "एक दिन (१ दिनको अवधि)"),
            Triple("이틀", "2 days", "दुई दिन"),
            Triple("사흘", "3 days", "तीन दिन"),
            Triple("나흘", "4 days", "चार दिन"),
            Triple("닷새", "5 days", "पाँच दिन"),
            Triple("엿새", "6 days", "छ दिन"),
            Triple("이레", "7 days", "सात दिन"),
            Triple("여드레", "8 days", "आठ दिन"),
            Triple("아흐레", "9 days", "नौ दिन"),
            Triple("열흘", "10 days", "दश दिन"),
            Triple("보름", "15 days", "पन्ध्र दिन (पूर्णिमा)"),
            Triple("그믐", "Last day of month", "महिनाको अन्तिम दिन (औंसी)")
        )

        nativeDays.forEach { (kr, eng, nep) ->
            DetailItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }

        Spacer(modifier = Modifier.height(4.dp))

        DetailSectionHeader(
            title = "मिति सम्बन्धी वाक्य उदाहरणहरू",
            description = "बोलीचालीका उदाहरणहरू:"
        )

        val dateSentences = listOf(
            Triple("오늘은 몇 월 며칠이에요?", "What is the date today?", "आज कुन महिनाको कति गते हो?"),
            Triple("오늘은 10월 25일이에요.", "Today is October 25th.", "आज अक्टोबर २५ तारिख (시월 이십오일) हो। ⭐"),
            Triple("며칠 동안 여행해요?", "How many days will you travel?", "कति दिनको लागि भ्रमण गर्नुहुन्छ?"),
            Triple("사흘 동안 여행해요.", "I'll travel for three days.", "तीन दिन (사흘) भ्रमण गर्छु।")
        )

        dateSentences.forEach { (kr, eng, nep) ->
            DetailItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }
    }
}

// ==========================================
// 5. TIME CONTENT
// ==========================================
@Composable
private fun TimeCategoryContent(onSpeak: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        DetailSectionHeader(
            title = "시간 말하기 (How to Tell Time in Korean / समय भन्न सिकाउने)",
            description = "⭐ सुनौलो सूत्र:\nघण्टा (Hour) = Pure Korean (고유어) + 시\nमिनेट (Minute) = Sino-Korean (한자어) + 분"
        )

        // Hours table
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MinimalBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = "🕐 घण्टा (Hours - 1시 देखि 12시):", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                val hours = listOf(
                    "1시 = 한 시 (१ बजे)", "2시 = 두 시 (२ बजे)", "3시 = 세 시 (३ बजे)",
                    "4시 = 네 시 (४ बजे)", "5시 = 다섯 시 (५ बजे)", "6시 = 여섯 시 (६ बजे)",
                    "7시 = 일곱 시 (७ बजे)", "8시 = 여덟 시 (८ बजे)", "9시 = 아홉 시 (९ बजे)",
                    "10시 = 열 시 (१० बजे)", "11시 = 열한 시 (११ बजे)", "12시 = 열두 시 (१२ बजे)"
                )
                hours.chunked(2).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = row[0], fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        if (row.size > 1) {
                            Text(text = row[1], fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Minutes table
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MinimalBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = "⏱️ मिनेट (Minutes - 분):", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    text = "• 5분 = 오 분 (५ मिनेट)\n• 10분 = 십 분 (१० मिनेट)\n• 15분 = 십오 분 (१५ मिनेट)\n• 30분 / 반 = 삼십 분 वा 반 (आधा / साढ़े ३० मिनेट) ⭐\n• 45분 = 사십오 분 (४५ मिनेट)",
                    fontSize = 12.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // AM / PM terms
        DetailSectionHeader(
            title = "समयका भागहरू (AM / PM)",
            description = "오전 (AM), 오후 (PM), 새벽 (मिरमिरे), 아침 (बिहान), 점심 (दिउँसो), 저녁 (साँझ), 밤 (राति)"
        )

        val timeSentences = listOf(
            Triple("지금 몇 시예요?", "What time is it now?", "अहिले कति बज्यो?"),
            Triple("오후 2시 30분이에요.", "It's 2:30 PM", "दिउँसो २:३० बज्यो। (오후 두 시 삼십 분이에요)"),
            Triple("오후 두 시 반이에요.", "It's 2:30 PM (half past two)", "दिउँसो साढे २ बज्यो। (반 = आधा/साढे) ⭐"),
            Triple("오전 7시 15분이에요.", "It's 7:15 AM", "बिहान ७:१५ बज्यो।"),
            Triple("밤 10시 정각이에요.", "It's exactly 10:00 PM", "राति ठ्याक्कै १० बज्यो। (정각 = ठ्याक्कै)"),
            Triple("3시에 만나요.", "Let's meet at 3:00.", "३ बजे भेटौं। (세 시에 만나요)")
        )

        timeSentences.forEach { (kr, eng, nep) ->
            DetailItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }
    }
}

// ==========================================
// SHARED HELPER COMPONENTS
// ==========================================
private data class LargeNumberBreakdown(
    val title: String,
    val korean: String,
    val pronunciation: String,
    val formula: String
)

@Composable
private fun DetailSectionHeader(title: String, description: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(3.dp))
            Text(text = description, fontSize = 11.5.sp, lineHeight = 17.sp, color = MinimalTextSecondary)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailItemCard(
    korean: String,
    english: String,
    nepali: String,
    onSpeak: (String) -> Unit
) {
    val onQuickSave = rememberQuickSaveHandler()
    val speakWord = korean.substringBefore(" [").substringBefore(" ⚠️").substringBefore(" ⭐")
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .quickSaveClickable(
                onClick = { onSpeak(speakWord) },
                onLongClick = {
                    onQuickSave(
                        UniversalSavedItem(
                            id = "basic:${korean}:${english}",
                            sourceLabel = "Basic Vocabulary",
                            primaryKo = korean,
                            meaningEn = english,
                            meaningNe = nepali,
                            speakText = speakWord
                        )
                    )
                }
            ),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = korean,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 21.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = english,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "•",
                        fontSize = 11.5.sp,
                        color = MinimalTextMuted
                    )
                    Text(
                        text = nepali,
                        fontSize = 12.sp,
                        color = MinimalTextSecondary
                    )
                }
            }

            IconButton(
                onClick = { onSpeak(speakWord) },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Speak",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private data class NumberCatalogItem(val num: Int, val sino: String, val pure: String, val pronunciation: String)

private fun rememberNumbersCatalogList(): List<NumberCatalogItem> {
    return listOf(
        NumberCatalogItem(1, "일 (il)", "하나 (hana)", "इल / हाना"),
        NumberCatalogItem(2, "이 (i)", "둘 (dul)", "इ / दुल"),
        NumberCatalogItem(3, "삼 (sam)", "셋 (set)", "साम / सेत"),
        NumberCatalogItem(4, "사 (sa)", "넷 (net)", "सा / नेत"),
        NumberCatalogItem(5, "오 (o)", "다섯 (daseot)", "ओ / दासत"),
        NumberCatalogItem(6, "육 (yuk)", "여섯 (yeoseot)", "युक / योसत"),
        NumberCatalogItem(7, "칠 (chil)", "일곱 (ilgop)", "छिल / इल्गोप"),
        NumberCatalogItem(8, "팔 (pal)", "여덟 (yeodeol)", "फाल / योदल"),
        NumberCatalogItem(9, "구 (gu)", "아홉 (ahop)", "गु / आहोप"),
        NumberCatalogItem(10, "십 (sip)", "열 (yeol)", "सिप / योल"),
        NumberCatalogItem(11, "십일 (sip-il)", "열하나 (yeol-hana)", "सिप-इल / योल-हाना"),
        NumberCatalogItem(12, "십이 (sip-i)", "열둘 (yeol-dul)", "सिप-इ / योल-दुल"),
        NumberCatalogItem(13, "십삼 (sip-sam)", "열셋 (yeol-set)", "सिप-साम / योल-सेत"),
        NumberCatalogItem(14, "십사 (sip-sa)", "열넷 (yeol-net)", "सिप-सा / योल-नेत"),
        NumberCatalogItem(15, "십오 (sip-o)", "열다섯 (yeol-daseot)", "सिप-ओ / योल-दासत"),
        NumberCatalogItem(16, "십육 [심뉵]", "열여섯 (yeol-yeoseot)", "सिम-न्युक / योल-योसत"),
        NumberCatalogItem(17, "십칠 (sip-chil)", "열일곱 (yeol-ilgop)", "सिप-छिल / योल-इल्गोप"),
        NumberCatalogItem(18, "십팔 (sip-pal)", "열여덟 (yeol-yeodeol)", "सिप-फाल / योल-योदल"),
        NumberCatalogItem(19, "십구 (sip-gu)", "열아홉 (yeol-ahop)", "सिप-गु / योल-आहोप"),
        NumberCatalogItem(20, "이십 (i-sip)", "스물 (seumul)", "इ-सिप / सुमूल"),
        NumberCatalogItem(21, "이십일", "스물하나", "इ-सिप-इल / सुमूल-हाना"),
        NumberCatalogItem(22, "이십이", "스물둘", "इ-सिप-इ / सुमूल-दुल"),
        NumberCatalogItem(23, "이십삼", "스물셋", "इ-सिप-साम / सुमूल-सेत"),
        NumberCatalogItem(24, "이십사", "스물넷", "इ-सिप-सा / सुमूल-नेत"),
        NumberCatalogItem(25, "이십오 ⭐", "스물다섯 ⭐", "इ-सिप-ओ / सुमूल-दासत (२५ गते)"),
        NumberCatalogItem(30, "삼십 (sam-sip)", "서른 (seoreun)", "साम-सिप / सोरुन"),
        NumberCatalogItem(35, "삼십오", "서른다섯", "साम-सिप-ओ / सोरुन-दासत"),
        NumberCatalogItem(40, "사십 (sa-sip)", "마흔 (maheun)", "सा-सिप / माहुन"),
        NumberCatalogItem(45, "사십오", "마흔다섯", "सा-सिप-ओ / माहुन-दासत"),
        NumberCatalogItem(50, "오십 (o-sip)", "쉰 (swin)", "ओ-सिप / सुइन"),
        NumberCatalogItem(60, "육십 (yuk-sip)", "예순 (yesun)", "युक-सिप / येसुन"),
        NumberCatalogItem(70, "칠십 (chil-sip)", "일흔 (ilheun)", "छिल-सिप / इलहुन"),
        NumberCatalogItem(80, "팔십 (pal-sip)", "여든 (yeodeun)", "फाल-सिप / योदुन"),
        NumberCatalogItem(90, "구십 (gu-sip)", "아흔 (aheun)", "गु-सिप / आहुन"),
        NumberCatalogItem(99, "구십구", "아흔아홉", "गु-सिप-गु / आहुन-आहोप"),
        NumberCatalogItem(100, "백 (baek)", "온 / 백 (baek)", "ब्याक (दुवैमा 백 प्रयोग)")
    )
}

private fun getCopyTextForBasicCategory(categoryId: String): String {
    return when (categoryId.lowercase()) {
        "days" -> """
일요일 - Sunday - आइतबार
월요일 - Monday - सोमबार
화요일 - Tuesday - मंगलबार
수요일 - Wednesday - बुधबार
목요일 - Thursday - बिहीबार
금요일 - Friday - शुक्रबार
토요일 - Saturday - शनिबार
오늘 - Today - आज
어제 - Yesterday - हिजो
내일 - Tomorrow - भोलि
모레 - Day after tomorrow - पर्सि
그저께 - Day before yesterday - अस्ति
주말 - Weekend - सप्ताहन्त
평일 - Weekday - कार्यदिन
매일 - Every day - हरेक दिन
        """.trimIndent()
        "numbers" -> """
영 / 공 - 0 - शून्य
일 - 1 - एक (Sino)
이 - 2 - दुई (Sino)
삼 - 3 - तीन (Sino)
사 - 4 - चार (Sino)
오 - 5 - पाँच (Sino)
육 - 6 - छ (Sino)
칠 - 7 - सात (Sino)
팔 - 8 - आठ (Sino)
구 - 9 - नौ (Sino)
십 - 10 - दश (Sino)
백 - 100 - सय (Sino)
천 - 1,000 - हजार (Sino)
만 - 10,000 - दश हजार (Sino)
억 - 100,000,000 - दश करोड (Sino)
하나 (한) - 1 - एक (Pure Korean)
둘 (두) - 2 - दुई (Pure Korean)
셋 (세) - 3 - तीन (Pure Korean)
넷 (네) - 4 - चार (Pure Korean)
다섯 - 5 - पाँच (Pure Korean)
여섯 - 6 - छ (Pure Korean)
일곱 - 7 - सात (Pure Korean)
여덟 - 8 - आठ (Pure Korean)
아홉 - 9 - नौ (Pure Korean)
열 - 10 - दश (Pure Korean)
스물 (스무) - 20 - बीस (Pure Korean)
서른 - 30 - तीस (Pure Korean)
마흔 - 40 - चालीस (Pure Korean)
쉰 - 50 - पचास (Pure Korean)
예순 - 60 - साठी (Pure Korean)
일흔 - 70 - सत्तरी (Pure Korean)
여든 - 80 - असी (Pure Korean)
아흔 - 90 - नब्बे (Pure Korean)
        """.trimIndent()
        "months" -> """
1월 (일월) - January - जनवरी
2월 (이월) - February - फेब्रुअरी
3월 (삼월) - March - मार्च
4월 (사월) - April - अप्रिल
5월 (오월) - May - मे
6월 (유월) - June - जुन
7월 (칠월) - July - जुलाई
8월 (팔월) - August - अगस्ट
9월 (구월) - September - सेप्टेम्बर
10월 (시월) - October - अक्टोबर
11월 (십일월) - November - नोभेम्बर
12월 (십이월) - December - डिसेम्बर
봄 - Spring - वसन्त ऋतु
여름 - Summer - ग्रीष्म ऋतु
가을 - Autumn - शरद ऋतु
겨울 - Winter - शिशिर ऋतु
이번 달 - This month - यो महिना
지난달 - Last month - गएको महिना
다음 달 - Next month - अर्को महिना
매달 / 매월 - Every month - हरेक महिना
        """.trimIndent()
        "dates" -> """
1일 (일일) - 1st - १ गते
2일 (이일) - 2nd - २ गते
3일 (삼일) - 3rd - ३ गते
4일 (사일) - 4th - ४ गते
5일 (오일) - 5th - ५ गते
6일 (육일) - 6th - ६ गते
7일 (칠일) - 7th - ७ गते
8일 (팔일) - 8th - ८ गते
9일 (구일) - 9th - ९ गते
10일 (십일) - 10th - १० गते
15일 (십오일) - 15th - १५ गते
20일 (이십일) - 20th - २० गते
25일 (이십오일) - 25th - २५ गते
30일 (삼십일) - 30th - ३० गते
31일 (삼십일일) - 31st - ३१ गते
생일 - Birthday - जन्मदिन
        """.trimIndent()
        "time" -> """
한 시 - 1 o'clock - १ बजे
두 시 - 2 o'clock - २ बजे
세 시 - 3 o'clock - ३ बजे
네 시 - 4 o'clock - ४ बजे
다섯 시 - 5 o'clock - ५ बजे
여섯 시 - 6 o'clock - ६ बजे
일곱 시 - 7 o'clock - ७ बजे
여덟 시 - 8 o'clock - ८ बजे
아홉 시 - 9 o'clock - ९ बजे
열 시 - 10 o'clock - १० बजे
열한 시 - 11 o'clock - ११ बजे
열두 시 - 12 o'clock - १२ बजे
일 분 - 1 minute - १ मिनेट
십 분 - 10 minutes - १० मिनेट
이십 분 - 20 minutes - २० मिनेट
삼십 분 / 반 - 30 minutes / Half - ३० मिनेट / साढे
사십오 분 - 45 minutes - ४५ मिनेट
오전 - AM / Morning - बिहानी (AM)
오후 - PM / Afternoon - दिउँसो (PM)
새벽 - Dawn - बिहान झिसमिसे
아침 - Morning - बिहान
점심 - Noon / Lunchtime - दिउँसो
저녁 - Evening - साँझ
밤 - Night - रात
지금 몇 시예요? - What time is it now? - अहिले कति बज्यो?
        """.trimIndent()
        else -> ""
    }
}
