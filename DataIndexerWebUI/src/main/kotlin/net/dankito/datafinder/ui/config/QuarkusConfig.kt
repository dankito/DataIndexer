package net.dankito.datafinder.ui.config

import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.enterprise.inject.Produces
import jakarta.inject.Singleton
import net.dankito.datafinder.contenttextractor.file.FileContentExtractor
import net.dankito.datafinder.contenttextractor.file.TikaFileContentExtractor
import net.dankito.datafinder.filesystem.FilesystemWalker
import net.dankito.datafinder.filesystem.JavaNioFilesystemWalker
import net.dankito.datafinder.search.FullTextSearchService
import net.dankito.datafinder.search.LuceneFullTextSearchService
import net.dankito.datafinder.service.DataIndexerService
import org.apache.pdfbox.jbig2.JBIG2ImageReaderSpi
import kotlin.io.path.Path

@RegisterForReflection(
    classNames = [
        "org.apache.pdfbox.pdmodel.encryption.StandardSecurityHandler",
        "org.apache.pdfbox.pdmodel.encryption.PublicKeySecurityHandler",
    ]
)
class QuarkusConfig {

    @Produces
    @Singleton
    fun filesystemWalker(): FilesystemWalker = JavaNioFilesystemWalker()

    @Produces
    @Singleton
    fun fileContentExtractor(): FileContentExtractor = TikaFileContentExtractor()

    @Produces
    @Singleton
    fun fullTextSearch(): FullTextSearchService = LuceneFullTextSearchService(Path("./data/searchIndex").toAbsolutePath())

    @Produces
    @Singleton
    fun indexerService(filesystemWalker: FilesystemWalker, fileContentExtractor: FileContentExtractor, fullTextSearch: FullTextSearchService): DataIndexerService =
        DataIndexerService(filesystemWalker, fileContentExtractor, fullTextSearch)

}