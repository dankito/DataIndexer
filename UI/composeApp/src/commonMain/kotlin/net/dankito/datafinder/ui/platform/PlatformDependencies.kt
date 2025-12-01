package net.dankito.datafinder.ui.platform

import net.dankito.datafinder.contenttextractor.file.FileContentExtractor
import net.dankito.datafinder.filesystem.FilesystemWalker
import net.dankito.datafinder.search.FullTextSearchService

expect object PlatformDependencies {

    fun createFilesystemWalker(): FilesystemWalker

    fun createFileContentExtractor(): FileContentExtractor

    fun createFullTextSearchService(): FullTextSearchService

}