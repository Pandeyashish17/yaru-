package com.example.util

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar
import java.util.Locale

data class ReminderSlot(
    val id: Int,
    val hour: Int,
    val minute: Int
) {
    fun formatLabel(): String {
        val amPm = if (hour < 12) "AM" else "PM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format(Locale.US, "%d:%02d %s", displayHour, minute, amPm)
    }
}

data class ReminderMessage(
    val title: String,
    val body: String
)

object StudyReminderScheduler {

    const val ACTION_STUDY_REMINDER = "com.aistudio.koreangrammar.kgnp.ACTION_STUDY_REMINDER"
    const val ACTION_WORD_OF_DAY = "com.aistudio.koreangrammar.kgnp.ACTION_WORD_OF_DAY"
    const val ACTION_GRAMMAR_OF_DAY = "com.aistudio.koreangrammar.kgnp.ACTION_GRAMMAR_OF_DAY"
    const val EXTRA_SLOT_ID = "extra_slot_id"

    const val WORD_OF_DAY_SLOT_ID = 2001
    const val GRAMMAR_OF_DAY_SLOT_ID = 2002
    const val WORD_OF_DAY_HOUR = 8
    const val WORD_OF_DAY_MINUTE = 0
    const val GRAMMAR_OF_DAY_HOUR = 19
    const val GRAMMAR_OF_DAY_MINUTE = 0

    private const val CHANNEL_ID = "korean_study_reminders"
    private const val CHANNEL_NAME = "Daily Study Reminders"
    private const val CHANNEL_DESCRIPTION = "Direct accountability nudges to keep your Korean study consistent."

    private const val DAILY_LESSONS_CHANNEL_ID = "korean_daily_word_grammar"
    private const val DAILY_LESSONS_CHANNEL_NAME = "Word & Grammar of the Day"
    private const val DAILY_LESSONS_CHANNEL_DESCRIPTION = "Morning word and evening grammar with English, Nepali, and example sentences."

    private const val PREFS_NAME = "study_reminders_prefs"
    private const val KEY_ENABLED = "reminders_enabled"
    private const val KEY_DAILY_LESSONS_ENABLED = "daily_lessons_enabled"
    private const val KEY_PER_DAY = "reminders_per_day"
    private const val KEY_PERMISSION_PROMPTED = "reminders_permission_prompted"
    private const val KEY_LAST_MESSAGE_INDEX = "last_message_index"

    private const val TEST_NOTIFICATION_ID = 9099
    private const val TEST_WORD_NOTIFICATION_ID = 9100
    private const val TEST_GRAMMAR_NOTIFICATION_ID = 9101

    val ALL_SLOTS: List<ReminderSlot> = listOf(
        ReminderSlot(id = 1001, hour = 9, minute = 0),
        ReminderSlot(id = 1002, hour = 12, minute = 30),
        ReminderSlot(id = 1003, hour = 16, minute = 0),
        ReminderSlot(id = 1004, hour = 19, minute = 30),
        ReminderSlot(id = 1005, hour = 21, minute = 45)
    )

    val FOUR_SLOT_INDICES: List<Int> = listOf(0, 1, 2, 4)

