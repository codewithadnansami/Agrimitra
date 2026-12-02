package com.farmconnect.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmconnect.app.data.model.Product
import com.farmconnect.app.data.model.Review
import com.farmconnect.app.data.model.User
import com.farmconnect.app.data.repository.AuthRepository
import com.farmconnect.app.data.repository.ProductRepository
import com.farmconnect.app.data.repository.ReviewRepository
import com.farmconnect.app.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileUiState(
    val currentUser: User? = null,
    val favouriteProducts: List<Product> = emptyList(),
    val sellerListings: List<Product> = emptyList(),
    val reviews: List<Review> = emptyList(),
    val isLoading: Boolean = true
)

class ProfileViewModel(
    private val authRepository: AuthRepository = AppContainer.authRepository,
    private val productRepository: ProductRepository = AppContainer.productRepository,
    private val reviewRepository: ReviewRepository = AppContainer.reviewRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfileData()
    }

    fun loadProfileData() {
        val user = authRepository.currentUser.value ?: return
        viewModelScope.launch {
            productRepository.getFavouriteProducts(user.id).collect { favs ->
                productRepository.getSellerProducts(user.id).collect { listings ->
                    reviewRepository.getUserReviews(user.id).collect { reviews ->
                        _uiState.value = ProfileUiState(
                            currentUser = user,
                            favouriteProducts = favs,
                            sellerListings = listings,
                            reviews = reviews,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    fun updateProfile(name: String, phone: String, state: String, district: String, village: String, bio: String) {
        val currentUser = authRepository.currentUser.value ?: return
        val updatedUser = currentUser.copy(
            name = name,
            phone = phone,
            state = state,
            district = district,
            villageOrTown = village,
            bio = bio
        )
        viewModelScope.launch {
            authRepository.updateProfile(updatedUser)
        }
    }

    fun uploadProfilePicture(imageUri: android.net.Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = authRepository.uploadProfilePicture(imageUri)
            result.onSuccess { newUrl ->
                val currentUser = _uiState.value.currentUser
                if (currentUser != null) {
                    _uiState.value = _uiState.value.copy(
                        currentUser = currentUser.copy(profileImageUrl = newUrl),
                        isLoading = false
                    )
                }
            }.onFailure {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun logout(onLogoutComplete: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = ProfileUiState(isLoading = false)
            onLogoutComplete()
        }
    }
}
