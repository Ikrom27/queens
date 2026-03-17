package ru.ikrom.mirea.queens

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform