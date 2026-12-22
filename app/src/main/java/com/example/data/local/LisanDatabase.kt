package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AiConfigEntity
import com.example.data.model.AnnouncementEntity
import com.example.data.model.ChatMessageEntity
import com.example.data.model.DailyChallengeEntity
import com.example.data.model.LeaderboardEntryEntity
import com.example.data.model.LessonEntity
import com.example.data.model.MistakeEntity
import com.example.data.model.QuizQuestionEntity
import com.example.data.model.QuizResultEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.VocabEntity

@Database(
    entities = [
        UserProfileEntity::class,
        LessonEntity::class,
        VocabEntity::class,
        QuizQuestionEntity::class,
        MistakeEntity::class,
        QuizResultEntity::class,
        ChatMessageEntity::class,
        DailyChallengeEntity::class,
        AnnouncementEntity::class,
        AiConfigEntity::class,
        LeaderboardEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LisanDatabase : RoomDatabase() {
    abstract fun dao(): LisanDao

    companion object {
        @Volatile
        private var INSTANCE: LisanDatabase? = null

        fun getInstance(context: Context): LisanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LisanDatabase::class.java,
                    "lisan_platform.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
