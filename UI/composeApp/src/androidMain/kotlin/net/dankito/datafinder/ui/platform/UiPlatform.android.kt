package net.dankito.datafinder.ui.platform

import net.dankito.datafinder.index.IndexedItem

actual object UiPlatform {
    actual fun openFileInSystemDefaultViewer(item: IndexedItem) {
        // for an implementation for Android see e.g. AccountingApp PlatformFileHandler.android.kt
    }

    actual fun getTextFilePreview(file: FileInfo, metadata: FileMetadata?): String? =
        JavaCommonPlatform.readTextFilePreview(file, metadata)
}