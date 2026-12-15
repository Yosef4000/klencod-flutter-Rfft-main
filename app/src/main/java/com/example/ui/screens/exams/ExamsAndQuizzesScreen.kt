package com.example.ui.screens.exams

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.AcademicBadge
import com.example.ui.components.AppEmptyState
import com.example.ui.components.ExamCard
import com.example.ui.components.QuizCard
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.viewmodel.StudentUiState
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamsAndQuizzesScreen(
    uiState: StudentUiState,
    initialTab: Int = 0,
    onStartQuiz: (Long) -> Unit,
    onClearResults: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    LaunchedEffect(initialTab) {
        selectedTab = initialTab
    }

    var examFilter by remember { mutableStateOf("القادمة") }
    val todayStart = remember { FormatUtils.startOfTodayMillis() }

    val filteredExams = remember(uiState.exams, examFilter, todayStart) {
        when (examFilter) {
            "القادمة" -> uiState.exams.filter { it.examDateMillis >= todayStart }
            "نظري" -> uiState.exams.filter { it.examType == "نظري" }
            "عملي" -> uiState.exams.filter { it.examType == "عملي" }
            else -> uiState.exams
        }.sortedBy { it.examDateMillis }
    }

    val tabs = listOf("جدول الامتحانات", "الاختبارات التفاعلية", "سجل النتائج")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(top = 14.dp)
        ) {
            Text(
                text = "الامتحانات والاختبارات",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(label, maxLines = 1) }
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("القادمة", "الكل", "نظري", "عملي")) { option ->
                                FilterChip(
                                    selected = examFilter == option,
                                    onClick = { examFilter = option },
                                    label = { Text(option) }
                                )
                            }
                        }
                    }

                    if (filteredExams.isEmpty()) {
                        item {
                            AppEmptyState(
                                title = "لا توجد امتحانات مجدولة حالياً",
                                description = if (uiState.exams.isEmpty()) {
                                    "عند إضافة مواعيد الامتحانات من لوحة الإدارة ستُرتب هنا زمنياً."
                                } else {
                                    "لا توجد امتحانات ضمن التصفية المحددة."
                                }
                            )
                        }
                    } else {
                        items(filteredExams, key = { it.id }) { exam ->
                            ExamCard(exam = exam)
                        }
                    }
                }
            }
            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_quiz_banner_1797284375818),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(74.dp, 54.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "تدرب عبر الاختبارات التفاعلية",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "تصحيح تلقائي مع شرح الإجابات وحفظ النتائج",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.quizzes.isEmpty()) {
                        item {
                            AppEmptyState(
                                title = "لا توجد اختبارات تفاعلية حالياً",
                                description = "يمكن إنشاء اختبارات وإضافة أسئلة اختيار من متعدد وصح أو خطأ من لوحة المسؤول."
                            )
                        }
                    } else {
                        items(uiState.quizzes, key = { it.quiz.id }) { quiz ->
                            QuizCard(
                                quizWithDetails = quiz,
                                onStartQuiz = { onStartQuiz(quiz.quiz.id) }
                            )
                        }
                    }
                }
            }
            2 -> {
                val results = uiState.quizResults
                val avgPct = if (results.isNotEmpty()) results.map { it.percentage }.average().toInt() else 0
                val bestPct = results.maxOfOrNull { it.percentage } ?: 0

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (results.isEmpty()) {
                        item {
                            AppEmptyState(
                                title = "لا توجد نتائج اختبارات سابقة",
                                description = "أكمل اختباراً تفاعلياً واحداً على الأقل لعرض إحصائيات تقدمك هنا."
                            )
                        }
                    } else {
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "إحصائيات التقدم",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        TextButton(onClick = onClearResults) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteSweep,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("مسح السجل")
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        ProgressStatTile(
                                            label = "الاختبارات",
                                            value = "${results.size}",
                                            modifier = Modifier.weight(1f)
                                        )
                                        ProgressStatTile(
                                            label = "المتوسط",
                                            value = "$avgPct%",
                                            modifier = Modifier.weight(1f)
                                        )
                                        ProgressStatTile(
                                            label = "أعلى درجة",
                                            value = "$bestPct%",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }

                        items(results, key = { it.id }) { res ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = res.quizTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = res.subjectName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${FormatUtils.formatDateTime(res.completedAt)} • ${res.correctCount}/${res.totalQuestions}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    AcademicBadge(
                                        text = "${res.percentage}%",
                                        containerColor = if (res.percentage >= 50) {
                                            EmeraldSuccess.copy(alpha = 0.15f)
                                        } else {
                                            MaterialTheme.colorScheme.errorContainer
                                        },
                                        contentColor = if (res.percentage >= 50) {
                                            EmeraldSuccess
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(vertical = 12.dp, horizontal = 8.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
