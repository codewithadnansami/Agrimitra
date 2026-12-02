package com.farmconnect.app.data.model

data class Product(
    val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val sellerRole: UserRole = UserRole.FARMER,
    val sellerPhone: String = "",
    val brokerId: String? = null,
    val brokerName: String? = null,
    val name: String = "",
    val category: Category = Category.OTHER,
    val variety: String = "",
    val description: String = "",
    val images: List<String> = emptyList(),
    val qualityGrade: QualityGrade = QualityGrade.GRADE_A,
    val availableQuantity: Double = 0.0,
    val quantityUnit: QuantityUnit = QuantityUnit.KG,
    val pricePerUnit: Double = 0.0,
    val isNegotiable: Boolean = true,
    val minOrderQuantity: Double = 1.0,
    val harvestDate: String = "",
    val state: String = "",
    val district: String = "",
    val villageOrTown: String = "",
    val isOrganic: Boolean = false,
    val deliveryAvailable: Boolean = true,
    val pickupAvailable: Boolean = true,
    val status: ListingStatus = ListingStatus.ACTIVE,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val viewCount: Int = 0
) {
    val locationFormatted: String
        get() {
            val parts = listOf(villageOrTown, district, state).filter { it.isNotBlank() }
            return if (parts.isEmpty()) "Location not specified" else parts.joinToString(", ")
        }

    val primaryImage: String
        get() = images.firstOrNull() ?: ""
}
