package net.dankito.datafinder.index.statistics

import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.filesystem.Path

open class FileIndexFolderStats(
    val pathRelativeToBaseFolder: Path,
    val files: List<FileInfo>,
    val subFolders: List<FileIndexFolderStats>,
    val excludedDirectories: List<Path> = emptyList(),
) {
    val size: Long by lazy { files.sumOf { it.size } + subFolders.sumOf { it.size } }

    override fun toString() = "$pathRelativeToBaseFolder: ${files.size} files, ${subFolders.size} sub folders, ${excludedDirectories.size} excluded folders"
}