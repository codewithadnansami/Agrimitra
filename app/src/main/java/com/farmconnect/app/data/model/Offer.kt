package com.farmconnect.app.data.model

data class Offer(
    val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val productImage: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val offeredPrice: Double = 0.0,
    val requestedQuantity: Double = 0.0,
    val unit: QuantityUnit = QuantityUnit.KG,
    val totalAmount: Double = 0.0,
    val message: String = "",
    val status: OfferStatus = OfferStatus.PENDING,
    val counterPrice: Double? = null,
    val counterQuantity: Double? = null,
    val counterMessage: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
