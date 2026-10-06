package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [GrammarEntity::class, QuizHistoryEntity::class, VocabularyBookmarkEntity::class],
    version = 2,
    exportSchema = false
)
abstract class GrammarDatabase : RoomDatabase() {
    abstract fun grammarDao(): GrammarDao

    companion object {
        @Volatile
        private var INSTANCE: GrammarDatabase? = null

        fun getDatabase(context: Context): GrammarDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GrammarDatabase::class.java,
                    "korean_grammar_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
