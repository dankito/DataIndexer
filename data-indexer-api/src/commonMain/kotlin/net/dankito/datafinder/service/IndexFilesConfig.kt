package net.dankito.datafinder.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import net.dankito.datafinder.platform.IoOrDefault
import net.dankito.datafinder.platform.Platform
import kotlin.math.max
import kotlin.math.min

data class IndexFilesConfig(
    val scope: CoroutineScope = CoroutineScope(Dispatchers.IoOrDefault),
    val fastProcessingFilesThreadCount: Int = Platform.availableProcessors * 4,
    // use 1 (few CPU cores) to 4 (many CPU cores) cores
    val slowProcessingFilesThreadCount: Int = max(1, min(2, Platform.availableProcessors / 2)),
    val maxFastProcessingFileSizeBytes: Int = 100_000,
    /**
     * The maximum number of characters of the file content to extract.
     * Set to a negative number to disable the max extracted characters limit.
     * Choose this number wisely. If you set it too high, for a large amount to index files and large files this
     * will cause an out of memory exception otherwise.
     */
    val maxExtractedCharacters: Int = 100_000,
) {
    companion object {
        val Default = IndexFilesConfig()
    }
}