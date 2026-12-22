package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class LanguageCode(val code: String, val labelAr: String, val nativeName: String, val bcp47: String) {
    EN("en", "الإنجليزية", "English", "en-US"),
    FR("fr", "الفرنسية", "Français", "fr-FR");

    companion object {
        fun fromCode(code: String): LanguageCode = entries.firstOrNull { it.code == code } ?: EN
    }
}

enum class CefrLevel(val code: String, val titleAr: String, val descAr: String) {
    A1("A1", "مبتدئ", "التعريف بالنفس والجمل الأساسية اليومية"),
    A2("A2", "مبتدئ متقدم", "المواقف اليومية والروتين والتسوق"),
    B1("B1", "متوسط", "التعبير عن الآراء والسفر والعمل"),
    B2("B2", "متوسط متقدم", "النقاشات المتقدمة والمقالات بطلاقة"),
    C1("C1", "متقدم", "اللغة الأكاديمية والمهنية الدقيقة"),
    C2("C2", "إتقان", "الإلمام الكامل والتعبير الإبداعي الدقيق");

    companion object {
        fun fromCode(code: String): CefrLevel = entries.firstOrNull { it.code == code } ?: A1
    }
}

enum class LessonCategory(val key: String, val labelAr: String) {
    CONVERSATION("conversation", "محادثة"),
    VOCABULARY("vocabulary", "مفردات"),
    GRAMMAR("grammar", "قواعد"),
    LISTENING("listening", "استماع ونطق");

    companion object {
        fun fromKey(key: String): LessonCategory = entries.firstOrNull { it.key == key } ?: CONVERSATION
    }
}

enum class TutorMode(val key: String, val titleAr: String, val subtitleAr: String, val iconName: String) {
    BEGINNER("beginner", "وضع المبتدئ", "جمل بطيئة وبسيطة مع شرح عربي", "school"),
    DAILY("daily", "المحادثة اليومية", "حوار طبيعي عن يومك وهواياتك", "chat"),
    CORRECTION("correction", "تصحيح الأخطاء", "يكتشف أخطاءك ويشرحها بالعربية", "spellcheck"),
    PRONUNCIATION("pronunciation", "تدريب النطق", "جمل للتكرار وتقييم اللفظ", "record_voice_over"),
    TRAVEL("travel", "السفر والمطاعم والتسوق", "مواقف عملية في المطار والفندق", "flight"),
    ORAL_EXAM("oral_exam", "الاختبار الشفهي", "أسئلة متدرجة لتقييم طلاقتك", "mic");

    companion object {
        fun fromKey(key: String): TutorMode = entries.firstOrNull { it.key == key } ?: DAILY
    }
}

enum class QuestionType(val key: String, val labelAr: String) {
    MULTIPLE_CHOICE("mcq", "اختيار من متعدد"),
    WORD_ORDER("word_order", "ترتيب الكلمات"),
    FILL_BLANK("fill_blank", "إكمال الفراغ"),
    TRANSLATION("translation", "ترجمة الجملة"),
    LISTENING("listening", "استماع واختيار"),
    MATCHING("matching", "مطابقة المعاني"),
    GRAMMAR("grammar", "سؤال قواعد");

    companion object {
        fun fromKey(key: String): QuestionType = entries.firstOrNull { it.key == key } ?: MULTIPLE_CHOICE
    }
}

@Entity(tableName = "users")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val passwordHash: String = "",
    val activeLanguage: String = LanguageCode.EN.code,
    val englishLevel: String = CefrLevel.A1.code,
    val frenchLevel: String = CefrLevel.A1.code,
    val xp: Int = 120,
    val streakDays: Int = 3,
    val lastActiveDate: String = "",
    val lastLessonId: String = "",
    val placementCompleted: Boolean = false,
    val isPremium: Boolean = false,
    val isAdmin: Boolean = false,
    val speechSpeed: Float = 1.0f,
    val darkMode: Boolean = true,
    val isActiveSession: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val id: String,
    val languageCode: String,
    val levelCode: String,
    val unitTitleAr: String,
    val titleAr: String,
    val titleTarget: String,
    val category: String,
    val explanationAr: String,
    val grammarFormula: String = "",
    val examplesSerialized: String, // "target||phonetic||arabic;;..."
    val audioPhrase: String,
    val durationMinutes: Int = 8,
    val xpReward: Int = 40,
    val orderIndex: Int = 0,
    val isPremium: Boolean = false,
    val isPublished: Boolean = true,
    val isCompleted: Boolean = false,
    val isDownloaded: Boolean = false,
    val bestScorePercent: Int = 0
)

