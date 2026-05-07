package com.myfamilyfood.app.presentation.sharing

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myfamilyfood.app.domain.model.Invitation
import com.myfamilyfood.app.domain.model.ShoppingList
import com.myfamilyfood.app.domain.repository.AuthRepository
import com.myfamilyfood.app.domain.repository.InvitationRepository
import com.myfamilyfood.app.domain.repository.ShoppingListRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SharingUiState(
    val isLoading: Boolean = true,
    val shoppingList: ShoppingList? = null,
    val invitations: List<Invitation> = emptyList(),
    val isOwner: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class SharingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository,
    private val shoppingListRepository: ShoppingListRepository,
    private val invitationRepository: InvitationRepository
) : ViewModel() {

    private val listId: String = savedStateHandle.get<String>("listId") ?: ""

    private val _uiState = MutableStateFlow(SharingUiState())
    val uiState: StateFlow<SharingUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                shoppingListRepository.getListById(listId),
                invitationRepository.getSentInvitations(listId)
            ) { list, invitations ->
                val userId = authRepository.getCurrentUserId()
                SharingUiState(
                    isLoading = false,
                    shoppingList = list,
                    invitations = invitations,
                    isOwner = list?.ownerId == userId
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun sendInvitation(email: String) {
        val currentList = _uiState.value.shoppingList ?: return
        val inviterEmail = authRepository.getCurrentUserEmail() ?: return
        val inviterName = authRepository.getCurrentUserDisplayName() ?: ""

        if (email.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Email is required")
            return
        }

        if (email == inviterEmail) {
            _uiState.value = _uiState.value.copy(error = "You can't invite yourself")
            return
        }

        if (currentList.memberEmails.contains(email)) {
            _uiState.value = _uiState.value.copy(error = "User is already a member")
            return
        }

        viewModelScope.launch {
            val invitation = Invitation(
                listId = listId,
                listName = currentList.name,
                inviterEmail = inviterEmail,
                inviterName = inviterName,
                inviteeEmail = email
            )
            invitationRepository.sendInvitation(invitation)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        successMessage = "Invitation sent to $email"
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(error = error.message)
                }
        }
    }

    fun cancelInvitation(invitationId: String) {
        viewModelScope.launch {
            invitationRepository.cancelInvitation(invitationId)
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(error = error.message)
                }
        }
    }

    fun removeMember(userId: String, userEmail: String) {
        viewModelScope.launch {
            shoppingListRepository.removeMember(listId, userId, userEmail)
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(error = error.message)
                }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }
}
