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

enum class PasswordStrength(val label: String, val score: Int) {
    NONE("", 0),
    WEAK("Weak — use 6+ characters", 1),
    FAIR("Fair — add numbers or symbols", 2),
    STRONG("Strong password", 3),
}

data class AuthValidationResult(
    val displayNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
) {
    val isValid: Boolean
        get() = displayNameError == null &&
            emailError == null &&
            passwordError == null &&
            confirmPasswordError == null
}

object AuthValidation {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    const val MIN_PASSWORD_LENGTH = 6
    const val MIN_DISPLAY_NAME_LENGTH = 2

    fun isValidEmail(raw: String): Boolean {
        val trimmed = raw.trim()
        return trimmed.isNotEmpty() && EMAIL_REGEX.matches(trimmed)
    }

    fun evaluatePasswordStrength(password: String): PasswordStrength {
        if (password.isEmpty()) return PasswordStrength.NONE
        if (password.length < MIN_PASSWORD_LENGTH) return PasswordStrength.WEAK

        val hasUpper = password.any { it.isUpperCase() }
        val hasLower = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSymbol = password.any { !it.isLetterOrDigit() }
        val variety = listOf(hasUpper, hasLower, hasDigit, hasSymbol).count { it }

        return when {
            password.length >= 10 && variety >= 3 -> PasswordStrength.STRONG
            password.length >= 8 && variety >= 3 -> PasswordStrength.STRONG
            password.length >= 8 && variety >= 2 -> PasswordStrength.FAIR
            password.length >= MIN_PASSWORD_LENGTH && variety >= 2 -> PasswordStrength.FAIR
            else -> PasswordStrength.WEAK
        }
    }

    fun validate(
        mode: AuthMode,
        displayName: String,
        email: String,
        password: String,
        confirmPassword: String,
    ): AuthValidationResult {
        val trimmedName = displayName.trim()
        val displayNameErr = when {
            mode != AuthMode.REGISTER -> null
            trimmedName.isEmpty() -> "Enter a display name for your table."
            trimmedName.length < MIN_DISPLAY_NAME_LENGTH -> "Display name must be at least $MIN_DISPLAY_NAME_LENGTH characters."
            else -> null
        }

        val emailErr = when {
            email.trim().isEmpty() -> "Enter your email address."
            !isValidEmail(email) -> "Enter a valid email address (e.g. name@example.com)."
            else -> null
        }

        val passwordErr = when {
            password.isEmpty() -> "Enter your password."
            password.length < MIN_PASSWORD_LENGTH -> "Password must be at least $MIN_PASSWORD_LENGTH characters."
            else -> null
        }

        val confirmErr = when {
            mode != AuthMode.REGISTER -> null
            confirmPassword.isEmpty() -> "Re-enter your password to confirm."
            confirmPassword != password -> "Passwords do not match."
            else -> null
        }

        return AuthValidationResult(
            displayNameError = displayNameErr,
            emailError = emailErr,
            passwordError = passwordErr,
            confirmPasswordError = confirmErr,
        )
    }
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val displayName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val displayNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isBackendConfigured: Boolean = true,
) {
    val passwordStrength: PasswordStrength
        get() = AuthValidation.evaluatePasswordStrength(password)
}

class AuthViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(isBackendConfigured = authRepository.isBackendConfigured),
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun setMode(mode: AuthMode) {
        _uiState.update {
            if (it.mode == mode) {
                it
            } else {
                it.copy(
                    mode = mode,
                    confirmPassword = "",
                    displayNameError = null,
                    emailError = null,
                    passwordError = null,
                    confirmPasswordError = null,
                    errorMessage = null,
                    infoMessage = null,
                )
            }
        }
    }

    fun onDisplayNameChanged(value: String) {
        _uiState.update {
            it.copy(
                displayName = value,
                displayNameError = null,
                errorMessage = null,
            )
        }
    }

    fun onEmailChanged(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                emailError = null,
                errorMessage = null,
            )
        }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { state ->
            val confirmErr = if (state.mode == AuthMode.REGISTER &&
                state.confirmPassword.isNotEmpty() &&
                state.confirmPassword != value
            ) {
                "Passwords do not match."
            } else {
                null
            }
            state.copy(
                password = value,
                passwordError = null,
                confirmPasswordError = confirmErr,
                errorMessage = null,
            )
        }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update { state ->
            val confirmErr = if (value.isNotEmpty() && value != state.password) {
                "Passwords do not match."
            } else {
                null
            }
            state.copy(
                confirmPassword = value,
                confirmPasswordError = confirmErr,
                errorMessage = null,
            )
        }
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
        if (current.isSubmitting || !current.isBackendConfigured) return

        val validation = AuthValidation.validate(
            mode = current.mode,
            displayName = current.displayName,
            email = current.email,
            password = current.password,
            confirmPassword = current.confirmPassword,
        )
        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    displayNameError = validation.displayNameError,
                    emailError = validation.emailError,
                    passwordError = validation.passwordError,
                    confirmPasswordError = validation.confirmPasswordError,
                    errorMessage = null,
                )
            }
            return
        }

        val cleanEmail = current.email.trim()
        val cleanDisplayName = current.displayName.trim()
        val password = current.password

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    displayNameError = null,
                    emailError = null,
                    passwordError = null,
                    confirmPasswordError = null,
                    errorMessage = null,
                    infoMessage = null,
                )
            }
            val result = when (current.mode) {
                AuthMode.SIGN_IN -> authRepository.signIn(cleanEmail, password)
                AuthMode.REGISTER -> authRepository.signUp(cleanDisplayName, cleanEmail, password)
            }
            result.fold(
                onSuccess = {
                    if (current.mode == AuthMode.REGISTER) {
                        _uiState.update {
                            it.copy(
                                mode = AuthMode.SIGN_IN,
                                displayName = "",
                                email = cleanEmail,
                                password = "",
                                confirmPassword = "",
                                isSubmitting = false,
                                infoMessage = "Account created! Sign in below, or check your inbox if email confirmation is required.",
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                displayName = "",
                                email = "",
                                password = "",
                                confirmPassword = "",
                                isSubmitting = false,
                                infoMessage = null,
                            )
                        }
                    }
                },
                onFailure = { err ->
                    val raw = err.message.orEmpty()
                    val friendly = when {
                        raw.contains("timeout", ignoreCase = true) ||
                            raw.contains("Unable to resolve host", ignoreCase = true) ->
                            "Unable to reach the server. Check your internet connection and try again."
                        raw.contains("already registered", ignoreCase = true) ->
                            "An account with this email already exists. Switch to Sign In."
                        raw.contains("Invalid login credentials", ignoreCase = true) ->
                            "Incorrect email or password. Please try again."
                        raw.contains("Email not confirmed", ignoreCase = true) ->
                            "Please confirm your email address from your inbox before signing in."
                        raw.contains("rate limit", ignoreCase = true) ||
                            raw.contains("too many requests", ignoreCase = true) ->
                            "Too many attempts. Please wait a moment before trying again."
                        raw.contains("weak", ignoreCase = true) ->
                            "Please choose a stronger password."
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
