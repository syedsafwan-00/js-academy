package com.jsacademy.app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ModuleEntity::class,
        LessonEntity::class,
        QuizQuestionEntity::class,
        ChallengeEntity::class,
        ProjectEntity::class,
        ReferenceEntity::class,
        LessonProgressEntity::class,
        QuizAttemptEntity::class,
        ChallengeSubmissionEntity::class,
        ProjectProgressEntity::class,
        BookmarkEntity::class,
        ActivityLogEntity::class,
        AchievementUnlockEntity::class,
        CertificateIssueEntity::class,
        PlaygroundSnippetEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class JSAcademyDatabase : RoomDatabase() {
    abstract fun curriculumDao(): CurriculumDao
    abstract fun progressDao(): ProgressDao

    companion object {
        private const val DB_NAME = "jsacademy.db"

        fun create(context: Context): JSAcademyDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                JSAcademyDatabase::class.java,
                DB_NAME
            )
                .fallbackToDestructiveMigration(dropAllTables = false)
                .build()
        }
    }
}
