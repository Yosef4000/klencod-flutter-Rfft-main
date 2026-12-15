package com.example.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ExamEntity
import com.example.data.local.entity.LectureEntity
import com.example.data.local.entity.QuizEntity
import com.example.data.local.entity.QuizWithDetails
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.SummaryEntity
import com.example.ui.components.AcademicBadge
import com.example.ui.components.AppEmptyState
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.viewmodel.AdminUiState
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.StudentUiState
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    adminUiState: AdminUiState,
    studentUiState: StudentUiState,
    adminViewModel: AdminViewModel,
    onBack: () -> Unit
) {
    val isLoggedIn = !adminUiState.loggedInAdminUsername.isNullOrBlank()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showChangePassword by remember { mutableStateOf(false) }

    // Dialog states
    var showSubjectDialog by remember { mutableStateOf(false) }
    var editingSubject by remember { mutableStateOf<SubjectEntity?>(null) }
    var deletingSubject by remember { mutableStateOf<SubjectEntity?>(null) }

    var showLectureDialog by remember { mutableStateOf(false) }
    var editingLecture by remember { mutableStateOf<LectureEntity?>(null) }
    var deletingLecture by remember { mutableStateOf<LectureEntity?>(null) }

    var showSummaryDialog by remember { mutableStateOf(false) }
    var editingSummary by remember { mutableStateOf<SummaryEntity?>(null) }
    var deletingSummary by remember { mutableStateOf<SummaryEntity?>(null) }

    var showExamDialog by remember { mutableStateOf(false) }
    var editingExam by remember { mutableStateOf<ExamEntity?>(null) }
    var deletingExam by remember { mutableStateOf<ExamEntity?>(null) }

    var showQuizDialog by remember { mutableStateOf(false) }
    var editingQuiz by remember { mutableStateOf<QuizEntity?>(null) }
    var deletingQuiz by remember { mutableStateOf<QuizEntity?>(null) }
    var managingQuestionsQuizId by remember { mutableStateOf<Long?>(null) }

    val subjectMap = remember(studentUiState.subjects) {
        studentUiState.subjects.associateBy { it.id }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isLoggedIn) "لوحة المسؤول" else "بوابة الإدارة")
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                actions = {
                    if (isLoggedIn) {
                        IconButton(onClick = { showChangePassword = true }) {
                            Icon(Icons.Default.Key, contentDescription = "تغيير كلمة المرور")
                        }
                        IconButton(onClick = { adminViewModel.logoutAdmin() }) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "تسجيل الخروج")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            if (isLoggedIn && selectedTab in 1..5) {
                FloatingActionButton(
                    onClick = {
                        when (selectedTab) {
                            1 -> { editingSubject = null; showSubjectDialog = true }
                            2 -> { editingLecture = null; showLectureDialog = true }
                            3 -> { editingSummary = null; showSummaryDialog = true }
                            4 -> { editingExam = null; showExamDialog = true }
                            5 -> { editingQuiz = null; showQuizDialog = true }
                        }
                    },
                    modifier = Modifier.testTag("admin_fab_add")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "إضافة")
                }
            }
        }
    ) { innerPadding ->
        if (!isLoggedIn) {
            AdminAuthGate(
                isAdminConfigured = adminUiState.isAdminConfigured,
                onRegisterFirstAdmin = adminViewModel::registerFirstAdmin,
                onLogin = adminViewModel::loginAdmin,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
            return@Scaffold
        }

        val tabs = listOf("الإحصائيات", "المواد", "المحاضرات", "الملخصات", "الامتحانات", "الاختبارات")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            SecondaryScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 12.dp
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    val stats = adminUiState.stats
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "إحصائيات المحتوى التعليمي",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminStatCard("المواد", stats.subjectsCount, Modifier.weight(1f))
                                AdminStatCard("المحاضرات", stats.lecturesCount, Modifier.weight(1f))
                                AdminStatCard("الملخصات", stats.summariesCount, Modifier.weight(1f))
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminStatCard("الامتحانات", stats.examsCount, Modifier.weight(1f))
                                AdminStatCard("الاختبارات", stats.quizzesCount, Modifier.weight(1f))
                                AdminStatCard("الأسئلة", stats.questionsCount, Modifier.weight(1f))
                            }
                        }
                        item {
                            AdminStatCard("نتائج الطلاب المسجلة", stats.resultsCount, Modifier.fillMaxWidth())
                        }
                        item {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "إجراءات سريعة",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { editingSubject = null; showSubjectDialog = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("إضافة مادة دراسية جديدة")
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (studentUiState.subjects.isNotEmpty()) {
                                            editingLecture = null; showLectureDialog = true
                                        } else {
                                            selectedTab = 1
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("إضافة محاضرة (ملف PDF)")
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (studentUiState.subjects.isNotEmpty()) {
                                            editingSummary = null; showSummaryDialog = true
                                        } else {
                                            selectedTab = 1
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("إضافة ملخص (ملف PDF)")
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (studentUiState.subjects.isNotEmpty()) {
                                            editingExam = null; showExamDialog = true
                                        } else {
                                            selectedTab = 1
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("إضافة موعد امتحان")
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (studentUiState.subjects.isNotEmpty()) {
                                            editingQuiz = null; showQuizDialog = true
                                        } else {
                                            selectedTab = 1
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("إنشاء اختبار تفاعلي")
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (studentUiState.subjects.isEmpty()) {
                        AppEmptyState(
                            title = "لا توجد مواد مضافة",
                            description = "اضغط على زر + لإضافة أول مادة دراسية.",
                            actionLabel = "إضافة مادة",
                            onAction = { editingSubject = null; showSubjectDialog = true }
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(studentUiState.subjects, key = { it.id }) { subject ->
                                AdminManageRowCard(
                                    title = subject.name,
                                    subtitle = "${subject.major} • ${subject.instructorName}".trim(' ', '•'),
                                    badge = subject.academicYear.ifBlank { null },
                                    onEdit = { editingSubject = subject; showSubjectDialog = true },
                                    onDelete = { deletingSubject = subject }
                                )
                            }
                        }
                    }
                }
                2 -> {
                    if (studentUiState.subjects.isEmpty()) {
                        AppEmptyState(
                            title = "أضف مادة دراسية أولاً",
                            description = "يجب وجود مادة دراسية واحدة على الأقل لربط المحاضرات بها.",
                            actionLabel = "إضافة مادة",
                            onAction = { selectedTab = 1; showSubjectDialog = true }
                        )
                    } else if (studentUiState.lectures.isEmpty()) {
                        AppEmptyState(
                            title = "لا توجد محاضرات مضافة",
                            description = "اضغط على زر + لاختيار ملف PDF وإضافة محاضرة جديدة.",
                            actionLabel = "إضافة محاضرة",
                            onAction = { editingLecture = null; showLectureDialog = true }
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(studentUiState.lectures, key = { it.id }) { lec ->
                                AdminManageRowCard(
                                    title = lec.title,
                                    subtitle = subjectMap[lec.subjectId]?.name ?: "",
                                    badge = "محاضرة #${lec.lectureNumber}",
                                    onEdit = { editingLecture = lec; showLectureDialog = true },
                                    onDelete = { deletingLecture = lec }
                                )
                            }
                        }
                    }
                }
                3 -> {
                    if (studentUiState.subjects.isEmpty()) {
                        AppEmptyState(
                            title = "أضف مادة دراسية أولاً",
                            description = "يجب وجود مادة دراسية واحدة على الأقل لربط الملخصات بها."
                        )
                    } else if (studentUiState.summaries.isEmpty()) {
                        AppEmptyState(
                            title = "لا توجد ملخصات مضافة",
                            description = "اضغط على زر + لاختيار ملف PDF وإضافة ملخص جديد.",
                            actionLabel = "إضافة ملخص",
                            onAction = { editingSummary = null; showSummaryDialog = true }
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(studentUiState.summaries, key = { it.id }) { sum ->
                                AdminManageRowCard(
                                    title = sum.title,
                                    subtitle = subjectMap[sum.subjectId]?.name ?: "",
                                    badge = FormatUtils.formatFileSize(sum.fileSizeBytes),
                                    onEdit = { editingSummary = sum; showSummaryDialog = true },
                                    onDelete = { deletingSummary = sum }
                                )
                            }
                        }
                    }
                }
                4 -> {
                    if (studentUiState.subjects.isEmpty()) {
                        AppEmptyState(
                            title = "أضف مادة دراسية أولاً",
                            description = "يجب وجود مادة دراسية واحدة على الأقل لجدولة امتحان لها."
                        )
                    } else if (studentUiState.exams.isEmpty()) {
                        AppEmptyState(
                            title = "لا توجد امتحانات مجدولة",
                            description = "اضغط على زر + لإضافة موعد امتحان جديد.",
                            actionLabel = "إضافة امتحان",
                            onAction = { editingExam = null; showExamDialog = true }
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(studentUiState.exams, key = { it.id }) { exam ->
                                AdminManageRowCard(
                                    title = exam.subjectName,
                                    subtitle = "${FormatUtils.formatDate(exam.examDateMillis)} • ${exam.examTime} • القاعة ${exam.hall}",
                                    badge = exam.examType,
                                    onEdit = { editingExam = exam; showExamDialog = true },
                                    onDelete = { deletingExam = exam }
                                )
                            }
                        }
                    }
                }
                5 -> {
                    if (studentUiState.subjects.isEmpty()) {
                        AppEmptyState(
                            title = "أضف مادة دراسية أولاً",
                            description = "يجب وجود مادة دراسية واحدة على الأقل لإنشاء اختبار."
                        )
                    } else if (studentUiState.quizzes.isEmpty()) {
                        AppEmptyState(
                            title = "لا توجد اختبارات منشأة",
                            description = "اضغط على زر + لإنشاء اختبار ثم أضف أسئلته وإجاباته.",
                            actionLabel = "إنشاء اختبار",
                            onAction = { editingQuiz = null; showQuizDialog = true }
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(studentUiState.quizzes, key = { it.quiz.id }) { quizItem ->
                                AdminQuizRowCard(
                                    quizWithDetails = quizItem,
                                    onManageQuestions = { managingQuestionsQuizId = quizItem.quiz.id },
                                    onEdit = { editingQuiz = quizItem.quiz; showQuizDialog = true },
                                    onDelete = { deletingQuiz = quizItem.quiz }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // CRUD Dialogs
    if (showSubjectDialog) {
        SubjectFormDialog(
            existing = editingSubject,
            onDismiss = { showSubjectDialog = false },
            onSave = { name, major, year, semester, instructor, desc, imgUri, removeImg ->
                adminViewModel.saveSubject(
                    existing = editingSubject,
                    name = name,
                    major = major,
                    academicYear = year,
                    semester = semester,
                    instructorName = instructor,
                    description = desc,
                    pickedImageUri = imgUri,
                    removeExistingImage = removeImg
                )
                showSubjectDialog = false
            }
        )
    }

    if (showLectureDialog && studentUiState.subjects.isNotEmpty()) {
        LectureFormDialog(
            existing = editingLecture,
            subjects = studentUiState.subjects,
            onDismiss = { showLectureDialog = false },
            onSave = { subjId, num, title, desc, pdfUri ->
                adminViewModel.saveLecture(editingLecture, subjId, num, title, desc, pdfUri)
                showLectureDialog = false
            }
        )
    }

    if (showSummaryDialog && studentUiState.subjects.isNotEmpty()) {
        SummaryFormDialog(
            existing = editingSummary,
            subjects = studentUiState.subjects,
            onDismiss = { showSummaryDialog = false },
            onSave = { subjId, title, desc, pdfUri ->
                adminViewModel.saveSummary(editingSummary, subjId, title, desc, pdfUri)
                showSummaryDialog = false
            }
        )
    }

    if (showExamDialog && studentUiState.subjects.isNotEmpty()) {
        ExamFormDialog(
            existing = editingExam,
            subjects = studentUiState.subjects,
            onDismiss = { showExamDialog = false },
            onSave = { subj, dateMillis, time, type, hall, year, semester ->
                adminViewModel.saveExam(editingExam, subj, dateMillis, time, type, hall, year, semester)
                showExamDialog = false
            }
        )
    }

    if (showQuizDialog && studentUiState.subjects.isNotEmpty()) {
        QuizFormDialog(
            existing = editingQuiz,
            subjects = studentUiState.subjects,
            onDismiss = { showQuizDialog = false },
            onSave = { subjId, title, desc, duration ->
                adminViewModel.saveQuiz(editingQuiz, subjId, title, desc, duration)
                showQuizDialog = false
            }
        )
    }

    val managingQuiz = managingQuestionsQuizId?.let { qid ->
        studentUiState.quizzes.find { it.quiz.id == qid }
    }
    if (managingQuiz != null) {
        QuizQuestionsManagerDialog(
            quizWithDetails = managingQuiz,
            onDismiss = { managingQuestionsQuizId = null },
            onSaveQuestion = { existingQ, text, type, explanation, order, answers ->
                adminViewModel.saveQuestionWithAnswers(
                    existingQuestion = existingQ,
                    quizId = managingQuiz.quiz.id,
                    questionText = text,
                    questionType = type,
                    explanation = explanation,
                    orderIndex = order,
                    answers = answers
                )
            },
            onDeleteQuestion = { adminViewModel.deleteQuestion(it) }
        )
    }

    if (showChangePassword) {
        ChangeAdminPasswordDialog(
            onDismiss = { showChangePassword = false },
            onConfirm = { cur, newP, conf ->
                adminViewModel.changePassword(cur, newP, conf)
                showChangePassword = false
            }
        )
    }

    deletingSubject?.let { subj ->
        ConfirmDeleteDialog(
            title = "حذف المادة",
            message = "سيتم حذف \"${subj.name}\" وجميع المحاضرات والملخصات والامتحانات والاختبارات المرتبطة بها.",
            onConfirm = {
                adminViewModel.deleteSubject(subj)
                deletingSubject = null
            },
            onDismiss = { deletingSubject = null }
        )
    }
    deletingLecture?.let { lec ->
        ConfirmDeleteDialog(
            title = "حذف المحاضرة",
            message = "هل تريد حذف \"${lec.title}\"؟",
            onConfirm = {
                adminViewModel.deleteLecture(lec)
                deletingLecture = null
            },
            onDismiss = { deletingLecture = null }
        )
    }
    deletingSummary?.let { sum ->
        ConfirmDeleteDialog(
            title = "حذف الملخص",
            message = "هل تريد حذف \"${sum.title}\"؟",
            onConfirm = {
                adminViewModel.deleteSummary(sum)
                deletingSummary = null
            },
            onDismiss = { deletingSummary = null }
        )
    }
    deletingExam?.let { ex ->
        ConfirmDeleteDialog(
            title = "حذف الامتحان",
            message = "هل تريد حذف موعد امتحان \"${ex.subjectName}\"؟",
            onConfirm = {
                adminViewModel.deleteExam(ex)
                deletingExam = null
            },
            onDismiss = { deletingExam = null }
        )
    }
    deletingQuiz?.let { qz ->
        ConfirmDeleteDialog(
            title = "حذف الاختبار",
            message = "سيتم حذف \"${qz.title}\" وجميع أسئلته.",
            onConfirm = {
                adminViewModel.deleteQuiz(qz)
                deletingQuiz = null
            },
            onDismiss = { deletingQuiz = null }
        )
    }
}

@Composable
private fun AdminAuthGate(
    isAdminConfigured: Boolean,
    onRegisterFirstAdmin: (String, String, String, String) -> Unit,
    onLogin: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(20.dp)
            ) {
                Icon(
                    imageVector = if (isAdminConfigured) Icons.Default.Lock else Icons.Default.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isAdminConfigured) "تسجيل دخول المسؤول" else "إعداد حساب المسؤول لأول مرة",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isAdminConfigured) {
                        "أدخل بيانات المسؤول للوصول إلى لوحة إدارة المحتوى."
                    } else {
                        "أنشئ حساب المسؤول لحماية لوحة إدارة المواد والمحاضرات والاختبارات."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("اسم المستخدم") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_username_input")
                )

                if (!isAdminConfigured) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("الاسم المعروض (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(if (isAdminConfigured) "كلمة المرور" else "كلمة المرور (6 أحرف على الأقل)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input")
                )

                if (!isAdminConfigured) {
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("تأكيد كلمة المرور") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_confirm_password_input")
                    )
                }

                Button(
                    onClick = {
                        if (isAdminConfigured) {
                            onLogin(username, password)
                        } else {
                            onRegisterFirstAdmin(username, displayName, password, confirmPassword)
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_auth_submit_button")
                ) {
                    Text(if (isAdminConfigured) "دخول" else "إنشاء الحساب والدخول")
                }
            }
        }
    }
}

@Composable
private fun AdminStatCard(
    label: String,
    count: Int,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(vertical = 16.dp, horizontal = 10.dp)
    ) {
        Text(
            text = "$count",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AdminManageRowCard(
    title: String,
    subtitle: String,
    badge: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (!badge.isNullOrBlank()) {
                    AcademicBadge(text = badge)
                    Spacer(Modifier.height(6.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "تعديل", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun AdminQuizRowCard(
    quizWithDetails: QuizWithDetails,
    onManageQuestions: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    AcademicBadge(text = "${quizWithDetails.questions.size} سؤال")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = quizWithDetails.quiz.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = quizWithDetails.subject?.name ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "تعديل", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onManageQuestions,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Quiz, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("إدارة الأسئلة والإجابات (${quizWithDetails.questions.size})")
            }
        }
    }
}
