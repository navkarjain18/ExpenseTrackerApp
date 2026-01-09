package org.example.expenses.presentation.theme

import androidx.compose.ui.graphics.Color

object NeonColors {
    val Background = Color(0xFF0A0E17) // Deep Dark Blue/Black
    val Surface = Color(0xFF1F2633) // Slightly lighter for cards (fallback)
    val SurfaceGlass = Color(0x332D3748) // Translucent for Glassmorphism
    
    // Neon Accents
    val NeonCyan = Color(0xFF00FFF5)
    val NeonPurple = Color(0xFFBD00FF)
    val NeonBlue = Color(0xFF00C2FF)
    val NeonGreen = Color(0xFF00FF94)
    val NeonPink = Color(0xFFFF00C7)
    
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB0B7C3)
    
    val GradientPrimary = listOf(NeonCyan, NeonPurple)
    val GradientSecondary = listOf(NeonBlue, NeonGreen)
}
