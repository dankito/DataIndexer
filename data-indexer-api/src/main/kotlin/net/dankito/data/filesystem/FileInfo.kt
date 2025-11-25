package net.dankito.data.filesystem

import java.time.Instant

data class FileInfo(
    val absolutePath: String,
    val pathRelativeToBaseFolder: String,

    val filename: String,
    val fileExtension: String,
    val fileSize: Long,
    val createdAt: Instant,
    val lastModifiedAt: Instant
) {
    override fun toString() = "$filename ($absolutePath)"
}