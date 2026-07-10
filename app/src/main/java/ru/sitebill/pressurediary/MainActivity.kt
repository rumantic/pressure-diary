package ru.sitebill.pressurediary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.sitebill.pressurediary.ui.screens.home.HomeScreen
import ru.sitebill.pressurediary.ui.theme.PressureDiaryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PressureDiaryTheme {
                HomeScreen()
            }
        }
    }
}
