package com.jsacademy.app.data.local.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "modules")
data class ModuleEntity(
    @PrimaryKey val id: String,
    val number: Int,
    val level: Int,
    val title: String,
    val subtitle: String,
    val introduction: String,
    val iconKey: String,
    val estimatedMinutes: Int,
    val runtimeEnv: String,
    val topicsCoveredJson: String,
    val keyTakeawaysJson: String
)

@Entity(
    tableName = "lessons",
    foreignKeys = [
        ForeignKey(
            entity = ModuleEntity::class,
            parentColumns = ["id"],
            childColumns = ["moduleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("moduleId")]
)
data class LessonEntity(
    @PrimaryKey val id: String,
    val moduleId: String,
    val orderIndex: Int,
    val title: String,
    val subtitle: String,
    val estimatedMinutes: Int,
    val runtimeEnv: String,
    val lessonJson: String
)

@Entity(
    tableName = "quiz_questions",
    foreignKeys = [
        ForeignKey(
            entity = ModuleEntity::class,
            parentColumns = ["id"],
            childColumns = ["moduleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("moduleId")]
)
data class QuizQuestionEntity(
    @PrimaryKey val id: String,
    val moduleId: String,
    val questionJson: String
)

@Entity(tableName = "challenges")
data class ChallengeEntity(
    @PrimaryKey val id: String,
    val orderIndex: Int,
    val difficulty: String,
    val category: String,
    val moduleId: String,
    val title: String,
    val challengeJson: String
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val orderIndex: Int,
    val difficulty: String,
    val title: String,
    val projectJson: String
)

@Entity(tableName = "reference_entries")
data class ReferenceEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val entryJson: String
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val moduleId: String,
    val completed: Boolean,
    val miniQuizPassed: Boolean,
    val completedAtEpochMs: Long,
    val xpAwarded: Int
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val moduleId: String,
    val score: Int,
    val totalQuestions: Int,
    val passed: Boolean,
    val completedAtEpochMs: Long,
    val incorrectQuestionIdsJson: String,
    val xpAwarded: Int
)

@Entity(tableName = "challenge_submissions")
data class ChallengeSubmissionEntity(
    @PrimaryKey val challengeId: String,
    val solved: Boolean,
    val attempts: Int,
    val lastCode: String,
    val solvedAtEpochMs: Long,
    val xpAwarded: Int
)

@Entity(tableName = "project_progress")
data class ProjectProgressEntity(
    @PrimaryKey val projectId: String,
    val completedTaskIdsJson: String,
    val completed: Boolean,
    val savedCode: String,
    val updatedAtEpochMs: Long,
    val xpAwarded: Int
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val itemId: String,
    val itemType: String, // "lesson", "reference", "challenge", "project"
    val title: String,
    val subtitle: String,
    val createdAtEpochMs: Long
)

@Entity(tableName = "activity_log")
data class ActivityLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val title: String,
    val subtitle: String,
    val category: String, // "lesson", "quiz", "challenge", "project", "daily", "achievement"
    val xpDelta: Int,
    val timestampEpochMs: Long
)

@Entity(tableName = "achievement_unlocks")
data class AchievementUnlockEntity(
    @PrimaryKey val achievementId: String,
    val unlockedAtEpochMs: Long
)

@Entity(tableName = "certificate_issues")
data class CertificateIssueEntity(
    @PrimaryKey val certificateId: String,
    val certificateCode: String,
    val issuedAtEpochMs: Long
)

@Entity(tableName = "playground_snippets")
data class PlaygroundSnippetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val code: String,
    val updatedAtEpochMs: Long
)
