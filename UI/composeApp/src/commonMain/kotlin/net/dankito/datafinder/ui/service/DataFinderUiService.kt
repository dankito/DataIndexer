package net.dankito.datafinder.ui.service

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.sample
import net.dankito.datafinder.index.DataIndex
import net.dankito.datafinder.index.FileDataIndex
import net.dankito.datafinder.index.IndexFilesProgression
import net.dankito.datafinder.index.IndexedItem
import net.dankito.datafinder.platform.IoOrDefault
import net.dankito.datafinder.service.DataIndexerService
import net.dankito.datafinder.ui.model.IndexFilesProgressionModel
import net.dankito.datafinder.ui.state.UiState
import net.dankito.datetime.Instant
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@OptIn(FlowPreview::class)
class DataFinderUiService(
    private val uiState: UiState,
    private val service: DataIndexerService
) {

    private var currentSearchTerm: String = ""

    private val scope = CoroutineScope(Dispatchers.IoOrDefault + SupervisorJob())

    private val indexChangedFlow = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1
    )


    init {
        service.addIndexChangedListener {
            indexChangedFlow.tryEmit(Unit)
        }

        scope.launch {
            indexChangedFlow
                .sample(2.seconds)
                .collect {
                    search(currentSearchTerm) // only gets called once!
                }
        }
    }


    fun getFileIndexStats(index: FileDataIndex) = service.getFileIndexStats(index)

    fun addIndex(index: DataIndex) {
        scope.launch {
            val indexProgressionFlow = MutableSharedFlow<IndexFilesProgression>(extraBufferCapacity = 1)
            scope.launch {
                indexProgressionFlow
                    .sample(500.milliseconds)
                    .collect { progression ->
                        val progressionMap = uiState.indexingProgression.value.toMutableMap()
                        progressionMap[index] = IndexFilesProgressionModel.from(progression)
                        uiState.indexingProgression.tryEmit(progressionMap)
                    }
            }

            service.addIndex(index) { progression ->
                indexProgressionFlow.tryEmit(progression)
            }

            updateIndicesInUi()
        }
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

    // for the cases used seconds resolution is absolutely fine
    fun formatDuration(duration: Duration): String = formatDuration(duration.inWholeSeconds.toInt())!!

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