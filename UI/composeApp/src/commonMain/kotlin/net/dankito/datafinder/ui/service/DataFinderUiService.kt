package net.dankito.datafinder.ui.service

import net.dankito.datafinder.index.DataIndex
import net.dankito.datafinder.index.FileDataIndex
import net.dankito.datafinder.index.IndexedItem
import net.dankito.datafinder.service.DataIndexerService
import net.dankito.datafinder.ui.model.IndexFilesProgressionModel
import net.dankito.datafinder.ui.state.UiState
import net.dankito.datetime.Instant

class DataFinderUiService(
    private val uiState: UiState,
    private val service: DataIndexerService
) {

    private var currentSearchTerm: String = ""

    init {
        service.addIndexChangedListener { indexChanged() }
        service.updateAllIndicesAsync()
    }


    fun getFileIndexStats(index: FileDataIndex) = service.getFileIndexStats(index)

    suspend fun addIndex(index: DataIndex) {
        service.addIndex(index) { progression ->
            val progressionMap = uiState.indexingProgression.value.toMutableMap()
            progressionMap[index] = IndexFilesProgressionModel.from(progression)
            uiState.indexingProgression.tryEmit(progressionMap)
        }

        updateIndicesInUi()
    }

    private suspend fun updateIndicesInUi() {
        val indices = service.getAllIndices()
        uiState.indices.emit(indices)
        uiState.indicesById.emit(indices.associateBy { it.id })
    }

    fun getIndexForItem(item: IndexedItem): DataIndex =
        uiState.indicesById.value[item.indexId]!!

    suspend fun deleteIndex(index: DataIndex) {
        service.deleteIndex(index)
        updateIndicesInUi()
    }


    fun formatFileSize(sizeInBytes: Long) = service.formatFileSize(sizeInBytes)

    fun formatPercentage(percent: Float) = service.formatPercentage(percent)

    fun formatDateTime(instant: Instant) = service.formatDateTime(instant)

    fun formatDuration(durationInSeconds: Int?): String? = service.formatDuration(durationInSeconds)


    fun search(searchTerm: String): List<IndexedItem> {
        currentSearchTerm = searchTerm

        val result = service.search(searchTerm)
        uiState.searchResult.value = result

        return result
    }

    private fun indexChanged() {
        search(currentSearchTerm)
    }

}