package net.dankito.datafinder.platform

import kotlin.experimental.ExperimentalNativeApi

actual object Platform {
    @OptIn(ExperimentalNativeApi::class)
    actual val availableProcessors: Int = kotlin.native.Platform.getAvailableProcessors()
}