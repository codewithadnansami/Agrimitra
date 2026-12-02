package com.farmconnect.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.farmconnect.app.data.model.QualityGrade
import com.farmconnect.app.ui.theme.ForestGreenDark
import com.farmconnect.app.ui.theme.ForestGreenPrimary
import com.farmconnect.app.ui.theme.HarvestAccent
import com.farmconnect.app.ui.theme.HarvestAccentDark
import com.farmconnect.app.ui.theme.HarvestAccentLight

@Composable
fun QualityGradeChip(grade: QualityGrade, modifier: Modifier = Modifier) {
    val chipShape = RoundedCornerShape(8.dp)

    val (bgGradient, textColor, borderColor) = when (grade) {
        QualityGrade.PREMIUM -> Triple(
            Brush.verticalGradient(listOf(HarvestAccentLight, HarvestAccent, HarvestAccentDark)),
            Color.White,
            HarvestAccentDark
        )
        QualityGrade.GRADE_A -> Triple(
            Brush.verticalGradient(listOf(ForestGreenPrimary, ForestGreenDark)),
            Color.White,
            ForestGreenDark
        )
        QualityGrade.GRADE_B -> Triple(
            Brush.verticalGradient(listOf(Color(0xFF1E73E8), Color(0xFF1557B0))),
            Color.White,
            Color(0xFF104A9C)
        )
        QualityGrade.GRADE_C -> Triple(
            Brush.verticalGradient(listOf(Color(0xFF757575), Color(0xFF424242))),
            Color.White,
            Color(0xFF303030)
        )
    }

    Box(
        modifier = modifier
            .shadow(elevation = 2.dp, shape = chipShape)
            .clip(chipShape)
            .background(bgGradient)
            .border(BorderStroke(1.dp, borderColor.copy(alpha = 0.6f)), chipShape)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = grade.displayName,
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun GenericStatusChip(text: String, containerColor: Color, contentColor: Color, modifier: Modifier = Modifier) {
    val chipShape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .shadow(elevation = 1.5.dp, shape = chipShape)
            .clip(chipShape)
            .background(containerColor)
            .border(BorderStroke(1.dp, contentColor.copy(alpha = 0.4f)), chipShape)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold
        )
    }
}
