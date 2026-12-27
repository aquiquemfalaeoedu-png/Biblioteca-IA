package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.GeminiAssistantViewModel
import com.example.ai.configureAppCheck
import com.example.data.AppDatabase
import com.example.data.CommandRepository
import com.example.ui.BibliotecaScreen
import com.example.ui.CatalogViewModel
import com.example.ui.theme.BibliotecaIATheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI, ViewModel, or Firebase call
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = CommandRepository(applicationContext, database.commandDao())
        val viewModelFactory = CatalogViewModel.Factory(repository)

        setContent {
            val viewModel: CatalogViewModel = viewModel(factory = viewModelFactory)
            val geminiViewModel: GeminiAssistantViewModel = viewModel()
            val darkOverride by viewModel.darkThemeOverride.collectAsStateWithLifecycle()
            val isDark = darkOverride ?: false

            BibliotecaIATheme(darkTheme = isDark) {
                BibliotecaScreen(
                    viewModel = viewModel,
                    geminiViewModel = geminiViewModel,
                    isDarkTheme = isDark,
                )
            }
        }
    }
}
