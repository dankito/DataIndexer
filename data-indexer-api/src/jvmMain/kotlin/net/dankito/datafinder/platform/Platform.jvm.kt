package net.dankito.datafinder.platform

actual object Platform {
    actual val availableProcessors: Int = Runtime.getRuntime().availableProcessors()
}