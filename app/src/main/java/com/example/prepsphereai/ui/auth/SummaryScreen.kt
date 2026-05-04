package com.example.prepsphereai.ui.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.prepsphereai.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// ✅ UPDATED: The function now accepts score and total as parameters
fun SummaryScreen(navController: NavHostController, score: String, total: String) {

    val scoreValue = score.toIntOrNull() ?: 0
    val totalValue = total.toIntOrNull() ?: 0

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Test Summary") })
        },
        content = { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🎯 Your Score", style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text("$scoreValue / $totalValue", style = MaterialTheme.typography.displaySmall)

                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = if (scoreValue >= totalValue / 2)
                        "Great job! You passed ✅"
                    else
                        "Keep practicing! You can improve 💪"
                )

                Spacer(modifier = Modifier.height(40.dp))

                Button(onClick = { navController.navigate(Screen.Home.route + "/Student") }) {
                    Text("Back to Home")
                }
            }
        }
    )
}