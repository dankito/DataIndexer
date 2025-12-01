package net.dankito.datafinder.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import java.lang.Integer.min
import kotlin.math.max

data class IndexFilesConfig(
    val scope: CoroutineScope = CoroutineScope(Dispatchers.IO),
    val fastProcessingFilesThreadCount: Int = Runtime.getRuntime().availableProcessors() * 4,
    // use 1 (few CPU cores) to 4 (many CPU cores) cores
    val slowProcessingFilesThreadCount: Int = max(1, min(2, Runtime.getRuntime().availableProcessors() / 2)),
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