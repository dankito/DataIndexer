package net.dankito.datafinder.contenttextractor.file

data class FileContentExtractionResult(
    val content: String?,
    val contentExtractionState: ContentExtractionState,
    val metadata: FileMetadata? = null,
) {
    companion object {
        val NoContent = FileContentExtractionResult(null, ContentExtractionState.NotTriedToExtractContentYet, null)
    }

    override fun toString() = content ?: "<No content found>"
}