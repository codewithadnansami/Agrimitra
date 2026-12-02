package com.farmconnect.app.ui.screens.negotiation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.farmconnect.app.ui.components.FarmConnectPrimaryButton
import com.farmconnect.app.ui.components.FarmConnectTextField
import com.farmconnect.app.ui.components.FullScreenLoading
import com.farmconnect.app.ui.theme.ForestGreenPrimary
import com.farmconnect.app.ui.viewmodel.OfferViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MakeOfferScreen(
    productId: String,
    viewModel: OfferViewModel,
    onBackClick: () -> Unit,
    onOfferSubmitted: () -> Unit
) {
    LaunchedEffect(productId) {
        viewModel.loadProductForOffer(productId)
    }

    val uiState by viewModel.makeOfferUiState.collectAsState()
    val product = uiState.product

    LaunchedEffect(uiState.isSubmitted) {
        if (uiState.isSubmitted) {
            onOfferSubmitted()
        }
    }

    if (product == null) {
        FullScreenLoading()
        return
    }

    val price = uiState.offeredPrice.toDoubleOrNull() ?: 0.0
    val qty = uiState.requestedQuantity.toDoubleOrNull() ?: 0.0
    val total = price * qty

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Submit Price Offer", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Product summary card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(text = product.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(text = "Listed Price: ₹${product.pricePerUnit.toInt()}/${product.quantityUnit.shortName}", color = ForestGreenPrimary, fontWeight = FontWeight.Bold)
                    Text(text = "Seller: ${product.sellerName}", style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(text = "Your Offer Proposal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            FarmConnectTextField(
                value = uiState.offeredPrice,
                onValueChange = { viewModel.updateOfferedPrice(it) },
                label = "Proposed Price per Unit (₹)",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(12.dp))

            FarmConnectTextField(
                value = uiState.requestedQuantity,
                onValueChange = { viewModel.updateRequestedQuantity(it) },
                label = "Required Quantity (${product.quantityUnit.shortName})",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(12.dp))

            FarmConnectTextField(
                value = uiState.message,
                onValueChange = { viewModel.updateMessage(it) },
                label = "Offer Message / Logistics Note",
                placeholder = "e.g. We will arrange self pickup from Khanna warehouse tomorrow.",
                singleLine = false
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = ForestGreenPrimary.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Total Deal Value", style = MaterialTheme.typography.labelLarge)
                        Text(text = "₹${total.toInt()}", style = MaterialTheme.typography.headlineMedium, color = ForestGreenPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (!uiState.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelMedium
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            FarmConnectPrimaryButton(
                text = "Send Offer to Seller",
                onClick = { viewModel.submitOffer() },
                isLoading = uiState.isLoading
            )
        }
    }
}
