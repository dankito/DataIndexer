package net.dankito.datafinder.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.codinux.log.logger
import net.codinux.util.stopwatch.Stopwatch
import net.dankito.datafinder.contenttextractor.file.FileContentExtractor
import net.dankito.datafinder.file.FileTypeCategorizer
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.filesystem.FilesystemWalker
import net.dankito.datafinder.filesystem.Path
import net.dankito.datafinder.filter.IndexItemsFilter
import net.dankito.datafinder.filter.IndexItemsFilterParser
import net.dankito.datafinder.format.FormatService
import net.dankito.datafinder.index.DataIndex
import net.dankito.datafinder.index.FileDataIndex
import net.dankito.datafinder.index.IndexFilesProgression
import net.dankito.datafinder.index.IndexedItem
import net.dankito.datafinder.persistence.DataIndexRepository
import net.dankito.datafinder.platform.IoOrDefault
import net.dankito.datafinder.search.FullTextSearchService
import net.dankito.datafinder.search.IndexData
import net.dankito.datafinder.search.ItemRecencyInfo
import net.dankito.datetime.Instant

open class DataIndexerService(
    protected val repository: DataIndexRepository,
    protected val filesystem: FilesystemWalker,
    protected val fileContentExtractor: FileContentExtractor,
    protected val fullTextSearch: FullTextSearchService,
    protected val filterParser: IndexItemsFilterParser = IndexItemsFilterParser.Default,
    protected val fileTypeCategorizer: FileTypeCategorizer = FileTypeCategorizer.Default,
    protected val formatService: FormatService = FormatService.Default,
    protected val scope: CoroutineScope = CoroutineScope(Dispatchers.IoOrDefault),
) {

    protected val log by logger()


    open fun getAllIndices(): List<DataIndex> = repository.getAll()

    open suspend fun addIndex(index: DataIndex, onProgress: ((IndexFilesProgression) -> Unit)? = null) {
        repository.add(index)

        if (index is FileDataIndex) {
            scope.launch { // do not block till indexing is done, otherwise UI will not be updated of added DataIndex. Listen to onProgress for changes
                indexFiles(index, onProgress)
            }
        }
    }


    open fun search(filter: String): List<IndexedItem> =
        // TODO: map Index names to Index IDs
        search(filterParser.parse(filter))

    open fun search(filter: IndexItemsFilter): List<IndexedItem> =
        fullTextSearch.search(filter)

    open fun getIndexData(): IndexData = fullTextSearch.getIndexData()


    open fun getFileIndexStats(index: FileDataIndex) = filesystem.getFileIndexStats(index)

    open fun updateAllIndicesAsync() {
        getAllIndices().filterIsInstance<FileDataIndex>().forEach { index ->
            scope.launch {
                indexFiles(index)
            }
        }
    }

    open suspend fun indexFiles(index: FileDataIndex, onProgress: ((IndexFilesProgression) -> Unit)? = null) = Stopwatch.logDuration("Indexing files in ${index.name}") {
        val itemsRecency = fullTextSearch.getItemsRecencyInfo(index).associateBy { it.path }
        val progression = IndexFilesProgression(onProgress)
        val processor = IndexFilesProcessor(index, fileContentExtractor, fullTextSearch, fileTypeCategorizer, scope)

        scope.launch(Dispatchers.IoOrDefault) {
            filesystem.walk(index, { excludedDir -> progression.addIgnoredDirectory(excludedDir)}) { file ->
                progression.addDiscoveredFile(file)
                if (index.filter.isFileExcluded(file)) {
                    progression.addIgnoredFile(file) // TODO: also add ignored folders to IndexFilesProgression
                    return@walk // then stop file processing here, don't even add it to one of the channels
                }

                if (isUpToDate(file, itemsRecency) == false) {
                    processor.addFileToProcess(file)
                }

                itemsRecency.remove(file.absolutePath)
            }

            progression.setAllFilesHaveBeenTraversedNow()
            processor.lastFileToProcessAdded()

            removeDeletedFilesFromIndex(index, itemsRecency)
        }

        processor.processFiles { processedFile, extractionResult ->
            progression.addIndexedFile(processedFile, extractionResult)
        }

        indexingFinished(progression)
    }

    protected open fun isUpToDate(file: FileInfo, itemsRecency: Map<Path, ItemRecencyInfo>): Boolean {
        val itemRecency = itemsRecency[file.absolutePath]

        return itemRecency != null && itemRecency.lastModifiedAt == file.lastModifiedAt && itemRecency.fileSize == file.size
    }

    protected open fun indexingFinished(progression: IndexFilesProgression) {
        progression.setAllFilesIndexed()
    }

    fun addIndexChangedListener(listener: () -> Unit) {
        fullTextSearch.addIndexChangedListener(listener)
    }


    open fun deleteIndex(index: DataIndex) {
        repository.delete(index)

        fullTextSearch.deleteAllItemsOfIndex(index)
    }

    protected open fun removeDeletedFilesFromIndex(index: FileDataIndex, deletedFiles: MutableMap<Path, ItemRecencyInfo>) {
        if (deletedFiles.isNotEmpty()) {
            log.info { "Removing ${deletedFiles.size} files from index ${index.name}" }

            deletedFiles.keys.forEach { path ->
                removeItemFromIndex(index, path)
            }
        }
    }

    protected fun removeItemFromIndex(index: DataIndex, path: Path) {
        log.info { "Removing file $path from index ${index.name}" }
        fullTextSearch.removeItem(index, path)
    }


    open fun formatFileSize(sizeInBytes: Long) = formatService.formatFileSize(sizeInBytes)

    open fun formatPercentage(percent: Float) = formatService.formatPercentage(percent)

    open fun formatDateTime(instant: Instant) = formatService.formatDateTime(instant)

    open fun formatDuration(durationInSeconds: Int?): String? = formatService.formatDuration(durationInSeconds)

}