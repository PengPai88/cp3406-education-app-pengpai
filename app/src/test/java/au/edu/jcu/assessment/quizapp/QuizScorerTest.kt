package au.edu.jcu.assessment.quizapp

import au.edu.jcu.assessment.quizapp.domain.logic.QuizScorer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizScorerTest {

    @Test
    fun percentage_basicValue_isCorrect() {
        assertEquals(75, QuizScorer.percentage(3, 4))
    }

    @Test
    fun percentage_zeroTotal_returnsZero() {
        assertEquals(0, QuizScorer.percentage(0, 0))
    }

    @Test
    fun percentage_roundsToNearestWhole() {
        assertEquals(67, QuizScorer.percentage(2, 3))
    }

    @Test
    fun shuffleOptions_keepsCorrectAnswerAndAllDistractors() {
        val options = QuizScorer.shuffleOptions(
            correct = "Paris",
            incorrect = listOf("London", "Berlin", "Madrid"),
            seed = 1
        )
        assertEquals(4, options.size)
        assertTrue(options.contains("Paris"))
        assertTrue(options.containsAll(listOf("London", "Berlin", "Madrid")))
    }

    @Test
    fun shuffleOptions_sameSeed_isDeterministic() {
        val first = QuizScorer.shuffleOptions("Paris", listOf("London", "Berlin"), seed = 42)
        val second = QuizScorer.shuffleOptions("Paris", listOf("London", "Berlin"), seed = 42)
        assertEquals(first, second)
    }
}
