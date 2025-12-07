package net.dankito.datafinder.search

import net.dankito.datafinder.contenttextractor.file.FileContentExtractionResult
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.filesystem.Path
import net.dankito.datafinder.filter.IndexItemsFilter
import net.dankito.datafinder.index.DataIndex
import net.dankito.datafinder.index.IndexedItem

class NoOpFullTextSearchService : FullTextSearchService {

    override fun index(index: DataIndex, file: FileInfo, content: FileContentExtractionResult?) {
    }


    override fun getItemsRecencyInfo(index: DataIndex): List<ItemRecencyInfo> = emptyList()

    override fun search(filter: IndexItemsFilter): List<IndexedItem> = emptyList()

    override fun getIndexData() = IndexData(emptySet(), emptySet(), emptySet(),
        emptySet(), emptySet(), emptySet(),
        0, 0, 0, 0, 0)


    override fun addIndexChangedListener(listener: () -> Unit) {

    }


    override fun deleteAllItemsOfIndex(index: DataIndex) {

    }

    override fun removeItem(index: DataIndex, path: Path) {

    }


    override fun commitChanges() {
    }

    override fun close() {
    }

}