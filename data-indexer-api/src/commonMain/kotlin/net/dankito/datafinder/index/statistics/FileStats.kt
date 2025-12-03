package net.dankito.datafinder.index.statistics

import net.dankito.datafinder.filesystem.FileInfo

data class FileStats(
    val files: List<FileInfo>,
) {
    val count: Int = files.size

    val size: Long by lazy { files.sumOf { it.size } }

    val bySize: List<FileInfo> by lazy { files.sortedByDescending { it.size } }

    override fun toString() = "$count files, $size bytes"
}