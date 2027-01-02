package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.components.StudyTableScrollBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudyProgressStore
import com.example.ui.GrammarViewModel
import com.example.ui.components.pressScale
import com.example.ui.components.depthScrollEffect
import com.example.ui.components.rememberPersistentLazyListState
import com.example.ui.components.rememberPersistentScrollState
import com.example.ui.theme.MinimalBorder
import com.example.ui.theme.MinimalBorderSubtle
import com.example.ui.theme.MinimalTextMuted
import com.example.ui.theme.MinimalTextSecondary

private enum class BasicTab(val label: String) {
    DAYS("दिन / बार (Days)"),
    NUMBERS_TABLE("१-१०० (Numbers 1-100)"),
    MONTHS("महिना (Months)"),
    DAYS_OF_MONTH("मिति (Dates)"),
    LARGE_NUMBERS("१ लाख - १० करोड (Large Numbers)"),
    TIME("समय (Time)")
}

@Composable
fun BasicMeaningsScreen(
    viewModel: GrammarViewModel,
    onNavigateToSearch: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    var selectedTab by remember {
        mutableStateOf(
            runCatching {
                BasicTab.valueOf(StudyProgressStore.getString(context, "basic_legacy_tab", BasicTab.DAYS.name))
            }.getOrDefault(BasicTab.DAYS)
        )
    }
    val listState = rememberPersistentLazyListState(
        key = "basic_legacy_${selectedTab.name}",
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
                    .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 10.dp),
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
                            .testTag("basic_meanings_back_btn")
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
                            text = "기초 표현",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "दिन, बार, १-१०० नम्बर, १ लाख-१० करोड, समय",
                            fontSize = 11.sp,
                            color = MinimalTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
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

        // 2. Horizontal Tab Filter Chips
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(BasicTab.values()) { tab ->
                val isSelected = selectedTab == tab
                val tabInteraction = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MinimalBorderSubtle),
                    modifier = Modifier
                        .pressScale(tabInteraction, pressedScale = 0.93f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(
                            interactionSource = tabInteraction,
                            indication = LocalIndication.current
                        ) {
                            selectedTab = tab
                            StudyProgressStore.putString(context, "basic_legacy_tab", tab.name)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tab.label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

        // 3. Tab Body Content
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
                when (selectedTab) {
                    BasicTab.DAYS -> {
                        item(key = "bm_days") { Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "bm_days")) { DaysOfWeekSection(onSpeak = { viewModel.speakKorean(it) }) } }
                    }
                    BasicTab.NUMBERS_TABLE -> {
                        item(key = "bm_numbers") { Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "bm_numbers")) { Numbers1To100TableSection(onSpeak = { viewModel.speakKorean(it) }) } }
                    }
                    BasicTab.MONTHS -> {
                        item(key = "bm_months") { Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "bm_months")) { MonthsSection(onSpeak = { viewModel.speakKorean(it) }) } }
                    }
                    BasicTab.DAYS_OF_MONTH -> {
                        item(key = "bm_dom") { Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "bm_dom")) { DaysOfMonthSection(onSpeak = { viewModel.speakKorean(it) }) } }
                    }
                    BasicTab.LARGE_NUMBERS -> {
                        item(key = "bm_large") { Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "bm_large")) { LargeNumbersCountingSection(onSpeak = { viewModel.speakKorean(it) }) } }
                    }
                    BasicTab.TIME -> {
                        item(key = "bm_time") { Box(modifier = Modifier.fillMaxWidth().depthScrollEffect(listState, "bm_time")) { HowToTellTimeSection(onSpeak = { viewModel.speakKorean(it) }) } }
                    }
                }
            }
        }
    }
}

// ==========================================
// 1. DAYS OF THE WEEK (दिन तथा बारहरू)
// ==========================================
@Composable
private fun DaysOfWeekSection(onSpeak: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeaderCard(
            title = "요일 · बारहरू",
            description = "कोरियाली भाषामा ७ दिनका नामहरू प्रकृति (सूर्य, चन्द्रमा, आगो, पानी, काठ, धातु, माटो) सँग सम्बन्धित छन्। नियम: [मूल शब्द] + 요일 (बार)"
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
            VocabularyItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }

        Spacer(modifier = Modifier.height(6.dp))

        SectionHeaderCard(
            title = "दिन सम्बन्धी आधारभूत शब्दहरू",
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
            VocabularyItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }
    }
}

