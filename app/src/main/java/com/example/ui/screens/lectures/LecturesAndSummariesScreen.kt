package com.example.ui.screens.lectures

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.LectureEntity
import com.example.data.local.entity.SummaryEntity
import com.example.ui.components.AppEmptyState
import com.example.ui.components.DocumentItemCard
import com.example.ui.components.GlobalSearchBar
import com.example.ui.viewmodel.StudentUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LecturesAndSummariesScreen(
    uiState: StudentUiState,
    initialTab: Int = 0,
    onOpenPdf: (title: String, pdfPath: String, itemType: String, itemId: Long, sizeBytes: Long) -> Unit,
    onToggleFavoriteLecture: (Long) -> Unit,
    onToggleFavoriteSummary: (Long) -> Unit,
    onToggleOfflineLecture: (LectureEntity) -> Unit,
    onToggleOfflineSummary: (SummaryEntity) -> Unit,
    onExportPdf: (String, android.net.Uri) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(initialTab) }
    LaunchedEffect(initialTab) {
        selectedTab = initialTab
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedSubjectId by remember { mutableStateOf<Long?>(null) }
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

    val tabs = listOf("المحاضرات", "الملخصات", "المفضلة", "دون إنترنت")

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
                text = "المحاضرات والملخصات",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            GlobalSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "ابحث عن محاضرة أو ملخص...",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            if (uiState.subjects.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedSubjectId == null,
                            onClick = { selectedSubjectId = null },
                            label = { Text("جميع المواد") }
                        )
                    }
                    items(uiState.subjects, key = { it.id }) { subject ->
                        FilterChip(
                            selected = selectedSubjectId == subject.id,
                            onClick = {
                                selectedSubjectId = if (selectedSubjectId == subject.id) null else subject.id
                            },
                            label = { Text(subject.name) }
                        )
                    }
                }
            }
            SecondaryScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 12.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }
        }

        val filteredLectures = remember(uiState.lectures, searchQuery, selectedSubjectId) {
            uiState.lectures.filter { lec ->
                (selectedSubjectId == null || lec.subjectId == selectedSubjectId) &&
                    (searchQuery.isBlank() ||
                        lec.title.contains(searchQuery, ignoreCase = true) ||
                        lec.description.contains(searchQuery, ignoreCase = true))
            }
        }

        val filteredSummaries = remember(uiState.summaries, searchQuery, selectedSubjectId) {
            uiState.summaries.filter { sum ->
                (selectedSubjectId == null || sum.subjectId == selectedSubjectId) &&
                    (searchQuery.isBlank() ||
                        sum.title.contains(searchQuery, ignoreCase = true) ||
                        sum.description.contains(searchQuery, ignoreCase = true))
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            when (selectedTab) {
                0 -> {
                    if (filteredLectures.isEmpty()) {
                        item {
                            AppEmptyState(
                                title = "لا توجد محاضرات حالياً",
                                description = if (uiState.lectures.isEmpty()) {
                                    "لم تتم إضافة أي محاضرات بعد. أضف محاضرات PDF من لوحة المسؤول."
                                } else {
                                    "لا توجد محاضرات مطابقة لخيارات البحث أو التصفية."
                                }
                            )
                        }
                    } else {
                        items(filteredLectures, key = { "lec_${it.id}" }) { lec ->
                            val subjectName = subjectMap[lec.subjectId]?.name ?: "مادة دراسية"
                            DocumentItemCard(
                                title = lec.title,
                                subjectName = subjectName,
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
                    if (filteredSummaries.isEmpty()) {
                        item {
                            AppEmptyState(
                                title = "لا توجد ملخصات حالياً",
                                description = if (uiState.summaries.isEmpty()) {
                                    "لم تتم إضافة أي ملخصات بعد. أضف ملخصات PDF من لوحة المسؤول."
                                } else {
                                    "لا توجد ملخصات مطابقة لخيارات البحث أو التصفية."
                                }
                            )
                        }
                    } else {
                        items(filteredSummaries, key = { "sum_${it.id}" }) { sum ->
                            val subjectName = subjectMap[sum.subjectId]?.name ?: "مادة دراسية"
                            DocumentItemCard(
                                title = sum.title,
                                subjectName = subjectName,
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
                    val favLectures = filteredLectures.filter { it.id in uiState.favoriteLectureIds }
                    val favSummaries = filteredSummaries.filter { it.id in uiState.favoriteSummaryIds }
                    if (favLectures.isEmpty() && favSummaries.isEmpty()) {
                        item {
                            AppEmptyState(
                                title = "قائمة المفضلة فارغة",
                                description = "اضغط على أيقونة القلب في أي محاضرة أو ملخص لحفظه للوصول السريع."
                            )
                        }
                    } else {
                        items(favLectures, key = { "fav_lec_${it.id}" }) { lec ->
                            val subjectName = subjectMap[lec.subjectId]?.name ?: "مادة دراسية"
                            DocumentItemCard(
                                title = lec.title,
                                subjectName = subjectName,
                                description = lec.description,
                                badgeLabel = "محاضرة #${lec.lectureNumber}",
                                createdAtMillis = lec.createdAt,
                                fileSizeBytes = lec.fileSizeBytes,
                                isFavorite = true,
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
                        items(favSummaries, key = { "fav_sum_${it.id}" }) { sum ->
                            val subjectName = subjectMap[sum.subjectId]?.name ?: "مادة دراسية"
                            DocumentItemCard(
                                title = sum.title,
                                subjectName = subjectName,
                                description = sum.description,
                                badgeLabel = "ملخص",
                                createdAtMillis = sum.createdAt,
                                fileSizeBytes = sum.fileSizeBytes,
                                isFavorite = true,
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
                3 -> {
                    val savedLectures = filteredLectures.filter { it.id in uiState.downloadedLectureIds }
                    val savedSummaries = filteredSummaries.filter { it.id in uiState.downloadedSummaryIds }
                    if (savedLectures.isEmpty() && savedSummaries.isEmpty()) {
                        item {
                            AppEmptyState(
                                title = "لا توجد ملفات محفوظة دون إنترنت",
                                description = "اضغط على أيقونة الحفظ في أي محاضرة أو ملخص لتكون متاحة لك دون اتصال."
                            )
                        }
                    } else {
                        items(savedLectures, key = { "dl_lec_${it.id}" }) { lec ->
                            val subjectName = subjectMap[lec.subjectId]?.name ?: "مادة دراسية"
                            DocumentItemCard(
                                title = lec.title,
                                subjectName = subjectName,
                                description = lec.description,
                                badgeLabel = "محاضرة #${lec.lectureNumber}",
                                createdAtMillis = lec.createdAt,
                                fileSizeBytes = lec.fileSizeBytes,
                                isFavorite = lec.id in uiState.favoriteLectureIds,
                                isOfflineSaved = true,
                                onOpenPdf = { onOpenPdf(lec.title, lec.pdfPath, "LECTURE", lec.id, lec.fileSizeBytes) },
                                onToggleFavorite = { onToggleFavoriteLecture(lec.id) },
                                onToggleOffline = { onToggleOfflineLecture(lec) },
                                onExportPdf = {
                                    pendingExportPath = lec.pdfPath
                                    exportLauncher.launch("${lec.title}.pdf")
                                }
                            )
                        }
                        items(savedSummaries, key = { "dl_sum_${it.id}" }) { sum ->
                            val subjectName = subjectMap[sum.subjectId]?.name ?: "مادة دراسية"
                            DocumentItemCard(
                                title = sum.title,
                                subjectName = subjectName,
                                description = sum.description,
                                badgeLabel = "ملخص",
                                createdAtMillis = sum.createdAt,
                                fileSizeBytes = sum.fileSizeBytes,
                                isFavorite = sum.id in uiState.favoriteSummaryIds,
                                isOfflineSaved = true,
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
            }
        }
    }
}
