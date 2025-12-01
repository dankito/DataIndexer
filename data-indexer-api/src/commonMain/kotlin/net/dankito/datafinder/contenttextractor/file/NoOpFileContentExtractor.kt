package net.dankito.datafinder.contenttextractor.file

import net.dankito.datafinder.filesystem.FileInfo

class NoOpFileContentExtractor : FileContentExtractor {

    override fun extractFileContent(file: FileInfo, extractOnlyMetadata: Boolean, maxExtractedCharacters: Int): FileContentExtractionResult? = null

}