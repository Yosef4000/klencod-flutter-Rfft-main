package com.example.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.repository.ContentTypes
import com.example.ui.screens.account.AccountScreen
import com.example.ui.screens.admin.AdminScreen
import com.example.ui.screens.exams.ExamsAndQuizzesScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.lectures.LecturesAndSummariesScreen
import com.example.ui.screens.pdf.PdfViewerScreen
import com.example.ui.screens.quizzes.QuizPlayerScreen
import com.example.ui.screens.subjects.SubjectDetailScreen
import com.example.ui.screens.subjects.SubjectsScreen
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.StudentViewModel

object AppRoutes {
    const val HOME = "home"
    const val SUBJECTS = "subjects"
    const val LECTURES = "lectures"
    const val EXAMS = "exams"
    const val ACCOUNT = "account"
    const val SUBJECT_DETAIL = "subject_detail/{subjectId}"
    const val QUIZ_PLAYER = "quiz_player/{quizId}"
    const val PDF_VIEWER = "pdf_viewer?title={title}&path={path}&type={type}&id={id}&size={size}"
    const val ADMIN = "admin"

    fun subjectDetail(subjectId: Long) = "subject_detail/$subjectId"
    fun quizPlayer(quizId: Long) = "quiz_player/$quizId"
    fun pdfViewer(title: String, pdfPath: String, itemType: String, itemId: Long, sizeBytes: Long): String {
        val encTitle = Uri.encode(title)
        val encPath = Uri.encode(pdfPath)
        return "pdf_viewer?title=$encTitle&path=$encPath&type=$itemType&id=$itemId&size=$sizeBytes"
    }
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomTabs = listOf(
    BottomNavTab(AppRoutes.HOME, "الرئيسية", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    BottomNavTab(AppRoutes.SUBJECTS, "المواد", Icons.Filled.Book, Icons.Outlined.Book, "nav_subjects"),
    BottomNavTab(AppRoutes.LECTURES, "المحاضرات", Icons.Filled.Description, Icons.Outlined.Description, "nav_lectures"),
    BottomNavTab(AppRoutes.EXAMS, "الامتحانات", Icons.Filled.EventNote, Icons.Outlined.EventNote, "nav_exams"),
    BottomNavTab(AppRoutes.ACCOUNT, "حسابي", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle, "nav_account")
)

@Composable
fun RafiqAppRoot(
    studentViewModel: StudentViewModel,
    adminViewModel: AdminViewModel
) {
    val navController = rememberNavController()
    val studentUiState by studentViewModel.uiState.collectAsStateWithLifecycle()
    val adminUiState by adminViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var lecturesInitialTab by remember { mutableIntStateOf(0) }
    var examsInitialTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        studentViewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }
    LaunchedEffect(Unit) {
        adminViewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showMainNav = currentRoute in bottomTabs.map { it.route }
    val isWideScreen = LocalConfiguration.current.screenWidthDp >= 640

    val navigateToTopTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(AppRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showMainNav && !isWideScreen) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTopTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showMainNav && isWideScreen) {
                NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTopTab(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.HOME
                ) {
                    composable(AppRoutes.HOME) {
                        HomeScreen(
                            uiState = studentUiState,
                            onSearchQueryChange = studentViewModel::updateSearchQuery,
                            onOpenSubject = { id -> navController.navigate(AppRoutes.subjectDetail(id)) },
                            onOpenAllSubjects = { navigateToTopTab(AppRoutes.SUBJECTS) },
                            onOpenLecturesTab = { subTab ->
                                lecturesInitialTab = subTab
                                navigateToTopTab(AppRoutes.LECTURES)
                            },
                            onOpenExamsTab = { subTab ->
                                examsInitialTab = subTab
                                navigateToTopTab(AppRoutes.EXAMS)
                            },
                            onOpenPdf = { title, path, type, id, size ->
                                navController.navigate(AppRoutes.pdfViewer(title, path, type, id, size))
                            },
                            onToggleFavoriteLecture = studentViewModel::toggleFavoriteLecture,
                            onToggleFavoriteSummary = studentViewModel::toggleFavoriteSummary,
                            onToggleOfflineLecture = studentViewModel::toggleOfflineLecture,
                            onToggleOfflineSummary = studentViewModel::toggleOfflineSummary,
                            onExportPdf = studentViewModel::exportPdf,
                            onStartQuiz = { qid -> navController.navigate(AppRoutes.quizPlayer(qid)) }
                        )
                    }

                    composable(AppRoutes.SUBJECTS) {
                        SubjectsScreen(
                            uiState = studentUiState,
                            onOpenSubject = { id -> navController.navigate(AppRoutes.subjectDetail(id)) }
                        )
                    }

                    composable(AppRoutes.LECTURES) {
                        LecturesAndSummariesScreen(
                            uiState = studentUiState,
                            initialTab = lecturesInitialTab,
                            onOpenPdf = { title, path, type, id, size ->
                                navController.navigate(AppRoutes.pdfViewer(title, path, type, id, size))
                            },
                            onToggleFavoriteLecture = studentViewModel::toggleFavoriteLecture,
                            onToggleFavoriteSummary = studentViewModel::toggleFavoriteSummary,
                            onToggleOfflineLecture = studentViewModel::toggleOfflineLecture,
                            onToggleOfflineSummary = studentViewModel::toggleOfflineSummary,
                            onExportPdf = studentViewModel::exportPdf
                        )
                    }

                    composable(AppRoutes.EXAMS) {
                        ExamsAndQuizzesScreen(
                            uiState = studentUiState,
                            initialTab = examsInitialTab,
                            onStartQuiz = { qid -> navController.navigate(AppRoutes.quizPlayer(qid)) },
                            onClearResults = studentViewModel::clearQuizResults
                        )
                    }

                    composable(AppRoutes.ACCOUNT) {
                        AccountScreen(
                            uiState = studentUiState,
                            onSaveStudentName = studentViewModel::setStudentName,
                            onSelectThemeMode = studentViewModel::setThemeMode,
                            onOpenAdminPanel = { navController.navigate(AppRoutes.ADMIN) }
                        )
                    }

                    composable(
                        route = AppRoutes.SUBJECT_DETAIL,
                        arguments = listOf(navArgument("subjectId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val subjectId = backStackEntry.arguments?.getLong("subjectId") ?: 0L
                        SubjectDetailScreen(
                            subjectId = subjectId,
                            uiState = studentUiState,
                            onBack = { navController.popBackStack() },
                            onOpenPdf = { title, path, type, id, size ->
                                navController.navigate(AppRoutes.pdfViewer(title, path, type, id, size))
                            },
                            onToggleFavoriteLecture = studentViewModel::toggleFavoriteLecture,
                            onToggleFavoriteSummary = studentViewModel::toggleFavoriteSummary,
                            onToggleOfflineLecture = studentViewModel::toggleOfflineLecture,
                            onToggleOfflineSummary = studentViewModel::toggleOfflineSummary,
                            onExportPdf = studentViewModel::exportPdf,
                            onStartQuiz = { qid -> navController.navigate(AppRoutes.quizPlayer(qid)) }
                        )
                    }

                    composable(
                        route = AppRoutes.QUIZ_PLAYER,
                        arguments = listOf(navArgument("quizId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val quizId = backStackEntry.arguments?.getLong("quizId") ?: 0L
                        QuizPlayerScreen(
                            quizId = quizId,
                            uiState = studentUiState,
                            onSubmitQuiz = studentViewModel::evaluateAndSaveQuiz,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = AppRoutes.PDF_VIEWER,
                        arguments = listOf(
                            navArgument("title") { type = NavType.StringType; defaultValue = "عرض PDF" },
                            navArgument("path") { type = NavType.StringType; defaultValue = "" },
                            navArgument("type") { type = NavType.StringType; defaultValue = ContentTypes.LECTURE },
                            navArgument("id") { type = NavType.LongType; defaultValue = 0L },
                            navArgument("size") { type = NavType.LongType; defaultValue = 0L }
                        )
                    ) { backStackEntry ->
                        val title = Uri.decode(backStackEntry.arguments?.getString("title").orEmpty())
                        val path = Uri.decode(backStackEntry.arguments?.getString("path").orEmpty())
                        val type = backStackEntry.arguments?.getString("type") ?: ContentTypes.LECTURE
                        val id = backStackEntry.arguments?.getLong("id") ?: 0L
                        val isOffline = if (type == ContentTypes.LECTURE) {
                            id in studentUiState.downloadedLectureIds
                        } else {
                            id in studentUiState.downloadedSummaryIds
                        }

                        PdfViewerScreen(
                            title = title,
                            pdfPath = path,
                            isOfflineSaved = isOffline,
                            fileManager = studentViewModel.fileManager,
                            onToggleOfflineSave = {
                                if (type == ContentTypes.LECTURE) {
                                    studentUiState.lectures.find { it.id == id }?.let {
                                        studentViewModel.toggleOfflineLecture(it)
                                    }
                                } else {
                                    studentUiState.summaries.find { it.id == id }?.let {
                                        studentViewModel.toggleOfflineSummary(it)
                                    }
                                }
                            },
                            onExportPdf = { destUri -> studentViewModel.exportPdf(path, destUri) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(AppRoutes.ADMIN) {
                        AdminScreen(
                            adminUiState = adminUiState,
                            studentUiState = studentUiState,
                            adminViewModel = adminViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
