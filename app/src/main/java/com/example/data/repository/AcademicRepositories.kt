package com.example.data.repository

import com.example.data.files.AppFileManager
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
import com.example.data.local.entity.QuestionType
import com.example.data.local.entity.QuestionWithAnswers
import com.example.data.local.entity.QuizEntity
import com.example.data.local.entity.QuizResultEntity
import com.example.data.local.entity.QuizWithDetails
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.SummaryEntity
import com.example.data.local.entity.UserEntity
import com.example.data.security.PasswordHasher
import kotlinx.coroutines.flow.Flow

object ContentTypes {
    const val LECTURE = "LECTURE"
    const val SUMMARY = "SUMMARY"
}

class SubjectRepository(
    private val subjectDao: SubjectDao,
    private val fileManager: AppFileManager
) {
    val allSubjects: Flow<List<SubjectEntity>> = subjectDao.observeAllSubjects()
    val subjectCount: Flow<Int> = subjectDao.observeCount()

    fun observeSubject(id: Long): Flow<SubjectEntity?> = subjectDao.observeSubjectById(id)

    suspend fun addSubject(subject: SubjectEntity): Result<Long> = runCatching {
        require(subject.name.isNotBlank()) { "يرجى إدخال اسم المادة" }
        subjectDao.insert(subject)
    }

    suspend fun updateSubject(subject: SubjectEntity, oldImagePath: String? = null): Result<Unit> = runCatching {
        require(subject.name.isNotBlank()) { "يرجى إدخال اسم المادة" }
        subjectDao.update(subject)
        if (oldImagePath != null && oldImagePath != subject.imagePath) {
            fileManager.deleteInternalFile(oldImagePath)
        }
    }

    suspend fun deleteSubject(subject: SubjectEntity): Result<Unit> = runCatching {
        subjectDao.delete(subject)
        fileManager.deleteInternalFile(subject.imagePath)
    }
}

class LectureRepository(
    private val lectureDao: LectureDao,
    private val favoriteDownloadDao: FavoriteDownloadDao,
    private val fileManager: AppFileManager
) {
    val allLectures: Flow<List<LectureEntity>> = lectureDao.observeAllLectures()
    val lectureCount: Flow<Int> = lectureDao.observeCount()
    val allFavorites: Flow<List<FavoriteEntity>> = favoriteDownloadDao.observeAllFavorites()
    val allDownloads: Flow<List<DownloadEntity>> = favoriteDownloadDao.observeAllDownloads()

    fun observeBySubject(subjectId: Long): Flow<List<LectureEntity>> =
        lectureDao.observeLecturesBySubject(subjectId)

    suspend fun addLecture(lecture: LectureEntity): Result<Long> = runCatching {
        require(lecture.title.isNotBlank()) { "يرجى إدخال عنوان المحاضرة" }
        require(lecture.pdfPath.isNotBlank()) { "يرجى اختيار ملف PDF للمحاضرة" }
        lectureDao.insert(lecture)
    }

    suspend fun updateLecture(lecture: LectureEntity, oldPdfPath: String? = null): Result<Unit> = runCatching {
        require(lecture.title.isNotBlank()) { "يرجى إدخال عنوان المحاضرة" }
        lectureDao.update(lecture)
        if (oldPdfPath != null && oldPdfPath != lecture.pdfPath) {
            fileManager.deleteInternalFile(oldPdfPath)
        }
    }

    suspend fun deleteLecture(lecture: LectureEntity): Result<Unit> = runCatching {
        lectureDao.delete(lecture)
        favoriteDownloadDao.deleteFavorite(ContentTypes.LECTURE, lecture.id)
        favoriteDownloadDao.deleteDownload(ContentTypes.LECTURE, lecture.id)
        fileManager.deleteInternalFile(lecture.pdfPath)
    }

    suspend fun toggleFavorite(itemType: String, itemId: Long): Result<Boolean> = runCatching {
        val existing = favoriteDownloadDao.findFavorite(itemType, itemId)
        if (existing != null) {
            favoriteDownloadDao.deleteFavorite(itemType, itemId)
            false
        } else {
            favoriteDownloadDao.insertFavorite(FavoriteEntity(itemType = itemType, itemId = itemId))
            true
        }
    }

    suspend fun toggleOfflineSave(
        itemType: String,
        itemId: Long,
        pdfPath: String,
        sizeBytes: Long
    ): Result<Boolean> = runCatching {
        val existing = favoriteDownloadDao.findDownload(itemType, itemId)
        if (existing != null) {
            favoriteDownloadDao.deleteDownload(itemType, itemId)
            false
        } else {
            favoriteDownloadDao.insertDownload(
                DownloadEntity(
                    itemType = itemType,
                    itemId = itemId,
                    localFilePath = pdfPath,
                    fileSizeBytes = sizeBytes
                )
            )
            true
        }
    }
}

