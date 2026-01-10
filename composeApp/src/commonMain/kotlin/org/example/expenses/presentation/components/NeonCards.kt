package org.example.expenses.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.example.expenses.domain.model.Transaction
import org.example.expenses.domain.model.TransactionType
import org.example.expenses.presentation.theme.NeonColors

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
