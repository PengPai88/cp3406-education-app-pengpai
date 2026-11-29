package au.edu.jcu.assessment.quizapp

import au.edu.jcu.assessment.quizapp.data.local.AppDao
import au.edu.jcu.assessment.quizapp.data.local.ResultEntity
import au.edu.jcu.assessment.quizapp.data.local.SettingEntity
import au.edu.jcu.assessment.quizapp.data.remote.QuestionDto
import au.edu.jcu.assessment.quizapp.data.remote.QuizApiService
import au.edu.jcu.assessment.quizapp.data.remote.QuizResponse
import au.edu.jcu.assessment.quizapp.data.repository.QuizRepository
import au.edu.jcu.assessment.quizapp.domain.model.AppSettings
import au.edu.jcu.assessment.quizapp.domain.model.Question
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RepositoryTest {

    private class FakeApi(private val response: QuizResponse) : QuizApiService {
        override suspend fun getQuestions(
            amount: Int,
            category: Int?,
            difficulty: String?,
            type: String
        ): QuizResponse = response
    }

    private class FakeDao : AppDao {
        val savedResults = mutableListOf<ResultEntity>()
        private val settings = mutableMapOf<String, String>()

        override suspend fun insertResult(result: ResultEntity): Long {
            savedResults.add(result)
            return savedResults.size.toLong()
        }

        override fun observeResults(): Flow<List<ResultEntity>> = flowOf(savedResults)

        override suspend fun getLastResult(): ResultEntity? = savedResults.lastOrNull()

        override suspend fun getSetting(key: String): String? = settings[key]

        override suspend fun upsertSetting(setting: SettingEntity) {
            settings[setting.key] = setting.value
        }
    }

    @Test
    fun fetchQuestions_decodesEntitiesAndKeepsCorrectAnswer() = runBlocking {
        val dto = QuestionDto(
            category = "Science: Computers",
            type = "multiple",
            difficulty = "easy",
            question = "What is the &quot;Copy&quot; shortcut?",
            correctAnswer = "Ctrl + C",
            incorrectAnswers = listOf("Ctrl + X", "Alt + C", "Alt + X")
        )
        val repo = QuizRepository(FakeApi(QuizResponse(0, listOf(dto))), FakeDao())

        val questions = repo.fetchQuestions(AppSettings())

        assertEquals(1, questions.size)
        val q: Question = questions.first()
        assertEquals("What is the \"Copy\" shortcut?", q.text)
        assertEquals("Ctrl + C", q.correctAnswer)
        assertEquals(4, q.options.size)
        assertTrue(q.options.contains(q.correctAnswer))
    }

    @Test
    fun fetchQuestions_fallbackToResultFieldWhenResultsIsEmpty() = runBlocking {
        val dto = QuestionDto(
            category = "General",
            type = "multiple",
            difficulty = "easy",
            question = "Sample?",
            correctAnswer = "A",
            incorrectAnswers = listOf("B")
        )
        val repo = QuizRepository(FakeApi(QuizResponse(0, results = emptyList(), result = listOf(dto))), FakeDao())

        val questions = repo.fetchQuestions(AppSettings())

        assertEquals(1, questions.size)
        assertEquals("Sample?", questions.first().text)
    }

    @Test(expected = IOException::class)
    fun fetchQuestions_throwsIOExceptionWhenRateLimited() {
        runBlocking {
            val repo = QuizRepository(FakeApi(QuizResponse(5, results = emptyList(), result = emptyList())), FakeDao())
            repo.fetchQuestions(AppSettings())
        }
    }

    @Test
    fun saveResult_calculatesPercentageAndPersists() = runBlocking {
        val dao = FakeDao()
        val repo = QuizRepository(FakeApi(QuizResponse(0, emptyList())), dao)
        val questions = listOf(
            Question(category = "General", difficulty = "easy", text = "Q1", correctAnswer = "A", options = listOf("A", "B")),
            Question(category = "General", difficulty = "easy", text = "Q2", correctAnswer = "B", options = listOf("A", "B"))
        )

        repo.saveResult(questions, correct = 1)

        val saved = dao.savedResults.first()
        assertEquals(1, saved.correct)
        assertEquals(2, saved.total)
        assertEquals(50, saved.percentage)
    }
}
