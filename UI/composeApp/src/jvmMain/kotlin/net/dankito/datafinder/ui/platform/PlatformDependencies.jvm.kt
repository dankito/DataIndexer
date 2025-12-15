package net.dankito.datafinder.ui.platform

import net.dankito.datafinder.contenttextractor.file.FileContentExtractor
import net.dankito.datafinder.contenttextractor.file.SpecificFilesFileContentExtractor
import net.dankito.datafinder.contenttextractor.file.TikaFileContentExtractor
import net.dankito.datafinder.filesystem.FilesystemWalker
import net.dankito.datafinder.filesystem.JavaNioFilesystemWalker
import net.dankito.datafinder.persistence.DataStore
import net.dankito.datafinder.persistence.FileSystemDataStore
import net.dankito.datafinder.search.FullTextSearchService
import net.dankito.datafinder.search.LuceneFullTextSearchService
import net.dankito.datafinder.serialization.JacksonJsonSerializer
import net.dankito.datafinder.serialization.Serializer
import kotlin.io.path.Path
import kotlin.io.path.createDirectories

actual object PlatformDependencies {

    // TODO: get platform specific path also for macOS and Windows
    private val applicationDataDirectory = Path(System.getProperty("user.home")).resolve(".local/share/DataFinder")


    actual fun createSerializer(): Serializer = JacksonJsonSerializer()

    actual fun createDataStore(): DataStore = FileSystemDataStore(applicationDataDirectory.resolve("data"))

    actual fun createFilesystemWalker(): FilesystemWalker = JavaNioFilesystemWalker()

    actual fun createFileContentExtractor(): FileContentExtractor =
        SpecificFilesFileContentExtractor(TikaFileContentExtractor())

    actual fun createFullTextSearchService(): FullTextSearchService =
        LuceneFullTextSearchService(applicationDataDirectory.resolve("searchIndex").also { it.createDirectories() }, createSerializer())

}