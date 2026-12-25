package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GrammarDao {
    @Query("SELECT * FROM user_grammar_progress")
    fun getAllProgress(): Flow<List<GrammarEntity>>

    @Query("SELECT * FROM user_grammar_progress WHERE id = :id LIMIT 1")
    suspend fun getProgressById(id: String): GrammarEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: GrammarEntity)

    @Query("UPDATE user_grammar_progress SET isKnown = :isKnown, isLearning = :isLearning, timesReviewed = timesReviewed + 1, lastReviewedAt = :timestamp WHERE id = :id")
    suspend fun updateKnownStatus(id: String, isKnown: Boolean, isLearning: Boolean, timestamp: Long)

    @Query("UPDATE user_grammar_progress SET isBookmarked = :isBookmarked WHERE id = :id")
    suspend fun updateBookmarkStatus(id: String, isBookmarked: Boolean)

    @Query("UPDATE user_grammar_progress SET quizMissesCount = quizMissesCount + 1 WHERE id = :id")
    suspend fun incrementQuizMiss(id: String)

    @Query("DELETE FROM user_grammar_progress")
    suspend fun clearAllProgress()

    // Quiz History
    @Insert
    suspend fun insertQuizHistory(history: QuizHistoryEntity)

    @Query("SELECT * FROM quiz_history ORDER BY timestamp DESC LIMIT 20")
    fun getQuizHistory(): Flow<List<QuizHistoryEntity>>

    // Vocabulary Bookmarks
    @Query("SELECT wordId FROM vocabulary_bookmarks")
    fun getAllBookmarkedWordIds(): Flow<List<String>>

    @Query("SELECT * FROM vocabulary_bookmarks")
    fun getAllWordBookmarks(): Flow<List<VocabularyBookmarkEntity>>

    @Query("SELECT COUNT(*) FROM user_grammar_progress WHERE isBookmarked = 1")
    fun getBookmarkedGrammarCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM vocabulary_bookmarks")
    fun getBookmarkedWordCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWordBookmark(bookmark: VocabularyBookmarkEntity)

    @Query("DELETE FROM vocabulary_bookmarks WHERE wordId = :wordId")
    suspend fun deleteWordBookmark(wordId: String)
}
