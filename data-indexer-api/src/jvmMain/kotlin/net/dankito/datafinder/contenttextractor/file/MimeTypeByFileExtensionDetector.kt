package net.dankito.datafinder.contenttextractor.file

import net.dankito.datafinder.filesystem.FileInfo

open class MimeTypeByFileExtensionDetector : MimeTypeDetector {

    companion object {
        val Default = MimeTypeByFileExtensionDetector()
    }


    protected val detector = net.dankito.mime.MimeTypeDetector()

    override fun detectMimeType(file: FileInfo): String? =
        detectMimeTypeByFileExtension(file.extension)

    open fun detectMimeTypeByFileExtension(fileExtension: String?): String? = fileExtension?.let {
        detector.getBestPickForExtension(it)
    }

}