// ==========================================
// 2. NUMBERS 1 TO 100 HORIZONTALLY SCROLLABLE TABLE
// ==========================================
@Composable
private fun Numbers1To100TableSection(onSpeak: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeaderCard(
            title = "१ देखि १०० सम्म दुवै संख्या प्रणाली (Numbers 1-100 Table)",
            description = "तलको तालिका दायाँ-बायाँ (horizontally) सार्न सकिन्छ। कोरियाली भाषामा दुई प्रकारका नम्बर हुन्छन्: १) Sino-Korean (한자어) र २) Pure Korean (고유어)।"
        )

        // System Difference Info Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            border = BorderStroke(1.dp, MinimalBorderSubtle)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "💡 दुई संख्या प्रणालीको प्रयोग:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "• Sino-Korean (한자어 수): मिति, मिनेट, सेकेन्ड, मूल्य/पैसा (원), फोन नम्बर, बस नम्बर, तला (층)।\n• Pure Korean (고유어 수): समयको घण्टा (시), उमेर (살), वस्तु तथा मानिस गन्दा (개, 명, 마리, 병...)।",
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = MinimalTextSecondary
                )
            }
        }

        // Horizontal Scrollable Comparison Table
        val hScrollState = rememberPersistentScrollState("basic_legacy_numbers_hscroll")

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MinimalBorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(hScrollState)
                ) {
                    // Table Header Row
                    Row(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f))
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("#", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(36.dp))
                        Text("Sino-Korean (한자어)", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(128.dp))
                        Text("Pure Korean (고유어)", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(128.dp))
                        Text("Pronunciation", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(150.dp))
                        Text("Listen", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(52.dp))
                    }

                    HorizontalDivider(color = MinimalBorderSubtle, thickness = 1.dp)

                    val numberList = rememberNumbersData()

                    numberList.forEachIndexed { idx, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (idx % 2 == 1) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                                    else MaterialTheme.colorScheme.surface
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${item.num}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.width(36.dp), color = MaterialTheme.colorScheme.primary)
                            Text(item.sino, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.width(128.dp), color = MaterialTheme.colorScheme.onSurface)
                            Text(item.pure, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.width(128.dp), color = MaterialTheme.colorScheme.onSurface)
                            Text(item.pronunciation, fontSize = 11.5.sp, modifier = Modifier.width(150.dp), color = MinimalTextSecondary)
                            IconButton(
                                onClick = { onSpeak("${item.sino}, ${item.pure}") },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Listen", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                            }
                        }
                        if (idx < numberList.size - 1) {
                            HorizontalDivider(color = MinimalBorderSubtle.copy(alpha = 0.7f), thickness = 1.dp)
                        }
                    }
                }
                StudyTableScrollBar(scrollState = hScrollState)
            }
        }
    }
}

// ==========================================
// 3. MONTHS IN KOREAN (महिनाहरू - 1월 ~ 12월)
// ==========================================
@Composable
private fun MonthsSection(onSpeak: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeaderCard(
            title = "월 (Months of the Year / कोरियाली महिनाहरू)",
            description = "नियम: Sino-Korean संख्या + 월 (Month)। विशेष ध्यान: ६ महिना (유월) र १० महिना (시월) को उच्चारणमा 'ㄱ' र 'ㅂ' हट्छ!"
        )

        val months = listOf(
            Triple("1월 [일월]", "January", "जनवरी (पहिलो महिना)"),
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
            VocabularyItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }

        Spacer(modifier = Modifier.height(4.dp))

        VocabularyItemCard(
            korean = "몇 월이에요?",
            english = "Which month is it?",
            nepali = "कुन महिना हो?",
            onSpeak = onSpeak
        )
    }
}

