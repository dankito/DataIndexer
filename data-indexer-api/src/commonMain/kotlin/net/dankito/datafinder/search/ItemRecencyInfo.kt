package net.dankito.datafinder.search

import net.dankito.datafinder.filesystem.Path
import net.dankito.datetime.Instant

data class ItemRecencyInfo(
    val path: Path,
    val lastModifiedAt: Instant,
    val fileSize: Long,
)