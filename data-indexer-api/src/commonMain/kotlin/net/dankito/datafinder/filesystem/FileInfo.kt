package net.dankito.datafinder.filesystem

import net.dankito.datafinder.file.FileTypeCategory
import net.dankito.datetime.Instant

data class FileInfo(
    val absolutePath: String,
    val pathRelativeToBaseFolder: String,

    val filename: String,
    val extension: String?,
    val size: Long,

    val createdAt: Instant,
    val lastModifiedAt: Instant,
    val lastAccessedAt: Instant? = null,

    // a bit inconsistent to add it here, i know
    var category: FileTypeCategory = FileTypeCategory.Unknown,
) {
    override fun toString() = "$filename ($absolutePath)"
}