package com.proquiz.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proquiz.data.model.QuizAttempt
import com.proquiz.data.model.QuizStatistics
import com.proquiz.data.model.QuizWithQuestions
import com.proquiz.data.repository.QuizRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuizDetailViewModel @Inject constructor(
    private val quizRepository: QuizRepository
) : ViewModel() {

    private val _quizId = MutableStateFlow<Int?>(null)

    private val _quizWithQuestions = MutableStateFlow<QuizWithQuestions?>(null)
    val quizWithQuestions = _quizWithQuestions.asStateFlow()

    private val _statistics = MutableStateFlow<QuizStatistics?>(null)
    val statistics = _statistics.asStateFlow()

    val attempts = _quizId
        .filterNotNull()
        .flatMapLatest { quizId ->
            quizRepository.getAttemptsForQuiz(quizId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    fun setQuizId(quizId: Int) {
        _quizId.value = quizId
        loadQuizDetails(quizId)
    }

    private fun loadQuizDetails(quizId: Int) {
        viewModelScope.launch {
            val quizData = quizRepository.getQuizWithQuestions(quizId)
            _quizWithQuestions.value = quizData

            val stats = quizRepository.getQuizStatistics(quizId)
            _statistics.value = stats
        }
    }

    fun refreshStatistics() {
        _quizId.value?.let { quizId ->
            viewModelScope.launch {
                val stats = quizRepository.getQuizStatistics(quizId)
                _statistics.value = stats
            }
        }
    }
}
