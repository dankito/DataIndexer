package net.dankito.datafinder.platform

import kotlinx.coroutines.Dispatchers
import kotlin.coroutines.CoroutineContext


expect val Dispatchers.IoOrDefault: CoroutineContext