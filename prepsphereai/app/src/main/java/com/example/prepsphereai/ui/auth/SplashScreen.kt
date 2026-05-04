package com.example.prepsphereai.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.prepsphereai.R
import com.example.prepsphereai.navigation.Screen
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController, authViewModel: AuthenticationViewModel) {

    // Splash Screen UI
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.app_logo),
            contentDescription = "App Logo",
            modifier = Modifier.size(200.dp),
            contentScale = ContentScale.Fit
        )
    }

    // Navigation Logic
    LaunchedEffect(key1 = true) {
        // 1. Simulate a short delay for branding (e.g., 2 seconds)
        delay(2000)

        // 2. Check login status
        // For now, we simulate "not logged in".
        // Later, you replace this with: if (Firebase.auth.currentUser != null)
        val isLoggedIn = authViewModel.isUserLoggedIn()

        if (isLoggedIn) {
            // Navigate to Home and clear stack
            navController.navigate("${Screen.Home.route}/Scholar") {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        } else {
            // Navigate to Onboarding and clear stack
            navController.navigate(Screen.Onboarding.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        }
    }
}