package com.myfamilyfood.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.myfamilyfood.app.data.model.InvitationDto
import com.myfamilyfood.app.data.model.toDomain
import com.myfamilyfood.app.data.model.toDto
import com.myfamilyfood.app.domain.model.Invitation
import com.myfamilyfood.app.domain.model.InvitationStatus
import com.myfamilyfood.app.domain.repository.InvitationRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InvitationRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : InvitationRepository {

    private val invitationsCollection = firestore.collection("invitations")

    override fun getReceivedInvitations(userEmail: String): Flow<List<Invitation>> = callbackFlow {
        val listener = invitationsCollection
            .whereEqualTo("inviteeEmail", userEmail)
            .whereEqualTo("status", InvitationStatus.PENDING.name)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val invitations = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(InvitationDto::class.java)?.toDomain()
                } ?: emptyList()
                trySend(invitations)
            }
        awaitClose { listener.remove() }
    }

    override fun getSentInvitations(listId: String): Flow<List<Invitation>> = callbackFlow {
        val listener = invitationsCollection
            .whereEqualTo("listId", listId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val invitations = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(InvitationDto::class.java)?.toDomain()
                } ?: emptyList()
                trySend(invitations)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun sendInvitation(invitation: Invitation): Result<Unit> {
        return try {
            val existing = invitationsCollection
                .whereEqualTo("listId", invitation.listId)
                .whereEqualTo("inviteeEmail", invitation.inviteeEmail)
                .whereEqualTo("status", InvitationStatus.PENDING.name)
                .get().await()

            if (!existing.isEmpty) {
                return Result.failure(Exception("Invitation already sent to this user"))
            }

            val docRef = invitationsCollection.document()
            val invitationWithId = invitation.copy(id = docRef.id)
            docRef.set(invitationWithId.toDto()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun acceptInvitation(invitationId: String): Result<Invitation> {
        return try {
            val doc = invitationsCollection.document(invitationId).get().await()
            val invitation = doc.toObject(InvitationDto::class.java)?.toDomain()
                ?: return Result.failure(Exception("Invitation not found"))

            invitationsCollection.document(invitationId)
                .update("status", InvitationStatus.ACCEPTED.name).await()

            Result.success(invitation.copy(status = InvitationStatus.ACCEPTED))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun declineInvitation(invitationId: String): Result<Unit> {
        return try {
            invitationsCollection.document(invitationId)
                .update("status", InvitationStatus.DECLINED.name).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cancelInvitation(invitationId: String): Result<Unit> {
        return try {
            invitationsCollection.document(invitationId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
