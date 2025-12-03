package net.dankito.datafinder.contenttextractor.file

data class ExtractFileContentConfig(
    /**
     * If only the metadata like mime type and depending on file type author, image size, audio / video length, ...
     * should be extracted but not the file content itself.
     */
    val extractOnlyMetadata: Boolean = false,

    /**
     * The maximum number of characters of the file content to extract.
     * Set to a negative number to disable the max extracted characters limit.
     * Choose this number wisely. If you set it too high, for a large amount to index files and large files this
     * will cause an out of memory exception otherwise.
     */
    val maxExtractedCharacters: Int = 100_000,

    /**
     * If OCR should be applied on images and images in PDFs.
     */
    val applyOcrIfApplicable: Boolean = true,

    val detectLanguage: Boolean = false,
) {
    companion object {
        val Default = ExtractFileContentConfig()
    }
}