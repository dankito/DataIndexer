package net.dankito.datafinder.platform

import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.CoroutineContext

actual val Dispatchers.IoOrDefault: CoroutineContext
    get() = Dispatchers.Default