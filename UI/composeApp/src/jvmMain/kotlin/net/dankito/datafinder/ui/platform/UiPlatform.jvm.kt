package net.dankito.datafinder.ui.platform

import androidx.compose.ui.graphics.ImageBitmap
import net.codinux.log.logger
import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.index.IndexedItem
import java.awt.Desktop
import java.io.File

actual object UiPlatform {

    private val log by logger()


    actual fun openFileInSystemDefaultViewer(item: IndexedItem) {
        try {
            val file = item.file
            if (file != null && Desktop.isDesktopSupported()) {
                val desktop = Desktop.getDesktop()

                desktop.open(File(file.absolutePath))
            }
        } catch (e: Throwable) {
            log.error(e) { "Could not open file ${item.file}" }
        }
    }

    actual fun getTextFilePreview(file: FileInfo, metadata: FileMetadata?): String? =
        JavaCommonPlatform.readTextFilePreview(file, metadata)

    actual fun getImagePreview(file: FileInfo, targetSize: Int): ImageBitmap? =
        JavaCommonPlatform.getImagePreview(file, targetSize)

    actual fun getVideoPreview(file: FileInfo, frameTimeSeconds: Int, targetSize: Int): ImageBitmap? =
        JavaCommonPlatform.getVideoPreview(file, frameTimeSeconds, targetSize)

}