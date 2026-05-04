package com.example.prepsphereai.ui.auth

data class Question(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctAnswer: String
)
