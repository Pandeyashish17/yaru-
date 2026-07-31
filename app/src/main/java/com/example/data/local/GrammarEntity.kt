package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_grammar_progress")
data class GrammarEntity(
    @PrimaryKey val id: String,
    val isKnown: Boolean = false,
    val isLearning: Boolean = false,
    val isBookmarked: Boolean = false,
    val timesReviewed: Int = 0,
    val lastReviewedAt: Long = 0L,
    val quizMissesCount: Int = 0
)

@Entity(tableName = "quiz_history")
data class QuizHistoryEntity(
    @PrimaryKey(autoGenerate = true) val historyId: Long = 0,
    val timestamp: Long,
    val totalQuestions: Int,
    val correctCount: Int,
    val categoryFilter: String = "All"
)
