package au.edu.jcu.assessment.quizapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import au.edu.jcu.assessment.quizapp.data.repository.QuizRepository
import au.edu.jcu.assessment.quizapp.domain.logic.QuizScorer
import au.edu.jcu.assessment.quizapp.domain.model.QuizResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StatsUiState(
    val results: List<QuizResult> = emptyList(),
    val totalAnswered: Int = 0,
    val totalCorrect: Int = 0,
    val overallPercentage: Int = 0,
    val bestPercentage: Int = 0
)

class StatsViewModel(private val repository: QuizRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeResults().collect { results ->
                val totalAnswered = results.sumOf { it.total }
                val totalCorrect = results.sumOf { it.correct }
                _uiState.value = StatsUiState(
                    results = results,
                    totalAnswered = totalAnswered,
                    totalCorrect = totalCorrect,
                    overallPercentage = QuizScorer.percentage(totalCorrect, totalAnswered),
                    bestPercentage = results.maxOfOrNull { it.percentage } ?: 0
                )
            }
        }
    }

    class Factory(private val repository: QuizRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            StatsViewModel(repository) as T
    }
}
