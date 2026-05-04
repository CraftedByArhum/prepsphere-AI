package com.example.prepsphereai.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Data class to represent a single chat message
data class ChatMessage(
    val text: String,
    val isFromUser: Boolean
)

// Data class to hold the entire state of the chat screen
data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false // ✅ Added loading state
)

class ChatbotViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState = _uiState.asStateFlow()

    init {
        // Add an initial greeting from the AI
        _uiState.update {
            it.copy(
                messages = listOf(ChatMessage("Hello! I am your AI study assistant. Ask me anything!", isFromUser = false))
            )
        }
    }

    fun sendMessage(userMessage: String) {
        if (userMessage.isBlank()) return

        // 1. Add the user's message to the list immediately
        _uiState.update {
            it.copy(
                messages = it.messages + ChatMessage(userMessage, isFromUser = true),
                isLoading = true // Show loading indicator if you have one
            )
        }

        // 2. Launch a coroutine to call the REAL API
        viewModelScope.launch {
            try {
                // Call the API defined in ChatApiService.kt
                val response = RetrofitClient.api.sendMessage(ChatRequest(question = userMessage))

                // Success! Add the AI's response
                _uiState.update {
                    it.copy(
                        messages = it.messages + ChatMessage(response.answer, isFromUser = false),
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                // Error! Show an error message
                _uiState.update {
                    it.copy(
                        messages = it.messages + ChatMessage("Error: ${e.message ?: "Failed to connect"}", isFromUser = false),
                        isLoading = false
                    )
                }
            }
        }
    }
}