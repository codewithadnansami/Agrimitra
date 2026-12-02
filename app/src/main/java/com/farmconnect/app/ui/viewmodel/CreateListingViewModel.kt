package com.farmconnect.app.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmconnect.app.data.model.Category
import com.farmconnect.app.data.model.Product
import com.farmconnect.app.data.model.QualityGrade
import com.farmconnect.app.data.model.QuantityUnit
import com.farmconnect.app.data.repository.AuthRepository
import com.farmconnect.app.data.repository.ProductRepository
import com.farmconnect.app.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CreateListingUiState(
    val name: String = "",
    val category: Category = Category.VEGETABLES,
    val variety: String = "",
    val description: String = "",
    val qualityGrade: QualityGrade = QualityGrade.GRADE_A,
    val availableQuantity: String = "",
    val quantityUnit: QuantityUnit = QuantityUnit.QUINTAL,
    val pricePerUnit: String = "",
    val isNegotiable: Boolean = true,
    val minOrderQuantity: String = "1",
    val harvestDate: String = "",
    val state: String = "",
    val district: String = "",
    val villageOrTown: String = "",
    val isOrganic: Boolean = false,
    val deliveryAvailable: Boolean = true,
    val pickupAvailable: Boolean = true,
    val selectedImages: List<Uri> = emptyList(),
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val createdProductId: String? = null,
    val errorMessage: String? = null
)

class CreateListingViewModel(
    private val productRepository: ProductRepository = AppContainer.productRepository,
    private val authRepository: AuthRepository = AppContainer.authRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateListingUiState())
    val uiState: StateFlow<CreateListingUiState> = _uiState.asStateFlow()

    init {
        val user = authRepository.currentUser.value
        if (user != null) {
            _uiState.value = _uiState.value.copy(
                state = user.state,
                district = user.district,
                villageOrTown = user.villageOrTown
            )
        }
    }

    fun updateName(v: String) { _uiState.value = _uiState.value.copy(name = v) }
    fun updateCategory(v: Category) { _uiState.value = _uiState.value.copy(category = v) }
    fun updateVariety(v: String) { _uiState.value = _uiState.value.copy(variety = v) }
    fun updateDescription(v: String) { _uiState.value = _uiState.value.copy(description = v) }
    fun updateQualityGrade(v: QualityGrade) { _uiState.value = _uiState.value.copy(qualityGrade = v) }
    fun updateAvailableQuantity(v: String) { _uiState.value = _uiState.value.copy(availableQuantity = v) }
    fun updateQuantityUnit(v: QuantityUnit) { _uiState.value = _uiState.value.copy(quantityUnit = v) }
    fun updatePricePerUnit(v: String) { _uiState.value = _uiState.value.copy(pricePerUnit = v) }
    fun updateIsNegotiable(v: Boolean) { _uiState.value = _uiState.value.copy(isNegotiable = v) }
    fun updateMinOrderQuantity(v: String) { _uiState.value = _uiState.value.copy(minOrderQuantity = v) }
    fun updateHarvestDate(v: String) { _uiState.value = _uiState.value.copy(harvestDate = v) }
    fun updateState(v: String) { _uiState.value = _uiState.value.copy(state = v) }
    fun updateDistrict(v: String) { _uiState.value = _uiState.value.copy(district = v) }
    fun updateVillageOrTown(v: String) { _uiState.value = _uiState.value.copy(villageOrTown = v) }
    fun updateIsOrganic(v: Boolean) { _uiState.value = _uiState.value.copy(isOrganic = v) }
    fun updateDeliveryAvailable(v: Boolean) { _uiState.value = _uiState.value.copy(deliveryAvailable = v) }
    fun updatePickupAvailable(v: Boolean) { _uiState.value = _uiState.value.copy(pickupAvailable = v) }
    fun addImage(uri: Uri) {
        val current = _uiState.value.selectedImages.toMutableList()
        current.add(uri)
        _uiState.value = _uiState.value.copy(selectedImages = current)
    }
    fun removeImage(uri: Uri) {
        val current = _uiState.value.selectedImages.toMutableList()
        current.remove(uri)
        _uiState.value = _uiState.value.copy(selectedImages = current)
    }

    fun publishListing() {
        val state = _uiState.value
        if (state.name.isBlank()) {
            _uiState.value = state.copy(errorMessage = "Product name cannot be empty")
            return
        }
        val qty = state.availableQuantity.toDoubleOrNull()
        if (qty == null || qty <= 0.0) {
            _uiState.value = state.copy(errorMessage = "Please enter a valid available quantity")
            return
        }
        val price = state.pricePerUnit.toDoubleOrNull()
        if (price == null || price <= 0.0) {
            _uiState.value = state.copy(errorMessage = "Please enter a valid price per unit")
            return
        }

        val user = authRepository.currentUser.value ?: return

        val product = Product(
            sellerId = user.id,
            sellerName = user.name,
            sellerRole = user.role,
            sellerPhone = user.phone,
            name = state.name.trim(),
            category = state.category,
            variety = state.variety.trim(),
            description = state.description.trim(),
            qualityGrade = state.qualityGrade,
            availableQuantity = qty,
            quantityUnit = state.quantityUnit,
            pricePerUnit = price,
            isNegotiable = state.isNegotiable,
            minOrderQuantity = state.minOrderQuantity.toDoubleOrNull() ?: 1.0,
            harvestDate = state.harvestDate,
            state = state.state,
            district = state.district,
            villageOrTown = state.villageOrTown,
            isOrganic = state.isOrganic,
            deliveryAvailable = state.deliveryAvailable,
            pickupAvailable = state.pickupAvailable
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = productRepository.createProduct(product, state.selectedImages)
            result.onSuccess { newId ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isSuccess = true,
                    createdProductId = newId
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = err.localizedMessage ?: "Failed to publish listing"
                )
            }
        }
    }

    fun resetState() {
        val user = authRepository.currentUser.value
        _uiState.value = CreateListingUiState(
            state = user?.state ?: "",
            district = user?.district ?: "",
            villageOrTown = user?.villageOrTown ?: ""
        )
    }
}
