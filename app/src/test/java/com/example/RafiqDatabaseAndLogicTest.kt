package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.entity.AnswerEntity
import com.example.data.local.entity.DownloadEntity
import com.example.data.local.entity.ExamEntity
import com.example.data.local.entity.FavoriteEntity
import com.example.data.local.entity.LectureEntity
import com.example.data.local.entity.QuestionEntity
import com.example.data.local.entity.QuestionType
import com.example.data.local.entity.QuizEntity
import com.example.data.local.entity.QuizResultEntity
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.SummaryEntity
import com.example.data.repository.AuthRepository
import com.example.data.repository.ContentTypes
import com.example.data.repository.QuizGrader
import com.example.data.security.PasswordHasher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RafiqDatabaseAndLogicTest {

    private lateinit var db: AppDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `fresh database has zero mock records`() = runTest {
        assertTrue(db.subjectDao().observeAllSubjects().first().isEmpty())
        assertTrue(db.lectureDao().observeAllLectures().first().isEmpty())
        assertTrue(db.summaryDao().observeAllSummaries().first().isEmpty())
        assertTrue(db.examDao().observeAllExams().first().isEmpty())
        assertTrue(db.quizDao().observeAllQuizzesWithDetails().first().isEmpty())
        assertTrue(db.quizDao().observeAllResults().first().isEmpty())
        assertEquals(0, db.userDao().getAdminCount())
    }

    @Test
    fun `full academic CRUD and cascade delete work properly`() = runTest {
        val subjectId = db.subjectDao().insert(
            SubjectEntity(
                name = "هياكل البيانات",
                major = "هندسة البرمجيات",
                academicYear = "السنة الثانية",
                semester = "الفصل الأول",
                instructorName = "د. أحمد",
                description = "مقدمة في الخوارزميات"
            )
        )
        assertEquals(1, db.subjectDao().observeAllSubjects().first().size)

        val lectureId = db.lectureDao().insert(
            LectureEntity(
                subjectId = subjectId,
                lectureNumber = 1,
                title = "المصفوفات والقوائم",
                description = "شرح نظري",
                pdfPath = "/tmp/lec1.pdf",
                fileSizeBytes = 2048L
            )
        )
        val summaryId = db.summaryDao().insert(
            SummaryEntity(
                subjectId = subjectId,
                title = "ملخص الأشجار",
                description = "مراجعة نهائية",
                pdfPath = "/tmp/sum1.pdf",
                fileSizeBytes = 1024L
            )
        )
        assertEquals(1, db.lectureDao().observeLecturesBySubject(subjectId).first().size)
        assertEquals(1, db.summaryDao().observeSummariesBySubject(subjectId).first().size)

        // Favorites & Downloads
        db.favoriteDownloadDao().insertFavorite(FavoriteEntity(itemType = ContentTypes.LECTURE, itemId = lectureId))
        db.favoriteDownloadDao().insertDownload(
            DownloadEntity(itemType = ContentTypes.SUMMARY, itemId = summaryId, localFilePath = "/tmp/sum1.pdf")
        )
        assertEquals(1, db.favoriteDownloadDao().observeAllFavorites().first().size)
        assertEquals(1, db.favoriteDownloadDao().observeAllDownloads().first().size)

        // Exams chronological ordering
        db.examDao().insert(
            ExamEntity(
                subjectId = subjectId,
                subjectName = "هياكل البيانات",
                examDateMillis = 2000L,
                examTime = "10:00",
                examType = "عملي",
                hall = "B2",
                academicYear = "السنة الثانية",
                semester = "الفصل الأول"
            )
        )
        db.examDao().insert(
            ExamEntity(
                subjectId = subjectId,
                subjectName = "هياكل البيانات",
                examDateMillis = 1000L,
                examTime = "09:00",
                examType = "نظري",
                hall = "A1",
                academicYear = "السنة الثانية",
                semester = "الفصل الأول"
            )
        )
        val exams = db.examDao().observeAllExams().first()
        assertEquals(2, exams.size)
        assertEquals(1000L, exams[0].examDateMillis)
        assertEquals(2000L, exams[1].examDateMillis)

        // Delete subject cascades to lectures, summaries, exams
        val subject = db.subjectDao().getSubjectById(subjectId)!!
        db.subjectDao().delete(subject)
        assertTrue(db.lectureDao().observeAllLectures().first().isEmpty())
        assertTrue(db.summaryDao().observeAllSummaries().first().isEmpty())
        assertTrue(db.examDao().observeAllExams().first().isEmpty())
    }

    @Test
    fun `quiz creation grading and saving results work accurately`() = runTest {
        val subjectId = db.subjectDao().insert(
            SubjectEntity(
                name = "قواعد البيانات",
                major = "علوم الحاسوب",
                academicYear = "السنة الثالثة",
                semester = "الفصل الثاني",
                instructorName = "د. سارة",
                description = "SQL"
            )
        )
        val quizId = db.quizDao().insertQuiz(
            QuizEntity(
                subjectId = subjectId,
                title = "اختبار SQL الأساسي",
                description = "اختبار قصير",
                durationMinutes = 10
            )
        )

        db.quizDao().insertQuestionWithAnswers(
            QuestionEntity(
                quizId = quizId,
                questionText = "أي أمر يُستخدم للاستعلام؟",
                questionType = QuestionType.SINGLE_CHOICE.name,
                explanation = "SELECT للاستعلام عن البيانات",
                orderIndex = 1
            ),
            listOf(
                AnswerEntity(questionId = 0, answerText = "SELECT", isCorrect = true),
                AnswerEntity(questionId = 0, answerText = "DELETE", isCorrect = false)
            )
        )

        db.quizDao().insertQuestionWithAnswers(
            QuestionEntity(
                quizId = quizId,
                questionText = "المفتاح الأساسي يمنع التكرار",
                questionType = QuestionType.TRUE_FALSE.name,
                explanation = "المفتاح الأساسي فريد ولا يقبل NULL",
                orderIndex = 2
            ),
            listOf(
                AnswerEntity(questionId = 0, answerText = "صح", isCorrect = true),
                AnswerEntity(questionId = 0, answerText = "خطأ", isCorrect = false)
            )
        )

        db.quizDao().insertQuestionWithAnswers(
            QuestionEntity(
                quizId = quizId,
                questionText = "اختر أوامر DDL",
                questionType = QuestionType.MULTIPLE_CHOICE.name,
                explanation = "CREATE و DROP من أوامر تعريف البيانات",
                orderIndex = 3
            ),
            listOf(
                AnswerEntity(questionId = 0, answerText = "CREATE", isCorrect = true),
                AnswerEntity(questionId = 0, answerText = "DROP", isCorrect = true),
                AnswerEntity(questionId = 0, answerText = "INSERT", isCorrect = false)
            )
        )

        val questions = db.quizDao().observeQuestionsForQuiz(quizId).first()
        assertEquals(3, questions.size)

        val selectedMap = mapOf(
            questions[0].question.id to setOf(questions[0].answers.first { it.isCorrect }.id),
            questions[1].question.id to setOf(questions[1].answers.first { it.isCorrect }.id),
            questions[2].question.id to questions[2].answers.filter { it.isCorrect }.map { it.id }.toSet()
        )

        val evaluation = QuizGrader.evaluate(questions, selectedMap)
        assertEquals(3, evaluation.correctCount)
        assertEquals(100, evaluation.percentage)

        db.quizDao().insertResult(
            QuizResultEntity(
                quizId = quizId,
                subjectId = subjectId,
                quizTitle = "اختبار SQL الأساسي",
                subjectName = "قواعد البيانات",
                score = evaluation.correctCount,
                totalQuestions = evaluation.totalQuestions,
                percentage = evaluation.percentage,
                correctCount = evaluation.correctCount
            )
        )
        val savedResults = db.quizDao().observeAllResults().first()
        assertEquals(1, savedResults.size)
        assertEquals(100, savedResults.first().percentage)
    }

    @Test
    fun `admin auth hashing and verification work securely`() = runTest {
        val hashed = PasswordHasher.hashPassword("Secret123!".toCharArray())
        assertTrue(PasswordHasher.verifyPassword("Secret123!".toCharArray(), hashed.hashBase64, hashed.saltBase64))
        assertFalse(PasswordHasher.verifyPassword("WrongPass".toCharArray(), hashed.hashBase64, hashed.saltBase64))

        val authRepo = AuthRepository(db.userDao())
        assertFalse(authRepo.hasAdminAccount())

        val regResult = authRepo.registerFirstAdmin("admin1", "المسؤول", "Pass12345")
        assertTrue(regResult.isSuccess)
        assertTrue(authRepo.hasAdminAccount())

        assertTrue(authRepo.loginAdmin("admin1", "Pass12345").isSuccess)
        assertTrue(authRepo.loginAdmin("admin1", "WrongPass").isFailure)
    }
}
