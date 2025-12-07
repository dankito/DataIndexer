package net.dankito.datafinder.search

import net.dankito.datafinder.contenttextractor.file.FileContentExtractionResult
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.filesystem.Path
import net.dankito.datafinder.filter.IndexItemsFilter
import net.dankito.datafinder.index.DataIndex
import net.dankito.datafinder.index.IndexedItem

interface FullTextSearchService {

    fun index(index: DataIndex, file: FileInfo, content: FileContentExtractionResult?)


    fun getItemsRecencyInfo(index: DataIndex): List<ItemRecencyInfo>

    fun search(filter: IndexItemsFilter): List<IndexedItem>

    fun getIndexData(): IndexData


    fun addIndexChangedListener(listener: () -> Unit)


    fun deleteAllItemsOfIndex(index: DataIndex)

    fun removeItem(index: DataIndex, path: Path)


    /**
     * Being called when a large amount of files have been written to index, e.g. after traversing all files of a directory.
     * Concrete action is implementation dependent, e.g. Lucene flushes then all segments from memory to disk (without
     * they would be lost on next app start).
     */
    fun commitChanges()

    fun close()

}