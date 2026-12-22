package com.example.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class StudyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            StudyReminderScheduler.ACTION_STUDY_REMINDER -> {
                val slotId = intent.getIntExtra(StudyReminderScheduler.EXTRA_SLOT_ID, 1001)
                StudyReminderScheduler.showReminderNotification(context, slotId)
            }
            StudyReminderScheduler.ACTION_WORD_OF_DAY -> {
                val pendingResult = goAsync()
                val appContext = context.applicationContext
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        StudyReminderScheduler.showWordOfTheDayNotification(appContext)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            StudyReminderScheduler.ACTION_GRAMMAR_OF_DAY -> {
                val pendingResult = goAsync()
                val appContext = context.applicationContext
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        StudyReminderScheduler.showGrammarOfTheDayNotification(appContext)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                if (StudyReminderScheduler.isEnabled(context) ||
                    StudyReminderScheduler.isDailyLessonsEnabled(context)
                ) {
                    StudyReminderScheduler.scheduleAll(context)
                }
            }
        }
    }
}
