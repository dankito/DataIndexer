package net.dankito.datafinder.index.statistics

import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.filesystem.Path

open class FileIndexStats(
    pathRelativeToBaseFolder: Path,
    files: List<FileInfo>,
    subFolders: List<FileIndexFolderStats>,
    excludedDirectories: List<Path> = emptyList(),
    val filesStats: IndexFilesStats,
) : FileIndexFolderStats(pathRelativeToBaseFolder, files, subFolders, excludedDirectories)