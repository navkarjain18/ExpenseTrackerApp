package org.example.expenses.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.expenses.presentation.theme.NeonColors

@Composable
fun NeonCircularChart(
    progress: Float, // 0.0 to 1.0
    modifier: Modifier = Modifier,
    chartSize: Dp = 180.dp,
    centerText: String = "",
    subText: String = ""
) {
    val animatedProgress = remember { Animatable(0f) }
    LaunchedEffect(progress) {
        animatedProgress.animateTo(
            targetValue = progress,
            animationSpec = tween(durationMillis = 1000, easing = androidx.compose.animation.core.FastOutSlowInEasing)
        )
    }

    Box(
        modifier = modifier.size(chartSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 24.dp.toPx()
            val canvasSize = size // This is now DrawScope.size
            val diameter = minOf(canvasSize.width, canvasSize.height) - strokeWidth
            val rect = androidx.compose.ui.geometry.Rect(
                offset = androidx.compose.ui.geometry.Offset(
                    (canvasSize.width - diameter) / 2f,
                    (canvasSize.height - diameter) / 2f
                ),
                size = androidx.compose.ui.geometry.Size(diameter, diameter)
            )

            // Background Ring
            drawArc(
                color = NeonColors.SurfaceGlass,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = rect.topLeft,
                size = rect.size,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Progress Arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(NeonColors.NeonCyan, NeonColors.NeonPurple, NeonColors.NeonCyan)
                ),
                startAngle = -90f,
                sweepAngle = 360 * animatedProgress.value,
                useCenter = false,
                topLeft = rect.topLeft,
                size = rect.size,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerText,
                color = NeonColors.TextPrimary,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold
            )
            if (subText.isNotEmpty()) {
                Text(
                    text = subText,
                    color = NeonColors.TextSecondary,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun AnimatedCounter(
    targetValue: Double,
    currencySymbol: String = "$",
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.headlineLarge,
    color: Color = NeonColors.TextPrimary,
    fontWeight: FontWeight = FontWeight.Bold
) {
    val animatedValue = remember { Animatable(0f) }

    LaunchedEffect(targetValue) {
        animatedValue.animateTo(
            targetValue = targetValue.toFloat(),
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    Text(
        text = currencySymbol + animatedValue.value.toInt().toString(), // Simple int formatting for now
        color = color,
        style = style,
        fontWeight = fontWeight,
        modifier = modifier
    )
}
