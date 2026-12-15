package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.data.files.AppFileManager
import com.example.data.local.entity.ExamEntity
import com.example.data.local.entity.LectureEntity
import com.example.data.local.entity.QuestionWithAnswers
import com.example.data.local.entity.QuizResultEntity
import com.example.data.local.entity.QuizWithDetails
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.SummaryEntity
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.ContentTypes
import com.example.data.repository.ExamRepository
import com.example.data.repository.LectureRepository
import com.example.data.repository.QuizEvaluationSummary
import com.example.data.repository.QuizGrader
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

data class StudentUiState(
    val subjects: List<SubjectEntity> = emptyList(),
    val lectures: List<LectureEntity> = emptyList(),
    val summaries: List<SummaryEntity> = emptyList(),
    val exams: List<ExamEntity> = emptyList(),
    val quizzes: List<QuizWithDetails> = emptyList(),
    val quizResults: List<QuizResultEntity> = emptyList(),
    val favoriteLectureIds: Set<Long> = emptySet(),
    val favoriteSummaryIds: Set<Long> = emptySet(),
    val downloadedLectureIds: Set<Long> = emptySet(),
    val downloadedSummaryIds: Set<Long> = emptySet(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val studentName: String = "",
    val globalSearchQuery: String = ""
)

class StudentViewModel(
    private val subjectRepo: SubjectRepository,
    private val lectureRepo: LectureRepository,
    private val summaryRepo: SummaryRepository,
    private val examRepo: ExamRepository,
    private val quizRepo: QuizRepository,
    private val prefsRepo: UserPreferencesRepository,
    val fileManager: AppFileManager
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val favoritesAndDownloads = combine(
        lectureRepo.allFavorites,
        lectureRepo.allDownloads
    ) { favs, dls ->
        Pair(favs, dls)
    }

    private val academicContent = combine(
        subjectRepo.allSubjects,
        lectureRepo.allLectures,
        summaryRepo.allSummaries,
        examRepo.allExams
    ) { subjects, lectures, summaries, exams ->
        AcademicBundle(subjects, lectures, summaries, exams)
    }

    private val quizAndPrefs = combine(
        quizRepo.allQuizzes,
        quizRepo.allResults,
        prefsRepo.themeMode,
        prefsRepo.studentName
    ) { quizzes, results, theme, name ->
        QuizPrefsBundle(quizzes, results, theme, name)
    }

    val uiState: StateFlow<StudentUiState> = combine(
        academicContent,
        quizAndPrefs,
        favoritesAndDownloads,
        searchQuery
    ) { academic, qp, favDl, query ->
        val (favs, dls) = favDl
        StudentUiState(
            subjects = academic.subjects,
            lectures = academic.lectures,
            summaries = academic.summaries,
            exams = academic.exams,
            quizzes = qp.quizzes,
            quizResults = qp.results,
            favoriteLectureIds = favs.filter { it.itemType == ContentTypes.LECTURE }.map { it.itemId }.toSet(),
            favoriteSummaryIds = favs.filter { it.itemType == ContentTypes.SUMMARY }.map { it.itemId }.toSet(),
            downloadedLectureIds = dls.filter { it.itemType == ContentTypes.LECTURE }.map { it.itemId }.toSet(),
            downloadedSummaryIds = dls.filter { it.itemType == ContentTypes.SUMMARY }.map { it.itemId }.toSet(),
            themeMode = qp.themeMode,
            studentName = qp.studentName,
            globalSearchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StudentUiState()
    )

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setStudentName(name: String) {
        viewModelScope.launch {
            prefsRepo.setStudentName(name)
            _events.emit("تم تحديث الاسم بنجاح")
        }
    }

    fun toggleFavoriteLecture(lectureId: Long) {
        viewModelScope.launch {
            lectureRepo.toggleFavorite(ContentTypes.LECTURE, lectureId)
                .onSuccess { added ->
                    _events.emit(if (added) "تمت الإضافة إلى المفضلة" else "تمت الإزالة من المفضلة")
                }
                .onFailure { _events.emit(it.message ?: "حدث خطأ غير متوقع") }
        }
    }

    fun toggleFavoriteSummary(summaryId: Long) {
        viewModelScope.launch {
            lectureRepo.toggleFavorite(ContentTypes.SUMMARY, summaryId)
                .onSuccess { added ->
                    _events.emit(if (added) "تمت الإضافة إلى المفضلة" else "تمت الإزالة من المفضلة")
                }
                .onFailure { _events.emit(it.message ?: "حدث خطأ غير متوقع") }
        }
    }

    fun toggleOfflineLecture(lecture: LectureEntity) {
        viewModelScope.launch {
            lectureRepo.toggleOfflineSave(
                itemType = ContentTypes.LECTURE,
                itemId = lecture.id,
                pdfPath = lecture.pdfPath,
                sizeBytes = lecture.fileSizeBytes
            ).onSuccess { saved ->
                _events.emit(if (saved) "تم حفظ المحاضرة للقراءة دون إنترنت" else "تم إلغاء الحفظ دون إنترنت")
            }.onFailure { _events.emit(it.message ?: "حدث خطأ غير متوقع") }
        }
    }

    fun toggleOfflineSummary(summary: SummaryEntity) {
        viewModelScope.launch {
            lectureRepo.toggleOfflineSave(
                itemType = ContentTypes.SUMMARY,
                itemId = summary.id,
                pdfPath = summary.pdfPath,
                sizeBytes = summary.fileSizeBytes
            ).onSuccess { saved ->
                _events.emit(if (saved) "تم حفظ الملخص للقراءة دون إنترنت" else "تم إلغاء الحفظ دون إنترنت")
            }.onFailure { _events.emit(it.message ?: "حدث خطأ غير متوقع") }
        }
    }

    fun exportPdf(internalPath: String, destinationUri: Uri) {
        viewModelScope.launch {
            fileManager.exportPdfToUri(internalPath, destinationUri)
                .onSuccess { _events.emit("تم تنزيل نسخة من ملف PDF بنجاح") }
                .onFailure { _events.emit(it.message ?: "تعذر تنزيل الملف") }
        }
    }

    suspend fun evaluateAndSaveQuiz(
        quizDetails: QuizWithDetails,
        questions: List<QuestionWithAnswers>,
        selectedAnswers: Map<Long, Set<Long>>
    ): QuizEvaluationSummary {
        val summary = QuizGrader.evaluate(questions, selectedAnswers)
        val resultEntity = QuizResultEntity(
            quizId = quizDetails.quiz.id,
            subjectId = quizDetails.quiz.subjectId,
            quizTitle = quizDetails.quiz.title,
            subjectName = quizDetails.subject?.name ?: "مادة دراسية",
            score = summary.correctCount,
            totalQuestions = summary.totalQuestions,
            percentage = summary.percentage,
            correctCount = summary.correctCount
        )
        quizRepo.saveResult(resultEntity)
        return summary
    }

    fun clearQuizResults() {
        viewModelScope.launch {
            quizRepo.clearResults()
                .onSuccess { _events.emit("تم مسح سجل النتائج") }
                .onFailure { _events.emit(it.message ?: "تعذر مسح السجل") }
        }
    }

    private data class AcademicBundle(
        val subjects: List<SubjectEntity>,
        val lectures: List<LectureEntity>,
        val summaries: List<SummaryEntity>,
        val exams: List<ExamEntity>
    )

    private data class QuizPrefsBundle(
        val quizzes: List<QuizWithDetails>,
        val results: List<QuizResultEntity>,
        val themeMode: ThemeMode,
        val studentName: String
    )

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return StudentViewModel(
                        subjectRepo = container.subjectRepository,
                        lectureRepo = container.lectureRepository,
                        summaryRepo = container.summaryRepository,
                        examRepo = container.examRepository,
                        quizRepo = container.quizRepository,
                        prefsRepo = container.preferencesRepository,
                        fileManager = container.fileManager
                    ) as T
                }
            }
    }
}
