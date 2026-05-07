package com.myfamilyfood.app.domain.repository

import com.myfamilyfood.app.domain.model.Invitation
import kotlinx.coroutines.flow.Flow

interface InvitationRepository {
    fun getReceivedInvitations(userEmail: String): Flow<List<Invitation>>
    fun getSentInvitations(listId: String): Flow<List<Invitation>>
    suspend fun sendInvitation(invitation: Invitation): Result<Unit>
    suspend fun acceptInvitation(invitationId: String): Result<Invitation>
    suspend fun declineInvitation(invitationId: String): Result<Unit>
    suspend fun cancelInvitation(invitationId: String): Result<Unit>
}
