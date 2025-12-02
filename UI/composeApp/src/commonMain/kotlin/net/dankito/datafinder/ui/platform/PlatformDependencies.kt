package net.dankito.datafinder.ui.platform

import net.dankito.datafinder.contenttextractor.file.FileContentExtractor
import net.dankito.datafinder.filesystem.FilesystemWalker
import net.dankito.datafinder.persistence.DataStore
import net.dankito.datafinder.search.FullTextSearchService
import net.dankito.datafinder.serialization.Serializer

expect object PlatformDependencies {

    fun createSerializer(): Serializer

    fun createDataStore(): DataStore

    fun createFilesystemWalker(): FilesystemWalker

    fun createFileContentExtractor(): FileContentExtractor

    fun createFullTextSearchService(): FullTextSearchService

}