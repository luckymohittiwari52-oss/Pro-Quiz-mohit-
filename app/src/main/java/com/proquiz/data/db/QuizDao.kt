package com.proquiz.data.db

import androidx.room.*
import com.proquiz.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuiz(quiz: Quiz)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizzes(quizzes: List<Quiz>)

    @Query("SELECT * FROM quizzes WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getAllQuizzes(): Flow<List<Quiz>>

    @Query("SELECT * FROM quizzes WHERE id = :quizId")
    suspend fun getQuizById(quizId: Int): Quiz?

    @Query("SELECT * FROM quizzes WHERE category = :category AND isActive = 1")
    fun getQuizzesByCategory(category: String): Flow<List<Quiz>>

    @Query("SELECT DISTINCT category FROM quizzes WHERE isActive = 1 ORDER BY category")
    fun getAllCategories(): Flow<List<String>>

    @Update
    suspend fun updateQuiz(quiz: Quiz)

    @Delete
    suspend fun deleteQuiz(quiz: Quiz)
}

@Dao
interface QuestionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: Question)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<Question>)

    @Query("SELECT * FROM questions WHERE quizId = :quizId ORDER BY orderIndex")
    suspend fun getQuestionsForQuiz(quizId: Int): List<Question>

    @Query("SELECT * FROM questions WHERE id = :questionId")
    suspend fun getQuestionById(questionId: Int): Question?

    @Query("SELECT COUNT(*) FROM questions WHERE quizId = :quizId")
    suspend fun getQuestionCountForQuiz(quizId: Int): Int

    @Update
    suspend fun updateQuestion(question: Question)

    @Delete
    suspend fun deleteQuestion(question: Question)
}

@Dao
interface UserAnswerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAnswer(userAnswer: UserAnswer)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAnswers(userAnswers: List<UserAnswer>)

    @Query("SELECT * FROM user_answers WHERE quizId = :quizId")
    suspend fun getUserAnswersForQuiz(quizId: Int): List<UserAnswer>

    @Query("SELECT * FROM user_answers WHERE questionId = :questionId")
    suspend fun getUserAnswerForQuestion(questionId: Int): UserAnswer?

    @Query("DELETE FROM user_answers WHERE quizId = :quizId")
    suspend fun clearAnswersForQuiz(quizId: Int)

    @Update
    suspend fun updateUserAnswer(userAnswer: UserAnswer)
}

@Dao
interface QuizAttemptDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(quizAttempt: QuizAttempt)

    @Query("SELECT * FROM quiz_attempts WHERE quizId = :quizId ORDER BY attemptDate DESC")
    fun getAttemptsForQuiz(quizId: Int): Flow<List<QuizAttempt>>

    @Query("SELECT * FROM quiz_attempts WHERE quizId = :quizId ORDER BY attemptDate DESC LIMIT 1")
    suspend fun getLastAttempt(quizId: Int): QuizAttempt?

    @Query("SELECT * FROM quiz_attempts WHERE quizId = :quizId AND status = 'PASSED' ORDER BY attemptDate DESC")
    fun getPassedAttempts(quizId: Int): Flow<List<QuizAttempt>>

    @Query("SELECT COUNT(*) FROM quiz_attempts WHERE quizId = :quizId")
    suspend fun getTotalAttempts(quizId: Int): Int

    @Query("SELECT COUNT(*) FROM quiz_attempts WHERE quizId = :quizId AND status = 'PASSED'")
    suspend fun getPassCount(quizId: Int): Int

    @Query("SELECT MAX(score) FROM quiz_attempts WHERE quizId = :quizId")
    suspend fun getBestScore(quizId: Int): Int?

    @Query("SELECT AVG(percentage) FROM quiz_attempts WHERE quizId = :quizId")
    suspend fun getAveragePercentage(quizId: Int): Float?

    @Query("SELECT * FROM quiz_attempts WHERE quizId = :quizId AND attemptDate >= :startTime ORDER BY attemptDate DESC")
    fun getRecentAttempts(quizId: Int, startTime: Long): Flow<List<QuizAttempt>>

    @Delete
    suspend fun deleteQuizAttempt(quizAttempt: QuizAttempt)
}
