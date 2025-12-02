package net.dankito.datafinder.ui.service

import net.dankito.datafinder.serialization.Serializer
import net.dankito.datafinder.service.DataIndexerService
import net.dankito.datafinder.ui.platform.PlatformDependencies

object DI {

    val serializer: Serializer = PlatformDependencies.createSerializer()

    private val indexerService: DataIndexerService = DataIndexerService(
        PlatformDependencies.createFilesystemWalker(),
        PlatformDependencies.createFileContentExtractor(),
        PlatformDependencies.createFullTextSearchService(),
    )

    val service: DataFinderUiService = DataFinderUiService(indexerService)

}