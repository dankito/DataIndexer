package net.dankito.datafinder.ui.platform

import net.dankito.datafinder.index.IndexedItem

actual object UiPlatform {
    actual fun openFileInSystemDefaultViewer(item: IndexedItem) {

    }

    actual fun getTextFilePreview(file: FileInfo, metadata: FileMetadata?): String? = null

    actual fun getImagePreview(file: FileInfo, targetSize: Int): ImageBitmap? = null

    actual fun getVideoPreview(file: FileInfo, frameTimeSeconds: Int, targetSize: Int): ImageBitmap? = null
}