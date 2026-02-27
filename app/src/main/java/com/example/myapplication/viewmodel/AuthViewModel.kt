package com.example.myapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.network.ApiResult
import com.example.myapplication.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val isCheckingSession: Boolean = true,
    val username: String? = null,
    val token: String? = null,
    val errorMessage: String? = null
)

class AuthViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    init {
        tryRestoreSession()
    }

    private fun tryRestoreSession() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCheckingSession = true)
            val restored = userRepository.tryRestoreSession()
            if (restored) {
                _uiState.value = _uiState.value.copy(
                    isCheckingSession = false,
                    isAuthenticated = true,
                    username = userRepository.getSavedUsername(),
                    token = userRepository.getSavedToken()
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    isCheckingSession = false,
                    isAuthenticated = false
                )
            }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val result = userRepository.login(username, password)
                when (result) {
                    is ApiResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            username = username,
                            token = result.data.token
                        )
                    }
                    is ApiResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = if (result.code == 401) "Invalid username or password" else result.message
                        )
                    }
                    is ApiResult.Exception -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = "Login failed: ${result.throwable.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Login failed: ${e.message}"
                )
            }
        }
    }

    fun logout() {
        userRepository.logout()
        _uiState.value = AuthUiState(isCheckingSession = false)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
