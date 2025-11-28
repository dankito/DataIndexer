package net.dankito.data.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import java.lang.Integer.min
import kotlin.math.max

data class IndexFilesConfig(
    val scope: CoroutineScope = CoroutineScope(Dispatchers.IO),
    val countFastProcessingFilesThreads: Int = Runtime.getRuntime().availableProcessors() * 4,
    // use 1 (few CPU cores) to 4 (many CPU cores) cores
    val countSlowProcessingFilesThreads: Int = max(1, min(4, Runtime.getRuntime().availableProcessors() / 2)),
    val addFilesWithSizeLargerThanToSlowProcessingFilesQueue: Int = 250_000,
) {
    companion object {
        val Default = IndexFilesConfig()
    }
}