// ==========================================
// 4. DAYS OF THE MONTH & 25TH (मिति र गतेहरू)
// ==========================================
@Composable
private fun DaysOfMonthSection(onSpeak: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeaderCard(
            title = "일 / 날짜 (Days of the Month / गते तथा तारिख)",
            description = "नियम: Sino-Korean संख्या + 일 (गते/तारिख)। जस्तै २५ गते: 25일 [이십오일] भनिन्छ।"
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
            VocabularyItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }

        Spacer(modifier = Modifier.height(6.dp))

        SectionHeaderCard(
            title = "दिन गणना गर्ने परम्परागत कोरियाली शब्दहरू (Duration)",
            description = "कति दिनको अवधि हो भनेर बताउँदा प्रयोग हुने परम्परागत शब्दहरू:"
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
            VocabularyItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }
    }
}

// ==========================================
// 5. LARGE NUMBERS COUNTING (१ लाख, २ लाख... १० करोड & गणना विधि)
// ==========================================
@Composable
private fun LargeNumbersCountingSection(onSpeak: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeaderCard(
            title = "संख्या कसरी गन्ने र बोल्ने? (How to Count Korean Numbers)",
            description = "कोरियाली भाषामा संख्या गणनाको मुख्य नियम: नेपाली/अंग्रेजीमा ३-३ वटा शून्य (हजार, लाख, करोड) मा एकाइ फेरिन्छ भने, कोरियामा ४-४ वटा शून्य (10,000 = 만 / मान, 100,000,000 = 억 / अक) को आधारमा गणना गरिन्छ!\n\nमूल आधारहरू:\n• 10 = 십 (सिप)\n• 100 = 백 (ब्याक)\n• 1,000 = 천 (छन)\n• 10,000 = 만 (मान)\n• 100,000,000 = 억 (अक)"
        )

        // SPECIAL REQUEST: DETAILED TUTORIAL ON HOW TO COUNT DIGITS (4, 5, 6, 7, 8, 9 DIGITS)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🎯 कोरियन ठूला संख्याहरू बनाउने र गन्ने सुनौलो नियम",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "नेपालीमा ३-३ वटा शून्य (हजार, लाख, करोड) का आधारमा गनिन्छ भने, कोरियनमा दायाँबाट ४-४ वटा अंक (१० हजार = 만 / मान, १० करोड = 억 / अक) को समूह बनाएर गनिन्छ!\n\n💡 सुनौलो सूत्र: कुनै पनि संख्याको दायाँबाट ४ अंक छाडेर कमा (,) वा धर्को कोर्नुहोस् — बाँकी अगाडिको भागलाई '만' (मान) भनिन्छ!",
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // 1) 4-digit number breakdown: 3,450
                NumberExplanationCard(
                    title = "१) ४ अंकको संख्या (4-Digit): ३,४५० (3,450)",
                    korean = "삼천사백오십",
                    pronunciation = "[साम-छन-सा-ब्याक-ओ-सिप]",
                    breakdown = "• 3,000 = 3 (삼) + 1,000 (천) = 삼천 (३ हजार)\n" +
                                "• 400 = 4 (사) + 100 (백) = 사백 (४ सय)\n" +
                                "• 50 = 5 (오) + 10 (십) = 오십 (५०)\n" +
                                "➔ सूत्र: ३ हजार (삼천) + ४ सय (사백) + ५० (오십) = 삼천사백오십",
                    onSpeak = onSpeak
                )

                // 2) 5-digit number breakdown: 35,000
                NumberExplanationCard(
                    title = "२) ५ अंकको संख्या (5-Digit): ३५,००० (35,000)",
                    korean = "삼만 오천",
                    pronunciation = "[साम-मान ओ-छन]",
                    breakdown = "दायाँबाट ४ शून्य गनेर हेरौं: [3] [5,000] -> ३ वटा 만 (१० हजार) र ५ हजार:\n" +
                                "• 30,000 = 3 (삼) + 10,000 (만) = 삼만 (३ मान)\n" +
                                "• 5,000 = 5 (오) + 1,000 (천) = 오천 (५ हजार)\n" +
                                "➔ सूत्र: ३ मान (삼만) + ५ हजार (오천) = 삼만 오천 (३५ हजार)",
                    onSpeak = onSpeak
                )

                // 3) 5-digit number breakdown: 40,000
                NumberExplanationCard(
                    title = "३) ५ अंकको संख्या (5-Digit): ४०,००० (40,000)",
                    korean = "사만",
                    pronunciation = "[सा-मान]",
                    breakdown = "दायाँबाट ४ शून्य गनेर हेरौं: [4] [0,000] -> ४ वटा 만:\n" +
                                "• 4 (사) + 10,000 (만) = 사만 (सा-मान)\n" +
                                "⚠️ ध्यान दिनुहोस्: 'सा-सिप-छन' (४० हजार) कहिल्यै भनिँदैन, सधैं ४ वटा मान = '사만' भनिन्छ!",
                    onSpeak = onSpeak
                )

                // 4) 5-digit complex number: 87,654
                NumberExplanationCard(
                    title = "४) ५ अंकको मिश्रित संख्या: ८७,६५४ (87,654)",
                    korean = "팔만 칠천육백오십사",
                    pronunciation = "[फाल-मान छिल-छन-युक-ब्याक-ओ-सिप-सा]",
                    breakdown = "दायाँबाट छुट्याउँदा: [8] 만 + [7,654]:\n" +
                                "• 80,000 = 8 (팔) + 10,000 (만) = 팔만 (८ मान)\n" +
                                "• 7,000 = 7 (칠) + 1,000 (천) = 칠천 (७ हजार)\n" +
                                "• 600 = 6 (육) + 100 (백) = 육백 (६ सय)\n" +
                                "• 54 = 50 (오십) + 4 (사) = 오십사 (५४)\n" +
                                "➔ जम्मा: 팔만 칠천육백오십사",
                    onSpeak = onSpeak
                )

                // 5) 6-digit number (लाख): ३५०,००० (350,000 = ३ लाख ५० हजार)
                NumberExplanationCard(
                    title = "५) ६ अंकको संख्या (लाख / 6-Digit): ३५०,००० (350,000)",
                    korean = "삼십오만",
                    pronunciation = "[साम-सिप-ओ-मान]",
                    breakdown = "दायाँबाट ४ अंक छाड्दा: [35] [0,000] -> ३५ वटा '만' (१० हजार):\n" +
                                "• 350,000 = 35 (삼십오) + 10,000 (만) = 삼십오만\n" +
                                "नेपालीमा ३ लाख ५० हजार भनिन्छ, तर कोरियामा ३५ वटा 'मान' (삼십오만) भनिन्छ!",
                    onSpeak = onSpeak
                )

                // 6) 6-digit complex number: ४८२,३०० (482,300)
                NumberExplanationCard(
                    title = "६) ६ अंकको मिश्रित संख्या: ४८२,३०० (482,300)",
                    korean = "사십팔만 이천삼백",
                    pronunciation = "[सा-सिप-फाल-मान इ-छन-साम-ब्याक]",
                    breakdown = "दायाँबाट ४ अंक छुट्याउँदा: [48] 만 + [2,300]:\n" +
                                "• 480,000 = 48 (사십팔) + 만 = 사십팔만 (४८ मान)\n" +
                                "• 2,300 = 2,000 (이천) + 300 (삼백) = 이천삼백 (२ हजार ३ सय)\n" +
                                "➔ जम्मा: 사십팔만 이천삼백 (४ लाख ८२ हजार ३ सय)",
                    onSpeak = onSpeak
                )

                // 7) 7-digit number (१० लाख / दस लाख / Million): २,५००,००० (कोरियाको मासिक तलब)
                NumberExplanationCard(
                    title = "७) ७ अंकको संख्या (१० लाख / 7-Digit): २,५००,००० (2,500,000)",
                    korean = "이백오십만",
                    pronunciation = "[इ-ब्याक-ओ-सिप-मान]",
                    breakdown = "दायाँबाट ४ अंक छुट्याउँदा: [250] [0,000] -> २५० वटा '만':\n" +
                                "• 2,500,000 = 250 (이백오십) + 10,000 (만) = 이백오십만\n" +
                                "💡 कोरियामा २५ लाख वन (२५० मान वन) सामान्य मासिक तलब हो!",
                    onSpeak = onSpeak
                )

                // 8) 7-digit complex number: ७,३४५,६०० (7,345,600)
                NumberExplanationCard(
                    title = "८) ७ अंकको मिश्रित संख्या: ७,३४५,६०० (7,345,600)",
                    korean = "칠백삼십사만 오천육백",
                    pronunciation = "[छिल-ब्याक-साम-सिप-सा-मान ओ-छन-युक-ब्याक]",
                    breakdown = "दायाँबाट ४ अंक छुट्याउँदा: [734] 만 + [5,600]:\n" +
                                "• 7,340,000 = 734 (칠백삼십사) + 만 = 칠백삼십사만\n" +
                                "• 5,600 = 5,000 (오천) + 600 (육백) = 오천육백\n" +
                                "➔ जम्मा: 칠백삼십사만 오천육백 (७३ लाख ४५ हजार ६ सय)",
                    onSpeak = onSpeak
                )

                // 9) 8-digit number (करोड / 8-Digit): ४०,०००,००० (40,000,000 = ४ करोड वन)
                NumberExplanationCard(
                    title = "९) ८ अंकको संख्या (करोड / 8-Digit): ४०,०००,००० (40,000,000)",
                    korean = "사천만",
                    pronunciation = "[सा-छन-मान]",
                    breakdown = "दायाँबाट ४ अंक छुट्याउँदा: [4,000] [0,000] -> ४ हजार वटा '만':\n" +
                                "• 40,000,000 = 4,000 (사천) + 10,000 (만) = 사천만 (४ करोड वन)\n" +
                                "नेपालीमा ४ करोड, तर कोरियामा ४,००० मान (사천만)!",
                    onSpeak = onSpeak
                )

                // 10) 9-digit number (१० करोड = 억 / 9-Digit): १२०,०००,००० (120,000,000 = १२ करोड)
                NumberExplanationCard(
                    title = "१०) ९ अंकको संख्या (१० करोड = '억' / 9-Digit): १२०,०००,००० (120,000,000)",
                    korean = "일억 이천만",
                    pronunciation = "[इर-अक इ-छन-मान]",
                    breakdown = "८ वटा शून्य = '억' (१० करोड) को आधार:\n" +
                                "दायाँबाट ८ अंक छुट्याउँदा: [1] 억 + [2,000] 만:\n" +
                                "• 100,000,000 = 1 (일) + 억 = 일억 (१० करोड)\n" +
                                "• 20,000,000 = 2,000 (이천) + 만 = 이천만 (२ करोड)\n" +
                                "➔ जम्मा: 일억 이천만 (१२ करोड वन)",
                    onSpeak = onSpeak
                )
            }
        }

        val largeNumbers = listOf(
            Triple("10,000 [일만 / 만]", "10 Thousand", "१० हजार (४ वटा शून्य = 만) ⭐"),
            Triple("35,000 [삼만 오천]", "35 Thousand", "३५ हजार (३ मान ५ हजार) ⭐"),
            Triple("40,000 [사만]", "40 Thousand", "४० हजार (४ मान) ⭐"),
            Triple("100,000 [십만]", "1 Lakh (100,000)", "१ लाख (१० वटा '만' = 십만) ⭐"),
            Triple("200,000 [이십만]", "2 Lakh (200,000)", "२ लाख (२० वटा '만' = 이십만) ⭐"),
            Triple("300,000 [삼십만]", "3 Lakh (300,000)", "३ लाख (३० वटा '만' = 삼십만) ⭐"),
            Triple("400,000 [사십만]", "4 Lakh (400,000)", "४ लाख (४० वटा '만' = 사십만)"),
            Triple("500,000 [오십만]", "5 Lakh (500,000)", "५ लाख (५० वटा '만' = 오십만)"),
            Triple("1,000,000 [백만]", "10 Lakh / 1 Million", "१० लाख (१०० वटा '만' = 백만)"),
            Triple("2,000,000 [이백만]", "20 Lakh / 2 Million", "२० लाख (이백만 - कोरियामा मासिक तलब उदाहरण)"),
            Triple("5,000,000 [오백만]", "50 Lakh / 5 Million", "५० लाख (५०० वटा '만' = 오백만)"),
            Triple("10,000,000 [천만]", "1 Crore / 10 Million", "१ करोड (१००० वटा '만' = 천만)"),
            Triple("20,000,000 [이천만]", "2 Crore / 20 Million", "२ करोड (इ-छन-मान)"),
            Triple("50,000,000 [오천만]", "5 Crore / 50 Million", "५ करोड (ओ-छन-मान)"),
            Triple("100,000,000 [일억 / 억]", "10 Crores / 100 Million", "१० करोड (आठवटा शून्य = 1억 / 일억) ⭐"),
            Triple("1,000,000,000 [십억]", "100 Crores / 1 Billion", "१०० करोड (१ अर्ब = 십억)")
        )

        largeNumbers.forEach { (kr, eng, nep) ->
            VocabularyItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Practical calculation examples card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            border = BorderStroke(1.dp, MinimalBorderSubtle)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = "💵 व्यावहारिक मूल्य गणना उदाहरण:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(text = "• 3,450원 = 삼천사백오십 원 (३ हजार ४ सय ५० वन)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(text = "• 35,000원 = 삼만 오천 원 (३५ हजार वन)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(text = "• 40,000원 = 사만 원 (४० हजार वन)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(text = "• 350,000원 = 삼십오만 원 (३ लाख ५० हजार वन)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(text = "• 2,500,000원 = 이백오십만 원 (२५ लाख वन / कोरियाली तलब)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(text = "• 120,000,000원 = 일억 이천만 원 (१२ करोड वन)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

// ==========================================
// 6. HOW TO TELL TIME (समय बताउने तरिका)
// ==========================================
@Composable
private fun HowToTellTimeSection(onSpeak: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeaderCard(
            title = "시간 말하기 (How to Tell Time in Korean / समय भन्न सिकाउने)",
            description = "⭐ सुनौलो सूत्र:\nघण्टा (Hour) = Pure Korean (고유어) + 시\nमिनेट (Minute) = Sino-Korean (한자어) + 분\nसेकेन्ड (Second) = Sino-Korean (한자어) + 초"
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
                        Text(text = row[0], fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        if (row.size > 1) {
                            Text(text = row[1], fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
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
                Text(text = "• 5분 = 오 분 (५ मिनेट)\n• 10분 = 십 분 (१० मिनेट)\n• 15분 = 십오 분 (१५ मिनेट)\n• 30분 / 반 = 삼십 분 वा 반 (आधा / साढ़े ३० मिनेट)\n• 45분 = 사십오 분 (४५ मिनेट)", fontSize = 11.sp, lineHeight = 18.sp, color = MaterialTheme.colorScheme.onSurface)
            }
        }

        // AM / PM terms
        SectionHeaderCard(
            title = "समयका भागहरू (AM / PM / दिनका प्रहर)",
            description = "오전 (AM), 오후 (PM), 새벽 (मिरमिरे), 아침 (बिहान), 점심 (दिउँसो), 저녁 (साँझ), 밤 (राति)"
        )

        // Real practical clock sentences with audio
        val timeSentences = listOf(
            Triple("지금 몇 시예요?", "What time is it now?", "अहिले कति बज्यो?"),
            Triple("오후 2시 30분이에요.", "It's 2:30 PM", "दिउँसो २ बजरे ३० मिनेट गयो। (오후 두 시 삼십 분이에요)"),
            Triple("오후 두 시 반이에요.", "It's 2:30 PM (half past two)", "दिउँसो साढे २ बज्यो। (반 = आधा/साढे) ⭐"),
            Triple("오전 7시 15분이에요.", "It's 7:15 AM", "बिहान ७:१५ बज्यो। (오전 일곱 시 십오 분이에요)"),
            Triple("밤 10시 정각이에요.", "It's exactly 10:00 PM", "राति ठ्याक्कै १० बज्यो। (정각 = ठ्याक्कै)"),
            Triple("몇 시에 만날까요?", "What time shall we meet?", "कति बजे भेटौं?"),
            Triple("3시에 만나요.", "Let's meet at 3:00.", "३ बजे भेटौं। (세 시에 만나요)")
        )

        timeSentences.forEach { (kr, eng, nep) ->
            VocabularyItemCard(korean = kr, english = eng, nepali = nep, onSpeak = onSpeak)
        }
    }
}

// ==========================================
// SHARED HELPER COMPOSABLES
// ==========================================
@Composable
private fun SectionHeaderCard(title: String, description: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(3.dp))
            Text(text = description, fontSize = 11.sp, lineHeight = 16.sp, color = MinimalTextSecondary)
        }
    }
}

@Composable
private fun VocabularyItemCard(
    korean: String,
    english: String,
    nepali: String,
    onSpeak: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = korean,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = nepali,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (english.isNotEmpty()) {
                    Text(
                        text = english,
                        fontSize = 11.sp,
                        color = MinimalTextSecondary
                    )
                }
            }

            IconButton(
                onClick = {
                    val cleanKr = korean.substringBefore("[").replace("⚠️", "").replace("⭐", "").trim()
                    onSpeak(cleanKr)
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Pronounce",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun NumberExplanationCard(
    title: String,
    korean: String,
    pronunciation: String,
    breakdown: String,
    onSpeak: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MinimalBorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$korean $pronunciation",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = { onSpeak(korean) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Pronounce",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "💡 कसरी बन्यो र गन्ने तरिका (Breakdown):\n$breakdown",
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Data model for 1-100 numbers table
private data class NumberRow(
    val num: Int,
    val sino: String,
    val pure: String,
    val pronunciation: String
)

private fun rememberNumbersData(): List<NumberRow> {
    val sinoOnes = listOf("", "일", "이", "삼", "사", "오", "육", "칠", "팔", "구")
    val pureTens = mapOf(
        10 to "열", 20 to "스물", 30 to "서른", 40 to "마흔",
        50 to "쉰", 60 to "예순", 70 to "일흔", 80 to "여든", 90 to "아흔"
    )
    val pureOnes = listOf("", "하나", "둘", "셋", "넷", "다섯", "여섯", "일곱", "여덟", "아홉")

    val list = mutableListOf<NumberRow>()
    for (i in 1..100) {
        val sino = when {
            i == 100 -> "백"
            i < 10 -> sinoOnes[i]
            i == 10 -> "십"
            i < 20 -> "십" + sinoOnes[i % 10]
            i % 10 == 0 -> sinoOnes[i / 10] + "십"
            else -> sinoOnes[i / 10] + "십" + sinoOnes[i % 10]
        }

        val pure = when {
            i == 100 -> "온 (백)"
            i < 10 -> pureOnes[i]
            i % 10 == 0 -> pureTens[i] ?: ""
            else -> (pureTens[(i / 10) * 10] ?: "") + pureOnes[i % 10]
        }

        val pron = when (i) {
            1 -> "इल् / हाना"
            2 -> "ई / थुल"
            3 -> "साम् / सेत्"
            4 -> "सा / नेत्"
            5 -> "ओ / थासत्"
            6 -> "युक / यसत्"
            7 -> "छिल् / इल्गोप्"
            8 -> "फाल / यदल्"
            9 -> "खु / आहोप्"
            10 -> "सिप् / योल"
            20 -> "इसिप् / सुमुल"
            25 -> "इसिप-ओ / सुमुल्-थासत्"
            30 -> "साम्सिप् / सोरुन्"
            50 -> "ओसिप् / सुइन्"
            100 -> "ब्याक / ओन्"
            else -> "$sino / $pure"
        }

        list.add(NumberRow(num = i, sino = sino, pure = pure, pronunciation = pron))
    }
    return list
}
