package org.example.expenses.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.expenses.presentation.theme.NeonColors

@Composable
fun NeonBottomBar(
    currentRoute: String?,
    onNavigateHome: () -> Unit,
    onNavigateAnalytics: () -> Unit,
    onNavigateWallet: () -> Unit,
    onNavigateSettings: () -> Unit,
    onNavigateAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp), // Increased height for the curve
        contentAlignment = Alignment.BottomCenter
    ) {
        // Custom Curved Background
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .align(Alignment.BottomCenter)
        ) {
            val path = Path().apply {
                // Dimensions
                val fabSize = 76.dp.toPx()
                val fabRadius = fabSize / 2
                val gap = 2.dp.toPx() // EXACT 2dp gap requested

                val holeRadius = fabRadius + gap
                val shoulderRadius = 12.dp.toPx() // Smooth transition radius

                val holeCenterY =
                    12.dp.toPx() // Corresponds to FAB center at offset -30dp (12dp from top)

                // Tangent Math: Find the horizontal distance for the shoulder circle center
                // We have a Triangle formed by: ShoulderCenter, HoleCenter, and (ShoulderCenter projected on Y)
                // Hypotenuse = holeRadius + shoulderRadius
                // Height diff = |shoulderCenterY - holeCenterY|. ShoulderCenterY is just shoulderRadius (since tangent to y=0)
                // Base = x distance

                val yDiff = shoulderRadius - holeCenterY
                val hypotenuse = holeRadius + shoulderRadius
                val xDist = kotlin.math.sqrt(hypotenuse * hypotenuse - yDiff * yDiff)

                val center = size.width / 2

                moveTo(0f, 0f)

                // 1. Line to start of Left Shoulder
                lineTo(center - xDist, 0f)

                val totalWidthHalved = holeRadius + shoulderRadius

                lineTo(center - totalWidthHalved, 0f)

                // Left Shoulder
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(
                        left = center - totalWidthHalved - shoulderRadius, // Wait, if we arrive at center-totalWidthHalved, that IS the top tangent point.
                        top = 0f,
                        right = center - totalWidthHalved + shoulderRadius,
                        bottom = shoulderRadius * 2
                    ),
                    startAngleDegrees = 270f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )

                // Hole Arc (Concave)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(
                        left = center - holeRadius,
                        top = holeCenterY - holeRadius,
                        right = center + holeRadius,
                        bottom = holeCenterY + holeRadius
                    ),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = -180f, // Counter-clockwise for the "Cup"
                    forceMoveTo = false
                )

                // Right Shoulder (Convex)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(
                        left = center + totalWidthHalved - shoulderRadius,
                        top = 0f,
                        right = center + totalWidthHalved + shoulderRadius,
                        bottom = shoulderRadius * 2
                    ),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )

                lineTo(size.width, 0f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }

            // Draw Glass Background...
            drawPath(
                path = path,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F172A).copy(alpha = 0.98f), // Deep Midnight
                        Color(0xFF020617).copy(alpha = 0.98f)  // Almost Black
                    )
                )
            )

            // Draw Gradient Border...
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        NeonColors.NeonCyan.copy(alpha = 0.3f),
                        NeonColors.NeonPurple.copy(alpha = 0.3f)
                    )
                ),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // Icons Row...
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Group

            // Home
            val homeSelected = currentRoute?.contains("Home") == true
            val homeTint by animateColorAsState(if (homeSelected) NeonColors.NeonCyan else NeonColors.TextSecondary)
            val homeScale by animateFloatAsState(if (homeSelected) 1.2f else 1f)
            
            IconButton(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) // Light impact
                onNavigateHome()
            }) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Home",
                    tint = homeTint,
                    modifier = Modifier.graphicsLayer { scaleX = homeScale; scaleY = homeScale }
                )
            }


            // Wallet
            val walletSelected = currentRoute?.contains("TransactionList") == true
            val walletTint by animateColorAsState(if (walletSelected) NeonColors.NeonCyan else NeonColors.TextSecondary)
            val walletScale by animateFloatAsState(if (walletSelected) 1.2f else 1f)

            IconButton(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onNavigateWallet()
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = "Wallet",
                    tint = walletTint,
                    modifier = Modifier.graphicsLayer { scaleX = walletScale; scaleY = walletScale }
                )
            }


            Spacer(modifier = Modifier.width(80.dp))

            // Right Group
            // Analytics
            val analyticsSelected = currentRoute?.contains("Analytics") == true
            val analyticsTint by animateColorAsState(if (analyticsSelected) NeonColors.NeonCyan else NeonColors.TextSecondary)
            val analyticsScale by animateFloatAsState(if (analyticsSelected) 1.2f else 1f)

            IconButton(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onNavigateAnalytics()
            }) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Analytics",
                    tint = analyticsTint,
                    modifier = Modifier.graphicsLayer { scaleX = analyticsScale; scaleY = analyticsScale }
                )
            }

            // Settings
            val settingsSelected = currentRoute?.contains("Settings") == true
            val settingsTint by animateColorAsState(if (settingsSelected) NeonColors.NeonCyan else NeonColors.TextSecondary)
            val settingsScale by animateFloatAsState(if (settingsSelected) 1.2f else 1f)

            IconButton(onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onNavigateSettings()
            }) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = settingsTint,
                    modifier = Modifier.graphicsLayer { scaleX = settingsScale; scaleY = settingsScale }
                )
            }

        }

        // Central Glowing FAB - Clean & Borderless
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-30).dp)
                .size(76.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(NeonColors.NeonCyan, NeonColors.NeonPurple)
                    )
                )
                .bounceClick()
                .clickable(onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress) // Medium/Heavier impact
                    onNavigateAdd()
                }),
            contentAlignment = Alignment.Center
        ) {
            // No Borders, just clean gradient + subtle inner light
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.25f), Color.Transparent),
                            center = androidx.compose.ui.geometry.Offset.Unspecified,
                            radius = 100f
                        )
                    )
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "New",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 12.sp
                )
                Text(
                    "Expense",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 12.sp
                )
            }
        }
    }
}
