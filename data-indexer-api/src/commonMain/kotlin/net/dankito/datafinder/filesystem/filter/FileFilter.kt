package net.dankito.datafinder.filesystem.filter

import net.dankito.datafinder.filesystem.FileInfo

data class FileFilter(
    val includeExtensions: Set<String> = emptySet(),
    val excludeExtensions: Set<String> = emptySet(),
    val excludeDirectories: Set<String> = emptySet(),
    val maxFolderDepth: Int = Int.MAX_VALUE,
    val skipContentExtractionForExtensions: Set<String> = emptySet(),
) {
    companion object {
        val Empty = FileFilter()
    }


    fun isFileExcluded(file: FileInfo): Boolean = isFileExtensionExcluded(file.extension)

    fun isFileExtensionExcluded(extension: String?): Boolean =
        if (includeExtensions.isNotEmpty()) {
            extension !in includeExtensions // if includeExtensions is set, then only extensions in includeExtensions will be processed
        } else {
            extension in excludeExtensions
        }


    fun isContentExtractionSkipped(file: FileInfo): Boolean = isContentExtractionSkipped(file.extension)

    fun isContentExtractionSkipped(extension: String?): Boolean = extension in skipContentExtractionForExtensions

}