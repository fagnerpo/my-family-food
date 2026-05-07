package com.myfamilyfood.app.domain.model

data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val plan: Plan = Plan.FREE
)

enum class Plan {
    FREE,
    PREMIUM
}
