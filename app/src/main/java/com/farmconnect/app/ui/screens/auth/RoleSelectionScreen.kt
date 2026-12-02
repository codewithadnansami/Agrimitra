package com.farmconnect.app.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.farmconnect.app.data.model.UserRole
import com.farmconnect.app.ui.components.FarmConnectPrimaryButton
import com.farmconnect.app.ui.theme.ForestGreenPrimary
import com.farmconnect.app.ui.theme.HarvestAccent

@Composable
fun RoleSelectionScreen(
    onRoleSelected: (UserRole) -> Unit,
    onNavigateLogin: () -> Unit
) {
    var selectedRole by remember { mutableStateOf(UserRole.FARMER) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Choose Your Role",
                style = MaterialTheme.typography.displayLarge,
                color = ForestGreenPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Select how you want to interact on FarmConnect",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(32.dp))

            RoleCard(
                role = UserRole.FARMER,
                title = "Farmer",
                description = "Publish crop listings, decide your prices, specify quality & quantity, and receive direct buyer enquiries.",
                icon = Icons.Default.Grass,
                isSelected = selectedRole == UserRole.FARMER,
                onClick = { selectedRole = UserRole.FARMER }
            )

            Spacer(modifier = Modifier.height(12.dp))

            RoleCard(
                role = UserRole.BUYER,
                title = "Buyer / Retailer",
                description = "Browse agricultural produce, compare listings, send price offers, negotiate, and confirm deals.",
                icon = Icons.Default.ShoppingCart,
                isSelected = selectedRole == UserRole.BUYER,
                onClick = { selectedRole = UserRole.BUYER }
            )

            Spacer(modifier = Modifier.height(12.dp))

            RoleCard(
                role = UserRole.BROKER,
                title = "Agricultural Broker",
                description = "Manage farmer listings, connect sellers & buyers, negotiate transparently, and earn service commissions.",
                icon = Icons.Default.Business,
                isSelected = selectedRole == UserRole.BROKER,
                onClick = { selectedRole = UserRole.BROKER }
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            FarmConnectPrimaryButton(
                text = "Continue as ${selectedRole.displayName}",
                onClick = { onRoleSelected(selectedRole) }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RoleCard(
    role: UserRole,
    title: String,
    description: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) ForestGreenPrimary else Color(0xFFE0E5E1),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) ForestGreenPrimary.copy(alpha = 0.06f) else Color.White
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (isSelected) ForestGreenPrimary else Color(0xFFF0F4F1),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) Color.White else ForestGreenPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) ForestGreenPrimary else MaterialTheme.colorScheme.onSurface
                    )
                    if (isSelected) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SELECTED",
                            color = HarvestAccent,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
