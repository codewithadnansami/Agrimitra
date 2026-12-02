package com.farmconnect.app.data.model

data class Order(
    val id: String = "",
    val offerId: String? = null,
    val productId: String = "",
    val productName: String = "",
    val productImage: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val buyerPhone: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val sellerPhone: String = "",
    val agreedPricePerUnit: Double = 0.0,
    val quantity: Double = 0.0,
    val unit: QuantityUnit = QuantityUnit.KG,
    val totalAmount: Double = 0.0,
    val deliveryType: String = "Delivery",
    val status: OrderStatus = OrderStatus.AWAITING_CONFIRMATION,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
