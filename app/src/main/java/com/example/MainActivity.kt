package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.preferences.ThemeMode
import com.example.ui.navigation.RafiqAppRoot
import com.example.ui.theme.RafiqAlTalibTheme
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.StudentViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as RafiqApplication).container

        setContent {
            val studentViewModel: StudentViewModel = viewModel(
                factory = StudentViewModel.factory(container)
            )
            val adminViewModel: AdminViewModel = viewModel(
                factory = AdminViewModel.factory(container)
            )
            val studentState by studentViewModel.uiState.collectAsStateWithLifecycle()

            val useDarkTheme = when (studentState.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            RafiqAlTalibTheme(darkTheme = useDarkTheme) {
                RafiqAppRoot(
                    studentViewModel = studentViewModel,
                    adminViewModel = adminViewModel
                )
            }
        }
    }
}
