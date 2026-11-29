package au.edu.jcu.assessment.quizapp.domain.logic

import kotlin.random.Random

/** Pure scoring and option-preparation logic, kept separate from Android framework code. */
object QuizScorer {

    /** Percentage of correct answers, rounded to the nearest whole number; 0 when total is 0. */
    fun percentage(correct: Int, total: Int): Int {
        if (total <= 0) return 0
        return Math.round(correct.toDouble() * 100.0 / total.toDouble()).toInt()
    }

    /**
     * Combines the correct answer with the incorrect distractors and shuffles them.
     * A seed can be injected for deterministic unit testing.
     */
    fun shuffleOptions(correct: String, incorrect: List<String>, seed: Long = Random.nextLong()): List<String> {
        val all = (incorrect + correct).toMutableList()
        all.shuffle(Random(seed))
        return all
    }
}
