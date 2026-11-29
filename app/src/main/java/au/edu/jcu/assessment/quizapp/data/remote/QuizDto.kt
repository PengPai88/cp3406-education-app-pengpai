package au.edu.jcu.assessment.quizapp.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Raw question as returned by the Open Trivia DB API. */
@Serializable
data class QuestionDto(
    val category: String,
    val type: String,
    val difficulty: String,
    val question: String,
    @SerialName("correct_answer") val correctAnswer: String,
    @SerialName("incorrect_answers") val incorrectAnswers: List<String>
)

/** Top-level response envelope from the trivia API. */
@Serializable
data class QuizResponse(
    @SerialName("response_code") val responseCode: Int,
    val results: List<QuestionDto> = emptyList(),
    val result: List<QuestionDto> = emptyList()
)