class SummaryRepository(
    private val summaryDao: SummaryDao,
    private val favoriteDownloadDao: FavoriteDownloadDao,
    private val fileManager: AppFileManager
) {
    val allSummaries: Flow<List<SummaryEntity>> = summaryDao.observeAllSummaries()
    val summaryCount: Flow<Int> = summaryDao.observeCount()

    fun observeBySubject(subjectId: Long): Flow<List<SummaryEntity>> =
        summaryDao.observeSummariesBySubject(subjectId)

    suspend fun addSummary(summary: SummaryEntity): Result<Long> = runCatching {
        require(summary.title.isNotBlank()) { "يرجى إدخال عنوان الملخص" }
        require(summary.pdfPath.isNotBlank()) { "يرجى اختيار ملف PDF للملخص" }
        summaryDao.insert(summary)
    }

    suspend fun updateSummary(summary: SummaryEntity, oldPdfPath: String? = null): Result<Unit> = runCatching {
        require(summary.title.isNotBlank()) { "يرجى إدخال عنوان الملخص" }
        summaryDao.update(summary)
        if (oldPdfPath != null && oldPdfPath != summary.pdfPath) {
            fileManager.deleteInternalFile(oldPdfPath)
        }
    }

    suspend fun deleteSummary(summary: SummaryEntity): Result<Unit> = runCatching {
        summaryDao.delete(summary)
        favoriteDownloadDao.deleteFavorite(ContentTypes.SUMMARY, summary.id)
        favoriteDownloadDao.deleteDownload(ContentTypes.SUMMARY, summary.id)
        fileManager.deleteInternalFile(summary.pdfPath)
    }
}

class ExamRepository(private val examDao: ExamDao) {
    val allExams: Flow<List<ExamEntity>> = examDao.observeAllExams()
    val examCount: Flow<Int> = examDao.observeCount()

    fun observeUpcomingExams(fromMillis: Long): Flow<List<ExamEntity>> =
        examDao.observeUpcomingExams(fromMillis)

    fun observeBySubject(subjectId: Long): Flow<List<ExamEntity>> =
        examDao.observeExamsBySubject(subjectId)

    suspend fun addExam(exam: ExamEntity): Result<Long> = runCatching {
        require(exam.subjectName.isNotBlank()) { "يرجى اختيار المادة" }
        require(exam.hall.isNotBlank()) { "يرجى إدخال قاعة الامتحان" }
        examDao.insert(exam)
    }

    suspend fun updateExam(exam: ExamEntity): Result<Unit> = runCatching {
        require(exam.hall.isNotBlank()) { "يرجى إدخال قاعة الامتحان" }
        examDao.update(exam)
    }

    suspend fun deleteExam(exam: ExamEntity): Result<Unit> = runCatching {
        examDao.delete(exam)
    }
}

data class GradedQuestionResult(
    val questionWithAnswers: QuestionWithAnswers,
    val selectedAnswerIds: Set<Long>,
    val isCorrect: Boolean
)

data class QuizEvaluationSummary(
    val correctCount: Int,
    val totalQuestions: Int,
    val percentage: Int,
    val questionResults: List<GradedQuestionResult>
)

object QuizGrader {
    fun evaluate(
        questions: List<QuestionWithAnswers>,
        selectedAnswersByQuestion: Map<Long, Set<Long>>
    ): QuizEvaluationSummary {
        var correctCount = 0
        val graded = questions.map { qa ->
            val selected = selectedAnswersByQuestion[qa.question.id].orEmpty()
            val correctIds = qa.answers.filter { it.isCorrect }.map { it.id }.toSet()
            val isCorrect = when (qa.question.questionType) {
                QuestionType.MULTIPLE_CHOICE.name -> {
                    correctIds.isNotEmpty() && selected == correctIds
                }
                else -> {
                    selected.size == 1 && selected == correctIds
                }
            }
            if (isCorrect) correctCount++
            GradedQuestionResult(
                questionWithAnswers = qa,
                selectedAnswerIds = selected,
                isCorrect = isCorrect
            )
        }
        val total = questions.size
        val pct = if (total > 0) ((correctCount * 100.0) / total).toInt() else 0
        return QuizEvaluationSummary(
            correctCount = correctCount,
            totalQuestions = total,
            percentage = pct,
            questionResults = graded
        )
    }
}

class QuizRepository(private val quizDao: QuizDao) {
    val allQuizzes: Flow<List<QuizWithDetails>> = quizDao.observeAllQuizzesWithDetails()
    val allResults: Flow<List<QuizResultEntity>> = quizDao.observeAllResults()
    val quizCount: Flow<Int> = quizDao.observeQuizCount()
    val questionCount: Flow<Int> = quizDao.observeQuestionCount()
    val resultCount: Flow<Int> = quizDao.observeResultCount()

    fun observeQuizzesBySubject(subjectId: Long): Flow<List<QuizWithDetails>> =
        quizDao.observeQuizzesBySubject(subjectId)

    fun observeQuizDetails(quizId: Long): Flow<QuizWithDetails?> =
        quizDao.observeQuizWithDetails(quizId)

