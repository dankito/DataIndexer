package net.dankito.datafinder.ui.platform

import net.dankito.datafinder.contenttextractor.file.FileContentExtractor
import net.dankito.datafinder.contenttextractor.file.TikaFileContentExtractor
import net.dankito.datafinder.filesystem.FilesystemWalker
import net.dankito.datafinder.filesystem.JavaNioFilesystemWalker
import net.dankito.datafinder.search.FullTextSearchService
import net.dankito.datafinder.search.LuceneFullTextSearchService
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.createDirectories

actual object PlatformDependencies {

    actual fun createFilesystemWalker(): FilesystemWalker = JavaNioFilesystemWalker()

    actual fun createFileContentExtractor(): FileContentExtractor = TikaFileContentExtractor()

    actual fun createFullTextSearchService(): FullTextSearchService =
        LuceneFullTextSearchService(getIndexDirectory().also { it.createDirectories() })

    private fun getIndexDirectory(): Path = // TODO: get platform specific path also for macOS and Windows
        Path(System.getProperty("user.home")).resolve(".local/share/DataFinder/index")

}