package net.dankito.datafinder.contenttextractor.file

import net.dankito.datafinder.file.FileTypeCategory
import net.codinux.log.stacktrace.SerializableThrowable

data class FileMetadata(
    val mimeType: String? = null,
    val category: FileTypeCategory = FileTypeCategory.Unknown,
    val charset: String? = null,
    val languageIsoCode: String? = null,
    val isEncrypted: Boolean = false,
    val extractionError: SerializableThrowable? = null,
)