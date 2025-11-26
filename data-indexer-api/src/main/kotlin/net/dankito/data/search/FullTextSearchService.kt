package net.dankito.data.search

import net.dankito.data.contenttextractor.file.FileContentExtractionResult
import net.dankito.data.filesystem.FileInfo
import net.dankito.data.index.DataIndex

interface FullTextSearchService {

    fun index(index: DataIndex, file: FileInfo, content: FileContentExtractionResult)

    fun search(query: IndexQuery): List<FileInfo>

}