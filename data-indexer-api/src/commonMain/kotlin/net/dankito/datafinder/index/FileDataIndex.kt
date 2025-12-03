package net.dankito.datafinder.index

import net.dankito.datafinder.filesystem.Path
import net.dankito.datafinder.filesystem.filter.FileFilter
import net.dankito.datafinder.service.IndexFilesConfig

open class FileDataIndex(
    name: String,
    val baseFolder: Path,
    val filter: FileFilter = FileFilter.Empty,
    val config: IndexFilesConfig = IndexFilesConfig.Default,
): DataIndex(IndexType.File, name) {
    override fun toString() = "$name ($baseFolder)"
}