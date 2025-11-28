package net.dankito.data.service

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import net.codinux.util.stopwatch.Stopwatch
import net.dankito.data.contenttextractor.file.FileContentExtractor
import net.dankito.data.file.FileTypeCategorizer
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
    protected val fileTypeCategorizer: FileTypeCategorizer = FileTypeCategorizer.Default,
) {

    open fun search(query: IndexQuery): List<FileInfo> =
        fullTextSearch.search(query)


    open fun indexFiles(index: FileDataIndex, config: IndexFilesConfig = IndexFilesConfig.Default, onProgress: ((IndexFilesProgression) -> Unit)? = null) = Stopwatch.logDuration("Indexing files in ${index.name}") { runBlocking {
        val progression = IndexFilesProgression(onProgress)
        val processor = IndexFilesProcessor(index, config, fileContentExtractor, fullTextSearch, fileTypeCategorizer)

        config.scope.launch(Dispatchers.IO) {
            filesystem.walk(index.baseFolder, index.filter.excludeDirectories, { excludedDir -> progression.addIgnoredDirectory(excludedDir)}) { file ->
                progression.addDiscoveredFile(file)
                if (index.filter.isFileExcluded(file)) {
                    progression.addIgnoredFile(file) // TODO: also add ignored folders to IndexFilesProgression
                    return@walk // then stop file processing here, don't even add it to one of the channels
                }

                processor.addFileToProcess(file)
            }

            progression.setAllFilesHaveBeenTraversedNow()
            processor.lastFileToProcessAdded()
        }

        processor.processFiles { processedFile ->
            progression.addIndexedFile(processedFile)
        }

        indexingFinished(progression)
    } }


    protected open fun indexingFinished(progression: IndexFilesProgression) {
        progression.setAllFilesIndexed()
    }

}