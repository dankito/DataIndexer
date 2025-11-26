package net.dankito.data.search

import net.dankito.data.contenttextractor.file.FileContentExtractionResult
import net.dankito.data.filesystem.FileInfo
import net.dankito.data.index.DataIndex
import net.dankito.utils.lucene.index.DocumentsWriter
import net.dankito.utils.lucene.index.FieldBuilder
import java.nio.file.Path
import kotlin.io.path.createDirectories

open class LuceneFullTextSearchService(
    indexFolder: Path,
) : FullTextSearchService {

    private val writer = DocumentsWriter(indexFolder.also { it.createDirectories() })

    private val fieldBuilder = FieldBuilder()


    override fun index(index: DataIndex, file: FileInfo, content: FileContentExtractionResult) {
        val document = writer.createDocument(
            listOf(fieldBuilder.keywordField(Fields.Index, index.id, true)),

            listOf(fieldBuilder.keywordField(Fields.Path, file.absolutePath, true)),
            listOf(fieldBuilder.textField(Fields.Filename, file.filename, true)),
            listOf(fieldBuilder.keywordField(Fields.FileExtension, file.fileExtension, true)),
            fieldBuilder.longField(Fields.FileSize, file.fileSize, true),

            fieldBuilder.instantField(Fields.CreatedAt, file.createdAt, true),
            fieldBuilder.instantField(Fields.LastModifiedAt, file.lastModifiedAt, true),
        )

        content.content?.let { fileContent ->
            document.add(fieldBuilder.fullTextSearchField(Fields.Content, fileContent, true))
        }

        writer.saveDocument(document)
    }

}