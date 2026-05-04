package com.example.prepsphereai.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Data class to hold the entire UI state
data class ProgressUiState(
    val isLoading: Boolean = true,
    val overview: ProgressOverview? = null,
    val subjects: List<SubjectPerformance> = emptyList(),
    val skills: List<SkillPerformance> = emptyList()
)

class ProgressViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState = _uiState.asStateFlow()

    init {
        // Automatically fetch the user's progress
        fetchUserProgress()
    }

    private fun fetchUserProgress() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // --- FAKE BACKEND CALL ---
            // Simulates fetching data from Firebase
            delay(2000)
            // -------------------------

            // This is the data the backend developer will eventually send.
            val fetchedOverview = ProgressOverview(
                totalSubjects = 10,
                completedSubjects = 6,
                completionRate = 60
            )
            val fetchedSubjects = listOf(
                SubjectPerformance("English Essay", 75),
                SubjectPerformance("Current Affairs", 80),
                SubjectPerformance("Pakistan Studies", 55)
            )
            val fetchedSkills = listOf(
                SkillPerformance("Problem Solving", 70),
                SkillPerformance("Critical Thinking", 85),
                SkillPerformance("Analytical Skills", 65),
                SkillPerformance("Research & Comprehension", 75)
            )

            // Update the state with the fetched data
            _uiState.update {
                it.copy(
                    isLoading = false,
                    overview = fetchedOverview,
                    subjects = fetchedSubjects,
                    skills = fetchedSkills
                )
            }
        }
    }
}