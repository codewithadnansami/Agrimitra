package com.farmconnect.app.data.repository

import com.farmconnect.app.data.model.User
import com.farmconnect.app.data.model.UserRole
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val currentUser: StateFlow<User?>
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(
        email: String,
        password: String,
        name: String,
        phone: String,
        role: UserRole,
        state: String,
        district: String,
        villageOrTown: String
    ): Result<User>
    suspend fun signInWithGoogle(idToken: String): Result<User>
    suspend fun logout()
    suspend fun sendPasswordResetEmail(email: String): Result<Unit>
    suspend fun updateProfile(user: User): Result<Unit>
    suspend fun uploadProfilePicture(imageUri: android.net.Uri): Result<String>
    suspend fun getUserProfile(userId: String): Result<User>
}
