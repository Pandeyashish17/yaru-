package com.example

import com.example.data.DailyHomeworkRepository
import com.example.data.HomeworkCategory
import com.example.data.HomeworkQuestionDirection
import com.example.data.StudyProgressStore
import com.example.util.DailyLessonNotification
import com.example.util.DailyStudyContentPicker
import com.example.util.StudyReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DailyHomeworkAndRandomnessTest {

    private val appContext get() = RuntimeEnvironment.getApplication()

    @Before
    fun resetPrefs() {
        StudyProgressStore.clearAll(appContext)
    }

    private fun dayMillis(year: Int, month: Int, day: Int): Long {
        return Calendar.getInstance().apply {
            set(year, month, day, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun dailyHomeworkMixesAllSevenCategoriesWithTwentyUniqueItems() {
        val day1 = dayMillis(2026, Calendar.MAY, 15)
        val state = DailyHomeworkRepository.getTodayHomework(appContext, day1)

        assertEquals(20, state.items.size)
        val uniqueKorean = state.items.map { it.korean.trim().lowercase() }.toSet()
        assertEquals(20, uniqueKorean.size)

        val countsByCategory = state.items.groupingBy { it.category }.eachCount()
        HomeworkCategory.entries.forEach { cat ->
            assertEquals(
                "Category ${cat.name} should match its daily quota",
                cat.dailyQuota,
                countsByCategory[cat] ?: 0
            )
        }
    }

    @Test
    fun dailyHomeworkPersistsSameDayAndRefreshesWithoutOverlapNextDay() {
        val day1 = dayMillis(2026, Calendar.MAY, 15)
        val day2 = day1 + TimeUnit.DAYS.toMillis(1)

        val firstLoad = DailyHomeworkRepository.getTodayHomework(appContext, day1)
        val studiedAfterToggle = DailyHomeworkRepository.setItemStudied(
            context = appContext,
            itemId = firstLoad.items.first().id,
            studied = true,
            nowMillis = day1
        )
        assertEquals(1, studiedAfterToggle.studiedCount)

        val secondLoadSameDay = DailyHomeworkRepository.getTodayHomework(appContext, day1)
        assertEquals(firstLoad.items.map { it.id }, secondLoadSameDay.items.map { it.id })
        assertEquals(1, secondLoadSameDay.studiedCount)

        val nextDayLoad = DailyHomeworkRepository.getTodayHomework(appContext, day2)
        assertEquals(20, nextDayLoad.items.size)
        assertEquals(0, nextDayLoad.studiedCount)
        assertFalse(nextDayLoad.testCompleted)

        val day1Ids = firstLoad.items.mapTo(HashSet()) { it.id }
        val overlap = nextDayLoad.items.count { it.id in day1Ids }
        assertEquals("Next day should not repeat any item while pools have plenty of unused entries", 0, overlap)
    }

    @Test
    fun homeworkTestGeneratesTwentyValidMultipleChoiceQuestions() {
        val day1 = dayMillis(2026, Calendar.MAY, 15)
        val state = DailyHomeworkRepository.getTodayHomework(appContext, day1)
        val questions = DailyHomeworkRepository.generateTestQuestions(appContext, state.items)

        assertEquals(20, questions.size)
        assertEquals(state.items.map { it.id }.toSet(), questions.map { it.item.id }.toSet())

        questions.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.correctIndex in 0..3)
            val chosenCorrect = q.options[q.correctIndex]
            val expectedCorrect = if (q.direction == HomeworkQuestionDirection.KOREAN_TO_MEANING) {
                q.item.compactMeaningLabel()
            } else {
                q.item.korean
            }
            assertEquals(expectedCorrect, chosenCorrect)
        }
    }

    @Test
    fun wordAndGrammarOfDayRefreshDailyWithoutRepeatingConsecutively() {
        val day1 = dayMillis(2026, Calendar.MAY, 15)
        val day2 = day1 + TimeUnit.DAYS.toMillis(1)

        val w1 = DailyStudyContentPicker.pickWordOfTheDay(appContext, nowMillis = day1)
        val w1RepeatSameDay = DailyStudyContentPicker.pickWordOfTheDay(appContext, nowMillis = day1)
        assertEquals(w1.title, w1RepeatSameDay.title)

        val seenWords = mutableSetOf(w1.title)
        val w2 = DailyStudyContentPicker.pickWordOfTheDay(appContext, nowMillis = day2)
        assertTrue("Day 2 word should differ from Day 1", seenWords.add(w2.title))

        // Force fresh pulls across consecutive draws should not repeat
        repeat(8) {
            val fresh = DailyStudyContentPicker.pickWordOfTheDay(appContext, nowMillis = day2, forceFresh = true)
            assertTrue("Fresh word should not repeat recent words", seenWords.add(fresh.title))
        }

        val g1 = DailyStudyContentPicker.pickGrammarOfTheDay(appContext, nowMillis = day1)
        val g1RepeatSameDay = DailyStudyContentPicker.pickGrammarOfTheDay(appContext, nowMillis = day1)
        assertEquals(g1.title, g1RepeatSameDay.title)

        val seenGrammar = mutableSetOf(g1.title)
        val g2 = DailyStudyContentPicker.pickGrammarOfTheDay(appContext, nowMillis = day2)
        assertNotEquals(g1.title, g2.title)
        seenGrammar.add(g2.title)

        repeat(8) {
            val freshG = DailyStudyContentPicker.pickGrammarOfTheDay(appContext, nowMillis = day2, forceFresh = true)
            assertTrue("Fresh grammar should not repeat recent grammar", seenGrammar.add(freshG.title))
        }
    }

    @Test
    fun dailyLessonDetailLoadsRichExamplesAndMeaningsForWordAndGrammar() {
        val wordDetail = DailyStudyContentPicker.loadLessonDetail(
            context = appContext,
            lessonType = DailyLessonNotification.LESSON_TYPE_WORD,
            lessonKey = "먹다"
        )
        assertEquals("Word of the Day", wordDetail.headerLabel)
        assertEquals("먹다", wordDetail.koreanTitle)
        assertTrue(wordDetail.englishMeanings.isNotEmpty())
        assertTrue(wordDetail.nepaliMeanings.isNotEmpty())
        assertTrue("Expected multiple example sentences for 먹다", wordDetail.examples.size >= 3)

        val pickedGrammar = DailyStudyContentPicker.pickGrammarOfTheDay(appContext)
        val grammarDetail = DailyStudyContentPicker.loadLessonDetail(
            context = appContext,
            lessonType = pickedGrammar.lessonType,
            lessonKey = pickedGrammar.lessonKey
        )
        assertEquals("Grammar of the Day", grammarDetail.headerLabel)
        assertTrue(grammarDetail.koreanTitle.isNotBlank())
        assertTrue(
            grammarDetail.englishMeanings.isNotEmpty() || grammarDetail.nepaliMeanings.isNotEmpty()
        )
        assertTrue(grammarDetail.examples.isNotEmpty())
    }

    @Test
    fun notificationContentLaunchIntentCarriesDistinctLessonExtras() {
        val wordIntent = StudyReminderScheduler.buildContentLaunchIntent(
            context = appContext,
            lessonType = StudyReminderScheduler.LESSON_TYPE_WORD,
            lessonKey = "가다"
        )
        assertEquals(
            StudyReminderScheduler.LESSON_TYPE_WORD,
            wordIntent.getStringExtra(StudyReminderScheduler.EXTRA_DAILY_LESSON_TYPE)
        )
        assertEquals(
            "가다",
            wordIntent.getStringExtra(StudyReminderScheduler.EXTRA_DAILY_LESSON_KEY)
        )

        val grammarIntent = StudyReminderScheduler.buildContentLaunchIntent(
            context = appContext,
            lessonType = StudyReminderScheduler.LESSON_TYPE_GRAMMAR,
            lessonKey = "v_0:아야/어야 되다"
        )
        assertEquals(
            StudyReminderScheduler.LESSON_TYPE_GRAMMAR,
            grammarIntent.getStringExtra(StudyReminderScheduler.EXTRA_DAILY_LESSON_TYPE)
        )
        assertEquals(
            "v_0:아야/어야 되다",
            grammarIntent.getStringExtra(StudyReminderScheduler.EXTRA_DAILY_LESSON_KEY)
        )
        assertNotEquals(wordIntent.action, grammarIntent.action)
    }
}
