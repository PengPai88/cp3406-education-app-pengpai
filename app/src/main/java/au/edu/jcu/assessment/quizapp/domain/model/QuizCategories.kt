package au.edu.jcu.assessment.quizapp.domain.model

/** Selectable trivia categories mapped to Open Trivia DB category IDs. */
object QuizCategories {
    val options: List<Pair<Int, String>> = listOf(
        9 to "General Knowledge",
        18 to "Science: Computers",
        19 to "Mathematics",
        22 to "Geography",
        23 to "History",
        21 to "Sports"
    )

    fun nameFor(id: Int): String = options.firstOrNull { it.first == id }?.second ?: "General Knowledge"
}
