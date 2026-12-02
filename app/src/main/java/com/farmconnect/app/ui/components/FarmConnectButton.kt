package com.farmconnect.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.farmconnect.app.ui.theme.ForestGreenDark
import com.farmconnect.app.ui.theme.ForestGreenLight
import com.farmconnect.app.ui.theme.ForestGreenPrimary
import com.farmconnect.app.ui.theme.HarvestAccent
import com.farmconnect.app.ui.theme.HarvestAccentDark
import com.farmconnect.app.ui.theme.HarvestAccentLight

@Composable
fun FarmConnectPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    containerColor: Color = ForestGreenPrimary
) {
    val buttonShape = RoundedCornerShape(14.dp)
    val isDefaultGreen = containerColor == ForestGreenPrimary
    val isHarvestOrange = containerColor == HarvestAccent

    val gradientBrush = when {
        isDefaultGreen -> Brush.verticalGradient(
            colors = listOf(ForestGreenLight, ForestGreenPrimary, ForestGreenDark)
        )
        isHarvestOrange -> Brush.verticalGradient(
            colors = listOf(HarvestAccentLight, HarvestAccent, HarvestAccentDark)
        )
        else -> Brush.verticalGradient(
            colors = listOf(containerColor.copy(alpha = 0.9f), containerColor)
        )
    }

    val topHighlightBorder = when {
        isDefaultGreen -> BorderStroke(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), ForestGreenDark)))
        isHarvestOrange -> BorderStroke(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), HarvestAccentDark)))
        else -> BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(elevation = if (enabled) 4.dp else 0.dp, shape = buttonShape)
            .clip(buttonShape)
            .border(topHighlightBorder, buttonShape)
            .background(gradientBrush)
            .clickable(enabled = enabled && !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Color.White,
                strokeWidth = 2.5.dp
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
fun FarmConnectSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    FarmConnectPrimaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        isLoading = isLoading,
        containerColor = HarvestAccent
    )
}

@Composable
fun FarmConnectOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val buttonShape = RoundedCornerShape(14.dp)
    val paperGradient = Brush.verticalGradient(
        colors = listOf(Color.White, Color(0xFFEFF3EE))
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(elevation = 2.dp, shape = buttonShape)
            .clip(buttonShape)
            .border(BorderStroke(1.5.dp, ForestGreenPrimary), buttonShape)
            .background(paperGradient)
            .clickable(enabled = enabled && !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = ForestGreenPrimary,
                strokeWidth = 2.5.dp
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ForestGreenPrimary
            )
        }
    }
}
