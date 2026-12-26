package com.jsacademy.app

import com.jsacademy.app.domain.model.CurriculumModule
import com.jsacademy.app.domain.model.Lesson
import com.jsacademy.app.domain.model.LessonProgress
import com.jsacademy.app.domain.model.QuizAttempt
import com.jsacademy.app.domain.repository.CurriculumRepository
import com.jsacademy.app.domain.repository.ProgressRepository
import com.jsacademy.app.domain.usecase.GamificationEngine
import com.jsacademy.app.engine.LocalLearningAssistant
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GamificationAndAssistantTest {

    @Test
    fun computesLevelsAndProgressCorrectly() {
        val lvl1 = GamificationEngine.computeLevel(0)
        assertEquals(1, lvl1.level)
        assertEquals("JS Explorer", lvl1.title)
        assertEquals(0f, lvl1.progressFraction, 0.001f)

        val lvl2 = GamificationEngine.computeLevel(250)
        assertEquals(2, lvl2.level)
        assertEquals("Syntax Rookie", lvl2.title)

        val lvl10 = GamificationEngine.computeLevel(10_500)
        assertEquals(10, lvl10.level)
        assertEquals("JavaScript Architect", lvl10.title)
    }

    @Test
    fun computesCurrentAndLongestStreaks() {
        val today = LocalDate.of(2026, 12, 26)
        val activeDates = setOf(
            "2026-12-20", "2026-12-21", "2026-12-22", "2026-12-23", // 4-day run
            "2026-12-25", "2026-12-26" // 2-day current run
        )
        val (current, longest) = GamificationEngine.computeStreaks(activeDates, today)
        assertEquals(2, current)
        assertEquals(4, longest)

        val stale = GamificationEngine.computeStreaks(setOf("2026-12-20", "2026-12-21"), today)
        assertEquals(0, stale.first)
        assertEquals(2, stale.second)
    }

    @Test
    fun preventsDuplicateQuizXpFarming() {
        assertEquals(0, GamificationEngine.quizPassBonus(score = 3, total = 6, alreadyPassed = false))
        assertEquals(100, GamificationEngine.quizPassBonus(score = 5, total = 6, alreadyPassed = false))
        assertEquals(125, GamificationEngine.quizPassBonus(score = 6, total = 6, alreadyPassed = false))
        assertEquals(0, GamificationEngine.quizPassBonus(score = 6, total = 6, alreadyPassed = true))
    }

    @Test
    fun evaluatesCertificatesOnlyAfterLessonsAndQuizPassed() {
        val dummyMod = CurriculumModule(
            id = "m1", number = 1, level = 1, title = "Intro", subtitle = "", introduction = "",
            iconKey = "rocket", estimatedMinutes = 10,
            lessons = listOf(
                Lesson(
                    id = "m1_l1", moduleId = "m1", orderIndex = 1, title = "L1", subtitle = "",
                    estimatedMinutes = 5, introduction = "", simpleExplanation = "", detailedExplanation = "",
                    syntax = "",
                    codeExample = com.jsacademy.app.domain.model.CodeExample("t", "1", "1"),
                    practiceTask = com.jsacademy.app.domain.model.PracticeTask("p", "", "")
                )
            ),
            moduleQuiz = listOf(
                com.jsacademy.app.domain.model.QuizQuestion(
                    "q1", "m1", com.jsacademy.app.domain.model.QuestionType.TRUE_FALSE,
                    "p", "", listOf("True", "False"), "True", emptyList(), "e"
                )
            )
        )
        val lessonOnly = GamificationEngine.evaluateCertificates(
            modules = listOf(dummyMod),
            lessonProgress = mapOf("m1_l1" to LessonProgress("m1_l1", "m1", true, true, 1L, 50)),
            quizAttempts = emptyList(),
            existingIssues = emptyMap()
        )
        assertFalse(lessonOnly.first { it.id == "cert_lvl1" }.unlocked)

        val passedBoth = GamificationEngine.evaluateCertificates(
            modules = listOf(dummyMod),
            lessonProgress = mapOf("m1_l1" to LessonProgress("m1_l1", "m1", true, true, 1L, 50)),
            quizAttempts = listOf(QuizAttempt(1L, "m1", 1, 1, true, 2L)),
            existingIssues = emptyMap()
        )
        assertTrue(passedBoth.first { it.id == "cert_lvl1" }.unlocked)
    }

    @Test
    fun assistantExplainsErrorsAndLineByLineOffline() = runBlocking {
        val assistant = LocalLearningAssistant(
            curriculumRepository = FakeCurriculumRepo(),
            progressRepository = FakeProgressRepo()
        )
        val errReply = assistant.respond("Why did I get this error?", errorContext = "TypeError: x is not a function")
        assertTrue(errReply.text.contains("TypeError"))

        val lineReply = assistant.respond("explain code line by line", codeContext = "const a = 1;\nconsole.log(a);")
        assertTrue(lineReply.text.contains("constant binding"))
        assertTrue(lineReply.text.contains("output console"))
    }

    private class FakeCurriculumRepo : CurriculumRepository {
        override fun observeLevels() = emptyFlow<Nothing>()
        override fun observeModules() = emptyFlow<Nothing>()
        override fun observeModule(moduleId: String) = emptyFlow<Nothing>()
        override fun observeLessonsForModule(moduleId: String) = emptyFlow<Nothing>()
        override fun observeLesson(lessonId: String) = emptyFlow<Nothing>()
        override fun observeAllLessons() = emptyFlow<Nothing>()
        override fun observeQuizForModule(moduleId: String) = emptyFlow<Nothing>()
        override fun observeChallenges() = emptyFlow<Nothing>()
        override fun observeChallenge(challengeId: String) = emptyFlow<Nothing>()
        override fun observeProjects() = emptyFlow<Nothing>()
        override fun observeProject(projectId: String) = emptyFlow<Nothing>()
        override fun observeReferenceEntries() = emptyFlow<Nothing>()
        override suspend fun getAllModules() = emptyList<CurriculumModule>()
        override suspend fun getAllLessons() = emptyList<Lesson>()
        override suspend fun getAllChallenges() = emptyList<com.jsacademy.app.domain.model.Challenge>()
        override suspend fun getAllProjects() = emptyList<com.jsacademy.app.domain.model.Project>()
        override suspend fun getAllReferenceEntries() = emptyList<com.jsacademy.app.domain.model.ReferenceEntry>()
        override suspend fun ensureSeeded() = Unit
    }

    private class FakeProgressRepo : ProgressRepository {
        override fun observeLessonProgress() = flowOf(emptyMap<String, LessonProgress>())
        override fun observeQuizAttempts() = emptyFlow<Nothing>()
        override fun observeChallengeSubmissions() = emptyFlow<Nothing>()
        override fun observeProjectProgress() = emptyFlow<Nothing>()
        override fun observeBookmarkedIds() = emptyFlow<Nothing>()
        override fun observeAchievements() = emptyFlow<Nothing>()
        override fun observeCertificates() = emptyFlow<Nothing>()
        override fun observeRecentHistory(limit: Int) = emptyFlow<Nothing>()
        override fun observeSummary() = emptyFlow<Nothing>()
        override fun observeSnippets() = emptyFlow<Nothing>()
        override suspend fun completeLesson(lesson: Lesson, miniQuizPassed: Boolean) = 0
        override suspend fun recordQuizAttempt(moduleId: String, score: Int, totalQuestions: Int, incorrectQuestionIds: List<String>) = 0
        override suspend fun recordChallengeSubmission(challenge: com.jsacademy.app.domain.model.Challenge, code: String, passed: Boolean, isDailyChallenge: Boolean) = 0
        override suspend fun toggleProjectTask(project: com.jsacademy.app.domain.model.Project, taskId: String) = 0
        override suspend fun saveProjectCode(projectId: String, code: String) = Unit
        override suspend fun toggleBookmark(itemId: String, itemType: String, title: String, subtitle: String) = Unit
        override suspend fun saveSnippet(title: String, code: String, existingId: Long?) = Unit
        override suspend fun deleteSnippet(id: Long) = Unit
        override suspend fun resetAllProgress() = Unit
    }
}
