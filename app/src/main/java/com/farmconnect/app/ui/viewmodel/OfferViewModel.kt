package com.farmconnect.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmconnect.app.data.model.Offer
import com.farmconnect.app.data.model.OfferStatus
import com.farmconnect.app.data.model.Product
import com.farmconnect.app.data.model.QuantityUnit
import com.farmconnect.app.data.repository.AuthRepository
import com.farmconnect.app.data.repository.OfferRepository
import com.farmconnect.app.data.repository.ProductRepository
import com.farmconnect.app.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MakeOfferUiState(
    val product: Product? = null,
    val offeredPrice: String = "",
    val requestedQuantity: String = "",
    val unit: QuantityUnit = QuantityUnit.KG,
    val message: String = "",
    val isLoading: Boolean = false,
    val isSubmitted: Boolean = false,
    val errorMessage: String? = null
)

data class ManageOffersUiState(
    val incomingOffers: List<Offer> = emptyList(),
    val outgoingOffers: List<Offer> = emptyList(),
    val isLoading: Boolean = true
)

class OfferViewModel(
    private val offerRepository: OfferRepository = AppContainer.offerRepository,
    private val productRepository: ProductRepository = AppContainer.productRepository,
    private val authRepository: AuthRepository = AppContainer.authRepository
) : ViewModel() {

    private val _makeOfferUiState = MutableStateFlow(MakeOfferUiState())
    val makeOfferUiState: StateFlow<MakeOfferUiState> = _makeOfferUiState.asStateFlow()

    private val _manageOffersUiState = MutableStateFlow(ManageOffersUiState())
    val manageOffersUiState: StateFlow<ManageOffersUiState> = _manageOffersUiState.asStateFlow()

    fun loadProductForOffer(productId: String) {
        viewModelScope.launch {
            productRepository.getProduct(productId).collect { product ->
                if (product != null) {
                    _makeOfferUiState.value = MakeOfferUiState(
                        product = product,
                        offeredPrice = product.pricePerUnit.toString(),
                        requestedQuantity = product.minOrderQuantity.toString(),
                        unit = product.quantityUnit
                    )
                }
            }
        }
    }

    fun updateOfferedPrice(v: String) { _makeOfferUiState.value = _makeOfferUiState.value.copy(offeredPrice = v) }
    fun updateRequestedQuantity(v: String) { _makeOfferUiState.value = _makeOfferUiState.value.copy(requestedQuantity = v) }
    fun updateMessage(v: String) { _makeOfferUiState.value = _makeOfferUiState.value.copy(message = v) }

    fun submitOffer() {
        val state = _makeOfferUiState.value
        val prod = state.product ?: return
        val user = authRepository.currentUser.value ?: return

        val price = state.offeredPrice.toDoubleOrNull()
        if (price == null || price <= 0) {
            _makeOfferUiState.value = state.copy(errorMessage = "Enter a valid offer price")
            return
        }

        val qty = state.requestedQuantity.toDoubleOrNull()
        if (qty == null || qty <= 0 || qty > prod.availableQuantity) {
            _makeOfferUiState.value = state.copy(errorMessage = "Enter valid quantity (max available: ${prod.availableQuantity})")
            return
        }

        val total = price * qty

        val offer = Offer(
            productId = prod.id,
            productName = prod.name,
            productImage = prod.primaryImage,
            buyerId = user.id,
            buyerName = user.name,
            sellerId = prod.sellerId,
            sellerName = prod.sellerName,
            offeredPrice = price,
            requestedQuantity = qty,
            unit = state.unit,
            totalAmount = total,
            message = state.message
        )

        viewModelScope.launch {
            _makeOfferUiState.value = state.copy(isLoading = true, errorMessage = null)
            offerRepository.createOffer(offer)
                .onSuccess {
                    _makeOfferUiState.value = state.copy(isLoading = false, isSubmitted = true)
                }
                .onFailure { err ->
                    _makeOfferUiState.value = state.copy(isLoading = false, errorMessage = err.localizedMessage)
                }
        }
    }

    fun loadUserOffers() {
        val user = authRepository.currentUser.value ?: return
        viewModelScope.launch {
            offerRepository.getOffersForSeller(user.id).collect { incoming ->
                offerRepository.getOffersForBuyer(user.id).collect { outgoing ->
                    _manageOffersUiState.value = ManageOffersUiState(
                        incomingOffers = incoming,
                        outgoingOffers = outgoing,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun respondToOffer(
        offerId: String,
        status: OfferStatus,
        counterPrice: Double? = null,
        counterQuantity: Double? = null,
        counterMessage: String? = null
    ) {
        viewModelScope.launch {
            offerRepository.updateOfferStatus(offerId, status, counterPrice, counterQuantity, counterMessage)
        }
    }
}
