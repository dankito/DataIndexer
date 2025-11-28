package net.dankito.data.search

import net.dankito.data.contenttextractor.file.FileContentExtractionResult
import net.dankito.data.filesystem.FileInfo
import net.dankito.data.index.DataIndex
import java.io.Closeable

interface FullTextSearchService : Closeable {

    fun index(index: DataIndex, file: FileInfo, content: FileContentExtractionResult?)

    fun search(query: IndexQuery): List<FileInfo>


    /**
     * Being called when a large amount of files have been written to index, e.g. after traversing all files of a directory.
     * Concrete action is implementation dependent, e.g. Lucene flushes then all segments from memory to disk (without
     * they would be lost on next app start).
     */
    fun commitChanges()

}