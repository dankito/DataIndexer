package net.dankito.datafinder.ui.platform

import net.dankito.datafinder.contenttextractor.file.FileContentExtractor
import net.dankito.datafinder.contenttextractor.file.NoOpFileContentExtractor
import net.dankito.datafinder.filesystem.FilesystemWalker
import net.dankito.datafinder.filesystem.NoOpFilesystemWalker
import net.dankito.datafinder.search.FullTextSearchService
import net.dankito.datafinder.search.NoOpFullTextSearchService

actual object PlatformDependencies {

    actual fun createFilesystemWalker(): FilesystemWalker = NoOpFilesystemWalker()

    actual fun createFileContentExtractor(): FileContentExtractor = NoOpFileContentExtractor()

    actual fun createFullTextSearchService(): FullTextSearchService = NoOpFullTextSearchService()

}