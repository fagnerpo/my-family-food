package com.myfamilyfood.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.myfamilyfood.app.data.model.ShoppingItemDto
import com.myfamilyfood.app.data.model.ShoppingListDto
import com.myfamilyfood.app.data.model.toDomain
import com.myfamilyfood.app.domain.model.ShoppingItem
import com.myfamilyfood.app.domain.model.ShoppingList
import com.myfamilyfood.app.domain.repository.ShoppingListRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ShoppingListRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ShoppingListRepository {

    private val listsCollection = firestore.collection("shopping_lists")

    override fun getOwnedLists(userId: String): Flow<List<ShoppingList>> = callbackFlow {
        val listener = listsCollection
            .whereEqualTo("ownerId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val lists = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(ShoppingListDto::class.java)?.toDomain()
                } ?: emptyList()
                trySend(lists)
            }
        awaitClose { listener.remove() }
    }

    override fun getSharedLists(userId: String): Flow<List<ShoppingList>> = callbackFlow {
        val listener = listsCollection
            .whereArrayContains("memberIds", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val lists = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(ShoppingListDto::class.java)?.toDomain()
                } ?: emptyList()
                trySend(lists)
            }
        awaitClose { listener.remove() }
    }

    override fun getListById(listId: String): Flow<ShoppingList?> = callbackFlow {
        val listener = listsCollection.document(listId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val listDto = snapshot?.toObject(ShoppingListDto::class.java)
                if (listDto == null) {
                    trySend(null)
                    return@addSnapshotListener
                }

                listsCollection.document(listId)
                    .collection("items")
                    .addSnapshotListener { itemsSnapshot, itemsError ->
                        if (itemsError != null) return@addSnapshotListener
                        val items = itemsSnapshot?.documents?.mapNotNull { doc ->
                            doc.toObject(ShoppingItemDto::class.java)?.toDomain()
                        } ?: emptyList()
                        trySend(listDto.toDomain(items))
                    }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun createList(list: ShoppingList): Result<String> {
        return try {
            val docRef = listsCollection.document()
            val listWithId = list.copy(id = docRef.id)
            docRef.set(listWithId.let {
                ShoppingListDto(
                    id = it.id,
                    name = it.name,
                    ownerId = it.ownerId,
                    ownerEmail = it.ownerEmail,
                    ownerName = it.ownerName,
                    memberIds = it.memberIds,
                    memberEmails = it.memberEmails,
                    createdAt = it.createdAt,
                    updatedAt = it.updatedAt
                )
            }).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateList(list: ShoppingList): Result<Unit> {
        return try {
            listsCollection.document(list.id).update(
                mapOf(
                    "name" to list.name,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteList(listId: String): Result<Unit> {
        return try {
            val itemsSnapshot = listsCollection.document(listId)
                .collection("items").get().await()
            for (doc in itemsSnapshot.documents) {
                doc.reference.delete().await()
            }
            listsCollection.document(listId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addItem(listId: String, item: ShoppingItem): Result<Unit> {
        return try {
            val itemId = UUID.randomUUID().toString()
            val itemWithId = item.copy(id = itemId)
            listsCollection.document(listId)
                .collection("items")
                .document(itemId)
                .set(
                    ShoppingItemDto(
                        id = itemWithId.id,
                        name = itemWithId.name,
                        quantity = itemWithId.quantity,
                        unit = itemWithId.unit,
                        isChecked = itemWithId.isChecked,
                        addedBy = itemWithId.addedBy,
                        addedByName = itemWithId.addedByName,
                        createdAt = itemWithId.createdAt
                    )
                ).await()
            listsCollection.document(listId)
                .update("updatedAt", System.currentTimeMillis()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateItem(listId: String, item: ShoppingItem): Result<Unit> {
        return try {
            listsCollection.document(listId)
                .collection("items")
                .document(item.id)
                .set(
                    ShoppingItemDto(
                        id = item.id,
                        name = item.name,
                        quantity = item.quantity,
                        unit = item.unit,
                        isChecked = item.isChecked,
                        addedBy = item.addedBy,
                        addedByName = item.addedByName,
                        createdAt = item.createdAt
                    )
                ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeItem(listId: String, itemId: String): Result<Unit> {
        return try {
            listsCollection.document(listId)
                .collection("items")
                .document(itemId)
                .delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun toggleItemChecked(
        listId: String,
        itemId: String,
        isChecked: Boolean
    ): Result<Unit> {
        return try {
            listsCollection.document(listId)
                .collection("items")
                .document(itemId)
                .update("isChecked", isChecked).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addMember(
        listId: String,
        userId: String,
        userEmail: String
    ): Result<Unit> {
        return try {
            val doc = listsCollection.document(listId).get().await()
            val currentMemberIds = doc.get("memberIds") as? List<*> ?: emptyList<String>()
            val currentMemberEmails = doc.get("memberEmails") as? List<*> ?: emptyList<String>()

            if (!currentMemberIds.contains(userId)) {
                listsCollection.document(listId).update(
                    mapOf(
                        "memberIds" to currentMemberIds + userId,
                        "memberEmails" to currentMemberEmails + userEmail,
                        "updatedAt" to System.currentTimeMillis()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeMember(
        listId: String,
        userId: String,
        userEmail: String
    ): Result<Unit> {
        return try {
            val doc = listsCollection.document(listId).get().await()
            val currentMemberIds = (doc.get("memberIds") as? List<*> ?: emptyList<String>())
                .filterNot { it == userId }
            val currentMemberEmails = (doc.get("memberEmails") as? List<*> ?: emptyList<String>())
                .filterNot { it == userEmail }

            listsCollection.document(listId).update(
                mapOf(
                    "memberIds" to currentMemberIds,
                    "memberEmails" to currentMemberEmails,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
