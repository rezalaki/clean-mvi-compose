package com.rezalaki.cleanmvi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.rezalaki.cleanmvi.ui.theme.CleanMviTheme
import com.rezalaki.cleanmvi.ui.theme.LocalThemeController
import com.rezalaki.cleanmvi.ui.theme.ThemeController
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkMode by rememberSaveable { mutableStateOf(systemDark) }
            val themeController = remember(isDarkMode) {
                ThemeController(
                    isDark = isDarkMode,
                    toggle = { isDarkMode = !isDarkMode }
                )
            }

            CompositionLocalProvider(LocalThemeController provides themeController) {
                CleanMviTheme(darkTheme = isDarkMode) {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        NavigationGraph(innerPadding)
                    }
                }
            }

        }
    }
}