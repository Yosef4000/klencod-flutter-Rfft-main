package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.ExamDao
import com.example.data.local.dao.FavoriteDownloadDao
import com.example.data.local.dao.LectureDao
import com.example.data.local.dao.QuizDao
import com.example.data.local.dao.SubjectDao
import com.example.data.local.dao.SummaryDao
import com.example.data.local.dao.UserDao
import com.example.data.local.entity.AnswerEntity
import com.example.data.local.entity.DownloadEntity
import com.example.data.local.entity.ExamEntity
import com.example.data.local.entity.FavoriteEntity
import com.example.data.local.entity.LectureEntity
import com.example.data.local.entity.QuestionEntity
import com.example.data.local.entity.QuizEntity
import com.example.data.local.entity.QuizResultEntity
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.SummaryEntity
import com.example.data.local.entity.UserEntity

@Database(
    entities = [
        SubjectEntity::class,
        LectureEntity::class,
        SummaryEntity::class,
        ExamEntity::class,
        QuizEntity::class,
        QuestionEntity::class,
        AnswerEntity::class,
        QuizResultEntity::class,
        FavoriteEntity::class,
        DownloadEntity::class,
        UserEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun lectureDao(): LectureDao
    abstract fun summaryDao(): SummaryDao
    abstract fun examDao(): ExamDao
    abstract fun quizDao(): QuizDao
    abstract fun favoriteDownloadDao(): FavoriteDownloadDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rafiq_al_talib.db"
                )
                    .addCallback(object : Callback() {
                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            db.execSQL("PRAGMA foreign_keys = ON;")
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
