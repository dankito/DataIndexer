package net.dankito.datafinder.service

import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import net.codinux.log.logger
import net.codinux.util.stopwatch.Stopwatch
import net.dankito.datafinder.contenttextractor.file.ContentExtractionState
import net.dankito.datafinder.contenttextractor.file.ExtractFileContentConfig
import net.dankito.datafinder.contenttextractor.file.FileContentExtractionResult
import net.dankito.datafinder.contenttextractor.file.FileContentExtractor
import net.dankito.datafinder.file.FileTypeCategorizer
import net.dankito.datafinder.file.FileTypeCategory
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.index.FileDataIndex
import net.dankito.datafinder.platform.IoOrDefault
import net.dankito.datafinder.search.FullTextSearchService

open class IndexFilesProcessor(
    protected val index: FileDataIndex,
    protected val fileContentExtractor: FileContentExtractor,
    protected val fullTextSearch: FullTextSearchService,
    protected val fileTypeCategorizer: FileTypeCategorizer = FileTypeCategorizer.Default,
    protected val scope: CoroutineScope = CoroutineScope(Dispatchers.IoOrDefault),
) {

    companion object {
        val SlowProcessingFileTypes = setOf(FileTypeCategory.Document, FileTypeCategory.Office,
            FileTypeCategory.Ebook, FileTypeCategory.Archive, FileTypeCategory.Email) // processing time of emails actually depends on the attachments
    }


    protected val primaryProcessingChannel = Channel<FileInfo>(Int.MAX_VALUE)

    protected val slowProcessingFilesChannel = Channel<FileInfo>(Int.MAX_VALUE)

    protected val log by logger()


    open fun addFileToProcess(file: FileInfo) {
        primaryProcessingChannel.trySend(file)
    }

    open fun lastFileToProcessAdded() {
        primaryProcessingChannel.close()
    }

    open suspend fun processFiles(fileProcessed: ((FileInfo, FileContentExtractionResult?) -> Unit)? = null) {
        val fastProcessingFilesJobs = IntRange(0, index.config.fastProcessingFilesThreadCount).map {
            scope.async(Dispatchers.IoOrDefault + CoroutineName("FastProcessingFilesChannel")) {
                for (file in primaryProcessingChannel) {
                    val (hasBeenDirectlyProcessed, result) = processFastProcessingFilesAndMetadataOfSlowProcessingFiles(file)
                    if (hasBeenDirectlyProcessed) {
                        fileProcessed?.invoke(file, result)
                    }
                }
            }
        }

        val slowProcessingFilesJobs = IntRange(0, index.config.slowProcessingFilesThreadCount).map {
            scope.async(Dispatchers.Default + CoroutineName("SlowProcessingFilesChannel")) {
                for (file in slowProcessingFilesChannel) {
                    val result = processFile(file)
                    fileProcessed?.invoke(file, result)
                }
            }
        }

        Stopwatch.logDuration("Processing fast files") { fastProcessingFilesJobs.awaitAll() }
        slowProcessingFilesChannel.close() // primaryProcessingChannel adds files to slowProcessingFilesChannel, so wait till primaryProcessingChannel is finished before closing slowProcessingFilesChannel
        slowProcessingFilesJobs.awaitAll()

        indexingFinished()
    }


    protected open suspend fun processFastProcessingFilesAndMetadataOfSlowProcessingFiles(file: FileInfo): Pair<Boolean, FileContentExtractionResult?> {
        val category = fileTypeCategorizer.categorize(file.extension)
        file.category = category

        return if (file.size <= 0) { // there's no content to extract -> index file directly
            val extractionResult = FileContentExtractionResult(null, ContentExtractionState.ContentFullyExtracted)
            indexFile(file, extractionResult)
            true to extractionResult
        } else if (category in SlowProcessingFileTypes) {
            // files, for which the content extraction takes longer, we first index only their file data, so that they already appear in search results, ...
            indexFile(file, null)
            slowProcessingFilesChannel.trySend(file) // ... then send them to slow processing queue so their content gets extracted and indexed in the background

            false to null
        } else {
            true to processFile(file)
        }
    }

    protected open suspend fun processFile(file: FileInfo): FileContentExtractionResult? {
        val content = Stopwatch.measureAndToStatistics("Extract ${file.extension}") { fileContentExtractor.extractFileContent(file,
            ExtractFileContentConfig(extractOnlyMetadata(file), index.config.maxExtractedCharacters)) }

        indexFile(file, content)

        return content
    }

    protected open fun extractOnlyMetadata(file: FileInfo): Boolean =
        file.category == FileTypeCategory.Image
            || file.category == FileTypeCategory.Audio
            || file.category == FileTypeCategory.Video
            || index.filter.isContentExtractionSkipped(file)

    protected open fun indexFile(file: FileInfo, content: FileContentExtractionResult?) {
        fullTextSearch.index(index, file, content)
    }

    protected open fun indexingFinished() {
        fullTextSearch.commitChanges()
    }

}