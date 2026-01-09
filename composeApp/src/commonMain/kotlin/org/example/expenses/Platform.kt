package org.example.expenses

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform