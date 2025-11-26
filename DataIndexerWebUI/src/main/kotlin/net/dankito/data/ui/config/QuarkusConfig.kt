package net.dankito.data.ui.config

import io.quarkus.runtime.annotations.RegisterForReflection
import jakarta.enterprise.inject.Produces
import net.dankito.data.contenttextractor.file.FileContentExtractor
import net.dankito.data.contenttextractor.file.TikaFileContentExtractor
import net.dankito.data.filesystem.FilesystemWalker
import net.dankito.data.filesystem.JavaNioFilesystemWalker
import net.dankito.data.search.FullTextSearchService
import net.dankito.data.search.LuceneFullTextSearchService
import net.dankito.data.service.DataIndexerService
import kotlin.io.path.Path

@RegisterForReflection(
    classNames = [
        "org.apache.pdfbox.pdmodel.encryption.StandardSecurityHandler",
        "org.apache.pdfbox.pdmodel.encryption.PublicKeySecurityHandler",
    ]
)
class QuarkusConfig {

    @Produces
    fun filesystemWalker(): FilesystemWalker = JavaNioFilesystemWalker()

    @Produces
    fun fileContentExtractor(): FileContentExtractor = TikaFileContentExtractor()

    @Produces
    fun fullTextSearch(): FullTextSearchService = LuceneFullTextSearchService(Path("./data/searchIndex"))

    @Produces
    fun indexerService(filesystemWalker: FilesystemWalker, fileContentExtractor: FileContentExtractor, fullTextSearch: FullTextSearchService): DataIndexerService =
        DataIndexerService(filesystemWalker, fileContentExtractor, fullTextSearch)

}