    val REMINDER_MESSAGES: List<ReminderMessage> = listOf(
        ReminderMessage(
            title = "Still ignoring Korean?",
            body = "You've had hours today. Open the app for 5 minutes and stop making excuses."
        ),
        ReminderMessage(
            title = "Day's moving. Your Korean isn't.",
            body = "Scrolling won't conjugate verbs for you. Knock out one lesson right now."
        ),
        ReminderMessage(
            title = "Same goal, zero action?",
            body = "Stop waiting to feel motivated. Open one card and read it out loud."
        ),
        ReminderMessage(
            title = "Checking in again.",
            body = "You said you'd learn Korean. Put five real minutes into it right now."
        ),
        ReminderMessage(
            title = "No excuses today.",
            body = "Everyone wants to speak Korean until it's time to actually open the book."
        ),
        ReminderMessage(
            title = "Quick reality check.",
            body = "The time you spent avoiding study was already enough for a full chapter."
        ),
        ReminderMessage(
            title = "Break's over.",
            body = "You know you're procrastinating. Tap this and read five lines now."
        ),
        ReminderMessage(
            title = "Read this twice.",
            body = "Wishing you knew Korean won't teach you Korean. Five minutes. Go."
        ),
        ReminderMessage(
            title = "Seriously?",
            body = "Still letting distractions win today? Fix that with one quick session right now."
        ),
        ReminderMessage(
            title = "Tomorrow isn't a plan.",
            body = "Stop pushing it to 'later.' Open your Saved Deck and review five cards."
        ),
        ReminderMessage(
            title = "Be honest with yourself.",
            body = "Did you really not have 5 spare minutes today? Open one grammar pattern."
        ),
        ReminderMessage(
            title = "Again?",
            body = "You already picked up your phone. Use the next 3 minutes to learn something real."
        ),
        ReminderMessage(
            title = "Don't sleep on your own goal.",
            body = "Small habits build fluency—skipping them doesn't. Do one page before you put the phone down."
        ),
        ReminderMessage(
            title = "Excuses don't translate.",
            body = "Korean won't learn itself while you scroll. Tap in and read 10 words."
        ),
        ReminderMessage(
            title = "Before the day slips away—",
            body = "Are you ending another day without touching Korean? Open the app right now."
        ),
        ReminderMessage(
            title = "Stop stalling.",
            body = "You don't need an hour. You need to stop postponing five minutes of focus."
        )
    )

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ENABLED, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply()
        if ((enabled || isDailyLessonsEnabled(context)) && hasNotificationPermission(context)) {
            scheduleAll(context)
        } else {
            cancelAll(context)
        }
    }

    fun isDailyLessonsEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_DAILY_LESSONS_ENABLED, true)

    fun setDailyLessonsEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_DAILY_LESSONS_ENABLED, enabled).apply()
        if (hasNotificationPermission(context)) {
            scheduleAll(context)
        } else if (!enabled && !isEnabled(context)) {
            cancelAll(context)
        }
    }

    fun getRemindersPerDay(context: Context): Int {
        val saved = prefs(context).getInt(KEY_PER_DAY, 5)
        return if (saved == 4) 4 else 5
    }

    fun setRemindersPerDay(context: Context, count: Int) {
        val normalized = if (count == 4) 4 else 5
        prefs(context).edit().putInt(KEY_PER_DAY, normalized).apply()
        if (isEnabled(context) && hasNotificationPermission(context)) {
            scheduleAll(context)
        }
    }

    fun getActiveSlots(perDay: Int): List<ReminderSlot> {
        return if (perDay == 4) {
            FOUR_SLOT_INDICES.map { ALL_SLOTS[it] }
        } else {
            ALL_SLOTS
        }
    }

    fun hasPromptedPermission(context: Context): Boolean =
        prefs(context).getBoolean(KEY_PERMISSION_PROMPTED, false)

    fun markPermissionPrompted(context: Context) {
        prefs(context).edit().putBoolean(KEY_PERMISSION_PROMPTED, true).apply()
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESCRIPTION
            }
            val dailyChannel = NotificationChannel(
                DAILY_LESSONS_CHANNEL_ID,
                DAILY_LESSONS_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = DAILY_LESSONS_CHANNEL_DESCRIPTION
            }
            manager.createNotificationChannel(channel)
            manager.createNotificationChannel(dailyChannel)
        }
    }

    internal fun computeNextTriggerMillis(hour: Int, minute: Int, nowMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis + 10_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return cal.timeInMillis
    }

    internal fun nextMessageIndex(lastIndex: Int, totalMessages: Int): Int {
        if (totalMessages <= 1) return 0
        return (lastIndex + 1).mod(totalMessages)
    }

    fun pickNextMessage(context: Context): ReminderMessage {
        val p = prefs(context)
        val last = p.getInt(KEY_LAST_MESSAGE_INDEX, -1)
        val next = nextMessageIndex(last, REMINDER_MESSAGES.size)
        p.edit().putInt(KEY_LAST_MESSAGE_INDEX, next).apply()
        return REMINDER_MESSAGES[next]
    }

    fun scheduleAll(context: Context) {
        val appContext = context.applicationContext
        ensureChannel(appContext)
        cancelAll(appContext)

        if (!hasNotificationPermission(appContext)) return

        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = System.currentTimeMillis()

        if (isEnabled(appContext)) {
            val slots = getActiveSlots(5)
            slots.forEach { slot ->
                val triggerAt = computeNextTriggerMillis(slot.hour, slot.minute, now)
                val pendingIntent = buildAlarmPendingIntent(appContext, ACTION_STUDY_REMINDER, slot.id)
                alarmManager.setInexactRepeating(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
                )
            }
        }

        if (isDailyLessonsEnabled(appContext)) {
            val wordTrigger = computeNextTriggerMillis(WORD_OF_DAY_HOUR, WORD_OF_DAY_MINUTE, now)
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                wordTrigger,
                AlarmManager.INTERVAL_DAY,
                buildAlarmPendingIntent(appContext, ACTION_WORD_OF_DAY, WORD_OF_DAY_SLOT_ID)
            )
            val grammarTrigger = computeNextTriggerMillis(GRAMMAR_OF_DAY_HOUR, GRAMMAR_OF_DAY_MINUTE, now)
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                grammarTrigger,
                AlarmManager.INTERVAL_DAY,
                buildAlarmPendingIntent(appContext, ACTION_GRAMMAR_OF_DAY, GRAMMAR_OF_DAY_SLOT_ID)
            )
        }
    }

    fun cancelAll(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        ALL_SLOTS.forEach { slot ->
            val pendingIntent = buildAlarmPendingIntent(appContext, ACTION_STUDY_REMINDER, slot.id)
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
        val wordPi = buildAlarmPendingIntent(appContext, ACTION_WORD_OF_DAY, WORD_OF_DAY_SLOT_ID)
        alarmManager.cancel(wordPi)
        wordPi.cancel()
        val grammarPi = buildAlarmPendingIntent(appContext, ACTION_GRAMMAR_OF_DAY, GRAMMAR_OF_DAY_SLOT_ID)
        alarmManager.cancel(grammarPi)
        grammarPi.cancel()
    }

    fun showReminderNotification(context: Context, slotId: Int) {
        val appContext = context.applicationContext
        if (!isEnabled(appContext) || !hasNotificationPermission(appContext)) return
        ensureChannel(appContext)
        val message = pickNextMessage(appContext)
        postNotification(appContext, CHANNEL_ID, slotId, message.title, message.body, message.body)
    }

    fun showWordOfTheDayNotification(context: Context, notificationId: Int = WORD_OF_DAY_SLOT_ID, force: Boolean = false): Boolean {
        val appContext = context.applicationContext
        if (!force && !isDailyLessonsEnabled(appContext)) return false
        if (!hasNotificationPermission(appContext)) return false
        ensureChannel(appContext)
        val lesson = DailyStudyContentPicker.pickWordOfTheDay(appContext)
        postNotification(appContext, DAILY_LESSONS_CHANNEL_ID, notificationId, lesson.title, lesson.summary, lesson.bigText)
        return true
    }

    fun showGrammarOfTheDayNotification(context: Context, notificationId: Int = GRAMMAR_OF_DAY_SLOT_ID, force: Boolean = false): Boolean {
        val appContext = context.applicationContext
        if (!force && !isDailyLessonsEnabled(appContext)) return false
        if (!hasNotificationPermission(appContext)) return false
        ensureChannel(appContext)
        val lesson = DailyStudyContentPicker.pickGrammarOfTheDay(appContext)
        postNotification(appContext, DAILY_LESSONS_CHANNEL_ID, notificationId, lesson.title, lesson.summary, lesson.bigText)
        return true
    }

    fun sendTestNotification(context: Context): Boolean {
        val appContext = context.applicationContext
        if (!hasNotificationPermission(appContext)) return false
        ensureChannel(appContext)
        val message = pickNextMessage(appContext)
        postNotification(appContext, CHANNEL_ID, TEST_NOTIFICATION_ID, message.title, message.body, message.body)
        return true
    }

    fun sendTestWordOfTheDay(context: Context): Boolean =
        showWordOfTheDayNotification(context, TEST_WORD_NOTIFICATION_ID, force = true)

    fun sendTestGrammarOfTheDay(context: Context): Boolean =
        showGrammarOfTheDayNotification(context, TEST_GRAMMAR_NOTIFICATION_ID, force = true)

    private fun postNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        summaryText: String,
        bigText: String
    ) {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_study)
            .setContentTitle(title)
            .setContentText(summaryText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission revoked between check and notify
        }
    }

    private fun buildAlarmPendingIntent(
        context: Context,
        action: String,
        slotId: Int
    ): PendingIntent {
        val intent = Intent(context, StudyReminderReceiver::class.java).apply {
            this.action = action
            putExtra(EXTRA_SLOT_ID, slotId)
        }
        return PendingIntent.getBroadcast(
            context,
            slotId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