    fun observeQuestionsForQuiz(quizId: Long): Flow<List<QuestionWithAnswers>> =
        quizDao.observeQuestionsForQuiz(quizId)

    suspend fun addQuiz(quiz: QuizEntity): Result<Long> = runCatching {
        require(quiz.title.isNotBlank()) { "يرجى إدخال عنوان الاختبار" }
        quizDao.insertQuiz(quiz)
    }

    suspend fun updateQuiz(quiz: QuizEntity): Result<Unit> = runCatching {
        require(quiz.title.isNotBlank()) { "يرجى إدخال عنوان الاختبار" }
        quizDao.updateQuiz(quiz)
    }

    suspend fun deleteQuiz(quiz: QuizEntity): Result<Unit> = runCatching {
        quizDao.deleteQuiz(quiz)
    }

    suspend fun addQuestionWithAnswers(
        question: QuestionEntity,
        answers: List<AnswerEntity>
    ): Result<Long> = runCatching {
        require(question.questionText.isNotBlank()) { "يرجى كتابة نص السؤال" }
        require(answers.size >= 2) { "يجب إضافة خيارين على الأقل" }
        require(answers.any { it.isCorrect }) { "يجب تحديد إجابة صحيحة واحدة على الأقل" }
        quizDao.insertQuestionWithAnswers(question, answers)
    }

    suspend fun updateQuestionWithAnswers(
        question: QuestionEntity,
        answers: List<AnswerEntity>
    ): Result<Unit> = runCatching {
        require(question.questionText.isNotBlank()) { "يرجى كتابة نص السؤال" }
        require(answers.size >= 2) { "يجب إضافة خيارين على الأقل" }
        require(answers.any { it.isCorrect }) { "يجب تحديد إجابة صحيحة واحدة على الأقل" }
        quizDao.updateQuestionWithAnswers(question, answers)
    }

    suspend fun deleteQuestion(question: QuestionEntity): Result<Unit> = runCatching {
        quizDao.deleteQuestion(question)
    }

    suspend fun saveResult(result: QuizResultEntity): Result<Long> = runCatching {
        quizDao.insertResult(result)
    }

    suspend fun clearResults(): Result<Unit> = runCatching {
        quizDao.clearAllResults()
    }
}

class AuthRepository(private val userDao: UserDao) {
    val adminCount: Flow<Int> = userDao.observeAdminCount()

    suspend fun hasAdminAccount(): Boolean = userDao.getAdminCount() > 0

    suspend fun registerFirstAdmin(
        username: String,
        displayName: String,
        password: String
    ): Result<UserEntity> = runCatching {
        val cleanUser = username.trim()
        val cleanDisplay = displayName.trim().ifBlank { cleanUser }
        require(cleanUser.length >= 3) { "اسم المستخدم يجب أن يكون 3 أحرف على الأقل" }
        require(password.length >= 6) { "كلمة المرور يجب أن تكون 6 أحرف على الأقل" }
        require(userDao.getAdminCount() == 0) { "تم إعداد حساب المسؤول مسبقاً" }

        val hashed = PasswordHasher.hashPassword(password.toCharArray())
        val user = UserEntity(
            username = cleanUser,
            displayName = cleanDisplay,
            role = "ADMIN",
            passwordHash = hashed.hashBase64,
            passwordSalt = hashed.saltBase64
        )
        val newId = userDao.insert(user)
        user.copy(id = newId)
    }

    suspend fun loginAdmin(username: String, password: String): Result<UserEntity> = runCatching {
        val cleanUser = username.trim()
        require(cleanUser.isNotBlank() && password.isNotBlank()) { "يرجى إدخال اسم المستخدم وكلمة المرور" }
        val user = userDao.findByUsername(cleanUser)
            ?: error("اسم المستخدم أو كلمة المرور غير صحيحة")
        val valid = PasswordHasher.verifyPassword(
            password = password.toCharArray(),
            expectedHashBase64 = user.passwordHash,
            saltBase64 = user.passwordSalt
        )
        if (!valid) error("اسم المستخدم أو كلمة المرور غير صحيحة")
        user
    }

    suspend fun changeAdminPassword(
        username: String,
        currentPassword: String,
        newPassword: String
    ): Result<Unit> = runCatching {
        require(newPassword.length >= 6) { "كلمة المرور الجديدة يجب أن تكون 6 أحرف على الأقل" }
        val user = userDao.findByUsername(username)
            ?: error("تعذر العثور على حساب المسؤول")
        val valid = PasswordHasher.verifyPassword(
            password = currentPassword.toCharArray(),
            expectedHashBase64 = user.passwordHash,
            saltBase64 = user.passwordSalt
        )
        require(valid) { "كلمة المرور الحالية غير صحيحة" }
        val hashed = PasswordHasher.hashPassword(newPassword.toCharArray())
        userDao.update(
            user.copy(
                passwordHash = hashed.hashBase64,
                passwordSalt = hashed.saltBase64
            )
        )
    }
}
