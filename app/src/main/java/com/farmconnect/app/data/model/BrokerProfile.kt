package com.farmconnect.app.data.model

data class BrokerProfile(
    val id: String = "",
    val userId: String = "",
    val agencyName: String = "",
    val commissionRate: Double = 0.0,
    val commissionTerms: String = "",
    val managedFarmerIds: List<String> = emptyList(),
    val licenseNumber: String = "",
    val totalManagedListings: Int = 0
)
