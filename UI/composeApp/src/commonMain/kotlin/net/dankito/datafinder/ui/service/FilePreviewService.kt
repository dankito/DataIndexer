package net.dankito.datafinder.ui.service

import androidx.compose.ui.graphics.ImageBitmap
import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.file.FileTypeCategory
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.ui.platform.UiPlatform

class FilePreviewService {

    private val cache = SimpleConcurrentCache<String, Pair<String?, ImageBitmap?>>(50)

    fun getFilePreview(file: FileInfo, metadata: FileMetadata? = null): Pair<String?, ImageBitmap?> {
        val cacheKey = file.absolutePath
        cache.get(cacheKey)?.let {
            return it
        }

        val preview = loadFilePreview(file, metadata)
        cache.put(cacheKey, preview)
        return preview
    }

    private fun loadFilePreview(file: FileInfo, metadata: FileMetadata? = null): Pair<String?, ImageBitmap?> = when (file.category) {
        FileTypeCategory.Textfile, FileTypeCategory.StructuredTextFile,
        FileTypeCategory.SourceCode, FileTypeCategory.Logfile ->
            UiPlatform.getTextFilePreview(file, metadata) to null
        FileTypeCategory.Image -> null to UiPlatform.getImagePreview(file)
        FileTypeCategory.Video -> null to UiPlatform.getVideoPreview(file)
        else -> null to null
    }

}