package net.dankito.datafinder.contenttextractor.file

data class FileMetadata(
    val mimeType: String? = null,
    val charset: String? = null,
    val languageIsoCode: String? = null,
    val isEncrypted: Boolean = false,
    val extractionError: Throwable? = null,
)