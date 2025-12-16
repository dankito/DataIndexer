package net.dankito.datafinder.file

open class FileTypeCategorizer {

    companion object {
        val imageExtensions = setOf("png", "jpg", "jpeg", "jpe", "gif", "tif", "tiff", "webp", "heic", "heif", "bmp", "ico", "svg",
            "cr2", "nef", "arw", "dng") // RAW formats
        val audioExtensions = setOf("mp3", "ogg", "oga", "opus", "wav", "flac", "alac", "aac", "wma", "m4a",
            "aiff", "aif", "aifc", "ape", "tta", "dsf", "dff", "amr", "vox", "mid", "midi", "kar")
        val videoExtensions = setOf("mp4", "avi", "mpg", "mpeg", "mkv", "webm", "m4v", "mov", "flv", "wmv", "divx", "ogm",
            "f4v", "3gp", "3g2", "vob", "ifo", "bup", "m2ts", "mts", "ts", "tod")
        val documentExtensions = setOf("pdf", "xps")
        val uncompressedOfficeExtensions = setOf("doc", "xls", "ppt", "dot", "rtf", "csv", "tsv")
        val compressedOfficeExtensions = setOf("docx", "docm", "xlsx", "xlsm", "pptx", "pptm", "potx", "odt", "ods", "odp", "ott",
            "pages", "numbers", "key", "wpd")
        val officeExtensions = uncompressedOfficeExtensions + compressedOfficeExtensions
        val ebookExtensions = setOf("epub", "mobi", "azw", "azw3", "fb2", "kf8", "cbz", "cbr", "kfx", "tpz", "prc",
            "ibooks", "lrf", "lit", "pdb", "cb7", "cbt", "djuv", "djv")
        val emailExtensions = setOf("msg", "eml")
        val compressedFilesExtensions = setOf("zip", "7z", "rar", "tar", "gz", "tgz", "bz2", "xz", "tbz", "txz",
            "iso", "img", "deb", "rmp", "snap", "dmg", "bin", "nrg", "appx", "msix", "ipa", "apk", "jar", "war", "cab")
        val structuredTextFilesExtensions = setOf("yaml", "yml", "json", "toml", "toon", "xml", "ini", "cfg", "conf", "properties", "plist", "cue")
        val sourceCodeFileExtensions = setOf("c", "h", "m", "i", "ii", "cpp", "cxx", "cc", "c++", "hpp", "hxx", "hh",
            "ino", "java", "kt", "kts", "scala", "groovy", "gvy", "gy", "gsh", "swift", "cs", "rs", "go", "zig", "d", "nim",
            "cr", "vala", "v", "vlang", "odin", "janus", "ring", "red", "io",
            // scripting
            "py", "pyi", "pyw", "r", "rb", "erb", "lua", "php", "phtml", "ps1", "tcl", "expect",
            "awk", "sed", "fish", "bash", "sh", "zsh", "ksh", "csh", "tcsh", "scm", "clj", "cljs",
            // web / frontend
            "js", "mjs", "cjs", "ts", "tsx", "jsx", "vue", "svelte", "astro",
            "htm", "html", "xhtml", "css", "scss", "sass", "less", "styl", "postcss",
            // build system // TODO: how to detect pom.xml?
            "gradle", "make", "mk", "cmake", "ninja", "bazel", "build", "sbt", "ivy", "ant", "buck", "gn", "gni",
            "graphql", "gql", "proto", "avsc", "thrift", "jsonnet",
            "md", "mdx", "asciidoc", "adoc", "mustache", "hbs", "ejs", "twig", "pug", "rst", "tex",
            "aidl", "smali", "rsh", "objc", "mm", "swiftinterface", "xaml",
            "env", "helm", "kube", "dockerfile", "containerfile", "vagrantfile", "tf", "tfvars"
        )


        val Default = FileTypeCategorizer()
    }


    open fun categorize(fileExtension: String?, mimeType: String? = null): FileTypeCategory =
        categorizeByMimeType(mimeType) ?: when (fileExtension) {
            in imageExtensions -> FileTypeCategory.Image
            in audioExtensions -> FileTypeCategory.Audio
            in videoExtensions -> FileTypeCategory.Video
            in documentExtensions -> FileTypeCategory.Document
            in officeExtensions -> FileTypeCategory.Office
            in ebookExtensions -> FileTypeCategory.Ebook
            in emailExtensions -> FileTypeCategory.Email
            in compressedFilesExtensions -> FileTypeCategory.Archive
            in sourceCodeFileExtensions -> FileTypeCategory.SourceCode
            in structuredTextFilesExtensions -> FileTypeCategory.StructuredTextFile
            "txt" -> FileTypeCategory.Textfile
            "log", "journal" -> FileTypeCategory.Logfile
            else -> {
                if (mimeType?.startsWith("text/") == true) FileTypeCategory.Textfile
                else FileTypeCategory.Unknown
            }
        }

    protected open fun categorizeByMimeType(mimeType: String?): FileTypeCategory? = when {
        mimeType == null -> null
        mimeType.startsWith("image/") -> FileTypeCategory.Image
        mimeType.startsWith("audio/") -> FileTypeCategory.Audio
        mimeType.startsWith("video/") -> FileTypeCategory.Video
        mimeType == "application/pdf" -> FileTypeCategory.Document
        mimeType.startsWith("application/vnd.openxmlformats-officedocument.") ||
             mimeType.startsWith("application/vnd.oasis.opendocument.") -> FileTypeCategory.Office
        mimeType in setOf(
            // application/vnd.apple.pages.13, ...
            "application/msword",
            "application/vnd.ms-excel",
        ) -> FileTypeCategory.Office
        // TODO: differentiate between structured text files like yaml, xml, ... and source code files (.java, .rs, .py, ...)
        // TODO: summarize structured text files and source code files?
        mimeType.startsWith("text/plain") -> FileTypeCategory.Textfile
        else -> null
    }

}