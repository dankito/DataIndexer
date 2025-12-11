package net.dankito.datafinder.ui.service

import net.dankito.datafinder.persistence.DataIndexRepository
import net.dankito.datafinder.persistence.DataStore
import net.dankito.datafinder.serialization.Serializer
import net.dankito.datafinder.service.DataIndexerService
import net.dankito.datafinder.ui.platform.PlatformDependencies
import net.dankito.datafinder.ui.state.UiState

object DI {

    val serializer: Serializer = PlatformDependencies.createSerializer()

    val dataStore: DataStore = PlatformDependencies.createDataStore()

    private val contentExtractor = PlatformDependencies.createFileContentExtractor()

    private val indexerService: DataIndexerService = DataIndexerService(
        DataIndexRepository(dataStore, serializer),
        PlatformDependencies.createFilesystemWalker(),
        contentExtractor,
        PlatformDependencies.createFullTextSearchService(),
    )


    val uiState = UiState(indexerService.getAllIndices())


    val previewService: FilePreviewService = FilePreviewService(contentExtractor)

    val service: DataFinderUiService = DataFinderUiService(uiState, indexerService)

}