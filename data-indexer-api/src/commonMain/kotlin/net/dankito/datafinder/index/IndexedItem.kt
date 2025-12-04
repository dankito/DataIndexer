package net.dankito.datafinder.index

import net.dankito.datafinder.contenttextractor.file.ContentExtractionState
import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.filesystem.FileInfo

data class IndexedItem(
    val indexId: String,
    val idInIndex: String,

    val contentExtractionState: ContentExtractionState,
    val contentLength: Int? = null,

    // in case of an item of a FileDataIndex
    val file: FileInfo? = null,
    val fileMetadata: FileMetadata? = null,
)