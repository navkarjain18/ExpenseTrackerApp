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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.expenses.domain.model.Transaction
import org.example.expenses.domain.model.TransactionType
import org.example.expenses.presentation.theme.NeonColors
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.updateTransition
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.composed
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import kotlinx.coroutines.delay


@Composable
fun NeonScreenHeader(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actionIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(56.dp)
    ) {
        if (onBackClick != null) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
        }

        Text(
            text = title,
            modifier = Modifier.align(Alignment.Center),
            style = MaterialTheme.typography.titleLarge,
            color = NeonColors.TextPrimary,
            fontWeight = FontWeight.Bold
        )

        if (actionIcon != null && onActionClick != null) {
            IconButton(
                onClick = onActionClick,
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                Icon(actionIcon, contentDescription = null, tint = NeonColors.NeonPink)
            }
        }
    }
}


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
fun NeonSuccessOverlay(
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        delay(1500)
        onDismiss()
    }

    // Full Screen Overlay via Popup
    Popup(
        alignment = Alignment.Center,
        properties = PopupProperties(focusable = true)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.8f)) // Deep Dim, scrim effect
                .clickable(enabled = false) {}, // Block touches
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

        // Glow effect (Matched Shape)
        Box(
             modifier = Modifier
                .size(230.dp) // Match shape better
                .graphicsLayer {
                    this.alpha = alpha.value * 0.5f // Softer glow
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .clip(RoundedCornerShape(32.dp)) // Match Card Shape!
                .background(NeonColors.NeonGreen)
                // We'll blur this if possible, or just let it be a sharp rim since distinct blur API is tricky across platforms without libs.
                // Reverting to simple expanded box with low alpha as "Glow"
        )

        // Solid Card (Themed Gradient)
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
                // Animated Check Circle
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
                        .background(NeonColors.NeonGreen), // Solid Green Circle
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                         // We can use a simple check icon for solid look, or draw one.
                         // Let's draw a white check for high contrast.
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

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f)
                ) {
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

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val formattedAmount = try {
                    val amount = transaction.amount.toDouble()
                    // Simple manual rounding for KMP if String.format isn't available
                    val rounded = (amount * 100).toLong() / 100.0
                    rounded.toString()
                } catch (e: Exception) {
                    transaction.amount.toString()
                }

                Text(
                    text = "${if (isExpense) "-" else "+"}$currencySymbol$formattedAmount",
                    color = color,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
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
                Text(
                    "Monthly Budget",
                    color = NeonColors.TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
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
                Text(
                    "Daily Average",
                    color = NeonColors.TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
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
