package au.edu.jcu.assessment.quizapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import au.edu.jcu.assessment.quizapp.ui.landing.LandingScreen
import au.edu.jcu.assessment.quizapp.ui.theme.TriviaQuestTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LandingScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun landingShowsThreeNavigationButtons() {
        composeRule.setContent {
            TriviaQuestTheme {
                LandingScreen(
                    onStartQuiz = {},
                    onOpenStats = {},
                    onOpenSettings = {}
                )
            }
        }

        composeRule.onNodeWithText("Start Quiz").assertIsDisplayed()
        composeRule.onNodeWithText("Statistics").assertIsDisplayed()
        composeRule.onNodeWithText("Settings").assertIsDisplayed()
    }
}
