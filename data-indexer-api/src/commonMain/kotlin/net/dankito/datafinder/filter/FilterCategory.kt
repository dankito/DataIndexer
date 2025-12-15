package net.dankito.datafinder.filter

enum class FilterCategory(val filterNames: Set<String>) {

    // Index
    IndexName("i", "index"),
    IndexType("it", "indextype"),

    // Content
    ContentExtractionState("ces", "state"),
    ContentLength("cl", "contentlength"),

    // Metadata
    FileTypeCategory("c", "cat", "category"),
    MimeType("m", "mime"),
    LanguageIsoCode("l", "lang", "language"),
    IsEncrypted("enc", "encrypted"),

    // File
    FileExtension("e", "ext", "extension"),
    FileSize("s", "fs", "filesize"),
    CreatedAt("cr", "created"),
    LastModifiedAt("lm", "mod", "modified"),

    // Content Extraction Error
    ErrorType("et", "errorType"),
    ErrorMessage("em", "errorMessage"),

    Unknown;


    constructor(vararg filterNames: String) : this(filterNames.toSet())
}