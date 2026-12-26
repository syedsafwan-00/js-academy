package com.jsacademy.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jsacademy.app.AppContainer
import com.jsacademy.app.domain.model.ProgressSummary
import com.jsacademy.app.domain.model.UserPreferences
import com.jsacademy.app.domain.usecase.GamificationEngine
import com.jsacademy.app.ui.screens.AchievementsScreen
import com.jsacademy.app.ui.screens.AssistantScreen
import com.jsacademy.app.ui.screens.BookmarksScreen
import com.jsacademy.app.ui.screens.CertificatesScreen
import com.jsacademy.app.ui.screens.ChallengeScreen
import com.jsacademy.app.ui.screens.CourseDetailScreen
import com.jsacademy.app.ui.screens.HomeScreen
import com.jsacademy.app.ui.screens.LearnScreen
import com.jsacademy.app.ui.screens.LessonViewerScreen
import com.jsacademy.app.ui.screens.OnboardingScreen
import com.jsacademy.app.ui.screens.PlaygroundScreen
import com.jsacademy.app.ui.screens.PracticeScreen
import com.jsacademy.app.ui.screens.ProfileScreen
import com.jsacademy.app.ui.screens.ProjectDetailScreen
import com.jsacademy.app.ui.screens.ProjectsScreen
import com.jsacademy.app.ui.screens.QuizScreen
import com.jsacademy.app.ui.screens.SearchScreen
import com.jsacademy.app.ui.screens.SettingsScreen
import com.jsacademy.app.ui.screens.StatsScreen
import kotlinx.coroutines.launch

