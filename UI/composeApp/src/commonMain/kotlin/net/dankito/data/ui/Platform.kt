package net.dankito.data.ui

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform