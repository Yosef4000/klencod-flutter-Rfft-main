package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.files.AppFileManager
import com.example.data.local.entity.AnswerEntity
import com.example.data.local.entity.ExamEntity
import com.example.data.local.entity.LectureEntity
import com.example.data.local.entity.QuestionEntity
import com.example.data.local.entity.QuizEntity
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.SummaryEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.AuthRepository
import com.example.data.repository.ExamRepository
import com.example.data.repository.LectureRepository
import com.example.data.repository.QuizRepository
import com.example.data.repository.SubjectRepository
import com.example.data.repository.SummaryRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AdminStats(
    val subjectsCount: Int = 0,
    val lecturesCount: Int = 0,
    val summariesCount: Int = 0,
    val examsCount: Int = 0,
    val quizzesCount: Int = 0,
    val questionsCount: Int = 0,
    val resultsCount: Int = 0
)

data class AdminUiState(
    val isAdminConfigured: Boolean = false,
    val loggedInAdminUsername: String? = null,
    val stats: AdminStats = AdminStats()
)

class AdminViewModel(
    private val subjectRepo: SubjectRepository,
    private val lectureRepo: LectureRepository,
    private val summaryRepo: SummaryRepository,
    private val examRepo: ExamRepository,
    private val quizRepo: QuizRepository,
    private val authRepo: AuthRepository,
    private val prefsRepo: UserPreferencesRepository,
    private val fileManager: AppFileManager
) : ViewModel() {

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()
    private val loggedInAdminSession = MutableStateFlow<String?>(null)

    private val academicCounts = combine(
        subjectRepo.subjectCount,
        lectureRepo.lectureCount,
        summaryRepo.summaryCount,
        examRepo.examCount
    ) { s, l, sum, e -> listOf(s, l, sum, e) }

    private val quizCounts = combine(
        quizRepo.quizCount,
        quizRepo.questionCount,
        quizRepo.resultCount
    ) { qz, q, r -> Triple(qz, q, r) }

    val uiState: StateFlow<AdminUiState> = combine(
        authRepo.adminCount,
        loggedInAdminSession,
        academicCounts,
        quizCounts
    ) { adminCount, loggedInUser, ac, qc ->
        AdminUiState(
            isAdminConfigured = adminCount > 0,
            loggedInAdminUsername = if (adminCount > 0) loggedInUser else null,
            stats = AdminStats(
                subjectsCount = ac[0],
                lecturesCount = ac[1],
                summariesCount = ac[2],
                examsCount = ac[3],
                quizzesCount = qc.first,
                questionsCount = qc.second,
                resultsCount = qc.third
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AdminUiState()
    )

    fun registerFirstAdmin(username: String, displayName: String, password: String, confirm: String) {
        viewModelScope.launch {
            if (password != confirm) {
                _events.emit("كلمتا المرور غير متطابقتين")
                return@launch
            }
            authRepo.registerFirstAdmin(username, displayName, password)
                .onSuccess { user ->
                    loggedInAdminSession.value = user.username
                    _events.emit("تم إنشاء حساب المسؤول وتسجيل الدخول بنجاح")
                }
                .onFailure { _events.emit(it.message ?: "تعذر إنشاء الحساب") }
        }
    }

    fun loginAdmin(username: String, password: String) {
        viewModelScope.launch {
            authRepo.loginAdmin(username, password)
                .onSuccess { user ->
                    loggedInAdminSession.value = user.username
                    _events.emit("مرحباً ${user.displayName}")
                }
                .onFailure { _events.emit(it.message ?: "فشل تسجيل الدخول") }
        }
    }

    fun logoutAdmin() {
        loggedInAdminSession.value = null
        viewModelScope.launch {
            _events.emit("تم تسجيل الخروج من لوحة المسؤول")
        }
    }

    fun changePassword(currentPassword: String, newPassword: String, confirm: String) {
        viewModelScope.launch {
            val username = uiState.value.loggedInAdminUsername ?: return@launch
            if (newPassword != confirm) {
                _events.emit("كلمة المرور الجديدة وتأكيدها غير متطابقتين")
                return@launch
            }
            authRepo.changeAdminPassword(username, currentPassword, newPassword)
                .onSuccess { _events.emit("تم تغيير كلمة المرور بنجاح") }
                .onFailure { _events.emit(it.message ?: "تعذر تغيير كلمة المرور") }
        }
    }

    fun saveSubject(
        existing: SubjectEntity?,
        name: String,
        major: String,
        academicYear: String,
        semester: String,
        instructorName: String,
        description: String,
        pickedImageUri: Uri?,
        removeExistingImage: Boolean
    ) {
        viewModelScope.launch {
            val newImagePath = when {
                pickedImageUri != null -> {
                    val result = fileManager.copyImageToInternalStorage(pickedImageUri)
                    if (result.isFailure) {
                        _events.emit(result.exceptionOrNull()?.message ?: "تعذر حفظ الصورة")
                        return@launch
                    }
                    result.getOrNull()
                }
                removeExistingImage -> null
                else -> existing?.imagePath
            }

            if (existing == null) {
                subjectRepo.addSubject(
                    SubjectEntity(
                        name = name.trim(),
                        major = major.trim(),
                        academicYear = academicYear.trim(),
                        semester = semester.trim(),
                        instructorName = instructorName.trim(),
                        description = description.trim(),
                        imagePath = newImagePath
                    )
                ).onSuccess { _events.emit("تمت إضافة المادة بنجاح") }
                    .onFailure { _events.emit(it.message ?: "تعذر إضافة المادة") }
            } else {
                subjectRepo.updateSubject(
                    existing.copy(
                        name = name.trim(),
                        major = major.trim(),
                        academicYear = academicYear.trim(),
                        semester = semester.trim(),
                        instructorName = instructorName.trim(),
                        description = description.trim(),
                        imagePath = newImagePath
                    ),
                    oldImagePath = existing.imagePath
                ).onSuccess { _events.emit("تم تحديث المادة بنجاح") }
                    .onFailure { _events.emit(it.message ?: "تعذر تحديث المادة") }
            }
        }
    }

    fun deleteSubject(subject: SubjectEntity) {
        viewModelScope.launch {
            subjectRepo.deleteSubject(subject)
                .onSuccess { _events.emit("تم حذف المادة") }
                .onFailure { _events.emit(it.message ?: "تعذر حذف المادة") }
        }
    }

    fun saveLecture(
        existing: LectureEntity?,
        subjectId: Long,
        lectureNumber: Int,
        title: String,
        description: String,
        pickedPdfUri: Uri?
    ) {
        viewModelScope.launch {
            val stored = if (pickedPdfUri != null) {
                val res = fileManager.copyPdfToInternalStorage(pickedPdfUri)
                if (res.isFailure) {
                    _events.emit(res.exceptionOrNull()?.message ?: "تعذر استيراد ملف PDF")
                    return@launch
                }
                res.getOrNull()
            } else null

            val pdfPath = stored?.path ?: existing?.pdfPath.orEmpty()
            val fileSize = stored?.sizeBytes ?: existing?.fileSizeBytes ?: 0L

            if (existing == null) {
                lectureRepo.addLecture(
                    LectureEntity(
                        subjectId = subjectId,
                        lectureNumber = lectureNumber,
                        title = title.trim(),
                        description = description.trim(),
                        pdfPath = pdfPath,
                        fileSizeBytes = fileSize
                    )
                ).onSuccess { _events.emit("تمت إضافة المحاضرة بنجاح") }
                    .onFailure { _events.emit(it.message ?: "تعذر إضافة المحاضرة") }
            } else {
                lectureRepo.updateLecture(
                    existing.copy(
                        subjectId = subjectId,
                        lectureNumber = lectureNumber,
                        title = title.trim(),
                        description = description.trim(),
                        pdfPath = pdfPath,
                        fileSizeBytes = fileSize
                    ),
                    oldPdfPath = existing.pdfPath
                ).onSuccess { _events.emit("تم تحديث المحاضرة بنجاح") }
                    .onFailure { _events.emit(it.message ?: "تعذر تحديث المحاضرة") }
            }
        }
    }

    fun deleteLecture(lecture: LectureEntity) {
        viewModelScope.launch {
            lectureRepo.deleteLecture(lecture)
                .onSuccess { _events.emit("تم حذف المحاضرة") }
                .onFailure { _events.emit(it.message ?: "تعذر حذف المحاضرة") }
        }
    }

    fun saveSummary(
        existing: SummaryEntity?,
        subjectId: Long,
        title: String,
        description: String,
        pickedPdfUri: Uri?
    ) {
        viewModelScope.launch {
            val stored = if (pickedPdfUri != null) {
                val res = fileManager.copyPdfToInternalStorage(pickedPdfUri)
                if (res.isFailure) {
                    _events.emit(res.exceptionOrNull()?.message ?: "تعذر استيراد ملف PDF")
                    return@launch
                }
                res.getOrNull()
            } else null

            val pdfPath = stored?.path ?: existing?.pdfPath.orEmpty()
            val fileSize = stored?.sizeBytes ?: existing?.fileSizeBytes ?: 0L

            if (existing == null) {
                summaryRepo.addSummary(
                    SummaryEntity(
                        subjectId = subjectId,
                        title = title.trim(),
                        description = description.trim(),
                        pdfPath = pdfPath,
                        fileSizeBytes = fileSize
                    )
                ).onSuccess { _events.emit("تمت إضافة الملخص بنجاح") }
                    .onFailure { _events.emit(it.message ?: "تعذر إضافة الملخص") }
            } else {
                summaryRepo.updateSummary(
                    existing.copy(
                        subjectId = subjectId,
                        title = title.trim(),
                        description = description.trim(),
                        pdfPath = pdfPath,
                        fileSizeBytes = fileSize
                    ),
                    oldPdfPath = existing.pdfPath
                ).onSuccess { _events.emit("تم تحديث الملخص بنجاح") }
                    .onFailure { _events.emit(it.message ?: "تعذر تحديث الملخص") }
            }
        }
    }

    fun deleteSummary(summary: SummaryEntity) {
        viewModelScope.launch {
            summaryRepo.deleteSummary(summary)
                .onSuccess { _events.emit("تم حذف الملخص") }
                .onFailure { _events.emit(it.message ?: "تعذر حذف الملخص") }
        }
    }

    fun saveExam(
        existing: ExamEntity?,
        subject: SubjectEntity,
        examDateMillis: Long,
        examTime: String,
        examType: String,
        hall: String,
        academicYear: String,
        semester: String
    ) {
        viewModelScope.launch {
            if (existing == null) {
                examRepo.addExam(
                    ExamEntity(
                        subjectId = subject.id,
                        subjectName = subject.name,
                        examDateMillis = examDateMillis,
                        examTime = examTime.trim(),
                        examType = examType,
                        hall = hall.trim(),
                        academicYear = academicYear.trim(),
                        semester = semester.trim()
                    )
                ).onSuccess { _events.emit("تمت إضافة موعد الامتحان") }
                    .onFailure { _events.emit(it.message ?: "تعذر إضافة الامتحان") }
            } else {
                examRepo.updateExam(
                    existing.copy(
                        subjectId = subject.id,
                        subjectName = subject.name,
                        examDateMillis = examDateMillis,
                        examTime = examTime.trim(),
                        examType = examType,
                        hall = hall.trim(),
                        academicYear = academicYear.trim(),
                        semester = semester.trim()
                    )
                ).onSuccess { _events.emit("تم تحديث موعد الامتحان") }
                    .onFailure { _events.emit(it.message ?: "تعذر تحديث الامتحان") }
            }
        }
    }

    fun deleteExam(exam: ExamEntity) {
        viewModelScope.launch {
            examRepo.deleteExam(exam)
                .onSuccess { _events.emit("تم حذف الامتحان") }
                .onFailure { _events.emit(it.message ?: "تعذر حذف الامتحان") }
        }
    }

    fun saveQuiz(
        existing: QuizEntity?,
        subjectId: Long,
        title: String,
        description: String,
        durationMinutes: Int
    ) {
        viewModelScope.launch {
            if (existing == null) {
                quizRepo.addQuiz(
                    QuizEntity(
                        subjectId = subjectId,
                        title = title.trim(),
                        description = description.trim(),
                        durationMinutes = durationMinutes.coerceAtLeast(1)
                    )
                ).onSuccess { _events.emit("تم إنشاء الاختبار بنجاح") }
                    .onFailure { _events.emit(it.message ?: "تعذر إنشاء الاختبار") }
            } else {
                quizRepo.updateQuiz(
                    existing.copy(
                        subjectId = subjectId,
                        title = title.trim(),
                        description = description.trim(),
                        durationMinutes = durationMinutes.coerceAtLeast(1)
                    )
                ).onSuccess { _events.emit("تم تحديث الاختبار بنجاح") }
                    .onFailure { _events.emit(it.message ?: "تعذر تحديث الاختبار") }
            }
        }
    }

    fun deleteQuiz(quiz: QuizEntity) {
        viewModelScope.launch {
            quizRepo.deleteQuiz(quiz)
                .onSuccess { _events.emit("تم حذف الاختبار") }
                .onFailure { _events.emit(it.message ?: "تعذر حذف الاختبار") }
        }
    }

    fun saveQuestionWithAnswers(
        existingQuestion: QuestionEntity?,
        quizId: Long,
        questionText: String,
        questionType: String,
        explanation: String,
        orderIndex: Int,
        answers: List<AnswerEntity>
    ) {
        viewModelScope.launch {
            if (existingQuestion == null) {
                quizRepo.addQuestionWithAnswers(
                    QuestionEntity(
                        quizId = quizId,
                        questionText = questionText.trim(),
                        questionType = questionType,
                        explanation = explanation.trim(),
                        orderIndex = orderIndex
                    ),
                    answers
                ).onSuccess { _events.emit("تمت إضافة السؤال بنجاح") }
                    .onFailure { _events.emit(it.message ?: "تعذر إضافة السؤال") }
            } else {
                quizRepo.updateQuestionWithAnswers(
                    existingQuestion.copy(
                        questionText = questionText.trim(),
                        questionType = questionType,
                        explanation = explanation.trim(),
                        orderIndex = orderIndex
                    ),
                    answers
                ).onSuccess { _events.emit("تم تحديث السؤال بنجاح") }
                    .onFailure { _events.emit(it.message ?: "تعذر تحديث السؤال") }
            }
        }
    }

    fun deleteQuestion(question: QuestionEntity) {
        viewModelScope.launch {
            quizRepo.deleteQuestion(question)
                .onSuccess { _events.emit("تم حذف السؤال") }
                .onFailure { _events.emit(it.message ?: "تعذر حذف السؤال") }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AdminViewModel(
                        subjectRepo = container.subjectRepository,
                        lectureRepo = container.lectureRepository,
                        summaryRepo = container.summaryRepository,
                        examRepo = container.examRepository,
                        quizRepo = container.quizRepository,
                        authRepo = container.authRepository,
                        prefsRepo = container.preferencesRepository,
                        fileManager = container.fileManager
                    ) as T
                }
            }
    }
}
