package com.example

import android.app.Application
import com.example.data.files.AppFileManager
import com.example.data.local.AppDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.AuthRepository
import com.example.data.repository.ExamRepository
import com.example.data.repository.LectureRepository
import com.example.data.repository.QuizRepository
import com.example.data.repository.SubjectRepository
import com.example.data.repository.SummaryRepository

class AppContainer(application: Application) {
    private val database by lazy { AppDatabase.getInstance(application) }
    val fileManager by lazy { AppFileManager(application) }
    val preferencesRepository by lazy { UserPreferencesRepository(application) }

    val subjectRepository by lazy {
        SubjectRepository(database.subjectDao(), fileManager)
    }
    val lectureRepository by lazy {
        LectureRepository(database.lectureDao(), database.favoriteDownloadDao(), fileManager)
    }
    val summaryRepository by lazy {
        SummaryRepository(database.summaryDao(), database.favoriteDownloadDao(), fileManager)
    }
    val examRepository by lazy {
        ExamRepository(database.examDao())
    }
    val quizRepository by lazy {
        QuizRepository(database.quizDao())
    }
    val authRepository by lazy {
        AuthRepository(database.userDao())
    }
}

class RafiqApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
