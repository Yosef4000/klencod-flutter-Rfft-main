package com.example.ui.screens.admin

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.AnswerEntity
import com.example.data.local.entity.ExamEntity
import com.example.data.local.entity.LectureEntity
import com.example.data.local.entity.QuestionEntity
import com.example.data.local.entity.QuestionType
import com.example.data.local.entity.QuestionWithAnswers
import com.example.data.local.entity.QuizEntity
import com.example.data.local.entity.QuizWithDetails
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.SummaryEntity
import com.example.util.FormatUtils

@Composable
fun SubjectFormDialog(
    existing: SubjectEntity?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        major: String,
        academicYear: String,
        semester: String,
        instructor: String,
        description: String,
        pickedImageUri: Uri?,
        removeExistingImage: Boolean
    ) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var major by remember { mutableStateOf(existing?.major.orEmpty()) }
    var academicYear by remember { mutableStateOf(existing?.academicYear.orEmpty()) }
    var semester by remember { mutableStateOf(existing?.semester.orEmpty()) }
    var instructor by remember { mutableStateOf(existing?.instructorName.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }
    var removeExistingImage by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedImageUri = uri
            removeExistingImage = false
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "إضافة مادة دراسية" else "تعديل المادة",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم المادة *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = major,
                    onValueChange = { major = it },
                    label = { Text("التخصص") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = academicYear,
                        onValueChange = { academicYear = it },
                        label = { Text("السنة الدراسية") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = semester,
                        onValueChange = { semester = it },
                        label = { Text("الفصل") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = instructor,
                    onValueChange = { instructor = it },
                    label = { Text("اسم المدرس") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("وصف المادة") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when {
                            pickedImageUri != null -> "تم اختيار صورة جديدة"
                            !removeExistingImage && !existing?.imagePath.isNullOrBlank() -> "تغيير صورة المادة"
                            else -> "اختيار صورة للمادة (اختياري)"
                        }
                    )
                }
                if (!removeExistingImage && (pickedImageUri != null || !existing?.imagePath.isNullOrBlank())) {
                    TextButton(
                        onClick = {
                            pickedImageUri = null
                            removeExistingImage = true
                        }
                    ) {
                        Text("إزالة الصورة", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(name, major, academicYear, semester, instructor, description, pickedImageUri, removeExistingImage)
                },
                enabled = name.isNotBlank()
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectDropdownSelector(
    subjects: List<SubjectEntity>,
    selectedSubject: SubjectEntity?,
    onSelect: (SubjectEntity) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedSubject?.name ?: "اختر المادة الدراسية",
            onValueChange = {},
            readOnly = true,
            label = { Text("المادة الدراسية *") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            subjects.forEach { subj ->
                DropdownMenuItem(
                    text = { Text(subj.name) },
                    onClick = {
                        onSelect(subj)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun LectureFormDialog(
    existing: LectureEntity?,
    subjects: List<SubjectEntity>,
    onDismiss: () -> Unit,
    onSave: (subjectId: Long, lectureNumber: Int, title: String, description: String, pickedPdfUri: Uri?) -> Unit
) {
    var selectedSubject by remember {
        mutableStateOf(subjects.find { it.id == existing?.subjectId } ?: subjects.firstOrNull())
    }
    var lectureNumberText by remember { mutableStateOf((existing?.lectureNumber ?: 1).toString()) }
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var pickedPdfUri by remember { mutableStateOf<Uri?>(null) }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pickedPdfUri = uri
        }
    }

    val hasPdf = pickedPdfUri != null || !existing?.pdfPath.isNullOrBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "إضافة محاضرة" else "تعديل المحاضرة",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                SubjectDropdownSelector(
                    subjects = subjects,
                    selectedSubject = selectedSubject,
                    onSelect = { selectedSubject = it }
                )
                OutlinedTextField(
                    value = lectureNumberText,
                    onValueChange = { lectureNumberText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("رقم المحاضرة *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان المحاضرة *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("وصف المحاضرة") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when {
                            pickedPdfUri != null -> "تم اختيار ملف PDF جديد"
                            !existing?.pdfPath.isNullOrBlank() -> "تغيير ملف PDF الحالي"
                            else -> "اختيار ملف PDF من الهاتف *"
                        }
                    )
                }
                if (hasPdf) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("ملف PDF جاهز", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val subj = selectedSubject ?: return@Button
                    val num = lectureNumberText.toIntOrNull() ?: 1
                    onSave(subj.id, num, title, description, pickedPdfUri)
                },
                enabled = selectedSubject != null && title.isNotBlank() && hasPdf
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun SummaryFormDialog(
    existing: SummaryEntity?,
    subjects: List<SubjectEntity>,
    onDismiss: () -> Unit,
    onSave: (subjectId: Long, title: String, description: String, pickedPdfUri: Uri?) -> Unit
) {
    var selectedSubject by remember {
        mutableStateOf(subjects.find { it.id == existing?.subjectId } ?: subjects.firstOrNull())
    }
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var pickedPdfUri by remember { mutableStateOf<Uri?>(null) }

    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pickedPdfUri = uri
        }
    }

    val hasPdf = pickedPdfUri != null || !existing?.pdfPath.isNullOrBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "إضافة ملخص" else "تعديل الملخص",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                SubjectDropdownSelector(
                    subjects = subjects,
                    selectedSubject = selectedSubject,
                    onSelect = { selectedSubject = it }
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان الملخص *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("وصف الملخص") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when {
                            pickedPdfUri != null -> "تم اختيار ملف PDF جديد"
                            !existing?.pdfPath.isNullOrBlank() -> "تغيير ملف PDF الحالي"
                            else -> "اختيار ملف PDF من الهاتف *"
                        }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val subj = selectedSubject ?: return@Button
                    onSave(subj.id, title, description, pickedPdfUri)
                },
                enabled = selectedSubject != null && title.isNotBlank() && hasPdf
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamFormDialog(
    existing: ExamEntity?,
    subjects: List<SubjectEntity>,
    onDismiss: () -> Unit,
    onSave: (
        subject: SubjectEntity,
        examDateMillis: Long,
        examTime: String,
        examType: String,
        hall: String,
        academicYear: String,
        semester: String
    ) -> Unit
) {
    var selectedSubject by remember {
        mutableStateOf(subjects.find { it.id == existing?.subjectId } ?: subjects.firstOrNull())
    }
    var examDateMillis by remember {
        mutableLongStateOf(existing?.examDateMillis ?: System.currentTimeMillis())
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var examTime by remember { mutableStateOf(existing?.examTime ?: "09:00 صباحاً") }
    var examType by remember { mutableStateOf(existing?.examType ?: "نظري") }
    var hall by remember { mutableStateOf(existing?.hall.orEmpty()) }
    var academicYear by remember {
        mutableStateOf(existing?.academicYear ?: selectedSubject?.academicYear.orEmpty())
    }
    var semester by remember {
        mutableStateOf(existing?.semester ?: selectedSubject?.semester.orEmpty())
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = examDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { examDateMillis = it }
                        showDatePicker = false
                    }
                ) { Text("تأكيد") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("إلغاء") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "إضافة موعد امتحان" else "تعديل موعد الامتحان",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                SubjectDropdownSelector(
                    subjects = subjects,
                    selectedSubject = selectedSubject,
                    onSelect = {
                        selectedSubject = it
                        if (academicYear.isBlank()) academicYear = it.academicYear
                        if (semester.isBlank()) semester = it.semester
                    }
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Event, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("التاريخ: ${FormatUtils.formatDate(examDateMillis)}")
                }
                OutlinedTextField(
                    value = examTime,
                    onValueChange = { examTime = it },
                    label = { Text("ساعة الامتحان *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("نظري", "عملي").forEach { typeOption ->
                        FilterChip(
                            selected = examType == typeOption,
                            onClick = { examType = typeOption },
                            label = { Text(typeOption) }
                        )
                    }
                }
                OutlinedTextField(
                    value = hall,
                    onValueChange = { hall = it },
                    label = { Text("القاعة *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = academicYear,
                        onValueChange = { academicYear = it },
                        label = { Text("السنة") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = semester,
                        onValueChange = { semester = it },
                        label = { Text("الفصل") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val subj = selectedSubject ?: return@Button
                    onSave(subj, examDateMillis, examTime, examType, hall, academicYear, semester)
                },
                enabled = selectedSubject != null && examTime.isNotBlank() && hall.isNotBlank()
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun QuizFormDialog(
    existing: QuizEntity?,
    subjects: List<SubjectEntity>,
    onDismiss: () -> Unit,
    onSave: (subjectId: Long, title: String, description: String, durationMinutes: Int) -> Unit
) {
    var selectedSubject by remember {
        mutableStateOf(subjects.find { it.id == existing?.subjectId } ?: subjects.firstOrNull())
    }
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var durationText by remember { mutableStateOf((existing?.durationMinutes ?: 15).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "إنشاء اختبار جديد" else "تعديل الاختبار",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                SubjectDropdownSelector(
                    subjects = subjects,
                    selectedSubject = selectedSubject,
                    onSelect = { selectedSubject = it }
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان الاختبار *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("وصف الاختبار") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("المدة بالدقائق") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val subj = selectedSubject ?: return@Button
                    val duration = durationText.toIntOrNull() ?: 15
                    onSave(subj.id, title, description, duration)
                },
                enabled = selectedSubject != null && title.isNotBlank()
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun QuizQuestionsManagerDialog(
    quizWithDetails: QuizWithDetails,
    onDismiss: () -> Unit,
    onSaveQuestion: (
        existing: QuestionEntity?,
        questionText: String,
        questionType: String,
        explanation: String,
        orderIndex: Int,
        answers: List<AnswerEntity>
    ) -> Unit,
    onDeleteQuestion: (QuestionEntity) -> Unit
) {
    var editingQuestion by remember { mutableStateOf<QuestionWithAnswers?>(null) }
    var showAddQuestion by remember { mutableStateOf(false) }

    if (showAddQuestion || editingQuestion != null) {
        QuestionFormDialog(
            existing = editingQuestion,
            defaultOrder = quizWithDetails.questions.size + 1,
            onDismiss = {
                showAddQuestion = false
                editingQuestion = null
            },
            onSave = { text, type, explanation, order, answers ->
                onSaveQuestion(editingQuestion?.question, text, type, explanation, order, answers)
                showAddQuestion = false
                editingQuestion = null
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "أسئلة: ${quizWithDetails.quiz.title}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { showAddQuestion = true }) {
                    Icon(Icons.Default.Add, contentDescription = "إضافة سؤال")
                }
            }
        },
        text = {
            if (quizWithDetails.questions.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "لا توجد أسئلة مضافة بعد",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { showAddQuestion = true }) {
                        Text("إضافة أول سؤال")
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                ) {
                    itemsIndexed(quizWithDetails.questions.sortedBy { it.question.orderIndex }) { idx, qa ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${idx + 1}. ${qa.question.questionText}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val typeLabel = runCatching {
                                        QuestionType.valueOf(qa.question.questionType).arabicLabel
                                    }.getOrDefault("")
                                    Text(
                                        text = "$typeLabel • ${qa.answers.size} خيارات",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { editingQuestion = qa }) {
                                    Icon(Icons.Default.Edit, contentDescription = "تعديل")
                                }
                                IconButton(onClick = { onDeleteQuestion(qa.question) }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "حذف",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("إغلاق") }
        }
    )
}

@Composable
private fun QuestionFormDialog(
    existing: QuestionWithAnswers?,
    defaultOrder: Int,
    onDismiss: () -> Unit,
    onSave: (
        questionText: String,
        questionType: String,
        explanation: String,
        orderIndex: Int,
        answers: List<AnswerEntity>
    ) -> Unit
) {
    var questionText by remember { mutableStateOf(existing?.question?.questionText.orEmpty()) }
    var questionType by remember {
        mutableStateOf(
            runCatching {
                QuestionType.valueOf(existing?.question?.questionType ?: QuestionType.SINGLE_CHOICE.name)
            }.getOrDefault(QuestionType.SINGLE_CHOICE)
        )
    }
    var explanation by remember { mutableStateOf(existing?.question?.explanation.orEmpty()) }
    var orderIndex by remember { mutableIntStateOf(existing?.question?.orderIndex ?: defaultOrder) }

    val optionTexts = remember {
        mutableStateListOf<String>().apply {
            val existingAns = existing?.answers.orEmpty()
            if (existingAns.isNotEmpty()) {
                addAll(existingAns.map { it.answerText })
            } else {
                add("")
                add("")
                add("")
            }
        }
    }
    val optionCorrect = remember {
        mutableStateListOf<Boolean>().apply {
            val existingAns = existing?.answers.orEmpty()
            if (existingAns.isNotEmpty()) {
                addAll(existingAns.map { it.isCorrect })
            } else {
                add(true)
                add(false)
                add(false)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "إضافة سؤال" else "تعديل السؤال",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text("نوع السؤال", style = MaterialTheme.typography.labelLarge)
                QuestionType.entries.forEach { type ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                questionType = type
                                if (type == QuestionType.TRUE_FALSE) {
                                    optionTexts.clear()
                                    optionTexts.addAll(listOf("صح", "خطأ"))
                                    optionCorrect.clear()
                                    optionCorrect.addAll(listOf(true, false))
                                } else {
                                    if (optionTexts.size < 2) {
                                        optionTexts.clear()
                                        optionTexts.addAll(listOf("", ""))
                                        optionCorrect.clear()
                                        optionCorrect.addAll(listOf(true, false))
                                    }
                                    if (type == QuestionType.SINGLE_CHOICE) {
                                        val firstTrue = optionCorrect.indexOfFirst { it }.let { if (it >= 0) it else 0 }
                                        for (i in optionCorrect.indices) {
                                            optionCorrect[i] = (i == firstTrue)
                                        }
                                    }
                                }
                            }
                    ) {
                        RadioButton(
                            selected = questionType == type,
                            onClick = null
                        )
                        Text(type.arabicLabel, style = MaterialTheme.typography.bodyMedium)
                    }
                }

                OutlinedTextField(
                    value = questionText,
                    onValueChange = { questionText = it },
                    label = { Text("نص السؤال *") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("الخيارات (حدد الإجابة الصحيحة)", style = MaterialTheme.typography.labelLarge)
                optionTexts.forEachIndexed { idx, txt ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (questionType == QuestionType.MULTIPLE_CHOICE) {
                            Checkbox(
                                checked = optionCorrect[idx],
                                onCheckedChange = { optionCorrect[idx] = it }
                            )
                        } else {
                            RadioButton(
                                selected = optionCorrect[idx],
                                onClick = {
                                    for (i in optionCorrect.indices) {
                                        optionCorrect[i] = (i == idx)
                                    }
                                }
                            )
                        }
                        OutlinedTextField(
                            value = txt,
                            onValueChange = { optionTexts[idx] = it },
                            label = { Text("خيار ${idx + 1}") },
                            readOnly = questionType == QuestionType.TRUE_FALSE,
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        if (questionType != QuestionType.TRUE_FALSE && optionTexts.size > 2) {
                            IconButton(
                                onClick = {
                                    optionTexts.removeAt(idx)
                                    optionCorrect.removeAt(idx)
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف خيار")
                            }
                        }
                    }
                }

                if (questionType != QuestionType.TRUE_FALSE && optionTexts.size < 6) {
                    OutlinedButton(
                        onClick = {
                            optionTexts.add("")
                            optionCorrect.add(false)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("إضافة خيار جديد")
                    }
                }

                OutlinedTextField(
                    value = explanation,
                    onValueChange = { explanation = it },
                    label = { Text("تفسير الإجابة (يظهر بعد الحل)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val validAnswers = optionTexts.indices
                .filter { optionTexts[it].isNotBlank() }
                .map { idx ->
                    AnswerEntity(
                        questionId = existing?.question?.id ?: 0L,
                        answerText = optionTexts[idx].trim(),
                        isCorrect = optionCorrect[idx]
                    )
                }
            val canSave = questionText.isNotBlank() &&
                validAnswers.size >= 2 &&
                validAnswers.any { it.isCorrect }

            Button(
                onClick = {
                    onSave(questionText, questionType.name, explanation, orderIndex, validAnswers)
                },
                enabled = canSave
            ) {
                Text("حفظ السؤال")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun ChangeAdminPasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (current: String, newPass: String, confirmPass: String) -> Unit
) {
    var current by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تغيير كلمة مرور المسؤول", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = current,
                    onValueChange = { current = it },
                    label = { Text("كلمة المرور الحالية") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it },
                    label = { Text("كلمة المرور الجديدة (6 أحرف+)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPass,
                    onValueChange = { confirmPass = it },
                    label = { Text("تأكيد كلمة المرور الجديدة") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(current, newPass, confirmPass) },
                enabled = current.isNotBlank() && newPass.length >= 6 && confirmPass.isNotBlank()
            ) {
                Text("تحديث")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
