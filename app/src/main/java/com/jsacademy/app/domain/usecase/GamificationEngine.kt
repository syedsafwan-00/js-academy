package com.jsacademy.app.domain.usecase

import com.jsacademy.app.domain.model.Achievement
import com.jsacademy.app.domain.model.Certificate
import com.jsacademy.app.domain.model.Challenge
import com.jsacademy.app.domain.model.ChallengeSubmission
import com.jsacademy.app.domain.model.CurriculumModule
import com.jsacademy.app.domain.model.DayStat
import com.jsacademy.app.domain.model.LessonProgress
import com.jsacademy.app.domain.model.LevelInfo
import com.jsacademy.app.domain.model.ProjectProgress
import com.jsacademy.app.domain.model.QuizAttempt
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

object GamificationEngine {

    private val levelThresholds = listOf(
        0 to "JS Explorer",
        250 to "Syntax Rookie",
        650 to "Logic Builder",
        1200 to "Array Artisan",
        1950 to "DOM Crafter",
        2900 to "Async Navigator",
        4100 to "ES6 Specialist",
        5500 to "OOP Engineer",
        7200 to "Full-Stack Maker",
        9200 to "JavaScript Architect"
    )

    fun computeLevel(totalXp: Int): LevelInfo {
        val safeXp = totalXp.coerceAtLeast(0)
        var currentIndex = 0
        for (i in levelThresholds.indices) {
            if (safeXp >= levelThresholds[i].first) {
                currentIndex = i
            } else break
        }
        val (startXp, title) = levelThresholds[currentIndex]
        val nextXp = if (currentIndex + 1 < levelThresholds.size) {
            levelThresholds[currentIndex + 1].first
        } else {
            startXp + 3000
        }
        return LevelInfo(
            level = currentIndex + 1,
            title = title,
            currentXp = safeXp,
            levelStartXp = startXp,
            nextLevelXp = nextXp
        )
    }

    fun computeStreaks(activeDateKeys: Set<String>, today: LocalDate = LocalDate.now()): Pair<Int, Int> {
        if (activeDateKeys.isEmpty()) return 0 to 0
        val sortedDates = activeDateKeys.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
            .distinct()
            .sorted()
        if (sortedDates.isEmpty()) return 0 to 0

        // Longest streak
        var longest = 1
        var run = 1
        for (i in 1 until sortedDates.size) {
            if (sortedDates[i] == sortedDates[i - 1].plusDays(1)) {
                run++
                if (run > longest) longest = run
            } else {
                run = 1
            }
        }

        // Current streak (counts today or yesterday as active anchor)
        val latest = sortedDates.last()
        val current = if (latest == today || latest == today.minusDays(1)) {
            var count = 1
            var cursor = latest.minusDays(1)
            val dateSet = sortedDates.toSet()
            while (cursor in dateSet) {
                count++
                cursor = cursor.minusDays(1)
            }
            count
        } else {
            0
        }
        return current to longest
    }

