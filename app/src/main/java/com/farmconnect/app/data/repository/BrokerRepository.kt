package com.farmconnect.app.data.repository

import com.farmconnect.app.data.model.BrokerProfile
import com.farmconnect.app.data.model.Product
import com.farmconnect.app.data.model.User
import kotlinx.coroutines.flow.Flow

interface BrokerRepository {
    suspend fun getBrokerProfile(userId: String): Result<BrokerProfile?>
    suspend fun saveBrokerProfile(profile: BrokerProfile): Result<Unit>
    fun getManagedListings(brokerId: String): Flow<List<Product>>
    fun getConnectedFarmers(brokerId: String): Flow<List<User>>
}
