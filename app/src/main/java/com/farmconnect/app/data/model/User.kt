package com.farmconnect.app.data.model

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: UserRole = UserRole.BUYER,
    val profileImageUrl: String = "",
    val state: String = "",
    val district: String = "",
    val villageOrTown: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val verified: Boolean = false,
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val completedTransactions: Int = 0,
    val bio: String = ""
) {
    val locationFormatted: String
        get() {
            val parts = listOf(villageOrTown, district, state).filter { it.isNotBlank() }
            return if (parts.isEmpty()) "Location not set" else parts.joinToString(", ")
        }
}
