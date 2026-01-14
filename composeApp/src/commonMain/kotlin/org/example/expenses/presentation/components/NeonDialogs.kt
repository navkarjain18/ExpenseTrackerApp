package org.example.expenses.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import org.example.expenses.presentation.theme.NeonColors

@Composable
fun NeonDeleteDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    title: String = "Delete Transaction?",
    text: String = "Are you sure you want to delete this transaction?"
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, color = NeonColors.TextPrimary) },
        text = { Text(text, color = NeonColors.TextSecondary) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Delete", color = NeonColors.NeonPink)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = NeonColors.NeonCyan)
            }
        },
        containerColor = NeonColors.Surface,
        textContentColor = NeonColors.TextSecondary,
        titleContentColor = NeonColors.TextPrimary
    )
}

@Composable
fun NeonSuccessOverlay(
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        delay(1500)
        onDismiss()
    }


    Popup(
        alignment = Alignment.Center,
        properties = PopupProperties(focusable = true)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.8f))
                .clickable(enabled = false) {},
            contentAlignment = Alignment.Center
        ) {
            val scale = remember { Animatable(0.5f) }
            val alpha = remember { Animatable(0f) }

            LaunchedEffect(Unit) {
                scale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.6f,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }
            LaunchedEffect(Unit) {
                alpha.animateTo(1f, tween(300))
            }


            Box(
                 modifier = Modifier
                    .size(230.dp)
                    .graphicsLayer {
                        this.alpha = alpha.value * 0.5f
                        scaleX = scale.value
                        scaleY = scale.value
                    }
                    .clip(RoundedCornerShape(32.dp))
                    .background(NeonColors.NeonGreen)


            )


            Box(
                modifier = Modifier
                    .size(220.dp)
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                        this.alpha = alpha.value
                    }
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        brush = Brush.verticalGradient(
                             colors = listOf(
                                 NeonColors.Surface,
                                 NeonColors.Background
                             )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(NeonColors.NeonGreen.copy(alpha = 0.5f), NeonColors.NeonCyan.copy(alpha = 0.5f))
                        ),
                        shape = RoundedCornerShape(32.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {

                    val checkProgress = remember { Animatable(0f) }
                    LaunchedEffect(Unit) {
                        delay(100)
                        checkProgress.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                    }

                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .scale(checkProgress.value)
                            .clip(CircleShape)
                            .background(NeonColors.NeonGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(


                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Text(
                        "SAVED!",
                        color = NeonColors.NeonGreen,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                }
            }
        }
    }
}
