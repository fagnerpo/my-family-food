package com.myfamilyfood.app.domain.model

data class ShoppingList(
    val id: String = "",
    val name: String = "",
    val ownerId: String = "",
    val ownerEmail: String = "",
    val ownerName: String = "",
    val memberIds: List<String> = emptyList(),
    val memberEmails: List<String> = emptyList(),
    val items: List<ShoppingItem> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class ShoppingItem(
    val id: String = "",
    val name: String = "",
    val quantity: Double = 1.0,
    val unit: String = "",
    val isChecked: Boolean = false,
    val addedBy: String = "",
    val addedByName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
