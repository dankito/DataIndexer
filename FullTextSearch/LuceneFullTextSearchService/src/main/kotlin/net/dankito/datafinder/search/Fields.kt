package net.dankito.datafinder.search

object Fields {

    const val ItemId = "_di"

    const val DataModelVersion = "_version"

    const val IndexedItem = "_source"


    // Index

    const val IndexId = "index.id"

    const val IndexType = "index.type"


    // File

    const val AbolutePath = "file.path"

    const val RelativePath = "file.path"

    const val Filename = "file.name"

    const val FilenameKeyword = "file.name.keyword"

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

    const val LanguageIsoCode = "metadata.languageIsoCode"

    const val IsEncrypted = "metadata.isEncrypted"

    // Image, Audio and Video

    const val ImageHeight = "metadataImageHeight"

    const val ImageWidth = "metadataImageWidth"

    const val Duration = "metadataDuration"

    const val Artist = "metadataArtist"

    const val Title = "metadataTitle"

    const val Album = "metadataAlbum"

    const val ReleaseDate = "metadataReleaseDate"

    const val Genre = "metadataGenre"

    // Documents (+ Title from above)

    const val Author = "metadataAuthor"

    const val Subject = "metadataSubject"

    const val Description = "metadataDescription"

    const val Keywords = "metadataKeywords"


    // Content Extraction Error

    const val ExtractionErrorType = "metadata.extractionError.type"

    const val ExtractionErrorMessage = "metadata.extractionError.message"

}