package org.example.expenses.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.foundation.layout.offset

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.expenses.domain.model.Transaction
import org.example.expenses.domain.model.TransactionType
import androidx.compose.ui.graphics.Path
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Edit
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton

import org.example.expenses.presentation.theme.NeonColors


/**
 * A themed Delete Confirmation Dialog.
 *
 * @param onConfirm Action to execute on deletion.
 * @param onDismiss Action to execute on cancel.
 * @param title Dialog Title.
 * @param text Dialog Body text.
 */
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
fun NeonBackground(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(NeonColors.Background)) {
        // Abstract Glow 1
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerOffset = androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height * 0.1f)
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

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    containerColor: Color = NeonColors.SurfaceGlass,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        NeonColors.NeonCyan.copy(alpha = 0.3f),
                        NeonColors.NeonPurple.copy(alpha = 0.1f)
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .padding(20.dp)
    ) {
        content()
    }
}

@Composable
fun NeonCircularChart(
    progress: Float, // 0.0 to 1.0
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    centerText: String = "",
    subText: String = ""
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 24.dp.toPx()
            
            // Background Ring
            drawArc(
                color = NeonColors.SurfaceGlass,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            
            // Progress Arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(NeonColors.NeonCyan, NeonColors.NeonPurple, NeonColors.NeonCyan)
                ),
                startAngle = -90f,
                sweepAngle = 360 * progress,
                useCenter = false,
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
fun NeonTransactionItem(
    transaction: Transaction,
    currencySymbol: String = "$", // Default fallback
    onEditClick: () -> Unit = {},
    backgroundColor: Color = NeonColors.SurfaceGlass,
    modifier: Modifier = Modifier
) {
    val isExpense = transaction.type == TransactionType.EXPENSE
    val color = if (isExpense) NeonColors.NeonPink else NeonColors.NeonGreen
    
    // Resolve Category Icon
    val categoryIcon = DefaultCategory.entries.find { it.label == transaction.categoryName }?.icon 
        ?: if (isExpense) Icons.Default.Info else Icons.Default.Add // Fallback

    GlassCard(modifier = modifier, cornerRadius = 16.dp, containerColor = backgroundColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically, 
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f) // Take available space
            ) {
                // Glow Icon Box
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.1f))
                        .border(1.dp, color.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon,
                        contentDescription = null,
                        tint = color,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        transaction.categoryName, 
                        color = NeonColors.TextPrimary, 
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Text(
                        transaction.date.toString().take(10), 
                        color = NeonColors.TextSecondary, 
                        style = MaterialTheme.typography.labelMedium
                    )
                    if (!transaction.note.isNullOrBlank()) {
                         Text(
                            transaction.note, 
                            color = NeonColors.TextSecondary.copy(alpha = 0.7f), 
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.width(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${if (isExpense) "-" else "+"}$currencySymbol${transaction.amount}",
                    color = color,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )
                
                // Edit Icon Button
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = NeonColors.TextSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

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
                
                val holeCenterY = 12.dp.toPx() // Corresponds to FAB center at offset -30dp (12dp from top)
                
                // Tangent Math: Find the horizontal distance for the shoulder circle center
                // We have a Triangle formed by: ShoulderCenter, HoleCenter, and (ShoulderCenter projected on Y)
                // Hypotenuse = holeRadius + shoulderRadius
                // Height diff = |shoulderCenterY - holeCenterY|. ShoulderCenterY is just shoulderRadius (since tangent to y=0)
                // Base = x distance
                
                val yDiff = shoulderRadius - holeCenterY
                // xDist^2 + yDiff^2 = (R_hole + R_shoulder)^2
                val hypotenuse = holeRadius + shoulderRadius
                val xDist = kotlin.math.sqrt(hypotenuse * hypotenuse - yDiff * yDiff)
                
                val center = size.width / 2
                
                moveTo(0f, 0f)
                
                // 1. Line to start of Left Shoulder
                lineTo(center - xDist, 0f)
                
                // 2. Left Shoulder Arc (Convex)
                // Goes from (center - xDist, 0) to Tangent Point
                // We use arcTo. Rect bounding the shoulder circle:
                // Left: center - xDist - shoulderRadius
                // Top: 0
                // Right: center - xDist + shoulderRadius
                // Bottom: 2 * shoulderRadius
                // Start Angle: 270 (Top)
                // Sweep Angle: We need to calculate theta.
                // Theta = asin(yDiff / hypotenuse)? No.
                // Angle of the normal line connecting centers.
                val angleRad = kotlin.math.asin(yDiff / hypotenuse)
                val angleDeg = Math.toDegrees(angleRad.toDouble()).toFloat()
                
                // For the left shoulder, we sweep from 270 downwards. 
                // The contact point is roughly at angle (90 + theta) on the shoulder circle? No.
                // Let's use simpler relative curves if arc calculation is risky, but user wants Perfect.
                // Let's rely on cubicTo approximations for arcs if arcTo is too complex given Rect bounds.
                // Actually, let's use the exact points and cubicTo for control.
                // Control point for 90 deg corner is 0.55228 * R.
                
                // Let's revert to the "standard" arc path logic which is robust:
                // Start of shoulder: x = center - xDist
                // End of shoulder / Start of Hole:
                // The tangent point X = center - xDist + (R_s * sin(theta))? 
                
                // SIMPLIFICATION:
                // Use a dedicated helper or just precise cubicTo matching the circles.
                // Circle at (center, 12). Radius 40.
                // Shoulder at (center-xDist, 12). NO, Shoulder center Y is R_s = 12.
                // So Shoulder Center is (center - xDist, 12).
                // Wait, if Y_shoulder == Y_hole, then yDiff is 0.
                // Then Hypotenuse = R_hole + R_shoulder. xDist = R_hole + R_shoulder.
                // This implies the tangent point is exactly on the equator.
                // This makes the math trivial!
                
                // IF we set shoulderRadius = 12.dp AND holeCenterY = 12.dp
                // Then the shoulder circle and hole circle are horizontally aligned.
                // The transition is an "S" curve with an inflection point exactly at the midpoint?
                // No, convex to concave.
                // If centers are at same Y, they touch at the midpoint of that Y line?
                // No, they are tangent externally.
                // Shoulder Circle Center: (Cx - (Rh+Rs), Rs).
                // Hole Circle Center:     (Cx, Rh_offset).
                // If Rs == Rh_offset (12.dp), then yes, Centers are aligned horizontally.
                // Then the circles touch at (Cx - Rh, 12).
                // And the shoulder starts at (Cx - Rh - Rs, 12 - Rs = 0). i.e. Top Edge.
                
                // So:
                // Start X = Center - (40 + 12) = Center - 52.dp.
                // At this point, y=0.
                // Drawn Arc: Left Shoulder. Center (Start X, 12). Radius 12. Start 270, Sweep 90.
                // Ends at (Start X + 12, 12) = (Center - 40, 12).
                // This is exactly the left edge of the hole circle.
                // Perfect Tangency!
                
                val totalWidthHalved = holeRadius + shoulderRadius
                
                lineTo(center - totalWidthHalved, 0f)
                
                // Left Shoulder: Arc from 270 to 360 (0) -> Actually 270 to 0 is 90 degrees clockwise.
                // Center of arc: (center - totalWidthHalved, shoulderRadius) -> Actually x is wrong.
                // If shoulder center is at Y=12. Top of shoulder is at Y=0.
                // Left edge of shoulder is at X_center - 12.
                // We want to arrive at X_center (tangent to top) and leave at X_right (tangent to hole).
                // Wait, if Shoulder Center Y = 12, and Radius = 12, it touches top at (ShoulderCenter X, 0).
                // So we lineTo(ShoulderCenter X, 0).
                // Then Arc (Center=ShoulderCenter X, Sweep=90).
                // Ends at (ShoulderCenter X + 12, 12).
                // Which is (Center - (40+12) + 12, 12) = (Center - 40, 12).
                // Which is EXACTLY the "West" pole of the Hole Circle (Center, 12, Radius 40).
                // So the hole arc starts at 180 degrees.
                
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Group
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                // Home with Dot Indicator
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = onNavigateHome) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home",
                            tint = if (currentRoute?.contains("Home") == true) NeonColors.NeonCyan else NeonColors.TextSecondary
                        )
                    }
                    if (currentRoute?.contains("Home") == true) {
                        // Dot removed per user feedback
                    }
                }

                // Wallet
                IconButton(onClick = onNavigateWallet) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.List, 
                        contentDescription = "Wallet",
                        tint = if (currentRoute?.contains("TransactionList") == true) NeonColors.NeonCyan else NeonColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.width(90.dp))

            // Right Group
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                // Analytics
                IconButton(onClick = onNavigateAnalytics) {
                    Icon(
                        imageVector = Icons.Default.Info, 
                        contentDescription = "Analytics",
                        tint = if (currentRoute?.contains("Analytics") == true) NeonColors.NeonCyan else NeonColors.TextSecondary
                    )
                }

                // Settings
                IconButton(onClick = onNavigateSettings) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = if (currentRoute?.contains("Settings") == true) NeonColors.NeonCyan else NeonColors.TextSecondary
                    )
                }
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
                .clickable(onClick = onNavigateAdd),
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

