package au.edu.jcu.assessment.quizapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import au.edu.jcu.assessment.quizapp.ui.landing.LandingScreen
import au.edu.jcu.assessment.quizapp.ui.quiz.QuizScreen
import au.edu.jcu.assessment.quizapp.ui.settings.SettingsScreen
import au.edu.jcu.assessment.quizapp.ui.stats.StatisticsScreen

object Routes {
    const val LANDING = "landing"
    const val QUIZ = "quiz"
    const val SETTINGS = "settings"
    const val STATS = "stats"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.LANDING) {
        composable(Routes.LANDING) {
            LandingScreen(
                onStartQuiz = { navController.navigate(Routes.QUIZ) },
                onOpenStats = { navController.navigate(Routes.STATS) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.QUIZ) {
            QuizScreen(onBackHome = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.STATS) {
            StatisticsScreen(onBack = { navController.popBackStack() })
        }
    }
}
