package com.myfamilyfood.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myfamilyfood.app.domain.model.Invitation
import com.myfamilyfood.app.domain.model.Plan
import com.myfamilyfood.app.domain.model.ShoppingList
import com.myfamilyfood.app.domain.model.User
import com.myfamilyfood.app.domain.repository.AuthRepository
import com.myfamilyfood.app.domain.repository.InvitationRepository
import com.myfamilyfood.app.domain.repository.ShoppingListRepository
import com.myfamilyfood.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val ownedLists: List<ShoppingList> = emptyList(),
    val sharedLists: List<ShoppingList> = emptyList(),
    val pendingInvitations: List<Invitation> = emptyList(),
    val userPlan: Plan = Plan.FREE,
    val userName: String = "",
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val shoppingListRepository: ShoppingListRepository,
    private val invitationRepository: InvitationRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        val userId = authRepository.getCurrentUserId() ?: return
        val userEmail = authRepository.getCurrentUserEmail() ?: return

        viewModelScope.launch {
            combine(
                shoppingListRepository.getOwnedLists(userId),
                shoppingListRepository.getSharedLists(userId),
                invitationRepository.getReceivedInvitations(userEmail),
                userRepository.getUserProfile(userId)
            ) { owned, shared, invitations, user ->
                HomeUiState(
                    isLoading = false,
                    ownedLists = owned.sortedByDescending { it.updatedAt },
                    sharedLists = shared.sortedByDescending { it.updatedAt },
                    pendingInvitations = invitations,
                    userPlan = user?.plan ?: Plan.FREE,
                    userName = user?.displayName ?: authRepository.getCurrentUserDisplayName() ?: ""
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun createList(name: String) {
        val userId = authRepository.getCurrentUserId() ?: return
        val userEmail = authRepository.getCurrentUserEmail() ?: ""
        val userName = authRepository.getCurrentUserDisplayName() ?: ""

        viewModelScope.launch {
            val list = ShoppingList(
                name = name,
                ownerId = userId,
                ownerEmail = userEmail,
                ownerName = userName
            )
            shoppingListRepository.createList(list)
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(error = error.message)
                }
        }
    }

    fun deleteList(listId: String) {
        viewModelScope.launch {
            shoppingListRepository.deleteList(listId)
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(error = error.message)
                }
        }
    }

    fun acceptInvitation(invitation: Invitation) {
        val userId = authRepository.getCurrentUserId() ?: return
        val userEmail = authRepository.getCurrentUserEmail() ?: return

        viewModelScope.launch {
            invitationRepository.acceptInvitation(invitation.id)
                .onSuccess { acceptedInvitation ->
                    shoppingListRepository.addMember(
                        acceptedInvitation.listId,
                        userId,
                        userEmail
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(error = error.message)
                }
        }
    }

    fun declineInvitation(invitationId: String) {
        viewModelScope.launch {
            invitationRepository.declineInvitation(invitationId)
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
}
