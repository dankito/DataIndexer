package net.dankito.datafinder.contenttextractor.file

import net.dankito.datafinder.filesystem.FileInfo

interface FileContentExtractor {

    fun extractFileContent(
        file: FileInfo,
        /**
         * If only the metadata like mime type and depending on file type author, image size, audio / video length, ...
         * should be extracted but not the file content itself.
         */
        extractOnlyMetadata: Boolean = false,
        /**
         * The maximum number of characters of the file content to extract.
         * Set to a negative number to disable the max extracted characters limit.
         * Choose this number wisely. If you set it too high, for a large amount to index files and large files this
         * will cause an out of memory exception otherwise.
         */
        maxExtractedCharacters: Int = 100_000
    ): FileContentExtractionResult?

}