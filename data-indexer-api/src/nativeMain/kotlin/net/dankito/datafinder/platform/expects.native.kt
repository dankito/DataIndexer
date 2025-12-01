package net.dankito.datafinder.platform

import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.IO

actual val Dispatchers.IoOrDefault: CoroutineContext
    get() = Dispatchers.IO