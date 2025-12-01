package net.dankito.datafinder.ui.service

import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.search.IndexQuery
import net.dankito.datafinder.service.DataIndexerService

class DataFinderUiService(
    private val service: DataIndexerService
) {

    suspend fun search(searchTerm: String): List<FileInfo> = service.search(IndexQuery(searchTerm))

}