package com.example.prepsphereai.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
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
    val messages: List<ChatMessage> = emptyList()
)

class ChatbotViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState = _uiState.asStateFlow()

    init {
        // Add an initial greeting from the AI
        _uiState.update {
            it.copy(
                messages = listOf(ChatMessage("Hello! How can I help you prepare for your exam today?", isFromUser = false))
            )
        }
    }

    fun sendMessage(userMessage: String) {
        if (userMessage.isBlank()) return

        // Add the user's message to the list immediately
        _uiState.update {
            it.copy(messages = it.messages + ChatMessage(userMessage, isFromUser = true))
        }

        // Launch a coroutine to simulate the AI thinking and replying
        viewModelScope.launch {
            delay(1500) // Simulate network delay

            val aiResponse = "This is a simulated response to: '$userMessage'. The real AI model will be integrated soon."

            // Add the AI's response
            _uiState.update {
                it.copy(messages = it.messages + ChatMessage(aiResponse, isFromUser = false))
            }
        }
    }
}