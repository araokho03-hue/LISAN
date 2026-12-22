package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LisanDatabase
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
import com.example.data.repository.LisanRepository
import com.example.data.repository.SmartTranslationResult
import com.example.data.voice.SpeechHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class LisanViewModel(application: Application) : AndroidViewModel(application) {
    private val db = LisanDatabase.getInstance(application)
    val repository = LisanRepository(db.dao())
    val speechHelper = SpeechHelper(application)

    val activeUser: StateFlow<UserProfileEntity?> = repository.activeUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allUsers: StateFlow<List<UserProfileEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publishedLessons: StateFlow<List<LessonEntity>> = repository.publishedLessons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLessons: StateFlow<List<LessonEntity>> = repository.allLessons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVocab: StateFlow<List<VocabEntity>> = repository.allVocab
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allQuestions: StateFlow<List<QuizQuestionEntity>> = repository.allQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mistakes: StateFlow<List<MistakeEntity>> = repository.mistakes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizResults: StateFlow<List<QuizResultEntity>> = repository.quizResults
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val challenges: StateFlow<List<DailyChallengeEntity>> = repository.challenges
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<AnnouncementEntity>> = repository.announcements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aiConfig: StateFlow<AiConfigEntity?> = repository.aiConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val leaderboard: StateFlow<List<LeaderboardEntryEntity>> = repository.leaderboard
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedLanguage = MutableStateFlow(LanguageCode.EN)
    val selectedLanguage: StateFlow<LanguageCode> = _selectedLanguage.asStateFlow()

    private val _selectedLevel = MutableStateFlow(CefrLevel.A1)
    val selectedLevel: StateFlow<CefrLevel> = _selectedLevel.asStateFlow()

    private val _tutorMode = MutableStateFlow(TutorMode.DAILY)
    val tutorMode: StateFlow<TutorMode> = _tutorMode.asStateFlow()

    private val _isBootstrapped = MutableStateFlow(false)
    val isBootstrapped: StateFlow<Boolean> = _isBootstrapped.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _translationResult = MutableStateFlow<SmartTranslationResult?>(null)
    val translationResult: StateFlow<SmartTranslationResult?> = _translationResult.asStateFlow()

    private val _isTranslating = MutableStateFlow(false)
    val isTranslating: StateFlow<Boolean> = _isTranslating.asStateFlow()

    private val _isTutorSending = MutableStateFlow(false)
    val isTutorSending: StateFlow<Boolean> = _isTutorSending.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _isDarkModeOverride = MutableStateFlow<Boolean?>(null)
    val isDarkModeOverride: StateFlow<Boolean?> = _isDarkModeOverride.asStateFlow()

    val chatMessages: StateFlow<List<ChatMessageEntity>> =
        kotlinx.coroutines.flow.combine(_tutorMode, _selectedLanguage) { m, l -> m to l }
            .flatMapLatest { (mode, lang) -> repository.observeChat(mode.key, lang.code) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isBootstrapped.value = true
        }
        viewModelScope.launch {
            activeUser.collect { user ->
                if (user != null) {
                    _isDarkModeOverride.value = user.darkMode
                }
            }
        }
    }

    fun selectLanguage(lang: LanguageCode) {
        _selectedLanguage.value = lang
        viewModelScope.launch {
            repository.updateUserProfile { it.copy(activeLanguage = lang.code) }
        }
    }

    fun selectLevel(level: CefrLevel) {
        _selectedLevel.value = level
        viewModelScope.launch {
            val lang = _selectedLanguage.value
            repository.updateUserProfile { user ->
                if (lang == LanguageCode.EN) user.copy(englishLevel = level.code)
                else user.copy(frenchLevel = level.code)
            }
        }
    }

    fun setTutorMode(mode: TutorMode) {
        _tutorMode.value = mode
    }

    fun toggleDarkMode() {
        val current = _isDarkModeOverride.value ?: activeUser.value?.darkMode ?: true
        val next = !current
        _isDarkModeOverride.value = next
        viewModelScope.launch {
            repository.updateUserProfile { it.copy(darkMode = next) }
        }
    }

    fun setSpeechSpeed(speed: Float) {
        viewModelScope.launch {
            repository.updateUserProfile { it.copy(speechSpeed = speed) }
            showMessage("تم ضبط سرعة النطق إلى ${speed}x")
        }
    }

    fun speak(text: String, languageCode: String = _selectedLanguage.value.code, speedOverride: Float? = null) {
        val lang = LanguageCode.fromCode(languageCode)
        val speed = speedOverride ?: activeUser.value?.speechSpeed ?: 1.0f
        speechHelper.speak(text, lang.bcp47, speed)
    }

    fun sendMessageToTutor(text: String) {
        val level = _selectedLevel.value
        val lang = _selectedLanguage.value
        val mode = _tutorMode.value
        viewModelScope.launch {
            _isTutorSending.value = true
            try {
                repository.sendTutorMessage(text, mode, lang, level)
            } finally {
                _isTutorSending.value = false
            }
        }
    }

    fun clearCurrentChat() {
        viewModelScope.launch {
            repository.clearTutorChat(_tutorMode.value, _selectedLanguage.value)
            showMessage("تم مسح المحادثة الحالية")
        }
    }

    fun translate(input: String, sourceIsArabic: Boolean, targetLanguage: LanguageCode) {
        if (input.isBlank()) return
        viewModelScope.launch {
            _isTranslating.value = true
            try {
                _translationResult.value = repository.aiRepository.translateSmart(input, sourceIsArabic, targetLanguage)
            } finally {
                _isTranslating.value = false
            }
        }
    }

    fun completeLesson(lesson: LessonEntity, scorePercent: Int = 100) {
        viewModelScope.launch {
            repository.completeLesson(lesson, scorePercent)
            showMessage("أحسنت! تم إكمال الدرس واكتساب +${lesson.xpReward} XP")
        }
    }

    fun setLastLesson(lessonId: String) {
        viewModelScope.launch { repository.setLastLesson(lessonId) }
    }

    fun toggleDownload(lesson: LessonEntity) {
        viewModelScope.launch {
            repository.toggleLessonDownload(lesson)
            val msg = if (!lesson.isDownloaded) "تم تنزيل الدرس للعمل دون إنترنت" else "تمت إزالة النسخة المحفوظة"
            showMessage(msg)
        }
    }

    fun toggleVocabSaved(vocab: VocabEntity) {
        viewModelScope.launch { repository.toggleVocabSaved(vocab) }
    }

    fun reviewVocab(vocab: VocabEntity, quality: Int) {
        viewModelScope.launch {
            repository.reviewVocab(vocab, quality)
            val msg = when (quality) {
                1 -> "سنعيد عرضها قريباً لتثبيتها"
                3 -> "رائع! تمت جدولة المراجعة القادمة"
                else -> "ممتاز! أصبحت الكلمة مُتقَنة"
            }
            showMessage(msg)
        }
    }

    fun saveWordFromTutor(word: String) {
        viewModelScope.launch {
            repository.saveCustomWord(word, "محفوظة من الأستاذ الذكي", _selectedLanguage.value.code, _selectedLevel.value.code)
            showMessage("تم حفظ \"$word\" في دفتر المراجعة")
        }
    }

    fun markListeningPracticed() {
        viewModelScope.launch {
            repository.incrementChallengeProgress("listening", 1)
            repository.updateUserProfile { it.copy(xp = it.xp + 15) }
            showMessage("تدريب رائع! +15 XP")
        }
    }

    fun recordQuizFinish(
        lessonId: String,
        languageCode: String,
        levelCode: String,
        score: Int,
        total: Int,
        isPlacementTest: Boolean
    ) {
        viewModelScope.launch {
            val xp = maxOf(15, score * 15)
            repository.recordQuizCompletion(lessonId, languageCode, levelCode, score, total, xp, isPlacementTest)
            if (isPlacementTest) {
                showMessage("تم تحديد مستواك بنجاح وحفظ النتيجة!")
            } else {
                showMessage("انتهى الاختبار! اكتسبت +$xp XP")
            }
        }
    }

    fun logMistake(question: QuizQuestionEntity, userAnswer: String) {
        viewModelScope.launch { repository.logMistake(question, userAnswer) }
    }

    fun markMistakeReviewed(id: Long) {
        viewModelScope.launch {
            repository.markMistakeReviewed(id)
            showMessage("تمت مراجعة الخطأ")
        }
    }

    fun deleteMistake(id: Long) {
        viewModelScope.launch { repository.deleteMistake(id) }
    }

    fun claimChallenge(challenge: DailyChallengeEntity) {
        viewModelScope.launch {
            repository.claimChallenge(challenge)
            showMessage("مبارك! حصلت على +${challenge.xpReward} XP")
        }
    }

    fun updateProfileDetails(name: String, email: String, englishLevel: String, frenchLevel: String) {
        viewModelScope.launch {
            repository.updateUserProfile {
                it.copy(
                    name = name.trim().ifBlank { it.name },
                    email = email.trim().ifBlank { it.email },
                    englishLevel = englishLevel,
                    frenchLevel = frenchLevel
                )
            }
            showMessage("تم حفظ بيانات الملف الشخصي")
        }
    }

    fun toggleSubscriptionPlan(enablePremium: Boolean) {
        viewModelScope.launch {
            repository.updateUserProfile { it.copy(isPremium = enablePremium) }
            showMessage(if (enablePremium) "تم تفعيل باقة Premium بنجاح!" else "تم الرجوع إلى الباقة المجانية")
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            repository.loginUser(email, password)
                .onSuccess { onSuccess() }
                .onFailure { _authError.value = it.message }
        }
    }

    fun register(name: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            repository.registerUser(name, email, password)
                .onSuccess { onSuccess() }
                .onFailure { _authError.value = it.message }
        }
    }

    fun continueWithDemo(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            repository.switchToDemoUser()
            onSuccess()
        }
    }

    fun signOut() {
        viewModelScope.launch { repository.signOut() }
    }

    fun deleteAccount(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteActiveAccount()
            repository.switchToDemoUser()
            showMessage("تم حذف بيانات الحساب وإعادة التعيين")
            onDone()
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    // Admin actions
    fun adminSaveLesson(lesson: LessonEntity) {
        viewModelScope.launch {
            repository.adminUpsertLesson(lesson)
            showMessage("تم حفظ الدرس وتحديث التطبيق مباشرة")
        }
    }

    fun adminDeleteLesson(lesson: LessonEntity) {
        viewModelScope.launch {
            repository.adminDeleteLesson(lesson)
            showMessage("تم حذف الدرس")
        }
    }

    fun adminToggleLessonPublished(lesson: LessonEntity) {
        viewModelScope.launch {
            repository.adminToggleLessonPublished(lesson)
            showMessage(if (!lesson.isPublished) "تم نشر الدرس للمستخدمين" else "تم إخفاء الدرس مؤقتاً")
        }
    }

    fun adminSaveVocab(vocab: VocabEntity) {
        viewModelScope.launch {
            repository.adminUpsertVocab(vocab)
            showMessage("تم حفظ المفردة")
        }
    }

    fun adminDeleteVocab(vocab: VocabEntity) {
        viewModelScope.launch {
            repository.adminDeleteVocab(vocab)
            showMessage("تم حذف المفردة")
        }
    }

    fun adminSaveQuestion(question: QuizQuestionEntity) {
        viewModelScope.launch {
            repository.adminUpsertQuestion(question)
            showMessage("تم حفظ سؤال الاختبار")
        }
    }

    fun adminDeleteQuestion(question: QuizQuestionEntity) {
        viewModelScope.launch {
            repository.adminDeleteQuestion(question)
            showMessage("تم حذف السؤال")
        }
    }

    fun adminSaveAnnouncement(ann: AnnouncementEntity) {
        viewModelScope.launch {
            repository.adminUpsertAnnouncement(ann)
            showMessage("تم إرسال الإشعار ونشره داخل التطبيق")
        }
    }

    fun adminDeleteAnnouncement(ann: AnnouncementEntity) {
        viewModelScope.launch { repository.adminDeleteAnnouncement(ann) }
    }

    fun adminSaveAiConfig(config: AiConfigEntity) {
        viewModelScope.launch {
            repository.adminSaveAiConfig(config)
            showMessage("تم تحديث إعدادات الأستاذ الذكي")
        }
    }

    fun adminToggleUserPremium(user: UserProfileEntity) {
        viewModelScope.launch {
            repository.adminToggleUserPremium(user)
            showMessage("تم تحديث اشتراك ${user.name}")
        }
    }

    fun adminToggleUserRole(user: UserProfileEntity) {
        viewModelScope.launch {
            repository.adminToggleUserRole(user)
            showMessage("تم تحديث صلاحية ${user.name}")
        }
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        speechHelper.release()
    }
}
