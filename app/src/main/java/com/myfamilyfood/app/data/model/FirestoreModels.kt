package com.myfamilyfood.app.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class UserDto(
    @DocumentId val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val plan: String = "FREE",
    @ServerTimestamp val createdAt: Date? = null,
    @ServerTimestamp val updatedAt: Date? = null
)

data class ShoppingListDto(
    @DocumentId val id: String = "",
    val name: String = "",
    val ownerId: String = "",
    val ownerEmail: String = "",
    val ownerName: String = "",
    val memberIds: List<String> = emptyList(),
    val memberEmails: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class ShoppingItemDto(
    @DocumentId val id: String = "",
    val name: String = "",
    val quantity: Double = 1.0,
    val unit: String = "",
    val isChecked: Boolean = false,
    val addedBy: String = "",
    val addedByName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class InvitationDto(
    @DocumentId val id: String = "",
    val listId: String = "",
    val listName: String = "",
    val inviterEmail: String = "",
    val inviterName: String = "",
    val inviteeEmail: String = "",
    val status: String = "PENDING",
    val createdAt: Long = System.currentTimeMillis()
)
