package net.dankito.datafinder.filesystem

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
) {
    override fun toString() = "$filename ($absolutePath)"
}