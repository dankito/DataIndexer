package net.dankito.data.service

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import net.codinux.log.logger
import net.codinux.util.stopwatch.Stopwatch
import net.dankito.data.contenttextractor.file.FileContentExtractionResult
import net.dankito.data.contenttextractor.file.FileContentExtractor
import net.dankito.data.file.FileTypeCategorizer
import net.dankito.data.file.FileTypeCategory
import net.dankito.data.filesystem.FileInfo
import net.dankito.data.index.FileDataIndex
import net.dankito.data.search.FullTextSearchService

open class IndexFilesProcessor(
    protected val index: FileDataIndex,
    protected val config: IndexFilesConfig = IndexFilesConfig.Default,
    protected val fileContentExtractor: FileContentExtractor,
    protected val fullTextSearch: FullTextSearchService,
    protected val fileTypeCategorizer: FileTypeCategorizer = FileTypeCategorizer.Default,
) {

    companion object {
        // TODO: test processing time of audio and video files and may add here
        val SlowProcessingFileTypes = setOf(FileTypeCategory.Image, FileTypeCategory.Document, FileTypeCategory.Office,
            FileTypeCategory.Ebook, FileTypeCategory.Archive, FileTypeCategory.Email) // processing time of emails actually depends on the attachments
    }


    protected val fastProcessingFilesChannel = Channel<FileInfo>(Int.MAX_VALUE)

    protected val slowProcessingFilesChannel = Channel<FileInfo>(Int.MAX_VALUE)

    protected val log by logger()


    open fun addFileToProcess(file: FileInfo) {
        if (file.size <= 0) { // there's no content to extract -> index file directly
            indexFile(file, null)
        } else if (index.filter.isContentExtractionSkipped(file)) {
            indexFile(file, null)
        } else {
            val category = fileTypeCategorizer.categorize(file.extension)

            val result = if (category in SlowProcessingFileTypes || file.size > config.maxFastProcessingFileSizeBytes) {
                slowProcessingFilesChannel.trySend(file)
            } else {
                fastProcessingFilesChannel.trySend(file)
            }

            if (result.isFailure) {
                log.error(result.exceptionOrNull()) { "Could not add file to Channel: ${file.absolutePath}" }
            }
        }
    }

    open fun lastFileToProcessAdded() {
        fastProcessingFilesChannel.close()
        slowProcessingFilesChannel.close()
    }

    open suspend fun processFiles(fileProcessed: ((FileInfo) -> Unit)? = null) {
        val fastProcessingFilesJobs = IntRange(0, config.fastProcessingFilesThreadCount).map {
            config.scope.async(Dispatchers.IO) {
                for (file in fastProcessingFilesChannel) {
                    processFile(file)
                    fileProcessed?.invoke(file)
                }
            }
        }

        val slowProcessingFilesJobs = IntRange(0, config.slowProcessingFilesThreadCount).map {
            config.scope.async(Dispatchers.Default) {
                for (file in slowProcessingFilesChannel) {
                    processFile(file)
                    fileProcessed?.invoke(file)
                }
            }
        }

        Stopwatch.logDuration("Processing fast files") { fastProcessingFilesJobs.awaitAll() }
        slowProcessingFilesJobs.awaitAll()

        indexingFinished()
    }


    protected open fun processFile(file: FileInfo) {
        val content = fileContentExtractor.extractFileContent(file)
        indexFile(file, content)
    }

    protected open fun indexFile(file: FileInfo, content: FileContentExtractionResult?) {
        fullTextSearch.index(index, file, content)
    }

    protected open fun indexingFinished() {
        fullTextSearch.commitChanges()
    }

}