package com.proquiz.data.repository

import com.proquiz.data.db.*
import com.proquiz.data.model.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuizRepository @Inject constructor(
    private val quizDao: QuizDao,
    private val questionDao: QuestionDao,
    private val userAnswerDao: UserAnswerDao,
    private val quizAttemptDao: QuizAttemptDao
) {
    // Quiz Operations
    fun getAllQuizzes(): Flow<List<Quiz>> = quizDao.getAllQuizzes()

    fun getQuizzesByCategory(category: String): Flow<List<Quiz>> = 
        quizDao.getQuizzesByCategory(category)

    fun getAllCategories(): Flow<List<String>> = quizDao.getAllCategories()

    suspend fun getQuizById(quizId: Int): Quiz? = quizDao.getQuizById(quizId)

    suspend fun insertQuiz(quiz: Quiz) = quizDao.insertQuiz(quiz)

    suspend fun insertQuizzes(quizzes: List<Quiz>) = quizDao.insertQuizzes(quizzes)

    suspend fun updateQuiz(quiz: Quiz) = quizDao.updateQuiz(quiz)

    suspend fun deleteQuiz(quiz: Quiz) = quizDao.deleteQuiz(quiz)

    // Question Operations
    suspend fun getQuestionsForQuiz(quizId: Int): List<Question> =
        questionDao.getQuestionsForQuiz(quizId)

    suspend fun getQuestionById(questionId: Int): Question? =
        questionDao.getQuestionById(questionId)

    suspend fun insertQuestion(question: Question) = questionDao.insertQuestion(question)

    suspend fun insertQuestions(questions: List<Question>) = 
        questionDao.insertQuestions(questions)

    suspend fun updateQuestion(question: Question) = questionDao.updateQuestion(question)

    suspend fun getQuestionCountForQuiz(quizId: Int): Int =
        questionDao.getQuestionCountForQuiz(quizId)

    // User Answer Operations
    suspend fun insertUserAnswer(userAnswer: UserAnswer) = 
        userAnswerDao.insertUserAnswer(userAnswer)

    suspend fun insertUserAnswers(userAnswers: List<UserAnswer>) =
        userAnswerDao.insertUserAnswers(userAnswers)

    suspend fun getUserAnswersForQuiz(quizId: Int): List<UserAnswer> =
        userAnswerDao.getUserAnswersForQuiz(quizId)

    suspend fun getUserAnswerForQuestion(questionId: Int): UserAnswer? =
        userAnswerDao.getUserAnswerForQuestion(questionId)

    suspend fun updateUserAnswer(userAnswer: UserAnswer) =
        userAnswerDao.updateUserAnswer(userAnswer)

    suspend fun clearAnswersForQuiz(quizId: Int) =
        userAnswerDao.clearAnswersForQuiz(quizId)

    // Quiz Attempt Operations
    fun getAttemptsForQuiz(quizId: Int): Flow<List<QuizAttempt>> =
        quizAttemptDao.getAttemptsForQuiz(quizId)

    suspend fun getLastAttempt(quizId: Int): QuizAttempt? =
        quizAttemptDao.getLastAttempt(quizId)

    suspend fun insertQuizAttempt(quizAttempt: QuizAttempt) =
        quizAttemptDao.insertQuizAttempt(quizAttempt)

    fun getPassedAttempts(quizId: Int): Flow<List<QuizAttempt>> =
        quizAttemptDao.getPassedAttempts(quizId)

    fun getRecentAttempts(quizId: Int, startTime: Long): Flow<List<QuizAttempt>> =
        quizAttemptDao.getRecentAttempts(quizId, startTime)

    // Statistics
    suspend fun getQuizStatistics(quizId: Int): QuizStatistics {
        val totalAttempts = quizAttemptDao.getTotalAttempts(quizId)
        val bestScore = quizAttemptDao.getBestScore(quizId) ?: 0
        val averagePercentage = quizAttemptDao.getAveragePercentage(quizId) ?: 0f
        val passCount = quizAttemptDao.getPassCount(quizId)

        return QuizStatistics(
            totalAttempts = totalAttempts,
            bestScore = bestScore,
            averageScore = averagePercentage,
            totalTimeSaved = 0,
            passCount = passCount,
            failCount = totalAttempts - passCount
        )
    }

    // Complex Operations
    suspend fun getQuizWithQuestions(quizId: Int): QuizWithQuestions? {
        val quiz = getQuizById(quizId) ?: return null
        val questions = getQuestionsForQuiz(quizId)
        return QuizWithQuestions(quiz, questions)
    }

    suspend fun submitQuizAttempt(
        quizId: Int,
        userAnswers: List<UserAnswer>,
        timeTaken: Int
    ): QuizAttempt? {
        val quiz = getQuizById(quizId) ?: return null
        val totalQuestions = quiz.totalQuestions
        val correctAnswers = userAnswers.count { it.isCorrect }
        val score = (correctAnswers * 100) / totalQuestions
        val percentage = score.toFloat()
        val status = if (percentage >= quiz.passingScore) "PASSED" else "FAILED"

        val attempt = QuizAttempt(
            quizId = quizId,
            score = score,
            totalQuestions = totalQuestions,
            correctAnswers = correctAnswers,
            percentage = percentage,
            timeTaken = timeTaken,
            status = status
        )

        insertQuizAttempt(attempt)
        insertUserAnswers(userAnswers)

        return attempt
    }
}
