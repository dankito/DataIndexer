package net.dankito.datafinder.contenttextractor.file

enum class ContentExtractionState {
    NotTriedToExtractContentYet,

    ContentExtractionFailed,

    ContentPartiallyExtracted,

    ContentFullyExtracted,
}