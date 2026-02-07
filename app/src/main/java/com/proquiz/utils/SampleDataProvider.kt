package com.proquiz.utils

import com.proquiz.data.model.Quiz
import com.proquiz.data.model.Question

object SampleDataProvider {
    fun getSampleQuizzes(): List<Quiz> {
        return listOf(
            Quiz(
                id = 1,
                title = "Kotlin Fundamentals",
                description = "Test your knowledge of Kotlin programming language basics",
                category = "Programming",
                difficulty = "EASY",
                totalQuestions = 10,
                duration = 600,
                passingScore = 60
            ),
            Quiz(
                id = 2,
                title = "Android Development",
                description = "Intermediate level Android development quiz",
                category = "Android",
                difficulty = "MEDIUM",
                totalQuestions = 15,
                duration = 900,
                passingScore = 70
            ),
            Quiz(
                id = 3,
                title = "Data Structures & Algorithms",
                description = "Advanced DSA problems and concepts",
                category = "Computer Science",
                difficulty = "HARD",
                totalQuestions = 20,
                duration = 1200,
                passingScore = 75
            ),
            Quiz(
                id = 4,
                title = "Web Development Basics",
                description = "HTML, CSS, and JavaScript fundamentals",
                category = "Web Development",
                difficulty = "EASY",
                totalQuestions = 12,
                duration = 720,
                passingScore = 60
            ),
            Quiz(
                id = 5,
                title = "Database Design",
                description = "SQL and database design patterns",
                category = "Database",
                difficulty = "MEDIUM",
                totalQuestions = 18,
                duration = 1080,
                passingScore = 70
            )
        )
    }

    fun getSampleQuestions(quizId: Int): List<Question> {
        return when (quizId) {
            1 -> getKotlinQuestions()
            2 -> getAndroidQuestions()
            else -> emptyList()
        }
    }

    private fun getKotlinQuestions(): List<Question> {
        return listOf(
            Question(
                id = 1,
                quizId = 1,
                questionText = "What is the keyword to declare a variable that cannot be changed in Kotlin?",
                optionA = "var",
                optionB = "val",
                optionC = "const",
                optionD = "final",
                correctAnswer = "B",
                explanation = "val is used for immutable variables in Kotlin",
                orderIndex = 0
            ),
            Question(
                id = 2,
                quizId = 1,
                questionText = "Which of the following is NOT a primitive type in Kotlin?",
                optionA = "Int",
                optionB = "String",
                optionC = "Boolean",
                optionD = "Double",
                correctAnswer = "B",
                explanation = "String is a class type, not a primitive type in Kotlin",
                orderIndex = 1
            ),
            Question(
                id = 3,
                quizId = 1,
                questionText = "What is the syntax for defining a function in Kotlin?",
                optionA = "function name() {}",
                optionB = "fun name() {}",
                optionC = "def name() {}",
                optionD = "func name() {}",
                correctAnswer = "B",
                explanation = "fun is the keyword used to define functions in Kotlin",
                orderIndex = 2
            )
        )
    }

    private fun getAndroidQuestions(): List<Question> {
        return listOf(
            Question(
                id = 4,
                quizId = 2,
                questionText = "What is the main purpose of an Activity in Android?",
                optionA = "To create background tasks",
                optionB = "To provide a window for user interaction",
                optionC = "To manage database operations",
                optionD = "To handle network requests",
                correctAnswer = "B",
                explanation = "Activity provides a window in which the app draws the UI",
                orderIndex = 0
            ),
            Question(
                id = 5,
                quizId = 2,
                questionText = "Which method is called when an Activity is first created?",
                optionA = "onStart()",
                optionB = "onCreate()",
                optionC = "onResume()",
                optionD = "onAttach()",
                correctAnswer = "B",
                explanation = "onCreate() is called when the activity is first created",
                orderIndex = 1
            )
        )
    }
}
