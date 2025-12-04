package net.dankito.datafinder.ui.service

import io.quarkus.runtime.ShutdownEvent
import jakarta.enterprise.event.Observes
import jakarta.inject.Singleton
import net.dankito.datafinder.filesystem.filter.FileFilter
import net.dankito.datafinder.filter.IndexItemsFilter
import net.dankito.datafinder.index.FileDataIndex
import net.dankito.datafinder.index.IndexFilesProgression
import net.dankito.datafinder.index.IndexedItem
import net.dankito.datafinder.search.FullTextSearchService
import net.dankito.datafinder.service.DataIndexerService
import net.dankito.datafinder.ui.api.dto.FileDataIndexDto

@Singleton
class DataIndexerApiService(
    private val indexerService: DataIndexerService,
    private val fullTextSearch: FullTextSearchService,
) {

    protected fun onStop(@Observes event: ShutdownEvent) {
        fullTextSearch.close()
    }


    fun getFileIndexStats(index: FileDataIndex) = indexerService.getFileIndexStats(index)

    suspend fun indexAsync(dto: FileDataIndexDto, onProgress: ((IndexFilesProgression) -> Unit)? = null) {
        indexerService.indexFiles(FileDataIndex(dto.name, dto.path,
            FileFilter(excludeDirectories = dto.excludeDirectories)), onProgress = onProgress)
    }

    fun search(filter: String): List<IndexedItem> =
        indexerService.search(filter)

    fun search(filter: IndexItemsFilter): List<IndexedItem> =
        indexerService.search(filter)

}