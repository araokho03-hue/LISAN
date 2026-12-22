package com.example.data.repository

import com.example.data.local.LisanDao
import com.example.data.local.SeedData
import com.example.data.model.AiConfigEntity
import com.example.data.model.AnnouncementEntity
import com.example.data.model.CefrLevel
import com.example.data.model.ChatMessageEntity
import com.example.data.model.DailyChallengeEntity
import com.example.data.model.LanguageCode
import com.example.data.model.LeaderboardEntryEntity
import com.example.data.model.LessonEntity
import com.example.data.model.MistakeEntity
import com.example.data.model.QuizQuestionEntity
import com.example.data.model.QuizResultEntity
import com.example.data.model.TutorMode
import com.example.data.model.UserProfileEntity
import com.example.data.model.VocabEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class LisanRepository(
    private val dao: LisanDao,
    val aiRepository: AiRepository = PlaceholderAiRepository()
) {
    val activeUser: Flow<UserProfileEntity?> = dao.observeActiveUser()
    val allUsers: Flow<List<UserProfileEntity>> = dao.observeAllUsers()
    val publishedLessons: Flow<List<LessonEntity>> = dao.observePublishedLessons()
    val allLessons: Flow<List<LessonEntity>> = dao.observeAllLessons()
    val allVocab: Flow<List<VocabEntity>> = dao.observeAllVocab()
    val allQuestions: Flow<List<QuizQuestionEntity>> = dao.observeAllQuestions()
    val mistakes: Flow<List<MistakeEntity>> = dao.observeMistakes()
    val quizResults: Flow<List<QuizResultEntity>> = dao.observeQuizResults()
    val challenges: Flow<List<DailyChallengeEntity>> = dao.observeChallenges()
    val announcements: Flow<List<AnnouncementEntity>> = dao.observeAnnouncements()
    val aiConfig: Flow<AiConfigEntity?> = dao.observeAiConfig()
    val leaderboard: Flow<List<LeaderboardEntryEntity>> = dao.observeLeaderboard()

    fun observeChat(modeKey: String, languageCode: String): Flow<List<ChatMessageEntity>> =
        dao.observeChatMessages(modeKey, languageCode)

    suspend fun ensureSeeded() {
        if (dao.countLessons() == 0) {
            dao.upsertLessons(SeedData.lessons)
            dao.upsertVocabList(SeedData.vocabulary)
            dao.upsertQuestions(SeedData.questions)
            dao.upsertChallenges(SeedData.challenges)
            dao.upsertAnnouncements(SeedData.announcements)
            dao.upsertAiConfig(SeedData.defaultAiConfig)
            dao.upsertLeaderboard(SeedData.leaderboard)
        }
        if (dao.countUsers() == 0) {
            dao.upsertUser(SeedData.defaultUser)
        }
    }

    // Auth & Profile (Local on-device session)
    suspend fun registerUser(name: String, email: String, password: String): Result<UserProfileEntity> {
        val cleanEmail = email.trim().lowercase()
        if (name.isBlank() || !cleanEmail.contains("@") || password.length < 4) {
            return Result.failure(IllegalArgumentException("يرجى إدخال اسم صحيح وبريد إلكتروني وكلمة مرور من 4 أحرف على الأقل."))
        }
        val existing = dao.getUserByEmail(cleanEmail)
        if (existing != null) {
            return Result.failure(IllegalArgumentException("هذا البريد مسجل بالفعل."))
        }
        dao.clearActiveSessions()
        val user = UserProfileEntity(
            id = "u_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            email = cleanEmail,
            passwordHash = password.hashCode().toString(),
            isActiveSession = true,
            isAdmin = false
        )
        dao.upsertUser(user)
        return Result.success(user)
    }

    suspend fun loginUser(email: String, password: String): Result<UserProfileEntity> {
        val cleanEmail = email.trim().lowercase()
        val user = dao.getUserByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("لم يتم العثور على حساب بهذا البريد الإلكتروني."))
        val expectedHash = if (user.passwordHash == "lisan_demo") "lisan_demo" else password.hashCode().toString()
        if (user.passwordHash != "lisan_demo" && user.passwordHash != expectedHash) {
            return Result.failure(IllegalArgumentException("كلمة المرور غير صحيحة."))
        }
        dao.clearActiveSessions()
        val active = user.copy(isActiveSession = true)
        dao.upsertUser(active)
        return Result.success(active)
    }

    suspend fun switchToDemoUser() {
        dao.clearActiveSessions()
        val existing = dao.getUserById(SeedData.defaultUser.id) ?: SeedData.defaultUser
        dao.upsertUser(existing.copy(isActiveSession = true))
    }

    suspend fun signOut() {
        dao.clearActiveSessions()
    }

    suspend fun updateUserProfile(transform: (UserProfileEntity) -> UserProfileEntity) {
        val current = dao.observeActiveUser().first() ?: return
        dao.upsertUser(transform(current))
    }

    suspend fun deleteActiveAccount() {
        val current = dao.observeActiveUser().first() ?: return
        dao.deleteUser(current)
        dao.clearMistakes()
        dao.clearQuizResults()
        dao.clearAllChats()
    }

    // Lesson Progress & Offline Download
    suspend fun completeLesson(lesson: LessonEntity, scorePercent: Int = 100) {
        val wasCompleted = lesson.isCompleted
        dao.updateLesson(
            lesson.copy(
                isCompleted = true,
                bestScorePercent = maxOf(lesson.bestScorePercent, scorePercent)
            )
        )
        updateUserProfile { user ->
            user.copy(
                lastLessonId = lesson.id,
                xp = user.xp + if (wasCompleted) 10 else lesson.xpReward,
                streakDays = maxOf(1, user.streakDays)
            )
        }
        incrementChallengeProgress("lessons", 1)
    }

    suspend fun setLastLesson(lessonId: String) {
        updateUserProfile { it.copy(lastLessonId = lessonId) }
    }

    suspend fun toggleLessonDownload(lesson: LessonEntity) {
        dao.updateLesson(lesson.copy(isDownloaded = !lesson.isDownloaded))
    }

    // Vocabulary & Spaced Repetition (SM-2 inspired)
    suspend fun toggleVocabSaved(vocab: VocabEntity) {
        dao.upsertVocab(vocab.copy(isSaved = !vocab.isSaved))
    }

    suspend fun reviewVocab(vocab: VocabEntity, quality: Int) {
        // quality: 1 = صعب, 3 = جيد, 5 = سهل
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        val (newInterval, newEase, newMastery, newWrong) = when {
            quality <= 1 -> Quad(1, maxOf(1.3f, vocab.easeFactor - 0.2f), 1, vocab.wrongCount + 1)
            quality == 3 -> Quad(maxOf(2, (vocab.intervalDays * 1.5f).toInt()), vocab.easeFactor, minOf(3, vocab.masteryLevel + 1), vocab.wrongCount)
            else -> Quad(maxOf(4, (vocab.intervalDays * vocab.easeFactor).toInt()), vocab.easeFactor + 0.1f, 3, vocab.wrongCount)
        }
        dao.upsertVocab(
            vocab.copy(
                intervalDays = newInterval,
                easeFactor = newEase,
                masteryLevel = newMastery,
                wrongCount = newWrong,
                nextReviewAt = now + (newInterval * dayMs),
                isSaved = true
            )
        )
        updateUserProfile { it.copy(xp = it.xp + if (quality >= 3) 10 else 5) }
        incrementChallengeProgress("vocab", 1)
    }

    suspend fun saveCustomWord(term: String, translationAr: String, languageCode: String, levelCode: String) {
        val clean = term.trim()
        if (clean.isBlank()) return
        dao.upsertVocab(
            VocabEntity(
                id = "v_custom_${UUID.randomUUID().toString().take(8)}",
                lessonId = "custom",
                languageCode = languageCode,
                levelCode = levelCode,
                term = clean,
                phonetic = "",
                translationAr = translationAr.ifBlank { "محفوظة من الأستاذ الذكي" },
                exampleTarget = clean,
                exampleAr = "أُضيفت للمراجعة المتباعدة",
                categoryAr = "محفوظاتي",
                isSaved = true,
                masteryLevel = 1
            )
        )
    }

    // Quizzes & Mistakes
    suspend fun recordQuizCompletion(
        lessonId: String,
        languageCode: String,
        levelCode: String,
        score: Int,
        total: Int,
        xpEarned: Int,
        isPlacementTest: Boolean = false
    ) {
        dao.insertQuizResult(
            QuizResultEntity(
                lessonId = lessonId,
                languageCode = languageCode,
                levelCode = levelCode,
                score = score,
                total = total,
                xpEarned = xpEarned,
                isPlacementTest = isPlacementTest
            )
        )
        val pct = if (total > 0) (score * 100) / total else 0
        val lesson = dao.getLessonById(lessonId)
        if (lesson != null && !isPlacementTest) {
            dao.updateLesson(
                lesson.copy(
                    isCompleted = pct >= 60 || lesson.isCompleted,
                    bestScorePercent = maxOf(lesson.bestScorePercent, pct)
                )
            )
        }
        updateUserProfile { user ->
            val updated = user.copy(xp = user.xp + xpEarned)
            if (isPlacementTest) {
                val computed = when {
                    pct >= 85 -> CefrLevel.B2.code
                    pct >= 70 -> CefrLevel.B1.code
                    pct >= 50 -> CefrLevel.A2.code
                    else -> CefrLevel.A1.code
                }
                if (languageCode == LanguageCode.EN.code) {
                    updated.copy(englishLevel = computed, placementCompleted = true)
                } else {
                    updated.copy(frenchLevel = computed, placementCompleted = true)
                }
            } else updated
        }
        incrementChallengeProgress("quiz", 1)
    }

    suspend fun logMistake(question: QuizQuestionEntity, userAnswer: String) {
        dao.insertMistake(
            MistakeEntity(
                languageCode = question.languageCode,
                levelCode = question.levelCode,
                questionPromptAr = question.promptAr,
                userAnswer = userAnswer,
                correctAnswer = question.correctAnswer,
                explanationAr = question.explanationAr
            )
        )
    }

    suspend fun markMistakeReviewed(id: Long) = dao.markMistakeReviewed(id)
    suspend fun deleteMistake(id: Long) = dao.deleteMistake(id)

    // Challenges
    suspend fun incrementChallengeProgress(type: String, delta: Int) {
        val current = dao.observeChallenges().first()
        current.filter { it.type == type && !it.isClaimed }.forEach { ch ->
            dao.upsertChallenge(ch.copy(currentCount = minOf(ch.targetCount, ch.currentCount + delta)))
        }
    }

    suspend fun claimChallenge(challenge: DailyChallengeEntity) {
        if (challenge.isClaimed || challenge.currentCount < challenge.targetCount) return
        dao.upsertChallenge(challenge.copy(isClaimed = true))
        updateUserProfile { it.copy(xp = it.xp + challenge.xpReward) }
    }

    // Tutor Chat
    suspend fun sendTutorMessage(
        text: String,
        mode: TutorMode,
        language: LanguageCode,
        level: CefrLevel
    ) {
        val clean = text.trim()
        if (clean.isBlank()) return
        dao.insertChatMessage(
            ChatMessageEntity(
                modeKey = mode.key,
                languageCode = language.code,
                isUser = true,
                text = clean,
                isPlaceholderSample = false
            )
        )
        val reply = aiRepository.chatWithTutor(clean, mode, language, level)
        dao.insertChatMessage(
            ChatMessageEntity(
                modeKey = mode.key,
                languageCode = language.code,
                isUser = false,
                text = reply.replyText,
                correctionTarget = reply.correctionTarget,
                explanationAr = reply.explanationAr,
                suggestedWordsSerialized = reply.suggestedWords.joinToString("||"),
                isPlaceholderSample = reply.isPlaceholderSample
            )
        )
        updateUserProfile { it.copy(xp = it.xp + 5) }
    }

    suspend fun clearTutorChat(mode: TutorMode, language: LanguageCode) {
        dao.clearChat(mode.key, language.code)
    }

    // Admin Dashboard Real CRUD (updates immediately reflect in learner UI via Room Flows!)
    suspend fun adminUpsertLesson(lesson: LessonEntity) = dao.upsertLesson(lesson)
    suspend fun adminDeleteLesson(lesson: LessonEntity) = dao.deleteLesson(lesson)
    suspend fun adminToggleLessonPublished(lesson: LessonEntity) =
        dao.updateLesson(lesson.copy(isPublished = !lesson.isPublished))

    suspend fun adminUpsertVocab(vocab: VocabEntity) = dao.upsertVocab(vocab)
    suspend fun adminDeleteVocab(vocab: VocabEntity) = dao.deleteVocab(vocab)

    suspend fun adminUpsertQuestion(question: QuizQuestionEntity) = dao.upsertQuestion(question)
    suspend fun adminDeleteQuestion(question: QuizQuestionEntity) = dao.deleteQuestion(question)

    suspend fun adminUpsertAnnouncement(ann: AnnouncementEntity) = dao.upsertAnnouncement(ann)
    suspend fun adminDeleteAnnouncement(ann: AnnouncementEntity) = dao.deleteAnnouncement(ann)

    suspend fun adminSaveAiConfig(config: AiConfigEntity) = dao.upsertAiConfig(config)

    suspend fun adminToggleUserPremium(user: UserProfileEntity) =
        dao.upsertUser(user.copy(isPremium = !user.isPremium))

    suspend fun adminToggleUserRole(user: UserProfileEntity) =
        dao.upsertUser(user.copy(isAdmin = !user.isAdmin))

    private data class Quad(val a: Int, val b: Float, val c: Int, val d: Int)
}
