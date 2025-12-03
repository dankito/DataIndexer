package net.dankito.datafinder.ui.service

import net.dankito.datafinder.persistence.DataIndexRepository
import net.dankito.datafinder.persistence.DataStore
import net.dankito.datafinder.serialization.Serializer
import net.dankito.datafinder.service.DataIndexerService
import net.dankito.datafinder.ui.platform.PlatformDependencies

object DI {

    val serializer: Serializer = PlatformDependencies.createSerializer()

    val dataStore: DataStore = PlatformDependencies.createDataStore()

    private val indexerService: DataIndexerService = DataIndexerService(
        DataIndexRepository(dataStore, serializer),
        PlatformDependencies.createFilesystemWalker(),
        PlatformDependencies.createFileContentExtractor(),
        PlatformDependencies.createFullTextSearchService(),
    )

    val service: DataFinderUiService = DataFinderUiService(indexerService)

}