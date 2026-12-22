package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.SeedData
import com.example.data.model.CefrLevel
import com.example.data.model.LanguageCode
import com.example.ui.navigation.LisanRoutes
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChallengesScreen
import com.example.ui.screens.GrammarScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.ListeningScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ReviewNotebookScreen
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.screens.TranslateScreen
import com.example.ui.screens.TutorScreen
import com.example.ui.screens.VocabScreen
import com.example.ui.theme.LisanTheme
import com.example.ui.viewmodel.LisanViewModel

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: LisanViewModel = viewModel()
            val darkOverride by vm.isDarkModeOverride.collectAsState()
            val activeUser by vm.activeUser.collectAsState()
            val isDark = darkOverride ?: activeUser?.darkMode ?: true

            LisanTheme(darkTheme = isDark) {
                LisanAppRoot(vm = vm, darkMode = isDark)
            }
        }
    }
}

@Composable
private fun LisanAppRoot(vm: LisanViewModel, darkMode: Boolean) {
    val isBootstrapped by vm.isBootstrapped.collectAsState()
    val user by vm.activeUser.collectAsState()
    val allUsers by vm.allUsers.collectAsState()
    val publishedLessons by vm.publishedLessons.collectAsState()
    val allLessons by vm.allLessons.collectAsState()
    val vocabList by vm.allVocab.collectAsState()
    val questions by vm.allQuestions.collectAsState()
    val mistakes by vm.mistakes.collectAsState()
    val quizResults by vm.quizResults.collectAsState()
    val challenges by vm.challenges.collectAsState()
    val announcements by vm.announcements.collectAsState()
    val aiConfig by vm.aiConfig.collectAsState()
    val leaderboard by vm.leaderboard.collectAsState()
    val selectedLanguage by vm.selectedLanguage.collectAsState()
    val selectedLevel by vm.selectedLevel.collectAsState()
    val tutorMode by vm.tutorMode.collectAsState()
    val chatMessages by vm.chatMessages.collectAsState()
    val isTutorSending by vm.isTutorSending.collectAsState()
    val translationResult by vm.translationResult.collectAsState()
    val isTranslating by vm.isTranslating.collectAsState()
    val snackbarMsg by vm.snackbarMessage.collectAsState()
    val authError by vm.authError.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMsg) {
        if (!snackbarMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(snackbarMsg!!)
            vm.clearMessage()
        }
    }

    if (!isBootstrapped) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val currentUser = user
    if (currentUser == null) {
        AuthScreen(
            errorMessage = authError,
            onLogin = { email, pass -> vm.login(email, pass) {} },
            onRegister = { name, email, pass -> vm.register(name, email, pass) {} },
            onContinueDemo = { vm.continueWithDemo {} },
            onClearError = { vm.clearAuthError() }
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val tabs = listOf(
        BottomTab(LisanRoutes.HOME, "الرئيسية", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        BottomTab(LisanRoutes.LEARN, "التعلم", Icons.Filled.School, Icons.Outlined.School, "nav_learn"),
        BottomTab(LisanRoutes.TUTOR, "الأستاذ", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_tutor"),
        BottomTab(LisanRoutes.REVIEW, "المراجعة", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "nav_review"),
        BottomTab(LisanRoutes.PROFILE, "حسابي", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
    )
    val showChrome = currentRoute in tabs.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(tab.route) {
                                            popUpTo(LisanRoutes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useRail) {
                    NavigationRail {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (!selected) {
                                        navController.navigate(tab.route) {
                                            popUpTo(LisanRoutes.HOME) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = LisanRoutes.HOME,
                    modifier = Modifier.weight(1f).fillMaxSize()
                ) {
                    composable(LisanRoutes.HOME) {
                        HomeScreen(
                            user = currentUser,
                            lessons = publishedLessons,
                            challenges = challenges,
                            announcements = announcements,
                            darkMode = darkMode,
                            onToggleDarkMode = { vm.toggleDarkMode() },
                            onOpenLearn = { navController.navigate(LisanRoutes.LEARN) },
                            onOpenLesson = { id ->
                                vm.setLastLesson(id)
                                navController.navigate(LisanRoutes.lessonDetail(id))
                            },
                            onOpenVocab = { navController.navigate(LisanRoutes.VOCAB) },
                            onOpenGrammar = { navController.navigate(LisanRoutes.GRAMMAR) },
                            onOpenListening = { navController.navigate(LisanRoutes.LISTENING) },
                            onOpenTutor = { navController.navigate(LisanRoutes.TUTOR) },
                            onOpenTranslate = { navController.navigate(LisanRoutes.TRANSLATE) },
                            onOpenQuiz = { id -> navController.navigate(LisanRoutes.quiz(id, false)) },
                            onOpenPlacementTest = { navController.navigate(LisanRoutes.quiz("placement", true)) },
                            onOpenChallenges = { navController.navigate(LisanRoutes.CHALLENGES) },
                            onOpenReview = { navController.navigate(LisanRoutes.REVIEW) },
                            onOpenProgress = { navController.navigate(LisanRoutes.PROGRESS) },
                            onOpenAdmin = { navController.navigate(LisanRoutes.ADMIN) }
                        )
                    }

                    composable(LisanRoutes.LEARN) {
                        LearnScreen(
                            selectedLanguage = selectedLanguage,
                            selectedLevel = selectedLevel,
                            lessons = publishedLessons,
                            isPremiumUser = currentUser.isPremium,
                            onSelectLanguage = { vm.selectLanguage(it) },
                            onSelectLevel = { vm.selectLevel(it) },
                            onOpenLesson = { lesson ->
                                vm.setLastLesson(lesson.id)
                                navController.navigate(LisanRoutes.lessonDetail(lesson.id))
                            },
                            onToggleDownload = { vm.toggleDownload(it) },
                            onOpenSubscription = { navController.navigate(LisanRoutes.SUBSCRIPTION) },
                            onOpenPlacementTest = { navController.navigate(LisanRoutes.quiz("placement", true)) }
                        )
                    }

                    composable(
                        route = LisanRoutes.LESSON_DETAIL,
                        arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                    ) { entry ->
                        val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                        val lesson = publishedLessons.firstOrNull { it.id == lessonId }
                            ?: allLessons.firstOrNull { it.id == lessonId }
                            ?: publishedLessons.firstOrNull()
                        if (lesson != null) {
                            LessonDetailScreen(
                                lesson = lesson,
                                lessonVocab = vocabList.filter { it.lessonId == lesson.id },
                                onBack = { navController.popBackStack() },
                                onSpeak = { text, lang -> vm.speak(text, lang) },
                                onToggleVocabSaved = { vm.toggleVocabSaved(it) },
                                onToggleDownload = { vm.toggleDownload(it) },
                                onCompleteLesson = { vm.completeLesson(it) },
                                onStartQuiz = { id -> navController.navigate(LisanRoutes.quiz(id, false)) }
                            )
                        }
                    }

                    composable(LisanRoutes.VOCAB) {
                        VocabScreen(
                            vocabList = vocabList,
                            selectedLanguage = selectedLanguage,
                            onSelectLanguage = { vm.selectLanguage(it) },
                            onSpeak = { text, lang -> vm.speak(text, lang) },
                            onToggleSaved = { vm.toggleVocabSaved(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(LisanRoutes.GRAMMAR) {
                        GrammarScreen(
                            lessons = publishedLessons,
                            selectedLanguage = selectedLanguage,
                            onSelectLanguage = { vm.selectLanguage(it) },
                            onSpeak = { text, lang -> vm.speak(text, lang) },
                            onStartQuiz = { id -> navController.navigate(LisanRoutes.quiz(id, false)) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(LisanRoutes.LISTENING) {
                        ListeningScreen(
                            selectedLanguage = selectedLanguage,
                            speechSpeed = currentUser.speechSpeed,
                            speechHelper = vm.speechHelper,
                            onSelectLanguage = { vm.selectLanguage(it) },
                            onSpeedChanged = { vm.setSpeechSpeed(it) },
                            onPracticed = { vm.markListeningPracticed() },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(LisanRoutes.TUTOR) {
                        TutorScreen(
                            selectedLanguage = selectedLanguage,
                            currentMode = tutorMode,
                            speechSpeed = currentUser.speechSpeed,
                            messages = chatMessages,
                            isSending = isTutorSending,
                            speechHelper = vm.speechHelper,
                            onSelectLanguage = { vm.selectLanguage(it) },
                            onSelectMode = { vm.setTutorMode(it) },
                            onSpeedChanged = { vm.setSpeechSpeed(it) },
                            onSendMessage = { vm.sendMessageToTutor(it) },
                            onSaveWord = { vm.saveWordFromTutor(it) },
                            onClearChat = { vm.clearCurrentChat() }
                        )
                    }

                    composable(LisanRoutes.TRANSLATE) {
                        TranslateScreen(
                            selectedLanguage = selectedLanguage,
                            result = translationResult,
                            isTranslating = isTranslating,
                            onSelectLanguage = { vm.selectLanguage(it) },
                            onTranslate = { txt, isAr, lang -> vm.translate(txt, isAr, lang) },
                            onSpeak = { text, lang -> vm.speak(text, lang) },
                            onSaveWord = { vm.saveWordFromTutor(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = LisanRoutes.QUIZ,
                        arguments = listOf(
                            navArgument("lessonId") { type = NavType.StringType },
                            navArgument("isPlacement") { type = NavType.BoolType }
                        )
                    ) { entry ->
                        val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                        val isPlacement = entry.arguments?.getBoolean("isPlacement") ?: false
                        val langCode = selectedLanguage.code
                        val quizQuestions = if (isPlacement) {
                            questions.filter { it.languageCode == langCode }.take(6)
                                .ifEmpty { questions.take(6) }
                        } else {
                            questions.filter { it.lessonId == lessonId }
                                .ifEmpty { questions.filter { it.languageCode == langCode }.take(5) }
                        }
                        val lessonTitle = publishedLessons.firstOrNull { it.id == lessonId }?.titleAr ?: "اختبار تفاعلي"
                        QuizScreen(
                            title = lessonTitle,
                            lessonId = lessonId,
                            languageCode = langCode,
                            levelCode = selectedLevel.code,
                            isPlacementTest = isPlacement,
                            questions = quizQuestions,
                            onSpeak = { text, lang -> vm.speak(text, lang) },
                            onLogMistake = { q, ans -> vm.logMistake(q, ans) },
                            onQuizFinished = { sc, tot ->
                                vm.recordQuizFinish(lessonId, langCode, selectedLevel.code, sc, tot, isPlacement)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(LisanRoutes.CHALLENGES) {
                        ChallengesScreen(
                            challenges = challenges,
                            onClaim = { vm.claimChallenge(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(LisanRoutes.REVIEW) {
                        ReviewNotebookScreen(
                            vocabList = vocabList,
                            mistakes = mistakes,
                            onSpeak = { text, lang -> vm.speak(text, lang) },
                            onReviewVocab = { word, q -> vm.reviewVocab(word, q) },
                            onMarkMistakeReviewed = { vm.markMistakeReviewed(it) },
                            onDeleteMistake = { vm.deleteMistake(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(LisanRoutes.PROGRESS) {
                        ProgressScreen(
                            user = currentUser,
                            lessons = publishedLessons,
                            vocabList = vocabList,
                            quizResults = quizResults,
                            leaderboard = leaderboard,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(LisanRoutes.PROFILE) {
                        ProfileScreen(
                            user = currentUser,
                            darkMode = darkMode,
                            onToggleDarkMode = { vm.toggleDarkMode() },
                            onSaveProfile = { n, e, en, fr -> vm.updateProfileDetails(n, e, en, fr) },
                            onOpenSubscription = { navController.navigate(LisanRoutes.SUBSCRIPTION) },
                            onOpenAdmin = { navController.navigate(LisanRoutes.ADMIN) },
                            onOpenProgress = { navController.navigate(LisanRoutes.PROGRESS) },
                            onSignOut = { vm.signOut() },
                            onDeleteAccount = { vm.deleteAccount {} }
                        )
                    }

                    composable(LisanRoutes.SUBSCRIPTION) {
                        SubscriptionScreen(
                            isPremium = currentUser.isPremium,
                            onTogglePlan = { vm.toggleSubscriptionPlan(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(LisanRoutes.ADMIN) {
                        AdminDashboardScreen(
                            users = allUsers,
                            lessons = allLessons,
                            vocabList = vocabList,
                            questions = questions,
                            announcements = announcements,
                            aiConfig = aiConfig ?: SeedData.defaultAiConfig,
                            onSaveLesson = { vm.adminSaveLesson(it) },
                            onDeleteLesson = { vm.adminDeleteLesson(it) },
                            onToggleLessonPublished = { vm.adminToggleLessonPublished(it) },
                            onSaveVocab = { vm.adminSaveVocab(it) },
                            onDeleteVocab = { vm.adminDeleteVocab(it) },
                            onSaveQuestion = { vm.adminSaveQuestion(it) },
                            onDeleteQuestion = { vm.adminDeleteQuestion(it) },
                            onSaveAnnouncement = { vm.adminSaveAnnouncement(it) },
                            onDeleteAnnouncement = { vm.adminDeleteAnnouncement(it) },
                            onSaveAiConfig = { vm.adminSaveAiConfig(it) },
                            onToggleUserPremium = { vm.adminToggleUserPremium(it) },
                            onToggleUserRole = { vm.adminToggleUserRole(it) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
