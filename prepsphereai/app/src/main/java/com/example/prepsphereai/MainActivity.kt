package com.example.prepsphereai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.navigation.compose.rememberNavController
import com.example.prepsphereai.navigation.AppNavGraph
import com.example.prepsphereai.ui.theme.PrepsphereTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PrepsphereAIApp()
        }
    }
}

@Composable
fun PrepsphereAIApp() {
    // ✅ 1. Theme State: Defaults to null (follows system), user can override
    var userThemeChoice by remember { mutableStateOf<Boolean?>(null) }
    val isDarkTheme = userThemeChoice ?: isSystemInDarkTheme()

    // ✅ 2. Toggle Function: Updates the user's choice
    val onThemeToggle: (Boolean) -> Unit = { newThemeState ->
        userThemeChoice = newThemeState
    }

    PrepsphereTheme(darkTheme = isDarkTheme) {
        // ✅ 3. Navigation Controller: The core of our navigation
        val navController = rememberNavController()

        Surface(color = MaterialTheme.colorScheme.background) {
            // ✅ 4. Pass everything to the Navigation Graph
            AppNavGraph(
                navController = navController,
                isDarkTheme = isDarkTheme,
                onThemeToggle = onThemeToggle
            )
        }
    }
}

