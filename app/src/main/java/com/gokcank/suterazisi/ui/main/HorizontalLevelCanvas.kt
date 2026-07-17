package com.gokcank.suterazisi.ui.main

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun HorizontalLevelCanvas(
    angle: Float,
    isLevel: Boolean,
    modifier: Modifier = Modifier
) {
    val accentColor = if (isLevel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    val outlineColor = MaterialTheme.colorScheme.outline
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant

    Canvas(modifier = modifier.fillMaxSize().padding(32.dp)) {
        val width = size.width
        val height = 80.dp.toPx()
        val centerY = size.height / 2f
        val tubeRect = Size(width, height)
        val tubeTopLeft = Offset(0f, centerY - height / 2f)

        // Draw tube background
        drawRoundRect(
            color = surfaceColor,
            topLeft = tubeTopLeft,
            size = tubeRect,
            cornerRadius = CornerRadius(height / 2f, height / 2f)
        )

        // Draw outline
        drawRoundRect(
            color = outlineColor,
            topLeft = tubeTopLeft,
            size = tubeRect,
            cornerRadius = CornerRadius(height / 2f, height / 2f),
            style = Stroke(width = 2.dp.toPx())
        )

        // Draw target lines
        val targetWidth = 60.dp.toPx()
        val center = Offset(width / 2f, centerY)
        
        drawLine(
            color = outlineColor,
            start = Offset(center.x - targetWidth / 2f, tubeTopLeft.y),
            end = Offset(center.x - targetWidth / 2f, tubeTopLeft.y + height),
            strokeWidth = 2.dp.toPx()
        )
        drawLine(
            color = outlineColor,
            start = Offset(center.x + targetWidth / 2f, tubeTopLeft.y),
            end = Offset(center.x + targetWidth / 2f, tubeTopLeft.y + height),
            strokeWidth = 2.dp.toPx()
        )

        // Draw bubble
        val maxOffset = (width / 2f) - (height / 2f)
        val offsetFactor = (angle / 45f).coerceIn(-1f, 1f)
        val bubbleX = center.x + (offsetFactor * maxOffset)
        
        drawCircle(
            color = accentColor,
            radius = (height / 2f) - 8.dp.toPx(),
            center = Offset(bubbleX, centerY)
        )
    }
}
