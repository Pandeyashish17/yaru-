package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vocabulary_bookmarks")
data class VocabularyBookmarkEntity(
    @PrimaryKey val wordId: String,
    val bookmarkedAt: Long = System.currentTimeMillis()
)