@Composable
fun JSAcademyNavApp(container: AppContainer) {
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val prefs by container.preferencesRepository.preferences.collectAsStateWithLifecycle(UserPreferences())
    val levels by container.curriculumRepository.observeLevels().collectAsStateWithLifecycle(emptyList())
    val modules by container.curriculumRepository.observeModules().collectAsStateWithLifecycle(emptyList())
    val allLessons by container.curriculumRepository.observeAllLessons().collectAsStateWithLifecycle(emptyList())
    val challenges by container.curriculumRepository.observeChallenges().collectAsStateWithLifecycle(emptyList())
    val projects by container.curriculumRepository.observeProjects().collectAsStateWithLifecycle(emptyList())
    val references by container.curriculumRepository.observeReferenceEntries().collectAsStateWithLifecycle(emptyList())

    val lessonProgress by container.progressRepository.observeLessonProgress().collectAsStateWithLifecycle(emptyMap())
    val quizAttempts by container.progressRepository.observeQuizAttempts().collectAsStateWithLifecycle(emptyList())
    val challengeSubmissions by container.progressRepository.observeChallengeSubmissions().collectAsStateWithLifecycle(emptyMap())
    val projectProgress by container.progressRepository.observeProjectProgress().collectAsStateWithLifecycle(emptyMap())
    val bookmarkedIds by container.progressRepository.observeBookmarkedIds().collectAsStateWithLifecycle(emptySet())
    val achievements by container.progressRepository.observeAchievements().collectAsStateWithLifecycle(emptyList())
    val certificates by container.progressRepository.observeCertificates().collectAsStateWithLifecycle(emptyList())
    val history by container.progressRepository.observeRecentHistory(30).collectAsStateWithLifecycle(emptyList())
    val snippets by container.progressRepository.observeSnippets().collectAsStateWithLifecycle(emptyList())
    val summary by container.progressRepository.observeSummary().collectAsStateWithLifecycle(
        ProgressSummary(
            totalXp = 0,
            levelInfo = GamificationEngine.computeLevel(0),
            currentStreakDays = 0,
            longestStreakDays = 0,
            todayXp = 0,
            dailyGoalXp = 150,
            completedLessonsCount = 0,
            totalLessonsCount = 0,
            completedModulesCount = 0,
            totalModulesCount = 0,
            solvedChallengesCount = 0,
            totalChallengesCount = 0,
            completedProjectsCount = 0,
            totalProjectsCount = 0,
            passedQuizzesCount = 0,
            bookmarksCount = 0,
            weeklyStats = emptyList(),
            dailyChallengeCompletedToday = false
        )
    )

    // Ordered flat lesson sequence for Next Lesson recommendations
    val orderedLessons = remember(modules) {
        modules.sortedBy { it.number }.flatMap { m -> m.lessons.sortedBy { it.orderIndex } }
    }
    val nextLesson = remember(orderedLessons, lessonProgress) {
        orderedLessons.firstOrNull { lessonProgress[it.id]?.completed != true } ?: orderedLessons.firstOrNull()
    }
    val recentlyCompleted = remember(allLessons, lessonProgress) {
        lessonProgress.values
            .filter { it.completed }
            .sortedByDescending { it.completedAtEpochMs }
            .mapNotNull { lp -> allLessons.find { it.id == lp.lessonId } }
    }
    val dailyChallenge = remember(challenges) { GamificationEngine.pickDailyChallenge(challenges) }

    val topLevelRoutes = remember { BottomNavTab.entries.map { it.route }.toSet() }
    val showNavBar = currentRoute in topLevelRoutes
    val isWideScreen = LocalConfiguration.current.screenWidthDp >= 600

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (modules.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val startDestination = if (prefs.onboardingCompleted) Route.Home.pattern else Route.Onboarding.pattern

    Row(modifier = Modifier.fillMaxSize()) {
        if (showNavBar && isWideScreen) {
            NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                BottomNavTab.entries.forEach { tab ->
                    NavigationRailItem(
                        selected = currentRoute == tab.route,
                        onClick = { navigateToTab(tab.route) },
                        icon = { Icon(tab.icon, tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }

        Scaffold(
            modifier = Modifier.weight(1f).fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showNavBar && !isWideScreen) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        BottomNavTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = currentRoute == tab.route,
                                onClick = { navigateToTab(tab.route) },
                                icon = { Icon(tab.icon, tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Route.Onboarding.pattern) {
                    OnboardingScreen { name, goalXp ->
                        scope.launch {
                            container.preferencesRepository.setLearnerName(name)
                            container.preferencesRepository.setDailyGoalXp(goalXp)
                            container.preferencesRepository.setOnboardingCompleted(true)
                            navController.navigate(Route.Home.pattern) {
                                popUpTo(Route.Onboarding.pattern) { inclusive = true }
                            }
                        }
                    }
                }

                composable(Route.Home.pattern) {
                    HomeScreen(
                        learnerName = prefs.learnerName,
                        summary = summary,
                        nextLesson = nextLesson,
                        recentlyCompleted = recentlyCompleted,
                        dailyChallenge = dailyChallenge,
                        achievements = achievements,
                        onContinueLearning = { id -> navController.navigate(Route.LessonViewer.create(id)) },
                        onOpenDailyChallenge = { id -> navController.navigate(Route.ChallengeDetail.create(id, isDaily = true)) },
                        onOpenPlayground = { navController.navigate(Route.Playground.create()) },
                        onOpenSearch = { navController.navigate(Route.Search.pattern) },
                        onOpenAssistant = { navController.navigate(Route.Assistant.create()) },
                        onOpenAchievements = { navController.navigate(Route.Achievements.pattern) },
                        onOpenStats = { navController.navigate(Route.Stats.pattern) }
                    )
                }

                composable(Route.Learn.pattern) {
                    LearnScreen(
                        levels = levels,
                        modules = modules,
                        lessonProgress = lessonProgress,
                        quizAttempts = quizAttempts,
                        onOpenModule = { id -> navController.navigate(Route.ModuleDetail.create(id)) },
                        onOpenSearch = { navController.navigate(Route.Search.pattern) }
                    )
                }

                composable(Route.Practice.pattern) {
                    PracticeScreen(
                        challenges = challenges,
                        submissions = challengeSubmissions,
                        dailyChallenge = dailyChallenge,
                        dailyCompletedToday = summary.dailyChallengeCompletedToday,
                        onOpenChallenge = { id, isDaily -> navController.navigate(Route.ChallengeDetail.create(id, isDaily)) },
                        onOpenPlayground = { navController.navigate(Route.Playground.create()) }
                    )
                }

                composable(Route.Projects.pattern) {
                    ProjectsScreen(
                        projects = projects,
                        progressMap = projectProgress,
                        onOpenProject = { id -> navController.navigate(Route.ProjectDetail.create(id)) }
                    )
                }

                composable(Route.Profile.pattern) {
                    ProfileScreen(
                        learnerName = prefs.learnerName,
                        summary = summary,
                        achievementsCount = achievements.count { it.unlocked },
                        certificatesCount = certificates.count { it.unlocked },
                        onOpenAchievements = { navController.navigate(Route.Achievements.pattern) },
                        onOpenCertificates = { navController.navigate(Route.Certificates.pattern) },
                        onOpenBookmarks = { navController.navigate(Route.Bookmarks.pattern) },
                        onOpenStats = { navController.navigate(Route.Stats.pattern) },
                        onOpenSearch = { navController.navigate(Route.Search.pattern) },
                        onOpenAssistant = { navController.navigate(Route.Assistant.create()) },
                        onOpenSettings = { navController.navigate(Route.Settings.pattern) }
                    )
                }

                composable(
                    route = Route.ModuleDetail.pattern,
                    arguments = listOf(navArgument("moduleId") { type = NavType.StringType })
                ) { entry ->
                    val moduleId = entry.arguments?.getString("moduleId").orEmpty()
                    val mod by container.curriculumRepository.observeModule(moduleId).collectAsStateWithLifecycle(null)
                    mod?.let {
                        CourseDetailScreen(
                            module = it,
                            lessonProgress = lessonProgress,
                            quizAttempts = quizAttempts,
                            onBack = { navController.popBackStack() },
                            onOpenLesson = { lid -> navController.navigate(Route.LessonViewer.create(lid)) },
                            onStartQuiz = { mid -> navController.navigate(Route.Quiz.create(mid)) }
                        )
                    }
                }

                composable(
                    route = Route.LessonViewer.pattern,
                    arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                ) { entry ->
                    val lessonId = entry.arguments?.getString("lessonId").orEmpty()
                    val lesson = allLessons.find { it.id == lessonId }
                    if (lesson != null) {
                        val sameModLessons = modules.find { it.id == lesson.moduleId }?.lessons?.sortedBy { it.orderIndex }.orEmpty()
                        val idx = sameModLessons.indexOfFirst { it.id == lesson.id }
                        val nextInMod = if (idx >= 0 && idx + 1 < sameModLessons.size) sameModLessons[idx + 1].id else null

                        LessonViewerScreen(
                            lesson = lesson,
                            isCompleted = lessonProgress[lesson.id]?.completed == true,
                            isBookmarked = lesson.id in bookmarkedIds,
                            nextLessonId = nextInMod,
                            prefs = prefs,
                            engine = container.codeExecutionEngine,
                            onToggleBeginnerMode = { enabled ->
                                scope.launch { container.preferencesRepository.setBeginnerMode(enabled) }
                            },
                            onToggleBookmark = {
                                scope.launch {
                                    container.progressRepository.toggleBookmark(lesson.id, "lesson", lesson.title, lesson.subtitle)
                                }
                            },
                            onOpenInPlayground = { code -> navController.navigate(Route.Playground.create(code)) },
                            onAskTutor = { err, code -> navController.navigate(Route.Assistant.create(err, code)) },
                            onCompleteLesson = { miniPassed ->
                                scope.launch { container.progressRepository.completeLesson(lesson, miniPassed) }
                            },
                            onGoNextLesson = { nid ->
                                navController.navigate(Route.LessonViewer.create(nid)) {
                                    popUpTo(Route.LessonViewer.pattern) { inclusive = true }
                                }
                            },
                            onGoModuleQuiz = { mid -> navController.navigate(Route.Quiz.create(mid)) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                composable(
                    route = Route.Quiz.pattern,
                    arguments = listOf(navArgument("moduleId") { type = NavType.StringType })
                ) { entry ->
                    val moduleId = entry.arguments?.getString("moduleId").orEmpty()
                    val mod by container.curriculumRepository.observeModule(moduleId).collectAsStateWithLifecycle(null)
                    mod?.let {
                        QuizScreen(
                            moduleTitle = "${it.title} Quiz",
                            questions = it.moduleQuiz,
                            onFinishQuiz = { score, total, missed ->
                                scope.launch {
                                    container.progressRepository.recordQuizAttempt(it.id, score, total, missed)
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                composable(
                    route = Route.ChallengeDetail.pattern,
                    arguments = listOf(
                        navArgument("challengeId") { type = NavType.StringType },
                        navArgument("daily") { type = NavType.BoolType; defaultValue = false }
                    )
                ) { entry ->
                    val challengeId = entry.arguments?.getString("challengeId").orEmpty()
                    val isDaily = entry.arguments?.getBoolean("daily") ?: false
                    val challenge = challenges.find { it.id == challengeId }
                    if (challenge != null) {
                        ChallengeScreen(
                            challenge = challenge,
                            submission = challengeSubmissions[challenge.id],
                            isDaily = isDaily,
                            prefs = prefs,
                            engine = container.codeExecutionEngine,
                            onRecordAttempt = { code, passed ->
                                scope.launch {
                                    container.progressRepository.recordChallengeSubmission(challenge, code, passed, isDaily)
                                }
                            },
                            onAskTutor = { err, code -> navController.navigate(Route.Assistant.create(err, code)) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                composable(
                    route = Route.ProjectDetail.pattern,
                    arguments = listOf(navArgument("projectId") { type = NavType.StringType })
                ) { entry ->
                    val projectId = entry.arguments?.getString("projectId").orEmpty()
                    val project = projects.find { it.id == projectId }
                    if (project != null) {
                        ProjectDetailScreen(
                            project = project,
                            progress = projectProgress[project.id],
                            isBookmarked = project.id in bookmarkedIds,
                            prefs = prefs,
                            engine = container.codeExecutionEngine,
                            onToggleTask = { tid ->
                                scope.launch { container.progressRepository.toggleProjectTask(project, tid) }
                            },
                            onSaveCode = { code ->
                                scope.launch { container.progressRepository.saveProjectCode(project.id, code) }
                            },
                            onToggleBookmark = {
                                scope.launch {
                                    container.progressRepository.toggleBookmark(project.id, "project", project.title, project.subtitle)
                                }
                            },
                            onAskTutor = { err, code -> navController.navigate(Route.Assistant.create(err, code)) },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }

                composable(
                    route = Route.Playground.pattern,
                    arguments = listOf(navArgument("code") { type = NavType.StringType; defaultValue = "" })
                ) { entry ->
                    val initialCode = entry.arguments?.getString("code").orEmpty()
                    PlaygroundScreen(
                        initialCode = initialCode,
                        snippets = snippets,
                        prefs = prefs,
                        engine = container.codeExecutionEngine,
                        onSaveSnippet = { title, code ->
                            scope.launch { container.progressRepository.saveSnippet(title, code) }
                        },
                        onDeleteSnippet = { id ->
                            scope.launch { container.progressRepository.deleteSnippet(id) }
                        },
                        onAskTutor = { err, code -> navController.navigate(Route.Assistant.create(err, code)) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Route.Achievements.pattern) {
                    AchievementsScreen(achievements = achievements, onBack = { navController.popBackStack() })
                }

                composable(Route.Certificates.pattern) {
                    CertificatesScreen(
                        learnerName = prefs.learnerName,
                        certificates = certificates,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Route.Bookmarks.pattern) {
                    BookmarksScreen(
                        bookmarkedIds = bookmarkedIds,
                        lessons = allLessons,
                        projects = projects,
                        challenges = challenges,
                        references = references,
                        onOpenLesson = { navController.navigate(Route.LessonViewer.create(it)) },
                        onOpenProject = { navController.navigate(Route.ProjectDetail.create(it)) },
                        onOpenChallenge = { navController.navigate(Route.ChallengeDetail.create(it)) },
                        onRemoveBookmark = { id ->
                            scope.launch { container.progressRepository.toggleBookmark(id, "", "", "") }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Route.Search.pattern) {
                    SearchScreen(
                        modules = modules,
                        lessons = allLessons,
                        challenges = challenges,
                        references = references,
                        bookmarkedIds = bookmarkedIds,
                        onOpenModule = { navController.navigate(Route.ModuleDetail.create(it)) },
                        onOpenLesson = { navController.navigate(Route.LessonViewer.create(it)) },
                        onOpenChallenge = { navController.navigate(Route.ChallengeDetail.create(it)) },
                        onOpenInPlayground = { navController.navigate(Route.Playground.create(it)) },
                        onToggleBookmark = { id, type, title, sub ->
                            scope.launch { container.progressRepository.toggleBookmark(id, type, title, sub) }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Route.Stats.pattern) {
                    StatsScreen(summary = summary, history = history, onBack = { navController.popBackStack() })
                }

                composable(
                    route = Route.Assistant.pattern,
                    arguments = listOf(
                        navArgument("error") { type = NavType.StringType; defaultValue = "" },
                        navArgument("code") { type = NavType.StringType; defaultValue = "" }
                    )
                ) { entry ->
                    AssistantScreen(
                        initialError = entry.arguments?.getString("error").orEmpty(),
                        initialCode = entry.arguments?.getString("code").orEmpty(),
                        prefs = prefs,
                        assistantService = container.assistantService,
                        onOpenLesson = { navController.navigate(Route.LessonViewer.create(it)) },
                        onOpenInPlayground = { navController.navigate(Route.Playground.create(it)) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Route.Settings.pattern) {
                    SettingsScreen(
                        prefs = prefs,
                        onUpdateName = { scope.launch { container.preferencesRepository.setLearnerName(it) } },
                        onUpdateTheme = { scope.launch { container.preferencesRepository.setThemeMode(it) } },
                        onUpdateBeginnerMode = { scope.launch { container.preferencesRepository.setBeginnerMode(it) } },
                        onUpdateDailyGoal = { scope.launch { container.preferencesRepository.setDailyGoalXp(it) } },
                        onUpdateFontSize = { scope.launch { container.preferencesRepository.setEditorFontSize(it) } },
                        onUpdateTabSpaces = { scope.launch { container.preferencesRepository.setEditorTabSpaces(it) } },
                        onUpdateAutoClose = { scope.launch { container.preferencesRepository.setAutoCloseBrackets(it) } },
                        onUpdateTimeout = { scope.launch { container.preferencesRepository.setExecutionTimeoutMs(it) } },
                        onUpdateAssistantEndpoint = { scope.launch { container.preferencesRepository.setAssistantEndpointUrl(it) } },
                        onResetProgress = { scope.launch { container.progressRepository.resetAllProgress() } },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
