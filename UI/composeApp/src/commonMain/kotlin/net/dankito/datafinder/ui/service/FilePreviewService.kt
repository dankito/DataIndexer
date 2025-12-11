package net.dankito.datafinder.ui.service

import androidx.compose.ui.graphics.ImageBitmap
import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.file.FileTypeCategory
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.ui.platform.UiPlatform

class FilePreviewService {

    fun getFilePreview(file: FileInfo, metadata: FileMetadata? = null): Pair<String?, ImageBitmap?> = when (file.category) {
        FileTypeCategory.Textfile, FileTypeCategory.StructuredTextFile,
        FileTypeCategory.SourceCode, FileTypeCategory.Logfile ->
            UiPlatform.getTextFilePreview(file, metadata) to null
        FileTypeCategory.Image -> null to UiPlatform.getImagePreview(file)
        FileTypeCategory.Video -> null to UiPlatform.getVideoPreview(file)
        else -> null to null
    }

}