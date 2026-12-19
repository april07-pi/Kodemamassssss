package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfile::class,
        Lesson::class,
        LessonStep::class,
        QuizQuestion::class,
        UserProgress::class,
        BuildProject::class,
        CodingChallenge::class,
        DiscussionPost::class,
        MentorChat::class,
        PersonEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun lessonDao(): LessonDao
    abstract fun lessonStepDao(): LessonStepDao
    abstract fun quizDao(): QuizDao
    abstract fun progressDao(): ProgressDao
    abstract fun buildProjectDao(): BuildProjectDao
    abstract fun challengeDao(): ChallengeDao
    abstract fun discussionDao(): DiscussionDao
    abstract fun chatDao(): ChatDao
    abstract fun personDao(): PersonDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Non-destructive migration from schema version 1 to version 2.
         * Preserves all existing learner profiles, progress, builds, and discussions
         * while ensuring newly introduced tables and columns exist with safe defaults.
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_profiles` (
                        `id` INTEGER NOT NULL,
                        `name` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `role` TEXT NOT NULL,
                        `xp` INTEGER NOT NULL,
                        `streak` INTEGER NOT NULL,
                        `isPremium` INTEGER NOT NULL,
                        `completedLessonsCount` INTEGER NOT NULL,
                        `currentCourseTitle` TEXT NOT NULL,
                        `dataSavingMode` INTEGER NOT NULL,
                        `hasDownloadedOffline` INTEGER NOT NULL,
                        `languageCode` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `lessons` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `difficulty` TEXT NOT NULL,
                        `durationMinutes` INTEGER NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `isDownloaded` INTEGER NOT NULL,
                        `isUnlocked` INTEGER NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        `courseId` TEXT NOT NULL,
                        `titleLocalized` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `lesson_steps` (
                        `id` TEXT NOT NULL,
                        `lessonId` TEXT NOT NULL,
                        `stepNumber` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `codeSnippet` TEXT NOT NULL,
                        `language` TEXT NOT NULL,
                        `taskInstruction` TEXT NOT NULL,
                        `expectedOutput` TEXT NOT NULL,
                        `hintsJson` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quiz_questions` (
                        `id` TEXT NOT NULL,
                        `lessonId` TEXT NOT NULL,
                        `question` TEXT NOT NULL,
                        `questionLocalized` TEXT NOT NULL,
                        `optionA` TEXT NOT NULL,
                        `optionB` TEXT NOT NULL,
                        `optionC` TEXT NOT NULL,
                        `optionD` TEXT NOT NULL,
                        `correctAnswerIndex` INTEGER NOT NULL,
                        `explanation` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `user_progress` (
                        `id` TEXT NOT NULL,
                        `lessonId` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `score` INTEGER NOT NULL,
                        `completedAtTimestamp` INTEGER NOT NULL,
                        `lastCodeSaved` TEXT NOT NULL,
                        `currentStepIndex` INTEGER NOT NULL,
                        `quizCompleted` INTEGER NOT NULL,
                        `lastUpdated` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `build_projects` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `language` TEXT NOT NULL,
                        `code` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `isTemplate` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `coding_challenges` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `task` TEXT NOT NULL,
                        `starterCode` TEXT NOT NULL,
                        `expectedOutput` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `difficulty` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `discussion_posts` (
                        `id` TEXT NOT NULL,
                        `author` TEXT NOT NULL,
                        `role` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL,
                        `likes` INTEGER NOT NULL,
                        `commentCount` INTEGER NOT NULL,
                        `languageCode` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mentor_chats` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `isAi` INTEGER NOT NULL,
                        `isUser` INTEGER NOT NULL,
                        `messageText` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `people` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `email` TEXT NOT NULL,
                        `role` TEXT NOT NULL,
                        `townshipOrCity` TEXT NOT NULL,
                        `province` TEXT NOT NULL,
                        `primaryLanguage` TEXT NOT NULL,
                        `bio` TEXT NOT NULL,
                        `skills` TEXT NOT NULL,
                        `isMentorAvailable` INTEGER NOT NULL,
                        `xp` INTEGER NOT NULL,
                        `streak` INTEGER NOT NULL,
                        `badge` TEXT NOT NULL,
                        `lastActive` INTEGER NOT NULL,
                        `isVerified` INTEGER NOT NULL,
                        `isFavorite` INTEGER NOT NULL,
                        `syncedWithFirebase` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )

                // Backfill any columns that may have been absent in older v1 installations.
                addColumnIfMissing(db, "user_profiles", "languageCode", "TEXT NOT NULL DEFAULT 'en'")
                addColumnIfMissing(db, "lessons", "courseId", "TEXT NOT NULL DEFAULT 'web_dev'")
                addColumnIfMissing(db, "lessons", "titleLocalized", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "lesson_steps", "hintsJson", "TEXT NOT NULL DEFAULT '[]'")
                addColumnIfMissing(db, "quiz_questions", "questionLocalized", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "quiz_questions", "explanation", "TEXT NOT NULL DEFAULT ''")
                addColumnIfMissing(db, "user_progress", "currentStepIndex", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "user_progress", "quizCompleted", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "user_progress", "lastUpdated", "INTEGER NOT NULL DEFAULT 0")
                addColumnIfMissing(db, "discussion_posts", "languageCode", "TEXT NOT NULL DEFAULT 'en'")
            }

            private fun addColumnIfMissing(
                db: SupportSQLiteDatabase,
                tableName: String,
                columnName: String,
                columnDefinition: String
            ) {
                val existingColumns = mutableSetOf<String>()
                db.query("PRAGMA table_info(`$tableName`)").use { cursor ->
                    val nameIndex = cursor.getColumnIndex("name")
                    while (cursor.moveToNext()) {
                        if (nameIndex >= 0) {
                            existingColumns.add(cursor.getString(nameIndex))
                        }
                    }
                }
                if (columnName !in existingColumns) {
                    db.execSQL("ALTER TABLE `$tableName` ADD COLUMN `$columnName` $columnDefinition")
                }
            }
        }

        val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2)

        fun getDatabase(context: Context): AppDatabase = getInstance(context)

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kodemamas_db"
                ).addMigrations(*ALL_MIGRATIONS)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
