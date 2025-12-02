package net.dankito.datafinder.ui.platform

import kotlinx.cinterop.ExperimentalForeignApi
import net.dankito.datafinder.contenttextractor.file.FileContentExtractor
import net.dankito.datafinder.contenttextractor.file.NoOpFileContentExtractor
import net.dankito.datafinder.filesystem.FilesystemWalker
import net.dankito.datafinder.filesystem.NoOpFilesystemWalker
import net.dankito.datafinder.persistence.DataStore
import net.dankito.datafinder.persistence.FileSystemDataStore
import net.dankito.datafinder.search.FullTextSearchService
import net.dankito.datafinder.search.NoOpFullTextSearchService
import net.dankito.datafinder.serialization.NoOpSerializer
import net.dankito.datafinder.serialization.Serializer
import platform.Foundation.*

actual object PlatformDependencies {

    @OptIn(ExperimentalForeignApi::class)
    val dataDir by lazy {
        NSFileManager.defaultManager.URLForDirectory(
            NSApplicationSupportDirectory,
            NSUserDomainMask,
            null,
            true,
            null
        ) ?: throw IllegalStateException("Could not resolve Application Support directory")
    }


    actual fun createSerializer(): Serializer = NoOpSerializer()

    actual fun createDataStore(): DataStore = FileSystemDataStore(dataDir)

    actual fun createFilesystemWalker(): FilesystemWalker = NoOpFilesystemWalker()

    actual fun createFileContentExtractor(): FileContentExtractor = NoOpFileContentExtractor()

    actual fun createFullTextSearchService(): FullTextSearchService = NoOpFullTextSearchService()

}