package com.example.prepsphereai.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Home : Screen("home")
    object Chatbot : Screen("chatbot")
    object Test : Screen("test")
    object Progress : Screen("progress")
    object Summary : Screen("summary")
    object PastPapers : Screen("past_papers")
    object VideoLibrary : Screen("video_library")
    object EditProfile : Screen("edit_profile")
    object PrivacySettings : Screen("privacy_settings")
    object Notes : Screen("notes")
    object Notepad : Screen("notepad")

    // ADD THESE 4 NEW ROUTES
    object PrepHub : Screen("prep_hub")
    object EssayPreparation : Screen("essay_preparation")
    object CompositionPreparation : Screen("composition_preparation")
    object PdfViewer : Screen("pdf_viewer")
}