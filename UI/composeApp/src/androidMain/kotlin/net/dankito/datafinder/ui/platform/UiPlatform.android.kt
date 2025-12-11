package net.dankito.datafinder.ui.platform

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.index.IndexedItem
import java.io.File

actual object UiPlatform {
    actual fun openFileInSystemDefaultViewer(item: IndexedItem) {
        // for an implementation for Android see e.g. AccountingApp PlatformFileHandler.android.kt
    }

    actual fun getTextFilePreview(file: FileInfo, metadata: FileMetadata?): String? =
        JavaCommonPlatform.readTextFilePreview(file, metadata)

    actual fun getImagePreview(file: FileInfo, targetSize: Int): ImageBitmap? =
        loadThumbnail(File(file.absolutePath), targetSize)

    // TODO: this will not work as FFmpeg is not available on Android and AWTUtil does not work there
    actual fun getVideoPreview(file: FileInfo, frameTimeSeconds: Int, targetSize: Int): ImageBitmap? =
        JavaCommonPlatform.getVideoPreview(file, frameTimeSeconds, targetSize)

    fun loadThumbnail(file: File, targetSize: Int): Bitmap? {
        if (!file.exists()) return null

        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        BitmapFactory.decodeFile(file.absolutePath, options)

        val maxDim = maxOf(options.outWidth, options.outHeight)
        var sampleSize = 1

        while (maxDim / sampleSize > targetSize) {
            sampleSize *= 2
        }

        val loadOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
        }

        return BitmapFactory.decodeFile(file.absolutePath, loadOptions)
    }

}