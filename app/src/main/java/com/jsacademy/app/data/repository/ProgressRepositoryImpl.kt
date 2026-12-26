package com.jsacademy.app.data.repository

import com.jsacademy.app.data.local.db.AchievementUnlockEntity
import com.jsacademy.app.data.local.db.ActivityLogEntity
import com.jsacademy.app.data.local.db.BookmarkEntity
import com.jsacademy.app.data.local.db.CertificateIssueEntity
import com.jsacademy.app.data.local.db.ChallengeSubmissionEntity
import com.jsacademy.app.data.local.db.LessonProgressEntity
import com.jsacademy.app.data.local.db.PlaygroundSnippetEntity
import com.jsacademy.app.data.local.db.ProgressDao
import com.jsacademy.app.data.local.db.ProjectProgressEntity
import com.jsacademy.app.data.local.db.QuizAttemptEntity
import com.jsacademy.app.domain.model.Achievement
import com.jsacademy.app.domain.model.Certificate
import com.jsacademy.app.domain.model.Challenge
import com.jsacademy.app.domain.model.ChallengeSubmission
import com.jsacademy.app.domain.model.DayStat
import com.jsacademy.app.domain.model.LearningHistoryItem
import com.jsacademy.app.domain.model.Lesson
import com.jsacademy.app.domain.model.LessonProgress
import com.jsacademy.app.domain.model.PlaygroundSnippet
import com.jsacademy.app.domain.model.ProgressSummary
import com.jsacademy.app.domain.model.Project
import com.jsacademy.app.domain.model.ProjectProgress
import com.jsacademy.app.domain.model.QuizAttempt
import com.jsacademy.app.domain.repository.CurriculumRepository
import com.jsacademy.app.domain.repository.PreferencesRepository
import com.jsacademy.app.domain.repository.ProgressRepository
import com.jsacademy.app.domain.usecase.GamificationEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.time.LocalDate

