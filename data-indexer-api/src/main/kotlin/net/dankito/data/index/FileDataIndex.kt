package net.dankito.data.index

import net.dankito.data.filesystem.filter.FileFilter
import java.nio.file.Path

open class FileDataIndex (
    name: String,
    val baseFolder: Path,
    val filter: FileFilter = FileFilter.Empty
): DataIndex(name) {
    override fun toString() = "$name ($baseFolder)"
}