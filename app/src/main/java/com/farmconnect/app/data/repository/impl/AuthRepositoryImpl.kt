package com.farmconnect.app.data.repository.impl

import android.content.Context
import android.net.Uri
import com.farmconnect.app.data.model.User
import com.farmconnect.app.data.model.UserRole
import com.farmconnect.app.data.remote.cloudinary.CloudinaryUploader
import com.farmconnect.app.data.repository.AuthRepository
import com.farmconnect.app.di.AppContainer
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth?,
    private val firestore: FirebaseFirestore?,
    private val context: Context? = null
) : AuthRepository {

    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        auth?.currentUser?.let { firebaseUser ->
            fetchUserData(firebaseUser.uid)
        } ?: run {
            _currentUser.value = null
        }
    }

    private fun fetchUserData(uid: String) {
        val firebaseUser = auth?.currentUser
        if (firebaseUser != null && _currentUser.value == null) {
            _currentUser.value = User(
                id = firebaseUser.uid,
                name = firebaseUser.displayName ?: firebaseUser.email?.substringBefore("@") ?: "FarmConnect User",
                email = firebaseUser.email ?: "",
                profileImageUrl = firebaseUser.photoUrl?.toString() ?: "",
                verified = true
            )
        }
        if (firestore != null) {
            firestore.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        val user = doc.toObject(User::class.java)
                        if (user != null) {
                            _currentUser.value = user
                        }
                    }
                }
                .addOnFailureListener {
                    // Offline fallback user is already set above
                }
        }
    }

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            if (auth != null) {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                val uid = result.user?.uid ?: throw Exception("Authentication failed")
                var fetchedUser: User? = null
                if (firestore != null) {
                    try {
                        val doc = firestore.collection("users").document(uid).get().await()
                        if (doc.exists()) {
                            fetchedUser = doc.toObject(User::class.java)
                        }
                    } catch (e: Exception) {
                        // Ignore Firestore offline error
                    }
                }
                val user = fetchedUser ?: User(
                    id = uid,
                    email = email,
                    name = email.substringBefore("@")
                )
                _currentUser.value = user
                Result.success(user)
            } else {
                val user = User(
                    id = "user_${email.hashCode()}",
                    name = email.substringBefore("@").replaceFirstChar { it.uppercase() },
                    email = email,
                    phone = "+91 98765 43210",
                    role = if (email.contains("buyer", ignoreCase = true)) UserRole.BUYER else if (email.contains("broker", ignoreCase = true)) UserRole.BROKER else UserRole.FARMER,
                    state = "Punjab",
                    district = "Ludhiana",
                    villageOrTown = "Khanna",
                    verified = true
                )
                _currentUser.value = user
                Result.success(user)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(
        email: String,
        password: String,
        name: String,
        phone: String,
        role: UserRole,
        state: String,
        district: String,
        villageOrTown: String
    ): Result<User> {
        return try {
            val newUser = if (auth != null) {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val uid = result.user?.uid ?: throw Exception("User creation failed")
                val user = User(
                    id = uid,
                    name = name,
                    email = email,
                    phone = phone,
                    role = role,
                    state = state,
                    district = district,
                    villageOrTown = villageOrTown,
                    createdAt = System.currentTimeMillis()
                )
                if (firestore != null) {
                    try {
                        firestore.collection("users").document(uid).set(user).await()
                    } catch (e: Exception) {
                        // Ignore Firestore write error if offline
                    }
                }
                user
            } else {
                User(
                    id = "user_${System.currentTimeMillis()}",
                    name = name,
                    email = email,
                    phone = phone,
                    role = role,
                    state = state,
                    district = district,
                    villageOrTown = villageOrTown,
                    createdAt = System.currentTimeMillis()
                )
            }
            _currentUser.value = newUser
            Result.success(newUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signInWithGoogle(idToken: String): Result<User> {
        return try {
            if (auth != null) {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val result = auth.signInWithCredential(credential).await()
                val firebaseUser = result.user ?: throw Exception("Google Authentication failed")
                val uid = firebaseUser.uid

                var existing: User? = null
                if (firestore != null) {
                    try {
                        val doc = firestore.collection("users").document(uid).get().await()
                        if (doc.exists()) {
                            existing = doc.toObject(User::class.java)
                        }
                    } catch (e: Exception) {
                        // Ignore Firestore offline error
                    }
                }

                val user = existing ?: User(
                    id = uid,
                    name = firebaseUser.displayName ?: "FarmConnect User",
                    email = firebaseUser.email ?: "",
                    profileImageUrl = firebaseUser.photoUrl?.toString() ?: "",
                    verified = true,
                    createdAt = System.currentTimeMillis()
                )

                if (existing == null && firestore != null) {
                    try {
                        firestore.collection("users").document(uid).set(user)
                    } catch (e: Exception) {
                        // Ignore Firestore write error if offline
                    }
                }

                _currentUser.value = user
                Result.success(user)
            } else {
                val user = User(
                    id = "user_google_${System.currentTimeMillis()}",
                    name = "Google User",
                    email = "user@gmail.com",
                    verified = true
                )
                _currentUser.value = user
                Result.success(user)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout() {
        auth?.signOut()
        _currentUser.value = null
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            auth?.sendPasswordResetEmail(email)?.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProfile(user: User): Result<Unit> {
        return try {
            firestore?.collection("users")?.document(user.id)?.set(user)?.await()
            _currentUser.value = user
            Result.success(Unit)
        } catch (e: Exception) {
            _currentUser.value = user
            Result.success(Unit)
        }
    }

    override suspend fun uploadProfilePicture(imageUri: Uri): Result<String> {
        return try {
            val user = _currentUser.value ?: return Result.failure(Exception("User not logged in"))
            val ctx = context ?: AppContainer.appContext ?: return Result.failure(Exception("Context not initialized"))
            val uploadResult = CloudinaryUploader.uploadImage(ctx, imageUri, folder = "profiles")
            if (uploadResult.isSuccess) {
                val imageUrl = uploadResult.getOrThrow()
                val updatedUser = user.copy(profileImageUrl = imageUrl)
                updateProfile(updatedUser)
                Result.success(imageUrl)
            } else {
                Result.failure(uploadResult.exceptionOrNull() ?: Exception("Cloudinary upload failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserProfile(userId: String): Result<User> = withContext(Dispatchers.IO) {
        return@withContext try {
            if (firestore != null && userId.isNotBlank()) {
                val doc = firestore.collection("users").document(userId).get().await()
                if (doc.exists()) {
                    val user = doc.toObject(User::class.java)
                    if (user != null) {
                        return@withContext Result.success(user)
                    }
                }
            }
            Result.failure(Exception("User profile not found"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
