package au.edu.jcu.assessment.quizapp

import android.app.Application
import au.edu.jcu.assessment.quizapp.di.AppContainer

class QuizApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
