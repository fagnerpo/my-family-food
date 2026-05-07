package com.myfamilyfood.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myfamilyfood.app.domain.model.Plan
import com.myfamilyfood.app.domain.model.User
import com.myfamilyfood.app.domain.repository.AuthRepository
import com.myfamilyfood.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isLoading: Boolean = true,
    val user: User? = null,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadUser()
    }

    private fun loadUser() {
        val userId = authRepository.getCurrentUserId() ?: return
        viewModelScope.launch {
            userRepository.getUserProfile(userId).collect { user ->
                _uiState.value = SettingsUiState(
                    isLoading = false,
                    user = user
                )
            }
        }
    }

    fun upgradeToPremium() {
        val userId = authRepository.getCurrentUserId() ?: return
        viewModelScope.launch {
            userRepository.updatePlan(userId, Plan.PREMIUM)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Upgraded to Premium!"
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(error = error.message)
                }
        }
    }

    fun downgradeToFree() {
        val userId = authRepository.getCurrentUserId() ?: return
        viewModelScope.launch {
            userRepository.updatePlan(userId, Plan.FREE)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Downgraded to Free plan"
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(error = error.message)
                }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
}
