package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.model.ThemeMode
import com.example.ui.MindVerseApp
import com.example.ui.MindVerseViewModel
import com.example.ui.theme.MindVerseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as MindVerseApplication
        val factory = MindVerseViewModel.Factory(app.repository, app.audioEngine)
        val viewModel = ViewModelProvider(this, factory)[MindVerseViewModel::class.java]

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (state.settings.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            MindVerseTheme(darkTheme = darkTheme) {
                MindVerseApp(viewModel = viewModel)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        (application as MindVerseApplication).audioEngine.updateMusic(false)
    }
}
