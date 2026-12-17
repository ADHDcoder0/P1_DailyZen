package com.example.dailyzen.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object DailyZenRadii {
    val heatmapCell = 4.dp
    val control = 12.dp
    val segmentContainer = 16.dp
    val card = 20.dp
    val featureCard = 24.dp
    val sheetTop = 28.dp
    val pill = 60.dp
}

val DailyZenShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(DailyZenRadii.control),
    medium = RoundedCornerShape(DailyZenRadii.segmentContainer),
    large = RoundedCornerShape(DailyZenRadii.card),
    extraLarge = RoundedCornerShape(DailyZenRadii.sheetTop),
)
