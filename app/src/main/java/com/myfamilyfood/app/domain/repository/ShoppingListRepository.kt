package com.myfamilyfood.app.domain.repository

import com.myfamilyfood.app.domain.model.ShoppingItem
import com.myfamilyfood.app.domain.model.ShoppingList
import kotlinx.coroutines.flow.Flow

interface ShoppingListRepository {
    fun getOwnedLists(userId: String): Flow<List<ShoppingList>>
    fun getSharedLists(userId: String): Flow<List<ShoppingList>>
    fun getListById(listId: String): Flow<ShoppingList?>
    suspend fun createList(list: ShoppingList): Result<String>
    suspend fun updateList(list: ShoppingList): Result<Unit>
    suspend fun deleteList(listId: String): Result<Unit>
    suspend fun addItem(listId: String, item: ShoppingItem): Result<Unit>
    suspend fun updateItem(listId: String, item: ShoppingItem): Result<Unit>
    suspend fun removeItem(listId: String, itemId: String): Result<Unit>
    suspend fun toggleItemChecked(listId: String, itemId: String, isChecked: Boolean): Result<Unit>
    suspend fun addMember(listId: String, userId: String, userEmail: String): Result<Unit>
    suspend fun removeMember(listId: String, userId: String, userEmail: String): Result<Unit>
}
