package ru.sitebill.pressurediary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.sitebill.pressurediary.data.ThemeMode
import ru.sitebill.pressurediary.ui.AppThemeViewModel
import ru.sitebill.pressurediary.ui.PressureDiaryApp
import ru.sitebill.pressurediary.ui.theme.PressureDiaryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeViewModel: AppThemeViewModel = viewModel(factory = AppThemeViewModel.Factory)
            val themeMode by themeViewModel.themeMode.collectAsState()
            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            PressureDiaryTheme(darkTheme = darkTheme) {
                PressureDiaryApp()
            }
        }
    }
}
