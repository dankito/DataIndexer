package net.dankito.data.ui.service

import jakarta.inject.Singleton
import net.dankito.data.filesystem.FileInfo
import net.dankito.data.filesystem.filter.FileFilter
import net.dankito.data.index.FileDataIndex
import net.dankito.data.search.IndexQuery
import net.dankito.data.service.DataIndexerService
import net.dankito.data.ui.api.dto.FileDataIndexDto
import kotlin.io.path.Path

@Singleton
class DataIndexerApiService(
    private val indexerService: DataIndexerService,
) {

    fun indexAsync(dto: FileDataIndexDto) {
        indexerService.indexFiles(FileDataIndex(dto.name, Path(dto.path),
            FileFilter(excludeDirectories = dto.excludeDirectories)))
    }

    fun search(query: IndexQuery): List<FileInfo> =
        indexerService.search(query)

}