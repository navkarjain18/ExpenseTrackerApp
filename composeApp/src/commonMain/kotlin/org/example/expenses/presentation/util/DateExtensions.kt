package org.example.expenses.presentation.util

import kotlinx.datetime.*

/**
 * Returns a readable string representation of the Instant.
 * Defaults to current system timezone.
 * Format: YYYY-MM-DD (ISO-8601 simple)
 */
fun Instant.toReadableDate(timeZone: TimeZone = TimeZone.currentSystemDefault()): String {
    return this.toLocalDateTime(timeZone).date.toString()
}

/**
 * Returns the start of the day for the given Instant in the system timezone.
 */
fun Instant.startOfDay(timeZone: TimeZone = TimeZone.currentSystemDefault()): Instant {
    val localDate = this.toLocalDateTime(timeZone).date
    return localDate.atStartOfDayIn(timeZone)
}

/**
 * Returns true if the Instant is today.
 */
fun Instant.isToday(timeZone: TimeZone = TimeZone.currentSystemDefault()): Boolean {
    val today = Clock.System.todayIn(timeZone)
    return this.toLocalDateTime(timeZone).date == today
}