@Composable
fun BudgetCard(
    budgetAmount: Double,
    spentAmount: Double,
    currencySymbol: String = "$",
    modifier: Modifier = Modifier
) {
    val progress = (spentAmount / budgetAmount).coerceIn(0.0, 1.0).toFloat()
    val remaining = (budgetAmount - spentAmount).coerceAtLeast(0.0)

    GlassCard(modifier = modifier, cornerRadius = 24.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
           Row(
               modifier = Modifier.fillMaxWidth(),
               horizontalArrangement = Arrangement.SpaceBetween,
               verticalAlignment = Alignment.CenterVertically
           ) {
               Text("Monthly Budget", color = NeonColors.TextSecondary, style = MaterialTheme.typography.bodyMedium)
               Icon(
                   imageVector = Icons.Default.Warning, // Delete/Edit
                   contentDescription = "Edit",
                   tint = NeonColors.TextSecondary,
                   modifier = Modifier.size(16.dp)
               )
           }
           
           Text(
               text = "$currencySymbol${remaining.toInt()} left",
               color = NeonColors.TextPrimary,
               style = MaterialTheme.typography.headlineMedium,
               fontWeight = FontWeight.Bold
           )
           
           // Progress Bar
           Box(
               modifier = Modifier
                   .fillMaxWidth()
                   .height(8.dp)
                   .clip(RoundedCornerShape(4.dp))
                   .background(Color.DarkGray.copy(alpha = 0.5f))
           ) {
               Box(
                   modifier = Modifier
                       .fillMaxWidth(progress)
                       .fillMaxSize()
                       .background(
                           brush = Brush.horizontalGradient(
                               colors = listOf(NeonColors.NeonCyan, NeonColors.NeonBlue)
                           )
                       )
               )
           }
           
           Text(
               text = "Progress: $currencySymbol${spentAmount.toInt()} of $currencySymbol${budgetAmount.toInt()}",
               color = NeonColors.TextSecondary,
               style = MaterialTheme.typography.labelSmall
           )
        }
    }
}

