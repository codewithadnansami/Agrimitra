package com.farmconnect.app.ui.screens.negotiation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.farmconnect.app.data.model.Offer
import com.farmconnect.app.data.model.OfferStatus
import com.farmconnect.app.ui.components.EmptyStateView
import com.farmconnect.app.ui.components.FarmConnectPrimaryButton
import com.farmconnect.app.ui.components.FullScreenLoading
import com.farmconnect.app.ui.theme.ForestGreenPrimary
import com.farmconnect.app.ui.theme.HarvestAccent
import com.farmconnect.app.ui.viewmodel.OfferViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageOffersScreen(
    viewModel: OfferViewModel,
    onBackClick: () -> Unit
) {
    LaunchedEffect(Unit) {
        viewModel.loadUserOffers()
    }

    val uiState by viewModel.manageOffersUiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    if (uiState.isLoading) {
        FullScreenLoading()
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Price Negotiation Offers", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
                .background(MaterialTheme.colorScheme.background)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Received (${uiState.incomingOffers.size})") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Sent (${uiState.outgoingOffers.size})") }
                )
            }

            val list = if (selectedTab == 0) uiState.incomingOffers else uiState.outgoingOffers

            if (list.isEmpty()) {
                EmptyStateView(
                    title = if (selectedTab == 0) "No Received Offers" else "No Sent Offers",
                    description = if (selectedTab == 0) "When buyers offer prices on your listings, they will appear here!" else "Submit price offers on seller crop listings to initiate deals.",
                    icon = Icons.Default.LocalOffer
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(list) { offer ->
                        OfferCard(
                            offer = offer,
                            isIncoming = selectedTab == 0,
                            onAccept = { viewModel.respondToOffer(offer.id, OfferStatus.ACCEPTED) },
                            onReject = { viewModel.respondToOffer(offer.id, OfferStatus.REJECTED) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OfferCard(
    offer: Offer,
    isIncoming: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = offer.productName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                StatusChip(status = offer.status)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isIncoming) "Buyer: ${offer.buyerName}" else "Seller: ${offer.sellerName}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Offered Price", style = MaterialTheme.typography.labelMedium)
                    Text(text = "₹${offer.offeredPrice.toInt()} / ${offer.unit.shortName}", color = ForestGreenPrimary, fontWeight = FontWeight.Bold)
                }

                Column {
                    Text(text = "Quantity", style = MaterialTheme.typography.labelMedium)
                    Text(text = "${offer.requestedQuantity.toInt()} ${offer.unit.shortName}", fontWeight = FontWeight.Bold)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Total Value", style = MaterialTheme.typography.labelMedium)
                    Text(text = "₹${offer.totalAmount.toInt()}", color = HarvestAccent, fontWeight = FontWeight.Bold)
                }
            }

            if (offer.message.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "\"${offer.message}\"", style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
            }

            if (isIncoming && offer.status == OfferStatus.PENDING) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onReject,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reject", color = Color.Red)
                    }

                    FarmConnectPrimaryButton(
                        text = "Accept Offer",
                        onClick = onAccept,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChip(status: OfferStatus) {
    val (color, label) = when (status) {
        OfferStatus.PENDING -> HarvestAccent to "PENDING"
        OfferStatus.ACCEPTED -> ForestGreenPrimary to "ACCEPTED"
        OfferStatus.REJECTED -> Color.Red to "REJECTED"
        OfferStatus.COUNTERED -> Color(0xFF1967D2) to "COUNTERED"
        OfferStatus.CANCELLED -> Color.Gray to "CANCELLED"
        OfferStatus.EXPIRED -> Color.Gray to "EXPIRED"
    }
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text = label, color = color, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}
