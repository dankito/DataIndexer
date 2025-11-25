package net.dankito.data.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import net.codinux.log.logger
import net.dankito.data.contenttextractor.file.FileContentExtractor
import net.dankito.data.filesystem.FileInfo
import net.dankito.data.filesystem.FilesystemWalker
import net.dankito.data.index.FileDataIndex

open class DataIndexerService(
    protected val filesystem: FilesystemWalker,
    protected val fileContentExtractor: FileContentExtractor,
) {

    protected val log by logger()


    fun indexFiles(index: FileDataIndex, workerCount: Int = Runtime.getRuntime().availableProcessors() * 4,
                   scope: CoroutineScope = CoroutineScope(Dispatchers.IO)) {
        val channel = Channel<FileInfo>(Int.MAX_VALUE)
        val largeFilesChannel = Channel<FileInfo>(Int.MAX_VALUE)

        scope.launch(Dispatchers.IO) {
            filesystem.walk(index.baseFolder, index.filter.excludeDirectories) { file ->
                val result = if (file.fileSize > 100_000) {
                    largeFilesChannel.trySend(file)
                } else {
                    channel.trySend(file)
                }

                if (result.isFailure) {
                    log.error(result.exceptionOrNull()) { "Could not add file to Channel: ${file.absolutePath}" }
                }
            }

            channel.close()
        }

        repeat(workerCount) {
            scope.launch(Dispatchers.IO) {
                for (file in channel) {
                    fileFound(file)
                }
            }
        }

        scope.launch(Dispatchers.IO) {
            for (file in largeFilesChannel) {
                fileFound(file)
            }
        }
    }


    private suspend fun fileFound(file: FileInfo) {
        val fileContent = fileContentExtractor.extractFileContent(file)
    }

}