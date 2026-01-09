package org.example.expenses.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import org.example.expenses.presentation.theme.NeonColors

@Composable
fun NeonCircuitBackground(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(NeonColors.Background)) {
        // Circuit Patterns (Canvas)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 1.5f
            val circuitColor = NeonColors.NeonCyan.copy(alpha = 0.08f)
            val glowColor = NeonColors.NeonPurple.copy(alpha = 0.05f)
            
            val path = Path()

            // Draw some "circuit lines"
            val width = size.width
            val height = size.height

            // Line 1: Top Left to Center
            drawLine(
                color = circuitColor,
                start = Offset(width * 0.1f, 0f),
                end = Offset(width * 0.1f, height * 0.2f),
                strokeWidth = strokeWidth
            )
            drawLine(
                color = circuitColor,
                start = Offset(width * 0.1f, height * 0.2f),
                end = Offset(width * 0.3f, height * 0.3f),
                strokeWidth = strokeWidth
            )
            drawCircle(
                color = circuitColor,
                radius = 4f,
                center = Offset(width * 0.3f, height * 0.3f)
            )

            // Line 2: Bottom Right Pattern
            drawLine(
                color = circuitColor,
                start = Offset(width * 0.8f, height),
                end = Offset(width * 0.8f, height * 0.8f),
                strokeWidth = strokeWidth
            )
             drawLine(
                color = circuitColor,
                start = Offset(width * 0.8f, height * 0.8f),
                end = Offset(width * 0.6f, height * 0.7f),
                strokeWidth = strokeWidth
            )
             drawCircle(
                color = circuitColor,
                radius = 4f,
                center = Offset(width * 0.6f, height * 0.7f)
            )
            
            // Abstract Large Glows (Radial)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonColors.NeonPurple.copy(alpha = 0.15f), Color.Transparent),
                    center = Offset(width * 0.8f, height * 0.15f),
                    radius = width * 0.6f
                ),
                radius = width * 0.6f,
                center = Offset(width * 0.8f, height * 0.15f)
            )
             drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonColors.NeonCyan.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(width * 0.1f, height * 0.85f),
                    radius = width * 0.5f
                ),
                radius = width * 0.5f,
                center = Offset(width * 0.1f, height * 0.85f)
            )
        }
        
        content()
    }
}
