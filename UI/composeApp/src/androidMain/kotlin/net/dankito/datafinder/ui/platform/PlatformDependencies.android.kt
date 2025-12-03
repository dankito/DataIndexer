package net.dankito.datafinder.ui.platform

import android.content.Context
import net.codinux.kotlin.android.AndroidContext
import net.dankito.datafinder.contenttextractor.file.FileContentExtractor
import net.dankito.datafinder.contenttextractor.file.TikaFileContentExtractor
import net.dankito.datafinder.filesystem.FilesystemWalker
import net.dankito.datafinder.filesystem.JavaNioFilesystemWalker
import net.dankito.datafinder.persistence.DataStore
import net.dankito.datafinder.persistence.FileSystemDataStore
import net.dankito.datafinder.search.FullTextSearchService
import net.dankito.datafinder.search.LuceneFullTextSearchService
import net.dankito.datafinder.serialization.JacksonJsonSerializer
import net.dankito.datafinder.serialization.Serializer
import kotlin.io.path.createDirectories

actual object PlatformDependencies {

    private val applicationContext = AndroidContext.applicationContext

    val applicationDataDirectory by lazy { applicationContext.getDir("appData", Context.MODE_PRIVATE).toPath() }


    actual fun createSerializer(): Serializer = JacksonJsonSerializer()

    actual fun createDataStore(): DataStore = FileSystemDataStore(applicationDataDirectory.resolve("data").also { it.createDirectories() })

    actual fun createFilesystemWalker(): FilesystemWalker = JavaNioFilesystemWalker()

    actual fun createFileContentExtractor(): FileContentExtractor = TikaFileContentExtractor()

    actual fun createFullTextSearchService(): FullTextSearchService =
        LuceneFullTextSearchService(applicationDataDirectory.resolve("searchIndex").also { it.createDirectories() }, createSerializer())

}