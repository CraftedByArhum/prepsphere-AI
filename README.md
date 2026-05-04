# prepsphere-AI
Welcome to PrepSphere AI! I built this native Android app to make exam preparation smarter and more accessible for students.

The goal was simple: take traditional study methods—like writing essays on paper—and upgrade them using modern mobile tools. By combining offline-first storage with smart text recognition, this app acts as a personal, pocket-sized teaching assistant.

# What It Does
AI Essay Grading: Students can write their answers on physical paper. The app connects to a remote AI model to evaluate the text and provide automated grading.

Smart Paper Scanner: Instead of typing out long answers, users just snap a photo. I integrated Google ML Kit (OCR) to seamlessly convert handwritten pages into digital text.

Works Offline: Because internet access isn't always reliable, I built the app to work offline. Students can access their study materials and track their progress anytime using local storage.

Secure Exam Environment: To simulate a real test, the app locks down the screen with active timers and strict state management to prevent users from switching apps while testing.

# How I Built It
Language: Kotlin

UI Framework: Jetpack Compose & Material Design 3

Architecture: MVVM (Model-View-ViewModel)

Concurrency: Kotlin Coroutines & StateFlow

Local Database: Room Database
