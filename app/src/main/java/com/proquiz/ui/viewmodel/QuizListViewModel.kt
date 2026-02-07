package com.proquiz.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.proquiz.data.model.Quiz
import com.proquiz.data.repository.QuizRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class QuizListViewModel @Inject constructor(
    private val quizRepository: QuizRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    val categories = quizRepository.getAllCategories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    val quizzes = _selectedCategory
        .flatMapLatest { category ->
            if (category == null) {
                quizRepository.getAllQuizzes()
            } else {
                quizRepository.getQuizzesByCategory(category)
            }
        }
        .combine(_searchQuery) { quizzes, query ->
            if (query.isBlank()) {
                quizzes
            } else {
                quizzes.filter { quiz ->
                    quiz.title.contains(query, ignoreCase = true) ||
                    quiz.description.contains(query, ignoreCase = true)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = emptyList()
        )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }
}
