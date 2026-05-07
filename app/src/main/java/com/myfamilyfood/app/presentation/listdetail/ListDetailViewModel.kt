package com.myfamilyfood.app.presentation.listdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myfamilyfood.app.domain.model.ShoppingItem
import com.myfamilyfood.app.domain.model.ShoppingList
import com.myfamilyfood.app.domain.repository.AuthRepository
import com.myfamilyfood.app.domain.repository.ShoppingListRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ListDetailUiState(
    val isLoading: Boolean = true,
    val shoppingList: ShoppingList? = null,
    val isOwner: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ListDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository,
    private val shoppingListRepository: ShoppingListRepository
) : ViewModel() {

    private val listId: String = savedStateHandle.get<String>("listId") ?: ""

    private val _uiState = MutableStateFlow(ListDetailUiState())
    val uiState: StateFlow<ListDetailUiState> = _uiState.asStateFlow()

    init {
        loadList()
    }

    private fun loadList() {
        viewModelScope.launch {
            shoppingListRepository.getListById(listId).collect { list ->
                val userId = authRepository.getCurrentUserId()
                _uiState.value = ListDetailUiState(
                    isLoading = false,
                    shoppingList = list,
                    isOwner = list?.ownerId == userId
                )
            }
        }
    }

    fun addItem(name: String, quantity: Double, unit: String) {
        val userId = authRepository.getCurrentUserId() ?: return
        val userName = authRepository.getCurrentUserDisplayName() ?: ""

        viewModelScope.launch {
            val item = ShoppingItem(
                name = name,
                quantity = quantity,
                unit = unit,
                addedBy = userId,
                addedByName = userName
            )
            shoppingListRepository.addItem(listId, item)
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(error = error.message)
                }
        }
    }

    fun toggleItemChecked(itemId: String, isChecked: Boolean) {
        viewModelScope.launch {
            shoppingListRepository.toggleItemChecked(listId, itemId, isChecked)
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(error = error.message)
                }
        }
    }

    fun removeItem(itemId: String) {
        viewModelScope.launch {
            shoppingListRepository.removeItem(listId, itemId)
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(error = error.message)
                }
        }
    }

    fun updateListName(name: String) {
        val currentList = _uiState.value.shoppingList ?: return
        viewModelScope.launch {
            shoppingListRepository.updateList(currentList.copy(name = name))
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(error = error.message)
                }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
