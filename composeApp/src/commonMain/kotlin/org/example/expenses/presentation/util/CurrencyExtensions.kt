package org.example.expenses.presentation.util

import kotlin.math.abs

/**
 * Formats a Double as a standardized currency string.
 * Uses a basic formatter logic suitable for KMP without external heavy dependencies.
 *
 * @param symbol The currency symbol to prepend (e.g., "$", "₹").
 * @return Formatted string like "$1,234.56"
 */
fun Double.formatCurrency(symbol: String): String {
    val amount = this
    val isNegative = amount < 0
    val absAmount = abs(amount)
    
    // Split integer and fraction
    val intPart = absAmount.toLong()
    val fractionPart = ((absAmount - intPart) * 100).toInt()
    
    // Add commas to integer part
    val intString = intPart.toString()
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
    
    val fractionString = if (fractionPart > 0) {
        ".${fractionPart.toString().padEnd(2, '0')}"
    } else {
        ""
    }
    
    val prefix = if (isNegative) "-" else ""
    return "$prefix$symbol$intString$fractionString"
}

/*
 * Validates if the string represents a valid positive currency amount.
 */
fun String.isValidAmount(): Boolean {
    val doubleVal = this.toDoubleOrNull()
    return doubleVal != null && doubleVal >= 0.0
}
