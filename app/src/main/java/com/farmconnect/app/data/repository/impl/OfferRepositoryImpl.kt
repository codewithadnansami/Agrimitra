package com.farmconnect.app.data.repository.impl

import com.farmconnect.app.data.model.Offer
import com.farmconnect.app.data.model.OfferStatus
import com.farmconnect.app.data.model.QuantityUnit
import com.farmconnect.app.data.repository.OfferRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfferRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore?
) : OfferRepository {

    private val _offers = MutableStateFlow<List<Offer>>(createInitialDummyOffers())

    override suspend fun createOffer(offer: Offer): Result<String> {
        return try {
            val id = "offer_${System.currentTimeMillis()}"
            val newOffer = offer.copy(
                id = id,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            firestore?.collection("offers")?.document(id)?.set(newOffer)
            val list = _offers.value.toMutableList()
            list.add(0, newOffer)
            _offers.value = list
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateOfferStatus(
        offerId: String,
        status: OfferStatus,
        counterPrice: Double?,
        counterQuantity: Double?,
        counterMessage: String?
    ): Result<Unit> {
        return try {
            val updated = _offers.value.map { offer ->
                if (offer.id == offerId) {
                    offer.copy(
                        status = status,
                        counterPrice = counterPrice ?: offer.counterPrice,
                        counterQuantity = counterQuantity ?: offer.counterQuantity,
                        counterMessage = counterMessage ?: offer.counterMessage,
                        updatedAt = System.currentTimeMillis()
                    )
                } else offer
            }
            _offers.value = updated
            firestore?.collection("offers")?.document(offerId)?.update(
                mapOf(
                    "status" to status.name,
                    "counterPrice" to counterPrice,
                    "counterQuantity" to counterQuantity,
                    "counterMessage" to counterMessage,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getOffersForProduct(productId: String): Flow<List<Offer>> {
        return _offers.map { list -> list.filter { it.productId == productId } }
    }

    override fun getOffersForBuyer(buyerId: String): Flow<List<Offer>> {
        return _offers.map { list -> list.filter { it.buyerId == buyerId } }
    }

    override fun getOffersForSeller(sellerId: String): Flow<List<Offer>> {
        return _offers.map { list -> list.filter { it.sellerId == sellerId } }
    }

    override fun getOffer(offerId: String): Flow<Offer?> {
        return _offers.map { list -> list.find { it.id == offerId } }
    }

    private fun createInitialDummyOffers(): List<Offer> {
        return listOf(
            Offer(
                id = "offer_101",
                productId = "prod_1",
                productName = "Fresh Organic Tomatoes",
                productImage = "https://images.unsplash.com/photo-1592924357228-91a4daadcfea?auto=format&fit=crop&q=80&w=400",
                buyerId = "user_buyer_1",
                buyerName = "Sunil Agro Pvt Ltd",
                sellerId = "user_demo_farmer",
                sellerName = "Ramesh Kumar",
                offeredPrice = 1650.0,
                requestedQuantity = 20.0,
                unit = QuantityUnit.QUINTAL,
                totalAmount = 33000.0,
                message = "We can take 20 quintals if price is ₹1,650/qtl with delivery to Ludhiana mandi.",
                status = OfferStatus.PENDING,
                createdAt = System.currentTimeMillis() - 3600000
            )
        )
    }
}