@Composable
fun DailyAverageCard(
    dailyAverage: Double,
    currencySymbol: String = "$",
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, cornerRadius = 24.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
               modifier = Modifier.fillMaxWidth(),
               horizontalArrangement = Arrangement.SpaceBetween,
               verticalAlignment = Alignment.CenterVertically
           ) {
               Text("Daily Average", color = NeonColors.TextSecondary, style = MaterialTheme.typography.bodyMedium)
               Icon(
                   imageVector = Icons.Default.Info, 
                   contentDescription = "Daily Average",
                   tint = NeonColors.NeonBlue,
                   modifier = Modifier.size(20.dp)
               )
           }
           
            Text(
               text = "$currencySymbol${dailyAverage.toInt()}",
               color = NeonColors.TextPrimary,
               style = MaterialTheme.typography.headlineMedium,
               fontWeight = FontWeight.Bold
           )

             // Visual Line
           Box(
               modifier = Modifier
                   .fillMaxWidth()
                   .height(4.dp)
                   .clip(RoundedCornerShape(2.dp))
                   .background(
                       brush = Brush.horizontalGradient(
                           colors = listOf(NeonColors.NeonBlue, NeonColors.NeonCyan)
                       )
                   )
           )
           
           Text(
               text = "Spent per day (approx)",
               color = NeonColors.TextSecondary,
               style = MaterialTheme.typography.labelSmall
           )
        }
    }
}