@Entity(tableName = "vocabulary")
data class VocabEntity(
    @PrimaryKey val id: String,
    val lessonId: String,
    val languageCode: String,
    val levelCode: String,
    val term: String,
    val phonetic: String,
    val translationAr: String,
    val exampleTarget: String,
    val exampleAr: String,
    val categoryAr: String = "عام",
    val isSaved: Boolean = false,
    val masteryLevel: Int = 0, // 0=new, 1=learning, 2=familiar, 3=mastered
    val wrongCount: Int = 0,
    val intervalDays: Int = 1,
    val easeFactor: Float = 2.5f,
    val nextReviewAt: Long = 0L
)

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
    @PrimaryKey val id: String,
    val lessonId: String,
    val languageCode: String,
    val levelCode: String,
    val type: String, // QuestionType.key
    val promptAr: String,
    val targetText: String = "",
    val optionsSerialized: String, // "opt1||opt2||opt3||opt4" (for matching: "term=ar||term2=ar2")
    val correctAnswer: String,
    val explanationAr: String
)

@Entity(tableName = "mistakes")
data class MistakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val languageCode: String,
    val levelCode: String,
    val questionPromptAr: String,
    val userAnswer: String,
    val correctAnswer: String,
    val explanationAr: String,
    val timestamp: Long = System.currentTimeMillis(),
    val reviewed: Boolean = false
)

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lessonId: String,
    val languageCode: String,
    val levelCode: String,
    val score: Int,
    val total: Int,
    val xpEarned: Int,
    val isPlacementTest: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val modeKey: String,
    val languageCode: String,
    val isUser: Boolean,
    val text: String,
    val correctionTarget: String = "",
    val explanationAr: String = "",
    val suggestedWordsSerialized: String = "",
    val isPlaceholderSample: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_challenges")
data class DailyChallengeEntity(
    @PrimaryKey val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val targetCount: Int,
    val currentCount: Int = 0,
    val xpReward: Int = 50,
    val isWeekly: Boolean = false,
    val isClaimed: Boolean = false,
    val type: String // "lessons", "vocab", "quiz", "tutor", "listening"
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey val id: String,
    val titleAr: String,
    val bodyAr: String,
    val languageFilter: String = "all",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_config")
data class AiConfigEntity(
    @PrimaryKey val id: Int = 1,
    val systemPersonaAr: String = "أستاذ لِسَان الذكي: صبور، مشجع، يصحح الأخطاء بلطف ويشرح القواعد بالعربية الواضحة.",
    val defaultSpeechSpeed: Float = 1.0f,
    val freeDailyMessagesLimit: Int = 10,
    val autoExplainArabic: Boolean = true,
    val tutorEnabled: Boolean = true
)

@Entity(tableName = "leaderboard")
data class LeaderboardEntryEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val levelBadge: String,
    val languageLabel: String,
    val xp: Int,
    val streakDays: Int,
    val isCurrentUser: Boolean = false
)

data class LessonExample(
    val target: String,
    val phonetic: String,
    val arabic: String
)

fun String.parseExamples(): List<LessonExample> {
    if (isBlank()) return emptyList()
    return split(";;").mapNotNull { chunk ->
        val parts = chunk.split("||")
        if (parts.size >= 3) LessonExample(parts[0].trim(), parts[1].trim(), parts[2].trim())
        else null
    }
}

fun String.parseOptions(): List<String> =
    if (isBlank()) emptyList() else split("||").map { it.trim() }.filter { it.isNotEmpty() }

fun String.parseMatchingPairs(): List<Pair<String, String>> =
    parseOptions().mapNotNull { entry ->
        val kv = entry.split("=")
        if (kv.size == 2) kv[0].trim() to kv[1].trim() else null
    }
