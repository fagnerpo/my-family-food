package com.myfamilyfood.app.data.model

import com.myfamilyfood.app.domain.model.Invitation
import com.myfamilyfood.app.domain.model.InvitationStatus
import com.myfamilyfood.app.domain.model.Plan
import com.myfamilyfood.app.domain.model.ShoppingItem
import com.myfamilyfood.app.domain.model.ShoppingList
import com.myfamilyfood.app.domain.model.User

fun UserDto.toDomain() = User(
    uid = uid,
    email = email,
    displayName = displayName,
    photoUrl = photoUrl,
    plan = Plan.valueOf(plan)
)

fun User.toDto() = UserDto(
    uid = uid,
    email = email,
    displayName = displayName,
    photoUrl = photoUrl,
    plan = plan.name
)

fun ShoppingListDto.toDomain(items: List<ShoppingItem> = emptyList()) = ShoppingList(
    id = id,
    name = name,
    ownerId = ownerId,
    ownerEmail = ownerEmail,
    ownerName = ownerName,
    memberIds = memberIds,
    memberEmails = memberEmails,
    items = items,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun ShoppingList.toDto() = ShoppingListDto(
    id = id,
    name = name,
    ownerId = ownerId,
    ownerEmail = ownerEmail,
    ownerName = ownerName,
    memberIds = memberIds,
    memberEmails = memberEmails,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun ShoppingItemDto.toDomain() = ShoppingItem(
    id = id,
    name = name,
    quantity = quantity,
    unit = unit,
    isChecked = isChecked,
    addedBy = addedBy,
    addedByName = addedByName,
    createdAt = createdAt
)

fun ShoppingItem.toDto() = ShoppingItemDto(
    id = id,
    name = name,
    quantity = quantity,
    unit = unit,
    isChecked = isChecked,
    addedBy = addedBy,
    addedByName = addedByName,
    createdAt = createdAt
)

fun InvitationDto.toDomain() = Invitation(
    id = id,
    listId = listId,
    listName = listName,
    inviterEmail = inviterEmail,
    inviterName = inviterName,
    inviteeEmail = inviteeEmail,
    status = InvitationStatus.valueOf(status),
    createdAt = createdAt
)

fun Invitation.toDto() = InvitationDto(
    id = id,
    listId = listId,
    listName = listName,
    inviterEmail = inviterEmail,
    inviterName = inviterName,
    inviteeEmail = inviteeEmail,
    status = status.name,
    createdAt = createdAt
)
