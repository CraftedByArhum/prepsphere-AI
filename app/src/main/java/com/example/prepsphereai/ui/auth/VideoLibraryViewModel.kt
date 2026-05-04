package com.example.prepsphereai.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prepsphereai.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Data class to hold the entire state of the UI
data class VideoUiState(
    val isLoading: Boolean = true,
    val videos: List<VideoItem> = emptyList(),
    val error: String? = null
)

class VideoLibraryViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(VideoUiState())
    val uiState = _uiState.asStateFlow()

    init {
        // Automatically fetch videos when the ViewModel is created
        fetchVideos()
    }

    private fun fetchVideos() {
        viewModelScope.launch {
            // Set the state to loading
            _uiState.update { it.copy(isLoading = true) }

            // --- FAKE AI MODEL CALL ---
            // This simulates your AI model taking 2 seconds to generate recommendations.
            delay(2000)
            // --------------------------

            // TODO: In the future, replace this sample list with a real API call to your backend.
            // The UI will automatically update without any changes.
            val recommendedVideos = listOf(
                VideoItem("CSS Exam Strategy", "A complete guide to cracking the CSS exam.", R.drawable.ic_profile_placeholder),
                VideoItem("Current Affairs Analysis", "In-depth analysis of recent global events.", R.drawable.ic_profile_placeholder),
                VideoItem("English Essay Writing Tips", "Learn how to write a high-scoring essay.", R.drawable.ic_profile_placeholder),
                VideoItem("Pakistan Affairs Lecture", "Key topics for the Pakistan Affairs paper.", R.drawable.ic_profile_placeholder),
                VideoItem("Islamic Studies Revision", "Quick revision of important concepts.", R.drawable.ic_profile_placeholder)
            )

            // Update the state with the new data
            _uiState.update { it.copy(isLoading = false, videos = recommendedVideos) }
        }
    }
}