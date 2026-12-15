package com.example.ui.screens.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AppEmptyState
import com.example.ui.components.DocumentItemCard
import com.example.ui.components.ExamCard
import com.example.ui.components.GlobalSearchBar
import com.example.ui.components.QuizCard
import com.example.ui.components.SubjectCard
import com.example.ui.viewmodel.StudentUiState
import com.example.util.FormatUtils

@Composable
fun HomeScreen(
    uiState: StudentUiState,
    onSearchQueryChange: (String) -> Unit,
    onOpenSubject: (Long) -> Unit,
    onOpenAllSubjects: () -> Unit,
    onOpenLecturesTab: (initialSubTab: Int) -> Unit,
    onOpenExamsTab: (initialSubTab: Int) -> Unit,
    onOpenPdf: (title: String, pdfPath: String, itemType: String, itemId: Long, sizeBytes: Long) -> Unit,
    onToggleFavoriteLecture: (Long) -> Unit,
    onToggleFavoriteSummary: (Long) -> Unit,
    onToggleOfflineLecture: (com.example.data.local.entity.LectureEntity) -> Unit,
    onToggleOfflineSummary: (com.example.data.local.entity.SummaryEntity) -> Unit,
    onExportPdf: (String, android.net.Uri) -> Unit,
    onStartQuiz: (Long) -> Unit
) {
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

    val subjectMap = remember(uiState.subjects) {
        uiState.subjects.associateBy { it.id }
    }
    val todayStart = remember { FormatUtils.startOfTodayMillis() }
    val upcomingExams = remember(uiState.exams, todayStart) {
        uiState.exams.filter { it.examDateMillis >= todayStart }.take(3)
    }
    val latestLectures = remember(uiState.lectures) {
        uiState.lectures.take(4)
    }

    val query = uiState.globalSearchQuery.trim()
    val hasAnyContent = uiState.subjects.isNotEmpty() ||
        uiState.lectures.isNotEmpty() ||
        uiState.summaries.isNotEmpty() ||
        uiState.exams.isNotEmpty() ||
        uiState.quizzes.isNotEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner_1797284373396),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.22f,
                    modifier = Modifier.matchParentSize()
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.img_launcher_art_1797284375534),
                                contentDescription = "شعار رفيق الطالب",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "رفيق الطالب",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "منصتك التعليمية الشاملة",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = if (uiState.studentName.isNotBlank()) {
                            "مرحباً، ${uiState.studentName}"
                        } else {
                            "مرحباً بك في رفيق الطالب"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "نظّم موادك الدراسية، تصفح المحاضرات والملخصات، واستعد لامتحاناتك بثقة.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        // Global Search Bar
        item {
            GlobalSearchBar(
                query = uiState.globalSearchQuery,
                onQueryChange = onSearchQueryChange,
                placeholder = "ابحث في المواد، المحاضرات، الملخصات، الامتحانات...",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (query.isNotEmpty()) {
            val matchedSubjects = uiState.subjects.filter {
                it.name.contains(query, ignoreCase = true) ||
                    it.major.contains(query, ignoreCase = true) ||
                    it.instructorName.contains(query, ignoreCase = true)
            }
            val matchedLectures = uiState.lectures.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
            }
            val matchedSummaries = uiState.summaries.filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
            }
            val matchedExams = uiState.exams.filter {
                it.subjectName.contains(query, ignoreCase = true) ||
                    it.hall.contains(query, ignoreCase = true)
            }
            val matchedQuizzes = uiState.quizzes.filter {
                it.quiz.title.contains(query, ignoreCase = true) ||
                    (it.subject?.name?.contains(query, ignoreCase = true) == true)
            }

            val totalMatches = matchedSubjects.size + matchedLectures.size +
                matchedSummaries.size + matchedExams.size + matchedQuizzes.size

            if (totalMatches == 0) {
                item {
                    AppEmptyState(
                        title = "لا توجد نتائج مطابقة للبحث",
                        description = "لم نعثر على نتائج تطابق \"$query\". جرب كلمات بحث أخرى."
                    )
                }
            } else {
                if (matchedSubjects.isNotEmpty()) {
                    item {
                        SectionHeader(title = "المواد (${matchedSubjects.size})")
                    }
                    items(matchedSubjects, key = { "search_sub_${it.id}" }) { subject ->
                        SubjectCard(
                            subject = subject,
                            onClick = { onOpenSubject(subject.id) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
                if (matchedLectures.isNotEmpty()) {
                    item { SectionHeader(title = "المحاضرات (${matchedLectures.size})") }
                    items(matchedLectures, key = { "search_lec_${it.id}" }) { lec ->
                        val subjName = subjectMap[lec.subjectId]?.name ?: "مادة دراسية"
                        DocumentItemCard(
                            title = lec.title,
                            subjectName = subjName,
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
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
                if (matchedSummaries.isNotEmpty()) {
                    item { SectionHeader(title = "الملخصات (${matchedSummaries.size})") }
                    items(matchedSummaries, key = { "search_sum_${it.id}" }) { sum ->
                        val subjName = subjectMap[sum.subjectId]?.name ?: "مادة دراسية"
                        DocumentItemCard(
                            title = sum.title,
                            subjectName = subjName,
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
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
                if (matchedExams.isNotEmpty()) {
                    item { SectionHeader(title = "الامتحانات (${matchedExams.size})") }
                    items(matchedExams, key = { "search_ex_${it.id}" }) { exam ->
                        ExamCard(
                            exam = exam,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
                if (matchedQuizzes.isNotEmpty()) {
                    item { SectionHeader(title = "الاختبارات (${matchedQuizzes.size})") }
                    items(matchedQuizzes, key = { "search_qz_${it.quiz.id}" }) { quiz ->
                        QuizCard(
                            quizWithDetails = quiz,
                            onStartQuiz = { onStartQuiz(quiz.quiz.id) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        } else {
            // Quick Shortcuts Row + Interactive Quizzes Highlight
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenExamsTab(1) }
                            .testTag("home_quiz_shortcut_card")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_quiz_banner_1797284375818),
                                contentDescription = "الاختبارات التفاعلية",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(72.dp, 54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "الاختبارات التفاعلية",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = if (uiState.quizzes.isEmpty()) {
                                        "اختبر معلوماتك فور إضافة الاختبارات"
                                    } else {
                                        "${uiState.quizzes.size} اختبار متاح للتدريب والتقييم"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        QuickShortcutTile(
                            title = "الملخصات",
                            count = uiState.summaries.size,
                            icon = Icons.Default.AutoStories,
                            onClick = { onOpenLecturesTab(1) },
                            modifier = Modifier.weight(1f)
                        )
                        QuickShortcutTile(
                            title = "المفضلة",
                            count = uiState.favoriteLectureIds.size + uiState.favoriteSummaryIds.size,
                            icon = Icons.Default.Favorite,
                            onClick = { onOpenLecturesTab(2) },
                            modifier = Modifier.weight(1f)
                        )
                        QuickShortcutTile(
                            title = "الاختبارات",
                            count = uiState.quizzes.size,
                            icon = Icons.Default.Quiz,
                            onClick = { onOpenExamsTab(1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (!hasAnyContent) {
                item {
                    AppEmptyState(
                        title = "لا يوجد محتوى دراسي حالياً",
                        description = "ستظهر المواد الدراسية والمحاضرات والملخصات وجداول الامتحانات هنا فور إضافتها."
                    )
                }
            } else {
                // Subjects Section
                item {
                    SectionHeader(
                        title = "المواد الدراسية",
                        actionLabel = if (uiState.subjects.isNotEmpty()) "عرض الكل" else null,
                        onAction = onOpenAllSubjects
                    )
                }
                if (uiState.subjects.isEmpty()) {
                    item {
                        EmptyInlineNotice(text = "لا توجد مواد دراسية مضافة حالياً.")
                    }
                } else {
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.subjects.take(8), key = { it.id }) { subject ->
                                SubjectCard(
                                    subject = subject,
                                    onClick = { onOpenSubject(subject.id) },
                                    modifier = Modifier.width(240.dp)
                                )
                            }
                        }
                    }
                }

                // Latest Lectures Section
                item {
                    SectionHeader(
                        title = "أحدث المحاضرات",
                        actionLabel = if (uiState.lectures.isNotEmpty()) "عرض الكل" else null,
                        onAction = { onOpenLecturesTab(0) }
                    )
                }
                if (latestLectures.isEmpty()) {
                    item {
                        EmptyInlineNotice(text = "لا توجد محاضرات حالياً.")
                    }
                } else {
                    items(latestLectures, key = { "home_lec_${it.id}" }) { lec ->
                        val subjName = subjectMap[lec.subjectId]?.name ?: "مادة دراسية"
                        DocumentItemCard(
                            title = lec.title,
                            subjectName = subjName,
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
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // Upcoming Exams Section
                item {
                    SectionHeader(
                        title = "الامتحانات القادمة",
                        actionLabel = if (uiState.exams.isNotEmpty()) "جدول الامتحانات" else null,
                        onAction = { onOpenExamsTab(0) }
                    )
                }
                if (upcomingExams.isEmpty()) {
                    item {
                        EmptyInlineNotice(text = "لا توجد امتحانات قادمة مجدولة حالياً.")
                    }
                } else {
                    items(upcomingExams, key = { "home_ex_${it.id}" }) { exam ->
                        ExamCard(
                            exam = exam,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(text = actionLabel)
            }
        }
    }
}

@Composable
private fun QuickShortcutTile(
    title: String,
    count: Int,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyInlineNotice(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp)
        )
    }
}
