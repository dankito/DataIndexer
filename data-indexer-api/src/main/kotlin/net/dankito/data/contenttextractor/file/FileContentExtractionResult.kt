package net.dankito.data.contenttextractor.file

data class FileContentExtractionResult(
    val content: String?,
    val mimeType: String? = null,
    val charset: String? = null,
) {
    override fun toString() = content ?: "<No content found>"
}