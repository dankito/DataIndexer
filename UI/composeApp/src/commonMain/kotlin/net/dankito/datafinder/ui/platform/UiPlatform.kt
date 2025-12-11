package net.dankito.datafinder.ui.platform

import androidx.compose.ui.graphics.ImageBitmap
import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.index.IndexedItem

expect object UiPlatform {
    fun openFileInSystemDefaultViewer(item: IndexedItem)

    fun getTextFilePreview(file: FileInfo, metadata: FileMetadata? = null): String?

    fun getImagePreview(file: FileInfo, targetSize: Int = 512): ImageBitmap?

    fun getVideoPreview(file: FileInfo, frameTimeSeconds: Int = 1, targetSize: Int = 512): ImageBitmap?
}