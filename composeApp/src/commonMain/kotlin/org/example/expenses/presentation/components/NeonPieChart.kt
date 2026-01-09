package org.example.expenses.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.expenses.domain.repository.CategorySpending
import org.example.expenses.presentation.theme.NeonColors
import org.example.expenses.presentation.util.formatCurrency

@Composable
fun NeonPieChart(
    data: List<CategorySpending>,
    total: Double,
    currency: String,
    modifier: Modifier = Modifier,
    chartSize: Dp = 160.dp,
    strokeWidth: Dp = 20.dp
) {
    if (total == 0.0) return

    // Predefined Neon Palette
    val colors = listOf(
        NeonColors.NeonCyan,
        NeonColors.NeonPurple,
        NeonColors.NeonPink,
        NeonColors.NeonBlue,
        Color(0xFF00FF9D), // Neon Green
        Color(0xFFFFD700), // Neon Gold
        Color(0xFFFF4500)  // Neon Orange
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // The Chart
        Box(
            modifier = Modifier.size(chartSize),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                var startAngle = -90f
                
                data.forEachIndexed { index, item ->
                    val sweepAngle = (item.total / total).toFloat() * 360f
                    val color = colors[index % colors.size]
                    
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Butt)
                    )
                    
                    startAngle += sweepAngle
                }
            }
            // Center Text
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Total",
                    color = NeonColors.TextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = total.formatCurrency(currency),
                    color = NeonColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(24.dp))

        // Legend
        Column(modifier = Modifier.weight(1f)) {
            data.forEachIndexed { index, item ->
                val color = colors[index % colors.size]
                val percent = ((item.total / total) * 100).toInt()
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth()
                ) {
                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = item.categoryName,
                            color = NeonColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "$percent% (${item.total.formatCurrency(currency)})",
                            color = NeonColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
