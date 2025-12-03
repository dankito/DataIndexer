package net.dankito.datafinder.ui.service

import net.dankito.datafinder.index.DataIndex
import net.dankito.datafinder.index.FileDataIndex
import net.dankito.datafinder.index.IndexedItem
import net.dankito.datafinder.search.IndexQuery
import net.dankito.datafinder.service.DataIndexerService
import net.dankito.datafinder.ui.state.UiState

class DataFinderUiService(
    private val uiState: UiState,
    private val service: DataIndexerService
) {

    fun getFileIndexStats(index: FileDataIndex) = service.getFileIndexStats(index)

    suspend fun addIndex(index: DataIndex) {
        service.addIndex(index)

        updateIndicesInUi()
    }

    private suspend fun updateIndicesInUi() {
        uiState.indices.emit(service.getAllIndices())
    }

    fun formatFileSize(sizeInBytes: Long) = service.formatFileSize(sizeInBytes)


    suspend fun search(searchTerm: String): List<IndexedItem> = service.search(IndexQuery(searchTerm))

}