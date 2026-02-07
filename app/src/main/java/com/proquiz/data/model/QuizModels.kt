package com.proquiz.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quizzes")
data class Quiz(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val category: String,
    val difficulty: String, // EASY, MEDIUM, HARD
    val totalQuestions: Int,
    val duration: Int, // in seconds
    val passingScore: Int, // percentage
    val imageUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val quizId: Int,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String, // A, B, C, D
    val explanation: String? = null,
    val orderIndex: Int
)

@Entity(tableName = "user_answers")
data class UserAnswer(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val quizId: Int,
    val questionId: Int,
    val selectedAnswer: String,
    val isCorrect: Boolean,
    val timeSpent: Int // in seconds
)

@Entity(tableName = "quiz_attempts")
data class QuizAttempt(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val quizId: Int,
    val score: Int,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val percentage: Float,
    val timeTaken: Int, // in seconds
    val attemptDate: Long = System.currentTimeMillis(),
    val status: String // PASSED, FAILED
)

// Data classes for UI
data class QuizWithQuestions(
    val quiz: Quiz,
    val questions: List<Question>
)

data class QuestionWithAnswer(
    val question: Question,
    val userAnswer: UserAnswer? = null
)

data class QuizStatistics(
    val totalAttempts: Int,
    val bestScore: Int,
    val averageScore: Float,
    val totalTimeSaved: Int,
    val passCount: Int,
    val failCount: Int
)
