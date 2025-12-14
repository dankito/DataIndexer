package net.dankito.datafinder.contenttextractor.file

import net.dankito.datafinder.filesystem.FileInfo

interface FileContentExtractor {

    suspend fun extractFileContent(
        file: FileInfo,
        config: ExtractFileContentConfig = ExtractFileContentConfig.Default,
    ): FileContentExtractionResult?

}