package net.dankito.datafinder.contenttextractor.file

data class FileContentExtractionResult(
    val content: String?,
    val mimeType: String? = null,
    val charset: String? = null,
    val isEncrypted: Boolean = false,
    val extractionError: Throwable? = null,
) {
    companion object {
        val NoContent = FileContentExtractionResult(null)
    }

    override fun toString() = content ?: "<No content found>"
}