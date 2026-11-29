package au.edu.jcu.assessment.quizapp.ui.landing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import au.edu.jcu.assessment.quizapp.QuizApplication
import au.edu.jcu.assessment.quizapp.ui.theme.Navy
import au.edu.jcu.assessment.quizapp.ui.theme.Teal
import au.edu.jcu.assessment.quizapp.viewmodel.StatsViewModel

@Composable
fun LandingScreen(
    onStartQuiz: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    statsViewModel: StatsViewModel = viewModel(
        factory = StatsViewModel.Factory(
            (LocalContext.current.applicationContext as QuizApplication).container.repository
        )
    )
) {
    val stats by statsViewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "TriviaQuest",
            style = MaterialTheme.typography.titleLarge,
            color = Navy
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Test your knowledge, one question at a time.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(28.dp))

        if (stats.results.isNotEmpty()) {
            val last = stats.results.first()
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Last attempt", style = MaterialTheme.typography.labelMedium, color = Teal)
                    Text(
                        "${last.correct}/${last.total} correct · ${last.percentage}%",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(last.category, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        Button(
            onClick = onStartQuiz,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Start Quiz", style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onOpenStats,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Statistics")
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = onOpenSettings,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Settings")
        }
    }
}
