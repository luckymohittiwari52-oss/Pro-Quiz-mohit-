package com.proquiz.utils

import kotlinx.coroutines.delay

object Constants {
    const val DATABASE_NAME = "quiz_database"
    const val QUIZ_TABLE = "quizzes"
    const val QUESTION_TABLE = "questions"
    const val USER_ANSWER_TABLE = "user_answers"
    const val QUIZ_ATTEMPT_TABLE = "quiz_attempts"

    // Quiz Difficulty
    const val DIFFICULTY_EASY = "EASY"
    const val DIFFICULTY_MEDIUM = "MEDIUM"
    const val DIFFICULTY_HARD = "HARD"

    // Quiz Status
    const val STATUS_PASSED = "PASSED"
    const val STATUS_FAILED = "FAILED"

    // Time durations
    const val DEFAULT_QUIZ_DURATION = 1800 // 30 minutes in seconds
}

object TimeFormatter {
    fun secondsToTimeString(seconds: Int): String {
        val minutes = seconds / 60
        val secs = seconds % 60
        return String.format("%02d:%02d", minutes, secs)
    }

    fun secondsToMinutes(seconds: Int): String {
        val minutes = seconds / 60
        return "$minutes min"
    }

    fun getReadableDate(timestamp: Long): String {
        val date = java.util.Date(timestamp)
        val format = java.text.SimpleDateFormat("dd MMM, yyyy HH:mm", java.util.Locale.getDefault())
        return format.format(date)
    }
}

object ValidationHelper {
    fun isValidQuiz(title: String, description: String): Boolean {
        return title.isNotBlank() && description.isNotBlank()
    }

    fun isValidAnswer(answer: String): Boolean {
        return answer in listOf("A", "B", "C", "D")
    }
}
