package net.dankito.datafinder.index

import net.dankito.datafinder.filesystem.Path
import net.dankito.datafinder.filesystem.filter.FileFilter

open class FileDataIndex(
    name: String,
    val baseFolder: Path,
    val filter: FileFilter = FileFilter.Empty
): DataIndex(IndexType.File, name) {
    override fun toString() = "$name ($baseFolder)"
}