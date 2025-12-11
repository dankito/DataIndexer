package net.dankito.datafinder.ui.service

import net.dankito.datafinder.contenttextractor.file.FileMetadata
import net.dankito.datafinder.file.FileTypeCategory
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.ui.platform.UiPlatform

class FilePreviewService {

    fun getFilePreview(file: FileInfo, metadata: FileMetadata? = null): Pair<String?, ByteArray?> = when (file.category) {
        FileTypeCategory.Textfile, FileTypeCategory.StructuredTextFile,
        FileTypeCategory.SourceCode, FileTypeCategory.Logfile ->
            UiPlatform.getTextFilePreview(file) to null
        else -> null to null
    }

}