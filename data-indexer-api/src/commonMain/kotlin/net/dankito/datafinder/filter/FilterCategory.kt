package net.dankito.datafinder.filter

enum class FilterCategory(val filterNames: Set<String>) {

    // Index
    IndexName("i", "index"),
    IndexType("it", "indextype"),

    // Content
    ContentExtractionState("c", "ces"),

    // Metadata
    FileTypeCategory("cat", "category"),
    IsEncrypted("enc", "encrypted"),

    // File
    FileExtension("e", "ext", "extension"),

    // Content Extraction Error
    ErrorType("et", "errorType"),
    ErrorMessage("em", "errorMessage"),

    Unknown;


    constructor(vararg filterNames: String) : this(filterNames.toSet())
}