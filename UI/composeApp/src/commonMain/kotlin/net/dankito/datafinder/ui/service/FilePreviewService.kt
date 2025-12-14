package net.dankito.datafinder.ui.service

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import net.dankito.datafinder.contenttextractor.file.ExtractFileContentConfig
import net.dankito.datafinder.contenttextractor.file.FileContentExtractor
import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.file.FileTypeCategory
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.ui.platform.UiPlatform

class FilePreviewService(private val contentExtractor: FileContentExtractor) {

    private val cache = SimpleConcurrentCache<String, Pair<String?, ImageBitmap?>>(50)

    private val extractContentConfig = ExtractFileContentConfig(maxExtractedCharacters = 20_000)

    suspend fun getFilePreview(file: FileInfo, metadata: FileMetadata? = null): Pair<String?, ImageBitmap?> {
        val cacheKey = file.absolutePath
        cache.get(cacheKey)?.let {
            return it
        }

        val preview = loadFilePreview(file, metadata)
        cache.put(cacheKey, preview)
        return preview
    }

    private suspend fun loadFilePreview(file: FileInfo, metadata: FileMetadata? = null): Pair<String?, ImageBitmap?> = when (file.category) {
        FileTypeCategory.Textfile, FileTypeCategory.StructuredTextFile,
        FileTypeCategory.SourceCode, FileTypeCategory.Logfile ->
            UiPlatform.getTextFilePreview(file, metadata) to null
        FileTypeCategory.Image -> null to UiPlatform.getImagePreview(file)
        FileTypeCategory.Video -> null to getVideoPreview(file)
        else -> {
            if (file.size > 0) {
                contentExtractor.extractFileContent(file, extractContentConfig)?.content to null
            } else {
                null to null
            }
        }
    }

    private fun getVideoPreview(file: FileInfo): ImageBitmap? {
        var frameTimeSeconds = 1
        var preview: ImageBitmap? = UiPlatform.getVideoPreview(file, frameTimeSeconds)

        while (preview != null && isCompletelyBlack(preview)) {
            frameTimeSeconds += 2
            val nextSecond = UiPlatform.getVideoPreview(file, frameTimeSeconds)
            if (nextSecond != null) {
                preview = nextSecond
            } else {
                break
            }
        }

        return preview
    }

    private fun isCompletelyBlack(preview: ImageBitmap): Boolean {
        val pixels = preview.toPixelMap()
        val colors = (0 until preview.height).flatMap { y ->
            (0 until preview.width).map { x ->
                pixels.get(x, y)
            }
        }

        val countBlack = colors.count { it == Color.Black || (it.red < 0.2 && it.blue < 0.2 && it.green < 0.2) }

        return countBlack.toFloat() / colors.size > 0.95
    }

}