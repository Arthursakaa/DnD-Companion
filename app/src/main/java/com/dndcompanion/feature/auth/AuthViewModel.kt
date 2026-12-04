package com.dndcompanion.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dndcompanion.core.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode {
    SIGN_IN,
    REGISTER,
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isBackendConfigured: Boolean = true,
)

class AuthViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(isBackendConfigured = authRepository.isBackendConfigured),
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun setMode(mode: AuthMode) {
        _uiState.update { it.copy(mode = mode, errorMessage = null, infoMessage = null) }
    }

    fun onDisplayNameChanged(value: String) {
        _uiState.update { it.copy(displayName = value, errorMessage = null) }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun resetForm() {
        _uiState.update {
            AuthUiState(
                mode = AuthMode.SIGN_IN,
                isBackendConfigured = authRepository.isBackendConfigured,
            )
        }
    }

    fun submit() {
        val current = _uiState.value
        val email = current.email.trim()
        val password = current.password

        if (current.mode == AuthMode.REGISTER && current.displayName.trim().isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Display name is required.") }
            return
        }
        if (email.isEmpty() || !email.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Enter a valid email address.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password must be at least 6 characters.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, infoMessage = null) }
            val result = when (current.mode) {
                AuthMode.SIGN_IN -> authRepository.signIn(email, password)
                AuthMode.REGISTER -> authRepository.signUp(current.displayName, email, password)
            }
            result.fold(
                onSuccess = {
                    val info = if (current.mode == AuthMode.REGISTER) {
                        "Account created. Check your inbox if email confirmation is enabled, or sign in."
                    } else {
                        null
                    }
                    _uiState.update {
                        it.copy(
                            displayName = "",
                            email = "",
                            password = "",
                            isSubmitting = false,
                            infoMessage = info,
                        )
                    }
                },
                onFailure = { err ->
                    val raw = err.message.orEmpty()
                    val friendly = when {
                        raw.contains("timeout", ignoreCase = true) ->
                            "Connection timed out. Please check your internet connection and try again."
                        raw.contains("already registered", ignoreCase = true) ->
                            "An account with this email already exists. Switch to Sign In."
                        raw.contains("Invalid login credentials", ignoreCase = true) ->
                            "Incorrect email or password."
                        raw.contains("Email not confirmed", ignoreCase = true) ->
                            "Please confirm your email address before signing in."
                        else -> raw.ifBlank { "Authentication failed. Please try again." }
                    }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = friendly,
                        )
                    }
                },
            )
        }
    }

    class Factory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(authRepository) as T
        }
    }
}
