package com.farmconnect.app.ui.screens.orders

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
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.farmconnect.app.data.model.Order
import com.farmconnect.app.data.model.OrderStatus
import com.farmconnect.app.ui.components.EmptyStateView
import com.farmconnect.app.ui.components.FullScreenLoading
import com.farmconnect.app.ui.theme.ForestGreenPrimary
import com.farmconnect.app.ui.theme.HarvestAccent
import com.farmconnect.app.ui.viewmodel.OrderViewModel

@Composable
fun OrdersScreen(
    viewModel: OrderViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        FullScreenLoading()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "Confirmed Transactions & Orders",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = ForestGreenPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.orders.isEmpty()) {
            EmptyStateView(
                title = "No Orders Yet",
                description = "Confirmed deal agreements between buyers and sellers will be tracked here.",
                icon = Icons.Default.ShoppingCart
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(uiState.orders) { order ->
                    OrderCard(order = order)
                }
            }
        }
    }
}

@Composable
private fun OrderCard(order: Order) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = order.productName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OrderStatusChip(status = order.status)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(text = "Buyer: ${order.buyerName} | Seller: ${order.sellerName}", style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Agreed Rate", style = MaterialTheme.typography.labelMedium)
                    Text(text = "₹${order.agreedPricePerUnit.toInt()}/${order.unit.shortName}", color = ForestGreenPrimary, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text(text = "Quantity", style = MaterialTheme.typography.labelMedium)
                    Text(text = "${order.quantity.toInt()} ${order.unit.shortName}", fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Total Value", style = MaterialTheme.typography.labelMedium)
                    Text(text = "₹${order.totalAmount.toInt()}", color = HarvestAccent, fontWeight = FontWeight.Bold)
                }
            }

            if (order.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Note: ${order.notes}", style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
            }
        }
    }
}

@Composable
private fun OrderStatusChip(status: OrderStatus) {
    val (color, label) = when (status) {
        OrderStatus.CONFIRMED -> ForestGreenPrimary to "CONFIRMED"
        OrderStatus.PREPARING -> HarvestAccent to "PREPARING"
        OrderStatus.DISPATCHED -> Color(0xFF1967D2) to "DISPATCHED"
        OrderStatus.COMPLETED -> ForestGreenPrimary to "COMPLETED"
        else -> Color.Gray to status.name
    }
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(text = label, color = color, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}
