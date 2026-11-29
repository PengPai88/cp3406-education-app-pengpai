package au.edu.jcu.assessment.quizapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import au.edu.jcu.assessment.quizapp.data.repository.QuizRepository
import au.edu.jcu.assessment.quizapp.domain.model.AppSettings
import au.edu.jcu.assessment.quizapp.domain.model.Question
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
    val isLoading: Boolean = true,
    val questions: List<Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: String? = null,
    val correctCount: Int = 0,
    val finished: Boolean = false,
    val errorMessage: String? = null
)

class QuizViewModel(private val repository: QuizRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    fun startQuiz(settings: AppSettings) {
        fetchJob?.cancel() // 取消旧请求，允许新设置发起请求
        fetchJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, finished = false) }
            try {
                val questions = repository.fetchQuestions(settings)
                if (questions.isEmpty()) {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = "No questions available for this selection.")
                    }
                } else {
                    _uiState.value = QuizUiState(isLoading = false, questions = questions)
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.message ?: "Failed to load quiz")
                }
            }
        }
    }

    fun answer(option: String) {
        val state = _uiState.value
        if (state.selectedOption != null) return
        val question = state.questions.getOrNull(state.currentIndex) ?: return
        val isCorrect = option == question.correctAnswer
        _uiState.update {
            it.copy(
                selectedOption = option,
                correctCount = it.correctCount + if (isCorrect) 1 else 0
            )
        }
    }

    fun next() {
        val state = _uiState.value
        val isLast = state.currentIndex >= state.questions.size - 1
        viewModelScope.launch {
            if (isLast) {
                repository.saveResult(state.questions, state.correctCount)
                _uiState.update { it.copy(finished = true, isLoading = false) }
            } else {
                _uiState.update { it.copy(currentIndex = it.currentIndex + 1, selectedOption = null) }
            }
        }
    }

    fun reset() {
        _uiState.value = QuizUiState()
    }

    class Factory(private val repository: QuizRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            QuizViewModel(repository) as T
    }
}
