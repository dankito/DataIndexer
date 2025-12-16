package net.dankito.datafinder.contenttextractor.file

import net.dankito.datafinder.filesystem.FileInfo

interface MimeTypeDetector {

    fun detectMimeType(file: FileInfo): String?

}