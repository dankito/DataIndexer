package net.dankito.datafinder.file.metadata

import net.dankito.datetime.LocalDate

data class AudioMetadata(
    val durationSeconds: Int? = null, // actually a Double in xmpDM:duration
    val artist: String? = null,
    val title: String? = null,
    val album: String? = null,
    val trackNumber: String? = null,
    val releaseDate: LocalDate? = null,
    val genre: String? = null,
)