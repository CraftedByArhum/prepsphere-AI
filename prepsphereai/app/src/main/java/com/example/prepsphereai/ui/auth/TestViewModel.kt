package com.example.prepsphereai.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Data class to hold all the information our UI needs to display
data class TestUiState(
    val questions: List<Question> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedAnswer: String? = null,
    val isAnswerCorrect: Boolean? = null,
    val score: Int = 0,
    val isTestOver: Boolean = false
) {
    val currentQuestion: Question?
        get() = questions.getOrNull(currentQuestionIndex)
}

class TestViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(TestUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        // This is our dynamic data source.
        // In the future, you can load these questions from Firebase.
        val sampleQuestions = listOf(
            Question(1, "What is the supreme law of Pakistan?", listOf("The Constitution", "The Penal Code", "The Civil Code", "Sharia Law"), "The Constitution"),
            Question(2, "Who is the national poet of Pakistan?", listOf("Hafeez Jalandhari", "Faiz Ahmed Faiz", "Allama Iqbal", "Mirza Ghalib"), "Allama Iqbal"),
            Question(3, "Which is the largest city in Pakistan by population?", listOf("Lahore", "Faisalabad", "Rawalpindi", "Karachi"), "Karachi"),
            Question(4, "What is the official currency of Pakistan?", listOf("Riyal", "Rupee", "Taka", "Dirham"), "Rupee"),
            Question(5, "When did Pakistan win the Cricket World Cup?", listOf("1992", "1996", "1999", "2007"), "1992")
        )
        _uiState.value = TestUiState(questions = sampleQuestions)
    }

    fun selectAnswer(answer: String) {
        val currentState = _uiState.value
        val isCorrect = currentState.currentQuestion?.correctAnswer == answer

        _uiState.update {
            it.copy(
                selectedAnswer = answer,
                isAnswerCorrect = isCorrect,
                score = if (isCorrect) it.score + 1 else it.score
            )
        }
    }

    fun nextQuestion() {
        val currentState = _uiState.value
        if (currentState.currentQuestionIndex < currentState.questions.size - 1) {
            _uiState.update {
                it.copy(
                    currentQuestionIndex = it.currentQuestionIndex + 1,
                    selectedAnswer = null,
                    isAnswerCorrect = null
                )
            }
        } else {
            // Test is over
            _uiState.update { it.copy(isTestOver = true) }
        }
    }
}