package com.myfamilyfood.app.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myfamilyfood.app.domain.model.User
import com.myfamilyfood.app.domain.repository.AuthRepository
import com.myfamilyfood.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val nameError: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                _uiState.value = _uiState.value.copy(isLoggedIn = user != null)
            }
        }
    }

    fun signInWithEmail(email: String, password: String) {
        if (!validateLoginInput(email, password)) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            authRepository.signInWithEmail(email, password)
                .onSuccess { user ->
                    userRepository.createOrUpdateUser(user)
                    _uiState.value = _uiState.value.copy(isLoading = false, isLoggedIn = true)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Sign in failed"
                    )
                }
        }
    }

    fun signUpWithEmail(email: String, password: String, confirmPassword: String, name: String) {
        if (!validateRegisterInput(email, password, confirmPassword, name)) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            authRepository.signUpWithEmail(email, password, name)
                .onSuccess { user ->
                    userRepository.createOrUpdateUser(user)
                    _uiState.value = _uiState.value.copy(isLoading = false, isLoggedIn = true)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Sign up failed"
                    )
                }
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            authRepository.signInWithGoogle(idToken)
                .onSuccess { user ->
                    userRepository.createOrUpdateUser(user)
                    _uiState.value = _uiState.value.copy(isLoading = false, isLoggedIn = true)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Google sign in failed"
                    )
                }
        }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _uiState.value = _uiState.value.copy(emailError = "Email is required")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            authRepository.resetPassword(email)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Password reset email sent"
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to send reset email"
                    )
                }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun validateLoginInput(email: String, password: String): Boolean {
        var isValid = true
        val emailError = if (email.isBlank()) {
            isValid = false; "Email is required"
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            isValid = false; "Invalid email format"
        } else null

        val passwordError = if (password.isBlank()) {
            isValid = false; "Password is required"
        } else if (password.length < 6) {
            isValid = false; "Password must be at least 6 characters"
        } else null

        _uiState.value = _uiState.value.copy(
            emailError = emailError,
            passwordError = passwordError
        )
        return isValid
    }

    private fun validateRegisterInput(
        email: String,
        password: String,
        confirmPassword: String,
        name: String
    ): Boolean {
        var isValid = true
        val nameError = if (name.isBlank()) {
            isValid = false; "Name is required"
        } else null

        val emailError = if (email.isBlank()) {
            isValid = false; "Email is required"
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            isValid = false; "Invalid email format"
        } else null

        val passwordError = if (password.isBlank()) {
            isValid = false; "Password is required"
        } else if (password.length < 6) {
            isValid = false; "Password must be at least 6 characters"
        } else if (password != confirmPassword) {
            isValid = false; "Passwords don't match"
        } else null

        _uiState.value = _uiState.value.copy(
            nameError = nameError,
            emailError = emailError,
            passwordError = passwordError
        )
        return isValid
    }
}
