package com.example.prepsphereai.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.prepsphereai.R
import com.example.prepsphereai.ui.auth.*
import com.example.prepsphereai.ui.home.HomeScreen
import com.example.prepsphereai.ui.notepad.NotepadScreen
import com.example.prepsphereai.ui.prephub.PrepHubScreen
import com.example.prepsphereai.ui.prephub.EssayPreparationScreen
import com.example.prepsphereai.ui.prephub.CompositionPreparationScreen
import com.example.prepsphereai.ui.prephub.PdfViewerScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument

@Composable
fun AppNavGraph(
    navController: NavHostController,
    isDarkTheme: Boolean,
    onThemeToggle: (Boolean) -> Unit
) {

    val authViewModel: AuthenticationViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {

        // --- Splash Screen ---
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController, authViewModel = authViewModel)
        }

        // --- Onboarding Flow ---
        composable(Screen.Onboarding.route) {
            OnboardingScreen(navController = navController)
        }

        // ❌ LANDING SCREEN REMOVED HERE

        // --- Authentication Flow ---
        composable(Screen.Login.route) {
            LoginScreen(navController = navController, authViewModel = authViewModel)
        }

        composable(Screen.Signup.route) {
            SignupScreen(navController = navController, authViewModel = authViewModel)
        }

        // --- Main App Screens ---
        composable("${Screen.Home.route}/{userName}") { backStackEntry ->
            val userName = backStackEntry.arguments?.getString("userName") ?: "Student"
            HomeScreen(navController = navController, userName = userName)
        }

        composable(Screen.Chatbot.route) {
            ChatbotScreen(navController = navController, chatbotViewModel = viewModel())
        }

        composable(Screen.Test.route) {
            TestScreen(navController = navController, testViewModel = viewModel())
        }

        composable(Screen.PastPapers.route) {
            PastPapersScreen(navController = navController)
        }

        composable(Screen.VideoLibrary.route) {
            VideoLibraryScreen(navController = navController, videoViewModel = viewModel())
        }

        composable("${Screen.Summary.route}?score={score}&total={total}") { backStackEntry ->
            val score = backStackEntry.arguments?.getString("score") ?: "0"
            val total = backStackEntry.arguments?.getString("total") ?: "0"
            SummaryScreen(navController = navController, score = score, total = total)
        }

        composable("profile") {
            ProfileScreen(
                navController = navController,
                userName = "Muhammad Arhum",
                userEmail = "arhum@example.com",
                profileImageRes = R.drawable.ic_profile_placeholder,
                darkTheme = isDarkTheme,
                onThemeToggle = onThemeToggle
            )
        }

        composable(Screen.Progress.route) {
            ProgressScreen(
                navController = navController,
                progressViewModel = viewModel()
            )
        }

        composable(Screen.EditProfile.route) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Edit Profile Screen") }
        }
        composable(Screen.PrivacySettings.route) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Privacy Settings Screen") }
        }
        composable(Screen.Notepad.route) {
            NotepadScreen(navController = navController)
        }

        // ✅ ADD PREP HUB SCREENS HERE (ADD THESE 4 NEW COMPOSABLES)
        composable(Screen.PrepHub.route) {
            PrepHubScreen(navController = navController)
        }

        composable(Screen.EssayPreparation.route) {
            EssayPreparationScreen(navController = navController)
        }

        composable(Screen.CompositionPreparation.route) {
            CompositionPreparationScreen(navController = navController)
        }

        composable(
            route = "${Screen.PdfViewer.route}/{fileName}",
            arguments = listOf(
                navArgument("fileName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val fileName = backStackEntry.arguments?.getString("fileName")
            PdfViewerScreen(
                navController = navController,
                fileName = fileName
            )
        }
    }
}