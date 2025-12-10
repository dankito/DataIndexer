package net.dankito.datafinder.file.metadata

import net.dankito.datetime.Instant

data class VideoMetadata(
    val durationSeconds: Int? = null,
    val imageHeight: Int? = null,
    val imageWidth: Int? = null,

    val createdAt: Instant? = null,
    val modifiedAt: Instant? = null,
)