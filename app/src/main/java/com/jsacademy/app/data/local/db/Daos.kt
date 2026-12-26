package com.jsacademy.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CurriculumDao {
    @Query("SELECT * FROM modules ORDER BY number ASC")
    fun observeModules(): Flow<List<ModuleEntity>>

    @Query("SELECT * FROM modules ORDER BY number ASC")
    suspend fun getAllModules(): List<ModuleEntity>

    @Query("SELECT * FROM modules WHERE id = :moduleId")
    fun observeModule(moduleId: String): Flow<ModuleEntity?>

    @Query("SELECT * FROM lessons WHERE moduleId = :moduleId ORDER BY orderIndex ASC")
    fun observeLessonsForModule(moduleId: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons ORDER BY moduleId ASC, orderIndex ASC")
    fun observeAllLessons(): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons ORDER BY moduleId ASC, orderIndex ASC")
    suspend fun getAllLessons(): List<LessonEntity>

    @Query("SELECT * FROM lessons WHERE id = :lessonId")
    fun observeLesson(lessonId: String): Flow<LessonEntity?>

    @Query("SELECT * FROM quiz_questions WHERE moduleId = :moduleId")
    fun observeQuizForModule(moduleId: String): Flow<List<QuizQuestionEntity>>

    @Query("SELECT * FROM quiz_questions")
    suspend fun getAllQuizQuestions(): List<QuizQuestionEntity>

    @Query("SELECT * FROM challenges ORDER BY orderIndex ASC")
    fun observeChallenges(): Flow<List<ChallengeEntity>>

    @Query("SELECT * FROM challenges ORDER BY orderIndex ASC")
    suspend fun getAllChallenges(): List<ChallengeEntity>

    @Query("SELECT * FROM challenges WHERE id = :challengeId")
    fun observeChallenge(challengeId: String): Flow<ChallengeEntity?>

    @Query("SELECT * FROM projects ORDER BY orderIndex ASC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects ORDER BY orderIndex ASC")
    suspend fun getAllProjects(): List<ProjectEntity>

    @Query("SELECT * FROM projects WHERE id = :projectId")
    fun observeProject(projectId: String): Flow<ProjectEntity?>

    @Query("SELECT * FROM reference_entries ORDER BY title ASC")
    fun observeReferenceEntries(): Flow<List<ReferenceEntity>>

    @Query("SELECT * FROM reference_entries ORDER BY title ASC")
    suspend fun getAllReferenceEntries(): List<ReferenceEntity>

    @Query("SELECT COUNT(*) FROM modules")
    suspend fun countModules(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModules(items: List<ModuleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(items: List<LessonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizQuestions(items: List<QuizQuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenges(items: List<ChallengeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(items: List<ProjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReferenceEntries(items: List<ReferenceEntity>)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM lesson_progress")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun getLessonProgress(lessonId: String): LessonProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessonProgress(entity: LessonProgressEntity)

    @Query("SELECT * FROM quiz_attempts ORDER BY completedAtEpochMs DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Query("SELECT * FROM quiz_attempts WHERE moduleId = :moduleId AND passed = 1 LIMIT 1")
    suspend fun getPassedAttemptForModule(moduleId: String): QuizAttemptEntity?

    @Insert
    suspend fun insertQuizAttempt(entity: QuizAttemptEntity)

    @Query("SELECT * FROM challenge_submissions")
    fun observeChallengeSubmissions(): Flow<List<ChallengeSubmissionEntity>>

    @Query("SELECT * FROM challenge_submissions WHERE challengeId = :challengeId")
    suspend fun getChallengeSubmission(challengeId: String): ChallengeSubmissionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChallengeSubmission(entity: ChallengeSubmissionEntity)

    @Query("SELECT * FROM project_progress")
    fun observeProjectProgress(): Flow<List<ProjectProgressEntity>>

    @Query("SELECT * FROM project_progress WHERE projectId = :projectId")
    suspend fun getProjectProgress(projectId: String): ProjectProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProjectProgress(entity: ProjectProgressEntity)

    @Query("SELECT * FROM bookmarks ORDER BY createdAtEpochMs DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE itemId = :itemId")
    suspend fun getBookmark(itemId: String): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(entity: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE itemId = :itemId")
    suspend fun deleteBookmark(itemId: String)

    @Query("SELECT * FROM activity_log ORDER BY timestampEpochMs DESC")
    fun observeActivityLog(): Flow<List<ActivityLogEntity>>

    @Query("SELECT * FROM activity_log WHERE category = 'daily' AND dateKey = :dateKey LIMIT 1")
    suspend fun getDailyBonusForDate(dateKey: String): ActivityLogEntity?

    @Insert
    suspend fun insertActivity(entity: ActivityLogEntity)

    @Query("SELECT * FROM achievement_unlocks")
    fun observeAchievementUnlocks(): Flow<List<AchievementUnlockEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievementUnlock(entity: AchievementUnlockEntity)

    @Query("SELECT * FROM certificate_issues")
    fun observeCertificateIssues(): Flow<List<CertificateIssueEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCertificateIssue(entity: CertificateIssueEntity)

    @Query("SELECT * FROM playground_snippets ORDER BY updatedAtEpochMs DESC")
    fun observeSnippets(): Flow<List<PlaygroundSnippetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSnippet(entity: PlaygroundSnippetEntity): Long

    @Query("DELETE FROM playground_snippets WHERE id = :id")
    suspend fun deleteSnippet(id: Long)

    @Query("DELETE FROM lesson_progress")
    suspend fun clearLessonProgress()

    @Query("DELETE FROM quiz_attempts")
    suspend fun clearQuizAttempts()

    @Query("DELETE FROM challenge_submissions")
    suspend fun clearChallengeSubmissions()

    @Query("DELETE FROM project_progress")
    suspend fun clearProjectProgress()

    @Query("DELETE FROM activity_log")
    suspend fun clearActivityLog()

    @Query("DELETE FROM achievement_unlocks")
    suspend fun clearAchievementUnlocks()

    @Query("DELETE FROM certificate_issues")
    suspend fun clearCertificateIssues()
}
