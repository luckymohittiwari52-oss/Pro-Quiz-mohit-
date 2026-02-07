# Pro Quiz - API Documentation

## Overview

This document provides detailed API reference for the Pro Quiz Android application. All APIs are organized by module and layer.

## Table of Contents

1. [Repository API](#repository-api)
2. [ViewModel API](#viewmodel-api)
3. [Database API](#database-api)
4. [Entity Models](#entity-models)
5. [Utility Functions](#utility-functions)
6. [Constants](#constants)

---

## Repository API

### QuizRepository

Central data access point for all quiz-related operations.

#### Quiz Operations

##### Insert Operations

```kotlin
// Insert single quiz
suspend fun insertQuiz(quiz: Quiz)

// Insert multiple quizzes
suspend fun insertQuizzes(quizzes: List<Quiz>)

// Example
viewModelScope.launch {
    val newQuiz = Quiz(
        id = 1,
        title = "Kotlin Basics",
        description = "Learn Kotlin fundamentals",
        category = "Programming",
        difficulty = "EASY",
        totalQuestions = 10,
        duration = 600,
        passingScore = 60
    )
    quizRepository.insertQuiz(newQuiz)
}
```

##### Retrieval Operations

```kotlin
// Get all active quizzes
fun getAllQuizzes(): Flow<List<Quiz>>

// Get quiz by ID
suspend fun getQuizById(quizId: Int): Quiz?

// Get quizzes by category
fun getQuizzesByCategory(category: String): Flow<List<Quiz>>

// Get all categories
fun getAllCategories(): Flow<List<String>>

// Example
viewModelScope.launch {
    quizRepository.getAllQuizzes().collect { quizzes ->
        updateUI(quizzes)
    }
}
```

#### Question Operations

##### Insert Operations

```kotlin
// Insert single question
suspend fun insertQuestion(question: Question)

// Insert multiple questions
suspend fun insertQuestions(questions: List<Question>)

// Example
val question = Question(
    id = 1,
    quizId = 1,
    questionText = "What is Kotlin?",
    optionA = "Programming Language",
    optionB = "Framework",
    optionC = "Library",
    optionD = "Database",
    correctAnswer = "A",
    explanation = "Kotlin is a modern programming language",
    orderIndex = 0
)
quizRepository.insertQuestion(question)
```

##### Retrieval Operations

```kotlin
// Get all questions for a quiz
suspend fun getQuestionsForQuiz(quizId: Int): List<Question>

// Get specific question
suspend fun getQuestionById(questionId: Int): Question?

// Get question count
suspend fun getQuestionCountForQuiz(quizId: Int): Int

// Example
val questions = quizRepository.getQuestionsForQuiz(quizId = 1)
```

#### User Answer Operations

```kotlin
// Record user answer
suspend fun insertUserAnswer(userAnswer: UserAnswer)

// Record multiple answers
suspend fun insertUserAnswers(userAnswers: List<UserAnswer>)

// Get answers for quiz
suspend fun getUserAnswersForQuiz(quizId: Int): List<UserAnswer>

// Update answer
suspend fun updateUserAnswer(userAnswer: UserAnswer)

// Clear answers
suspend fun clearAnswersForQuiz(quizId: Int)
```

#### Quiz Attempt Operations

```kotlin
// Record attempt
suspend fun insertQuizAttempt(quizAttempt: QuizAttempt)

// Get attempt history
fun getAttemptsForQuiz(quizId: Int): Flow<List<QuizAttempt>>

// Get last attempt
suspend fun getLastAttempt(quizId: Int): QuizAttempt?

// Get passed attempts
fun getPassedAttempts(quizId: Int): Flow<List<QuizAttempt>>

// Get recent attempts
fun getRecentAttempts(quizId: Int, startTime: Long): Flow<List<QuizAttempt>>
```

#### Statistics Operations

```kotlin
// Get comprehensive statistics
suspend fun getQuizStatistics(quizId: Int): QuizStatistics

// Returns
data class QuizStatistics(
    val totalAttempts: Int,
    val bestScore: Int,
    val averageScore: Float,
    val passCount: Int,
    val failCount: Int,
    val totalTimeSaved: Int
)

// Example
viewModelScope.launch {
    val stats = quizRepository.getQuizStatistics(quizId = 1)
    println("Best Score: ${stats.bestScore}%")
    println("Pass Rate: ${stats.passCount}/${stats.totalAttempts}")
}
```

#### Complex Operations

```kotlin
// Get quiz with questions
suspend fun getQuizWithQuestions(quizId: Int): QuizWithQuestions?

// Submit complete quiz attempt
suspend fun submitQuizAttempt(
    quizId: Int,
    userAnswers: List<UserAnswer>,
    timeTaken: Int
): QuizAttempt?

// Example
val userAnswers = listOf(
    UserAnswer(quizId = 1, questionId = 1, selectedAnswer = "A", isCorrect = true),
    UserAnswer(quizId = 1, questionId = 2, selectedAnswer = "B", isCorrect = false)
)
val attempt = quizRepository.submitQuizAttempt(
    quizId = 1,
    userAnswers = userAnswers,
    timeTaken = 300 // 5 minutes
)
```

---

## ViewModel API

### QuizListViewModel

Manages quiz listing, search, and filtering.

```kotlin
class QuizListViewModel @Inject constructor(
    private val quizRepository: QuizRepository
) : ViewModel()
```

#### Properties

```kotlin
// Categories flow
val categories: StateFlow<List<String>>

// Filtered quizzes
val quizzes: StateFlow<List<Quiz>>

// Current search query
val searchQuery: StateFlow<String>

// Current category filter
val selectedCategory: StateFlow<String?>
```

#### Methods

```kotlin
// Update search query
fun updateSearchQuery(query: String)

// Select category filter
fun selectCategory(category: String?)

// Example usage
viewModel.updateSearchQuery("kotlin")
viewModel.selectCategory("Programming")

lifecycleScope.launch {
    viewModel.quizzes.collect { quizzes ->
        adapter.submitList(quizzes)
    }
}
```

### QuizDetailViewModel

Manages quiz details and statistics.

```kotlin
class QuizDetailViewModel @Inject constructor(
    private val quizRepository: QuizRepository
) : ViewModel()
```

#### Properties

```kotlin
val quizWithQuestions: StateFlow<QuizWithQuestions?>
val statistics: StateFlow<QuizStatistics?>
val attempts: StateFlow<List<QuizAttempt>>
```

#### Methods

```kotlin
fun setQuizId(quizId: Int)
fun refreshStatistics()

// Example usage
viewModel.setQuizId(1)

lifecycleScope.launch {
    viewModel.statistics.collect { stats ->
        bestScoreText.text = "${stats?.bestScore}%"
        avgScoreText.text = String.format("%.1f%%", stats?.averageScore ?: 0f)
    }
}
```

### QuizTakingViewModel

Manages quiz taking state and submission.

```kotlin
class QuizTakingViewModel @Inject constructor(
    private val quizRepository: QuizRepository
) : ViewModel()
```

#### Properties

```kotlin
val questions: StateFlow<List<Question>>
val currentQuestionIndex: StateFlow<Int>
val selectedAnswers: StateFlow<Map<Int, String>>
val timeRemaining: StateFlow<Int>
val isQuizCompleted: StateFlow<Boolean>
```

#### Methods

```kotlin
fun initializeQuiz(quizId: Int)
fun selectAnswer(questionId: Int, answer: String)
fun nextQuestion()
fun previousQuestion()
fun goToQuestion(index: Int)
fun updateTimeRemaining(seconds: Int)
fun isAnswered(questionId: Int): Boolean
suspend fun submitQuiz(): Map<String, Any>?
fun getCurrentQuestion(): Question?
fun getProgressPercentage(): Int

// Example usage
viewModel.initializeQuiz(quizId)

lifecycleScope.launch {
    viewModel.currentQuestionIndex.collect { index ->
        val question = viewModel.getCurrentQuestion()
        questionText.text = question?.questionText
    }
}

// Answer selection
viewModel.selectAnswer(questionId = 1, answer = "A")

// Submit quiz
lifecycleScope.launch {
    val result = viewModel.submitQuiz()
    val score = result?.get("score") as Int
    val percentage = result?.get("percentage") as Float
}
```

---

## Database API

### QuizDatabase

Main Room database instance.

```kotlin
@Database(
    entities = [Quiz::class, Question::class, UserAnswer::class, QuizAttempt::class],
    version = 1,
    exportSchema = false
)
abstract class QuizDatabase : RoomDatabase() {
    abstract fun quizDao(): QuizDao
    abstract fun questionDao(): QuestionDao
    abstract fun userAnswerDao(): UserAnswerDao
    abstract fun quizAttemptDao(): QuizAttemptDao
    
    companion object {
        fun getDatabase(context: Context): QuizDatabase
    }
}
```

### DAO Interfaces

#### QuizDao

```kotlin
@Dao
interface QuizDao {
    @Insert
    suspend fun insertQuiz(quiz: Quiz)
    
    @Insert
    suspend fun insertQuizzes(quizzes: List<Quiz>)
    
    @Query("SELECT * FROM quizzes WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getAllQuizzes(): Flow<List<Quiz>>
    
    @Query("SELECT * FROM quizzes WHERE id = :quizId")
    suspend fun getQuizById(quizId: Int): Quiz?
    
    @Query("SELECT * FROM quizzes WHERE category = :category AND isActive = 1")
    fun getQuizzesByCategory(category: String): Flow<List<Quiz>>
    
    @Query("SELECT DISTINCT category FROM quizzes WHERE isActive = 1")
    fun getAllCategories(): Flow<List<String>>
    
    @Update
    suspend fun updateQuiz(quiz: Quiz)
    
    @Delete
    suspend fun deleteQuiz(quiz: Quiz)
}
```

#### QuestionDao

```kotlin
@Dao
interface QuestionDao {
    @Insert
    suspend fun insertQuestion(question: Question)
    
    @Insert
    suspend fun insertQuestions(questions: List<Question>)
    
    @Query("SELECT * FROM questions WHERE quizId = :quizId ORDER BY orderIndex")
    suspend fun getQuestionsForQuiz(quizId: Int): List<Question>
    
    @Query("SELECT COUNT(*) FROM questions WHERE quizId = :quizId")
    suspend fun getQuestionCountForQuiz(quizId: Int): Int
}
```

---

## Entity Models

### Quiz

```kotlin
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
```

### Question

```kotlin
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
```

### UserAnswer

```kotlin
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
```

### QuizAttempt

```kotlin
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
```

---

## Utility Functions

### Constants

```kotlin
object Constants {
    const val DIFFICULTY_EASY = "EASY"
    const val DIFFICULTY_MEDIUM = "MEDIUM"
    const val DIFFICULTY_HARD = "HARD"
    
    const val STATUS_PASSED = "PASSED"
    const val STATUS_FAILED = "FAILED"
}
```

### TimeFormatter

```kotlin
object TimeFormatter {
    // Convert seconds to MM:SS format
    fun secondsToTimeString(seconds: Int): String
    
    // Convert seconds to minutes
    fun secondsToMinutes(seconds: Int): String
    
    // Format timestamp to readable date
    fun getReadableDate(timestamp: Long): String
}
```

### ValidationHelper

```kotlin
object ValidationHelper {
    fun isValidQuiz(title: String, description: String): Boolean
    fun isValidAnswer(answer: String): Boolean
}
```

---

## Example Implementation

### Complete Quiz Taking Flow

```kotlin
class QuizTakingActivity : AppCompatActivity() {
    private val viewModel: QuizTakingViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize quiz
        val quizId = intent.getIntExtra("quizId", -1)
        viewModel.initializeQuiz(quizId)
        
        // Start timer
        startQuizTimer()
        
        // Observe questions
        lifecycleScope.launch {
            viewModel.currentQuestionIndex.collect { index ->
                val question = viewModel.getCurrentQuestion()
                displayQuestion(question)
            }
        }
        
        // Handle answer selection
        binding.optionsRecyclerView.setOnItemClickListener { answer ->
            viewModel.selectAnswer(viewModel.getCurrentQuestion()!!.id, answer)
        }
        
        // Handle submission
        binding.submitButton.setOnClickListener {
            lifecycleScope.launch {
                val result = viewModel.submitQuiz()
                showResults(result)
            }
        }
    }
    
    private fun startQuizTimer() {
        // Timer logic
        object : CountDownTimer(duration * 1000L, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = (millisUntilFinished / 1000).toInt()
                viewModel.updateTimeRemaining(seconds)
            }
            
            override fun onFinish() {
                viewModel.submitQuiz()
            }
        }.start()
    }
}
```

---

**API Documentation Version**: 1.0  
**Last Updated**: February 2026
