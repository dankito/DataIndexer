package net.dankito.datafinder.search

data class IndexData(
    val fileExtensions: Set<String>,

    val mimeTypes: Set<String>,
    val fileTypeCategories: Set<String>,
    val languageIsoCodes: Set<String>,

    val errorTypes: Set<String>,
    val errorMessages: Set<String>,

    val countEncryptedFiles: Int,
    val countFilesContentHasNotBeenExtractedYet: Int,
    val countFilesContentExtractionFailed: Int,
    val countFilesContentPartiallyExtracted: Int,
    val countFilesContentFullyExtracted: Int,
)