class ProgressRepositoryImpl(
    private val progressDao: ProgressDao,
    private val curriculumRepository: CurriculumRepository,
    private val preferencesRepository: PreferencesRepository,
    private val json: Json
) : ProgressRepository {

    override fun observeLessonProgress(): Flow<Map<String, LessonProgress>> =
        progressDao.observeLessonProgress().map { list ->
            list.associate { entity ->
                entity.lessonId to LessonProgress(
                    lessonId = entity.lessonId,
                    moduleId = entity.moduleId,
                    completed = entity.completed,
                    miniQuizPassed = entity.miniQuizPassed,
                    completedAtEpochMs = entity.completedAtEpochMs,
                    xpAwarded = entity.xpAwarded
                )
            }
        }

    override fun observeQuizAttempts(): Flow<List<QuizAttempt>> =
        progressDao.observeQuizAttempts().map { list ->
            list.map { entity ->
                QuizAttempt(
                    id = entity.id,
                    moduleId = entity.moduleId,
                    score = entity.score,
                    totalQuestions = entity.totalQuestions,
                    passed = entity.passed,
                    completedAtEpochMs = entity.completedAtEpochMs,
                    incorrectQuestionIds = runCatching {
                        json.decodeFromString<List<String>>(entity.incorrectQuestionIdsJson)
                    }.getOrDefault(emptyList())
                )
            }
        }

    override fun observeChallengeSubmissions(): Flow<Map<String, ChallengeSubmission>> =
        progressDao.observeChallengeSubmissions().map { list ->
            list.associate { entity ->
                entity.challengeId to ChallengeSubmission(
                    challengeId = entity.challengeId,
                    solved = entity.solved,
                    attempts = entity.attempts,
                    lastCode = entity.lastCode,
                    solvedAtEpochMs = entity.solvedAtEpochMs,
                    xpAwarded = entity.xpAwarded
                )
            }
        }

    override fun observeProjectProgress(): Flow<Map<String, ProjectProgress>> =
        progressDao.observeProjectProgress().map { list ->
            list.associate { entity ->
                entity.projectId to ProjectProgress(
                    projectId = entity.projectId,
                    completedTaskIds = runCatching {
                        json.decodeFromString<Set<String>>(entity.completedTaskIdsJson)
                    }.getOrDefault(emptySet()),
                    completed = entity.completed,
                    savedCode = entity.savedCode,
                    updatedAtEpochMs = entity.updatedAtEpochMs,
                    xpAwarded = entity.xpAwarded
                )
            }
        }

    override fun observeBookmarkedIds(): Flow<Set<String>> =
        progressDao.observeBookmarks().map { list -> list.map { it.itemId }.toSet() }

    override fun observeAchievements(): Flow<List<Achievement>> {
        val baseFlow = combine(
            curriculumRepository.observeModules(),
            observeLessonProgress(),
            observeQuizAttempts(),
            observeChallengeSubmissions(),
            observeProjectProgress()
        ) { modules, lessonProg, quizzes, challenges, projects ->
            AchievementInput(modules, lessonProg, quizzes, challenges, projects)
        }
        return combine(
            baseFlow,
            observeBookmarkedIds(),
            progressDao.observeActivityLog(),
            progressDao.observeAchievementUnlocks()
        ) { input, bookmarks, logs, unlocks ->
            val totalXp = logs.sumOf { it.xpDelta }
            val activeDates = logs.filter { it.xpDelta > 0 }.map { it.dateKey }.toSet()
            val (currentStreak, longestStreak) = GamificationEngine.computeStreaks(activeDates)
            GamificationEngine.evaluateAchievements(
                modules = input.modules,
                lessonProgress = input.lessonProgress,
                quizAttempts = input.quizAttempts,
                challengeSubmissions = input.challengeSubmissions,
                projectProgress = input.projectProgress,
                bookmarksCount = bookmarks.size,
                currentStreak = currentStreak,
                longestStreak = longestStreak,
                totalXp = totalXp,
                existingUnlocks = unlocks.associate { it.achievementId to it.unlockedAtEpochMs }
            )
        }
    }

    override fun observeCertificates(): Flow<List<Certificate>> = combine(
        curriculumRepository.observeModules(),
        observeLessonProgress(),
        observeQuizAttempts(),
        progressDao.observeCertificateIssues()
    ) { modules, lessonProg, quizzes, issued ->
        val modsWithQuizFlag = modules.map { mod ->
            mod
        }
        GamificationEngine.evaluateCertificates(
            modules = modsWithQuizFlag,
            lessonProgress = lessonProg,
            quizAttempts = quizzes,
            existingIssues = issued.associate { it.certificateId to (it.certificateCode to it.issuedAtEpochMs) }
        )
    }

    override fun observeRecentHistory(limit: Int): Flow<List<LearningHistoryItem>> =
        progressDao.observeActivityLog().map { list ->
            list.take(limit).map { entity ->
                LearningHistoryItem(
                    id = entity.id,
                    title = entity.title,
                    subtitle = entity.subtitle,
                    category = entity.category,
                    xpDelta = entity.xpDelta,
                    timestampEpochMs = entity.timestampEpochMs
                )
            }
        }

    override fun observeSummary(): Flow<ProgressSummary> {
        val countsFlow = combine(
            curriculumRepository.observeModules(),
            curriculumRepository.observeAllLessons(),
            curriculumRepository.observeChallenges(),
            curriculumRepository.observeProjects(),
            preferencesRepository.preferences
        ) { modules, lessons, challenges, projects, prefs ->
            CatalogCounts(
                totalModules = modules.size,
                totalLessons = lessons.size,
                totalChallenges = challenges.size,
                totalProjects = projects.size,
                dailyGoalXp = prefs.dailyGoalXp
            )
        }

        val progressFlow = combine(
            observeLessonProgress(),
            observeQuizAttempts(),
            observeChallengeSubmissions(),
            observeProjectProgress(),
            observeBookmarkedIds()
        ) { lessonProg, quizzes, challenges, projects, bookmarks ->
            ProgressBuckets(
                completedLessons = lessonProg.values.count { it.completed },
                passedModules = quizzes.filter { it.passed }.map { it.moduleId }.toSet().size,
                solvedChallenges = challenges.values.count { it.solved },
                completedProjects = projects.values.count { it.completed },
                passedQuizzes = quizzes.count { it.passed },
                bookmarksCount = bookmarks.size
            )
        }

        return combine(
            countsFlow,
            progressFlow,
            progressDao.observeActivityLog()
        ) { counts, prog, logs ->
            val totalXp = logs.sumOf { it.xpDelta }
            val activeDates = logs.filter { it.xpDelta > 0 }.map { it.dateKey }.toSet()
            val todayKey = LocalDate.now().toString()
            val (currentStreak, longestStreak) = GamificationEngine.computeStreaks(activeDates)

            val statsByDate = logs.groupBy { it.dateKey }.mapValues { (dateKey, items) ->
                DayStat(
                    dateKey = dateKey,
                    dayLabel = "",
                    xpEarned = items.sumOf { it.xpDelta },
                    lessonsCompleted = items.count { it.category == "lesson" },
                    challengesSolved = items.count { it.category == "challenge" },
                    quizzesPassed = items.count { it.category == "quiz" }
                )
            }
            val todayXp = statsByDate[todayKey]?.xpEarned ?: 0
            val dailyDone = logs.any { it.category == "daily" && it.dateKey == todayKey }

            ProgressSummary(
                totalXp = totalXp,
                levelInfo = GamificationEngine.computeLevel(totalXp),
                currentStreakDays = currentStreak,
                longestStreakDays = longestStreak,
                todayXp = todayXp,
                dailyGoalXp = counts.dailyGoalXp,
                completedLessonsCount = prog.completedLessons,
                totalLessonsCount = counts.totalLessons,
                completedModulesCount = prog.passedModules,
                totalModulesCount = counts.totalModules,
                solvedChallengesCount = prog.solvedChallenges,
                totalChallengesCount = counts.totalChallenges,
                completedProjectsCount = prog.completedProjects,
                totalProjectsCount = counts.totalProjects,
                passedQuizzesCount = prog.passedQuizzes,
                bookmarksCount = prog.bookmarksCount,
                weeklyStats = GamificationEngine.buildLast7Days(statsByDate),
                dailyChallengeCompletedToday = dailyDone
            )
        }
    }

    override fun observeSnippets(): Flow<List<PlaygroundSnippet>> =
        progressDao.observeSnippets().map { list ->
            list.map { PlaygroundSnippet(it.id, it.title, it.code, it.updatedAtEpochMs) }
        }

    override suspend fun completeLesson(lesson: Lesson, miniQuizPassed: Boolean): Int =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val dateKey = GamificationEngine.epochToDateKey(now)
            val existing = progressDao.getLessonProgress(lesson.id)

            var xpToAward = 0
            if (existing == null || !existing.completed) {
                xpToAward += lesson.xpReward
            }
            val newlyPassedMini = miniQuizPassed && (existing?.miniQuizPassed != true)
            if (newlyPassedMini && lesson.miniQuiz != null) {
                xpToAward += 20
            }

            progressDao.upsertLessonProgress(
                LessonProgressEntity(
                    lessonId = lesson.id,
                    moduleId = lesson.moduleId,
                    completed = true,
                    miniQuizPassed = (existing?.miniQuizPassed == true) || miniQuizPassed,
                    completedAtEpochMs = existing?.completedAtEpochMs ?: now,
                    xpAwarded = (existing?.xpAwarded ?: 0) + xpToAward
                )
            )

            if (xpToAward > 0) {
                progressDao.insertActivity(
                    ActivityLogEntity(
                        dateKey = dateKey,
                        title = "Completed lesson: ${lesson.title}",
                        subtitle = if (newlyPassedMini) "Includes mini-quiz bonus" else "Lesson complete",
                        category = "lesson",
                        xpDelta = xpToAward,
                        timestampEpochMs = now
                    )
                )
                reconcileMilestones(now, dateKey)
            }
            xpToAward
        }

    override suspend fun recordQuizAttempt(
        moduleId: String,
        score: Int,
        totalQuestions: Int,
        incorrectQuestionIds: List<String>
    ): Int = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val dateKey = GamificationEngine.epochToDateKey(now)
        val passed = totalQuestions > 0 && (score.toFloat() / totalQuestions.toFloat()) >= 0.7f
        val alreadyPassed = progressDao.getPassedAttemptForModule(moduleId) != null
        val xpToAward = GamificationEngine.quizPassBonus(score, totalQuestions, alreadyPassed)

        progressDao.insertQuizAttempt(
            QuizAttemptEntity(
                moduleId = moduleId,
                score = score,
                totalQuestions = totalQuestions,
                passed = passed,
                completedAtEpochMs = now,
                incorrectQuestionIdsJson = json.encodeToString(incorrectQuestionIds),
                xpAwarded = xpToAward
            )
        )

        if (xpToAward > 0) {
            progressDao.insertActivity(
                ActivityLogEntity(
                    dateKey = dateKey,
                    title = "Passed Module Quiz ($score/$totalQuestions)",
                    subtitle = if (score == totalQuestions) "Perfect score!" else "Module assessment cleared",
                    category = "quiz",
                    xpDelta = xpToAward,
                    timestampEpochMs = now
                )
            )
            reconcileMilestones(now, dateKey)
        }
        xpToAward
    }

    override suspend fun recordChallengeSubmission(
        challenge: Challenge,
        code: String,
        passed: Boolean,
        isDailyChallenge: Boolean
    ): Int = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val dateKey = GamificationEngine.epochToDateKey(now)
        val existing = progressDao.getChallengeSubmission(challenge.id)
        var xpToAward = 0

        if (passed && existing?.solved != true) {
            xpToAward += challenge.xpReward
        }

        progressDao.upsertChallengeSubmission(
            ChallengeSubmissionEntity(
                challengeId = challenge.id,
                solved = (existing?.solved == true) || passed,
                attempts = (existing?.attempts ?: 0) + 1,
                lastCode = code,
                solvedAtEpochMs = if (existing?.solved == true) existing.solvedAtEpochMs else if (passed) now else 0L,
                xpAwarded = (existing?.xpAwarded ?: 0) + xpToAward
            )
        )

        if (xpToAward > 0) {
            progressDao.insertActivity(
                ActivityLogEntity(
                    dateKey = dateKey,
                    title = "Solved challenge: ${challenge.title}",
                    subtitle = challenge.difficulty.label,
                    category = "challenge",
                    xpDelta = xpToAward,
                    timestampEpochMs = now
                )
            )
        }

        if (passed && isDailyChallenge && progressDao.getDailyBonusForDate(dateKey) == null) {
            val dailyBonus = 50
            xpToAward += dailyBonus
            progressDao.insertActivity(
                ActivityLogEntity(
                    dateKey = dateKey,
                    title = "Daily Coding Challenge Bonus",
                    subtitle = challenge.title,
                    category = "daily",
                    xpDelta = dailyBonus,
                    timestampEpochMs = now
                )
            )
        }

        if (xpToAward > 0) {
            reconcileMilestones(now, dateKey)
        }
        xpToAward
    }

    override suspend fun toggleProjectTask(project: Project, taskId: String): Int =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val dateKey = GamificationEngine.epochToDateKey(now)
            val existing = progressDao.getProjectProgress(project.id)
            val currentTasks = existing?.let {
                runCatching { json.decodeFromString<Set<String>>(it.completedTaskIdsJson) }.getOrDefault(emptySet())
            } ?: emptySet()

            val updatedTasks = if (taskId in currentTasks) currentTasks - taskId else currentTasks + taskId
            val allDone = project.tasks.isNotEmpty() && project.tasks.all { it.id in updatedTasks }
            var xpToAward = 0
            if (allDone && existing?.completed != true) {
                xpToAward = project.xpReward
            }

            progressDao.upsertProjectProgress(
                ProjectProgressEntity(
                    projectId = project.id,
                    completedTaskIdsJson = json.encodeToString(updatedTasks),
                    completed = (existing?.completed == true) || allDone,
                    savedCode = existing?.savedCode ?: project.starterCode,
                    updatedAtEpochMs = now,
                    xpAwarded = (existing?.xpAwarded ?: 0) + xpToAward
                )
            )

            if (xpToAward > 0) {
                progressDao.insertActivity(
                    ActivityLogEntity(
                        dateKey = dateKey,
                        title = "Completed project: ${project.title}",
                        subtitle = project.difficulty.label,
                        category = "project",
                        xpDelta = xpToAward,
                        timestampEpochMs = now
                    )
                )
                reconcileMilestones(now, dateKey)
            }
            xpToAward
        }

    override suspend fun saveProjectCode(projectId: String, code: String) =
        withContext(Dispatchers.IO) {
            val existing = progressDao.getProjectProgress(projectId)
            progressDao.upsertProjectProgress(
                ProjectProgressEntity(
                    projectId = projectId,
                    completedTaskIdsJson = existing?.completedTaskIdsJson ?: "[]",
                    completed = existing?.completed ?: false,
                    savedCode = code,
                    updatedAtEpochMs = System.currentTimeMillis(),
                    xpAwarded = existing?.xpAwarded ?: 0
                )
            )
        }

    override suspend fun toggleBookmark(
        itemId: String,
        itemType: String,
        title: String,
        subtitle: String
    ) = withContext(Dispatchers.IO) {
        val existing = progressDao.getBookmark(itemId)
        if (existing != null) {
            progressDao.deleteBookmark(itemId)
        } else {
            progressDao.insertBookmark(
                BookmarkEntity(
                    itemId = itemId,
                    itemType = itemType,
                    title = title,
                    subtitle = subtitle,
                    createdAtEpochMs = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun saveSnippet(title: String, code: String, existingId: Long?) =
        withContext(Dispatchers.IO) {
            progressDao.upsertSnippet(
                PlaygroundSnippetEntity(
                    id = existingId ?: 0L,
                    title = title.trim().ifBlank { "Untitled Snippet" },
                    code = code,
                    updatedAtEpochMs = System.currentTimeMillis()
                )
            )
            Unit
        }

    override suspend fun deleteSnippet(id: Long) = withContext(Dispatchers.IO) {
        progressDao.deleteSnippet(id)
    }

    override suspend fun resetAllProgress() = withContext(Dispatchers.IO) {
        progressDao.clearLessonProgress()
        progressDao.clearQuizAttempts()
        progressDao.clearChallengeSubmissions()
        progressDao.clearProjectProgress()
        progressDao.clearActivityLog()
        progressDao.clearAchievementUnlocks()
        progressDao.clearCertificateIssues()
    }

    private suspend fun reconcileMilestones(now: Long, dateKey: String) {
        val modules = curriculumRepository.getAllModules()
        val lessonProg = observeLessonProgress().first()
        val quizzes = observeQuizAttempts().first()
        val challenges = observeChallengeSubmissions().first()
        val projects = observeProjectProgress().first()
        val bookmarks = observeBookmarkedIds().first()
        val logs = progressDao.observeActivityLog().first()
        val unlocks = progressDao.observeAchievementUnlocks().first()
            .associate { it.achievementId to it.unlockedAtEpochMs }
        val issued = progressDao.observeCertificateIssues().first()
            .associate { it.certificateId to (it.certificateCode to it.issuedAtEpochMs) }

        val totalXp = logs.sumOf { it.xpDelta }
        val activeDates = logs.filter { it.xpDelta > 0 }.map { it.dateKey }.toSet()
        val (currentStreak, longestStreak) = GamificationEngine.computeStreaks(activeDates)

        val achievements = GamificationEngine.evaluateAchievements(
            modules = modules,
            lessonProgress = lessonProg,
            quizAttempts = quizzes,
            challengeSubmissions = challenges,
            projectProgress = projects,
            bookmarksCount = bookmarks.size,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            totalXp = totalXp,
            existingUnlocks = unlocks
        )

        for (ach in achievements) {
            if (ach.unlocked && !unlocks.containsKey(ach.id)) {
                progressDao.insertAchievementUnlock(AchievementUnlockEntity(ach.id, now))
                progressDao.insertActivity(
                    ActivityLogEntity(
                        dateKey = dateKey,
                        title = "Achievement Unlocked: ${ach.title}",
                        subtitle = ach.description,
                        category = "achievement",
                        xpDelta = ach.xpBonus,
                        timestampEpochMs = now
                    )
                )
            }
        }

        val certificates = GamificationEngine.evaluateCertificates(
            modules = modules,
            lessonProgress = lessonProg,
            quizAttempts = quizzes,
            existingIssues = issued
        )

        for (cert in certificates) {
            if (cert.unlocked && !issued.containsKey(cert.id)) {
                progressDao.insertCertificateIssue(
                    CertificateIssueEntity(cert.id, cert.certificateCode, now)
                )
            }
        }
    }

    private data class AchievementInput(
        val modules: List<com.jsacademy.app.domain.model.CurriculumModule>,
        val lessonProgress: Map<String, LessonProgress>,
        val quizAttempts: List<QuizAttempt>,
        val challengeSubmissions: Map<String, ChallengeSubmission>,
        val projectProgress: Map<String, ProjectProgress>
    )

    private data class CatalogCounts(
        val totalModules: Int,
        val totalLessons: Int,
        val totalChallenges: Int,
        val totalProjects: Int,
        val dailyGoalXp: Int
    )

    private data class ProgressBuckets(
        val completedLessons: Int,
        val passedModules: Int,
        val solvedChallenges: Int,
        val completedProjects: Int,
        val passedQuizzes: Int,
        val bookmarksCount: Int
    )
}
