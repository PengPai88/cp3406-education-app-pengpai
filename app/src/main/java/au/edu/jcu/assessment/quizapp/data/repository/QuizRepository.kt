package au.edu.jcu.assessment.quizapp.data.repository

import java.io.IOException
import au.edu.jcu.assessment.quizapp.data.local.AppDao
import au.edu.jcu.assessment.quizapp.data.local.ResultEntity
import au.edu.jcu.assessment.quizapp.data.local.SettingEntity
import au.edu.jcu.assessment.quizapp.data.remote.QuizApiService
import au.edu.jcu.assessment.quizapp.domain.logic.HtmlDecoder
import au.edu.jcu.assessment.quizapp.domain.logic.QuizScorer
import au.edu.jcu.assessment.quizapp.domain.model.AppSettings
import au.edu.jcu.assessment.quizapp.domain.model.Question
import au.edu.jcu.assessment.quizapp.domain.model.QuizResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class QuizRepository(
    private val api: QuizApiService,
    private val dao: AppDao
) {

    /** Fetches questions from the network and maps them to domain [Question] objects. */
    suspend fun fetchQuestions(settings: AppSettings): List<Question> {
        val response = api.getQuestions(
            amount = settings.amount,
            category = settings.categoryId,
            difficulty = settings.difficulty
        )
        return when (response.responseCode) {
            0 -> {
                val rawList = response.results.ifEmpty { response.result }
                rawList.map { dto ->
                    val correct = HtmlDecoder.decode(dto.correctAnswer)
                    val incorrect = dto.incorrectAnswers.map { HtmlDecoder.decode(it) }
                    Question(
                        category = HtmlDecoder.decode(dto.category),
                        difficulty = dto.difficulty,
                        text = HtmlDecoder.decode(dto.question),
                        correctAnswer = correct,
                        options = QuizScorer.shuffleOptions(correct, incorrect)
                    )
                }
            }
            5 -> throw IOException("Rate limited: please wait 5 seconds before retrying")
            1 -> throw IOException("No enough questions for your selected filters")
            else -> throw IOException("API error, code: ${response.responseCode}")
        }
    }

    /** Persists a completed attempt to the local Room database. */
    suspend fun saveResult(questions: List<Question>, correct: Int) {
        val entity = ResultEntity(
            timestamp = System.currentTimeMillis(),
            category = questions.firstOrNull()?.category ?: "Mixed",
            difficulty = questions.firstOrNull()?.difficulty ?: "mixed",
            total = questions.size,
            correct = correct,
            percentage = QuizScorer.percentage(correct, questions.size)
        )
        dao.insertResult(entity)
    }

    fun observeResults(): Flow<List<QuizResult>> =
        dao.observeResults().map { list -> list.map { it.toDomain() } }

    suspend fun getLastResult(): QuizResult? = dao.getLastResult()?.toDomain()

    // ---- Settings stored as key-value pairs locally ----

    suspend fun loadSettings(): AppSettings {
        val categoryId = dao.getSetting(KEY_CATEGORY_ID)?.toIntOrNull() ?: 9
        return AppSettings(
            categoryId = categoryId,
            categoryName = dao.getSetting(KEY_CATEGORY_NAME) ?: QuizCategoriesNameFallback,
            difficulty = dao.getSetting(KEY_DIFFICULTY) ?: "easy",
            amount = dao.getSetting(KEY_AMOUNT)?.toIntOrNull() ?: 10,
            soundOn = dao.getSetting(KEY_SOUND)?.toBooleanStrictOrNull() ?: true
        )
    }

    suspend fun saveSettings(settings: AppSettings) {
        dao.upsertSetting(SettingEntity(KEY_CATEGORY_ID, settings.categoryId.toString()))
        dao.upsertSetting(SettingEntity(KEY_CATEGORY_NAME, settings.categoryName))
        dao.upsertSetting(SettingEntity(KEY_DIFFICULTY, settings.difficulty))
        dao.upsertSetting(SettingEntity(KEY_AMOUNT, settings.amount.toString()))
        dao.upsertSetting(SettingEntity(KEY_SOUND, settings.soundOn.toString()))
    }

    private fun ResultEntity.toDomain(): QuizResult = QuizResult(
        id = id,
        timestamp = timestamp,
        category = category,
        difficulty = difficulty,
        total = total,
        correct = correct,
        percentage = percentage
    )

    companion object {
        private const val KEY_CATEGORY_ID = "category_id"
        private const val KEY_CATEGORY_NAME = "category_name"
        private const val KEY_DIFFICULTY = "difficulty"
        private const val KEY_AMOUNT = "amount"
        private const val KEY_SOUND = "sound_on"
        private const val QuizCategoriesNameFallback = "General Knowledge"
    }
}
