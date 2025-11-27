package net.dankito.data.contenttextractor.file

import net.dankito.data.filesystem.FileInfo

interface FileContentExtractor {

    fun extractFileContent(file: FileInfo): FileContentExtractionResult?

}