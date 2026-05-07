package com.myfamilyfood.app.domain.repository

import com.myfamilyfood.app.domain.model.Plan
import com.myfamilyfood.app.domain.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun getUserProfile(userId: String): Flow<User?>
    suspend fun createOrUpdateUser(user: User): Result<Unit>
    suspend fun updatePlan(userId: String, plan: Plan): Result<Unit>
    suspend fun findUserByEmail(email: String): Result<User?>
}
