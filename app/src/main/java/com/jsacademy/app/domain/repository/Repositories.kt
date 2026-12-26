package com.jsacademy.app.domain.repository

import com.jsacademy.app.domain.model.Achievement
import com.jsacademy.app.domain.model.AssistantMessage
import com.jsacademy.app.domain.model.Certificate
import com.jsacademy.app.domain.model.Challenge
import com.jsacademy.app.domain.model.ChallengeEvaluationResult
import com.jsacademy.app.domain.model.ChallengeSubmission
import com.jsacademy.app.domain.model.CurriculumLevel
import com.jsacademy.app.domain.model.CurriculumModule
import com.jsacademy.app.domain.model.ExecutionResult
import com.jsacademy.app.domain.model.LearningHistoryItem
import com.jsacademy.app.domain.model.Lesson
import com.jsacademy.app.domain.model.LessonProgress
import com.jsacademy.app.domain.model.PlaygroundSnippet
import com.jsacademy.app.domain.model.ProgressSummary
import com.jsacademy.app.domain.model.Project
import com.jsacademy.app.domain.model.ProjectProgress
import com.jsacademy.app.domain.model.QuizAttempt
import com.jsacademy.app.domain.model.QuizQuestion
import com.jsacademy.app.domain.model.ReferenceEntry
import com.jsacademy.app.domain.model.ThemeMode
import com.jsacademy.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface CurriculumRepository {
    fun observeLevels(): Flow<List<CurriculumLevel>>
    fun observeModules(): Flow<List<CurriculumModule>>
    fun observeModule(moduleId: String): Flow<CurriculumModule?>
    fun observeLessonsForModule(moduleId: String): Flow<List<Lesson>>
    fun observeLesson(lessonId: String): Flow<Lesson?>
    fun observeAllLessons(): Flow<List<Lesson>>
    fun observeQuizForModule(moduleId: String): Flow<List<QuizQuestion>>
    fun observeChallenges(): Flow<List<Challenge>>
    fun observeChallenge(challengeId: String): Flow<Challenge?>
    fun observeProjects(): Flow<List<Project>>
    fun observeProject(projectId: String): Flow<Project?>
    fun observeReferenceEntries(): Flow<List<ReferenceEntry>>
    suspend fun getAllModules(): List<CurriculumModule>
    suspend fun getAllLessons(): List<Lesson>
    suspend fun getAllChallenges(): List<Challenge>
    suspend fun getAllProjects(): List<Project>
    suspend fun getAllReferenceEntries(): List<ReferenceEntry>
    suspend fun ensureSeeded()
}

interface ProgressRepository {
    fun observeLessonProgress(): Flow<Map<String, LessonProgress>>
    fun observeQuizAttempts(): Flow<List<QuizAttempt>>
    fun observeChallengeSubmissions(): Flow<Map<String, ChallengeSubmission>>
    fun observeProjectProgress(): Flow<Map<String, ProjectProgress>>
    fun observeBookmarkedIds(): Flow<Set<String>>
    fun observeAchievements(): Flow<List<Achievement>>
    fun observeCertificates(): Flow<List<Certificate>>
    fun observeRecentHistory(limit: Int = 20): Flow<List<LearningHistoryItem>>
    fun observeSummary(): Flow<ProgressSummary>
    fun observeSnippets(): Flow<List<PlaygroundSnippet>>

    suspend fun completeLesson(lesson: Lesson, miniQuizPassed: Boolean): Int
    suspend fun recordQuizAttempt(
        moduleId: String,
        score: Int,
        totalQuestions: Int,
        incorrectQuestionIds: List<String>
    ): Int
    suspend fun recordChallengeSubmission(
        challenge: Challenge,
        code: String,
        passed: Boolean,
        isDailyChallenge: Boolean
    ): Int
    suspend fun toggleProjectTask(project: Project, taskId: String): Int
    suspend fun saveProjectCode(projectId: String, code: String)
    suspend fun toggleBookmark(itemId: String, itemType: String, title: String, subtitle: String)
    suspend fun saveSnippet(title: String, code: String, existingId: Long? = null)
    suspend fun deleteSnippet(id: Long)
    suspend fun resetAllProgress()
}

interface PreferencesRepository {
    val preferences: Flow<UserPreferences>
    suspend fun setLearnerName(name: String)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setBeginnerMode(enabled: Boolean)
    suspend fun setDailyGoalXp(xp: Int)
    suspend fun setEditorFontSize(sp: Int)
    suspend fun setEditorTabSpaces(spaces: Int)
    suspend fun setAutoCloseBrackets(enabled: Boolean)
    suspend fun setExecutionTimeoutMs(timeoutMs: Long)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setAssistantEndpointUrl(url: String)
    suspend fun setSeededContentVersion(version: Int)
}

interface CodeExecutionEngine {
    suspend fun execute(
        code: String,
        timeoutMs: Long = 2000L,
        asModule: Boolean = false,
        modules: Map<String, String> = emptyMap()
    ): ExecutionResult

    suspend fun evaluateChallenge(
        studentCode: String,
        challenge: Challenge,
        timeoutMs: Long = 2500L
    ): ChallengeEvaluationResult

    fun stopActiveExecution()
}

interface AssistantService {
    suspend fun respond(
        userPrompt: String,
        codeContext: String = "",
        errorContext: String = "",
        endpointUrl: String = ""
    ): AssistantMessage
}
