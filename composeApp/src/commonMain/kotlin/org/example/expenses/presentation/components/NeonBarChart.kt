package org.example.expenses.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.datetime.number
import org.example.expenses.domain.model.DailySpending
import org.example.expenses.presentation.theme.NeonColors

@Composable
fun NeonBarChart(
    data: List<DailySpending>,
    modifier: Modifier = Modifier,
    barColor: Color = NeonColors.NeonCyan,
    labelColor: Color = NeonColors.TextSecondary
) {
    if (data.isEmpty()) return

    val maxAmount = remember(data) { data.maxOfOrNull { it.amount } ?: 1.0 }
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val barSpacing = 8.dp.toPx()
        val totalSpacing = barSpacing * (data.size - 1)
        val availableWidth = width - totalSpacing
        val barWidth = (availableWidth / data.size).coerceAtLeast(10f)

        data.forEachIndexed { index, item ->
            val amount = item.amount
            // Calculate bar height relative to maxAmount
            // Leave space for text at bottom (e.g. 20dp)
            val textHeight = 20.dp.toPx()
            val chartHeight = height - textHeight
            
            val barHeight = ((amount / maxAmount) * chartHeight).toFloat()
            val xOffset = index * (barWidth + barSpacing)
            val yOffset = chartHeight - barHeight

            // Draw Bar
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(barColor, barColor.copy(alpha = 0.5f))
                ),
                topLeft = Offset(xOffset, yOffset),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(4.dp.toPx())
            )

            // Draw Label (Day number)
            val dayText = item.date.dayOfMonth.toString()
            val textLayoutResult = textMeasurer.measure(
                text = dayText,
                style = TextStyle(
                    color = labelColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            )
            
            // Center text below bar
            val textX = xOffset + (barWidth - textLayoutResult.size.width) / 2
            val textY = chartHeight + 4.dp.toPx()

            // Only draw text if bars are wide enough or skip some?
            // tailored for < 15 items usually, or simple skip logic
            if (data.size <= 15 || index % 2 == 0) {
                 drawText(
                    textLayoutResult = textLayoutResult,
                    topLeft = Offset(textX, textY)
                )
            }
        }
    }
}
