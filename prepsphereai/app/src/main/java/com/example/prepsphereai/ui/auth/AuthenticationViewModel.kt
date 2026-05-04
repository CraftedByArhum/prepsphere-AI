package com.example.prepsphereai.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Sealed class for UI state
sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val userName: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthenticationViewModel : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()

    // ✅ NEW: Function to check login status
    fun isUserLoggedIn(): Boolean {
        // TODO: Replace with real logic later, e.g.:
        // return FirebaseAuth.getInstance().currentUser != null
        return false // Defaults to "Not Logged In" for now
    }

    fun loginUser(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            delay(2000) // Simulate network
            if (email.isNotBlank() && password.isNotBlank()) {
                _authState.value = AuthState.Success("Scholar")
            } else {
                _authState.value = AuthState.Error("Invalid email or password.")
            }
        }
    }

    fun signupUser(name: String, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            delay(2000) // Simulate network
            if (name.isNotBlank() && email.contains("@") && password.length > 5) {
                _authState.value = AuthState.Success(name)
            } else {
                _authState.value = AuthState.Error("Please fill all fields. Password must be 6+ characters.")
            }
        }
    }
}