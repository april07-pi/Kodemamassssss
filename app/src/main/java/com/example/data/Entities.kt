package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Nokwazi Nobuhle Xaba",
    val email: String = "xabanokwazi008@gmail.com",
    val role: String = "Mama",
    val xp: Int = 0,
    val streak: Int = 0,
    val isPremium: Boolean = true,
    val completedLessonsCount: Int = 0,
    val currentCourseTitle: String = "Web Dev Starter",
    val dataSavingMode: Boolean = false,
    val hasDownloadedOffline: Boolean = false,
    val languageCode: String = "en"
)

@Entity(tableName = "lessons")
data class Lesson(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val difficulty: String,
    val durationMinutes: Int,
    val isCompleted: Boolean = false,
    val isDownloaded: Boolean = true,
    val isUnlocked: Boolean = true,
    val orderIndex: Int = 0,
    val courseId: String = "web_dev",
    val titleLocalized: String = ""
)

@Entity(tableName = "lesson_steps")
data class LessonStep(
    @PrimaryKey val id: String,
    val lessonId: String,
    val stepNumber: Int,
    val title: String,
    val content: String,
    val codeSnippet: String,
    val language: String,
    val taskInstruction: String,
    val expectedOutput: String,
    val hintsJson: String = "[]"
)

@Entity(tableName = "quiz_questions")
data class QuizQuestion(
    @PrimaryKey val id: String,
    val lessonId: String,
    val question: String,
    val questionLocalized: String = "",
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswerIndex: Int = 0,
    val explanation: String = ""
) {
    val correctAnswer: Int get() = correctAnswerIndex
}

@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey val id: String = "",
    val lessonId: String,
    val isCompleted: Boolean = false,
    val score: Int = 0,
    val completedAtTimestamp: Long = System.currentTimeMillis(),
    val lastCodeSaved: String = "",
    val currentStepIndex: Int = 0,
    val quizCompleted: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "build_projects")
data class BuildProject(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val language: String,
    val code: String,
    val description: String,
    val isTemplate: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "coding_challenges")
data class CodingChallenge(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val task: String,
    val starterCode: String,
    val expectedOutput: String,
    val isCompleted: Boolean = false,
    val difficulty: String = "Beginner"
)

@Entity(tableName = "discussion_posts")
data class DiscussionPost(
    @PrimaryKey val id: String,
    val author: String,
    val role: String,
    val content: String,
    val timestamp: Long,
    val likes: Int = 0,
    val commentCount: Int = 0,
    val languageCode: String = "en"
)

@Entity(tableName = "mentor_chats")
data class MentorChat(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isAi: Boolean,
    val isUser: Boolean,
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "people")
data class PersonEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String = "",
    val role: String = "Mama in Tech",
    val townshipOrCity: String = "Bloemfontein Hub",
    val province: String = "Free State",
    val primaryLanguage: String = "en",
    val bio: String = "",
    val skills: String = "",
    val isMentorAvailable: Boolean = false,
    val xp: Int = 0,
    val streak: Int = 0,
    val badge: String = "Township Learner ⭐",
    val lastActive: Long = System.currentTimeMillis(),
    val isVerified: Boolean = true,
    val isFavorite: Boolean = false,
    val syncedWithFirebase: Boolean = false
)
