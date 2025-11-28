package net.dankito.data.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.codinux.log.logger
import net.codinux.util.stopwatch.Stopwatch
import net.dankito.data.contenttextractor.file.FileContentExtractor
import net.dankito.data.filesystem.FileInfo
import net.dankito.data.filesystem.FilesystemWalker
import net.dankito.data.index.FileDataIndex
import net.dankito.data.index.IndexFilesProgression
import net.dankito.data.search.FullTextSearchService
import net.dankito.data.search.IndexQuery

open class DataIndexerService(
    protected val filesystem: FilesystemWalker,
    protected val fileContentExtractor: FileContentExtractor,
    protected val fullTextSearch: FullTextSearchService,
) {

    protected val log by logger()


    open fun search(query: IndexQuery): List<FileInfo> =
        fullTextSearch.search(query)


    open fun indexFiles(index: FileDataIndex, workerCount: Int = Runtime.getRuntime().availableProcessors(),
                   scope: CoroutineScope = CoroutineScope(Dispatchers.IO)) = Stopwatch.logDuration("Indexing files in ${index.name}") { runBlocking {
        val progression = IndexFilesProgression()
        val channel = Channel<FileInfo>(Int.MAX_VALUE)
        val largeFilesChannel = Channel<FileInfo>(Int.MAX_VALUE)

        scope.launch(Dispatchers.IO) {
            filesystem.walk(index.baseFolder, index.filter.excludeDirectories) { file ->
                progression.addDiscoveredFile(file)

                val result = if (file.size > 100_000) {
                    largeFilesChannel.trySend(file)
                } else {
                    channel.trySend(file)
                }

                if (result.isFailure) {
                    log.error(result.exceptionOrNull()) { "Could not add file to Channel: ${file.absolutePath}" }
                }
            }

            progression.setAllFilesHaveBeenTraversedNow()
            channel.close()
            largeFilesChannel.close()
        }

        val fastProcessingFilesJobs = IntRange(0, workerCount).map {
            scope.async(Dispatchers.IO) {
                for (file in channel) {
                    fileFound(index, file, progression)
                }
            }
        }

        scope.async(Dispatchers.IO) {
            for (file in largeFilesChannel) {
                fileFound(index, file, progression)
            }
        }.await()

        fastProcessingFilesJobs.awaitAll()

        indexingFinished(progression)
    } }


    protected open fun fileFound(index: FileDataIndex, file: FileInfo, progression: IndexFilesProgression) {
        // TODO: move filtering to FilesystemWalker?
        if (index.filter.includeExtensions.isNotEmpty() && index.filter.includeExtensions.contains(file.extension) == false) {
            progression.addIgnoredFile(file) // TODO: also add ignored folders to IndexFilesProgression
            return
        } else if (index.filter.excludeExtensions.contains(file.extension)) {
            progression.addIgnoredFile(file)
            return
        }


        val fileContent = fileContentExtractor.extractFileContent(file)
        if (fileContent != null) {
            fullTextSearch.index(index, file, fileContent)
        }

        progression.addIndexedFile(file)
    }

    protected open fun indexingFinished(progression: IndexFilesProgression) {
        progression.setAllFilesIndexed()

        fullTextSearch.commitChanges()
    }

}