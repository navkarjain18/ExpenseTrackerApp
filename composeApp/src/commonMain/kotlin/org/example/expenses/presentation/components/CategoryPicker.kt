package org.example.expenses.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.expenses.presentation.theme.NeonColors

enum class DefaultCategory(val label: String, val icon: ImageVector) {
    FOOD("Food", Icons.Default.ShoppingCart), // Placeholder
    TRANSPORT("Transport", Icons.Default.Place),
    SHOPPING("Shopping", Icons.Default.ShoppingCart),
    HOME("Home", Icons.Default.Home),
    BILLS("Bills", Icons.Default.DateRange),
    HEALTH("Health", Icons.Default.Favorite),
    ENT("Entertainment", Icons.Default.Star),
    OTHER("Other", Icons.Default.Info)
}

@Composable
fun CategoryPicker(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            "Category", 
            color = NeonColors.TextSecondary, 
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 24.dp)
        ) {
            items(DefaultCategory.entries) { category ->
                CategoryChip(
                    label = category.label,
                    icon = category.icon,
                    isSelected = selectedCategory == category.label,
                    onClick = { onCategorySelected(category.label) }
                )
            }
        }
    }
}


@Composable
fun CategoryChip(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(if (isSelected) NeonColors.NeonCyan.copy(alpha = 0.2f) else NeonColors.SurfaceGlass)
                .border(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) NeonColors.NeonCyan else Color.White.copy(alpha = 0.1f),
                    shape = CircleShape
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) NeonColors.NeonCyan else NeonColors.TextSecondary,
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = label,
            color = if (isSelected) NeonColors.NeonCyan else NeonColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
