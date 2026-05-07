package com.myfamilyfood.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.myfamilyfood.app.data.model.UserDto
import com.myfamilyfood.app.data.model.toDomain
import com.myfamilyfood.app.data.model.toDto
import com.myfamilyfood.app.domain.model.Plan
import com.myfamilyfood.app.domain.model.User
import com.myfamilyfood.app.domain.repository.UserRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : UserRepository {

    private val usersCollection = firestore.collection("users")

    override fun getUserProfile(userId: String): Flow<User?> = callbackFlow {
        val listener = usersCollection.document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val user = snapshot?.toObject(UserDto::class.java)?.toDomain()
                trySend(user)
            }
        awaitClose { listener.remove() }
    }

    override suspend fun createOrUpdateUser(user: User): Result<Unit> {
        return try {
            usersCollection.document(user.uid).set(user.toDto()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePlan(userId: String, plan: Plan): Result<Unit> {
        return try {
            usersCollection.document(userId).update("plan", plan.name).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun findUserByEmail(email: String): Result<User?> {
        return try {
            val snapshot = usersCollection
                .whereEqualTo("email", email)
                .get()
                .await()
            val user = snapshot.documents.firstOrNull()
                ?.toObject(UserDto::class.java)
                ?.toDomain()
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
