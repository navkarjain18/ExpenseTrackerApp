package org.example.expenses.presentation.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import org.example.expenses.presentation.theme.NeonColors

@Composable
fun NeonBackground(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(NeonColors.Background)) {
        // Abstract Glow 1
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerOffset =
                androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height * 0.1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonColors.NeonPurple.copy(alpha = 0.2f), Color.Transparent),
                    center = centerOffset,
                    radius = size.width * 0.8f
                ),
                center = centerOffset,
                radius = size.width * 0.8f
            )
        }
        // Abstract Glow 2
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerOffset = androidx.compose.ui.geometry.Offset(0f, size.height * 0.9f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NeonColors.NeonCyan.copy(alpha = 0.15f), Color.Transparent),
                    center = centerOffset,
                    radius = size.width * 0.9f
                ),
                center = centerOffset,
                radius = size.width * 0.9f
            )
        }

        content()
    }
}

enum class ButtonState { Pressed, Idle }

fun Modifier.bounceClick() = composed {
    var buttonState by remember { mutableStateOf(ButtonState.Idle) }
    val scale by animateFloatAsState(if (buttonState == ButtonState.Pressed) 0.90f else 1f)

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
            indication = null,
            onClick = {  }
        )
        .pointerInput(buttonState) {
            awaitPointerEventScope {
                buttonState = if (buttonState == ButtonState.Pressed) {
                    waitForUpOrCancellation()
                    ButtonState.Idle
                } else {
                    awaitFirstDown(false)
                    ButtonState.Pressed
                }
            }
        }
}
