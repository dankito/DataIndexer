package net.dankito.datafinder.ui.config

import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.enterprise.inject.Produces
import jakarta.inject.Singleton
import net.dankito.datafinder.contenttextractor.file.FileContentExtractor
import net.dankito.datafinder.contenttextractor.file.SpecificFilesFileContentExtractor
import net.dankito.datafinder.contenttextractor.file.TikaFileContentExtractor
import net.dankito.datafinder.filesystem.FilesystemWalker
import net.dankito.datafinder.filesystem.JavaNioFilesystemWalker
import net.dankito.datafinder.persistence.DataIndexRepository
import net.dankito.datafinder.persistence.DataStore
import net.dankito.datafinder.persistence.FileSystemDataStore
import net.dankito.datafinder.search.FullTextSearchService
import net.dankito.datafinder.search.LuceneFullTextSearchService
import net.dankito.datafinder.serialization.JacksonJsonSerializer
import net.dankito.datafinder.serialization.Serializer
import net.dankito.datafinder.service.DataIndexerService
import kotlin.io.path.Path

@RegisterForReflection(
    classNames = [
        "org.apache.pdfbox.pdmodel.encryption.StandardSecurityHandler",
        "org.apache.pdfbox.pdmodel.encryption.PublicKeySecurityHandler",
    ]
)
class QuarkusConfig {

    private val applicationDataDirectory = Path("./data")


    @Produces
    @Singleton
    fun serializer(): Serializer = JacksonJsonSerializer()

    @Produces
    @Singleton
    fun dataStore(): DataStore = FileSystemDataStore(applicationDataDirectory.resolve("data"))

    @Produces
    @Singleton
    fun dataIndexRepository(dataStore: DataStore, serializer: Serializer): DataIndexRepository =
        DataIndexRepository(dataStore, serializer)

    @Produces
    @Singleton
    fun filesystemWalker(): FilesystemWalker = JavaNioFilesystemWalker()

    @Produces
    @Singleton
    fun fileContentExtractor(): FileContentExtractor = SpecificFilesFileContentExtractor(TikaFileContentExtractor())

    @Produces
    @Singleton
    fun fullTextSearch(serializer: Serializer): FullTextSearchService =
        LuceneFullTextSearchService(applicationDataDirectory.resolve("searchIndex").toAbsolutePath(), serializer)

    @Produces
    @Singleton
    fun indexerService(dataIndexRepository: DataIndexRepository, filesystemWalker: FilesystemWalker,
                       fileContentExtractor: FileContentExtractor, fullTextSearch: FullTextSearchService): DataIndexerService =
        DataIndexerService(dataIndexRepository, filesystemWalker, fileContentExtractor, fullTextSearch)

}