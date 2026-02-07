package com.proquiz.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proquiz.data.model.Question
import com.proquiz.data.model.UserAnswer
import com.proquiz.data.repository.QuizRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuizTakingViewModel @Inject constructor(
    private val quizRepository: QuizRepository
) : ViewModel() {

    private val _questions = MutableStateFlow<List<Question>>(emptyList())
    val questions: StateFlow<List<Question>> = _questions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _selectedAnswers = MutableStateFlow<Map<Int, String>>(emptyMap())
    val selectedAnswers: StateFlow<Map<Int, String>> = _selectedAnswers.asStateFlow()

    private val _timeRemaining = MutableStateFlow(0)
    val timeRemaining: StateFlow<Int> = _timeRemaining.asStateFlow()

    private val _isQuizCompleted = MutableStateFlow(false)
    val isQuizCompleted: StateFlow<Boolean> = _isQuizCompleted.asStateFlow()

    private var quizId: Int = 0
    private var totalTime: Int = 0

    fun initializeQuiz(quizId: Int) {
        this.quizId = quizId
        viewModelScope.launch {
            val questionsData = quizRepository.getQuestionsForQuiz(quizId)
            _questions.value = questionsData

            val quiz = quizRepository.getQuizById(quizId)
            if (quiz != null) {
                totalTime = quiz.duration
                _timeRemaining.value = totalTime
            }
        }
    }

    fun selectAnswer(questionId: Int, answer: String) {
        val currentAnswers = _selectedAnswers.value.toMutableMap()
        currentAnswers[questionId] = answer
        _selectedAnswers.value = currentAnswers
    }

    fun nextQuestion() {
        if (_currentQuestionIndex.value < _questions.value.size - 1) {
            _currentQuestionIndex.value += 1
        }
    }

    fun previousQuestion() {
        if (_currentQuestionIndex.value > 0) {
            _currentQuestionIndex.value -= 1
        }
    }

    fun goToQuestion(index: Int) {
        if (index >= 0 && index < _questions.value.size) {
            _currentQuestionIndex.value = index
        }
    }

    fun updateTimeRemaining(seconds: Int) {
        _timeRemaining.value = seconds
        if (seconds <= 0) {
            submitQuiz()
        }
    }

    fun isAnswered(questionId: Int): Boolean {
        return _selectedAnswers.value.containsKey(questionId)
    }

    suspend fun submitQuiz(): Map<String, Any>? {
        val quiz = quizRepository.getQuizById(quizId) ?: return null
        val questions = _questions.value

        val userAnswers = _selectedAnswers.value.map { (questionId, selectedAnswer) ->
            val question = questions.find { it.id == questionId } ?: return@map null
            val isCorrect = question.correctAnswer == selectedAnswer

            UserAnswer(
                quizId = quizId,
                questionId = questionId,
                selectedAnswer = selectedAnswer,
                isCorrect = isCorrect,
                timeSpent = 0
            )
        }.filterNotNull()

        val timeTaken = totalTime - _timeRemaining.value
        val attempt = quizRepository.submitQuizAttempt(quizId, userAnswers, timeTaken)
        
        _isQuizCompleted.value = true

        return if (attempt != null) {
            mapOf(
                "score" to attempt.score,
                "correctAnswers" to attempt.correctAnswers,
                "totalQuestions" to attempt.totalQuestions,
                "percentage" to attempt.percentage,
                "timeTaken" to attempt.timeTaken,
                "status" to attempt.status,
                "attemptId" to attempt.id
            )
        } else {
            null
        }
    }

    fun getCurrentQuestion(): Question? {
        val index = _currentQuestionIndex.value
        return if (index >= 0 && index < _questions.value.size) {
            _questions.value[index]
        } else {
            null
        }
    }

    fun getProgressPercentage(): Int {
        return if (_questions.value.isEmpty()) {
            0
        } else {
            ((_currentQuestionIndex.value + 1) * 100) / _questions.value.size
        }
    }
}
