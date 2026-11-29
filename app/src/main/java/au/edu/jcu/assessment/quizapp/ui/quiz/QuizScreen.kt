package au.edu.jcu.assessment.quizapp.ui.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import au.edu.jcu.assessment.quizapp.QuizApplication
import au.edu.jcu.assessment.quizapp.domain.logic.QuizScorer
import au.edu.jcu.assessment.quizapp.ui.theme.Correct
import au.edu.jcu.assessment.quizapp.ui.theme.Navy
import au.edu.jcu.assessment.quizapp.ui.theme.Wrong
import au.edu.jcu.assessment.quizapp.viewmodel.QuizViewModel
import au.edu.jcu.assessment.quizapp.viewmodel.SettingsViewModel

@Composable
fun QuizScreen(
    onBackHome: () -> Unit,
    quizViewModel: QuizViewModel = viewModel(
        factory = QuizViewModel.Factory(
            (LocalContext.current.applicationContext as QuizApplication).container.repository
        )
    ),
    settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(
            (LocalContext.current.applicationContext as QuizApplication).container.repository
        )
    )
) {
    val state by quizViewModel.uiState.collectAsStateWithLifecycle()
    val settings by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val loaded by settingsViewModel.loaded.collectAsStateWithLifecycle()

    LaunchedEffect(loaded, settings.categoryId, settings.difficulty, settings.amount) {
        if (loaded) {
            quizViewModel.startQuiz(settings)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when {
            state.errorMessage != null -> ErrorPanel(
                message = state.errorMessage!!,
                isLoading = state.isLoading,
                onRetry = { quizViewModel.startQuiz(settings) },
                onBack = onBackHome
            )

            state.finished -> ResultPanel(
                correct = state.correctCount,
                total = state.questions.size,
                onRestart = {
                    quizViewModel.reset()
                    quizViewModel.startQuiz(settings)
                },
                onBackHome = onBackHome
            )

            state.isLoading -> LoadingPanel()

            else -> QuestionPanel(
                state = state,
                onAnswer = quizViewModel::answer,
                onNext = quizViewModel::next
            )
        }
    }
}

@Composable
private fun LoadingPanel() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = Navy)
        Spacer(Modifier.height(16.dp))
        Text("Loading questions…", style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ErrorPanel(
    message: String,
    isLoading: Boolean,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Something went wrong", style = MaterialTheme.typography.titleLarge, color = Wrong)
        Spacer(Modifier.height(8.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onRetry,
            enabled = !isLoading
        ) {
            Text(if (isLoading) "Loading..." else "Retry")
        }
        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = onBack,
            enabled = !isLoading
        ) {
            Text("Back to Home")
        }
    }
}

@Composable
private fun ColumnScope.QuestionPanel(
    state: au.edu.jcu.assessment.quizapp.viewmodel.QuizUiState,
    onAnswer: (String) -> Unit,
    onNext: () -> Unit
) {
    val question = state.questions[state.currentIndex]

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            "Question ${state.currentIndex + 1} of ${state.questions.size}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(question.difficulty.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelMedium)
    }

    Spacer(Modifier.height(16.dp))

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Text(question.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(8.dp))
            Text(question.text, style = MaterialTheme.typography.titleLarge, color = Navy)
        }
    }

    Spacer(Modifier.height(20.dp))

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        question.options.forEach { option ->
            val isCorrect = option == question.correctAnswer
            val selected = option == state.selectedOption
            val container = when {
                state.selectedOption == null -> MaterialTheme.colorScheme.surfaceVariant
                isCorrect -> Correct
                selected -> Wrong
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
            val contentColor = when {
                state.selectedOption != null && (isCorrect || selected) -> androidx.compose.ui.graphics.Color.White
                else -> MaterialTheme.colorScheme.onSurface
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = container)
            ) {
                TextButton(
                    onClick = { onAnswer(option) },
                    modifier = Modifier.fillMaxWidth().padding(8.dp)
                ) {
                    Text(option, color = contentColor, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }

    Spacer(Modifier.weight(1f))

    Button(
        onClick = onNext,
        enabled = state.selectedOption != null,
        modifier = Modifier.fillMaxWidth().height(52.dp)
    ) {
        Text(if (state.currentIndex == state.questions.size - 1) "Finish" else "Next")
    }
}

@Composable
private fun ResultPanel(correct: Int, total: Int, onRestart: () -> Unit, onBackHome: () -> Unit) {
    val percentage = QuizScorer.percentage(correct, total)
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Quiz Complete", style = MaterialTheme.typography.titleLarge, color = Navy)
        Spacer(Modifier.height(20.dp))
        Text("$correct / $total", style = MaterialTheme.typography.titleLarge)
        Text("$percentage% correct", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.height(28.dp))
        Button(onClick = onRestart, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Play Again")
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onBackHome, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Back to Home")
        }
    }
}
