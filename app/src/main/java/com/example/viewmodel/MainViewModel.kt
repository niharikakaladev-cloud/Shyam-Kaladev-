package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class MainViewModel : ViewModel() {
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        // Load user from mock for demonstration. 
        // Real app: fetch from Firestore
        _currentUser.value = User(
            uid = "mock_uid_123",
            name = "Demo User",
            mobileNumber = "+1234567890",
            walletBalance = 500,
            todaySpins = 0,
            role = "user"
        )
    }

    fun spinWheel() {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            if (user.todaySpins >= 10) {
                _error.value = "Daily spin limit reached."
                return@launch
            }
            
            _isLoading.value = true
            kotlinx.coroutines.delay(2000) // simulate spin
            val reward = listOf(10, 20, 50, 0, 100).random()
            
            _currentUser.value = user.copy(
                walletBalance = user.walletBalance + reward,
                todaySpins = user.todaySpins + 1,
                totalEarned = user.totalEarned + reward
            )
            _isLoading.value = false
            if (reward > 0) {
                _error.value = "You won $reward points!"
            } else {
                _error.value = "Better luck next time!"
            }
        }
    }
    
    fun clearMessage() {
        _error.value = null
    }

    fun setUser(user: User) {
        _currentUser.value = user
    }
}
