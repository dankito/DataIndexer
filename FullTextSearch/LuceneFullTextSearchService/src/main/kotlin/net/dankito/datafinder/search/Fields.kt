package net.dankito.datafinder.search

object Fields {

    const val IndexedItem = "_source"

    const val DataModelVersion = "_version"


    // Index

    const val IndexId = "index.id"

    const val IndexType = "index.type"


    // File

    const val Path = "file.path"

    const val Filename = "file.name"

    const val FileExtension = "file.extension"

    const val FileSize = "file.size"

    const val CreatedAt = "file.createdAt"

    const val LastModifiedAt = "file.lastModifiedAt"


    // Content

    const val ContentExtractionState = "content.extractionState"

    const val Content = "content"

    const val ContentLength = "content.length"


    // Metadata

    const val MimeType = "metadata.mimeType"

    const val FileTypeCategory = "metadata.fileTypeCategory"

    const val Charset = "metadata.charset"

    const val LanguageIsoCode = "metadata.languageIsoCode"

    const val IsEncrypted = "metadata.isEncrypted"

    const val ExtractionErrorType = "metadata.extractionError.type"

    const val ExtractionErrorMessage = "metadata.extractionError.message"

}