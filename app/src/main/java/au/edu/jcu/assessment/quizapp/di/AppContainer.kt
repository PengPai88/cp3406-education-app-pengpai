package au.edu.jcu.assessment.quizapp.di

import android.content.Context
import au.edu.jcu.assessment.quizapp.data.local.AppDatabase
import au.edu.jcu.assessment.quizapp.data.remote.QuizApiService
import au.edu.jcu.assessment.quizapp.data.repository.QuizRepository
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/**
 * Lightweight manual dependency injection container. Holds the database, network service
 * and repository as singletons for the lifetime of the process.
 */
class AppContainer(context: Context) {

    private val database = AppDatabase.getInstance(context)

    private val json = Json { ignoreUnknownKeys = true }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val api: QuizApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://opentdb.com/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        retrofit.create(QuizApiService::class.java)
    }

    val repository: QuizRepository by lazy {
        QuizRepository(api, database.appDao())
    }
}
