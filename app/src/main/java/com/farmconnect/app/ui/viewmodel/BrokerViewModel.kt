package com.farmconnect.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.farmconnect.app.data.model.BrokerProfile
import com.farmconnect.app.data.model.Product
import com.farmconnect.app.data.model.User
import com.farmconnect.app.data.repository.AuthRepository
import com.farmconnect.app.data.repository.BrokerRepository
import com.farmconnect.app.di.AppContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BrokerUiState(
    val brokerProfile: BrokerProfile? = null,
    val managedListings: List<Product> = emptyList(),
    val connectedFarmers: List<User> = emptyList(),
    val isLoading: Boolean = true
)

class BrokerViewModel(
    private val brokerRepository: BrokerRepository = AppContainer.brokerRepository,
    private val authRepository: AuthRepository = AppContainer.authRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BrokerUiState())
    val uiState: StateFlow<BrokerUiState> = _uiState.asStateFlow()

    init {
        loadBrokerData()
    }

    fun loadBrokerData() {
        val user = authRepository.currentUser.value ?: return
        viewModelScope.launch {
            brokerRepository.getBrokerProfile(user.id).onSuccess { profile ->
                val brokerId = profile?.id ?: user.id
                brokerRepository.getManagedListings(brokerId).collect { listings ->
                    brokerRepository.getConnectedFarmers(brokerId).collect { farmers ->
                        _uiState.value = BrokerUiState(
                            brokerProfile = profile,
                            managedListings = listings,
                            connectedFarmers = farmers,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    fun saveProfile(agencyName: String, commissionRate: Double, terms: String, license: String) {
        val user = authRepository.currentUser.value ?: return
        val profile = BrokerProfile(
            userId = user.id,
            agencyName = agencyName,
            commissionRate = commissionRate,
            commissionTerms = terms,
            licenseNumber = license
        )
        viewModelScope.launch {
            brokerRepository.saveBrokerProfile(profile)
            loadBrokerData()
        }
    }
}
