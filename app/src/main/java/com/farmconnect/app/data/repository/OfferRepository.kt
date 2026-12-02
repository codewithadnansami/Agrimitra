package com.farmconnect.app.data.repository

import com.farmconnect.app.data.model.Offer
import com.farmconnect.app.data.model.OfferStatus
import kotlinx.coroutines.flow.Flow

interface OfferRepository {
    suspend fun createOffer(offer: Offer): Result<String>
    suspend fun updateOfferStatus(
        offerId: String,
        status: OfferStatus,
        counterPrice: Double? = null,
        counterQuantity: Double? = null,
        counterMessage: String? = null
    ): Result<Unit>
    fun getOffersForProduct(productId: String): Flow<List<Offer>>
    fun getOffersForBuyer(buyerId: String): Flow<List<Offer>>
    fun getOffersForSeller(sellerId: String): Flow<List<Offer>>
    fun getOffer(offerId: String): Flow<Offer?>
}
