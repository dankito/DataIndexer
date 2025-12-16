package net.dankito.datafinder.file.metadata

import net.dankito.datetime.Instant
import net.dankito.datetime.LocalDate

data class VideoMetadata(
    val durationSeconds: Int? = null,
    val imageHeight: Int? = null,
    val imageWidth: Int? = null,

    val createdAt: Instant? = null,
    val modifiedAt: Instant? = null,

    val title: String? = null,
    val subject: String? = null,
    val genre: String? = null,
    val language: String? = null,
    val releaseDate: LocalDate? = null,
)