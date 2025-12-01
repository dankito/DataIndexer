package net.dankito.datafinder.file

enum class FileTypeCategory {

    Image,

    Audio,

    Video,

    /**
     * PDF, XPS
     */
    Document,

    /**
     * Editable Office documents like .docx, .xls, .odt, .pages, .rtf, ...
     */
    Office,

    Ebook,

    /**
     * Saved emails, .eml or .msg.
     */
    Email,

    Archive,

    Textfile,

    Logfile,

    // CSV, TSV, JSON, YAML, XML
    StructuredTextFiles,

    SourceCode,

    Unknown
}