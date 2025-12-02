package net.dankito.datafinder.ui.platform

import net.dankito.datafinder.contenttextractor.file.FileContentExtractor
import net.dankito.datafinder.contenttextractor.file.TikaFileContentExtractor
import net.dankito.datafinder.filesystem.FilesystemWalker
import net.dankito.datafinder.filesystem.JavaNioFilesystemWalker
import net.dankito.datafinder.search.FullTextSearchService
import net.dankito.datafinder.search.LuceneFullTextSearchService
import net.dankito.datafinder.serialization.JacksonJsonSerializer
import net.dankito.datafinder.serialization.Serializer
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.createDirectories

actual object PlatformDependencies {

    actual fun createSerializer(): Serializer = JacksonJsonSerializer()

    actual fun createFilesystemWalker(): FilesystemWalker = JavaNioFilesystemWalker()

    actual fun createFileContentExtractor(): FileContentExtractor = TikaFileContentExtractor()

    actual fun createFullTextSearchService(): FullTextSearchService =
        LuceneFullTextSearchService(getIndexDirectory().also { it.createDirectories() })

    private fun getIndexDirectory(): Path = Path("searchIndex") // TODO: set path

}