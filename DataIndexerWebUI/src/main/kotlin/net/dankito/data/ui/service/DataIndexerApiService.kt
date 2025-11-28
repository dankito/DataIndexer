package net.dankito.data.ui.service

import io.quarkus.runtime.ShutdownEvent
import jakarta.enterprise.event.Observes
import jakarta.inject.Singleton
import net.dankito.data.filesystem.FileInfo
import net.dankito.data.filesystem.filter.FileFilter
import net.dankito.data.index.FileDataIndex
import net.dankito.data.index.IndexFilesProgression
import net.dankito.data.search.FullTextSearchService
import net.dankito.data.search.IndexQuery
import net.dankito.data.service.DataIndexerService
import net.dankito.data.ui.api.dto.FileDataIndexDto
import kotlin.io.path.Path

@Singleton
class DataIndexerApiService(
    private val indexerService: DataIndexerService,
    private val fullTextSearch: FullTextSearchService,
) {

    protected fun onStop(@Observes event: ShutdownEvent) {
        fullTextSearch.close()
    }


    fun indexAsync(dto: FileDataIndexDto, onProgress: ((IndexFilesProgression) -> Unit)? = null) {
        indexerService.indexFiles(FileDataIndex(dto.name, Path(dto.path),
            FileFilter(excludeDirectories = dto.excludeDirectories)), onProgress = onProgress)
    }

    fun search(query: IndexQuery): List<FileInfo> =
        indexerService.search(query)

}