package com.jsacademy.app.domain.model

import kotlinx.serialization.Serializable

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

enum class ConsoleLevel {
    LOG, INFO, WARN, ERROR, DEBUG, SYSTEM
}

data class ConsoleEntry(
    val level: ConsoleLevel,
    val text: String,
    val timestampMs: Long = 0L
)

data class ExecutionResult(
    val success: Boolean,
    val consoleEntries: List<ConsoleEntry>,
    val returnValue: String? = null,
    val errorMessage: String? = null,
    val errorType: String? = null,
    val errorLine: Int? = null,
    val executionTimeMs: Long = 0L,
    val timedOut: Boolean = false,
    val cancelled: Boolean = false
)

data class TestCaseResult(
    val testCaseId: String,
    val description: String,
    val passed: Boolean,
    val expected: String,
    val actual: String,
    val errorMessage: String? = null
)

data class ChallengeEvaluationResult(
    val allPassed: Boolean,
    val results: List<TestCaseResult>,
    val consoleEntries: List<ConsoleEntry>,
    val executionTimeMs: Long,
    val fatalError: String? = null,
    val timedOut: Boolean = false
)

data class UserPreferences(
    val learnerName: String = "Developer",
    val themeMode: ThemeMode = ThemeMode.DARK,
    val beginnerMode: Boolean = true,
    val dailyGoalXp: Int = 150,
    val editorFontSizeSp: Int = 14,
    val editorTabSpaces: Int = 2,
    val autoCloseBrackets: Boolean = true,
    val executionTimeoutMs: Long = 2000L,
    val onboardingCompleted: Boolean = false,
    val assistantEndpointUrl: String = "",
    val seededContentVersion: Int = 0
)

data class LessonProgress(
    val lessonId: String,
    val moduleId: String,
    val completed: Boolean,
    val miniQuizPassed: Boolean,
    val completedAtEpochMs: Long,
    val xpAwarded: Int
)

data class QuizAttempt(
    val id: Long = 0,
    val moduleId: String,
    val score: Int,
    val totalQuestions: Int,
    val passed: Boolean,
    val completedAtEpochMs: Long,
    val incorrectQuestionIds: List<String> = emptyList()
)

data class ChallengeSubmission(
    val challengeId: String,
    val solved: Boolean,
    val attempts: Int,
    val lastCode: String,
    val solvedAtEpochMs: Long,
    val xpAwarded: Int
)

data class ProjectProgress(
    val projectId: String,
    val completedTaskIds: Set<String>,
    val completed: Boolean,
    val savedCode: String,
    val updatedAtEpochMs: Long,
    val xpAwarded: Int
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val xpBonus: Int,
    val unlocked: Boolean,
    val unlockedAtEpochMs: Long? = null,
    val progressCurrent: Int = 0,
    val progressTarget: Int = 1
)

data class Certificate(
    val id: String,
    val title: String,
    val subtitle: String,
    val levelNumber: Int?, // null for Grand Certificate
    val certificateCode: String,
    val unlocked: Boolean,
    val issuedAtEpochMs: Long? = null,
    val requiredCount: Int = 0,
    val completedCount: Int = 0
)

data class DayStat(
    val dateKey: String,
    val dayLabel: String,
    val xpEarned: Int,
    val lessonsCompleted: Int,
    val challengesSolved: Int,
    val quizzesPassed: Int
)

data class LearningHistoryItem(
    val id: Long,
    val title: String,
    val subtitle: String,
    val category: String,
    val xpDelta: Int,
    val timestampEpochMs: Long
)

data class LevelInfo(
    val level: Int,
    val title: String,
    val currentXp: Int,
    val levelStartXp: Int,
    val nextLevelXp: Int
) {
    val progressFraction: Float
        get() {
            val span = (nextLevelXp - levelStartXp).coerceAtLeast(1)
            return ((currentXp - levelStartXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
}

data class ProgressSummary(
    val totalXp: Int,
    val levelInfo: LevelInfo,
    val currentStreakDays: Int,
    val longestStreakDays: Int,
    val todayXp: Int,
    val dailyGoalXp: Int,
    val completedLessonsCount: Int,
    val totalLessonsCount: Int,
    val completedModulesCount: Int,
    val totalModulesCount: Int,
    val solvedChallengesCount: Int,
    val totalChallengesCount: Int,
    val completedProjectsCount: Int,
    val totalProjectsCount: Int,
    val passedQuizzesCount: Int,
    val bookmarksCount: Int,
    val weeklyStats: List<DayStat>,
    val dailyChallengeCompletedToday: Boolean
) {
    val overallCompletionPercent: Int
        get() {
            val denom = (totalLessonsCount + totalModulesCount + totalChallengesCount).coerceAtLeast(1)
            val num = completedLessonsCount + completedModulesCount + solvedChallengesCount
            return ((num.toFloat() / denom.toFloat()) * 100f).toInt().coerceIn(0, 100)
        }

    val dailyGoalFraction: Float
        get() = (todayXp.toFloat() / dailyGoalXp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
}

data class PlaygroundSnippet(
    val id: Long = 0,
    val title: String,
    val code: String,
    val updatedAtEpochMs: Long
)

@Serializable
data class AssistantMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val codeSnippet: String = "",
    val suggestedLessonId: String? = null,
    val sourceLabel: String = "Local Tutor",
    val timestampEpochMs: Long = 0L
)
