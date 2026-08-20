package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object CodeSent : AuthState()
    data class Success(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private var currentVerificationId: String? = null
    
    // In a real app with google-services.json, we'd inject FirebaseAuth here.
    // Since this is an AI Studio build, we'll simulate the flow visually so it runs without google-services.json
    // But we will write it in a way that is easily swappable or functional if the user adds the JSON.
    
    fun sendOtp(phoneNumber: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            // Simulate network delay
            kotlinx.coroutines.delay(1500)
            _authState.value = AuthState.CodeSent
        }
    }

    fun verifyOtp(code: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            kotlinx.coroutines.delay(1500)
            if (code == "123456") {
                val mockUser = User(
                    uid = "mock_uid_123",
                    name = "Demo User",
                    mobileNumber = "+1234567890",
                    walletBalance = 500,
                    role = "user"
                )
                _authState.value = AuthState.Success(mockUser)
            } else {
                _authState.value = AuthState.Error("Invalid OTP. Try 123456")
            }
        }
    }
    
    fun reset() {
        _authState.value = AuthState.Idle
    }
}
