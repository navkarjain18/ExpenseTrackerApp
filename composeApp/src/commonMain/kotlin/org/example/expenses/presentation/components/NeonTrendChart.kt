package org.example.expenses.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.example.expenses.presentation.theme.NeonColors

@Composable
fun NeonTrendChart(
    data: List<Double>,
    modifier: Modifier = Modifier,
    lineColor: Color = NeonColors.NeonCyan,
    fillColor: Color = NeonColors.NeonCyan.copy(alpha = 0.2f),
    strokeWidth: Dp = 3.dp
) {
    if (data.isEmpty()) return

    val maxDataValue = remember(data) { data.maxOrNull() ?: 0.0 }
    val minDataValue = remember(data) { data.minOrNull() ?: 0.0 }
    
    // Normalize data to 0..1 range (inverted for Y axis, 1 = top)
    // Actually canvas Y=0 is top. So max value should act as Y=0 or with padding.

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val verticalPadding = 20f

        val path = Path()
        
        // Calculate X step
        val stepX = if (data.size > 1) width / (data.size - 1) else width
        
        // Range for normalization
        val range = (maxDataValue - minDataValue).coerceAtLeast(1.0) // Avoid divide by zero
        
        data.forEachIndexed { index, value ->
            val x = index * stepX
            val normalizedValue = (value - minDataValue) / range
            val y = height - verticalPadding - (normalizedValue * (height - 2 * verticalPadding)).toFloat()
            
            if (index == 0) {
                path.moveTo(x, y)
            } else {
                // Smooth curve (Cubic Bezier)
                val prevX = (index - 1) * stepX
                val prevValue = data[index - 1]
                val prevNormalized = (prevValue - minDataValue) / range
                val prevY = height - verticalPadding - (prevNormalized * (height - 2 * verticalPadding)).toFloat()
                
                val controlX1 = prevX + (x - prevX) / 2
                val controlY1 = prevY
                val controlX2 = prevX + (x - prevX) / 2
                val controlY2 = y
                
                path.cubicTo(controlX1, controlY1, controlX2, controlY2, x, y)
            }
        }
        
        // Draw Fill Path
        val fillPath = Path()
        fillPath.addPath(path)
        fillPath.lineTo(width, height)
        fillPath.lineTo(0f, height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(fillColor, Color.Transparent),
                startY = 0f,
                endY = height
            )
        )

        // Draw Line Path
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(
                width = strokeWidth.toPx(),
                cap = StrokeCap.Round
            )
        )
    }
}