    fun buildLast7Days(
        statsByDate: Map<String, DayStat>,
        today: LocalDate = LocalDate.now()
    ): List<DayStat> {
        return (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val key = date.toString()
            val label = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).take(2)
            statsByDate[key]?.copy(dayLabel = label) ?: DayStat(
                dateKey = key,
                dayLabel = label,
                xpEarned = 0,
                lessonsCompleted = 0,
                challengesSolved = 0,
                quizzesPassed = 0
            )
        }
    }

    fun pickDailyChallenge(challenges: List<Challenge>, today: LocalDate = LocalDate.now()): Challenge? {
        if (challenges.isEmpty()) return null
        val index = abs(today.toEpochDay().toInt()) % challenges.size
        return challenges[index]
    }

    fun epochToDateKey(epochMs: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(epochMs).atZone(zoneId).toLocalDate().toString()
    }

    fun quizPassBonus(score: Int, total: Int, alreadyPassed: Boolean): Int {
        if (total <= 0) return 0
        val ratio = score.toFloat() / total.toFloat()
        if (ratio < 0.7f || alreadyPassed) return 0
        return if (score == total) 125 else 100
    }

    fun evaluateAchievements(
        modules: List<CurriculumModule>,
        lessonProgress: Map<String, LessonProgress>,
        quizAttempts: List<QuizAttempt>,
        challengeSubmissions: Map<String, ChallengeSubmission>,
        projectProgress: Map<String, ProjectProgress>,
        bookmarksCount: Int,
        currentStreak: Int,
        longestStreak: Int,
        totalXp: Int,
        existingUnlocks: Map<String, Long>
    ): List<Achievement> {
        val completedLessons = lessonProgress.values.count { it.completed }
        val totalLessons = modules.sumOf { it.lessons.size }.coerceAtLeast(1)
        val passedQuizModules = quizAttempts.filter { it.passed }.map { it.moduleId }.toSet()
        val perfectQuizModules = quizAttempts.filter { it.totalQuestions > 0 && it.score == it.totalQuestions }
            .map { it.moduleId }.toSet()
        val solvedChallenges = challengeSubmissions.values.count { it.solved }
        val completedProjects = projectProgress.values.count { it.completed }
        val bestStreak = maxOf(currentStreak, longestStreak)

        fun completedInLevel(level: Int): Pair<Int, Int> {
            val mods = modules.filter { it.level == level }
            val lessons = mods.flatMap { it.lessons }
            val done = lessons.count { lessonProgress[it.id]?.completed == true }
            return done to lessons.size.coerceAtLeast(1)
        }

        val level1 = completedInLevel(1)
        val level2 = completedInLevel(2)
        val level3 = completedInLevel(3)
        val level4 = completedInLevel(4)

        val defs = listOf(
            AchievementSpec("first_lesson", "First Step", "Complete your first JavaScript lesson.", "rocket", 25, completedLessons, 1),
            AchievementSpec("five_lessons", "Momentum Builder", "Complete 5 lessons across any module.", "bolt", 50, completedLessons, 5),
            AchievementSpec("twenty_lessons", "Deep Learner", "Complete 20 JavaScript lessons.", "book", 100, completedLessons, 20),
            AchievementSpec("first_quiz", "Quiz Challenger", "Pass your first module completion quiz (70%+).", "quiz", 40, passedQuizModules.size, 1),
            AchievementSpec("perfect_quiz", "Ace Coder", "Score 100% on any module quiz.", "star", 75, perfectQuizModules.size, 1),
            AchievementSpec("first_challenge", "Problem Solver", "Solve your first coding challenge.", "code", 40, solvedChallenges, 1),
            AchievementSpec("ten_challenges", "Algorithm Tactician", "Solve 10 coding challenges.", "trophy", 120, solvedChallenges, 10),
            AchievementSpec("streak_3", "Consistent Spark", "Reach a 3-day learning streak.", "flame", 40, bestStreak, 3),
            AchievementSpec("streak_7", "Week Warrior", "Maintain a 7-day learning streak.", "flame_pro", 100, bestStreak, 7),
            AchievementSpec("first_project", "Builder Mode", "Complete your first hands-on project.", "build", 100, completedProjects, 1),
            AchievementSpec("three_projects", "Portfolio Ready", "Complete 3 hands-on JavaScript projects.", "layers", 180, completedProjects, 3),
            AchievementSpec("bookworm", "Reference Scholar", "Bookmark 5 lessons or reference entries.", "bookmark", 30, bookmarksCount, 5),
            AchievementSpec("xp_1000", "Kilobyte Milestone", "Earn 1,000 total XP.", "award", 50, totalXp, 1000),
            AchievementSpec("level1_done", "Fundamentals Graduate", "Finish every lesson in Level 1.", "medal", 150, level1.first, level1.second),
            AchievementSpec("level2_done", "Intermediate Pro", "Finish every lesson in Level 2.", "medal", 200, level2.first, level2.second),
            AchievementSpec("level3_done", "ES6+ & Engine Master", "Finish every lesson in Level 3.", "medal", 250, level3.first, level3.second),
            AchievementSpec("level4_done", "Production Developer", "Finish every lesson in Level 4.", "medal", 250, level4.first, level4.second),
            AchievementSpec("all_lessons", "JS Academy Legend", "Complete every lesson in the entire curriculum.", "crown", 500, completedLessons, totalLessons)
        )

        return defs.map { spec ->
            val unlocked = spec.current >= spec.target || existingUnlocks.containsKey(spec.id)
            Achievement(
                id = spec.id,
                title = spec.title,
                description = spec.description,
                iconKey = spec.iconKey,
                xpBonus = spec.xpBonus,
                unlocked = unlocked,
                unlockedAtEpochMs = existingUnlocks[spec.id],
                progressCurrent = spec.current.coerceAtMost(spec.target),
                progressTarget = spec.target
            )
        }
    }

    fun evaluateCertificates(
        modules: List<CurriculumModule>,
        lessonProgress: Map<String, LessonProgress>,
        quizAttempts: List<QuizAttempt>,
        existingIssues: Map<String, Pair<String, Long>>
    ): List<Certificate> {
        val passedModules = quizAttempts.filter { it.passed }.map { it.moduleId }.toSet()

        fun buildCert(
            id: String,
            title: String,
            subtitle: String,
            levelNumber: Int?
        ): Certificate {
            val targetModules = if (levelNumber != null) {
                modules.filter { it.level == levelNumber }
            } else {
                modules
            }
            val totalReq = targetModules.size.coerceAtLeast(1)
            val doneCount = targetModules.count { mod ->
                val allLessonsDone = mod.lessons.isNotEmpty() && mod.lessons.all { lessonProgress[it.id]?.completed == true }
                allLessonsDone && (mod.moduleQuiz.isEmpty() || mod.id in passedModules)
            }
            val existing = existingIssues[id]
            val unlocked = existing != null || (targetModules.isNotEmpty() && doneCount >= totalReq)
            val code = existing?.first ?: "JSA-${id.uppercase().take(4)}-${(targetModules.size * 731 + 1024)}"
            return Certificate(
                id = id,
                title = title,
                subtitle = subtitle,
                levelNumber = levelNumber,
                certificateCode = code,
                unlocked = unlocked,
                issuedAtEpochMs = existing?.second,
                requiredCount = totalReq,
                completedCount = doneCount
            )
        }

        return listOf(
            buildCert("cert_lvl1", "JavaScript Fundamentals", "Completed Modules 1–8 lessons & quizzes", 1),
            buildCert("cert_lvl2", "Intermediate JavaScript", "Completed Modules 9–14 lessons & quizzes", 2),
            buildCert("cert_lvl3", "Advanced JavaScript & ES6+", "Completed Modules 15–19 lessons & quizzes", 3),
            buildCert("cert_lvl4", "Professional JS Developer", "Completed Modules 20–22 lessons & quizzes", 4),
            buildCert("cert_master", "JS Academy Master Certificate", "Completed all 22 modules and assessments", null)
        )
    }

    private data class AchievementSpec(
        val id: String,
        val title: String,
        val description: String,
        val iconKey: String,
        val xpBonus: Int,
        val current: Int,
        val target: Int
    )
}
