package net.dankito.datafinder.contenttextractor.file

data class FileContentExtractionResult(
    val content: String?,
    val metadata: FileMetadata? = null,
) {
    companion object {
        val NoContent = FileContentExtractionResult(null)
    }

    override fun toString() = content ?: "<No content found>"
}