package net.dankito.datafinder.ui.platform

import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.index.IndexedItem

expect object UiPlatform {
    fun openFileInSystemDefaultViewer(item: IndexedItem)

    fun getTextFilePreview(file: FileInfo, metadata: FileMetadata? = null): String?
}