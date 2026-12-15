package com.example.ui.screens.subjects

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.entity.LectureEntity
import com.example.data.local.entity.SummaryEntity
import com.example.ui.components.AcademicBadge
import com.example.ui.components.AppEmptyState
import com.example.ui.components.DocumentItemCard
import com.example.ui.components.ExamCard
import com.example.ui.components.GlobalSearchBar
import com.example.ui.components.QuizCard
import com.example.ui.components.SubjectCard
import com.example.ui.viewmodel.StudentUiState
import java.io.File

@Composable
fun SubjectsScreen(
    uiState: StudentUiState,
    onOpenSubject: (Long) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedYear by remember { mutableStateOf("الكل") }

    val availableYears = remember(uiState.subjects) {
        listOf("الكل") + uiState.subjects.map { it.academicYear }.filter { it.isNotBlank() }.distinct()
    }

    val filteredSubjects = remember(uiState.subjects, searchQuery, selectedYear) {
        uiState.subjects.filter { subject ->
            val matchesQuery = searchQuery.isBlank() ||
                subject.name.contains(searchQuery, ignoreCase = true) ||
                subject.major.contains(searchQuery, ignoreCase = true) ||
                subject.instructorName.contains(searchQuery, ignoreCase = true)
            val matchesYear = selectedYear == "الكل" || subject.academicYear == selectedYear
            matchesQuery && matchesYear
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = "المواد الدراسية",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            GlobalSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "ابحث عن مادة، تخصص، أو مدرس..."
            )
            if (availableYears.size > 1) {
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableYears) { year ->
                        FilterChip(
                            selected = selectedYear == year,
                            onClick = { selectedYear = year },
                            label = { Text(year) }
                        )
                    }
                }
            }
        }

        if (uiState.subjects.isEmpty()) {
            AppEmptyState(
                title = "لا توجد مواد دراسية حالياً",
                description = "ستظهر المواد الدراسية المضافة هنا مع تفاصيل المدرس والتخصص."
            )
        } else if (filteredSubjects.isEmpty()) {
            AppEmptyState(
                title = "لا توجد مواد مطابقة",
                description = "جرب تعديل كلمة البحث أو اختيار سنة دراسية أخرى."
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 260.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredSubjects, key = { it.id }) { subject ->
                    SubjectCard(
                        subject = subject,
                        onClick = { onOpenSubject(subject.id) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDetailScreen(
    subjectId: Long,
    uiState: StudentUiState,
    onBack: () -> Unit,
    onOpenPdf: (title: String, pdfPath: String, itemType: String, itemId: Long, sizeBytes: Long) -> Unit,
    onToggleFavoriteLecture: (Long) -> Unit,
    onToggleFavoriteSummary: (Long) -> Unit,
    onToggleOfflineLecture: (LectureEntity) -> Unit,
    onToggleOfflineSummary: (SummaryEntity) -> Unit,
    onExportPdf: (String, android.net.Uri) -> Unit,
    onStartQuiz: (Long) -> Unit
) {
    val subject = remember(uiState.subjects, subjectId) {
        uiState.subjects.find { it.id == subjectId }
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var pendingExportPath by remember { mutableStateOf<String?>(null) }
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val path = pendingExportPath
        if (uri != null && path != null) {
            onExportPdf(path, uri)
        }
        pendingExportPath = null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(subject?.name ?: "تفاصيل المادة") },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("subject_detail_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "رجوع"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        if (subject == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                AppEmptyState(
                    title = "لم يتم العثور على المادة",
                    description = "ربما تم حذف هذه المادة."
                )
            }
            return@Scaffold
        }

        val lectures = remember(uiState.lectures, subjectId) {
            uiState.lectures.filter { it.subjectId == subjectId }.sortedBy { it.lectureNumber }
        }
        val summaries = remember(uiState.summaries, subjectId) {
            uiState.summaries.filter { it.subjectId == subjectId }
        }
        val exams = remember(uiState.exams, subjectId) {
            uiState.exams.filter { it.subjectId == subjectId }.sortedBy { it.examDateMillis }
        }
        val quizzes = remember(uiState.quizzes, subjectId) {
            uiState.quizzes.filter { it.quiz.subjectId == subjectId }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Subject Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    )
            ) {
                val imageFile = subject.imagePath?.let { File(it) }?.takeIf { it.exists() }
                if (imageFile != null) {
                    AsyncImage(
                        model = imageFile,
                        contentDescription = subject.name,
                        contentScale = ContentScale.Crop,
                        alpha = 0.25f,
                        modifier = Modifier.matchParentSize()
                    )
                }
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (subject.major.isNotBlank()) {
                            AcademicBadge(
                                text = subject.major,
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White
                            )
                        }
                        if (subject.academicYear.isNotBlank()) {
                            AcademicBadge(
                                text = subject.academicYear,
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White
                            )
                        }
                        if (subject.semester.isNotBlank()) {
                            AcademicBadge(
                                text = subject.semester,
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "المدرس: ${subject.instructorName.ifBlank { "غير محدد" }}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                    if (subject.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = subject.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
            }

            val tabs = listOf(
                "المحاضرات (${lectures.size})",
                "الملخصات (${summaries.size})",
                "الامتحانات (${exams.size})",
                "الاختبارات (${quizzes.size})"
            )
            SecondaryTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(label, maxLines = 1) }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                when (selectedTab) {
                    0 -> {
                        if (lectures.isEmpty()) {
                            item {
                                AppEmptyState(
                                    title = "لا توجد محاضرات لهذه المادة",
                                    description = "سيظهر محتوى المحاضرات هنا فور إضافته من لوحة المسؤول."
                                )
                            }
                        } else {
                            items(lectures, key = { it.id }) { lec ->
                                DocumentItemCard(
                                    title = lec.title,
                                    subjectName = subject.name,
                                    description = lec.description,
                                    badgeLabel = "محاضرة #${lec.lectureNumber}",
                                    createdAtMillis = lec.createdAt,
                                    fileSizeBytes = lec.fileSizeBytes,
                                    isFavorite = lec.id in uiState.favoriteLectureIds,
                                    isOfflineSaved = lec.id in uiState.downloadedLectureIds,
                                    onOpenPdf = { onOpenPdf(lec.title, lec.pdfPath, "LECTURE", lec.id, lec.fileSizeBytes) },
                                    onToggleFavorite = { onToggleFavoriteLecture(lec.id) },
                                    onToggleOffline = { onToggleOfflineLecture(lec) },
                                    onExportPdf = {
                                        pendingExportPath = lec.pdfPath
                                        exportLauncher.launch("${lec.title}.pdf")
                                    }
                                )
                            }
                        }
                    }
                    1 -> {
                        if (summaries.isEmpty()) {
                            item {
                                AppEmptyState(
                                    title = "لا توجد ملخصات لهذه المادة",
                                    description = "يمكن إضافة ملخصات PDF مرتبطة بهذه المادة من لوحة المسؤول."
                                )
                            }
                        } else {
                            items(summaries, key = { it.id }) { sum ->
                                DocumentItemCard(
                                    title = sum.title,
                                    subjectName = subject.name,
                                    description = sum.description,
                                    badgeLabel = "ملخص",
                                    createdAtMillis = sum.createdAt,
                                    fileSizeBytes = sum.fileSizeBytes,
                                    isFavorite = sum.id in uiState.favoriteSummaryIds,
                                    isOfflineSaved = sum.id in uiState.downloadedSummaryIds,
                                    onOpenPdf = { onOpenPdf(sum.title, sum.pdfPath, "SUMMARY", sum.id, sum.fileSizeBytes) },
                                    onToggleFavorite = { onToggleFavoriteSummary(sum.id) },
                                    onToggleOffline = { onToggleOfflineSummary(sum) },
                                    onExportPdf = {
                                        pendingExportPath = sum.pdfPath
                                        exportLauncher.launch("${sum.title}.pdf")
                                    }
                                )
                            }
                        }
                    }
                    2 -> {
                        if (exams.isEmpty()) {
                            item {
                                AppEmptyState(
                                    title = "لا توجد امتحانات مجدولة لهذه المادة",
                                    description = "لم يتم تحديد مواعيد امتحانات لهذه المادة بعد."
                                )
                            }
                        } else {
                            items(exams, key = { it.id }) { exam ->
                                ExamCard(exam = exam)
                            }
                        }
                    }
                    3 -> {
                        if (quizzes.isEmpty()) {
                            item {
                                AppEmptyState(
                                    title = "لا توجد اختبارات لهذه المادة",
                                    description = "يمكن إنشاء اختبارات تفاعلية وربطها بهذه المادة من لوحة المسؤول."
                                )
                            }
                        } else {
                            items(quizzes, key = { it.quiz.id }) { quiz ->
                                QuizCard(
                                    quizWithDetails = quiz,
                                    onStartQuiz = { onStartQuiz(quiz.quiz.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
