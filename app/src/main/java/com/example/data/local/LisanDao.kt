package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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
import kotlinx.coroutines.flow.Flow

@Dao
interface LisanDao {
    // Users
    @Query("SELECT * FROM users ORDER BY createdAt ASC")
    fun observeAllUsers(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM users WHERE isActiveSession = 1 LIMIT 1")
    fun observeActiveUser(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserProfileEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserProfileEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Query("UPDATE users SET isActiveSession = 0")
    suspend fun clearActiveSessions()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserProfileEntity)

    @Delete
    suspend fun deleteUser(user: UserProfileEntity)

    // Lessons
    @Query("SELECT * FROM lessons ORDER BY languageCode, levelCode, orderIndex")
    fun observeAllLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE isPublished = 1 ORDER BY languageCode, levelCode, orderIndex")
    fun observePublishedLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE id = :id LIMIT 1")
    suspend fun getLessonById(id: String): LessonEntity?

    @Query("SELECT COUNT(*) FROM lessons")
    suspend fun countLessons(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessons(lessons: List<LessonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLesson(lesson: LessonEntity)

    @Update
    suspend fun updateLesson(lesson: LessonEntity)

    @Delete
    suspend fun deleteLesson(lesson: LessonEntity)

    // Vocabulary
    @Query("SELECT * FROM vocabulary ORDER BY languageCode, levelCode, term")
    fun observeAllVocab(): Flow<List<VocabEntity>>

    @Query("SELECT * FROM vocabulary WHERE id = :id LIMIT 1")
    suspend fun getVocabById(id: String): VocabEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVocabList(items: List<VocabEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVocab(item: VocabEntity)

    @Delete
    suspend fun deleteVocab(item: VocabEntity)

    // Quiz Questions
    @Query("SELECT * FROM quiz_questions ORDER BY languageCode, levelCode, id")
    fun observeAllQuestions(): Flow<List<QuizQuestionEntity>>

    @Query("SELECT * FROM quiz_questions WHERE lessonId = :lessonId")
    suspend fun getQuestionsForLesson(lessonId: String): List<QuizQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestions(questions: List<QuizQuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuestion(question: QuizQuestionEntity)

    @Delete
    suspend fun deleteQuestion(question: QuizQuestionEntity)

    // Mistakes
    @Query("SELECT * FROM mistakes ORDER BY timestamp DESC")
    fun observeMistakes(): Flow<List<MistakeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMistake(mistake: MistakeEntity)

    @Query("UPDATE mistakes SET reviewed = 1 WHERE id = :id")
    suspend fun markMistakeReviewed(id: Long)

    @Query("DELETE FROM mistakes WHERE id = :id")
    suspend fun deleteMistake(id: Long)

    // Quiz Results
    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC")
    fun observeQuizResults(): Flow<List<QuizResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizResult(result: QuizResultEntity)

    // Chat Messages
    @Query("SELECT * FROM chat_messages WHERE modeKey = :modeKey AND languageCode = :languageCode ORDER BY timestamp ASC")
    fun observeChatMessages(modeKey: String, languageCode: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages ORDER BY timestamp DESC")
    fun observeAllChatMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE modeKey = :modeKey AND languageCode = :languageCode")
    suspend fun clearChat(modeKey: String, languageCode: String)

    @Query("DELETE FROM chat_messages")
    suspend fun clearAllChats()

    // Daily Challenges
    @Query("SELECT * FROM daily_challenges ORDER BY isWeekly, id")
    fun observeChallenges(): Flow<List<DailyChallengeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChallenges(items: List<DailyChallengeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChallenge(item: DailyChallengeEntity)

    // Announcements
    @Query("SELECT * FROM announcements ORDER BY createdAt DESC")
    fun observeAnnouncements(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnnouncements(items: List<AnnouncementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnnouncement(item: AnnouncementEntity)

    @Delete
    suspend fun deleteAnnouncement(item: AnnouncementEntity)

    // AI Config
    @Query("SELECT * FROM ai_config WHERE id = 1 LIMIT 1")
    fun observeAiConfig(): Flow<AiConfigEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAiConfig(config: AiConfigEntity)

    // Leaderboard
    @Query("SELECT * FROM leaderboard ORDER BY xp DESC")
    fun observeLeaderboard(): Flow<List<LeaderboardEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLeaderboard(entries: List<LeaderboardEntryEntity>)

    @Query("DELETE FROM mistakes")
    suspend fun clearMistakes()

    @Query("DELETE FROM quiz_results")
    suspend fun clearQuizResults()
}
