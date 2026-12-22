package com.example

import com.example.util.StudyReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StudyReminderSchedulerTest {

    @Test
    fun activeSlotsMatchTwoDaily() {
        val slots = StudyReminderScheduler.getActiveSlots(StudyReminderScheduler.DEFAULT_PER_DAY)
        assertEquals(2, slots.size)
        assertEquals(12, slots[0].hour)
        assertEquals(30, slots[0].minute)
        assertEquals(21, slots[1].hour)
        assertEquals(45, slots[1].minute)
    }

    @Test
    fun reminderMessagesAreAccountableAndRespectful() {
        val messages = StudyReminderScheduler.REMINDER_MESSAGES
        assertTrue(messages.size >= 10)
        messages.forEach { msg ->
            assertTrue(msg.title.isNotBlank())
            assertTrue(msg.body.isNotBlank())
            val combined = "${msg.title} ${msg.body}".lowercase()
            assertFalse("Should not contain demeaning wording", combined.contains("worthless"))
            assertFalse("Should not contain demeaning wording", combined.contains("loser"))
            assertFalse("Should not contain demeaning wording", combined.contains("pathetic"))
            assertFalse("Should not contain demeaning wording", combined.contains("stupid"))
        }
    }

    @Test
    fun messageRotationAdvancesWithoutRepeatingBackToBack() {
        val context = RuntimeEnvironment.getApplication()
        val first = StudyReminderScheduler.pickNextMessage(context)
        val second = StudyReminderScheduler.pickNextMessage(context)
        assertTrue(first.title != second.title || first.body != second.body)
    }

    @Test
    fun computeNextTriggerSchedulesTodayWhenFutureAndTomorrowWhenPast() {
        val base = Calendar.getInstance().apply {
            set(2026, Calendar.MAY, 10, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val futureTrigger = Calendar.getInstance().apply {
            timeInMillis = StudyReminderScheduler.computeNextTriggerMillis(12, 30, base.timeInMillis)
        }
        assertEquals(10, futureTrigger.get(Calendar.DAY_OF_MONTH))
        assertEquals(12, futureTrigger.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, futureTrigger.get(Calendar.MINUTE))

        val pastTrigger = Calendar.getInstance().apply {
            timeInMillis = StudyReminderScheduler.computeNextTriggerMillis(9, 0, base.timeInMillis)
        }
        assertEquals(11, pastTrigger.get(Calendar.DAY_OF_MONTH))
        assertEquals(9, pastTrigger.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, pastTrigger.get(Calendar.MINUTE))
    }

    @Test
    fun preferencesPersistEnabledAndPerDayCount() {
        val context = RuntimeEnvironment.getApplication()
        assertEquals(2, StudyReminderScheduler.getRemindersPerDay(context))

        StudyReminderScheduler.setRemindersPerDay(context, 2)
        assertEquals(2, StudyReminderScheduler.getRemindersPerDay(context))

        StudyReminderScheduler.setEnabled(context, false)
        assertFalse(StudyReminderScheduler.isEnabled(context))

        StudyReminderScheduler.setEnabled(context, true)
        assertTrue(StudyReminderScheduler.isEnabled(context))
    }
}
