package net.dankito.datafinder.ui.platform

import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.index.IndexedItem

actual object UiPlatform {
    actual fun openFileInSystemDefaultViewer(item: IndexedItem) {

    }

    actual fun getTextFilePreview(file: FileInfo, metadata: FileMetadata?): String? = null
}