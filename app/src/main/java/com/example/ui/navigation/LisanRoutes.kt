package com.example.ui.navigation

object LisanRoutes {
    const val HOME = "home"
    const val LEARN = "learn"
    const val LESSON_DETAIL = "lesson/{lessonId}"
    const val VOCAB = "vocab"
    const val GRAMMAR = "grammar"
    const val LISTENING = "listening"
    const val TUTOR = "tutor"
    const val TRANSLATE = "translate"
    const val QUIZ = "quiz/{lessonId}/{isPlacement}"
    const val CHALLENGES = "challenges"
    const val REVIEW = "review"
    const val PROGRESS = "progress"
    const val PROFILE = "profile"
    const val SUBSCRIPTION = "subscription"
    const val ADMIN = "admin"
    const val AUTH = "auth"

    fun lessonDetail(lessonId: String) = "lesson/$lessonId"
    fun quiz(lessonId: String, isPlacement: Boolean = false) = "quiz/$lessonId/$isPlacement"
}
