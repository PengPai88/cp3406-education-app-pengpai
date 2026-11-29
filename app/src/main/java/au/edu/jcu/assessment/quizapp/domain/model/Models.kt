package au.edu.jcu.assessment.quizapp.domain.model

/** A single multiple-choice quiz question ready for the UI. */
data class Question(
    val category: String,
    val difficulty: String,
    val text: String,
    val correctAnswer: String,
    val options: List<String>
)

/** A completed quiz attempt, persisted locally in Room. */
data class QuizResult(
    val id: Long = 0,
    val timestamp: Long,
    val category: String,
    val difficulty: String,
    val total: Int,
    val correct: Int,
    val percentage: Int
)

/** User preferences chosen on the Settings screen. */
data class AppSettings(
    val categoryId: Int = 9,
    val categoryName: String = "General Knowledge",
    val difficulty: String = "easy",
    val amount: Int = 10,
    val soundOn: Boolean = true
)
