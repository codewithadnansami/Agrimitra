package com.farmconnect.app.data.repository.impl

import com.farmconnect.app.data.model.BrokerProfile
import com.farmconnect.app.data.model.Product
import com.farmconnect.app.data.model.User
import com.farmconnect.app.data.model.UserRole
import com.farmconnect.app.data.repository.BrokerRepository
import com.farmconnect.app.data.repository.ProductRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BrokerRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore?,
    private val productRepository: ProductRepository
) : BrokerRepository {

    private val _brokerProfiles = MutableStateFlow<Map<String, BrokerProfile>>(createInitialBrokerProfiles())

    override suspend fun getBrokerProfile(userId: String): Result<BrokerProfile?> {
        return Result.success(_brokerProfiles.value[userId])
    }

    override suspend fun saveBrokerProfile(profile: BrokerProfile): Result<Unit> {
        return try {
            val map = _brokerProfiles.value.toMutableMap()
            map[profile.userId] = profile
            _brokerProfiles.value = map
            firestore?.collection("brokers")?.document(profile.userId)?.set(profile)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getManagedListings(brokerId: String): Flow<List<Product>> {
        return productRepository.getActiveProducts().map { products ->
            products.filter { it.brokerId == brokerId }
        }
    }

    override fun getConnectedFarmers(brokerId: String): Flow<List<User>> {
        return MutableStateFlow(
            listOf(
                User(
                    id = "user_demo_farmer",
                    name = "Ramesh Kumar",
                    phone = "+91 98765 43210",
                    role = UserRole.FARMER,
                    state = "Punjab",
                    district = "Ludhiana"
                ),
                User(
                    id = "user_farmer_2",
                    name = "Gurpreet Singh",
                    phone = "+91 98123 45678",
                    role = UserRole.FARMER,
                    state = "Punjab",
                    district = "Amritsar"
                )
            )
        )
    }

    private fun createInitialBrokerProfiles(): Map<String, BrokerProfile> {
        return mapOf(
            "user_broker_demo" to BrokerProfile(
                id = "bp_1",
                userId = "user_broker_demo",
                agencyName = "Punjab Krishi Brokerage Services",
                commissionRate = 1.5,
                commissionTerms = "1.5% commission on final agreed order value. Full assistance with quality check and mandis transport.",
                managedFarmerIds = listOf("user_demo_farmer", "user_farmer_2"),
                licenseNumber = "PB-AGRI-BRK-2024-8842",
                totalManagedListings = 12
            )
        )
    }
}
