package net.dankito.datafinder.contenttextractor.file

import net.dankito.datafinder.filesystem.FileInfo

class NoOpFileContentExtractor : FileContentExtractor {

    override suspend fun extractFileContent(file: FileInfo, config: ExtractFileContentConfig): FileContentExtractionResult? = null

}