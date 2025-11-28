package net.dankito.data.service

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.codinux.log.logger
import net.codinux.util.stopwatch.Stopwatch
import net.dankito.data.contenttextractor.file.FileContentExtractor
import net.dankito.data.file.FileTypeCategorizer
import net.dankito.data.file.FileTypeCategory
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
    protected val fileTypeCategorizer: FileTypeCategorizer = FileTypeCategorizer.Default
) {

    companion object {
        // TODO: test processing time of audio and video files and may add here
        val SlowProcessingFileTypes = setOf(FileTypeCategory.Image, FileTypeCategory.Document, FileTypeCategory.Office,
            FileTypeCategory.Ebook, FileTypeCategory.Archive, FileTypeCategory.Email) // processing time of emails actually depends on the attachments
    }


    protected val log by logger()


    open fun search(query: IndexQuery): List<FileInfo> =
        fullTextSearch.search(query)


    open fun indexFiles(index: FileDataIndex, config: IndexFilesConfig = IndexFilesConfig.Default) = Stopwatch.logDuration("Indexing files in ${index.name}") { runBlocking {
        val progression = IndexFilesProgression()
        val channel = Channel<FileInfo>(Int.MAX_VALUE)
        val slowProcessingFilesChannel = Channel<FileInfo>(Int.MAX_VALUE)

        config.scope.launch(Dispatchers.IO) {
            filesystem.walk(index.baseFolder, index.filter.excludeDirectories) { file ->
                progression.addDiscoveredFile(file)
                val category = fileTypeCategorizer.categorize(file.extension)

                val result = if (category in SlowProcessingFileTypes) {
                    slowProcessingFilesChannel.trySend(file)
                } else {
                    channel.trySend(file)
                }

                if (result.isFailure) {
                    log.error(result.exceptionOrNull()) { "Could not add file to Channel: ${file.absolutePath}" }
                }
            }

            progression.setAllFilesHaveBeenTraversedNow()
            channel.close()
            slowProcessingFilesChannel.close()
        }

        val fastProcessingFilesJobs = IntRange(0, config.countFastProcessingFilesThreads).map {
            config.scope.async(Dispatchers.IO) {
                for (file in channel) {
                    fileFound(index, file, progression)
                }
            }
        }

        IntRange(0, config.countSlowProcessingFilesThreads).map {
            config.scope.async(Dispatchers.Default) {
                for (file in slowProcessingFilesChannel) {
                    fileFound(index, file, progression)
                }
            }
        }.awaitAll()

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